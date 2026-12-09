#!/usr/bin/env bash
# Small wrapper bootstrapper for Gradle 9.9.3. The normal Gradle wrapper JAR
# is intentionally not vendored; this script verifies the official distribution.
set -euo pipefail

GRADLE_VERSION="9.9.3"
GRADLE_SHA256="4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b"

if command -v gradle >/dev/null 2>&1; then
  if gradle --version 2>/dev/null | grep -q "Gradle ${GRADLE_VERSION}"; then
    exec gradle "$@"
  fi
fi

BASE="${GRADLE_USER_HOME:-${HOME}/.gradle}/wrapper/dists/gradle-${GRADLE_VERSION}-bin/local"
HOME_DIR="${BASE}/gradle-${GRADLE_VERSION}"
GRADLE_BIN="${HOME_DIR}/bin/gradle"
ARCHIVE="${BASE}/gradle-${GRADLE_VERSION}-bin.zip"

if [[ ! -x "${GRADLE_BIN}" ]]; then
  mkdir -p "${BASE}"
  if ! command -v curl >/dev/null 2>&1 || ! command -v unzip >/dev/null 2>&1; then
    echo "curl and unzip are required to bootstrap Gradle ${GRADLE_VERSION}." >&2
    exit 1
  fi
  curl --fail --location --retry 3 \
    "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" \
    --output "${ARCHIVE}"
  if command -v sha256sum >/dev/null 2>&1; then
    echo "${GRADLE_SHA256}  ${ARCHIVE}" | sha256sum --check --status
  else
    echo "${GRADLE_SHA256}  ${ARCHIVE}" | shasum -a 256 --check --status
  fi
  unzip -q -o "${ARCHIVE}" -d "${BASE}"
fi

exec "${GRADLE_BIN}" "$@"
