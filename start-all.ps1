param(
    [string]$DbUser = $env:DB_USER,
    [string]$DbPassword = $env:DB_PASSWORD
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

if ([string]::IsNullOrWhiteSpace($DbUser)) { $DbUser = "root" }
if ([string]::IsNullOrWhiteSpace($DbPassword)) {
    $sec = Read-Host "Enter MySQL password for '$DbUser'" -AsSecureString
    $DbPassword = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
    )
}

Write-Host "Starting Eureka Service Registry (8761)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\backend\service-registry'; mvn spring-boot:run"
Start-Sleep -Seconds 10

$services = @(
    @{ Name = "auth-service"; Port = 8084; NeedsDb = $true },
    @{ Name = "customer-service"; Port = 8081; NeedsDb = $true },
    @{ Name = "loan-service"; Port = 8082; NeedsDb = $true },
    @{ Name = "emi-service"; Port = 8083; NeedsDb = $true },
    @{ Name = "api-gateway"; Port = 8080; NeedsDb = $false }
)

foreach ($svc in $services) {
    Write-Host "Starting $($svc.Name) ($($svc.Port))..." -ForegroundColor Cyan
    if ($svc.NeedsDb) {
        Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$env:DB_USER='$DbUser'; `$env:DB_PASSWORD='$DbPassword'; cd '$root\backend\$($svc.Name)'; mvn spring-boot:run"
    } else {
        Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\backend\$($svc.Name)'; mvn spring-boot:run"
    }
}

Write-Host "Starting Angular UI (4200)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\frontend\angular-app'; npm start"

Write-Host ""
Write-Host "FinServe launch initiated!" -ForegroundColor Green
Write-Host "  Angular UI      : http://localhost:4200"
Write-Host "  API Gateway     : http://localhost:8080"
Write-Host "  Eureka Dashboard: http://localhost:8761"
