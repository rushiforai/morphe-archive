package app.southstar21.extension.shared.settings;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * The Orbit 21 mark in two parts, its ring and its digits, so something can pass between them: milky glass on
 * dark, smoked glass on light, with the shadow, sheen and rim of the full logo. Outlines from
 * .github/readme/logo-dark.svg, in its units.
 */
final class LogoMark {
    static final float WIDTH = 243.8f, HEIGHT = 111.66f;
    /** Room around the mark for its shadow. */
    static final float PAD = 26f;
    /** The middle line of the ring: an ellipse, by its center, half axes and tilt in degrees. */
    static final float RING_X = 121.86f, RING_Y = 70.88f, RING_A = 114.89f, RING_B = 29.79f, RING_TILT = -7.99f;

    // M x y x y ... Z polygons, even-odd filled. The ring is open where it goes behind the digits.
    private static final String RING = "M243.38 52.25 242.77 50.35 241.52 47.85 239.67 45.35 237.89 43.55 235.25 41.49 233.21 40.2 229.59 "
            + "38.34 225.55 36.7 221.11 35.27 216.43 34.06 211.15 32.98 205.49 32.06 193.08 30.75 180.19 30.14 "
            + "180.19 44.14 191.99 44.71 200.75 45.56 208.56 46.74 217.32 48.75 220.89 49.91 223.89 51.13 226.27 "
            + "52.36 228 53.52 229.08 54.51 229.77 55.58 229.64 56.56 229.12 57.6 227.32 59.87 224.18 62.69 219.71 "
            + "65.81 216.04 67.97 209.58 71.25 204.67 73.44 196.48 76.67 190.53 78.77 180.93 81.8 174.14 83.73 "
            + "157.93 87.72 140.77 91.14 123.1 93.91 105.38 95.95 86.18 97.31 69.85 97.67 61.33 97.52 53.29 97.12 "
            + "40.28 95.8 35.18 94.98 28.42 93.52 22.85 91.81 18.58 89.98 15.74 88.2 14.13 86.51 13.99 85.51 14.62 "
            + "84.12 16.42 81.85 18.36 80.01 20.91 78.01 24.03 75.91 31.88 71.57 41.7 67.19 50.19 63.99 59.52 60.91 "
            + "72.32 57.27 76.57 52.32 79.81 48.21 83.01 43.76 85.46 39.75 80.94 40.75 81.01 41.26 78.74 41.26 "
            + "65.96 44.47 58.79 46.5 48.78 49.67 39.43 53.04 33.55 55.42 25.74 58.98 20.83 61.55 14.67 65.3 10.79 "
            + "68.11 6.39 72.08 3.89 75.03 1.89 78.21 0.51 81.72 0 84.47 0.1 88.21 0.54 90.15 1.22 91.99 2.11 93.71 "
            + "3.55 95.76 5.06 97.43 7 99.14 11.15 101.88 16.05 104.2 22.58 106.43 29.94 108.23 38.29 109.66 47.46 "
            + "110.71 57.43 111.38 68.01 111.66 81.02 111.51 92.69 110.98 104.69 110.07 116.85 108.81 131.07 106.91 "
            + "143.23 104.92 157.07 102.23 168.57 99.62 179.59 96.75 190.06 93.65 199.8 90.36 208.75 86.91 216.84 "
            + "83.3 223.99 79.56 230.07 75.74 235.23 71.69 238.73 68.11 241.48 64.2 243.13 60.36 243.58 58.45 243.8 "
            + "56.49 243.76 54.5ZM141.04 31.47 124.49 33.2 124.28 36.57 123.56 40.77 122.36 44.82 121.15 47.75 "
            + "134.44 46.16 144.67 45.23 144.67 31.18Z";
    private static final String DIGITS = "M90.19 72.94 107.4 56.71 111.2 52.37 114.17 48.11 115.84 44.94 116.72 42.78 117.43 40.55 118.16 "
            + "37.09 118.42 34.71 118.49 31.11 117.85 25.55 117.03 22.39 115.87 19.36 114.42 16.49 112.72 13.83 "
            + "110.76 11.36 107.76 8.39 105.24 6.43 102.5 4.71 99.54 3.23 96.37 2 93.04 1.05 89.57 0.4 85.96 0.05 "
            + "82.2 0 78.49 0.26 74.94 0.84 69.37 2.5 64.32 4.98 59.88 8.2 57.5 10.49 55.38 13.02 52.43 17.73 50.22 "
            + "23.06 48.88 28.91 48.43 35.26 74.11 35.26 73.76 31.89 73.92 29.18 74.67 26.49 75.63 24.7 77.41 22.67 "
            + "79.06 21.56 81.68 20.69 84.37 20.51 87.02 20.9 89.23 21.89 91.29 23.55 92.83 25.69 93.69 27.86 94.13 "
            + "30.5 94 33.31 93.3 36.83 91.6 40.95 89.1 45.4 85.35 50.83 81.2 56.14 71.92 66.58 48.68 90.74 56.76 "
            + "91.32 64.81 91.61 73.33 91.66 82.25 91.46 100.97 90.32 119.47 88.34 119.47 72.94ZM174.19 2.38 137.47 "
            + "2.38 137.47 22.3 150.67 22.3 150.67 83.13 162.07 80.61 174.19 77.49Z";

    static final Path ring = parse(RING), digits = parse(DIGITS);

    private LogoMark() {
    }

    /** One part drawn once at {@code px} pixels a unit, with {@link #PAD} units of room on each side. */
    static Bitmap picture(Path shape, boolean dark, float px) {
        Bitmap out = Bitmap.createBitmap((int) Math.ceil((WIDTH + 2 * PAD) * px), (int) Math.ceil((HEIGHT + 2 * PAD) * px),
                Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.scale(px, px);
        c.translate(PAD, PAD);
        RectF box = new RectF();
        shape.computeBounds(box, true);

        Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadow.setColor(dark ? 0x99000000 : 0x30000000);
        shadow.setMaskFilter(new BlurMaskFilter(11f, BlurMaskFilter.Blur.NORMAL));
        c.save();
        c.translate(0f, 6f);
        c.drawPath(shape, shadow);
        c.restore();

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (dark) {
            fill.setColor(0xFF0A0A0E);
            c.drawPath(shape, fill);
        }
        fill.setColor(0xFF000000);
        fill.setShader(down(box, dark ? new int[]{0xEBFFFFFF, 0x9EFFFFFF, 0xB8FFFFFF}
                : new int[]{0xFF3A4048, 0xFF16191D, 0xFF22262B}, 0f, 0.55f, 1f));
        c.drawPath(shape, fill);
        fill.setShader(down(box, new int[]{dark ? 0x7EFFFFFF : 0x54FFFFFF, 0x00FFFFFF}, 0f, 0.38f));
        c.drawPath(shape, fill);
        fill.setStyle(Paint.Style.STROKE);
        fill.setStrokeJoin(Paint.Join.ROUND);
        fill.setStrokeWidth(2f);
        fill.setShader(down(box, dark ? new int[]{0xFFFFFFFF, 0x40FFFFFF, 0xB3FFFFFF}
                : new int[]{0x8CFFFFFF, 0x0FFFFFFF, 0x40FFFFFF}, 0f, 0.4f, 1f));
        c.drawPath(shape, fill);
        return out;
    }

    private static Shader down(RectF box, int[] colors, float... stops) {
        return new LinearGradient(0f, box.top, 0f, box.bottom, colors, stops, Shader.TileMode.CLAMP);
    }

    private static Path parse(String data) {
        Path path = new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        for (String polygon : data.split("Z")) {
            String[] n = polygon.trim().substring(1).trim().split(" ");
            for (int i = 0; i + 1 < n.length; i += 2) {
                float x = Float.parseFloat(n[i]), y = Float.parseFloat(n[i + 1]);
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
        }
        return path;
    }
}
