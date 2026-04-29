# Student CRUD (Spring Boot JDBC + PostgreSQL)

This repo contains:
- `backend/`: Spring Boot app using **JdbcTemplate** (no ORM) with CRUD on `students` table
- `frontend/`: simple HTML/CSS/JS UI to call the backend APIs

## Requirements
- Java 17+
- Maven
- PostgreSQL

## Database setup
`backend/src/main/resources/init.sql` creates the `students` table and inserts sample rows.

```bash
export PGPASSWORD=postgres
createdb -h localhost -U postgres student_db
psql -h localhost -U postgres -d student_db -f backend/src/main/resources/init.sql
```

If your Postgres username/password differ, update:
- `backend/src/main/resources/application.properties`

## Run backend
```bash
cd backend
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`.

## Run frontend
Option A: VS Code Live Server (open `frontend/index.html`)

Option B:
```bash
cd frontend
python3 -m http.server 5500
```
Open `http://localhost:5500`.

CORS is enabled in backend (`allowedOriginPatterns("*")`) so the browser can call the API.

## API endpoints
- `POST /students`
- `GET /students`
- `GET /students/{id}`
- `PUT /students/{id}`
- `DELETE /students/{id}`

## Quick cURL
```bash
BASE_URL="http://localhost:8080"

# create
EMAIL="student_$(date +%s)@example.com"
curl -i -X POST "$BASE_URL/students" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Test\",\"email\":\"$EMAIL\",\"course\":\"CS\"}"

# list
curl -i "$BASE_URL/students"
```
