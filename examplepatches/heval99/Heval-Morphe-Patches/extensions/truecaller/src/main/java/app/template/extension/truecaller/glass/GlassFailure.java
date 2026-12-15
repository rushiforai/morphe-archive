package app.template.extension.truecaller.glass;

/**
 * The glass bar's failed state. The first failure switches the bar to a plain pass-through
 * FrameLayout for good and is the only one reported. Plain Java, so a JVM unit test can check it.
 */
final class GlassFailure {
    private boolean failed;

    /** Marks the bar failed; true only for the first failure (the one to report). */
    boolean fail() {
        if (this.failed) return false;
        this.failed = true;
        return true;
    }

    /** True once failed: every override then only calls the FrameLayout (stock) implementation. */
    boolean isFailed() {
        return this.failed;
    }
}
