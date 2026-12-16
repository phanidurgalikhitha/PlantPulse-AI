# PlantPulse AI Backend

Java 25 (LTS) / Spring Boot Maven backend for PlantPulse AI.

## Demo mode

By default, the application uses an in-memory H2 database and seeds realistic synthetic manufacturing data at startup.

```cmd
cd backend
mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080/api`.

## MySQL mode

Create the MySQL database, then set environment variables before starting the application. Passwords must not be committed.

```cmd
set DB_URL=jdbc:mysql://localhost:3306/plantpulse?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
set DB_USERNAME=plantpulse
set DB_PASSWORD=your_password
set DB_DRIVER=com.mysql.cj.jdbc.Driver
set DDL_AUTO=update
mvnw.cmd spring-boot:run
```

The server CORS configuration allows Vite at `http://localhost:5173` and `http://127.0.0.1:5173`.

## Main endpoints

- `GET /api/dashboard`
- `GET /api/overview`
- `GET /api/machines`
- `GET /api/production`
- `GET /api/production-lines`
- `GET /api/risks`
- `POST /api/risks/calculate`
- `GET /api/alerts`
- `POST /api/alerts`
- `PATCH /api/alerts/{externalId}`
- `PATCH /api/alerts/{externalId}/resolve`
- `GET /api/recommendations`
- `POST /api/recommendations/generate`
- `GET /api/materials`
- `GET /api/quality`

Risk scores are generated transparently from inventory, vibration, temperature, downtime, quality, workforce, and urgent-order inputs. They are rule-based synthetic results, not trained AI predictions.
