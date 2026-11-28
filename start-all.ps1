$ErrorActionPreference = "Stop"

# ============================================================
#  ResolveNow — Startup Script
#  Requirements: Java (Spring Boot) + PostgreSQL installed
#  No Docker required.
# ============================================================

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  ResolveNow Microservices Launcher" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# ----------------------------------------------------------
# Step 1: Load .env file
# ----------------------------------------------------------
$envFile = Join-Path $PSScriptRoot ".env"
if (-not (Test-Path $envFile)) {
    Write-Host "[ERROR] .env file not found at: $envFile" -ForegroundColor Red
    Write-Host "  Create a .env file based on the README and try again." -ForegroundColor Yellow
    exit 1
}

Write-Host "[1/4] Loading configuration from .env ..." -ForegroundColor Gray
Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    # Skip blank lines and comments
    if ($line -and -not $line.StartsWith("#")) {
        $parts = $line -split "=", 2
        if ($parts.Length -eq 2) {
            $key   = $parts[0].Trim()
            $value = $parts[1].Trim()
            [System.Environment]::SetEnvironmentVariable($key, $value, "Process")
        }
    }
}

$DB_HOST     = if ($env:DB_HOST)     { $env:DB_HOST }     else { "localhost" }
$DB_PORT     = if ($env:DB_PORT)     { $env:DB_PORT }     else { "5432" }
$DB_NAME     = if ($env:DB_NAME)     { $env:DB_NAME }     else { "soa_project" }
$DB_USERNAME = if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "postgres" }
$DB_PASSWORD = if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { "postgres" }

Write-Host "   DB Host     : $DB_HOST`:$DB_PORT" -ForegroundColor DarkGray
Write-Host "   DB Name     : $DB_NAME" -ForegroundColor DarkGray
Write-Host "   DB User     : $DB_USERNAME" -ForegroundColor DarkGray
Write-Host ""

# ----------------------------------------------------------
# Step 2: Auto-create the database if it doesn't exist
# ----------------------------------------------------------
Write-Host "[2/4] Checking database '$DB_NAME' ..." -ForegroundColor Gray

# Find psql.exe on PATH or common install locations
$psqlCmd = $null
$psqlCandidates = @(
    "psql",
    "C:\Program Files\PostgreSQL\17\bin\psql.exe",
    "C:\Program Files\PostgreSQL\16\bin\psql.exe",
    "C:\Program Files\PostgreSQL\15\bin\psql.exe",
    "C:\Program Files\PostgreSQL\14\bin\psql.exe",
    "C:\Program Files\PostgreSQL\13\bin\psql.exe"
)
foreach ($candidate in $psqlCandidates) {
    if (Get-Command $candidate -ErrorAction SilentlyContinue) {
        $psqlCmd = $candidate
        break
    }
    if (Test-Path $candidate) {
        $psqlCmd = $candidate
        break
    }
}

if ($null -eq $psqlCmd) {
    Write-Host "   [WARN] psql not found — skipping auto-create." -ForegroundColor Yellow
    Write-Host "          Make sure '$DB_NAME' database exists in PostgreSQL." -ForegroundColor Yellow
} else {
    # Set password via environment so psql doesn't prompt
    $env:PGPASSWORD = $DB_PASSWORD

    # Check if the database exists
    $dbExists = & $psqlCmd -h $DB_HOST -p $DB_PORT -U $DB_USERNAME -d postgres `
        -tAc "SELECT 1 FROM pg_database WHERE datname='$DB_NAME';" 2>$null

    if ($dbExists -eq "1") {
        Write-Host "   Database '$DB_NAME' already exists. Skipping creation." -ForegroundColor Green
    } else {
        Write-Host "   Database '$DB_NAME' not found. Creating it now ..." -ForegroundColor Yellow
        & $psqlCmd -h $DB_HOST -p $DB_PORT -U $DB_USERNAME -d postgres `
            -c "CREATE DATABASE $DB_NAME;" 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-Host "   Database '$DB_NAME' created successfully!" -ForegroundColor Green
        } else {
            Write-Host "[ERROR] Failed to create database. Check your DB_USERNAME / DB_PASSWORD in .env" -ForegroundColor Red
            exit 1
        }
    }

    # Clean up password from environment
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}

Write-Host ""

# ----------------------------------------------------------
# Step 3: Export DB env vars for all child Spring Boot processes
# ----------------------------------------------------------
Write-Host "[3/4] Setting environment variables for services ..." -ForegroundColor Gray
$env:DB_HOST     = $DB_HOST
$env:DB_PORT     = $DB_PORT
$env:DB_NAME     = $DB_NAME
$env:DB_USERNAME = $DB_USERNAME
$env:DB_PASSWORD = $DB_PASSWORD
if ($env:JWT_SECRET) {
    # already set from .env
} else {
    $env:JWT_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
}

# Helper: pass env vars into a new PowerShell window
function Start-Service($label, $dir) {
    $envBlock = @(
        "`$env:DB_HOST='$DB_HOST'",
        "`$env:DB_PORT='$DB_PORT'",
        "`$env:DB_NAME='$DB_NAME'",
        "`$env:DB_USERNAME='$DB_USERNAME'",
        "`$env:DB_PASSWORD='$DB_PASSWORD'",
        "`$env:JWT_SECRET='$($env:JWT_SECRET)'"
    ) -join "; "

    $fullDir = Join-Path $PSScriptRoot $dir
    $cmd = "$envBlock; cd '$fullDir'; .\mvnw spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd -WindowStyle Normal
    Write-Host "   Started: $label" -ForegroundColor DarkGreen
}

# ----------------------------------------------------------
# Step 4: Start all services
# ----------------------------------------------------------
Write-Host "[4/4] Starting all microservices ..." -ForegroundColor Gray
Write-Host ""

# Eureka must be first — everything else registers with it
Start-Service "Eureka Server"       "backend\eureka-server"
Write-Host "   Waiting 12 seconds for Eureka to be ready..." -ForegroundColor DarkGray
Start-Sleep -Seconds 12

Start-Service "API Gateway"         "backend\api-gateway"
Start-Service "Auth Service"        "backend\auth-service"
Start-Service "Complaint Service"   "backend\complaint-service"
Start-Service "Assignment Service"  "backend\assignment-service"
Start-Service "Notification Service" "backend\notification-service"

Start-Sleep -Seconds 5

# Start Frontend
$frontendDir = Join-Path $PSScriptRoot "frontend"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$frontendDir'; npm run dev" -WindowStyle Normal
Write-Host "   Started: Frontend (React)" -ForegroundColor DarkGreen

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  All services started!" -ForegroundColor Green
Write-Host "  Frontend : http://localhost:5173" -ForegroundColor Green
Write-Host "  API GW   : http://localhost:8080" -ForegroundColor Green
Write-Host "  Eureka   : http://localhost:8761" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "To stop all services, run: .\stop-all.ps1" -ForegroundColor Yellow
