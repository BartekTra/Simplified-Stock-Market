@echo off
setlocal

set PORT=%1
if "%PORT%"=="" set PORT=8080

echo Starting stockmarket on port %PORT%...
set PORT=%PORT%&& docker compose up --build -d

echo.
echo Stock market is starting at http://localhost:%PORT%
echo Use 'docker compose logs -f' to follow logs.
echo Use 'docker compose down -v' to stop and clean up.
