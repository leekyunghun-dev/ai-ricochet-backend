@echo off
chcp 65001 >nul
title CakeCafe Server

echo.
echo [ CakeCafe - 포트 8089 정리 중... ]
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8089" ^| findstr "LISTENING"') do (
    echo 기존 프로세스 [PID: %%a] 를 종료합니다.
    taskkill /F /PID %%a >nul 2>nul
)

echo.
echo [ CakeCafe - 서버 시작 중... ]
echo.
echo  [INFO] http://localhost:8089 에서 실행됩니다.
echo  [INFO] 중지하려면 Ctrl+C 를 누르거나 stop.bat 을 실행하세요.
echo.

cd /d "%~dp0"
call gradlew.bat bootRun
