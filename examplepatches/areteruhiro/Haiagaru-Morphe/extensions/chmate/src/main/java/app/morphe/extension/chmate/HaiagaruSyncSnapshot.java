package app.morphe.extension.chmate;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

/** Versioned, bounded backup format independent of ChMate's obfuscated classes. */
final class HaiagaruSyncSnapshot {
    static final int BOOKMARKS = 1;
    static final int NG = 2;
    static final int SETTINGS = 4;
    static final int POST_HISTORY = 8;
    static final int KAKIKOMI = 16;
    static final int COOKIES = 32;
    static final int RESPONSES = 64;
    static final int THREAD_ARCHIVES = 128;
    static final int DAT = 256;
    static final int RESOURCES = 512;
    static final int AUTH = 1024;
    static final int DEVICE_DATA = 2048;
    static final int UPLOAD_HISTORY = 4096;
    static final int WACCHOI_HISTORY = 8192;
    static final int WACCHOI_CACHE = 16384;
    static final int ALL = 32767;
    static final int DEFAULT = BOOKMARKS | NG | SETTINGS | POST_HISTORY | KAKIKOMI
            | RESPONSES | THREAD_ARCHIVES | RESOURCES;
    private static final int SCHEMA = 1;
    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;
    // Only legacy/structured JSON is bounded. ZIP payloads have no aggregate size limit.
    static final int MAX_METADATA_BYTES = 64 * 1024 * 1024;
    private static final int MAX_BOOKMARKS = 200_000;
    private static final String HAIAGARU_PREFS =
            "io.github.areteruhiro.chmate.haiagaru.ui-config";
    private static final String RESPONSE_ACTIONS = "haiagaru_response_actions";
    private static final String RESPONSE_TOOLBAR = "resMenuDialog";
    private static final String[] UI_STORES = {
            HAIAGARU_PREFS, RESPONSE_ACTIONS, RESPONSE_TOOLBAR, ToolbarIcons.PREFS,
            ThreadListThumbnailSettings.PREFS, RegisteredImageNg.PREFS, PosterHighlight.PREFS,
            "haiagaru.hidden-id-ng", "haiagaru.local-image-archive", "haiagaru.thread-archive-order",
            "haiagaru_upload_hosts", "haiagaru_imgur_web", "haiagaru.cached-wacchoi-search", SharedNg.PREFS,
            "haiagaru_crash_reporting", "haiagaru.personal-ng-submissions", "haiagaru_reading_auth",
            "haiagaru.external-board-auth", ExternalBoardEditor.PREFS,
            "haiagaru_thread_commands", StringReplacement.PREFS, ProgrammableNgController.PREFS,
            "haiagaru_eddi_search", SharedNgReporterBlocks.PREFS, HomeThreadOrder.PREFS,
            DisplayNames.PREFS, SiteBoardGateway.PREFS
    };
    private static final String[] EXTRA_SETTINGS = {
            StormThreadGroups.PREFS, StormNg.PREFS, "haiagaru_upload_history", LocalAutoBackup.PREFS, BackupOptionSettings.LOCAL, BackupOptionSettings.MEGA
    };

    private static boolean uiStore(String name) {
        return java.util.Arrays.asList(UI_STORES).contains(name);
    }

    private static boolean settingKey(String name, String key) {
        switch (name) {
            case HAIAGARU_PREFS:
                // These keys are feature switches, even though their names refer to authentication.
                return authenticationSwitch(key) || safePreferenceKey(key);
            case RESPONSE_TOOLBAR: return "toolbarSettings".equals(key);
            case "haiagaru_upload_hosts":
                return "imageHost".equals(key) || "videoHost".equals(key) || "imgboxAdult".equals(key);
            case "haiagaru_imgur_web":
                return "enabled".equals(key) || ImgurWebUpload.SHOW_UPLOADS_MENU.equals(key)
                        || "nativeUploadHistory".equals(key) || "uploadThreadHistory".equals(key);
            case "haiagaru_crash_reporting": return "consent_at".equals(key);
            case "haiagaru.personal-ng-submissions":
                return "consent".equals(key) || "type.ID".equals(key) || "type.NAME".equals(key)
                        || "type.WORD".equals(key) || "type.REPORTER".equals(key);
            case "haiagaru_reading_auth": return "agent".equals(key);
            case "haiagaru.external-board-auth": return key.startsWith("enabled:") || key.startsWith("url:");
            case SharedNg.PREFS:
                return "enabled".equals(key) || "showAboon".equals(key) || "threshold".equals(key)
                        || "exceptions".equals(key) || "excludedBoards".equals(key)
                        || SharedNgLocalEdits.KEY.equals(key)
                        || key.startsWith("kind.") && java.util.Arrays.asList(SharedNgIndex.KINDS).contains(key.substring(5));
            case RegisteredImageNg.PREFS:
                return RegisteredImageNg.ENABLE.equals(key) || RegisteredImageNg.COUNT.equals(key)
                        || RegisteredImageNg.LEVEL.equals(key);
            case SiteBoardGateway.PREFS: return SiteBoardGateway.backupSetting(key);
            default: return safePreferenceKey(key);
        }
    }

    private static boolean authenticationSwitch(String key) {
        return BoardCookies.KEY.equals(key) || ExpertSettings.BOARD_COOKIES.equals(key)
                || ExpertSettings.COOKIE_AUTH_UI.equals(key) || ThreadTitleActions.SHOW_AUTH.equals(key)
                || "showExternalBoardAuthMenu".equals(key) || "removeMonaKey".equals(key);
    }

    private static boolean mayRestoreSetting(String name, String key, JSONObject typed) {
        if ((HAIAGARU_PREFS.equals(name) && authenticationSwitch(key))
                || "haiagaru_imgur_web".equals(name)
                || (SiteBoardGateway.PREFS.equals(name) && key.startsWith("cookies:")))
            return "boolean".equals(typed.optString("type")) && typed.opt("value") instanceof Boolean;
        if ("haiagaru_crash_reporting".equals(name))
            return "long".equals(typed.optString("type")) && typed.optLong("value", -1) == 0;
        if ("haiagaru.personal-ng-submissions".equals(name) && "consent".equals(key))
            return "boolean".equals(typed.optString("type")) && Boolean.FALSE.equals(typed.opt("value"));
        return true;
    }

    private HaiagaruSyncSnapshot() {}

    static String describeChanges(Context context, JSONObject remote, int categories, boolean merge)
            throws Exception {
        boolean zipped = remote.optInt("archiveFormat") == 2;
        JSONObject local = validate(zipped ? captureMetadata(context, categories) : capture(context, categories));
        StringBuilder result = new StringBuilder();
        if ((categories & BOOKMARKS) != 0) {
            Set<String> keys = new HashSet<>();
            JSONArray current = local.optJSONArray("bookmarks");
            for (int i = 0; current != null && i < current.length(); i++) {
                JSONObject row = current.getJSONObject(i);
                keys.add(row.optString("name") + ":" + row.optLong("created"));
            }
            int count = 0;
            JSONArray rows = remote.optJSONArray("bookmarks");
            for (int i = 0; rows != null && i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                if (keys.add(row.optString("name") + ":" + row.optLong("created"))) count++;
            }
            result.append("お気に入り・閲覧履歴: 追加 ").append(count).append("件\n");
        }
        if ((categories & SETTINGS) != 0) {
            JSONObject files = remote.optJSONObject("settings");
            int added = 0, changed = 0;
            for (Iterator<String> names = files.keys(); names.hasNext();) {
                String name = names.next();
                if (!settingsName(name, remote.optString("sourcePackage"))) continue;
                String target = name.equals(remote.optString("sourcePackage") + "_preferences")
                        ? context.getPackageName() + "_preferences" : name;
                JSONObject values = files.getJSONObject(name);
                Map<String, ?> existing = context.getSharedPreferences(target, Context.MODE_PRIVATE).getAll();
                for (Iterator<String> keys = values.keys(); keys.hasNext();) {
                    String key = keys.next();
                    if (!settingKey(name, key)) continue;
                    if (!existing.containsKey(key)) added++;
                    else if (!merge && !values.getJSONObject(key).toString().equals(
                            String.valueOf(encodePreference(existing.get(key))))) changed++;
                }
            }
            result.append("設定: 追加 ").append(added).append("項目、更新 ").append(changed).append("項目\n");
            JSONObject notifications=remote.optJSONObject(ThreadWatchBackup.KEY);
            if(notifications!=null)result.append("スレ新着通知: ")
                    .append(notifications.getJSONArray("threads").length()).append("件、確認間隔 ")
                    .append(ThreadWatch.intervalLabel(notifications.getInt("intervalMinutes"))).append('\n');
        }
        if ((categories & NG) != 0) result.append("NG設定: 重複を除いて追加\n");
        if ((categories & POST_HISTORY) != 0) result.append("書き込み履歴: ")
                .append(zipped ? (merge ? "既存ファイルは保持し、不足分のみ追加" : "保存ファイルから復元") : java.util.Objects.equals(local.opt("postDataList"), remote.opt("postDataList"))
                        ? "変更なし" : merge ? "重複を除いて追加" : "ファイルを更新").append('\n');
        if ((categories & KAKIKOMI) != 0) result.append("書き込みメモ: ")
                .append(zipped ? (merge ? "既存ファイルは保持し、不足分のみ追加" : "保存ファイルから復元") : java.util.Objects.equals(local.opt("kakikomi"), remote.opt("kakikomi"))
                        ? "変更なし" : merge ? "不足する記録を追加" : "ファイルを更新").append('\n');
        JSONArray notes = remote.optJSONArray(ResponseNotesBackup.KEY);
        if ((categories & KAKIKOMI) != 0 && notes != null) {
            result.append("Haiagaruのメモ: ").append(notes.length()).append("件")
                    .append(merge ? "（既存メモを保持）" : "（同じメモは上書き）").append('\n');
        }
        if ((categories & COOKIES) != 0) {
            JSONObject cookies = remote.optJSONObject("cookies");
            result.append("Cookie（ログイン情報を含む）: ")
                    .append(cookies == null ? 0 : cookies.length()).append("保存領域を確認");
            if (cookies != null && cookies.length() == 0) result.append("（保存済みCookieなし）");
            result.append('\n');
        }
        for (int i = 0; i < HaiagaruMegaSync.CATEGORY_BITS.length; i++) {
            int bit = HaiagaruMegaSync.CATEGORY_BITS[i];
            if (bit > COOKIES && (categories & bit & remote.optInt("categories")) != 0) {
                result.append(HaiagaruMegaSync.CATEGORY_NAMES[i]).append(merge ? ": 既存は保持・不足分を追加\n" : ": 保存データから復元\n");
            }
        }
        return result.toString();
    }

    static byte[] capture(Context context, int categories) throws Exception {
        return capture(context, categories, false);
    }

    static byte[] captureMetadata(Context context, int categories) throws Exception {
        return capture(context, categories, true);
    }

    private static byte[] capture(Context context, int categories, boolean streamed) throws Exception {
        JSONObject snapshot = new JSONObject();
        snapshot.put("schema", SCHEMA);
        snapshot.put("createdAt", System.currentTimeMillis());
        snapshot.put("sourcePackage", context.getPackageName());
        snapshot.put("categories", categories & ALL);
        if ((categories & BOOKMARKS) != 0) {
            snapshot.put("boards", captureTable(context, "boards"));
            snapshot.put("bookmarks", captureBookmarks(context));
        }
        if ((categories & NG) != 0) {
            snapshot.put("ng", captureNg(context));
            snapshot.put("programmableNg", captureProgrammableNg(context));
        }
        if ((categories & SETTINGS) != 0) {
            snapshot.put("settings", captureSettings(context));
            snapshot.put(ThreadWatchBackup.KEY, ThreadWatchBackup.capture(context));
        }
        if (!streamed && (categories & POST_HISTORY) != 0) {
            snapshot.put("postDataList", readOptional(
                    context.getFileStreamPath("postDataList.json")));
        }
        if ((categories & KAKIKOMI) != 0) {
            snapshot.put(ResponseNotesBackup.KEY, ResponseNotesBackup.capture(context));
        }
        if (!streamed && (categories & KAKIKOMI) != 0) {
            snapshot.put("kakikomi", readOptional(kakikomiFile(context)));
        }
        if ((categories & COOKIES) != 0) snapshot.put("cookies", captureCookies(context));
        byte[] bytes = snapshot.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_METADATA_BYTES) {
            throw new IOException("設定・履歴の構造化データが64 MiBを超えています（アーカイブ総量の上限ではありません）");
        }
        return bytes;
    }

    static JSONObject validate(byte[] bytes) throws Exception {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_METADATA_BYTES) {
            throw new IOException("同期データのサイズが不正です");
        }
        JSONObject snapshot = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
        if (snapshot.optInt("schema", -1) != SCHEMA) {
            throw new IOException("未対応の同期データ形式です");
        }
        int categories = snapshot.optInt("categories", 0);
        if ((categories & ~ALL) != 0 || categories == 0) {
            throw new IOException("同期対象の指定が不正です");
        }
        if ((categories & BOOKMARKS) != 0 && snapshot.optJSONArray("bookmarks") == null) {
            throw new IOException("履歴データがありません");
        }
        if ((categories & NG) != 0 && snapshot.optJSONObject("ng") == null) {
            throw new IOException("NGデータがありません");
        }
        if ((categories & SETTINGS) != 0 && snapshot.optJSONObject("settings") == null) {
            throw new IOException("設定データがありません");
        }
        if ((categories & SETTINGS) != 0 && snapshot.has(ThreadWatchBackup.KEY)) {
            ThreadWatchBackup.validate(snapshot.optJSONObject(ThreadWatchBackup.KEY));
        }
        if ((categories & COOKIES) != 0 && snapshot.optJSONObject("cookies") == null) {
            throw new IOException("Cookieデータがありません");
        }
        if ((categories & KAKIKOMI) != 0 && snapshot.has(ResponseNotesBackup.KEY)) {
            ResponseNotesBackup.validate(snapshot.optJSONArray(ResponseNotesBackup.KEY));
        }
        String source = snapshot.optString("sourcePackage", "");
        if (!source.matches("^[A-Za-z][A-Za-z0-9_.]{2,200}$")) {
            throw new IOException("バックアップ元のパッケージ名が不正です");
        }
        return snapshot;
    }

    /** A recovery copy is created before any live data is changed. */
    static void restore(Context context, JSONObject snapshot, int categories) throws Exception {
        restore(context, snapshot, categories, true);
    }

    static void restore(Context context, JSONObject snapshot, int categories, boolean reconcileDat) throws Exception {
        validate(snapshot.toString().getBytes(StandardCharsets.UTF_8));
        int available = snapshot.optInt("categories", 0);
        int selected = categories & available & ALL;
        File recoveryDir = new File(context.getFilesDir(), "haiagaru-sync-recovery");
        if (!recoveryDir.isDirectory() && !recoveryDir.mkdirs()) {
            throw new IOException("復元前の退避フォルダを作成できません");
        }
        File recovery = new File(recoveryDir, "before-restore-" + System.currentTimeMillis() + ".json");
        writeAtomic(recovery, capture(context, selected));

        if ((selected & BOOKMARKS) != 0) {
            mergeBoards(context, snapshot.optJSONArray("boards"), false);
            mergeBookmarks(context, snapshot.optJSONArray("bookmarks"), false);
        }
        if ((selected & NG) != 0) {
            restoreNg(context, snapshot.optJSONObject("ng"));
        }
        if ((selected & SETTINGS) != 0) {
            restoreSettings(context, snapshot.optJSONObject("settings"),
                    snapshot.optString("sourcePackage", ""));
            BackupOptionSettings.restoreLegacySelection(context,snapshot,false);
        }
        if ((selected & NG) != 0) restoreProgrammableNg(context, snapshot, false);
        if ((selected & POST_HISTORY) != 0 && !snapshot.isNull("postDataList")) {
            writeAtomic(context.getFileStreamPath("postDataList.json"),
                    decodeFile(snapshot.getString("postDataList")));
        }
        if ((selected & KAKIKOMI) != 0 && !snapshot.isNull("kakikomi")) {
            writeAtomic(kakikomiFile(context), decodeFile(snapshot.getString("kakikomi")));
        }
        if ((selected & KAKIKOMI) != 0) {
            ResponseNotesBackup.restore(context, snapshot.optJSONArray(ResponseNotesBackup.KEY), false);
        }
        if ((selected & COOKIES) != 0) restoreCookies(context, snapshot.getJSONObject("cookies"), false);
        if ((selected & SETTINGS) != 0) ThreadWatchBackup.restore(context,snapshot.optJSONObject(ThreadWatchBackup.KEY),false);
        if (reconcileDat && (selected & BOOKMARKS) != 0) RestoredThreadCache.reconcile(context,snapshot.optJSONArray("bookmarks"));
    }

    /**
     * Adds only values that are absent on this device.  This is deliberately
     * separate from restore(): source/target synchronization may replace a
     * selected value, while two-way synchronization must never erase a local
     * preference, post, or memo.
     */
    static void mergeMissing(Context context, JSONObject snapshot, int categories) throws Exception {
        mergeMissing(context, snapshot, categories, true);
    }

    static void mergeMissing(Context context, JSONObject snapshot, int categories, boolean reconcileDat) throws Exception {
        validate(snapshot.toString().getBytes(StandardCharsets.UTF_8));
        int selected = categories & snapshot.optInt("categories", 0) & ALL;
        if ((selected & BOOKMARKS) != 0) {
            mergeBoards(context, snapshot.optJSONArray("boards"), true);
            mergeBookmarks(context, snapshot.optJSONArray("bookmarks"), true);
        }
        if ((selected & NG) != 0) restoreNg(context, snapshot.optJSONObject("ng"));
        if ((selected & SETTINGS) != 0) mergeMissingSettings(context,
                snapshot.optJSONObject("settings"), snapshot.optString("sourcePackage", ""));
        if ((selected & SETTINGS) != 0) BackupOptionSettings.restoreLegacySelection(context,snapshot,true);
        if ((selected & NG) != 0) restoreProgrammableNg(context, snapshot, true);
        if ((selected & POST_HISTORY) != 0 && !snapshot.isNull("postDataList")) {
            mergeJsonArrayFile(context.getFileStreamPath("postDataList.json"),
                    decodeFile(snapshot.getString("postDataList")));
        }
        if ((selected & KAKIKOMI) != 0 && !snapshot.isNull("kakikomi")) {
            mergeTextFile(kakikomiFile(context), decodeFile(snapshot.getString("kakikomi")));
        }
        if ((selected & KAKIKOMI) != 0) {
            ResponseNotesBackup.restore(context, snapshot.optJSONArray(ResponseNotesBackup.KEY), true);
        }
        if ((selected & COOKIES) != 0) restoreCookies(context, snapshot.getJSONObject("cookies"), true);
        if ((selected & SETTINGS) != 0) ThreadWatchBackup.restore(context,snapshot.optJSONObject(ThreadWatchBackup.KEY),true);
        if (reconcileDat && (selected & BOOKMARKS) != 0) RestoredThreadCache.reconcile(context,snapshot.optJSONArray("bookmarks"));
    }

    private static boolean cookieStoreName(String name) {
        return name != null && name.matches("^[A-Za-z0-9_.-]{1,160}$")
                && name.toLowerCase(java.util.Locale.ROOT).contains("cookie");
    }

    private static JSONObject captureCookies(Context context) throws Exception {
        JSONObject stores = new JSONObject();
        File directory = new File(context.getApplicationInfo().dataDir, "shared_prefs");
        File[] entries = directory.listFiles((parent, name) ->
                name.endsWith(".xml") && cookieStoreName(name.substring(0, name.length() - 4)));
        if (entries == null) return stores;
        if (entries.length > 32) throw new IOException("Cookie保存領域が多すぎます");
        for (File entry : entries) {
            String name = entry.getName().substring(0, entry.getName().length() - 4);
            JSONObject values = new JSONObject();
            for (Map.Entry<String, ?> item : context.getSharedPreferences(name, Context.MODE_PRIVATE)
                    .getAll().entrySet()) {
                if (item.getKey().length() > 2048 || !(item.getValue() instanceof String)) continue;
                String value = (String) item.getValue();
                if (value.length() <= MAX_FILE_BYTES) values.put(item.getKey(), value);
            }
            stores.put(name, values);
        }
        return stores;
    }

    private static void restoreCookies(Context context, JSONObject stores, boolean missingOnly)
            throws Exception {
        if (stores.length() > 32) throw new IOException("Cookie保存領域が多すぎます");
        for (Iterator<String> names = stores.keys(); names.hasNext();) {
            String name = names.next();
            if (!cookieStoreName(name)) throw new IOException("Cookie保存領域の名前が不正です");
            JSONObject values = stores.optJSONObject(name);
            if (values == null) throw new IOException("Cookieデータが不正です");
            SharedPreferences prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            for (Iterator<String> keys = values.keys(); keys.hasNext();) {
                String key = keys.next();
                if (key.length() > 2048 || !(values.opt(key) instanceof String)) {
                    throw new IOException("Cookie項目が不正です");
                }
                String value = values.getString(key);
                if (value.length() > MAX_FILE_BYTES) throw new IOException("Cookie項目が大きすぎます");
                if (!missingOnly || !prefs.contains(key)) editor.putString(key, value);
            }
            if (!editor.commit()) throw new IOException("Cookieを復元できませんでした");
        }
    }

    private static JSONArray captureBookmarks(Context context) throws Exception {
        return captureTable(context, "bookmarks");
    }

    private static JSONArray captureTable(Context context, String table) throws Exception {
        JSONArray rows = new JSONArray();
        File file = context.getDatabasePath("roidon.sqlite");
        if (!file.isFile()) return rows;
        SQLiteDatabase db = SQLiteDatabase.openDatabase(
                file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
        try (Cursor cursor = db.query(table, null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                if (rows.length() >= MAX_BOOKMARKS) {
                    throw new IOException("履歴が同期上限を超えています");
                }
                JSONObject row = new JSONObject();
                for (int index = 0; index < cursor.getColumnCount(); index++) {
                    String column = cursor.getColumnName(index);
                    if ("_id".equals(column)) continue;
                    switch (cursor.getType(index)) {
                        case Cursor.FIELD_TYPE_INTEGER:
                            row.put(column, cursor.getLong(index));
                            break;
                        case Cursor.FIELD_TYPE_FLOAT:
                            row.put(column, cursor.getDouble(index));
                            break;
                        case Cursor.FIELD_TYPE_STRING:
                            row.put(column, cursor.getString(index));
                            break;
                        case Cursor.FIELD_TYPE_NULL:
                            row.put(column, JSONObject.NULL);
                            break;
                        default:
                            // This table has no binary columns in supported ChMate builds.
                            break;
                    }
                }
                rows.put(row);
            }
        } finally {
            db.close();
        }
        return rows;
    }

    private static void mergeBoards(Context context, JSONArray rows, boolean missingOnly) throws Exception {
        if (rows == null) return; // Old backups contain no board records.
        if (rows.length() > MAX_BOOKMARKS) throw new IOException("板情報が同期上限を超えています");
        File file = context.getDatabasePath("roidon.sqlite");
        if (!file.isFile()) throw new IOException("ChMateの板DBが見つかりません");
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            Set<String> columns = new HashSet<>();
            try (Cursor cursor = db.rawQuery("PRAGMA table_info(boards)", null)) {
                while (cursor.moveToNext()) columns.add(cursor.getString(1));
            }
            db.beginTransaction();
            try {
                for (int i = 0; i < rows.length(); i++) {
                    JSONObject row = rows.getJSONObject(i);
                    String name = row.optString("name", "");
                    if (name.isEmpty()) continue;
                    ContentValues values = new ContentValues();
                    for (String column : columns) {
                        if ("_id".equals(column) || !row.has(column) || row.isNull(column)) continue;
                        Object value = row.get(column);
                        if (value instanceof String) values.put(column, (String)value);
                        else if (value instanceof Number) values.put(column, ((Number)value).longValue());
                    }
                    try (Cursor existing = db.query("boards", new String[]{"name"}, "name=?", new String[]{name}, null, null, null)) {
                        if (existing.moveToFirst()) {
                            if (!missingOnly) {
                                ContentValues favorites = new ContentValues();
                                for (String key : new String[]{"flag", "board_order"})
                                    if (values.containsKey(key)) favorites.put(key, values.getAsLong(key));
                                if (favorites.size() > 0) db.update("boards", favorites, "name=?", new String[]{name});
                            }
                        } else if (db.insert("boards", null, values) == -1) {
                            throw new IOException("板情報を復元できませんでした");
                        }
                    }
                }
                db.setTransactionSuccessful();
            } finally { db.endTransaction(); }
        }
    }

    private static void mergeBookmarks(Context context, JSONArray rows, boolean missingOnly) throws Exception {
        if (rows == null || rows.length() > MAX_BOOKMARKS) {
            throw new IOException("履歴データが不正です");
        }
        File file = context.getDatabasePath("roidon.sqlite");
        if (!file.isFile()) throw new IOException("ChMateの履歴DBが見つかりません");
        SQLiteDatabase db = SQLiteDatabase.openDatabase(
                file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
        Set<String> columns = new HashSet<>();
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(bookmarks)", null)) {
            while (cursor.moveToNext()) columns.add(cursor.getString(1));
        }
        db.beginTransaction();
        try {
            for (int index = 0; index < rows.length(); index++) {
                JSONObject row = rows.getJSONObject(index);
                String name = row.optString("name", "");
                long created = row.optLong("created", -1);
                if (name.isEmpty() || created < 0) continue;
                ContentValues values = new ContentValues();
                for (String column : columns) {
                    if ("_id".equals(column) || !row.has(column) || row.isNull(column)) continue;
                    Object value = row.get(column);
                    if (value instanceof String) values.put(column, (String) value);
                    else if (value instanceof Number) values.put(column, ((Number) value).longValue());
                }
                // Native flag is the star rating (BBSThread.rating), not a collection
                // of unrelated bits. Restore it even when this thread already exists.
                // Keep the local read position, counts and title of existing rows.
                long inserted = db.insertWithOnConflict("bookmarks", null, values, SQLiteDatabase.CONFLICT_IGNORE);
                if (inserted == -1 && values.containsKey("flag")) {
                    String[] key = {name, Long.toString(created)};
                    try (Cursor existing = db.query("bookmarks", new String[]{"flag"},
                            "name=? AND created=?", key, null, null, null)) {
                        if (!existing.moveToFirst()) throw new IOException("履歴を復元できませんでした");
                        if (!missingOnly || existing.getLong(0) == 0) {
                            ContentValues stars = new ContentValues();
                            stars.put("flag", values.getAsLong("flag"));
                            if (values.containsKey("bookmark_order"))
                                stars.put("bookmark_order", values.getAsLong("bookmark_order"));
                            db.update("bookmarks", stars, "name=? AND created=?", key);
                        }
                    }
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    private static JSONObject captureNg(Context context) throws Exception {
        JSONObject files = new JSONObject();
        File directory = new File(externalRoot(context), "ng");
        File[] entries = directory.listFiles((parent, name) ->
                name.startsWith("_") && name.endsWith(".json"));
        if (entries == null) return files;
        for (File entry : entries) files.put(entry.getName(), readOptional(entry));
        return files;
    }

    private static void restoreNg(Context context, JSONObject files) throws Exception {
        if (files == null) throw new IOException("NGデータがありません");
        File directory = new File(externalRoot(context), "ng");
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("NGフォルダを作成できません");
        }
        for (Iterator<String> names = files.keys(); names.hasNext();) {
            String name = names.next();
            if (!name.matches("^_[A-Za-z0-9_-]+\\.json$") || files.isNull(name)) continue;
            byte[] remote = decodeFile(files.getString(name));
            // Both formats are JSON arrays. Merge by item, never remove local rules.
            JSONArray merged = new JSONArray();
            Set<String> seen = new HashSet<>();
            addUniqueJson(merged, seen, readOptional(new File(directory, name)));
            addUniqueJson(merged, seen, Base64.encodeToString(remote, Base64.NO_WRAP));
            writeAtomic(new File(directory, name),
                    merged.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void addUniqueJson(JSONArray result, Set<String> seen, String encoded)
            throws Exception {
        if (encoded == null) return;
        JSONArray array = new JSONArray(new String(decodeFile(encoded), StandardCharsets.UTF_8));
        for (int index = 0; index < array.length(); index++) {
            Object entry = array.get(index);
            if (seen.add(entry.toString())) result.put(entry);
        }
    }

    private static JSONObject captureProgrammableNg(Context context) throws Exception {
        JSONObject values = new JSONObject();
        SharedPreferences preferences = context.getSharedPreferences(ProgrammableNgController.PREFS,
                Context.MODE_PRIVATE);
        Map<String, ?> original = preferences.getAll();
        for (String key : new String[]{ProgrammableNgController.RULES_KEY, ProgrammableNgController.ENABLED_KEY}) {
            Object value = original.get(key);
            if (value != null) values.put(key, encodePreference(value));
        }
        return values;
    }

    private static void restoreProgrammableNg(Context context, JSONObject snapshot, boolean merge)
            throws Exception {
        JSONObject values = snapshot.optJSONObject("programmableNg");
        // Older backups stored these preferences only in the settings category.
        JSONObject settings = snapshot.optJSONObject("settings");
        if (values == null && settings != null) values = settings.optJSONObject(ProgrammableNgController.PREFS);
        if (values == null) return; // A legacy NG-only backup must not clear local rules.
        JSONObject allowed = new JSONObject();
        for (String key : new String[]{ProgrammableNgController.RULES_KEY, ProgrammableNgController.ENABLED_KEY}) {
            if (values.has(key)) allowed.put(key, values.get(key));
        }
        JSONObject files = new JSONObject().put(ProgrammableNgController.PREFS, allowed);
        // Scripts are opaque user text: never rewrite package names inside them.
        if (merge) mergeMissingSettings(context, files, "");
        else restoreSettings(context, files, "", false);
    }

    private static JSONObject captureSettings(Context context) throws Exception {
        JSONObject files = new JSONObject();
        java.util.List<String> names = new java.util.ArrayList<>();
        names.add(context.getPackageName() + "_preferences"); names.add(HAIAGARU_PREFS);
        java.util.Collections.addAll(names, EXTRA_SETTINGS);
        for (String name : UI_STORES) if (!HAIAGARU_PREFS.equals(name)) names.add(name);
        for (String name : names) {
            JSONObject values = new JSONObject();
            for (Map.Entry<String, ?> entry : context.getSharedPreferences(
                    name, Context.MODE_PRIVATE).getAll().entrySet()) {
                if (!settingKey(name, entry.getKey())) continue;
                if(name.equals(LocalAutoBackup.PREFS)&&!LocalAutoBackup.backupSetting(entry.getKey()))continue;
                if(BackupOptionSettings.store(name)&&!BackupOptionSettings.key(name,entry.getKey()))continue;
                JSONObject typed = encodePreference(entry.getValue());
                if (typed != null && mayRestoreSetting(name, entry.getKey(), typed))
                    values.put(entry.getKey(), typed);
            }
            // Empty stores are meaningful: all their settings use built-in defaults.
            if (uiStore(name) || values.length() > 0) files.put(name, values);
        }
        return files;
    }

    private static void restoreSettings(Context context, JSONObject files, String sourcePackage)
            throws Exception {
        restoreSettings(context, files, sourcePackage, true);
    }

    private static void restoreSettings(Context context, JSONObject files, String sourcePackage,
            boolean overwriteMissing) throws Exception {
        if (files == null) throw new IOException("設定データがありません");
        for (Iterator<String> names = files.keys(); names.hasNext();) {
            String name = names.next();
            if (!settingsName(name, sourcePackage)) continue;
            String targetName = !sourcePackage.isEmpty()
                    && name.equals(sourcePackage + "_preferences")
                    ? context.getPackageName() + "_preferences" : name;
            JSONObject values = files.optJSONObject(name);
            if (values == null) continue;
            if(name.equals(LocalAutoBackup.PREFS)){
                restoreLocalAutoBackup(context,values,false);continue;
            }
            if(BackupOptionSettings.store(name)){BackupOptionSettings.restore(context,name,values,false);continue;}
            SharedPreferences target = context.getSharedPreferences(targetName, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = target.edit();
            if (overwriteMissing && uiStore(name)) {
                for (String key : target.getAll().keySet()) {
                    if (settingKey(name, key) && !values.has(key) && !MinimalSetup.PROMPT.equals(key)
                            && !"consent".equals(key) && !"consent_at".equals(key)) editor.remove(key);
                }
            }
            for (Iterator<String> keys = values.keys(); keys.hasNext();) {
                String key = keys.next();
                if (!settingKey(name, key)) continue;
                JSONObject value = values.optJSONObject(key);
                if (value == null || !mayRestoreSetting(name, key, value)) continue;
                switch (value.optString("type")) {
                    case "boolean": editor.putBoolean(key, value.getBoolean("value")); break;
                    case "int": editor.putInt(key, value.getInt("value")); break;
                    case "long": editor.putLong(key, value.getLong("value")); break;
                    case "float": editor.putFloat(key, (float) value.getDouble("value")); break;
                    case "string":
                        String text = value.getString("value");
                        if (!sourcePackage.isEmpty() && !name.equals(ProgrammableNgController.PREFS)) {
                            text = text.replace(sourcePackage, context.getPackageName());
                        }
                        editor.putString(key, text);
                        break;
                    case "strings":
                        JSONArray array = value.getJSONArray("value");
                        Set<String> strings = new HashSet<>();
                        for (int index = 0; index < array.length(); index++) {
                            strings.add(array.getString(index));
                        }
                        editor.putStringSet(key, strings);
                        break;
                    default: break;
                }
            }
            if (HAIAGARU_PREFS.equals(name)) {
                // Explicit choices in older archives predate some migration flags.
                if (values.has("chtoio")) editor.putBoolean("chtoioDefaultOnMigrationV1", true);
                if (values.has(QuickFilterOptions.TRANSPARENT)) editor.putBoolean("bottomFilterOpaqueMigrationV1", true);
                if (values.has(BackgroundPostingUi.ENABLED)) editor.putBoolean("backgroundPostingOptInMigrationV1", true);
                if (values.has("popularReplyDirect")) editor.putBoolean("popularReplyDirectOffV1", true);
                if (values.has(SiteCardExclusions.KEY)) editor.putBoolean("youtubeOembedCardsMigrationV1", true);
            }
            if (!editor.commit()) throw new IOException("設定の復元に失敗しました: " + targetName);
        }
    }

    private static void mergeMissingSettings(Context context, JSONObject files, String sourcePackage)
            throws Exception {
        if (files == null) throw new IOException("設定データがありません");
        for (Iterator<String> names = files.keys(); names.hasNext();) {
            String name = names.next();
            if (!settingsName(name, sourcePackage)) continue;
            String targetName = !sourcePackage.isEmpty()
                    && name.equals(sourcePackage + "_preferences")
                    ? context.getPackageName() + "_preferences" : name;
            JSONObject values = files.optJSONObject(name);
            if (values == null) continue;
            if(name.equals(LocalAutoBackup.PREFS)){
                restoreLocalAutoBackup(context,values,true);continue;
            }
            if(BackupOptionSettings.store(name)){BackupOptionSettings.restore(context,name,values,true);continue;}
            SharedPreferences preferences = context.getSharedPreferences(
                    targetName, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            boolean changed = false;
            for (Iterator<String> keys = values.keys(); keys.hasNext();) {
                String key = keys.next();
                if (!settingKey(name, key) || preferences.contains(key)) continue;
                JSONObject value = values.optJSONObject(key);
                if (value == null || !mayRestoreSetting(name, key, value)) continue;
                switch (value.optString("type")) {
                    case "boolean": editor.putBoolean(key, value.getBoolean("value")); changed = true; break;
                    case "int": editor.putInt(key, value.getInt("value")); changed = true; break;
                    case "long": editor.putLong(key, value.getLong("value")); changed = true; break;
                    case "float": editor.putFloat(key, (float) value.getDouble("value")); changed = true; break;
                    case "string":
                        String text = value.getString("value");
                        if (!sourcePackage.isEmpty() && !name.equals(ProgrammableNgController.PREFS)) text = text.replace(sourcePackage, context.getPackageName());
                        editor.putString(key, text); changed = true; break;
                    case "strings":
                        JSONArray array = value.getJSONArray("value");
                        Set<String> strings = new HashSet<>();
                        for (int index = 0; index < array.length(); index++) strings.add(array.getString(index));
                        editor.putStringSet(key, strings); changed = true; break;
                    default: break;
                }
            }
            if (changed && !editor.commit()) throw new IOException("設定の追加に失敗しました: " + targetName);
        }
    }

    private static void mergeJsonArrayFile(File target, byte[] remote) throws Exception {
        JSONArray merged = new JSONArray();
        Set<String> seen = new LinkedHashSet<>();
        String local = readUtf8(target);
        if (local != null) addArrayValues(merged, seen, new JSONArray(local));
        addArrayValues(merged, seen, new JSONArray(new String(remote, StandardCharsets.UTF_8)));
        writeAtomic(target, merged.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void addArrayValues(JSONArray result, Set<String> seen, JSONArray source)
            throws JSONException {
        for (int index = 0; index < source.length(); index++) {
            Object value = source.get(index);
            String key = value.toString();
            if (seen.add(key)) result.put(value);
        }
    }

    private static void mergeTextFile(File target, byte[] remote) throws Exception {
        String local = readUtf8(target);
        String incoming = new String(remote, StandardCharsets.UTF_8);
        // Preserve line order, blank lines and repeated body text. Never dedupe
        // individual lines: they are not independent posting records.
        if (local == null || local.isEmpty()) writeAtomic(target, remote);
        else if (!incoming.isEmpty() && !local.contains(incoming)) {
            if (incoming.startsWith(local)) writeAtomic(target, remote);
            else writeAtomic(target, (local + (local.endsWith("\n") ? "" : "\n")
                    + incoming).getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String readUtf8(File file) throws IOException {
        String encoded = readOptional(file);
        return encoded == null ? null : new String(decodeFile(encoded), StandardCharsets.UTF_8);
    }

    private static JSONObject encodePreference(Object value) throws JSONException {
        JSONObject typed = new JSONObject();
        if (value instanceof Boolean) typed.put("type", "boolean");
        else if (value instanceof Integer) typed.put("type", "int");
        else if (value instanceof Long) typed.put("type", "long");
        else if (value instanceof Float) typed.put("type", "float");
        else if (value instanceof String) typed.put("type", "string");
        else if (value instanceof Set) {
            typed.put("type", "strings");
            typed.put("value", new JSONArray((Set<?>) value));
            return typed;
        } else return null;
        typed.put("value", value);
        return typed;
    }

    private static boolean safePreferenceName(String name) {
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        return (name.matches("^[A-Za-z0-9_.-]{1,160}$")
                && !lower.contains("cookie") && !lower.contains("oauth")
                && !lower.contains("account") && !lower.contains("auth")
                && !lower.contains("2chapi") && !lower.contains("sync"))
                || HAIAGARU_PREFS.equals(name);
    }

    private static void restoreLocalAutoBackup(Context context,JSONObject values,boolean missingOnly)throws Exception {
        SharedPreferences prefs=context.getSharedPreferences(LocalAutoBackup.PREFS,0);
        SharedPreferences.Editor editor=prefs.edit();
        for(String key:new String[]{"hours","keep","categories"}){
            if(!values.has(key)||missingOnly&&prefs.contains(key))continue;
            JSONObject entry=values.getJSONObject(key);
            if(!"int".equals(entry.optString("type")))throw new IOException("自動バックアップ設定の型が不正です");
            int number=entry.getInt("value");
            if(key.equals("hours")&&(number<1||number>8760)||key.equals("keep")&&(number<1||number>100)
                    ||key.equals("categories")&&(number<0||(number&~ALL)!=0))throw new IOException("自動バックアップ設定の値が不正です");
            editor.putInt(key,number);
        }
        if(values.has("enabled")&&(!missingOnly||!prefs.contains("enabled"))){
            JSONObject value=values.getJSONObject("enabled");
            if(!"boolean".equals(value.optString("type")))throw new IOException("自動バックアップの有効状態が不正です");
            editor.putBoolean("enabled",value.getBoolean("value"));
        }
        if(values.has("tree")&&(!missingOnly||!prefs.contains("tree"))){
            JSONObject value=values.getJSONObject("tree");
            if(!"string".equals(value.optString("type")))throw new IOException("保存先フォルダの形式が不正です");
            String tree=value.getString("value");
            if(!tree.isEmpty()){
                android.net.Uri uri=android.net.Uri.parse(tree);
                if(tree.length()>8192||!"content".equals(uri.getScheme())
                        ||!android.provider.DocumentsContract.isTreeUri(uri))throw new IOException("保存先フォルダが不正です");
            }
            String current=prefs.getString("tree","");
            // A valid destination selected on this installation takes priority.
            if(!LocalAutoBackup.folderGranted(context,current)&&!current.equals(tree))
                editor.putString("tree",tree).remove("files").remove("last").remove("status");
        }
        // URI permissions cannot survive uninstall. Preserve the requested ON
        // state, but LocalAutoBackup gates writes until the folder is reselected.
        // Never import retention ownership or successful-run timestamps.
        if(!editor.commit())throw new IOException("自動バックアップ設定の復元に失敗しました");
    }

    private static boolean settingsName(String name, String sourcePackage) {
        return name.equals(sourcePackage + "_preferences") || name.equals(HAIAGARU_PREFS)
                || uiStore(name) || java.util.Arrays.asList(EXTRA_SETTINGS).contains(name);
    }

    private static boolean safePreferenceKey(String key) {
        String lower = key.toLowerCase(java.util.Locale.ROOT);
        return key.length() <= 160 && !lower.contains("token")
                && !lower.contains("secret") && !lower.contains("password")
                && !lower.contains("cookie") && !lower.contains("session")
                && !lower.contains("monakey") && !lower.contains("oauth")
                && !lower.contains("auth") && !lower.contains("credential")
                && !lower.contains("account") && !lower.contains("login")
                && !lower.contains("apikey") && !lower.contains("api_key")
                && !lower.contains("bearer") && !lower.contains("passwd");
    }

    static File externalRoot(Context context) throws IOException {
        File root = context.getExternalFilesDir(null);
        if (root == null) throw new IOException("アプリの外部保存領域を利用できません");
        return new File(root, "2chMate");
    }

    private static File kakikomiFile(Context context) throws IOException {
        return new File(externalRoot(context), "kakikomi.txt");
    }

    private static String readOptional(File file) throws IOException {
        if (file == null || !file.isFile()) return null;
        if (file.length() > MAX_FILE_BYTES) throw new IOException("同期ファイルが16 MiBを超えています");
        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > MAX_FILE_BYTES) {
                    throw new IOException("同期ファイルが16 MiBを超えています");
                }
                output.write(buffer, 0, count);
            }
            return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
        }
    }

    private static byte[] decodeFile(String encoded) throws IOException {
        if (encoded == null || encoded.length() > MAX_FILE_BYTES * 2) {
            throw new IOException("同期ファイルが大きすぎます");
        }
        try {
            byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
            if (bytes.length > MAX_FILE_BYTES) throw new IOException("同期ファイルが大きすぎます");
            return bytes;
        } catch (IllegalArgumentException error) {
            throw new IOException("同期ファイルの形式が不正です", error);
        }
    }

    private static void writeAtomic(File target, byte[] bytes) throws IOException {
        if (bytes.length > MAX_FILE_BYTES && !target.getName().endsWith(".json")) {
            throw new IOException("復元ファイルが大きすぎます");
        }
        File parent = target.getParentFile();
        if (parent == null || (!parent.isDirectory() && !parent.mkdirs())) {
            throw new IOException("復元先のフォルダを作成できません");
        }
        File temporary = new File(parent, target.getName() + ".haiagaru-tmp");
        try (FileOutputStream output = new FileOutputStream(temporary)) {
            output.write(bytes);
            output.getFD().sync();
        }
        if (!temporary.renameTo(target)) {
            throw new IOException("復元ファイルを確定できません: " + target.getName());
        }
    }
}
