/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Mutes a chat once, forever, when it first notifies and is a group joined or a friend added after
 * the switch was turned on. Uses Zalo's own notification mute, so unmuting works as usual.
 */
public final class AutoMute {
    private AutoMute() { }

    private static final Patch PATCH = Patch.MUTE_ALL_NOTIFICATIONS;
    private static final String TAG = "AutoMute";
    private static final String PREFS = "zaxor_auto_mute";
    private static final String GROUPS_SINCE = "groups_since";
    private static final String FRIENDS_SINCE = "friends:";
    private static final String HANDLED = "handled:";
    private static final String MUTE_ITEM =
        "com.zing.zalo.comm.mutechatsetting.data.model.MuteSettingItem";

    // Obfuscated names, baked by MuteAllNotificationsPatch.
    public static String bakedCidGetter() { return ""; }
    public static String bakedMuteSender() { return ""; }
    public static String bakedFriendManagerGetter() { return ""; }
    public static String bakedFriendList() { return ""; }
    public static String bakedGroupGetter() { return ""; }
    public static String bakedJoinTimeGetter() { return ""; }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String account() {
        String account = ZaloEnv.currentAccount(PATCH);
        return account == null ? "" : account;
    }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }

    /** Hooked at the start of Zalo's notification post; true drops this first notification. */
    public static boolean onNotification(Object notificationData) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || notificationData == null) return false;
            SharedPreferences prefs = prefs(context);
            String account = account();
            long groupsSince = prefs.getLong(GROUPS_SINCE, 0L);
            Set<String> friends = prefs.getStringSet(FRIENDS_SINCE + account, null);
            if (groupsSince <= 0 && friends == null) return false;

            Method getter = notificationData.getClass().getMethod(bakedCidGetter());
            Object id = getter.invoke(notificationData);
            if (!(id instanceof String)) return false;
            String uid = (String) id;
            Set<String> handled = new HashSet<>(prefs.getStringSet(HANDLED + account, new HashSet<>()));
            if (uid.isEmpty() || uid.equals("0") || handled.contains(uid)) return false;

            boolean group = uid.startsWith("group_");
            if (group ? !AutoMuteCore.isNewGroup(groupsSince, joinedAt(uid))
                    : friends == null || !AutoMuteCore.isNewFriend(uid, friends, friendIds())) return false;

            mute(uid, group);
            handled.add(uid);
            prefs.edit().putStringSet(HANDLED + account, handled).apply();
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "auto-mute failed", failure);
            return false;
        }
    }

    private static Method method(String baked, Class<?>... parameters) throws ReflectiveOperationException {
        int split = baked.indexOf('#');
        Class<?> owner = Class.forName(baked.substring(0, split), true, AutoMute.class.getClassLoader());
        Method method = owner.getDeclaredMethod(baked.substring(split + 1), parameters);
        method.setAccessible(true);
        return method;
    }

    private static String joinedAt(String uid) throws ReflectiveOperationException {
        Object group = method(bakedGroupGetter(), String.class).invoke(null, uid);
        if (group == null) return null;
        Object joined = group.getClass().getMethod(bakedJoinTimeGetter()).invoke(group);
        return joined instanceof String ? (String) joined : null;
    }

    private static List<?> friendIds() throws ReflectiveOperationException {
        Object manager = method(bakedFriendManagerGetter()).invoke(null);
        Object ids = manager.getClass().getMethod(bakedFriendList()).invoke(manager);
        return ids instanceof List ? (List<?>) ids : new ArrayList<>();
    }

    private static void mute(String uid, boolean group) throws ReflectiveOperationException {
        Class<?> itemType = Class.forName(MUTE_ITEM, true, AutoMute.class.getClassLoader());
        // threadType 2 group / 1 user, no exceptions, from now, duration -1 (no limit).
        Object item = itemType.getConstructor(int.class, int.class, long.class, long.class, String.class)
            .newInstance(group ? 2 : 1, 0, System.currentTimeMillis(), -1L, uid);
        Method send = method(bakedMuteSender(), itemType);
        // A fresh sender per chat: it accepts one request. Zalo creates it on the main thread.
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                send.invoke(send.getDeclaringClass().getConstructor().newInstance(), item);
                ZaxorLog.i(PATCH, TAG, "muted a new " + (group ? "group" : "friend"));
            } catch (Throwable failure) {
                ZaxorLog.w(PATCH, TAG, "stock mute call failed", failure);
            }
        });
    }

    /** Settings rows under Block @All. */
    public static void addSettingsRows(LinearLayout list, Context context, boolean dark, boolean vi) {
        SharedPreferences prefs = prefs(context);
        ZaloUi.toggleRow(list, context, vi ? "Tự tắt thông báo nhóm mới" : "Auto-mute new groups", "group",
            prefs.getLong(GROUPS_SINCE, 0L) > 0, dark,
            (button, checked) -> prefs.edit()
                .putLong(GROUPS_SINCE, checked ? System.currentTimeMillis() : 0L).apply());
        String key = FRIENDS_SINCE + account();
        ZaloUi.toggleRow(list, context, vi ? "Tự tắt thông báo bạn mới" : "Auto-mute new friends", "chat",
            prefs.getStringSet(key, null) != null, dark,
            (button, checked) -> {
                if (!checked) {
                    prefs.edit().remove(key).apply();
                    return;
                }
                Set<String> current = new HashSet<>();
                try {
                    for (Object id : friendIds()) if (id instanceof String) current.add((String) id);
                } catch (Throwable failure) {
                    ZaxorLog.w(PATCH, TAG, "friend list unavailable", failure);
                }
                if (current.isEmpty()) {
                    button.setChecked(false);
                    Toast.makeText(context, vi ? "Chưa đọc được danh sách bạn, thử lại sau"
                        : "Friend list not loaded yet, try again", Toast.LENGTH_LONG).show();
                    return;
                }
                prefs.edit().putStringSet(key, current).apply();
            });
    }
}
