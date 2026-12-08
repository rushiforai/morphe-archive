package app.zaxor.extension.chess.settings;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Resolution-independent geometric vector icons drawn cleanly on Canvas (24x24 virtual grid).
 * Supports setTint / setTintList / mutate properly across Light, Dark, AMOLED, and Gradient badges.
 */
public final class StudioIcons {
    public static final int IC_BACK = 1;
    public static final int IC_PALETTE = 2;
    public static final int IC_INFO = 3;
    public static final int IC_SEARCH = 4;
    public static final int IC_CLEAR = 5;
    public static final int IC_STAR_OUTLINE = 6;
    public static final int IC_STAR_FILLED = 7;
    public static final int IC_SPARKLES = 8;
    public static final int IC_CLOCK = 9;
    public static final int IC_SHIELD = 10;
    public static final int IC_BACKUP = 11;
    public static final int IC_BROOM = 12;
    public static final int IC_GLOBE = 13;
    public static final int IC_CHEVRON_RIGHT = 14;
    public static final int IC_CHEVRON_DOWN = 15;
    public static final int IC_CROWN = 16;
    public static final int IC_PLAY = 17;
    public static final int IC_PAUSE = 18;
    public static final int IC_SLIDERS = 19;
    public static final int IC_RESET = 20;
    public static final int IC_CHECK = 21;
    public static final int IC_SUN = 22;
    public static final int IC_MOON = 23;
    public static final int IC_BOLT = 24;
    public static final int IC_GRID = 25;
    public static final int IC_SOUND = 26;
    public static final int IC_LOCK = 27;
    public static final int IC_EYE = 28;
    public static final int IC_BOARD = 29;
    public static final int IC_SHARE = 30;
    public static final int IC_SOUND_OFF = 31;

    private StudioIcons() {}

    public static Drawable create(int iconId, int color) {
        return new VectorDrawable(iconId, color);
    }

    private static final class VectorDrawable extends Drawable {
        private final int iconId;
        private int currentColor;
        private int drawableAlpha = 255;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        VectorDrawable(int iconId, int color) {
            this.iconId = iconId;
            this.currentColor = color;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(color);
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(color);
        }

        @Override
        public Drawable mutate() {
            return this;
        }

        @Override
        public void setTint(int tintColor) {
            currentColor = tintColor;
            stroke.setColor(tintColor);
            fill.setColor(tintColor);
            invalidateSelf();
        }

        @Override
        public void setTintList(ColorStateList tint) {
            if (tint != null) {
                setTint(tint.getColorForState(getState(), tint.getDefaultColor()));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float s = Math.min(b.width(), b.height()) / 24f;
            float ox = b.left + (b.width() - 24f * s) * 0.5f;
            float oy = b.top + (b.height() - 24f * s) * 0.5f;
            canvas.save();
            canvas.translate(ox, oy);
            canvas.scale(s, s);
            stroke.setColor(currentColor);
            fill.setColor(currentColor);
            if (drawableAlpha < 255) {
                int eff = Math.round(((currentColor >>> 24) & 0xFF) * (drawableAlpha / 255f));
                stroke.setAlpha(eff);
                fill.setAlpha(eff);
            }
            stroke.setStrokeWidth(2.0f);
            path.reset();

            switch (iconId) {
                case IC_BACK:
                    path.moveTo(15f, 5.5f);
                    path.lineTo(8.5f, 12f);
                    path.lineTo(15f, 18.5f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_CHEVRON_RIGHT:
                    path.moveTo(9.5f, 6.5f);
                    path.lineTo(15f, 12f);
                    path.lineTo(9.5f, 17.5f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_CHEVRON_DOWN:
                    path.moveTo(6.5f, 9.5f);
                    path.lineTo(12f, 15f);
                    path.lineTo(17.5f, 9.5f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_SEARCH:
                    canvas.drawCircle(10.5f, 10.5f, 6.2f, stroke);
                    canvas.drawLine(15.2f, 15.2f, 20f, 20f, stroke);
                    break;

                case IC_CLEAR:
                    canvas.drawLine(6.5f, 6.5f, 17.5f, 17.5f, stroke);
                    canvas.drawLine(17.5f, 6.5f, 6.5f, 17.5f, stroke);
                    break;

                case IC_CHECK:
                    stroke.setStrokeWidth(2.4f);
                    path.moveTo(5.5f, 12.5f);
                    path.lineTo(10f, 17f);
                    path.lineTo(18.5f, 7.5f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_STAR_OUTLINE:
                case IC_STAR_FILLED:
                    buildStar(path, 12f, 12f, 8.8f, 4.1f);
                    if (iconId == IC_STAR_FILLED) {
                        canvas.drawPath(path, fill);
                    } else {
                        stroke.setStrokeWidth(1.85f);
                        canvas.drawPath(path, stroke);
                    }
                    break;

                case IC_SPARKLES:
                    path.moveTo(12f, 2.5f);
                    path.quadTo(12.6f, 11.4f, 21.5f, 12f);
                    path.quadTo(12.6f, 12.6f, 12f, 21.5f);
                    path.quadTo(11.4f, 12.6f, 2.5f, 12f);
                    path.quadTo(11.4f, 11.4f, 12f, 2.5f);
                    path.close();
                    canvas.drawPath(path, fill);
                    canvas.drawCircle(18.5f, 5.5f, 1.5f, fill);
                    canvas.drawCircle(5.5f, 18.5f, 1.2f, fill);
                    break;

                case IC_PALETTE:
                    rect.set(3.5f, 3.5f, 20.5f, 20.5f);
                    canvas.drawArc(rect, 20f, 300f, false, stroke);
                    path.moveTo(19.9f, 14.9f);
                    path.quadTo(15f, 14.5f, 15.5f, 17.8f);
                    path.quadTo(15.8f, 20.2f, 12.6f, 20.5f);
                    canvas.drawPath(path, stroke);
                    canvas.drawCircle(8.5f, 9f, 1.3f, fill);
                    canvas.drawCircle(12.5f, 7.3f, 1.3f, fill);
                    canvas.drawCircle(16.2f, 9.8f, 1.3f, fill);
                    canvas.drawCircle(7.8f, 13.5f, 1.3f, fill);
                    break;

                case IC_INFO:
                    canvas.drawCircle(12f, 12f, 8.8f, stroke);
                    canvas.drawCircle(12f, 8.2f, 1.15f, fill);
                    canvas.drawLine(12f, 11.2f, 12f, 16.5f, stroke);
                    break;

                case IC_CLOCK:
                    canvas.drawCircle(12f, 12f, 8.8f, stroke);
                    path.moveTo(12f, 7.2f);
                    path.lineTo(12f, 12.2f);
                    path.lineTo(15.5f, 14.2f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_SHIELD:
                    path.moveTo(12f, 3f);
                    path.lineTo(19.2f, 6f);
                    path.lineTo(19.2f, 11.5f);
                    path.quadTo(19.2f, 17.4f, 12f, 21f);
                    path.quadTo(4.8f, 17.4f, 4.8f, 11.5f);
                    path.lineTo(4.8f, 6f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    path.reset();
                    path.moveTo(8.8f, 12f);
                    path.lineTo(11f, 14.2f);
                    path.lineTo(15.4f, 9.6f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_BACKUP:
                    path.moveTo(6.5f, 17.5f);
                    path.lineTo(17.5f, 17.5f);
                    path.quadTo(20.5f, 17.5f, 20.5f, 14.4f);
                    path.quadTo(20.5f, 11.5f, 17.6f, 11.2f);
                    path.quadTo(17f, 6.8f, 12.4f, 6.8f);
                    path.quadTo(8.4f, 6.8f, 7.4f, 10.6f);
                    path.quadTo(3.8f, 11f, 3.8f, 14.2f);
                    path.quadTo(3.8f, 17.5f, 6.5f, 17.5f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_BROOM:
                    canvas.drawLine(18.5f, 4.5f, 11f, 12f, stroke);
                    path.moveTo(9.5f, 10.5f);
                    path.lineTo(13.5f, 14.5f);
                    path.lineTo(7.5f, 20f);
                    path.lineTo(4f, 16.5f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;

                case IC_GLOBE:
                    canvas.drawCircle(12f, 12f, 8.8f, stroke);
                    rect.set(8.2f, 3.3f, 15.8f, 20.7f);
                    canvas.drawOval(rect, stroke);
                    canvas.drawLine(3.4f, 12f, 20.6f, 12f, stroke);
                    break;

                case IC_CROWN:
                    path.moveTo(4f, 17.5f);
                    path.lineTo(5.6f, 7.5f);
                    path.lineTo(10f, 12f);
                    path.lineTo(12f, 5.5f);
                    path.lineTo(14f, 12f);
                    path.lineTo(18.4f, 7.5f);
                    path.lineTo(20f, 17.5f);
                    path.close();
                    canvas.drawPath(path, fill);
                    rect.set(4.5f, 18.8f, 19.5f, 20.8f);
                    canvas.drawRoundRect(rect, 1f, 1f, fill);
                    break;

                case IC_PLAY:
                    path.moveTo(7.5f, 5.2f);
                    path.lineTo(19f, 12f);
                    path.lineTo(7.5f, 18.8f);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;

                case IC_PAUSE:
                    rect.set(6.5f, 5.5f, 10.2f, 18.5f);
                    canvas.drawRoundRect(rect, 1.3f, 1.3f, fill);
                    rect.set(13.8f, 5.5f, 17.5f, 18.5f);
                    canvas.drawRoundRect(rect, 1.3f, 1.3f, fill);
                    break;

                case IC_SLIDERS:
                    canvas.drawLine(4f, 7f, 20f, 7f, stroke);
                    canvas.drawLine(4f, 12f, 20f, 12f, stroke);
                    canvas.drawLine(4f, 17f, 20f, 17f, stroke);
                    canvas.drawCircle(9f, 7f, 2.2f, fill);
                    canvas.drawCircle(15.5f, 12f, 2.2f, fill);
                    canvas.drawCircle(10.5f, 17f, 2.2f, fill);
                    break;

                case IC_RESET:
                    rect.set(4.5f, 4.5f, 19.5f, 19.5f);
                    canvas.drawArc(rect, -40f, 290f, false, stroke);
                    path.moveTo(4.5f, 4.8f);
                    path.lineTo(4.5f, 9.6f);
                    path.lineTo(9.3f, 9.6f);
                    canvas.drawPath(path, stroke);
                    break;

                case IC_SUN:
                    canvas.drawCircle(12f, 12f, 4.2f, stroke);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        float x1 = (float) (12.0 + Math.cos(a) * 6.8);
                        float y1 = (float) (12.0 + Math.sin(a) * 6.8);
                        float x2 = (float) (12.0 + Math.cos(a) * 9.2);
                        float y2 = (float) (12.0 + Math.sin(a) * 9.2);
                        canvas.drawLine(x1, y1, x2, y2, stroke);
                    }
                    break;

                case IC_MOON:
                    path.moveTo(15.8f, 14.8f);
                    path.quadTo(9.2f, 14.8f, 9.2f, 8.2f);
                    path.quadTo(9.2f, 5.8f, 10.6f, 4.2f);
                    path.quadTo(5.2f, 5.1f, 4.5f, 11.1f);
                    path.quadTo(4.2f, 17.8f, 11.4f, 19.5f);
                    path.quadTo(17.2f, 19.6f, 19.5f, 14.5f);
                    path.quadTo(17.8f, 15.0f, 15.8f, 14.8f);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;

                case IC_BOLT:
                    path.moveTo(13.5f, 3f);
                    path.lineTo(6.5f, 13f);
                    path.lineTo(11.8f, 13f);
                    path.lineTo(10.5f, 21f);
                    path.lineTo(17.5f, 11f);
                    path.lineTo(12.2f, 11f);
                    path.close();
                    canvas.drawPath(path, fill);
                    break;

                case IC_GRID:
                    rect.set(4.5f, 4.5f, 10.5f, 10.5f);
                    canvas.drawRoundRect(rect, 1.8f, 1.8f, stroke);
                    rect.set(13.5f, 4.5f, 19.5f, 10.5f);
                    canvas.drawRoundRect(rect, 1.8f, 1.8f, stroke);
                    rect.set(4.5f, 13.5f, 10.5f, 19.5f);
                    canvas.drawRoundRect(rect, 1.8f, 1.8f, stroke);
                    rect.set(13.5f, 13.5f, 19.5f, 19.5f);
                    canvas.drawRoundRect(rect, 1.8f, 1.8f, stroke);
                    break;

                case IC_SOUND:
                    path.moveTo(4.5f, 9.5f);
                    path.lineTo(8.5f, 9.5f);
                    path.lineTo(13f, 5.5f);
                    path.lineTo(13f, 18.5f);
                    path.lineTo(8.5f, 14.5f);
                    path.lineTo(4.5f, 14.5f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    rect.set(14f, 8.2f, 18.5f, 15.8f);
                    canvas.drawArc(rect, -55f, 110f, false, stroke);
                    rect.set(14.5f, 5.5f, 21.2f, 18.5f);
                    canvas.drawArc(rect, -55f, 110f, false, stroke);
                    break;

                case IC_SOUND_OFF:
                    path.moveTo(4f, 9.5f);
                    path.lineTo(7.8f, 9.5f);
                    path.lineTo(12.2f, 5.5f);
                    path.lineTo(12.2f, 18.5f);
                    path.lineTo(7.8f, 14.5f);
                    path.lineTo(4f, 14.5f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawLine(15.2f, 9.2f, 20.6f, 14.8f, stroke);
                    canvas.drawLine(20.6f, 9.2f, 15.2f, 14.8f, stroke);
                    break;

                case IC_LOCK:
                    rect.set(5.5f, 10.5f, 18.5f, 19.8f);
                    canvas.drawRoundRect(rect, 2.2f, 2.2f, stroke);
                    rect.set(8.2f, 4.5f, 15.8f, 12.5f);
                    canvas.drawArc(rect, 180f, 180f, false, stroke);
                    canvas.drawCircle(12f, 15f, 1.3f, fill);
                    break;

                case IC_EYE:
                    path.moveTo(3f, 12f);
                    path.quadTo(12f, 4.5f, 21f, 12f);
                    path.quadTo(12f, 19.5f, 3f, 12f);
                    canvas.drawPath(path, stroke);
                    canvas.drawCircle(12f, 12f, 2.8f, stroke);
                    break;

                case IC_BOARD:
                    rect.set(4.2f, 4.2f, 19.8f, 19.8f);
                    canvas.drawRoundRect(rect, 2.2f, 2.2f, stroke);
                    canvas.drawRect(4.8f, 4.8f, 12f, 12f, fill);
                    canvas.drawRect(12f, 12f, 19.2f, 19.2f, fill);
                    break;

                case IC_SHARE:
                    canvas.drawCircle(17.5f, 5.8f, 2.3f, stroke);
                    canvas.drawCircle(6.5f, 12f, 2.3f, stroke);
                    canvas.drawCircle(17.5f, 18.2f, 2.3f, stroke);
                    canvas.drawLine(8.6f, 10.8f, 15.4f, 7f, stroke);
                    canvas.drawLine(8.6f, 13.2f, 15.4f, 17f, stroke);
                    break;

                default:
                    canvas.drawCircle(12f, 12f, 6f, fill);
                    break;
            }
            canvas.restore();
        }

        private static void buildStar(Path p, float cx, float cy, float outerR, float innerR) {
            for (int i = 0; i < 10; i++) {
                double angle = Math.toRadians(i * 36.0 - 90.0);
                float r = (i % 2 == 0) ? outerR : innerR;
                float x = (float) (cx + Math.cos(angle) * r);
                float y = (float) (cy + Math.sin(angle) * r);
                if (i == 0) p.moveTo(x, y);
                else p.lineTo(x, y);
            }
            p.close();
        }

        @Override public void setAlpha(int alpha) {
            drawableAlpha = Math.max(0, Math.min(255, alpha));
            invalidateSelf();
        }
        @Override public void setColorFilter(ColorFilter colorFilter) { stroke.setColorFilter(colorFilter); fill.setColorFilter(colorFilter); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
