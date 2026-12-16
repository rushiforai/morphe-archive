#!/usr/bin/env bash
# Runs scripts/colab/build_factory.ipynb headlessly on a Google Colab VM via the `colab` CLI.
set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
NOTEBOOK="${SCRIPT_DIR}/build_factory.ipynb"
REPO_SLUG="mjyoke1111/gphotos-ultimate"; REF="main"; SESSION="gphotos-nightly-$(date -u +%Y%m%dT%H%M)"
OUT_DIR="${REPO_ROOT}/dist/nightly"; UPLOAD_RELEASE="0"; RELEASE_TAG=""; KEEP_SESSION="0"; TOKEN_FILE=""

usage() { echo "Usage: run_nightly.sh [--ref REF] [--session NAME] [--out DIR] [--upload-release] [--release-tag TAG] [--token-file PATH] [--keep-session] [--repo OWNER/NAME]"; }
while [[ $# -gt 0 ]]; do
  case "$1" in
    --ref) REF="${2:?}"; shift 2 ;; --session) SESSION="${2:?}"; shift 2 ;; --out) OUT_DIR="${2:?}"; shift 2 ;;
    --upload-release) UPLOAD_RELEASE="1"; shift ;; --release-tag) RELEASE_TAG="${2:?}"; shift 2 ;;
    --token-file) TOKEN_FILE="${2:?}"; shift 2 ;; --keep-session) KEEP_SESSION="1"; shift ;; --repo) REPO_SLUG="${2:?}"; shift 2 ;;
    -h|--help) usage; exit 0 ;; *) echo "unknown argument: $1" >&2; usage >&2; exit 1 ;;
  esac
done

log() { printf '[nightly] %s\n' "$*"; }; die() { printf '[nightly] ERROR: %s\n' "$*" >&2; exit 1; }
if [[ -z "${GITHUB_TOKEN:-}" ]]; then
  cand="${TOKEN_FILE:-$HOME/.dsh/.env}"; [[ -z "$TOKEN_FILE" && ! -f "$cand" ]] && cand="$HOME/.env"
  [[ -f "$cand" ]] && grep -q '^GITHUB_TOKEN=' "$cand" || die "no GITHUB_TOKEN in env or $cand"
  export GITHUB_TOKEN="$(grep -E '^GITHUB_TOKEN=' "$cand" | head -n1 | cut -d= -f2- | tr -d "\"' ")"
fi

command -v colab >/dev/null 2>&1 || { echo "TODO: install colab CLI to execute $NOTEBOOK"; exit 0; }
PROBE_OK=0
for _a in 1 2 3; do
  case "$(colab exec --help 2>&1 || true)" in *'--file'*) PROBE_OK=1; break ;; esac; sleep 5
done
[[ $PROBE_OK -eq 1 ]] || { echo "TODO: colab exec --file unsupported; execute $NOTEBOOK via jupyter nbconvert"; exit 0; }
[[ -f "$NOTEBOOK" ]] || die "notebook missing: $NOTEBOOK"

SESSION_CREATED=0
cleanup() { [[ "$SESSION_CREATED" == "1" && "$KEEP_SESSION" != "1" ]] && colab stop -s "${SESSION}" >/dev/null 2>&1 || true; }
trap cleanup EXIT

NEW_OUT="$(colab new -s "${SESSION}" 2>&1)" || { printf '%s\n' "$NEW_OUT" >&2; die "colab new -s ${SESSION} failed"; }
SESSION_CREATED=1
DEST="${OUT_DIR}/$(date -u +%Y%m%dT%H%M%S)-${REF//\//-}"; mkdir -p "$DEST"; EXEC_LOG="${DEST}/colab-exec.log"

EXEC_RC=0
for attempt in 1 2; do
  EXEC_RC=0
  colab exec -s "${SESSION}" -f "${NOTEBOOK}" --timeout 900 --env "GITHUB_TOKEN=${GITHUB_TOKEN}" --env "FACTORY_REPO=${REPO_SLUG}" \
    --env "FACTORY_REF=${REF}" --env "FACTORY_UPLOAD_RELEASE=${UPLOAD_RELEASE}" --env "FACTORY_RELEASE_TAG=${RELEASE_TAG}" \
    2>&1 | tee -a "${EXEC_LOG}" || EXEC_RC=$?
  [[ $EXEC_RC -eq 0 ]] && break
  [[ $attempt -lt 2 ]] && colab restart-kernel -s "${SESSION}" >/dev/null 2>&1 || true
done
[[ $EXEC_RC -eq 0 ]] || die "notebook failed (rc=${EXEC_RC}); see ${EXEC_LOG}"

OUTPUT_NB="${SCRIPT_DIR}/build_factory_output.ipynb"
[[ -f "$OUTPUT_NB" ]] || die "missing ${OUTPUT_NB}"
grep -q 'FACTORY-RESULT: FAIL' "${EXEC_LOG}" && { grep -m1 -A3 'FACTORY-RESULT: FAIL' "${EXEC_LOG}" >&2 || true; die "cell failed (${EXEC_LOG})"; }
grep -q 'FACTORY-RESULT: OK' "${EXEC_LOG}" || die "missing FACTORY-RESULT: OK (${EXEC_LOG})"

for f in manifest.json SHA256SUMS.txt; do colab download -s "${SESSION}" "/content/factory-artifacts/${f}" "${DEST}/${f}" >/dev/null 2>&1 || die "download failed: ${f}"; done
ARTIFACT_NAME="$(python3 -c "import json; print(json.load(open('${DEST}/manifest.json'))['artifacts'][0]['name'])")"
VERSION="$(python3 -c "import json; print(json.load(open('${DEST}/manifest.json'))['version'])")"
COMMIT="$(python3 -c "import json; print(json.load(open('${DEST}/manifest.json'))['commit'])")"
for f in "$ARTIFACT_NAME" patches-list.json patches-bundle.json; do colab download -s "${SESSION}" "/content/factory-artifacts/${f}" "${DEST}/${f}" >/dev/null 2>&1 || die "download failed: ${f}"; done
mv "$OUTPUT_NB" "${DEST}/executed-build_factory.ipynb"
(cd "$DEST" && sha256sum -c SHA256SUMS.txt) || die "sha256 mismatch"
log "OK — ${VERSION} @ ${COMMIT} -> ${DEST}/${ARTIFACT_NAME}"
