/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.youtube.patches.utils;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;

/**
 * The fill behind a row of the {@link LocalQueueSheet}.
 * <p>
 * On the stock sheet a row is opaque, in the color of the sheet. With glass menus on, that fill would cover the
 * frosted sheet and leave only its handle, header and bottom edge frosted. So a row has no fill of its own while it
 * rests and the frosted sheet shows through. A row that is swiped or dragged over the other rows is lifted: it takes
 * its opaque fill back, which hides the rows under it and the red delete layer behind it.
 */
final class QueueRowFill {
    /** Share of the text color that lifts the row being played off the rest of the list. */
    private static final float NOW_PLAYING_HIGHLIGHT = 0.08f;

    private final GradientDrawable content = new GradientDrawable();
    private final int liftedColor;
    private final int restingColor;

    /**
     * @param nowPlaying the row of the video that is playing, which is slightly lighter than the others
     * @param sheetColor the color of the sheet behind the rows
     * @param textColor  the color of the text of the sheet
     * @param glass      true while glass menus frost the sheet
     */
    static QueueRowFill create(boolean nowPlaying, int sheetColor, int textColor, boolean glass) {
        int opaque = nowPlaying ? blend(sheetColor, textColor, NOW_PLAYING_HIGHLIGHT) : sheetColor;
        int seeThrough = nowPlaying ? LocalQueueSheet.withAlpha(textColor, NOW_PLAYING_HIGHLIGHT) : Color.TRANSPARENT;
        return new QueueRowFill(opaque, glass ? seeThrough : opaque);
    }

    private QueueRowFill(int liftedColor, int restingColor) {
        this.liftedColor = liftedColor;
        this.restingColor = restingColor;
        content.setColor(restingColor);
    }

    /** The background of the row: this fill with a ripple of the given color over it. */
    RippleDrawable createBackground(int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    /** The row is swiped or dragged over other rows. */
    void lift() {
        content.setColor(liftedColor);
    }

    /** The row lies still in the list again. */
    void rest() {
        content.setColor(restingColor);
    }

    private static int blend(int base, int over, float amount) {
        return Color.rgb(
                Math.round(Color.red(base) * (1 - amount) + Color.red(over) * amount),
                Math.round(Color.green(base) * (1 - amount) + Color.green(over) * amount),
                Math.round(Color.blue(base) * (1 - amount) + Color.blue(over) * amount));
    }
}
