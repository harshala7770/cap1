@echo off
cd /d C:\Users\sanja\OneDrive\Desktop\clinic-final\backend
set DB_USERNAME=root
set DB_PASSWORD=Sanjana@89989
set AI_ENABLED=false
set UPLOAD_DIR=./uploads
set CSV_DIRECTORY=./dataset/csv
set CORS_ORIGINS=http://localhost:5173,http://localhost:3000
java -jar target\clinical-qa-backend-1.0.0.jar
pause
