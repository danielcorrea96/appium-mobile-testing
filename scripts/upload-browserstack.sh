#!/usr/bin/env bash
# Sube el APK a BrowserStack App Automate con un custom_id fijo (ApiDemos)
# para poder referenciarlo con -Dapp=ApiDemos sin copiar hashes.
# Requiere BROWSERSTACK_USERNAME y BROWSERSTACK_ACCESS_KEY en el entorno.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APK="${1:-$ROOT/apps/ApiDemos-debug.apk}"
CUSTOM_ID="${BS_CUSTOM_ID:-ApiDemos}"

if [[ -z "${BROWSERSTACK_USERNAME:-}" || -z "${BROWSERSTACK_ACCESS_KEY:-}" ]]; then
  echo "ERROR: define BROWSERSTACK_USERNAME y BROWSERSTACK_ACCESS_KEY" >&2
  exit 1
fi
[[ -f "$APK" ]] || "$ROOT/scripts/download-app.sh"

echo "Subiendo $(basename "$APK") a BrowserStack (custom_id=$CUSTOM_ID)..."
curl -sf -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" \
  -X POST "https://api-cloud.browserstack.com/app-automate/upload" \
  -F "file=@$APK" \
  --form-string "custom_id=$CUSTOM_ID"
echo
