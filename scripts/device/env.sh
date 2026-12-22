#!/usr/bin/env bash
set -u

if command -v adb >/dev/null 2>&1; then
  ADB=adb
elif [ -n "${ANDROID_HOME:-}" ] && [ -x "$ANDROID_HOME/platform-tools/adb" ]; then
  ADB="$ANDROID_HOME/platform-tools/adb"
elif [ -x "$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe" ]; then
  ADB="$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe"
else
  echo "adb not found: add platform-tools to PATH or set ANDROID_HOME" >&2
  exit 1
fi

PKG=${PKG:-dev.appsurvival.example}

app_pid() {
  "$ADB" shell pidof "$PKG" < /dev/null | tr -d '\r'
}

app_adj() {
  local pid
  pid=$(app_pid)
  [ -n "$pid" ] && "$ADB" shell cat "/proc/$pid/oom_score_adj" < /dev/null | tr -d '\r'
}

top_activity() {
  "$ADB" shell dumpsys activity activities < /dev/null | grep -m1 topResumedActivity | sed 's/.*u0 //;s/ t[0-9]*}.*//' | tr -d '\r'
}
