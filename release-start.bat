@echo off
cd /d "%~dp0"
if exist config.bat call config.bat
if "%SERVER_PORT%"=="" set SERVER_PORT=8080

echo Starting Exam AI release jar...
echo Open http://127.0.0.1:%SERVER_PORT% after startup.
echo.

java -jar exam-ai-server-0.0.1-SNAPSHOT.jar
pause
