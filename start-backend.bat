@echo off
echo ========================================
echo Clinical QA - Start Backend
echo ========================================
echo.
echo Setting JAVA_HOME to JDK 17...
set JAVA_HOME=C:\Program Files\Java\jdk-17

echo Starting Spring Boot on port 8080...
echo Make sure MySQL is running and DB_PASSWORD is set.
echo.
echo Usage: start-backend.bat [DB_PASSWORD]
echo.

set DB_PASSWORD=%1
if "%DB_PASSWORD%"=="" (
  echo No DB_PASSWORD provided. Using empty password.
  set DB_PASSWORD=
)

set MAVEN_HOME=C:\Users\sanja\apache-maven-3.9.6

cd /d "%~dp0backend"
"%MAVEN_HOME%\bin\mvn.cmd" spring-boot:run -Dspring-boot.run.jvmArguments="-DDB_PASSWORD=%DB_PASSWORD%"
