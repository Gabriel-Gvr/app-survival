#!/usr/bin/env bash
DIR=$(cd "$(dirname "$0")" && pwd)
. "$DIR/env.sh"

PORT=${PORT:-9222}
PID=$(app_pid)
if [ -z "$PID" ]; then
  echo "$PKG is not running" >&2
  exit 1
fi

"$ADB" logcat -c
"$ADB" forward --remove "tcp:$PORT" >/dev/null 2>&1
"$ADB" forward "tcp:$PORT" "localabstract:webview_devtools_remote_$PID" >/dev/null
node "$DIR/cdp-call.mjs" Page.crash '{}' "$PORT" >/dev/null

for _ in $(seq 1 20); do
  "$ADB" logcat -d -s AppSurvival:* < /dev/null | grep -q "renderer gone" && break
  sleep 1
done
sleep 3
"$ADB" logcat -d -s AppSurvival:* < /dev/null | grep -v '^-----'
echo "pid before=$PID now=$(app_pid) top=$(top_activity)"
