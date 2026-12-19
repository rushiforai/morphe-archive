#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."

tool=.cache/morphe/morphe-desktop.jar
checksum=a51472252cd63b2eac635dbb5a154ff918bfc15268da89679feb3d760230c573
url=https://github.com/MorpheApp/morphe-desktop/releases/download/v1.19.1/morphe-desktop-1.19.1-all.jar

mkdir -p .cache/morphe
if [[ ! -f "$tool" ]]; then
    temporary=$(mktemp .cache/morphe/morphe-desktop.XXXXXXXX.jar)
    trap 'rm -f -- "$temporary"' EXIT
    curl --fail --location --retry 2 --output "$temporary" "$url"
    printf '%s  %s\n' "$checksum" "$temporary" | sha256sum --check --status
    mv -- "$temporary" "$tool"
    trap - EXIT
fi
printf '%s  %s\n' "$checksum" "$tool" | sha256sum --check
