#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-security-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
source_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
shim_dir="$repo_dir/tests/toolkit/shims"
kotlin_stdlib="$(dirname "$(dirname "$(readlink -f "$(command -v kotlinc)")")")/lib/kotlin-stdlib.jar"
javac --release 17 -Xlint:all,-serial -d "$test_classes" \
    "$shim_dir/androidx/annotation/Nullable.java" \
    "$shim_dir/app/morphe/extension/shared/Logger.java"
kotlinc -nowarn -jvm-target 17 -cp "$test_classes" -d "$test_classes" \
    "$source_dir/requests/SafeHttps.kt" \
    "$source_dir/requests/TrustedGoogleMedia.kt" \
    "$source_dir/requests/DynamicLinkRedirectResolver.kt" \
    "$source_dir/requests/ExportSafety.kt" \
    "$source_dir/patches/CdnAssetDownloader.kt" \
    "$source_dir/diagnostics/DiagnosticRedactor.kt"
javac --release 17 -Xlint:all,-serial,-rawtypes,-unchecked -cp "$test_classes:$kotlin_stdlib" -d "$test_classes" \
    "$repo_dir/tests/security/SecurityRegressionTest.java"
java -cp "$test_classes:$kotlin_stdlib" SecurityRegressionTest
