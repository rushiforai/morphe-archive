package me.toidicakhia.extension.locket.lock;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LocketBiometricLockTest {
    @Test
    void rotatingWhileLockedDoesNotBypassLock() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        state.onActivityStarted();
        assertTrue(state.shouldLockOnResume(1_000L, 60_000L));
        state.onLockShown();
        state.onUnlocked(2_000L);

        // Background longer than timeout -> must lock
        state.onActivityStopped(3_000L);
        state.onActivityStarted();
        assertTrue(state.shouldLockOnResume(70_000L, 60_000L));
        state.onLockShown();

        // Simulate device rotation while lock screen is visible (50ms stop/start)
        state.onActivityStopped(70_100L);
        state.onActivityStarted();
        assertTrue(state.shouldLockOnResume(70_150L, 60_000L),
                "Rotation while locked must NOT bypass lock");
    }

    @Test
    void inAppActivityTransitionDoesNotFalseLock() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        state.onActivityStarted();
        state.onLockShown();
        state.onUnlocked(1_000L);

        // Activity B starts before Activity A stops (normal Android transition)
        state.onActivityStarted();
        state.onActivityStopped(2_000L);
        // Staying in B for 90s then returning to A must NOT lock
        state.onActivityStarted();
        state.onActivityStopped(92_000L);
        assertFalse(state.shouldLockOnResume(92_050L, 5_000L));
    }

    @Test
    void transientHardwareErrorDoesNotDisableLock() {
        // BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE = 1
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(1, 33));
        // BIOMETRIC_ERROR_NO_BIOMETRICS = 11, BIOMETRIC_ERROR_HW_NOT_PRESENT = 12, NO_DEVICE_CREDENTIAL = 14
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(12, 33));
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(14, 33));
    }

    @Test
    void backgroundWithinTimeoutDoesNotLockAndResetsOnResume() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        state.onActivityStarted();
        state.onLockShown();
        state.onUnlocked(1_000L);

        // Background for 10s with 60s timeout -> must not lock
        state.onActivityStopped(5_000L);
        state.onActivityStarted();
        assertFalse(state.shouldLockOnResume(15_000L, 60_000L));

        // Staying in foreground for 120s must not lock due to stale lastBackgroundAtMs
        assertFalse(state.shouldLockOnResume(135_000L, 60_000L));
    }

    @Test
    void unmatchedStopClampsStartedCountAtZero() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        state.onLockShown();
        state.onUnlocked(1_000L);

        // Stop without prior start (e.g., callbacks registered after onStart)
        state.onActivityStopped(2_000L);
        // Next start brings startedCount to 1, not 0
        state.onActivityStarted();
        assertTrue(state.shouldLockOnResume(10_000L, 5_000L));
    }

    @Test
    void shouldDisableLockOnErrorMatchesApiSemantics() {
        // Permanent hardware absence disables lock on all supported SDKs (28+)
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(12, 28));
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(12, 30));

        // NO_BIOMETRICS (11) disables only on API < 30 (no DEVICE_CREDENTIAL fallback)
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(11, 28));
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(11, 29));
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(11, 30));
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(11, 33));

        // NO_DEVICE_CREDENTIAL (14) disables only on API >= 30
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(14, 29));
        assertTrue(LocketBiometricLock.shouldDisableLockOnError(14, 30));

        // Transient / user-cancel / lockout / security update errors NEVER disable lock
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(1, 28));  // HW_UNAVAILABLE
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(7, 33));  // LOCKOUT
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(9, 33));  // LOCKOUT_PERMANENT
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(10, 33)); // USER_CANCELED
        assertFalse(LocketBiometricLock.shouldDisableLockOnError(15, 33)); // SECURITY_UPDATE_REQUIRED
    }
}
