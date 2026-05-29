@echo off
cd /d "%~dp0exam-ai-web"
if not exist node_modules (
  npm install
  if errorlevel 1 (
    echo npm install failed.
    pause
    exit /b 1
  )
)
npm run dev -- --host 127.0.0.1
pause
