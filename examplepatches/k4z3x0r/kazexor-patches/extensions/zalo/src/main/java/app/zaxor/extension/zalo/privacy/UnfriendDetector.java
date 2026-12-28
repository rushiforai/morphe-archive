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
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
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
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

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
    private static final String REQUEST_CHANNEL = "zaxor_friend_request";
    private static final long INTERVAL_MS = 60 * 1000L;
    /** A suspicious drop counts once it still reads the same this much later. */
    private static final long CONFIRM_MS = 60 * 1000L;
    private static final int MAX_HISTORY = 100;
    private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor();
    private static volatile long lastCheckMs;

    private UnfriendDetector() {}

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.UNFRIEND_ALERT, false);
    }

    public static boolean isRequestAlertEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.FRIEND_REQUEST_ALERT, false);
    }

    /**
     * Patch hook: a friend request was just pushed and Zalo is about to read the server's
     * {@code notify} flag. 1 makes Zalo post its own notification.
     */
    public static int friendRequestNotify(int serverFlag) {
        ZaxorLog.i(Patch.BUG_LOG, TAG, "friend request push, notify=" + serverFlag);
        return isRequestAlertEnabled(ZaloEnv.appContext(Patch.BUG_LOG)) ? 1 : serverFlag;
    }
    public static void register(Application application) {
        // Zalo stays on one activity for a long time, so lifecycle callbacks alone miss removals.
        // shortcut: only while Zalo's process is alive; a killed process needs a hook on Zalo's sync events.
        WORKER.scheduleWithFixedDelay(() -> {
            if (isEnabled(application)) check(application);
            if (isRequestAlertEnabled(application)) checkRequests(application);
        }, INTERVAL_MS, INTERVAL_MS, TimeUnit.MILLISECONDS);
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) { maybeCheck(activity); }
            private void maybeCheck(Activity activity) {
                long now = SystemClock.elapsedRealtime();
                if (lastCheckMs != 0 && now - lastCheckMs < INTERVAL_MS) return;
                boolean friends = isEnabled(activity);
                boolean requests = isRequestAlertEnabled(activity);
                if (!friends && !requests) return;
                lastCheckMs = now;
                Context app = activity.getApplicationContext();
                // A failed read (account not loaded yet, say) retries on the next resume.
                WORKER.execute(() -> {
                    String friendError = friends ? check(app) : null;
                    String requestError = requests ? checkRequests(app) : null;
                    if (friendError != null || requestError != null) lastCheckMs = 0;
                });
            }
            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { maybeCheck(activity); }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    /** Friends removed since {@code previous}, or null when the new list needs confirming first. */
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
        return apply(context, account, current, System.currentTimeMillis());
    }

    static List<String> apply(Context context, String account, Map<String, String> current, long now) {
        List<String> names = new ArrayList<>();
        if (account == null || account.isEmpty() || current == null) return names;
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
            if (removed == null) {
                if (previous.isEmpty()) return names;
                // Half-synced, or really removed? Only the same reading a while later tells.
                String reading = new TreeSet<>(current.keySet()).toString();
                if (!reading.equals(store.getString("pend_" + account, null))) {
                    store.edit().putString("pend_" + account, reading).putLong("pendAt_" + account, now).apply();
                    return names;
                }
                if (now - store.getLong("pendAt_" + account, now) < CONFIRM_MS) return names;
                removed = new LinkedHashMap<>(previous);
                removed.keySet().removeAll(current.keySet());
            }
            SharedPreferences.Editor edit = store.edit()
                .remove("pend_" + account).remove("pendAt_" + account)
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
            if (store.contains("pend_" + account)) {
                text.append(vi ? "\n\nDanh sách thay đổi nhiều, mở lại mục này sau 1 phút để xác nhận."
                    : "\n\nBig change in the list; open this again in 1 minute to confirm it.");
            }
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
    public static synchronized String check(Context context) {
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

    /** Zalo's database helper singleton per release: 26.12.02 and r1, then 26.12.01. */
    private static final String[][] HELPERS = {{"wa7", "I4"}, {"n27", "H4"}};

    static Method helperGetter(Function<String, Class<?>> classes) {
        for (String[] candidate : HELPERS) {
            Class<?> type = classes.apply(candidate[0]);
            Method getter = type == null ? null : ZaloReflectCache.findPublicMethod(type, candidate[1]);
            // The other release reuses these names for unrelated classes; check before calling anything.
            if (getter != null && SQLiteOpenHelper.class.isAssignableFrom(getter.getReturnType())) return getter;
        }
        return null;
    }

    /** Notifies about friend requests Zalo has stored since the last reading; call off the main thread. */
    public static synchronized String checkRequests(Context context) {
        try {
            String account = ZaloEnv.currentAccount(Patch.BUG_LOG);
            if (account == null || account.isEmpty()) return "no account";
            Map<String, String> requests = new LinkedHashMap<>();
            try (Cursor rows = database().rawQuery("select uid, profile from friend_request_list_table", null)) {
                while (rows.moveToNext()) {
                    String uid = rows.getString(0);
                    if (uid != null) requests.put(uid, requestName(rows.getString(1), uid));
                }
            }
            if (!account.equals(ZaloEnv.currentAccount(Patch.BUG_LOG))) return "account changed";
            List<String> added = newRequests(context, account, requests);
            if (!added.isEmpty()) notifyRequests(context, added);
            return null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.BUG_LOG, TAG, "friend request check failed", failure);
            return failure.getClass().getSimpleName();
        }
    }

    private static String requestName(String profile, String uid) {
        try {
            String name = new JSONObject(profile == null ? "{}" : profile).optString("dpn");
            return name.isEmpty() ? uid : name;
        } catch (JSONException malformed) {
            return uid;
        }
    }

    /** Names not seen before for this account. The first reading only records what is already there. */
    static List<String> newRequests(Context context, String account, Map<String, String> current) {
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        Set<String> saved = store.getStringSet("req_" + account, null);
        Set<String> seen = saved == null ? new HashSet<>() : new HashSet<>(saved);
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, String> entry : current.entrySet()) {
            if (seen.add(entry.getKey()) && saved != null) names.add(entry.getValue());
        }
        // Keep past ids across Zalo's reloads of the table, but not without bound.
        if (seen.size() > 1000) seen = new HashSet<>(current.keySet());
        store.edit().putStringSet("req_" + account, seen).apply();
        return names;
    }

    private static void notifyRequests(Context context, List<String> names) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.BUG_LOG, context);
        manager.createNotificationChannel(new NotificationChannel(REQUEST_CHANNEL,
            vi ? "Lời mời kết bạn" : "Friend requests", NotificationManager.IMPORTANCE_HIGH));
        String body = String.join(", ", names);
        Notification.Builder builder = new Notification.Builder(context, REQUEST_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(vi ? "Lời mời kết bạn mới" : "New friend request")
            .setContentText(body)
            .setStyle(new Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true);
        Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (open != null) {
            builder.setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE));
        }
        manager.notify(REQUEST_CHANNEL.hashCode(), builder.build());
    }

    private static SQLiteDatabase database() throws ReflectiveOperationException {
        Method getter = helperGetter(ZaloReflectCache::findClass);
        Object helper = getter == null ? null : getter.invoke(null);
        if (!(helper instanceof SQLiteOpenHelper)) {
            throw new ReflectiveOperationException("database helper missing for this Zalo version");
        }
        return ((SQLiteOpenHelper) helper).getReadableDatabase();
    }

    /**
     * Reads through Zalo's own helper: a second connection to the same file fails with
     * SQLITE_IOERR. Never close this database, Zalo owns it.
     */
    private static Map<String, String> readFriends(String account) throws ReflectiveOperationException {
            SQLiteDatabase database = database();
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
