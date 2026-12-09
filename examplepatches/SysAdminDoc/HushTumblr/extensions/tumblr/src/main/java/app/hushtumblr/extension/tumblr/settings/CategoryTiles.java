/*
 * Ported from https://github.com/SysAdminDoc/HushGram (GPL-3.0), CategoryTiles.java,
 * modified for HushTumblr (Tumblr), 2026.
 */
package app.hushtumblr.extension.tumblr.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;

import androidx.annotation.Nullable;

/**
 * The coloured tiles the main page's rows wear: a rounded square in a colour that says what the
 * category is about, with its glyph in white. A category's own page shows a larger one beside its
 * name. Every Hush package shares these colours, so a category looks the same from app to app.
 */
final class CategoryTiles {
    private CategoryTiles() { }

    /** A main page row's tile, its glyph's inset and its corners. */
    static final int TILE_DP = 30;
    static final int GLYPH_INSET_DP = 6;
    static final int RADIUS_DP = 8;
    /** The tile beside a category's name at the top of its page. */
    static final int HERO_TILE_DP = 44;
    static final int HERO_INSET_DP = 10;
    static final int HERO_RADIUS_DP = 12;

    /** Privacy, layout and the app's own settings. */
    static final int INDIGO = 0xFF6C6AE8;
    /** Posts, history. */
    static final int PURPLE = 0xFFB661E1;
    /** Pause, storage. */
    static final int GREEN = 0xFF46CC68;
    /** Feed. */
    static final int CYAN = 0xFF44B4E8;
    /** Links, tools. */
    static final int TEAL = 0xFF42B7CC;
    /** Support. */
    static final int PINK = 0xFFFF4064;
    /** Notifications, and If your account gets suspended. */
    static final int RED = 0xFFFF4C42;
    /** Report a problem. */
    static final int ORANGE = 0xFFFF9E17;
    /** The two view switches. */
    static final int GREY = 0xFF98989C;

    /** A main page tile in [color] with the white [glyph] (a {@link SettingsIcons} constant). */
    static Tile tile(Context context, String glyph, int color) {
        return new Tile(SettingsIcons.icon(context, glyph, Color.WHITE), color,
                dp(context, TILE_DP), dp(context, GLYPH_INSET_DP), dp(context, RADIUS_DP));
    }

    /** A main page tile in [color] with a glyph drawn in code. */
    static Tile tile(Context context, Drawable glyph, int color) {
        return new Tile(glyph, color, dp(context, TILE_DP), dp(context, GLYPH_INSET_DP), dp(context, RADIUS_DP));
    }

    /** The larger tile at the top of a category's page. */
    static Tile hero(Context context, String glyph, int color) {
        return new Tile(SettingsIcons.icon(context, glyph, Color.WHITE), color,
                dp(context, HERO_TILE_DP), dp(context, HERO_INSET_DP), dp(context, HERO_RADIUS_DP));
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    /** A rounded square in one colour with a glyph inset in it. */
    static final class Tile extends Drawable {
        final int color;
        final Drawable glyph;
        final int size;
        final int inset;
        final int radius;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF shape = new RectF();

        Tile(Drawable glyph, int color, int size, int inset, int radius) {
            this.glyph = glyph;
            this.color = color;
            this.size = size;
            this.inset = inset;
            this.radius = radius;
            fill.setColor(color);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            shape.set(bounds);
            // Scaled with the bounds, so a tile drawn larger or smaller keeps its proportions.
            float scale = size == 0 ? 1 : Math.min(bounds.width(), bounds.height()) / (float) size;
            canvas.drawRoundRect(shape, radius * scale, radius * scale, fill);
            int in = Math.round(inset * scale);
            glyph.setBounds(bounds.left + in, bounds.top + in, bounds.right - in, bounds.bottom - in);
            glyph.draw(canvas);
        }

        @Override public void setAlpha(int alpha) { fill.setAlpha(alpha); glyph.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /**
     * Small glyphs drawn in code: the long list, the grid and an exclamation mark. Each is drawn
     * in one colour on a 24 grid, the way the Material icons are.
     */
    static final class Glyph extends Drawable {
        static final int LIST = 0;
        static final int GRID = 1;
        static final int BANG = 2;
        /** The exclamation mark in a ring, the risk notice's icon. */
        static final int BANG_RING = 3;
        final int kind;
        final int color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Glyph(Context context, int kind, int color) {
            this.kind = kind;
            this.color = color;
            this.size = dp(context, 24);
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float unit = Math.min(bounds.width(), bounds.height()) / 24f;
            float left = bounds.left + (bounds.width() - 24 * unit) / 2f;
            float top = bounds.top + (bounds.height() - 24 * unit) / 2f;
            switch (kind) {
                case LIST:
                    paint.setStyle(Paint.Style.FILL);
                    for (int line = 0; line < 3; line++) {
                        float y = top + (6 + 6 * line) * unit;
                        canvas.drawCircle(left + 5 * unit, y, 1.6f * unit, paint);
                        canvas.drawRoundRect(left + 9 * unit, y - 1.2f * unit, left + 20 * unit, y + 1.2f * unit,
                                1.2f * unit, 1.2f * unit, paint);
                    }
                    break;
                case GRID:
                    paint.setStyle(Paint.Style.FILL);
                    for (int cell = 0; cell < 4; cell++) {
                        float x = left + (cell % 2 == 0 ? 4 : 13) * unit;
                        float y = top + (cell < 2 ? 4 : 13) * unit;
                        canvas.drawRoundRect(x, y, x + 7 * unit, y + 7 * unit, 1.5f * unit, 1.5f * unit, paint);
                    }
                    break;
                case BANG_RING:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2 * unit);
                    canvas.drawCircle(left + 12 * unit, top + 12 * unit, 9 * unit, paint);
                    // Falls through to draw the mark itself inside the ring.
                default:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.4f * unit);
                    canvas.drawLine(left + 12 * unit, top + 7 * unit, left + 12 * unit, top + 13.5f * unit, paint);
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(left + 12 * unit, top + 17 * unit, 1.4f * unit, paint);
                    break;
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
