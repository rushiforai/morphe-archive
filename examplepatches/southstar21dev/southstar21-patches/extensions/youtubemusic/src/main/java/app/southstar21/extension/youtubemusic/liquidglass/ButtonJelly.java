package app.southstar21.extension.youtubemusic.liquidglass;

import static app.southstar21.extension.shared.liquidglass.Melt.clamp;
import static app.southstar21.extension.shared.liquidglass.Melt.lerp;
import static app.southstar21.extension.shared.liquidglass.Melt.smooth;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.GooPath;
import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.shared.liquidglass.Melt;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * The player's three buttons in Jelly mode, while they are pressed or melt together as the player
 * opens or closes: {@link ButtonMelt}'s shapes drawn as one piece of glass, and the icons moved
 * along with them. {@link JellyGlass} hands it the row for just that, and draws the row itself the
 * rest of the time.
 * <p>
 * The icons move inside their views (scrolled, faded by the transition alpha): the views, and with
 * them where a tap counts, stay where they are.
 */
@SuppressLint("NewApi")
final class ButtonJelly {
    private static final String SHADER = JellyGlass.HEAD + JellyGlass.LENS_UNIFORMS +
            "uniform float gooPress;\n" +
            Goo.SHADER +
            "float field(float2 p) {\n" +
            "  return goo(p);\n" +
            "}\n" +
            JellyGlass.MAIN +
            "  float d = goo(p);\n" +
            JellyGlass.EDGE +
            // Looked at from further apart the deeper inside, and none where it turns around: the
            // middle of a thin neck showed a crease where the two sides' bends met.
            "  float e = clamp(-d, 0.75, 4.0 * dp);\n" +
            "  n = float2(goo(p + float2(e, 0.0)) - goo(p - float2(e, 0.0)),\n" +
            "                    goo(p + float2(0.0, e)) - goo(p - float2(0.0, e))) / (2.0 * e);\n" +
            "  n = n / max(length(n), 0.75);\n" +
            JellyGlass.BEND +
            // Each shape's own fill, blended where they melt together.
            "  float fills = 0.0;\n" +
            "  float weights = 0.0;\n" +
            "  for (int i = 0; i < " + Goo.MAX + "; i++) {\n" +
            "    if (float(i) < gooCount) {\n" +
            "      float w = exp(-max(gooDrop(p, gooBox[i], gooLook[i]) - d, 0.0) / (6.0 * dp));\n" +
            "      fills += w * gooLook[i].w;\n" +
            "      weights += w;\n" +
            "    }\n" +
            "  }\n" +
            "  float fill = fills / max(weights, 1e-4);\n" +
            "  float press = gooPress;\n" +
            JellyGlass.COLOR;

    /** The shader with no shape in it (see {@link WarmUp}). */
    static RuntimeShader empty() {
        RuntimeShader shader = new RuntimeShader(SHADER);
        for (String name : new String[]{"bezel", "dp"}) shader.setFloatUniform(name, 1f);
        return shader;
    }

    private final float density;
    private final JellyGlass.Drop[] drops;
    private final ButtonMelt melt;
    private final boolean[] present = new boolean[3];
    private final float[] fills = new float[3], press = new float[3];
    private final Goo goo = new Goo();
    private final GooPath path = new GooPath(), inner = new GooPath();
    /** The page's slide may join the buttons: decided as it sets off. */
    private boolean opens;
    /** The icons are moved: put back once everything rests. */
    private boolean moved;
    /** The icons are where {@link #melt} has them. */
    private boolean placed;
    private float page = 1f;
    /** The buttons' size against YouTube Music's (Player tweaks): their views have it as their scale. */
    float size = 1f;

    /** @param drops the previous, play and next buttons */
    ButtonJelly(float density, JellyGlass.Drop... drops) {
        this.density = density;
        this.drops = drops;
        melt = new ButtonMelt(density);
    }

    /** How far up the player page is, 0..1. True if the row has to be drawn for it. */
    boolean page(float progress, ViewGroup row, Context context) {
        boolean ends = progress <= 0.02f || progress >= 0.999f;
        if (ends || page <= 0.02f || page >= 0.999f) {
            opens = Jelly.allowed(context, Settings.jellyMode());
        }
        // Down with Jelly mode still off, or resting: ready as one drop after all.
        if (opens && page <= 0.02f && !ends && !melt.waiting()) melt.page(0f, false, true, false);
        page = progress;
        if (ends) placed = false;
        melt.page(progress, !melt.waiting() || inView(row), opens, Interaction.touching());
        // Waiting to come into view, nothing moves: only the icons have to be put in play first.
        return !melt.resting() && !(melt.waiting() && placed);
    }

    // region Presses

    /** A button is pressed; false if it's to move as without Jelly mode. */
    boolean press(JellyGlass.Drop drop, ViewGroup row) {
        if (!drops[ButtonMelt.PLAY].present || !Jelly.allowed(row.getContext(), Settings.jellyMode())) return false;
        for (int i = 0; i < 3; i++) {
            if (drops[i] != drop) continue;
            place();
            melt.press(i);
            return true;
        }
        return false;
    }

    /** See {@link ButtonMelt#pull}. */
    void pull(float dx, float dy) {
        melt.pull(dx, dy);
    }

    void release() {
        melt.release();
    }

    // endregion

    private final int[] at = new int[2];

    /** The whole row is on screen, clear of its bottom edge. */
    private boolean inView(ViewGroup row) {
        if (row == null || row.getHeight() == 0) return false;
        row.getLocationInWindow(at);
        return at[1] + row.getHeight() <= row.getRootView().getHeight();
    }

    /** Whether it draws the row now, rather than the row itself. */
    boolean draws() {
        return !melt.resting();
    }

    /** Moves on. True while there's more to come. */
    boolean step(float dt) {
        place();
        boolean moving = melt.step(dt);
        if (melt.resting()) {
            home();
            return false;
        }
        moved = placed = true;
        for (int i = 0; i < 3; i++) {
            View v = drops[i].view;
            if (v == null) continue;
            // Moved inside the view, which is scaled itself.
            int x = Math.round(-melt.x[i] / size), y = Math.round(-melt.y[i] / size);
            if (v.getScrollX() != x || v.getScrollY() != y) v.scrollTo(x, y);
            if (v.getTransitionAlpha() != melt.alpha[i]) v.setTransitionAlpha(melt.alpha[i]);
            light(v, melt.sx[i], melt.sy[i]);
        }
        return moving;
    }

    /**
     * YouTube Music lights a pressed play up with a disc in the view's foreground, which moves with the
     * icon: as large as the glass too, or its edge shows inside the glass's.
     */
    private static void light(View v, float sx, float sy) {
        Drawable light = v.getForeground();
        if (light == null) return;
        float cx = v.getWidth() / 2f, cy = v.getHeight() / 2f;
        int left = Math.round(cx - cx * sx), top = Math.round(cy - cy * sy);
        int right = v.getWidth() - left, bottom = v.getHeight() - top;
        Rect at = light.getBounds();
        if (at.left != left || at.top != top || at.right != right || at.bottom != bottom) {
            light.setBounds(left, top, right, bottom);
        }
    }

    /** Everything back in its place at once. */
    void reset() {
        if (!melt.resting()) melt.reset();
        home();
    }

    private void home() {
        if (!moved) return;
        moved = false;
        for (JellyGlass.Drop d : drops) {
            View v = d.view;
            if (v == null) continue;
            v.scrollTo(0, 0);
            v.setTransitionAlpha(1f);
            light(v, 1f, 1f);
        }
        if (node != null) node.discardDisplayList();
    }

    /** Takes the buttons' places, as laid out now. */
    private void place() {
        for (int i = 0; i < 3; i++) {
            JellyGlass.Drop d = drops[i];
            present[i] = d.present;
            melt.restX[i] = d.cx;
            melt.restY[i] = d.cy;
            melt.size[i] = Math.min(d.drawnW, d.drawnH) * size;
            // Pressed on the way: as pressed as ever.
            press[i] = clamp(d.press.value, 0f, 1f);
        }
    }

    /**
     * How far the shapes and their shadow reach past the row at most, px: a pressed button at its
     * largest, leaning as far as it goes, and the shadow around it (see the shader).
     */
    int room(ViewGroup row) {
        float over = 0f;
        for (JellyGlass.Drop d : drops) {
            if (!d.present) continue;
            float reach = d.drawnH / 2f * size * 1.16f;
            over = Math.max(over, Math.max(reach + Math.min(d.roomUp, 6f * density) - d.cy, d.cy + reach + Math.min(d.roomDown, 6f * density) - row.getHeight()));
        }
        return (int) Math.ceil(Math.max(0f, over) + 14f * density);
    }

    // region Full Liquid Glass

    private RenderNode node;
    private RuntimeShader shader;

    void drawLiquid(Canvas canvas, ViewGroup row, float ox, float oy, JellyGlass.Backdrop backdrop, boolean refracts) {
        int pad = room(row), w = row.getWidth() + 2 * pad, h = row.getHeight() + 2 * pad;
        if (node == null) {
            shader = new RuntimeShader(SHADER);
            node = new RenderNode("ButtonJelly");
        }
        float pressed = Math.max(press[0], Math.max(press[1], press[2]));
        // The lens adds the most pressed button's lift to all of it: only each one's own is wanted.
        for (int i = 0; i < 3; i++) fills[i] = drops[i].fill + 0.08f * (press[i] - pressed);
        melt.shapes(goo, present, fills);
        node.setPosition(0, 0, w, h);
        RecordingCanvas rc = node.beginRecording(w, h);
        try {
            rc.translate(pad - ox, pad - oy);
            backdrop.draw(rc);
        } finally {
            node.endRecording();
        }
        shader.setFloatUniform("pad", pad, pad);
        shader.setFloatUniform("gooBox", goo.box);
        shader.setFloatUniform("gooLook", goo.look);
        shader.setFloatUniform("gooCount", goo.count);
        shader.setFloatUniform("gooPress", pressed);
        shader.setFloatUniform("bezel", 18 * density);
        shader.setFloatUniform("strength", refracts ? 12 * density : 0f);
        shader.setFloatUniform("dp", density);
        node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
        int save = canvas.save();
        // Only where the shapes and their shadow are: the GPU leaves the rest of the row alone.
        if (goo.measure()) {
            float margin = (JellyGlass.SHADOW + JellyGlass.SHADOW_DOWN + 1f) * density;
            canvas.clipRect(goo.left - margin, goo.top - margin, goo.right + margin, goo.bottom + margin);
        }
        canvas.translate(-pad, -pad);
        canvas.drawRenderNode(node);
        canvas.restoreToCount(save);
    }

    // endregion

    // region Lightweight glass

    private final Matrix matrix = new Matrix();
    private Paint fillPaint, morePaint, shinePaint, rimPaint, jointPaint;
    private Shader more, shine, rim, joint;

    private void paints() {
        if (fillPaint != null) return;
        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        morePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        jointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rimPaint.setStyle(Paint.Style.STROKE);
        jointPaint.setStyle(Paint.Style.STROKE);
        // One px long each, stretched over what they are for as they're drawn (no new ones per
        // frame); the same colors as the painted glass (see FullPlayerGlass.Glass).
        more = new LinearGradient(0, 0, 1, 0, 0x00FFFFFF, 0xFFFFFFFF, Shader.TileMode.CLAMP);
        shine = new LinearGradient(0, 0, 0, 1, 0x1FFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        rim = new LinearGradient(0, 0, 1, 1, FullPlayerGlass.Glass.RIM_COLORS, FullPlayerGlass.Glass.RIM_STOPS,
                Shader.TileMode.CLAMP);
        joint = new LinearGradient(0, 0, 0, 1, new int[]{0x80FFFFFF, 0x14FFFFFF, 0x14FFFFFF, 0x4DFFFFFF},
                new float[]{0f, 0.45f, 0.6f, 1f}, Shader.TileMode.CLAMP);
    }

    /**
     * The painted glass along the joined outline: left, middle and right band, each with its own
     * button's fill, shine and rim as at rest, the rim turning into a single one across all of it
     * the more they're one piece.
     */
    void drawPainted(Canvas canvas, ViewGroup row) {
        paints();
        for (int i = 0; i < 3; i++) fills[i] = FullPlayerGlass.Glass.fillOf(drops[i].fill);
        melt.shapes(goo, present, fills);
        float cell = 4f * density;
        if (!path.trace(goo, 0f, cell)) return;
        float play = melt.size[ButtonMelt.PLAY];
        float stroke = FullPlayerGlass.Glass.stroke(play);
        inner.trace(goo, -stroke / 2f, cell);
        rimPaint.setStrokeWidth(stroke);
        jointPaint.setStrokeWidth(stroke);
        float one = smooth(melt.neck() / Melt.PARTED);
        rimPaint.setAlpha(Math.round(255 * (1f - one)));
        jointPaint.setAlpha(Math.round(255 * one));
        float reach = room(row);
        float top = -reach, bottom = row.getHeight() + reach;
        float left = goo.left - reach, right = goo.right + reach;
        float middle = melt.restX[ButtonMelt.PLAY] + melt.x[ButtonMelt.PLAY];
        float seamLeft = seam(0), seamRight = seam(1);
        // Whole pixels, so neighbouring bands meet without a line between them.
        float a = Float.isNaN(seamLeft) ? left : Math.round(seamLeft);
        float b = Float.isNaN(seamRight) ? right : Math.round(seamRight);
        fill(canvas, 0, left, Math.round(middle), top, bottom);
        fill(canvas, 1, Math.round(middle), right, top, bottom);
        if (a > left) band(canvas, ButtonMelt.PREVIOUS, left, a, top, bottom, one);
        if (b > a) band(canvas, ButtonMelt.PLAY, a, b, top, bottom, one);
        if (b < right) band(canvas, ButtonMelt.NEXT, b, right, top, bottom, one);
    }

    /** The middle of a neck, where one button's glass ends and the other's starts. */
    private float seam(int side) {
        return (melt.seam[2 * side] + melt.seam[2 * side + 1]) / 2f;
    }

    /** One half's fill: the side button's, turning into play's stronger one along the neck. */
    private void fill(Canvas canvas, int side, float from, float to, float top, float bottom) {
        float mine = melt.fill[2 * side], play = melt.fill[ButtonMelt.PLAY];
        float s0 = melt.seam[2 * side], s1 = melt.seam[2 * side + 1];
        if (Float.isNaN(s0)) mine = play;
        int save = canvas.save();
        canvas.clipRect(from, top, to, bottom);
        fillPaint.setColor(Math.round(255 * mine) << 24 | 0xFFFFFF);
        canvas.drawPath(path.path, fillPaint);
        if (play > mine + 0.002f) {
            matrix.setScale(side == 0 ? s1 - s0 : s0 - s1, 1f);
            matrix.postTranslate(side == 0 ? s0 : s1, 0f);
            more.setLocalMatrix(matrix);
            morePaint.setShader(more);
            morePaint.setAlpha(Math.round(255 * (play - mine) / (1f - mine)));
            canvas.drawPath(path.path, morePaint);
        }
        canvas.restoreToCount(save);
    }

    private void band(Canvas canvas, int button, float from, float to, float top, float bottom, float one) {
        float size = melt.size[button], w = size * melt.sx[button], h = size * melt.sy[button];
        float x = melt.restX[button] + melt.x[button] - w / 2f, y = melt.restY[button] + melt.y[button] - h / 2f;
        float ph = melt.size[ButtonMelt.PLAY] * melt.sy[ButtonMelt.PLAY];
        float py = melt.restY[ButtonMelt.PLAY] + melt.y[ButtonMelt.PLAY] - ph / 2f;
        int save = canvas.save();
        canvas.clipRect(from, top, to, bottom);
        // Joined, one shine over all three: no line where one button's band meets the next.
        matrix.setScale(1f, Math.max(1f, lerp(h, ph, one) * 0.55f));
        matrix.postTranslate(0f, lerp(y, py, one));
        shine.setLocalMatrix(matrix);
        shinePaint.setShader(shine);
        canvas.drawPath(path.path, shinePaint);
        if (one < 1f) {
            float span = Math.max(1f, Math.min(w, h));
            matrix.setScale(span, span);
            matrix.postTranslate(x, y);
            rim.setLocalMatrix(matrix);
            rimPaint.setShader(rim);
            canvas.drawPath(inner.path, rimPaint);
        }
        if (one > 0f) {
            matrix.setScale(1f, Math.max(1f, ph));
            matrix.postTranslate(0f, py);
            joint.setLocalMatrix(matrix);
            jointPaint.setShader(joint);
            canvas.drawPath(inner.path, jointPaint);
        }
        canvas.restoreToCount(save);
    }

    // endregion
}
