#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
record_pid=""
mkdir -p device-evidence
cleanup() {
  adb logcat -d -v threadtime > device-evidence/logcat.txt || true
  adb exec-out screencap -p > device-evidence/final-screen.png || true
  if [ -n "$record_pid" ]; then
    adb shell pkill -INT screenrecord >/dev/null 2>&1 || true
    wait "$record_pid" 2>/dev/null || true
    adb pull /sdcard/mobile-quality.mp4 device-evidence/session.mp4 >/dev/null 2>&1 || true
    adb shell rm -f /sdcard/mobile-quality.mp4 >/dev/null 2>&1 || true
  fi
}
trap cleanup EXIT
if [ "${CI:-}" = true ] && [ "${RECORD_DEVICE_VIDEO:-}" = true ]; then
  adb shell screenrecord --time-limit 180 /sdcard/mobile-quality.mp4 > device-evidence/recording.log 2>&1 &
  record_pid=$!
fi
gradle :app:connectedDebugAndroidTest
