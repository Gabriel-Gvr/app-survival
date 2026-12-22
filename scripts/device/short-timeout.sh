#!/usr/bin/env bash
DIR=$(cd "$(dirname "$0")" && pwd)
. "$DIR/env.sh"

case "${1:-}" in
  on)
    "$ADB" shell device_config put activity_manager short_fgs_timeout_duration "${2:-15000}"
    ;;
  off)
    "$ADB" shell device_config delete activity_manager short_fgs_timeout_duration
    ;;
  *)
    echo "usage: short-timeout.sh on [milliseconds] | off" >&2
    exit 1
    ;;
esac
echo "short_fgs_timeout_duration=$("$ADB" shell device_config get activity_manager short_fgs_timeout_duration | tr -d '\r')"
