package io.github.sabopura.violatv.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * ViolaTV's mark in the masthead: the app icon's "Prism V" without its tile, two faceted ribbons (amethyst on the
 * left, glowing lilac on the right) folded into a V. The shapes and colours are the icon's foreground layer
 * (violatv_launcher_foreground.xml in the patches), on its 108-unit grid; the mark shows the 56 units the V fills.
 */
final class Mark extends Drawable {
    /** Where the V lies on the icon's grid, and how many units the mark shows. */
    static final float LEFT = 26, TOP = 27, SIZE = 56;
    static final String LEFT_RIBBON = "M29.4,34.8C31.2,30.6 37.0,29.4 41.2,32.0C42.8,33.0 43.9,34.8 44.8,37.0L55.8,65.8L52.6,78.4"
            + "C51.4,79.2 50.2,78.8 49.6,77.6L29.6,41.8C28.4,39.4 28.4,37.0 29.4,34.8Z";
    static final String LEFT_FACET = "M35.4,30.8C37.8,30.4 39.9,31.0 41.2,32.0C42.8,33.0 43.9,34.8 44.8,37.0L55.8,65.8L52.0,77.8"
            + "C46.4,63.8 40.6,48.6 37.4,40.4C35.8,36.4 35.0,32.8 35.4,30.8Z";
    /** The right ribbon's shadow on the left one, where they cross. */
    static final String CROSSING = "M63.2,37.0L55.2,34.0L41.4,73.2L53.8,81.0L63.2,37.0Z";
    static final String RIGHT_RIBBON = "M78.6,34.8C76.8,30.6 71.0,29.4 66.8,32.0C65.2,33.0 64.1,34.8 63.2,37.0L49.6,74.6"
            + "C48.8,77.2 50.6,80.8 54.0,80.8C56.2,80.8 57.6,79.4 58.4,77.6L78.4,41.8C79.6,39.4 79.6,37.0 78.6,34.8Z";
    static final String RIGHT_SHINE = "M78.6,34.8C76.8,30.6 71.0,29.4 66.8,32.0C65.2,33.0 64.1,34.8 63.2,37.0L49.6,74.6"
            + "C49.2,76.0 49.4,77.4 50.2,78.6C55.4,71.2 66.6,51.8 75.6,38.4C76.8,36.6 77.9,35.4 78.6,34.8Z";

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path left = path(LEFT_RIBBON), facet = path(LEFT_FACET), crossing = path(CROSSING);
    private final Path right = path(RIGHT_RIBBON), shine = path(RIGHT_SHINE);
    private final Shader leftFill = gradient(28, 32, 55, 79, new int[] {0xff7c3aed, 0xff5b21b6, 0xff2b0d63}, new float[] {0, 0.46f, 1});
    private final Shader facetFill = gradient(35, 30, 53, 76, new int[] {0xffa78bfa, 0xff7c3aed, 0xff3b0764}, new float[] {0, 0.45f, 1});
    private final Shader crossingFill = gradient(52.5f, 66.5f, 45.2f, 63.8f, new int[] {0xff070116, 0xcc070116, 0x00070116}, new float[] {0, 0.42f, 1});
    private final Shader leftEdge = gradient(28, 32, 48, 56, new int[] {0xffede9fe, 0x44a78bfa, 0x00a78bfa}, new float[] {0, 0.5f, 1});
    private final Shader rightFill = gradient(78, 30, 50, 81, new int[] {0xfffae8ff, 0xffe879f9, 0xff9333ea, 0xff581c87},
            new float[] {0, 0.24f, 0.58f, 1});
    private final Shader shineFill = gradient(76, 30, 51, 76, new int[] {0xffffffff, 0xfff5d0fe, 0x33c084fc, 0x00c084fc},
            new float[] {0, 0.3f, 0.72f, 1});
    private final Shader rightEdge = gradient(78, 30, 50, 80, new int[] {0xffffffff, 0x99fae8ff, 0x22c084fc, 0x00ffffff},
            new float[] {0, 0.32f, 0.8f, 1});
    /** The mark's own alpha, as Android sets it. */
    private int alpha = 255;

    /** The drawing's place, kept as Android sets it. */
    private final Rect area = new Rect();

    @Override
    protected void onBoundsChange(Rect bounds) {
        area.set(bounds);
    }

    @Override
    public void draw(Canvas canvas) {
        float unit = Math.min(area.width(), area.height()) / SIZE;
        canvas.save();
        canvas.translate(area.left, area.top);
        canvas.scale(unit, unit);
        canvas.translate(-LEFT, -TOP);
        fill(canvas, left, leftFill, 1f);
        canvas.save();
        canvas.clipPath(left);
        fill(canvas, facet, facetFill, 0.8f);
        fill(canvas, crossing, crossingFill, 0.88f);
        canvas.restore();
        edge(canvas, left, leftEdge, 0.75f);
        fill(canvas, right, rightFill, 1f);
        canvas.save();
        canvas.clipPath(right);
        fill(canvas, shine, shineFill, 0.68f);
        canvas.restore();
        edge(canvas, right, rightEdge, 0.85f);
        canvas.restore();
    }

    private void fill(Canvas canvas, Path shape, Shader shader, float opacity) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(shader);
        paint.setAlpha(Math.round(alpha * opacity));
        canvas.drawPath(shape, paint);
    }

    private void edge(Canvas canvas, Path shape, Shader shader, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setShader(shader);
        paint.setAlpha(alpha);
        canvas.drawPath(shape, paint);
    }

    private static Shader gradient(float x0, float y0, float x1, float y1, int[] colors, float[] stops) {
        return new LinearGradient(x0, y0, x1, y1, colors, stops, Shader.TileMode.CLAMP);
    }

    /** A path from vector-drawable path data with absolute M, L, C and Z commands, as the icon's layers use. */
    static Path path(String data) {
        Path path = new Path();
        String[] parts = data.replace(",", " ").replaceAll("([MLCZ])", " $1 ").trim().split("\\s+");
        char command = 'M';
        for (int i = 0; i < parts.length; ) {
            String part = parts[i];
            if (part.length() == 1 && "MLCZ".indexOf(part.charAt(0)) >= 0) {
                command = part.charAt(0);
                i++;
                if (command == 'Z') path.close();
                continue;
            }
            float[] at = new float[command == 'C' ? 6 : 2];
            for (int k = 0; k < at.length; k++) at[k] = Float.parseFloat(parts[i++]);
            if (command == 'M') path.moveTo(at[0], at[1]);
            else if (command == 'L') path.lineTo(at[0], at[1]);
            else if (command == 'C') path.cubicTo(at[0], at[1], at[2], at[3], at[4], at[5]);
            else throw new IllegalArgumentException("numbers after Z in " + data);
        }
        return path;
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
