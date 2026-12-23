package app.tikkamasalla.stremio.oneahead;

/** SP-33: cheap interior confirmation of a theme found on a stand-in (8 s inside the song). */
public final class OneAheadThemeConfirm {
    public static final double CONFIRM_LEN_SEC = 8.0;
    public static final double CONFIRM_MIN_SEC = 6.0;
    public static final double INSET_CAP_SEC = 15.0;
    public static final double SEARCH_S = 15.0;
    public static final double PEAK_MIN = 0.5;
    public static final double SHIFT_MAX_S = SEARCH_S + 0.5;

    private OneAheadThemeConfirm() {
    }

    /** Window [start+min(15,len/3), +8 s] inside [start,end), null when <6 s fits. Never throws. */
    public static double[] confirmWindow(double introStart, double introEnd) {
        try {
            if (!(introStart >= 0) || !(introEnd > introStart)) return null;
            double inset = Math.min(INSET_CAP_SEC, (introEnd - introStart) / 3.0);
            if (!(inset >= 0)) return null;
            double from = introStart + inset, to = from + CONFIRM_LEN_SEC;
            if (to > introEnd) {
                to = introEnd;
                from = Math.max(introStart, to - CONFIRM_LEN_SEC);
            }
            if (to - from < CONFIRM_MIN_SEC - 1e-9) return null;
            from = Math.round(from * 10.0) / 10.0;
            to = Math.round(to * 10.0) / 10.0;
            if (to - from < CONFIRM_MIN_SEC - 1e-9) return null;
            return new double[]{from, to};
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** Priced bytes of the window on the target (size/duration rate), -1 when unknown. */
    public static long estimateBytes(OneAheadPlanner.FileRef target, double from, double to) {
        try {
            if (target == null || target.fileSize <= 0 || !(target.durationSec > 0) || !(to > from)) return -1;
            double bytes = (double) target.fileSize / target.durationSec * (to - from);
            if (!(bytes > 0) || bytes >= (double) Long.MAX_VALUE) return -1;
            return (long) bytes;
        } catch (RuntimeException bad) {
            return -1;
        }
    }

    public static final class Lock {
        public final boolean ok;
        public final double offset, peak;

        Lock(boolean ok, double offset, double peak) {
            this.ok = ok;
            this.offset = offset;
            this.peak = peak;
        }
    }

    /** Same path as {@link OneAheadProxy#alignOne} with a +-15 s shift gate. Never throws. */
    public static Lock alignConfirm(Correlator c, float[] tWin, double tStart,
                                    float[] pSearch, double pSearchStart) {
        try {
            if (c == null || tWin == null || pSearch == null) return new Lock(false, 0, 0);
            if (tWin.length < 6 * Track.SR || pSearch.length <= tWin.length) return new Lock(false, 0, 0);
            Correlator.Lag[] lags = c.topLags(c.spec(Track.build(0, tWin, 32), null),
                    c.spec(Track.build(0, pSearch, 32), null), 3,
                    (int) Math.min(Correlator.MIN_OVERLAP, 0.7 * tWin.length));
            if (lags.length == 0 || lags[0].peak < PEAK_MIN) return new Lock(false, 0, 0);
            if (lags.length > 1 && lags[1].peak >= 0.85 * lags[0].peak) return new Lock(false, 0, 0);
            double shift = (tStart - pSearchStart) + lags[0].lag / (double) Track.SR;
            if (shift < -SHIFT_MAX_S || shift > SHIFT_MAX_S) return new Lock(false, 0, 0);
            return new Lock(true, shift, lags[0].peak);
        } catch (RuntimeException bad) {
            return new Lock(false, 0, 0);
        }
    }

    /** Target 8 s at winFrom vs stand-in [winFrom-15, winTo+15]: offset or NaN. Never throws. */
    static double confirmOffset(Correlator c, Track standInHead, double winFrom, double winTo,
                                float[] targetWin) {
        try {
            if (c == null || standInHead == null || targetWin == null) return Double.NaN;
            double wantFrom = Math.max(0.0, winFrom - SEARCH_S);
            double wantTo = winTo + SEARCH_S;
            if (standInHead.offset > wantFrom + 0.5 || standInHead.end() < wantTo - 0.5) return Double.NaN;
            double ctxFrom = Math.max(standInHead.offset, winFrom - SEARCH_S);
            double ctxTo = Math.min(standInHead.end(), winTo + SEARCH_S);
            if (ctxTo - ctxFrom < (winTo - winFrom) + 1.0) return Double.NaN;
            float[] pSearch = OneAheadProxy.slice(standInHead, ctxFrom, ctxTo - ctxFrom);
            if (pSearch == null) return Double.NaN;
            Lock l = alignConfirm(c, targetWin, winFrom, pSearch, ctxFrom);
            return l.ok ? l.offset : Double.NaN;
        } catch (RuntimeException bad) {
            return Double.NaN;
        }
    }
}
