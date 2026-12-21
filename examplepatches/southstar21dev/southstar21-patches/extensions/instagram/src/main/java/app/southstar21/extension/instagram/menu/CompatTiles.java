package app.southstar21.extension.instagram.menu;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import app.southstar21.extension.instagram.ui.Logo;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.menu.CompatTiles;

/** The Compatibility page's pictures: letter tiles for the other patch sets, our mark, the glow. */
final class CompatTiles {
    private static final Typeface BOLD = Typeface.create(Typeface.DEFAULT, Typeface.BOLD);

    private CompatTiles() {
    }

    /** The color of another patch set's tile. */
    static int colorOf(String source) {
        return "Piko".equals(source) ? 0xFF12A57A : 0xFFFF7A00;
    }

    /** A rounded square in a soft gradient of {@code color} with {@code letter} in white. */
    static Drawable letter(String letter, int color) {
        return new Base() {
            private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF r = new RectF();
            private int shaderSize = -1;

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                r.set(b.left, b.top, b.left + s, b.top + s);
                // The gradient only depends on where the square is: rebuilt when that moves.
                int key = (b.left * 31 + b.top) * 31 + (int) s;
                if (key != shaderSize) {
                    shaderSize = key;
                    fill.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom,
                            lighten(color, 0.3f), color, Shader.TileMode.CLAMP));
                }
                fill.setAlpha(alpha);
                canvas.drawRoundRect(r, s * 0.3f, s * 0.3f, fill);
                ink.setColor(Color.WHITE);
                ink.setAlpha(alpha);
                ink.setTypeface(BOLD);
                ink.setTextAlign(Paint.Align.CENTER);
                ink.setTextSize(s * 0.48f);
                float base = r.centerY() - (ink.descent() + ink.ascent()) / 2f;
                canvas.drawText(letter, r.centerX(), base, ink);
            }
        };
    }

    /** Our mark, cream on a dark roast tile, as the logo kit's plain tile. */
    static Drawable mark() {
        return new Base() {
            private final Paint tile = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint digits = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path[] paths = Logo.mark();
            private final RectF box = new RectF();
            private final RectF r = new RectF();

            {
                RectF one = new RectF();
                for (Path path : paths) {
                    path.computeBounds(one, true);
                    box.union(one);
                }
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                r.set(b.left, b.top, b.left + s, b.top + s);
                tile.setColor(0xFF1F1A17);
                tile.setAlpha(alpha);
                canvas.drawRoundRect(r, s * 0.3f, s * 0.3f, tile);
                // The kit's clear space: the mark spans about 80% of the tile's width.
                float scale = s * 0.8f / box.width();
                canvas.save();
                canvas.translate(r.centerX() - box.centerX() * scale, r.centerY() - box.centerY() * scale);
                canvas.scale(scale, scale);
                ring.setColor(0xFFE6D8B8);
                ring.setAlpha(alpha);
                digits.setColor(0xFFF5ECD7);
                digits.setAlpha(alpha);
                canvas.drawPath(paths[0], ring);
                canvas.drawPath(paths[1], digits);
                canvas.restore();
            }
        };
    }

    /** A topic's tile, drawn like a patch's: a soft gradient squircle with a two-tone white shape. */
    static Drawable topic(android.content.Context context, String kind, int color) {
        return PatchIcons.topicTile(kind, color, context.getResources().getDisplayMetrics().density, 34);
    }

    /** Two soft lights behind the page's header: the other set's color on the left, ours on the right. */
    static Drawable glow(int left, int right, boolean dark) {
        return new Base() {
            private final Paint paint = new Paint();

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.isEmpty()) return;
                int a = dark ? 0x4D : 0x26;
                // Each light fades out well inside the bounds, so no edge of them shows.
                float cy = b.top + b.height() * 0.3f;
                float rad = Math.min(b.width() * 0.24f, (cy - b.top) / 0.75f);
                drawLight(canvas, b, b.exactCenterX() - rad * 0.7f, cy, rad, left, a);
                drawLight(canvas, b, b.exactCenterX() + rad * 0.7f, cy, rad, right, a);
            }

            private void drawLight(Canvas canvas, Rect b, float cx, float cy, float rad, int color, int a) {
                int c = (color & 0x00FFFFFF) | (a << 24);
                paint.setShader(new RadialGradient(cx, cy, rad, c, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
                Matrix squash = new Matrix();
                squash.setScale(1f, 0.75f, cx, cy);
                paint.getShader().setLocalMatrix(squash);
                canvas.drawRect(b, paint);
            }
        };
    }

    private static int lighten(int color, float amount) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.rgb(r + Math.round((255 - r) * amount), g + Math.round((255 - g) * amount),
                b + Math.round((255 - b) * amount));
    }

    private abstract static class Base extends Drawable {
        int alpha = 255;

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
