# PlantPulse AI Service

FastAPI service for explainable manufacturing disruption risk analysis. Risk scores are produced by explicit, inspectable rules; they are not trained machine-learning predictions. The optional scikit-learn `IsolationForest` runs unsupervised on the machine readings in one request batch and is not trained on historical plant data.

The service has no direct database connection and never needs database credentials. Send selected data to `POST /api/analyze` from an authorized application. An empty JSON object uses clearly labeled synthetic demo data. The latest result is held in memory and resets when the process restarts.

## Windows setup

Open Command Prompt in the repository root:

```cmd
cd ai-service
py -m venv .venv
.venv\Scripts\activate
python -m pip install --upgrade pip
pip install -r requirements.txt
```

If `py` is not available, use `python -m venv .venv`.

## Start the service

With the virtual environment activated:

```cmd
uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
```

API: `http://localhost:8000`
Interactive documentation: `http://localhost:8000/docs`
OpenAPI schema: `http://localhost:8000/openapi.json`

## Endpoints

- `GET /health` — service status and model disclosure
- `POST /api/analyze` — analyze supplied records or demo data
- `GET /api/risks` — most recent analysis risks; supports `category` and `level` filters
- `GET /api/recommendations` — recommendations from the most recent analysis; supports `category` and `priority` filters

Example PowerShell request using the built-in synthetic dataset:

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8000/api/analyze `
  -ContentType 'application/json' `
  -Body '{}'
```

Example request with submitted machine measurements:

```powershell
$body = @{
  machines = @(
    @{
      machine_id = 'MC-101'
      production_line = 'Precision machining · LN-02'
      status = 'Warning'
      temperature_c = 82
      vibration_mm_s = 4.8
      downtime_hours = 1.8
    }
  )
} | ConvertTo-Json -Depth 5

Invoke-RestMethod -Method Post `
  -Uri http://localhost:8000/api/analyze `
  -ContentType 'application/json' `
  -Body $body
```

The request supports optional `machines`, `materials`, `quality`, `workforce`, and `demand` arrays. You may submit one or several categories; omitted categories are not filled with demo records. Values are validated and invalid requests return HTTP 422.

## Risk scoring rules

Scores are clamped to 0–100 and converted to levels as follows: Low 0–24, Medium 25–49, High 50–74, Critical 75–100. The response includes the contributing measurements and points for each signal. Category rules cover equipment temperature/vibration/downtime/status; stock vs. reorder level/supplier delay/lead time; quality pass rate/rejected units; staffing gaps; and urgent demand vs. available capacity/due date.

When at least four machine sensor records are available, Isolation Forest runs on that submitted batch. Missing sensor columns are imputed to the batch median. Anomaly flags are returned as supplementary observations and do not alter rule-based scores.

## CORS and integration

CORS allows the Vite frontend (`localhost` and `127.0.0.1:5173`) and Spring Boot backend (`localhost` and `127.0.0.1:8080`). For application integration, have Spring Boot call this service over its configured API client and pass only required manufacturing fields. Do not connect this service directly to MySQL or send database credentials.

## Tests

```cmd
pytest
```
