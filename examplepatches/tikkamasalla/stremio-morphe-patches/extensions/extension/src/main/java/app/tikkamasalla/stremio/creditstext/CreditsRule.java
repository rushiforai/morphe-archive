package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.List;

/**
 * T3 rule ported from text-credits-bench9/rules9.py with the fixed operating point:
 * A1 thanks (thanks-continue, genuine anchor/H) + A3 layout HF=0.045, no snap, no neg-guard:
 * G=16, E=30, H=2, W=4, PAD=5, H2=1.
 *
 * <p>Per-frame inputs mirror rules9 build_feats rows: ch/ko texts with boxes,
 * box rows for layout, eof = file duration. T4 = min(R6 start, T3 start), end = eof.
 */
public final class CreditsRule {
    private CreditsRule() {
    }

    // Fixed parameter set (bench9 A3-H45 stricter per param, PAD 5).
    public static final double G = 16.0;
    public static final double E = 30.0;
    public static final double H = 2.0;
    public static final double W = 4.0;
    public static final double PAD = 5.0;
    public static final int H2 = 1;
    public static final double HF = 0.045;

    /** One OCR text line on a frame (frame_strings yield: cy, model, stripped text). */
    public static final class Str {
        public final double cy;
        public final String model; // "ch" | "ko"
        public final String text;

        Str(double cy, String model, String text) {
            this.cy = cy;
            this.model = model;
            this.text = text;
        }
    }

    /** Per-frame features (rules9 build_feats info rows). */
    public static final class Feat {
        public double t;
        public boolean lexRaw, gen, thanks, copy, nc, neg, sw;
        public boolean lay45;
        /** CR-15: exact kanji role token on a line above the subtitle zone. */
        public boolean cjkRole;
        /** CR-15: >=2 kanji-dense lines on >=2 stacked rows above the zone. */
        public boolean cjkDense;
        public double meanOut;
        public List<double[]> boxes = new ArrayList<>(); // normalized x0,y0,x1,y1
    }

    /** Recognition input for one frame: texts with boxes for ch and ko (index-aligned). */
    public static final class RecFrame {
        public double t;
        public final List<Rec> ch = new ArrayList<>();
        public final List<Rec> ko = new ArrayList<>();
    }

    public static final class Rec {
        public final Box box;
        public final String text;

        public Rec(Box box, String text) {
            this.box = box;
            this.text = text;
        }
    }

    static List<Str> frameStrings(RecFrame r) {
        List<Str> out = new ArrayList<>();
        for (int i = 0; i < r.ch.size(); i++) {
            Rec c = r.ch.get(i);
            String t = c.text == null ? "" : c.text.strip();
            if (t.length() > 80) {
                t = t.substring(0, 80);
            }
            if (!t.isEmpty()) {
                out.add(new Str(c.box.cy(), "ch", t));
            }
            if (i < r.ko.size()) {
                Rec k = r.ko.get(i);
                String tk = k.text == null ? "" : k.text.strip();
                if (tk.length() > 80) {
                    tk = tk.substring(0, 80);
                }
                if (!tk.isEmpty()) {
                    out.add(new Str(c.box.cy(), "ko", tk));
                }
            }
        }
        return out;
    }

    /** Above-subtitle-zone line (review point 7: cy<0.75, not subtitleVeto). */
    static boolean aboveZone(double cy) {
        return cy < 0.75;
    }

    /**
     * CR-15 per-frame role flag: an exact kanji credit token on a line above
     * the subtitle zone (thanks lines excluded in cjkRoleHit). Kana-only and
     * single-kanji lines never set it.
     */
    static boolean cjkRoleFrame(List<Str> strs) {
        for (Str s : strs) {
            if (Lexicon.thanksHit(s.text) || Lexicon.cjkThanksLine(s.text)) {
                return false;
            }
        }
        for (Str s : strs) {
            if (aboveZone(s.cy) && Lexicon.cjkRoleHit(s.text).hit) {
                return true;
            }
        }
        return false;
    }

    /**
     * CR-15 per-frame density flag: >=2 kanji-dense (>=2 kanji chars) lines on
     * >=2 stacked rows above the subtitle zone (thanks lines excluded).
     * buildFeats is per-line, so the stacking is counted here per frame.
     * Lay-grade only: counted like lay45 in runStats, never an anchor.
     */
    static boolean cjkDenseFrame(List<Str> strs) {
        for (Str s : strs) {
            if (Lexicon.thanksHit(s.text) || Lexicon.cjkThanksLine(s.text)) {
                return false;
            }
        }
        List<Double> rows = new ArrayList<>();
        for (Str s : strs) {
            if (!aboveZone(s.cy) || !Lexicon.cjkDensityLine(s.text)) {
                continue;
            }
            boolean same = false;
            for (double y : rows) {
                if (Math.abs(y - s.cy) <= 0.02) {
                    same = true;
                    break;
                }
            }
            if (!same) {
                rows.add(s.cy);
            }
        }
        return rows.size() >= 2;
    }

    /** Build feats for frames already at 4 s spacing (caller selects step). */
    public static List<Feat> buildFeats(List<RecFrame> rows, List<double[]> boxRows,
            List<Double> meanOuts, double duration) {
        int n = rows.size();
        List<Feat> info = new ArrayList<>(n);
        for (int k = 0; k < n; k++) {
            RecFrame r = rows.get(k);
            List<Str> strs = frameStrings(r);
            boolean lexRaw = false, gen = false, th = false, cory = false, neg = false;
            boolean nc = false;
            for (Str s : strs) {
                Lexicon.Hit lh = Lexicon.lexiconHit(s.text);
                if (lh.hit) {
                    lexRaw = true;
                }
                Lexicon.Hit gh = Lexicon.genuineHit(s.text);
                if (gh.hit) {
                    gen = true;
                }
                if (Lexicon.thanksHit(s.text)) {
                    th = true;
                }
                if (lh.hit && (lh.matched.equals("copyright-sign") || lh.matched.equals("roman-year"))) {
                    cory = true;
                }
                if (Lexicon.negativeMark(s.text)) {
                    neg = true;
                }
                if (Lexicon.namecardHit(s.text)) {
                    nc = true;
                }
            }
            Feat f = new Feat();
            f.t = r.t;
            f.lexRaw = lexRaw;
            f.gen = gen;
            f.thanks = th;
            f.copy = cory;
            f.nc = nc;
            f.neg = neg;
            f.cjkRole = cjkRoleFrame(strs);
            f.cjkDense = cjkDenseFrame(strs);
            f.meanOut = meanOuts.get(k);
            if (boxRows.get(k) != null) {
                double[] flat = boxRows.get(k);
                for (int b = 0; b + 3 < flat.length + 1; b += 4) {
                    f.boxes.add(new double[] { flat[b], flat[b + 1], flat[b + 2], flat[b + 3] });
                }
            }
            info.add(f);
        }
        // swaps (rules9: dt<=6, same model same band, norm_ed>0.6, len>=3, non-negative)
        List<List<Str>> all = new ArrayList<>(n);
        for (int k = 0; k < n; k++) {
            all.add(frameStrings(rows.get(k)));
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (info.get(j).t - info.get(i).t > 6.0 + 1e-9) {
                    break;
                }
                boolean hit = false;
                for (Str a : all.get(i)) {
                    if (a.text.length() < 3 || Lexicon.negativeMark(a.text)) {
                        continue;
                    }
                    for (Str b : all.get(j)) {
                        if (!b.model.equals(a.model) || b.text.length() < 3
                                || Lexicon.negativeMark(b.text)) {
                            continue;
                        }
                        if (Math.abs(a.cy - b.cy) <= 0.06 && Lexicon.normEd(a.text, b.text) > 0.6) {
                            hit = true;
                            break;
                        }
                    }
                    if (hit) {
                        break;
                    }
                }
                if (hit) {
                    info.get(i).sw = true;
                    info.get(j).sw = true;
                }
            }
        }
        // CR-15: single-frame density blips (ch-recognizer junk kanji on story
        // frames, e.g. 一下?/…世新曲) must not extend runs or preview zones:
        // keep density only where a neighboring frame (dt<=6 s, the swap
        // window) is also dense. Real rolls/cards persist across the grid;
        // junk blips do not. The safe direction is to drop (fewer actives).
        boolean[] rawDense = new boolean[n];
        for (int k = 0; k < n; k++) {
            rawDense[k] = info.get(k).cjkDense;
        }
        for (int k = 0; k < n; k++) {
            if (!rawDense[k]) {
                continue;
            }
            boolean neighbor = false;
            if (k > 0 && rawDense[k - 1]
                    && info.get(k).t - info.get(k - 1).t <= 6.0 + 1e-9) {
                neighbor = true;
            }
            if (k + 1 < n && rawDense[k + 1]
                    && info.get(k + 1).t - info.get(k).t <= 6.0 + 1e-9) {
                neighbor = true;
            }
            if (!neighbor) {
                info.get(k).cjkDense = false;
            }
        }
        for (Feat f : info) {
            if (duration > 0 && f.t < 0.88 * duration) {
                f.cjkDense = false;
                f.cjkRole = false;
            }
            f.lay45 = layoutHit(f.boxes, f.t, duration, HF);
            f.boxes = null; // free (rules9 dels strs/boxes)
        }
        return info;
    }

    static boolean layoutHit(List<double[]> boxes, double t, double duration, double hf) {
        if (duration <= 0 || t < 0.88 * duration) {
            return false;
        }
        List<double[]> small = new ArrayList<>();
        for (double[] b : boxes) {
            if (b[3] - b[1] < hf) {
                small.add(b);
            }
        }
        if (small.size() < 4) {
            return false;
        }
        double minX = 1e9, maxX = -1e9, minC = 1e9, maxC = -1e9;
        double minY = 1e9, maxY = -1e9;
        boolean allBottom = true;
        for (double[] b : small) {
            minX = Math.min(minX, b[0]);
            maxX = Math.max(maxX, b[0]);
            double cx = (b[0] + b[2]) / 2.0;
            minC = Math.min(minC, cx);
            maxC = Math.max(maxC, cx);
            double cy = (b[1] + b[3]) / 2.0;
            minY = Math.min(minY, cy);
            maxY = Math.max(maxY, cy);
            if (cy < 0.75) {
                allBottom = false;
            }
        }
        // Bottom-only text is layout only as a stacked block (rows more than half a
        // small-line height apart): a single bottom line is a subtitle (s4), never layout.
        boolean bottomBlock = allBottom && maxY - minY > 0.02;
        return (maxX - minX <= 0.03 + 1e-9) || (maxC - minC <= 0.03 + 1e-9) || bottomBlock;
    }

    /** A1 lexicon-grade flag: genuine, or copyright/roman-year without thanks.
     * CR-15: kanji role/density frames are deliberately NOT lex-grade (they
     * are lay-grade in runStats/active only). CJK anchoring stays disabled
     * until the TV round verifies the pinned rec_ch_int8 model + ch_dict
     * (review point 10); the bar then is an exact role token above the
     * subtitle zone on >=2 frames of the run (review point 7). */
    static boolean lexF(Feat f) {
        if (f.gen) {
            return true;
        }
        if (f.copy && !f.thanks) {
            return true;
        }
        return false;
    }

    static boolean active(Feat f) {
        if (lexF(f)) {
            return true;
        }
        if (f.thanks) {
            return true;
        }
        if (f.nc) {
            return true;
        }
        // CR-15c2: CJK flags are compute/log-only until the TV round verifies
        // the pinned rec model (review of c1): dense/role frames never count
        // as active, so story telop cannot extend runs or preview zones.
        return f.lay45;
    }

    public static final class Pred {
        public final double start;
        public final double end;

        Pred(double start, double end) {
            this.start = start;
            this.end = end;
        }
    }

    /** CR-15d: tail-gated CJK role frame (above subtitle zone, >=88% eof, thanks-vetoed). */
    static boolean cjkRoleTail(Feat f, double eof) {
        return f.cjkRole && !(eof > 0 && f.t < 0.88 * eof);
    }

    /** CR-15d: tail-gated stacked CJK kanji-dense frame (neighbor-verified, >=88% eof, thanks-vetoed). */
    static boolean cjkDenseTail(Feat f, double eof) {
        return f.cjkDense && !(eof > 0 && f.t < 0.88 * eof);
    }

    /**
     * CR-15d: CJK T3 path. Strictly tail-gated (>=88% eof) and requires >=2 cjkRole frames
     * in the same contiguous run (plus standard H/W/E/H2 bars). Never fires on 0 or 1 role
     * frames, never pulls before 88% eof, and never alters EN/KO-only runs.
     */
    static Pred predictT3Cjk(List<Feat> feats, double eof) {
        List<Feat> acts = new ArrayList<>();
        for (Feat f : feats) {
            if (eof > 0 && f.t < 0.88 * eof) {
                continue;
            }
            if (active(f) || f.cjkRole || f.cjkDense) {
                acts.add(f);
            }
        }
        if (acts.isEmpty()) {
            return null;
        }
        List<List<Feat>> runs = new ArrayList<>();
        List<Feat> cur = new ArrayList<>();
        cur.add(acts.get(0));
        for (int i = 1; i < acts.size(); i++) {
            if (acts.get(i).t - cur.get(cur.size() - 1).t <= G + 1e-9) {
                cur.add(acts.get(i));
            } else {
                runs.add(cur);
                cur = new ArrayList<>();
                cur.add(acts.get(i));
            }
        }
        runs.add(cur);
        List<Feat> best = null;
        double bestSs = 0;
        for (List<Feat> r : runs) {
            if (eof - r.get(r.size() - 1).t > E + 1e-9) {
                continue;
            }
            int cjkRoles = 0;
            for (Feat f : r) {
                if (cjkRoleTail(f, eof)) {
                    cjkRoles++;
                }
            }
            if (cjkRoles < 2) {
                continue;
            }
            double nl = 0;
            double nw = 0;
            Double anchor = null;
            for (Feat f : r) {
                boolean role = cjkRoleTail(f, eof);
                boolean dense = cjkDenseTail(f, eof);
                boolean isLex = lexF(f) || role;
                if (isLex) {
                    nl += 1.0;
                    if (anchor == null || f.t < anchor) {
                        anchor = f.t;
                    }
                } else if (f.lay45 || dense) {
                    nl += 0.5;
                }
                if (f.sw || f.nc || f.lay45 || role || dense) {
                    nw += 1.0;
                }
            }
            if (!(nl >= H && nw >= W) || anchor == null) {
                continue;
            }
            Feat first = r.get(0);
            if (first.t < anchor && (anchor - first.t) <= 16.0 + 1e-9
                    && (first.lay45 || cjkDenseTail(first, eof))) {
                anchor = first.t;
            }
            double ss = anchor + PAD;
            if (ss > eof) {
                continue;
            }
            int nAfter = 0;
            for (Feat f : r) {
                if ((lexF(f) || cjkRoleTail(f, eof)) && f.t + 1e-9 >= ss) {
                    nAfter++;
                }
            }
            if (nAfter < H2) {
                continue;
            }
            if (best == null || (r.get(r.size() - 1).t > best.get(best.size() - 1).t
                    || (r.get(r.size() - 1).t == best.get(best.size() - 1).t
                            && r.get(0).t < best.get(0).t))) {
                best = r;
                bestSs = ss;
            }
        }
        return best == null ? null : new Pred(bestSs, eof);
    }

    /** T3 prediction (rules9 predict_t9 with C=None, i.e. start = anchor + PAD), plus CR-15d CJK tail path. */
    public static Pred predictT3(List<Feat> feats, double eof) {
        Pred std = predictT3Std(feats, eof);
        Pred cjk = predictT3Cjk(feats, eof);
        if (std == null) {
            return cjk;
        }
        if (cjk == null) {
            return std;
        }
        return new Pred(Math.min(std.start, cjk.start), eof);
    }

    static Pred predictT3Std(List<Feat> feats, double eof) {
        List<Feat> acts = new ArrayList<>();
        for (Feat f : feats) {
            if (active(f)) {
                acts.add(f);
            }
        }
        if (acts.isEmpty()) {
            return null;
        }
        List<List<Feat>> runs = new ArrayList<>();
        List<Feat> cur = new ArrayList<>();
        cur.add(acts.get(0));
        for (int i = 1; i < acts.size(); i++) {
            if (acts.get(i).t - cur.get(cur.size() - 1).t <= G + 1e-9) {
                cur.add(acts.get(i));
            } else {
                runs.add(cur);
                cur = new ArrayList<>();
                cur.add(acts.get(i));
            }
        }
        runs.add(cur);
        List<Feat> best = null;
        double bestSs = 0;
        for (List<Feat> r : runs) {
            if (eof - r.get(r.size() - 1).t > E + 1e-9) {
                continue;
            }
            double nl = 0;
            for (Feat f : r) {
                if (lexF(f)) {
                    nl += 1;
                } else if (f.lay45) {
                    // CR-15c2: CJK lay-grade is compute/log-only until the TV
                    // round (review of c1); kanji density/role never count
                    // here, never as an anchor.
                    nl += 0.5;
                }
            }
            double nw = 0;
            for (Feat f : r) {
                if (f.sw || f.nc || f.lay45) {
                    nw += 1;
                }
            }
            if (!(nl >= H && nw >= W)) {
                continue;
            }
            Double anchor = null;
            for (Feat f : r) {
                if (lexF(f) && (anchor == null || f.t < anchor)) {
                    anchor = f.t;
                }
            }
            if (anchor == null) {
                continue;
            }
            if (r.get(0).t < anchor && (anchor - r.get(0).t) <= 16.0 + 1e-9 && r.get(0).lay45) {
                anchor = r.get(0).t;
            }
            double ss = anchor + PAD;
            if (ss > eof) {
                continue;
            }
            int nAfter = 0;
            for (Feat f : r) {
                if (lexF(f) && f.t + 1e-9 >= ss) {
                    nAfter++;
                }
            }
            if (nAfter < H2) {
                continue;
            }
            if (best == null || (r.get(r.size() - 1).t > best.get(best.size() - 1).t
                    || (r.get(r.size() - 1).t == best.get(best.size() - 1).t
                            && r.get(0).t < best.get(0).t))) {
                best = r;
                bestSs = ss;
            }
        }
        if (best == null) {
            return null;
        }
        return new Pred(bestSs, eof);
    }

    /** T4 = min(R6 start, T3 start), end = eof (rules9 main). */
    public static Pred combineT4(Pred t3, Pred r6, double eof) {
        if (t3 == null && r6 == null) {
            return null;
        }
        if (r6 == null) {
            return t3;
        }
        if (t3 == null) {
            return new Pred(r6.start, eof);
        }
        return new Pred(Math.min(r6.start, t3.start), eof);
    }
}
