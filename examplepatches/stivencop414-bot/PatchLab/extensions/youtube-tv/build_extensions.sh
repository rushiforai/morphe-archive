#!/usr/bin/env bash
set -euo pipefail

# Reproducible builder for PatchLab YouTube for Android TV native Android DEX extension.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ANDROID_SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
if [[ ! -d "${ANDROID_SDK}" && -d "/root/vps/android-sdk" ]]; then
  ANDROID_SDK="/root/vps/android-sdk"
elif [[ ! -d "${ANDROID_SDK}" && -d "/content/android-sdk" ]]; then
  ANDROID_SDK="/content/android-sdk"
fi

ANDROID_JAR="$(ls -1 "${ANDROID_SDK}"/platforms/android-*/android.jar 2>/dev/null | sort -V | tail -n 1 || true)"
D8_BIN="$(ls -1 "${ANDROID_SDK}"/build-tools/*/d8 2>/dev/null | sort -V | tail -n 1 || true)"

if [[ -z "${ANDROID_JAR}" || ! -f "${ANDROID_JAR}" ]]; then
  echo "ERROR: android.jar not found under ${ANDROID_SDK}/platforms/" >&2
  exit 1
fi
if [[ -z "${D8_BIN}" || ! -x "${D8_BIN}" ]]; then
  echo "ERROR: d8 not found under ${ANDROID_SDK}/build-tools/" >&2
  exit 1
fi

JAVA_SRC="${ROOT_DIR}/extensions/youtube-tv/android/src/main/java"
COMPILE_ONLY_SRC="${ROOT_DIR}/extensions/youtube-tv/android/src/compileOnly/java"
RES_OUT="${ROOT_DIR}/patches/src/main/resources/app/morphe/patches/youtubetv"
BUILD_TMP="$(mktemp -d)"
trap 'rm -rf "${BUILD_TMP}"' EXIT

mkdir -p "${BUILD_TMP}/stub-classes" "${BUILD_TMP}/classes" "${BUILD_TMP}/dex" "${RES_OUT}"

mapfile -t STUB_FILES < <(find "${COMPILE_ONLY_SRC}" -name '*.java' | sort)
javac --release 11 -encoding UTF-8 -cp "${ANDROID_JAR}" -d "${BUILD_TMP}/stub-classes" "${STUB_FILES[@]}"

mapfile -t JAVA_FILES < <(find "${JAVA_SRC}" -name '*.java' | sort)
echo "[1/2] Compiling ${#JAVA_FILES[@]} PatchLab YouTube TV Java extension files -> classes.dex (min-api 26)..."
javac --release 11 -encoding UTF-8 -cp "${ANDROID_JAR}:${BUILD_TMP}/stub-classes" -d "${BUILD_TMP}/classes" "${JAVA_FILES[@]}"

mapfile -t CLASS_FILES < <(find "${BUILD_TMP}/classes" -name '*.class' | sort)
"${D8_BIN}" --min-api 26 --lib "${ANDROID_JAR}" --lib "${BUILD_TMP}/stub-classes" --output "${BUILD_TMP}/dex" "${CLASS_FILES[@]}"
cp "${BUILD_TMP}/dex/classes.dex" "${RES_OUT}/patchlab-youtubetv-ext.dex"
base64 -w 0 "${BUILD_TMP}/dex/classes.dex" > "${RES_OUT}/patchlab-youtubetv-ext.dex.b64"

echo "[2/2] Built ${RES_OUT}/patchlab-youtubetv-ext.dex ($(wc -c < "${RES_OUT}/patchlab-youtubetv-ext.dex") bytes)"
