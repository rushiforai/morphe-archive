package dev.vortexnode.sbrowserx.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Full Backup & Restore manager for SBrowserX (v2, backward-compatible with v1).
 *
 * Exports and imports:
 * 1. All SBrowserX preferences (sbrowserx_prefs, including Start Page shortcuts & layout).
 * 2. All stock Samsung Internet SharedPreferences XML files (toolbar customization,
 *    More menu items, address bar position, layout, dark mode, homepage, search engine, etc.),
 *    normalizing the default "<pkg>_preferences" file for cross-package portability.
 * 3. Bookmarks (embedded Netscape HTML via SBrowserXBookmarkBackup).
 * 4. Stock Samsung Quick Access shortcuts (pintab.db).
 * 5. Custom local Start Page wallpaper (sbrowserx_wallpaper_local.jpg, up to 6 MB).
 */
public final class SBrowserXBackupManager {

    private static final String TAG = "SBrowserXBackup";
    private static final String PREFS_NAME = "sbrowserx_prefs";
    private static final String DEFAULT_PREFS_ALIAS = "__DEFAULT_PREFS__";
    private static final int BACKUP_VERSION = 2;
    private static final long MAX_WALLPAPER_BYTES = 6L * 1024L * 1024L;

    public static final String INTERVAL_DAILY = "daily";
    public static final String INTERVAL_WEEKLY = "weekly";
    public static final String INTERVAL_MONTHLY = "monthly";

    private static final Set<String> EXCLUDED_SBROWSERX_KEYS = new HashSet<>();
    static {
        EXCLUDED_SBROWSERX_KEYS.add(SBrowserXPrefs.KEY_BACKUP_LOCAL_TS);
        EXCLUDED_SBROWSERX_KEYS.add(SBrowserXPrefs.KEY_BACKUP_DRIVE_TS);
        EXCLUDED_SBROWSERX_KEYS.add(SBrowserXPrefs.KEY_BACKUP_LOCAL_TREE);
        EXCLUDED_SBROWSERX_KEYS.add(SBrowserXPrefs.KEY_BACKUP_DRIVE_TREE);
    }

    private SBrowserXBackupManager() {}

    public static String suggestedFileName() {
        String date = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
        return "sbrowserx_backup_" + date + ".json";
    }

    private static boolean shouldSkipStockPrefsFile(String name) {
        if (name == null || name.isEmpty()) return true;
        if (PREFS_NAME.equals(name)) return true;
        String lower = name.toLowerCase(Locale.US);
        return lower.startsWith("com.google.android.gms")
                || lower.startsWith("com.google.firebase")
                || lower.startsWith("firebase")
                || lower.startsWith("androidx.")
                || lower.startsWith("workmanager")
                || lower.startsWith("smp_")
                || lower.startsWith("sa_logging")
                || lower.startsWith("samsunganalytics")
                || lower.startsWith("samsung_analytics")
                || lower.startsWith("scloud")
                || lower.startsWith("gcm_")
                || lower.startsWith("fcm_")
                || lower.startsWith("aw_")
                || lower.startsWith("leakcanary")
                || lower.equals("webviewchromiumprefs")
                || lower.contains("push_token")
                || lower.contains("account_sso");
    }

    private static void serializeSharedPrefs(
            SharedPreferences sp,
            Set<String> excludedKeys,
            JSONObject outPrefs,
            JSONObject outTypes
    ) throws Exception {
        Map<String, ?> all = sp.getAll();
        if (all == null) return;
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String key = entry.getKey();
            if (key == null) continue;
            if (excludedKeys != null && excludedKeys.contains(key)) continue;
            Object val = entry.getValue();
            if (val instanceof Boolean) {
                outPrefs.put(key, val);
                outTypes.put(key, "B");
            } else if (val instanceof Integer) {
                outPrefs.put(key, val);
                outTypes.put(key, "I");
            } else if (val instanceof Long) {
                outPrefs.put(key, val);
                outTypes.put(key, "L");
            } else if (val instanceof Float) {
                outPrefs.put(key, ((Float) val).doubleValue());
                outTypes.put(key, "F");
            } else if (val instanceof String) {
                outPrefs.put(key, val);
                outTypes.put(key, "S");
            } else if (val instanceof Set<?>) {
                JSONArray arr = new JSONArray();
                for (Object item : (Set<?>) val) {
                    if (item != null) arr.put(String.valueOf(item));
                }
                outPrefs.put(key, arr);
                outTypes.put(key, "SS");
            }
        }
    }

    private static int applySharedPrefs(
            SharedPreferences sp,
            Set<String> excludedKeys,
            JSONObject prefsObj,
            JSONObject typesObj
    ) {
        if (prefsObj == null) return 0;
        SharedPreferences.Editor ed = sp.edit();
        int count = 0;
        Iterator<String> it = prefsObj.keys();
        while (it.hasNext()) {
            String key = it.next();
            if (key == null) continue;
            if (excludedKeys != null && excludedKeys.contains(key)) continue;
            String type = typesObj != null ? typesObj.optString(key, "") : "";
            Object raw = prefsObj.opt(key);
            if (raw == null || raw == JSONObject.NULL) continue;

            try {
                if ("B".equals(type) || (type.isEmpty() && raw instanceof Boolean)) {
                    ed.putBoolean(key, prefsObj.getBoolean(key));
                    count++;
                } else if ("I".equals(type) || (type.isEmpty() && raw instanceof Integer)) {
                    ed.putInt(key, prefsObj.getInt(key));
                    count++;
                } else if ("L".equals(type) || (type.isEmpty() && raw instanceof Long)) {
                    ed.putLong(key, prefsObj.getLong(key));
                    count++;
                } else if ("F".equals(type) || (type.isEmpty() && (raw instanceof Double || raw instanceof Float))) {
                    ed.putFloat(key, (float) prefsObj.getDouble(key));
                    count++;
                } else if ("SS".equals(type) || (type.isEmpty() && raw instanceof JSONArray)) {
                    JSONArray arr = prefsObj.optJSONArray(key);
                    if (arr != null) {
                        Set<String> set = new HashSet<>();
                        for (int i = 0; i < arr.length(); i++) {
                            set.add(arr.optString(i, ""));
                        }
                        ed.putStringSet(key, set);
                        count++;
                    }
                } else {
                    ed.putString(key, prefsObj.optString(key, ""));
                    count++;
                }
            } catch (Throwable ignored) {}
        }
        ed.commit();
        return count;
    }

    private static Object getInitializedQuickAccessRepo() {
        final Object[] holder = new Object[1];
        final boolean[] initHolder = new boolean[1];
        runOnMainSync(() -> {
            try {
                Class<?> repoCls = Class.forName("com.sec.android.app.sbrowser.quickaccess.model.QuickAccessRepository");
                Object repo = repoCls.getMethod("getInstance").invoke(null);
                holder[0] = repo;
                if (repo != null) {
                    boolean initialized = (Boolean) repoCls.getMethod("isInitialized").invoke(repo);
                    initHolder[0] = initialized;
                    if (!initialized) {
                        repoCls.getMethod("requestItems").invoke(repo);
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "QuickAccessRepository unavailable: " + t.getMessage());
            }
        });
        Object repo = holder[0];
        if (repo != null && !initHolder[0]
                && android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            long deadline = System.currentTimeMillis() + 2500L;
            while (System.currentTimeMillis() < deadline) {
                final boolean[] ready = new boolean[1];
                runOnMainSync(() -> {
                    try {
                        ready[0] = (Boolean) repo.getClass().getMethod("isInitialized").invoke(repo);
                    } catch (Throwable ignored) {}
                });
                if (ready[0]) break;
                try { Thread.sleep(50L); } catch (InterruptedException ignored) { break; }
            }
        }
        return repo;
    }

    private static JSONArray exportQuickAccess(Context ctx) {
        final JSONArray arr = new JSONArray();
        try {
            final Object repo = getInitializedQuickAccessRepo();
            if (repo != null) {
                runOnMainSync(() -> {
                    try {
                        java.util.List<?> rawItems = (java.util.List<?>) repo.getClass()
                                .getMethod("getUserItems").invoke(repo);
                        if (rawItems != null && !rawItems.isEmpty()) {
                            java.util.List<Object> sorted = new java.util.ArrayList<>();
                            for (Object it : rawItems) {
                                if (it != null) sorted.add(it);
                            }
                            java.util.Collections.sort(sorted, (a, b) -> {
                                int pa = 0, pb = 0;
                                try { pa = (Integer) a.getClass().getMethod("getPosition").invoke(a); } catch (Throwable ignored) {}
                                try { pb = (Integer) b.getClass().getMethod("getPosition").invoke(b); } catch (Throwable ignored) {}
                                return Integer.compare(pa, pb);
                            });
                            Set<String> seen = new HashSet<>();
                            for (Object it : sorted) {
                                String url = null;
                                try { url = (String) it.getClass().getMethod("getUrl").invoke(it); } catch (Throwable ignored) {}
                                if (url == null) continue;
                                url = url.trim();
                                if (url.isEmpty() || !seen.add(url)) continue;

                                String title = "";
                                try {
                                    String t = (String) it.getClass().getMethod("getTitle").invoke(it);
                                    if (t != null) title = t;
                                } catch (Throwable ignored) {}

                                int pos = arr.length();
                                try { pos = (Integer) it.getClass().getMethod("getPosition").invoke(it); } catch (Throwable ignored) {}

                                int typeVal = 2;
                                try {
                                    Object typeObj = it.getClass().getMethod("getType").invoke(it);
                                    if (typeObj != null) {
                                        typeVal = (Integer) typeObj.getClass().getMethod("getValue").invoke(typeObj);
                                    }
                                } catch (Throwable ignored) {}

                                int dominant = -1;
                                try { dominant = (Integer) it.getClass().getMethod("getDominantColor").invoke(it); } catch (Throwable ignored) {}

                                String touchIconUrl = "";
                                try {
                                    String tu = (String) it.getClass().getMethod("getTouchIconUrl").invoke(it);
                                    if (tu != null) touchIconUrl = tu;
                                } catch (Throwable ignored) {}

                                JSONObject item = new JSONObject();
                                item.put("title", title);
                                item.put("url", url);
                                item.put("position", pos);
                                item.put("type", typeVal);
                                item.put("dominant", dominant);
                                item.put("touchiconUrl", touchIconUrl);
                                arr.put(item);
                            }
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "exportQuickAccess repo read failed: " + t.getMessage());
                    }
                });
                if (arr.length() > 0) return arr;
            }
        } catch (Throwable t) {
            Log.w(TAG, "exportQuickAccess repo skipped: " + t.getMessage());
        }

        // Legacy fallback for pre-Room pintab.db
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            File dbFile = ctx.getApplicationContext().getDatabasePath("pintab.db");
            if (dbFile == null || !dbFile.exists()) return arr;
            db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
            cursor = db.rawQuery(
                    "SELECT title, url, position, TYPE, dominant, touchiconUrl FROM pintab WHERE deleted = 0 ORDER BY position ASC",
                    null);
            while (cursor != null && cursor.moveToNext()) {
                String url = cursor.getString(1);
                if (url == null || url.trim().isEmpty()) continue;
                JSONObject item = new JSONObject();
                item.put("title", cursor.isNull(0) ? "" : cursor.getString(0));
                item.put("url", url.trim());
                item.put("position", cursor.isNull(2) ? arr.length() : cursor.getInt(2));
                item.put("type", cursor.isNull(3) ? 2 : cursor.getInt(3));
                item.put("dominant", cursor.isNull(4) ? -1 : cursor.getInt(4));
                item.put("touchiconUrl", cursor.isNull(5) ? "" : cursor.getString(5));
                arr.put(item);
            }
        } catch (Throwable t) {
            Log.w(TAG, "exportQuickAccess legacy skipped: " + t.getMessage());
        } finally {
            if (cursor != null) {
                try { cursor.close(); } catch (Throwable ignored) {}
            }
            if (db != null) {
                try { db.close(); } catch (Throwable ignored) {}
            }
        }
        return arr;
    }

    private static int importQuickAccess(Context ctx, JSONArray arr) {
        if (arr == null || arr.length() == 0) return 0;

        // Parse and sort by position ascending so restored tile order matches backup
        java.util.List<JSONObject> items = new java.util.ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            String url = obj.optString("url", "").trim();
            if (url.isEmpty()) continue;
            items.add(obj);
        }
        if (items.isEmpty()) return 0;
        java.util.Collections.sort(items, (a, b) -> Integer.compare(
                a.optInt("position", Integer.MAX_VALUE),
                b.optInt("position", Integer.MAX_VALUE)));

        try {
            final Object repo = getInitializedQuickAccessRepo();
            if (repo != null) {
                final Class<?> repoCls = repo.getClass();
                final Class<?> listenerCls = Class.forName(
                        "com.sec.android.app.sbrowser.common.model.quickaccess.OnFinishedListener");
                final java.lang.reflect.Method checkUrlMethod = repoCls.getMethod("checkUrlExists", String.class);
                final java.lang.reflect.Method isFullMethod = repoCls.getMethod("isItemFull");
                final java.lang.reflect.Method addItemMethod = repoCls.getMethod(
                        "addItem", String.class, String.class, listenerCls, String.class);
                java.lang.reflect.Method fetchIconMethod = null;
                try { fetchIconMethod = repoCls.getMethod("requestFetchIcon", String.class); } catch (Throwable ignored) {}

                final boolean canAwait = android.os.Looper.myLooper() != android.os.Looper.getMainLooper();
                final Set<String> seenUrls = new HashSet<>();
                int added = 0;

                for (JSONObject item : items) {
                    final String url = item.optString("url", "").trim();
                    if (url.isEmpty() || !seenUrls.add(url)) continue;
                    final String rawTitle = item.optString("title", "").trim();
                    final String title = rawTitle.isEmpty() ? url : rawTitle;
                    final String touchIconUrl = item.optString("touchiconUrl", "").trim();

                    final boolean[] skip = new boolean[1];
                    runOnMainSync(() -> {
                        try {
                            if ((Boolean) isFullMethod.invoke(repo)) {
                                skip[0] = true;
                                return;
                            }
                            if ((Boolean) checkUrlMethod.invoke(repo, url)) {
                                skip[0] = true;
                            }
                        } catch (Throwable ignored) {}
                    });
                    if (skip[0]) continue;

                    final java.util.concurrent.CountDownLatch latch = canAwait
                            ? new java.util.concurrent.CountDownLatch(1)
                            : null;
                    final boolean[] ok = new boolean[] { true };

                    Object listenerProxy = java.lang.reflect.Proxy.newProxyInstance(
                            listenerCls.getClassLoader(),
                            new Class<?>[] { listenerCls },
                            (proxy, method, args) -> {
                                String mName = method.getName();
                                if ("onSuccess".equals(mName)) {
                                    ok[0] = true;
                                    if (latch != null) latch.countDown();
                                } else if ("onAborted".equals(mName)) {
                                    ok[0] = false;
                                    if (latch != null) latch.countDown();
                                } else if ("toString".equals(mName)) {
                                    return "SBrowserXQuickAccessListener";
                                } else if ("hashCode".equals(mName)) {
                                    return System.identityHashCode(proxy);
                                } else if ("equals".equals(mName)) {
                                    return proxy == (args != null && args.length > 0 ? args[0] : null);
                                }
                                return null;
                            });

                    final boolean[] invoked = new boolean[1];
                    runOnMainSync(() -> {
                        try {
                            addItemMethod.invoke(repo, url, title, listenerProxy, touchIconUrl);
                            invoked[0] = true;
                        } catch (Throwable t) {
                            Log.w(TAG, "QuickAccess addItem failed for " + url + ": " + t.getMessage());
                        }
                    });
                    if (!invoked[0]) continue;

                    if (latch != null) {
                        try { latch.await(2500L, java.util.concurrent.TimeUnit.MILLISECONDS); }
                        catch (InterruptedException ignored) {}
                    }
                    if (ok[0]) {
                        added++;
                        if (touchIconUrl.isEmpty() && fetchIconMethod != null) {
                            final java.lang.reflect.Method fm = fetchIconMethod;
                            runOnMainSync(() -> {
                                try { fm.invoke(repo, url); } catch (Throwable ignored) {}
                            });
                        }
                    }
                }
                return added;
            }
        } catch (Throwable t) {
            Log.w(TAG, "importQuickAccess repo skipped: " + t.getMessage());
        }

        // Legacy fallback for pre-Room pintab.db
        SQLiteDatabase db = null;
        int added = 0;
        try {
            File dbFile = ctx.getApplicationContext().getDatabasePath("pintab.db");
            if (dbFile == null || !dbFile.exists()) return 0;
            db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
            Set<String> existingUrls = new HashSet<>();
            Cursor c = null;
            int maxPos = -1;
            try {
                c = db.rawQuery("SELECT url, position FROM pintab WHERE deleted = 0", null);
                while (c != null && c.moveToNext()) {
                    String u = c.getString(0);
                    if (u != null) existingUrls.add(u);
                    if (!c.isNull(1)) {
                        int p = c.getInt(1);
                        if (p > maxPos) maxPos = p;
                    }
                }
            } finally {
                if (c != null) try { c.close(); } catch (Throwable ignored) {}
            }

            for (JSONObject item : items) {
                String url = item.optString("url", "").trim();
                if (url.isEmpty() || existingUrls.contains(url)) continue;
                String title = item.optString("title", url);
                int pos = ++maxPos;
                int type = item.optInt("type", 2);
                int dominant = item.optInt("dominant", -1);
                String touchiconUrl = item.optString("touchiconUrl", "");
                try {
                    db.execSQL(
                            "INSERT OR IGNORE INTO pintab(title, url, position, TYPE, dominant, touchiconUrl, titleState, dirty, deleted) VALUES(?, ?, ?, ?, ?, ?, 0, 0, 0)",
                            new Object[]{title, url, pos, type, dominant, touchiconUrl});
                    existingUrls.add(url);
                    added++;
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            Log.w(TAG, "importQuickAccess legacy skipped: " + t.getMessage());
        } finally {
            if (db != null) {
                try { db.close(); } catch (Throwable ignored) {}
            }
        }
        return added;
    }

    private static final String BUILTIN_TRANS_EXT_ID = "dhoihcjkdmbkkhmbcklgnnkfnhjjjlnj";

    private static boolean isValidCwsExtId(String id) {
        if (id == null || id.length() != 32) return false;
        for (int i = 0; i < 32; i++) {
            char c = id.charAt(i);
            if (c < 'a' || c > 'p') return false;
        }
        return true;
    }

    private static boolean isSystemExtension(String id, String name) {
        if (id == null || id.isEmpty() || BUILTIN_TRANS_EXT_ID.equals(id)) return true;
        String lowId = id.toLowerCase(Locale.US);
        if (lowId.contains("web-agent") || lowId.contains("web_agent") || lowId.contains("webagent")) return true;
        if (name != null) {
            String lowName = name.toLowerCase(Locale.US).trim();
            if ("web-agent".equals(lowName) || "web agent".equals(lowName) || lowName.contains("web-agent")) return true;
        }
        return false;
    }

    private static void runOnMainSync(Runnable task) {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            task.run();
            return;
        }
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            try {
                task.run();
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(4, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}
    }

    private static JSONArray exportInstalledExtensions() {
        final JSONArray arr = new JSONArray();
        runOnMainSync(() -> {
            try {
                Class<?> loaderCls = Class.forName("com.sec.terrace.browser.extensions.TerraceExtensionsLoader");
                Object loader = loaderCls.getMethod("getInstance").invoke(null);
                java.util.List<?> props = (java.util.List<?>) loaderCls.getMethod("getInstalledExtensionsProperties").invoke(loader);
                if (props == null) return;

                Class<?> utilCls = null;
                Object util = null;
                try {
                    utilCls = Class.forName("com.sec.terrace.browser.extensions.TerraceExtensionUtil");
                    util = utilCls.getMethod("getInstance").invoke(null);
                } catch (Throwable ignored) {}

                Set<String> seen = new HashSet<>();
                for (Object p : props) {
                    if (p == null) continue;
                    String id = (String) p.getClass().getMethod("getExtId").invoke(p);
                    String name = null;
                    try { name = (String) p.getClass().getMethod("getExtName").invoke(p); } catch (Throwable ignored) {}
                    if (isSystemExtension(id, name) || !isValidCwsExtId(id) || !seen.add(id)) continue;

                    boolean enabled = true;
                    boolean secret = false;
                    if (utilCls != null && util != null) {
                        try {
                            Boolean en = (Boolean) utilCls.getMethod("isEnabledInNative", String.class).invoke(util, id);
                            if (en != null) enabled = en;
                        } catch (Throwable ignored) {}
                        try {
                            Boolean st = (Boolean) utilCls.getMethod("getSecretModeState", String.class).invoke(util, id);
                            if (st != null) secret = st;
                        } catch (Throwable ignored) {}
                    }
                    JSONObject item = new JSONObject();
                    item.put("id", id);
                    if (name != null && !name.isEmpty()) item.put("name", name);
                    item.put("enabled", enabled);
                    item.put("secret", secret);
                    arr.put(item);
                }
            } catch (Throwable t) {
                Log.w(TAG, "exportInstalledExtensions skipped: " + t.getMessage());
            }
        });
        return arr;
    }

    private static void applyExtensionStates(final java.util.Map<String, boolean[]> states) {
        if (states == null || states.isEmpty()) return;
        runOnMainSync(() -> {
            try {
                Class<?> loaderCls = Class.forName("com.sec.terrace.browser.extensions.TerraceExtensionsLoader");
                Object loader = loaderCls.getMethod("getInstance").invoke(null);
                Class<?> utilCls = null;
                Object util = null;
                try {
                    utilCls = Class.forName("com.sec.terrace.browser.extensions.TerraceExtensionUtil");
                    util = utilCls.getMethod("getInstance").invoke(null);
                } catch (Throwable ignored) {}

                for (Map.Entry<String, boolean[]> e : states.entrySet()) {
                    String id = e.getKey();
                    boolean[] st = e.getValue();
                    if (id == null || st == null || st.length < 2) continue;
                    try {
                        loaderCls.getMethod("changeExtensionStatus", String.class, boolean.class).invoke(loader, id, st[0]);
                    } catch (Throwable ignored) {}
                    if (utilCls != null && util != null) {
                        try {
                            utilCls.getMethod("setSecretModeState", String.class, boolean.class).invoke(util, id, st[1]);
                        } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "applyExtensionStates partial: " + t.getMessage());
            }
        });
    }

    private static int importInstalledExtensions(final Context appCtx, JSONArray arr) {
        if (arr == null || arr.length() == 0) return 0;
        final Set<String> installed = new HashSet<>();
        runOnMainSync(() -> {
            try {
                Class<?> loaderCls = Class.forName("com.sec.terrace.browser.extensions.TerraceExtensionsLoader");
                Object loader = loaderCls.getMethod("getInstance").invoke(null);
                java.util.List<?> props = (java.util.List<?>) loaderCls.getMethod("getInstalledExtensionsProperties").invoke(loader);
                if (props != null) {
                    for (Object p : props) {
                        if (p == null) continue;
                        String id = (String) p.getClass().getMethod("getExtId").invoke(p);
                        if (id != null && !id.isEmpty()) installed.add(id);
                    }
                }
            } catch (Throwable ignored) {}
        });

        final java.util.List<String> missingIds = new java.util.ArrayList<>();
        final java.util.Map<String, boolean[]> existingStates = new java.util.HashMap<>();
        final java.util.Map<String, boolean[]> pendingStates = new java.util.HashMap<>();
        int count = 0;

        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            String id = obj.optString("id", "").trim();
            if (!isValidCwsExtId(id) || isSystemExtension(id, obj.optString("name", ""))) continue;
            boolean enabled = obj.optBoolean("enabled", true);
            boolean secret = obj.optBoolean("secret", false);
            if (installed.contains(id)) {
                existingStates.put(id, new boolean[] { enabled, secret });
                count++;
            } else {
                missingIds.add(id);
                pendingStates.put(id, new boolean[] { enabled, secret });
                count++;
            }
        }

        if (!existingStates.isEmpty()) {
            applyExtensionStates(existingStates);
        }
        if (!missingIds.isEmpty()) {
            SBrowserXCrxInstaller.installFromChromeWebStore(appCtx, missingIds, (ok, msg) -> {
                if (ok && !pendingStates.isEmpty()) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                            () -> applyExtensionStates(pendingStates), 1800L);
                }
            });
        }
        return count;
    }

    public static String exportToJson(Context ctx) throws Exception {
        Context appCtx = ctx.getApplicationContext();
        JSONObject root = new JSONObject();
        root.put("format", "sbrowserx_backup");
        root.put("version", BACKUP_VERSION);
        root.put("timestamp", System.currentTimeMillis());
        root.put("package", appCtx.getPackageName());

        // 1. SBrowserX preferences (kept at top-level for v1 compatibility)
        SharedPreferences sbPrefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONObject prefsObj = new JSONObject();
        JSONObject typesObj = new JSONObject();
        serializeSharedPrefs(sbPrefs, EXCLUDED_SBROWSERX_KEYS, prefsObj, typesObj);
        root.put("prefs", prefsObj);
        root.put("types", typesObj);

        // 2. All stock Samsung Internet SharedPreferences XML files
        JSONObject stockPrefsRoot = new JSONObject();
        String defaultPrefsName = appCtx.getPackageName() + "_preferences";
        try {
            File prefsDir = new File(appCtx.getApplicationInfo().dataDir, "shared_prefs");
            File[] xmlFiles = prefsDir.exists() && prefsDir.isDirectory() ? prefsDir.listFiles() : null;
            if (xmlFiles != null) {
                for (File f : xmlFiles) {
                    if (f == null || !f.isFile()) continue;
                    String fn = f.getName();
                    if (!fn.endsWith(".xml")) continue;
                    String prefName = fn.substring(0, fn.length() - 4);
                    if (shouldSkipStockPrefsFile(prefName)) continue;

                    SharedPreferences stockSp = appCtx.getSharedPreferences(prefName, Context.MODE_PRIVATE);
                    JSONObject pObj = new JSONObject();
                    JSONObject tObj = new JSONObject();
                    serializeSharedPrefs(stockSp, null, pObj, tObj);
                    if (pObj.length() > 0) {
                        JSONObject fileEntry = new JSONObject();
                        fileEntry.put("prefs", pObj);
                        fileEntry.put("types", tObj);
                        String exportKey = defaultPrefsName.equals(prefName) ? DEFAULT_PREFS_ALIAS : prefName;
                        stockPrefsRoot.put(exportKey, fileEntry);
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "stock SharedPreferences export partial: " + t.getMessage());
        }
        root.put("stock_prefs", stockPrefsRoot);

        // 3. Embedded bookmarks (Netscape HTML)
        try {
            SBrowserXBookmarkBackup.ExportResult bm = SBrowserXBookmarkBackup.exportBookmarksToHtml(appCtx);
            if (bm != null && bm.html != null && !bm.html.isEmpty() && bm.bookmarkCount > 0) {
                root.put("bookmarks_html", bm.html);
                root.put("bookmarks_count", bm.bookmarkCount);
            }
        } catch (Throwable t) {
            Log.w(TAG, "bookmarks export skipped: " + t.getMessage());
        }

        // 4. Stock Samsung Quick Access shortcuts (pintab.db)
        try {
            JSONArray qa = exportQuickAccess(appCtx);
            if (qa.length() > 0) {
                root.put("quick_access", qa);
            }
        } catch (Throwable t) {
            Log.w(TAG, "quick access export skipped: " + t.getMessage());
        }

        // 5. Local Start Page wallpaper (if present and <= 6 MB)
        try {
            File wpFile = new File(appCtx.getFilesDir(), "sbrowserx_wallpaper_local.jpg");
            if (wpFile.exists() && wpFile.isFile() && wpFile.length() > 0 && wpFile.length() <= MAX_WALLPAPER_BYTES) {
                byte[] bytes = readAllBytes(wpFile);
                root.put("startpage_wallpaper_b64", Base64.encodeToString(bytes, Base64.NO_WRAP));
            }
        } catch (Throwable t) {
            Log.w(TAG, "wallpaper export skipped: " + t.getMessage());
        }

        // 6. Installed Chrome Web Store extensions (IDs + enabled/Secret mode states)
        try {
            JSONArray exts = exportInstalledExtensions();
            if (exts.length() > 0) {
                root.put("chrome_extensions", exts);
            }
        } catch (Throwable t) {
            Log.w(TAG, "extensions export skipped: " + t.getMessage());
        }

        return root.toString(2);
    }

    public static int importFromJson(Context ctx, String jsonStr) throws Exception {
        Context appCtx = ctx.getApplicationContext();
        JSONObject root = new JSONObject(jsonStr);
        if (!"sbrowserx_backup".equals(root.optString("format", ""))) {
            throw new IllegalArgumentException("Invalid backup format");
        }

        int totalCount = 0;

        // 1. Restore SBrowserX preferences
        JSONObject prefsObj = root.optJSONObject("prefs");
        JSONObject typesObj = root.optJSONObject("types");
        if (prefsObj != null) {
            SharedPreferences sbPrefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            totalCount += applySharedPrefs(sbPrefs, EXCLUDED_SBROWSERX_KEYS, prefsObj, typesObj);
        }

        // 2. Restore all stock Samsung Internet SharedPreferences XML files (v2+)
        JSONObject stockPrefsRoot = root.optJSONObject("stock_prefs");
        if (stockPrefsRoot != null) {
            String defaultPrefsName = appCtx.getPackageName() + "_preferences";
            String backupPkg = root.optString("package", "");
            String backupDefaultName = !backupPkg.isEmpty() ? (backupPkg + "_preferences") : "";

            Iterator<String> fileIt = stockPrefsRoot.keys();
            while (fileIt.hasNext()) {
                String exportKey = fileIt.next();
                if (exportKey == null || exportKey.isEmpty()) continue;
                JSONObject fileEntry = stockPrefsRoot.optJSONObject(exportKey);
                if (fileEntry == null) continue;

                String targetPrefName;
                if (DEFAULT_PREFS_ALIAS.equals(exportKey) || (!backupDefaultName.isEmpty() && backupDefaultName.equals(exportKey))) {
                    targetPrefName = defaultPrefsName;
                } else {
                    targetPrefName = exportKey;
                }
                if (shouldSkipStockPrefsFile(targetPrefName)) continue;

                SharedPreferences stockSp = appCtx.getSharedPreferences(targetPrefName, Context.MODE_PRIVATE);
                totalCount += applySharedPrefs(
                        stockSp,
                        null,
                        fileEntry.optJSONObject("prefs"),
                        fileEntry.optJSONObject("types"));
            }
        }

        // 3. Restore embedded bookmarks (if present)
        String bookmarksHtml = root.optString("bookmarks_html", "");
        if (!bookmarksHtml.isEmpty()) {
            try {
                SBrowserXBookmarkBackup.ImportResult bmRes =
                        SBrowserXBookmarkBackup.importBookmarksFromText(appCtx, bookmarksHtml);
                if (bmRes != null) {
                    totalCount += bmRes.addedBookmarks;
                }
            } catch (Throwable t) {
                Log.w(TAG, "bookmarks import partial/skipped: " + t.getMessage());
            }
        }

        // 4. Restore stock Samsung Quick Access shortcuts (if present)
        JSONArray qa = root.optJSONArray("quick_access");
        if (qa != null && qa.length() > 0) {
            totalCount += importQuickAccess(appCtx, qa);
        }

        // 5. Restore local Start Page wallpaper (if present)
        String wpB64 = root.optString("startpage_wallpaper_b64", "");
        if (!wpB64.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(wpB64, Base64.DEFAULT);
                if (bytes != null && bytes.length > 0 && bytes.length <= MAX_WALLPAPER_BYTES) {
                    File wpFile = new File(appCtx.getFilesDir(), "sbrowserx_wallpaper_local.jpg");
                    try (FileOutputStream fos = new FileOutputStream(wpFile)) {
                        fos.write(bytes);
                        fos.flush();
                    }
                    SBrowserXPrefs.bumpStartPageWallpaperVersion(appCtx);
                    totalCount++;
                }
            } catch (Throwable t) {
                Log.w(TAG, "wallpaper import skipped: " + t.getMessage());
            }
        }

        // 6. Restore installed Chrome Web Store extensions & states (v2.1+)
        JSONArray extsArr = root.optJSONArray("chrome_extensions");
        if (extsArr != null && extsArr.length() > 0) {
            try {
                totalCount += importInstalledExtensions(appCtx, extsArr);
            } catch (Throwable t) {
                Log.w(TAG, "extensions import skipped: " + t.getMessage());
            }
        }

        return totalCount;
    }

    private static byte[] readAllBytes(File file) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) > 0) bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    public static void writeBackupToUri(Context ctx, Uri uri) throws Exception {
        String json = exportToJson(ctx);
        try (OutputStream os = ctx.getContentResolver().openOutputStream(uri, "wt")) {
            if (os == null) throw new IllegalStateException("Cannot open output stream");
            os.write(json.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }
    }

    public static int readBackupFromUri(Context ctx, Uri uri) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            if (is == null) throw new IllegalStateException("Cannot open input stream");
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                sb.append(new String(buf, 0, n, StandardCharsets.UTF_8));
            }
        }
        return importFromJson(ctx, sb.toString());
    }

    public static boolean writeBackupToTreeUri(Context ctx, Uri treeUri, String fileName) {
        try {
            String docId = DocumentsContract.getTreeDocumentId(treeUri);
            Uri parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId);
            Uri created = DocumentsContract.createDocument(
                    ctx.getContentResolver(), parentDocUri, "application/json", fileName);
            if (created == null) return false;
            writeBackupToUri(ctx, created);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "writeBackupToTreeUri failed: " + t.getMessage());
            return false;
        }
    }

    public static long intervalMillis(String code) {
        if (INTERVAL_DAILY.equals(code)) return 24L * 60L * 60L * 1000L;
        if (INTERVAL_MONTHLY.equals(code)) return 30L * 24L * 60L * 60L * 1000L;
        return 7L * 24L * 60L * 60L * 1000L; // weekly default
    }

    public static void runAutoBackupIfDue(Context ctx) {
        if (ctx == null) return;
        final Context appCtx = ctx.getApplicationContext();
        final long now = System.currentTimeMillis();

        final boolean localOn = SBrowserXPrefs.isLocalAutoBackupEnabled(appCtx);
        final String localUriStr = SBrowserXPrefs.getLocalBackupTreeUri(appCtx);
        final long localInterval = intervalMillis(SBrowserXPrefs.getLocalAutoBackupInterval(appCtx));
        final boolean localDue = localOn && !localUriStr.isEmpty()
                && (now - SBrowserXPrefs.getLocalBackupLastTs(appCtx) >= localInterval);

        final boolean driveOn = SBrowserXPrefs.isDriveAutoBackupEnabled(appCtx);
        final String driveUriStr = SBrowserXPrefs.getDriveBackupTreeUri(appCtx);
        final long driveInterval = intervalMillis(SBrowserXPrefs.getDriveAutoBackupInterval(appCtx));
        final boolean driveDue = driveOn && !driveUriStr.isEmpty()
                && (now - SBrowserXPrefs.getDriveBackupLastTs(appCtx) >= driveInterval);

        if (!localDue && !driveDue) return;

        new Thread(() -> {
            String fileName = suggestedFileName();
            if (localDue) {
                try {
                    if (writeBackupToTreeUri(appCtx, Uri.parse(localUriStr), fileName)) {
                        SBrowserXPrefs.setLocalBackupLastTs(appCtx, System.currentTimeMillis());
                        Log.i(TAG, "Local auto-backup succeeded: " + fileName);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Local auto-backup error: " + t.getMessage());
                }
            }
            if (driveDue) {
                try {
                    if (writeBackupToTreeUri(appCtx, Uri.parse(driveUriStr), fileName)) {
                        SBrowserXPrefs.setDriveBackupLastTs(appCtx, System.currentTimeMillis());
                        Log.i(TAG, "Drive auto-backup succeeded: " + fileName);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Drive auto-backup error: " + t.getMessage());
                }
            }
        }, "SBrowserX-AutoBackup").start();
    }

    public static String formatTimestamp(long ts) {
        return formatTimestamp(ts, SBrowserXStrings.get(SBrowserXStrings.BACKUP_NEVER));
    }

    public static String formatTimestamp(long ts, String neverLabel) {
        if (ts <= 0L) return neverLabel != null ? neverLabel : SBrowserXStrings.get(SBrowserXStrings.BACKUP_NEVER);
        return new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date(ts));
    }
}
