package app.southstar21.extension.shared.bar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;

import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.GooPath;
import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.shared.liquidglass.JellyFeel;
import app.southstar21.extension.shared.liquidglass.Melt;
import app.southstar21.extension.shared.liquidglass.Spring;

/**
 * The round button beside the bar ({@link FloatingBar#setSide}): where it is, its shape and its way out of
 * the bar's end and back into it. The bar's background draws it. It takes no touches of its own.
 * <p>
 * One number says how far it is out. The bar's width, the tabs' places and the button's all follow from
 * that one, so it can turn back anywhere without a jump.
 */
final class SideButton {
    static final float GAP_DP = 8;
    /** Tabs narrower than this would be too close together: the bar stays whole then. */
    static final float LEAST_TAB_DP = 40;
    /** How much of its way the button has made as it lets go of the bar. */
    private static final float GONE = 0.62f;
    /** How much it swells on the way. */
    private static final float SWELL = 0.05f;
    private static final float FADE_SECONDS = 0.14f;
    /** From here on it stands apart: nothing between it and the bar is left. */
    private static final float APART = 0.985f;
    private static final float ICON_DP = 26;

    private final float density;
    private final Melt melt = new Melt(0.28f);
    private final Spring press = new Spring(900f, 1f, 0.004f);
    /** What it shows, on its way back too, and what it showed before that while the icons change. */
    private BarSide shown, before;
    private float changed = 1f;
    /** What it's filled with, and its icon's color on that. */
    private int fill, ink;
    private boolean wanted;
    /** Without the motion it fades in and out where it stands. */
    private boolean fades;
    private float fade = 1f;
    private long last;

    /** The bar's width with the button beside it, in px, or 0 for as much narrower as the button takes. */
    float beside;
    /** The button is on the bar's left, in right to left languages. */
    boolean left;
    /** How much its corners are squared off beside an Expressive bar. */
    private static final float SQUARED = 0.43f;

    /** The button, and all of the bar with it, in the bar view's coordinates. */
    final RectF at = new RectF(), area = new RectF();
    /** The button without its swelling and the press, for what goes by its place. */
    final RectF place = new RectF();
    private float radius;
    final Goo goo = new Goo();
    private final GooPath outline = new GooPath();
    private final Path two = new Path();

    SideButton(float density) {
        this.density = density;
    }

    // region Motion

    /** @param still there or gone at once, for a bar nobody has seen yet */
    void want(BarSide side, Context context, boolean still) {
        if (side != null) {
            if (shown != null && shown.icon != side.icon && visible()) {
                before = shown;
                changed = 0f;
            }
            shown = side;
        }
        if (wanted == (side != null)) return;
        wanted = side != null;
        last = 0;
        if (still) {
            melt.spring.snap(wanted ? 1f : 0f);
            fade = 1f;
            fades = false;
            return;
        }
        boolean melts = Jelly.allowed(context, true);
        if (melts && fades && fade < 1f && melt.value() == 1f) return;
        fades = !melts;
        melt.spring.target = wanted ? 1f : 0f;
        // Out it goes a little past its place, once. Back it runs into the bar and is gone.
        melt.spring.tune(wanted ? 900f : 520f, wanted ? 0.6f : 0.55f);
        if (fades && wanted && melt.value() == 0f) fade = 0f;
        if (fades) melt.spring.snap(1f);
    }

    /** Before it's drawn: the colors it has in the bar's style. */
    void dress(int fill, int ink) {
        this.fill = fill | 0xFF000000;
        this.ink = ink | 0xFF000000;
    }

    boolean wanted() {
        return wanted;
    }

    BarSide shown() {
        return shown;
    }

    /** Before a frame. @return whether it moved, and has to be drawn again */
    boolean step() {
        if (atRest()) return false;
        long now = System.nanoTime();
        float dt = last == 0 ? 1f / 120f : Math.min((now - last) / 1e9f, 1f / 30f);
        last = now;
        step(dt);
        if (atRest()) last = 0;
        return true;
    }

    void step(float dt) {
        if (fades) {
            fade = Melt.clamp(fade + (wanted ? dt : -dt) / FADE_SECONDS, 0f, 1f);
            if (fade == 0f && !wanted) {
                melt.spring.snap(0f);
                fade = 1f;
                fades = false;
            }
            if (fade == 1f) fades = false;
        } else {
            // The bar's own give under the finger would go on at its end after the button is there or gone.
            calm = Math.min(1f, calm + dt / 0.08f);
            melt.step(dt);
            float to = melt.spring.target, far = Math.abs(melt.value() - to);
            // No tail: less than a pixel from its place, or arrived in the bar.
            if (to == 0f ? melt.value() < 0.006f : far < 0.004f && Math.abs(melt.spring.velocity) < 0.12f) melt.spring.snap(to);
        }
        changed = Math.min(1f, changed + dt / FADE_SECONDS);
        if (changed == 1f) before = null;
        press.step(dt);
    }

    boolean atRest() {
        return !fades && melt.spring.isAtRest() && press.isAtRest() && changed == 1f;
    }

    void press(boolean down) {
        press.target = down && wanted ? 1f : 0f;
    }

    boolean pressed() {
        return press.target > 0f;
    }

    /** 0 while it is part of the bar, 1 in its place, a little past that as it gets there. */
    float out() {
        float v = Math.max(0f, melt.value());
        return v == 0f ? 0f : Melt.way(v, GONE);
    }

    /** Anything of it is there, moving or not. */
    boolean visible() {
        return shown != null && melt.value() > 0f;
    }

    /** It is drawn as one with the bar, in its material: always, but for the first half of a fade. */
    boolean joins() {
        return visible() && (!fades || fade >= 0.5f);
    }

    /** Still one shape with the bar, or just parting from it. */
    private boolean moving() {
        return joins() && melt.value() < APART;
    }

    private float calm;

    /**
     * How much of the bar's give under a finger there is now, given how much its {@code press} asks for: none while
     * the button moves, until the finger's next press.
     */
    float give(float press) {
        if (Math.abs(press) < 0.005f && melt.spring.isAtRest()) calm = 0f;
        return 1f - calm;
    }

    // endregion

    // region Place

    /** What it takes of the bar's width: itself, as wide as the bar is high, and the gap. */
    float room(float height) {
        return height + GAP_DP * density;
    }

    /** Makes the bar {@code full} narrower for as much of the button as is out. The two stay centered. */
    void narrow(RectF full) {
        float u = out();
        if (u == 0f) return;
        float room = room(full.height()), end = beside > 0f ? beside : full.width() - room;
        float width = Melt.lerp(full.width(), end, u), both = width + room * u, middle = full.centerX();
        full.left = left ? middle + both / 2f - width : middle - both / 2f;
        full.right = full.left + width;
    }

    /**
     * Puts the button at the end of the bar.
     *
     * @param rest  the bar as it is with no finger on it, which the button in its place goes by
     * @param pill  the bar as it is drawn: a press makes it narrower or wider. While the button is part of it, the
     *              button goes by that one, or it would stick out of the bar's end until it's gone
     * @param scale how much of its size the bar has
     * @param round 1 for a round bar's ends, less for corners
     */
    void place(RectF rest, RectF pill, float scale, float round) {
        float u = out(), in = Melt.clamp(u, 0f, 1f), v = Melt.clamp(melt.value(), 0f, 1f);
        float r = Melt.lerp(pill.height(), rest.height(), in) / 2f;
        float off = -r + (2f * r + GAP_DP * density * scale) * u;
        float half = r * (1f + SWELL * (float) Math.sin(Math.PI * v)) * (1f - 0.05f * Math.max(0f, press.value));
        float cx = left ? Melt.lerp(pill.left, rest.left, in) - off : Melt.lerp(pill.right, rest.right, in) + off;
        float cy = Melt.lerp(pill.centerY(), rest.centerY(), in);
        at.set(cx - half, cy - half, cx + half, cy + half);
        place.set(cx - r, cy - r, cx + r, cy + r);
        radius = half * round;
    }

    /** A touch at {@code x}, {@code y} is on the button once it's in its place. */
    boolean contains(float x, float y) {
        return wanted && visible() && at.contains(x, y);
    }

    /** Between the button and the bar: neither, but nothing of the page either. */
    boolean inGap(RectF pill, float x, float y) {
        return visible() && y >= pill.top && y <= pill.bottom
                && (left ? x > at.right && x < pill.left : x > pill.right && x < at.left);
    }

    // endregion

    // region Shape

    /**
     * Works out the shape of the bar {@code pill} with the button, for the frame about to be drawn.
     *
     * @param axis the middle of the two together
     * @param wide how wide they are together
     */
    void shape(RectF pill, float barRadius, float axis, float wide) {
        // All the two ever take, whole pixels, with room for swelling and going past: what's drawn keeps its size
        // while they part, and the page behind it its recording.
        float more = 4 * density;
        area.set(axis - wide / 2f, pill.top, axis + wide / 2f, pill.bottom);
        area.union(pill);
        area.set((float) Math.floor(area.left - more), (float) Math.floor(area.top - more),
                (float) Math.ceil(area.right + more), (float) Math.ceil(area.bottom + more));
        goo.clear();
        float flat = 1f - barRadius / (pill.height() / 2f);
        goo.add(pill.centerX(), pill.centerY(), pill.width() / 2f, pill.height() / 2f, 0f, 1f);
        goo.squared(flat);
        if (!joins()) return;
        float v = melt.value(), flatAt = 1f - radius / (at.height() / 2f);
        // How softly the two flow into each other: not at all any more by the time they're apart, however close.
        float flow = JellyFeel.Melting.FLOW * density * Melt.ramp(v, 0f, 0.25f) * (1f - Melt.ramp(v, Melt.LET, APART));
        goo.add(at.centerX(), at.centerY(), at.width() / 2f, at.height() / 2f, flow, 1f);
        goo.squared(Melt.lerp(flat, flatAt, Melt.smooth(Melt.ramp(v, 0f, 0.7f))));
        if (moving()) neck(pill, Melt.thin(v, 0.3f), flow);
    }

    /** What's between the two: one piece while it holds, then what's left of it at each, down to nothing. */
    private void neck(RectF pill, float thick, float flow) {
        float e1 = left ? at.right : pill.right, e2 = left ? pill.left : at.left, y = pill.centerY();
        float into = pill.height() * 0.3f, thin = Math.min(JellyFeel.Opening.WAIST * density, pill.height() / 3f);
        if (thick >= Melt.PARTED) {
            float q = (thick - Melt.PARTED) / (1f - Melt.PARTED);
            // Never past the button's middle by much: it would come out at the bar's end.
            float from = Math.min(e1, e2) - into, to = Math.max(e1, e2) + into, most = at.width() * 0.22f;
            if (left) from = Math.max(from, at.centerX() - most);
            else to = Math.min(to, at.centerX() + most);
            if (to - from < 2f) return;
            goo.add((from + to) / 2f, y, (to - from) / 2f, Melt.lerp(thin, pill.height() * 0.55f, q) / 2f, flow, 1f);
            return;
        }
        float rest = thick / Melt.PARTED, out = Math.max(0f, e2 - e1) / 2f * rest, half = thin / 2f * rest;
        if (half < 0.5f) return;
        goo.add(e1 + (out - into) / 2f, y, (out + into) / 2f, half, flow, 1f);
        goo.add(e2 - (out - into) / 2f, y, (out + into) / 2f, half, flow, 1f);
    }

    /** The system's shadow under the button: its own, as one around both would have to be made anew for each frame. */
    void shadow(Canvas canvas, float elevation, float alpha) {
        float there = fades ? fade : Melt.smooth(Melt.ramp(melt.value(), 0.2f, 0.8f));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !visible() || there == 0f || elevation <= 0f
                || !canvas.isHardwareAccelerated()) return;
        if (caster == null) caster = new RenderNode("SideButtonShadow");
        int l = Math.round(at.left), t = Math.round(at.top), w = Math.round(at.width()), h = Math.round(at.height());
        if (casterW != w || casterH != h || !caster.hasDisplayList()) {
            casterW = w;
            casterH = h;
            // Only what shows something has a shadow, however faint: glass would show more of it.
            caster.setPosition(0, 0, w, h);
            Canvas under = caster.beginRecording();
            paint.setShader(null);
            paint.setColor(0x01000000);
            under.drawRoundRect(2f, 2f, w - 2f, h - 2f, radius - 2f, radius - 2f, paint);
            caster.endRecording();
        }
        cast.setRoundRect(0, 0, w, h, Math.min(radius, h / 2f));
        cast.setAlpha(Math.min(1f, alpha) * there);
        caster.setOutline(cast);
        caster.setAlpha(there);
        caster.setElevation(elevation);
        caster.setPosition(l, t, l + w, t + h);
        canvas.enableZ();
        canvas.drawRenderNode(caster);
        canvas.disableZ();
    }

    private RenderNode caster;
    private final Outline cast = new Outline();
    private int casterW, casterH;

    /** The bar and the button as {@link #shape} left them, {@code inset} px inside their edge. */
    void draw(Canvas canvas, RectF pill, float barRadius, float inset, Paint paint) {
        if (moving() && outline.trace(goo, -inset, 4 * density)) {
            canvas.drawPath(outline.path, paint);
            return;
        }
        canvas.drawRoundRect(pill.left + inset, pill.top + inset, pill.right - inset, pill.bottom - inset,
                barRadius - inset, barRadius - inset, paint);
        if (joins()) button(canvas, inset, paint);
    }

    void button(Canvas canvas, float inset, Paint paint) {
        float r = Math.max(0f, radius - inset);
        canvas.drawRoundRect(at.left + inset, at.top + inset, at.right - inset, at.bottom - inset, r, r, paint);
    }

    /** The outline of both, for clipping. */
    Path path(RectF pill, float barRadius) {
        if (moving() && outline.trace(goo, 0f, 4 * density)) return outline.path;
        two.rewind();
        two.addRoundRect(pill, barRadius, barRadius, Path.Direction.CW);
        if (joins()) two.addRoundRect(at, radius, radius, Path.Direction.CW);
        return two;
    }

    // endregion

    // region Color and icon

    /** How far its color reaches from its middle, in px: all of it up to the first one, nothing past the second. */
    private float colorFrom() {
        return colorTo() - 4 * density;
    }

    private float colorTo() {
        // Never a small drop of it: it comes and goes as large as the button, by its strength.
        float grown = Melt.lerp(0.75f, 1f, Melt.smooth(Melt.ramp(melt.value(), 0.1f, 0.5f)));
        // Corners are further from the middle than a circle's edge.
        float reach = at.width() / 2f * (radius < at.width() * 0.45f ? 1.35f : 1f) + GAP_DP * density * 0.75f;
        return reach * grown;
    }

    /** How much of its color there is at all. */
    private float color() {
        return joins() ? Melt.smooth(Melt.ramp(melt.value(), 0.06f, 0.45f)) : 0f;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private RadialGradient drop;
    private int dropFor;
    private float dropAt;

    /** The paint that gives an Expressive bar's shape the button's color where the button is. */
    Paint paint(int alpha) {
        paint.setShader(null);
        paint.setColor(fill);
        if (moving()) {
            float solid = Math.round(100 * colorFrom() / colorTo()) / 100f;
            if (drop == null || dropFor != fill || dropAt != solid) {
                dropFor = fill;
                dropAt = solid;
                drop = new RadialGradient(0f, 0f, 1f, new int[]{fill, fill, fill & 0xFFFFFF},
                        new float[]{0f, solid, 1f}, Shader.TileMode.CLAMP);
            }
            matrix.setScale(colorTo(), colorTo());
            matrix.postTranslate(at.centerX(), at.centerY());
            drop.setLocalMatrix(matrix);
            paint.setShader(drop);
        }
        paint.setAlpha(Math.round(alpha * color()));
        return paint;
    }

    /** The light of a press on it, and its icon. {@code scale} is the bar's. */
    void drawIcon(Canvas canvas, float scale) {
        if (press.value > 0.01f) {
            paint.setShader(null);
            paint.setColor(ink);
            paint.setAlpha(Math.round(36 * Math.min(1f, press.value)));
            button(canvas, 0f, paint);
        }
        float in = Melt.smooth(Melt.ramp(melt.value(), 0.3f, 0.75f)) * (fades ? Math.min(1f, 2f * fade) : 1f);
        if (before != null) icon(canvas, before, scale, in * (1f - changed));
        icon(canvas, shown, scale, in * changed);
    }

    private void icon(Canvas canvas, BarSide of, float scale, float alpha) {
        if (alpha <= 0.01f) return;
        int size = Math.round(ICON_DP * density);
        float k = scale * (0.7f + 0.3f * alpha) * (1f - 0.05f * Math.max(0f, press.value));
        int save = canvas.save();
        canvas.translate(at.centerX(), at.centerY());
        canvas.scale(k, k);
        canvas.translate(-size / 2f, -size / 2f);
        if (alpha < 1f) canvas.saveLayerAlpha(0f, 0f, size, size, Math.round(255 * alpha));
        try {
            of.icon.draw(canvas, size, ink, false);
        } catch (RuntimeException e) {
            // The app's own picture: never the reason it closes.
        }
        canvas.restoreToCount(save);
    }

    /** Its color alone, over it as it fades: that comes first, and gives way to the bar's material. */
    void drawFading(Canvas canvas) {
        if (!fades) return;
        paint.setShader(null);
        paint.setColor(fill);
        paint.setAlpha(Math.round(255 * Math.min(1f, 2f * Math.min(fade, 1f - fade))));
        button(canvas, 0f, paint);
    }

    /**
     * Beside an Expressive bar: under the bar, which is drawn next.
     *
     * @param color the bar's color at that end, or 0 for a bar in pieces: the button only comes out from behind it
     */
    void drawUnder(Canvas canvas, RectF pill, float barRadius, int color, ExpressivePainter painter) {
        if (moving() && color != 0) {
            // A round shadow for each costs next to nothing, one around the two of them a lot.
            canvas.drawRoundRect(pill, barRadius, barRadius, painter.shadow(color, 1f));
            button(canvas, 0f, painter.shadow(color, Melt.smooth(Melt.ramp(melt.value(), 0.2f, 0.8f))));
            Path both = path(pill, barRadius);
            paint.setShader(null);
            paint.setColor(color);
            canvas.drawPath(both, paint);
            canvas.drawPath(both, paint(255));
            return;
        }
        // Behind the bar's round end until it's past it.
        float grown = color == 0 ? Melt.smooth(Melt.ramp(melt.value(), 0f, 0.6f)) : 1f;
        if (grown <= 0.01f) return;
        int save = canvas.save();
        canvas.scale(0.5f + 0.5f * grown, 0.5f + 0.5f * grown, at.centerX(), at.centerY());
        button(canvas, 0f, painter.shadow(fill, grown));
        canvas.restoreToCount(save);
    }

    /** Whether an Expressive bar's own shadow has to wait: it would fall on the neck. */
    boolean necks() {
        return joins() && moving();
    }

    /** @param corners how round the garage has the bar's corners, 0..1 */
    static float expressiveRound(float corners) {
        return (1f - SQUARED) * ExpressivePainter.round(1f, corners);
    }

    // endregion
}
