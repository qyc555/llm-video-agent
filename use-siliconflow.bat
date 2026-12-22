@echo off
rem Switch DoVideoAI to SiliconFlow (LLM + ASR + Embedding all in one)
powershell -NoProfile -ExecutionPolicy Bypass -File "D:\dovideo-runtime\switch-model.ps1" -Provider siliconflow
echo.
echo 切换完成，按任意键关闭
pause >nul
