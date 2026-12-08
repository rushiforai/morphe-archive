package com.every_bits.pr_13.bridge;

import android.app.Activity;
import android.app.Application;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabaseLockedException;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteStatement;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.zip.CRC32;

@SuppressWarnings("unused")
public final class Pr13BridgeRuntime {
    private static final String TAG = "Pr13BridgeRuntime";
    private static final String DB_NAME = "pr_app8.db";
    private static final String HOME_WIDGET_PREFS = "HomeWidgetPreferences";
    private static final String WIDGET_RECEIVER_CLASS = "com.every_bits.pr_13.PhraseCounterWidgetReceiver";
    private static final String SETTING_BOX_FILE = "setting_box.hive";
    private static final String LIFECYCLE_CHANNEL = "flutter/lifecycle";

    private static final Set<Long> STANDARD_BUILTIN_DB_IDS = new HashSet<>(
            Arrays.asList(0L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L)
    );
    private static final long RAMADHAN_DB_ID = 14L;

    private static final ReentrantLock DB_LOCK = new ReentrantLock(true);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Object LIFECYCLE_LOCK = new Object();
    private static boolean callbacksRegistered = false;
    private static WeakReference<Activity> mainActivityRef = new WeakReference<>(null);
    private static WeakReference<Object> flutterEngineRef = new WeakReference<>(null);
    private static volatile boolean mainActivityResumed = false;

    private Pr13BridgeRuntime() {}

    public static void attachFlutterEngine(Activity activity, Object flutterEngine) {
        if (activity == null || flutterEngine == null) {
            return;
        }
        synchronized (LIFECYCLE_LOCK) {
            mainActivityRef = new WeakReference<>(activity);
            flutterEngineRef = new WeakReference<>(flutterEngine);
            if (!callbacksRegistered) {
                Application app = activity.getApplication();
                if (app != null) {
                    app.registerActivityLifecycleCallbacks(new MainActivityLifecycleTracker());
                    callbacksRegistered = true;
                }
            }
        }
    }

    public static List<PrEntry> listPrEntries(Context context) {
        DB_LOCK.lock();
        try {
            return withDatabase(context, new DbWork<List<PrEntry>>() {
                @Override
                public List<PrEntry> run(SQLiteDatabase db) {
                    if (!isSchemaReady(db)) {
                        throw serviceError(IPr13Bridge.ERROR_NOT_READY, "PR 13 database is not initialized");
                    }
                    SettingsSnapshot settings = readSettings(context);
                    boolean ramadhanEnabled = isRamadhanModeEnabled(context);
                    String todayDate = todayDateString();
                    String sql = "SELECT id, phrase, latin, meaning, meaning_en, counter, counter_limit, "
                            + "datetime, has_audio, is_archived, phrase_type, is_seasonal "
                            + "FROM phrases "
                            + "WHERE is_archived = 0 AND has_audio != 0 "
                            + "AND (phrase_type IS NULL OR phrase_type != 'customCounter') "
                            + "ORDER BY id ASC";
                    List<PrEntry> standard = new ArrayList<>();
                    PrEntry ramadhanEntry = null;
                    try (Cursor cursor = db.rawQuery(sql, null)) {
                        while (cursor.moveToNext()) {
                            long dbId = cursor.getLong(0);
                            if (dbId == RAMADHAN_DB_ID) {
                                if (ramadhanEnabled) {
                                    ramadhanEntry = buildEntryFromCursor(cursor, settings, todayDate);
                                }
                            } else if (STANDARD_BUILTIN_DB_IDS.contains(dbId)) {
                                standard.add(buildEntryFromCursor(cursor, settings, todayDate));
                            }
                        }
                    }
                    if (standard.isEmpty() && ramadhanEntry == null) {
                        throw serviceError(IPr13Bridge.ERROR_NOT_READY, "No built-in PR entries found");
                    }
                    List<PrEntry> result = new ArrayList<>(standard.size() + (ramadhanEntry != null ? 1 : 0));
                    if (ramadhanEntry != null) {
                        result.add(ramadhanEntry);
                    }
                    result.addAll(standard);
                    return result;
                }
            });
        } finally {
            DB_LOCK.unlock();
        }
    }

    public static PrEntry getPrEntry(Context context, long bridgeId) {
        if (bridgeId <= 0L) {
            throw serviceError(IPr13Bridge.ERROR_INVALID_ID, "ID must be positive");
        }
        final long dbId = toDbId(bridgeId);
        DB_LOCK.lock();
        try {
            return withDatabase(context, new DbWork<PrEntry>() {
                @Override
                public PrEntry run(SQLiteDatabase db) {
                    if (!isSchemaReady(db)) {
                        throw serviceError(IPr13Bridge.ERROR_NOT_READY, "PR 13 database is not initialized");
                    }
                    boolean ramadhanEnabled = isRamadhanModeEnabled(context);
                    if (!isBuiltInVisibleDbId(dbId, ramadhanEnabled)) {
                        throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry not found: " + bridgeId);
                    }
                    SettingsSnapshot settings = readSettings(context);
                    String todayDate = todayDateString();
                    String sql = "SELECT id, phrase, latin, meaning, meaning_en, counter, counter_limit, "
                            + "datetime, has_audio, is_archived, phrase_type, is_seasonal "
                            + "FROM phrases WHERE id = ? LIMIT 1";
                    try (Cursor cursor = db.rawQuery(sql, new String[]{Long.toString(dbId)})) {
                        if (!cursor.moveToFirst()) {
                            throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry not found: " + bridgeId);
                        }
                        if (!isRowEligible(cursor, ramadhanEnabled)) {
                            throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry not eligible: " + bridgeId);
                        }
                        return buildEntryFromCursor(cursor, settings, todayDate);
                    }
                }
            });
        } finally {
            DB_LOCK.unlock();
        }
    }

    public static PrEntry incrementPrEntry(Context context, long bridgeId) {
        if (bridgeId <= 0L) {
            throw serviceError(IPr13Bridge.ERROR_INVALID_ID, "ID must be positive");
        }
        final long dbId = toDbId(bridgeId);
        final PrEntry updated;
        DB_LOCK.lock();
        try {
            updated = withDatabase(context, new DbWork<PrEntry>() {
                @Override
                public PrEntry run(SQLiteDatabase db) {
                    if (!isSchemaReady(db)) {
                        throw serviceError(IPr13Bridge.ERROR_NOT_READY, "PR 13 database is not initialized");
                    }
                    boolean ramadhanEnabled = isRamadhanModeEnabled(context);
                    if (!isBuiltInVisibleDbId(dbId, ramadhanEnabled)) {
                        throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry not found: " + bridgeId);
                    }
                    SettingsSnapshot settings = readSettings(context);
                    long nowMs = System.currentTimeMillis();
                    String todayDate = formatDateMs(nowMs);

                    PrEntry baseEntry;
                    int newCount;
                    boolean markedSuccessful = false;
                    boolean inTransaction = false;
                    try {
                        db.beginTransaction();
                        inTransaction = true;

                        String selectSql = "SELECT id, phrase, latin, meaning, meaning_en, counter, counter_limit, "
                                + "datetime, has_audio, is_archived, phrase_type, is_seasonal "
                                + "FROM phrases WHERE id = ? LIMIT 1";
                        try (Cursor cursor = db.rawQuery(selectSql, new String[]{Long.toString(dbId)})) {
                            if (!cursor.moveToFirst()) {
                                throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry not found: " + bridgeId);
                            }
                            if (!isRowEligible(cursor, ramadhanEnabled)) {
                                throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry not eligible: " + bridgeId);
                            }
                            baseEntry = buildEntryFromCursor(cursor, settings, todayDate);
                        }

                        if (baseEntry.count == Integer.MAX_VALUE) {
                            throw serviceError(IPr13Bridge.ERROR_INTERNAL, "Counter overflow for ID: " + bridgeId);
                        }
                        newCount = baseEntry.count + 1;

                        try (SQLiteStatement updatePhrase = db.compileStatement(
                                "UPDATE phrases SET counter = ?, datetime = ? WHERE id = ?")) {
                            updatePhrase.bindLong(1, newCount);
                            updatePhrase.bindLong(2, nowMs);
                            updatePhrase.bindLong(3, dbId);
                            int rows = updatePhrase.executeUpdateDelete();
                            if (rows != 1) {
                                throw serviceError(IPr13Bridge.ERROR_NOT_FOUND, "PR entry disappeared: " + bridgeId);
                            }
                        }

                        int historyRows;
                        try (SQLiteStatement updateHistory = db.compileStatement(
                                "UPDATE history SET count = count + 1, updated_at = ? "
                                        + "WHERE phrase_id = ? AND phrase_date = ?")) {
                            updateHistory.bindLong(1, nowMs);
                            updateHistory.bindLong(2, dbId);
                            updateHistory.bindString(3, todayDate);
                            historyRows = updateHistory.executeUpdateDelete();
                        }
                        if (historyRows == 0) {
                            try (SQLiteStatement insertHistory = db.compileStatement(
                                    "INSERT INTO history (phrase_id, count, phrase_date, updated_at) "
                                            + "VALUES (?, 1, ?, ?)")) {
                                insertHistory.bindLong(1, dbId);
                                insertHistory.bindString(2, todayDate);
                                insertHistory.bindLong(3, nowMs);
                                long rowId = insertHistory.executeInsert();
                                if (rowId < 0L) {
                                    throw serviceError(IPr13Bridge.ERROR_INTERNAL, "Failed to insert history row");
                                }
                            }
                        }

                        db.setTransactionSuccessful();
                        markedSuccessful = true;
                    } catch (RuntimeException e) {
                        if (isServiceSpecificException(e)) {
                            throw e;
                        }
                        throw serviceError(
                                markedSuccessful ? IPr13Bridge.ERROR_OUTCOME_UNKNOWN : IPr13Bridge.ERROR_INTERNAL,
                                "Database increment failed: " + e.getMessage()
                        );
                    } finally {
                        if (inTransaction) {
                            try {
                                db.endTransaction();
                            } catch (RuntimeException endEx) {
                                if (markedSuccessful) {
                                    throw serviceError(
                                            IPr13Bridge.ERROR_OUTCOME_UNKNOWN,
                                            "Commit outcome unknown: " + endEx.getMessage()
                                    );
                                }
                            }
                        }
                    }

                    baseEntry.count = newCount;
                    return baseEntry;
                }
            });
        } finally {
            DB_LOCK.unlock();
        }

        // Durable commit succeeded. Best-effort sync of widget display and live Flutter UI.
        bestEffortSyncWidgetDisplay(context, dbId, updated.count);
        bestEffortRefreshOpenFlutterUi();
        return updated;
    }

    private interface DbWork<T> {
        T run(SQLiteDatabase db);
    }

    private static <T> T withDatabase(Context context, DbWork<T> work) {
        File dbFile = context.getDatabasePath(DB_NAME);
        if (dbFile == null || !dbFile.isFile()) {
            throw serviceError(IPr13Bridge.ERROR_NOT_READY, "PR 13 database file does not exist");
        }
        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.NO_LOCALIZED_COLLATORS
            );
            try (Cursor c = db.rawQuery("PRAGMA busy_timeout = 5000", null)) {
                if (c != null) {
                    c.moveToFirst();
                }
            }
            return work.run(db);
        } catch (SQLiteDatabaseLockedException lockedEx) {
            throw serviceError(IPr13Bridge.ERROR_INTERNAL, "Database busy: " + lockedEx.getMessage());
        } catch (SQLiteException sqlEx) {
            throw serviceError(IPr13Bridge.ERROR_INTERNAL, "Database error: " + sqlEx.getMessage());
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static boolean isSchemaReady(SQLiteDatabase db) {
        if (!tableExists(db, "phrases") || !tableExists(db, "history")) {
            return false;
        }
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM phrases", null)) {
            if (!c.moveToFirst()) {
                return false;
            }
            return c.getInt(0) > 0;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean tableExists(SQLiteDatabase db, String tableName) {
        try (Cursor c = db.rawQuery(
                "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
                new String[]{tableName})) {
            return c.moveToFirst();
        }
    }

    private static boolean isBuiltInVisibleDbId(long dbId, boolean ramadhanEnabled) {
        if (STANDARD_BUILTIN_DB_IDS.contains(dbId)) {
            return true;
        }
        return ramadhanEnabled && dbId == RAMADHAN_DB_ID;
    }

    private static boolean isRowEligible(Cursor cursor, boolean ramadhanEnabled) {
        long dbId = cursor.getLong(0);
        int hasAudio = cursor.isNull(8) ? 1 : cursor.getInt(8);
        int isArchived = cursor.isNull(9) ? 0 : cursor.getInt(9);
        String phraseType = cursor.isNull(10) ? "standard" : cursor.getString(10);
        int isSeasonal = cursor.isNull(11) ? 0 : cursor.getInt(11);

        if (isArchived != 0 || hasAudio == 0 || "customCounter".equals(phraseType)) {
            return false;
        }
        if (!ramadhanEnabled && (isSeasonal != 0 || "ramadhan".equals(phraseType))) {
            return false;
        }
        return isBuiltInVisibleDbId(dbId, ramadhanEnabled);
    }

    private static PrEntry buildEntryFromCursor(Cursor cursor, SettingsSnapshot settings, String todayDate) {
        long dbId = cursor.getLong(0);
        String phrase = nonNullString(cursor, 1);
        String latin = nonNullString(cursor, 2);
        String meaningId = nonNullString(cursor, 3);
        String meaningEn = nonNullString(cursor, 4);
        int rawCount = cursor.isNull(5) ? 0 : cursor.getInt(5);
        int targetCount = cursor.isNull(6) ? 100 : cursor.getInt(6);
        long datetimeMs = cursor.isNull(7) ? 0L : cursor.getLong(7);
        boolean hasAudio = cursor.isNull(8) || cursor.getInt(8) != 0;

        int effectiveCount = rawCount;
        if (settings.autoResetDaily) {
            if (datetimeMs <= 0L || !todayDate.equals(formatDateMs(datetimeMs))) {
                effectiveCount = 0;
            }
        }

        String resolvedMeaning = ("en".equals(settings.language) && !meaningEn.isEmpty())
                ? meaningEn
                : meaningId;

        PrEntry entry = new PrEntry();
        entry.id = toBridgeId(dbId);
        entry.text = phrase;
        entry.transliteration = latin;
        entry.meaning = resolvedMeaning;
        entry.count = effectiveCount;
        entry.targetCount = targetCount;
        entry.hasAudio = hasAudio;
        return entry;
    }

    private static long toBridgeId(long dbId) {
        return dbId + 1L;
    }

    private static long toDbId(long bridgeId) {
        return bridgeId - 1L;
    }

    private static String nonNullString(Cursor cursor, int col) {
        if (cursor.isNull(col)) {
            return "";
        }
        String s = cursor.getString(col);
        return s != null ? s : "";
    }

    private static String todayDateString() {
        return formatDateMs(System.currentTimeMillis());
    }

    private static String formatDateMs(long epochMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return sdf.format(new Date(epochMs));
    }

    private static boolean isRamadhanModeEnabled(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(HOME_WIDGET_PREFS, Context.MODE_PRIVATE);
            int firstWidgetPhraseId = prefs.getInt("phrase_id_0", -1);
            if (firstWidgetPhraseId == RAMADHAN_DB_ID) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void bestEffortSyncWidgetDisplay(Context context, long dbId, int newCount) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(HOME_WIDGET_PREFS, Context.MODE_PRIVATE);
            int phraseCount = prefs.getInt("phrase_count", 0);
            SharedPreferences.Editor editor = prefs.edit();
            boolean changed = false;
            int targetDbId = (int) dbId;

            for (int i = 0; i < phraseCount; i++) {
                if (prefs.getInt("phrase_id_" + i, -1) == targetDbId) {
                    editor.putInt("phrase_counter_" + i, newCount);
                    changed = true;
                }
            }
            if (prefs.getInt("phrase_id", -1) == targetDbId) {
                editor.putInt("phrase_counter", newCount);
                changed = true;
            } else {
                int currentIdx = prefs.getInt("current_phrase_index", 0);
                if (prefs.getInt("phrase_id_" + currentIdx, -1) == targetDbId) {
                    editor.putInt("phrase_counter", newCount);
                    changed = true;
                }
            }
            if (changed) {
                editor.apply();
                Class<?> receiverClass = Class.forName(WIDGET_RECEIVER_CLASS);
                AppWidgetManager manager = AppWidgetManager.getInstance(context.getApplicationContext());
                int[] ids = manager.getAppWidgetIds(new ComponentName(context, receiverClass));
                if (ids != null && ids.length > 0) {
                    Intent updateIntent = new Intent(context, receiverClass);
                    updateIntent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                    updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
                    context.sendBroadcast(updateIntent);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Best-effort widget refresh failed", t);
        }
    }

    private static void bestEffortRefreshOpenFlutterUi() {
        final Object engine;
        final boolean isResumed;
        synchronized (LIFECYCLE_LOCK) {
            engine = flutterEngineRef.get();
            isResumed = mainActivityResumed;
        }
        if (engine == null || !isResumed) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object currentEngine;
                    boolean currentlyResumed;
                    synchronized (LIFECYCLE_LOCK) {
                        currentEngine = flutterEngineRef.get();
                        currentlyResumed = mainActivityResumed;
                    }
                    if (currentEngine == null || !currentlyResumed) {
                        return;
                    }
                    Object dartExecutor = currentEngine.getClass().getMethod("getDartExecutor").invoke(currentEngine);
                    if (dartExecutor == null) {
                        return;
                    }
                    Class<?> messengerClass = Class.forName("io.flutter.plugin.common.BinaryMessenger");
                    Class<?> codecClass = Class.forName("io.flutter.plugin.common.MessageCodec");
                    Class<?> stringCodecClass = Class.forName("io.flutter.plugin.common.StringCodec");
                    Field instanceField = stringCodecClass.getField("INSTANCE");
                    Object stringCodec = instanceField.get(null);

                    Class<?> channelClass = Class.forName("io.flutter.plugin.common.BasicMessageChannel");
                    Constructor<?> ctor = channelClass.getConstructor(messengerClass, String.class, codecClass);
                    Object channel = ctor.newInstance(dartExecutor, LIFECYCLE_CHANNEL, stringCodec);
                    Method sendMethod = channelClass.getMethod("send", Object.class);
                    sendMethod.invoke(channel, "AppLifecycleState.inactive");
                    sendMethod.invoke(channel, "AppLifecycleState.resumed");
                } catch (Throwable t) {
                    Log.w(TAG, "Best-effort Flutter lifecycle refresh failed", t);
                }
            }
        });
    }

    private static final class SettingsSnapshot {
        final boolean autoResetDaily;
        final String language;

        SettingsSnapshot(boolean autoResetDaily, String language) {
            this.autoResetDaily = autoResetDaily;
            this.language = language;
        }
    }

    private static SettingsSnapshot readSettings(Context context) {
        boolean autoResetDaily = true;
        String language = "id";
        try {
            android.content.pm.ApplicationInfo appInfo = context.getApplicationInfo();
            if (appInfo == null || appInfo.dataDir == null) {
                return new SettingsSnapshot(autoResetDaily, language);
            }
            File hiveFile = new File(new File(appInfo.dataDir, "app_flutter"), SETTING_BOX_FILE);
            if (!hiveFile.isFile() || hiveFile.length() == 0L || hiveFile.length() > 1024L * 1024L) {
                return new SettingsSnapshot(autoResetDaily, language);
            }
            byte[] bytes = readAllBytes(hiveFile);
            Map<String, Object> values = parseHiveFrames(bytes);
            Object autoResetObj = values.get("auto_reset_daily");
            if (autoResetObj instanceof Boolean) {
                autoResetDaily = (Boolean) autoResetObj;
            }
            Object langObj = values.get("language");
            if (langObj instanceof String && !((String) langObj).isEmpty()) {
                language = (String) langObj;
            }
        } catch (Throwable ignored) {
        }
        return new SettingsSnapshot(autoResetDaily, language);
    }

    private static byte[] readAllBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream((int) file.length())) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }

    private static Map<String, Object> parseHiveFrames(byte[] bytes) {
        Map<String, Object> map = new HashMap<>();
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int offset = 0;
        while (offset + 8 <= bytes.length) {
            int frameLen = buf.getInt(offset);
            if (frameLen < 8 || offset + frameLen > bytes.length) {
                break;
            }
            int expectedCrc = buf.getInt(offset + frameLen - 4);
            CRC32 crc = new CRC32();
            crc.update(bytes, offset, frameLen - 4);
            if ((int) crc.getValue() != expectedCrc) {
                break;
            }

            int pos = offset + 4;
            int limit = offset + frameLen - 4;
            int keyType = bytes[pos++] & 0xFF;
            String key = null;
            if (keyType == 0) {
                if (pos + 4 > limit) break;
                pos += 4;
            } else if (keyType == 1) {
                if (pos >= limit) break;
                int keyLen = bytes[pos++] & 0xFF;
                if (pos + keyLen > limit) break;
                key = new String(bytes, pos, keyLen, StandardCharsets.UTF_8);
                pos += keyLen;
            } else {
                break;
            }

            if (key != null) {
                if (pos == limit) {
                    map.remove(key);
                } else if (pos < limit) {
                    int typeId = bytes[pos++] & 0xFF;
                    if (typeId == 0) {
                        map.remove(key);
                    } else if (typeId == 3) {
                        if (pos < limit) {
                            map.put(key, (bytes[pos] & 0xFF) > 0);
                        }
                    } else if (typeId == 4) {
                        if (pos + 4 <= limit) {
                            int strLen = buf.getInt(pos);
                            pos += 4;
                            if (strLen >= 0 && pos + strLen <= limit) {
                                map.put(key, new String(bytes, pos, strLen, StandardCharsets.UTF_8));
                            }
                        }
                    }
                }
            }
            offset += frameLen;
        }
        return map;
    }

    private static RuntimeException serviceError(int errorCode, String message) {
        try {
            Class<?> cls = Class.forName("android.os.ServiceSpecificException");
            Constructor<?> ctor = cls.getConstructor(int.class, String.class);
            return (RuntimeException) ctor.newInstance(errorCode, message != null ? message : "");
        } catch (Throwable t) {
            return new IllegalStateException("PR13 bridge error " + errorCode + ": " + message, t);
        }
    }

    private static boolean isServiceSpecificException(Throwable t) {
        return t != null && "android.os.ServiceSpecificException".equals(t.getClass().getName());
    }

    private static final class MainActivityLifecycleTracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

        @Override
        public void onActivityStarted(Activity activity) {}

        @Override
        public void onActivityResumed(Activity activity) {
            if (isMainActivity(activity)) {
                synchronized (LIFECYCLE_LOCK) {
                    mainActivityRef = new WeakReference<>(activity);
                    mainActivityResumed = true;
                }
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (isMainActivity(activity)) {
                synchronized (LIFECYCLE_LOCK) {
                    mainActivityResumed = false;
                }
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {}

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (isMainActivity(activity)) {
                synchronized (LIFECYCLE_LOCK) {
                    if (mainActivityRef.get() == activity) {
                        mainActivityRef = new WeakReference<>(null);
                        flutterEngineRef = new WeakReference<>(null);
                        mainActivityResumed = false;
                    }
                }
            }
        }

        private static boolean isMainActivity(Activity activity) {
            return activity != null && "com.every_bits.pr_13.MainActivity".equals(activity.getClass().getName());
        }
    }
}
