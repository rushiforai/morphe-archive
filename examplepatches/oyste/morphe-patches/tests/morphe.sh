#!/usr/bin/env bash
# Prepare the pinned desktop patcher in the caller's temporary directory.
set -euo pipefail
if [[ -n "${MORPHE_JAR:-}" ]]; then
    cp "$MORPHE_JAR" morphe.jar
else
    curl -fLsS --retry 3 -o morphe.jar \
        https://github.com/MorpheApp/morphe-desktop/releases/download/v2.7.0/morphe-desktop-2.7.0-all.jar
fi
echo "7d6a28a58bd772f80646f6c4aa3bf5fae7836ded0702705750a5bd5d6144b583  morphe.jar" | sha256sum -c -
