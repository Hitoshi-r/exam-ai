@echo off
setlocal
cd /d "%~dp0"
call config.bat

echo Building frontend...
cd /d "%~dp0exam-ai-web"
if not exist node_modules npm install
call npm run build
if errorlevel 1 exit /b 1

echo.
echo Copying frontend build into backend static resources...
if exist "%~dp0exam-ai-server\src\main\resources\static" rmdir /s /q "%~dp0exam-ai-server\src\main\resources\static"
mkdir "%~dp0exam-ai-server\src\main\resources\static"
xcopy "%~dp0exam-ai-web\dist\*" "%~dp0exam-ai-server\src\main\resources\static\" /e /i /y

echo.
echo Building backend jar...
cd /d "%~dp0exam-ai-server"
call .\mvnw.cmd clean package -DskipTests
if errorlevel 1 exit /b 1

echo.
echo Preparing release folder...
if not exist "%~dp0release" mkdir "%~dp0release"
copy /y "%~dp0exam-ai-server\target\exam-ai-server-0.0.1-SNAPSHOT.jar" "%~dp0release\exam-ai-server-0.0.1-SNAPSHOT.jar"
copy /y "%~dp0config.bat" "%~dp0release\config.bat"
copy /y "%~dp0release-start.bat" "%~dp0release\start.bat"

echo.
echo Release is ready in "%~dp0release".
pause
