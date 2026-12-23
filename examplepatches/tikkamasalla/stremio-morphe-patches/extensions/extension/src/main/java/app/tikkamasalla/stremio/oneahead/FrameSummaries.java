package app.tikkamasalla.stremio.oneahead;

/**
 * SP-27a shared audio frame-summary core: one incremental producer turning decoded PCM
 * chunks into the canonical frame summaries (per-frame-normalised log bands, stored BEFORE
 * time-centring) that SP-25's disk cache and all four audio matchers reuse, so live
 * buffers, cached clips and reference scans are directly comparable without conversion.
 *
 * Code from SP-24 1f5553ae only (ThemeCoarse frameEnergies/growEnergies/featsFromEnergies
 * + the incremental headLin cache used by FastIntro.extendHeadFeats). Never int/p56.
 * Single math owner: ThemeCoarse delegates here (no second band-energy pipeline).
 * FastIntro delegates its head-feature growth here. Byte-for-byte identical output on the
 * live head + clip paths (see FrameSummariesGoldenSelfTest); the only deliberate value
 * change is PreparedEp.coarseHead on a raw slice with no head features, which now returns
 * empty instead of re-centring the slice on itself (pinned by the golden test).
 *
 * Stored form (SP-25 cache format): Frames {d, loud} where d holds log band energies
 * after per-frame mean removal (per-frame spectral shape, ThemeCoarse:163-169 — named
 * that, NOT unit-norm) BEFORE temporal centering, plus the per-frame loudness (mean log
 * energy before centering, never the ~0 centred sum). The centring mean is always over
 * the producer's full [0, T) before any slice (centred); slice/query APIs compute no mean
 * (slice), so a window slice keeps the whole-head temporal baseline instead of
 * re-centring over the slice alone. The new core never uses featsFromRange (that helper
 * re-centres over the slice: the trap later ports must avoid).
 */
final class FrameSummaries {
    private FrameSummaries() {}

    /**
     * Stored canonical frame summary: per-frame-normalised log bands before time-centring.
     */
    static final class Frames {
        /** [t*B] log bands after per-frame mean removal, before temporal centering. */
        final float[] d;
        /** [t] per-frame mean log energy before centering (loudness envelope). */
        final float[] loud;
        final int t;
        Frames(float[] d, float[] loud, int t) {
            this.d = d; this.loud = loud; this.t = t;
        }
    }

    /** Empty centred features (same shape as ThemeCoarse's empty Feats). Never throws. */
    private static ThemeCoarse.Feats empty() {
        return new ThemeCoarse.Feats(new float[0], new float[0], new double[1], new double[1], 0);
    }

    /** Frame count of nSamp raw samples at this hop (same convention as feats). */
    static int frameCount(int nSamp) {
        return ThemeCoarse.frameCount(nSamp);
    }

    /** Linear band energies of raw 8 kHz audio, same Hann/weights/windows as feats. */
    static float[] linearEnergies(float[] x) {
        return ThemeCoarse.frameEnergies(x);
    }

    /**
     * Extends kept linear-energy rows [0, oldT) of the first oldSamp samples with rows for
     * the grown raw buffer x (same samples: caller guarantees the prefix via extendEpx's
     * guard). Fully-covered frames are kept verbatim; only new/partial frames take FFTs.
     * Frames touching the rewritten tail (keepT*HOP+WIN > oldSamp) are recomputed, never
     * kept stale. Same keep convention as ThemeCoarse.growEnergies (mirrors :139-149).
     */
    static float[] grow(float[] x, float[] old, int oldT, int oldSamp) {
        int newT = ThemeCoarse.frameCount(x == null ? 0 : x.length);
        if (newT == 0) return new float[0];
        if (old == null || oldT <= 0 || oldSamp <= 0 || x.length < oldSamp || old.length < oldT * ThemeCoarse.B)
            return ThemeCoarse.frameEnergies(x);
        int keepT = 0;
        while (keepT < oldT && keepT < newT && keepT * ThemeCoarse.HOP + ThemeCoarse.WIN <= oldSamp) keepT++;
        if (keepT >= newT) return old;
        float[] e = keepT == 0 ? new float[newT * ThemeCoarse.B] : java.util.Arrays.copyOf(old, newT * ThemeCoarse.B);
        ThemeCoarse.appendEnergies(x, e, keepT, newT);
        return e;
    }

    /**
     * Log + per-frame mean removal over linear band energies (per-frame spectral shape).
     * No temporal centering: the stored canonical form (SP-25 cache format). Locks d+loud
     * bit-exact in FrameSummariesGoldenSelfTest.
     */
    static Frames preCentred(float[] e, int t) {
        int b = ThemeCoarse.B;
        if (e == null || t <= 0 || e.length < t * b)
            return new Frames(new float[0], new float[0], 0);
        float[] d = new float[t * b], loud = new float[t];
        for (int f = 0; f < t; f++) for (int k = 0; k < b; k++)
            d[f * b + k] = (float) Math.log(e[f * b + k] + ThemeCoarse.LOG_EPS);
        for (int f = 0; f < t; f++) { // per-frame spectral shape (E)
            double m = 0;
            for (int k = 0; k < b; k++) m += d[f * b + k];
            m /= b;
            loud[f] = (float) m; // loudness envelope before centering (never the ~0 centred sum)
            for (int k = 0; k < b; k++) d[f * b + k] -= (float) m;
        }
        return new Frames(d, loud, t);
    }

    /**
     * Temporal mean-centering over the producer's full [0, T): the centring mean is always
     * over the full stored frames, never over a slice. Same convention as feats.
     * Never throws. Does not mutate the stored Frames (the cache stays pre-centred).
     */
    static ThemeCoarse.Feats centred(Frames f) {
        try {
            if (f == null || f.t <= 0 || f.d == null || f.d.length < f.t * ThemeCoarse.B
                    || f.loud == null || f.loud.length < f.t)
                return empty();
            int t = f.t, b = ThemeCoarse.B;
            float[] d = java.util.Arrays.copyOf(f.d, t * b);
            for (int k = 0; k < b; k++) { // temporal mean-centering, same convention as feats
                double m = 0;
                for (int i = 0; i < t; i++) m += d[i * b + k];
                m /= Math.max(t, 1);
                for (int i = 0; i < t; i++) d[i * b + k] -= (float) m;
            }
            return ThemeCoarse.finish(java.util.Arrays.copyOf(d, d.length),
                    java.util.Arrays.copyOf(f.loud, t), t);
        } catch (RuntimeException bad) {
            return empty();
        }
    }

    /** Gain control + log + centering over linear band energies (delegates the split). */
    static ThemeCoarse.Feats featsFromEnergies(float[] e, int t) {
        return centred(preCentred(e, t));
    }

    /** One-shot head features straight from raw 8 kHz audio (no whole-head prep FFT). */
    static ThemeCoarse.Feats featsRaw(float[] x) {
        int t = ThemeCoarse.frameCount(x == null ? 0 : x.length);
        if (t == 0) return empty();
        return featsFromEnergies(ThemeCoarse.frameEnergies(x), t);
    }

    /**
     * Feature view over whole-head-centred rows [t0, t1): the same per-band baseline as
     * the whole-head search (no slice re-centring, so scores match the head search
     * exactly). Computes no mean. Never throws.
     */
    static ThemeCoarse.Feats slice(ThemeCoarse.Feats whole, int t0, int t1) {
        return ThemeCoarse.sliceCentered(whole, t0, t1);
    }

    /**
     * SP-27d sample-exact lag snap for locate (replaces the old prep+topLag refine):
     * zero-mean normalised cross-correlation of the clip template against the raw head
     * window over rel±range samples. No FFT, no bandpass: DC is removed by the means,
     * sub-band rumble stays uncorrelated with the clip (depresses the value, never moves
     * the argmax on broadband audio). The caller keeps its own acceptance gate and
     * drift bound; this only reports the best sample-exact lag in range.
     * Returns {bestRel, ncc} with bestRel relative to head[0], or null when the
     * template does not fit or every lag is degenerate. Never throws.
     */
    static double[] snapLag(float[] tmpl, float[] head, int rel, int range) {
        try {
            if (tmpl == null || head == null || tmpl.length <= 0 || head.length < tmpl.length) return null;
            int n = tmpl.length, m = head.length;
            double tm = 0;
            for (float v : tmpl) tm += v;
            tm /= n;
            double ex = 0;
            for (float v : tmpl) { double d = v - tm; ex += d * d; }
            if (!(ex > 0)) return null;
            double[] eb = new double[m + 1], sb = new double[m + 1];
            for (int i = 0; i < m; i++) { double v = head[i]; eb[i + 1] = eb[i] + v * v; sb[i + 1] = sb[i] + v; }
            int lo = Math.max(0, rel - range), hi = Math.min(m - n, rel + range);
            if (hi < lo) return null;
            int bestR = lo;
            double bestV = Double.NEGATIVE_INFINITY;
            for (int r = lo; r <= hi; r++) {
                double hm = (sb[r + n] - sb[r]) / n;
                double ey = eb[r + n] - eb[r] - n * hm * hm;
                if (!(ey > 0)) continue;
                double cc = 0;
                for (int i = 0; i < n; i++) cc += (tmpl[i] - tm) * (head[r + i] - hm);
                double v = cc / Math.sqrt(ex * ey);
                if (v > bestV) { bestV = v; bestR = r; }
            }
            if (bestV == Double.NEGATIVE_INFINITY) return null;
            return new double[]{bestR, bestV};
        } catch (RuntimeException bad) {
            return null;
        }
    }
}
