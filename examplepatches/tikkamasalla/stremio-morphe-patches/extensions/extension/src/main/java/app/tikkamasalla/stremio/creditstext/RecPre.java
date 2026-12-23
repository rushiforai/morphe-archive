package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.List;

/**
 * Recognition crop preprocessing ported from rapidocr_onnxruntime
 * ch_ppocr_v3_rec/text_recognize.py resize_norm_img.
 *
 * <p>Channel order: the bench passes cv2.imread crops (BGR) straight into rec()
 * with no channel swap (bench6 rec6_batch.py / bench7 rec7_batch.py), so the models
 * expect BGR. Java Frame.rgb is RGB; this class swaps to BGR here. Det input stays
 * RGB (bench3 det ran on PIL RGB).
 */
public final class RecPre {
    public static final int REC_H = 48;
    /**
     * Widest padded batch width ever sent to the recognition model (aspect about 50). A crop is at most
     * 640 px wide and the detector keeps boxes down to about 9 px high, so the unbounded width reached
     * about 3400 (a 6-crop batch of 12 MB, and feature maps many times that inside the model, in a
     * 32-bit process). Wider crops are squeezed to this width.
     */
    public static final int MAX_PAD_W = 2400;
    /** After a native crash the retry uses a smaller width, rounded up in steps of 32. */
    public static final int SAFE_PAD_W = 1280;
    public static final int SAFE_PAD_STEP = 32;

    private RecPre() {
    }

    /** Crop box (normalized) from 640x360 RGB with 2 px margin, as BGR bytes. */
    public static byte[] cropBgr(Box b, byte[] rgb, int w, int h) {
        int xa = Math.max(0, (int) (b.x0 * w) - 2);
        int ya = Math.max(0, (int) (b.y0 * h) - 2);
        int xb = Math.min(w, (int) (b.x1 * w) + 2);
        int yb = Math.min(h, (int) (b.y1 * h) + 2);
        int cw = Math.max(0, xb - xa), ch = Math.max(0, yb - ya);
        byte[] out = new byte[cw * ch * 3];
        for (int y = 0; y < ch; y++) {
            for (int x = 0; x < cw; x++) {
                int s = ((ya + y) * w + (xa + x)) * 3;
                int d = (y * cw + x) * 3;
                out[d] = rgb[s + 2]; // B
                out[d + 1] = rgb[s + 1]; // G
                out[d + 2] = rgb[s]; // R
            }
        }
        return out;
    }

    /**
     * One crop -> CHW float for a target width: bilinear resize to (w48, 48),
     * normalize (v/255-0.5)/0.5, right-pad with zeros to padW.
     */
    public static float[] normCrop(byte[] bgr, int cw, int ch, int w48, int padW) {
        byte[] rs = ImageUtil.resizeRgbBilinear(bgr, cw, ch, w48, REC_H);
        float[] out = new float[3 * REC_H * padW];
        for (int y = 0; y < REC_H; y++) {
            for (int x = 0; x < w48; x++) {
                for (int c = 0; c < 3; c++) {
                    float v = (rs[(y * w48 + x) * 3 + c] & 0xFF) / 255f;
                    out[(c * REC_H + y) * padW + x] = (v - 0.5f) / 0.5f;
                }
            }
        }
        return out;
    }

    /** Single-crop target width: int(48*w/h), min 1 (Python int() truncation). */
    public static int singleWidth(int cw, int ch) {
        return Math.max(1, (int) (REC_H * (double) cw / Math.max(1, ch)));
    }

    /**
     * Batch of crops (sorted by aspect ascending, batch size <= 6 like rec_batch_num)
     * -> NCHW float padded to the batch max width int(48*maxRatio).
     */
    public static Batch makeBatch(List<byte[]> crops, List<int[]> wh) {
        return makeBatch(crops, wh, MAX_PAD_W, 1);
    }

    /** Same with the width ceiling and a step the padded width is rounded up to (never past the ceiling). */
    public static Batch makeBatch(List<byte[]> crops, List<int[]> wh, int maxPadW, int padStep) {
        int n = crops.size();
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) {
            idx[i] = i;
        }
        java.util.Arrays.sort(idx, (a, b2) -> Double.compare(
                (double) wh.get(a)[0] / Math.max(1, wh.get(a)[1]),
                (double) wh.get(b2)[0] / Math.max(1, wh.get(b2)[1])));
        double maxR = 0;
        for (int i : idx) {
            maxR = Math.max(maxR, (double) wh.get(i)[0] / Math.max(1, wh.get(i)[1]));
        }
        int padW = Math.max(1, (int) (REC_H * maxR));
        if (padStep > 1) {
            padW = (padW + padStep - 1) / padStep * padStep;
        }
        padW = Math.max(1, Math.min(maxPadW, padW));
        int[] widths = new int[n];
        float[][] rows = new float[n][];
        for (int k = 0; k < n; k++) {
            int i = idx[k];
            // Python: resized_w = ceil(48*ratio), capped at img_width (batch target).
            int w48 = (int) Math.ceil(REC_H * (double) wh.get(i)[0] / Math.max(1, wh.get(i)[1]));
            if (w48 > padW) {
                w48 = padW;
            }
            if (w48 < 1) {
                w48 = 1;
            }
            widths[k] = w48;
            rows[k] = normCrop(crops.get(i), wh.get(i)[0], wh.get(i)[1], w48, padW);
        }
        return new Batch(idx, rows, widths, padW);
    }

    public static final class Batch {
        public final Integer[] order;
        public final float[][] rows;
        public final int[] widths;
        public final int padW;

        Batch(Integer[] order, float[][] rows, int[] widths, int padW) {
            this.order = order;
            this.rows = rows;
            this.widths = widths;
            this.padW = padW;
        }

        public float[] nchw() {
            int n = rows.length;
            float[] out = new float[n * 3 * REC_H * padW];
            for (int i = 0; i < n; i++) {
                System.arraycopy(rows[i], 0, out, i * rows[i].length, rows[i].length);
            }
            return out;
        }

        public long[] shape() {
            return new long[] { rows.length, 3, REC_H, padW };
        }
    }
}
