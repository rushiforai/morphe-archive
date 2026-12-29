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
bash "$ROOT/scripts/lib/build-icons.sh" "$extension_dir"
# Each runtime class is its own extension DEX so each patch merges only what it uses.
# Compile constants separately so each APK gets only one provider and no extra runtime class.
provider_constants() {
  local dest="$extension_dir/$1"
  mkdir -p "$dest"
  cat > "$dest/MicrogConfig.java" <<EOF
package app.geminipatch.extension;
final class MicrogConfig {
    static final String VENDOR = "$2";
    static final String PACKAGE = VENDOR + ".android.gms";
    static final String ACCESS = VENDOR + ".gms.EXTENDED_ACCESS";
    static final String SERIES = "$3.";
    static final String LABEL = "$4";
    static final String PREF_SUFFIX = "$6";
    static final String INSTALL_PATH = "$5";
}
EOF
  javac -source 8 -target 8 -bootclasspath "$android_jar" -d "$dest" "$dest/MicrogConfig.java"
}
provider_constants legacy app.revanced 7 "microG RE" /tag/7.6.2 ""
provider_constants morphe8 app.morphe 8 "Morphe MicroG" /latest "_morphe8"
mkdir -p "$extension_dir/resources/extensions/morphe8" "$extension_dir/resources/extensions/auto"
mkdir -p "$extension_dir/auto"
javac -source 8 -target 8 -bootclasspath "$android_jar" -d "$extension_dir/auto" "$ROOT/extensions/src/main/java/app/geminipatch/extension/MicrogConfig.java"
jar cf "$extension_dir/auto/runtime.jar" -C "$extension_dir/auto" app
mkdir -p "$extension_dir/auto/dex"
"$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$android_jar" --output "$extension_dir/auto/dex" "$extension_dir/auto/runtime.jar"
cp "$extension_dir/auto/dex/classes.dex" "$extension_dir/resources/extensions/auto/provider.bin"
compile_extension() {
  local provider="$1"
  shift
  local source="$1" output="$2" work="$extension_dir/$2"
  mkdir -p "$work/classes" "$work/dex"
  javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android_jar" \
    -classpath "$extension_dir/$provider" -d "$work/classes" "$ROOT/extensions/src/main/java/app/geminipatch/extension/$source" "${@:3}"
  jar cf "$work/runtime.jar" -C "$work/classes" .
  "$JAVA" -cp "$ROOT/tools/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$android_jar" \
    --output "$work/dex" "$work/runtime.jar"
  # Keep raw extension DEX as an opaque resource so D8 does not treat it as patcher code.
  cp "$work/dex/classes.dex" "$extension_dir/resources/extensions/$output"
}
build_extension() {
  compile_extension legacy "$@"
  case "$2" in
    drive-selection.bin|microg-permissions.bin|gemini-location.bin)
      compile_extension morphe8 "$1" "morphe8/$2" "${@:3}"
      compile_extension auto "$1" "auto/$2" "${@:3}" ;;
  esac
}
"$ROOT/scripts/lib/generate-labels.sh" "$extension_dir/labels"
build_extension DriveSelection.java drive-selection.bin "$ROOT/extensions/src/main/java/app/geminipatch/extension/DriveAccess.java" "$ROOT/extensions/src/main/java/app/geminipatch/extension/DriveCatalog.java" "$ROOT/extensions/src/main/java/app/geminipatch/extension/DriveStyle.java" "$extension_dir/labels/DriveText.java"
drive_cp="$extension_dir/drive-selection.bin/classes"
javac -cp "$drive_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyDriveAccess.java"
"$JAVA" -cp "$extension_dir/tests:$drive_cp" app.geminipatch.extension.VerifyDriveAccess
build_extension MicrogPermissions.java microg-permissions.bin "$ROOT/extensions/src/main/java/app/geminipatch/extension/"{MicrogUpdates,AccountRefresh,DiscoverSignIn}.java "$extension_dir/labels/AccountText.java"
# Run against the compiled extension without packaging test classes in its DEX.
update_cp="$extension_dir/microg-permissions.bin/classes:$android_jar"
javac -cp "$update_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyMicrogUpdates.java"
"$JAVA" -cp "$extension_dir/tests:$update_cp" app.geminipatch.extension.VerifyMicrogUpdates 7
"$JAVA" -cp "$extension_dir/tests:$extension_dir/morphe8/microg-permissions.bin/classes:$android_jar" app.geminipatch.extension.VerifyMicrogUpdates 8
javac -cp "$update_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyDiscoverSignIn.java"
"$JAVA" -cp "$extension_dir/tests:$update_cp" app.geminipatch.extension.VerifyDiscoverSignIn
build_extension ConversationUpdateCompatibility.java conversation-update.bin
build_extension GeminiHaptics.java gemini-haptics.bin "$ROOT/extensions/src/main/java/app/geminipatch/extension/"{PatchedApps,PatchedAppsSettings,HideDiscover,BlackTheme,BlackPalette}.java "$extension_dir/labels/HapticText.java"
apps_cp="$extension_dir/gemini-haptics.bin/classes:$android_jar"
javac -encoding UTF-8 -cp "$apps_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyPatchedApps.java"
"$JAVA" -cp "$extension_dir/tests:$apps_cp" app.geminipatch.extension.VerifyPatchedApps
build_extension VoiceLanguages.java voice-languages.bin "$ROOT/extensions/src/main/java/app/geminipatch/extension/DeviceVoiceSearch.java"
voice_cp="$extension_dir/voice-languages.bin/classes:$android_jar"
javac -encoding UTF-8 -cp "$voice_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyVoiceLanguages.java"
"$JAVA" -cp "$extension_dir/tests:$voice_cp" app.geminipatch.extension.VerifyVoiceLanguages
build_extension GeminiLocationFallback.java gemini-location.bin
assistant_cp="$voice_cp:$extension_dir/gemini-location.bin/classes"
javac -encoding UTF-8 -cp "$assistant_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyAssistantFallbacks.java"
"$JAVA" -cp "$extension_dir/tests:$assistant_cp" app.geminipatch.extension.VerifyAssistantFallbacks
build_extension GeminiTaskHistory.java gemini-task-history.bin
history_cp="$extension_dir/gemini-task-history.bin/classes"
javac -cp "$history_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyTaskHistory.java"
"$JAVA" -cp "$extension_dir/tests:$history_cp" app.geminipatch.extension.VerifyTaskHistory
build_extension VideoGroups.java video-groups.bin "$extension_dir/labels/VideoText.java"
video_cp="$extension_dir/video-groups.bin/classes:$android_jar"
javac -encoding UTF-8 -cp "$video_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyVideoGroups.java"
"$JAVA" -cp "$extension_dir/tests:$video_cp" app.geminipatch.extension.VerifyVideoGroups
build_extension PatchPair.java patch-pair.bin "$extension_dir/labels/PairText.java"
pair_cp="$extension_dir/patch-pair.bin/classes:$android_jar"
javac -cp "$pair_cp" -d "$extension_dir/tests" "$ROOT/scripts/java/VerifyPatchPair.java"
"$JAVA" -cp "$extension_dir/tests:$pair_cp" app.geminipatch.extension.VerifyPatchPair
version="$(jq -er '.version' "$ROOT/patches-bundle.json")"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9a-z-]+(\.[0-9a-z-]+)*)?$ ]] || fail 'Invalid bundle version'
printf 'package app.morphe.patches.google.common\ninternal const val MPP_VERSION = "%s"\n' "$version" > "$extension_dir/BundleVersion.kt"
"$KOTLINC" "$ROOT/src/main/kotlin" "$extension_dir/BundleVersion.kt" -cp "$MORPHE_API" -d "$BUILD_DIR/gemini-patches.jar"
printf 'Patcher-Version: %s\n' "$MORPHE_PATCHER_API_VERSION" > "$extension_dir/manifest.mf"
mkdir -p "$extension_dir/resources/META-INF/morphe"
"$JAVA" -cp "$MORPHE_API" "$ROOT/scripts/java/BuildPatchIndex.java" \
  "$BUILD_DIR/gemini-patches.jar" "$extension_dir/resources/META-INF/morphe/patch-classes"
jar ufm "$BUILD_DIR/gemini-patches.jar" "$extension_dir/manifest.mf" \
  -C "$extension_dir/resources" extensions -C "$extension_dir/resources" META-INF/morphe/patch-classes
printf 'Built %s\n' "$BUILD_DIR/gemini-patches.jar"
