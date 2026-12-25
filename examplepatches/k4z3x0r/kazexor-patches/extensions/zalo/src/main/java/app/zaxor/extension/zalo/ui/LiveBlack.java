/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/** Main-window surfaces only. Each replacement belongs to one view and can be undone by identity. */
final class LiveBlack implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
    private static final WeakHashMap<Activity, WeakReference<LiveBlack>> WINDOWS = new WeakHashMap<>();
    private final ViewGroup root;
    private final WeakHashMap<View, Original> changed = new WeakHashMap<>();
    private final ArrayDeque<ViewGroup> queue = new ArrayDeque<>();
    private boolean running;
    private int generation;

    private static final class Original {
        final Drawable background;
        final ColorDrawable replacement = new ColorDrawable(0xff000000);
        int seen;
        Original(Drawable background) { this.background = background; }
    }

    LiveBlack(ViewGroup root) { this.root = root; }

    static void update(Activity activity, boolean enabled) {
        WeakReference<LiveBlack> ref = WINDOWS.get(activity);
        LiveBlack current = ref == null ? null : ref.get();
        View content = enabled && DualPaneFoldableLayout.isEligibleHostActivityName(activity.getClass().getName())
                ? activity.findViewById(android.R.id.content) : null;
        if (current != null && current.root != content) {
            current.stop();
            WINDOWS.remove(activity);
            current = null;
        }
        if (!(content instanceof ViewGroup)) return;
        if (current == null) {
            current = new LiveBlack((ViewGroup) content);
            WINDOWS.put(activity, new WeakReference<>(current));
            content.addOnAttachStateChangeListener(current);
            if (content.isAttachedToWindow()) current.onViewAttachedToWindow(content);
        } else current.onGlobalLayout();
    }

    @Override public void onViewAttachedToWindow(View view) {
        view.getViewTreeObserver().addOnGlobalLayoutListener(this);
        onGlobalLayout();
    }

    @Override public void onViewDetachedFromWindow(View view) {
        ViewTreeObserver observer = view.getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
        apply(false);
    }

    private void stop() {
        root.removeOnAttachStateChangeListener(this);
        onViewDetachedFromWindow(root);
    }

    @Override public void onGlobalLayout() {
        if (running) return;
        running = true;
        try {
            apply(root.isAttachedToWindow() && ZaxorPrefs.bool(root.getContext(), ZaxorPrefs.LIVE_BLACK, false)
                    && ZaloUi.isDarkMode(root.getContext(), root));
        } catch (RuntimeException ignored) {
            // A host view may be detached or replaced during layout. Retry on the next layout.
        } finally { queue.clear(); running = false; }
    }

    private boolean large(View v) {
        return v.getWidth() >= root.getWidth() / 2 && v.getHeight() >= root.getHeight() / 3;
    }

    static boolean neutral(Drawable background) {
        if (background == null || background.getClass() != ColorDrawable.class || background.getColorFilter() != null
                || background.isStateful()) return false;
        int color = ((ColorDrawable) background).getColor();
        return color == 0xff171717 || color == 0xff121212 || color == 0xff181818 || color == 0xff1a1a1a;
    }

    void apply(boolean dark) {
        generation++;
        if (dark && root.getWidth() > 0 && root.getHeight() > 0) queue.add(root);
        int remaining = 256;
        while (!queue.isEmpty()) {
            ViewGroup group = queue.remove();
            if (group.getVisibility() != View.VISIBLE || !large(group)) continue;
            if (!group.isClickable() && !group.isLongClickable() && !group.isSelected() && !group.isActivated()
                    && group.getBackgroundTintList() == null) {
                Original old = changed.get(group);
                Drawable bg = group.getBackground();
                if (old != null && bg == old.replacement && old.replacement.getColor() == 0xff000000) {
                    old.seen = generation;
                } else if (neutral(bg)) {
                    Original next = new Original(bg);
                    next.seen = generation;
                    group.setBackground(next.replacement);
                    changed.put(group, next);
                }
            }
            for (int i = 0; i < group.getChildCount() && remaining > 0; i++, remaining--) {
                View child = group.getChildAt(i);
                if (child instanceof ViewGroup && large(child)) queue.add((ViewGroup) child);
            }
        }
        Iterator<Map.Entry<View, Original>> entries = changed.entrySet().iterator();
        while (entries.hasNext()) {
            Map.Entry<View, Original> entry = entries.next();
            Original old = entry.getValue();
            if (old.seen == generation) continue;
            View view = entry.getKey();
            if (view != null && view.getBackground() == old.replacement && old.replacement.getColor() == 0xff000000)
                view.setBackground(old.background);
            entries.remove();
        }
    }
}
