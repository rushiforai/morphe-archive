package app.tikkamasalla.stremio.creditstext;

/**
 * CTC greedy decode ported from rapidocr_onnxruntime
 * ch_ppocr_v3_rec/utils.py CTCLabelDecode (predict path):
 * argmax, skip blank(0), drop consecutive duplicates, conf = mean of kept
 * step probs with 1e-50 appended (empty text -> conf 1e-50).
 */
public final class Ctc {
    private Ctc() {
    }

    public static final class Out {
        public final String text;
        public final double conf;

        Out(String text, double conf) {
            this.text = text;
            this.conf = conf;
        }
    }

    /** logits [T][C] (already softmaxed or not; only argmax/max used) -> decoded. */
    public static Out decode(float[][] prob, String[] chars) {
        int prev = -1;
        StringBuilder sb = new StringBuilder();
        double sum = 0;
        int n = 0;
        for (float[] step : prob) {
            int best = 0;
            float bv = step[0];
            for (int c = 1; c < step.length; c++) {
                if (step[c] > bv) {
                    bv = step[c];
                    best = c;
                }
            }
            if (best == 0) {
                prev = best;
                continue;
            }
            if (best == prev) {
                prev = best;
                continue;
            }
            prev = best;
            // chars[0] corresponds to class 1; chars[last] is the appended ' '.
            sb.append(chars[best - 1]);
            sum += bv;
            n++;
        }
        double conf = (sum + 1e-50) / (n + 1);
        return new Out(sb.toString(), conf);
    }
}
