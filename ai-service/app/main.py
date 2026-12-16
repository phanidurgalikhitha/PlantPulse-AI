from contextlib import asynccontextmanager
from typing import Annotated

from fastapi import FastAPI, Query
from fastapi.middleware.cors import CORSMiddleware

from app.models import AnalysisRequest, AnalysisResponse, CorrectiveRecommendation, RiskCategory, RiskResult
from app.scoring import analyze


@asynccontextmanager
async def lifespan(app: FastAPI):
    app.state.latest_analysis = analyze(AnalysisRequest())
    yield


app = FastAPI(
    title="PlantPulse AI Risk Analysis Service",
    description=(
        "Explainable manufacturing disruption risk scoring and batch anomaly detection. "
        "Rule-based scores are not trained ML predictions."
    ),
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=[
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://localhost:8080",
        "http://127.0.0.1:8080",
    ],
    allow_credentials=False,
    allow_methods=["GET", "POST", "OPTIONS"],
    allow_headers=["*"],
)


@app.get("/health", tags=["Health"])
def health() -> dict[str, str]:
    return {
        "status": "ok",
        "service": "PlantPulse AI risk analysis",
        "risk_scoring": "rule-based",
        "anomaly_detection": "scikit-learn IsolationForest when enough machine records are supplied",
    }


@app.post("/api/analyze", response_model=AnalysisResponse, response_model_exclude_none=True, tags=["Analysis"])
def analyze_data(request: AnalysisRequest) -> AnalysisResponse:
    result = analyze(request)
    app.state.latest_analysis = result
    return result


@app.get("/api/risks", response_model=list[RiskResult], response_model_exclude_none=True, tags=["Risks"])
def get_risks(
    category: Annotated[RiskCategory | None, Query(description="Optional exact risk category filter")] = None,
    level: Annotated[str | None, Query(pattern="^(Low|Medium|High|Critical)$")] = None,
) -> list[RiskResult]:
    risks = app.state.latest_analysis.risks
    return [
        risk for risk in risks
        if (category is None or risk.category == category)
        and (level is None or risk.level == level)
    ]


@app.get("/api/recommendations", response_model=list[CorrectiveRecommendation], tags=["Recommendations"])
def get_recommendations(
    category: Annotated[RiskCategory | None, Query(description="Optional exact risk category filter")] = None,
    priority: Annotated[str | None, Query(pattern="^(Low|Medium|High|Critical)$")] = None,
) -> list[CorrectiveRecommendation]:
    recommendations = app.state.latest_analysis.recommendations
    return [
        item for item in recommendations
        if (category is None or item.category == category)
        and (priority is None or item.priority == priority)
    ]
