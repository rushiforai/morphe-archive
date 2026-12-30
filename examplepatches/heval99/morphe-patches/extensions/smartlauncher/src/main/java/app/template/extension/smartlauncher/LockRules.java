package app.template.extension.smartlauncher;

/** The decisions of {@link HomeLock}, without Android. */
final class LockRules {
    /** The choices of "Lock editing again after"; LockHomeEditingPatch.kt registers the same ones. */
    static final int[] MINUTES = {1, 5, 15, 30};

    private LockRules() {
    }

    /**
     * Whether a new process locks at once: the screen may have turned off while no process was there to hear it. Only when
     * the old process was left while its screens were away, so a crash or restart in the middle of editing does not lock.
     */
    static boolean lockAtStart(boolean unlocked, boolean away) {
        return unlocked && away;
    }

    /**
     * Milliseconds until editing locks again, 0 when the time is over. Times are {@code elapsedRealtime}, which starts
     * again at a reboot: another boot, or a clock behind the start, counts as over.
     */
    static long left(long limit, long since, int sinceBoot, long now, int boot) {
        if (sinceBoot != boot || now < since) return 0;
        return Math.max(0, limit - (now - since));
    }
}
