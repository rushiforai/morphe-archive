/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.feed;

import android.view.View;
import android.view.ViewTreeObserver;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceIdCache;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.pinedrama.settings.Settings;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Receives the native controls Hide video overlays proves at patch time, never views matched by
 * text. PineDrama 48.3.3 has two of Hushfeed's: the Full screen pill a landscape video gets
 * (LandscapeEntranceAssem hands its view over as it is created) and the regional Report button
 * above the creator's picture (one static gate decides whether it's built). Place badges go
 * through {@link app.morphe.extension.pinedrama.feedfilter.LocationBadgeFilter#visibleAnchors}.
 */
public final class FeedOverlayControls {
    private static final ResourceIdCache IDS = new ResourceIdCache();
    private static final WeakHashMap<View, WeakReference<Binding>> BINDINGS = new WeakHashMap<>();

    /** Called first thing in LandscapeEntranceAssem.onViewCreated with the pill's own view. */
    public static void bindFullscreen(View view) {
        bind(view, Settings.HIDE_FULLSCREEN_BUTTON, "full screen entry");
    }

    /**
     * Whether PineDrama's regional Report button above the creator's picture is withheld. Asked
     * in front of PineDrama's own gate, whose false is what every region without the button
     * already gets, so the rest of the video is left as it was.
     */
    public static boolean shouldHideReportButton() {
        boolean hide = Settings.HIDE_FEED_REPORT_BUTTON.get();
        HookStatus.bound("feed report button", hide ? "gate closed" : "gate left");
        return hide;
    }

    private static void bind(View view, BooleanSetting setting, String name) {
        if (view == null) return;
        HookStatus.bound(name, "native control bind");
        if (!setting.get()) return;
        try {
            WeakReference<Binding> ref = BINDINGS.get(view);
            Binding binding = ref == null ? null : ref.get();
            if (binding == null) {
                binding = new Binding(view, setting, name);
                BINDINGS.put(view, new WeakReference<>(binding));
                view.addOnAttachStateChangeListener(binding);
            }
            binding.watch();
            view.post(binding); // PineDrama finishes setting the view up before the first change.
        } catch (Exception error) {
            Logger.printException(() -> "Could not bind an optional feed overlay", error);
        }
    }

    /**
     * Keeps one control gone while its switch is on: PineDrama shows the pill again as each
     * landscape video binds, so it's hidden again on every layout pass. The visibility and
     * accessibility it had are kept and put back when the switch goes off or the view leaves.
     */
    private static final class Binding implements Runnable, View.OnAttachStateChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener {
        final WeakReference<View> root;
        final BooleanSetting setting;
        final String name;
        final Map<View, int[]> hidden = new WeakHashMap<>();
        ViewTreeObserver observer;

        Binding(View view, BooleanSetting setting, String name) {
            root = new WeakReference<>(view);
            this.setting = setting;
            this.name = name;
        }

        void watch() {
            View view = root.get();
            if (view == null || !view.isAttachedToWindow() || observer != null) return;
            observer = view.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
        }

        void unwatch() {
            if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            observer = null;
        }

        @Override public void run() {
            View view = root.get();
            if (view == null) return;
            try {
                if (!setting.get() || !view.isAttachedToWindow() || !insideFeedCell(view)) {
                    restore();
                    return;
                }
                hide(view);
            } catch (Exception error) {
                unwatch();
                restore();
                Logger.printException(() -> "Could not hide an optional feed overlay", error);
            }
        }

        void hide(View view) {
            if (!hidden.containsKey(view)) {
                hidden.put(view, new int[]{view.getVisibility(), view.getImportantForAccessibility()});
                HookStatus.bound(name, "dedicated view hidden");
            }
            if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
            if (view.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS)
                view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }

        void restore() {
            Iterator<Map.Entry<View, int[]>> iterator = hidden.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<View, int[]> entry = iterator.next();
                View view = entry.getKey();
                view.setVisibility(entry.getValue()[0]);
                view.setImportantForAccessibility(entry.getValue()[1]);
                iterator.remove();
            }
        }

        @Override public void onGlobalLayout() { run(); }
        @Override public void onViewAttachedToWindow(View view) { watch(); view.post(this); }
        @Override public void onViewDetachedFromWindow(View view) {
            unwatch();
            view.removeCallbacks(this);
            restore();
        }
    }

    /** Only a pill inside a feed video's cell (id/view_rootview) is hidden. */
    private static boolean insideFeedCell(View view) {
        int cell = IDS.resolve(view.getResources(), view.getContext().getPackageName(), "view_rootview", false);
        if (cell == 0) return false; // An unknown layout keeps PineDrama's own behavior.
        for (int depth = 0; view != null && depth < 24; depth++) {
            if (view.getId() == cell) return true;
            view = view.getParent() instanceof View ? (View) view.getParent() : null;
        }
        return false;
    }

    static void resolveForTests(String name, int id) {
        IDS.putForTests(Utils.getContext().getPackageName(), name, id);
    }

    private FeedOverlayControls() { }
}
