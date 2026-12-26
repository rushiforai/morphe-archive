/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * The strip Pinterest draws behind the gesture handle, and the window's own navigation bar band
 * drawn over it, for {@link AmoledBlack}. Black gesture strip in dark mode, or a black sheet on
 * show, wants both black; Transparent gesture bar wins over both. Each band painted black once has
 * a keeper that turns it black again before a frame Pinterest colored it for, while anything could
 * still want it black.
 */
final class AmoledStrip {
    private AmoledStrip() {}

    /** navigation_bar_background's id, read by name the first time: -1 before that, 0 when this build has none. */
    static int gestureStrip = -1;

    /**
     * The strips and window bands painted black at least once, each with the keeper that watches it
     * before every frame while anything could still want it black.
     */
    private static final Map<View, Keeper> kept = new WeakHashMap<>();
    /** The gesture strip found under each window's root view. */
    private static final Map<View, WeakReference<View>> strips = new WeakHashMap<>();
    /** How many bar draws found no strip under each root view so far. */
    private static final Map<View, Integer> misses = new WeakHashMap<>();
    /** Bar draws that look for a strip Pinterest may add after the bar's first draw, before a window counts as having none. */
    private static final int SEARCHES = 8;
    /** Main screens whose bands are watched until their bar draws, so each gets one listener. */
    private static final Map<View, Boolean> starting = new WeakHashMap<>();

    /**
     * Pinterest's main screen is starting. In dark mode with Black gesture strip on and no bar in
     * its window yet, its bands turn black before each frame until the bar draws or the hold runs out.
     */
    static void bandsStarting(View root) {
        if (starting.containsKey(root) || AmoledBottomBar.barIn(root)) return;
        if (!UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_GESTURE_STRIP) || !blackStrip() || !AmoledPaint.night(root)) return;
        starting.put(root, Boolean.TRUE);
        root.getViewTreeObserver().addOnPreDrawListener(new StartBand(root));
    }

    /**
     * Before each frame of a starting main screen: its bands black until the bar's draws take them
     * over. Each band painted here is kept black by its own keeper from then on, as the bar's are.
     */
    private static final class StartBand implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> root;
        private final long until = SystemClock.uptimeMillis() + AmoledBlack.START_HOLD_MS;

        StartBand(View root) {
            this.root = new WeakReference<>(root);
        }

        @Override public boolean onPreDraw() {
            View window = root.get();
            try {
                if (window == null) return true;
                if (AmoledBottomBar.barIn(window) || SystemClock.uptimeMillis() > until
                        || !UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_GESTURE_STRIP) || !blackStrip()) {
                    done(window);
                    return true;
                }
                paintBand(window.findViewById(android.R.id.navigationBarBackground), true, "Window navigation bar");
                paintBand(stripIn(window), true, "Gesture strip");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "main screen start", failure);
                if (window != null) done(window);
            }
            return true;
        }

        private void done(View window) {
            window.getViewTreeObserver().removeOnPreDrawListener(this);
            starting.remove(window);
        }
    }

    /**
     * The strip, black or back to its page's color, and the window's own navigation bar band with
     * it. Seen on a Galaxy S25 with three-button navigation: Pinterest also gives the window's
     * navigation bar its page's gray, and the window draws that band over the strip, so a black
     * strip still ended in a gray band. Pinterest colors both again as pages and sheets change, so
     * each band painted black once is checked before every frame from then on.
     */
    static void paintStrip(View strip, boolean black) {
        if (strip == null) return;
        paintBand(strip, black, "Gesture strip");
        paintBand(strip.getRootView().findViewById(android.R.id.navigationBarBackground), black, "Window navigation bar");
    }

    private static void paintBand(View band, boolean black, String what) {
        if (band == null) return;
        if (!black) {
            AmoledLaunch.uncover(band);
            AmoledPaint.paint(band, false);
            return;
        }
        String was = colorOf(band);
        // Under the launch logo the band takes the logo's frame color, and its keeper paints it once the logo leaves.
        boolean waits = AmoledLaunch.launchScreenUp(band);
        if (waits) {
            AmoledLaunch.underLaunch(band, true);
        } else {
            AmoledLaunch.uncover(band);
            AmoledPaint.paint(band, true);
        }
        Keeper keeper = kept.get(band);
        if (keeper == null) {
            Logger.printDebug(() -> what + " " + was + (waits ? " waits for the launch logo to leave" : " painted black"));
            keeper = new Keeper(band, what);
            kept.put(band, keeper);
        }
        keeper.watch(band);
    }

    /**
     * Before each frame: a band Pinterest colored again turns black while Black gesture strip or a
     * black sheet still wants it, and a band nothing wants black any more gets its color back. A
     * keeper stops once its band is gone, or once neither Black gesture
     * strip nor a black sheet in the band's window, shown or not, could want it black. The band
     * painted black again, or one of the switches changing ({@link AmoledFrames#watchSwitches}),
     * starts it again.
     */
    private static final class Keeper implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> band;
        private final String what;
        private boolean noted;
        /** Whether the band's frames are watched. */
        private boolean watching;
        /**
         * The observer this keeper is on, held weakly so the keeper, kept in a static map, holds
         * nothing of the window. Read again while the band is in a window, since Android empties a
         * view's stand-in observer into its window's as it's attached.
         */
        private WeakReference<ViewTreeObserver> observer = new WeakReference<>(null);

        Keeper(View band, String what) {
            this.band = new WeakReference<>(band);
            this.what = what;
        }

        /** Watches the band's frames from the next one, once however often it's asked. */
        void watch(View view) {
            if (watching) return;
            watching = true;
            ViewTreeObserver now = view.getViewTreeObserver();
            observer = new WeakReference<>(now);
            now.addOnPreDrawListener(this);
            AmoledFrames.watchSwitches();
        }

        private void stop(View view) {
            watching = false;
            ViewTreeObserver known = observer.get();
            if (known != null && known.isAlive()) known.removeOnPreDrawListener(this);
            ViewTreeObserver now = view == null ? null : view.getViewTreeObserver();
            if (now != null && now != known && now.isAlive()) now.removeOnPreDrawListener(this);
        }

        @Override public boolean onPreDraw() {
            try {
                View view = band.get();
                if (view == null) {
                    stop(null);
                    return true;
                }
                if (view.isAttachedToWindow() && observer.get() != view.getViewTreeObserver()) {
                    observer = new WeakReference<>(view.getViewTreeObserver());
                }
                if (AmoledLaunch.launchScreenUp(view)) {
                    AmoledLaunch.underLaunch(view, stripWanted(view.getRootView(), null));
                    return true;
                }
                AmoledLaunch.uncover(view);
                View root = view.getRootView();
                if (!stripWanted(root, null)) {
                    // A sheet Pinterest hides in its window has no leaving and no layout pass to give the color back (#56).
                    AmoledPaint.paint(view, false);
                    if (!stripHeld(root)) stop(view);
                    return true;
                }
                if (showsBlack(view)) return true;
                if (!noted) {
                    noted = true;
                    String was = colorOf(view);
                    Logger.printDebug(() -> what + " colored " + was + " again by Pinterest, painted black");
                }
                AmoledPaint.paint(view, true);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "gesture strip", failure);
            }
            return true;
        }
    }

    /** Every stopped keeper watches its band's frames again. */
    static void wake() {
        for (Map.Entry<View, Keeper> band : kept.entrySet()) {
            if (band.getKey() != null) band.getValue().watch(band.getKey());
        }
    }

    /** Whether the strip shows black now, or carries a background this class never paints. */
    private static boolean showsBlack(View strip) {
        ColorStateList tint = strip.getBackgroundTintList();
        if (tint != null) return AmoledPaint.isBlack(tint);
        Drawable fill = strip.getBackground();
        return !(fill instanceof ColorDrawable) || ((ColorDrawable) fill).getColor() == Color.BLACK;
    }

    private static String colorOf(View strip) {
        Drawable fill = strip.getBackground();
        return fill instanceof ColorDrawable ? "#" + Integer.toHexString(((ColorDrawable) fill).getColor()) : String.valueOf(fill);
    }

    static View stripIn(View root) {
        int strip = stripId(root);
        return strip == 0 ? null : root.findViewById(strip);
    }

    /** navigation_bar_background's id, read by name the first time. */
    static int stripId(View root) {
        if (gestureStrip < 0) gestureStrip = AmoledPaint.id(root, "navigation_bar_background");
        return gestureStrip;
    }

    /**
     * The strip Pinterest draws behind the gesture handle in the bar's window, kept once found. A
     * window that shows none on the bar's first draws is searched again on its next few, then counts
     * as having none.
     */
    static View gestureStrip(View bar) {
        View root = bar.getRootView();
        WeakReference<View> found = strips.get(root);
        View known = found == null ? null : found.get();
        if (known != null) return known;
        Integer missed = misses.get(root);
        if (missed != null && missed >= SEARCHES) return null;
        View strip = stripIn(root);
        if (strip != null) {
            strips.put(root, new WeakReference<>(strip));
            misses.remove(root);
        } else {
            misses.put(root, missed == null ? 1 : missed + 1);
        }
        return strip;
    }

    /**
     * Whether the strip in this window is wanted black: Black gesture strip in dark mode, or a black
     * sheet other than [except] on show. A black bar alone doesn't count, so with only Black bottom
     * bar on the strip keeps Pinterest's color under the black tabs (#56). Transparent gesture bar
     * wins over both: a black sheet painted the strip on Android 11 with it on, so the page had no
     * room to show through (#59).
     */
    static boolean stripWanted(View root, View except) {
        if (seeThroughNav()) return false;
        return (Utils.settingsReady() && blackStrip() && AmoledPaint.night(root)) || AmoledSheets.blackShown(root, except);
    }

    /**
     * Whether anything could still want the strip in this window black: Black gesture strip in dark
     * mode, or a black sheet in the window, on show or not. Transparent gesture bar wins over both,
     * as it does for {@link #stripWanted}.
     */
    private static boolean stripHeld(View root) {
        if (seeThroughNav()) return false;
        if (Utils.settingsReady() && blackStrip() && AmoledPaint.night(root)) return true;
        return AmoledSheets.blackIn(root);
    }

    /** Transparent gesture bar on and running: the page shows through behind the gesture handle. */
    static boolean seeThroughNav() {
        return Utils.settingsReady() && Settings.TRANSPARENT_GESTURE_BAR.get();
    }

    /**
     * Black gesture strip on, and Transparent gesture bar off: with both on, the page showing
     * through behind the gesture handle wins and nothing is painted over it.
     */
    private static boolean blackStrip() {
        return Settings.BLACK_GESTURE_STRIP.get() && !Settings.TRANSPARENT_GESTURE_BAR.get();
    }
}
