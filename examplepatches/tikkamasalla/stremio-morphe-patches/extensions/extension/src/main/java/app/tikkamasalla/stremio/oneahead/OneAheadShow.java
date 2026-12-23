package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure display rules for one-ahead results (no Android, no IO): a result becomes
 * segments of source "One-ahead", the lowest source of all. It only
 * fills a type no real source has, it never narrows or merges, and credits keep
 * the usual sanity (40% rule, 600 s cap). The intent form carries times, size
 * and hash only, never a link or token.
 */
public final class OneAheadShow {
    public static final String EXTRA = "tikka.oneahead";
    public static final double DURATION_TOL_S = 2.0;
    /** VIMU-1: results found while the external player runs: this broadcast carries {@link #EXTRA} and the launch id. */
    public static final String PUSH_ACTION = "tikka.oneahead.push", LAUNCH_ID = "tikka.launch_id";

    private OneAheadShow() {}

    /** One display segment: label "OP" or "credits", seconds. */
    public static final class Seg {
        public final String label;
        public final double start, end;
        public final String source;
        /** Audio references that agreed (0 when unknown); silence edge at the start. */
        public final int refCount;
        public final boolean startTrough;
        /** SP-261b: true on early head-only stores until the job's final store replaces/clears it. */
        public final boolean provisional;
        /** False: shown, never skipped by itself (credits read from the picture without a roll: TextResult.autoOk / rollAuto). */
        public final boolean auto;
        public Seg(String label, double start, double end) {
            this(label, start, end, OneAheadResult.SOURCE, 0, false, false);
        }
        public Seg(String label, double start, double end, String source) {
            this(label, start, end, source, 0, false, false);
        }
        public Seg(String label, double start, double end, String source, int refCount,
                   boolean startTrough) {
            this(label, start, end, source, refCount, startTrough, false);
        }
        public Seg(String label, double start, double end, String source, int refCount,
                   boolean startTrough, boolean provisional) {
            this(label, start, end, source, refCount, startTrough, provisional, true);
        }
        public Seg(String label, double start, double end, String source, int refCount,
                   boolean startTrough, boolean provisional, boolean auto) {
            this.auto = auto;
            this.label = label; this.start = start; this.end = end; this.source = source;
            this.refCount = refCount; this.startTrough = startTrough; this.provisional = provisional;
        }
    }

    public static boolean isOneAhead(String source) {
        return source != null && (source.startsWith(OneAheadResult.SOURCE) || source.equals(OneAheadResult.BORROWED)
                || OneAheadResult.TEXT.equals(source) || ListenerSource.SOURCE.equals(source));
    }

    /** Detector types to display labels; anything else is not shown. */
    public static List<Seg> fromResult(OneAheadResult r) {
        List<Seg> out = new ArrayList<>();
        if (r == null) return out;
        for (OneAheadResult.Segment s : r.segments) {
            if ("intro".equals(s.type)) out.add(new Seg("OP", s.start, s.end, s.source,
                    s.refCount, s.startTrough, s.provisional));
            else if ("credits".equals(s.type)) out.add(new Seg("credits", s.start, s.end, s.source,
                    s.refCount, s.startTrough, s.provisional));
        }
        return out;
    }

    /** The credits/intro sanity every source gets (600 s cap, OP 60%, credits 40%). */
    public static boolean sane(Seg s, double runtimeSec) {
        if (s == null || !Double.isFinite(s.start) || !Double.isFinite(s.end)
                || s.start < 0 || s.end <= s.start || s.end - s.start > 600.0) return false;
        if (runtimeSec > 0) {
            if ("OP".equals(s.label) && s.start > runtimeSec * 0.60) return false;
            if ("credits".equals(s.label) && s.start < runtimeSec * 0.40) return false;
        }
        return true;
    }

    /** Only types no real source has; a real source for the type wins in any order. */
    public static List<Seg> selectLowest(Set<String> realLabels, List<Seg> cands, double runtimeSec) {
        List<Seg> out = new ArrayList<>();
        if (cands == null) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Seg s : cands) {
            if (realLabels != null && realLabels.contains(s.label)) continue;
            if (!seen.add(s.label)) continue; // one shown segment per type
            if (!sane(s, runtimeSec)) continue;
            out.add(s);
        }
        return out;
    }

    /** Every real source has answered (or given up); only then may One-ahead fill a type. */
    public static boolean lookupsDone(boolean onlineDone, boolean chaptersSettled) {
        return onlineDone && chaptersSettled;
    }

    /**
     * SP-78e: the owner's box-alone test mode is any mode that keeps chapter and database
     * segments out (TestSources): the box-alone segment then fills at once, chapters and
     * databases still run and log but never delay it. Pure (no Android, no IO).
     */
    public static boolean sp78eBoxAloneTest(boolean withholdsChapters, boolean withholdsDatabases) {
        return withholdsChapters && withholdsDatabases;
    }

    /** What One-ahead shows right now: nothing until the real lookups finish, then only missing types. */
    public static List<Seg> fill(Set<String> realLabels, List<Seg> cands, double runtimeSec, boolean lookupsDone) {
        return lookupsDone ? selectLowest(realLabels, cands, runtimeSec) : new ArrayList<Seg>();
    }

    /**
     * VIMU-1: {@link #fill} for ranges verified for the very file that plays: the opening fills at once, credits wait
     * for the lookups (the internal player's IntroSkipBridge.oneAheadMayFill).
     */
    public static List<Seg> fillVerified(Set<String> realLabels, List<Seg> cands, double runtimeSec, boolean lookupsDone) {
        if (lookupsDone || cands == null) return selectLowest(realLabels, cands, runtimeSec);
        List<Seg> openings = new ArrayList<>();
        for (Seg s : cands) if ("OP".equals(s.label)) openings.add(s);
        return selectLowest(realLabels, openings, runtimeSec);
    }

    /** VIMU-1: an empty hand-off that only follows the file (see {@link Handoff#stillThisFile}). */
    public static Handoff fileFollower() {
        return new Handoff(1L, 1L, 1.0, new ArrayList<Seg>());
    }

    /** The same hand-off with no range left: what was handed over before is taken back. */
    public static String withoutRanges(String encoded) {
        String ranges = rangesOf(encoded);
        return "none".equals(ranges) ? encoded : encoded.substring(0, encoded.length() - ranges.length() - 1);
    }

    /** The ranges of a hand-off text for a log line ("OP,3.593,49.857;credits,..."); "none" without any. */
    public static String rangesOf(String encoded) {
        String[] p = encoded == null ? new String[0] : encoded.split(";", 5);
        return p.length < 5 ? "none" : p[4];
    }

    /** The detector credits with the text-scan start merged (rules 1-6 in EdgeMerge). */
    public static final class TextMerged {
        /** Detector segs with the audio credits range replaced by the merged one (a copy). */
        public final List<Seg> segs;
        /** Agree/disagree log word, or null when silent or unchanged. */
        public final String log;

        TextMerged(List<Seg> segs, String log) {
            this.segs = segs;
            this.log = log;
        }
    }

    /**
     * Splices the merged CREDITS START into a detector seg list (hand-off encode side):
     * the strict-detector credits range and the text start become one range (kept audio
     * source, or the text source when the detector has none); borrowed chapters are left
     * alone. Pure: no Android, no IO. Returns the input list unchanged when there is
     * nothing to merge (rule 5) or the merge is a silent no-op (rule 1).
     */
    public static TextMerged withTextCredits(List<Seg> segs, double textStart, boolean hasText,
                                             String textRule, double durationSec) {
        return withTextCredits(segs, textStart, hasText, textRule, Double.NaN, durationSec);
    }

    /**
     * Same with the guard's credits end: it caps the merged end (stinger-safe), so a
     * pre-stinger text span never stretches a weak post-credits audio match across the
     * stinger. NaN keeps today's end. Pure: no Android, no IO.
     */
    public static TextMerged withTextCredits(List<Seg> segs, double textStart, boolean hasText,
                                             String textRule, double textEnd, double durationSec) {
        return withTextCredits(segs, textStart, hasText, textRule, textEnd, Double.NaN, Double.NaN, durationSec);
    }

    /** CR-28: the same with the last run of names seen on the frames, the only text end that may lengthen a range. */
    public static TextMerged withTextCredits(List<Seg> segs, double textStart, boolean hasText, String textRule,
                                             double textEnd, double namesFrom, double namesEnd, double durationSec) {
        List<Seg> in = segs == null ? new ArrayList<Seg>() : segs;
        Seg audio = null;
        for (Seg s : in) {
            if ("credits".equals(s.label) && OneAheadResult.SOURCE.equals(s.source)) {
                audio = s;
                break;
            }
        }
        EdgeMerge.CreditsStart m = EdgeMerge.mergeCreditsStart(
                audio == null ? 0 : audio.start, audio == null ? 0 : audio.end, audio != null,
                audio == null ? 0 : audio.refCount, audio != null && audio.startTrough,
                textStart, hasText, textRule, textEnd, namesFrom, namesEnd, durationSec);
        if (m == null) {
            boolean teOk = hasText && Double.isFinite(textEnd) && textEnd > textStart;
            boolean crossesStory = audio != null && hasText
                    && (textStart > audio.start + EdgeMerge.CREDITS_AGREE_S
                        || (teOk && audio.start <= textEnd + EdgeMerge.CREDITS_AGREE_S
                            && audio.end > textEnd - 1.0));
            if (!crossesStory) return new TextMerged(in, null);
            List<Seg> out = new ArrayList<Seg>();
            for (Seg s : in) if (s != audio) out.add(s);
            if (teOk && textEnd - textStart >= 5.0
                    && (!(durationSec > 0) || textEnd < durationSec - 1.0)) {
                out.add(new Seg("credits", textStart, textEnd, OneAheadResult.TEXT));
            }
            return new TextMerged(out, null);
        }
        if (audio != null && !hasText) return new TextMerged(in, null); // rule 1: identical
        List<Seg> out = new ArrayList<Seg>();
        for (Seg s : in) {
            if (s != audio) out.add(s);
        }
        out.add(new Seg("credits", m.start, m.end,
                audio != null ? audio.source : OneAheadResult.TEXT));
        return new TextMerged(out, m.log);
    }

    /** Vimu drops the hand-off when the real duration moved more than 2 s. */
    public static boolean durationOk(double expectedSec, double realSec) {
        return expectedSec > 0 && realSec > 0 && Math.abs(expectedSec - realSec) <= DURATION_TOL_S;
    }

    /**
     * "1;size;hashHex;durSec;OP,start,end;credits,start,end" — times, size, hash only. A range may end in ",source tag"
     * and that in ",m" (not automatic) and / or "v" (provisional).
     */
    public static String encode(long size, long hash, double durSec, List<Seg> segs) {
        StringBuilder b = new StringBuilder("1;");
        b.append(size).append(';').append(Long.toHexString(hash)).append(';')
                .append(String.format(Locale.US, "%.3f", durSec));
        if (segs != null) for (Seg s : segs) {
            b.append(';').append(s.label).append(',')
                    .append(String.format(Locale.US, "%.3f", s.start)).append(',')
                    .append(String.format(Locale.US, "%.3f", s.end));
            boolean marked = !s.auto || s.provisional;
            if (OneAheadResult.BORROWED.equals(s.source)) b.append(",b");
            else if (OneAheadResult.THEME.equals(s.source)) b.append(",t");
            else if (OneAheadResult.TEXT.equals(s.source)) b.append(",x");
            else if (ListenerSource.SOURCE.equals(s.source)) b.append(",l");
            else if (PrefixMatcher.SOURCE.equals(s.source)) b.append(",p");
            else if (marked) b.append(',');
            if (marked) b.append(',').append(s.auto ? "" : "m").append(s.provisional ? "v" : "");
        }
        return b.toString();
    }

    /** Parsed hand-off, or null when malformed. */
    public static final class Handoff {
        public final long size, hash;
        public final double durSec;
        public final List<Seg> segs;
        private int boundGen = -1, lastPosMs;
        private boolean bound, dead;
        Handoff(long size, long hash, double durSec, List<Seg> segs) {
            this.size = size; this.hash = hash; this.durSec = durSec; this.segs = segs;
        }

        /**
         * True while the player is still on the file this hand-off was launched with. It binds to
         * the media generation of its first tick and dies for good on any change; Vimu cannot read
         * size or hash, and an equal duration proves nothing (episodes can match within 0.5 s). A
         * jump back to the start also kills it: a next file the player did not report, or a restart,
         * and losing a button on a restart costs nothing.
         */
        public boolean stillThisFile(int mediaGen, int posMs, int durationMs) {
            if (dead) return false;
            if (!bound) { bound = true; boundGen = mediaGen; }
            if (mediaGen != boundGen) dead = true;
            if (durationMs <= 0) return !dead; // a file still loading must not hide the jump
            if (lastPosMs > 60_000 && posMs < 15_000) dead = true;
            lastPosMs = posMs;
            return !dead;
        }
    }

    public static Handoff decode(String v) {
        try {
            if (v == null || !v.startsWith("1;")) return null;
            String[] p = v.split(";");
            if (p.length < 4) return null;
            long size = Long.parseLong(p[1]);
            long hash = Long.parseUnsignedLong(p[2], 16);
            double dur = Double.parseDouble(p[3]);
            if (size <= 0 || hash == 0 || !Double.isFinite(dur) || dur <= 0) return null;
            List<Seg> segs = new ArrayList<>();
            for (int i = 4; i < p.length; i++) {
                String[] f = p[i].split(",");
                if (f.length < 3 || f.length > 5 || !("OP".equals(f[0]) || "credits".equals(f[0]))) return null;
                double a = Double.parseDouble(f[1]), b = Double.parseDouble(f[2]);
                if (!Double.isFinite(a) || !Double.isFinite(b) || a < 0 || b <= a) continue;
                String src = OneAheadResult.SOURCE;
                String marks = f.length == 5 ? f[4] : "";
                if (f.length == 5 && !("m".equals(marks) || "v".equals(marks) || "mv".equals(marks))) return null;
                if (f.length >= 4 && !(f.length == 5 && f[3].isEmpty())) {
                    if ("b".equals(f[3])) src = OneAheadResult.BORROWED;
                    else if ("t".equals(f[3])) src = OneAheadResult.THEME;
                    else if ("x".equals(f[3])) src = OneAheadResult.TEXT;
                    else if ("l".equals(f[3])) src = ListenerSource.SOURCE;
                    else if ("p".equals(f[3])) src = PrefixMatcher.SOURCE;
                    else return null; // malformed tag: no segments rather than a wrong source
                }
                segs.add(new Seg(f[0], a, b, src, 0, false, marks.contains("v"), !marks.contains("m")));
            }
            // Empty is a valid finished-empty hand-off (HAS_RESULT with zero ranges),
            // not a missing result: callers distinguish null (no result) from empty.
            return new Handoff(size, hash, dur, segs);
        } catch (RuntimeException bad) { return null; }
    }
}
