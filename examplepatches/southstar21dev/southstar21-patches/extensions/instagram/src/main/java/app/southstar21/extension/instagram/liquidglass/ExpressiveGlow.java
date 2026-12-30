package app.southstar21.extension.instagram.liquidglass;

import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import app.southstar21.extension.shared.liquidglass.Spring;
import app.southstar21.extension.shared.settings.ColorMath;

/**
 * The Glow bar: a pill that comes alive, like an assistant's prompt.
 * <ul>
 *   <li>Changing tabs, opening and unfolding light it up: its edges go soft and colored light runs
 *   around it and along the screen's edges, then it settles into a crisp pill.</li>
 *   <li>Folded, it's a small shape with color rising from its bottom, which breathes a few times.</li>
 *   <li>Dragged along, it splits: that shape under the finger, and the other tabs on round buttons
 *   that pop out from behind it.</li>
 * </ul>
 * Nothing here moves for long: at rest the bar isn't drawn again.
 */
final class ExpressiveGlow {
    /** How long the light takes to come up, and to be gone again, in seconds. */
    private static final float RISE = 0.22f, HOLD = 0.62f, END = 1.25f;
    /** One breath, in seconds, and how many the folded bar takes. */
    private static final float BREATH = 2.6f;
    private static final int BREATHS = 2;

    /** The light's colors along the way: mostly violet and blue, with a little of the rest. */
    private static final int[] LIGHT = {0xFF9466F5, 0xFF7C74FA, 0xFF3F8CFF, 0xFF7C74FA, 0xFF3F8CFF, 0xFF35C2A0, 0xFFF7C65A,
            0xFFF0688C, 0xFF9466F5};
    private static final float[] LIGHT_AT = {0f, 0.16f, 0.34f, 0.5f, 0.66f, 0.74f, 0.81f, 0.88f, 1f};
    /** How far the light's colors take to come round again. */
    private static final float LIGHT_SPAN_DP = 720;

    private static final float HALO_BLUR_DP = 14, SOFT_BLUR_DP = 9, EDGE_BLUR_DP = 34, EDGE_IN_DP = 5,
            EDGE_TOP_DP = 110;
    private static final float DOT_STEP_DP = 7;
    private static final int DOT_ROWS = 13;
    static final float MARK_DP = 46;

    private final float density;
    private ExpressiveLook look = ExpressiveLook.PLAIN;
    /** 1 while the bar is split into its round buttons, by a drag. */
    private final Spring split = new Spring(380f, 0.75f, 0.002f);
    /** 0 as the bar first shows, 1 once it has grown out to its size. */
    private final Spring enter = new Spring(260f, 0.8f, 0.002f);
    /** Seconds until it grows out: whatever covers the app as it opens is on its way out by then. */
    private float wait;
    private static final float WAIT = 0.2f;
    /** Seconds since the light came on; past {@link #END} it's off. */
    private float lit = END;
    /** How far along the light's colors are: goes on from one time to the next. */
    private float phase;
    private float breathing = BREATH * BREATHS;
    private boolean wasFolded;
    private Object last;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dots = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Matrix matrix = new Matrix();
    private final LinearGradient across, along;
    private final BlurMaskFilter haloBlur, edgeBlur;
    /** Blurs for the pill's edge, half a dp apart: made once each. */
    private final BlurMaskFilter[] soft = new BlurMaskFilter[(int) (SOFT_BLUR_DP * 2) + 1];
    private float[] row = new float[0];

    ExpressiveGlow(float density) {
        this.density = density;
        float span = LIGHT_SPAN_DP * density;
        across = new LinearGradient(0, 0, span, 0, LIGHT, LIGHT_AT, Shader.TileMode.REPEAT);
        along = new LinearGradient(0, 0, 0, span, LIGHT, LIGHT_AT, Shader.TileMode.REPEAT);
        haloBlur = new BlurMaskFilter(HALO_BLUR_DP * density, BlurMaskFilter.Blur.NORMAL);
        edgeBlur = new BlurMaskFilter(EDGE_BLUR_DP * density, BlurMaskFilter.Blur.NORMAL);
        dots.setStrokeCap(Paint.Cap.ROUND);
        dots.setStrokeWidth(1.6f * density);
    }

    void setLook(ExpressiveLook now) {
        if (now == look) return;
        look = now;
        split.tune(now.stiffness(380f), now.damping(0.75f));
        enter.tune(now.stiffness(260f), now.damping(0.8f));
    }

    // region Movement

    /** Off, until it shows again: then it grows out like the first time. */
    void reset() {
        split.snap(0f);
        enter.snap(0f);
        wait = 0f;
        lit = END;
        breathing = BREATH * BREATHS;
        wasFolded = false;
        last = null;
    }

    /** @param tab the tab the selection is on or heading for. @param jump without animating. @return whether anything moved */
    boolean step(float dt, Object tab, boolean dragged, boolean jump) {
        if (jump) {
            boolean moves = !atRest();
            split.snap(dragged ? 1f : 0f);
            enter.snap(1f);
            wait = 0f;
            lit = END;
            breathing = BREATH * BREATHS;
            last = tab;
            return moves;
        }
        if (last == null && tab != null) {
            wait = WAIT;
        } else if (tab != last && tab != null) {
            shine();
        }
        if (tab != null) last = tab;
        split.target = dragged ? 1f : 0f;
        if (atRest()) return false;
        if (wait > 0f && (wait -= dt) <= 0f) {
            wait = 0f;
            enter.target = 1f;
            shine();
        }
        split.step(dt);
        enter.step(dt);
        if (lit < END) {
            lit += dt;
            phase = (phase + dt * 0.55f) % 1f;
        }
        breathing = Math.min(BREATH * BREATHS, breathing + dt);
        return true;
    }

    /** Lit and still, for a picture of the bar. */
    void pose() {
        lit = (RISE + HOLD) / 2f;
        phase = 0.45f;
    }

    /** Lights it up. Already lit, it stays so for longer rather than starting over. */
    private void shine() {
        lit = lit >= END ? 0f : Math.min(lit, RISE);
    }

    boolean atRest() {
        return wait <= 0f && split.isAtRest() && enter.isAtRest() && lit >= END && breathing >= BREATH * BREATHS;
    }

    /** The fold to draw with, once {@code fold} from scrolling is known. */
    float fold(float fold, boolean animates) {
        if (fold > 0.9f && !wasFolded) {
            wasFolded = true;
            if (animates) breathing = 0f;
        } else if (fold < 0.85f && wasFolded) {
            wasFolded = false;
            breathing = BREATH * BREATHS;
            if (animates) shine();
        }
        return Math.max(fold, 1f - Math.min(1f, enter.value));
    }

    float split() {
        return Math.max(0f, split.value);
    }

    /** How bright the light is, 0 to 1. */
    static float brightness(float lit) {
        if (lit >= END || lit < 0f) return 0f;
        if (lit < RISE) return smooth(lit / RISE);
        return lit < HOLD ? 1f : 1f - smooth((lit - HOLD) / (END - HOLD));
    }

    float light() {
        return brightness(lit) * look.glow;
    }

    /** How high the color in the folded shape stands, around 1. */
    private float breath() {
        return 1f + 0.35f * (float) Math.sin(breathing / BREATH * 2 * Math.PI);
    }

    private static float smooth(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    // endregion

    // region Drawing

    /** How much of the small shape there is, rather than the pill. */
    static float shape(ExpressiveLayout at) {
        return Math.max(0f, Math.min(1f, Math.max(at.fold, at.split)));
    }

    /** The light on the screen's edges, given in the canvas's coordinates. */
    void drawEdges(Canvas canvas, boolean dark, float left, float top, float right, float bottom) {
        float bright = light();
        if (bright <= 0f || right <= left || !look.edges) return;
        float d = density, in = EDGE_IN_DP * d, out = EDGE_BLUR_DP * 2 * d;
        light.setMaskFilter(edgeBlur);
        light.setShader(across);
        light.setAlpha(Math.round((dark ? 235 : 215) * bright));
        shift(across, true);
        // Just past each edge, so only the soft side of it shows.
        rect.set(left - out, bottom - 2.2f * in, right + out, bottom + out);
        canvas.drawRect(rect, light);
        light.setShader(along);
        shift(along, false);
        // The sides end softly below the status bar, where Instagram's containers would cut them off.
        top = Math.min(bottom, top + EDGE_TOP_DP * d);
        light.setAlpha(Math.round((dark ? 190 : 165) * bright));
        rect.set(left - out, top, left + in - EDGE_BLUR_DP * 0.35f * d, bottom);
        canvas.drawRect(rect, light);
        rect.set(right - in + EDGE_BLUR_DP * 0.35f * d, top, right + out, bottom);
        canvas.drawRect(rect, light);

        // Rows of tiny dots over it, fainter further up.
        float step = DOT_STEP_DP * d;
        int n = (int) Math.ceil((right - left) / step) + 1;
        if (row.length != n * 2) row = new float[n * 2];
        dots.setColor(Color.WHITE);
        for (int r = 0; r < DOT_ROWS; r++) {
            float y = bottom - (r + 0.5f) * step;
            for (int i = 0; i < n; i++) {
                row[i * 2] = left + (i + (r % 2) * 0.5f) * step;
                row[i * 2 + 1] = y;
            }
            float fade = 1f - r / (float) DOT_ROWS;
            dots.setAlpha(Math.round(120 * bright * fade * fade));
            canvas.drawPoints(row, dots);
        }
    }

    private void shift(LinearGradient shader, boolean sideways) {
        float by = phase * LIGHT_SPAN_DP * density;
        matrix.setTranslate(sideways ? by : 0f, sideways ? 0f : -by);
        shader.setLocalMatrix(matrix);
    }

    /** The bar: its round buttons, the light around it, the pill, and the circle on the open tab. */
    void draw(Canvas canvas, ExpressiveLayout at, ExpressiveColors colors, float top, float height, ExpressivePainter painter) {
        float d = density * look.size, bright = light(), cy = top + height / 2f;
        drawButtons(canvas, at, colors, cy, painter);

        // As the small shape it's a little lower than the pill.
        float shape = shape(at), trim = 2 * d * shape;
        float l = at.bodyLeft, r = at.bodyRight, t = top + trim, b = top + height - trim, round = (b - t) / 2f;
        if (bright > 0f) {
            light.setMaskFilter(haloBlur);
            light.setShader(across);
            shift(across, true);
            light.setAlpha(Math.round(225 * bright));
            float grow = 3 * d * bright;
            rect.set(l - grow, t - grow, r + grow, b + grow);
            canvas.drawRoundRect(rect, round + grow, round + grow, light);
        }
        int body = colors.glowTop();
        rect.set(l, t, r, b);
        // The shadow goes as the edge turns soft, and comes back with it.
        if (bright < 1f) canvas.drawRoundRect(rect, round, round, painter.shadow(body, 1f - bright));
        float high = Math.min(1.3f, breath()) * shape;
        int low = ColorMath.mix(colors.glowBottom(), colors.deep, Math.min(1f, 0.92f * shape));
        int middle = ColorMath.mix(body, colors.deep, Math.max(0f, Math.min(1f, 0.3f * high)));
        paint.setShader(new LinearGradient(0, t, 0, b, new int[]{body, body, middle, low},
                new float[]{0f, Math.max(0.2f, 0.48f - 0.16f * high), 0.72f, 1f}, Shader.TileMode.CLAMP));
        int blur = Math.round(SOFT_BLUR_DP * 2 * bright);
        if (blur > 0 && soft[blur] == null) soft[blur] = new BlurMaskFilter(blur * d / 2f, BlurMaskFilter.Blur.NORMAL);
        paint.setMaskFilter(blur > 0 ? soft[blur] : null);
        canvas.drawRoundRect(rect, round, round, paint);
        paint.setMaskFilter(null);
        paint.setShader(null);

        for (int i = 0; i < at.count; i++) {
            float on = at.on[i], show = on * (1f - shape);
            if (show <= 0.01f) continue;
            float radius = MARK_DP / 2f * d * ExpressiveLayout.lerp(0.45f, 1f, at.opened(i))
                    * (1f - 0.08f * Math.max(0f, Math.min(1.5f, at.press)));
            paint.setColor(colors.mark);
            paint.setAlpha(Math.round(255 * Math.min(1f, show * 1.3f)));
            canvas.drawCircle(at.icon[i], cy, radius, paint);
        }
        paint.setAlpha(255);
    }

    private void drawButtons(Canvas canvas, ExpressiveLayout at, ExpressiveColors colors, float cy, ExpressivePainter painter) {
        if (at.split <= 0f || at.fold >= 1f) return;
        for (int i = 0; i < at.count; i++) {
            float size = at.button(i) * (1f - at.on[i]) * at.alpha[i];
            if (size <= 0.01f) continue;
            canvas.drawCircle(at.icon[i], cy, ExpressiveLayout.BUTTON_DP / 2f * density * look.size * size,
                    painter.shadow(colors.glowTop(), Math.min(1f, size)));
        }
    }

    // endregion
}
