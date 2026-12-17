package app.ayham.extension.music.automix;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A song's 3-band waveform for the Automix overview (automix-overview.js bandsOf): low under
 * 200 Hz, mid to 2.5 kHz, high above, the peak of each in 40 columns a second, one scale for the
 * three (the song's 99th percentile fills the lane). Made from the stretches the analysis already
 * decoded to disk (the song's opening and end, which is where its mixes are). The last few songs
 * are kept.
 */
public final class Waves {
    public static final int FR = 40;
    private static final String TAG = "AyhamAutomix";
    private static final Handler main = new Handler(Looper.getMainLooper());

    /** One decoded stretch: its columns start at [start] song seconds. */
    public static final class Seg {
        public double start;
        public float[] low, mid, high;
    }

    public static final class Wave {
        public final List<Seg> segs = new ArrayList<>();
        /** Made "ahead" (prewarm) or on "open"; [told]: the overview's first use was logged. */
        String how;
        boolean told;

        /**
         * The loudest moment of each band from song second [from] to [to] and 50 ms each side, as
         * {low, mid, high} (editor.md §14 rule 11): a column drawn this way gives Spotify's solid
         * envelope instead of a comb of single frames. False when no column is decoded there.
         */
        public boolean peaks(double from, double to, float[] out) {
            boolean any = false;
            out[0] = out[1] = out[2] = 0;
            for (Seg s : segs) {
                int i0 = Math.max(0, (int) Math.floor((from - s.start) * FR) - HOLD);
                int i1 = Math.min(s.mid.length - 1, (int) Math.floor((to - s.start) * FR) + HOLD);
                for (int i = i0; i <= i1; i++) {
                    any = true;
                    out[0] = Math.max(out[0], s.low[i]);
                    out[1] = Math.max(out[1], s.mid[i]);
                    out[2] = Math.max(out[2], s.high[i]);
                }
            }
            return any;
        }
    }

    /** The columns each side a waveform column's peak holds: 2 at 40 a second, 50 ms. */
    static final int HOLD = 2;

    private static final Map<String, Wave> cache = new LinkedHashMap<String, Wave>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Wave> e) {
            return size() > 6;
        }
    };
    /** id → when it may be tried again (the decoded audio was not there). */
    private static final Map<String, Long> busy = new HashMap<>();
    /** id → the overview's redraw once the waveform being made is in place. */
    private static final Map<String, Runnable> waiting = new HashMap<>();
    /** Songs whose last try made no waveform (no decoded audio yet, or a file that breaks it): tried again, not waited on. */
    private static final java.util.Set<String> none = new java.util.HashSet<>();

    private Waves() {
    }

    /**
     * Whether the song's waveform is drawn or known not to come for now (its last try made none):
     * the overview's play button and length pill wait for it (editor.md §14 rules 6, 7), not shown
     * over an empty window while a waveform is still made, as on a first open. Main thread.
     */
    public static boolean settled(String id) {
        return id == null || cache.containsKey(id) || none.contains(id);
    }

    /** The song's waveform, or null while it is made (then [ready] runs on the main thread once it is). */
    public static Wave get(String id, Runnable ready) {
        return get(id, ready, "open");
    }

    /**
     * Makes the song's waveform ahead, once its analysis has written the decoded opening and end
     * (the playing and next song): the overview then opens on a waveform already made. Any thread.
     */
    public static void prewarm(String id) {
        if (id == null) return;
        Looper m = Looper.getMainLooper();
        if (m == null || Looper.myLooper() == m) get(id, null, "ahead");
        else main.post(() -> get(id, null, "ahead"));
    }

    private static Wave get(String id, Runnable ready, String why) {
        if (id == null) return null;
        Wave w = cache.get(id);
        if (w != null) {
            if (!w.told && "open".equals(why)) {
                w.told = true;
                Log.i(TAG, "overview: waveform of " + id + " was ready (made " + w.how + ")");
            }
            return w;
        }
        // one made at a time per song: an overview opened while it is made ahead waits for that one
        // (only the latest overview's [ready] kept: it is asked again each frame)
        if (ready != null) waiting.put(id, ready);
        Long until = busy.get(id);
        long now = android.os.SystemClock.uptimeMillis();
        if (until != null && now < until) return null;
        busy.put(id, now + 5000);
        Context c = Automix.context();
        if (c == null) {
            none.add(id);
            return null;
        }
        long asked = now;
        new Thread(() -> {
            Wave made = null;
            boolean broke = false;
            try {
                made = make(c, id);
            } catch (Throwable t) {
                broke = true;
                Log.w(TAG, "overview: no waveform for " + id, t);
            }
            Wave done = made;
            boolean failed = broke;
            main.post(() -> {
                if (done == null) {
                    none.add(id);
                    waiting.remove(id);   // (its view may be gone by the next try: audit B3-05)
                    // not decoded (yet): tried again in 5 s; a file that breaks it, in a minute (asked each tick ahead)
                    if (failed) busy.put(id, android.os.SystemClock.uptimeMillis() + 60_000);
                    return;
                }
                busy.remove(id);
                none.remove(id);
                done.how = why;
                cache.put(id, done);
                Runnable r = waiting.remove(id);
                if (r != null) done.told = true;
                Log.i(TAG, "overview: waveform of " + id + " in place " + (android.os.SystemClock.uptimeMillis() - asked) + " ms after it was asked for ("
                        + why + (r != null ? ", the overview waited for it" : "") + ")");
                if (r != null) r.run();
            });
        }, "Automix-wave").start();
        return null;
    }

    /** No decode: the analysis' decoded opening and end on disk, read in 8 s slices. */
    private static Wave make(Context c, String id) throws Exception {
        long t0 = System.nanoTime();
        long[] readNs = new long[1];
        double sec = 0;
        Wave w = new Wave();
        for (Analyzer.Pcm pcm : new Analyzer.Pcm[]{Analyzer.head(c, id), Analyzer.tail(c, id)}) {
            if (pcm == null || pcm.frames < pcm.rate) continue;
            w.segs.add(bands(pcm, readNs));
            sec += pcm.frames / (double) pcm.rate;
        }
        long totalNs = System.nanoTime() - t0;
        if (w.segs.isEmpty()) return null;
        Log.i(TAG, String.format(java.util.Locale.US, "overview: waveform of %s made in %d ms (read %d ms, band pass %d ms, %.0f s of decoded audio, no decode)",
                id, totalNs / 1_000_000, readNs[0] / 1_000_000, (totalNs - readNs[0]) / 1_000_000, sec));
        // one scale for the three bands: the song's loud parts fill the lane
        int total = 0;
        for (Seg s : w.segs) total += s.mid.length;
        float[] all = new float[total];
        int k = 0;
        for (Seg s : w.segs) for (int i = 0; i < s.mid.length; i++) all[k++] = Math.max(s.low[i], Math.max(s.mid[i], s.high[i]));
        java.util.Arrays.sort(all);
        float top = all.length == 0 ? 1 : all[(int) Math.floor(all.length * 0.99)];
        if (!(top > 0)) top = 1;
        for (Seg s : w.segs)
            for (float[] b : new float[][]{s.low, s.mid, s.high})
                for (int i = 0; i < b.length; i++) b[i] = Math.min(1, b[i] / top);
        return w;
    }

    /** RBJ biquad low/high pass at 200 Hz / 2.5 kHz, the peak of each band per column. */
    static Seg bands(Analyzer.Pcm pcm) throws Exception {
        return bands(pcm, null);
    }

    /** As bands(pcm), the time spent reading the slices added to readNs[0] (when given). */
    static Seg bands(Analyzer.Pcm pcm, long[] readNs) throws Exception {
        int sr = pcm.rate, hop = Math.round(sr / (float) FR);
        double first = pcm.start();
        // the columns on the song's own grid of 1/40 s
        long firstCol = (long) Math.ceil(first * FR);
        int n = (int) Math.max(0, Math.floor(pcm.end() * FR) - firstCol);
        Seg s = new Seg();
        s.start = firstCol / (double) FR;
        s.low = new float[n];
        s.mid = new float[n];
        s.high = new float[n];
        double[] L = biquad(true, 200, sr), H = biquad(false, 2500, sr);
        double l1 = 0, l2 = 0, ly1 = 0, ly2 = 0, h1 = 0, h2 = 0, hy1 = 0, hy2 = 0;
        double sliceSec = 8;
        // 8 s slices copied in bulk (Pcm.readShorts): the same samples as the same floats Pcm.read gives
        for (double from = s.start; from < s.start + n / (double) FR; from += sliceSec) {
            long r0 = System.nanoTime();
            short[] lr = pcm.readShorts(from, Math.min(from + sliceSec, s.start + n / (double) FR));
            if (readNs != null) readNs[0] += System.nanoTime() - r0;
            int base = (int) Math.round((from - s.start) * sr);
            int frames = lr.length / 2;
            for (int i = 0; i < frames; i++) {
                float a = lr[2 * i] / 32768f, b = lr[2 * i + 1] / 32768f;
                double x = (a + b) / 2;
                double lo = L[0] * x + L[1] * l1 + L[2] * l2 - L[3] * ly1 - L[4] * ly2;
                l2 = l1;
                l1 = x;
                ly2 = ly1;
                ly1 = lo;
                double hi = H[0] * x + H[1] * h1 + H[2] * h2 - H[3] * hy1 - H[4] * hy2;
                h2 = h1;
                h1 = x;
                hy2 = hy1;
                hy1 = hi;
                int col = (base + i) / hop;
                if (col < 0 || col >= n) continue;
                float al = (float) Math.abs(lo), ah = (float) Math.abs(hi), am = (float) Math.abs(x - lo - hi);
                if (al > s.low[col]) s.low[col] = al;
                if (am > s.mid[col]) s.mid[col] = am;
                if (ah > s.high[col]) s.high[col] = ah;
            }
        }
        return s;
    }

    /** {b0, b1, b2, a1, a2}, normalized. */
    static double[] biquad(boolean lowPass, double f, double sr) {
        double q = Math.sqrt(0.5), w = 2 * Math.PI * f / sr, c = Math.cos(w), al = Math.sin(w) / (2 * q);
        double b0 = lowPass ? (1 - c) / 2 : (1 + c) / 2, b1 = lowPass ? 1 - c : -(1 + c), b2 = b0, a0 = 1 + al;
        return new double[]{b0 / a0, b1 / a0, b2 / a0, (-2 * c) / a0, (1 - al) / a0};
    }
}
