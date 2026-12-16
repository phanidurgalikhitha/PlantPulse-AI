from fastapi.testclient import TestClient

from app.main import app


def test_health_and_demo_endpoints():
    with TestClient(app) as client:
        health = client.get("/health")
        initial_risks = client.get("/api/risks")
        initial_recommendations = client.get("/api/recommendations")
        analysis = client.post("/api/analyze", json={})
        risks = client.get("/api/risks")
        recommendations = client.get("/api/recommendations")

    assert health.status_code == 200
    assert health.json()["risk_scoring"] == "rule-based"
    assert initial_risks.json()[0]["input_source"] == "demo"
    assert initial_recommendations.json()[0]["input_source"] == "demo"
    assert analysis.status_code == 200
    assert analysis.json()["input_source"] == "demo"
    assert len(analysis.json()["risks"]) == 5
    assert len(risks.json()) == 5
    assert len(recommendations.json()) == 5


def test_category_filter_and_validation():
    with TestClient(app) as client:
        filtered = client.get("/api/risks", params={"category": "Quality deviations"})
        invalid = client.post(
            "/api/analyze",
            json={
                "machines": [
                    {
                        "machine_id": "MC-TEST",
                        "production_line": "Line test",
                        "temperature_c": 301,
                    }
                ]
            },
        )

    assert filtered.status_code == 200
    assert len(filtered.json()) == 1
    assert filtered.json()[0]["category"] == "Quality deviations"
    assert invalid.status_code == 422


def test_partial_submitted_data_is_not_filled_with_demo_records():
    payload = {
        "workforce": [
            {
                "production_line": "Line 7",
                "required_operators": 10,
                "available_operators": 6,
            }
        ]
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    result = response.json()
    assert result["input_source"] == "submitted"
    assert [risk["category"] for risk in result["risks"]] == ["Workforce shortages"]
    assert result["risks"][0]["score"] == 35
    assert result["risks"][0]["level"] == "Medium"
    assert result["risks"][0]["contributing_factors"]
    assert result["risks"][0]["recommendations"][0]["responsible_team"] == "Operations"
    assert result["anomaly_detection"]["applied"] is False


def test_unknown_capacity_and_overdue_orders_do_not_create_capacity_shortfall_score():
    payload = {
        "demand": [
            {
                "production_line": "Assembly line A · LN-01",
                "urgent_orders": 2,
                "urgent_units": 85,
                "nearest_due_days": -3,
            }
        ]
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    risk = response.json()["risks"][0]
    assert risk["category"] == "Changing customer demand"
    assert risk["score"] == 36
    assert risk["level"] == "Medium"
    assert any("overdue by 3 day(s)" in factor for factor in risk["contributing_factors"])
    assert not any("exceeds available capacity" in factor for factor in risk["contributing_factors"])
    assert "capacity is unknown" in risk["business_impact"]
    assert risk["demand_details"] == {
        "urgent_orders": 2,
        "urgent_units": 85,
        "nearest_due_days": -3,
    }


def test_known_capacity_keeps_existing_capacity_shortfall_scoring():
    payload = {
        "demand": [
            {
                "production_line": "Assembly line A · LN-01",
                "urgent_orders": 2,
                "urgent_units": 100,
                "available_capacity_units": 40,
                "nearest_due_days": 3,
            }
        ]
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    risk = response.json()["risks"][0]
    assert risk["score"] == 56
    assert risk["level"] == "High"
    assert any("exceeds available capacity by 60 units" in factor for factor in risk["contributing_factors"])
    assert risk["demand_details"]["available_capacity_units"] == 40


def test_missing_due_date_is_not_invented_and_invalid_demand_values_are_rejected():
    payload = {
        "demand": [
            {
                "production_line": "Line 7",
                "urgent_orders": 1,
                "urgent_units": 12,
            }
        ]
    }
    invalid_payloads = [
        {"demand": [{"urgent_orders": -1, "urgent_units": 1}]},
        {"demand": [{"urgent_orders": 1, "urgent_units": -1}]},
        {"demand": [{"urgent_orders": 1, "urgent_units": 1, "available_capacity_units": -1}]},
        {"demand": [{"urgent_orders": 1, "urgent_units": 1, "nearest_due_days": "tomorrow"}]},
    ]

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)
        invalid_responses = [client.post("/api/analyze", json=item) for item in invalid_payloads]

    assert response.status_code == 200
    risk = response.json()["risks"][0]
    assert risk["score"] == 18
    assert not any("due date" in factor for factor in risk["contributing_factors"])
    assert "nearest_due_days" not in risk["demand_details"]
    assert all(invalid.status_code == 422 for invalid in invalid_responses)


def test_demand_analysis_preserves_existing_live_categories_and_response_shapes():
    payload = {
        "machines": [{"machine_id": "MC-TEST", "production_line": "Line 7", "status": "Warning"}],
        "quality": [{"production_line": "Line 7", "pass_rate": 98.0, "rejected_units": 2}],
        "materials": [{"material_name": "Steel", "quantity": 4, "reorder_level": 10}],
        "workforce": [{"production_line": "Line 7", "required_operators": 10, "available_operators": 8}],
        "demand": [{"production_line": "Line 7", "urgent_orders": 1, "urgent_units": 20}],
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    risks = response.json()["risks"]
    assert {risk["category"] for risk in risks} == {
        "Machine downtime",
        "Quality deviations",
        "Material shortages",
        "Workforce shortages",
        "Changing customer demand",
    }
    assert all("demand_details" not in risk for risk in risks
               if risk["category"] != "Changing customer demand")


def test_demand_unknown_capacity_does_not_create_capacity_shortfall_score():
    payload = {
        "demand": [
            {
                "production_line": "Assembly line A · LN-01",
                "urgent_orders": 2,
                "urgent_units": 85,
                "nearest_due_days": -3,
            }
        ]
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    risk = response.json()["risks"][0]
    assert risk["category"] == "Changing customer demand"
    assert risk["score"] == 36
    assert risk["level"] == "Medium"
    assert any("overdue by 3 day(s)" in factor for factor in risk["contributing_factors"])
    assert not any("exceeds available capacity" in factor for factor in risk["contributing_factors"])
    assert "capacity is unknown" in risk["business_impact"]
    assert risk["demand_details"] == {
        "urgent_orders": 2,
        "urgent_units": 85,
        "nearest_due_days": -3,
    }


def test_demand_known_capacity_keeps_capacity_scoring():
    payload = {
        "demand": [
            {
                "production_line": "Assembly line A · LN-01",
                "urgent_orders": 2,
                "urgent_units": 100,
                "available_capacity_units": 40,
                "nearest_due_days": 3,
            }
        ]
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    risk = response.json()["risks"][0]
    assert risk["score"] == 56
    assert risk["level"] == "High"
    assert any("exceeds available capacity by 60 units" in factor for factor in risk["contributing_factors"])
    assert risk["demand_details"]["available_capacity_units"] == 40


def test_demand_missing_due_date_is_not_invented_and_invalid_values_are_rejected():
    payload = {
        "demand": [
            {
                "production_line": "Line 7",
                "urgent_orders": 1,
                "urgent_units": 12,
            }
        ]
    }
    invalid_payloads = [
        {"demand": [{"urgent_orders": -1, "urgent_units": 1}]},
        {"demand": [{"urgent_orders": 1, "urgent_units": -1}]},
        {"demand": [{"urgent_orders": 1, "urgent_units": 1, "available_capacity_units": -1}]},
        {"demand": [{"urgent_orders": 1, "urgent_units": 1, "nearest_due_days": "tomorrow"}]},
    ]

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)
        invalid_responses = [client.post("/api/analyze", json=item) for item in invalid_payloads]

    assert response.status_code == 200
    risk = response.json()["risks"][0]
    assert risk["score"] == 18
    assert not any("due date" in factor for factor in risk["contributing_factors"])
    assert "nearest_due_days" not in risk["demand_details"]
    assert all(invalid.status_code == 422 for invalid in invalid_responses)


def test_submitted_demand_preserves_the_four_existing_live_categories():
    payload = {
        "machines": [
            {
                "machine_id": "MC-TEST",
                "production_line": "Line 7",
                "status": "Warning",
            }
        ],
        "quality": [{"production_line": "Line 7", "pass_rate": 98.0, "rejected_units": 2}],
        "materials": [{"material_name": "Steel", "quantity": 4, "reorder_level": 10}],
        "workforce": [{"production_line": "Line 7", "required_operators": 10, "available_operators": 8}],
        "demand": [
            {
                "production_line": "Line 7",
                "urgent_orders": 1,
                "urgent_units": 20,
            }
        ],
    }

    with TestClient(app) as client:
        response = client.post("/api/analyze", json=payload)

    assert response.status_code == 200
    categories = {risk["category"] for risk in response.json()["risks"]}
    assert categories == {
        "Machine downtime",
        "Quality deviations",
        "Material shortages",
        "Workforce shortages",
        "Changing customer demand",
    }
    assert all("demand_details" not in risk for risk in response.json()["risks"]
               if risk["category"] != "Changing customer demand")
