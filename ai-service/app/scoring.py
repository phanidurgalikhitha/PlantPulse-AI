from __future__ import annotations

from datetime import datetime, timezone
from uuid import uuid4

import numpy as np
from sklearn.ensemble import IsolationForest

from app.models import (
    AnalysisRequest,
    AnalysisResponse,
    AnalysisSummary,
    AnomalyDetectionResult,
    CorrectiveRecommendation,
    DemandReading,
    DemandRiskDetails,
    MachineReading,
    MaterialReading,
    QualityReading,
    RiskCategory,
    RiskResult,
    WorkforceReading,
)

SCORING_METHOD = "Transparent rule-based scoring (0-100); not a trained prediction model."
MODEL_NOTICE = (
    "Risk scores use explicit rules on the supplied or labeled demo data. "
    "The optional Isolation Forest is fit only to machine readings in this request; "
    "it is unsupervised batch anomaly detection, not a historically trained model."
)


def risk_level(score: int) -> str:
    if score >= 75:
        return "Critical"
    if score >= 50:
        return "High"
    if score >= 25:
        return "Medium"
    return "Low"


def _clamp(score: float) -> int:
    return max(0, min(100, round(score)))


def _recommendation(
    category: RiskCategory,
    title: str,
    reason: str,
    benefit: str,
    score: int,
    team: str,
) -> CorrectiveRecommendation:
    return CorrectiveRecommendation(
        category=category,
        title=title,
        reason=reason,
        expected_benefit=benefit,
        priority=risk_level(score),
        responsible_team=team,
    )


def _build_risk(
    category: RiskCategory,
    title: str,
    score: int,
    line: str,
    factors: list[str],
    impact: str,
    recommendation: CorrectiveRecommendation,
) -> RiskResult:
    final_score = _clamp(score)
    recommendation.priority = risk_level(final_score)
    return RiskResult(
        risk_id=f"RSK-{category.name[:3]}",
        category=category,
        title=title,
        score=final_score,
        level=risk_level(final_score),
        affected_line=line,
        contributing_factors=factors or ["No elevated signals in the supplied data; baseline risk applied."],
        business_impact=impact,
        recommendations=[recommendation],
    )


def _machine_anomalies(readings: list[MachineReading]) -> AnomalyDetectionResult:
    eligible = [
        item for item in readings
        if any(value is not None for value in (item.temperature_c, item.vibration_mm_s, item.downtime_hours))
    ]
    if len(eligible) < 4:
        return AnomalyDetectionResult(
            method="scikit-learn IsolationForest",
            applied=False,
            observations=len(eligible),
            anomaly_count=0,
            anomalies=[],
            note="At least 4 machine sensor records are required; no anomaly model was fit.",
        )

    values = [
        [item.temperature_c, item.vibration_mm_s, item.downtime_hours]
        for item in eligible
    ]
    medians = [
        float(np.median(column_values)) if column_values else 0.0
        for column_values in ([row[index] for row in values if row[index] is not None] for index in range(3))
    ]
    matrix = np.array([
        [value if value is not None else medians[index] for index, value in enumerate(row)]
        for row in values
    ], dtype=float)
    predictions = IsolationForest(contamination="auto", random_state=42, n_estimators=100).fit_predict(matrix)
    anomalies = [
        {"machine_id": item.machine_id, "production_line": item.production_line, "is_anomaly": True}
        for item, prediction in zip(eligible, predictions, strict=True)
        if prediction == -1
    ]
    return AnomalyDetectionResult(
        method="scikit-learn IsolationForest",
        applied=True,
        observations=len(eligible),
        anomaly_count=len(anomalies),
        anomalies=anomalies,
        note="Fit to this request's machine batch only; anomalies are additional signals and do not alter rule-based risk scores.",
    )


def _machine_risk(readings: list[MachineReading]) -> RiskResult:
    scored: list[tuple[int, MachineReading, list[str]]] = []
    for item in readings:
        score = 10
        factors = ["Baseline risk: 10 points."]
        if item.vibration_mm_s is not None and item.vibration_mm_s > 2:
            points = min(35, round((item.vibration_mm_s - 2) * 7))
            score += points
            factors.append(f"Vibration {item.vibration_mm_s:g} mm/s is above 2 mm/s baseline (+{points}).")
        if item.temperature_c is not None and item.temperature_c > 70:
            points = min(25, round((item.temperature_c - 70) * 0.8))
            score += points
            factors.append(f"Temperature {item.temperature_c:g}°C is above 70°C baseline (+{points}).")
        if item.downtime_hours is not None and item.downtime_hours > 0.5:
            points = min(25, round(item.downtime_hours * 5))
            score += points
            factors.append(f"Downtime is {item.downtime_hours:g} hours (+{points}).")
        status_points = {"Critical": 20, "Warning": 10, "Maintenance": 5}.get(item.status, 0)
        if status_points:
            score += status_points
            factors.append(f"Machine status is {item.status} (+{status_points}).")
        scored.append((_clamp(score), item, factors))

    score, machine, factors = max(scored, key=lambda row: row[0])
    recommendation = _recommendation(
        RiskCategory.MACHINE_DOWNTIME,
        f"Inspect machine {machine.machine_id}",
        "Check the sensor readings, lubrication, alignment, and preventive maintenance schedule.",
        "Reduce the chance of an unplanned line stoppage.",
        score,
        "Maintenance",
    )
    return _build_risk(
        RiskCategory.MACHINE_DOWNTIME,
        "Machine downtime and equipment health",
        score,
        machine.production_line,
        factors,
        f"Machine {machine.machine_id} may reduce throughput or cause unplanned downtime on the affected line.",
        recommendation,
    )


def _material_risk(readings: list[MaterialReading]) -> RiskResult:
    scored: list[tuple[int, MaterialReading, list[str]]] = []
    for item in readings:
        score = 10
        factors = ["Baseline risk: 10 points."]
        if item.reorder_level > 0 and item.quantity < item.reorder_level:
            ratio = item.quantity / item.reorder_level
            points = round((1 - ratio) * 45)
            score += points
            factors.append(
                f"{item.material_name} stock ({item.quantity:g}) is below reorder level "
                f"({item.reorder_level:g}) (+{points})."
            )
        if item.delivery_delayed or item.delay_days:
            points = min(25, max(5, item.delay_days * 5))
            score += points
            factors.append(f"Supplier delivery is delayed by {item.delay_days} day(s) (+{points}).")
        if item.lead_time_days >= 14:
            score += 10
            factors.append(f"Supplier lead time is {item.lead_time_days} days (+10).")
        elif item.lead_time_days >= 7:
            score += 5
            factors.append(f"Supplier lead time is {item.lead_time_days} days (+5).")
        scored.append((_clamp(score), item, factors))

    score, material, factors = max(scored, key=lambda row: row[0])
    recommendation = _recommendation(
        RiskCategory.MATERIAL_SHORTAGES,
        f"Expedite {material.material_name} replenishment",
        "Confirm the supplier's revised ETA, expedite the open order, and check approved alternate suppliers.",
        "Protect production coverage and reduce the likelihood of a material-driven line stop.",
        score,
        "Procurement",
    )
    return _build_risk(
        RiskCategory.MATERIAL_SHORTAGES,
        "Material shortage or delivery delay",
        score,
        material.production_line,
        factors,
        f"Insufficient {material.material_name} coverage or a delayed delivery may interrupt the production schedule.",
        recommendation,
    )


def _quality_risk(readings: list[QualityReading]) -> RiskResult:
    scored: list[tuple[int, QualityReading, list[str]]] = []
    for item in readings:
        score = 5
        factors = ["Baseline risk: 5 points."]
        if item.pass_rate < 98.5:
            points = min(60, round((98.5 - item.pass_rate) * 12))
            score += points
            factors.append(f"First-pass quality is {item.pass_rate:g}%, below the 98.5% target (+{points}).")
        if item.rejected_units:
            points = min(20, round(item.rejected_units * 0.5))
            score += points
            factors.append(f"{item.rejected_units} rejected units were reported (+{points}).")
        scored.append((_clamp(score), item, factors))

    score, record, factors = max(scored, key=lambda row: row[0])
    recommendation = _recommendation(
        RiskCategory.QUALITY_DEVIATIONS,
        "Contain and inspect the affected production batch",
        "Review first-pass yield, inspect recent samples, and verify process setup before the next batch.",
        "Limit scrap and rework while containing quality issues before downstream assembly.",
        score,
        "Quality",
    )
    return _build_risk(
        RiskCategory.QUALITY_DEVIATIONS,
        "Quality deviation trend",
        score,
        record.production_line,
        factors,
        f"Lower first-pass yield or rejected units may increase scrap, rework, and customer escape exposure.",
        recommendation,
    )


def _workforce_risk(readings: list[WorkforceReading]) -> RiskResult:
    scored: list[tuple[int, WorkforceReading, list[str]]] = []
    for item in readings:
        gap = max(0, item.required_operators - item.available_operators)
        score = 5
        factors = ["Baseline risk: 5 points."]
        if gap:
            ratio = gap / item.required_operators
            points = round(ratio * 75)
            score += points
            factors.append(
                f"Operator coverage is {item.available_operators}/{item.required_operators}; "
                f"{gap} operator(s) short (+{points})."
            )
        else:
            factors.append(f"Operator coverage meets the requirement ({item.available_operators}/{item.required_operators}).")
        scored.append((_clamp(score), item, factors))

    score, record, factors = max(scored, key=lambda row: row[0])
    recommendation = _recommendation(
        RiskCategory.WORKFORCE_SHORTAGES,
        "Rebalance qualified shift coverage",
        "Check cross-trained staff availability and confirm coverage before the affected shift begins.",
        "Maintain planned throughput while avoiding unnecessary overtime.",
        score,
        "Operations",
    )
    return _build_risk(
        RiskCategory.WORKFORCE_SHORTAGES,
        "Workforce coverage gap",
        score,
        record.production_line,
        factors,
        "Insufficient qualified operator coverage may reduce throughput or delay shift handover.",
        recommendation,
    )


def _demand_risk(readings: list[DemandReading]) -> RiskResult:
    scored: list[tuple[int, DemandReading, list[str]]] = []
    for item in readings:
        score = 10
        factors = ["Baseline risk: 10 points."]
        if item.urgent_orders:
            points = min(30, item.urgent_orders * 8)
            score += points
            factors.append(f"{item.urgent_orders} urgent order(s) require priority planning (+{points}).")
        if item.available_capacity_units is not None and item.urgent_units > item.available_capacity_units:
            gap = item.urgent_units - item.available_capacity_units
            points = min(50, round(gap / max(1, item.urgent_units) * 50))
            score += points
            factors.append(
                f"Urgent demand exceeds available capacity by {gap} units "
                f"({item.urgent_units} needed vs {item.available_capacity_units} available, +{points})."
            )
        if item.nearest_due_days is not None and item.nearest_due_days <= 2:
            score += 10
            if item.nearest_due_days < 0:
                factors.append(f"Nearest urgent due date is overdue by {abs(item.nearest_due_days)} day(s) (+10).")
            elif item.nearest_due_days == 0:
                factors.append("Nearest urgent due date is today (+10).")
            else:
                factors.append(f"Nearest urgent due date is in {item.nearest_due_days} day(s) (+10).")
        scored.append((_clamp(score), item, factors))

    score, record, factors = max(scored, key=lambda row: row[0])
    recommendation = _recommendation(
        RiskCategory.CUSTOMER_DEMAND,
        "Re-plan capacity for urgent customer orders",
        "Confirm order priorities, reserve a controlled production window, and verify material availability.",
        "Improve on-time fulfillment without destabilizing the rest of the production plan.",
        score,
        "Planning",
    )
    risk = _build_risk(
        RiskCategory.CUSTOMER_DEMAND,
        "Changing customer demand and urgent orders",
        score,
        record.production_line,
        factors,
        (
            "Urgent demand beyond available capacity or a near due date may put delivery commitments at risk."
            if record.available_capacity_units is not None
            else "Urgent orders or due dates may put delivery commitments at risk; capacity is unknown, so no capacity-shortfall score was applied."
        ),
        recommendation,
    )
    risk.demand_details = DemandRiskDetails(
        urgent_orders=record.urgent_orders,
        urgent_units=record.urgent_units,
        nearest_due_days=record.nearest_due_days,
        available_capacity_units=record.available_capacity_units,
    )
    return risk


def analyze(request: AnalysisRequest) -> AnalysisResponse:
    source = "demo" if request.uses_demo_data else "submitted"
    if request.uses_demo_data:
        from app.sample_data import demo_request

        request = demo_request()

    risks: list[RiskResult] = []
    if request.machines:
        risks.append(_machine_risk(request.machines))
    if request.materials:
        risks.append(_material_risk(request.materials))
    if request.quality:
        risks.append(_quality_risk(request.quality))
    if request.workforce:
        risks.append(_workforce_risk(request.workforce))
    if request.demand:
        risks.append(_demand_risk(request.demand))

    anomaly_detection = (
        _machine_anomalies(request.machines)
        if request.machines
        else AnomalyDetectionResult(
            method="scikit-learn IsolationForest",
            applied=False,
            observations=0,
            anomaly_count=0,
            anomalies=[],
            note="No machine readings were supplied; anomaly detection was not run.",
        )
    )
    counts = {level: sum(risk.level == level for risk in risks) for level in ("Low", "Medium", "High", "Critical")}
    recommendations = [item for risk in risks for item in risk.recommendations]
    for risk in risks:
        risk.input_source = source
        for recommendation in risk.recommendations:
            recommendation.input_source = source
    return AnalysisResponse(
        analysis_id=str(uuid4()),
        generated_at=datetime.now(timezone.utc).isoformat(),
        input_source=source,
        scoring_method=SCORING_METHOD,
        model_notice=MODEL_NOTICE,
        risks=risks,
        recommendations=recommendations,
        anomaly_detection=anomaly_detection,
        summary=AnalysisSummary(total_risks=len(risks), by_level=counts),
    )
