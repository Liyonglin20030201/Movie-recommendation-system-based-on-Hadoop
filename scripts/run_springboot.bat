@echo off
REM Movie Recommendation System - Spring Boot Startup Script (Windows)
REM This script starts the Spring Boot REST API

setlocal enabledelayedexpansion

set PROJECT_DIR=%~dp0..
set SPRINGBOOT_DIR=%PROJECT_DIR%\springboot

echo ==========================================
echo   Movie Recommendation System
echo   Starting Spring Boot REST API
echo ==========================================
echo Project Directory: %PROJECT_DIR%
echo Spring Boot Directory: %SPRINGBOOT_DIR%
echo.

REM Check if Spring Boot directory exists
if not exist "%SPRINGBOOT_DIR%" (
    echo ERROR: Spring Boot directory not found at %SPRINGBOOT_DIR%
    exit /b 1
)

cd /d "%SPRINGBOOT_DIR%"

echo Checking Maven...
where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven not found in PATH
    echo Please install Maven and add it to PATH
    exit /b 1
)

echo.
echo Starting Spring Boot application...
echo API will be available at: http://localhost:8080/api
echo.
echo Available endpoints:
echo   GET /api/recommendations/user/{userId} - Get recommendations for a user
echo   GET /api/recommendations/top-rated - Get top rated movies
echo   GET /api/recommendations/popular - Get popular movies
echo   GET /api/recommendations/users - Get all user IDs
echo   GET /api/recommendations/stats - Get system statistics
echo   GET /api/recommendations/health - Health check
echo.

mvn spring-boot:run

endlocal
