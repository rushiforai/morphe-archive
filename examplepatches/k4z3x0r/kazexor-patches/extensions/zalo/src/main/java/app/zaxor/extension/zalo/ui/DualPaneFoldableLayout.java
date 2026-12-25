/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Adaptive Dual-Pane Split Messages layout for foldables, tablets, and landscape wide screens.
 *
 * <p>Opt-in ({@code default = false}). When the host Activity width reaches at least
 * {@value #MIN_DUAL_PANE_WIDTH_DP}dp, pairs Zalo's {@code MainTabFrameLayout} on the left (38%
 * clamped between 280dp and 460dp) alongside the active stacked {@code ChatView} pane on the right
 * (62%) with a crisp 1dp hairline divider. Immediately collapses back to full-width single pane
 * when folded or toggled off.
 */
public final class DualPaneFoldableLayout {
    private static final String TAG = "DualPaneFoldableLayout";
    public static final int MIN_DUAL_PANE_WIDTH_DP = 640;
    private static final int MIN_LEFT_DP = 280;
    private static final int MAX_LEFT_DP = 460;
    private static final float LEFT_FRACTION = 0.38f;
    private static final String TAG_DIVIDER = "zaxor_dual_pane_divider";

    private static volatile boolean installed;
    private static final WeakHashMap<View, Boolean> WATCHED_ROOTS = new WeakHashMap<>();

    private DualPaneFoldableLayout() { }

    /** Opt-in toggle (default OFF so phones and unmodified layouts are completely untouched). */
    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.DUAL_PANE_FOLDABLE, false);
    }

    /** Pure-JVM gate: activates dual-pane layout only when opted in and screen width >= 640dp. */
    public static boolean shouldUseDualPane(int widthDp, boolean enabled) {
        return enabled && widthDp >= MIN_DUAL_PANE_WIDTH_DP;
    }

    /** Pure-JVM left-pane width calculation (38%, clamped to 280dp..460dp and <= 50% of container). */
    public static int computeLeftPaneWidthPx(int totalWidthPx, float density) {
        if (totalWidthPx <= 0) return 0;
        float safeDensity = density > 0f ? density : 1f;
        int minPx = Math.round(MIN_LEFT_DP * safeDensity);
        int maxPx = Math.min(Math.round(MAX_LEFT_DP * safeDensity), totalWidthPx / 2);
        int ideal = Math.round(totalWidthPx * LEFT_FRACTION);
        if (maxPx < minPx) return Math.max(0, totalWidthPx / 2);
        return Math.max(minPx, Math.min(maxPx, ideal));
    }

    /** Pure-JVM right-pane width calculation (remaining width after left pane). */
    public static int computeRightPaneWidthPx(int totalWidthPx, float density) {
        return Math.max(0, totalWidthPx - computeLeftPaneWidthPx(totalWidthPx, density));
    }

    /** Pure-JVM activity filter: skips call, media viewer, lock, and settings activities. */
    public static boolean isEligibleHostActivityName(String className) {
        if (className == null || className.isEmpty()) return false;
        String lower = className.toLowerCase(Locale.ROOT);
        if (lower.contains("call") || lower.contains("voip") || lower.contains("passcode")
                || lower.contains("pin") || lower.contains("camera") || lower.contains("imageviewer")
                || lower.contains("player") || lower.contains("payment") || lower.contains("pay")) {
            return false;
        }
        return lower.contains("main") || lower.contains("launcher") || lower.contains("zaloactivity");
    }

    /** Installed once from {@code MainApplication.attachBaseContext(Context)}. */
    public static void install(Context context) {
        if (installed || context == null) return;
        Application app = context instanceof Application
            ? (Application) context
            : (context.getApplicationContext() instanceof Application
                ? (Application) context.getApplicationContext()
                : null);
        if (app == null) return;
        synchronized (DualPaneFoldableLayout.class) {
            if (installed) return;
            installed = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { attachToActivity(a); }
                @Override public void onActivityStarted(Activity a) { attachToActivity(a); }
                @Override public void onActivityResumed(Activity a) { applyNow(a); }
                @Override public void onActivityPaused(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        }
    }

    /** Requests an immediate re-evaluation of all watched host roots after toggling preference live. */
    public static void refreshAll() {
        synchronized (WATCHED_ROOTS) {
            for (View root : WATCHED_ROOTS.keySet()) {
                if (root instanceof ViewGroup) {
                    android.app.Activity act = app.zaxor.extension.zalo.shared.ZaloEnv.activityOf(root.getContext());
                    if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                        root.post(() -> applySplitIfNeeded(act, (ViewGroup) root));
                    }
                }
            }
        }
    }

    private static void attachToActivity(Activity activity) {
        if (activity == null || !isEligibleHostActivityName(activity.getClass().getName())) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            synchronized (WATCHED_ROOTS) {
                if (WATCHED_ROOTS.containsKey(content)) return;
                WATCHED_ROOTS.put(content, Boolean.TRUE);
            }
            content.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                public void onViewAttachedToWindow(View v) { applyNow(activity); }
                public void onViewDetachedFromWindow(View v) { reset((ViewGroup) v); }
            });
            content.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if ((r - l) > 0) {
                    applySplitIfNeeded(activity, (ViewGroup) v);
                }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DUAL_PANE_FOLDABLE_LAYOUT, TAG, "attach failed", failure);
        }
    }

    private static void applyNow(Activity activity) {
        if (activity == null || !isEligibleHostActivityName(activity.getClass().getName())) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) {
                applySplitIfNeeded(activity, (ViewGroup) content);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DUAL_PANE_FOLDABLE_LAYOUT, TAG, "applyNow failed", failure);
        }
    }

    // Views hold their parent strongly. Keep only weak references in the per-root state.
    private static final WeakHashMap<ViewGroup, Split> SPLITS = new WeakHashMap<>();

    private static final class Pane {
        final WeakReference<View> view;
        final FrameLayout.LayoutParams original, applied;
        final int visibility;
        final boolean revealed;

        Pane(View child, boolean reveal) {
            view = new WeakReference<>(child);
            original = (FrameLayout.LayoutParams) child.getLayoutParams();
            applied = new FrameLayout.LayoutParams(original.width, original.height, Gravity.TOP | Gravity.LEFT);
            applied.topMargin = original.topMargin;
            applied.bottomMargin = original.bottomMargin;
            visibility = child.getVisibility();
            revealed = reveal && visibility != View.VISIBLE;
        }
        boolean owns(View child) {
            return child == view.get() && child.getLayoutParams() == applied;
        }
        void place(int width, int left) {
            View child = view.get();
            if (child == null) return;
            if (child.getLayoutParams() != applied || applied.width != width || applied.leftMargin != left) {
                applied.gravity = Gravity.TOP | Gravity.LEFT;
                applied.width = width;
                applied.leftMargin = left;
                applied.rightMargin = 0;
                child.setLayoutParams(applied);
            }
            if (revealed && child.getVisibility() != View.VISIBLE) child.setVisibility(View.VISIBLE);
        }
        void restore() {
            View child = view.get();
            if (child == null) return;
            if (owns(child)) child.setLayoutParams(original);
            if (revealed && child.getVisibility() == View.VISIBLE) child.setVisibility(visibility);
        }
    }

    private static final class Split {
        final Pane inbox, chat;
        final WeakReference<View> divider;
        Split(FrameLayout host, View left, View right) {
            inbox = new Pane(left, true);
            chat = new Pane(right, false);
            View line = new View(host.getContext());
            line.setTag(TAG_DIVIDER);
            line.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            host.addView(line, new FrameLayout.LayoutParams(Math.max(1, ZaloUi.px(host.getContext(), 1)),
                ViewGroup.LayoutParams.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));
            divider = new WeakReference<>(line);
        }
        void restore() {
            inbox.restore();
            chat.restore();
            View line = divider.get();
            if (line != null && line.getParent() instanceof ViewGroup parent) parent.removeView(line);
        }
    }

    private static void reset(ViewGroup root) {
        Split old = SPLITS.remove(root);
        if (old != null) old.restore();
    }

    private static void applySplitIfNeeded(Activity activity, ViewGroup root) {
        try {
            if (!isEnabled(activity) || activity.isFinishing() || activity.isDestroyed()) { reset(root); return; }
            View left = findFirstByClassSuffix(root, "MainTabFrameLayout", 0);
            if (left == null || !(left.getParent() instanceof FrameLayout host)) { reset(root); return; }
            View right = findSiblingChatPane(host, left);
            layout(root, host, left, right, activity.getResources().getDisplayMetrics().density,
                ZaloUi.isDarkMode(activity, host), true);
        } catch (RuntimeException failure) {
            reset(root);
            ZaxorLog.swallowedOnce(Patch.DUAL_PANE_FOLDABLE_LAYOUT, TAG, "split layout unavailable", failure);
        }
    }

    static void layout(ViewGroup root, FrameLayout host, View left, View right, float density, boolean dark, boolean enabled) {
        int width = host.getWidth() - host.getPaddingLeft() - host.getPaddingRight();
        if (!enabled || !Float.isFinite(density) || density <= 0 || width < MIN_DUAL_PANE_WIDTH_DP * density
                || left == null || right == null || left == right || left.getParent() != host || right.getParent() != host
                || right.getVisibility() != View.VISIBLE || !(left.getLayoutParams() instanceof FrameLayout.LayoutParams)
                || !(right.getLayoutParams() instanceof FrameLayout.LayoutParams)) { reset(root); return; }
        Split state = SPLITS.get(root);
        View line = state == null ? null : state.divider.get();
        if (state == null || !state.inbox.owns(left) || !state.chat.owns(right) || line == null || line.getParent() != host) {
            reset(root);
            state = new Split(host, left, right);
            SPLITS.put(root, state);
            line = state.divider.get();
            Hits.dualPaneFoldableLayout();
        }
        int split = computeLeftPaneWidthPx(width, density);
        state.inbox.place(split, 0);
        state.chat.place(width - split, split);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) line.getLayoutParams();
        if (lp.leftMargin != split) {
            lp.leftMargin = split;
            line.setLayoutParams(lp);
        }
        int color = dark ? 0x26FFFFFF : 0x1F000000;
        if (!(line.getBackground() instanceof android.graphics.drawable.ColorDrawable bg) || bg.getColor() != color)
            line.setBackgroundColor(color);
    }

    private static View findSiblingChatPane(ViewGroup host, View mainTab) {
        int mainIdx = host.indexOfChild(mainTab);
        for (int i = host.getChildCount() - 1; i > mainIdx; i--) {
            View child = host.getChildAt(i);
            if (child == null || child == mainTab || TAG_DIVIDER.equals(child.getTag())) continue;
            if (child.getVisibility() != View.VISIBLE) continue;
            if (looksLikeChatSurface(child, 0)) {
                return child;
            }
        }
        return null;
    }

    private static boolean looksLikeChatSurface(View view, int depth) {
        if (view == null || depth > 5) return false;
        String name = view.getClass().getName();
        if (name.contains("ChatInputBar") || name.contains("ChatBackgroundView") || name.contains("ChatListView")) {
            return true;
        }
        int id = view.getId();
        if (id != View.NO_ID) {
            try {
                String entry = view.getResources().getResourceEntryName(id);
                if (entry != null && (entry.contains("chat_input") || entry.contains("chat_content") || entry.contains("chat_list"))) {
                    return true;
                }
            } catch (RuntimeException ignored) { }
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup vg = (ViewGroup) view;
        for (int i = 0; i < vg.getChildCount(); i++) {
            if (looksLikeChatSurface(vg.getChildAt(i), depth + 1)) return true;
        }
        return false;
    }

    private static View findFirstByClassSuffix(View node, String suffix, int depth) {
        if (node == null || depth > 8) return null;
        if (node.getClass().getName().endsWith(suffix)) return node;
        if (!(node instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) node;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View found = findFirstByClassSuffix(vg.getChildAt(i), suffix, depth + 1);
            if (found != null) return found;
        }
        return null;
    }
}
