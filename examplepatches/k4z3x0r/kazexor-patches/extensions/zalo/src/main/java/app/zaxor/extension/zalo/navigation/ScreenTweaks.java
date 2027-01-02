/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.backup.OsmLocationPicker;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/** Runtime view tweaks found by resource name, so they need no bytecode fingerprint. */
public final class ScreenTweaks {
    private static final String TAG = "ScreenTweaks";
    private static final Set<View> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> COLLAPSED = Collections.newSetFromMap(new WeakHashMap<>());

    private static final Set<View> EXPANDED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final String MORE_TAG = "zaxor_header_more";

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
            syncHeader((ViewGroup) header, ZaxorPrefs.bool(context, ZaxorPrefs.COLLAPSE_CHAT_HEADER, false),
                ZaxorPrefs.integer(context, ZaxorPrefs.COLLAPSE_CHAT_HEADER_SECONDS, 5));
        }
        if (ZaxorPrefs.bool(context, ZaxorPrefs.OSM_LOCATION_PICKER, true)) {
            View map = find(decor, context, "fl_map_container");
            if (map == null) map = find(decor, context, "fl_location_picker_container");
            if (map instanceof ViewGroup) OsmLocationPicker.attach((ViewGroup) map);
        }
    }

    /**
     * Folds every header button into one ⋮. Tapping it shows them again for {@code seconds}.
     * Restores only what this class hid.
     */
    static void syncHeader(ViewGroup buttons, boolean enabled, int seconds) {
        View more = null;
        boolean folded = enabled && !EXPANDED.contains(buttons);
        boolean hasHidden = false;
        for (int i = 0; i < buttons.getChildCount(); i++) {
            View button = buttons.getChildAt(i);
            Object tag = button.getTag();
            if (MORE_TAG.equals(tag)) {
                more = button;
                continue;
            }
            if (tag instanceof String && (((String) tag).startsWith("zaxor") || ((String) tag).startsWith("aurora"))) {
                continue;
            }
            if (folded && button.getVisibility() == View.VISIBLE) {
                COLLAPSED.add(button);
                button.setVisibility(View.GONE);
            } else if (!folded && COLLAPSED.remove(button)) {
                button.setVisibility(View.VISIBLE);
            }
            hasHidden |= COLLAPSED.contains(button);
        }
        if (!enabled) {
            if (more != null) buttons.removeView(more);
            return;
        }
        if (more == null) {
            if (!hasHidden) return;
            more = createMore(buttons.getContext());
            View added = more;
            added.setOnClickListener(view -> {
                EXPANDED.add(buttons);
                animateHeaderTransition(buttons);
                syncHeader(buttons, true, seconds);
                scheduleAutoCollapse(buttons, added, seconds);
            });
            buttons.addView(added);
        }
        int wanted = folded && hasHidden ? View.VISIBLE : View.GONE;
        if (more.getVisibility() != wanted) more.setVisibility(wanted);
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final java.util.WeakHashMap<ViewGroup, Runnable> PENDING_COLLAPSE = new java.util.WeakHashMap<>();
    private static final java.util.Set<ViewGroup> FOCUS_WATCHED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    private static void scheduleAutoCollapse(ViewGroup buttons, View moreBtn, int seconds) {
        Runnable prev = PENDING_COLLAPSE.remove(buttons);
        if (prev != null) MAIN_HANDLER.removeCallbacks(prev);

        if (FOCUS_WATCHED.add(buttons)) {
            buttons.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
                if (hasFocus && !EXPANDED.contains(buttons) && moreBtn.getParent() == buttons
                        && ZaxorPrefs.bool(buttons.getContext(), ZaxorPrefs.COLLAPSE_CHAT_HEADER, false)) {
                    MAIN_HANDLER.post(() -> {
                        if (moreBtn.getParent() == buttons && !EXPANDED.contains(buttons)) {
                            animateHeaderTransition(buttons);
                            syncHeader(buttons, true, seconds);
                            buttons.requestLayout();
                        }
                    });
                }
            });
        }

        Runnable task = () -> {
            PENDING_COLLAPSE.remove(buttons);
            EXPANDED.remove(buttons);
            if (moreBtn.getParent() == buttons) {
                animateHeaderTransition(buttons);
                syncHeader(buttons, true, seconds);
                buttons.requestLayout();
            }
        };
        PENDING_COLLAPSE.put(buttons, task);
        MAIN_HANDLER.postDelayed(task, Math.max(1, seconds) * 1000L);
    }

    /** Smoothly animates header button expand/collapse without touching regular layout passes. */
    private static void animateHeaderTransition(ViewGroup buttons) {
        if (!buttons.isAttachedToWindow()) return;
        try {
            TransitionSet transition = new TransitionSet()
                .setOrdering(TransitionSet.ORDERING_TOGETHER)
                .addTransition(new ChangeBounds())
                .addTransition(new Fade(Fade.OUT))
                .addTransition(new Fade(Fade.IN))
                .setDuration(220L)
                .setInterpolator(new DecelerateInterpolator());
            TransitionManager.beginDelayedTransition(buttons, transition);
        } catch (RuntimeException ignored) { }
    }

    /** Zalo's own header button, so size and tint match; a plain image view if it moved. */
    private static View createMore(Context context) {
        View more = null;
        Drawable icon = null;
        int id = context.getResources().getIdentifier("zds_ic_more_vertical_line_24", "drawable", "com.zing.zalo");
        if (id != 0) icon = context.getDrawable(id);
        try {
            Class<?> type = ZaloReflectCache.findClass("com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton");
            Constructor<?> constructor = ZaloReflectCache.findConstructor(type, Context.class, AttributeSet.class);
            if (constructor != null && icon != null) {
                Method setIcon = ZaloReflectCache.findPublicMethod(type, "setIconDrawable", Drawable.class);
                if (setIcon != null) {
                    more = (View) constructor.newInstance(context, null);
                    setIcon.invoke(more, icon.mutate());
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.BUG_LOG, TAG, "header button unavailable", failure);
        }
        if (more == null) {
            ImageView image = new ImageView(context);
            image.setImageDrawable(icon != null ? icon : context.getDrawable(android.R.drawable.ic_menu_more));
            int pad = Math.round(8 * context.getResources().getDisplayMetrics().density);
            image.setPadding(pad, pad, pad, pad);
            more = image;
        }
        more.setTag(MORE_TAG);
        more.setContentDescription("⋮");
        return more;
    }
}
