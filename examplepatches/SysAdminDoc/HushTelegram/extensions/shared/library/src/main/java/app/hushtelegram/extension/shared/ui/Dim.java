/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from MorpheApp/morphe-patches (GPL-3.0), by way of
 * icysymmetra/tiktok-patches-for-morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Imported carrying no notice of its own. Morphe hard forked ReVanced, so parts of
 * this file may originate there.
 */
package app.hushtelegram.extension.shared.ui;

import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.TypedValue;

/**
 * Utility class for converting design units (dp) and screen percentages to pixels.
 */
public final class Dim {
    private Dim() {} // Prevent instantiation.

    private static final DisplayMetrics METRICS = Resources.getSystem().getDisplayMetrics();

    /** The widest a dialog gets, in dp, so its lines stay readable on a tablet or an unfolded phone. */
    private static final int WIDEST_DIALOG = 560;

    // DP constants (density-independent pixels).
    public static final int dp1  = dp(1);
    public static final int dp2  = dp(2);
    public static final int dp4  = dp(4);
    public static final int dp6  = dp(6);
    public static final int dp7  = dp(7);
    public static final int dp8  = dp(8);
    public static final int dp10 = dp(10);
    public static final int dp12 = dp(12);
    public static final int dp16 = dp(16);
    public static final int dp20 = dp(20);
    public static final int dp24 = dp(24);
    public static final int dp28 = dp(28);
    public static final int dp32 = dp(32);
    public static final int dp36 = dp(36);
    public static final int dp40 = dp(40);
    public static final int dp48 = dp(48);

    /**
     * Converts dp (density-independent pixels) to actual device pixels.
     * Uses Android's official TypedValue.applyDimension() for accurate rounding.
     *
     * @param dp The dp value to convert (supports float, e.g. 1.2f).
     * @return The equivalent pixel value as int.
     */
    public static int dp(float dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, METRICS);
    }

    /**
     * Converts a percentage of the screen height to pixels.
     *
     * @param percent The percentage (0–100).
     * @return The pixel value corresponding to the percentage of screen height.
     */
    public static int pctHeight(int percent) {
        return (screen().heightPixels * percent) / 100;
    }

    /**
     * Converts a percentage of the screen width to pixels.
     *
     * @param percent The percentage (0–100).
     * @return The pixel value corresponding to the percentage of screen width.
     */
    public static int pctWidth(int percent) {
        return (screen().widthPixels * percent) / 100;
    }

    /**
     * Converts a percentage of the screen's portrait width (min side) to pixels, up to 560dp.
     *
     * @param percent The percentage (0–100).
     * @return The pixel value.
     */
    public static int pctPortraitWidth(int percent) {
        final DisplayMetrics screen = screen();
        final int portraitWidth = Math.min(screen.widthPixels, screen.heightPixels);
        return Math.min((int) (portraitWidth * (percent / 100.0f)), dp(WIDEST_DIALOG));
    }

    /** The screen as it is now: turning or unfolding a phone changes it while the app runs. */
    private static DisplayMetrics screen() {
        return Resources.getSystem().getDisplayMetrics();
    }

    /**
     * Creates an array of corner radii for a rounded rectangle.
     * All corners use the same radius.
     *
     * @param dp radius in density-independent pixels
     * @return array of 8 floats: [top-left-x, top-left-y, top-right-x, top-right-y, ...]
     */
    public static float[] roundedCorners(float dp) {
        final float r = dp(dp);
        return new float[]{r, r, r, r, r, r, r, r};
    }
}