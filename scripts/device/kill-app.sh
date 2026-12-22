#!/usr/bin/env bash
DIR=$(cd "$(dirname "$0")" && pwd)
. "$DIR/env.sh"

PID=$(app_pid)
if [ -z "$PID" ]; then
  echo "$PKG is not running" >&2
  exit 1
fi

echo "before: pid=$PID adj=$(app_adj) top=$(top_activity)"
"$ADB" shell run-as "$PKG" kill -9 "$PID" < /dev/null
sleep 1
echo "after: pid=$(app_pid)"
