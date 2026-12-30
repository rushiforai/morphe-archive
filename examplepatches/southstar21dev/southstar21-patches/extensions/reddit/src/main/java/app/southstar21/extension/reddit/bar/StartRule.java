package app.southstar21.extension.reddit.bar;

/**
 * Whether a start may have our bar, from how the ones before it ended. After a crash with our bar on, the
 * next start has Reddit's own. After a second one, without a good while in between, it stays Reddit's
 * until the user turns ours on again.
 */
final class StartRule {
    static final int MOST_CRASHES = 2;

    /** Crashes with our bar on since it last ran well. */
    final int crashes;
    final boolean allowed;

    private StartRule(int crashes, boolean allowed) {
        this.crashes = crashes;
        this.allowed = allowed;
    }

    /**
     * @param crashes  as the last start left them
     * @param diedWithBar whether the last run with our bar crashed; told once per run
     */
    static StartRule after(int crashes, boolean diedWithBar) {
        int now = diedWithBar ? crashes + 1 : crashes;
        return new StartRule(now, !diedWithBar && now < MOST_CRASHES);
    }

    boolean staysOff() {
        return crashes >= MOST_CRASHES;
    }
}
