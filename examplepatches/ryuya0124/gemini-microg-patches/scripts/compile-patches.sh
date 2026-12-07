#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
require_file "$MORPHE_API"
[[ -x "$KOTLINC" ]] || fail 'Run scripts/setup-tools.sh first (or set KOTLINC).'
android_jar="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}"
require_file "$android_jar"
require_file "$ROOT/tools/r8.jar"
extension_dir="$(mktemp -d "$BUILD_DIR/runtime-extension.XXXXXX")"
trap 'rm -rf "$extension_dir"' EXIT
mkdir -p "$extension_dir/resources/extensions"
# Each runtime class is its own extension DEX so each patch merges only what it uses.
build_extension() {
  local source="$1" output="$2" work="$extension_dir/$2"
  mkdir -p "$work/classes" "$work/dex"
  javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android_jar" \
    -d "$work/classes" "$ROOT/extensions/src/main/java/app/geminipatch/extension/$source"
  jar cf "$work/runtime.jar" -C "$work/classes" .
  "$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$android_jar" \
    --output "$work/dex" "$work/runtime.jar"
  # Keep raw extension DEX as an opaque resource so D8 does not treat it as patcher code.
  cp "$work/dex/classes.dex" "$extension_dir/resources/extensions/$output"
}
build_extension MicrogPermissions.java microg-permissions.bin
build_extension ConversationUpdateCompatibility.java conversation-update.bin
build_extension GeminiHaptics.java gemini-haptics.bin
build_extension GeminiLocationFallback.java gemini-location.bin
build_extension GeminiTaskHistory.java gemini-task-history.bin
"$KOTLINC" "$ROOT/src/main/kotlin" -cp "$MORPHE_API" -d "$BUILD_DIR/gemini-patches.jar"
printf 'Patcher-Version: %s\n' "$MORPHE_PATCHER_API_VERSION" > "$extension_dir/manifest.mf"
jar ufm "$BUILD_DIR/gemini-patches.jar" "$extension_dir/manifest.mf" \
  -C "$extension_dir/resources" extensions
printf 'Built %s\n' "$BUILD_DIR/gemini-patches.jar"
