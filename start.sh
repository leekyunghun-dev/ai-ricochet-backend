#!/bin/bash
# ============================================================
# CakeCafe - 서버 시작 스크립트 (Linux / macOS)
# ============================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo ""
echo "  ┌──────────────────────────────────────┐"
echo "  │      CakeCafe - 서버 시작 중...      │"
echo "  └──────────────────────────────────────┘"
echo ""
echo "  [INFO] http://localhost:8089 에서 실행됩니다."
echo "  [INFO] 백그라운드 실행: ./start.sh --bg"
echo "  [INFO] 중지하려면 ./stop.sh 를 실행하세요."
echo ""

if [ "$1" = "--bg" ]; then
    # 백그라운드 실행 (로그 파일 생성)
    LOG_FILE="$SCRIPT_DIR/logs/server.log"
    mkdir -p "$SCRIPT_DIR/logs"
    nohup ./gradlew bootRun > "$LOG_FILE" 2>&1 &
    echo $! > "$SCRIPT_DIR/logs/server.pid"
    echo "  [OK]  백그라운드에서 시작되었습니다. (PID: $!)"
    echo "  [LOG] 로그 확인: tail -f $LOG_FILE"
    echo ""
else
    # 포그라운드 실행
    ./gradlew bootRun
fi
