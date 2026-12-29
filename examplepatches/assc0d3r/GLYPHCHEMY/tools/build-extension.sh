#!/usr/bin/env bash
# Builds the prebuilt extension dexes that live in src/main/extensions/ from the sources in
# extension/, and checks that the committed copies are exactly what those sources produce.
#
#   ./tools/build-extension.sh            build, then fail if a committed .rve differs
#   ./tools/build-extension.sh --update   build and overwrite the committed .rve files
#
# Both modes keep src/main/extensions/*.rve.fingerprint in step with the sources, so
# tools/check-extension-fingerprint.py can catch an edited source on a pull request that cannot
# reach the Android toolchain.
#
# A patch bundle ships the committed dex, not the Java sources, so a source edit that never
# reached src/main/extensions/ would otherwise stay invisible until a device run. The
# Snippets & Scripts / Second Toolbar Row unit tests run first, so a broken entry point fails
# here instead of on the keyboard. The modules lint only the NewApi check against minSdk 26, so
# a call to an API newer than 26 fails here instead of on an old device.
# Prerequisites: Java 21+, the Android SDK, and the app.morphe.patches Gradle plugin 2.1.2
# available to Gradle (see extension/README.md).
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
EXT_DIR="${REPO_DIR}/extension"

UPDATE=0
for arg in "$@"; do
    case "${arg}" in
        --update) UPDATE=1 ;;
        -h|--help)
            sed -n '2,10p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
            exit 0
            ;;
        *)
            echo "Error: unknown argument: ${arg} (try --help)" >&2
            exit 2
            ;;
    esac
done

if [ -z "${JAVA_HOME:-}" ] || [ ! -x "${JAVA_HOME}/bin/java" ]; then
    if [ -x "${HOME}/.local/jdk-21/bin/java" ]; then
        export JAVA_HOME="${HOME}/.local/jdk-21"
    elif ! command -v java >/dev/null 2>&1; then
        echo "Error: Java 21+ is required but not found." >&2
        exit 1
    fi
fi

if [ ! -f "${EXT_DIR}/local.properties" ] &&
    [ -z "${ANDROID_HOME:-}" ] && [ -z "${ANDROID_SDK_ROOT:-}" ]; then
    echo "Error: the Android SDK is not configured." >&2
    echo "Set ANDROID_HOME, or write sdk.dir into extension/local.properties." >&2
    exit 1
fi

echo "=== Testing Snippets & Scripts and Second Toolbar Row ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:extension:testDebugUnitTest --console=plain \
    --tests "*GboardSecondToolbarTest*" \
    --tests "*GboardSnippetsSecondToolbarFailureBoundaryTest*" \
    --tests "*GboardQuickJsSlotLaunchFailureBoundaryTest*"

echo "=== Testing Rambler Enhancements ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:rambler-enhancements:testDebugUnitTest --console=plain

# The extension modules declare minSdk 26 and filter lint down to the NewApi check, but nothing
# ran it: the dex still compiles there, so a call to an API newer than 26 would only fail on an
# old device. Run it here so the floor is enforced, not just declared.
echo "=== Checking API level floor (lint NewApi) ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" \
    :extensions:extension:lintDebug \
    :extensions:rambler-enhancements:lintDebug \
    :extensions:gintype:lintDebug \
    :extensions:voice:lintDebug \
    --console=plain

echo "=== Building Gboard extension dex ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:extension:syncExtension --console=plain

echo "=== Building Rambler Enhancements extension dex ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:rambler-enhancements:syncExtension --console=plain

echo "=== Building GinType extension dex ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:gintype:syncExtension --console=plain

echo "=== Building Voice extension dex ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:voice:syncExtension --console=plain

echo "=== Building Panta Mozkey extension dex ==="
"${EXT_DIR}/gradlew" -p "${EXT_DIR}" :extensions:panta-mozkey:syncExtension --console=plain

# A stale dex is invisible: Gradle can leave dexBuilder up to date after new sources land, so
# syncExtension copies a dex that predates them and the bundle ships without the runtime classes
# the Kotlin side injects calls to. Compare the built dex with the sources before it is copied.
echo "=== Checking extension dex coverage ==="
JAVA_BIN=""
if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
    JAVA_BIN="${JAVA_HOME}/bin/java"
else
    JAVA_BIN="$(command -v java || true)"
fi
if [ -z "${JAVA_BIN}" ]; then
    echo "Error: Java is required for the extension dex coverage check." >&2
    exit 1
fi
COVERAGE_MODULES=(
    "extension/extensions/extension/src/main/java:extensions/extension/build/morphe/extensions/gboard-patches.rve"
    "extension/extensions/rambler-enhancements/src/main/java:extensions/rambler-enhancements/build/morphe/extensions/rambler-enhancements.rve"
    "extension/extensions/gintype/src/main/java:extensions/gintype/build/morphe/extensions/gintype.rve"
    "extension/extensions/voice/src/main/java:extensions/voice/build/morphe/extensions/gboard-voice.rve"
    "extension/extensions/panta-mozkey/src/main/java:extensions/panta-mozkey/build/morphe/extensions/panta-mozkey.rve"
)
for mapping in "${COVERAGE_MODULES[@]}"; do
    "${JAVA_BIN}" "${REPO_DIR}/tools/bindings/ExtensionDexCoverage.java" \
        "${REPO_DIR}/${mapping%%:*}" \
        "${EXT_DIR}/${mapping##*:}"
done

# module build output <-> committed dex
MODULES=(
    "extensions/extension/build/morphe/extensions/gboard-patches.rve:src/main/extensions/gboard-patches.rve"
    "extensions/rambler-enhancements/build/morphe/extensions/rambler-enhancements.rve:src/main/extensions/rambler-enhancements.rve"
    "extensions/gintype/build/morphe/extensions/gintype.rve:src/main/extensions/gintype.rve"
    "extensions/voice/build/morphe/extensions/gboard-voice.rve:src/main/extensions/gboard-voice.rve"
    "extensions/panta-mozkey/build/morphe/extensions/panta-mozkey.rve:src/main/extensions/panta-mozkey.rve"
)

# `python` on Windows may be the Store alias stub, which exists but cannot run.
PYTHON=""
for candidate in python3 python; do
    if command -v "${candidate}" >/dev/null 2>&1 &&
        "${candidate}" -c 'import sys' >/dev/null 2>&1; then
        PYTHON="${candidate}"
        break
    fi
done
if [ -z "${PYTHON}" ]; then
    echo "Error: Python 3 is required to write the source fingerprints." >&2
    exit 1
fi

status=0
for mapping in "${MODULES[@]}"; do
    built="${EXT_DIR}/${mapping%%:*}"
    target="${REPO_DIR}/${mapping##*:}"
    if [ ! -f "${built}" ]; then
        echo "Error: ${built} was not produced." >&2
        exit 1
    fi
    if [ "${UPDATE}" -eq 1 ]; then
        cp "${built}" "${target}"
        echo "Wrote ${target} ($(wc -c < "${target}") bytes)"
    elif [ ! -f "${target}" ]; then
        echo "Error: ${target} is missing. Run ./tools/build-extension.sh --update" >&2
        status=1
    elif ! cmp -s "${built}" "${target}"; then
        echo "Error: ${target} does not match a fresh build of its sources." >&2
        echo "       committed: $(wc -c < "${target}") bytes" >&2
        echo "       fresh:     $(wc -c < "${built}") bytes" >&2
        echo "       Run ./tools/build-extension.sh --update to refresh it." >&2
        status=1
    else
        echo "ok: ${target#$REPO_DIR/} matches a fresh build ($(wc -c < "${target}") bytes)"
    fi
done

# The fingerprints are what the credential-free build job checks: they let a pull request catch an
# edited source whose dex was never rebuilt, without Java, the Android SDK or Gradle.
if [ "${UPDATE}" -eq 1 ]; then
    "${PYTHON}" "${REPO_DIR}/tools/check-extension-fingerprint.py" --write
else
    "${PYTHON}" "${REPO_DIR}/tools/check-extension-fingerprint.py" || status=1
fi

exit "${status}"
