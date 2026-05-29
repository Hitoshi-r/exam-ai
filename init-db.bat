@echo off
setlocal
cd /d "%~dp0"
call config.bat

echo Initializing MySQL database "%MYSQL_DATABASE%" on %MYSQL_HOST%:%MYSQL_PORT% ...
echo If MySQL asks for a password, enter MYSQL_PASSWORD from config.bat.

mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% < "%~dp0exam-ai-server\src\main\resources\sql\schema.sql"

if errorlevel 1 (
  echo.
  echo Database initialization failed.
  echo Check that MySQL is running and config.bat is correct.
  pause
  exit /b 1
)

echo.
echo Database is ready.
pause
