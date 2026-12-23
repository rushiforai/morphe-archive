package app.tikkamasalla.stremio.introskip;

/** Pure (no Android, no IO): TheIntroDB different-cut check for bounded spans.
 * Both lengths are seconds; unknown (<= 0) on either side never flags. */
public final class DbCutCheck {
    private DbCutCheck() {
    }

    static boolean differentCut(double groupDurationSec, double episodeLengthSec,
                                double toleranceSec) {
        if (groupDurationSec <= 0.0 || episodeLengthSec <= 0.0) return false;
        return Math.abs(groupDurationSec - episodeLengthSec) > toleranceSec;
    }

    /** True while the file length is not yet known but the entry carries its
     * cut's length (group duration): not yet verified = button only until the
     * length arrives. Pure (no Android, no IO). */
    static boolean unverifiedCut(double groupDurationSec, double episodeLengthSec) {
        return groupDurationSec > 0.0 && episodeLengthSec <= 0.0;
    }
}
