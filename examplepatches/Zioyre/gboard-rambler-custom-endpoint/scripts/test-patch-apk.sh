#!/usr/bin/env bash
# End-to-end Morphe CLI check: Gboard Patches v5.0.0 + Gboard Rambler Enhancements v2.0.0 + this pack
# applied together onto a user-supplied Gboard 18.8.3 APK/XAPK, then the patched APK is inspected
# for our hooks, manifest Activity and settings entries.
#
# Usage: scripts/test-patch-apk.sh <gboard-18.8.3.(apk|xapk|apkm)> [output-dir]
#
# Env overrides:
#   JAVA_HOME / JAVA       Java 21+ (default: $JAVA_HOME/bin/java or java on PATH)
#   MORPHE_JAR             default .test-assets/morphe-desktop-2.4.0-all.jar
#   GBOARDWU_MPP           default .test-assets/gboard-patches-5.0.0.mpp
#   RAMBLER_ENH_MPP        default .test-assets/rambler-enhancements-2.0.0.mpp
#   RCE_MPP                default newest patches/build/libs/patches-*.mpp (built if missing)
#   ANDROID_HOME           enables aapt2 manifest/XML inspection when set
#   ONLY_OURS=1            patch with this pack alone (standalone smoke test)
#   VERIFY=1               add --verify-with-sdk (note: GboardWu 4.5.0's bundled FTP server
#                          libraries already trip Morphe's cross-DEX check without this pack)
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

APK="${1:-}"
OUT_DIR="${2:-$ROOT/.test-assets/out}"
if [[ -z "$APK" || ! -f "$APK" ]]; then
  echo "usage: $0 <gboard-18.8.3.(apk|xapk|apkm)> [output-dir]" >&2
  exit 2
fi

JAVA="${JAVA:-${JAVA_HOME:+$JAVA_HOME/bin/}java}"
MORPHE_JAR="${MORPHE_JAR:-$ROOT/.test-assets/morphe-desktop-2.4.0-all.jar}"
GBOARDWU_MPP="${GBOARDWU_MPP:-$ROOT/.test-assets/gboard-patches-5.0.0.mpp}"
RAMBLER_ENH_MPP="${RAMBLER_ENH_MPP:-$ROOT/.test-assets/rambler-enhancements-2.0.0.mpp}"

if [[ -z "${RCE_MPP:-}" ]]; then
  RCE_MPP="$(ls -t "$ROOT"/patches/build/libs/patches-*.mpp 2>/dev/null | grep -v -e sources -e javadoc | head -n1 || true)"
  if [[ -z "$RCE_MPP" ]]; then
    echo ">> Building this pack (.mpp) first"
    ./gradlew :patches:buildAndroid --no-daemon -q
    RCE_MPP="$(ls -t "$ROOT"/patches/build/libs/patches-*.mpp | grep -v -e sources -e javadoc | head -n1)"
  fi
fi

for f in "$MORPHE_JAR" "$RCE_MPP"; do
  [[ -f "$f" ]] || { echo "missing: $f" >&2; exit 2; }
done

BUNDLES=()
if [[ "${ONLY_OURS:-0}" != "1" ]]; then
  for f in "$GBOARDWU_MPP" "$RAMBLER_ENH_MPP"; do
    [[ -f "$f" ]] || { echo "missing: $f (set ONLY_OURS=1 for a standalone run)" >&2; exit 2; }
  done
  BUNDLES+=(-p "$GBOARDWU_MPP" -p "$RAMBLER_ENH_MPP")
fi
BUNDLES+=(-p "$RCE_MPP")

mkdir -p "$OUT_DIR"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
NAME="gboard-patched"
[[ "${ONLY_OURS:-0}" == "1" ]] && NAME="gboard-patched-ours-only"
OUT_APK="$OUT_DIR/$NAME.apk"
RESULT="$OUT_DIR/$NAME.result.json"
LOG="$OUT_DIR/$NAME.log"
EXTRA=()
if [[ "${VERIFY:-0}" == "1" && -n "${ANDROID_HOME:-}" ]]; then
  EXTRA+=("--verify-with-sdk=$ANDROID_HOME")
fi

echo ">> Morphe: $(basename "$MORPHE_JAR")"
printf '>> Bundles:%s\n' "$(printf ' %s' "${BUNDLES[@]}" | sed 's/ -p / /g')"
set +e
"$JAVA" -Xmx6g -jar "$MORPHE_JAR" patch "${BUNDLES[@]}" ${EXTRA[@]+"${EXTRA[@]}"} \
  -o "$OUT_APK" -r "$RESULT" -t "$TMP" "$APK" >"$LOG" 2>&1
STATUS=$?
set -e
echo ">> morphe exit=$STATUS (log: $LOG)"

python3 - "$RESULT" <<'PY'
import json, sys
r = json.load(open(sys.argv[1]))
applied, failed = r.get("appliedPatches", []), r.get("failedPatches", [])
print(f">> {r.get('packageName')} {r.get('packageVersion')}: success={r.get('success')} "
      f"applied={len(applied)} failed={len(failed)}")
for f in failed:
    print("   FAILED:", f)
ok = r.get("success") and not failed and "Rambler Custom Endpoint" in applied
sys.exit(0 if ok else 1)
PY

if [[ -n "${ANDROID_HOME:-}" ]]; then
  AAPT2="$(ls -d "$ANDROID_HOME"/build-tools/*/aapt2 2>/dev/null | sort -V | tail -n1)"
  if [[ -x "$AAPT2" ]]; then
    echo ">> Inspecting patched APK with $(basename "$(dirname "$AAPT2")")/aapt2"
    # Capture output before grepping: `grep -q` + pipefail would report SIGPIPE as failure.
    MANIFEST="$("$AAPT2" dump xmltree --file AndroidManifest.xml "$OUT_APK")"
    if grep -q 'dev.zioyre.ramblercustomendpoint.CustomEndpointSettingsActivity' <<<"$MANIFEST" \
      && grep -q 'dev.zioyre.ramblercustomendpoint.OPEN_SETTINGS' <<<"$MANIFEST"; then
      echo "   ✓ CustomEndpointSettingsActivity + OPEN_SETTINGS action registered"
    else
      echo "   ✗ settings Activity missing"; exit 1
    fi
    RES="$("$AAPT2" dump resources "$OUT_APK" 2>/dev/null)"
    for xml in setting_jetson_voice setting_voice_unified setting_voice; do
      file="$(grep -A1 "xml/$xml\$" <<<"$RES" | sed -nE 's/.*\(file\) ([^ ]+).*/\1/p' | head -n1)"
      [[ -z "$file" ]] && continue
      XML="$("$AAPT2" dump xmltree --file "$file" "$OUT_APK")"
      if grep -q 'pref_rce_' <<<"$XML"; then
        echo "   ✓ $xml.xml has the Custom Endpoint entry"
      else
        echo "   ✗ $xml.xml is missing the Custom Endpoint entry"; exit 1
      fi
    done
  fi
fi
if command -v unzip >/dev/null; then
  if unzip -p "$OUT_APK" 'classes*.dex' | grep -ac 'Ldev/zioyre/ramblercustomendpoint/CustomEndpointRuntime;' >/dev/null; then
    echo "   ✓ extension classes merged into the patched DEX"
  else
    echo "   ✗ extension classes not found in patched DEX"; exit 1
  fi
fi
echo ">> OK: $OUT_APK"
