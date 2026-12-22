/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Transparent gesture bar and Transparent status bar for {@link AmoledBlack}: each window that
 * starts with either on has its system bars looked after before every frame while one stays on,
 * the window's band clear, Android's contrast scrim off and Pinterest's own band there
 * see-through, with the clock and icons kept readable (#56, #59, #64).
 */
final class AmoledSystemBars {
    private AmoledSystemBars() {}

    /** status_bar_background's id, read by name the first time: -1 before that, 0 when this build has none. */
    static int statusStrip = -1;

    /** The windows whose system bars are looked after before each frame, each with what it changed. */
    private static final Map<View, SeeThrough> seeThrough = new WeakHashMap<>();

    /**
     * A window is starting. With Transparent gesture bar or Transparent status bar on, its system
     * bars are looked after from then on (#56, #59).
     */
    static void windowStarting(Window window, View root) {
        SeeThrough bars = seeThrough.get(root);
        // A window started again, back from another screen, is watched once. One that stopped
        // with both switches off is watched again when one is on.
        if ((bars == null || !bars.watching) && (UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_GESTURE_BAR)
                || UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_STATUS_BAR))) {
            if (bars == null) {
                bars = new SeeThrough(window, root);
                seeThrough.put(root, bars);
            }
            bars.watch(root);
            bars.apply();
        }
    }

    /** Whether this window's bars have been looked after since it started with a see-through switch on. */
    static boolean watched(View root) {
        return seeThrough.containsKey(root);
    }

    /** Every stopped see-through window watches its frames again. */
    static void wake() {
        for (Map.Entry<View, SeeThrough> window : seeThrough.entrySet()) {
            if (window.getKey() != null) window.getValue().watch(window.getKey());
        }
    }

    /**
     * One window's system bars while Transparent gesture bar or Transparent status bar is on. Before
     * each frame the bar's band in the window is clear on Android 14 and older (Android 15 and up
     * draw every window edge to edge and ignore the color), Android's contrast scrim is off, and the
     * band Pinterest draws there itself is see-through, keeping its color. Pinterest colors them
     * again as pages change, so its latest color is the one given back. Under the status bar the
     * clock and icons stay readable, light over a dark page and dark over a light one, and the
     * headers keep their top inset. Off or paused, each goes back as Pinterest last set it.
     *
     * <p>Once both switches are off and everything is back as Pinterest set it, the window's frames
     * stop being watched, since nothing is left to give back. A window started again with a switch
     * on, or a switch turned on again, has them watched again ({@link AmoledFrames#watchSwitches}).
     */
    @SuppressWarnings("deprecation") // The window's bar colors and light-icon flag are what Android 14 and older draw.
    private static final class SeeThrough implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<Window> window;
        private final WeakReference<View> root;
        /** Pinterest's latest color for each of the window's bands while it's cleared, null otherwise. */
        private Integer navColor, statusColor;
        /** Whether Android's contrast scrim behind each bar was turned off here. */
        private boolean navContrast, statusContrast;
        /** Pinterest's light-icon look under the status bar before it changed here, null while unchanged. */
        private Integer lightIcons;
        /** The status bar's light-icon look needs no change. Both looks are 0 or a positive flag. */
        private static final int UNCHANGED = -1;
        /** Pinterest's own bands made see-through, each with its alpha before. */
        private final Map<View, Float> navFaded = new WeakHashMap<>(), statusFaded = new WeakHashMap<>();
        /** Pinterest's band behind the gesture handle and its band under the clock, as last found in the window. */
        private final Found navBand = new Found(), statusBand = new Found();
        /** Whether the window's frames are watched. */
        boolean watching;

        SeeThrough(Window window, View root) {
            this.window = new WeakReference<>(window);
            this.root = new WeakReference<>(root);
        }

        /** Watches the window's frames from its next one, once however often it's asked. */
        void watch(View decor) {
            if (watching) return;
            watching = true;
            decor.getViewTreeObserver().addOnPreDrawListener(this);
            AmoledFrames.watchSwitches();
        }

        /**
         * The observer is the decor's own, read now: one taken as the window started is the decor's
         * stand-in from before it was attached, which Android empties into the window's on attach.
         */
        private void stop(View decor) {
            watching = false;
            if (decor == null) return;
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
        }

        @Override public boolean onPreDraw() {
            try {
                if (!apply()) stop(root.get());
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "see-through bars", failure);
            }
            return true;
        }

        /**
         * Looks after the window's bars for the switches as they stand. Answers whether either is on;
         * when neither is, everything changed here has been given back by this call.
         */
        boolean apply() {
            Window bars = window.get();
            View decor = root.get();
            if (bars == null || decor == null) return false;
            boolean ready = Utils.settingsReady();
            boolean navOn = ready && Settings.TRANSPARENT_GESTURE_BAR.get(), statusOn = ready && Settings.TRANSPARENT_STATUS_BAR.get();
            nav(bars, decor, navOn);
            status(bars, decor, statusOn);
            return navOn || statusOn;
        }

        private void nav(Window bars, View decor, boolean on) {
            if (on) {
                if (Build.VERSION.SDK_INT < 35) {
                    int color = bars.getNavigationBarColor();
                    if (color != Color.TRANSPARENT) {
                        navColor = color;
                        bars.setNavigationBarColor(Color.TRANSPARENT);
                    }
                }
                if (bars.isNavigationBarContrastEnforced()) {
                    navContrast = true;
                    bars.setNavigationBarContrastEnforced(false);
                }
                fade(navFaded, navBand.in(decor, AmoledStrip.stripId(decor)));
                return;
            }
            if (navColor != null) {
                if (bars.getNavigationBarColor() == Color.TRANSPARENT) bars.setNavigationBarColor(navColor);
                navColor = null;
            }
            if (navContrast) {
                navContrast = false;
                bars.setNavigationBarContrastEnforced(true);
            }
            unfade(navFaded);
        }

        private void status(Window bars, View decor, boolean on) {
            if (on) {
                if (Build.VERSION.SDK_INT < 35) {
                    int color = bars.getStatusBarColor();
                    if (color != Color.TRANSPARENT) {
                        statusColor = color;
                        bars.setStatusBarColor(Color.TRANSPARENT);
                    }
                }
                if (bars.isStatusBarContrastEnforced()) {
                    statusContrast = true;
                    bars.setStatusBarContrastEnforced(false);
                }
                if (statusStrip < 0) statusStrip = AmoledPaint.id(decor, "status_bar_background");
                fade(statusFaded, statusBand.in(decor, statusStrip));
                icons(bars, decor, true);
                return;
            }
            if (statusColor != null) {
                if (bars.getStatusBarColor() == Color.TRANSPARENT) bars.setStatusBarColor(statusColor);
                statusColor = null;
            }
            if (statusContrast) {
                statusContrast = false;
                bars.setStatusBarContrastEnforced(true);
            }
            unfade(statusFaded);
            if (lightIcons != null) icons(bars, decor, false);
        }

        /**
         * The clock and icons light over a dark page and dark over a light one, or Pinterest's look back.
         * Android 11 and up keep the look on the insets controller, Android 10 in the decor's flag. The
         * controller's calls sit right under their own SDK check: a check kept in a boolean proves nothing
         * to the device build's host-reference verifier, which refused them on minSdk 29.
         */
        private void icons(Window bars, View decor, boolean on) {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = bars.getInsetsController();
                if (controller == null) return;
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                int want = lookWanted(controller.getSystemBarsAppearance() & light, light, decor, on);
                if (want != UNCHANGED) controller.setSystemBarsAppearance(want, light);
                return;
            }
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            int want = lookWanted(decor.getSystemUiVisibility() & light, light, decor, on);
            if (want != UNCHANGED) decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~light) | want);
        }

        /**
         * The light-icon bit to give the status bar, from the bit it has now, or UNCHANGED. Turning on
         * keeps Pinterest's latest look to give back, and turning off hands that look back once.
         */
        private int lookWanted(int now, int light, View decor, boolean on) {
            int want;
            if (on) {
                want = AmoledPaint.night(decor) ? 0 : light;
                if (now == want) return UNCHANGED;
                lightIcons = now;
            } else {
                want = lightIcons;
                lightIcons = null;
                if (now == want) return UNCHANGED;
            }
            return want;
        }

        private static void fade(Map<View, Float> faded, View band) {
            if (band == null) return;
            if (!faded.containsKey(band)) faded.put(band, band.getAlpha());
            if (band.getAlpha() != 0f) band.setAlpha(0f);
        }

        private static void unfade(Map<View, Float> faded) {
            if (faded.isEmpty()) return;
            for (Map.Entry<View, Float> entry : faded.entrySet()) {
                View band = entry.getKey();
                if (band != null && band.getAlpha() == 0f) band.setAlpha(entry.getValue());
            }
            faded.clear();
        }
    }

    /**
     * A view found by its id under a window's root, kept while it stays in a window with that id, so
     * a frame doesn't search the whole window for it. A view that left is looked for again.
     */
    private static final class Found {
        private WeakReference<View> view = new WeakReference<>(null);

        View in(View root, int id) {
            View known = view.get();
            if (known != null && known.isAttachedToWindow() && known.getId() == id) return known;
            View found = id == 0 ? null : root.findViewById(id);
            if (found != known) view = new WeakReference<>(found);
            return found;
        }
    }
}
