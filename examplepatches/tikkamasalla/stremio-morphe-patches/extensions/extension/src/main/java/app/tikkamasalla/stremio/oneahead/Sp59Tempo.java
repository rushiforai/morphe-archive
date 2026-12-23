package app.tikkamasalla.stremio.oneahead;

/**
 * SP-59c: tempo from full-file durations only, clamped to a HARD +-6% owner limit,
 * and only meaningful between two copies of the SAME episode (target vs stand-in).
 * The detector's old runtime ratio read EpisodeFeatures.fileEnd(), which prefers
 * the partially decoded track length (AudioWindowReader trueEndSec) over the
 * container duration: a 43.4 s stand-in track against a 2788 s target logged
 * tempo=-98.4%. Real speed differences between releases are PAL/NTSC class
 * (25 vs 23.976 = 4.27%, 25 vs 24 = 4.17%), so a correction applies only inside
 * 6.0%; anything larger, or a duration under half / over double the other
 * (wrong file, partial read, bogus header), is treated as 0 and logged. Pure.
 * A target vs a DIFFERENT episode (reference) is never a tempo: its length ratio
 * is a plain comparison, never clamped here and never a rescale factor.
 */
public final class Sp59Tempo {
    /** A tempo correction applies only inside this |tempo| (PAL/NTSC and similar). Owner hard cap: 6%. */
    public static final double MAX_APPLY_PCT = 6.0;
    /** A duration outside this share of the other is implausible: ignored for tempo. */
    public static final double MIN_RATIO = 0.5, MAX_RATIO = 2.0;

    private Sp59Tempo() {}

    /** One tempo verdict: the measured ratio, the applied correction, its source and what happened. */
    public static final class Decision {
        public final double rawPct, usedPct;
        public final String src, action;
        Decision(double rawPct, double usedPct, String src, String action) {
            this.rawPct = rawPct; this.usedPct = usedPct; this.src = src; this.action = action;
        }
        /** The SP-59 evidence line (no URL, id or show name). */
        public String line() {
            return "sp59 tempo raw=" + fmt(rawPct) + " used=" + fmt(usedPct)
                    + " src=" + src + " action=" + action;
        }
    }

    static String fmt(double v) {
        return String.format(java.util.Locale.US, "%+.1f%%", v);
    }

    /** True for a full-file duration source (container header, player, listed row); never a partial track read. */
    public static boolean fullFile(String src) {
        return "header".equals(src) || "player".equals(src) || "row".equals(src);
    }

    static String normSrc(String s) {
        s = s == null ? "" : s.trim();
        return fullFile(s) || "track".equals(s) ? s : "";
    }

    static boolean usable(double d) {
        return d > 0 && Double.isFinite(d);
    }

    /**
     * Tempo of ref against target in percent. Both durations must be full-file values
     * (container/player duration, never a partially decoded track length): a partial
     * or unknown side is ignored for tempo. The src names the reference provenance
     * when the pair is computable, else the offending side's source. Pure.
     */
    public static Decision decide(double targetDur, String targetSrc, double refDur, String refSrc) {
        String t = normSrc(targetSrc), r = normSrc(refSrc);
        if ("track".equals(t) || "track".equals(r))
            return new Decision(0, 0, "track", "clamp:partial-track");
        if (!fullFile(t) || !fullFile(r) || !usable(targetDur) || !usable(refDur)) {
            String bad = !fullFile(t) || !usable(targetDur) ? t : r;
            return new Decision(0, 0, bad.isEmpty() ? "header" : bad, "clamp:unknown-duration");
        }
        double raw = 100.0 * (refDur - targetDur) / targetDur;
        double ratio = refDur / targetDur;
        if (!(ratio >= MIN_RATIO && ratio <= MAX_RATIO)) return new Decision(raw, 0, r, "clamp:implausible");
        if (Math.abs(raw) > MAX_APPLY_PCT) return new Decision(raw, 0, r, "clamp:over-6pct");
        return new Decision(raw, raw, r, "apply");
    }

    /**
     * SP-59c owner guard: the only gate any audio resample/rescale factor may pass.
     * True when finite and within +-6% of 1.0 (single-sourced from MAX_APPLY_PCT).
     * The theme matcher's fixed 0.95904 (|1-0.95904| = 4.1%) is whitelisted by passing it.
     * Any new rescale path must validate through here. Pure.
     */
    public static boolean rescaleOk(double factor) {
        return Double.isFinite(factor) && Math.abs(factor - 1.0) * 100.0 <= MAX_APPLY_PCT + 1e-9;
    }
}
