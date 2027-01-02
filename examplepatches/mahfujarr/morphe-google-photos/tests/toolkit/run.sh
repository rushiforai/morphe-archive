#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-toolkit-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM

src_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
shim_dir="$repo_dir/tests/toolkit/shims"

find "$shim_dir" -name '*.java' > "$test_classes/sources.list"
cat >> "$test_classes/sources.list" <<EOF
$src_dir/patches/flags/PhotoFlagsRegistry.java
$src_dir/patches/PhenotypeSeedData.java
$src_dir/patches/PendingModelCatalog.java
$src_dir/patches/MddManifests.java
$repo_dir/tests/toolkit/PendingModelCatalogTest.java
$src_dir/patches/DeviceSpoofHelper.java
$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/gphotos/usbscanner/UsbScannerConfig.java
$src_dir/settings/PhotosPalette.java
$src_dir/requests/ExportSafety.java
$src_dir/requests/TrustedGoogleMedia.java
$src_dir/requests/MediaExport.java
$src_dir/patches/toolkit/DedupBreaker.java
$src_dir/patches/toolkit/ReflectionCache.java
$src_dir/patches/toolkit/ToolkitBindings.java
$src_dir/patches/toolkit/LocalOriginalStaging.java
$src_dir/patches/toolkit/LibraryCarry.java
$src_dir/patches/toolkit/ManualBackupScheduler.java
$src_dir/patches/toolkit/SafeOffloadJobService.java
$src_dir/patches/toolkit/ThermalGovernor.java
$src_dir/patches/toolkit/ToolkitBatchPlanner.java
$src_dir/patches/toolkit/ExportSessionLedger.java
$src_dir/patches/toolkit/MediaExportEngine.java
$src_dir/patches/toolkit/similarity/DuplicateFinder.java
$src_dir/patches/toolkit/similarity/ImageSimilarityEngine.java
$repo_dir/tests/toolkit/FlagsAndSeederTest.java
$repo_dir/tests/toolkit/ExportLedgerTest.java
$repo_dir/tests/toolkit/ExportEngineTest.java
$repo_dir/tests/toolkit/GovernorAndSimilarityTest.java
$repo_dir/tests/toolkit/UsbAndSpoofTest.java
EOF

javac --release 17 -Xlint:all,-serial,-processing,-deprecation -d "$test_classes" @"$test_classes/sources.list"

cd "$repo_dir"
java -cp "$test_classes" FlagsAndSeederTest
java -cp "$test_classes" ExportLedgerTest
java -cp "$test_classes" ExportEngineTest
java -cp "$test_classes" GovernorAndSimilarityTest
java -cp "$test_classes" UsbAndSpoofTest
java -cp "$test_classes" app.morphe.extension.shared.patches.PendingModelCatalogTest "$test_classes"
