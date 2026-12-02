#!/usr/bin/env bash
# Clones the Morphe build dependencies next to this repository at the pinned revisions.
#
# The Morphe Gradle plugin, the patcher and smali are published on GitHub Packages only, which
# requires a read:packages token. Building from source avoids the token and keeps builds
# reproducible.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

# Morphe Manager 2.9.0 ships Morphe Patcher 2.7.0, which pins these smali and ARSCLib revisions.
# Keep them in step with gradle/libs.versions.toml.
pin() {
    local repository="$1"
    local directory="$2"
    local revision="$3"

    if [ ! -d "$root/$directory/.git" ]; then
        echo "cloning $repository -> $directory"
        git clone --filter=blob:none --no-checkout "$repository" "$root/$directory"
    fi

    echo "$directory -> $revision"
    git -C "$root/$directory" fetch --depth 1 origin "$revision"
    git -C "$root/$directory" checkout --detach FETCH_HEAD
}

# v2.1.2 is the Gradle plugin release used to build the bundles for Manager 2.9.0.
pin https://github.com/MorpheApp/morphe-patches-gradle-plugin morphe-patches-gradle-plugin v2.1.2
# v2.7.0 is the patcher bundled in Morphe Manager 2.9.0.
pin https://github.com/MorpheApp/morphe-patcher morphe-patcher v2.7.0
pin https://github.com/MorpheApp/smali smali aee934e659ca1ec72b1651a149c1d07e7b0b1e7f
pin https://github.com/MorpheApp/ARSCLib ARSCLib e016e76dcce891872da34a595b7ea27b524c1c91

echo
echo "Done. Build with: cd repo && ./gradlew :patches:buildAndroid"
