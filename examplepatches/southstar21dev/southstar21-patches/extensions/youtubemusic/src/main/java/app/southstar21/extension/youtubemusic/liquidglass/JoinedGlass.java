package app.southstar21.extension.youtubemusic.liquidglass;

import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.View;
import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.GooPath;

/**
 * A shape of Jelly mode's that {@link LiquidGlassDrawable} draws in place of its pill while it
 * moves: the docked player coming out of the tab bar ({@link DockJelly}), and the song bar under a
 * finger ({@link SongJelly}).
 */
abstract class JoinedGlass {
    final Goo goo = new Goo();
    final GooPath path = new GooPath();
    /** Around the shape, in the glass's host's coordinates. */
    final RectF bounds = new RectF();
    /** Above this the glass is the song bar's, below it the tab bar's, px. */
    float seam;
    /** Each one's glass from top to bottom, px: the same for both while they're one piece. */
    float barTop, barBottom, songTop, songBottom;

    /** Whether it moves: at rest the pill is drawn as ever. */
    abstract boolean active();

    /** Works out the shape around {@code pill}; false while there's nothing but the pill. */
    abstract boolean shape(View host, RectF pill);

    /** Ends at once, wherever it was. */
    abstract void stop();

    /** Leaves out of what's drawn next what mustn't be covered. */
    void clip(Canvas canvas) {
    }

    /** Takes {@link #goo}'s outline. */
    final boolean trace(float density) {
        return path.trace(goo, 0f, 4f * density);
    }
}
