@echo off
cd /d "%~dp0exam-ai-server"
call "%~dp0config.bat"
.\mvnw.cmd spring-boot:run
pause
