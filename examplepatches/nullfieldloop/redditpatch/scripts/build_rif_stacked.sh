#!/usr/bin/env bash
set -euo pipefail

# Builds the single stacked Reddit (RIF) APK combining MorpheApp/morphe-patches v2.6.0
# with redditpatch's RIF-specific companion bundle on Reddit 2026.49.0, 2026.50.0 or 2026.51.0.
#
# PATCH_SET=manager (default): every default patch of both bundles plus MorpheApp's Clone app and app name, the way
#   Morphe Manager applies them. Use this for on-device testing.
# PATCH_SET=curated: only the patches listed below (--exclusive).

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MORPHE_JAR="${MORPHE_JAR:-/home/ramon/.t3/projects/rifpatch/test/.cache/morphe-desktop-2.7.0-all.jar}"
MORPHE_MPP="${MORPHE_MPP:-/home/ramon/.t3/projects/rifpatch/test/.cache/morphe-data/patches/MorpheApp-morphe-patches/v2.6.0__patches-2.6.0.mpp}"
REDDITPATCH_VERSION="$(sed -n 's/^version *= *//p' "$REPO_ROOT/gradle.properties" | tr -d '[:space:]')"
REDDITPATCH_MPP="${REDDITPATCH_MPP:-$REPO_ROOT/patches/build/libs/patches-$REDDITPATCH_VERSION.mpp}"
INPUT_APKM="${INPUT_APKM:-/home/ramon/reddit/com.reddit.frontpage_2026.49.0-2649050_3arch_6dpi_23lang_019b073853f580d4ee34190ec4021ef8_apkmirror.com.apkm}"
OUT_APK="${OUT_APK:-$REPO_ROOT/test/output/reddit-2026.49.0-rif-stacked.apk}"
APP_NAME="${APP_NAME:-Reddit (RIF)}"
PATCH_SET="${PATCH_SET:-manager}"

JAVA21="${JAVA21:-$(find /usr/lib/jvm "$HOME/.local" -maxdepth 3 -name java 2>/dev/null | grep 21 | head -n 1 || true)}"
if [[ -z "$JAVA21" ]]; then
  echo "Error: Java 21 binary not found. Set JAVA21=/path/to/java." >&2
  exit 1
fi

if [[ ! -f "$REDDITPATCH_MPP" ]]; then
  echo "Error: $REDDITPATCH_MPP not found. Build it first: ./gradlew :patches:buildAndroid" >&2
  exit 1
fi

mkdir -p "$(dirname "$OUT_APK")"

if [[ "$PATCH_SET" == "manager" ]]; then
  "$JAVA21" -jar "$MORPHE_JAR" patch \
    --patches "$MORPHE_MPP" \
    -e "Clone app" \
    -e "Custom branding name for Reddit" -O appName="$APP_NAME" \
    --patches "$REDDITPATCH_MPP" \
    --force \
    --out "$OUT_APK" \
    "$INPUT_APKM"
  exit 0
elif [[ "$PATCH_SET" != "curated" ]]; then
  echo "Error: PATCH_SET must be manager or curated." >&2
  exit 1
fi

"$JAVA21" -jar "$MORPHE_JAR" patch \
  --patches "$MORPHE_MPP" \
  -e "Spoof signature" \
  -e "Change installer source" \
  -e "Clone app" \
  -e "Hide ads" \
  -e "Sanitize sharing links" \
  -e "Disable screenshot popup" \
  -e "Disable refresh on back to exit" \
  -e "Disable home feed auto-refresh" \
  -e "Keep feed position" \
  -e "Disable bottom bar auto-hide" \
  -e "Customize post layout" \
  -e "Hide post buttons" \
  -e "Post quick buttons" \
  -e "Disable post detail swipe" \
  -e "Colorize comment indent lines" \
  -e "Collapse all comments" \
  -e "AutoModerator comments" \
  -e "Remember collapsed comments" \
  -e "Theme" \
  -e "Hide Related Posts section" \
  -e "Hide Trending shelves" \
  -e "Hide Videos for you shelf" \
  -e "Hide People also search for section" \
  -e "Hide communities shelf" \
  -e "Hide community highlights" \
  -e "Custom branding name for Reddit" -O appName="$APP_NAME" \
  --patches "$REDDITPATCH_MPP" \
  -e "Compact feed density" \
  -e "Disable video autoplay" \
  -e "Hide UI clutter" \
  -e "Hide navigation clutter" \
  -e "Log exceptions" \
  -e "Morphe settings" \
  -e "Persistent anonymous browsing" \
  -e "Quick anonymous toggle" \
  -e "Restore r/all feed" \
  -e "Filter subreddits in Home and Popular" \
  -e "r/all in sidebar" \
  --exclusive \
  --force \
  --out "$OUT_APK" \
  "$INPUT_APKM"
