#!/usr/bin/env bash
# Clones the sources of Morphe Patcher and the Morphe Gradle plugin into deps/, which settings.gradle.kts builds.
# Both are public on GitHub, so no token is needed. The commits are checked, as a tag can be moved.
# The patcher version must match morphe-patcher in gradle/libs.versions.toml.
set -euo pipefail
cd "$(dirname "$0")/.."

clone() { # name tag commit
    if [ ! -d "deps/$1" ]; then
        git -c advice.detachedHead=false clone --quiet --depth 1 --branch "$2" "https://github.com/MorpheApp/$1.git" "deps/$1"
    fi
    local head
    head=$(git -C "deps/$1" rev-parse HEAD)
    if [ "$head" != "$3" ]; then
        echo "deps/$1 is at $head, expected $3 ($2)" >&2
        exit 1
    fi
}

clone morphe-patcher v2.8.2 b3ec1e5994373d952c22a72942fab29b100cf672
clone morphe-patches-gradle-plugin v2.1.2 855f27f0fbb21a448813efcd71bd347535cd638a
