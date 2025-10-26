@echo off
REM ============================================================================
REM OrangeHRM Playwright AutoHeal Demo - Quick Run Script
REM ============================================================================
REM This script makes it easy to run the OrangeHRM AutoHeal demo tests
REM ============================================================================

setlocal EnableDelayedExpansion

echo.
echo ================================================================================
echo         OrangeHRM Playwright AutoHeal Demo Launcher
echo ================================================================================
echo.

REM Check if GEMINI_API_KEY is set
if "%GEMINI_API_KEY%"=="" (
    echo [WARNING] GEMINI_API_KEY environment variable is not set!
    echo.
    echo You have three options:
    echo   1. Set it now: set GEMINI_API_KEY=your-api-key
    echo   2. Get a free key: https://aistudio.google.com/app/apikey
    echo   3. Continue with demo key in autoheal.properties
    echo.
    set /p continue="Continue anyway? (Y/N): "
    if /i not "!continue!"=="Y" (
        echo Demo cancelled.
        exit /b 1
    )
    echo Using demo key from autoheal.properties...
    echo.
) else (
    echo [OK] GEMINI_API_KEY is set
    echo.
)

REM Display menu
echo Select demo to run:
echo.
echo   1. Enhanced Demo (Recommended) - 7 comprehensive tests
echo   2. TestNG Demo - TestNG framework with data providers
echo   3. JUnit Demo - JUnit 5 framework tests
echo   4. Complete Test Suite - All demos
echo   5. Single Login Test - Quick verification
echo   6. Exit
echo.

set /p choice="Enter your choice (1-6): "

echo.
echo ================================================================================

if "%choice%"=="1" (
    echo Running Enhanced OrangeHRM Demo...
    echo.
    mvn clean test -Dtest=OrangeHRMEnhancedDemo
) else if "%choice%"=="2" (
    echo Running TestNG OrangeHRM Demo...
    echo.
    mvn clean test -Dtest=OrangeHRMTestNG
) else if "%choice%"=="3" (
    echo Running JUnit OrangeHRM Demo...
    echo.
    mvn clean test -Dtest=Demo04_OrangeHRMTest
) else if "%choice%"=="4" (
    echo Running Complete Test Suite...
    echo.
    mvn clean test
) else if "%choice%"=="5" (
    echo Running Quick Login Test...
    echo.
    mvn clean test -Dtest=OrangeHRMEnhancedDemo#test01_LoginToOrangeHRM
) else if "%choice%"=="6" (
    echo Exiting...
    exit /b 0
) else (
    echo Invalid choice. Please run the script again.
    exit /b 1
)

echo.
echo ================================================================================
echo Demo execution completed!
echo.
echo Check results:
echo   - AutoHeal Reports: target\autoheal-reports\
echo   - TestNG Reports:   target\surefire-reports\
echo   - Cache Files:      target\autoheal-cache\
echo.
echo ================================================================================
echo.

REM Ask if user wants to open reports
set /p openReport="Open AutoHeal HTML report? (Y/N): "
if /i "!openReport!"=="Y" (
    for %%F in (target\autoheal-reports\*.html) do (
        start "" "%%F"
        goto :reportOpened
    )
    echo No HTML reports found.
    :reportOpened
)

echo.
echo Press any key to exit...
pause >nul

endlocal
