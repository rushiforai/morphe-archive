#!/usr/bin/env bash
# Builds the patches, patches the Twitch APKM with the Morphe Desktop CLI and installs it with adb.
#
# Usage: scripts/patch-and-install.sh [--apk FILE] [--serial SERIAL] [--no-install] [--skip-build]
set -euo pipefail

CLI_VERSION="${CLI_VERSION:-2.5.0}"
APK=""
SERIAL=""
INSTALL=1
BUILD=1

while [ $# -gt 0 ]; do
    case "$1" in
        --apk) APK="$2"; shift 2 ;;
        --serial) SERIAL="$2"; shift 2 ;;
        --no-install) INSTALL=0; shift ;;
        --skip-build) BUILD=0; shift ;;
        -h|--help) sed -n '2,5p' "$0"; exit 0 ;;
        *) echo "Unknown option: $1" >&2; exit 2 ;;
    esac
done

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
step() { printf '\033[36m==> %s\033[0m\n' "$*"; }

# 1. Build.
if [ "$BUILD" = 1 ]; then
    step "Building patches"
    ./gradlew build --console=plain -q
fi
MPP="$(ls -t patches/build/libs/*.mpp 2>/dev/null | grep -vE -- '-(sources|javadoc)\.mpp$' | head -n1 || true)"
[ -n "$MPP" ] || { echo "No .mpp found in patches/build/libs. Run without --skip-build." >&2; exit 1; }

# 2. Morphe Desktop CLI.
CLI="$(ls -t tools/morphe-desktop-*-all.jar 2>/dev/null | head -n1 || true)"
if [ -z "$CLI" ]; then
    step "Downloading Morphe Desktop $CLI_VERSION"
    mkdir -p tools
    CLI="tools/morphe-desktop-$CLI_VERSION-all.jar"
    curl -fL -o "$CLI" "https://github.com/MorpheApp/morphe-desktop/releases/download/v$CLI_VERSION/morphe-desktop-$CLI_VERSION-all.jar"
fi

# 3. Input APKM.
if [ -z "$APK" ]; then
    APK="$(ls -t apk/*.apkm apk/*.apk 2>/dev/null | head -n1 || true)"
    [ -n "$APK" ] || { echo "Put the Twitch 32.3.0 .apkm into apk/ or pass --apk." >&2; exit 1; }
fi

# 4. Patch. The CLI keeps its signing key in tools/morphe-data/morphe.keystore.
#    Keep that file: updates of the patched app must be signed with the same key.
OUT="build/patched/twitch-patched.apk"
mkdir -p build/patched
step "Patching $(basename "$APK")"
java -jar "$CLI" patch -p "$MPP" -o "$OUT" -t build/patch-tmp "$APK"

if [ "$INSTALL" = 0 ]; then
    step "Done: $OUT"
    exit 0
fi

# 5. Install.
mapfile -t DEVICES < <(adb devices | awk -F'\t' '$2 == "device" { print $1 }')
[ "${#DEVICES[@]}" -gt 0 ] || { echo "No adb device. Connect the phone with USB debugging on, or use --no-install." >&2; exit 1; }
if [ -z "$SERIAL" ]; then
    [ "${#DEVICES[@]}" -eq 1 ] || { echo "Several devices are connected. Pass --serial: ${DEVICES[*]}" >&2; exit 1; }
    SERIAL="${DEVICES[0]}"
fi
step "Installing to $SERIAL"
RESULT="$(adb -s "$SERIAL" install -r "$OUT" 2>&1 || true)"
echo "$RESULT"
if echo "$RESULT" | grep -qE 'INSTALL_FAILED_UPDATE_INCOMPATIBLE|signatures do not match'; then
    echo "The installed Twitch is signed with another key (for example the Play Store version)." >&2
    echo "Uninstall it first:  adb -s $SERIAL uninstall tv.twitch.android.app" >&2
    exit 1
fi
echo "$RESULT" | grep -q Success || { echo "Install failed." >&2; exit 1; }
step "Installed."
