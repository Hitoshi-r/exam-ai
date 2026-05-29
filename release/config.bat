@echo off
rem Local configuration for Exam AI.
rem Edit this file on each computer before running the scripts.

set SERVER_PORT=8080

set MYSQL_HOST=localhost
set MYSQL_PORT=3306
set MYSQL_DATABASE=exam_ai
set MYSQL_USER=root
set MYSQL_PASSWORD=root

set REDIS_HOST=localhost
set REDIS_PORT=6379

set OCR_URL=http://127.0.0.1:5001/ocr
set UPLOAD_DIR=%~dp0upload

rem Optional. Fill this to enable AI features.
set DEEPSEEK_API_KEY=

rem Change this before sharing a real deployment.
set JWT_SECRET=exam-ai-secret-key-must-be-long-enough-2026
