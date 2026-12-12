#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-security-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
source_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
shim_dir="$repo_dir/tests/toolkit/shims"
find "$shim_dir" -name '*.java' | grep -v '/patches/toolkit/' > "$test_classes/sources.list"
cat >> "$test_classes/sources.list" <<EOF
$source_dir/TrieSearch.java
$source_dir/ByteTrieSearch.java
$source_dir/StringTrieSearch.java
$source_dir/patches/CdnAssetDownloader.java
$source_dir/patches/privacy/CleanShareProvider.java
$source_dir/patches/privacy/CleanShareScrubber.java
$source_dir/patches/privacy/SharedLinkSanitizer.java
$source_dir/patches/privacy/SharePrivacyHook.java
$source_dir/requests/Route.java
$source_dir/requests/TrustedGoogleMedia.java
$source_dir/requests/DynamicLinkRedirectResolver.java
$source_dir/requests/ExportSafety.java
$source_dir/diagnostics/DiagnosticRedactor.java
$repo_dir/tests/security/SecurityRegressionTest.java
EOF
javac --release 17 -Xlint:all,-serial,-rawtypes,-unchecked -d "$test_classes" @"$test_classes/sources.list"
java -cp "$test_classes" SecurityRegressionTest
