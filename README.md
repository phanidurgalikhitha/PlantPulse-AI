# PlantPulse AI

### Explainable Operations Intelligence for Smarter Manufacturing

PlantPulse AI is a manufacturing operations intelligence platform designed to identify potential production disruptions, assess operational risks, and recommend corrective actions before they significantly affect production.

It brings together five disruption categories in one dashboard, helping plant managers understand operational issues, prioritize risks, and make informed decisions.

## Key Features

- **Machine Risk Monitoring:** Identifies unusual machine readings and downtime risks.
- **Material Risk Intelligence:** Evaluates material availability against reorder levels.
- **Quality Risk Analysis:** Identifies quality deviations using production quality records.
- **Workforce Risk Analysis:** Evaluates workforce availability and coverage.
- **Customer Demand Intelligence:** Highlights urgent customer orders and delivery priorities.
- **Risk Prioritization:** Assigns risk scores and severity levels.
- **Explainable Analysis:** Displays contributing factors and reasons behind risk scores.
- **Recommendations:** Provides corrective actions based on identified risks.
- **Alerts and Escalations:** Supports alert assignment and status management.
- **Reports and Dashboard:** Presents operational metrics and risk summaries.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, JavaScript, Tailwind CSS |
| Charts and Icons | Recharts, Lucide React |
| Backend | Java 25 (LTS), Spring Boot, Spring Data JPA |
| Database | MySQL |
| AI Service | Python, FastAPI, scikit-learn |
| Testing | JUnit, pytest |
| Version Control | Git and GitHub |

## Architecture

```mermaid
flowchart TD
    A[Plant Manager] --> B[React Frontend]
    B --> C[Spring Boot Backend]
    C --> D[(MySQL Database)]
    C --> E[Python FastAPI AI Service]
    E --> F[Risk Scoring and Analysis]
    F --> C
    C --> B
    B --> G[Dashboard, Alerts and Recommendations]
```

## Risk Analysis

PlantPulse AI evaluates five major operational risk categories:

1. Machine downtime
2. Material shortages
3. Quality deviations
4. Workforce constraints
5. Customer demand priorities

The AI service currently uses transparent, rule-based scoring. Scores are accompanied by contributing factors and recommendations. They should be understood as decision-support indicators, not guaranteed predictions from a trained machine-learning model.

## Project Structure

```text
PlantPulse-AI/
├── frontend/
│   ├── src/
│   └── package.json
├── backend/
│   ├── src/
│   └── pom.xml
├── ai-service/
│   ├── app/
│   ├── tests/
│   └── requirements.txt
└── README.md
```

## Running the Project Locally

The three services run separately.

### 1. AI Service

```powershell
cd ai-service
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

Health endpoint:

`http://127.0.0.1:8000/health`

### 2. Spring Boot Backend

Configure the MySQL database and environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Then run:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend dashboard endpoint:

`http://localhost:8080/api/dashboard`

### 3. React Frontend

```powershell
cd frontend
npm install
npm run dev
```

Open:

`http://localhost:5173`

Ensure MySQL, the AI service, and the backend are running before testing the complete live integration.

## Testing

### Backend

```powershell
cd backend
.\mvnw.cmd test
```

### AI Service

```powershell
cd ai-service
python -m pytest -v
```

### Frontend Production Build

```powershell
cd frontend
npm run build
```

## Current Validation

The project has passed the following automated checks:

- 15 Spring Boot tests
- 11 Python AI service tests
- Frontend production build
- Live integration of all five risk categories

The project uses demonstration data for certain dashboard and monitoring visualizations. These should not be interpreted as readings from connected factory equipment.

## Future Improvements

- Real-time IoT sensor integration
- Historical trend analysis
- Trained machine-learning models using validated production data
- Production capacity and delivery-delay integration
- Advanced root-cause analysis
- Role-based access control
- Automated notifications and escalation workflows

## Repository

GitHub: [https://github.com/phanidurgalikhitha/PlantPulse-AI](https://github.com/phanidurgalikhitha/PlantPulse-AI)

---

**PlantPulse AI — Turning Manufacturing Data into Actionable Intelligence.**