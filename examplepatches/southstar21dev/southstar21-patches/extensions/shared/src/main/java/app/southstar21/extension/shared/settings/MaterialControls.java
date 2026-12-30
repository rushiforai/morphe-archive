package app.southstar21.extension.shared.settings;

import android.animation.TimeInterpolator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * The menu's Material 3 Expressive colors, and its switch and slider drawn that way, with Material's published sizes
 * and springs ({@link Fluid#setMaterialControls}).
 * <ul>
 *   <li>Switch: an outlined 52 by 32 dp track with a small thumb, which fills and grows a check mark
 *   as it turns on. Held, the thumb grows.</li>
 *   <li>Slider: a thick track in two parts with a gap between them for a tall thin handle, which gets
 *   thinner while it's held. A dot marks the track's end, another the default.</li>
 * </ul>
 */
public final class MaterialControls {
    /** The Material roles the two use, for one theme. */
    public static final class Colors {
        final int primary, onPrimary, primaryContainer, onPrimaryContainer, secondaryContainer,
                surfaceHighest, outline, onSurfaceVariant;
        /** The menu's own: its page, its cards, its words, and a second color to set some icons apart. */
        final int page, card, onSurface, tertiaryContainer, onTertiaryContainer;
        /** The menu's own accent takes the place of the primary color: see {@link #with}. */
        final boolean followsAccent;

        public Colors(int primary, int onPrimary, int primaryContainer, int onPrimaryContainer,
                      int secondaryContainer, int surfaceHighest, int outline, int onSurfaceVariant,
                      int page, int card, int onSurface, int tertiaryContainer, int onTertiaryContainer,
                      boolean followsAccent) {
            this.primary = primary;
            this.onPrimary = onPrimary;
            this.primaryContainer = primaryContainer;
            this.onPrimaryContainer = onPrimaryContainer;
            this.secondaryContainer = secondaryContainer;
            this.surfaceHighest = surfaceHighest;
            this.outline = outline;
            this.onSurfaceVariant = onSurfaceVariant;
            this.page = page;
            this.card = card;
            this.onSurface = onSurface;
            this.tertiaryContainer = tertiaryContainer;
            this.onTertiaryContainer = onTertiaryContainer;
            this.followsAccent = followsAccent;
        }

        /** These colors, with {@code accent} as the primary one if they follow the menu's accent. */
        Colors with(int accent) {
            if (!followsAccent) return this;
            int on = ColorMath.luminance(accent) > 0.6f ? 0xFF1B1B1F : Color.WHITE;
            return new Colors(accent, on, ColorMath.mix(on, accent, 0.25f), accent,
                    ColorMath.mix(surfaceHighest, accent, 0.22f), surfaceHighest, outline, onSurfaceVariant,
                    page, card, onSurface, tertiaryContainer, onTertiaryContainer, false);
        }
    }

    /** Says which colors to draw in, light or dark, or null while the menu isn't in this style. */
    public interface Source {
        /** Asked on every frame: keep the colors rather than making them each time. */
        Colors colors(boolean dark);
    }

    /** Material's fast spring (stiffness 800, damping 0.6): goes a little past its end and comes back. */
    public static final TimeInterpolator SPRING = t -> {
        if (t >= 1f) return 1f;
        double w = Math.sqrt(800), z = 0.6, s = t * MaterialControls.SPRING_MS / 1000.0;
        double wd = w * Math.sqrt(1 - z * z);
        return (float) (1 - Math.exp(-z * w * s) * (Math.cos(wd * s) + z * w / wd * Math.sin(wd * s)));
    };
    /** How long that spring takes to settle. */
    public static final int SPRING_MS = 340;

    static final float SWITCH_W = 52, SWITCH_H = 32;
    private static final float THUMB_OFF = 16, THUMB_ON = 24, THUMB_HELD = 28;
    /** How far the switch's thumb travels, in dp: its center stays half the track's height in. */
    static final float SWITCH_TRAVEL = SWITCH_W - SWITCH_H;

    static final float HANDLE_W = 4, HANDLE_HELD_W = 2, HANDLE_H = 44;
    private static final float TRACK_H = 16, GAP = 6, INNER_ROUND = 2, DOT = 4;

    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final float[] corners = new float[8];
    private Colors asked, used;
    private int usedAccent;

    MaterialControls(float density) {
        this.density = density;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
    }

    /** {@code colors} over the control's own {@code accent}, kept until either changes. */
    Colors resolve(Colors colors, int accent) {
        if (colors != asked || accent != usedAccent) {
            asked = colors;
            usedAccent = accent;
            used = colors.with(accent);
        }
        return used;
    }

    /**
     * The switch, its track filling {@code w} by {@code h}.
     *
     * @param position 0 off, 1 on, and a little past either while it springs
     * @param held     0 at rest, 1 held
     */
    void drawSwitch(Canvas canvas, Colors c, float w, float h, float position, float held, boolean rtl) {
        float d = density, on = ColorMath.clamp(position, 0f, 1f), press = ColorMath.clamp(held, 0f, 1f);
        paint.setColor(ColorMath.mix(c.surfaceHighest, c.primary, on));
        rect.set(0, 0, w, h);
        canvas.drawRoundRect(rect, h / 2f, h / 2f, paint);
        line.setStrokeWidth(2 * d);
        line.setColor(ColorMath.mix(c.outline, c.primary, on));
        rect.inset(d, d);
        canvas.drawRoundRect(rect, h / 2f - d, h / 2f - d, line);

        float x = h / 2f + (w - h) * position;
        if (rtl) x = w - x;
        float size = ColorMath.lerp(ColorMath.lerp(THUMB_OFF, THUMB_ON, on), THUMB_HELD, held) * d;
        paint.setColor(ColorMath.mix(ColorMath.mix(c.outline, c.onSurfaceVariant, press),
                ColorMath.mix(c.onPrimary, c.primaryContainer, press), on));
        canvas.drawCircle(x, h / 2f, size / 2f, paint);

        // The check mark comes in over the second half, with the thumb.
        float show = ColorMath.clamp(on * 2f - 1f, 0f, 1f);
        if (show <= 0f) return;
        float u = 16f / 24f * d * show;
        path.rewind();
        path.moveTo(x - 6.5f * u, h / 2f + 0.5f * u);
        path.lineTo(x - 2f * u, h / 2f + 5f * u);
        path.lineTo(x + 6.5f * u, h / 2f - 4.5f * u);
        line.setColor(c.onPrimaryContainer);
        line.setAlpha(Math.round(255 * show));
        canvas.drawPath(path, line);
    }

    /**
     * The slider's track and handle.
     *
     * @param x     the handle's center, from the start edge
     * @param y     the middle of the track
     * @param stock where the default sits, from the start edge, or negative for no mark
     * @param held  0 at rest, 1 held
     */
    void drawSlider(Canvas canvas, Colors c, float w, float x, float y, float stock, float held, boolean rtl) {
        float d = density, half = TRACK_H * d / 2f;
        canvas.save();
        if (rtl) canvas.scale(-1f, 1f, w / 2f, 0f);
        float handle = Math.max(1f, ColorMath.lerp(HANDLE_W, HANDLE_HELD_W, held)) * d / 2f;
        float before = x - handle - GAP * d, after = x + handle + GAP * d;
        part(canvas, 0f, before, y, half, true, c.primary);
        part(canvas, after, w, y, half, false, c.secondaryContainer);

        float r = DOT * d / 2f, end = w - half;
        // Where the two dots would touch, the default's is the one worth seeing.
        boolean crowded = stock >= 0f && Math.abs(stock - end) < 3 * r;
        if (!crowded && end - r > after) dot(canvas, end, y, r, c.primary);
        if (stock >= 0f) {
            float at = ColorMath.clamp(stock, half, end);
            if (at + r < before) dot(canvas, at, y, r, c.onPrimary);
            else if (at - r > after) dot(canvas, at, y, r, c.primary);
        }
        paint.setColor(c.primary);
        rect.set(x - handle, y - HANDLE_H * d / 2f, x + handle, y + HANDLE_H * d / 2f);
        canvas.drawRoundRect(rect, handle, handle, paint);
        canvas.restore();
    }

    private void dot(Canvas canvas, float x, float y, float r, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, r, paint);
    }

    /** One part of the track: round at the slider's end, nearly square by the handle. */
    private void part(Canvas canvas, float left, float right, float y, float half, boolean start, int color) {
        if (right - left <= 0f) return;
        float inner = INNER_ROUND * density;
        for (int i = 0; i < 8; i++) {
            boolean leftSide = i < 2 || i > 5;
            corners[i] = leftSide == start ? half : inner;
        }
        rect.set(left, y - half, right, y + half);
        path.rewind();
        path.addRoundRect(rect, corners, Path.Direction.CW);
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }
}
