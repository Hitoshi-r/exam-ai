@echo off
cd /d "%~dp0"

echo Starting optional OCR service...
echo OCR endpoint: http://127.0.0.1:5001/ocr
echo.

cd /d "%~dp0python-ocr"
if not exist .venv (
  python -m venv .venv
)
call .venv\Scripts\activate.bat
pip install -r requirements.txt
python ocr_server.py
