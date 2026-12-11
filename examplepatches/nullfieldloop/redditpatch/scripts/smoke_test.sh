#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APKM="${REDDIT_APKM:-/home/ramon/reddit/com.reddit.frontpage_2026.49.0-2649050_3arch_6dpi_23lang_019b073853f580d4ee34190ec4021ef8_apkmirror.com.apkm}"
MORPHE_JAR="${MORPHE_DESKTOP_JAR:-/home/ramon/.t3/projects/rifpatch/test/.cache/morphe-desktop-2.6.4-dev.1-all.jar}"
KEYSTORE="${MORPHE_KEYSTORE:-/home/ramon/.t3/projects/rifpatch/test/.cache/morphe-data/morphe.keystore}"
JAVA_BIN="${MORPHE_JAVA:-java21}"
OUT_DIR="${ROOT_DIR}/test/output"

MPP_FILE="$(ls -1 "${ROOT_DIR}"/patches/build/libs/patches-*.mpp | grep -vE '(-sources|-javadoc)\.mpp$' | head -n 1)"

if [[ ! -f "${MPP_FILE}" ]]; then
  echo "ERROR: .mpp bundle not found. Run ./gradlew :patches:buildAndroid first." >&2
  exit 1
fi
if [[ ! -f "${APKM}" ]]; then
  echo "ERROR: Target APKM not found at ${APKM}. Set REDDIT_APKM." >&2
  exit 1
fi
if [[ ! -f "${MORPHE_JAR}" ]]; then
  echo "ERROR: morphe-desktop JAR not found at ${MORPHE_JAR}. Set MORPHE_DESKTOP_JAR." >&2
  exit 1
fi

mkdir -p "${OUT_DIR}"

run_and_check() {
  local label="$1"
  shift
  echo "=== ${label} ==="
  local log
  log="$(mktemp)"
  if ! "$@" 2>&1 | tee "${log}"; then
    rm -f "${log}"
    exit 1
  fi
  if grep -qE '^ERROR:' "${log}"; then
    echo "FAIL: ${label} emitted Morphe ERROR diagnostics." >&2
    rm -f "${log}"
    exit 1
  fi
  rm -f "${log}"
}

run_and_check "[1/2] Smoke test: default patches" \
  "${JAVA_BIN}" -jar "${MORPHE_JAR}" patch \
  --validate \
  --patches "${MPP_FILE}" \
  --out "${OUT_DIR}/reddit-2026.49.0-default.apk" \
  --keystore "${KEYSTORE}" \
  "${APKM}"

run_and_check "[2/2] Smoke test: side-by-side clone (Change app name enabled)" \
  "${JAVA_BIN}" -jar "${MORPHE_JAR}" patch \
  --validate \
  --patches "${MPP_FILE}" \
  --enable "Change app name" \
  --out "${OUT_DIR}/reddit-2026.49.0-clone.apk" \
  --keystore "${KEYSTORE}" \
  "${APKM}"

echo "=== Smoke tests complete ==="
ls -lh "${OUT_DIR}/reddit-2026.49.0-default.apk" "${OUT_DIR}/reddit-2026.49.0-clone.apk"
