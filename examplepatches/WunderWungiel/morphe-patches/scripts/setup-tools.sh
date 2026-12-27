#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."

tool=.cache/morphe/morphe-desktop.jar
checksum=75553a93e8fe8e12032a0e0ce1129191a8acd6e8198362e43dc2611214e5ead0
url=https://github.com/MorpheApp/morphe-desktop/releases/download/v2.8.0/morphe-desktop-2.8.0-all.jar

mkdir -p .cache/morphe
if ! printf '%s  %s\n' "$checksum" "$tool" | sha256sum --check --status 2>/dev/null; then
    temporary=$(mktemp .cache/morphe/morphe-desktop.XXXXXXXX.jar)
    trap 'rm -f -- "$temporary"' EXIT
    curl --fail --location --retry 2 --output "$temporary" "$url"
    printf '%s  %s\n' "$checksum" "$temporary" | sha256sum --check --status
    mv -- "$temporary" "$tool"
    trap - EXIT
fi
printf '%s  %s\n' "$checksum" "$tool" | sha256sum --check
