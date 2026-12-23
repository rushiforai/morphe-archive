package app.tikkamasalla.stremio.creditstext;

/** Image helpers matching the Python bench pipeline (bench3 run script + rapidocr preprocess). */
public final class ImageUtil {
    private ImageUtil() {
    }

    /**
     * cv2.resize INTER_LINEAR equivalent (separable bilinear, half-pixel centres,
     * out-of-range clamped). Matches cv2 closely; exact-bit equality not required
     * (parity target is IoU>=0.5 on boxes).
     */
    public static byte[] resizeRgbBilinear(byte[] src, int sw, int sh, int dw, int dh) {
        byte[] out = new byte[dw * dh * 3];
        double sx = (double) sw / dw, sy = (double) sh / dh;
        for (int y = 0; y < dh; y++) {
            double fy = (y + 0.5) * sy - 0.5;
            int y0 = (int) Math.floor(fy);
            double wy = fy - y0;
            if (y0 < 0) {
                y0 = 0;
                wy = 0;
            }
            int y1 = Math.min(y0 + 1, sh - 1);
            y0 = Math.max(y0, 0);
            for (int x = 0; x < dw; x++) {
                double fx = (x + 0.5) * sx - 0.5;
                int x0 = (int) Math.floor(fx);
                double wx = fx - x0;
                if (x0 < 0) {
                    x0 = 0;
                    wx = 0;
                }
                int x1 = Math.min(x0 + 1, sw - 1);
                x0 = Math.max(x0, 0);
                for (int c = 0; c < 3; c++) {
                    double v00 = src[(y0 * sw + x0) * 3 + c] & 0xFF;
                    double v01 = src[(y0 * sw + x1) * 3 + c] & 0xFF;
                    double v10 = src[(y1 * sw + x0) * 3 + c] & 0xFF;
                    double v11 = src[(y1 * sw + x1) * 3 + c] & 0xFF;
                    double v = (v00 * (1 - wx) + v01 * wx) * (1 - wy)
                            + (v10 * (1 - wx) + v11 * wx) * wy;
                    out[(y * dw + x) * 3 + c] = (byte) Math.round(v);
                }
            }
        }
        return out;
    }

    /** rapidocr DetResizeForTest with bench3 override (limit 640, type max): 640x360 -> 640x352. */
    public static int[] detSize(int w, int h) {
        double ratio = 1.0;
        if (Math.max(h, w) > 640) {
            ratio = 640.0 / Math.max(h, w);
        }
        int rh = (int) Math.round(h * ratio / 32.0) * 32;
        int rw = (int) Math.round(w * ratio / 32.0) * 32;
        return new int[] { Math.max(rw, 32), Math.max(rh, 32) };
    }

    static final float[] DET_MEAN = { 0.485f, 0.456f, 0.406f };
    static final float[] DET_STD = { 0.229f, 0.224f, 0.225f };

    /** RGB (bench3 det input is PIL RGB) -> CHW float normalized (x/255-mean)/std. */
    public static float[] detNormChw(byte[] rgb, int w, int h) {
        float[] out = new float[3 * w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                for (int c = 0; c < 3; c++) {
                    float v = (rgb[(y * w + x) * 3 + c] & 0xFF) / 255f;
                    out[(c * h + y) * w + x] = (v - DET_MEAN[c]) / DET_STD[c];
                }
            }
        }
        return out;
    }

    /** PIL convert("L") luma (ITU-R 601-2, rounded): bench3 gray for mean_out/std_out. */
    public static int luma(int r, int g, int b) {
        return (299 * r + 587 * g + 114 * b + 500) / 1000;
    }
}
