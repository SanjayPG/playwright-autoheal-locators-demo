@echo off
REM Gemini API Key Test Script

echo ============================================================
echo Gemini API Key Test
echo ============================================================
echo.

REM Extract API key from autoheal.properties
for /f "tokens=2 delims==" %%a in ('findstr "autoheal.ai.api-key" src\main\resources\autoheal.properties') do set API_KEY=%%a

if "%API_KEY%"=="" (
    echo ERROR: Could not find API key in autoheal.properties
    pause
    exit /b 1
)

echo API Key found: %API_KEY:~0,20%...
echo.
echo Testing Gemini API...
echo.

REM Create temporary JSON file
echo {"contents": [{"parts": [{"text": "Say hello"}]}]} > temp-request.json

REM Make the API call
curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "Content-Type: application/json" ^
  -d @temp-request.json ^
  "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-exp:generateContent?key=%API_KEY%"

REM Clean up
del temp-request.json

echo.
echo ============================================================
echo Test Complete
echo ============================================================
echo.
echo Expected: HTTP Status 200 with JSON response
echo.
echo Common errors:
echo   - 400: Invalid API key format or invalid request
echo   - 403: API key valid but not authorized
echo   - 429: Rate limit exceeded
echo.
pause
