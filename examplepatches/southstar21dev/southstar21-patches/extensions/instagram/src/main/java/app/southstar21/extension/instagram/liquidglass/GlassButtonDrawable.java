package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

/**
 * iOS 26 glass circle behind a header icon button (Home's + and heart, Explore's Saved and
 * More). On Android 13 and newer it is real glass, drawn by {@link HeaderGlass} (the circle
 * refracts the blurred content behind the header, and close neighbours bridge into each other).
 * Older versions, and canvases that are not hardware accelerated, get a plain translucent disc
 * with a faint rim.
 * <p>
 * It's hidden at the very top of the feed, so the icons blend into the header there, and shows
 * once the feed is scrolled ({@link #setReveal}). Pressing the button swells the circle and, since the
 * circle is the button's background, the icon with it; both spring back on release. The circle is
 * centered on the button and may be larger than it (its parents are told not to clip it).
 */
final class GlassButtonDrawable extends Drawable {
    /** A damped spring towards a target, stepped by hand. */
    static final class Spring {
        final float stiffness, damping, epsilon;
        float value, velocity, target;

        Spring(float stiffness, float dampingRatio, float epsilon) {
            this.stiffness = stiffness;
            this.damping = 2f * dampingRatio * (float) Math.sqrt(stiffness);
            this.epsilon = epsilon;
        }

        void snap(float v) {
            value = target = v;
            velocity = 0f;
        }

        boolean isAtRest() {
            return Math.abs(value - target) <= epsilon && Math.abs(velocity) <= epsilon * 10f;
        }

        void step(float dt) {
            float remaining = dt;
            while (remaining > 0f) {
                float h = Math.min(remaining, 1f / 240f);
                float force = -stiffness * (value - target) - damping * velocity;
                velocity += force * h;
                value += velocity * h;
                remaining -= h;
            }
            if (isAtRest()) {
                value = target;
                velocity = 0f;
            }
        }
    }

    /** How much a pressed button swells. */
    private static final float PRESS_SCALE = 1.10f;

    float diameter;
    boolean dark;
    private boolean pressed;
    /** 0 hidden, 1 fully shown. */
    float reveal;

    /** The press swell, which the controller applies to the button view (icon and circle alike). */
    final Spring scale = new Spring(420f, 0.62f, 0.0005f);
    final Spring press = new Spring(400f, 0.9f, 0.002f);
    /** The scale last written to the view, so Instagram's own scale is left alone at rest. */
    float appliedScale = 1f;
    /** The circle's center on the page, set by the controller each frame. */
    float pageX, pageY;
    /** False until {@link #setPlacement} stores a real center. */
    boolean placed;

    /** Used by {@link HeaderGlass}. */
    RenderNode node;
    RuntimeShader shader;
    RenderEffect effect;
    final float[] uniforms = new float[HeaderGlass.UNIFORMS];
    final float[] lastUniforms = new float[HeaderGlass.UNIFORMS];
    boolean uniformsSet;

    /** Jelly mode's motion of the circle, made with the first one, and whether it's the one in use. */
    private ButtonGrow grow;
    private boolean jelly;
    private boolean wasDown;
    private float lastReveal = Float.NaN;
    /** Where the finger is across the button and where it came down, NaN until it says so. */
    private float hotspot = Float.NaN, hotspotFrom = Float.NaN;
    /** How far the button is pulled over, as last written to the view. */
    float appliedPull;

    private final float density;
    private final HeaderGlass group;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** {@code button} no longer wears this circle. */
    void released(android.view.View button) {
        if (group != null) group.dropHost(button);
    }

    GlassButtonDrawable(float density, HeaderGlass group) {
        this.group = group;
        this.density = density;
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, 0.6f * density));
        scale.snap(1f);
        press.snap(0f);
    }

    void setDiameter(float diameter) {
        if (this.diameter == diameter) return;
        this.diameter = diameter;
        invalidateSelf();
    }

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidateSelf();
    }

    void setReveal(float reveal) {
        if (this.reveal == reveal) return;
        this.reveal = reveal;
        invalidateSelf();
    }

    void setPlacement(float pageX, float pageY) {
        if (Float.isNaN(pageX) || Float.isNaN(pageY)) return;
        this.pageX = pageX;
        this.pageY = pageY;
        placed = true;
    }

    /** The scale the button is drawn at: 1 at rest, a little more while pressed. */
    float scaleValue() {
        return jelly ? grow.swell.value : scale.value;
    }

    /** Whether Jelly mode moves it. */
    boolean jelly() {
        return jelly;
    }

    /** The circle's diameter now: Jelly mode grows it in. */
    float size() {
        return jelly ? diameter * grow.size() : diameter;
    }

    /** How much of the circle shows, 0 to 1. */
    float shown() {
        return jelly ? grow.shown() : reveal;
    }

    /** How far a finger pulls the button over, px. */
    float pull() {
        return jelly ? grow.pull() : 0f;
    }

    /** What the circle is stretched by, across and down. */
    float stretchX() {
        return jelly ? grow.stretchX() : 1f;
    }

    float stretchY() {
        return jelly ? grow.stretchY() : 1f;
    }

    /** Whether Jelly mode moves the circle from here on, asked as each motion starts. */
    private void chooseMotion(boolean down) {
        boolean starts = down != wasDown || reveal != lastReveal;
        if (!starts || jelly && !grow.atRest() || !scale.isAtRest()) return;
        boolean on = getCallback() instanceof View
                && LiquidGlassNavBarPatch.jelly(((View) getCallback()).getContext());
        if (on && !jelly) {
            if (grow == null) grow = new ButtonGrow(density);
            // A circle seen for the first time is as it is; it only grows with a scroll.
            grow.snap(Float.isNaN(lastReveal) ? reveal : lastReveal);
        }
        jelly = on;
    }

    @Override
    public void setHotspot(float x, float y) {
        super.setHotspot(x, y);
        // In the button's own coordinates, which go along as it's pulled and swollen around its middle.
        hotspot = (x - getBounds().exactCenterX()) * scaleValue() + pull();
        if (Float.isNaN(hotspotFrom)) hotspotFrom = hotspot;
    }

    /** Moves the springs on by {@code dt} seconds; true while they still move. */
    boolean step(float dt) {
        boolean down = pressed && reveal > 0.01f;
        chooseMotion(down);
        boolean growing = false;
        if (jelly) {
            if (!down) hotspotFrom = Float.NaN;
            float finger = down && !Float.isNaN(hotspotFrom) ? hotspot - hotspotFrom : 0f;
            grow.step(dt, reveal, down, finger);
            growing = !grow.atRest();
            if (growing) invalidateSelf();
        }
        wasDown = down;
        lastReveal = reveal;
        scale.target = down && !jelly ? PRESS_SCALE : 1f;
        press.target = down ? 1f : 0f;
        scale.step(dt);
        press.step(dt);
        return growing || !scale.isAtRest() || !press.isAtRest();
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean now = false;
        for (int s : state) {
            if (s == android.R.attr.state_pressed) now = true;
        }
        if (now == pressed) return false;
        pressed = now;
        if (!now) hotspotFrom = Float.NaN;
        invalidateSelf();
        return true;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty() || diameter <= 0 || shown() <= 0.01f) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && group != null
                && canvas.isHardwareAccelerated() && group.draw(canvas, this)) {
            return;
        }
        // Backdrop not ready, or no hardware canvas: still a circle behind the icon.
        drawFlat(canvas, b);
    }

    private void drawFlat(Canvas canvas, Rect b) {
        float r = size() / 2f;
        float reveal = shown();
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();

        // The header's Milk and Rim light (see GlassLook), kept by the group.
        if (group != null) group.syncLook();
        float milk = group != null ? group.milk : 1f;
        float rimLight = group != null ? group.rim : 1f;
        int fillAlpha = GlassLook.alpha((pressed ? 0xD0 : 0xB8) * milk);
        int fillColor = dark
                ? (pressed ? Color.argb(fillAlpha, 0x3A, 0x3A, 0x3E) : Color.argb(fillAlpha, 0x26, 0x26, 0x2A))
                : (pressed ? Color.argb(fillAlpha, 0xE8, 0xE8, 0xEC) : Color.argb(fillAlpha, 0xFF, 0xFF, 0xFF));
        int rimColor = dark ? Color.argb(GlassLook.alpha(0x2A * rimLight), 0xFF, 0xFF, 0xFF)
                : Color.argb(GlassLook.alpha(0x14 * rimLight), 0, 0, 0);
        fill.setColor(scaleAlpha(fillColor, reveal));
        rim.setColor(scaleAlpha(rimColor, reveal));

        int save = canvas.save();
        canvas.scale(stretchX(), stretchY(), cx, cy);
        canvas.drawCircle(cx, cy, r, fill);
        canvas.drawCircle(cx, cy, r - rim.getStrokeWidth() / 2f, rim);
        canvas.restoreToCount(save);
    }

    private static int scaleAlpha(int color, float factor) {
        return (color & 0x00FFFFFF) | (Math.round(Color.alpha(color) * factor) << 24);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public boolean getPadding(Rect padding) {
        padding.set(0, 0, 0, 0);
        return false;
    }
}
