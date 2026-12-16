from __future__ import annotations

from enum import Enum
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator


class RiskCategory(str, Enum):
    MACHINE_DOWNTIME = "Machine downtime"
    MATERIAL_SHORTAGES = "Material shortages"
    QUALITY_DEVIATIONS = "Quality deviations"
    WORKFORCE_SHORTAGES = "Workforce shortages"
    CUSTOMER_DEMAND = "Changing customer demand"


class MachineReading(BaseModel):
    model_config = ConfigDict(extra="forbid")

    machine_id: str = Field(min_length=1, max_length=80)
    production_line: str = Field(min_length=1, max_length=120)
    status: Literal["Operational", "Warning", "Critical", "Maintenance"] | None = None
    temperature_c: float | None = Field(default=None, ge=0, le=300)
    vibration_mm_s: float | None = Field(default=None, ge=0, le=100)
    downtime_hours: float | None = Field(default=None, ge=0, le=168)

    @model_validator(mode="after")
    def require_signal(self) -> "MachineReading":
        if all(value is None for value in (self.status, self.temperature_c, self.vibration_mm_s, self.downtime_hours)):
            raise ValueError("Provide machine status or at least one sensor/downtime reading.")
        return self


class MaterialReading(BaseModel):
    model_config = ConfigDict(extra="forbid")

    material_name: str = Field(min_length=1, max_length=120)
    production_line: str = Field(default="Plant-wide", max_length=120)
    quantity: float = Field(ge=0)
    reorder_level: float = Field(ge=0)
    lead_time_days: int = Field(default=0, ge=0, le=365)
    delay_days: int = Field(default=0, ge=0, le=365)
    delivery_delayed: bool = False


class QualityReading(BaseModel):
    model_config = ConfigDict(extra="forbid")

    production_line: str = Field(min_length=1, max_length=120)
    pass_rate: float = Field(ge=0, le=100)
    rejected_units: int = Field(default=0, ge=0, le=1_000_000)


class WorkforceReading(BaseModel):
    model_config = ConfigDict(extra="forbid")

    production_line: str = Field(min_length=1, max_length=120)
    required_operators: int = Field(gt=0, le=10_000)
    available_operators: int = Field(ge=0, le=10_000)


class DemandReading(BaseModel):
    model_config = ConfigDict(extra="forbid")

    production_line: str = Field(default="Plant-wide", max_length=120)
    urgent_orders: int = Field(default=0, ge=0, le=1_000_000)
    urgent_units: int = Field(default=0, ge=0, le=10_000_000)
    available_capacity_units: int | None = Field(default=None, ge=0, le=10_000_000)
    nearest_due_days: int | None = None


class AnalysisRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    machines: list[MachineReading] | None = Field(default=None, max_length=500)
    materials: list[MaterialReading] | None = Field(default=None, max_length=500)
    quality: list[QualityReading] | None = Field(default=None, max_length=500)
    workforce: list[WorkforceReading] | None = Field(default=None, max_length=500)
    demand: list[DemandReading] | None = Field(default=None, max_length=500)

    @model_validator(mode="after")
    def require_data_when_sections_are_explicit(self) -> "AnalysisRequest":
        sections = (self.machines, self.materials, self.quality, self.workforce, self.demand)
        if any(section is not None for section in sections) and not any(section for section in sections):
            raise ValueError("Provide at least one record in a category, or send an empty object to analyze demo data.")
        return self

    @property
    def uses_demo_data(self) -> bool:
        return all(section is None for section in (self.machines, self.materials, self.quality, self.workforce, self.demand))


class CorrectiveRecommendation(BaseModel):
    category: RiskCategory
    input_source: Literal["demo", "submitted"] = "submitted"
    title: str
    reason: str
    expected_benefit: str
    priority: Literal["Low", "Medium", "High", "Critical"]
    responsible_team: str


class DemandRiskDetails(BaseModel):
    urgent_orders: int = Field(ge=0)
    urgent_units: int = Field(ge=0)
    nearest_due_days: int | None = None
    available_capacity_units: int | None = Field(default=None, ge=0, le=10_000_000)


class RiskResult(BaseModel):
    risk_id: str
    category: RiskCategory
    input_source: Literal["demo", "submitted"] = "submitted"
    title: str
    score: int = Field(ge=0, le=100)
    level: Literal["Low", "Medium", "High", "Critical"]
    affected_line: str
    contributing_factors: list[str]
    business_impact: str
    recommendations: list[CorrectiveRecommendation]
    demand_details: DemandRiskDetails | None = None


class AnomalyDetectionResult(BaseModel):
    method: str
    applied: bool
    observations: int = Field(ge=0)
    anomaly_count: int = Field(ge=0)
    anomalies: list[dict[str, str | bool]]
    note: str


class AnalysisSummary(BaseModel):
    total_risks: int
    by_level: dict[str, int]


class AnalysisResponse(BaseModel):
    analysis_id: str
    generated_at: str
    input_source: Literal["demo", "submitted"]
    scoring_method: str
    model_notice: str
    risks: list[RiskResult]
    recommendations: list[CorrectiveRecommendation]
    anomaly_detection: AnomalyDetectionResult
    summary: AnalysisSummary
