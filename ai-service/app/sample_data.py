from app.models import (
    AnalysisRequest,
    DemandReading,
    MachineReading,
    MaterialReading,
    QualityReading,
    WorkforceReading,
)


def demo_request() -> AnalysisRequest:
    return AnalysisRequest(
        machines=[
            MachineReading(
                machine_id="MC-101",
                production_line="Precision machining · LN-02",
                status="Warning",
                temperature_c=82,
                vibration_mm_s=4.8,
                downtime_hours=1.8,
            ),
            MachineReading(
                machine_id="MC-102",
                production_line="Assembly line A · LN-01",
                status="Operational",
                temperature_c=68,
                vibration_mm_s=2.1,
                downtime_hours=0.4,
            ),
            MachineReading(
                machine_id="MC-103",
                production_line="Packaging line C · LN-03",
                status="Operational",
                temperature_c=64,
                vibration_mm_s=1.7,
                downtime_hours=0.2,
            ),
            MachineReading(
                machine_id="MC-104",
                production_line="Casting & finishing · LN-04",
                status="Critical",
                temperature_c=96,
                vibration_mm_s=7.2,
                downtime_hours=3.6,
            ),
            MachineReading(
                machine_id="MC-105",
                production_line="Quality inspection · LN-05",
                status="Maintenance",
                downtime_hours=2.0,
            ),
        ],
        materials=[
            MaterialReading(
                material_name="Copper alloy",
                production_line="Assembly line A · LN-01",
                quantity=210,
                reorder_level=300,
                lead_time_days=4,
                delay_days=2,
                delivery_delayed=True,
            ),
            MaterialReading(
                material_name="Precision steel",
                production_line="Precision machining · LN-02",
                quantity=980,
                reorder_level=500,
                lead_time_days=3,
            ),
        ],
        quality=[
            QualityReading(production_line="Assembly line A · LN-01", pass_rate=98.4, rejected_units=12),
            QualityReading(production_line="Precision machining · LN-02", pass_rate=97.8, rejected_units=18),
            QualityReading(production_line="Packaging line C · LN-03", pass_rate=98.9, rejected_units=7),
            QualityReading(production_line="Casting & finishing · LN-04", pass_rate=96.1, rejected_units=29),
        ],
        workforce=[
            WorkforceReading(production_line="Assembly line A · LN-01", required_operators=12, available_operators=12),
            WorkforceReading(production_line="Precision machining · LN-02", required_operators=8, available_operators=7),
            WorkforceReading(production_line="Packaging line C · LN-03", required_operators=10, available_operators=8),
            WorkforceReading(production_line="Casting & finishing · LN-04", required_operators=9, available_operators=7),
        ],
        demand=[
            DemandReading(
                production_line="Assembly line A · LN-01",
                urgent_orders=2,
                urgent_units=340,
                available_capacity_units=220,
                nearest_due_days=2,
            ),
        ],
    )
