#!/usr/bin/env bash
# Arranca Appium, espera al emulador y lanza los tests end-to-end.
# Se usa en CI (dentro de android-emulator-runner) y también sirve en local.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
APPIUM_LOG="${APPIUM_LOG:-build/appium.log}"
mkdir -p "$(dirname "$APPIUM_LOG")"

echo "Esperando a que el dispositivo termine de arrancar..."
adb wait-for-device
until [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
  sleep 2
done
adb devices

./scripts/download-app.sh

echo "Arrancando Appium..."
appium --address 127.0.0.1 --port 4723 --log "$APPIUM_LOG" --log-level info &
APPIUM_PID=$!
trap 'kill "$APPIUM_PID" 2>/dev/null || true' EXIT

for _ in $(seq 1 30); do
  if curl -sf http://127.0.0.1:4723/status >/dev/null; then
    echo "Appium listo."
    break
  fi
  sleep 2
done
curl -sf http://127.0.0.1:4723/status >/dev/null || { echo "Appium no arrancó"; cat "$APPIUM_LOG"; exit 1; }

./gradlew androidTest -Dexecution=local "$@"
