package app.mcpengu.extension.sbraccount;

import android.accounts.Account;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SyncResult;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Drives Samsung Internet's built-in {@code IRecordDataClient} implementations
 * ({@code OpenTabSyncClientImpl}, {@code BookmarkSyncClientImpl},
 * {@code SavedPageRecordDataSyncClientImpl}, {@code QuickAccessRecordDataSyncClientImpl},
 * {@code HistorySyncClientImpl}) over HTTPS via {@link SamsungCloudDataClient}.
 */
public final class SamsungCloudRecordSyncEngine {
    private static final String TAG = "app.mcpengu.sbr.CloudSync";

    public static final String CID_OPEN_TABS = "P56GWW8N4r";
    public static final String CID_BOOKMARKS = "4OuNBe4y9z";
    public static final String CID_SAVED_PAGES = "Iba9EFx3Qc";
    public static final String CID_SAVED_PAGES_V1 = "QUVql3tKM8";
    public static final String CID_QUICK_ACCESS = "qzac7cSzXP";
    public static final String CID_QUICK_ACCESS_V1 = "kmjqYba23r";
    public static final String CID_HISTORY = "d8gjv0w9qx";

    private static final String PREF_IDENTITY = "ss_scloud_identity";
    private static final String KEY_CATCHUP_PREFIX = "record_sync_catchup_v3_";
    private static final String KEY_SIGNIN_DB_INIT_PREFIX = "record_sync_signin_db_init_";
    private static final String KEY_LAST_SYNC_TS_PREFIX = "record_sync_ts_";
    private static final String KEY_LEGACY_OPENTABS_PROBED_PREFIX = "legacy_kvs_opentabs_probed_";
    private static final long MIN_VALID_SYNC_TIME = 1_000_000_000_000L;
    private static final int MAX_V3_PAGES = 500;
    private static final int MAX_V2_PAGES = 100;
    private static final int MAX_UPLOAD_BATCHES = 25;

    private enum SyncOutcome {
        SUCCESS,
        UNSUPPORTED_ACL,
        FAILED
    }

    private static final class SyncSpec {
        final String contentId;
        final String clientClassName;
        final String tableName;
        final int tableVersion;
        final boolean hasFiles;
        final boolean isStreamSync;

        SyncSpec(String contentId, String clientClassName, String tableName, int tableVersion,
                 boolean hasFiles, boolean isStreamSync) {
            this.contentId = contentId;
            this.clientClassName = clientClassName;
            this.tableName = tableName;
            this.tableVersion = tableVersion;
            this.hasFiles = hasFiles;
            this.isStreamSync = isStreamSync;
        }
    }

    private static final Map<String, SyncSpec> SPECS = new HashMap<>();
    private static final Map<String, Object> LOCKS = new HashMap<>();

    static {
        SyncSpec openTabs = new SyncSpec(
                CID_OPEN_TABS,
                "com.sec.android.app.sbrowser.sync.OpenTabSyncClientImpl",
                "kvs.sbrowsertabs",
                1,
                false,
                false);
        SyncSpec bookmarks = new SyncSpec(
                CID_BOOKMARKS,
                "com.sec.android.app.sbrowser.sync.BookmarkSyncClientImpl",
                "kvs.bookmark",
                1,
                false,
                false);
        SyncSpec savedPages = new SyncSpec(
                CID_SAVED_PAGES,
                "com.sec.android.app.sbrowser.sync.SavedPageRecordDataSyncClientImpl",
                "com.samsung.sbrowser.saved_page",
                1,
                true,
                true);
        SyncSpec quickAccess = new SyncSpec(
                CID_QUICK_ACCESS,
                "com.sec.android.app.sbrowser.sync.QuickAccessRecordDataSyncClientImpl",
                "com.samsung.sbrowser.quickaccess2",
                1,
                false,
                false);
        SyncSpec history = new SyncSpec(
                CID_HISTORY,
                "com.sec.android.app.sbrowser.sync.HistorySyncClientImpl",
                "com.samsung.sbrowser.history",
                1,
                false,
                true);

        SPECS.put(CID_OPEN_TABS, openTabs);
        SPECS.put(CID_BOOKMARKS, bookmarks);
        SPECS.put(CID_SAVED_PAGES, savedPages);
        SPECS.put(CID_SAVED_PAGES_V1, savedPages);
        SPECS.put(CID_QUICK_ACCESS, quickAccess);
        SPECS.put(CID_QUICK_ACCESS_V1, quickAccess);
        SPECS.put(CID_HISTORY, history);

        LOCKS.put(CID_OPEN_TABS, new Object());
        LOCKS.put(CID_BOOKMARKS, new Object());
        LOCKS.put(CID_SAVED_PAGES, new Object());
        LOCKS.put(CID_QUICK_ACCESS, new Object());
        LOCKS.put(CID_HISTORY, new Object());
    }

    // Reflected SBrowser IRecordDataClient + U8.{a,b,c} wrapper metadata
    private static volatile boolean sRefResolved;
    private static Method sPrepare;
    private static Method sGetHeader;
    private static Method sGetData;
    private static Method sSetData;
    private static Method sFinish;
    private static Class<?> sHelperInterface;
    private static Field sLocalKeyListField;

    private static Constructor<?> sHeaderCtor;
    private static Field sHeaderRecordIdField;
    private static Field sHeaderLocalIdField;
    private static Field sHeaderTimestampField;
    private static Field sHeaderStatusField;

    private static Constructor<?> sDataCtorMap;
    private static Constructor<?> sDataCtorList;
    private static Field sDataJsonField;
    private static Field sDataFileMapField;

    private static Constructor<?> sRecordPairCtor;
    private static Field sRecordPairHeaderField;
    private static Field sRecordPairDataField;

    private SamsungCloudRecordSyncEngine() {
    }

    public static boolean isRecordContentId(String cid) {
        return cid != null && SPECS.containsKey(cid);
    }

    static boolean isSupportedInCurrentMode(String cid) {
        // Legacy/SCloud-driven path: every spec participates in ALL modes, including
        // standalone/internal accounts. Samsung Cloud rejects stream_sync tables there with
        // 403 rcode 101001 ONLY when the caller drives them directly; the system scloud app
        // (platform-signed, the "like normal browser" route re-enabled by the meta-data +
        // isSyncInternalizationEnabled changes) owns these tables instead. Denials that do
        // slip through are recorded and surfaced by isV2PermissionDenied.
        return SPECS.containsKey(cid);
    }

    static boolean isPermissionDenied(String cid) {
        if (!isSupportedInCurrentMode(cid)) return false;
        SyncSpec spec = SPECS.get(cid);
        return spec != null && SamsungCloudDataClient.isV2PermissionDenied(spec.tableName);
    }

    private static synchronized boolean ensureReflection() {
        if (sRefResolved) return sRecordPairCtor != null;
        try {
            ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
            Class<?> iClient = Class.forName("com.samsung.android.scloud.lib.storage.api.IRecordDataClient", false, cl);
            sHelperInterface = Class.forName("com.samsung.android.scloud.lib.storage.api.IRecordDataHelper", false, cl);

            sPrepare = iClient.getMethod("prepare", Context.class, String.class);
            sGetHeader = iClient.getMethod("getHeader", Context.class, Bundle.class);
            sGetData = iClient.getMethod("getData", Context.class, List.class);
            sSetData = iClient.getMethod("setData", Context.class, List.class, sHelperInterface);
            sFinish = iClient.getMethod("finish", Context.class, String.class, Bundle.class);

            // Discover obfuscated wrapper classes (U8.c, U8.b, U8.a) via BaseRecordDataSyncClientImpl.mRecordMap generic type
            Class<?> baseClient = Class.forName("com.sec.android.app.sbrowser.sync.BaseRecordDataSyncClientImpl", false, cl);
            try {
                sLocalKeyListField = baseClient.getDeclaredField("mLocalKeyList");
                sLocalKeyListField.setAccessible(true);
            } catch (Throwable t) {
                Log.w(TAG, "Failed to resolve BaseRecordDataSyncClientImpl.mLocalKeyList", t);
            }
            Field recordMapField = baseClient.getDeclaredField("mRecordMap");
            Type genericType = recordMapField.getGenericType();
            Class<?> pairClass = null;
            if (genericType instanceof ParameterizedType) {
                Type[] args = ((ParameterizedType) genericType).getActualTypeArguments();
                if (args.length >= 2 && args[1] instanceof Class<?>) {
                    pairClass = (Class<?>) args[1];
                }
            }
            if (pairClass == null) {
                pairClass = Class.forName("U8.c", false, cl);
            }

            // Pair class holds 2 fields: header (has 1 long + 3 Strings) and data (has JSONObject)
            Class<?> headerClass = null;
            Class<?> dataClass = null;
            for (Field f : pairClass.getDeclaredFields()) {
                f.setAccessible(true);
                Class<?> ft = f.getType();
                if (hasJsonObjectField(ft)) {
                    dataClass = ft;
                    sRecordPairDataField = f;
                } else if (hasLongField(ft)) {
                    headerClass = ft;
                    sRecordPairHeaderField = f;
                }
            }
            if (headerClass == null || dataClass == null) {
                Log.e(TAG, "Failed to resolve record wrapper pair fields on " + pairClass.getName());
                sRefResolved = true;
                return false;
            }

            sRecordPairCtor = pairClass.getDeclaredConstructor(headerClass, dataClass);
            sRecordPairCtor.setAccessible(true);

            // Header class: ctor(long, String, String, String)
            sHeaderCtor = headerClass.getDeclaredConstructor(long.class, String.class, String.class, String.class);
            sHeaderCtor.setAccessible(true);
            Object probe = sHeaderCtor.newInstance(9876543210L, "__RID__", "__LID__", "__ST__");
            for (Field f : headerClass.getDeclaredFields()) {
                f.setAccessible(true);
                if (f.getType() == long.class) {
                    if (f.getLong(probe) == 9876543210L) sHeaderTimestampField = f;
                } else if (f.getType() == String.class) {
                    Object v = f.get(probe);
                    if ("__RID__".equals(v)) sHeaderRecordIdField = f;
                    else if ("__LID__".equals(v)) sHeaderLocalIdField = f;
                    else if ("__ST__".equals(v)) sHeaderStatusField = f;
                }
            }

            // Data class: ctors (JSONObject, HashMap) / (JSONObject, ArrayList)
            for (Constructor<?> c : dataClass.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 2 && p[0] == JSONObject.class) {
                    c.setAccessible(true);
                    if (Map.class.isAssignableFrom(p[1])) sDataCtorMap = c;
                    else if (List.class.isAssignableFrom(p[1])) sDataCtorList = c;
                }
            }
            for (Field f : dataClass.getDeclaredFields()) {
                f.setAccessible(true);
                if (f.getType() == JSONObject.class) sDataJsonField = f;
                else if (Map.class.isAssignableFrom(f.getType())) sDataFileMapField = f;
            }

            sRefResolved = true;
            return sRecordPairCtor != null && sHeaderRecordIdField != null && sDataJsonField != null;
        } catch (Throwable t) {
            Log.e(TAG, "ensureReflection failed", t);
            sRefResolved = true;
            return false;
        }
    }

    private static boolean hasJsonObjectField(Class<?> cls) {
        for (Field f : cls.getDeclaredFields()) {
            if (f.getType() == JSONObject.class) return true;
        }
        return false;
    }

    private static boolean hasLongField(Class<?> cls) {
        for (Field f : cls.getDeclaredFields()) {
            if (f.getType() == long.class) return true;
        }
        return false;
    }

    public static void sendSyncStateMessage(int msgId, Object obj) {
        if (obj == null && isTimestampedSyncMessage(msgId)) {
            obj = Long.valueOf(System.currentTimeMillis());
        }
        try {
            Method getInst = sSyncNotifierGetInst;
            Method sendMsg = sSyncNotifierSendMsg;
            if (getInst == null || sendMsg == null) {
                ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
                Class<?> notifierCls = Class.forName(
                        "com.sec.android.app.sbrowser.common.sync.SyncStateNotifier", false, cl);
                getInst = notifierCls.getDeclaredMethod("getInstance");
                getInst.setAccessible(true);
                sendMsg = notifierCls.getDeclaredMethod("sendMessage", int.class, Object.class);
                sendMsg.setAccessible(true);
                sSyncNotifierGetInst = getInst;
                sSyncNotifierSendMsg = sendMsg;
            }
            Object notifier = getInst.invoke(null);
            if (notifier != null) {
                sendMsg.invoke(notifier, msgId, obj);
            }
        } catch (Throwable t) {
            Log.w(TAG, "sendSyncStateMessage(" + msgId + ") failed", t);
        }
    }

    private static boolean isTimestampedSyncMessage(int msgId) {
        switch (msgId) {
            case 2:
            case 4:
            case 6:
            case 8:
            case 20:
            case 22:
            case 23:
            case 24:
                return true;
            default:
                return false;
        }
    }

    private static void notifyCategorySyncStarted(String contentId) {
        if (CID_OPEN_TABS.equals(contentId)) {
            sendSyncStateMessage(7, null);
        } else if (CID_BOOKMARKS.equals(contentId)) {
            sendSyncStateMessage(3, null);
        } else if (CID_SAVED_PAGES.equals(contentId)) {
            sendSyncStateMessage(5, null);
        } else if (CID_QUICK_ACCESS.equals(contentId)) {
            sendSyncStateMessage(19, null);
        } else if (CID_HISTORY.equals(contentId)) {
            sendSyncStateMessage(21, null);
        }
    }

    private static void notifyCategorySyncCompleted(Context ctx, String contentId) {
        Long now = Long.valueOf(System.currentTimeMillis());
        if (CID_OPEN_TABS.equals(contentId)) {
            try {
                ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
                Class<?> constantsCls = Class.forName(
                        "com.sec.android.app.sbrowser.common.constants.sites.SBrowserProviderConstants", false, cl);
                Uri tabUri = (Uri) constantsCls.getField("TAB_URI").get(null);
                if (tabUri != null && ctx != null) {
                    ctx.getContentResolver().notifyChange(tabUri, null);
                }
            } catch (Throwable ignored) {
            }
            sendSyncStateMessage(8, now);
        } else if (CID_BOOKMARKS.equals(contentId)) {
            sendSyncStateMessage(4, now);
        } else if (CID_SAVED_PAGES.equals(contentId)) {
            sendSyncStateMessage(6, now);
        } else if (CID_QUICK_ACCESS.equals(contentId)) {
            sendSyncStateMessage(20, now);
            sendSyncStateMessage(23, now);
        } else if (CID_HISTORY.equals(contentId)) {
            sendSyncStateMessage(22, now);
        }
    }

    /**
     * Ensures local DB items (Open Tabs, Quick Access shortcuts, Bookmarks, Saved Pages) created
     * before or during sign-in are tagged with the active Samsung Account name and type so they
     * participate in sync and are recognized as signed-in items.
     */
    public static void ensureLocalSignInDbInitialized(Context ctx, String loginId) {
        if (ctx == null || TextUtils.isEmpty(loginId)) return;
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_IDENTITY, Context.MODE_PRIVATE);
        String key = KEY_SIGNIN_DB_INIT_PREFIX + loginId;
        if (!prefs.getBoolean(key, false)) {
            try {
                ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
                Class<?> dbUtilCls = Class.forName(
                        "com.sec.android.app.sbrowser.sites.provider.sync.SBrowserSyncDbUtility", false, cl);
                try {
                    Method updateOnSignIn = dbUtilCls.getDeclaredMethod("updateOnSignIn");
                    updateOnSignIn.setAccessible(true);
                    Object instance = dbUtilCls.getDeclaredConstructor().newInstance();
                    updateOnSignIn.invoke(instance);
                } catch (NoSuchMethodException ignored) {
                    Method updateOnSignIn = dbUtilCls.getDeclaredMethod(
                            "updateOnSignIn", Context.class, String.class);
                    updateOnSignIn.setAccessible(true);
                    updateOnSignIn.invoke(null, ctx, loginId);
                }
            } catch (Throwable t) {
                Log.w(TAG, "SBrowserSyncDbUtility.updateOnSignIn failed", t);
            }
            sendSyncStateMessage(16, Long.valueOf(-1L));
            prefs.edit().putBoolean(key, true).apply();
        }
    }

    /**
     * Repairs non-own-device rows in {@code quickaccess_item} that were previously marked
     * {@code deleted = 1} by the mid-download {@code mLocalKeyList.clear()} bug so that the
     * one-time v3 catch-up re-inserts them cleanly with their real URLs and {@code deleted = 0}.
     */
    private static void repairCorruptedOtherDeviceQuickAccessRows(Context ctx) {
        if (ctx == null) return;
        try {
            ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
            Class<?> devUtilCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.utils.DeviceUtil", false, cl);
            String ownDeviceId = (String) devUtilCls.getDeclaredMethod("getUniqueDeviceId").invoke(null);
            if (TextUtils.isEmpty(ownDeviceId)) return;

            File dbFile = ctx.getDatabasePath("quickaccess.db");
            if (dbFile == null || !dbFile.exists()) return;
            SQLiteDatabase db = null;
            try {
                db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
                int removed = db.delete(
                        "quickaccess_item",
                        "deviceId IS NOT NULL AND deviceId != ? AND deleted = 1",
                        new String[]{ownDeviceId});
                if (removed > 0) {
                    Log.i(TAG, "Cleaned up " + removed
                            + " previously corrupted other-device quickaccess_item rows before catch-up");
                }
            } finally {
                if (db != null) {
                    try {
                        db.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "repairCorruptedOtherDeviceQuickAccessRows failed", t);
        }
    }

    private static volatile boolean sAidlProbeRan = false;

    public static boolean syncContentIds(Context ctx, List<String> cids, boolean isManual) {
        if (ctx == null || cids == null || cids.isEmpty()) return true;
        if (!ensureReflection()) return false;
        // Run the system Samsung Account AIDL probe directly on the caller (sync executor) thread,
        // once per process, so its verdict is in the log before any cloud request is issued.
        if (!sAidlProbeRan) {
            sAidlProbeRan = true;
            try {
                SaAidlProbe.probe(ctx.getApplicationContext(), new SaAidlProbe.Result() {
                    @Override
                    public void onResult(String summary) {
                        Log.i(TAG, summary);
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "SaAidlProbe threw", t);
            }
        }

        if (isManual) {
            SamsungCloudDataClient.clearTransientFailCaches();
        }
        Context appCtx = ctx.getApplicationContext();
        SamsungAccountBridge.AccountAuthInfo auth = SamsungAccountBridge.getValidAccountAuthBlocking(appCtx, false);
        if (auth == null || TextUtils.isEmpty(auth.accessToken) || TextUtils.isEmpty(auth.userId)) {
            Log.w(TAG, "syncContentIds skipped: no valid Samsung account token");
            return false;
        }

        ensureLocalSignInDbInitialized(appCtx, auth.loginId);
        sendSyncStateMessage(1, null);

        Set<String> deduped = new HashSet<>();
        boolean allSucceeded = true;
        SamsungAccountBridge.AccountAuthInfo[] authHolder =
                new SamsungAccountBridge.AccountAuthInfo[]{auth};
        boolean[] saTokenRefreshed = new boolean[]{false};
        boolean[] authFailedThisRun = new boolean[]{false};
        try {
            for (String cid : cids) {
                SyncSpec spec = SPECS.get(cid);
                if (spec == null) continue;
                if (!isSupportedInCurrentMode(spec.contentId)) continue;
                if (!deduped.add(spec.contentId)) continue;
                if (authFailedThisRun[0]) {
                    Log.w(TAG, "Aborting remaining categories in this sync run due to Samsung Cloud auth failure");
                    return false;
                }
                // A manual sync can recheck changed permissions without retrying on every background event.
                if (!isManual && SamsungCloudDataClient.isV2PermissionDenied(spec.tableName)) {
                    Log.i(TAG, "Skipping " + spec.contentId + " after HTTP 403");
                    allSucceeded = false;
                    continue;
                }
                Object lock = LOCKS.get(spec.contentId);
                synchronized (lock != null ? lock : SamsungCloudRecordSyncEngine.class) {
                    notifyCategorySyncStarted(spec.contentId);
                    SyncOutcome outcome = syncSingleSpec(
                            appCtx, spec, authHolder, saTokenRefreshed, authFailedThisRun, isManual);
                    if (outcome == SyncOutcome.SUCCESS) {
                        SamsungCloudDataClient.clearV2PermissionDenied(spec.tableName);
                        SamsungCloudDataClient.clearV3Unsupported(spec.tableName);
                    } else {
                        allSucceeded = false;
                    }
                    notifyCategorySyncCompleted(appCtx, spec.contentId);
                }
            }
        } finally {
            sendSyncStateMessage(2, null);
        }
        return allSucceeded;
    }

    private static long getStoredLastSyncTime(Context ctx, String userId, String contentId) {
        if (ctx == null || TextUtils.isEmpty(userId) || TextUtils.isEmpty(contentId)) return 0L;
        return ctx.getSharedPreferences(PREF_IDENTITY, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_SYNC_TS_PREFIX + userId + "_" + contentId, 0L);
    }

    private static void saveStoredLastSyncTime(Context ctx, String userId, String contentId, long ts) {
        if (ctx == null || TextUtils.isEmpty(userId) || TextUtils.isEmpty(contentId) || ts <= MIN_VALID_SYNC_TIME) {
            return;
        }
        ctx.getSharedPreferences(PREF_IDENTITY, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_SYNC_TS_PREFIX + userId + "_" + contentId, ts)
                .apply();
    }

    private static boolean needsOneTimeCatchUp(Context ctx, String contentId, long lastSyncTime) {
        if (ctx == null || TextUtils.isEmpty(contentId)) {
            return false;
        }
        if (lastSyncTime <= MIN_VALID_SYNC_TIME && !CID_QUICK_ACCESS.equals(contentId)) {
            return false;
        }
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_IDENTITY, Context.MODE_PRIVATE);
        return !prefs.getBoolean(KEY_CATCHUP_PREFIX + contentId, false);
    }

    private static void markCatchUpDone(Context ctx, String contentId) {
        if (ctx == null || TextUtils.isEmpty(contentId)) return;
        ctx.getSharedPreferences(PREF_IDENTITY, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_CATCHUP_PREFIX + contentId, true)
                .apply();
    }

    private static void invokeFinishDownSync(
            Object client, Context ctx, boolean success, long lastSyncTime, String pageToken) throws Exception {
        Bundle b = new Bundle();
        b.putBoolean("is_success", success);
        if (success) {
            b.putLong("last_sync_time", lastSyncTime);
            b.putString("last_sync_page_token", pageToken != null ? pageToken : "");
        }
        sFinish.invoke(client, ctx, "downSync", b);
    }

    private static int countOtherDeviceOpenTabs(Context ctx) {
        Cursor c = null;
        try {
            ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
            Class<?> constantsCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.constants.sites.SBrowserProviderConstants", false, cl);
            Uri openTabUri = (Uri) constantsCls.getField("OPEN_TAB_URI").get(null);
            Class<?> syncUtilCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.sync.SyncUtil", false, cl);
            String ownDeviceId = (String) syncUtilCls.getDeclaredMethod("getDeviceIdForOpenTab").invoke(null);
            if (openTabUri == null || TextUtils.isEmpty(ownDeviceId)) return -1;
            c = ctx.getContentResolver().query(
                    openTabUri,
                    new String[]{"_ID"},
                    "DEVICE_ID IS NOT NULL AND DEVICE_ID != ? AND IS_DELETED = 0",
                    new String[]{ownDeviceId},
                    null);
            return c != null ? c.getCount() : 0;
        } catch (Throwable t) {
            return -1;
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static boolean isAuthFailure(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; depth < 8 && cur != null; depth++) {
            if (cur instanceof SamsungCloudDataClient.HttpStatusException) {
                SamsungCloudDataClient.HttpStatusException hse =
                        (SamsungCloudDataClient.HttpStatusException) cur;
                return SamsungCloudDataClient.isBadAccessTokenResponse(hse.status, hse.body);
            }
            if (cur instanceof java.lang.reflect.InvocationTargetException) {
                cur = ((java.lang.reflect.InvocationTargetException) cur).getTargetException();
            } else {
                cur = cur.getCause();
            }
        }
        return false;
    }

    private static boolean isPermissionDeniedFailure(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; depth < 8 && cur != null; depth++) {
            if (cur instanceof SamsungCloudDataClient.HttpStatusException) {
                SamsungCloudDataClient.HttpStatusException hse =
                        (SamsungCloudDataClient.HttpStatusException) cur;
                return SamsungCloudDataClient.isPermissionDeniedResponse(hse.status, hse.body);
            }
            if (cur instanceof java.lang.reflect.InvocationTargetException) {
                cur = ((java.lang.reflect.InvocationTargetException) cur).getTargetException();
            } else {
                cur = cur.getCause();
            }
        }
        return false;
    }

    /**
     * Fallback for legacy KVS tables ({@code kvs.sbrowsertabs} and {@code kvs.bookmark}): runs
     * Samsung Internet's built-in {@code SBrowserTabSyncAdapter} or {@code BrowserSyncAdapter}
     * directly in-process if the Data V3/V2 record endpoints report 404 or return 0 tabs.
     */
    private static boolean tryRunLegacyKvsAdapterFallback(
            Context ctx, SyncSpec spec, SamsungAccountBridge.AccountAuthInfo auth) {
        if (!CID_OPEN_TABS.equals(spec.contentId) && !CID_BOOKMARKS.equals(spec.contentId)) {
            return false;
        }
        try {
            String dvcId = SamsungCloudDataClient.ensureActivatedDeviceId(ctx, auth, false);
            if (TextUtils.isEmpty(dvcId)) {
                Log.w(TAG, "Legacy KVS adapter fallback skipped for " + spec.contentId
                        + ": device activation unavailable");
                return false;
            }
            ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
            String adapterClassName = CID_OPEN_TABS.equals(spec.contentId)
                    ? "com.sec.android.app.sbrowser.scloud.sync.adapters.SBrowserTabSyncAdapter"
                    : "com.sec.android.app.sbrowser.scloud.sync.adapters.BrowserSyncAdapter";
            Class<?> adapterCls = Class.forName(adapterClassName, false, cl);
            Object adapter = adapterCls.getConstructor(Context.class).newInstance(ctx);
            String acctName = !TextUtils.isEmpty(auth.loginId) ? auth.loginId : auth.userId;
            Bundle extras = new Bundle();
            SyncResult syncResult = new SyncResult();
            Method performSync = adapterCls.getMethod(
                    "performSync", String.class, Bundle.class, String.class, SyncResult.class);
            performSync.invoke(adapter, acctName, extras, ctx.getPackageName(), syncResult);
            boolean badTok = false;
            for (Class<?> c = adapterCls; c != null; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField("mIsBadAccessToken");
                    f.setAccessible(true);
                    badTok = Boolean.TRUE.equals(f.get(adapter));
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            boolean ok = !syncResult.hasError() && !badTok;
            Log.i(TAG, "Legacy KVS adapter fallback (" + adapterClassName + ") completed: ok=" + ok
                    + (badTok ? " (badAccessToken)" : ""));
            return ok;
        } catch (Throwable t) {
            Log.w(TAG, "Legacy KVS adapter fallback failed for " + spec.contentId, t);
            return false;
        }
    }

    private static SyncOutcome syncSingleSpec(
            Context ctx,
            SyncSpec spec,
            SamsungAccountBridge.AccountAuthInfo[] authHolder,
            boolean[] saTokenRefreshed,
            boolean[] authFailedThisRun,
            boolean isManual) {
        SamsungAccountBridge.AccountAuthInfo auth = authHolder[0];
        long startMs = System.currentTimeMillis();
        Object client = null;
        boolean prepared = false;
        String syncMode = "downSync";
        try {
            if (CID_QUICK_ACCESS.equals(spec.contentId) && needsOneTimeCatchUp(ctx, spec.contentId, Long.MAX_VALUE)) {
                repairCorruptedOtherDeviceQuickAccessRows(ctx);
            }

            Class<?> cls = Class.forName(spec.clientClassName, false, SamsungCloudRecordSyncEngine.class.getClassLoader());
            client = cls.getDeclaredConstructor().newInstance();

            Bundle prep = (Bundle) sPrepare.invoke(client, ctx, "downSync");
            prepared = true;
            long prepLastSyncTime = prep != null ? prep.getLong("last_sync_time", 0L) : 0L;
            long lastSyncTime = Math.max(prepLastSyncTime, getStoredLastSyncTime(ctx, auth.userId, spec.contentId));
            String resumePageToken = prep != null ? prep.getString("last_sync_page_token", "") : "";
            boolean needsCatchUp = needsOneTimeCatchUp(ctx, spec.contentId, lastSyncTime);
            String syncId = UUID.randomUUID().toString();
            Log.i(TAG, "Starting sync for " + spec.contentId + " (" + spec.tableName
                    + "), isManual=" + isManual + ", lastSyncTime=" + lastSyncTime);

            final Map<String, String> downloadUrlMap = new HashMap<>();
            final String[] activeBearer = new String[]{null};
            Object helperProxy = createHelperProxy(downloadUrlMap, activeBearer);

            boolean v3Active = SamsungCloudDataClient.isUsingV3(spec.tableName);
            String bearer = v3Active ? SamsungCloudDataClient.ensureScspBearerToken(ctx, auth, false) : null;
            if (v3Active && TextUtils.isEmpty(bearer) && !saTokenRefreshed[0]) {
                saTokenRefreshed[0] = true;
                SamsungAccountBridge.AccountAuthInfo refreshed =
                        SamsungAccountBridge.getValidAccountAuthBlocking(ctx, true);
                if (refreshed != null) {
                    auth = refreshed;
                    authHolder[0] = refreshed;
                    bearer = SamsungCloudDataClient.ensureScspBearerToken(ctx, auth, true);
                }
            }
            if (v3Active && TextUtils.isEmpty(bearer)) {
                Log.i(TAG, "Scsp token unavailable, using /data/v2/ fallback for this run: " + spec.contentId);
                v3Active = false;
            }
            activeBearer[0] = bearer;

            if (!v3Active) {
                String dvcId = SamsungCloudDataClient.ensureActivatedDeviceId(ctx, auth, false);
                if (TextUtils.isEmpty(dvcId) && !saTokenRefreshed[0]) {
                    saTokenRefreshed[0] = true;
                    SamsungAccountBridge.AccountAuthInfo refreshed =
                            SamsungAccountBridge.getValidAccountAuthBlocking(ctx, true);
                    if (refreshed != null) {
                        auth = refreshed;
                        authHolder[0] = refreshed;
                        SamsungCloudDataClient.ensureActivatedDeviceId(ctx, auth, true);
                    }
                }
                // Stream tables run their v2 fallback under the browser's own identity (app id
                // 4oe3617251 + the Activator-registered dvcId) exactly like stock
                // SCHttpRequestConfig; no SCSP pairing is required or used here.
            }

            long nextSyncTime = lastSyncTime;
            boolean v2NotFound = false;
            boolean fullV2 = needsCatchUp;
            try {
                if (v3Active) {
                    nextSyncTime = downloadChangesV3(ctx, client, helperProxy, spec, bearer, syncId,
                            lastSyncTime, resumePageToken, false, needsCatchUp, downloadUrlMap);
                } else {
                    long[] outTime = new long[]{lastSyncTime};
                    v2NotFound = downloadChangesV2(ctx, client, helperProxy, spec, auth,
                            lastSyncTime, fullV2, downloadUrlMap, outTime);
                    nextSyncTime = outTime[0];
                }
            } catch (SamsungCloudDataClient.HttpStatusException hse) {
                if (SamsungCloudDataClient.isBadAccessTokenResponse(hse.status, hse.body)) {
                    if (saTokenRefreshed[0]) {
                        throw hse;
                    }
                    saTokenRefreshed[0] = true;
                    SamsungAccountBridge.AccountAuthInfo refreshed =
                            SamsungAccountBridge.getValidAccountAuthBlocking(ctx, true);
                    if (refreshed != null) {
                        auth = refreshed;
                        authHolder[0] = refreshed;
                    }
                    if (v3Active) {
                        bearer = SamsungCloudDataClient.ensureScspBearerToken(ctx, auth, true);
                        activeBearer[0] = bearer;
                        if (!TextUtils.isEmpty(bearer)) {
                            nextSyncTime = downloadChangesV3(ctx, client, helperProxy, spec, bearer, syncId,
                                    lastSyncTime, resumePageToken, false, needsCatchUp, downloadUrlMap);
                        } else {
                            SamsungCloudDataClient.markV3Unsupported(spec.tableName);
                            v3Active = false;
                            long[] outTime = new long[]{lastSyncTime};
                            v2NotFound = downloadChangesV2(ctx, client, helperProxy, spec, auth,
                                    lastSyncTime, fullV2, downloadUrlMap, outTime);
                            nextSyncTime = outTime[0];
                        }
                    } else {
                        SamsungCloudDataClient.ensureActivatedDeviceId(ctx, auth, true);
                        long[] outTime = new long[]{lastSyncTime};
                        v2NotFound = downloadChangesV2(ctx, client, helperProxy, spec, auth,
                                lastSyncTime, fullV2, downloadUrlMap, outTime);
                        nextSyncTime = outTime[0];
                    }
                } else if (v3Active && (hse.status == 400 || hse.status == 404)) {
                    Log.w(TAG, "v3 endpoint rejected (" + hse.status + "), falling back to /data/v2/ for " + spec.tableName);
                    SamsungCloudDataClient.markV3Unsupported(spec.tableName);
                    v3Active = false;
                    activeBearer[0] = null;
                    long[] outTime = new long[]{lastSyncTime};
                    v2NotFound = downloadChangesV2(ctx, client, helperProxy, spec, auth,
                            lastSyncTime, fullV2, downloadUrlMap, outTime);
                    nextSyncTime = outTime[0];
                } else if (v3Active && hse.status == 403) {
                    // A v3 403 is an ACL/permission denial, not a missing endpoint: fall back to
                    // the stock /data/v2/ path under the browser identity for THIS table and
                    // remember the verdict so later runs skip the SCSP round trip.
                    Log.w(TAG, "v3 denied (403) for " + spec.tableName
                            + ", retrying via /data/v2/ browser identity");
                    SamsungCloudDataClient.markV3Unsupported(spec.tableName);
                    v3Active = false;
                    activeBearer[0] = null;
                    long[] outTime = new long[]{lastSyncTime};
                    v2NotFound = downloadChangesV2(ctx, client, helperProxy, spec, auth,
                            lastSyncTime, fullV2, downloadUrlMap, outTime);
                    nextSyncTime = outTime[0];
                } else {
                    throw hse;
                }
            }

            if (v2NotFound) {
                invokeFinishDownSync(client, ctx, false, lastSyncTime, "");
                prepared = false;
                if (tryRunLegacyKvsAdapterFallback(ctx, spec, auth)) {
                    markCatchUpDone(ctx, spec.contentId);
                    return SyncOutcome.SUCCESS;
                }
            } else {
                if (nextSyncTime <= 0L) {
                    nextSyncTime = lastSyncTime > 0L ? lastSyncTime : System.currentTimeMillis();
                }
                invokeFinishDownSync(client, ctx, true, nextSyncTime, "");
                saveStoredLastSyncTime(ctx, auth.userId, spec.contentId, nextSyncTime);
                markCatchUpDone(ctx, spec.contentId);
                prepared = false;
            }

            // Upload local changes in batches until drained (matching BaseSyncAdapterV3)
            syncMode = "sync";
            sPrepare.invoke(client, ctx, "sync");
            prepared = true;

            int totalUploadedOrDeleted = 0;
            for (int batch = 0; batch < MAX_UPLOAD_BATCHES; batch++) {
                Bundle headerBundle = new Bundle();
                headerBundle.putBoolean("need_cold_start", false);
                headerBundle.putInt("max_count", 200);
                headerBundle.putInt("max_local_change_count", 200);
                @SuppressWarnings("unchecked")
                List<Object> headers = (List<Object>) sGetHeader.invoke(client, ctx, headerBundle);
                if (headers == null || headers.isEmpty()) {
                    break;
                }
                int completedCount;
                try {
                    if (v3Active) {
                        completedCount = uploadChangesV3(ctx, client, helperProxy, spec, bearer, syncId, headers);
                    } else {
                        completedCount = uploadChangesV2(ctx, client, helperProxy, spec, auth, headers);
                    }
                } catch (SamsungCloudDataClient.HttpStatusException hse) {
                    if (SamsungCloudDataClient.isBadAccessTokenResponse(hse.status, hse.body)) {
                        if (saTokenRefreshed[0]) {
                            throw hse;
                        }
                        saTokenRefreshed[0] = true;
                        SamsungAccountBridge.AccountAuthInfo refreshed =
                                SamsungAccountBridge.getValidAccountAuthBlocking(ctx, true);
                        if (refreshed != null) {
                            auth = refreshed;
                            authHolder[0] = refreshed;
                        }
                        if (v3Active) {
                            bearer = SamsungCloudDataClient.ensureScspBearerToken(ctx, auth, true);
                            activeBearer[0] = bearer;
                            if (!TextUtils.isEmpty(bearer)) {
                                completedCount = uploadChangesV3(ctx, client, helperProxy, spec, bearer, syncId, headers);
                            } else {
                                v3Active = false;
                                activeBearer[0] = null;
                                SamsungCloudDataClient.ensureActivatedDeviceId(ctx, auth, true);
                                completedCount = uploadChangesV2(ctx, client, helperProxy, spec, auth, headers);
                            }
                        } else {
                            SamsungCloudDataClient.ensureActivatedDeviceId(ctx, auth, true);
                            completedCount = uploadChangesV2(ctx, client, helperProxy, spec, auth, headers);
                        }
                    } else {
                        throw hse;
                    }
                }
                totalUploadedOrDeleted += completedCount;
                if (completedCount <= 0 || headers.size() < 200) {
                    break;
                }
            }

            long finalSyncTime = nextSyncTime > 0L ? nextSyncTime
                    : (lastSyncTime > 0L ? lastSyncTime : System.currentTimeMillis());
            Bundle upFinish = new Bundle();
            upFinish.putBoolean("is_success", true);
            upFinish.putLong("last_sync_time", finalSyncTime);
            sFinish.invoke(client, ctx, "sync", upFinish);
            saveStoredLastSyncTime(ctx, auth.userId, spec.contentId, finalSyncTime);
            prepared = false;

            if (CID_OPEN_TABS.equals(spec.contentId) && countOtherDeviceOpenTabs(ctx) == 0) {
                SharedPreferences prefs = ctx.getSharedPreferences(PREF_IDENTITY, Context.MODE_PRIVATE);
                String probedKey = KEY_LEGACY_OPENTABS_PROBED_PREFIX + auth.userId;
                if (!prefs.getBoolean(probedKey, false)) {
                    prefs.edit().putBoolean(probedKey, true).apply();
                    tryRunLegacyKvsAdapterFallback(ctx, spec, auth);
                }
            }

            Log.i(TAG, "Completed sync for " + spec.contentId + " (" + spec.tableName
                    + "), uploaded/deleted=" + totalUploadedOrDeleted
                    + ", checkpoint=" + finalSyncTime
                    + ", elapsedMs=" + (System.currentTimeMillis() - startMs));
            return SyncOutcome.SUCCESS;
        } catch (Throwable t) {
            if (prepared && client != null) {
                try {
                    Bundle fail = new Bundle();
                    fail.putBoolean("is_success", false);
                    sFinish.invoke(client, ctx, syncMode, fail);
                } catch (Throwable ignored) {
                }
            }
            if (isPermissionDeniedFailure(t)) {
                Log.i(TAG, "Table " + spec.tableName + " (" + spec.contentId
                        + ") returned 403 Permission denied");
                SamsungCloudDataClient.markV2PermissionDenied(spec.tableName);
                return SyncOutcome.UNSUPPORTED_ACL;
            }
            Log.e(TAG, "Sync failed for " + spec.contentId + " (" + spec.tableName
                    + ") after " + (System.currentTimeMillis() - startMs) + "ms", t);
            if (isAuthFailure(t)) {
                authFailedThisRun[0] = true;
                return SyncOutcome.FAILED;
            }
            if (tryRunLegacyKvsAdapterFallback(ctx, spec, auth)) {
                return SyncOutcome.SUCCESS;
            }
            return SyncOutcome.FAILED;
        }
    }

    private static long downloadChangesV3(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            String bearer,
            String syncId,
            long lastSyncTime,
            String resumePageToken,
            boolean forceFullSync,
            boolean needsCatchUp,
            Map<String, String> downloadUrlMap) throws Exception {
        long cp = lastSyncTime;
        boolean doInitial = (lastSyncTime <= MIN_VALID_SYNC_TIME)
                || !TextUtils.isEmpty(resumePageToken)
                || forceFullSync
                || needsCatchUp;

        if (doInitial) {
            String startToken = (forceFullSync || needsCatchUp || TextUtils.isEmpty(resumePageToken))
                    ? null : resumePageToken;
            cp = runInitialDocumentsV3(ctx, client, helperProxy, spec, bearer, syncId,
                    lastSyncTime, startToken, downloadUrlMap);
        }

        if (cp >= MIN_VALID_SYNC_TIME) {
            try {
                cp = runQueryEventsV3(ctx, client, helperProxy, spec, bearer, syncId, cp, downloadUrlMap);
            } catch (SamsungCloudDataClient.HttpStatusException hse) {
                if (SamsungCloudDataClient.isV3CheckpointInvalid(hse)) {
                    Log.w(TAG, "Checkpoint expired/invalid (" + hse.status
                            + "), re-running initial sync for " + spec.tableName);
                    cp = runInitialDocumentsV3(ctx, client, helperProxy, spec, bearer, syncId,
                            lastSyncTime, null, downloadUrlMap);
                    if (cp >= MIN_VALID_SYNC_TIME) {
                        cp = runQueryEventsV3(ctx, client, helperProxy, spec, bearer, syncId, cp, downloadUrlMap);
                    }
                } else {
                    throw hse;
                }
            }
        }
        return cp;
    }

    private static long runInitialDocumentsV3(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            String bearer,
            String syncId,
            long lastSyncTime,
            String startPageToken,
            Map<String, String> downloadUrlMap) throws Exception {
        long pagingStartedAt = 0L;
        String pageToken = startPageToken;
        Set<String> seenTokens = new HashSet<>();
        int totalPages = 0;
        int totalDocs = 0;

        for (int page = 0; page < MAX_V3_PAGES; page++) {
            SamsungCloudDataClient.QueryDocumentsResult res =
                    SamsungCloudDataClient.queryDocumentsV3(ctx, bearer, syncId, spec.tableName, 200, pageToken);
            totalPages++;
            if (res.pagingStartedAt > pagingStartedAt) {
                pagingStartedAt = res.pagingStartedAt;
            }
            downloadUrlMap.putAll(res.downloadUrls);
            totalDocs += res.documents.size();
            applyRemoteBatch(ctx, client, helperProxy, spec, res.documents, null);

            String nextToken = (res.hasNext && !TextUtils.isEmpty(res.nextPageToken)) ? res.nextPageToken : null;
            if (nextToken != null && !seenTokens.add(nextToken)) {
                Log.w(TAG, "Duplicate nextPageToken received for " + spec.tableName + ", stopping pagination");
                nextToken = null;
            }
            pageToken = nextToken;
            if (pageToken == null) {
                break;
            }
        }
        Log.i(TAG, "Initial queryDocumentsV3 for " + spec.tableName + ": pages=" + totalPages
                + ", docs=" + totalDocs + ", pagingStartedAt=" + pagingStartedAt);
        return pagingStartedAt > 0L ? pagingStartedAt : lastSyncTime;
    }

    private static long runQueryEventsV3(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            String bearer,
            String syncId,
            long startCheckPoint,
            Map<String, String> downloadUrlMap) throws Exception {
        long cp = startCheckPoint;
        int totalUpdated = 0;
        int totalDeleted = 0;

        for (int page = 0; page < MAX_V3_PAGES; page++) {
            SamsungCloudDataClient.QueryEventsResult res =
                    SamsungCloudDataClient.queryEventsV3(ctx, bearer, syncId, spec.tableName, 200, cp);
            downloadUrlMap.putAll(res.downloadUrls);
            totalUpdated += res.updated.size();
            totalDeleted += res.deletedIds.size();
            applyRemoteBatch(ctx, client, helperProxy, spec, res.updated, res.deletedIds);

            long nextCp = res.checkPoint > cp ? res.checkPoint : cp;
            boolean progressed = res.checkPoint > cp;
            cp = nextCp;
            if (!res.hasNext || !progressed) {
                break;
            }
        }
        Log.i(TAG, "queryEventsV3 for " + spec.tableName + ": updated=" + totalUpdated
                + ", deleted=" + totalDeleted + ", checkPoint=" + cp);
        return cp;
    }

    private static boolean downloadChangesV2(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            SamsungAccountBridge.AccountAuthInfo auth,
            long lastSyncTime,
            boolean forceFullSync,
            Map<String, String> downloadUrlMap,
            long[] outNextTime) throws Exception {
        long changedAfter = forceFullSync ? 0L : lastSyncTime;
        long nextTime = lastSyncTime;
        String offset = null;
        Set<String> seenOffsets = new HashSet<>();
        int totalUpdated = 0;
        int totalDeleted = 0;
        int pages = 0;
        do {
            SamsungCloudDataClient.ListV2Result list = SamsungCloudDataClient.listRecordsV2(
                    ctx, auth, spec.tableName, spec.tableVersion, changedAfter, offset);
            if (list.notFound) {
                outNextTime[0] = nextTime;
                return true;
            }
            if (list.syncedTimestamp > nextTime) nextTime = list.syncedTimestamp;

            List<JSONObject> updatedDocs = new ArrayList<>();
            for (int i = 0; i < list.updatedIds.size(); i += 100) {
                List<String> chunk = list.updatedIds.subList(i, Math.min(i + 100, list.updatedIds.size()));
                if (spec.hasFiles) {
                    downloadUrlMap.putAll(SamsungCloudDataClient.getFileRefsV2(
                            ctx, auth, spec.tableName, spec.tableVersion, chunk));
                }
                updatedDocs.addAll(SamsungCloudDataClient.downloadRecordsV2(
                        ctx, auth, spec.tableName, spec.tableVersion, chunk));
            }
            totalUpdated += updatedDocs.size();
            totalDeleted += list.deletedIds.size();
            applyRemoteBatch(ctx, client, helperProxy, spec, updatedDocs, list.deletedIds);
            offset = list.nextOffset;
            if (!TextUtils.isEmpty(offset) && !seenOffsets.add(offset)) {
                offset = null;
            }
        } while (!TextUtils.isEmpty(offset) && ++pages < MAX_V2_PAGES);
        Log.i(TAG, "downloadChangesV2 for " + spec.tableName + ": updated=" + totalUpdated
                + ", deleted=" + totalDeleted + ", nextTime=" + nextTime);
        outNextTime[0] = nextTime;
        return false;
    }

    private static volatile Method sSyncNotifierGetInst;
    private static volatile Method sSyncNotifierSendMsg;
    private static volatile Method sSyncAcctGetType;
    private static volatile Method sSyncAcctGetName;

    private static String getLocalAccountType() {
        try {
            Method m = sSyncAcctGetType;
            if (m == null) {
                ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
                Class<?> cls = Class.forName("com.sec.android.app.sbrowser.common.sync.SyncAccountUtil", false, cl);
                m = cls.getDeclaredMethod("getSamsungAccountType");
                m.setAccessible(true);
                sSyncAcctGetType = m;
            }
            String type = (String) m.invoke(null);
            if (!TextUtils.isEmpty(type)) return type;
        } catch (Throwable ignored) {
        }
        return "com.osp.app.signin";
    }

    private static String getLocalAccountName() {
        try {
            Method m = sSyncAcctGetName;
            if (m == null) {
                ClassLoader cl = SamsungCloudRecordSyncEngine.class.getClassLoader();
                Class<?> cls = Class.forName("com.sec.android.app.sbrowser.common.sync.SyncAccountUtil", false, cl);
                m = cls.getDeclaredMethod("getSamsungAccountName");
                m.setAccessible(true);
                sSyncAcctGetName = m;
            }
            String name = (String) m.invoke(null);
            if (!TextUtils.isEmpty(name)) return name;
        } catch (Throwable ignored) {
        }
        return SamsungAccountBridge.getSamsungAccountId();
    }

    private static JSONObject shallowCopyJson(JSONObject src) throws org.json.JSONException {
        JSONObject copy = new JSONObject();
        Iterator<String> keys = src.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            copy.put(k, src.opt(k));
        }
        return copy;
    }

    private static JSONObject normalizeForLocalDb(
            SyncSpec spec, JSONObject src, String localAcctType, String localAcctName) {
        if (src == null) return null;
        try {
            JSONObject copy = shallowCopyJson(src);
            String acctType = !TextUtils.isEmpty(localAcctType) ? localAcctType : "com.osp.app.signin";
            if (spec != null && CID_OPEN_TABS.equals(spec.contentId)) {
                Iterator<String> keys = src.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (TextUtils.isEmpty(k) || k.startsWith("SBR@")
                            || "record_id".equals(k) || "timestamp".equals(k) || "modified_time".equals(k)) {
                        continue;
                    }
                    String prefixed = "SBR@" + k.toUpperCase(Locale.ENGLISH);
                    if (!copy.has(prefixed)) {
                        copy.put(prefixed, src.opt(k));
                    }
                }
                copy.put("SBR@ACCOUNT_TYPE", acctType);
                if (!TextUtils.isEmpty(localAcctName)) {
                    copy.put("SBR@ACCOUNT_NAME", localAcctName);
                }
            } else if (spec != null && CID_BOOKMARKS.equals(spec.contentId)) {
                Iterator<String> keys = src.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (TextUtils.isEmpty(k) || k.startsWith("BRW@")
                            || "record_id".equals(k) || "timestamp".equals(k) || "modified_time".equals(k)) {
                        continue;
                    }
                    String prefixed = "BRW@" + k.toLowerCase(Locale.ENGLISH);
                    if (!copy.has(prefixed)) {
                        copy.put(prefixed, src.opt(k));
                    }
                }
                copy.put("BRW@account_type", acctType);
                if (!TextUtils.isEmpty(localAcctName)) {
                    copy.put("BRW@account_name", localAcctName);
                }
            }
            if (!TextUtils.isEmpty(acctType)) {
                if (copy.has("accountType")) copy.put("accountType", acctType);
                if (copy.has("account_type")) copy.put("account_type", acctType);
                if (copy.has("SBR@ACCOUNT_TYPE")) copy.put("SBR@ACCOUNT_TYPE", acctType);
                if (copy.has("BRW@account_type")) copy.put("BRW@account_type", acctType);
            }
            if (!TextUtils.isEmpty(localAcctName)) {
                if (copy.has("accountName")) copy.put("accountName", localAcctName);
                if (copy.has("account_name")) copy.put("account_name", localAcctName);
                if (copy.has("SBR@ACCOUNT_NAME")) copy.put("SBR@ACCOUNT_NAME", localAcctName);
                if (copy.has("BRW@account_name")) copy.put("BRW@account_name", localAcctName);
            }
            return copy;
        } catch (Throwable t) {
            return src;
        }
    }

    private static boolean isLocalInternalAccountType(String value, String internalType) {
        if (TextUtils.isEmpty(value) || "com.osp.app.signin".equals(value)) {
            return false;
        }
        if ("com.internet.app.signin".equals(value) || value.equals(internalType)) {
            return true;
        }
        return value.endsWith(".signin") || value.endsWith(".signin.ss");
    }

    private static JSONObject normalizeForCloudUpload(JSONObject src) {
        if (src == null) return null;
        try {
            String internalType = SamsungAccountBridge.getInternalAccountType();
            boolean c1 = isLocalInternalAccountType(src.optString("accountType", ""), internalType);
            boolean c2 = isLocalInternalAccountType(src.optString("account_type", ""), internalType);
            boolean c3 = isLocalInternalAccountType(src.optString("SBR@ACCOUNT_TYPE", ""), internalType);
            boolean c4 = isLocalInternalAccountType(src.optString("BRW@account_type", ""), internalType);
            if (!c1 && !c2 && !c3 && !c4) return src;
            JSONObject copy = shallowCopyJson(src);
            if (c1) copy.put("accountType", "com.osp.app.signin");
            if (c2) copy.put("account_type", "com.osp.app.signin");
            if (c3) copy.put("SBR@ACCOUNT_TYPE", "com.osp.app.signin");
            if (c4) copy.put("BRW@account_type", "com.osp.app.signin");
            return copy;
        } catch (Throwable t) {
            return src;
        }
    }

    @SuppressWarnings("unchecked")
    private static Set<String> getClientLocalKeySet(Object client) {
        if (client == null || sLocalKeyListField == null) return null;
        try {
            return (Set<String>) sLocalKeyListField.get(client);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void invokeSetDataResilient(
            Context ctx,
            Object client,
            Object helperProxy,
            List<Object> pairs,
            String tableName) throws Exception {
        if (pairs == null || pairs.isEmpty()) return;
        try {
            sSetData.invoke(client, ctx, pairs, helperProxy);
        } catch (Throwable t) {
            if (pairs.size() <= 1) {
                Log.w(TAG, "setData failed for single record in " + tableName, t);
                return;
            }
            Log.w(TAG, "setData batch failed for " + tableName + " (size=" + pairs.size()
                    + "), falling back to per-record apply", t);
            for (Object pair : pairs) {
                try {
                    sSetData.invoke(client, ctx, Collections.singletonList(pair), helperProxy);
                } catch (Throwable singleErr) {
                    Log.w(TAG, "Skipping malformed record in " + tableName, singleErr);
                }
            }
        }
    }

    private static void applyRemoteBatch(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            List<JSONObject> updated,
            List<String> deletedIds) throws Exception {
        Set<String> localKeySet = getClientLocalKeySet(client);
        if (updated != null && !updated.isEmpty()) {
            String localAcctType = getLocalAccountType();
            String localAcctName = getLocalAccountName();
            List<Object> batchPairs = new ArrayList<>(50);
            List<String> batchRids = new ArrayList<>(50);
            for (JSONObject json : updated) {
                String rid = json.optString("record_id", "");
                long ts = json.optLong("timestamp", json.optLong("modified_time", System.currentTimeMillis()));
                if (TextUtils.isEmpty(rid)) continue;
                JSONObject normalized = normalizeForLocalDb(spec, json, localAcctType, localAcctName);
                Object hdr = sHeaderCtor.newInstance(ts, rid, "", "normal");
                Object data = newRecordData(normalized, null);
                batchPairs.add(sRecordPairCtor.newInstance(hdr, data));
                batchRids.add(rid);
                if (batchPairs.size() >= 50) {
                    invokeSetDataResilient(ctx, client, helperProxy, batchPairs, spec.tableName);
                    if (localKeySet != null) {
                        localKeySet.addAll(batchRids);
                    }
                    batchPairs.clear();
                    batchRids.clear();
                }
            }
            if (!batchPairs.isEmpty()) {
                invokeSetDataResilient(ctx, client, helperProxy, batchPairs, spec.tableName);
                if (localKeySet != null) {
                    localKeySet.addAll(batchRids);
                }
            }
        }
        if (deletedIds != null && !deletedIds.isEmpty()) {
            List<Object> deletePairs = new ArrayList<>(50);
            List<String> batchDeleteRids = new ArrayList<>(50);
            for (String rid : deletedIds) {
                if (TextUtils.isEmpty(rid)) continue;
                Object hdr = sHeaderCtor.newInstance(0L, rid, "", "delete");
                Object data = newRecordData(new JSONObject(), null);
                deletePairs.add(sRecordPairCtor.newInstance(hdr, data));
                batchDeleteRids.add(rid);
                if (deletePairs.size() >= 50) {
                    invokeSetDataResilient(ctx, client, helperProxy, deletePairs, spec.tableName);
                    if (localKeySet != null) {
                        localKeySet.removeAll(batchDeleteRids);
                    }
                    deletePairs.clear();
                    batchDeleteRids.clear();
                }
            }
            if (!deletePairs.isEmpty()) {
                invokeSetDataResilient(ctx, client, helperProxy, deletePairs, spec.tableName);
                if (localKeySet != null) {
                    localKeySet.removeAll(batchDeleteRids);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static int uploadChangesV3(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            String bearer,
            String syncId,
            List<Object> headers) throws Exception {
        Map<String, Long> deleteMap = new HashMap<>();
        List<String> uploadLocalIds = new ArrayList<>();
        int completedCount = 0;

        for (Object h : headers) {
            String status = (String) sHeaderStatusField.get(h);
            String rid = (String) sHeaderRecordIdField.get(h);
            String lid = (String) sHeaderLocalIdField.get(h);
            long ts = sHeaderTimestampField.getLong(h);
            if ("delete".equals(status)) {
                if (!TextUtils.isEmpty(rid)) deleteMap.put(rid, ts);
            } else if (!TextUtils.isEmpty(lid)) {
                uploadLocalIds.add(lid);
            }
        }

        if (!deleteMap.isEmpty()) {
            Set<String> failedDeletes = SamsungCloudDataClient.deleteDocumentsV3(
                    ctx, bearer, syncId, spec.tableName, deleteMap);
            List<String> succeededDeletes = new ArrayList<>();
            for (String rid : deleteMap.keySet()) {
                if (failedDeletes == null || !failedDeletes.contains(rid)) {
                    succeededDeletes.add(rid);
                }
            }
            markDeleteComplete(ctx, client, helperProxy, succeededDeletes);
            completedCount += succeededDeletes.size();
        }

        if (!uploadLocalIds.isEmpty()) {
            List<Object> recordPairs = (List<Object>) sGetData.invoke(client, ctx, uploadLocalIds);
            if (recordPairs != null) {
                List<JSONObject> docs = new ArrayList<>();
                List<Object> pendingHeaders = new ArrayList<>();
                for (Object pair : recordPairs) {
                    Object hdr = sRecordPairHeaderField.get(pair);
                    Object dataObj = sRecordPairDataField.get(pair);
                    JSONObject json = (JSONObject) sDataJsonField.get(dataObj);
                    if (json == null) continue;
                    String rid = (String) sHeaderRecordIdField.get(hdr);
                    long ts = sHeaderTimestampField.getLong(hdr);

                    JSONObject uploadJson = normalizeForCloudUpload(json);
                    if (!TextUtils.isEmpty(rid) && TextUtils.isEmpty(uploadJson.optString("record_id", ""))) {
                        uploadJson.put("record_id", rid);
                    }
                    if (ts > 0L && uploadJson.optLong("timestamp", 0L) <= 0L) {
                        uploadJson.put("timestamp", ts);
                    }
                    // DocumentItems.add(l) wraps each record strictly as {"data": <record>, "files": ...}
                    JSONObject docWrapper = new JSONObject();
                    docWrapper.put("data", uploadJson);
                    if (spec.hasFiles && sDataFileMapField != null) {
                        Map<String, File> fileMap = (Map<String, File>) sDataFileMapField.get(dataObj);
                        if (fileMap != null && !fileMap.isEmpty()) {
                            JSONArray filesMeta = new JSONArray();
                            for (Map.Entry<String, File> fe : fileMap.entrySet()) {
                                if (fe.getValue() != null && fe.getValue().exists()) {
                                    JSONObject meta = SamsungCloudDataClient.uploadFileV3(
                                            ctx, bearer, syncId, spec.tableName, rid, fe.getKey(), fe.getValue());
                                    if (meta != null) filesMeta.put(meta);
                                }
                            }
                            if (filesMeta.length() > 0) {
                                docWrapper.put("files", filesMeta);
                            }
                        }
                    }
                    docs.add(docWrapper);
                    pendingHeaders.add(hdr);

                    if (docs.size() >= 50) {
                        Set<String> failed = SamsungCloudDataClient.upsertDocumentsV3(
                                ctx, bearer, syncId, spec.tableName, docs);
                        completedCount += markUploadComplete(ctx, client, helperProxy, pendingHeaders, failed);
                        docs.clear();
                        pendingHeaders.clear();
                    }
                }
                if (!docs.isEmpty()) {
                    Set<String> failed = SamsungCloudDataClient.upsertDocumentsV3(
                            ctx, bearer, syncId, spec.tableName, docs);
                    completedCount += markUploadComplete(ctx, client, helperProxy, pendingHeaders, failed);
                }
            }
        }
        return completedCount;
    }

    @SuppressWarnings("unchecked")
    private static int uploadChangesV2(
            Context ctx,
            Object client,
            Object helperProxy,
            SyncSpec spec,
            SamsungAccountBridge.AccountAuthInfo auth,
            List<Object> headers) throws Exception {
        Map<String, Long> deleteMap = new HashMap<>();
        List<String> uploadLocalIds = new ArrayList<>();
        int completedCount = 0;

        for (Object h : headers) {
            String status = (String) sHeaderStatusField.get(h);
            String rid = (String) sHeaderRecordIdField.get(h);
            String lid = (String) sHeaderLocalIdField.get(h);
            long ts = sHeaderTimestampField.getLong(h);
            if ("delete".equals(status)) {
                if (!TextUtils.isEmpty(rid)) deleteMap.put(rid, ts);
            } else if (!TextUtils.isEmpty(lid)) {
                uploadLocalIds.add(lid);
            }
        }

        if (!deleteMap.isEmpty()) {
            SamsungCloudDataClient.deleteRecordsV2(ctx, auth, spec.tableName, spec.tableVersion, deleteMap);
            List<String> deletedIds = new ArrayList<>(deleteMap.keySet());
            markDeleteComplete(ctx, client, helperProxy, deletedIds);
            completedCount += deletedIds.size();
        }

        if (!uploadLocalIds.isEmpty()) {
            List<Object> recordPairs = (List<Object>) sGetData.invoke(client, ctx, uploadLocalIds);
            if (recordPairs != null) {
                List<JSONObject> recs = new ArrayList<>();
                List<Object> pendingHeaders = new ArrayList<>();
                for (Object pair : recordPairs) {
                    Object hdr = sRecordPairHeaderField.get(pair);
                    Object dataObj = sRecordPairDataField.get(pair);
                    JSONObject json = (JSONObject) sDataJsonField.get(dataObj);
                    if (json == null) continue;
                    if (spec.hasFiles && sDataFileMapField != null) {
                        Map<String, File> fileMap = (Map<String, File>) sDataFileMapField.get(dataObj);
                        if (fileMap != null && !fileMap.isEmpty()) {
                            for (Map.Entry<String, File> fe : fileMap.entrySet()) {
                                File f = fe.getValue();
                                if (f != null && f.exists() && f.length() > 0) {
                                    SamsungCloudDataClient.uploadFileV2(ctx, auth, spec.tableName, f);
                                }
                            }
                        }
                    }
                    recs.add(normalizeForCloudUpload(json));
                    pendingHeaders.add(hdr);
                    if (recs.size() >= 50) {
                        Set<String> failed = SamsungCloudDataClient.upsertRecordsV2(
                                ctx, auth, spec.tableName, spec.tableVersion, recs);
                        completedCount += markUploadComplete(ctx, client, helperProxy, pendingHeaders, failed);
                        recs.clear();
                        pendingHeaders.clear();
                    }
                }
                if (!recs.isEmpty()) {
                    Set<String> failed = SamsungCloudDataClient.upsertRecordsV2(
                            ctx, auth, spec.tableName, spec.tableVersion, recs);
                    completedCount += markUploadComplete(ctx, client, helperProxy, pendingHeaders, failed);
                }
            }
        }
        return completedCount;
    }

    private static int markUploadComplete(
            Context ctx,
            Object client,
            Object helperProxy,
            List<Object> headers,
            Set<String> failedIds) throws Exception {
        List<Object> completed = new ArrayList<>();
        for (Object h : headers) {
            String rid = (String) sHeaderRecordIdField.get(h);
            String lid = (String) sHeaderLocalIdField.get(h);
            long ts = sHeaderTimestampField.getLong(h);
            if (failedIds != null && failedIds.contains(rid)) continue;
            Object doneHdr = sHeaderCtor.newInstance(ts, rid, lid, "uploadComplete");
            Object doneData = newRecordData(new JSONObject(), null);
            completed.add(sRecordPairCtor.newInstance(doneHdr, doneData));
        }
        if (!completed.isEmpty()) {
            sSetData.invoke(client, ctx, completed, helperProxy);
        }
        return completed.size();
    }

    private static void markDeleteComplete(
            Context ctx,
            Object client,
            Object helperProxy,
            List<String> deletedRecordIds) throws Exception {
        if (deletedRecordIds == null || deletedRecordIds.isEmpty()) return;
        List<Object> deletions = new ArrayList<>();
        for (String rid : deletedRecordIds) {
            if (TextUtils.isEmpty(rid)) continue;
            Object hdr = sHeaderCtor.newInstance(0L, rid, "", "delete");
            Object data = newRecordData(new JSONObject(), null);
            deletions.add(sRecordPairCtor.newInstance(hdr, data));
        }
        for (int i = 0; i < deletions.size(); i += 50) {
            List<Object> sub = deletions.subList(i, Math.min(i + 50, deletions.size()));
            sSetData.invoke(client, ctx, sub, helperProxy);
        }
    }

    private static Object newRecordData(JSONObject json, HashMap<String, File> fileMap) throws Exception {
        if (sDataCtorMap != null) {
            return sDataCtorMap.newInstance(json, fileMap);
        }
        return sDataCtorList.newInstance(json, null);
    }

    private static Object createHelperProxy(final Map<String, String> downloadUrlMap, final String[] activeBearer) {
        return Proxy.newProxyInstance(
                sHelperInterface.getClassLoader(),
                new Class<?>[]{sHelperInterface},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if ("downloadFile".equals(method.getName()) && args != null && args.length >= 2) {
                            String recordIdOrKey = (String) args[0];
                            String hash = (String) args[1];
                            String destPath = args.length >= 3 ? (String) args[2] : null;
                            if (TextUtils.isEmpty(destPath)) return null;
                            File dest;
                            try {
                                dest = new File(destPath);
                                Context appCtx = SamsungAccountBridge.getApplicationContextSafe();
                                if (appCtx != null) {
                                    String dataCanon = new File(appCtx.getApplicationInfo().dataDir).getCanonicalPath();
                                    String destCanon = dest.getCanonicalPath();
                                    if (!destCanon.startsWith(dataCanon + File.separator)) {
                                        Log.w(TAG, "Blocked out-of-sandbox download destPath");
                                        return null;
                                    }
                                }
                            } catch (Throwable t) {
                                return null;
                            }
                            if (dest.exists() && dest.length() > 0) {
                                return dest;
                            }
                            String url = !TextUtils.isEmpty(hash) ? downloadUrlMap.get(hash) : null;
                            if (TextUtils.isEmpty(url) && !TextUtils.isEmpty(recordIdOrKey)) {
                                url = downloadUrlMap.get(recordIdOrKey);
                            }
                            if (TextUtils.isEmpty(url)) {
                                Log.w(TAG, "No download URL for key=" + recordIdOrKey);
                                return null;
                            }
                            if (SamsungCloudDataClient.downloadFile(url, dest, null)
                                    && dest.exists() && dest.length() > 0) {
                                if (!TextUtils.isEmpty(hash) && hash.length() == 64 && !verifyFileSha256(dest, hash)) {
                                    //noinspection ResultOfMethodCallIgnored
                                    dest.delete();
                                    return null;
                                }
                                return dest;
                            }
                            return null;
                        }
                        return null;
                    }
                });
    }

    private static boolean verifyFileSha256(File file, String expectedHex) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16384];
            try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
                int n;
                while ((n = fis.read(buf)) > 0) md.update(buf, 0, n);
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder(64);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString().equalsIgnoreCase(expectedHex);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
