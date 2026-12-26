/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.backup.OsmLocationPicker;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/** Runtime view tweaks found by resource name, so they need no bytecode fingerprint. */
public final class ScreenTweaks {
    private static final String TAG = "ScreenTweaks";
    private static final Set<View> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> COLLAPSED = Collections.newSetFromMap(new WeakHashMap<>());

    private static final Map<String, Integer> IDS = new ConcurrentHashMap<>();

    private ScreenTweaks() {}

    /** Hook for Avatar.setOnlineStatus: true drops the call, so the dot is never drawn. */
    public static boolean isOnlineDotHidden() {
        try {
            Context context = app.zaxor.extension.zalo.shared.ZaloEnv.appContext(Patch.HIDE_ONLINE_DOTS);
            return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ONLINE_DOTS, false);
        } catch (RuntimeException failure) {
            return false;
        }
    }

    public static void register(Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) { watch(activity); }
            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    private static void watch(Activity activity) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null || !WATCHED.add(decor)) return;
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
            try {
                apply(activity, decor);
            } catch (RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.BUG_LOG, TAG, "screen tweak skipped", failure);
            }
        };
        decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private static View find(View root, Context context, String name) {
        // This runs on every layout pass, so look each name up once.
        int id = IDS.computeIfAbsent(name, key -> context.getResources().getIdentifier(key, "id", "com.zing.zalo"));
        return id == 0 || root == null ? null : root.findViewById(id);
    }

    private static void apply(Context context, View decor) {
        View header = find(find(decor, context, "main_chat_view"), context, "actionbar_trailing_container");
        if (header instanceof ViewGroup) {
            collapse((ViewGroup) header, ZaxorPrefs.bool(context, ZaxorPrefs.COLLAPSE_CHAT_HEADER, false));
        }
        if (ZaxorPrefs.bool(context, ZaxorPrefs.OSM_LOCATION_PICKER, true)) {
            View map = find(decor, context, "fl_map_container");
            if (map == null) map = find(decor, context, "fl_location_picker_container");
            if (map instanceof ViewGroup) OsmLocationPicker.attach((ViewGroup) map);
        }
    }

    /** Keeps the last (overflow) button; restores only what this class hid. */
    static void collapse(ViewGroup buttons, boolean enabled) {
        for (int i = 0; i < buttons.getChildCount() - 1; i++) {
            View button = buttons.getChildAt(i);
            if (enabled && button.getVisibility() == View.VISIBLE) {
                COLLAPSED.add(button);
                button.setVisibility(View.GONE);
            } else if (!enabled && COLLAPSED.remove(button)) {
                button.setVisibility(View.VISIBLE);
            }
        }
    }
}
