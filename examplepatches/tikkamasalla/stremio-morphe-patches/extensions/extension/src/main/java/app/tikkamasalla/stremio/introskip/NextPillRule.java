package app.tikkamasalla.stremio.introskip;

import java.util.Locale;

/**
 * Pure timing and observability rules for Stremio's "Next Episode" pill (no Android classes).
 *
 * <p>Timing contract:
 * <ul>
 *   <li>Outer window: last {@value #WINDOW_S} s before metadata duration (down to
 *       {@code -}{@value #OVERRUN_MAX_S} s on timer overrun), matching stock mod behavior when no
 *       credits segment is known.</li>
 *   <li>Pre-credits hold (zero story cut): when Intro Skip is on and a known credits segment starts
 *       later in the file ({@code pos < creditsStart < duration - 1.5 s}), the pill is held (and
 *       hidden if already shown) until playback reaches {@code creditsStart}. It never appears over
 *       known pre-credits story or swaps abruptly to "Skip credits" seconds later.</li>
 *   <li>Every shown or held decision carries an explicit machine-readable timing source
 *       ({@code why} and optional credits {@code source}/bounds) so logs and {@code PlaybackDiary}
 *       unambiguously distinguish our pill (and what timed it) from stock Stremio's own popup.</li>
 * </ul>
 */
public final class NextPillRule {
    public static final double WINDOW_S = 90.0;
    public static final double OVERRUN_MAX_S = 300.0;
    public static final double OVERRUN_AUTO_S = 2.0;
    public static final long OVERRUN_MIN_DUR_MS = 300000L;
    public static final double OVERRUN_MIN_POS_S = 300.0;
    public static final int OVERRUN_MIN_TICKS = 5;
    public static final double CREDITS_EOF_MARGIN_S = 1.5;

    /**
     * Index of the credits segment relevant to Next Episode timing.
     *
     * <p>General rule: the active segment ( {@code start <= pos < end}) wins; else the earliest
     * upcoming segment; else the most recent finished past segment. Entries that are not credits,
     * have a non-positive start, have {@code end <= start}, or are degenerate (starting inside the
     * final {@value #CREDITS_EOF_MARGIN_S} s) are ignored. Returns -1 when nothing qualifies.
     *
     * @param starts    parallel start times (any order)
     * @param ends      parallel end times
     * @param isCredits parallel credits flags
     */
    public static int selectCreditsIndex(double pos, double durationSec,
            double[] starts, double[] ends, boolean[] isCredits) {
        if (starts == null || ends == null || isCredits == null) return -1;
        int n = Math.min(starts.length, Math.min(ends.length, isCredits.length));
        int active = -1, upcoming = -1, past = -1;
        for (int i = 0; i < n; i++) {
            if (!isCredits[i]) continue;
            double s = starts[i], e = ends[i];
            if (!Double.isFinite(s) || !Double.isFinite(e)) continue;
            if (e <= s || s <= 0.0) continue;
            if (s <= pos && pos < e) {
                if (active < 0 || s < starts[active]) active = i;
            } else if (s > pos && s < durationSec - CREDITS_EOF_MARGIN_S) {
                if (upcoming < 0 || s < starts[upcoming]) upcoming = i;
            } else if (e <= pos) {
                if (past < 0 || s > starts[past]) past = i;
            }
        }
        if (active >= 0) return active;
        if (upcoming >= 0) return upcoming;
        return past;
    }

    /**
     * Whether this poll tick is inside the Next Episode window and therefore allowed to do the
     * pre-decision lookups (next-video reflection, chapter/post-credit scans, prefs reads, credits
     * selection). Mirrors the guards in {@link #decide}: outside the outer window, or on an
     * overrun-guarded tick (negative remaining with a short file, low position, or few steady
     * ticks), there is nothing to look up because {@code decide} keeps the pill off.
     */
    public static boolean inNextPillWindow(boolean noticeActive, boolean movie,
            boolean playWhenReady, long durationMs, double pos, int steadyTicks) {
        if (noticeActive || movie || !playWhenReady || durationMs <= 0L) return false;
        if (!Double.isFinite(pos)) return false;
        double remaining = durationMs / 1000.0 - pos;
        if (remaining > WINDOW_S || remaining < -OVERRUN_MAX_S) return false;
        if (remaining < 0.0 && (durationMs < OVERRUN_MIN_DUR_MS || pos < OVERRUN_MIN_POS_S
                || steadyTicks < OVERRUN_MIN_TICKS)) return false;
        return true;
    }

    public static final int HIDE = 0;
    public static final int KEEP_OFF = 1;
    public static final int SHOW = 2;
    public static final int AUTO_ADVANCE = 3;

    private NextPillRule() {
    }

    public static final class Decision {
        public final int action;
        public final String why;
        public final String source;
        public final double creditsStart;
        public final double creditsEnd;

        public Decision(int action, String why, String source, double creditsStart, double creditsEnd) {
            this.action = action;
            this.why = why;
            this.source = source == null ? "" : source;
            this.creditsStart = creditsStart;
            this.creditsEnd = creditsEnd;
        }
    }

    /**
     * Decides whether the "Next Episode" pill should show, hide, stay off, or auto-advance.
     *
     * @param creditsStart start of the relevant credits segment (active/passed if any, else
     *                     earliest upcoming), or {@code Double.NaN} when none exists
     * @param creditsEnd   end of that credits segment, or {@code Double.NaN}
     * @param creditsSource source label of that credits segment, or {@code null}/{@code ""}
     */
    public static Decision decide(
            boolean noticeActive,
            boolean movie,
            boolean playWhenReady,
            double pos,
            long durationMs,
            int steadyTicks,
            boolean eofAutoAdvanced,
            boolean manualMode,
            boolean introSkipEnabled,
            boolean creditsOff,
            int nextState,
            boolean inPostCredits,
            double creditsStart,
            double creditsEnd,
            String creditsSource) {
        if (noticeActive) {
            return new Decision(KEEP_OFF, "notice", "", Double.NaN, Double.NaN);
        }
        if (movie || !playWhenReady || durationMs <= 0L || !Double.isFinite(pos)) {
            return new Decision(HIDE, "inactive", "", Double.NaN, Double.NaN);
        }
        double durationSec = durationMs / 1000.0;
        double remaining = durationSec - pos;
        if (remaining > WINDOW_S || remaining < -OVERRUN_MAX_S) {
            return new Decision(HIDE, "outside-window", "", Double.NaN, Double.NaN);
        }
        if (remaining < 0.0 && (durationMs < OVERRUN_MIN_DUR_MS || pos < OVERRUN_MIN_POS_S
                || steadyTicks < OVERRUN_MIN_TICKS)) {
            return new Decision(KEEP_OFF, "overrun-guard", "", Double.NaN, Double.NaN);
        }
        if (remaining <= -OVERRUN_AUTO_S && !eofAutoAdvanced && !manualMode && introSkipEnabled) {
            return new Decision(AUTO_ADVANCE, "eof-overrun", "", Double.NaN, Double.NaN);
        }
        if (nextState == 0) {
            return new Decision(HIDE, "no-next", "", Double.NaN, Double.NaN);
        }
        if (inPostCredits) {
            return new Decision(HIDE, "post-credits", "", Double.NaN, Double.NaN);
        }

        boolean hasCredits = introSkipEnabled
                && Double.isFinite(creditsStart) && Double.isFinite(creditsEnd)
                && creditsStart > 0.0 && creditsEnd > creditsStart;
        String src = hasCredits && creditsSource != null ? creditsSource : "";

        if (hasCredits && pos < creditsStart && creditsStart < durationSec - CREDITS_EOF_MARGIN_S) {
            return new Decision(HIDE, "before-credits", src, creditsStart, creditsEnd);
        }
        if (remaining < 0.0) {
            return new Decision(SHOW, "eof-overrun",
                    hasCredits && pos >= creditsStart ? src : "",
                    hasCredits && pos >= creditsStart ? creditsStart : Double.NaN,
                    hasCredits && pos >= creditsStart ? creditsEnd : Double.NaN);
        }
        if (hasCredits && pos >= creditsStart) {
            String why = (creditsOff && pos < creditsEnd) ? "credits-off" : "after-credits";
            return new Decision(SHOW, why, src, creditsStart, creditsEnd);
        }
        return new Decision(SHOW, introSkipEnabled ? "90s-tail" : "90s-tail-disabled",
                "", Double.NaN, Double.NaN);
    }

    /** Formats the log line emitted when the "Next Episode" pill is shown. */
    public static String formatShownLog(boolean armed, double pos, double durationSec, Decision d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Button shown: Next episode (OK)");
        sb.append(armed ? " (OK = next)" : " (OK to player)");
        sb.append(" pos=").append(fmt1(pos)).append('s');
        sb.append(" dur=").append(fmt1(durationSec)).append('s');
        sb.append(" rem=").append(fmt1(durationSec - pos)).append('s');
        if (d != null) {
            sb.append(" why=").append(d.why);
            if (!d.source.isEmpty()) {
                sb.append(" src=").append(d.source);
                if (Double.isFinite(d.creditsStart) && Double.isFinite(d.creditsEnd)) {
                    sb.append(" [").append(fmt1(d.creditsStart)).append('-')
                            .append(fmt1(d.creditsEnd)).append("s]");
                }
            }
        }
        return sb.toString();
    }

    /** Formats the once-per-credits log line emitted when the pill is held before known credits. */
    public static String formatHeldLog(double pos, double durationSec, Decision d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Next episode pill held until credits ");
        sb.append(d != null && Double.isFinite(d.creditsStart) ? fmt1(d.creditsStart) : "?");
        sb.append("s (pos=").append(fmt1(pos)).append("s, dur=").append(fmt1(durationSec))
                .append("s, rem=").append(fmt1(durationSec - pos)).append('s');
        if (d != null && !d.source.isEmpty()) {
            sb.append(", src=").append(d.source);
        }
        sb.append(')');
        return sb.toString();
    }

    private static String fmt1(double v) {
        return Double.isFinite(v) ? String.format(Locale.US, "%.1f", v) : "?";
    }
}
