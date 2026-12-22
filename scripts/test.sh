#!/usr/bin/env bash
set -e
ROOT=$(cd "$(dirname "$0")/.." && pwd)

(cd "$ROOT/plugin" && npx vitest run)
(cd "$ROOT/example/android" && ./gradlew -q :capacitor-app-survival:testDebugUnitTest)
grep -ho 'tests="[0-9]*" skipped="[0-9]*" failures="[0-9]*" errors="[0-9]*"' \
  "$ROOT"/plugin/android/build/test-results/testDebugUnitTest/*.xml
