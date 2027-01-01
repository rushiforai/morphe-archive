/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.friends;

import android.app.Activity;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketModal;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Adds the "username - UID:..." line, tap-to-copy and the long-press menu to Locket's own friend
 * row ({@code Li12;->d}).
 */
public final class LocketFriendRows {
    private static final String TAG = "LocketFriendRows";
    private static final List<WeakReference<Object>> WRAPPED = new ArrayList<>();
    private static volatile Map<String, String> friends = Collections.emptyMap();

    private LocketFriendRows() {}

    /** Hook: receives the current friends each time the friend directory state is built. */
    public static List<?> onFriends(List<?> rows) {
        if (rows != null) {
            Map<String, String> people = new LinkedHashMap<>();
            for (Object row : rows) {
                String id = LocketPins.idOf(row);
                if (id != null) {
                    people.put(id, nameOf(row, id));
                }
            }
            friends = people;
        }
        return rows;
    }

    static Map<String, String> friends() {
        return friends;
    }

    static String format(String username, String uid) {
        String id = "UID:" + uid;
        return username == null || username.trim().isEmpty() ? id : username.trim() + " - " + id;
    }

    private static boolean showsInfo(String uid) {
        return uid != null && LocketSettings.isApplied("friendRowInfo") && !LocketSettings.isPaused()
                && friends.containsKey(uid);
    }

    /** Hook: decorates the resolved subtitle inside the row's Compose restart scope. */
    public static String subtitle(Object person, String stock) {
        String uid = LocketPins.idOf(person);
        String line = stock;
        if (stock == null && showsInfo(uid)) {
            line = format(usernameOf(person, uid), uid);
            if (LocketSettings.PIN_FRIENDS.isActive() && LocketPins.isPinned(uid)) {
                line = "\uD83D\uDCCC " + line;
            }
        }
        if (LocketFriendBirthdays.isApplied()) {
            LocketComposeBridge.observeFriendRows();
            String badge = LocketFriendBirthdays.badgeOverride(uid, line);
            if (badge != null) {
                return badge;
            }
        }
        return line;
    }

    /** Hook: adds tap and long-press to a friend's row. */
    public static Object modifier(Object person, Object modifier) {
        String uid = LocketPins.idOf(person);
        if (modifier == null || uid == null || LocketSettings.isPaused() || !friends.containsKey(uid)) {
            return modifier;
        }
        boolean info = LocketSettings.isApplied("friendRowInfo");
        boolean pins = LocketSettings.PIN_FRIENDS.isActive();
        if (!info && !pins) {
            return modifier;
        }
        if (isWrapped(modifier)) {
            return modifier;
        }
        return remember(LocketComposeBridge.combinedClickable(modifier, null, true, () -> showMenu(person, uid),
                () -> {
                    if (info) {
                        copyLine(person, uid);
                    } else {
                        showMenu(person, uid);
                    }
                }));
    }

    // A row that recomposes on its own is handed its previous, already wrapped modifier.
    private static boolean isWrapped(Object modifier) {
        synchronized (WRAPPED) {
            for (WeakReference<Object> ref : WRAPPED) {
                if (ref.get() == modifier) {
                    return true;
                }
            }
            return false;
        }
    }

    private static Object remember(Object modifier) {
        synchronized (WRAPPED) {
            WRAPPED.removeIf(ref -> ref.get() == null);
            WRAPPED.add(new WeakReference<>(modifier));
            return modifier;
        }
    }

    private static void copyLine(Object person, String uid) {
        Activity activity = LocketComposeBridge.getTrackedActivity();
        if (LocketUiKit.isActivityAlive(activity)) {
            LocketFriendInfo.copy(activity, nameOf(person, uid), format(usernameOf(person, uid), uid));
        }
    }

    static void showMenu(Object person, String uid) {
        Activity activity = LocketComposeBridge.getTrackedActivity();
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        String name = nameOf(person, uid);
        if (LocketSettings.PIN_FRIENDS.isActive()) {
            labels.add(LocketStrings.t(LocketPins.isPinned(uid) ? "locket.unpin" : "locket.pin_to_top"));
            actions.add(() -> togglePin(activity, uid, name));
        }
        if (LocketFriendBirthdays.canEdit(uid)) {
            labels.add(LocketStrings.t("locket.edit_friend_birthday"));
            actions.add(() -> LocketFriendBirthdays.showEditor(activity, uid, name));
        }
        LocketFriendInfo.UserRecord record = LocketFriendInfo.findByUid(uid);
        if (record != null) {
            labels.add(LocketStrings.t("locket.user_info"));
            actions.add(() -> LocketFriendInfo.showUserInfoDialog(activity, record));
        }
        if (labels.isEmpty()) {
            return;
        }
        LocketModal.showMenu(activity, name, labels, null, which -> actions.get(which).run());
    }

    public static void togglePin(Activity activity, String id, String name) {
        try {
            boolean pinned = LocketPins.toggle(activity, id);
            LocketUiKit.toast(activity, LocketStrings.t(pinned ? "locket.pinned_s" : "locket.unpinned_s", name));
        } catch (Throwable error) {
            LocketLogger.w(TAG, "pin failed", error);
        }
    }

    private static String usernameOf(Object person, String uid) {
        LocketFriendInfo.UserRecord record = LocketFriendInfo.findByUid(uid);
        if (record != null && !record.username.isEmpty()) {
            return record.username;
        }
        return readString(person, "c");
    }

    private static String nameOf(Object person, String uid) {
        String name = readString(person, "b");
        return name == null || name.isEmpty() ? uid : name;
    }

    static String readString(Object target, String name) {
        try {
            ReflectField field = Reflect.field(target.getClass(), name);
            Object value = field.get(target);
            return value instanceof String ? (String) value : null;
        } catch (Throwable error) {
            return null;
        }
    }
}
