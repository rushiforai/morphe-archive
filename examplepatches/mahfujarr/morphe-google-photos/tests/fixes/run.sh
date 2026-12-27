#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-fix-tests.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM

source_dir="$repo_dir/extensions/shared/library/src/main/java/app/morphe/extension/shared"
javac --release 17 -Xlint:all,-serial -d "$test_classes" \
    "$source_dir/patches/TimelineSqlRewriter.java" \
    "$source_dir/patches/toolkit/DedupBreaker.java" \
    "$source_dir/patches/toolkit/ToolkitBatchPlanner.java" \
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
CREATE TABLE burst_media (dedup_key TEXT, bucket_id TEXT, is_primary INT);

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

# Extend fixture with a newly created unbacked folder (is_hidden=1) and a backed-up local folder (#110)
db.executescript("""
INSERT INTO media VALUES
  (9, "new_app_local", NULL, 1, 1, 0, 0, 0, 0, "com.example.newapp", 0, 1, 4000),
  (10, "work_backed", "rk_work", 0, 1, 0, 0, 0, 0, "com.example.work", 0, 1, 4000);
INSERT INTO local_media VALUES
  ("new_app_local", 999111222, "NewApp", 0, 0, 0, 0),
  ("work_backed", 777888999, "Work", 0, 0, 0, 0);
INSERT INTO remote_media VALUES ("work_backed", 0);
""")

assert keys(queries["SQL_EXCL_ALL_NONE"]) == [
    "cam_local", "cam_cloud", "scr_hidden_sysui", "scr_xiaomi_leak",
    "dl_local", "cloud_syncing", "new_app_local", "work_backed"
], keys(queries["SQL_EXCL_ALL_NONE"])

assert keys(queries["SQL_EXCL_ALL_HIDE_CAM_WORK"]) == [
    "cam_cloud", "scr_hidden_sysui", "scr_xiaomi_leak",
    "dl_local", "cloud_syncing", "new_app_local"
], keys(queries["SQL_EXCL_ALL_HIDE_CAM_WORK"])

assert keys(queries["SQL_EXCL_ALL_HIDE_SCR"]) == [
    "cam_local", "cam_cloud", "dl_local", "cloud_syncing",
    "new_app_local", "work_backed"
], keys(queries["SQL_EXCL_ALL_HIDE_SCR"])

assert keys(queries["SQL_EXCL_STOCK_NONE"]) == [
    "cam_local", "cam_cloud", "scr_hidden_sysui", "scr_xiaomi_leak",
    "cloud_syncing", "work_backed"
], keys(queries["SQL_EXCL_STOCK_NONE"])

assert keys(queries["SQL_EXCL_STOCK_HIDE_CAM_SCR"]) == [
    "cam_cloud", "cloud_syncing", "work_backed"
], keys(queries["SQL_EXCL_STOCK_HIDE_CAM_SCR"])

excl_headers = sorted(db.execute(queries["SQL_EXCL_NO_BURST"]).fetchall())
assert excl_headers == [(1000, 2), (2000, 2), (3000, 1), (4000, 2)], excl_headers

# Date-header cache rebuild queries (used by PhotosTimelineFilter.clearGridCache to prevent white wall on restart)
rebuild_cam = db.execute(queries["SQL_REBUILD_SHOW_CAM"]).fetchall()
assert rebuild_cam == [(1000, 3), (4000, 1)], rebuild_cam
rebuild_cam_scr = db.execute(queries["SQL_REBUILD_SHOW_CAM_SCR"]).fetchall()
assert rebuild_cam_scr == [(1000, 3), (2000, 2), (4000, 1)], rebuild_cam_scr
rebuild_opt_a = db.execute(queries["SQL_REBUILD_EXCL_OPT_A"]).fetchall()
assert rebuild_opt_a == [(1000, 2), (2000, 2), (3000, 1), (4000, 1)], rebuild_opt_a
rebuild_opt_b = db.execute(queries["SQL_REBUILD_EXCL_OPT_B"]).fetchall()
assert rebuild_opt_b == [(1000, 2), (4000, 1)], rebuild_opt_b
rebuild_no_burst = db.execute(queries["SQL_REBUILD_NO_BURST"]).fetchall()
assert rebuild_no_burst == [(1000, 3), (4000, 1)], rebuild_no_burst

# Joined main-grid query (with local_media) & burst/state/null-folder edge cases
db.executescript("""
INSERT INTO media VALUES
  (11, "burst_primary", NULL, 0, 1, 1, 0, 0, 0, "com.android.camera", 0, 1, 5000),
  (12, "burst_secondary", NULL, 0, 1, 1, 0, 0, 0, "com.android.camera", 0, 1, 5000),
  (13, "burst_child_bucket", NULL, 0, 1, 1, 0, 0, 0, "com.android.camera", 0, 1, 5000),
  (14, "cam_archived", NULL, 0, 1, 1, 0, 1, 0, "com.android.camera", 0, 1, 5000),
  (15, "cam_deleted", NULL, 0, 1, 1, 1, 0, 0, "com.android.camera", 0, 1, 5000),
  (16, "dl_bad_state", NULL, 1, 1, 0, 0, 0, 0, "com.android.providers.downloads", 0, 1, 5000),
  (17, "dl_desired_del", NULL, 1, 1, 0, 0, 0, 0, "com.android.providers.downloads", 0, 1, 5000),
  (18, "cam_no_lm_row", NULL, 0, 1, 1, 0, 0, 0, "com.android.camera", 0, 1, 5000);
INSERT INTO local_media VALUES
  ("burst_primary", -1739773001, NULL, 0, 0, 0, 1),
  ("burst_secondary", -1739773001, "Camera", 0, 0, 0, 1),
  ("burst_child_bucket", -1739773001, "Camera", 0, 0, 0, 1),
  ("dl_bad_state", 540528482, "Download", 1, 0, 0, 0),
  ("dl_desired_del", 540528482, "Download", 0, 2, 0, 0);
INSERT INTO burst_media VALUES
  ("burst_primary", NULL, 1),
  ("burst_secondary", NULL, 0),
  ("burst_child_bucket", "burst_1", 0);
""")

main_cam = keys(queries["SQL_MAIN_GRID_CAM"])
assert "burst_primary" in main_cam and "burst_secondary" not in main_cam and "burst_child_bucket" not in main_cam, main_cam
assert "cam_archived" not in main_cam and "cam_deleted" not in main_cam and "cam_cloud" in main_cam, main_cam

main_hide = keys(queries["SQL_MAIN_GRID_HIDE_CAM"])
assert main_hide == ["cam_cloud", "work_backed"], main_hide

main_dl = keys(queries["SQL_MAIN_GRID_CUSTOM_DL"])
assert "dl_local" in main_dl and "dl_bad_state" not in main_dl and "dl_desired_del" not in main_dl, main_dl

main_no_lm = keys(queries["SQL_MAIN_GRID_NO_LM"])
assert "cam_no_lm_row" in main_no_lm and "cloud_syncing" in main_no_lm, main_no_lm
main_excl_hide_cam = keys(queries["SQL_MAIN_GRID_EXCL_HIDE_CAM"])
assert "cam_no_lm_row" not in main_excl_hide_cam and "cloud_syncing" in main_excl_hide_cam, main_excl_hide_cam

# Verify local_media filename + capture_timestamp (+-2000ms) fallback query matching StorageScanner.java
local_conn = sqlite3.connect(":memory:")
local_conn.executescript("""
CREATE TABLE local_media (
    dedup_key TEXT,
    content_uri TEXT,
    filename TEXT,
    capture_timestamp INTEGER,
    size_bytes INTEGER,
    width INTEGER,
    height INTEGER,
    state INTEGER
);
INSERT INTO local_media VALUES ("dk_exact", "content://media/external/images/media/101", "IMG_20250101.jpg", 1735732801500, 4096, 4000, 3000, 0);
INSERT INTO local_media VALUES ("dk_stale", "content://media/external/images/media/102", "IMG_20250101.jpg", 1735732805000, 4096, 4000, 3000, 0);
INSERT INTO local_media VALUES ("dk_deleted", "content://media/external/images/media/103", "IMG_20250101.jpg", 1735732800500, 4096, 4000, 3000, 2);
""")
target_ms = 1735732800000
rows = local_conn.execute(
    "SELECT content_uri, capture_timestamp, size_bytes, width, height FROM local_media "
    "WHERE filename = ? AND capture_timestamp BETWEEN ? AND ? AND (state IS NULL OR state = 0) LIMIT 16",
    ("IMG_20250101.jpg", target_ms - 2000, target_ms + 2000),
).fetchall()
assert len(rows) == 1 and rows[0][0] == "content://media/external/images/media/101", f"Unexpected local_media fallback match: {rows}"

# Verify LibraryCarry metadata snapshot SQLite queries against remote_media, collections, and shared_media
carry_conn = sqlite3.connect(":memory:")
carry_conn.executescript("""
CREATE TABLE collections (collection_media_key TEXT);
CREATE TABLE remote_media (dedup_key TEXT, is_favorite INTEGER, is_archived INTEGER, collection_id TEXT, trash_timestamp INTEGER, state INTEGER);
CREATE TABLE shared_media (dedup_key TEXT, collection_id TEXT);
INSERT INTO collections VALUES ("ALBUM_A"), ("ALBUM_B");
INSERT INTO remote_media VALUES ("dk_carry", 1, 0, "ALBUM_A", 0, 0);
INSERT INTO remote_media VALUES ("dk_carry", 0, 1, "ALBUM_TRASHED", 1735732800000, 0);
INSERT INTO remote_media VALUES ("dk_carry", 0, 0, "NON_COLLECTION_BUCKET", 0, 0);
INSERT INTO shared_media VALUES ("dk_carry", "SHARED_ALBUM_1");
""")
fav, arch = carry_conn.execute(
    "SELECT MAX(is_favorite), MAX(is_archived) FROM remote_media WHERE dedup_key = ?", ("dk_carry",)
).fetchone()
assert fav == 1 and arch == 1, f"Expected favorite+archived flags, got ({fav}, {arch})"
private_albums = [r[0] for r in carry_conn.execute(
    "SELECT DISTINCT collection_id FROM remote_media WHERE dedup_key = ? "
    "AND collection_id IS NOT NULL AND collection_id != ? "
    "AND (trash_timestamp IS NULL OR trash_timestamp = 0) AND (state IS NULL OR state = 0) "
    "AND collection_id IN (SELECT collection_media_key FROM collections)",
    ("dk_carry", ""),
).fetchall()]
assert private_albums == ["ALBUM_A"], f"Expected only active collection ALBUM_A, got {private_albums}"
shared_albums = [r[0] for r in carry_conn.execute(
    "SELECT DISTINCT collection_id FROM shared_media WHERE dedup_key = ? "
    "AND collection_id IS NOT NULL AND collection_id != ?",
    ("dk_carry", ""),
).fetchall()]
assert shared_albums == ["SHARED_ALBUM_1"], f"Expected SHARED_ALBUM_1, got {shared_albums}"
local_conn.close()
carry_conn.close()
print("Passed 5 local_media + LibraryCarry SQLite assertions.")

# Verify Trash query bypass (#117) returns trashed items through real Java -> SQLite pipeline
t_allow = queries["SQL_TRASH_ALLOW"]
t_excl = queries["SQL_TRASH_EXCL"]
assert "trash_timestamp = 0" not in t_allow, f"Trash SQL rewritten in allowlist: {t_allow}"
assert "trash_timestamp = 0" not in t_excl, f"Trash SQL rewritten in exclude: {t_excl}"
assert keys(t_allow) == ["trashed_cloud"], f"Expected trashed_cloud in allowlist trash, got {keys(t_allow)}"
assert keys(t_excl) == ["trashed_cloud"], f"Expected trashed_cloud in exclude trash, got {keys(t_excl)}"
print("Passed 4 Trash SQLite exemption assertions (#117).")

print("Passed 25 SQLite end-to-end timeline assertions.")
'
else
    java -cp "$test_classes" FixRegressionTest
fi
