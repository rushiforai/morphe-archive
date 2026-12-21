package app.southstar21.extension.instagram.community;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import app.southstar21.extension.shared.settings.SystemColors;

/**
 * The built-in avatars: a white sign on a colored disc, so no one uploads a picture and none is
 * stored. The server keeps only the number (0 to 11).
 */
public final class Avatars {
    public static final int COUNT = 12;

    private static final int[] COLORS = {
            SystemColors.INSTAGRAM_BLUE, SystemColors.INDIGO, SystemColors.GREEN, SystemColors.ORANGE, SystemColors.PINK, SystemColors.GREEN_LIGHT,
            SystemColors.PURPLE, 0xFF40C8E0, 0xFFFF6B35, 0xFF8E8E93, 0xFFE0B400, SystemColors.BLUE,
    };

    private Avatars() {
    }

    public static int color(int index) {
        return COLORS[Math.floorMod(index, COUNT)];
    }

    private static int lighten(int c, float t) {
        int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF;
        return 0xFF000000 | (Math.round(r + (255 - r) * t) << 16) | (Math.round(g + (255 - g) * t) << 8)
                | Math.round(b + (255 - b) * t);
    }

    public static Drawable drawable(int index) {
        return new AvatarDrawable(Math.floorMod(index, COUNT));
    }

    private static final class AvatarDrawable extends Drawable {
        private final int index;
        private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float shadedFor = -1f;

        AvatarDrawable(int index) {
            this.index = index;
            disc.setColor(COLORS[index]);
            ink.setColor(0xFFFFFFFF);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            shadedFor = -1f;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float size = Math.min(b.width(), b.height());
            float cx = b.exactCenterX(), cy = b.exactCenterY();
            if (shadedFor != size) {
                // Like the menu's patch icons: a soft fall from a lighter top to the color, no glass.
                shadedFor = size;
                int c = COLORS[index];
                disc.setShader(new LinearGradient(0, cy - size / 2f, 0, cy - size / 2f + size * 0.75f,
                        lighten(c, 0.28f), c, Shader.TileMode.CLAMP));
            }
            canvas.drawCircle(cx, cy, size / 2f, disc);
            canvas.save();
            // The sign in a 24 unit box, 62% of the disc.
            float s = size * 0.62f / 24f;
            canvas.translate(cx - 12 * s, cy - 12 * s);
            canvas.scale(s, s);
            sign(canvas);
            canvas.restore();
        }

        private void sign(Canvas c) {
            Path p = new Path();
            ink.setStyle(Paint.Style.FILL);
            switch (index) {
                case 0: // star
                    p.moveTo(12, 4);
                    p.lineTo(14.2f, 9);
                    p.lineTo(19.5f, 9.5f);
                    p.lineTo(15.5f, 13.1f);
                    p.lineTo(16.7f, 18.4f);
                    p.lineTo(12, 15.6f);
                    p.lineTo(7.3f, 18.4f);
                    p.lineTo(8.5f, 13.1f);
                    p.lineTo(4.5f, 9.5f);
                    p.lineTo(9.8f, 9);
                    p.close();
                    break;
                case 1: // moon
                    p.addCircle(11, 12, 8, Path.Direction.CW);
                    Path bite = new Path();
                    bite.addCircle(16, 9, 7, Path.Direction.CW);
                    p.op(bite, Path.Op.DIFFERENCE);
                    break;
                case 2: // wave
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(2.4f);
                    p.moveTo(3, 13);
                    p.cubicTo(6, 9, 9, 17, 12, 13);
                    p.cubicTo(15, 9, 18, 17, 21, 13);
                    break;
                case 3: // bolt
                    p.moveTo(13, 3);
                    p.lineTo(6, 13);
                    p.lineTo(11, 13);
                    p.lineTo(10, 21);
                    p.lineTo(17, 11);
                    p.lineTo(12, 11);
                    p.close();
                    break;
                case 4: // heart
                    p.moveTo(12, 20);
                    p.cubicTo(12, 20, 5, 15.6f, 5, 10.5f);
                    p.cubicTo(5, 6.5f, 10, 5.5f, 12, 8.5f);
                    p.cubicTo(14, 5.5f, 19, 6.5f, 19, 10.5f);
                    p.cubicTo(19, 15.6f, 12, 20, 12, 20);
                    p.close();
                    break;
                case 5: // leaf
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(2f);
                    p.moveTo(6, 18);
                    p.cubicTo(6, 10, 12, 6, 19, 6);
                    p.cubicTo(18, 13, 14, 19, 6, 18);
                    p.moveTo(6, 18);
                    p.lineTo(12, 12);
                    break;
                case 6: // drop
                    p.moveTo(12, 3.5f);
                    p.cubicTo(12, 3.5f, 5.5f, 11, 5.5f, 14.5f);
                    p.cubicTo(5.5f, 18.2f, 8.5f, 20.5f, 12, 20.5f);
                    p.cubicTo(15.5f, 20.5f, 18.5f, 18.2f, 18.5f, 14.5f);
                    p.cubicTo(18.5f, 11, 12, 3.5f, 12, 3.5f);
                    p.close();
                    break;
                case 7: // sparkle
                    p.moveTo(12, 3);
                    p.quadTo(13, 11, 21, 12);
                    p.quadTo(13, 13, 12, 21);
                    p.quadTo(11, 13, 3, 12);
                    p.quadTo(11, 11, 12, 3);
                    p.close();
                    break;
                case 8: // flame
                    p.moveTo(12, 3);
                    p.cubicTo(13, 7, 18, 9, 18, 14);
                    p.cubicTo(18, 18, 15, 21, 12, 21);
                    p.cubicTo(9, 21, 6, 18, 6, 14.5f);
                    p.cubicTo(6, 11.5f, 8, 10, 9, 8.5f);
                    p.cubicTo(9.5f, 10.5f, 10.5f, 11.5f, 11.5f, 11.5f);
                    p.cubicTo(11.5f, 8.5f, 11, 6, 12, 3);
                    p.close();
                    break;
                case 9: // cloud
                    p.addCircle(9, 13, 4.5f, Path.Direction.CW);
                    p.addCircle(14, 10.5f, 5, Path.Direction.CW);
                    p.addRoundRect(new RectF(4.5f, 12, 19.5f, 17.5f), 2.8f, 2.8f, Path.Direction.CW);
                    p.addCircle(17, 14, 3.5f, Path.Direction.CW);
                    break;
                case 10: // sun
                    c.drawCircle(12, 12, 4.2f, ink);
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(2f);
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 4 * i;
                        p.moveTo((float) (12 + Math.cos(a) * 7), (float) (12 + Math.sin(a) * 7));
                        p.lineTo((float) (12 + Math.cos(a) * 9.5), (float) (12 + Math.sin(a) * 9.5));
                    }
                    break;
                default: // diamond
                    p.moveTo(7, 5);
                    p.lineTo(17, 5);
                    p.lineTo(21, 10);
                    p.lineTo(12, 20);
                    p.lineTo(3, 10);
                    p.close();
                    break;
            }
            c.drawPath(p, ink);
        }

        @Override
        public void setAlpha(int alpha) {
            disc.setAlpha(alpha);
            ink.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
