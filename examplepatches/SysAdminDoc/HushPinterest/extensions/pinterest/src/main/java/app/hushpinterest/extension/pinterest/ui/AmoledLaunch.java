/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Pinterest's launch screen, which {@link AmoledBlack}'s bands and bar wait out. Under Pinterest's
 * launch logo the bands take the color of the logo's frame, so no line crosses the launch screen,
 * and a black bar stays out of sight until the logo leaves (#48).
 */
final class AmoledLaunch {
    private AmoledLaunch() {}

    // Pinterest's ids, read by name the first time: -1 before that, 0 when this build has none.
    static int launchLogo = -1;
    static int launchIcon = -1;

    /**
     * How long Pinterest's launch logo holds a window's bands at Pinterest's color once it shows, and
     * how long after a window's first band paint a logo can still turn up. Pinterest animates the logo
     * away in about half a second; these keep one it never hides from holding the bands for good.
     */
    static final long LAUNCH_HOLD_MS = 3000;
    static final long LAUNCH_WATCH_MS = 10000;
    /** Each window's launch logo, looked for until it has come and gone or the watch runs out. */
    private static final Map<View, Launch> launches = new WeakHashMap<>();

    /**
     * Whether a launch screen still covers this band's window. On a cold start Android hands its
     * launch screen to the main screen, then Pinterest shows its own logo and animates it away in a
     * frame of the launch screen's color. The strip and the window's band draw over that frame, so a
     * black band showed as a black line across the bottom of the launch screen, and one in
     * Pinterest's gray as a gray line (#48, 14.45.0 and 14.46.0). The launch lasts until Pinterest's
     * logo has come and gone: the moment between Android's screen and Pinterest's logo ended it.
     */
    static boolean launchScreenUp(View band) {
        View root = band.getRootView();
        Launch launch = launches.get(root);
        if (launch == null) {
            launch = new Launch(root);
            launches.put(root, launch);
        }
        return launch.up(root);
    }

    /** One window's launch: up while a launch screen shows, then over for good once Pinterest's logo leaves or the hold runs out. */
    private static final class Launch {
        private final WeakReference<View> logo;
        private final long watchUntil = SystemClock.uptimeMillis() + LAUNCH_WATCH_MS;
        private long holdUntil;
        /** Whether Android's own launch screen was seen in the window. */
        private boolean androidShown;
        private boolean over;

        Launch(View root) {
            if (launchLogo < 0) launchLogo = AmoledPaint.id(root, "splash_screen_animation_container");
            logo = new WeakReference<>(launchLogo == 0 ? null : root.findViewById(launchLogo));
        }

        boolean up(View root) {
            if (over) return false;
            long now = SystemClock.uptimeMillis();
            if (ownShows()) {
                if (holdUntil == 0) holdUntil = now + LAUNCH_HOLD_MS;
                if (now > holdUntil) over = true;
                return !over;
            }
            if (androidShows(root)) {
                androidShown = true;
                if (now > watchUntil) over = true;
                return !over;
            }
            // Past the launch: Pinterest's logo came and went, Android's screen left a window with no
            // logo of Pinterest's to follow, or nothing turned up in time.
            if (holdUntil != 0 || (androidShown && logo.get() == null) || now > watchUntil) over = true;
            return false;
        }

        /** The color of the frame Pinterest's logo shows on, while it shows, or 0 when that isn't a plain solid color. */
        int cover() {
            View own = logo.get();
            if (!ownShows()) return 0;
            Drawable frame = own.getBackground();
            if (!(frame instanceof ColorDrawable)) return 0;
            int color = ((ColorDrawable) frame).getColor();
            return AmoledPaint.opaque(color) ? color : 0;
        }

        private boolean ownShows() {
            View own = logo.get();
            return own != null && own.isAttachedToWindow() && AmoledPaint.visible(own);
        }

        private static boolean androidShows(View root) {
            if (!(root instanceof ViewGroup)) return false;
            ViewGroup decor = (ViewGroup) root;
            for (int i = 0; i < decor.getChildCount(); i++) {
                View child = decor.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE && launchScreen(child)) return true;
            }
            return false;
        }
    }

    /** Each band given the launch frame's color: the color it was given, then the one it had before. */
    private static final Map<ColorDrawable, int[]> covers = new WeakHashMap<>();

    /**
     * A band under a launch screen. Black wanted, it takes the color of the frame Pinterest's logo
     * shows on, so no line crosses the launch screen. Otherwise, or under Android's own screen, it
     * keeps Pinterest's color.
     */
    static void underLaunch(View band, boolean wanted) {
        Launch launch = wanted ? launches.get(band.getRootView()) : null;
        int color = launch == null ? 0 : launch.cover();
        if (color == 0) uncover(band);
        AmoledPaint.paint(band, false);
        if (color != 0) cover(band, color);
    }

    private static void cover(View band, int color) {
        if (!(band.getBackground() instanceof ColorDrawable)) return;
        ColorDrawable fill = (ColorDrawable) band.getBackground();
        if (fill.getColor() == color) return;
        fill.mutate();
        covers.put(fill, new int[] {color, fill.getColor()});
        fill.setColor(color);
    }

    /** The band's own color back, unless Pinterest colored it since. */
    static void uncover(View band) {
        if (covers.isEmpty() || !(band.getBackground() instanceof ColorDrawable)) return;
        ColorDrawable fill = (ColorDrawable) band.getBackground();
        int[] covered = covers.remove(fill);
        if (covered != null && fill.getColor() == covered[0]) fill.setColor(covered[1]);
    }

    /** Android's launch screen in the window: its own view on Android 12 and up, androidx's on older versions. */
    private static boolean launchScreen(View view) {
        if ("SplashScreenView".equals(view.getClass().getSimpleName())) return true;
        if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() != 1) return false;
        if (launchIcon < 0) launchIcon = AmoledPaint.id(view, "splashscreen_icon_view");
        View only = ((ViewGroup) view).getChildAt(0);
        return launchIcon != 0 && only != null && only.getId() == launchIcon;
    }
}
