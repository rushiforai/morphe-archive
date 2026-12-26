#!/usr/bin/env bash
set -euo pipefail

# Reproducible builder for PatchLab AI DJ Signature Experience native Android DEX extension.
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ANDROID_SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
if [[ ! -d "${ANDROID_SDK}" && -d "/content/android-sdk" ]]; then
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

JAVA_SRC="${ROOT_DIR}/extensions/ai-dj/android/src/main/java/app/patchlab/music/aidj"
RES_OUT="${ROOT_DIR}/patches/src/main/resources/app/morphe/patches/music/aidj"
BUILD_TMP="$(mktemp -d)"
trap 'rm -rf "${BUILD_TMP}"' EXIT

mkdir -p "${BUILD_TMP}/classes" "${BUILD_TMP}/dex" "${RES_OUT}"

echo "[1/2] Compiling PatchLab AI DJ Java extension -> classes.dex (min-api 26)..."
javac --release 11 -cp "${ANDROID_JAR}" -d "${BUILD_TMP}/classes" "${JAVA_SRC}"/*.java
mapfile -t CLASS_FILES < <(find "${BUILD_TMP}/classes" -name '*.class' | sort)
"${D8_BIN}" --min-api 26 --lib "${ANDROID_JAR}" --output "${BUILD_TMP}/dex" "${CLASS_FILES[@]}"
cp "${BUILD_TMP}/dex/classes.dex" "${RES_OUT}/patchlab-aidj-ext.dex"
base64 -w 0 "${BUILD_TMP}/dex/classes.dex" > "${RES_OUT}/patchlab-aidj-ext.dex.b64"

echo "[2/2] Built ${RES_OUT}/patchlab-aidj-ext.dex ($(wc -c < "${RES_OUT}/patchlab-aidj-ext.dex") bytes)"
