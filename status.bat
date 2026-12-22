@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "D:\dovideo-runtime\dovideo-service.ps1" -Action status
echo.
pause
