#!/usr/bin/env bash
set -euo pipefail

# Reproducible builder for PatchLab Obsidian Advanced native Android DEX extension
# and TypeScript/CSS WebView runtime.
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

JAVA_SRC="${ROOT_DIR}/extensions/obsidian/android/src/main/java/app/patchlab/obsidian"
TS_ROOT="${ROOT_DIR}/extensions/obsidian/typescript"
RES_OUT="${ROOT_DIR}/patches/src/main/resources/app/morphe/patches/obsidian"
BUILD_TMP="$(mktemp -d)"
trap 'rm -rf "${BUILD_TMP}"' EXIT

mkdir -p "${BUILD_TMP}/classes" "${BUILD_TMP}/dex" "${RES_OUT}/web"

echo "[1/3] Compiling Android Java extension -> classes.dex (min-api 23) using $(basename "$(dirname "${ANDROID_JAR}")") / $(basename "$(dirname "${D8_BIN}")")..."
javac --release 11 -cp "${ANDROID_JAR}" -d "${BUILD_TMP}/classes" "${JAVA_SRC}"/*.java
mapfile -t CLASS_FILES < <(find "${BUILD_TMP}/classes" -name '*.class' | sort)
"${D8_BIN}" --min-api 23 --lib "${ANDROID_JAR}" --output "${BUILD_TMP}/dex" "${CLASS_FILES[@]}"
cp "${BUILD_TMP}/dex/classes.dex" "${RES_OUT}/patchlab-obsidian-ext.dex"
base64 -w 0 "${BUILD_TMP}/dex/classes.dex" > "${RES_OUT}/patchlab-obsidian-ext.dex.b64"

echo "[2/3] Compiling TypeScript runtime -> patchlab-runtime.js..."
if command -v tsc >/dev/null 2>&1; then
  tsc -p "${TS_ROOT}/tsconfig.json"
else
  npx --yes -p typescript tsc -p "${TS_ROOT}/tsconfig.json"
fi
{
  echo "/* PatchLab Obsidian Advanced Runtime — Built from TypeScript */"
  for jf in "${TS_ROOT}"/dist/*.js; do
    echo ""
    echo "/* === $(basename "${jf}") === */"
    cat "${jf}"
  done
} > "${RES_OUT}/web/patchlab-runtime.js"

echo "[3/3] Validating JS syntax & running runtime verification tests..."
node --check "${RES_OUT}/web/patchlab-preboot.js"
node --check "${RES_OUT}/web/patchlab-runtime.js"
if [[ -f "${ROOT_DIR}/extensions/obsidian/test_runtime.mjs" ]]; then
  (cd "${ROOT_DIR}" && node extensions/obsidian/test_runtime.mjs)
fi
echo "Done: ${RES_OUT}/patchlab-obsidian-ext.dex + web runtime ready."
