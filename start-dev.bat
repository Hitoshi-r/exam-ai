@echo off
cd /d "%~dp0"
call config.bat

echo Starting Exam AI backend and frontend...
echo Backend:  http://127.0.0.1:%SERVER_PORT%
echo Frontend: http://127.0.0.1:5173
echo.

start "Exam AI Backend" "%~dp0start-backend.bat"
start "Exam AI Frontend" "%~dp0start-frontend.bat"

echo Started. Open http://127.0.0.1:5173 after both windows finish loading.
echo OCR is optional. Run start-ocr.bat if you need image recognition.
pause
