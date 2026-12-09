#!/usr/bin/env bash
#
# Nightly / ad-hoc build factory wrapper — runs scripts/colab/build_factory.ipynb
# headlessly on a Google Colab VM through the local `colab` CLI.
#
# Real verb discovered (colab-cli 0.8.0): notebooks are executed by
#   colab exec -s <session> -f <notebook.ipynb> [--env K=V ...]
# which runs every code cell on the VM and saves the executed notebook next to
# the input as <name>_output.ipynb. `colab run` only takes .py scripts, so this
# wrapper uses new -> exec -> download -> stop.
#
# Exit codes: 0 success (or explicit unsupported-CLI TODO), 1 any real failure.
# The token is read from the environment or a token file and is never printed,
# logged, or embedded in the notebook.

set -Eeuo pipefail

REPO_SLUG_DEFAULT="mjyoke1111/gphotos-ultimate"
SESSION_DEFAULT="gphotos-nightly-$(date -u +%Y%m%dT%H%M)"

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd -- "${SCRIPT_DIR}/../.." && pwd)"
NOTEBOOK="${SCRIPT_DIR}/build_factory.ipynb"

REPO_SLUG="${REPO_SLUG_DEFAULT}"
REF="main"
SESSION="${SESSION_DEFAULT}"
OUT_DIR="${REPO_ROOT}/dist/nightly"
UPLOAD_RELEASE="0"
RELEASE_TAG=""
KEEP_SESSION="0"
TOKEN_FILE=""

usage() {
  sed -n '2,20p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
  cat <<'USAGE'

Usage: run_nightly.sh [--ref REF] [--session NAME] [--out DIR]
                      [--upload-release] [--release-tag TAG]
                      [--token-file PATH] [--keep-session] [--repo OWNER/NAME]

  --ref REF            branch/tag/SHA to build            (default: main)
  --session NAME       Colab session name                 (default: gphotos-nightly-<utc-ts>)
  --out DIR            download artifacts here            (default: <repo>/dist/nightly)
  --upload-release     attach artifacts to a prerelease   (default: off)
  --release-tag TAG    explicit tag when --upload-release
  --token-file PATH    file with a line  GITHUB_TOKEN=... (default: $GITHUB_TOKEN,
                       else ~/.dsh/.env if present)
  --keep-session       do not `colab stop` at the end (debug)
  --repo OWNER/NAME    repository slug                    (default: mjyoke1111/gphotos-ultimate)

Exit codes: 0 = built (or CLI unsupported + printed manual steps), 1 = failure.
USAGE
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --ref)            REF="${2:?}"; shift 2 ;;
    --session)        SESSION="${2:?}"; shift 2 ;;
    --out)            OUT_DIR="${2:?}"; shift 2 ;;
    --upload-release) UPLOAD_RELEASE="1"; shift ;;
    --release-tag)    RELEASE_TAG="${2:?}"; shift 2 ;;
    --token-file)     TOKEN_FILE="${2:?}"; shift 2 ;;
    --keep-session)   KEEP_SESSION="1"; shift ;;
    --repo)           REPO_SLUG="${2:?}"; shift 2 ;;
    -h|--help)        usage; exit 0 ;;
    *) echo "unknown argument: $1" >&2; usage >&2; exit 1 ;;
  esac
done

log()  { printf '[nightly] %s\n' "$*"; }
warn() { printf '[nightly] WARNING: %s\n' "$*" >&2; }
die()  { printf '[nightly] ERROR: %s\n' "$*" >&2; exit 1; }

# ---------------------------------------------------------------------------
# 0. Token: env var first, then token file. Never echoed.
# ---------------------------------------------------------------------------
resolve_token() {
  if [[ -n "${GITHUB_TOKEN:-}" ]]; then
    TOKEN_SOURCE="env:GITHUB_TOKEN"
    return
  fi
  local candidate="${TOKEN_FILE:-$HOME/.dsh/.env}"
  if [[ -z "$TOKEN_FILE" && ! -f "$candidate" ]]; then
    candidate="$HOME/.env"
  fi
  if [[ -f "$candidate" ]] && grep -q '^GITHUB_TOKEN=' "$candidate"; then
    GITHUB_TOKEN="$(grep -E '^GITHUB_TOKEN=' "$candidate" | head -n1 | cut -d= -f2- | tr -d '"' | tr -d "'" | tr -d ' ')"
    export GITHUB_TOKEN
    TOKEN_SOURCE="file:$(basename "$candidate")"
    return
  fi
  die "no GITHUB_TOKEN (env or token file). The repo is private, so the notebook cannot clone without it."
}
resolve_token
log "token: resolved (${TOKEN_SOURCE}, length ${#GITHUB_TOKEN})"

# ---------------------------------------------------------------------------
# 1. CLI presence and notebook capability. If either is missing we print the
#    exact manual commands and exit 0 with a TODO — never fake a build.
# ---------------------------------------------------------------------------
if ! command -v colab >/dev/null 2>&1; then
  cat <<'MANUAL'
TODO: the `colab` CLI is not installed, so the nightly factory could not run.
Manual command (from this repo, on a machine with `colab` authenticated):

    colab new -s gphotos-nightly-manual
    colab exec -s gphotos-nightly-manual -f scripts/colab/build_factory.ipynb \
        --timeout 900 --env GITHUB_TOKEN=$GITHUB_TOKEN --env FACTORY_REF=main
    colab download -s gphotos-nightly-manual /content/factory-artifacts/manifest.json .
    colab download -s gphotos-nightly-manual /content/factory-artifacts/SHA256SUMS.txt .
    colab download -s gphotos-nightly-manual \
        /content/factory-artifacts/$(python3 -c "import json;print(json.load(open('manifest.json'))['artifacts'][0]['name'])") .
    colab stop -s gphotos-nightly-manual

See docs/BUILD_FACTORY.md for the full verification checklist.
MANUAL
  exit 0
fi

# The CLI transiently fails on this network, so the probe retries before
# concluding anything. NOTE: never `colab exec --help | grep -q` here — grep -q
# closes the pipe on first match, the CLI dies on SIGPIPE mid-write, and
# `set -o pipefail` turns that into a false "no --file option" verdict.
EXEC_HELP=""
PROBE_OK=0
for _attempt in 1 2 3; do
  EXEC_HELP="$(colab exec --help 2>&1 || true)"
  case "$EXEC_HELP" in
    *'--file'*) PROBE_OK=1; break ;;
  esac
  warn "colab exec --help gave no --file option (attempt ${_attempt}/3) — retrying in 5s"
  sleep 5
done

if [[ $PROBE_OK -ne 1 ]]; then
  cat <<'MANUAL'
TODO: this `colab` CLI build cannot execute notebooks (`colab exec` has no
--file option), so the nightly factory could not run. Manual commands:

    jupyter nbconvert --to notebook --execute scripts/colab/build_factory.ipynb \
        --output executed.ipynb   # on any machine with Colab access + GITHUB_TOKEN
    # or upgrade the CLI (pip install -U google-colab-cli) and re-run this script.
MANUAL
  exit 0
fi

[[ -f "$NOTEBOOK" ]] || die "notebook missing: $NOTEBOOK"
command -v python3 >/dev/null 2>&1 || die "python3 required to parse manifest.json"

# ---------------------------------------------------------------------------
# 2. Session lifecycle. Every exit path stops the VM unless --keep-session.
# ---------------------------------------------------------------------------
SESSION_CREATED=0
cleanup() {
  if [[ "$SESSION_CREATED" == "1" && "$KEEP_SESSION" != "1" ]]; then
    log "stopping session ${SESSION} (idle VMs burn compute units)"
    colab stop -s "${SESSION}" >/dev/null 2>&1 || warn "colab stop failed — run it manually: colab stop -s ${SESSION}"
  elif [[ "$KEEP_SESSION" == "1" ]]; then
    log "session kept for debugging: colab url -s ${SESSION}"
  fi
}
trap cleanup EXIT

log "provisioning Colab VM (${SESSION}, CPU standard shape — a JVM build gains nothing from a GPU)"
# Do not swallow this output: `colab new` fails loudly for real reasons
# (assignment cap, exhausted compute units) and the operator needs the text.
if ! NEW_OUT="$(colab new -s "${SESSION}" 2>&1)"; then
  printf '%s\n' "${NEW_OUT}" >&2
  die "colab new -s ${SESSION} failed (output above). Check: colab sessions (stale VMs to stop), colab usage (balance / active-assignment cap)."
fi
SESSION_CREATED=1

# ---------------------------------------------------------------------------
# 3. Execute the notebook. `colab exec` drops the websocket occasionally
#    (RuntimeError: Connection was lost) — retry once after a kernel restart.
# ---------------------------------------------------------------------------
ENV_ARGS=(
  --env "GITHUB_TOKEN=${GITHUB_TOKEN}"
  --env "FACTORY_REPO=${REPO_SLUG}"
  --env "FACTORY_REF=${REF}"
  --env "FACTORY_UPLOAD_RELEASE=${UPLOAD_RELEASE}"
  --env "FACTORY_RELEASE_TAG=${RELEASE_TAG}"
)

STAMP="$(date -u +%Y%m%dT%H%M%S)"
DEST="${OUT_DIR}/${STAMP}-${REF//\//-}"
mkdir -p "$DEST"
EXEC_LOG="${DEST}/colab-exec.log"

EXEC_RC=0
for attempt in 1 2; do
  log "executing notebook (attempt ${attempt}/2, idle-timeout 15 min)"
  # tee so the verdict markers below are read from the streamed output, not
  # from the executed .ipynb (whose cell *sources* also contain the marker text).
  # `... || EXEC_RC=$?` not `if ...; then`: the exit code is captured explicitly,
  # because an `if` statement reports its own status, not the command's.
  EXEC_RC=0
  colab exec -s "${SESSION}" -f "${NOTEBOOK}" --timeout 900 "${ENV_ARGS[@]}" 2>&1 \
    | tee -a "${EXEC_LOG}" || EXEC_RC=$?
  if [[ $EXEC_RC -eq 0 ]]; then break; fi
  if [[ $attempt -lt 2 ]]; then
    warn "colab exec failed (rc=${EXEC_RC}) — restarting kernel and retrying once"
    colab restart-kernel -s "${SESSION}" >/dev/null 2>&1 || true
  fi
done

if [[ $EXEC_RC -ne 0 ]]; then
  die "notebook execution failed after retry (rc=${EXEC_RC}). Full stream: ${EXEC_LOG} · session log: colab log -s ${SESSION}"
fi

OUTPUT_NB="${SCRIPT_DIR}/build_factory_output.ipynb"
[[ -f "$OUTPUT_NB" ]] || die "no ${OUTPUT_NB} produced — the CLI reported success but wrote no executed notebook; do not trust this run"

# A raising cell does not stop the notebook (colab exec keeps going), so the
# verdict is a marker in the streamed output.
if grep -q 'FACTORY-RESULT: FAIL' "${EXEC_LOG}"; then
  grep -m1 -A3 'FACTORY-RESULT: FAIL' "${EXEC_LOG}" >&2 || true
  die "a cell failed loudly — see ${EXEC_LOG} (the build did not complete)"
fi
grep -q 'FACTORY-RESULT: OK' "${EXEC_LOG}" || die "no FACTORY-RESULT: OK marker — the run did not reach the end; do not trust it"

# ---------------------------------------------------------------------------
# 4. Pull the artifacts down. The notebook guarantees these fixed paths.
# ---------------------------------------------------------------------------

for f in manifest.json SHA256SUMS.txt; do
  colab download -s "${SESSION}" "/content/factory-artifacts/${f}" "${DEST}/${f}" \
    >/dev/null 2>&1 || die "could not download ${f} from the VM"
done

ARTIFACT_NAME="$(python3 -c "import json,sys; m=json.load(open('${DEST}/manifest.json')); print(m['artifacts'][0]['name'])")"
VERSION="$(python3 -c "import json;      print(json.load(open('${DEST}/manifest.json'))['version'])")"
COMMIT="$(python3 -c "import json;       print(json.load(open('${DEST}/manifest.json'))['commit'])")"

for f in "$ARTIFACT_NAME" patches-list.json patches-bundle.json; do
  colab download -s "${SESSION}" "/content/factory-artifacts/${f}" "${DEST}/${f}" \
    >/dev/null 2>&1 || die "could not download ${f} from the VM"
done

mv "$OUTPUT_NB" "${DEST}/executed-build_factory.ipynb"

# ---------------------------------------------------------------------------
# 5. Verify locally: byte-for-byte checksum match, in the download directory.
# ---------------------------------------------------------------------------
( cd "$DEST" && sha256sum -c SHA256SUMS.txt ) || die "sha256 mismatch after download — artifact is corrupt, do not install it"

log "OK — build ${VERSION} of ${REPO_SLUG}@${COMMIT}"
log "artifact  : ${DEST}/${ARTIFACT_NAME}"
log "checksums : ${DEST}/SHA256SUMS.txt (verified)"
log "manifest  : ${DEST}/manifest.json"
log "run log   : ${DEST}/executed-build_factory.ipynb"
log "next      : install-test in Morphe Manager per docs/BUILD_FACTORY.md before trusting the build"
