package app.southstar21.extension.shared.bar;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;

import app.southstar21.extension.shared.settings.ExpressiveShapes;
import app.southstar21.extension.shared.settings.ColorMath;

/** Draws a Material 3 Expressive bar as {@link ExpressiveLayout} places it, all but the icons. */
final class ExpressivePainter {
    /** Each tab's shape, by its place in the bar. */
    private static final int[] SHAPES = {ExpressiveShapes.COOKIE_9, ExpressiveShapes.SUNNY,
            ExpressiveShapes.CLOVER, ExpressiveShapes.COOKIE_4, ExpressiveShapes.CIRCLE,
            ExpressiveShapes.COOKIE_7, ExpressiveShapes.COOKIE_12};

    private static final float ROUND_DP = 30, TILE_ROUND_DP = 12;
    /** The docked bar's pill, and where it and the name under it are from the bar's top. */
    private static final float MARK_WIDTH_DP = 64, MARK_HEIGHT_DP = 32, MARK_TOP_DP = 6, NAME_TOP_DP = 42;

    private final float screen;
    /** The screen's density, times the size the bar is set to. */
    private float density;
    private ExpressiveLook look = ExpressiveLook.PLAIN;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float[] corners = new float[8];
    /** The glow bar's movement and drawing. */
    final ExpressiveGlow glow;
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);

    ExpressivePainter(float density) {
        this.density = this.screen = density;
        this.glow = new ExpressiveGlow(density);
    }

    /** What the garage has set for the bars. */
    void setLook(ExpressiveLook look) {
        this.look = look;
        density = screen * look.size;
        glow.setLook(look);
    }

    /** The paint names are drawn with: 15sp on the open tab, 12sp under the docked bar's icons. */
    TextPaint namePaint(int kind, float fontScale, boolean bold) {
        // Large font sizes grow the names a little, as far as the bar's height has room for.
        text.setTextSize((kind == ExpressiveLayout.DOCKED ? 12 : 15) * density * Math.max(0.85f, Math.min(1.2f, fontScale)));
        text.setTypeface(bold ? BOLD : MEDIUM);
        return text;
    }

    /** The icons' center from the bar's top. */
    static float iconCenterDp(int kind, boolean names) {
        if (kind == ExpressiveLayout.DOCKED && names) return MARK_TOP_DP + MARK_HEIGHT_DP / 2;
        return ExpressiveLayout.heightDp(kind) / 2f;
    }

    /**
     * @param tabs   which tab each is (the first one is 0), left to right
     * @param names  each tab's name, or null for none
     * @param top    the bar's top; its height is {@link ExpressiveLayout#heightDp}
     * @param bottom how far down the docked bar goes on, under the navigation area
     */
    void draw(Canvas canvas, ExpressiveLayout at, ExpressiveColors colors, int[] tabs, CharSequence[] names,
              float fontScale, boolean rtl, float top, float bottom) {
        if (at.count == 0) return;
        float height = ExpressiveLayout.heightDp(at.kind) * density;
        ExpressiveColors.Bar c = colors.bar(at.kind, look.fill);
        fill.setStyle(Paint.Style.FILL);
        switch (at.kind) {
            case ExpressiveLayout.TOOLBAR:
                pill(canvas, at.left, top, at.right, top + height, round(height / 2f), c.bar);
                drawShape(canvas, at, c, tabs, top + height / 2f);
                break;
            case ExpressiveLayout.GROUP:
                drawTiles(canvas, at, c, top, height);
                break;
            case ExpressiveLayout.NAMED:
                pill(canvas, at.left, top, at.right, top + height, round(height / 2f), c.bar);
                drawNamed(canvas, at, c, names, fontScale, rtl, top, height);
                break;
            case ExpressiveLayout.GLOW:
                glow.draw(canvas, at, colors, top, height, this);
                break;
            default:
                fill.setColor(c.bar);
                canvas.drawRect(at.left, top, at.right, bottom, fill);
                drawDocked(canvas, at, c, names, fontScale, top, height);
        }
    }

    private int shape(int tab) {
        return look.shape >= 0 ? look.shape : SHAPES[tab % SHAPES.length];
    }

    /** {@code radius} as round as the garage has it: from a hint of a corner to all of it. */
    float round(float radius) {
        return round(radius, look.corners);
    }

    static float round(float radius, float corners) {
        return radius * (0.2f + 0.8f * corners);
    }

    private void drawShape(Canvas canvas, ExpressiveLayout at, ExpressiveColors.Bar c, int[] tabs, float cy) {
        float selected = selected(at);
        if (selected <= 0f) return;
        float p = Math.max(0f, Math.min(at.count - 1, at.position));
        int from = (int) p, to = Math.min(at.count - 1, from + 1);
        float slot = at.count > 1 && at.fold < 0.01f ? at.tabRight[0] - at.tabLeft[0]
                : ExpressiveLayout.SLOT_DP * look.spread * density;
        // It dips while held, and never grows past the bar.
        float radius = Math.min(ExpressiveLayout.SHAPE_DP * density, slot - 4 * density) / 2f
                * (1f - 0.1f * Math.max(0f, Math.min(1.5f, at.press)));
        ExpressiveShapes.path(path, shape(tabs[from]), shape(tabs[to]), p - from, at.mark, cy, radius,
                look.spin ? 90f * at.position : 0f);
        fill.setColor(ColorMath.mix(c.bar, c.mark, selected));
        canvas.drawPath(path, fill);
    }

    private void drawTiles(Canvas canvas, ExpressiveLayout at, ExpressiveColors.Bar c, float top, float height) {
        // Every shadow first, or one tile's would lie on the next.
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < at.count; i++) {
                float width = at.tabRight[i] - at.tabLeft[i];
                if (width <= 0f || at.alpha[i] <= 0f) continue;
                float inner = round(ExpressiveLayout.lerp(TILE_ROUND_DP, ROUND_DP, at.on[i]) * density);
                float l = i == 0 ? round(ROUND_DP * density) : inner, r = i == at.count - 1 ? round(ROUND_DP * density) : inner;
                corners[0] = corners[1] = corners[6] = corners[7] = l;
                corners[2] = corners[3] = corners[4] = corners[5] = r;
                rect.set(at.tabLeft[i], top, at.tabRight[i], top + height);
                path.rewind();
                path.addRoundRect(rect, corners, Path.Direction.CW);
                int color = ColorMath.mix(c.bar, c.mark, at.on[i]);
                Paint paint = pass == 0 ? shadow(color, at.alpha[i]) : fill;
                if (pass == 1) {
                    fill.setColor(color);
                    fill.setAlpha(Math.round(255 * at.alpha[i]));
                }
                canvas.drawPath(path, paint);
            }
        }
        fill.setAlpha(255);
    }

    private void drawNamed(Canvas canvas, ExpressiveLayout at, ExpressiveColors.Bar c, CharSequence[] names,
                           float fontScale, boolean rtl, float top, float height) {
        float pad = ExpressiveLayout.NAMED_PAD_DP * density;
        // The pill dips while a tab is held, like the toolbar's shape.
        float dip = 2 * density * Math.max(0f, Math.min(1.5f, at.press));
        TextPaint paint = namePaint(at.kind, fontScale, true);
        paint.setTextAlign(rtl ? Paint.Align.RIGHT : Paint.Align.LEFT);
        paint.setColor(c.on);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float baseline = top + height / 2f - (fm.ascent + fm.descent) / 2f;
        for (int i = 0; i < at.count; i++) {
            if (at.on[i] <= 0.02f) continue;
            float inset = dip * at.on[i];
            rect.set(at.tabLeft[i] + inset, top + pad + inset, at.tabRight[i] - inset, top + height - pad - inset);
            float r = round(Math.min(rect.width(), rect.height()) / 2f);
            fill.setColor(ColorMath.mix(c.bar, c.mark, Math.min(1f, at.on[i] * 1.4f)));
            canvas.drawRoundRect(rect, r, r, fill);
            // The name comes in over the second half, once its tab has opened enough for it.
            float show = Math.max(0f, at.on[i] * 2f - 1f);
            if (at.foldedMost > 0f) show *= Math.max(0f, 1f - 2f * at.fold);
            if (show <= 0f || names[i] == null) continue;
            canvas.save();
            canvas.clipRect(at.tabLeft[i] + 8 * density, top, at.tabRight[i] - 8 * density, top + height);
            paint.setAlpha(Math.round(255 * show));
            float gap = ExpressiveLayout.NAMED_TEXT_DP * density;
            canvas.drawText(names[i], 0, names[i].length(), at.icon[i] + (rtl ? -gap : gap), baseline, paint);
            canvas.restore();
        }
    }

    private void drawDocked(Canvas canvas, ExpressiveLayout at, ExpressiveColors.Bar c, CharSequence[] names,
                            float fontScale, float top, float height) {
        float cy = top + iconCenterDp(at.kind, names != null) * density;
        for (int i = 0; i < at.count; i++) {
            float on = at.on[i];
            if (on > 0f) {
                // Grows out from behind the icon.
                float w = Math.min(MARK_WIDTH_DP * density, at.tabRight[i] - at.tabLeft[i])
                        * ExpressiveLayout.lerp(0.35f, 1f, on) * (1f - 0.06f * Math.max(0f, at.press));
                float h = MARK_HEIGHT_DP * density;
                rect.set(at.icon[i] - w / 2f, cy - h / 2f, at.icon[i] + w / 2f, cy + h / 2f);
                fill.setColor(c.mark);
                fill.setAlpha(Math.round(255 * Math.min(1f, on * 1.5f)));
                canvas.drawRoundRect(rect, h / 2f, h / 2f, fill);
                fill.setAlpha(255);
            }
            if (names == null || names[i] == null) continue;
            TextPaint paint = namePaint(at.kind, fontScale, on > 0.5f);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setColor(ColorMath.mix(c.name, c.openName, on));
            canvas.drawText(names[i], 0, names[i].length(), at.icon[i],
                    top + NAME_TOP_DP * density - paint.getFontMetrics().ascent * 0.86f, paint);
        }
    }

    /** How much of a selection the bar shows: all of it, but none with no tab selected. */
    private static float selected(ExpressiveLayout at) {
        float sum = 0f;
        for (int i = 0; i < at.count; i++) sum += at.on[i];
        return Math.min(1f, sum);
    }

    private void pill(Canvas canvas, float l, float t, float r, float b, float radius, int color) {
        rect.set(l, t, r, b);
        canvas.drawRoundRect(rect, radius, radius, shadow(color, 1f));
    }

    /**
     * Draws a shape in {@code color} with a floating bar's soft shadow. Drawn here, not by the
     * system: it follows every shape.
     */
    Paint shadow(int color, float alpha) {
        if (shade == 0f) {
            shadow.clearShadowLayer();
            shadow.setColor(color);
            shadow.setAlpha(Math.round(255 * alpha));
            return shadow;
        }
        shadow.setColor(color);
        shadow.setAlpha(Math.round(255 * alpha));
        shadow.setShadowLayer(SHADOW_BLUR_DP * screen, 0f, SHADOW_DOWN_DP * screen,
                Color.argb(Math.round(0x47 * alpha * look.shadow), 0, 0, 0));
        return shadow;
    }

    /** 0 while something else has drawn the shadow already ({@link ExpressiveBar#drawBeside}). */
    float shade = 1f;

    static final float SHADOW_BLUR_DP = 7, SHADOW_DOWN_DP = 2;
}
