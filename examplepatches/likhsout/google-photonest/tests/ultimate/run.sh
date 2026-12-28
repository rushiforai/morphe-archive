#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-ultimate-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM

source_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
javac --release 17 -d "$test_classes" \
    "$source_dir/patches/network/FullSpeedSchedule.java" \
    "$source_dir/settings/SettingsHubModel.java" \
    "$source_dir/patches/branding/AppIconPlanner.java" \
    "$source_dir/patches/backup/health/BackupFailureParser.java" \
    "$source_dir/patches/backup/health/BackupPendingPlanner.java" \
    "$source_dir/patches/backup/health/BackupHistory.java" \
    "$source_dir/patches/backup/DcimFlagPlanner.java" \
    "$source_dir/patches/backup/hold/BackupHoldPlanner.java" \
    "$source_dir/patches/comfort/ComfortHiddenReport.java" \
    "$source_dir/patches/toolkit/AlbumSearch.java" \
    "$source_dir/patches/developer/FlagSnapshotCodec.java" \
    "$source_dir/patches/developer/SettingsBackupCodec.java" \
    "$source_dir/patches/storage/StorageRescuePlanner.java" \
    "$source_dir/patches/library/LibraryDateParser.java" \
    "$repo_dir/tests/ultimate/UltimateFeaturesTest.java"

cd "$repo_dir"
java -cp "$test_classes" UltimateFeaturesTest
