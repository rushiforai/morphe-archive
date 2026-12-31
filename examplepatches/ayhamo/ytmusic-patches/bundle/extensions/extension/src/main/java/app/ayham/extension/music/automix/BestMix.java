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
    /**
     * Rule 4: a pair with a saved mix, so far under every other cost that no saving elsewhere splits it
     * (at -1 the search, which moves 3 songs at most, left some of them split).
     */
    static final double SAVED = -30;
    /** Rule 6: the planner's answers as costs. */
    static final double CLEAN = 0, WARNED = 4, LADDER = 4, BRIDGE = 8, FADE = 12, HANDOFF = 20, FAILED = 40;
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

    /** Rule 4: whether the user has a saved mix for a pair (isMix), one way only. */
    public interface SavedPair {
        boolean has(String fromKey, String toKey);
    }

    /**
     * Rule 4: an override that is a mix of its own: a preset or a place, not "No transition", nor only a
     * length, a beat match or a song's speed.
     */
    static boolean isMix(MixOverride o) {
        return o != null && !o.noTransition() && (o.preset != null || o.out != null || o.in != null);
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
        /** Rule 8: the pairs next to each other with a saved mix. */
        public int saved;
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
        if (!Double.isNaN(gap) && gap <= MAX_TEMPO_GAP) {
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
        if (p.fallback || p.handoff && !p.segue) return HANDOFF;   // (a change as radio does it: as the filter mix it is picked over)
        if (p.bridge) return BRIDGE;
        // v2's mixes for pairs it can't beatmatch: not on the beat, whatever their style says
        if ("crossfade".equals(p.style) || "filter".equals(p.style) || "echo".equals(p.shape)) return FADE;
        if (p.shape != null) return LADDER;   // a drop-in or a muffle: no spot for a blend
        if ("blend".equals(p.style)) return p.warnings != null && !p.warnings.isEmpty() ? WARNED : CLEAN;
        return HANDOFF;
    }

    /**
     * Rule 6's settings: Auto on Automix v2, the engine the mixes play on,
     * not the user's blend length, and without the mixes heard
     * lately, so a queue scores the same on every press.
     */
    static Planner.Settings planSettings() {
        Planner.Settings s = new Planner.Settings();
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
            // a row of saved mixes is entered at its first song: entered in the middle, optimize's moves
            // (3 songs at most) can't always join its parts again
            if ((prev < 0 ? start[left.get(bi)] : pair[prev][left.get(bi)]) != SAVED) {
                java.util.Set<Integer> seen = new java.util.HashSet<>();
                seen.add(bi);
                for (int lead = bi; lead >= 0; ) {
                    lead = -1;
                    for (int k = 0; k < left.size() && lead < 0; k++) if (!seen.contains(k) && pair[left.get(k)][left.get(bi)] == SAVED) lead = k;
                    if (lead >= 0) seen.add(bi = lead);
                }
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
        int[] scratch = new int[n];   // each move tried is laid out here: a long queue tries very many
        for (boolean improved = true; improved; ) {
            improved = false;
            search:
            for (int len = 1; len <= Math.min(MAX_MOVE, n - 1); len++) {
                for (int from = 0; from + len <= n; from++) {
                    for (int to = 0; to + len <= n; to++) {
                        if (to == from) continue;
                        move(order, from, len, to, scratch);
                        double cost = pathCost(scratch, start, pair);
                        if (cost + 1e-9 < best) {
                            int[] was = order;
                            order = scratch;
                            scratch = was;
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

    /** The block of [len] at [from] taken out and put back at [to] (an index in what is left), into [out]. */
    static void move(int[] order, int from, int len, int to, int[] out) {
        int a = Math.min(from, to), b = Math.max(from, to);
        System.arraycopy(order, 0, out, 0, a);
        System.arraycopy(order, from, out, to, len);
        // what the block passes over moves the other way
        if (to < from) System.arraycopy(order, to, out, to + len, from - to);
        else System.arraycopy(order, from + len, out, from, to - from);
        System.arraycopy(order, b + len, out, b + len, order.length - b - len);
    }

    // ---- rules 2, 5, 6: the sort ----

    /**
     * The new order of the upcoming songs (queue order, the first 50 used; any further ones stay
     * after them). before: the playing song (null: none). planPair: null to keep the prediction.
     * saved: the pairs with a saved mix, never planned (null: none).
     */
    public static Result sortQueue(List<Song> songs, Song before, PlanPair planPair, SavedPair saved) {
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
            if (!run.isEmpty()) for (int k : sortRun(run, prev, list, planPair, saved, r)) order.add(k);
            run.clear();
            if (s != null) {
                order.add(i);
                prev = s;
            }
        }
        // rule 8: songs without a summary count too
        for (int k = 0; k < order.size(); k++) if (saved(saved, k > 0 ? list.get(order.get(k - 1)) : before, list.get(order.get(k)))) r.saved++;
        for (int i = MAX_SONGS; i < songs.size(); i++) order.add(i);
        r.order = new int[order.size()];
        for (int i = 0; i < r.order.length; i++) r.order[i] = order.get(i);
        // rule 8: N is the songs with a summary (the ones the sort could place), not every song looked at
        r.sorted = withSummary;
        return r;
    }

    /** Rule 9.2: the songs drawn at random for one block. */
    public static final int DRAW = 100;

    /** Rule 9.2: a block taken from the songs drawn, as indexes: [take] in order, [rest] back to the pool. */
    public static final class Block {
        public final int[] take, rest;

        Block(List<Integer> take, List<Integer> rest) {
            this.take = ints(take);
            this.rest = ints(rest);
        }

        private static int[] ints(List<Integer> l) {
            int[] a = new int[l.size()];
            for (int i = 0; i < a.length; i++) a[i] = l.get(i);
            return a;
        }
    }

    /**
     * Rule 9.2 (best-mix.js pickBlock): the drawn songs with no summary get their share of [n] (rounded);
     * the rest of the block is the drawn songs with a summary chained from [before], each next one the
     * cheapest left by rule 4, a saved mix first (too few of them: more songs with no summary). Drawn n
     * or fewer: all.
     */
    public static Block pickBlock(List<Song> drawn, Song before, int n, SavedPair saved) {
        List<Integer> blind = new ArrayList<>(), judged = new ArrayList<>();
        for (int i = 0; i < drawn.size(); i++) (drawn.get(i).summary != null ? judged : blind).add(i);
        if (drawn.size() <= n) {
            List<Integer> all = new ArrayList<>(judged);
            all.addAll(blind);
            return new Block(all, new ArrayList<>());
        }
        int share = Math.min(blind.size(), (int) Math.round((double) n * blind.size() / drawn.size()));
        int room = n - share;
        List<Integer> take = new ArrayList<>(), left = new ArrayList<>(judged);
        Song cur = before;
        while (take.size() < room && !left.isEmpty()) {
            int best = 0;
            double bestCost = Double.POSITIVE_INFINITY;
            for (int k = 0; k < left.size(); k++) {
                Song s = drawn.get(left.get(k));
                double c = same(cur, s) ? SAME_SONG : saved(saved, cur, s) ? SAVED : cur != null && cur.summary != null ? predict(cur.summary.tail, s.summary.head) : 0;
                if (c < bestCost) {
                    bestCost = c;
                    best = k;
                }
            }
            // a song another drawn one leads into by a saved mix: that one first, so the mix isn't cut in half
            java.util.Set<Integer> seen = new java.util.HashSet<>();
            seen.add(best);
            while (saved != null && !saved(saved, cur, drawn.get(left.get(best)))) {
                int lead = -1;
                for (int k = 0; k < left.size() && lead < 0; k++) {
                    Song s = drawn.get(left.get(k));
                    if (!seen.contains(k) && !same(cur, s) && saved(saved, s, drawn.get(left.get(best)))) lead = k;
                }
                if (lead < 0) break;
                seen.add(best = lead);
            }
            int i = left.remove(best);
            take.add(i);
            cur = drawn.get(i);
        }
        int blindTaken = Math.min(blind.size(), n - take.size());
        List<Integer> rest = new ArrayList<>(left);
        take.addAll(blind.subList(0, blindTaken));
        rest.addAll(blind.subList(blindTaken, blind.size()));
        return new Block(take, rest);
    }

    /** Rule 4: two copies of one song (the same video id); a song never follows another copy of itself. */
    private static boolean same(Song a, Song b) {
        return a != null && b != null && a.key != null && a.key.equals(b.key);
    }

    /** Rule 4: whether [a] into [b] has a saved mix; never a song into another copy of itself. */
    private static boolean saved(SavedPair saved, Song a, Song b) {
        return saved != null && a != null && a.key != null && b.key != null && !same(a, b) && saved.has(a.key, b.key);
    }

    private static int[] sortRun(List<Integer> run, Song prev, List<Song> list, PlanPair planPair, SavedPair saved, Result stats) {
        int n = run.size();
        double[] start = new double[n];
        double[][] pair = new double[n][n];
        for (int i = 0; i < n; i++) {
            Song a = list.get(run.get(i));
            Summary si = a.summary;
            start[i] = same(prev, a) ? SAME_SONG : saved(saved, prev, a) ? SAVED : prev != null && prev.summary != null ? predict(prev.summary.tail, si.head) : 0;
            for (int j = 0; j < n; j++) {
                Song b = list.get(run.get(j));
                pair[i][j] = i == j ? Double.POSITIVE_INFINITY : same(a, b) ? SAME_SONG : saved(saved, a, b) ? SAVED : predict(si.tail, b.summary.head);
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
                    // two copies of one song are never planned: the planner would mix a song into itself; nor a pair with a saved mix
                    if (done.containsKey(id(from, to)) || fromSong == null || !fromSong.plannable || !toSong.plannable || same(fromSong, toSong)
                            || saved(saved, fromSong, toSong)) continue;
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
        return "Best Mix: " + r.sorted + " songs sorted, " + (r.saved > 0 ? r.saved + " with your saved mix, " : "") + r.planned + " pairs checked by the planner (" + r.beatMatched + " mix on the beat)";
    }

    // ---- rule 9: it keeps going ----

    /** Rule 9.4: the next block once this many songs or fewer are left after the playing one. */
    public static final int LEFT = 5;
    /** Rule 9.4: blocks of which no song landed, in a row, before it ends. */
    public static final int MISSES = 3;

    /**
     * A run of Best Mix (rule 9, crossfade.js bmk): the playlist in its order, the pool not queued yet,
     * the songs it wrote to the queue, the blocks so far. Pure: the queue reads and writes are QueueOrder's.
     */
    public static final class Run {
        public final List<String> playlist;
        public final List<String> pool = new ArrayList<>();
        public final java.util.Set<String> written = new java.util.LinkedHashSet<>();
        public final int total;
        public int block, misses;
        /** Just written: the first check takes out everything YouTube Music has after it (rule 9.3). */
        public boolean fresh = true;
        /** The playlist's songs (rule 9.5: what YouTube Music loads again of it is not the listener's). */
        private final java.util.Set<String> listed;
        /** The songs after the playing one at the last check, YT's own taken out (rule 9.6: still the queue it wrote). */
        private java.util.Set<String> ahead = new java.util.HashSet<>();
        /** Songs that joined [written] as another version of an entry: not in the written order (rule 9.6, Shuffle). */
        private final java.util.Set<String> versions = new java.util.HashSet<>();

        /** Rule 9.1: every song of the playlist but the playing one, each once. */
        public Run(List<String> playlist, String current) {
            this.playlist = new ArrayList<>(playlist);
            this.listed = new java.util.HashSet<>(playlist);
            java.util.Set<String> seen = new java.util.LinkedHashSet<>();
            for (String id : playlist) if (id != null && !id.isEmpty() && !id.equals(current)) seen.add(id);
            pool.addAll(seen);
            total = pool.size();
        }

        public int queued() {
            return total - pool.size();
        }

        /** Rule 9.2: up to DRAW songs of the pool at random (partial Fisher-Yates, as bmNextBlock); they stay in the pool. */
        public List<String> draw(java.util.Random rnd) {
            int k = Math.min(DRAW, pool.size());
            for (int i = 0; i < k; i++) {
                int j = i + rnd.nextInt(pool.size() - i);
                String t = pool.get(i);
                pool.set(i, pool.get(j));
                pool.set(j, t);
            }
            return new ArrayList<>(pool.subList(0, k));
        }

        /** The block's songs leave the pool (rule 9.2: no song queued twice). */
        public void taken(List<String> ids) {
            pool.removeAll(new java.util.HashSet<>(ids));
        }

        /**
         * Rule 9.4, after an append: the block's songs found in the queue count as written, the rest go
         * back to the pool. False when none landed (a miss).
         */
        public boolean landed(List<String> ids, java.util.Collection<String> inQueue) {
            java.util.Set<String> in = new java.util.HashSet<>(inQueue);
            int n = 0;
            for (String id : ids) {
                if (in.contains(id)) {
                    written.add(id);
                    n++;
                } else if (!pool.contains(id)) pool.add(id);
            }
            if (n == 0) {
                misses++;
                return false;
            }
            misses = 0;
            block++;
            return true;
        }

        /** The songs after the last one it wrote that the listener added themselves (rule 9.4: they stay). */
        public final java.util.Set<String> kept = new java.util.HashSet<>();
        private java.util.Set<String> lone = new java.util.HashSet<>();

        /**
         * Rule 9.5 (the queue is ours): of [after] (the queue after the playing song), the places of the songs
         * YouTube Music added itself, to be taken out. [all] (the first check after the write, rule 9.3): every
         * song it didn't write. Otherwise each run of 3 or more neighbouring songs it didn't write, most of them
         * songs of the playlist: YT loads the old playlist's next part that way, after ours or right after the
         * playing song (seen 2026-12-08: 8 songs at once, 21 s after the write). A run of other songs is the
         * listener's (an album added to the queue), and a song on its own is the listener's Add to queue or Play
         * next, or a song version YT lists in place of ours: kept from then on.
         */
        public List<Integer> foreignTail(List<String> after, boolean all) {
            List<Integer> out = new ArrayList<>();
            if (all) {
                for (int i = 0; i < after.size(); i++) if (!written.contains(after.get(i)) && !kept.contains(after.get(i))) out.add(i);
                lone = new java.util.HashSet<>();
                seen(after, out);
                return out;
            }
            List<Integer> runOf = new ArrayList<>();
            java.util.Set<String> loneNow = new java.util.HashSet<>();
            for (int i = 0; i <= after.size(); i++) {
                boolean theirs = i < after.size() && !written.contains(after.get(i)) && !kept.contains(after.get(i));
                if (theirs) {
                    runOf.add(i);
                    continue;
                }
                if (runOf.size() >= 3) {
                    int ofList = 0;
                    for (int k : runOf) if (listed.contains(after.get(k))) ofList++;
                    if (ofList * 2 >= runOf.size()) out.addAll(runOf);
                    else for (int k : runOf) kept.add(after.get(k));
                } else for (int k : runOf) {
                    // alone at two checks in a row: a burst still landing (a song every ~0.3 s) is not the listener's
                    if (lone.contains(after.get(k))) kept.add(after.get(k));
                    else loneNow.add(after.get(k));
                }
                runOf.clear();
            }
            lone = loneNow;
            seen(after, out);
            return out;
        }

        /** The songs after the playing one that stay (all of [after] but the places [out]). */
        private void seen(List<String> after, List<Integer> out) {
            java.util.Set<Integer> gone = new java.util.HashSet<>(out);
            java.util.Set<String> now = new java.util.HashSet<>();
            for (int i = 0; i < after.size(); i++) if (!gone.contains(i)) now.add(after.get(i));
            ahead = now;
        }

        /**
         * Rule 9.6, Shuffle: the songs it wrote still waiting in [after] are no longer in the order it wrote
         * them. Shuffle keeps the playing song first and reorders the rest, so the order says it even when
         * no song before the playing one changed. A song the listener moved breaks it in one or two places:
         * Shuffle in about half of them.
         */
        public boolean outOfOrder(List<String> after) {
            int[] d = descents(after);
            return d[1] >= 3 && d[1] * 4 >= d[0];
        }

        /** {neighbouring pairs of the songs it wrote in [after], how many of them are in the wrong order}. */
        public int[] descents(List<String> after) {
            java.util.Map<String, Integer> at = new java.util.HashMap<>();
            int n = 0;
            for (String id : written) if (!versions.contains(id)) at.put(id, n++);
            int prev = -1, pairs = 0, down = 0;
            for (String id : after) {
                Integer p = at.get(id);
                if (p == null) continue;
                if (prev >= 0) {
                    pairs++;
                    if (p < prev) down++;
                }
                prev = p;
            }
            return new int[]{pairs, down};
        }

        /**
         * Rule 9.6: a queue entry's song version playing in place of its video (music-only) is that entry:
         * [current] (not one it wrote) with the title and artist of a song it wrote joins the written ones.
         * [names]: id to {title, artist}.
         */
        public boolean versionOfOurs(String current, String title, String artist, java.util.Map<String, String[]> names) {
            if (current == null || title == null || written.contains(current)) return false;
            for (String id : written) {
                String[] n = names.get(id);
                if (n == null || n[0] == null || !n[0].trim().equalsIgnoreCase(title.trim())) continue;
                if (artist != null && n[1] != null && !sameArtist(n[1], artist)) continue;
                written.add(current);
                versions.add(current);
                return true;
            }
            return false;
        }

        private static boolean sameArtist(String a, String b) {
            String x = a.trim().toLowerCase(java.util.Locale.ROOT), y = b.trim().toLowerCase(java.util.Locale.ROOT);
            return x.equals(y) || x.startsWith(y) || y.startsWith(x);
        }

        /**
         * Rule 9.6: why it ends now, or null. [shuffled]: YouTube Music's Shuffle reordered the queue. A song
         * the listener added (kept, or after the playing one at the last check) is still the queue it wrote
         * (rule 9.4: they stay).
         */
        public String ended(String current, boolean shuffled) {
            return ended(current, shuffled, java.util.Collections.emptyList());
        }

        /**
         * Rule 9.4 (PC audit 2026-12-16): the queue read again after a block was drawn, before it is
         * appended. An end reason when the run ends (Shuffle on, the queue no longer its own); "wait" when
         * the queue's end moved from [last] (the block goes back to the pool, drawn again next time);
         * null to append.
         */
        public String beforeAppend(String last, String current, boolean shuffled, List<String> after) {
            String end = ended(current, shuffled, after);
            if (end != null) return end;
            String nowLast = after.isEmpty() ? current : after.get(after.size() - 1);
            return last.equals(nowLast) ? null : "wait";
        }

        /**
         * [after]: the queue after the playing song. A song it didn't write playing while songs it wrote still wait
         * after it is the listener's Play next (pressed and skipped to before any check saw it, 2026-12-09); a new
         * playlist, radio or song picked elsewhere leaves none of them.
         */
        public String ended(String current, boolean shuffled, List<String> after) {
            if (shuffled) return "Shuffle is on";
            if (current == null) return "the queue was replaced";
            if (!(written.contains(current) || kept.contains(current) || ahead.contains(current))) {
                boolean oursWait = false;
                for (String id : after) if (written.contains(id)) { oursWait = true; break; }
                if (!oursWait) return "the queue was replaced";
            }
            // the listener's song, now playing, is no longer after the playing one at the next check: kept from now on
            if (!written.contains(current)) kept.add(current);
            return null;
        }

        /**
         * Rule 9.4, the queue not read again after an append: the block counts as written, none of it back to the
         * pool (a song back in the pool that did land would be queued twice, rule 9.1).
         */
        public void unread(List<String> ids) {
            written.addAll(ids);
            pool.removeAll(new java.util.HashSet<>(ids));
            misses = 0;
            block++;
        }

        /** Rule 9.4: the next block is due with [after] songs left after the playing one. */
        public static boolean due(int after) {
            return after <= LEFT;
        }

        /**
         * Rule 9.6, Restore: the pool and the songs queued but not played yet in the playlist's order;
         * the songs the listener added after them as they are ([after]: the queue after the playing song).
         */
        public List<String> restore(String current, List<String> after) {
            java.util.Set<String> keep = new java.util.HashSet<>(pool);
            List<String> theirs = new ArrayList<>();
            for (String id : after) {
                if (written.contains(id)) keep.add(id);
                else theirs.add(id);
            }
            List<String> out = new ArrayList<>();
            java.util.Set<String> once = new java.util.HashSet<>();
            for (String id : playlist) if (keep.contains(id) && !id.equals(current) && once.add(id)) out.add(id);
            out.addAll(theirs);
            return out;
        }

        /** Rule 9.7. */
        public String said() {
            return "Best Mix keeps going: block " + block + ", " + queued() + " of " + total + " songs queued";
        }
    }

    /** Rule 9.6, pressed again: the first press's order [first], then the songs of [now] new to it. */
    static List<String> inOrderOf(List<String> first, List<String> now) {
        java.util.Set<String> all = new java.util.LinkedHashSet<>(first);
        all.addAll(now);
        return new ArrayList<>(all);
    }

    /**
     * Shuffle turned on (rule 9.6): YT's Shuffle reorders the whole queue, the songs already played
     * too, so the ones before the playing song are no longer the ones that were. Read on each check:
     * [before] the ids up to the playing one last time, [now] this time, the same song playing.
     */
    public static boolean shuffled(List<String> before, List<String> now) {
        if (before == null || now == null || before.isEmpty() || now.isEmpty()) return false;
        String cur = before.get(before.size() - 1);
        if (!cur.equals(now.get(now.size() - 1))) return false;   // another song: not this check's
        return !before.equals(now);
    }
}
