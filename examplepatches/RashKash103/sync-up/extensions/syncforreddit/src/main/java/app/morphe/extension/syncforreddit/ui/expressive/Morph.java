package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A button's shape in the Expressive style, which changes as it is pressed and as it is chosen,
 * on Material's springs.
 *
 * <p>Each corner has a radius at rest, pressed, and chosen, as a share of the shape's height
 * (0.5 is fully round) or in pixels. A press squeezes the corners toward the pressed radius on
 * Material's fast spatial spring (damping 0.6, stiffness 800), and brings up the state layer on
 * its fast effects spring; letting go springs them back, overshooting a little, which is what
 * makes a press read as Expressive.
 */
final class Morph extends Drawable {
    /** Material 3 Expressive's fast spatial spring, for shape. */
    private static final float SHAPE_STIFFNESS = 800f;
    private static final float SHAPE_DAMPING = 0.6f;
    /** Its fast effects spring, for color, which does not overshoot. */
    private static final float COLOR_STIFFNESS = 3800f;
    private static final float COLOR_DAMPING = 1f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float[] radii = new float[8];

    /** Corner radii, top-left, top-right, bottom-right, bottom-left, at rest, pressed, chosen. */
    final float[] rest = new float[4];
    final float[] pressed = new float[4];
    final float[] chosenRadii = new float[4];
    /** Whether the radii are shares of the height rather than pixels. */
    boolean shares = true;

    /** The fill at rest and chosen; 0 for none, as for a button with no container. */
    int fill;
    int chosenFill;
    /** The state layer drawn over the shape while pressed. */
    int layer;
    /** Insets from the bounds, left, top, right, bottom, in pixels. */
    final float[] inset = new float[4];
    /** Where set, the shape is a square this many pixels across, centered in the bounds. */
    float square;
    /** Where set, the shape is no taller than this, centered down the bounds. */
    float tallest;

    private boolean isPressed;
    private boolean isChosen;

    private final Spring press = new Spring(SHAPE_STIFFNESS, SHAPE_DAMPING);
    private final Spring choose = new Spring(SHAPE_STIFFNESS, SHAPE_DAMPING);
    private final Spring shade = new Spring(COLOR_STIFFNESS, COLOR_DAMPING);
    private final Spring tone = new Spring(COLOR_STIFFNESS, COLOR_DAMPING);

    /** Says whether the button is chosen, such as a vote cast. */
    void chosen(boolean chosen) {
        if (isChosen == chosen) return;
        isChosen = chosen;
        choose.target = chosen ? 1f : 0f;
        tone.target = choose.target;
        invalidateSelf();
    }

    /** Jumps to the chosen state without moving there, for a row bound afresh. */
    void settleChosen(boolean chosen) {
        isChosen = chosen;
        choose.jump(chosen ? 1f : 0f);
        tone.jump(chosen ? 1f : 0f);
        invalidateSelf();
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(@NonNull int[] state) {
        boolean down = false;
        for (int at : state) {
            if (at == android.R.attr.state_pressed) down = true;
        }
        if (down == isPressed) return false;
        isPressed = down;
        press.target = down ? 1f : 0f;
        shade.target = press.target;
        invalidateSelf();
        return true;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        boolean moving = press.step(now) | choose.step(now) | shade.step(now) | tone.step(now);
        Rect bounds = getBounds();
        rect.set(bounds.left + inset[0], bounds.top + inset[1], bounds.right - inset[2],
                bounds.bottom - inset[3]);
        if (square > 0) {
            float cx = rect.centerX();
            float cy = rect.centerY();
            float half = Math.min(square, Math.min(rect.width(), rect.height())) / 2f;
            rect.set(cx - half, cy - half, cx + half, cy + half);
        }
        if (tallest > 0 && rect.height() > tallest) {
            float cy = rect.centerY();
            rect.top = cy - tallest / 2f;
            rect.bottom = cy + tallest / 2f;
        }
        float tall = rect.height();
        float p = press.value;
        float c = choose.value;
        for (int corner = 0; corner < 4; corner++) {
            float at = rest[corner] + (chosenRadii[corner] - rest[corner]) * c;
            at = at + (pressed[corner] - at) * p;
            float px = shares ? at * tall : at;
            px = Math.max(0f, Math.min(px, Math.min(rect.width(), tall) / 2f));
            radii[corner * 2] = px;
            radii[corner * 2 + 1] = px;
        }
        path.reset();
        path.addRoundRect(rect, radii, Path.Direction.CW);
        int body = fill == 0 && chosenFill == 0 ? 0
                : Colors.blend(fill, chosenFill, clamp(tone.value))
                        | (Math.round(255 * mixAlpha(fill, chosenFill, clamp(tone.value))) << 24);
        if ((body >>> 24) > 0) {
            paint.setColor(body);
            canvas.drawPath(path, paint);
        }
        float shown = clamp(shade.value);
        if (shown > 0.01f && (layer >>> 24) > 0) {
            paint.setColor(Colors.withAlpha(layer, Math.round((layer >>> 24) * shown)));
            canvas.drawPath(path, paint);
        }
        if (moving) invalidateSelf();
    }

    private static float mixAlpha(int from, int to, float share) {
        float a = (from >>> 24) / 255f;
        float b = (to >>> 24) / 255f;
        return a + (b - a) * share;
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    /** A spring from where it is to a target, stepped by the frames it is drawn in. */
    static final class Spring {
        private final float stiffness;
        private final float damping;
        float value;
        float target;
        private float velocity;
        private long last;

        Spring(float stiffness, float dampingRatio) {
            this.stiffness = stiffness;
            // Damping ratio to the damping coefficient, for a unit mass.
            this.damping = 2f * dampingRatio * (float) Math.sqrt(stiffness);
        }

        void jump(float to) {
            value = to;
            target = to;
            velocity = 0f;
            last = 0;
        }

        /** @return Whether it is still moving. */
        boolean step(long now) {
            if (last == 0) last = now;
            float left = Math.min(0.05f, (now - last) / 1000f);
            last = now;
            if (Math.abs(value - target) < 0.001f && Math.abs(velocity) < 0.01f) {
                value = target;
                velocity = 0f;
                last = 0;
                return false;
            }
            // A few small steps per frame keep a stiff spring stable.
            while (left > 0) {
                float dt = Math.min(left, 0.004f);
                float force = -stiffness * (value - target) - damping * velocity;
                velocity += force * dt;
                value += velocity * dt;
                left -= dt;
            }
            return true;
        }
    }
}
