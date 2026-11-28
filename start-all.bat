@echo off
echo Starting Clinical QA Backend...
start "ClinicalQA-Backend" /MIN cmd /c "cd /d C:\Users\sanja\OneDrive\Desktop\clinic-final\backend && set DB_USERNAME=root && set DB_PASSWORD=Sanjana@89989 && set AI_ENABLED=false && set UPLOAD_DIR=./uploads && set CSV_DIRECTORY=./dataset/csv && set CORS_ORIGINS=http://localhost:5173,http://localhost:3000 && java -jar target\clinical-qa-backend-1.0.0.jar --spring.datasource.username=root --spring.datasource.password=Sanjana@89989 2>&1 | tee backend.log"

echo Waiting 20 seconds for backend to start...
timeout /t 20 /nobreak >nul

echo Starting Vite Frontend...
start "ClinicalQA-Frontend" /MIN cmd /c "cd /d C:\Users\sanja\OneDrive\Desktop\clinic-final\frontend && "C:\Program Files\nodejs\node.exe" node_modules\vite\bin\vite.js 2>&1 | tee vite.log"

echo.
echo Both servers starting:
echo   Backend : http://localhost:8080
echo   Frontend: http://localhost:5173
echo.
echo Check open windows titled ClinicalQA-Backend and ClinicalQA-Frontend
pause
