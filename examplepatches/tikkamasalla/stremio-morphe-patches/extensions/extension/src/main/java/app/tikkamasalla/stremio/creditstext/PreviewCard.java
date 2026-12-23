package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.List;

/**
 * Next-episode preview card rule for anime tails, evaluated on the same recognized
 * frames as the credits text scan (package CreditsTextScan).
 *
 * <p>A preview is declared when a next-episode card line appears AFTER the credits text
 * run has ended (or, when no credits were found, in the last 240 s) in at least one
 * frame; the segment is [first card frame time - PAD_SEC, end of file].
 *
 * <p>Card lexicon (matched on the normalized line: NFKC full-width to half-width,
 * all whitespace stripped, lower-cased):
 * <ul>
 * <li>Japanese: any window (length 2-6) of the line within Levenshtein distance 2 of
 * {@code 次回予告}. This accepts {@code 次回} (distance 2), {@code 次回予告} (0) and
 * {@code 次回の} (2) exactly, and the OCR garbles seen in measurement
 * ({@code 次回子售}, {@code 次回子香}, {@code 次回子告}: distance 2) through the
 * distance rule, never by hardcoding them.</li>
 * <li>English: normalized line contains {@code nextepisode}, {@code nexttime} or
 * {@code onthenext}; or contains {@code preview} only when it is a large centred
 * single line (box height &ge; 0.06 of the frame with |cx-0.5| &le; 0.15, exactly one
 * recognized line on the frame; credits body text is small, HF=0.045, and production
 * cards read 0.069-0.105 high at cx 0.50).</li>
 * </ul>
 * Never the bare {@code 予告} (it also appears as the staff credit {@code 予告制作}):
 * a line with {@code 予告} but no {@code 次回} is rejected. Never a line that also
 * contains a credit role word: the credits {@link Lexicon} (genuine roles) plus a
 * Japanese staff list (制作, 協力, 担当, ...).
 */
public final class PreviewCard {
    private PreviewCard() {
    }

    /** Start pad: measured card-first-read errors run -0.94..+1.04 s (late cards miss
     * preview, never cut story), so the segment starts 2 s before the first card. */
    public static final double PAD_SEC = 2.0;
    /** A candidate start before 85% of the runtime is never a next-episode preview. */
    public static final double MIN_START_FRAC = 0.85;
    /** Anime previews are short (measured truth 5.1-41.4 s, one 151 s outlier): a range
     * longer than this is dropped, never offered. */
    public static final double MAX_LEN_SEC = 120.0;
    /** Search zone when no credits were found. */
    public static final double LAST_NO_CREDITS_SEC = 240.0;
    /** Refinement grid in the preview zone (scan adds frames where spacing is coarser). */
    public static final double REFINE_SEC = 2.0;

    /** Rule tags stored with the text result and used in the log line. */
    public static final String RULE_JA = "preview-card-ja";
    public static final String RULE_EN = "preview-card-en";
    public static final String RULE_PREVIEW = "preview-card-preview";

    /** Japanese credit role words: any card line containing one is staff text. */
    static final String[] JA_ROLES = {
        "制作", "協力", "担当", "演出", "脚本", "監督", "音楽", "撮影", "編集",
        "録音", "美術", "原作", "企画", "提供", "協賛", "製作", "出演", "主演",
    };

    /** One recognized line on a frame (box in normalized 0..1 coords). */
    public static final class Line {
        public final String text;
        public final Box box;

        public Line(String text, Box box) {
            this.text = text;
            this.box = box;
        }
    }

    /** One frame's recognized lines, ascending time. */
    public static final class Frame {
        public double t;
        /** Text boxes the detector found, read or not (diagnostic line only). */
        public int boxes;
        public final List<Line> lines = new ArrayList<Line>();
    }

    /** A declared preview range: [start, end) with the firing rule and card text. */
    public static final class Pred {
        public final double start;
        public final double end;
        public final String rule;
        public final String text;

        Pred(double start, double end, String rule, String text) {
            this.start = start;
            this.end = end;
            this.rule = rule;
            this.text = text;
        }
    }

    /** Normalize: NFKC (full-width ASCII to half-width), strip all whitespace,
     * lower-case. CJK text passes through unchanged. */
    public static String normalize(String s) {
        if (s == null) {
            return "";
        }
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFKC);
        StringBuilder b = new StringBuilder(n.length());
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if (Character.isWhitespace(c)) {
                continue;
            }
            b.append(Character.toLowerCase(c));
        }
        return b.toString();
    }

    /** Minimum Levenshtein distance between the target and any window (length 2-6)
     * of the normalized line. */
    static int minWindowDist(String norm, String target) {
        int best = Integer.MAX_VALUE;
        int n = norm.length();
        for (int len = 2; len <= 6; len++) {
            if (n < len) {
                continue;
            }
            for (int i = 0; i + len <= n; i++) {
                int d = Lexicon.lev(norm.substring(i, i + len), target);
                if (d < best) {
                    best = d;
                    if (best == 0) {
                        return 0;
                    }
                }
            }
        }
        return best;
    }

    /** True when the normalized line is a Japanese next-episode card (never bare 予告,
     * never a staff line). */
    static boolean jaHit(String norm) {
        if (norm.length() < 2) {
            return false;
        }
        if (norm.contains("予告") && !norm.contains("次回")) {
            return false;
        }
        for (String role : JA_ROLES) {
            if (norm.contains(role)) {
                return false;
            }
        }
        return minWindowDist(norm, "次回予告") <= 2;
    }

    /** Large centred line measured from the normalized box: cards read 0.069-0.105
     * high at cx 0.50; credits body text is small (HF=0.045) and staff boxes sit low. */
    static boolean largeCentred(Box b) {
        if (b == null) {
            return false;
        }
        if (b.y1 - b.y0 < 0.06) {
            return false;
        }
        return Math.abs((b.x0 + b.x1) / 2.0 - 0.5) <= 0.15;
    }

    /** Bottom subtitle-zone y centre for English card checks (1.01 restores old rule). */
    public static double enSubCy = 0.72;
    /** Minimum box height of a full-size English production card above subtitle height. */
    public static double enCardMinH = 0.069;
    /** Maximum normalized length for a subtitle-zone English card line. */
    public static int enSubMaxChars = 16;

    static boolean enCardLine(String raw, String norm, Box box) {
        if (box != null && (box.cy() < enSubCy || box.hFrac() >= enCardMinH)) {
            return true;
        }
        return Lexicon.namecardHit(raw)
                || (!Lexicon.negativeMark(raw) && norm.length() <= enSubMaxChars);
    }

    /**
     * The firing rule for one line, or null. {@code linesOnFrame} is the number of
     * recognized (non-empty) lines on the frame; only a lone large centred
     * {@code preview} line fires the preview branch.
     */
    public static String cardRule(String text, Box box, int linesOnFrame) {
        if (text == null) {
            return null;
        }
        String n = normalize(text);
        if (n.isEmpty()) {
            return null;
        }
        if (n.contains("予告") && !n.contains("次回")) {
            return null;
        }
        if (Lexicon.genuineHit(text).hit) {
            return null;
        }
        for (String role : JA_ROLES) {
            if (n.contains(role)) {
                return null;
            }
        }
        if (jaHit(n)) {
            return RULE_JA;
        }
        if ((n.contains("nextepisode") || n.contains("nexttime") || n.contains("onthenext")) && enCardLine(text, n, box)) {
            return RULE_EN;
        }
        if (n.contains("preview") && linesOnFrame == 1 && largeCentred(box)) {
            return RULE_PREVIEW;
        }
        return null;
    }

    /** True when any line of the frame is a card line. */
    public static boolean isCardFrame(Frame f) {
        if (f == null) {
            return false;
        }
        int n = 0;
        for (Line l : f.lines) {
            if (l != null && l.text != null && !l.text.trim().isEmpty()) {
                n++;
            }
        }
        for (Line l : f.lines) {
            if (l != null && cardRule(l.text, l.box, n) != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Declare a preview from ascending frames. {@code creditsStart} is the text credits
     * start (NaN when none); {@code runEnd} the end of the credits text run over
     * non-card frames (NaN when none); {@code eof} the file duration (segment end).
     * Guards: card after the run end (or in the last 240 s without credits), never
     * before the credits start, start (= first card - pad) at or after 85% of runtime,
     * range at most 120 s. A post-credits story scene has no card and yields null.
     */
    public static Pred decide(List<Frame> frames, double creditsStart, double runEnd,
                              double eof) {
        if (frames == null || frames.isEmpty() || !(eof > 0)) {
            return null;
        }
        double zoneStart = zoneStart(creditsStart, runEnd, eof);
        boolean haveCredits = Double.isFinite(creditsStart);
        Frame first = null;
        String firstRule = null;
        String firstText = null;
        for (Frame f : frames) {
            if (f == null || !(f.t > zoneStart)) {
                continue;
            }
            if (haveCredits && !(f.t > creditsStart)) {
                continue;
            }
            int n = 0;
            for (Line l : f.lines) {
                if (l != null && l.text != null && !l.text.trim().isEmpty()) {
                    n++;
                }
            }
            for (Line l : f.lines) {
                if (l == null) {
                    continue;
                }
                String r = cardRule(l.text, l.box, n);
                if (r != null) {
                    first = f;
                    firstRule = r;
                    firstText = l.text.trim();
                    break;
                }
            }
            if (first != null) {
                break;
            }
        }
        if (first == null) {
            return null;
        }
        double start = first.t - PAD_SEC;
        if (!(start >= MIN_START_FRAC * eof)) {
            return null;
        }
        if (!(eof - start <= MAX_LEN_SEC)) {
            return null;
        }
        if (!(start < eof)) {
            return null;
        }
        return new Pred(start, eof, firstRule, firstText == null ? "" : firstText);
    }

    private static double zoneStart(double creditsStart, double runEnd, double eof) {
        if (!Double.isFinite(creditsStart)) {
            return eof - LAST_NO_CREDITS_SEC;
        }
        return Double.isFinite(runEnd) ? runEnd : creditsStart;
    }

    /** Frames and characters per frame the scan's one diagnostic line may quote. */
    static final int SEEN_FRAMES = 6;
    static final int SEEN_CHARS = 80;
    private static final String[] NEAR_WORDS = {"次回", "予告", "预告", "next", "preview", "continued"};
    private static final java.util.regex.Pattern ADDRESS = java.util.regex.Pattern.compile(
            "(?i)(?:https?:|www[.,])\\S*|\\S+\\.(?:com|net|org|tv|io|me|to|cc|co|cn|jp|kr|xyz|mkv|mp4|avi)\\b\\S*");

    /** String.join is missing below Android 8. */
    private static String join(String sep, Iterable<String> parts) {
        StringBuilder b = new StringBuilder();
        for (String part : parts) {
            b.append(b.length() == 0 ? "" : sep).append(part);
        }
        return b.toString();
    }

    /**
     * What a finished scan logs, because nothing else keeps what the recogniser read: the
     * rule's answer and why, and up to {@link #SEEN_FRAMES} frames of the last
     * {@link #LAST_NO_CREDITS_SEC} s (card lines first, then near words, then the largest
     * text). On-screen text only; web addresses and file names are masked. Decides nothing.
     */
    static String report(List<Frame> frames, double creditsStart, double runEnd, double eof) {
        Pred p = decide(frames, creditsStart, runEnd, eof);
        double zoneStart = zoneStart(creditsStart, runEnd, eof);
        int tail = 0, boxed = 0, read = 0;
        boolean card = false, near = false;
        Frame inZone = null;
        final List<double[]> order = new ArrayList<double[]>(); // rank, -height, t, index
        List<String> quotes = new ArrayList<String>();
        List<Frame> quoted = new ArrayList<Frame>();
        for (Frame f : frames) {
            boolean isCard = isCardFrame(f);
            card |= isCard;
            if (isCard && inZone == null && f.t > zoneStart
                    && !(Double.isFinite(creditsStart) && f.t <= creditsStart)) {
                inZone = f;
            }
            if (!(f.t > eof - LAST_NO_CREDITS_SEC)) {
                continue;
            }
            tail++;
            if (f.boxes > 0) {
                boxed++;
            }
            if (f.lines.isEmpty()) {
                continue;
            }
            read++;
            List<Line> tallest = new ArrayList<Line>(f.lines);
            java.util.Collections.sort(tallest, (a, b) -> Double.compare(b.box.y1 - b.box.y0, a.box.y1 - a.box.y0));
            java.util.Set<String> parts = new java.util.LinkedHashSet<String>();
            boolean isNear = false;
            for (Line l : tallest) {
                String n = normalize(l.text);
                for (String w : NEAR_WORDS) {
                    isNear |= n.contains(w);
                }
                parts.add(ADDRESS.matcher(l.text.replaceAll("\\p{Cntrl}", " "))
                        .replaceAll("<masked>").replace('"', '\'').replace('|', '/'));
            }
            near |= isNear;
            String q = join("|", parts);
            if (q.codePointCount(0, q.length()) > SEEN_CHARS) {
                q = q.substring(0, q.offsetByCodePoints(0, SEEN_CHARS));
            }
            int rank = isCard ? 0 : isNear ? 1 : 2;
            double height = rank < 2 ? 0 : tallest.get(0).box.y1 - tallest.get(0).box.y0;
            order.add(new double[]{rank, -height, f.t, quotes.size()});
            quotes.add(q);
            quoted.add(f);
        }
        java.util.Collections.sort(order, (a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0])
                : a[1] != b[1] ? Double.compare(a[1], b[1]) : Double.compare(a[2], b[2]));
        java.util.Set<String> taken = new java.util.HashSet<String>();
        java.util.TreeMap<Double, String> seen = new java.util.TreeMap<Double, String>();
        for (double[] o : order) {
            int i = (int) o[3];
            if (seen.size() < SEEN_FRAMES && taken.add(quotes.get(i))) {
                seen.put(o[2], String.format(java.util.Locale.US, "%.1f n=%d \"%s\"",
                        o[2], quoted.get(i).boxes, quotes.get(i)));
            }
        }
        String why;
        if (p != null) {
            why = p.rule;
        } else if (card && inZone == null) {
            why = "wrong-zone";
        } else if (card) {
            why = inZone.t - PAD_SEC < MIN_START_FRAC * eof ? "before-85pct" : "over-120s";
        } else if (read == 0) {
            why = boxed == 0 ? "no-text-boxes" : "text-not-read";
        } else {
            why = near ? "line-refused" : "no-keyword";
        }
        return String.format(java.util.Locale.US,
                "start=%s why=%s zone=%.3f eof=%.3f frames=%d boxed=%d read=%d seen=[%s]",
                p == null ? "none" : String.format(java.util.Locale.US, "%.3f", p.start), why,
                zoneStart, eof, tail, boxed, read, join("; ", seen.values()));
    }

    /** First 12 chars (by code point) for the log line. */
    public static String logText(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim();
        int n = t.codePointCount(0, t.length());
        if (n <= 12) {
            return t;
        }
        return t.substring(0, t.offsetByCodePoints(0, 12));
    }
}
