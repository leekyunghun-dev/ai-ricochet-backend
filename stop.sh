#!/bin/bash
echo "Stopping CakeCafe application on port 8089..."
PID=$(lsof -t -i:8089)
if [ -z "$PID" ]; then
    echo "No application running on port 8089."
else
    echo "Killing process $PID"
    kill -9 $PID
    echo "Server stopped."
fi
