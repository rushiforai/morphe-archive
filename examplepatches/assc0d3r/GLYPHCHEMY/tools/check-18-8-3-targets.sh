#!/usr/bin/env bash
# Applies the patches that advertise an 18.8.3 build to a supplied Gboard 18.8.3 APK with
# --validate, and fails when one of them cannot resolve its target there.
#
# The drift this guards: a published patch can advertise 18.8.3 while a bytecode patch it depends
# on stops at 18.8.1 (the shared SoftKey composer did). The catalogue then offers a feature on a
# build where one half of its chain was never claimed. Inventory comparison cannot see that: it
# compares names and target lists, not whether the chain resolves. Applying the patches to the real
# build, with --validate so a fingerprint that matches more than one method fails too, is what
# tells them apart.
#
# Only the patches whose compatibility lists the target are enabled, so a release APK runs the
# release claims and a beta APK runs the beta ones. morphe-cli exits 0 and writes an APK even when
# it skipped a patch as incompatible, so the run is judged by tools/check-apply-evidence.sh, which
# needs an "Applied: <name>" line for every selected patch.
#
# A dependency can still fail without failing its dependant: morphe-cli applies the dependency
# first, records "Failed: <name>", and then runs the dependant's own step, which reports
# "Applied:". The evidence check only reads the names it was given, so a composer that never
# transformed anything left the feature looking applied (the pointer-owner, flag-family and
# gesture-family composers did exactly that on the 18.8.3 release). With --exclusive nothing but the
# selection and its dependencies is loaded, so every other failure line names a dependency of a
# selected patch, and the run fails on it.
#
# Usage:
#   tools/check-18-8-3-targets.sh [--apk PATH] [--target VERSION] [--patches MPP]
#                                 [--patch NAME]... [--require-apk] [--keep]
#
# Env:
#   GBOARD_1883_APK     APK to check when --apk is not given
#   GBOARD_1883_TARGET  target version (default: the 18.8.3 release build)
#   MPP                 patch bundle (default: the newest dist/patches-*.mpp)
#   JAVA, JAVA_OPTS     java binary and options (default: java -Xmx6g)
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "${HERE}/.." && pwd)"

DEFAULT_TARGET="18.8.3.1022711984-release-arm64-v8a"
TARGET="${GBOARD_1883_TARGET:-${DEFAULT_TARGET}}"
APK="${GBOARD_1883_APK:-}"
MPP="${MPP:-}"
REQUIRE_APK=0
KEEP=0
EXTRA_PATCHES=()

usage() {
    cat >&2 <<'EOF'
usage: tools/check-18-8-3-targets.sh [--apk PATH] [--target VERSION] [--patches MPP]
                                     [--patch NAME]... [--require-apk] [--keep]

defaults: the 18.8.3 release target, build/gboard-1883.apk or the matching dist/*.apk,
          and the newest dist/patches-*.mpp
EOF
    exit 2
}

while [ "$#" -gt 0 ]; do
    case "$1" in
        --apk) APK="${2:-}"; shift 2 ;;
        --target) TARGET="${2:-}"; shift 2 ;;
        --patches) MPP="${2:-}"; shift 2 ;;
        --patch) EXTRA_PATCHES+=("${2:-}"); shift 2 ;;
        --require-apk) REQUIRE_APK=1; shift ;;
        --keep) KEEP=1; shift ;;
        -h|--help) usage ;;
        *) echo "error: unknown argument: $1" >&2; usage ;;
    esac
done

find_apk() {
    if [ -n "${APK}" ]; then
        printf '%s\n' "${APK}"
        return 0
    fi
    if [ -f "${REPO_DIR}/build/gboard-1883.apk" ]; then
        printf '%s\n' "${REPO_DIR}/build/gboard-1883.apk"
        return 0
    fi
    local newest
    newest="$(find "${REPO_DIR}/dist" -maxdepth 1 -name "*${TARGET}*.apk" -type f 2>/dev/null |
        sort | tail -n 1)"
    if [ -n "${newest}" ]; then
        printf '%s\n' "${newest}"
        return 0
    fi
    return 1
}

find_mpp() {
    if [ -n "${MPP}" ]; then
        printf '%s\n' "${MPP}"
        return 0
    fi
    local version newest
    version="$(grep -m1 '^version=' "${REPO_DIR}/gradle.properties" | cut -d'=' -f2 | tr -d ' ')"
    if [ -f "${REPO_DIR}/dist/patches-${version}.mpp" ]; then
        printf '%s\n' "${REPO_DIR}/dist/patches-${version}.mpp"
        return 0
    fi
    newest="$(find "${REPO_DIR}/dist" -maxdepth 1 -name 'patches-*.mpp' -type f 2>/dev/null |
        sort -V | tail -n 1)"
    [ -n "${newest}" ] || return 1
    printf '%s\n' "${newest}"
}

if ! APK_PATH="$(find_apk)"; then
    if [ "${REQUIRE_APK}" -eq 1 ]; then
        echo "error: no Gboard 18.8.3 APK supplied (--apk, GBOARD_1883_APK, or build/gboard-1883.apk)." >&2
        exit 1
    fi
    echo "warning: no Gboard 18.8.3 APK supplied, so the ${TARGET} apply check was skipped." >&2
    echo "warning: pass --apk <apk> or set GBOARD_1883_APK to run it." >&2
    exit 0
fi
[ -f "${APK_PATH}" ] || { echo "error: APK not found: ${APK_PATH}" >&2; exit 1; }

MPP_PATH="$(find_mpp)" || { echo "error: no patch bundle in dist/; run ./build.sh first." >&2; exit 1; }
[ -f "${MPP_PATH}" ] || { echo "error: patch bundle not found: ${MPP_PATH}" >&2; exit 1; }

PYTHON=""
for candidate in python3 python; do
    if command -v "${candidate}" >/dev/null 2>&1 &&
        "${candidate}" -c 'import sys' >/dev/null 2>&1; then
        PYTHON="${candidate}"
        break
    fi
done
[ -n "${PYTHON}" ] || { echo "error: Python 3 is required to read patches-list.json." >&2; exit 1; }

if [ "${#EXTRA_PATCHES[@]}" -gt 0 ]; then
    # A named subset for a focused run; the apply still fails when one of them is skipped.
    SELECTED=("${EXTRA_PATCHES[@]}")
else
    # tr drops the CR of Windows newlines: a name with a trailing CR matches no patch, and
    # morphe-cli then skips every default patch instead of failing.
    mapfile -t SELECTED < <("${PYTHON}" "${HERE}/patches-for-target.py" \
        "${REPO_DIR}/patches-list.json" "${TARGET}" | tr -d '\r')
fi

echo "Checking ${#SELECTED[@]} patches that advertise ${TARGET} against ${APK_PATH}"

WORK_DIR="$(mktemp -d "${REPO_DIR}/build/check-1883-XXXXXX")"
OUTPUT_APK="${WORK_DIR}/patched.apk"
LOG="${WORK_DIR}/apply.log"
cleanup() {
    if [ "${KEEP}" -eq 1 ]; then
        echo "kept ${WORK_DIR}"
    else
        rm -rf "${WORK_DIR}"
    fi
}
trap cleanup EXIT

JAVA_BIN="${JAVA:-java}"
# shellcheck disable=SC2086
JAVA_OPTS="${JAVA_OPTS:--Xmx6g}"

args=()
for name in "${SELECTED[@]}"; do
    args+=(-e "${name}")
done

echo "Applying with --validate (log: ${LOG})"
# --continue-on-error keeps one failed patch from hiding the rest: the report should name every
# patch whose claim does not hold on this build, not just the first one.
set +e
# shellcheck disable=SC2086
"${JAVA_BIN}" ${JAVA_OPTS} -jar "${REPO_DIR}/libs/morphe-cli.jar" patch \
    -p "${MPP_PATH}" --exclusive "${args[@]}" --continue-on-error \
    --validate --unsigned -o "${OUTPUT_APK}" "${APK_PATH}" >"${LOG}" 2>&1
status=$?
set -e

# The evidence check runs even when morphe-cli failed, so a skipped patch is reported as a skip and
# a failed resolution as a failure, instead of one being reported as the other.
if ! bash "${HERE}/check-apply-evidence.sh" "${LOG}" "${SELECTED[@]}"; then
    echo "error: ${TARGET} is advertised by those patches but not every one resolved on this APK." >&2
    echo "error: a patch that depends on a bytecode patch without this build fails exactly here." >&2
    exit 1
fi

# morphe-cli prints a failing dependency as "ERROR: Failed: <name>" and carries on with the patch
# that depends on it, so its "Applied:" line alone is not evidence that the chain worked. Names are
# taken from the one prefix the tool uses, with the CR of a Windows log dropped.
DEPENDENCY_FAILURES="$(tr -d '\r' <"${LOG}" | sed -n 's/^ERROR: Failed: //p' | sort -u)"
if [ -n "${DEPENDENCY_FAILURES}" ]; then
    while IFS= read -r failed_name; do
        [ -n "${failed_name}" ] || continue
        echo "error: dependency failed on ${TARGET}: ${failed_name}" >&2
    done <<< "${DEPENDENCY_FAILURES}"
    echo "error: a selected patch depends on those patches, so its Applied line does not mean its" >&2
    echo "error: chain ran. Fix the dependency, or stop the dependants claiming ${TARGET}." >&2
    exit 1
fi

if [ "${status}" -ne 0 ]; then
    echo "error: morphe-cli exited ${status} after the patches above were applied; see ${LOG}." >&2
    echo "error: an unresolved target fails the run, so this is not a passing check." >&2
    exit "${status}"
fi

echo "ok: ${#SELECTED[@]} ${TARGET} patches applied to $(basename "${APK_PATH}") with --validate"
