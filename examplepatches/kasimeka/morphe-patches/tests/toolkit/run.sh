#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-toolkit-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM

src_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
shim_dir="$repo_dir/tests/toolkit/shims"

find "$shim_dir" -name '*.java' > "$test_classes/sources.list"
cat >> "$test_classes/sources.list" <<EOF
$repo_dir/tests/toolkit/FlagsAndSeederTest.java
$repo_dir/tests/toolkit/EntrySteps.java
$repo_dir/tests/toolkit/Step.java
$repo_dir/tests/toolkit/ExportLedgerTest.java
$repo_dir/tests/toolkit/ExportEngineTest.java
$repo_dir/tests/toolkit/EngineStateTest.java
$repo_dir/tests/toolkit/GovernorAndSimilarityTest.java
$repo_dir/tests/toolkit/ItemStateMachineTest.java
$repo_dir/tests/toolkit/CarryOverTest.java
$repo_dir/tests/toolkit/QueueScreenTest.java
$repo_dir/tests/toolkit/ExportTextTest.java
$repo_dir/tests/toolkit/RemoteDownloadTest.java
$repo_dir/tests/toolkit/LaneQueueTest.java
$repo_dir/tests/toolkit/PhotosPaletteTest.java
$repo_dir/tests/toolkit/SettingsLayoutTest.java
$repo_dir/tests/toolkit/FailurePolicyTest.java
$repo_dir/tests/toolkit/RunPlanTest.java
$repo_dir/tests/toolkit/SafeOffloadVerifierTest.java
$repo_dir/tests/toolkit/OriginalRowsTest.java
$repo_dir/tests/toolkit/EnginePoliciesTest.java
$repo_dir/tests/toolkit/ItemPipelinePolicyTest.java
$repo_dir/tests/toolkit/SafeOffloadTextTest.java
$repo_dir/tests/toolkit/ExportLaunchTest.java
$repo_dir/tests/toolkit/SourceQueryTest.java
$repo_dir/tests/toolkit/StoragePlanTest.java
$repo_dir/tests/toolkit/DedupPlanTest.java
$repo_dir/tests/toolkit/DedupSettingsTest.java
$repo_dir/tests/toolkit/TrashLoadTest.java
$repo_dir/tests/toolkit/ExportBannerTextTest.java
$repo_dir/tests/toolkit/app/morphe/extension/shared/patches/toolkit/ExportStampTest.java
EOF

# Kotlin first, resolving the Java it uses from source; then Java against the Kotlin classes.
kotlinc -nowarn -jvm-target 17 -d "$test_classes" \
  "$src_dir/patches/toolkit/UploadState.kt" \
  "$src_dir/patches/toolkit/SafeOffloadPolicy.kt" \
  "$src_dir/patches/toolkit/LibraryState.kt" \
  "$src_dir/patches/toolkit/ItemStateMachine.kt" \
  "$src_dir/patches/toolkit/TargetPersistence.kt" \
  "$src_dir/patches/toolkit/OriginalRows.kt" \
  "$src_dir/patches/toolkit/ExportLifecycle.kt" \
  "$src_dir/patches/toolkit/ExportEntryTypes.kt" \
  "$src_dir/patches/toolkit/ExportSessionLedger.kt" \
  "$src_dir/patches/toolkit/LedgerStorage.kt" \
  "$src_dir/patches/toolkit/ExportStamp.kt" \
  "$src_dir/patches/toolkit/ThrottlePause.kt" \
  "$src_dir/patches/toolkit/ExportText.kt" \
  "$src_dir/patches/toolkit/NetworkErrors.kt" \
  "$src_dir/patches/toolkit/RemoteDownload.kt" \
  "$src_dir/patches/toolkit/LaneQueue.kt" \
  "$src_dir/patches/toolkit/similarity/ImageSimilarityEngine.kt" \
  "$src_dir/patches/toolkit/similarity/Cluster.kt" \
  "$src_dir/patches/toolkit/similarity/SimilarityThreshold.kt" \
  "$src_dir/requests/SafeHttps.kt" \
  "$src_dir/requests/ExportSafety.kt" \
  "$src_dir/requests/TrustedGoogleMedia.kt" \
  "$src_dir/requests/MediaExport.kt" \
  "$src_dir/patches/flags/PhotoFlagsRegistry.kt" \
  "$src_dir/patches/PhenotypeSeedData.kt" \
  "$src_dir/settings/PhotosPalette.kt" \
  "$src_dir/settings/SettingsLayout.kt" \
  "$src_dir/patches/toolkit/MediaExportEngine.kt" \
  "$src_dir/patches/toolkit/ItemPipeline.kt" \
  "$src_dir/patches/toolkit/FolderOffload.kt" \
  "$src_dir/patches/toolkit/FailurePolicy.kt" \
  "$src_dir/patches/toolkit/RunPlan.kt" \
  "$src_dir/patches/toolkit/SafeOffloadVerifier.kt" \
  "$src_dir/patches/toolkit/OffloadPrefs.kt" \
  "$src_dir/patches/toolkit/EngineOffloadGateway.kt" \
  "$src_dir/patches/toolkit/ItemPipelinePolicy.kt" \
  "$src_dir/patches/toolkit/SafeOffloadText.kt" \
  "$src_dir/patches/flags/ActionTone.kt" \
  "$src_dir/patches/toolkit/ExportPreflight.kt" \
  "$src_dir/patches/toolkit/SmartBatch.kt" \
  "$src_dir/patches/toolkit/ToolkitBatchPlanner.kt" \
  "$src_dir/patches/toolkit/StoragePlan.kt" \
  "$src_dir/patches/toolkit/OffloadAction.kt" \
  "$src_dir/patches/toolkit/SqlQuery.kt" \
  "$src_dir/patches/toolkit/source/Source.kt" \
  "$src_dir/patches/toolkit/source/SourceQuery.kt" \
  "$src_dir/patches/toolkit/dedup/DedupPlan.kt" \
  "$src_dir/patches/toolkit/dedup/DedupSettings.kt" \
  "$src_dir/patches/toolkit/dedup/DedupPrefs.kt" \
  "$src_dir/patches/DeviceFolder.kt" \
  "$src_dir/patches/TimelineSqlRewriter.kt" \
  "$src_dir/patches/toolkit/DedupBreaker.kt" \
  "$src_dir/patches/toolkit/TrashLoad.kt" \
  "$src_dir/patches/toolkit/TrashReport.kt" \
  "$src_dir/patches/toolkit/ExportBannerText.kt" \
  "$src_dir/patches/toolkit/SpeedMeter.kt" \
  "$src_dir/patches/toolkit/StagePolicy.kt" \
  "$src_dir/patches/toolkit/QueueFilter.kt" \
  "$src_dir/patches/toolkit/QueueRowStatus.kt" \
  "$src_dir/patches/toolkit/QueueScreen.kt" \
  "$src_dir/patches/toolkit/QueueControls.kt" \
  @"$test_classes/sources.list"
kotlin_stdlib="$(dirname "$(dirname "$(readlink -f "$(command -v kotlinc)")")")/lib/kotlin-stdlib.jar"
javac --release 17 -Xlint:all,-serial,-processing,-deprecation -cp "$test_classes:$kotlin_stdlib" -d "$test_classes" @"$test_classes/sources.list"


cd "$repo_dir"
java -cp "$test_classes:$kotlin_stdlib" FlagsAndSeederTest
java -cp "$test_classes:$kotlin_stdlib" ExportLedgerTest
java -cp "$test_classes:$kotlin_stdlib" ExportEngineTest
java -cp "$test_classes:$kotlin_stdlib" EngineStateTest
java -cp "$test_classes:$kotlin_stdlib" GovernorAndSimilarityTest
java -cp "$test_classes:$kotlin_stdlib" ItemStateMachineTest
java -cp "$test_classes:$kotlin_stdlib" CarryOverTest
java -cp "$test_classes:$kotlin_stdlib" QueueScreenTest
java -cp "$test_classes:$kotlin_stdlib" ExportTextTest
java -cp "$test_classes:$kotlin_stdlib" RemoteDownloadTest
java -cp "$test_classes:$kotlin_stdlib" LaneQueueTest
java -cp "$test_classes:$kotlin_stdlib" PhotosPaletteTest
java -cp "$test_classes:$kotlin_stdlib" SettingsLayoutTest
java -cp "$test_classes:$kotlin_stdlib" FailurePolicyTest
java -cp "$test_classes:$kotlin_stdlib" RunPlanTest
java -cp "$test_classes:$kotlin_stdlib" SafeOffloadVerifierTest
java -cp "$test_classes:$kotlin_stdlib" OriginalRowsTest
java -cp "$test_classes:$kotlin_stdlib" EnginePoliciesTest
java -cp "$test_classes:$kotlin_stdlib" ItemPipelinePolicyTest
java -cp "$test_classes:$kotlin_stdlib" SafeOffloadTextTest
java -cp "$test_classes:$kotlin_stdlib" ExportLaunchTest
java -cp "$test_classes:$kotlin_stdlib" SourceQueryTest
java -cp "$test_classes:$kotlin_stdlib" StoragePlanTest
java -cp "$test_classes:$kotlin_stdlib" DedupPlanTest
java -cp "$test_classes:$kotlin_stdlib" DedupSettingsTest
java -cp "$test_classes:$kotlin_stdlib" TrashLoadTest
java -cp "$test_classes:$kotlin_stdlib" ExportBannerTextTest
java -cp "$test_classes:$kotlin_stdlib" app.morphe.extension.shared.patches.toolkit.ExportStampTest
