package app.morphe.extension.syncforreddit.ui.aipatterns;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.zip.GZIPInputStream;

/**
 * Looks for the faint fixed pattern Google's and OpenAI's image models leave in their pictures.
 *
 * <p>A port of the quick check of Rinne414's SynthID-detector (MIT, version 2.2.0, commit
 * 196307b): the whole picture in its eight orientations, then unscaled crops of the sizes the
 * generators deliver. Its slow search for screenshots and resized crops is left out. The method
 * is the upstream one and every number below is copied from it, so a strength measured here is
 * the strength the detector reports for the same file.
 *
 * <p>How it works, briefly. The picture is cut into 8 x 8 blocks as a JPEG is, and every
 * frequency is replaced by a score that is large where a faint added signal would show. That
 * score map is laid onto a 512 x 512 frame at the scale of the original the picture is assumed
 * to be, and compared at every offset with a stored pattern, the average of the same scores over
 * hundreds of generated pictures. A real match gives one sharp peak, measured in standard
 * deviations of the comparison itself.
 *
 * <p>Plain Java on purpose: nothing here touches Android, so the port is checked against the
 * upstream program on a desktop, file by file.
 */
public final class PatternMatch {

    /** Side of the frame the patterns are stored in. */
    static final int N = 512;
    private static final int HALF = N / 2 + 1;
    private static final int SLACK = 3;

    static final int MIN_SIDE = 128;
    private static final int MAX_PIXELS = 2_100_000;
    private static final int[][] BLOCK_SHIFTS = {{0, 0}, {2, 6}, {4, 4}, {6, 2}};
    private static final double DEAD_ZONE = 1.501;
    private static final double SCALE_FLOOR = 0.5;
    private static final double SCALE_SELF = 0.3;
    private static final double SCALE_MIN = 0.05;
    private static final double ENERGY_CAP = 3;
    private static final double EDGE_SPREAD = 12;
    private static final int EDGE_MIN = 20;
    private static final double MIN_CONTENT = 0.2;
    private static final double MIN_NATIVE_SIDE = 0.45;

    /** The stored patterns, in the order of the file. */
    static final String[] NAMES = {
            "google", "openai", "google-2024", "openai-2-early", "openai-1.5", "openai-1",
    };

    /** Strength needed for the whole picture, per pattern. */
    private static final double[] WHOLE = {5.75, 5.71, 5.78, 8.5, 6.38, 6.16};

    /** Strength needed for an unscaled crop, per pattern. */
    private static final double[] NATIVE = {7.33, 6.87, 7.23, 7.51, 7.31, 7.2};

    /** Portrait sizes the generators deliver; Google's at four scales, both ways round. */
    private static final int[][] GOOGLE_SIZES = {
            {1024, 1024}, {832, 1248}, {848, 1264}, {864, 1184}, {896, 1200},
            {896, 1152}, {928, 1152}, {768, 1344}, {768, 1376}, {672, 1536}, {672, 1584},
            {896, 1280}, {768, 1408}, {512, 2048},
    };
    private static final double[] GOOGLE_SCALES = {0.5, 1, 2, 4};
    private static final int[][] OPENAI_SIZES = {
            {1024, 1024}, {1254, 1254}, {1024, 1536}, {1086, 1448}, {1122, 1402},
            {941, 1672}, {1008, 1792}, {1024, 1344}, {1152, 2048}, {2048, 2048},
            {1344, 1776}, {1632, 2048},
    };

    private static final double[] DCT = new double[64];

    static {
        for (int u = 0; u < 8; u++) {
            for (int x = 0; x < 8; x++) {
                DCT[u * 8 + x] = (u == 0 ? Math.sqrt(1.0 / 8) : 0.5)
                        * Math.cos((2 * x + 1) * u * Math.PI / 16);
            }
        }
    }

    /** What was found, or the nearest miss. */
    public static final class Result {
        /** The pattern found, as named in {@link #NAMES}, or null. */
        public final String found;
        /** Strength of the match that decided, or of the nearest miss. */
        public final double strength;
        /** Strength that was needed. */
        public final double needed;
        /** "whole" or "native", where something was found. */
        public final String stage;
        /** The picture is under 128 pixels on a side, so nothing was looked for. */
        public final boolean tooSmall;
        /** Strength per pattern over the whole picture, for the tests. */
        double[] whole;
        /** How long each step took, for the log. */
        public String took = "";

        Result(String found, double strength, double needed, String stage, boolean tooSmall) {
            this.found = found;
            this.strength = strength;
            this.needed = needed;
            this.stage = stage;
            this.tooSmall = tooSmall;
        }

        /** "Google", "OpenAI", or null. */
        public String maker() {
            if (found == null) return null;
            return found.startsWith("google") ? "Google" : "OpenAI";
        }

        @Override
        public String toString() {
            if (tooSmall) return "too small";
            return (found == null ? "not found" : "FOUND " + found + " (" + stage + ")")
                    + String.format(java.util.Locale.ROOT, " strength %.2f, needed %.2f",
                    strength, needed);
        }
    }

    /** Asked between steps whether the check is still wanted. */
    public interface Stop {
        boolean now();
    }

    /** Thrown where a check was given up on. */
    public static final class Stopped extends IOException {
        Stopped() {
            super("no longer wanted");
        }
    }

    private static final Stop NEVER_STOP = () -> false;

    private static void unless(Stop stop) throws Stopped {
        if (stop.now()) throw new Stopped();
    }

    /** Hands over rows of the picture, as ARGB. */
    public interface Rows {
        /** Fills `into` with rows [from, to), row by row, `width` values each. */
        void read(int from, int to, int[] into) throws IOException;
    }

    private final byte[] patterns;

    /** Runs the patterns side by side, or null to run them one after another. */
    private final java.util.concurrent.ExecutorService threads;

    /** The patterns' spectra, made on first use; three channels each. */
    private volatile Spectrum[][] spectra;

    /**
     * @param gzipped The upstream `patterns.bin`, gzipped int8 [pattern][channel][y][x].
     * @param threads Where to run the patterns side by side, or null.
     */
    public PatternMatch(InputStream gzipped, java.util.concurrent.ExecutorService threads)
            throws IOException {
        this.threads = threads;
        ByteArrayOutputStream out = new ByteArrayOutputStream(NAMES.length * 3 * N * N);
        try (InputStream in = new GZIPInputStream(gzipped)) {
            byte[] buffer = new byte[65536];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        }
        patterns = out.toByteArray();
        if (patterns.length != NAMES.length * 3 * N * N) {
            throw new IOException("patterns are " + patterns.length + " bytes");
        }
    }

    /** Makes the patterns' spectra now, so that a check timed next does not include them. */
    public void prepare() throws IOException {
        spectra();
    }

    /** Forgets the spectra, which take about 19 MB, until they are next needed. */
    public void release() {
        spectra = null;
    }

    private interface Each {
        void run(int i) throws Exception;
    }

    /** Runs `each` for 0 to count - 1, side by side where there are threads. */
    private void parallel(int count, Each each) throws IOException {
        if (threads == null) {
            try {
                for (int i = 0; i < count; i++) each.run(i);
            } catch (RuntimeException | IOException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new IOException(ex);
            }
            return;
        }
        List<java.util.concurrent.Future<?>> running = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            final int at = i;
            running.add(threads.submit(() -> {
                each.run(at);
                return null;
            }));
        }
        try {
            for (java.util.concurrent.Future<?> one : running) one.get();
        } catch (java.util.concurrent.ExecutionException ex) {
            if (ex.getCause() instanceof Stopped) throw (Stopped) ex.getCause();
            throw new IOException(ex.getCause());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException(ex);
        }
    }

    private Spectrum[][] spectra() throws IOException {
        Spectrum[][] made = spectra;
        if (made != null) return made;
        synchronized (this) {
            if (spectra != null) return spectra;
            Spectrum[][] building = new Spectrum[NAMES.length][3];
            parallel(NAMES.length * 3, i -> {
                float[] plane = new float[N * N];
                int at = i * N * N;
                for (int k = 0; k < N * N; k++) plane[k] = patterns[at + k];
                building[i / 3][i % 3] = Spectrum.of(plane);
            });
            made = building;
            spectra = made;
            return made;
        }
    }

    // ---------------------------------------------------------------------------------------
    // The check

    /** Whole picture, then unscaled crops. */
    public Result check(int width, int height, Rows rows) throws IOException {
        return check(width, height, rows, NEVER_STOP);
    }

    /** Whole picture, then unscaled crops, giving up as soon as `stop` says so. */
    public Result check(int width, int height, Rows rows, Stop stop) throws IOException {
        return check(width, height, rows, stop, true);
    }

    /**
     * @param crops Whether pieces of the picture are looked at as well as the whole of it, for one
     *              cut out of a larger picture. That is more than half the work, and over 318
     *              pictures from Reddit it found nothing the whole had not.
     */
    public Result check(int width, int height, Rows rows, Stop stop, boolean crops)
            throws IOException {
        if (Math.min(width, height) < MIN_SIDE) {
            return new Result(null, 0, 0, null, true);
        }
        long t0 = System.nanoTime();
        Planes planes = readPlanes(rows, height, width, stop);
        unless(stop);
        long t1 = System.nanoTime();
        float[][] maps = scoreMaps(planes);
        unless(stop);
        long t2 = System.nanoTime();
        int mh = planes.h / 16 * 16, mw = planes.w / 16 * 16;
        Spectrum[][] patterns = spectra();
        long t3 = System.nanoTime();

        double[] whole = new double[NAMES.length];
        java.util.Arrays.fill(whole, -9);
        int[] box = contentBox(planes);
        if (box != null) {
            Map[] cut = cut(maps, mw, box);
            best(whole, wholeView(cut, box[1] - box[0], box[3] - box[2], patterns, stop));
        }
        best(whole, wholeView(new Map[]{
                new Map(maps[0], mh, mw), new Map(maps[1], mh / 2, mw / 2),
                new Map(maps[2], mh / 2, mw / 2)}, planes.h, planes.w, patterns, stop));

        long t4 = System.nanoTime();
        String took = "read " + ms(t1 - t0) + ", score " + ms(t2 - t1) + ", patterns "
                + ms(t3 - t2) + ", whole " + ms(t4 - t3);
        Result decided = strongest(whole, WHOLE, "whole");
        decided.whole = whole;
        decided.took = took;
        if (decided.found != null) return decided;

        List<double[]> originals = new ArrayList<>();
        for (int[] size : crops ? nativeCrops(height, width) : new ArrayList<int[]>()) {
            originals.add(new double[]{
                    size[0] * (double) planes.h / height, size[1] * (double) planes.w / width});
        }
        if (!originals.isEmpty()) {
            double[] pieces = nativeView(new Map[]{
                    new Map(maps[0], mh, mw), new Map(maps[1], mh / 2, mw / 2),
                    new Map(maps[2], mh / 2, mw / 2)}, planes.h, planes.w, originals, patterns, stop);
            took += ", " + originals.size() + " crops " + ms(System.nanoTime() - t4);
            Result native_ = strongest(pieces, NATIVE, "native");
            native_.whole = whole;
            native_.took = took;
            if (native_.found != null) return native_;
        }
        Result missed = new Result(null, decided.strength, decided.needed, null, false);
        missed.whole = whole;
        missed.took = took;
        return missed;
    }

    private static String ms(long nanos) {
        return nanos / 1_000_000 + "ms";
    }

    private static void best(double[] into, double[] found) {
        for (int i = 0; i < into.length; i++) into[i] = Math.max(into[i], found[i]);
    }

    /** The pattern furthest above, or least below, what it needs. */
    private static Result strongest(double[] z, double[] needed, String stage) {
        int top = 0;
        for (int i = 1; i < z.length; i++) {
            if (z[i] - needed[i] > z[top] - needed[top]) top = i;
        }
        boolean found = z[top] >= needed[top];
        return new Result(found ? NAMES[top] : null, z[top], needed[top],
                found ? stage : null, false);
    }

    /** Native sizes, as [height, width], an h x w picture could be an unscaled crop of. */
    static List<int[]> nativeCrops(int h, int w) {
        TreeSet<Long> sizes = new TreeSet<>();
        for (int[] s : GOOGLE_SIZES) {
            for (double k : GOOGLE_SCALES) {
                int a = (int) (s[0] * k), b = (int) (s[1] * k);
                sizes.add(((long) a << 32) | b);
                sizes.add(((long) b << 32) | a);
            }
        }
        for (int[] s : OPENAI_SIZES) {
            sizes.add(((long) s[0] << 32) | s[1]);
            sizes.add(((long) s[1] << 32) | s[0]);
        }
        List<int[]> out = new ArrayList<>();
        for (long packed : sizes) {
            int ww = (int) (packed >> 32), hh = (int) packed;
            if (h <= hh && w <= ww && !(h == hh && w == ww)
                    && h >= MIN_NATIVE_SIDE * hh && w >= MIN_NATIVE_SIDE * ww) {
                out.add(new int[]{hh, ww});
            }
        }
        return out;
    }

    // ---------------------------------------------------------------------------------------
    // Correlation

    private static final class Map {
        final float[] data;
        final int h, w;

        Map(float[] data, int h, int w) {
            this.data = data;
            this.h = h;
            this.w = w;
        }
    }

    /** The maps inside a content box. */
    private static Map[] cut(float[][] maps, int mw, int[] box) {
        Map[] out = new Map[3];
        for (int i = 0; i < 3; i++) {
            int k = i == 0 ? 1 : 2, fullW = mw / k;
            int h = (box[1] - box[0]) / k, w = (box[3] - box[2]) / k;
            float[] data = new float[h * w];
            for (int y = 0; y < h; y++) {
                System.arraycopy(maps[i], (box[0] / k + y) * fullW + box[2] / k,
                        data, y * w, w);
            }
            out[i] = new Map(data, h, w);
        }
        return out;
    }

    /** Frame positions and weights each sample is added to, wrapping around. */
    private static final class Taps {
        final int count;
        final int[] at;
        final float[] weight;

        Taps(int size, double scale) {
            double reach = Math.max(1, scale);
            count = (int) Math.ceil(2 * reach);
            at = new int[size * count];
            weight = new float[size * count];
            for (int i = 0; i < size; i++) {
                double centre = (i + 0.5) * scale - 0.5;
                int first = (int) Math.floor(centre - reach) + 1;
                for (int t = 0; t < count; t++) {
                    double v = Math.max(0, 1 - Math.abs(first + t - centre) / reach) / reach;
                    at[i * count + t] = Math.floorMod(first + t, N);
                    weight[i * count + t] = (float) v;
                }
            }
        }
    }

    /** One map laid on the frame for an original of height x width. */
    private static float[] frame(Map m, double height, double width, int step) {
        return foldCols(foldRows(m, height, step), m.w, width, step);
    }

    /** The map's rows laid onto the frame's rows for an original of `height`: N x m.w. */
    private static float[] foldRows(Map m, double height, int step) {
        Taps down = new Taps(m.h, N / height * step);
        float[] rows = new float[N * m.w];
        for (int y = 0, t = 0; y < m.h; y++) {
            for (int k = 0; k < down.count; k++, t++) {
                float v = down.weight[t];
                if (v == 0) continue;
                int to = down.at[t] * m.w, from = y * m.w;
                for (int x = 0; x < m.w; x++) rows[to + x] += v * m.data[from + x];
            }
        }
        return rows;
    }

    /** Folded rows laid onto the frame's columns for an original of `width`: N x N. */
    private static float[] foldCols(float[] rows, int w, double width, int step) {
        Taps across = new Taps(w, N / width * step);
        float[] grid = new float[N * N];
        for (int x = 0, t = 0; x < w; x++) {
            for (int k = 0; k < across.count; k++, t++) {
                float v = across.weight[t];
                if (v == 0) continue;
                int col = across.at[t];
                for (int y = 0; y < N; y++) grid[y * N + col] += v * rows[y * w + x];
            }
        }
        return grid;
    }

    /** The highest strength near offset nought, per pattern, over the eight orientations.
     * The orientations are those of the upstream check: each flip and their transposes. */
    private double[] wholeView(Map[] maps, int height, int width, Spectrum[][] patterns,
                               Stop stop) throws IOException {
        Spectrum[] upright = new Spectrum[3];
        parallel(3, c -> upright[c] = Spectrum.of(frame(maps[c], height, width,
                c == 0 ? 1 : 2)));
        double[] best = new double[NAMES.length];
        parallel(NAMES.length, p -> {
            Spectrum[] image = {new Spectrum(), new Spectrum(), new Spectrum()};
            Near near = new Near();
            double top = -9;
            for (int turn = 0; turn < 8; turn++) {
                unless(stop);
                for (int c = 0; c < 3; c++) Spectrum.turned(upright[c], turn, image[c]);
                top = Math.max(top, near.peak(image, patterns[p]));
            }
            best[p] = top;
        });
        return best;
    }

    /** The highest strength per pattern over unscaled crops of the given originals. */
    private double[] nativeView(Map[] maps, int h, int w, List<double[]> originals,
                                Spectrum[][] patterns, Stop stop) throws IOException {
        double[] best = new double[NAMES.length];
        java.util.Arrays.fill(best, -9);
        Spectrum[] image = new Spectrum[3];
        float[][] maps_ = new float[NAMES.length][N * N];
        for (double[] original : originals) {
            unless(stop);
            parallel(3, ch -> image[ch] = Spectrum.of(frame(maps[ch], original[0], original[1],
                    ch == 0 ? 1 : 2)));
            boolean[] down = offsets(h, original[0]);
            boolean[] across = offsets(w, original[1]);
            parallel(NAMES.length, p -> {
                float[] c = maps_[p];
                double spread = Spectrum.correlate(image, patterns[p], c, down);
                double top = Double.NEGATIVE_INFINITY;
                for (int y = 0; y < N; y++) {
                    if (!down[y]) continue;
                    for (int x = 0; x < N; x++) {
                        if (across[x] && c[y * N + x] > top) top = c[y * N + x];
                    }
                }
                best[p] = Math.max(best[p], top / spread);
            });
        }
        return best;
    }

    // ---------------------------------------------------------------------------------------
    // The deeper search, for screenshots and resized or cropped pictures

    /** Says how far the deeper search has got, from 0 to 1. */
    public interface Progress {
        void at(float done);
    }

    /** Strength the deeper search needs, for the two patterns it uses: Google's and OpenAI's. */
    private static final double[] WIDE = {8.34, 7.91};

    private static final double STEP = 0.005, MIN_KEPT = 0.5, MIN_SHARE = 0.2;
    private static final double[] ASPECTS = {
            1.0, 0.4315, 0.5455, 0.5604, 0.5714, 0.6688, 0.7297, 0.7483, 0.7778, 0.8028,
    };
    private static final double REFINE_FROM = 4.5;
    private static final int REFINE_COUNT = 6;
    private static final double[] REFINE_STEPS = {-0.003, -0.0015, 0.0, 0.0015, 0.003};

    /**
     * Upstream's slow stage: the picture as part of an original of unknown size, laid on the
     * frame at every plausible scale and shape, which is what finds the pattern in a screenshot
     * or in a picture resized or cropped since. Thousands of sizes, so it stops at the first
     * match, and the best few near misses are tried again at finer steps.
     */
    public Result deep(int width, int height, Rows rows, Stop stop, Progress progress)
            throws IOException {
        if (Math.min(width, height) < MIN_SIDE) {
            return new Result(null, 0, 0, null, true);
        }
        Planes planes = readPlanes(rows, height, width, stop);
        unless(stop);
        float[][] scored = scoreMaps(planes);
        unless(stop);
        int mh = planes.h / 16 * 16, mw = planes.w / 16 * 16;
        Map[] maps = {new Map(scored[0], mh, mw), new Map(scored[1], mh / 2, mw / 2),
                new Map(scored[2], mh / 2, mw / 2)};
        Spectrum[][] patterns = spectra();
        List<double[]> originals = wideSearch(planes.h, planes.w);
        if (originals.isEmpty()) return new Result(null, 0, WIDE[0], null, false);

        // Grouped by height, so each height's rows are folded once for all its widths.
        java.util.TreeMap<Double, List<double[]>> byHeight = new java.util.TreeMap<>();
        for (double[] o : originals) {
            List<double[]> group = byHeight.get(o[0]);
            if (group == null) byHeight.put(o[0], group = new ArrayList<>());
            group.add(o);
        }
        List<double[]> ranked = new ArrayList<>(); // {z, pattern, height, width}
        int[] done = {0};
        double[] found = null;
        for (java.util.Map.Entry<Double, List<double[]>> group : byHeight.entrySet()) {
            unless(stop);
            double[][] z = peaks(maps, planes.h, planes.w, group.getKey(), group.getValue(),
                    new int[]{0, 1}, patterns, stop);
            List<double[]> widths = group.getValue();
            for (int i = 0; i < widths.size(); i++) {
                for (int p = 0; p < 2; p++) {
                    double[] hit = {z[i][p], p, widths.get(i)[0], widths.get(i)[1]};
                    ranked.add(hit);
                    if (hit[0] >= WIDE[p] && (found == null || hit[0] > found[0])) found = hit;
                }
            }
            done[0] += widths.size();
            if (progress != null) progress.at(Math.min(1f, done[0] / (originals.size() * 1.04f)));
            if (found != null) break;
        }
        if (found == null) {
            java.util.Collections.sort(ranked, (a, b) -> Double.compare(b[0], a[0]));
            for (int r = 0; r < Math.min(REFINE_COUNT, ranked.size()) && found == null; r++) {
                double[] near = ranked.get(r);
                if (near[0] < REFINE_FROM) break;
                int p = (int) near[1];
                for (double a : REFINE_STEPS) {
                    unless(stop);
                    List<double[]> fine = new ArrayList<>();
                    double h = near[2] * (1 + a);
                    for (double b : REFINE_STEPS) fine.add(new double[]{h, near[3] * (1 + b)});
                    double[][] z = peaks(maps, planes.h, planes.w, h, fine, new int[]{p},
                            patterns, stop);
                    for (int i = 0; i < fine.size(); i++) {
                        if (z[i][0] >= WIDE[p] && (found == null || z[i][0] > found[0])) {
                            found = new double[]{z[i][0], p, h, fine.get(i)[1]};
                        }
                        if (z[i][0] > near[0]) near = new double[]{z[i][0], p, h, fine.get(i)[1]};
                    }
                    ranked.set(r, near);
                }
            }
        }
        if (progress != null) progress.at(1f);
        if (found != null) {
            int p = (int) found[1];
            return new Result(NAMES[p], found[0], WIDE[p], "wide", false);
        }
        double[] nearest = ranked.isEmpty() ? new double[]{0, 0} : ranked.get(0);
        for (double[] r : ranked) {
            if (r[0] - WIDE[(int) r[1]] > nearest[0] - WIDE[(int) nearest[1]]) nearest = r;
        }
        return new Result(null, nearest[0], WIDE[(int) nearest[1]], null, false);
    }

    /**
     * The highest strength at the allowed offsets, for originals of one height and several
     * widths, for the patterns named: [width][pattern].
     */
    private double[][] peaks(Map[] maps, int h, int w, double height, List<double[]> widths,
                             int[] which, Spectrum[][] patterns, Stop stop) throws IOException {
        float[][] rowsFolded = new float[3][];
        for (int c = 0; c < 3; c++) rowsFolded[c] = foldRows(maps[c], height, c == 0 ? 1 : 2);
        boolean[] down = offsets(h, height);
        double[][] out = new double[widths.size()][which.length];
        parallel(widths.size(), i -> {
            unless(stop);
            double width = widths.get(i)[1];
            Spectrum[] image = new Spectrum[3];
            for (int c = 0; c < 3; c++) {
                image[c] = Spectrum.of(foldCols(rowsFolded[c], maps[c].w, width,
                        c == 0 ? 1 : 2));
            }
            boolean[] across = offsets(w, width);
            float[] c = new float[N * N];
            for (int k = 0; k < which.length; k++) {
                double spread = Spectrum.correlate(image, patterns[which[k]], c, down);
                double top = Double.NEGATIVE_INFINITY;
                for (int y = 0; y < N; y++) {
                    if (!down[y]) continue;
                    for (int x = 0; x < N; x++) {
                        if (across[x] && c[y * N + x] > top) top = c[y * N + x];
                    }
                }
                out[i][k] = top / spread;
            }
        });
        return out;
    }

    /** [height, width] of the originals tried, as upstream's `wide_search`. */
    static List<double[]> wideSearch(int h, int w) {
        TreeSet<Double> aspects = new TreeSet<>();
        for (double r : ASPECTS) {
            aspects.add(r);
            aspects.add(1 / r);
        }
        long low = (long) Math.floor(Math.log(Math.min(h, w) * 0.2) / STEP);
        long high = (long) Math.ceil(Math.log(Math.max(h, w) * 5.0) / STEP);
        List<double[]> originals = new ArrayList<>();
        for (long k = low; k <= high; k++) {
            double height = Math.exp(k * STEP);
            for (double a : aspects) {
                double width = height * a;
                double seen = Math.min(h, height) * Math.min(w, width);
                if (seen >= MIN_KEPT * height * width && seen >= MIN_SHARE * h * w) {
                    originals.add(new double[]{height, width});
                }
            }
        }
        return originals;
    }

    /** Offsets at which the picture and the original overlap fully, give or take SLACK. */
    static boolean[] offsets(double size, double original) {
        double span = (original - size) * N / original;
        int low = (int) Math.floor(Math.min(0, span)) - SLACK;
        int high = (int) Math.ceil(Math.max(0, span)) + SLACK;
        boolean[] mask = new boolean[N];
        for (int k = low; k <= Math.min(high, low + N - 1); k++) mask[Math.floorMod(k, N)] = true;
        return mask;
    }

    /**
     * The comparison at the 49 offsets within SLACK of nought, which is all the whole-picture
     * stage reads: an inverse transform down each column, then the seven wanted rows summed
     * across for the seven wanted columns.
     */
    private static final class Near {
        private static final int SIDE = 2 * SLACK + 1;
        /** e^(2 pi i k d / N) for d = -SLACK..SLACK and k up to HALF. */
        private final double[] cos = new double[SIDE * HALF], sin = new double[SIDE * HALF];
        private final float[] cre = new float[N * HALF], cim = new float[N * HALF];
        private final float[] zr = new float[N], zi = new float[N];
        private final double[] rowRe = new double[SIDE * HALF], rowIm = new double[SIDE * HALF];

        Near() {
            for (int d = 0; d < SIDE; d++) {
                for (int k = 0; k < HALF; k++) {
                    double a = 2 * Math.PI * k * (d - SLACK) / N;
                    cos[d * HALF + k] = Math.cos(a);
                    sin[d * HALF + k] = Math.sin(a);
                }
            }
        }

        double peak(Spectrum[] image, Spectrum[] pattern) {
            double energy = Spectrum.product(image, pattern, cre, cim);
            for (int kx = 0; kx < HALF; kx++) {
                for (int ky = 0; ky < N; ky++) {
                    zr[ky] = cre[ky * HALF + kx];
                    zi[ky] = cim[ky * HALF + kx];
                }
                Fft.inverse(zr, zi);
                for (int d = 0; d < SIDE; d++) {
                    int y = Math.floorMod(d - SLACK, N);
                    rowRe[d * HALF + kx] = zr[y];
                    rowIm[d * HALF + kx] = zi[y];
                }
            }
            double best = Double.NEGATIVE_INFINITY;
            for (int dy = 0; dy < SIDE; dy++) {
                for (int dx = 0; dx < SIDE; dx++) {
                    double sum = 0;
                    for (int kx = 0; kx < HALF; kx++) {
                        double weight = kx == 0 || kx == N / 2 ? 1 : 2;
                        sum += weight * (rowRe[dy * HALF + kx] * cos[dx * HALF + kx]
                                - rowIm[dy * HALF + kx] * sin[dx * HALF + kx]);
                    }
                    best = Math.max(best, sum);
                }
            }
            return best / Math.sqrt(energy + 1e-20);
        }
    }

    /** Half the spectrum of a real N x N plane: N rows of HALF frequencies. */
    static final class Spectrum {
        final float[] re = new float[N * HALF], im = new float[N * HALF];

        static Spectrum of(float[] plane) {
            Spectrum s = new Spectrum();
            float[] zr = new float[N], zi = new float[N];
            // rows two at a time, as the real and imaginary parts of one transform
            for (int y = 0; y < N; y += 2) {
                boolean empty = true;
                for (int x = 0; x < N; x++) {
                    zr[x] = plane[y * N + x];
                    zi[x] = plane[(y + 1) * N + x];
                    if (zr[x] != 0 || zi[x] != 0) empty = false;
                }
                // A picture laid on a frame larger than itself leaves rows with nothing in
                // them, whose transform is nothing; the spectrum starts out as nothing too.
                if (empty) continue;
                Fft.forward(zr, zi);
                for (int k = 0; k < HALF; k++) {
                    int m = (N - k) % N;
                    float ar = (zr[k] + zr[m]) / 2, ai = (zi[k] - zi[m]) / 2;
                    float br = (zi[k] + zi[m]) / 2, bi = (zr[m] - zr[k]) / 2;
                    s.re[y * HALF + k] = ar;
                    s.im[y * HALF + k] = ai;
                    s.re[(y + 1) * HALF + k] = br;
                    s.im[(y + 1) * HALF + k] = bi;
                }
            }
            // then down each column
            for (int k = 0; k < HALF; k++) {
                for (int y = 0; y < N; y++) {
                    zr[y] = s.re[y * HALF + k];
                    zi[y] = s.im[y * HALF + k];
                }
                Fft.forward(zr, zi);
                for (int y = 0; y < N; y++) {
                    s.re[y * HALF + k] = zr[y];
                    s.im[y * HALF + k] = zi[y];
                }
            }
            return s;
        }

        /**
         * The spectrum of the plane turned as {@link #orient} turns it, worked out from the
         * upright one rather than transformed again: a flip negates a frequency and adds a
         * phase, and a transpose swaps the two.
         */
        static void turned(Spectrum up, int turn, Spectrum out) {
            boolean flipY = (turn & 1) != 0, flipX = (turn & 2) != 0, swap = (turn & 4) != 0;
            for (int ky = 0; ky < N; ky++) {
                for (int kx = 0; kx < HALF; kx++) {
                    int fy = flipY ? (N - ky) % N : ky, fx = flipX ? (N - kx) % N : kx;
                    int row = swap ? fx : fy, col = swap ? fy : fx;
                    float re, im;
                    if (col < HALF) {
                        re = up.re[row * HALF + col];
                        im = up.im[row * HALF + col];
                    } else {
                        int at = ((N - row) % N) * HALF + (N - col);
                        re = up.re[at];
                        im = -up.im[at];
                    }
                    int phase = ((flipY ? ky : 0) + (flipX ? kx : 0)) % N;
                    if (phase != 0) {
                        float c = Fft.cos(phase), si = -Fft.sin(phase);
                        float r = re * c - im * si;
                        im = re * si + im * c;
                        re = r;
                    }
                    out.re[ky * HALF + kx] = re;
                    out.im[ky * HALF + kx] = im;
                }
            }
        }

        /**
         * conj(image) x pattern, summed over the channels, into (re, im).
         *
         * @return The sum of its squares over the whole spectrum.
         */
        static double product(Spectrum[] image, Spectrum[] pattern, float[] re, float[] im) {
            double energy = 0;
            for (int i = 0; i < N * HALF; i++) {
                float r = 0, m = 0;
                for (int c = 0; c < 3; c++) {
                    float ar = image[c].re[i], ai = image[c].im[i];
                    float br = pattern[c].re[i], bi = pattern[c].im[i];
                    r += ar * br + ai * bi;
                    m += ar * bi - ai * br;
                }
                re[i] = r;
                im[i] = m;
                int kx = i % HALF;
                energy += (kx == 0 || kx == N / 2 ? 1 : 2) * ((double) r * r + (double) m * m);
            }
            return energy;
        }

        /**
         * The comparison at every offset, into `out` (scaled by N x N), for the rows in `rows`.
         *
         * @return The spread to divide by, in the same scale.
         */
        static double correlate(Spectrum[] image, Spectrum[] pattern, float[] out,
                                boolean[] rows) {
            float[] cre = new float[N * HALF], cim = new float[N * HALF];
            double energy = product(image, pattern, cre, cim);
            float[] zr = new float[N], zi = new float[N];
            // inverse down each column
            for (int k = 0; k < HALF; k++) {
                for (int y = 0; y < N; y++) {
                    zr[y] = cre[y * HALF + k];
                    zi[y] = cim[y * HALF + k];
                }
                Fft.inverse(zr, zi);
                for (int y = 0; y < N; y++) {
                    cre[y * HALF + k] = zr[y];
                    cim[y * HALF + k] = zi[y];
                }
            }
            // then each wanted row, filling in the half that mirrors the other
            for (int y = 0; y < N; y++) {
                if (!rows[y]) continue;
                for (int k = 0; k < HALF; k++) {
                    zr[k] = cre[y * HALF + k];
                    zi[k] = cim[y * HALF + k];
                }
                for (int k = HALF; k < N; k++) {
                    zr[k] = zr[N - k];
                    zi[k] = -zi[N - k];
                }
                Fft.inverse(zr, zi);
                System.arraycopy(zr, 0, out, y * N, N);
            }
            return Math.sqrt(energy + 1e-20);
        }
    }

    /** A radix-2 transform of length N, in place. */
    static final class Fft {
        private static final float[] COS = new float[N / 2], SIN = new float[N / 2];
        private static final int[] REVERSED = new int[N];

        static {
            for (int k = 0; k < N / 2; k++) {
                COS[k] = (float) Math.cos(2 * Math.PI * k / N);
                SIN[k] = (float) -Math.sin(2 * Math.PI * k / N);
            }
            int bits = Integer.numberOfTrailingZeros(N);
            for (int i = 0; i < N; i++) REVERSED[i] = Integer.reverse(i) >>> (32 - bits);
        }

        /** cos(2 pi k / N), for any k from 0 to N - 1. */
        static float cos(int k) {
            return k < N / 2 ? COS[k] : -COS[k - N / 2];
        }

        /** The forward transform's sine, -sin(2 pi k / N), for any k from 0 to N - 1. */
        static float sin(int k) {
            return k < N / 2 ? SIN[k] : -SIN[k - N / 2];
        }

        static void forward(float[] re, float[] im) {
            run(re, im, false);
        }

        /** Without the division by N, which the strengths cancel. */
        static void inverse(float[] re, float[] im) {
            run(re, im, true);
        }

        private static void run(float[] re, float[] im, boolean inverse) {
            for (int i = 0; i < N; i++) {
                int j = REVERSED[i];
                if (j > i) {
                    float t = re[i];
                    re[i] = re[j];
                    re[j] = t;
                    t = im[i];
                    im[i] = im[j];
                    im[j] = t;
                }
            }
            for (int size = 2; size <= N; size <<= 1) {
                int half = size >> 1, step = N / size;
                for (int start = 0; start < N; start += size) {
                    for (int k = 0; k < half; k++) {
                        float wr = COS[k * step], wi = inverse ? -SIN[k * step] : SIN[k * step];
                        int a = start + k, b = a + half;
                        float tr = re[b] * wr - im[b] * wi;
                        float ti = re[b] * wi + im[b] * wr;
                        re[b] = re[a] - tr;
                        im[b] = im[a] - ti;
                        re[a] += tr;
                        im[a] += ti;
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Score maps

    static final class Planes {
        final float[][] planes;
        final int h, w;

        Planes(float[][] planes, int h, int w) {
            this.planes = planes;
            this.h = h;
            this.w = w;
        }
    }

    private static final int STRIP = 256;

    static int[] reducedSize(int h, int w) {
        double f = Math.sqrt((double) MAX_PIXELS / ((double) h * w));
        return f >= 1 ? new int[]{h, w}
                : new int[]{(int) Math.floor(h * f + 0.5), (int) Math.floor(w * f + 0.5)};
    }

    private static final class Shrink {
        final int[] first;
        final double[][] weights;

        Shrink(int size, int out) {
            double scale = (double) out / size, reach = 1 / scale;
            first = new int[out];
            weights = new double[out][];
            for (int i = 0; i < out; i++) {
                double centre = (i + 0.5) / scale - 0.5;
                int from = Math.max(0, (int) Math.floor(centre - reach) + 1);
                int to = Math.min(size - 1, (int) Math.ceil(centre + reach) - 1);
                double[] w = new double[Math.max(0, to - from + 1)];
                double sum = 0;
                for (int j = from; j <= to; j++) {
                    w[j - from] = Math.max(0, 1 - Math.abs(j - centre) / reach);
                    sum += w[j - from];
                }
                for (int j = 0; j < w.length; j++) w[j] /= sum;
                first[i] = from;
                weights[i] = w;
            }
        }
    }

    /** Luma and chroma at the reduced size; transparency counts as white. */
    static Planes readPlanes(Rows rows, int height, int width, Stop stop)
            throws IOException {
        int[] size = reducedSize(height, width);
        int hh = size[0], ww = size[1];
        boolean same = hh == height && ww == width;
        Shrink down = same ? null : new Shrink(height, hh);
        Shrink across = same ? null : new Shrink(width, ww);
        float[][] planes = {new float[hh * ww], new float[hh * ww], new float[hh * ww]};
        double[] line = new double[ww * 3];
        int[] strip = new int[Math.min(STRIP, height) * width];
        int firstTarget = 0;
        for (int from = 0; from < height; from += STRIP) {
            int to = Math.min(height, from + STRIP);
            unless(stop);
            rows.read(from, to, strip);
            for (int y = from; y < to; y++) {
                reduceLine(strip, (y - from) * width, across, ww, line);
                if (same) {
                    addLine(planes, y * ww, line, ww, 1);
                    continue;
                }
                while (firstTarget < hh && down.first[firstTarget]
                        + down.weights[firstTarget].length - 1 < y) {
                    firstTarget++;
                }
                for (int t = firstTarget; t < hh && down.first[t] <= y; t++) {
                    int k = y - down.first[t];
                    if (k < down.weights[t].length) {
                        addLine(planes, t * ww, line, ww, down.weights[t][k]);
                    }
                }
            }
        }
        return new Planes(planes, hh, ww);
    }

    private static void reduceLine(int[] argb, int at, Shrink across, int ww, double[] line) {
        for (int x = 0; x < ww; x++) {
            double r = 0, g = 0, b = 0;
            if (across != null) {
                double[] w = across.weights[x];
                for (int k = 0, p = at + across.first[x]; k < w.length; k++, p++) {
                    int v = argb[p];
                    r += w[k] * red(v);
                    g += w[k] * green(v);
                    b += w[k] * blue(v);
                }
            } else {
                int v = argb[at + x];
                r = red(v);
                g = green(v);
                b = blue(v);
            }
            line[x * 3] = 0.299 * r + 0.587 * g + 0.114 * b;
            line[x * 3 + 1] = -0.168736 * r - 0.331264 * g + 0.5 * b;
            line[x * 3 + 2] = 0.5 * r - 0.418688 * g - 0.081312 * b;
        }
    }

    /** A channel laid over white by its alpha, rounded as a canvas does. */
    private static int over(int value, int alpha) {
        return alpha == 255 ? value : (value * alpha + 255 * (255 - alpha) + 127) / 255;
    }

    private static int red(int v) {
        return over((v >> 16) & 0xFF, v >>> 24);
    }

    private static int green(int v) {
        return over((v >> 8) & 0xFF, v >>> 24);
    }

    private static int blue(int v) {
        return over(v & 0xFF, v >>> 24);
    }

    private static void addLine(float[][] planes, int at, double[] line, int ww, double weight) {
        for (int x = 0; x < ww; x++) {
            planes[0][at + x] += (float) (weight * line[x * 3]);
            planes[1][at + x] += (float) (weight * line[x * 3 + 1]);
            planes[2][at + x] += (float) (weight * line[x * 3 + 2]);
        }
    }

    /** Luma, then the two chroma maps at half size; dimensions are multiples of 16. */
    float[][] scoreMaps(Planes p) throws IOException {
        int h = p.h / 16 * 16, w = p.w / 16 * 16;
        float[] luma = new float[h * w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) luma[y * w + x] = p.planes[0][y * p.w + x] - 128;
        }
        float[][] out = new float[3][];
        out[0] = scorePlane(luma, h, w, 1);
        for (int c = 1; c < 3; c++) {
            float[] half = new float[h * w / 4];
            float[] src = p.planes[c];
            for (int y = 0; y < h / 2; y++) {
                for (int x = 0; x < w / 2; x++) {
                    int i = 2 * y * p.w + 2 * x;
                    half[y * (w / 2) + x] = (src[i] + src[i + 1] + src[i + p.w]
                            + src[i + p.w + 1]) / 4;
                }
            }
            out[c] = scorePlane(half, h / 2, w / 2, 2);
        }
        return out;
    }

    private float[] scorePlane(float[] plane, int h, int w, int step) throws IOException {
        float[] total = new float[plane.length];
        float[] work = new float[plane.length];
        for (int[] shift : BLOCK_SHIFTS) {
            int dy = shift[0] / step, dx = shift[1] / step;
            for (int y = 0; y < h; y++) {
                int from = Math.floorMod(y + dy, h) * w;
                for (int x = 0; x < w; x++) {
                    work[y * w + x] = plane[from + Math.floorMod(x + dx, w)];
                }
            }
            scoreGrid(work, h, w);
            for (int y = 0; y < h; y++) {
                int to = Math.floorMod(y + dy, h) * w;
                for (int x = 0; x < w; x++) {
                    total[to + Math.floorMod(x + dx, w)] += work[y * w + x] / 4;
                }
            }
        }
        return total;
    }

    /** cos((2n + 1) u pi / 16) scaled for an orthonormal transform, as [u][n]. */
    private static final double[][] C = new double[8][8];

    static {
        for (int u = 0; u < 8; u++) {
            for (int n = 0; n < 8; n++) C[u][n] = DCT[u * 8 + n];
        }
    }

    /**
     * The 8 x 8 DCT of a block in place, rows then columns, or its inverse. Each line is split
     * into its sums and differences first, which needs a third of the multiplications of the
     * matrix form and gives the same numbers.
     */
    private static void transformBlock(float[] a, int at, int stride, boolean inverse,
                                       double[] tmp, double[] line, double[] out) {
        for (int y = 0; y < 8; y++) {
            int p = at + y * stride;
            for (int k = 0; k < 8; k++) line[k] = a[p + k];
            if (inverse) idct8(line, out); else dct8(line, out);
            for (int k = 0; k < 8; k++) tmp[y * 8 + k] = out[k];
        }
        for (int x = 0; x < 8; x++) {
            for (int k = 0; k < 8; k++) line[k] = tmp[k * 8 + x];
            if (inverse) idct8(line, out); else dct8(line, out);
            for (int k = 0; k < 8; k++) a[at + k * stride + x] = (float) out[k];
        }
    }

    private static void dct8(double[] x, double[] out) {
        double s0 = x[0] + x[7], s1 = x[1] + x[6], s2 = x[2] + x[5], s3 = x[3] + x[4];
        double d0 = x[0] - x[7], d1 = x[1] - x[6], d2 = x[2] - x[5], d3 = x[3] - x[4];
        double e0 = s0 + s3, e1 = s1 + s2, f0 = s0 - s3, f1 = s1 - s2;
        out[0] = C[0][0] * (e0 + e1);
        out[4] = C[4][0] * e0 + C[4][1] * e1;
        out[2] = C[2][0] * f0 + C[2][1] * f1;
        out[6] = C[6][0] * f0 + C[6][1] * f1;
        for (int u = 1; u < 8; u += 2) {
            out[u] = C[u][0] * d0 + C[u][1] * d1 + C[u][2] * d2 + C[u][3] * d3;
        }
    }

    private static void idct8(double[] X, double[] out) {
        double e0 = C[0][0] * X[0] + C[4][0] * X[4], e1 = C[0][1] * X[0] + C[4][1] * X[4];
        double f0 = C[2][0] * X[2] + C[6][0] * X[6], f1 = C[2][1] * X[2] + C[6][1] * X[6];
        double s0 = e0 + f0, s3 = e0 - f0, s1 = e1 + f1, s2 = e1 - f1;
        for (int n = 0; n < 4; n++) {
            double d = C[1][n] * X[1] + C[3][n] * X[3] + C[5][n] * X[5] + C[7][n] * X[7];
            double s = n == 0 ? s0 : n == 1 ? s1 : n == 2 ? s2 : s3;
            out[n] = s + d;
            out[7 - n] = s - d;
        }
    }

    /** How many rows of blocks one part of a pass takes. */
    private static final int BAND = 16;

    /** Scores one plane on one block grid, in place, a band of blocks per thread. */
    private void scoreGrid(float[] plane, int h, int w) throws IOException {
        int rows = h / 8, cols = w / 8, blocks = rows * cols;
        int bands = (rows + BAND - 1) / BAND;
        double[][] sums = new double[bands][64];
        parallel(bands, band -> {
            double[] tmp = new double[64], line = new double[8], out = new double[8];
            double[] sum = sums[band];
            for (int by = band * BAND; by < Math.min(rows, (band + 1) * BAND); by++) {
                for (int bx = 0; bx < cols; bx++) {
                    int at = by * 8 * w + bx * 8;
                    transformBlock(plane, at, w, false, tmp, line, out);
                    for (int i = 0; i < 64; i++) sum[i] += Math.abs(plane[at + (i >> 3) * w + (i & 7)]);
                }
            }
        });
        double[] typical = new double[64];
        for (double[] sum : sums) for (int i = 0; i < 64; i++) typical[i] += sum[i];
        for (int i = 0; i < 64; i++) typical[i] = typical[i] / blocks + SCALE_MIN;

        double[] relative = new double[blocks];
        for (int k = 0; k < blocks; k++) {
            int at = (k / cols) * 8 * w + (k % cols) * 8;
            double sum = 0;
            for (int i = 1; i < 64; i++) sum += Math.abs(plane[at + (i >> 3) * w + (i & 7)]) / typical[i];
            relative[k] = sum / 64;
        }
        double[] activity = smooth3(relative, rows, cols);

        double[] energy = new double[blocks];
        double total = 0;
        for (int k = 0; k < blocks; k++) {
            int at = (k / cols) * 8 * w + (k % cols) * 8;
            double sum = 0;
            plane[at] = 0;
            for (int i = 1; i < 64; i++) {
                int p = at + (i >> 3) * w + (i & 7);
                double c = plane[p], size = Math.abs(c);
                double s = size > DEAD_ZONE
                        ? Math.signum(c) / (typical[i] * activity[k] + SCALE_FLOOR + SCALE_SELF * size)
                        : 0;
                plane[p] = (float) s;
                sum += s * s;
            }
            energy[k] = Math.sqrt(sum);
            total += energy[k];
        }
        double limit = total / blocks * ENERGY_CAP;
        parallel(bands, band -> {
            double[] tmp = new double[64], line = new double[8], out = new double[8];
            for (int by = band * BAND; by < Math.min(rows, (band + 1) * BAND); by++) {
                for (int bx = 0; bx < cols; bx++) {
                    int k = by * cols + bx, at = by * 8 * w + bx * 8;
                    double gain = Math.min(1, limit / (energy[k] + 1e-6));
                    if (gain < 1) {
                        for (int i = 0; i < 64; i++) {
                            plane[at + (i >> 3) * w + (i & 7)] *= (float) gain;
                        }
                    }
                    transformBlock(plane, at, w, true, tmp, line, out);
                }
            }
        });
    }

    private static double[] smooth3(double[] a, int rows, int cols) {
        double[] out = new double[a.length];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                double sum = 0;
                int count = 0;
                for (int j = Math.max(0, y - 1); j <= Math.min(rows - 1, y + 1); j++) {
                    for (int i = Math.max(0, x - 1); i <= Math.min(cols - 1, x + 1); i++) {
                        sum += a[j * cols + i];
                        count++;
                    }
                }
                out[y * cols + x] = sum / count;
            }
        }
        return out;
    }

    /** [top, bottom, left, right] inside plain borders, or null where there are none. */
    static int[] contentBox(Planes p) {
        int h = p.h, w = p.w;
        int fullH = h / 16 * 16, fullW = w / 16 * 16;
        int[] rowsEnds = ends(h, y -> busy(p, y * w, 1, w));
        int[] colsEnds = ends(w, x -> busy(p, x, w, h));
        int top = rowsEnds[0], bottom = Math.min(rowsEnds[1], fullH);
        int left = colsEnds[0], right = Math.min(colsEnds[1], fullW);
        int height = bottom - top, width = right - left;
        if (Math.min(height, width) < MIN_SIDE
                || (double) height * width < MIN_CONTENT * fullH * fullW) {
            return null;
        }
        if (fullH - height < EDGE_MIN && fullW - width < EDGE_MIN) return null;
        return new int[]{top, bottom, left, right};
    }

    private interface Busy {
        boolean at(int i);
    }

    private static int[] ends(int count, Busy busy) {
        int from = 0, to = count - 1;
        while (from < count && !busy.at(from)) from++;
        if (from == count) return new int[]{0, 0};
        while (!busy.at(to)) to--;
        return new int[]{from / 2 * 2, (to + 2) / 2 * 2};
    }

    private static boolean busy(Planes p, int start, int step, int count) {
        for (float[] plane : p.planes) {
            float low = Float.POSITIVE_INFINITY, high = Float.NEGATIVE_INFINITY;
            for (int i = 0, at = start; i < count; i++, at += step) {
                if (plane[at] < low) low = plane[at];
                if (plane[at] > high) high = plane[at];
            }
            if (high - low > EDGE_SPREAD) return true;
        }
        return false;
    }
}
