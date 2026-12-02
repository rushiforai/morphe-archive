package app.ayham.extension.music.automix;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Best Mix (spec/automix/best-mix.md): the queue order for the best transitions. Each song's head
 * and tail summaries (rule 3), a predicted cost for every pair (rule 4), a path through them by
 * nearest neighbour and Or-opt moves (rule 5), and the path's neighbours checked by our own planner
 * (rule 6). The PC's src/automix/best-mix.js, the same rules. Pure Java: the queue read and rewrite
 * are QueueOrder's.
 */
public final class BestMix {
    private BestMix() {
    }

    /** Rule 3: a head is the first 30 s, a tail the last 30 s. */
    static final double EDGE_SEC = 30;
    /** Rule 2: the songs after the playing one that are sorted. */
    public static final int MAX_SONGS = 50;
    static final double STYLE_CLASH = 0.9;
    static final double MAX_TEMPO_GAP = 0.12;   // the planner's beat-match limit (Planner.V2_MAX_STRETCH; 8% until 2026-12-01)
    static final double PLAY_OUT = 20, BEAT_MATCH = 9;
    static final int PLANS_PER_SONG = 3;
    static final int MAX_MOVE = 3;
    /** Rule 4: a song after another copy of itself (the same video twice, or the playing song again). */
    static final double SAME_SONG = 1000;
    /** Rule 6: the planner's answers as costs. */
    static final double CLEAN = 0, WARNED = 4, BRIDGE = 8, FADE = 12, HANDOFF = 20, FAILED = 40;
    static final double VOCAL_SUNG = 0.25, MIN_VOCAL_COVER_SEC = 10;
    /** Rule 6: the Spotify bench's playhead and earliest (spotify-benchmark.md rule 5). */
    static final double PLAN_POS = 30, PLAN_EARLIEST = 34.5;
    public static final String TOO_FEW = "not enough songs with an analysis";
    /** Camelot number of each tonic pitch class (C = 0), minor and major. */
    static final int[] CAMELOT_MINOR = {5, 12, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10};
    static final int[] CAMELOT_MAJOR = {8, 3, 10, 5, 12, 7, 2, 9, 4, 11, 6, 1};

    /** A Camelot key: 1-12, 'A' minor or 'B' major. */
    public static final class Key {
        public final int num;
        public final char letter;

        public Key(int num, char letter) {
            this.num = num;
            this.letter = letter;
        }
    }

    /** One edge of a song (rule 3); NaN or null: none. */
    public static final class Edge {
        public double bpm = Double.NaN, subBass = Double.NaN, loudness = Double.NaN, energy = Double.NaN, vocal = Double.NaN;
        public Key key;
    }

    /** A song's two summaries, and where they came from ("ours" or "apple"). */
    public static final class Summary {
        public final String source;
        public final Edge head, tail;

        public Summary(String source, Edge head, Edge tail) {
            this.source = source;
            this.head = head;
            this.tail = tail;
        }
    }

    /** A queue song: its key (the video id), its summary (null: none), and whether the planner can plan it (a saved analysis). */
    public static final class Song {
        public final String key;
        public final Summary summary;
        public final boolean plannable;

        public Song(String key, Summary summary, boolean plannable) {
            this.key = key;
            this.summary = summary;
            this.plannable = plannable;
        }
    }

    /** Rule 6: the planner's cost of one pair (only asked for pairs of plannable songs). */
    public interface PlanPair {
        double cost(String fromKey, String toKey) throws Exception;
    }

    /** Apple's analysis of a song: its audio-analysis attributes (apple-analysis.md rule 2) and Apple's length. */
    public static final class Apple {
        public final Map<String, Object> attributes;
        public final double durationSec;

        public Apple(Map<String, Object> attributes, double durationSec) {
            this.attributes = attributes;
            this.durationSec = durationSec;
        }
    }

    /**
     * Rule 3's second source: Apple's analysis of a song with no saved one, or null (not found, or
     * the setting "Use Apple Music's analysis" off). Called off the main thread, a few at a time; it
     * may go to the network. No audio and no offset check: a summary needs no beat times. [title] and
     * [artist]: the queue's, to search Apple with (null when the queue gives none).
     */
    public interface AppleSource {
        Apple find(String videoId, String title, String artist) throws Exception;
    }

    /** The hook for Apple's analysis (set by AppleAnalysis); null: songs with no saved analysis get no summary. */
    public static volatile AppleSource apple;

    /** The new order (indices into the songs given), or why not. */
    public static final class Result {
        public String refused;
        public int[] order;
        public int sorted, planned, beatMatched;
    }

    // ---- rule 3: summaries ----

    static double[] edgeSpan(double durationSec, boolean tail) {
        return tail ? new double[]{Math.max(0, durationSec - EDGE_SEC), durationSec} : new double[]{0, Math.min(durationSec, EDGE_SEC)};
    }

    /** LUFS-like (ungated): 10 log10 of the mean power of the values in the span, less 0.691. */
    static double loudnessOver(Analysis.Curve c, double[] span) {
        if (c == null || c.values == null || c.values.length == 0 || !(c.step > 0)) return Double.NaN;
        double s = 0;
        int n = 0;
        for (int i = 0; i < c.values.length; i++) {
            double t = c.start + i * c.step;
            if (t < span[0] || t >= span[1]) continue;
            s += Math.pow(10, c.values[i] / 10);
            n++;
        }
        return n > 0 && s > 0 ? 10 * Math.log10(s / n) - 0.691 : Double.NaN;
    }

    /** The share of the span sung (vocals 0.25 or more), of the part the windows cover; NaN under 10 s covered. */
    static double vocalOver(List<Analysis.VocalWindow> vocals, double[] span) {
        if (vocals == null || vocals.isEmpty()) return Double.NaN;
        double covered = 0, sung = 0, step = 0.1;
        for (double t = span[0]; t < span[1]; t += step) {
            double v = Double.NaN;
            for (Analysis.VocalWindow w : vocals) {
                if (w.curve == null) continue;
                long i = Math.round((t - w.startSec) * w.fps);
                if (i >= 0 && i < w.curve.length && Float.isFinite(w.curve[(int) i])) {
                    v = w.curve[(int) i];
                    break;
                }
            }
            if (Double.isNaN(v)) continue;
            covered += step;
            if (v >= VOCAL_SUNG) sung += step;
        }
        return covered >= MIN_VOCAL_COVER_SEC ? sung / covered : Double.NaN;
    }

    private static double first(double... xs) {
        for (double x : xs) if (!Double.isNaN(x)) return x;
        return Double.NaN;
    }

    private static double finite(double x) {
        return Double.isInfinite(x) ? Double.NaN : x;
    }

    /** Rule 3: from our saved analysis (its length must be known). */
    public static Summary fromOurs(Analysis a) {
        Key key = a.camelotNum > 0 && a.keyConfidence >= 0.5 ? new Key(a.camelotNum, a.camelotLetter) : null;
        Edge[] e = new Edge[2];
        for (int k = 0; k < 2; k++) {
            boolean tail = k == 1;
            double[] span = edgeSpan(a.durationSec, tail);
            Edge x = new Edge();
            x.bpm = finite(tail
                    ? first(a.tailGrid == null ? Double.NaN : a.tailGrid.bpm, a.tailBeats == null ? Double.NaN : a.tailBeats.bpm, a.bpm)
                    : first(a.headBeats == null ? Double.NaN : a.headBeats.bpm, a.bpm));
            x.key = key;
            x.subBass = finite(a.subBassRatio);
            x.loudness = loudnessOver(a.loudnessCurve, span);
            x.energy = Planner.energyShare(a, span[0], span[1]);
            x.vocal = vocalOver(a.vocals, span);
            e[k] = x;
        }
        return new Summary("ours", e[0], e[1]);
    }

    private static final Pattern TONIC = Pattern.compile("^([A-Ga-g])([#♯b♭]*)$");
    private static final List<String> APPLE_SUNG = Arrays.asList("low", "medium", "high", "very-high");

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : null;
    }

    private static double num(Map<String, Object> m, String k) {
        return m == null ? Double.NaN : finite(Json.num(m, k));
    }

    private static double median(List<Double> xs) {
        if (xs.isEmpty()) return Double.NaN;
        List<Double> s = new ArrayList<>(xs);
        s.sort(null);
        int n = s.size();
        return n % 2 == 1 ? s.get((n - 1) / 2) : (s.get(n / 2 - 1) + s.get(n / 2)) / 2;
    }

    /** Rule 3: from Apple's audio-analysis attributes (apple-analysis.md rule 2); durationSec: Apple's length. */
    public static Summary fromApple(Map<String, Object> attrs, double durationSec) {
        List<Double> beats = new ArrayList<>();
        Map<String, Object> beatMap = map(attrs.get("beats"));
        if (beatMap != null && beatMap.get("beatsInMilliseconds") instanceof List)
            for (Object o : (List<Object>) beatMap.get("beatsInMilliseconds"))
                if (o instanceof Number && Double.isFinite(((Number) o).doubleValue())) beats.add(((Number) o).doubleValue() / 1000);
        beats.sort(null);
        Key key = null;
        Map<String, Object> main = map(map(attrs.get("key")) == null ? null : map(attrs.get("key")).get("main"));
        if (main != null) {
            Object tonic = main.get("tonic"), mode = main.get("mode");
            Matcher m = TONIC.matcher(tonic == null ? "" : String.valueOf(tonic).trim());
            if (m.matches() && ("major".equals(mode) || "minor".equals(mode))) {
                int pc = new int[]{9, 11, 0, 2, 4, 5, 7}[Character.toUpperCase(m.group(1).charAt(0)) - 'A'];
                for (char c : m.group(2).toCharArray()) pc += c == '#' || c == '♯' ? 1 : -1;
                pc = ((pc % 12) + 12) % 12;
                key = "minor".equals(mode) ? new Key(CAMELOT_MINOR[pc], 'A') : new Key(CAMELOT_MAJOR[pc], 'B');
            }
        }
        List<double[]> spans = new ArrayList<>();
        boolean hasVocals = attrs.get("vocalActivity") instanceof List;
        if (hasVocals)
            for (Object o : (List<Object>) attrs.get("vocalActivity")) {
                Map<String, Object> s = map(o);
                if (s == null) continue;
                double x = num(s, "startInMilliseconds") / 1000, y = num(s, "endInMilliseconds") / 1000;
                if (Double.isNaN(x) || Double.isNaN(y)) continue;
                spans.add(new double[]{x, y, APPLE_SUNG.contains(s.get("strength")) ? 1 : 0});
            }
        Map<String, Object> energy = map(attrs.get("energy")), bpms = map(attrs.get("bpm")), loud = map(attrs.get("loudness"));
        double mainEnergy = num(energy, "main");
        Edge[] e = new Edge[2];
        for (int k = 0; k < 2; k++) {
            boolean tail = k == 1;
            double[] span = edgeSpan(durationSec, tail);
            String section = tail ? "ending" : "beginning";
            List<Double> gaps = new ArrayList<>();
            int inEdge = 0;
            double prev = Double.NaN;
            for (double t : beats) {
                if (t < span[0] || t > span[1]) continue;
                if (inEdge++ > 0) gaps.add(t - prev);
                prev = t;
            }
            double g = median(gaps);
            double bpm = inEdge >= 8 && g > 0 ? 60 / g : num(bpms, section);
            double sung = 0;
            for (double[] s : spans) if (s[2] > 0) sung += Math.max(0, Math.min(s[1], span[1]) - Math.max(s[0], span[0]));
            double en = num(energy, section);
            Edge x = new Edge();
            x.bpm = bpm > 0 ? bpm : Double.NaN;
            x.key = key;
            x.loudness = num(map(loud == null ? null : loud.get(section)), "value");
            x.energy = !Double.isNaN(en) && mainEnergy > 0 ? en / mainEnergy : Double.NaN;
            x.vocal = hasVocals && span[1] > span[0] ? sung / (span[1] - span[0]) : Double.NaN;
            e[k] = x;
        }
        return new Summary("apple", e[0], e[1]);
    }

    // ---- rule 4: the predicted cost ----

    /** The tempo gap, folded to half or double time; NaN without both tempos. */
    static double tempoGap(double a, double b) {
        if (!(a > 0) || !(b > 0)) return Double.NaN;
        double r = b / a;
        while (r > 1.5) r /= 2;
        while (r < 0.67) r *= 2;
        return Math.max(Math.abs(r - 1), Math.abs(1 / r - 1));
    }

    private static int pitchClass(Key k) {
        int[] t = k.letter == 'A' ? CAMELOT_MINOR : CAMELOT_MAJOR;
        for (int i = 0; i < 12; i++) if (t[i] == k.num) return i;
        return -1;
    }

    /** Rule 4's harmony table: two Camelot keys to h; NaN for a key that isn't one. */
    static double harmony(Key x, Key y) {
        int px = pitchClass(x), py = pitchClass(y);
        if (px < 0 || py < 0) return Double.NaN;
        int d = Math.abs(px - py) % 12;
        d = Math.min(d, 12 - d);
        if (x.letter == y.letter) return new double[]{1, 0.3, 0.65, 0.4, 0.4, 0.85, 0}[d];
        if (x.num == y.num) return 0.95;     // relative
        if (px == py) return 0.7;            // parallel
        int n = Math.abs(x.num - y.num) % 12;
        if (n == 1 || n == 11) return 0.6;   // the relative's fifth
        return 0.3;
    }

    /** Rule 4: the predicted cost of a tail into a head. */
    static double predict(Edge tail, Edge head) {
        return parts(tail, head)[0];
    }

    /** Rule 4 and 6: {the cost, its part on top of its kind (the tempo gap's share and the soft terms)}. */
    static double[] parts(Edge tail, Edge head) {
        if (tail == null || head == null) return new double[]{0, 0};
        double contrast = !Double.isNaN(tail.subBass) && !Double.isNaN(head.subBass) ? Math.abs(tail.subBass - head.subBass) : Double.NaN;
        double gap = tempoGap(tail.bpm, head.bpm);
        double cost, base;
        if (!Double.isNaN(contrast) && contrast >= STYLE_CLASH) cost = base = PLAY_OUT;
        else if (!Double.isNaN(gap) && gap <= MAX_TEMPO_GAP) {
            base = BEAT_MATCH;
            cost = BEAT_MATCH + (0.5 * gap) / MAX_TEMPO_GAP;
        } else cost = base = PLAY_OUT;
        if (tail.key != null && head.key != null) {
            double h = harmony(tail.key, head.key);
            if (!Double.isNaN(h)) cost += 0.5 * (1 - h);
        }
        if (!Double.isNaN(contrast)) cost += 0.4 * Math.min(1, contrast / STYLE_CLASH);
        if (!Double.isNaN(tail.energy) && !Double.isNaN(head.energy)) cost += 0.3 * Math.min(1, Math.abs(tail.energy - head.energy) / 1.5);
        if (!Double.isNaN(tail.loudness) && !Double.isNaN(head.loudness)) cost += 0.3 * Math.min(1, Math.abs(tail.loudness - head.loudness) / 12);
        if (!Double.isNaN(tail.vocal) && !Double.isNaN(head.vocal))
            cost += 0.35 * clamp01(2 * (tail.vocal - 0.5)) * clamp01(2 * (head.vocal - 0.5));
        return new double[]{cost, cost - base};
    }

    private static double clamp01(double x) {
        return Math.max(0, Math.min(1, x));
    }

    // ---- rule 6: the planner's answer ----

    /** Rule 6: a plan as a cost (null: the planner failed). */
    static double planned(Planner.Plan p) {
        if (p == null) return FAILED;
        if (p.fallback || p.handoff) return HANDOFF;
        if (p.bridge) return BRIDGE;
        if ("crossfade".equals(p.style)) return FADE;
        if ("blend".equals(p.style) || "filter".equals(p.style)) return p.warnings != null && !p.warnings.isEmpty() ? WARNED : CLEAN;
        return HANDOFF;
    }

    /**
     * Rule 6's settings, the bench's (spotify-benchmark.md rule 5): Auto and the app's defaults
     * (Classic, not key-aware, as Automix.settings reads with nothing set), not the user's, and
     * without the mixes heard lately, so a queue scores the same on every press.
     */
    static Planner.Settings planSettings() {
        Planner.Settings s = new Planner.Settings();
        s.version = 2;
        s.noHistory = true;
        return s;
    }

    /** Rule 6: the pair planned as the Spotify bench plans it (Auto, no override, playhead 30 s, earliest 34.5 s). */
    static double planCost(Planner.Settings s, String fromId, String toId, Analysis from, Analysis to) {
        return planned(Planner.plan(s, fromId, toId, from, to, from.durationSec, PLAN_POS, PLAN_EARLIEST, new Planner.Sung()));
    }

    // ---- rule 5: the search ----

    static double pathCost(int[] order, double[] start, double[][] pair) {
        if (order.length == 0) return 0;
        double s = start[order[0]];
        for (int k = 1; k < order.length; k++) s += pair[order[k - 1]][order[k]];
        return s;
    }

    static int[] nearest(double[] start, double[][] pair) {
        List<Integer> left = new ArrayList<>();
        for (int i = 0; i < start.length; i++) left.add(i);
        int[] order = new int[start.length];
        int prev = -1;
        for (int n = 0; !left.isEmpty(); n++) {
            int bi = 0;
            for (int k = 1; k < left.size(); k++) {
                double c = prev < 0 ? start[left.get(k)] : pair[prev][left.get(k)];
                double cb = prev < 0 ? start[left.get(bi)] : pair[prev][left.get(bi)];
                if (c < cb) bi = k;   // a tie: the one earlier in the queue
            }
            prev = left.remove(bi);
            order[n] = prev;
        }
        return order;
    }

    /** Rule 5: nearest neighbour (unless seeded), then Or-opt moves of 1-3 songs until none helps. */
    static int[] optimize(double[] start, double[][] pair, int[] seed) {
        int[] order = seed != null ? seed.clone() : nearest(start, pair);
        double best = pathCost(order, start, pair);
        int n = order.length;
        for (boolean improved = true; improved; ) {
            improved = false;
            search:
            for (int len = 1; len <= Math.min(MAX_MOVE, n - 1); len++) {
                for (int from = 0; from + len <= n; from++) {
                    for (int to = 0; to + len <= n; to++) {
                        if (to == from) continue;
                        int[] c = move(order, from, len, to);
                        double cost = pathCost(c, start, pair);
                        if (cost + 1e-9 < best) {
                            order = c;
                            best = cost;
                            improved = true;
                            break search;
                        }
                    }
                }
            }
        }
        return order;
    }

    /** The block of [len] at [from] taken out and put back at [to] (an index in what is left). */
    private static int[] move(int[] order, int from, int len, int to) {
        List<Integer> c = new ArrayList<>();
        for (int v : order) c.add(v);
        List<Integer> block = new ArrayList<>(c.subList(from, from + len));
        c.subList(from, from + len).clear();
        c.addAll(to, block);
        int[] out = new int[c.size()];
        for (int i = 0; i < out.length; i++) out[i] = c.get(i);
        return out;
    }

    // ---- rules 2, 5, 6: the sort ----

    /**
     * The new order of the upcoming songs (queue order, the first 50 used; any further ones stay
     * after them). before: the playing song (null: none). planPair: null to keep the prediction.
     */
    public static Result sortQueue(List<Song> songs, Song before, PlanPair planPair) {
        List<Song> list = songs.subList(0, Math.min(MAX_SONGS, songs.size()));
        Result r = new Result();
        int withSummary = 0;
        for (Song s : list) if (s.summary != null) withSummary++;
        if (withSummary < 3) {
            r.refused = TOO_FEW;
            return r;
        }
        List<Integer> order = new ArrayList<>(), run = new ArrayList<>();
        Song prev = before;
        for (int i = 0; i <= list.size(); i++) {
            Song s = i < list.size() ? list.get(i) : null;
            if (s != null && s.summary != null) {
                run.add(i);
                continue;
            }
            // a song with no summary keeps its place and splits the runs
            if (!run.isEmpty()) for (int k : sortRun(run, prev, list, planPair, r)) order.add(k);
            run.clear();
            if (s != null) {
                order.add(i);
                prev = s;
            }
        }
        for (int i = MAX_SONGS; i < songs.size(); i++) order.add(i);
        r.order = new int[order.size()];
        for (int i = 0; i < r.order.length; i++) r.order[i] = order.get(i);
        // rule 8: N is the songs with a summary (the ones the sort could place), not every song looked at
        r.sorted = withSummary;
        return r;
    }

    /** Rule 4: two copies of one song (the same video id); a song never follows another copy of itself. */
    private static boolean same(Song a, Song b) {
        return a != null && b != null && a.key != null && a.key.equals(b.key);
    }

    private static int[] sortRun(List<Integer> run, Song prev, List<Song> list, PlanPair planPair, Result stats) {
        int n = run.size();
        double[] start = new double[n];
        double[][] pair = new double[n][n];
        for (int i = 0; i < n; i++) {
            Song a = list.get(run.get(i));
            Summary si = a.summary;
            start[i] = same(prev, a) ? SAME_SONG : prev != null && prev.summary != null ? predict(prev.summary.tail, si.head) : 0;
            for (int j = 0; j < n; j++) {
                Song b = list.get(run.get(j));
                pair[i][j] = i == j ? Double.POSITIVE_INFINITY : same(a, b) ? SAME_SONG : predict(si.tail, b.summary.head);
            }
        }
        int[] order = optimize(start, pair, null);
        if (planPair != null) {
            // "from>to" (indices into the run, -1: the song before) -> its planned cost
            Map<Long, Double> done = new HashMap<>();
            int budget = PLANS_PER_SONG * n;
            while (budget > 0) {
                List<int[]> pending = new ArrayList<>();
                for (int k = 0; k < n; k++) {
                    int from = k > 0 ? order[k - 1] : -1, to = order[k];
                    Song fromSong = from < 0 ? prev : list.get(run.get(from)), toSong = list.get(run.get(to));
                    // two copies of one song are never planned: the planner would mix a song into itself
                    if (done.containsKey(id(from, to)) || fromSong == null || !fromSong.plannable || !toSong.plannable || same(fromSong, toSong)) continue;
                    pending.add(new int[]{from, to});
                }
                if (pending.isEmpty()) break;
                for (int[] p : pending.subList(0, Math.min(budget, pending.size()))) {
                    int from = p[0], to = p[1];
                    Song fromSong = from < 0 ? prev : list.get(run.get(from));
                    Song toSong = list.get(run.get(to));
                    double c;
                    try {
                        c = planPair.cost(fromSong.key, toSong.key);
                    } catch (Throwable t) {
                        c = FAILED;
                    }
                    if (!Double.isFinite(c)) c = FAILED;
                    done.put(id(from, to), c);
                    stats.planned++;
                    // the plan's cost plus the prediction's part on top of its kind, so pairs the planner mixes alike keep their order
                    double total = c + (fromSong.summary != null ? parts(fromSong.summary.tail, toSong.summary.head)[1] : 0);
                    if (from < 0) start[to] = total;
                    else pair[from][to] = total;
                }
                budget -= Math.min(budget, pending.size());
                order = optimize(start, pair, order);
            }
            // the path's pairs the planner mixes on the beat (rule 8)
            for (int k = 0; k < n; k++) {
                Double c = done.get(id(k > 0 ? order[k - 1] : -1, order[k]));
                if (c != null && c <= WARNED) stats.beatMatched++;
            }
        }
        int[] out = new int[n];
        for (int k = 0; k < n; k++) out[k] = run.get(order[k]);
        return out;
    }

    private static long id(int from, int to) {
        return ((long) (from + 1) << 32) | (to & 0xffffffffL);
    }

    // ---- rule 8 ----

    /** Rule 8's line for a sort that moved songs. */
    public static String said(Result r) {
        return "Best Mix: " + r.sorted + " songs sorted, " + r.planned + " pairs checked by the planner (" + r.beatMatched + " mix on the beat)";
    }

    public static final String ALREADY = "Best Mix: the queue is already in its best order";

    // ---- rule 7: the rewrite, as moves ----

    /**
     * Rule 7: the upcoming entries in the order of [ids] (the first entry of each id, taken in turn),
     * the rest after them as they were. Entries are kept, only moved; an id not in the queue is left out.
     */
    public static <T> List<T> reordered(List<T> upcoming, List<String> ids, java.util.function.Function<T, String> idOf) {
        List<T> pool = new ArrayList<>(upcoming), moved = new ArrayList<>();
        for (String id : ids) {
            for (int k = 0; k < pool.size(); k++) {
                if (id.equals(idOf.apply(pool.get(k)))) {
                    moved.add(pool.remove(k));
                    break;
                }
            }
        }
        moved.addAll(pool);
        return moved;
    }

    /**
     * The single-entry moves {from, to} (list-move semantics: the entry ends at [to]) that turn [now]
     * into [want], the same entries by identity. Front to back, so each entry is moved at most once.
     */
    public static <T> List<int[]> moves(List<T> now, List<T> want) {
        List<T> cur = new ArrayList<>(now);
        List<int[]> out = new ArrayList<>();
        for (int k = 0; k < want.size() && k < cur.size(); k++) {
            if (cur.get(k) == want.get(k)) continue;
            int j = -1;
            for (int i = k + 1; i < cur.size(); i++) {
                if (cur.get(i) == want.get(k)) {
                    j = i;
                    break;
                }
            }
            if (j < 0) throw new IllegalArgumentException("not the same entries");
            cur.add(k, cur.remove(j));
            out.add(new int[]{j, k});
        }
        return out;
    }

    /** One queue move {from, to} as YT's queue makes it. */
    public interface Mover {
        void move(int from, int to) throws Exception;
    }

    /**
     * Rule 7: the moves made in turn, [before] run first: the undo is saved before the first move, so
     * a move failing partway leaves Restore to put back what had moved. Answers how many were made.
     */
    public static int play(List<int[]> moves, Runnable before, Mover mover) throws Exception {
        if (moves.isEmpty()) return 0;
        if (before != null) before.run();
        for (int[] m : moves) mover.move(m[0], m[1]);
        return moves.size();
    }

    // ---- rule 1: Restore ----

    /**
     * What Restore puts back: the playing song, and the upcoming songs and queue entries as they were
     * before Best Mix moved them. The entries are held weakly: YT drops them when the queue is replaced.
     */
    public static final class Undo {
        public final String current;
        public final List<String> ids;
        /** The ids of the queue's songs up to the playing one: going back a song still plays this queue. */
        public final java.util.Set<String> earlier = new java.util.HashSet<>();
        private final List<java.lang.ref.WeakReference<Object>> entries = new ArrayList<>();
        /** The playing song's entry: after going back a song it is upcoming, and leads the restored songs. */
        private final java.lang.ref.WeakReference<Object> currentEntry;

        public Undo(String current, List<String> ids, List<?> upcoming, Object currentEntry, java.util.Collection<String> earlier) {
            this.current = current;
            this.ids = new ArrayList<>(ids);
            for (Object o : upcoming) entries.add(new java.lang.ref.WeakReference<>(o));
            this.currentEntry = currentEntry == null ? null : new java.lang.ref.WeakReference<>(currentEntry);
            if (earlier != null) this.earlier.addAll(earlier);
        }

        /** [kept] with [moreIds]/[more] after its own entries (a new object: the old one may be read meanwhile). */
        private Undo(Undo kept, List<String> moreIds, List<?> more) {
            this.current = kept.current;
            this.ids = new ArrayList<>(kept.ids);
            this.ids.addAll(moreIds);
            this.entries.addAll(kept.entries);
            for (Object o : more) entries.add(new java.lang.ref.WeakReference<>(o));
            this.currentEntry = kept.currentEntry;
            this.earlier.addAll(kept.earlier);
        }

        /** Its entries YT still holds, in their old order. */
        public List<Object> alive() {
            List<Object> out = new ArrayList<>();
            for (java.lang.ref.WeakReference<Object> r : entries) {
                Object o = r.get();
                if (o != null) out.add(o);
            }
            return out;
        }

        /** How many entries it saved (the songs it would move back). */
        public int size() {
            return entries.size();
        }

        /** The playing song's entry then, null when not kept or YT dropped it. */
        public Object currentEntry() {
            return currentEntry == null ? null : currentEntry.get();
        }
    }

    /**
     * Rule 1: the queue was replaced (a new playlist, a radio) once fewer than half of the songs the
     * undo would move are still in it. A few left over (a song queued again by hand) don't keep it.
     */
    public static boolean replaced(Undo u, List<?> items) {
        return u == null || stillIn(items, u.alive()) * 2 < u.size();
    }

    /** How many of [saved] are in [items], the same entries (by identity). */
    public static int stillIn(List<?> items, List<?> saved) {
        java.util.Set<Object> in = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        in.addAll(items);
        int n = 0;
        for (Object o : saved) if (in.contains(o)) n++;
        return n;
    }

    /**
     * Rule 1: the undo for a sort about to move songs. A second sort keeps the first one's while its
     * queue has not been replaced: Restore goes back to the order before Best Mix, not to the order
     * the first sort made. It is kept only while one of its songs is still to come: once they have all
     * played it would restore nothing. The upcoming songs it doesn't know (added since) are added after
     * its own, in their order before this sort. A replaced queue starts a new one. [ids] are
     * [upcoming]'s ids (the order before this sort), [currentEntry] the playing song's entry and
     * [earlier] the ids of the songs up to it (see Undo).
     */
    public static Undo undoFor(Undo kept, List<?> items, String current, List<String> ids, List<?> upcoming,
                               Object currentEntry, java.util.Collection<String> earlier) {
        if (kept != null && kept.size() > 0 && !replaced(kept, items) && stillIn(upcoming, kept.alive()) > 0) {
            java.util.Set<Object> known = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            known.addAll(kept.alive());
            if (kept.currentEntry() != null) known.add(kept.currentEntry());
            List<String> moreIds = new ArrayList<>();
            List<Object> more = new ArrayList<>();
            for (int i = 0; i < upcoming.size(); i++) {
                Object o = upcoming.get(i);
                if (known.add(o)) {
                    more.add(o);
                    moreIds.add(ids.get(i));
                }
            }
            return more.isEmpty() ? kept : new Undo(kept, moreIds, more);
        }
        return new Undo(current, ids, upcoming, currentEntry, earlier);
    }

    /** Restore's answer: the new upcoming order, or why not and whether the undo is spent. */
    public static final class Restore {
        public List<Object> want;
        public String refused;
        public boolean spent;
    }

    /**
     * Rule 1: the undo's entries still coming up, back in their old order, the others (songs added
     * since) after them as they are. The song that played then leads them: after going back a song
     * it is upcoming again, and is not left at the end. The upcoming songs before the first of these
     * (going back two songs or more) stay at the front. Refused when fewer than half of its entries
     * are in the queue any more (it was replaced: a new playlist, a radio) or none is still to come
     * (they have played).
     */
    public static Restore restore(Undo u, List<?> items, List<?> upcoming) {
        Restore r = new Restore();
        List<Object> saved = u == null ? new ArrayList<>() : u.alive();
        if (u == null || replaced(u, items)) {
            r.refused = u == null ? "nothing to restore" : "the queue was replaced";
            r.spent = true;
            return r;
        }
        if (stillIn(upcoming, saved) == 0) {
            r.refused = "nothing to restore (the songs Best Mix moved have played)";
            r.spent = true;
            return r;
        }
        java.util.Set<Object> up = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        up.addAll(upcoming);
        List<Object> want = new ArrayList<>();
        java.util.Set<Object> taken = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        Object played = u.currentEntry();
        // after going back two songs or more, the songs before the restored ones stay before them
        java.util.Set<Object> ours = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        ours.addAll(saved);
        if (played != null) ours.add(played);
        for (Object o : upcoming) {
            if (ours.contains(o)) break;
            if (taken.add(o)) want.add(o);
        }
        if (played != null && up.contains(played) && taken.add(played)) want.add(played);
        for (Object o : saved) if (up.contains(o) && taken.add(o)) want.add(o);
        for (Object o : upcoming) if (!taken.contains(o)) want.add(o);
        r.want = want;
        return r;
    }
}
