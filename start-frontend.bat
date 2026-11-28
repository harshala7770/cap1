@echo off
echo ========================================
echo Clinical QA - Start Frontend
echo ========================================
echo.
echo Starting Vite dev server on port 5173...
echo Backend must be running on http://localhost:8080
echo.

cd /d "%~dp0frontend"
npm run dev
