/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.privacy;

import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Compares Zalo's local friend flags ({@code contact_profile_5.isZaloFriend}) with the last
 * snapshot of the same account. Read-only; nothing leaves the device.
 */
public final class UnfriendDetector {
    private static final String TAG = "UnfriendDetector";
    private static final String STORE = "zaxor_unfriend";
    private static final String CHANNEL = "zaxor_unfriend";
    private static final long INTERVAL_MS = 10 * 60 * 1000L;
    private static final int MAX_HISTORY = 100;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static volatile long lastCheckMs;

    private UnfriendDetector() {}

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.UNFRIEND_ALERT, false);
    }

    public static void register(Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) {
                long now = SystemClock.elapsedRealtime();
                if (lastCheckMs != 0 && now - lastCheckMs < INTERVAL_MS) return;
                if (!isEnabled(activity)) return;
                lastCheckMs = now;
                Context app = activity.getApplicationContext();
                // A failed read (account not loaded yet, say) retries on the next resume.
                WORKER.execute(() -> { if (check(app) != null) lastCheckMs = 0; });
            }
            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    /** Friends removed since {@code previous}, or null when the new list cannot be trusted. */
    static Map<String, String> diff(Map<String, String> previous, Map<String, String> current) {
        if (current == null || current.isEmpty()) return null;
        Map<String, String> removed = new LinkedHashMap<>();
        if (previous == null || previous.isEmpty()) return removed;
        for (Map.Entry<String, String> entry : previous.entrySet()) {
            if (!current.containsKey(entry.getKey())) removed.put(entry.getKey(), entry.getValue());
        }
        // Half-synced table or another account's data: keep the old snapshot and stay quiet.
        if (previous.size() > 1 && removed.size() == previous.size()) return null;
        if (removed.size() > Math.max(5, previous.size() / 10)) return null;
        return removed;
    }

    /** Applies one reading for one account. Returns the newly removed names. */
    static List<String> apply(Context context, String account, Map<String, String> current) {
        List<String> names = new ArrayList<>();
        if (account == null || account.isEmpty()) return names;
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        try {
            String saved = store.getString("snap_" + account, null);
            Map<String, String> previous = new HashMap<>();
            if (saved != null) {
                JSONObject json = new JSONObject(saved);
                for (Iterator<String> it = json.keys(); it.hasNext(); ) {
                    String uid = it.next();
                    previous.put(uid, json.optString(uid));
                }
            }
            Map<String, String> removed = diff(previous, current);
            if (removed == null) return names;
            SharedPreferences.Editor edit = store.edit()
                .putString("snap_" + account, new JSONObject(current).toString());
            if (!removed.isEmpty()) {
                JSONArray old = new JSONArray(store.getString("log_" + account, "[]"));
                JSONArray log = new JSONArray();
                for (Map.Entry<String, String> entry : removed.entrySet()) {
                    String name = entry.getValue().isEmpty() ? entry.getKey() : entry.getValue();
                    names.add(name);
                    log.put(new JSONObject().put("n", name).put("t", System.currentTimeMillis()));
                }
                for (int i = 0; i < old.length() && log.length() < MAX_HISTORY; i++) log.put(old.get(i));
                edit.putString("log_" + account, log.toString());
            }
            edit.apply();
        } catch (JSONException failure) {
            ZaxorLog.swallowedOnce(Patch.BUG_LOG, TAG, "snapshot unreadable", failure);
        }
        return names;
    }

    /** This account's friend table. A single unmatched table is used, several are ambiguous. */
    static String friendTable(List<String> tables, String account) {
        for (String table : tables) {
            if (table.equals("contact_profile_friend_" + account)) return table;
        }
        return tables.size() == 1 ? tables.get(0) : null;
    }

    /** Text for the Hub dialog. */
    public static String history(Context context, boolean vi) {
        String account = ZaloEnv.currentAccount(Patch.BUG_LOG);
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        StringBuilder text = new StringBuilder();
        try {
            int tracked = new JSONObject(store.getString("snap_" + account, "{}")).length();
            text.append(vi ? "Đang theo dõi " + tracked + " bạn bè" : "Tracking " + tracked + " friends");
            JSONArray log = new JSONArray(store.getString("log_" + account, "[]"));
            if (log.length() == 0) text.append(vi ? "\n\nChưa ghi nhận ai." : "\n\nNothing recorded yet.");
            DateFormat time = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
            for (int i = 0; i < log.length(); i++) {
                JSONObject item = log.getJSONObject(i);
                text.append("\n\n").append(item.optString("n")).append("\n").append(time.format(new Date(item.optLong("t"))));
            }
        } catch (JSONException failure) {
            ZaxorLog.swallowedOnce(Patch.BUG_LOG, TAG, "history unreadable", failure);
        }
        return text.toString();
    }

    /** Reads the friend list now; call off the main thread. Returns why it failed, or null. */
    public static String check(Context context) {
        try {
            String account = ZaloEnv.currentAccount(Patch.BUG_LOG);
            if (account == null || account.isEmpty()) return "no account";
            Map<String, String> current = readFriends(account);
            // The account may have been switched while reading.
            if (!account.equals(ZaloEnv.currentAccount(Patch.BUG_LOG))) return "account changed";
            List<String> removed = apply(context, account, current);
            if (!removed.isEmpty()) notifyRemoved(context, removed);
            return null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.BUG_LOG, TAG, "friend check failed", failure);
            Throwable cause = failure.getCause() != null ? failure.getCause() : failure;
            return cause.getClass().getSimpleName() + ": " + cause.getMessage();
        }
    }

    /**
     * Reads through Zalo's own helper ({@code wa7.I4()} in 26.12.02.r1): a second connection to the
     * same file fails with SQLITE_IOERR. Never close this database, Zalo owns it.
     */
    private static Map<String, String> readFriends(String account) throws ReflectiveOperationException {
            Class<?> helperClass = ZaloReflectCache.findClass("wa7");
            Method getter = helperClass == null ? null : ZaloReflectCache.findPublicMethod(helperClass, "I4");
            Object helper = getter == null ? null : getter.invoke(null);
            if (!(helper instanceof SQLiteOpenHelper)) {
                throw new ReflectiveOperationException("wa7.I4 " + (helperClass == null ? "class" : getter == null ? "method" : "value") + " missing");
            }
            SQLiteDatabase database = ((SQLiteOpenHelper) helper).getReadableDatabase();
            List<String> tables = new ArrayList<>();
            try (Cursor names = database.rawQuery(
                    "select name from sqlite_master where type='table' and name like 'contact_profile_friend_%'", null)) {
                while (names.moveToNext()) tables.add(names.getString(0));
            }
            String table = friendTable(tables, account);
            if (table == null) throw new ReflectiveOperationException(tables.size() + " friend tables, none for this account");
            Map<String, String> friends = new HashMap<>();
            try (Cursor rows = database.rawQuery(
                    "select uid, dpn from \"" + table + "\" where ifnull(isZaloFriend, 1) != 0", null)) {
                while (rows.moveToNext()) {
                    String uid = rows.getString(0);
                    if (uid != null && !uid.equals(account)) friends.put(uid, rows.getString(1) == null ? "" : rows.getString(1));
                }
            }
            return friends;
    }

    private static void notifyRemoved(Context context, List<String> names) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.BUG_LOG, context);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL,
            vi ? "Thông báo xóa kết bạn" : "Unfriend alerts", NotificationManager.IMPORTANCE_DEFAULT));
        String body = String.join(", ", names);
        manager.notify(CHANNEL.hashCode(), new Notification.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(vi ? "Không còn là bạn bè" : "No longer friends")
            .setContentText(body)
            .setStyle(new Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .build());
    }
}
