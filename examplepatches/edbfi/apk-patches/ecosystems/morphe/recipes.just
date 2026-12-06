# SPDX-License-Identifier: AGPL-3.0-or-later
set shell := ["bash", "-euo", "pipefail", "-c"]
set working-directory := "../.."

# The Morphe CLI morphe-patch runs. The release workflow reads these two to check the Morphe bundle's signature with
# Morphe's own verifier.
morphe_cli_version := "2.2.0"
morphe_cli_sha256 := "5ca0320ee05481df1ae3afd2f003bba3ff994d11d1f66ae48811ced71355e4fe"

# Lint, test and build the Morphe bundle
check:
    cd ecosystems/morphe && ./gradlew check :patches:buildAndroid

# Build ecosystems/morphe/patches/build/libs/patches-<version>.mpp, unsigned
build:
    cd ecosystems/morphe && ./gradlew :patches:buildAndroid

# Apply the locally built Morphe bundle to an APK with the Morphe CLI; the result lands in tmp/out/
[positional-arguments]
patch apk *args: build
    #!/usr/bin/env bash
    set -euo pipefail
    apk=$1
    shift
    cli=.tools/morphe-desktop-{{ morphe_cli_version }}-all.jar
    just _fetch "https://github.com/MorpheApp/morphe-desktop/releases/download/v{{ morphe_cli_version }}/morphe-desktop-{{ morphe_cli_version }}-all.jar" "$cli" {{ morphe_cli_sha256 }}
    version=$(sed -n 's/^version=//p' ecosystems/morphe/gradle.properties)
    mkdir -p tmp/out
    # The CLI keeps its data next to its jar unless told otherwise.
    export MORPHE_DATA_DIR=.tools/morphe-data
    source scripts/dev/test-signing.sh
    # Morphe may write to the keystore, so it gets a copy.
    keystore=$(just test-keystore)
    copy=$(mktemp)
    trap 'rm -f "$copy"' EXIT
    cp "$keystore" "$copy"
    # A local build is unsigned, and the CLI checks only downloaded bundles' signatures.
    nice -n 10 "${JAVA_HOME:+$JAVA_HOME/bin/}java" -jar "$cli" patch -p "ecosystems/morphe/patches/build/libs/patches-$version.mpp" \
        --keystore "$copy" --keystore-password "$test_key_password" \
        --keystore-entry-alias "$test_key_alias" --keystore-entry-password "$test_key_password" \
        -o "tmp/out/$(basename "$apk" .apk)-morphe.apk" "$@" "$apk"
