#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
"$ROOT/scripts/compile-patches.sh"
require_file "$ROOT/tools/r8.jar"
ANDROID_JAR="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}"
require_file "$ANDROID_JAR"
dex_dir="$(mktemp -d "$BUILD_DIR/mpp-dex.XXXXXX")"
trap 'rm -rf "$dex_dir"' EXIT
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 \
  --release --min-api 26 --lib "$ANDROID_JAR" --classpath "$MORPHE_API" \
  --output "$dex_dir" "$BUILD_DIR/gemini-patches.jar"
bash "$ROOT/scripts/package-mpp.sh" "$dex_dir"
version="$(jq -er '.version' "$ROOT/patches-bundle.json")"
bundle="$BUILD_DIR/release/gemini-microg-patches-$version.mpp"
"$KOTLINC" "$ROOT/scripts/kotlin/VerifyMpp.kt" -cp "$MORPHE" -d "$BUILD_DIR/verify-mpp.jar"
"$JAVA" -cp "$BUILD_DIR/verify-mpp.jar:$MORPHE" VerifyMppKt "$bundle" "$version"
"$JAVA" -jar "$MORPHE" list-patches -pvx --patches "$bundle" --out "$BUILD_DIR/mpp-patch-list.txt"
# Check Morphe's exported list, including optional and experimental targets.
grep -Fq 'Compatible versions:' "$BUILD_DIR/mpp-patch-list.txt" || fail 'Missing Morphe compatibility metadata'
if grep -Eq '17[.]54[.]18[.]ve[.]arm64|17[.]70[.]11[.]ve[.]arm64|301800642|301827586|17[.]72[.]17[.]ve[.]arm64|17[.]76[.]20[.]ve[.]arm64|301831138|301838242|17[.]78[.]14[.]ve[.]arm64|301841514|17[.]78[.]15[.]sa[.]arm64|301841543|17[.]80[.]18[.]ve[.]arm64|301844614|17[.]80[.]18[.]sa[.]arm64|17[.]80[.]19[.]ve[.]arm64|301844619|301844642|17[.]82[.]15[.]sa[.]arm64|301847841|17[.]82[.]15[.]ve[.]arm64|301847836|17[.]82[.]19[.]ve[.]arm64|301847980' "$BUILD_DIR/mpp-patch-list.txt"; then
  fail 'Retired Google version found in Morphe compatibility metadata'
fi
if grep -Fq '1.0.958859967' "$BUILD_DIR/mpp-patch-list.txt"; then
  fail 'Retired Gemini version found in Morphe compatibility metadata'
fi
printf 'Verified Morphe bundle: %s\n' "$bundle"
