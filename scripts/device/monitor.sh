#!/usr/bin/env bash
DIR=$(cd "$(dirname "$0")" && pwd)
. "$DIR/env.sh"

OUT=${1:-monitor.txt}
SECS=${2:-240}

: > "$OUT"
"$ADB" logcat -v time -s AppSurvival:* Capacitor:* Capacitor/Plugin:* ActivityManager:I < /dev/null > "$OUT.logcat" &
LOGCAT=$!
trap 'kill $LOGCAT 2>/dev/null' EXIT

end=$((SECONDS + SECS))
while [ $SECONDS -lt $end ]; do
  echo "$(date +%T) pid=$(app_pid) adj=$(app_adj) top=$(top_activity)" | tee -a "$OUT"
done
