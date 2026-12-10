#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
require_file "$MORPHE"
[[ -x "$KOTLINC" ]] || fail 'Run scripts/setup-tools.sh first (or set KOTLINC).'
android_jar="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}"
require_file "$android_jar"
require_file "$ROOT/tools/r8.jar"
extension_dir="$(mktemp -d "$BUILD_DIR/permission-extension.XXXXXX")"
trap 'rm -rf "$extension_dir"' EXIT
mkdir -p "$extension_dir/classes-perm" "$extension_dir/dex-perm" "$extension_dir/classes-flags" "$extension_dir/dex-flags" "$extension_dir/classes-loc" "$extension_dir/dex-loc" "$extension_dir/resources/extensions"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android_jar" \
  -d "$extension_dir/classes-perm" "$ROOT/extensions/src/main/java/app/geminipatch/extension/MicrogPermissions.java"
jar cf "$extension_dir/runtime-perm.jar" -C "$extension_dir/classes-perm" .
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$android_jar" \
  --output "$extension_dir/dex-perm" "$extension_dir/runtime-perm.jar"
# Keep raw extension DEX as an opaque resource so D8 does not treat it as patcher code.
cp "$extension_dir/dex-perm/classes.dex" "$extension_dir/resources/extensions/microg-permissions.bin"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android_jar" \
  -d "$extension_dir/classes-flags" \
  "$ROOT/extensions/src/main/java/app/geminipatch/extension/MendelFlagOverrides.java" \
  "$ROOT/extensions/src/main/java/app/geminipatch/extension/AgentTasksMerger.java"
jar cf "$extension_dir/runtime-flags.jar" -C "$extension_dir/classes-flags" .
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$android_jar" \
  --output "$extension_dir/dex-flags" "$extension_dir/runtime-flags.jar"
cp "$extension_dir/dex-flags/classes.dex" "$extension_dir/resources/extensions/mendel-flag-overrides.bin"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android_jar" \
  -d "$extension_dir/classes-loc" \
  "$ROOT/extensions/src/main/java/app/geminipatch/extension/LocationFallback.java" \
  "$ROOT/extensions/src/main/java/app/geminipatch/extension/DrivePickerStrings.java" \
  "$ROOT/extensions/src/main/java/app/geminipatch/extension/DriveFilePickerActivity.java"
jar cf "$extension_dir/runtime-loc.jar" -C "$extension_dir/classes-loc" .
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$android_jar" \
  --output "$extension_dir/dex-loc" "$extension_dir/runtime-loc.jar"
cp "$extension_dir/dex-loc/classes.dex" "$extension_dir/resources/extensions/location-fallback.bin"
"$KOTLINC" "$ROOT/src/main/kotlin" -cp "$MORPHE" -d "$BUILD_DIR/gemini-patches.jar"
jar uf "$BUILD_DIR/gemini-patches.jar" -C "$extension_dir/resources" extensions
printf 'Built %s\n' "$BUILD_DIR/gemini-patches.jar"
