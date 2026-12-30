package app.southstar21.extension.youtubemusic.liquidglass;

import static app.southstar21.extension.shared.liquidglass.Melt.LET;
import static app.southstar21.extension.shared.liquidglass.Melt.clamp;
import static app.southstar21.extension.shared.liquidglass.Melt.lerp;
import static app.southstar21.extension.shared.liquidglass.Melt.ramp;
import static app.southstar21.extension.shared.liquidglass.Melt.smooth;
import static app.southstar21.extension.shared.liquidglass.Melt.thin;

import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Melt;

/**
 * How the docked player comes out of the tab bar in Jelly mode, and melts back into it: the round
 * cover out of its right end, the song bar out of its top. Numbers only; {@link DockJelly} draws
 * it. Both are 0 while part of the bar and 1 in their places.
 */
final class DockMelt {
    /** The song bar comes after the cover by this much, and the cover leaves after it, seconds. */
    private static final float SONG_BAR_AFTER = 0.05f, COVER_AFTER = 0.04f;
    /** How much of the way they've made when they let go: the gap they part over is a small one. */
    private static final float GONE = 0.97f;

    final Melt cover = new Melt(), songBar = new Melt();
    /** Seconds since it last changed direction. */
    private float since = 10f;
    private boolean out;

    /** Where it should be: out of the bar while a player is there. */
    void go(boolean out) {
        if (this.out == out) return;
        this.out = out;
        since = 0f;
    }

    void snap(boolean out) {
        this.out = out;
        since = 10f;
        cover.spring.snap(out ? 1f : 0f);
        songBar.spring.snap(out ? 1f : 0f);
    }

    /**
     * The open player closes: only the song bar melts, as far out as {@code limit} for where the
     * page is. The cover comes back from the open player, not out of the bar.
     */
    void follow(float limit, float dt) {
        out = true;
        since = 10f;
        cover.spring.snap(1f);
        songBar.trail(limit, dt);
    }

    boolean isOut() {
        return out;
    }

    /** Moves on. True while there's more to come. */
    boolean step(float dt) {
        since = Math.min(10f, since + dt);
        if (out || since >= COVER_AFTER) cover.spring.target = out ? 1f : 0f;
        if (!out || since >= SONG_BAR_AFTER) songBar.spring.target = out ? 1f : 0f;
        cover.step(dt);
        songBar.step(dt);
        return moving();
    }

    boolean moving() {
        return since < SONG_BAR_AFTER || !cover.spring.isAtRest() || !songBar.spring.isAtRest();
    }

    /** How much of its way the bar's end has made to clear the cover. */
    float room() {
        return Melt.way(cover.value(), GONE);
    }

    /** The cover's size over its size at rest: it sets off as tall as the bar. */
    float coverScale() {
        return lerp(64f / 56f, 1f, smooth(cover.value() / LET));
    }

    /** How much of the album art shows, and of the ring around it. */
    float artAlpha() {
        return ramp(cover.value(), 0.42f, 0.8f);
    }

    float ringAlpha() {
        return artAlpha() * ramp(cover.value(), 0.78f, 0.96f);
    }

    /** How far up the song bar is: 0 in the bar and 1 in its place. */
    float rise() {
        // Clear of the bar early on: the neck between them is all that still holds then.
        float p = songBar.value(), left = 1f - clamp(p / 0.6f, 0f, 1f);
        return p < LET ? GONE * (1f - left * left) : Melt.way(p, GONE);
    }

    float textAlpha() {
        return ramp(songBar.value(), 0.6f, 0.88f);
    }

    boolean joined() {
        return cover.value() > 0.06f && thin(cover.value(), 0.2f) >= Melt.PARTED
                || songBar.value() > 0.06f && thin(songBar.value(), 0.2f) >= Melt.PARTED;
    }

    /** The song bar's box as it is now: left, top, right and bottom, px. */
    final float[] song = new float[4];

    /**
     * Fills {@code goo} with the bar and what's in or out of it.
     *
     * @param left,right the bar's ends as laid out now, px; {@code top} and {@code bottom} its edges
     * @param coverCx    the cover's middle in its place, px; negative without a cover
     * @param songLeft   the song bar in its place, px, with its middle at {@code songCy} and
     *                   {@code songHeight} tall
     * @param flat       how much the two bars' ends are squared off (see {@link Goo#flat})
     */
    void shapes(Goo goo, float left, float top, float right, float bottom, float coverCx, float coverSize,
                float songLeft, float songRight, float songCy, float songHeight, float flat, float dp) {
        goo.clear();
        float cy = (top + bottom) / 2f, half = (bottom - top) / 2f;
        goo.add((left + right) / 2f, cy, (right - left) / 2f, half, 0f, 0f);
        goo.squared(flat);
        float u = songBar.value();
        float width = (songRight - songLeft) * lerp(0.78f, 1f, smooth(u / LET));
        float height = lerp(songHeight * JellyFeel.Melting.STARTS_AT, songHeight, clamp(u / LET, 0f, 1f));
        // Behind the bar to begin with, all of it.
        float sx = lerp((left + right) / 2f, (songLeft + songRight) / 2f, smooth(u / LET));
        float sy = cy + (songCy - cy) * rise();
        song[0] = sx - width / 2f;
        song[1] = sy - height / 2f;
        song[2] = sx + width / 2f;
        song[3] = sy + height / 2f;
        if (u > 0.02f) {
            float q = thin(u, 0.2f);
            goo.add(sx, sy, width / 2f, height / 2f, JellyFeel.Melting.FLOW * dp * clamp(u / 0.15f, 0f, 1f) * clamp(q / 0.3f, 0f, 1f), 0f);
            goo.squared(flat);
            Melt.neck(goo, song[3], top, (left + right) / 2f, q, 200f * dp, JellyFeel.Melting.WIDE_WAIST * dp, 15f * dp,
                    JellyFeel.Melting.FLOW * dp, 0.5f, true, 0f);
        }
        float p = cover.value();
        if (coverCx >= 0f && p > 0.02f) {
            float q = thin(p, 0.2f), r = coverSize / 2f * coverScale(), cx = coverCx;
            goo.add(cx, cy, r, r, JellyFeel.Melting.FLOW * dp * clamp(p / 0.15f, 0f, 1f) * clamp(q / 0.3f, 0f, 1f), 0f);
            Melt.neck(goo, Math.min(right, cx - r + 14f * dp), cx - r, cy, q, 50f * dp, JellyFeel.Melting.WAIST * dp, 15f * dp,
                    JellyFeel.Melting.FLOW * dp, 0.5f, false, 0f);
        }
    }
}
