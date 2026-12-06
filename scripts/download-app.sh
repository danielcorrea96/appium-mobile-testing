#!/usr/bin/env bash
# Descarga la app de pruebas (ApiDemos de Appium, licencia Apache-2.0) desde el registro de npm.
# El APK no se versiona en git: se guarda en apps/ApiDemos-debug.apk.
set -euo pipefail

VERSION="${APIDEMOS_VERSION:-5.0.0}"
EXPECTED_SHA256="5e59f42af4e89200fe33eb82a7c2a2a9224947a8aeb9af6e21b77d40827f7cbc"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/apps/ApiDemos-debug.apk"

if [[ -f "$DEST" ]]; then
  echo "Ya existe $DEST"
  exit 0
fi

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

echo "Descargando android-apidemos@$VERSION..."
(cd "$TMP" && npm pack "android-apidemos@$VERSION" --silent >/dev/null)
tar -xzf "$TMP"/android-apidemos-*.tgz -C "$TMP"
mkdir -p "$ROOT/apps"
cp "$TMP/package/apks/ApiDemos-debug.apk" "$DEST"

if [[ "$VERSION" == "5.0.0" ]]; then
  ACTUAL="$(sha256sum "$DEST" | cut -d' ' -f1)"
  if [[ "$ACTUAL" != "$EXPECTED_SHA256" ]]; then
    echo "ERROR: el checksum del APK no coincide ($ACTUAL)" >&2
    rm -f "$DEST"
    exit 1
  fi
fi
echo "APK listo en $DEST"
