package app.southstar21.extension.shared.settings;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** Icons for both apps' menus, drawn in code so the extensions need no resources. */
public final class Icons {
    private Icons() {
    }

    public enum Glyph {
        /** Generic patch: a puzzle-like four-square grid. */
        PATCH,
        /** A floating tab bar pill with a selected capsule. */
        GLASS,
        /** A round drop of glass with a highlight, for glass effects. */
        DROP,
        /** Circular arrow. */
        RESTART,
        /** Counter-clockwise arrow with a dot, for resetting. */
        RESET,
        /** A shield, for security related patches. */
        SHIELD,
        /** A tab bar with one empty slot, for hiding tabs. */
        TABS,
        /** A play button crossed out, for removing Reels. */
        NO_REELS,
        /** A portrait in a frame, for profile pictures. */
        PICTURE,
        /** An "Ad" badge crossed out, for removing ads. */
        NO_ADS,
        /** An hourglass, for time limits. */
        HOURGLASS,
        /** A tick, for "nothing to fix". */
        CHECK,
        /** A triangle with an exclamation mark, for problems to look at. */
        WARNING,
        /** A page with lines of text, for the changelog. */
        NEWS,
        /** Two people, for the community. */
        COMMUNITY,
        /** A round little creature with two eyes, for the mascot. */
        MASCOT,
        /** A bug, for reporting one. */
        BUG,
        /** A light bulb, for suggesting a feature. */
        IDEA,
        /** A paint palette with three dabs, for Look. */
        PALETTE,
        /** YouTube Music's Ask Music sparkle with a red line through it, for hiding it. */
        NO_ASK_MUSIC,
        /** A play button over a progress line, for player tweaks. */
        PLAYER,
        /** A bell, for the playback notification. */
        BELL,
        /** A house, for the Home page. */
        HOME,
        /** Three shelves stacked, the middle one fainter, for hiding Home's shelves. */
        SHELVES,
        /** Two books standing and a third leaning on them, for the Library. */
        LIBRARY,
        /** Two list rows, each a cover and its title, for the covers in lists. */
        LIST_COVERS,
        /** A round play mark and a name next to it, for the logo. */
        LOGO,
    }

    /** A white glyph on a rounded square filled with a soft gradient of {@code color}. */
    public static Drawable tile(Glyph glyph, int color, float density) {
        return new Tile(glyph, color, density);
    }

    /** A thin "›" in {@code color}. */
    public static Drawable chevron(int color, float density, boolean pointsLeft) {
        return new Chevron(color, density, pointsLeft);
    }

    private abstract static class Base extends Drawable {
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
    }

    private static final class Tile extends Base {
        private final Glyph glyph;
        private final int color;
        private final float density;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint solid = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();

        private final Paint cross = new Paint(Paint.ANTI_ALIAS_FLAG);

        Tile(Glyph glyph, int color, float density) {
            this.glyph = glyph;
            this.color = color;
            this.density = density;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(0xFFFFFFFF);
            solid.setColor(0xFFFFFFFF);
            cross.setStyle(Paint.Style.STROKE);
            cross.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            float w = getBounds().width();
            float h = getBounds().height();
            float s = Math.min(w, h);
            canvas.save();
            canvas.translate(getBounds().left + (w - s) / 2f, getBounds().top + (h - s) / 2f);

            fill.setShader(new LinearGradient(0, 0, 0, s, ColorMath.lighten(color, 0.18f), color, Shader.TileMode.CLAMP));
            rect.set(0, 0, s, s);
            float corner = s * 0.26f;
            canvas.drawRoundRect(rect, corner, corner, fill);

            stroke.setStrokeWidth(Math.max(1.5f * density, s * 0.075f));
            drawGlyph(canvas, s);
            canvas.restore();
        }

        private void drawGlyph(Canvas canvas, float s) {
            switch (glyph) {
                case GLASS: {
                    rect.set(s * 0.18f, s * 0.36f, s * 0.82f, s * 0.64f);
                    canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, stroke);
                    rect.set(s * 0.25f, s * 0.42f, s * 0.47f, s * 0.58f);
                    canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, solid);
                    break;
                }
                case DROP: {
                    canvas.drawCircle(s * 0.5f, s * 0.5f, s * 0.26f, stroke);
                    // The lit edge at the top left, and a small glint.
                    rect.set(s * 0.33f, s * 0.33f, s * 0.67f, s * 0.67f);
                    canvas.drawArc(rect, 200, 70, false, stroke);
                    canvas.drawCircle(s * 0.6f, s * 0.38f, s * 0.035f, solid);
                    break;
                }
                case RESTART: {
                    rect.set(s * 0.27f, s * 0.27f, s * 0.73f, s * 0.73f);
                    canvas.drawArc(rect, -60, 290, false, stroke);
                    // Head at the arc's end (230°), pointing along its clockwise travel.
                    arrowHead(canvas, s * 0.352f, s * 0.324f, s, 320);
                    break;
                }
                case RESET: {
                    rect.set(s * 0.27f, s * 0.27f, s * 0.73f, s * 0.73f);
                    canvas.drawArc(rect, 200, -290, false, stroke);
                    // Head at the arc's end (top), pointing along its counter-clockwise travel.
                    arrowHead(canvas, s * 0.5f, s * 0.27f, s, 180);
                    canvas.drawCircle(s * 0.5f, s * 0.5f, s * 0.05f, solid);
                    break;
                }
                case SHIELD: {
                    path.reset();
                    path.moveTo(s * 0.5f, s * 0.2f);
                    path.lineTo(s * 0.75f, s * 0.3f);
                    path.cubicTo(s * 0.75f, s * 0.58f, s * 0.65f, s * 0.72f, s * 0.5f, s * 0.8f);
                    path.cubicTo(s * 0.35f, s * 0.72f, s * 0.25f, s * 0.58f, s * 0.25f, s * 0.3f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                }
                case TABS: {
                    rect.set(s * 0.18f, s * 0.36f, s * 0.82f, s * 0.64f);
                    canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, stroke);
                    float r = s * 0.045f;
                    canvas.drawCircle(s * 0.34f, s * 0.5f, r, solid);
                    canvas.drawCircle(s * 0.66f, s * 0.5f, r, solid);
                    break;
                }
                case NO_ASK_MUSIC: {
                    // The sparkle: four points joined by curves pulled in towards the middle,
                    // in a layer of its own so the gap around the line can be cut out of it.
                    float c = s * 0.5f, r = s * 0.31f, k = s * 0.075f;
                    int layer = canvas.saveLayer(0, 0, s, s, null);
                    path.reset();
                    path.moveTo(c, c - r);
                    path.quadTo(c + k, c - k, c + r, c);
                    path.quadTo(c + k, c + k, c, c + r);
                    path.quadTo(c - k, c + k, c - r, c);
                    path.quadTo(c - k, c - k, c, c - r);
                    path.close();
                    canvas.drawPath(path, solid);
                    float width = stroke.getStrokeWidth();
                    cross.setStrokeWidth(width * 1.8f);
                    cross.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR));
                    canvas.drawLine(s * 0.22f, s * 0.78f, s * 0.78f, s * 0.22f, cross);
                    cross.setXfermode(null);
                    canvas.restoreToCount(layer);
                    // The red line through it.
                    cross.setStrokeWidth(width * 1.1f);
                    cross.setColor(SystemColors.RED_LIGHT);
                    canvas.drawLine(s * 0.22f, s * 0.78f, s * 0.78f, s * 0.22f, cross);
                    break;
                }
                case NO_REELS: {
                    rect.set(s * 0.24f, s * 0.24f, s * 0.76f, s * 0.76f);
                    canvas.drawRoundRect(rect, s * 0.12f, s * 0.12f, stroke);
                    path.reset();
                    path.moveTo(s * 0.44f, s * 0.39f);
                    path.lineTo(s * 0.61f, s * 0.5f);
                    path.lineTo(s * 0.44f, s * 0.61f);
                    path.close();
                    canvas.drawPath(path, solid);
                    canvas.drawLine(s * 0.2f, s * 0.8f, s * 0.8f, s * 0.2f, stroke);
                    break;
                }
                case PICTURE: {
                    rect.set(s * 0.24f, s * 0.24f, s * 0.76f, s * 0.76f);
                    canvas.drawRoundRect(rect, s * 0.12f, s * 0.12f, stroke);
                    canvas.drawCircle(s * 0.5f, s * 0.43f, s * 0.08f, solid);
                    path.reset();
                    path.moveTo(s * 0.34f, s * 0.68f);
                    path.cubicTo(s * 0.36f, s * 0.57f, s * 0.64f, s * 0.57f, s * 0.66f, s * 0.68f);
                    path.close();
                    canvas.drawPath(path, solid);
                    break;
                }
                case NO_ADS: {
                    rect.set(s * 0.22f, s * 0.3f, s * 0.78f, s * 0.7f);
                    canvas.drawRoundRect(rect, s * 0.1f, s * 0.1f, stroke);
                    solid.setTextSize(s * 0.24f);
                    solid.setTextAlign(Paint.Align.CENTER);
                    solid.setTypeface(Typeface.DEFAULT_BOLD);
                    canvas.drawText("Ad", s * 0.5f, s * 0.5f - (solid.ascent() + solid.descent()) / 2f, solid);
                    canvas.drawLine(s * 0.2f, s * 0.8f, s * 0.8f, s * 0.2f, stroke);
                    break;
                }
                case HOURGLASS: {
                    float top = s * 0.24f, bottom = s * 0.76f, left = s * 0.32f, right = s * 0.68f;
                    canvas.drawLine(s * 0.28f, top, s * 0.72f, top, stroke);
                    canvas.drawLine(s * 0.28f, bottom, s * 0.72f, bottom, stroke);
                    path.reset();
                    path.moveTo(left, top);
                    path.cubicTo(left, s * 0.4f, s * 0.47f, s * 0.44f, s * 0.47f, s * 0.5f);
                    path.cubicTo(s * 0.47f, s * 0.56f, left, s * 0.6f, left, bottom);
                    path.moveTo(right, top);
                    path.cubicTo(right, s * 0.4f, s * 0.53f, s * 0.44f, s * 0.53f, s * 0.5f);
                    path.cubicTo(s * 0.53f, s * 0.56f, right, s * 0.6f, right, bottom);
                    canvas.drawPath(path, stroke);
                    // Sand gathered at the bottom.
                    path.reset();
                    path.moveTo(s * 0.5f, s * 0.6f);
                    path.lineTo(s * 0.62f, s * 0.72f);
                    path.lineTo(s * 0.38f, s * 0.72f);
                    path.close();
                    canvas.drawPath(path, solid);
                    break;
                }
                case PLAYER: {
                    path.reset();
                    path.moveTo(s * 0.4f, s * 0.24f);
                    path.lineTo(s * 0.66f, s * 0.4f);
                    path.lineTo(s * 0.4f, s * 0.56f);
                    path.close();
                    canvas.drawPath(path, solid);
                    canvas.drawLine(s * 0.24f, s * 0.72f, s * 0.76f, s * 0.72f, stroke);
                    canvas.drawCircle(s * 0.44f, s * 0.72f, s * 0.06f, solid);
                    break;
                }
                case BELL: {
                    path.reset();
                    path.moveTo(s * 0.26f, s * 0.66f);
                    path.lineTo(s * 0.74f, s * 0.66f);
                    path.cubicTo(s * 0.66f, s * 0.58f, s * 0.68f, s * 0.5f, s * 0.68f, s * 0.44f);
                    path.cubicTo(s * 0.68f, s * 0.32f, s * 0.6f, s * 0.24f, s * 0.5f, s * 0.24f);
                    path.cubicTo(s * 0.4f, s * 0.24f, s * 0.32f, s * 0.32f, s * 0.32f, s * 0.44f);
                    path.cubicTo(s * 0.32f, s * 0.5f, s * 0.34f, s * 0.58f, s * 0.26f, s * 0.66f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawCircle(s * 0.5f, s * 0.75f, s * 0.05f, solid);
                    break;
                }
                case HOME: {
                    path.reset();
                    path.moveTo(s * 0.24f, s * 0.48f);
                    path.lineTo(s * 0.5f, s * 0.25f);
                    path.lineTo(s * 0.76f, s * 0.48f);
                    path.moveTo(s * 0.32f, s * 0.42f);
                    path.lineTo(s * 0.32f, s * 0.75f);
                    path.lineTo(s * 0.68f, s * 0.75f);
                    path.lineTo(s * 0.68f, s * 0.42f);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case SHELVES: {
                    float left = s * 0.25f, right = s * 0.75f, bar = s * 0.12f, r = s * 0.04f;
                    rect.set(left, s * 0.25f, right, s * 0.25f + bar);
                    canvas.drawRoundRect(rect, r, r, solid);
                    rect.set(left, s * 0.44f, right, s * 0.44f + bar);
                    canvas.drawRoundRect(rect, r, r, stroke);
                    rect.set(left, s * 0.63f, right, s * 0.63f + bar);
                    canvas.drawRoundRect(rect, r, r, solid);
                    break;
                }
                case LIBRARY: {
                    path.reset();
                    path.moveTo(s * 0.33f, s * 0.26f);
                    path.lineTo(s * 0.67f, s * 0.26f);
                    path.lineTo(s * 0.67f, s * 0.75f);
                    path.lineTo(s * 0.5f, s * 0.62f);
                    path.lineTo(s * 0.33f, s * 0.75f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                }
                case LIST_COVERS: {
                    float cover = s * 0.2f, r = s * 0.05f;
                    rect.set(s * 0.24f, s * 0.26f, s * 0.24f + cover, s * 0.26f + cover);
                    canvas.drawRoundRect(rect, r, r, solid);
                    rect.set(s * 0.24f, s * 0.54f, s * 0.24f + cover, s * 0.54f + cover);
                    canvas.drawRoundRect(rect, r, r, solid);
                    canvas.drawLine(s * 0.54f, s * 0.36f, s * 0.76f, s * 0.36f, stroke);
                    canvas.drawLine(s * 0.54f, s * 0.64f, s * 0.76f, s * 0.64f, stroke);
                    break;
                }
                case CHECK: {
                    path.reset();
                    path.moveTo(s * 0.29f, s * 0.52f);
                    path.lineTo(s * 0.44f, s * 0.67f);
                    path.lineTo(s * 0.72f, s * 0.36f);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case WARNING: {
                    path.reset();
                    path.moveTo(s * 0.5f, s * 0.22f);
                    path.lineTo(s * 0.79f, s * 0.74f);
                    path.lineTo(s * 0.21f, s * 0.74f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawLine(s * 0.5f, s * 0.42f, s * 0.5f, s * 0.56f, stroke);
                    canvas.drawCircle(s * 0.5f, s * 0.645f, s * 0.04f, solid);
                    break;
                }
                case COMMUNITY: {
                    canvas.drawCircle(s * 0.42f, s * 0.38f, s * 0.11f, stroke);
                    path.reset();
                    path.moveTo(s * 0.22f, s * 0.75f);
                    path.cubicTo(s * 0.22f, s * 0.6f, s * 0.31f, s * 0.54f, s * 0.42f, s * 0.54f);
                    path.cubicTo(s * 0.53f, s * 0.54f, s * 0.62f, s * 0.6f, s * 0.62f, s * 0.75f);
                    canvas.drawCircle(s * 0.66f, s * 0.41f, s * 0.085f, stroke);
                    path.moveTo(s * 0.66f, s * 0.56f);
                    path.cubicTo(s * 0.74f, s * 0.56f, s * 0.8f, s * 0.62f, s * 0.8f, s * 0.75f);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case MASCOT: {
                    // A round little body sitting on a flat base, with two eyes.
                    path.reset();
                    path.moveTo(s * 0.25f, s * 0.72f);
                    path.cubicTo(s * 0.22f, s * 0.42f, s * 0.34f, s * 0.26f, s * 0.5f, s * 0.26f);
                    path.cubicTo(s * 0.66f, s * 0.26f, s * 0.78f, s * 0.42f, s * 0.75f, s * 0.72f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawCircle(s * 0.42f, s * 0.5f, s * 0.045f, solid);
                    canvas.drawCircle(s * 0.58f, s * 0.5f, s * 0.045f, solid);
                    break;
                }
                case PALETTE: {
                    canvas.drawCircle(s * 0.5f, s * 0.5f, s * 0.27f, stroke);
                    canvas.drawCircle(s * 0.4f, s * 0.42f, s * 0.04f, solid);
                    canvas.drawCircle(s * 0.56f, s * 0.38f, s * 0.04f, solid);
                    canvas.drawCircle(s * 0.62f, s * 0.54f, s * 0.04f, solid);
                    break;
                }
                case BUG: {
                    rect.set(s * 0.37f, s * 0.36f, s * 0.63f, s * 0.78f);
                    canvas.drawRoundRect(rect, s * 0.13f, s * 0.13f, solid);
                    canvas.drawLine(s * 0.24f, s * 0.46f, s * 0.36f, s * 0.52f, stroke);
                    canvas.drawLine(s * 0.76f, s * 0.46f, s * 0.64f, s * 0.52f, stroke);
                    canvas.drawLine(s * 0.24f, s * 0.66f, s * 0.36f, s * 0.64f, stroke);
                    canvas.drawLine(s * 0.76f, s * 0.66f, s * 0.64f, s * 0.64f, stroke);
                    canvas.drawLine(s * 0.42f, s * 0.22f, s * 0.46f, s * 0.32f, stroke);
                    canvas.drawLine(s * 0.58f, s * 0.22f, s * 0.54f, s * 0.32f, stroke);
                    break;
                }
                case IDEA: {
                    canvas.drawCircle(s * 0.5f, s * 0.42f, s * 0.19f, stroke);
                    canvas.drawLine(s * 0.42f, s * 0.7f, s * 0.58f, s * 0.7f, stroke);
                    canvas.drawLine(s * 0.45f, s * 0.8f, s * 0.55f, s * 0.8f, stroke);
                    break;
                }
                case NEWS: {
                    rect.set(s * 0.27f, s * 0.2f, s * 0.73f, s * 0.8f);
                    canvas.drawRoundRect(rect, s * 0.07f, s * 0.07f, stroke);
                    canvas.drawLine(s * 0.37f, s * 0.36f, s * 0.63f, s * 0.36f, stroke);
                    canvas.drawLine(s * 0.37f, s * 0.5f, s * 0.63f, s * 0.5f, stroke);
                    canvas.drawLine(s * 0.37f, s * 0.64f, s * 0.53f, s * 0.64f, stroke);
                    break;
                }
                case PATCH:
                default: {
                    float a = s * 0.25f, b = s * 0.53f, size = s * 0.22f, r = s * 0.06f;
                    rect.set(a, a, a + size, a + size);
                    canvas.drawRoundRect(rect, r, r, solid);
                    rect.set(b, a, b + size, a + size);
                    canvas.drawRoundRect(rect, r, r, stroke);
                    rect.set(a, b, a + size, b + size);
                    canvas.drawRoundRect(rect, r, r, stroke);
                    rect.set(b, b, b + size, b + size);
                    canvas.drawRoundRect(rect, r, r, solid);
                    break;
                }
            }
        }

        /** Small open arrow head at (x, y) pointing along {@code angle} degrees. */
        private void arrowHead(Canvas canvas, float x, float y, float s, float angle) {
            float len = s * 0.12f;
            double a = Math.toRadians(angle);
            double left = a + Math.toRadians(150), right = a - Math.toRadians(150);
            path.reset();
            path.moveTo(x + (float) Math.cos(left) * len, y + (float) Math.sin(left) * len);
            path.lineTo(x, y);
            path.lineTo(x + (float) Math.cos(right) * len, y + (float) Math.sin(right) * len);
            canvas.drawPath(path, stroke);
        }
    }

    private static final class Chevron extends Base {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final boolean pointsLeft;

        Chevron(int color, float density, boolean pointsLeft) {
            this.pointsLeft = pointsLeft;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth((pointsLeft ? 2.4f : 2f) * density);
        }

        @Override
        public void draw(Canvas canvas) {
            float w = getBounds().width(), h = getBounds().height();
            float cx = getBounds().left + w / 2f, cy = getBounds().top + h / 2f;
            float dx = Math.min(w, h) * 0.18f, dy = Math.min(w, h) * 0.36f;
            // Right to left, a chevron that points on points back, and the other way round.
            boolean rtl = getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL;
            if (pointsLeft != rtl) dx = -dx;
            path.reset();
            path.moveTo(cx - dx, cy - dy);
            path.lineTo(cx + dx, cy);
            path.lineTo(cx - dx, cy + dy);
            canvas.drawPath(path, paint);
        }
    }
}
