package app.southstar21.extension.x.navbar;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.ApplicationExitInfo;

import org.junit.Test;

public class LastRunTest {
    private static final int SEEN = RunningAppProcessInfo.IMPORTANCE_FOREGROUND, CACHED = RunningAppProcessInfo.IMPORTANCE_CACHED;

    @Test
    public void crashesCount() {
        for (int reason : new int[]{ApplicationExitInfo.REASON_CRASH, ApplicationExitInfo.REASON_CRASH_NATIVE,
                ApplicationExitInfo.REASON_ANR, ApplicationExitInfo.REASON_EXIT_SELF, LastRun.UNKNOWN}) {
            assertTrue("reason " + reason, LastRun.isCrash(reason, SEEN, 10));
            assertTrue("reason " + reason, LastRun.isCrash(reason, CACHED, 10));
        }
    }

    @Test
    public void beingClosedDoesnt() {
        for (int reason : new int[]{ApplicationExitInfo.REASON_LOW_MEMORY, ApplicationExitInfo.REASON_USER_REQUESTED,
                ApplicationExitInfo.REASON_USER_STOPPED, ApplicationExitInfo.REASON_OTHER, 14, 15, 16}) {
            assertFalse("reason " + reason, LastRun.isCrash(reason, SEEN, 10));
        }
    }

    @Test
    public void aSignalCountsOnlyInSight() {
        assertTrue(LastRun.isCrash(ApplicationExitInfo.REASON_SIGNALED, SEEN, 9));
        assertFalse(LastRun.isCrash(ApplicationExitInfo.REASON_SIGNALED, CACHED, 9));
    }

    @Test
    public void ourOwnRestartDoesnt() {
        assertFalse(LastRun.isCrash(ApplicationExitInfo.REASON_EXIT_SELF, SEEN, 0));
    }

    /** On the JVM the Android version is 0, so this is what a phone before Android 11 gets. */
    @Test
    public void whereAndroidDoesntTellTheCallerDecides() {
        assertFalse(LastRun.crashed(null, 1234, false));
        assertTrue(LastRun.crashed(null, 1234, true));
    }

    @Test
    public void oneCrashCostsOneStartAndTwoStay() {
        assertTrue(LastRun.allows(0, false));
        assertFalse(LastRun.allows(1, true));
        assertTrue(LastRun.allows(1, false));
        assertFalse(LastRun.allows(2, true));
        assertFalse(LastRun.allows(2, false));
    }
}
