@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "D:\dovideo-runtime\dovideo-service.ps1" -Action stop
echo.
pause
