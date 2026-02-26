@echo off
echo Stopping CakeCafe application on port 8089...
FOR /F "tokens=5" %%T IN ('netstat -ano ^| findstr :8089 ^| findstr LISTENING') DO (
    echo Killing process %%T
    taskkill /F /PID %%T
)
echo Server stopped.
