#!/usr/bin/env bash
# Builds the published custom theme preview bundle from a folder of preview images, and checks the
# result against the SHA-256 the runtime pins before anyone replaces the committed archive.
#
# The bundle is 7.6 MB of JPEGs and lives in release-assets/custom-theme-previews/v1/ because the
# images inside it cannot be rebuilt byte-for-byte from upstream: the pack files hold full-size
# images, and the bundle holds resized JPEGs. So the archive stays in the tree, and this script
# makes every rebuild explicit: it writes into a scratch folder, compares the SHA-256 with the
# recorded one, and only touches the release folder when asked and when the bytes match.
#
# `--from-zip` extracts the previews of the committed archive into a scratch folder first, which is
# the round-trip check: it proves this machine reproduces the published bytes from the archive.
#
# Usage:
#   tools/custom-theme-previews/build-bundle.sh --previews <folder> [--write]
#   tools/custom-theme-previews/build-bundle.sh --from-zip [archive] [--write]
#
# Options:
#   --previews DIR   Folder of <pack>/<name>-<hash>.jpg files, one per catalog preview.
#   --from-zip FILE  Take the previews from this archive instead (default: the committed v1 zip).
#   --catalog FILE   Pack catalog (default: src/main/resources/custom-theme-assets/catalog.json).
#   --output DIR     Release folder (default: release-assets/custom-theme-previews/v1).
#   --version NAME   Bundle version (default: v1).
#   --write          Replace the archive and manifest in --output after the SHA-256 matches. Without
#                    it the check runs against a scratch folder and the tree stays untouched.
#   --allow-new-sha  Let --write record a new SHA-256. The runtime pin and its test must change too.
#
# Env: PWSH (pwsh or powershell.exe to use), PYTHON (python3 or python to use).
#
# Exit status: 0 when the rebuilt archive matches the recorded SHA-256 (or a new one was allowed),
# 1 on a mismatch or a build failure, 2 on a usage error.
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "${HERE}/../.." && pwd)"

PREVIEWS=""
FROM_ZIP=""
CATALOG="${REPO_DIR}/src/main/resources/custom-theme-assets/catalog.json"
OUTPUT="${REPO_DIR}/release-assets/custom-theme-previews/v1"
VERSION="v1"
WRITE=0
ALLOW_NEW_SHA=0

usage() {
    sed -n '16,34p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//' >&2
    exit 2
}

while [ "$#" -gt 0 ]; do
    case "$1" in
        --previews) PREVIEWS="${2:-}"; shift 2 ;;
        --from-zip)
            # The path is optional: the next argument is a path only when it is not an option.
            if [ "$#" -ge 2 ] && [ "${2#--}" = "$2" ]; then
                FROM_ZIP="${2}"
                shift 2
            else
                FROM_ZIP="${OUTPUT}/custom-theme-previews-${VERSION}.zip"
                shift
            fi
            ;;
        --catalog) CATALOG="${2:-}"; shift 2 ;;
        --output) OUTPUT="${2:-}"; shift 2 ;;
        --version) VERSION="${2:-}"; shift 2 ;;
        --write) WRITE=1; shift ;;
        --allow-new-sha) ALLOW_NEW_SHA=1; shift ;;
        -h|--help) usage ;;
        *) echo "error: unknown argument: $1" >&2; usage ;;
    esac
done

if [ -n "${PREVIEWS}" ] && [ -n "${FROM_ZIP}" ]; then
    echo "error: pass --previews or --from-zip, not both." >&2
    exit 2
fi
if [ -z "${PREVIEWS}" ] && [ -z "${FROM_ZIP}" ]; then
    echo "error: pass --previews <folder> or --from-zip [archive]." >&2
    exit 2
fi

PWSH_BIN="${PWSH:-}"
if [ -z "${PWSH_BIN}" ]; then
    for candidate in pwsh powershell.exe pwsh.exe powershell; do
        if command -v "${candidate}" >/dev/null 2>&1; then
            PWSH_BIN="${candidate}"
            break
        fi
    done
fi
if [ -z "${PWSH_BIN}" ]; then
    echo "error: PowerShell is required to run tools/custom-theme-previews/build-release.ps1." >&2
    echo "error: install PowerShell 7 (pwsh) or run the script on Windows." >&2
    exit 1
fi

PYTHON="${PYTHON:-}"
if [ -z "${PYTHON}" ]; then
    for candidate in python3 python; do
        if command -v "${candidate}" >/dev/null 2>&1 &&
            "${candidate}" -c 'import sys' >/dev/null 2>&1; then
            PYTHON="${candidate}"
            break
        fi
    done
fi
[ -n "${PYTHON}" ] || { echo "error: Python 3 is required to read the manifests." >&2; exit 1; }

[ -f "${CATALOG}" ] || { echo "error: catalog not found: ${CATALOG}" >&2; exit 1; }

WORK_DIR="$(mktemp -d "${REPO_DIR}/build/custom-theme-previews-XXXXXX")"
cleanup() { rm -rf "${WORK_DIR}"; }
trap cleanup EXIT

if [ -n "${FROM_ZIP}" ]; then
    [ -f "${FROM_ZIP}" ] || { echo "error: archive not found: ${FROM_ZIP}" >&2; exit 1; }
    PREVIEWS="${WORK_DIR}/previews"
    echo "Extracting previews from $(basename "${FROM_ZIP}")"
    "${PYTHON}" - "${FROM_ZIP}" "${PREVIEWS}" <<'PY'
import sys
import zipfile
from pathlib import Path

archive, target = sys.argv[1], Path(sys.argv[2])
with zipfile.ZipFile(archive) as bundle:
    entries = [name for name in bundle.namelist() if name.startswith("previews/")]
    if not entries:
        raise SystemExit(f"error: {archive} holds no previews/ entries")
    for name in entries:
        out = target / name[len("previews/"):]
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_bytes(bundle.read(name))
print(f"extracted {len(entries)} preview files")
PY
fi

[ -d "${PREVIEWS}" ] || { echo "error: preview folder not found: ${PREVIEWS}" >&2; exit 1; }

BUILD_DIR="${WORK_DIR}/bundle"
echo "Running build-release.ps1 into a scratch folder"
"${PWSH_BIN}" -NoProfile -ExecutionPolicy Bypass \
    -File "${HERE}/build-release.ps1" \
    -PreviewDirectory "${PREVIEWS}" \
    -CatalogPath "${CATALOG}" \
    -OutputDirectory "${BUILD_DIR}" \
    -Version "${VERSION}"

ARCHIVE="${BUILD_DIR}/custom-theme-previews-${VERSION}.zip"
MANIFEST="${BUILD_DIR}/custom-theme-previews-${VERSION}-manifest.json"
[ -f "${ARCHIVE}" ] || { echo "error: the builder wrote no archive." >&2; exit 1; }

read_sha() {
    "${PYTHON}" - "$1" <<'PY'
import json
import sys
from pathlib import Path

manifest = Path(sys.argv[1])
try:
    print(json.loads(manifest.read_text(encoding="utf-8"))["sha256"])
except (OSError, KeyError, ValueError) as error:
    raise SystemExit(f"error: cannot read sha256 from {manifest}: {error}")
PY
}

BUILT_SHA="$(read_sha "${MANIFEST}")"
PUBLISHED_MANIFEST="${OUTPUT}/custom-theme-previews-${VERSION}-manifest.json"
echo "built sha256:     ${BUILT_SHA}"

if [ -f "${PUBLISHED_MANIFEST}" ]; then
    PINNED_SHA="$(read_sha "${PUBLISHED_MANIFEST}")"
    echo "published sha256: ${PINNED_SHA}"
    if [ "${BUILT_SHA}" != "${PINNED_SHA}" ] && [ "${ALLOW_NEW_SHA}" -eq 0 ]; then
        echo "error: the rebuilt bundle does not match the published SHA-256." >&2
        echo "error: the preview images or the catalog changed; do not replace the published asset" >&2
        echo "error: by accident. Re-run with --allow-new-sha, then update the runtime pin in" >&2
        echo "error: GboardCustomThemePreviewRepository.SHA256 and its test." >&2
        exit 1
    fi
    [ "${BUILT_SHA}" = "${PINNED_SHA}" ] && echo "ok: rebuild is byte-for-byte the published bundle"
else
    echo "warning: no published manifest beside the output, so there is nothing to compare."
    if [ "${WRITE}" -eq 1 ] && [ "${ALLOW_NEW_SHA}" -eq 0 ]; then
        echo "error: pass --allow-new-sha to publish the first bundle." >&2
        exit 1
    fi
fi

if [ "${WRITE}" -eq 1 ]; then
    mkdir -p "${OUTPUT}"
    cp "${ARCHIVE}" "${OUTPUT}/custom-theme-previews-${VERSION}.zip"
    cp "${MANIFEST}" "${OUTPUT}/custom-theme-previews-${VERSION}-manifest.json"
    echo "wrote ${OUTPUT}/custom-theme-previews-${VERSION}.zip"
else
    echo "check only: pass --write to replace the release folder (nothing was changed)"
fi
