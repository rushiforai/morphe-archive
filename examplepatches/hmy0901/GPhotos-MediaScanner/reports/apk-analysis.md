# Google Photos APK Static Analysis Report

## 1. Analyzed APK Artifacts

Two real Google Photos APKs were analyzed in full across all 10 DEX files and `AndroidManifest.xml`:

| Property | APK 1 (`v7.92.0.977185651`) | APK 2 (`v7.96.0.996044120`) |
| :--- | :--- | :--- |
| **File Name** | `Photos_Morphe-v7.92.0.977185651-patches-v1.23.0-dev.1.apk` | `GooglePhotos-v7.96.0.996044120-mod.apk` |
| **Original Package Name** | `com.google.android.apps.photos` | `com.google.android.apps.photos` |
| **Manifest Package Name** | `app.morphe.android.apps.photos` | `app.morphe.android.apps.photos` |
| **Version Name** | `7.92.0.977185651` | `7.96.0.996044120` |
| **Version Code** | `52372370` | `52514927` |
| **Min / Target / Compile SDK** | `minSdkVersion=24`, `targetSdkVersion=37`, `compileSdkVersion=37` | `minSdkVersion=24`, `targetSdkVersion=37`, `compileSdkVersion=37` |
| **File Size** | `151,111,013` bytes | `163,832,598` bytes |
| **SHA-256 Checksum** | `fc6f161a0bb28bf719b834132f026ebe692dc6bc633a559d11db412694ed472e` | `8cb9098fa2b9db2fea73588189606c0ec787902d0125e806524a63b0d20fe259` |
| **Signing Certificate SHA-256** | `ca3b2be970b13bef0e566a9eb692653ff4abc7041d235f68419734383cdff820` | `d091034cc4cdbe34f8ac6d7acebd84f8230e61ffb56ddb91ccfb84b8309fb288` |
| **Signing Schemes** | APK Signature Scheme v2 (`true`), v3 (`true`) | APK Signature Scheme v2 (`true`), v3 (`true`) |
| **Native ABIs Bundled** | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` (Universal APK) | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` (Universal APK) |
| **DEX Layout** | Monolithic multi-DEX (`classes.dex` .. `classes10.dex`) | Monolithic multi-DEX (`classes.dex` .. `classes10.dex`) |

### Storage & Media Manifest Permissions
Both APKs declare the following storage and media permissions in `AndroidManifest.xml`:
- `android.permission.READ_EXTERNAL_STORAGE`
- `android.permission.WRITE_EXTERNAL_STORAGE`
- `android.permission.READ_MEDIA_IMAGES`
- `android.permission.READ_MEDIA_VIDEO`
- `android.permission.READ_MEDIA_VISUAL_USER_SELECTED`
- `android.permission.ACCESS_MEDIA_LOCATION`
- `android.permission.MANAGE_MEDIA`
- `android.permission.WAKE_LOCK`, `android.permission.FOREGROUND_SERVICE`, `android.permission.RECEIVE_BOOT_COMPLETED`

---

## 2. Verified Google Photos Local-Media & Backup Architecture

Using JADX 1.5.1 and custom DEX bytecode analyzers (`scripts/analyze_photos_dex.py`, `scripts/find_target_classes.py`, `scripts/find_resolver_calls.py`, `scripts/fast_jadx.py`), we traced the complete local-media ingestion and cloud backup pipeline across both versions:

### 2.1. Single Choke Point for MediaStore Queries (`ContentResolverWrapper`)
- **DEX Location**:
  - `v7.92.0.977185651`: `Lwba;` (implementing `Lwaw;` in `classes2.dex`)
  - `v7.96.0.996044120`: `Lwtr;` (implementing `Lwtn;` in `classes.dex`)
- **String Anchors**: `"ContentResolverWrapper"`, `"cannot query without read permission: %s"`, `"debug.photos.resolver_errors"`.
- **Key Methods**:
  - `<init>(Landroid/content/Context;)V`: Stores `this.e = context` and `this.a = context.getContentResolver()`.
  - `o(Landroid/net/Uri;)Z`: Read permission check (`!caat.d(uri) || arek.b(this.e)` in `v7.96`, `!byfm.d(uri) || apzp.a(this.e)` in `v7.92`).
  - `c(Uri, String[], String, String[], String)Cursor`: Standard 5-argument query (used on Android 10 / API 29 and earlier by `wtx.a()`, and for single-row lookups across all Android versions).
  - `d(Uri, String[], String, String[], String, CancellationSignal)Cursor`: 6-argument query with `CancellationSignal`.
  - `m(Uri, String[], Bundle)Cursor`: Android 11+ (API 30+) `Bundle` query (used by `wtx.a()` when `b.aC()` is true).
  - `f(Uri, String)ParcelFileDescriptor`: Opens `ParcelFileDescriptor` via `n(Uri, wtq/waz)`.
  - `g(Uri)InputStream`: Opens `InputStream` via `n(Uri, wtq/waz)`.
  - `j(Uri)String`: Queries `this.a.getType(uri)`.
- **Android 10 (`Build.VERSION.SDK_INT == 29`) Quirk in `n(Uri, wtq/waz)`**:
  On Android 10 (`SDK_INT == 29` when `!b.aC()`), `wtr.n` / `wba.n` executes `this.a.query(b2, new String[]{"_data"}, null, null, null)` directly on `ContentResolver`, reads the `"_data"` column, and opens `new File(string)` via `FileInputStream` / `ParcelFileDescriptor.open(file, mode)`.

### 2.2. Incremental MediaStore Sync Engine (`MediaStoreSync`)
- **DEX Location**:
  - `v7.92.0.977185651`: `Lakbo;` (`classes6.dex`)
  - `v7.96.0.996044120`: `Lalch;` (`classes5.dex`)
- **Private Sync Tracking Tables (`Lakxr;` in `classes2.dex`)**:
  - `mediastore_sync(mediastore_id INTEGER PRIMARY KEY, generation_modified INTEGER, date_modified INTEGER, is_deleted INTEGER, batch_edge_marker INTEGER)`
  - `mediastore_sync_account_state(mediastore_id INTEGER, account_id INTEGER, observer_id INTEGER, status INTEGER)`
  - `mediastore_sync_reset(account_id INTEGER PRIMARY KEY)`
- **Discovery & Paging Queries**:
  - `Lalai;` (`classes5.dex` in `v7.96`): Queries `content://media/external/file` for `MAX(_id)`, `MAX(date_modified)`, `MAX(generation_modified)`, `COUNT(*)`.
  - `Lakzo;` (`classes5.dex` in `v7.96`): Queries `(_id > ? OR date_modified >= ?) AND ((media_type = 1 OR media_type = 3) AND (bucket_id IS NOT NULL OR _data IS NOT NULL)) AND is_pending = 0` ordered by `date_modified DESC, _id DESC LIMIT 75`.
  - `Lakzn;` (`classes5.dex` in `v7.96`): Queries `generation_modified > ?` ordered by `generation_modified DESC, _id DESC LIMIT 75`.
  - `Lalbh;` (`classes5.dex` in `v7.96`):
    - `a(List, List)`: Fetches full MediaStore columns for discovered IDs via `_id IN (?, ..., ?)`.
    - `e(albm)`: Keyset pagination `(date_modified, _id) <= (?, ?)` (or `(generation_modified, _id) <= (?, ?)`).

### 2.3. Local-Media Object Creation & Folder Classification (`AllPhotosScanConsumer`)
- **DEX Location**:
  - `v7.92.0.977185651`: `Lavvj;` (`classes.dex`)
  - `v7.96.0.996044120`: `Laxak;` (`classes10.dex`)
- **Required MediaStore Columns (`axak.<clinit>`)**:
  `_id`, `_data`, `mime_type`, `date_modified`, `date_added`, `media_type` (`1` = image, `3` = video), `duration`, `title`, `_size`, `bucket_id`, `bucket_display_name`, `datetaken`, `width`, `height`, `orientation`, `latitude`/`longitude` (SDK < 29), `generation_modified`/`is_trashed`/`date_expires` (SDK >= 30), `owner_package_name`/`is_pending` (SDK >= 29).
- **Mandatory MediaStore URI Format (`Lakst;` / `Lajrn;` & `Lakvb;`)**:
  - `axak` constructs `content://media/external/images/media/<_id>` (`media_type == 1`) or `content://media/external/video/media/<_id>` (`media_type == 3`) via `akst.g(id, mediaType)`.
  - `akvb.F(Uri)` (`MediaStoreExtensionImpl`) and `akst.b(Uri)` (`MediaStoreUtil`) and `caat.d(Uri)` strictly require `scheme == "content"`, `host == "media"`, and a numeric trailing ID (`ContentUris.parseId(uri)`). Any non-MediaStore URI throws `IllegalArgumentException("non-mediastore uri")`.
- **Content Fingerprinting (`dedup_key`) & LocalMedia Builder (`Lysr;` / `Lxzi;`)**:
  - `akvb` opens the `content://media/external/.../<_id>` stream via `wtr.g(uri)` / `wtr.f(uri, "r")` to compute the SHA-1 / content fingerprint (`ahwm` `dedup_key`) and populate the `media_store_extension` table.
  - `axak.f(...)` populates builder `Lysr;` (`v7.96`) / `Lxzi;` (`v7.92`) to construct `Lyss;` / `Lxzj;` (`LocalSyncMedia`), calling:
    - `ysr.d(Uri contentUri)`
    - `ysr.h(Optional<String> filepath)` (sets field `this.d` from `_data`)
    - `ysr.i(Optional<String> folderName)` (sets field `this.g` from `bucket_display_name`)
    - `ysr.a(int bucketId)` (sets `bucket_id`)
    - `ysr.j(boolean inCameraFolder)` (hooked by `DcimFolderClassificationPatch`!)
  - Finally, `yct.M(...)` (`ycg.a(...)`) upserts the row into Google Photos' `local_media` and `media` tables.

### 2.4. Backup Eligibility, Queue Creation, and Upload Content Access
- **Backup Eligibility & Queue (`Lrwt;`, `Lsch;`, `Lsbg;`, `Lsbi;`, `Lsbk;`, `Lsby;`)**:
  - Evaluates `local_media` rows where `in_camera_folder == 1` or `bucket_id` is in the user's backup-enabled buckets (`aisj` / `ahpt`).
  - Inserts eligible `dedup_key` / `content_uri` items into `backup_queue` (`backup_item_status`).
- **Upload Preprocessor & Content Opening (`Lbylm;` / `Lbwqb;`, `Lbyjh;`, `Lbxwp;`, `Lbyim;`, `Lcaat;`)**:
  - `bylm.c(Context, Uri)`: Queries `contentResolver.query(MediaStore.Files.getContentUri("external", id), new String[]{"bucket_display_name", "_data"}, ...)` and tags `_camera_roll_` if `_data.contains("/DCIM/")`.
  - `bylm.d(Context, Uri)` & `caat.a(ContentResolver, Uri)`: Calls `contentResolver.getType(uri)` and falls back to `bxwp.c(context, uri)`.
  - `byjh.a/b/c(Context, Uri)`: On API >= 29, queries `contentResolver.query(uri, new String[]{"_data"}, ...)` to open `new FileInputStream(string)`, falling back to `contentResolver.openInputStream(uri)`.
  - `bxwp.a/c/d(Context, Uri, ...)`: Validates authority `"media"` (`bxwp.f` explicitly whitelists `"media"` in `bxwp.c`) and calls `contentResolver.openInputStream(uri)` / `contentResolver.openAssetFileDescriptor(uri, "r")`.
