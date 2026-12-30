package app.southstar21.extension.youtubemusic.player;

import android.graphics.Color;
import android.graphics.Paint;

import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: the color of the part of the song that has played, on the player's seek bar, on the
 * mini player's line and on the Liquid Glass mini player's ring.
 */
public final class SeekBarColor {
    /** The choices, in the menu's order. */
    public static final String[] NAMES = {"Default", "Red", "Orange", "Green", "Blue", "Purple", "Custom"};
    private static final int[] COLORS = {0, SystemColors.RED_LIGHT, SystemColors.ORANGE_LIGHT, SystemColors.GREEN_LIGHT,
            SystemColors.INSTAGRAM_BLUE, SystemColors.PURPLE_LIGHT, 0};
    public static final int CUSTOM = NAMES.length - 1;

    private SeekBarColor() {
    }

    /** A choice's color, or {@code own} for YouTube Music's. */
    public static int color(int choice, int own) {
        if (choice == CUSTOM) return Color.HSVToColor(new float[]{Settings.seekBarHue(), 0.8f, 1f});
        return choice > 0 && choice < CUSTOM ? COLORS[choice] : own;
    }

    /** The chosen color, or {@code own}. */
    public static int or(int own) {
        return PlayerTweaksPatch.isIncluded() ? color(Settings.seekBarColor(), own) : own;
    }

    /**
     * Called by the patch in place of the paint's setColor, for the played part and the handle.
     * YouTube Music sets them each time the bar moves, so a new choice shows at the next second.
     */
    public static void paint(Paint paint, int own) {
        int color = own;
        try {
            color = or(own);
            // Its gradient would be drawn instead of the color.
            if (color != own) paint.setShader(null);
        } catch (Throwable ignored) {
            // YouTube Music's own then.
        }
        paint.setColor(color);
    }
}
