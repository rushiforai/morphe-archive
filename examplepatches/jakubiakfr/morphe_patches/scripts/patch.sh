#!/usr/bin/env bash
# Builds the patches and applies them to an app package with the Morphe Desktop CLI,
# with --validate so ambiguous fingerprints fail. Extra arguments go to the CLI.
# Usage: scripts/patch.sh app.xapk [-e "Patch name" ...]
set -euo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"

app="$(realpath "${1:?usage: patch.sh app.xapk [cli args]}")"
shift
cli=$(ls "$WORKSPACE"/bin/morphe-desktop-*-all.jar | sort -V | tail -1)

(cd "$REPO" && ./gradlew buildAndroid --console=plain -q)
mpp=$(ls -t "$REPO"/patches/build/libs/patches-*.mpp | grep -vE -- "-(sources|javadoc)\.mpp$" | head -1)

mkdir -p "$WORKSPACE/out"
"$JAVA_HOME/bin/java" -jar "$cli" patch -p "$mpp" -o "$WORKSPACE/out/remarkable-patched.apk" \
  --validate "$@" "$app"
