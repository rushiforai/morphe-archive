/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.tabs;

/** Stands in for Threads' badges around {@link ActivityBadge}, for tests outside its package. */
public final class ActivityBadgeForTests {
    /** Threads' one "no badge" object. */
    static final Object NONE = new Object();
    /** A red dot. */
    static final Object DOT = new Object();

    private ActivityBadgeForTests() {
    }

    /** Whether a dot Threads would draw on the Activity tab is taken off. */
    public static boolean hidesTheActivityDot() {
        return ActivityBadge.decide(ActivityBadge.ACTIVITY_TAB, NONE, DOT) == NONE;
    }
}
