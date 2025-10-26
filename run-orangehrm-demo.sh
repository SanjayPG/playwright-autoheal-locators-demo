#!/bin/bash
################################################################################
# OrangeHRM Playwright AutoHeal Demo - Quick Run Script (Linux/Mac)
################################################################################
# This script makes it easy to run the OrangeHRM AutoHeal demo tests
################################################################################

echo ""
echo "================================================================================"
echo "        OrangeHRM Playwright AutoHeal Demo Launcher"
echo "================================================================================"
echo ""

# Check if GEMINI_API_KEY is set
if [ -z "$GEMINI_API_KEY" ]; then
    echo "[WARNING] GEMINI_API_KEY environment variable is not set!"
    echo ""
    echo "You have three options:"
    echo "  1. Set it now: export GEMINI_API_KEY=your-api-key"
    echo "  2. Get a free key: https://aistudio.google.com/app/apikey"
    echo "  3. Continue with demo key in autoheal.properties"
    echo ""
    read -p "Continue anyway? (Y/N): " continue
    if [[ ! "$continue" =~ ^[Yy]$ ]]; then
        echo "Demo cancelled."
        exit 1
    fi
    echo "Using demo key from autoheal.properties..."
    echo ""
else
    echo "[OK] GEMINI_API_KEY is set"
    echo ""
fi

# Display menu
echo "Select demo to run:"
echo ""
echo "  1. Enhanced Demo (Recommended) - 7 comprehensive tests"
echo "  2. TestNG Demo - TestNG framework with data providers"
echo "  3. JUnit Demo - JUnit 5 framework tests"
echo "  4. Complete Test Suite - All demos"
echo "  5. Single Login Test - Quick verification"
echo "  6. Exit"
echo ""

read -p "Enter your choice (1-6): " choice

echo ""
echo "================================================================================"

case $choice in
    1)
        echo "Running Enhanced OrangeHRM Demo..."
        echo ""
        mvn clean test -Dtest=OrangeHRMEnhancedDemo
        ;;
    2)
        echo "Running TestNG OrangeHRM Demo..."
        echo ""
        mvn clean test -Dtest=OrangeHRMTestNG
        ;;
    3)
        echo "Running JUnit OrangeHRM Demo..."
        echo ""
        mvn clean test -Dtest=Demo04_OrangeHRMTest
        ;;
    4)
        echo "Running Complete Test Suite..."
        echo ""
        mvn clean test
        ;;
    5)
        echo "Running Quick Login Test..."
        echo ""
        mvn clean test -Dtest=OrangeHRMEnhancedDemo#test01_LoginToOrangeHRM
        ;;
    6)
        echo "Exiting..."
        exit 0
        ;;
    *)
        echo "Invalid choice. Please run the script again."
        exit 1
        ;;
esac

echo ""
echo "================================================================================"
echo "Demo execution completed!"
echo ""
echo "Check results:"
echo "  - AutoHeal Reports: target/autoheal-reports/"
echo "  - TestNG Reports:   target/surefire-reports/"
echo "  - Cache Files:      target/autoheal-cache/"
echo ""
echo "================================================================================"
echo ""

# Ask if user wants to open reports
read -p "Open AutoHeal HTML report? (Y/N): " openReport
if [[ "$openReport" =~ ^[Yy]$ ]]; then
    # Find the most recent HTML report
    report=$(ls -t target/autoheal-reports/*.html 2>/dev/null | head -1)
    if [ -n "$report" ]; then
        # Try different commands based on OS
        if command -v xdg-open &> /dev/null; then
            xdg-open "$report"
        elif command -v open &> /dev/null; then
            open "$report"
        else
            echo "HTML report: $report"
            echo "Please open manually."
        fi
    else
        echo "No HTML reports found."
    fi
fi

echo ""
echo "Press Enter to exit..."
read

exit 0
