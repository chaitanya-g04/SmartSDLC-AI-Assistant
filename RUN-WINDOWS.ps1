$ErrorActionPreference = "Stop"
Write-Host "Starting SmartSDLC backend and frontend in separate terminals." -ForegroundColor Cyan
Write-Host "Terminal 1: cd backend; mvn spring-boot:run"
Write-Host "Terminal 2: cd frontend; npm install; npm run dev"
Write-Host "Then open http://localhost:5173"
