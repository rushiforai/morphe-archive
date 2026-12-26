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
package me.toidicakhia.extension.locket.widget;

import android.app.Activity;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketPins;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Limits the home-screen widget to chosen friends. The {@code getLatestMomentV2} request asks for
 * those senders only, and an answer from anybody else is treated as "nothing new", so the
 * photo already on the widget stays.
 */
public final class LocketWidgetFriends {
    private static final String TAG = "LocketWidgetFriends";
    private static final String KEY_MISSED = "should_count_missed_moments";
    private static final String KEY_SYNC = "sync_token";
    private static final int MAX_REQUESTS = 8;

    /** Requests made for a widget; the same call also refreshes streaks, which must stay untouched. */
    private static final List<WeakReference<Object>> WIDGET_REQUESTS = new ArrayList<>();

    private LocketWidgetFriends() {}

    static Set<String> selected() {
        Set<String> ids = new LinkedHashSet<>();
        for (String part : LocketSettings.WIDGET_FRIEND_IDS.get().split(",")) {
            if (!part.trim().isEmpty()) {
                ids.add(part.trim());
            }
        }
        return ids;
    }

    private static Set<String> active() {
        return LocketSettings.WIDGET_FRIENDS.isActive() ? selected() : new LinkedHashSet<>();
    }

    /** Hook: the callable payload of {@code getLatestMomentV2}, before it is sent. */
    public static Serializable request(Serializable data, Object request) {
        try {
            Set<String> friends = active();
            boolean changed = LocketSettings.WIDGET_FRIENDS_CHANGED.get();
            if ((friends.isEmpty() && !changed) || !(data instanceof Map)
                    || !((Map<?, ?>) data).containsKey(KEY_MISSED)) {
                return data;
            }
            synchronized (WIDGET_REQUESTS) {
                WIDGET_REQUESTS.removeIf(ref -> ref.get() == null);
                if (WIDGET_REQUESTS.size() >= MAX_REQUESTS) {
                    WIDGET_REQUESTS.remove(0);
                }
                WIDGET_REQUESTS.add(new WeakReference<>(request));
            }
            return narrow((Map<?, ?>) data, friends, changed);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "request left unchanged", error);
            return data;
        }
    }

    /** After the selection changed the old sync token would answer "unchanged", so it is dropped once. */
    static HashMap<Object, Object> narrow(Map<?, ?> data, Set<String> friends, boolean selectionChanged) {
        HashMap<Object, Object> copy = new HashMap<>(data);
        if (!friends.isEmpty()) {
            copy.put("users", new ArrayList<>(friends));
        }
        if (selectionChanged) {
            copy.remove(KEY_SYNC);
        }
        return copy;
    }

    /**
     * Hook: the parsed answer. {@code sender} is null when the server found no Locket at all.
     * Returns {@code unchanged} when the widget must keep its photo.
     */
    public static Object result(Object result, String sender, Object request, Object unchanged) {
        try {
            Set<String> friends = active();
            if (!isWidgetRequest(request)) {
                return result;
            }
            if (!friends.isEmpty() && (sender == null || !friends.contains(sender))) {
                LocketLogger.d(TAG, "kept the current widget photo");
                return unchanged;
            }
            if (LocketSettings.WIDGET_FRIENDS_CHANGED.get()) {
                LocketSettings.WIDGET_FRIENDS_CHANGED.set(LocketPreferences.get(), false);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "result left unchanged", error);
        }
        return result;
    }

    private static boolean isWidgetRequest(Object request) {
        synchronized (WIDGET_REQUESTS) {
            for (WeakReference<Object> ref : WIDGET_REQUESTS) {
                if (ref.get() == request && request != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public static String summary() {
        int count = selected().size();
        return count == 0 ? LocketStrings.t("locket.widget_friends_everyone") : Integer.toString(count);
    }

    public static void showManager(Activity activity, Runnable onSaved) {
        LocketPins.showPicker(activity, LocketStrings.t("locket.widget_friends"), LocketPins.knownPeople(false),
                selected(), ids -> {
                    LocketSettings.WIDGET_FRIEND_IDS.set(activity, String.join(",", ids));
                    changed(activity);
                    onSaved.run();
                });
    }

    /** Asks the widget to load again after the switch or the selection changed. */
    public static void changed(Activity activity) {
        LocketSettings.WIDGET_FRIENDS_CHANGED.set(activity, true);
        LocketPreferences.flush(activity);
        LocketCustomWidget.broadcastWidgetUpdate(activity);
        LocketUiKit.toast(activity, LocketStrings.t("locket.widget_friends_saved"));
    }
}
