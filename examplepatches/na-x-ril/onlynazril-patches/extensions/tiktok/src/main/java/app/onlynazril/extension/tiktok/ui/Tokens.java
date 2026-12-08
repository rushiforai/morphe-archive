package app.onlynazril.extension.tiktok.ui;

import android.content.Context;
import android.util.TypedValue;

/**
 * One source of truth for the screen's look. Monochrome AMOLED: a pure black canvas, structure
 * only from hairlines and spacing, a single light accent, no cards or gradients.
 * <p>
 * Nothing here is borrowed from the app's theme, so the screen never inherits a color, a shape
 * or a type scale from TikTok.
 */
public final class Tokens {
    public static final int BACKGROUND = 0xFF000000;
    public static final int SURFACE = 0xFF0B0B0B;
    public static final int SURFACE_PRESSED = 0xFF191919;
    public static final int HAIRLINE = 0xFF1C1C1C;

    /** The prompt's own panel, one step lighter than the rows it sits above. */
    public static final int PANEL = BACKGROUND;

    /**
     * The selected choice's fill and outline. Translucent on purpose: the AMOLED pass rewrites
     * opaque dark constants, and a selected row must stay visible under it.
     */
    public static final int CHOICE_SELECTED = 0x1FFFFFFF;
    public static final int CHOICE_SELECTED_BORDER = 0x66FFFFFF;

    public static final int BG_WHITE = 0xFFFFFFFF;
    public static final int TEXT_ON_LIGHT = 0xFF121212;
    public static final int RIPPLE_DARK  = 0x26000000;

    public static final int TEXT_PRIMARY = 0xFFF5F5F5;
    public static final int TEXT_SECONDARY = 0xFF9A9A9A;
    public static final int TEXT_WARNING = 0xFFFFB74D;
    public static final int TEXT_DISABLED = 0xFF5A5A5A;
    public static final int TEXT_DANGER = 0xFFFF5252;

    public static final int BORDER_DANGER = 0x55FF5252;
    public static final int RIPPLE_ERROR  = 0x4DFF5252;

    public static final int ACCENT = 0xFFFFFFFF;
    public static final int TRACK_ON = 0xFFFFFFFF;
    public static final int TRACK_OFF = 0xFF2A2A2A;
    public static final int THUMB_ON = 0xFF000000;
    public static final int THUMB_OFF = 0xFF8A8A8A;

    /** A control that is still shown but cannot be changed (master switch off). */
    public static final int TRACK_DISABLED = 0xFF161616;
    public static final int THUMB_DISABLED = 0xFF3F3F3F;

    /** 4dp scale: 1..8 avoid invented sizes that never line up with each other. */
    public static final int SPACE_1 = 4;
    public static final int SPACE_2 = 8;
    public static final int SPACE_3 = 12;
    public static final int SPACE_4 = 16;
    public static final int SPACE_6 = 24;
    public static final int SPACE_8 = 32;
    public static final int SPACE_12 = 48;

    public static final float SUBTITLE_SP = 14f;
    public static final float SECTION_SP = 13f;
    public static final float ROW_TITLE_SP = 18f;
    public static final float ROW_SUMMARY_SP = 13f;
    /** A control's own label: one step up from a row summary, one below a row title. */
    public static final float ACTION_SP = 16f;
    /**
     * A dialog's title. It has to stay below the screen's own title, so raising this one raises
     * that one with it: 23 above 22 would have made a dialog louder than the page it covers.
     */
    public static final float PANEL_TITLE_SP = 23f;
    public static final float PAGE_TITLE_SP = 24f;

    /**
     * The corner radius of a dialog panel.
     */
    public static final float PANEL_RADIUS_DP = 32f;

    /**
     * The corner radius of a button. A button is a capsule on purpose, and the value says so
     * instead of relying on a clamp: `GradientDrawable` limits a radius to half the height, so any
     * number at or above that draws the same shape. At the button's own height the capsule is the
     * intended look, while the panel around it keeps its {@link #PANEL_RADIUS_DP} corner.
     */
    public static final float ACTION_RADIUS_DP = 1000f;

    /**
     * The width every dialog panel uses: a fixed cap on a wide window, a fraction of it on a narrow
     * one. All six dialogs share it because they were three different widths before (320dp for
     * most, 360dp for the prompt, 320dp plus 40dp for the flag editor), which a user sees as panels
     * that change size from one row to the next.
     */
    public static final float PANEL_WIDTH_DP = 360f;
    public static final float PANEL_WIDTH_FRACTION = 0.9f;

    /**
     * Vertical padding inside a button. The 4dp scale would offer 8 or 12, and neither was right:
     * 12 read taller than the panel's spacing wanted, 8 put the label too close to the edge. This
     * is the one value held outside the scale, and it is held here rather than in a view so a
     * future change reaches every button at once.
     */
    public static final float ACTION_PAD_V_DP = 12f;

    private Tokens() {}

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static float dpFloat(Context context, float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics());
    }
}
