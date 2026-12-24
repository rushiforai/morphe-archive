#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-fix-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM

source_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
javac --release 17 -d "$test_classes" \
    "$source_dir/patches/TimelineSqlRewriter.java" \
    "$repo_dir/tests/fixes/FixRegressionTest.java"

cd "$repo_dir"
if command -v python3 >/dev/null 2>&1; then
    emitted=$(java -cp "$test_classes" FixRegressionTest --emit-sql)
    printf '%s\n' "$emitted" | tail -n 1
    printf '%s\n' "$emitted" | python3 -c '
import sqlite3, sys

queries = {}
for line in sys.stdin:
    line = line.strip()
    if "=" in line and line.startswith("SQL_"):
        k, v = line.split("=", 1)
        queries[k] = v

db = sqlite3.connect(":memory:")
db.executescript("""
CREATE TABLE media (_id INTEGER PRIMARY KEY, dedup_key TEXT, canonical_media_key TEXT, is_hidden INT, has_local INT, in_camera_folder INT, is_deleted INT, is_archived INT, trash_timestamp INT, owner_package_name TEXT, upload_origin INT, is_recommended INT, date_header_utc_timestamp INT);
CREATE TABLE local_media (dedup_key TEXT, bucket_id INT, folder_name TEXT, state INT, desired_state INT, trash_timestamp INT, in_camera_folder INT);
CREATE TABLE remote_media (dedup_key TEXT, state INT);
CREATE TABLE burst_media (dedup_key TEXT, bucket_id TEXT);

INSERT INTO media VALUES
  (1, "cam_local", NULL, 0, 1, 1, 0, 0, 0, "com.android.camera", 0, 1, 1000),
  (2, "cam_cloud", "rk_cloud", 0, 0, 1, 0, 0, 0, NULL, 3, 1, 1000),
  (3, "scr_hidden_sysui", NULL, 1, 1, 0, 0, 0, 0, "com.android.systemui", 0, 1, 2000),
  (4, "scr_xiaomi_leak", NULL, 0, 1, 1, 0, 0, 0, "com.android.systemui", 0, 1, 2000),
  (5, "dl_local", NULL, 1, 1, 0, 0, 0, 0, "com.android.providers.downloads", 0, 1, 3000),
  (6, "trashed_cloud", "rk_trash", 0, 0, 1, 0, 0, 999, NULL, 3, 1, 4000),
  (7, "cloud_syncing", NULL, 0, 0, 0, 0, 0, 0, NULL, 3, 1, 1000),
  (8, "remote_trashed", NULL, 0, 0, 0, 0, 0, 0, NULL, 3, 1, 4000);

INSERT INTO local_media VALUES
  ("cam_local", -1739773001, "Camera", 0, 0, 0, 1),
  ("scr_hidden_sysui", 1028075469, "Screenshots", 0, 0, 0, 0),
  ("scr_xiaomi_leak", 1028075469, "Screenshots", 0, 0, 0, 1),
  ("dl_local", 540528482, "Download", 0, 0, 0, 0);

INSERT INTO remote_media VALUES ("cam_cloud", 0), ("trashed_cloud", 2), ("remote_trashed", 2);
""")

def keys(sql):
    return [r[0] for r in db.execute(sql + " ORDER BY media._id").fetchall()]

assert keys(queries["SQL_DEFAULT"]) == ["cam_local", "cam_cloud", "cloud_syncing"], keys(queries["SQL_DEFAULT"])
# SQL_HIDE_ALL has local_media.in_camera_folder = 1 appended, so check non-local-join variant:
sql_hide_no_join = queries["SQL_HIDE_ALL"].replace(" AND local_media.in_camera_folder = -1", "")
assert keys(sql_hide_no_join) == ["cam_cloud", "cloud_syncing"], keys(sql_hide_no_join)
assert keys(queries["SQL_CUSTOM_DL"]) == ["cam_local", "cam_cloud", "dl_local", "cloud_syncing"], keys(queries["SQL_CUSTOM_DL"])
assert keys(queries["SQL_INCL_SCR"]) == ["cam_local", "cam_cloud", "scr_hidden_sysui", "scr_xiaomi_leak", "cloud_syncing"], keys(queries["SQL_INCL_SCR"])
headers = db.execute(queries["SQL_NO_BURST"]).fetchall()
assert headers == [(1000, 3)], headers
print("Passed 5 SQLite end-to-end timeline assertions.")
'
else
    java -cp "$test_classes" FixRegressionTest
fi
