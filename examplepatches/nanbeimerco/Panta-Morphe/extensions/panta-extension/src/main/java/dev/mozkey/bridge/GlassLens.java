package dev.mozkey.bridge;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;

/**
 * The one piece of glass that moves in a popup: over the choice of a long press, or over the place
 * where a sentence is cut. It rises when it comes, goes after the finger, and grows longer with its
 * speed. What letters lie under it are its caller's to draw, larger, within [shape].
 *
 * These ways are those of GlassTabBar in github.com/bilalgursen/liquid-glass, which has them from
 * github.com/unzoid/liquid-glass (both MIT; notices: THIRD_PARTY_NOTICES.md, 8).
 */
final class GlassLens {
    final Glass.Piece g = new Glass.Piece();
    final Path shape = new Path();
    float x, y;                  // its middle
    float pace = 31;             // how fast it goes to its place (a spring's)
    float most = .032f;          // the longest time one frame may take it on, s
    float zoom = 1;              // how much larger letters in it are
    private float w, vx, vy, vw, rise, vr, flex, vf;
    private boolean tall;        // it goes up or down: it grows longer that way
    private long last;
    private final float d;

    GlassLens(float density) {
        d = density;
        g.lens = true;
    }

    void put(float x, float y, float w, long now) {
        this.x = x;
        this.y = y;
        this.w = w;
        last = now;
    }

    /**
     * Goes on to [now], towards its place ([tx], [ty]) and width [tw]; [up]: a finger holds it.
     * [move] is the setting for how much moves (0 to 2). True: not at rest yet.
     */
    boolean step(long now, float tx, float ty, float tw, boolean up, float move) {
        float h = Math.min(most, Math.max(0, (now - last) / 1000f)) / 4;
        last = now;
        // Without motion wanted it still goes from place to place, but no further than there.
        float soft = Math.max(.6f, 1 - .15f * move), to = up ? 1 : 0;
        for (int i = 0; i < 4; i++) {
            vx += (pace * pace * (tx - x) - 2 * soft * pace * vx) * h;
            x += vx * h;
            vy += (pace * pace * (ty - y) - 2 * soft * pace * vy) * h;
            y += vy * h;
            vw += (28 * 28 * (tw - w) - 2 * .9f * 28 * vw) * h;
            w += vw * h;
            vr += (25 * 25 * (to - rise) - 2 * .68f * 25 * vr) * h;
            rise += vr * h;
            tall = Math.abs(vy) > 1.5f * Math.abs(vx) && Math.abs(vy) > 40 * d || tall && Math.abs(vx) < 40 * d;
            float fast = Math.min(.32f, Math.abs(tall ? vy : vx) / (2600 * d));
            vf += (26 * 26 * (fast - flex) - 2 * .75f * 26 * vf) * h;
            flex += vf * h;
        }
        boolean on = Math.abs(tx - x) > .3f || Math.abs(ty - y) > .3f || Math.abs(tw - w) > .3f
            || Math.abs(vx) + Math.abs(vy) + Math.abs(vw) > 8 || Math.abs(to - rise) > .004f || Math.abs(vr) > .05f
            || Math.abs(flex) > .003f || Math.abs(vf) > .05f;
        if (!on) {
            x = tx;
            y = ty;
            w = tw;
            rise = to;
            vx = vy = vw = vr = flex = vf = 0;
            tall = false;
        }
        return on;
    }

    /** Its shape now: [h] high at rest, [more] higher and [wide] wider when it has risen, corners of up to [round]. */
    void form(float h, float wide, float more, float round, float zoomed, float move) {
        float f = flex * move, up = rise * move;
        float hw = Math.max(1, (w + wide * up) * (tall ? 1 - .12f * f : 1 + f) / 2);
        float hh = Math.max(1, (h + more * up) * (tall ? 1 + f : 1 - .5f * f) / 2);
        g.box.set(x - hw, y - hh, x + hw, y + hh);
        float r = Math.min(round, Math.min(hw, hh));
        g.round(r);
        shape.reset();
        shape.addRoundRect(g.box, r, r, Path.Direction.CW);
        zoom = 1 + (zoomed - 1) * up;
    }

    void draw(Context ctx, Canvas c, float[] at) {
        Glass.piece(ctx, c, g, at[0], at[1]);
    }

    /** From here on [c] shows only what lies in the lens, larger, with [line] staying in its place; undone by its restore. */
    void into(Canvas c, float line) {
        c.clipPath(shape);
        c.scale(zoom, zoom, x, line);
    }

    /** How far to go from the middle [m] of a choice [half] wide each way for a finger at [f]: held near it at first. */
    static float drawn(float f, float m, float half, float move) {
        float t = Math.max(-1, Math.min(1, (f - m) / half));
        return m + Math.signum(t) * (float) Math.pow(Math.abs(t), 2.4) * half * .8f * Math.min(1, move);
    }
}
