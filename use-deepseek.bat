@echo off
rem Switch DoVideoAI to DeepSeek official (LLM only, no ASR)
powershell -NoProfile -ExecutionPolicy Bypass -File "D:\dovideo-runtime\switch-model.ps1" -Provider deepseek
echo.
echo 切换完成，按任意键关闭
pause >nul
