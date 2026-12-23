package app.tikkamasalla.stremio.creditstext;

import java.util.List;
import java.util.Locale;

/**
 * Picture statistics for a frame the text scan has already decoded and detected: no extra
 * decode, no model, pure arithmetic on the 640x352 RGB the scan holds in {@link
 * CreditsTextScan.Det#rgb}.
 *
 * <p>The signature is an 8x8 grid of mean luma computed OUTSIDE the detected text boxes (boxes
 * grown by {@link #DILATE_PX} at 640 px width), 64 bytes. A cell with fewer than a quarter of
 * its pixels outside the boxes is "not available" ({@link #NA}). Two signatures compare with
 * {@link #diff}: the mean absolute luma difference over the cells both have, which is large
 * when the picture behind the names changes (story, moving footage) and near 0 when it is a
 * still card, a held frame or black. {@link CreditsGuard} reads these. Pure, no Android.
 */
public final class FrameStats {
    private FrameStats() {
    }

    public static final int GRID = 8;
    public static final int CELLS = GRID * GRID;
    /** Byte value of a cell with too few pixels outside the boxes (luma is clamped to 254). */
    public static final int NA = 255;
    /** Box growth in pixels at 640 px width (scaled with the frame width). */
    public static final int DILATE_PX = 4;
    /** Fewest cells two signatures must share for {@link #diff} to answer. */
    public static final int MIN_COMMON = 16;

    /**
     * Signature of an interleaved RGB frame (3 bytes per pixel) given the detected boxes
     * (normalized 0..1). Returns null for a missing or too small frame.
     */
    public static byte[] signature(byte[] rgb, int w, int h, List<Box> boxes) {
        if (rgb == null || w < GRID || h < GRID || rgb.length < w * h * 3) {
            return null;
        }
        boolean[] in = new boolean[w * h];
        int dil = Math.max(0, Math.round(DILATE_PX * w / 640f));
        if (boxes != null) {
            for (Box b : boxes) {
                int x0 = Math.max(0, (int) Math.round(b.x0 * w) - dil);
                int y0 = Math.max(0, (int) Math.round(b.y0 * h) - dil);
                int x1 = Math.min(w, (int) Math.round(b.x1 * w) + dil);
                int y1 = Math.min(h, (int) Math.round(b.y1 * h) + dil);
                for (int y = y0; y < y1; y++) {
                    for (int x = x0; x < x1; x++) {
                        in[y * w + x] = true;
                    }
                }
            }
        }
        byte[] sig = new byte[CELLS];
        for (int gy = 0; gy < GRID; gy++) {
            int y0 = gy * h / GRID, y1 = (gy + 1) * h / GRID;
            for (int gx = 0; gx < GRID; gx++) {
                int x0 = gx * w / GRID, x1 = (gx + 1) * w / GRID;
                long sum = 0;
                int n = 0;
                for (int y = y0; y < y1; y++) {
                    for (int x = x0; x < x1; x++) {
                        int p = y * w + x;
                        if (in[p]) {
                            continue;
                        }
                        int o = p * 3;
                        sum += (77 * (rgb[o] & 0xff) + 150 * (rgb[o + 1] & 0xff)
                                + 29 * (rgb[o + 2] & 0xff)) >> 8;
                        n++;
                    }
                }
                int total = (y1 - y0) * (x1 - x0);
                sig[gy * GRID + gx] = (byte) (n * 4 >= total && n > 0
                        ? Math.min(254, (int) (sum / n)) : NA);
            }
        }
        return sig;
    }

    /** Signature of a scan frame (null when the frame carries no pixels, as in fakes). */
    public static byte[] signature(CreditsTextScan.Det d, int w, int h) {
        return d == null ? null : signature(d.rgb, w, h, d.boxes);
    }

    /**
     * Mean absolute luma difference (0..254) over the cells both signatures have, or NaN when
     * either is missing or they share fewer than {@link #MIN_COMMON} cells.
     */
    public static double diff(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != CELLS || b.length != CELLS) {
            return Double.NaN;
        }
        int n = 0;
        long s = 0;
        for (int i = 0; i < CELLS; i++) {
            int x = a[i] & 0xff, y = b[i] & 0xff;
            if (x == NA || y == NA) {
                continue;
            }
            s += Math.abs(x - y);
            n++;
        }
        return n < MIN_COMMON ? Double.NaN : (double) s / n;
    }

    /** Lower-case hex of a signature (128 chars), "-" for null. */
    public static String hex(byte[] sig) {
        if (sig == null) {
            return "-";
        }
        char[] c = new char[sig.length * 2];
        String h = "0123456789abcdef";
        for (int i = 0; i < sig.length; i++) {
            c[i * 2] = h.charAt((sig[i] >> 4) & 15);
            c[i * 2 + 1] = h.charAt(sig[i] & 15);
        }
        return new String(c);
    }

    /** Inverse of {@link #hex}; null for "-", empty or malformed text. */
    public static byte[] fromHex(String s) {
        if (s == null || s.length() != CELLS * 2) {
            return null;
        }
        byte[] out = new byte[CELLS];
        for (int i = 0; i < CELLS; i++) {
            int hi = Character.digit(s.charAt(i * 2), 16);
            int lo = Character.digit(s.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) {
                return null;
            }
            out[i] = (byte) (hi * 16 + lo);
        }
        return out;
    }

    /**
     * The one diagnostic line per scanned frame the device log carries so the guard can be
     * replayed offline: time, gap to the previous scanned frame, box count, outside-box mean and
     * std, signature. Parsed back by {@link CreditsGuard#fromLogLine}.
     */
    public static String logLine(double t, double kfDt, int boxes, double meanOut, double stdOut,
                                 byte[] sig) {
        return "credits-text pic t=" + t + " kfDt=" + (Double.isNaN(kfDt) ? "-" : String.valueOf(kfDt))
                + " boxes=" + boxes + " mean=" + String.format(Locale.ROOT, "%.2f", meanOut)
                + " std=" + String.format(Locale.ROOT, "%.2f", stdOut) + " sig=" + hex(sig);
    }
}
