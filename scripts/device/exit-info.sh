#!/usr/bin/env bash
DIR=$(cd "$(dirname "$0")" && pwd)
. "$DIR/env.sh"

"$ADB" shell dumpsys activity exit-info "$PKG" < /dev/null | grep -E "timestamp=|process=$PKG |reason=" | head -${1:-12}
