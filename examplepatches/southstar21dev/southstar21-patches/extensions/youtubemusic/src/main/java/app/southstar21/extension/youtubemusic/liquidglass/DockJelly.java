package app.southstar21.extension.youtubemusic.liquidglass;

import static app.southstar21.extension.shared.liquidglass.Melt.lerp;
import static app.southstar21.extension.shared.liquidglass.Melt.smooth;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.shared.liquidglass.Melt;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * The docked player in Jelly mode: {@link DockMelt}'s shapes in place of the tab bar's pill, drawn
 * by the bar's glass ({@link LiquidGlassDrawable}) as one while the cover and the song bar come out
 * of it or melt back. {@link LiquidGlassController} sets it off and steps it; {@link
 * MiniPlayerGlass} moves the album art and the song bar's words along. At rest none of it draws.
 */
final class DockJelly extends JoinedGlass {
    private final float density;
    private final DockMelt melt = new DockMelt();
    private boolean active;

    /** The hole the album art shows through, already sharp in the frosted drop. */
    private final Path hole = new Path();
    private boolean holed;
    private final int[] at = new int[2];

    DockJelly(float density) {
        this.density = density;
    }

    /** The player comes or goes; false to have it done as without Jelly mode. */
    boolean go(boolean out, Context context) {
        if (active && !tied && melt.isOut() == out) return true;
        if (!Jelly.allowed(context, Settings.jellyMode())) {
            active = false;
            return false;
        }
        if (!active) {
            melt.snap(!out);
            waited = 0f;
            artIn = out ? 0f : 1f;
        }
        active = true;
        tied = false;
        melt.go(out);
        return true;
    }

    @Override
    void stop() {
        active = tied = false;
    }

    /** Moves on; false once it has settled. */
    boolean step(float dt) {
        if (!active) return false;
        if (!artReady && melt.isOut() && waited < WAIT) {
            waited += dt;
            // Nothing out yet: no drop with a dark hole for a cover.
            if (melt.cover.value() <= 0f) return true;
        } else {
            artIn = Math.min(1f, artIn + dt / 0.12f);
        }
        if (!melt.step(dt) && artIn >= 1f) active = false;
        return active;
    }

    /** How long the docked player waits in the bar for its album art, seconds. */
    private static final float WAIT = 1.2f;
    /** The album art has loaded. */
    boolean artReady = true;
    private float waited;
    /** How much of the hole for the album art is allowed: none before the art is there. */
    private float artIn = 1f;

    /**
     * The open player closes: the song bar comes out of the tab bar once the cover has landed next
     * to it (see {@link DockMelt#follow}).
     */
    private boolean tied;

    boolean tied() {
        return active && tied;
    }

    /**
     * Brings the song bar out of the tab bar as the open player's page comes down.
     *
     * @param slide 1 while the page rests, 0 once the player is open
     * @param home  the tab bar is in its place
     * @return true if anything changed
     */
    boolean follow(float slide, boolean home, float dt, Context context) {
        if (!active) {
            // Only once the player was open: as it opens, the song bar leaves with its page as ever.
            if (slide >= 0.5f || !Jelly.allowed(context, Settings.jellyMode())) return false;
            melt.snap(true);
            melt.songBar.spring.snap(0f);
            active = true;
        }
        tied = true;
        float was = melt.songBar.value(), limit = Melt.ramp(slide, 0.96f, 0.99f);
        melt.follow(limit, dt);
        if (melt.songBar.value() == 1f && slide >= 1f && home) {
            stop();
            return true;
        }
        return melt.songBar.value() != was;
    }

    @Override
    boolean active() {
        return active;
    }

    /** How much room the bar has made on its right, 1 for the docked player's. */
    float room() {
        return tied ? 1f : melt.room();
    }

    float coverScale() {
        return active && !tied ? melt.coverScale() : 1f;
    }

    float ringAlpha() {
        return active && !tied ? melt.ringAlpha() * artIn : 1f;
    }

    float textAlpha() {
        return active ? melt.textAlpha() : 1f;
    }

    /** How far the song bar is below its place, px. */
    float songOffset() {
        return active ? (1f - melt.rise()) * (songBarHeight / 2f + songGap + pillHeight / 2f) : 0f;
    }

    private float songBarHeight, songGap, pillHeight;

    /**
     * Works out the shape around {@code pill}, the bar's as laid out; false while there's nothing
     * but the bar. The docked player's places follow from the bar's (see {@link Dock}).
     */
    @Override
    boolean shape(View bar, RectF pill) {
        if (!active || !(bar.getParent() instanceof View)) return false;
        float x = -bar.getLeft() - bar.getTranslationX();
        float left = x + Dock.leftInset, right = x + ((View) bar.getParent()).getWidth() - Dock.rightInset;
        pillHeight = pill.height();
        NavbarStyle style = NavbarStyle.miniPlayer();
        songBarHeight = style.songHeightDp * density;
        songGap = MiniPlayerGlass.CHIP_GAP_DP * density;
        float songCy = pill.top - songGap - songBarHeight / 2f;
        float cover = tied || Dock.widthDp() == 0 ? -1f : right - Dock.WIDTH_DP * density / 2f;
        melt.shapes(goo, pill.left, pill.top, pill.right, pill.bottom, cover, MiniPlayerGlass.ART_SIZE_DP * density,
                left, right, songCy, songBarHeight, 1f - style.roundness, density);
        if (!goo.measure()) return false;
        bounds.set(goo.left, goo.top, goo.right, goo.bottom);
        // One gradient over both while joined, each its own once apart.
        float one = smooth(Melt.thin(melt.songBar.value(), 0.2f) / Melt.PARTED);
        float top = Math.min(melt.song[1], pill.top);
        seam = (Math.min(melt.song[3], pill.top) + pill.top) / 2f;
        barTop = lerp(pill.top, top, one);
        barBottom = pill.bottom;
        songTop = melt.song[1];
        songBottom = lerp(melt.song[3], pill.bottom, one);
        if (one >= 1f) songTop = top;
        hole.rewind();
        float open = cover < 0f ? 0f : melt.artAlpha() * artIn;
        holed = open > 0f;
        if (holed) {
            float r = MiniPlayerGlass.ART_SIZE_DP * density / 2f * melt.coverScale() + 1f;
            hole.addCircle(cover, pill.centerY(), r * open, Path.Direction.CW);
        }
        if (tied && Dock.capsuleShown) {
            // The cover on its way down passes in front of the song bar.
            bar.getLocationOnScreen(at);
            holed = true;
            hole.addCircle(Dock.capsule.centerX() - at[0], Dock.capsule.centerY() - at[1],
                    MiniPlayerGlass.ART_SIZE_DP * density / 2f + density, Path.Direction.CW);
        }
        return true;
    }

    /** Leaves the album art's hole out of what's drawn next. Jelly mode only runs on Android 13+. */
    @SuppressLint("NewApi")
    @Override
    void clip(Canvas canvas) {
        if (holed) canvas.clipOutPath(hole);
    }
}
