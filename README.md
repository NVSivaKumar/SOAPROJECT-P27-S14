# ResolveNow — SOA Project

A microservices-based complaint management system built with Spring Boot, PostgreSQL, and React.

---

## Requirements

| Tool | Notes |
|------|-------|
| **Java 17+** | Spring Boot runs on Java |
| **Maven** (via `mvnw`) | Bundled in each service — no install needed |
| **PostgreSQL** | Must be installed and running locally |
| **Node.js + npm** | For the React frontend |

> ✅ No Docker required.

---

## Quick Start (for anyone who receives this project)

### Step 1 — Set your PostgreSQL password

Open the [`.env`](./.env) file in the root folder and change **only** this one line:

```env
DB_PASSWORD=your_postgres_password_here
```

All services read from this single file. You never need to touch any `application.yml`.

### Step 2 — Run the project

Open PowerShell in the project root and run:

```powershell
.\start-all.ps1
```

The script will:
1. Read your `.env` credentials
2. **Auto-create the `soa_project` database** if it doesn't exist
3. Start all Spring Boot microservices (Eureka → Gateway → Services)
4. Start the React frontend

### Step 3 — Open the app

| Service | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| API Gateway | http://localhost:8080 |
| Eureka Dashboard | http://localhost:8761 |
| Auth Swagger UI | http://localhost:8081/swagger-ui.html |
| Complaint Swagger | http://localhost:8082/swagger-ui.html |
| Assignment Swagger | http://localhost:8083/swagger-ui.html |
| Notification Swagger | http://localhost:8084/swagger-ui.html |

---

## Stopping Services

```powershell
.\stop-all.ps1
```

---

## Architecture

```
Frontend (React + Vite)
        │
        ▼
  API Gateway :8080
        │
  ┌─────┼──────────────────────────┐
  ▼     ▼          ▼               ▼
Auth  Complaint  Assignment  Notification
:8081  :8082      :8083        :8084
  │     │          │               │
  └─────┴──────────┴───────────────┘
              │
         PostgreSQL
       soa_project (single DB)
```

All services share **one database** (`soa_project`). Tables are managed automatically by Hibernate (`ddl-auto: update`).

---

## Configuration Reference (`.env`)

```env
DB_HOST=localhost        # PostgreSQL host
DB_PORT=5432             # PostgreSQL port
DB_NAME=soa_project      # Database name (auto-created if missing)
DB_USERNAME=postgres     # PostgreSQL user
DB_PASSWORD=postgres     # ← CHANGE THIS to your password
JWT_SECRET=...           # JWT signing key (leave as-is)
```

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `Connection refused` on startup | Make sure PostgreSQL is running |
| `password authentication failed` | Update `DB_PASSWORD` in `.env` |
| Database not found error | Re-run `start-all.ps1` — it auto-creates the DB |
| Port already in use | Run `.\stop-all.ps1` first, then restart |
| `psql` not found warning | Add PostgreSQL `bin` folder to your system PATH |
