package me.toidicakhia.extension.locket.lock;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketBiometricLockTest {

    @AfterEach
    void tearDown() {
        LocketBiometricLock.resetActiveLockForTest();
    }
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

    @Test
    void lockScreenConsumesBackAndEscapeKeys() {
        assertTrue(LocketBiometricLock.shouldConsumeLockKey(android.view.KeyEvent.KEYCODE_BACK));
        assertTrue(LocketBiometricLock.shouldConsumeLockKey(android.view.KeyEvent.KEYCODE_ESCAPE));
        assertFalse(LocketBiometricLock.shouldConsumeLockKey(android.view.KeyEvent.KEYCODE_VOLUME_UP));
    }

    @Test
    void accessibilityShieldOnlyHidesUnshieldedDecorChildren() {
        assertTrue(LocketBiometricLock.shouldShieldChild(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_AUTO));
        assertTrue(LocketBiometricLock.shouldShieldChild(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES));
        assertFalse(LocketBiometricLock.shouldShieldChild(
                android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS));
    }

    @Test
    void lockStateExposesLockedStatusAcrossLifecycle() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        assertFalse(state.isLocked());
        state.onLockShown();
        assertTrue(state.isLocked());
        state.onUnlocked(1_000L);
        assertFalse(state.isLocked());
    }

    @Test
    void multiActivityLockOwnershipDoesNotSkipLockForNewActivity() {
        Object activityA = new Object();
        Object activityB = new Object();

        // Showing dialog on A -> skip re-showing only for A
        assertTrue(LocketBiometricLock.isLockDialogShowingFor(activityA, true, activityA));
        // Activity B resumes while A still holds the lock dialog -> must NOT skip lock for B
        assertFalse(LocketBiometricLock.isLockDialogShowingFor(activityA, true, activityB));
        // Dialog no longer showing -> must NOT skip even for same activity
        assertFalse(LocketBiometricLock.isLockDialogShowingFor(activityA, false, activityA));
        assertFalse(LocketBiometricLock.isLockDialogShowingFor(null, true, activityA));
    }

    @Test
    void destroyCleanupMatchesDialogOwnerIndependentlyOfLockedActivityTarget() {
        Object activityA = new Object();
        Object activityB = new Object();

        // A owns the dialog while B has just become the target lockedActivity
        assertTrue(LocketBiometricLock.shouldCleanupDialogOnDestroy(activityA, activityA));
        assertFalse(LocketBiometricLock.shouldCleanupDialogOnDestroy(activityA, activityB));
        assertFalse(LocketBiometricLock.shouldClearLockedActivityOnDestroy(activityB, activityA));
        assertTrue(LocketBiometricLock.shouldClearLockedActivityOnDestroy(activityB, activityB));

        // Unexpected dismiss fallback only restores state for the currently active dialog
        Object dialogA = new Object();
        Object dialogB = new Object();
        assertTrue(LocketBiometricLock.shouldHandleUnexpectedDismiss(dialogA, dialogA));
        assertFalse(LocketBiometricLock.shouldHandleUnexpectedDismiss(dialogB, dialogA));
        assertFalse(LocketBiometricLock.shouldHandleUnexpectedDismiss(null, dialogA));
    }

    @Test
    void secureFlagPreservesPreExistingFlagSecureState() {
        int flagSecure = android.view.WindowManager.LayoutParams.FLAG_SECURE;
        assertTrue(LocketBiometricLock.shouldAddSecureFlag(0));
        assertFalse(LocketBiometricLock.shouldAddSecureFlag(flagSecure));
        assertFalse(LocketBiometricLock.shouldAddSecureFlag(flagSecure | 0x00000400));

        assertTrue(LocketBiometricLock.shouldClearSecureFlag(true));
        assertFalse(LocketBiometricLock.shouldClearSecureFlag(false));
    }

    @Test
    void synchronousOnLockShownBeforePostPreventsRotationStopBypassAndAbortsCleanly() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        Object activity1 = new Object();
        Object activity2 = new Object();

        state.onActivityStarted(activity1);
        state.onLockShown();
        state.onUnlocked(1_000L);

        // Background beyond 60s timeout
        state.onActivityStopped(activity1, 2_000L);
        state.onActivityStarted(activity1);
        assertTrue(state.shouldLockOnResume(70_000L, 60_000L));

        // Latch synchronously BEFORE decor.post runs
        state.onLockShown();
        assertTrue(state.isLocked());

        // Activity stops/rotates immediately before posted runnable could run
        state.onActivityStopped(activity1, 70_020L);
        state.onActivityDestroyed(activity1);

        // Recreated Activity resumes 30ms later -> must STILL lock (lastBackgroundAtMs was NOT overwritten)
        state.onActivityStarted(activity2);
        assertTrue(state.shouldLockOnResume(70_050L, 60_000L),
                "Stop/rotation before decor.post executes must NOT bypass lock");

        // If lock becomes inactive or dialog show fails on a live Activity, onLockAborted clears locked
        state.onLockAborted();
        assertFalse(state.isLocked());
        // Still requires lock because lastBackgroundAtMs (2_000L) was preserved until unlocked
        assertTrue(state.shouldLockOnResume(70_100L, 60_000L));
    }

    @Test
    void activityPausedPreservesActivePromptAndOnlyLockedActivityDestroyCancelsIt() {
        Object lockedActivity = new Object();
        Object otherActivity = new Object();
        AtomicBoolean cancelled = new AtomicBoolean(false);

        LocketBiometricLock.setActiveLockForTest(lockedActivity, () -> cancelled.set(true));

        // Pausing host Activity (e.g. launching DEVICE_CREDENTIAL PIN/pattern screen) must NOT cancel prompt
        LocketBiometricLock.handleActivityPaused(lockedActivity);
        assertFalse(cancelled.get(),
                "onActivityPaused must NOT cancel active biometric/device-credential prompt");

        // Destroying an unrelated Activity must NOT cancel prompt
        LocketBiometricLock.handleActivityDestroyed(otherActivity);
        assertFalse(cancelled.get(),
                "Destroying an unrelated Activity must NOT cancel active prompt");

        // Destroying the locked Activity itself MUST cancel the active prompt
        LocketBiometricLock.handleActivityDestroyed(lockedActivity);
        assertTrue(cancelled.get(),
                "Destroying the locked Activity must cancel active prompt");
    }

    @Test
    void seededActivityIdentityPreventsFalseBackgroundLockOnForegroundTransition() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        Object activityA = new Object();
        Object activityB = new Object();

        // Seed Activity A when callbacks register mid-lifecycle (idempotent)
        state.onActivityStarted(activityA);
        state.onActivityStarted(activityA);
        state.onLockShown();
        state.onUnlocked(1_000L);

        // Launching Activity B while Activity A stops must keep foreground count > 0
        state.onActivityStarted(activityB);
        state.onActivityStopped(activityA, 2_000L);

        // Returning to A after exceeding timeout must NOT false-lock
        state.onActivityStarted(activityA);
        state.onActivityStopped(activityB, 90_000L);
        assertFalse(state.shouldLockOnResume(90_050L, 5_000L));

        // Stopping the last visible activity records background timestamp and locks after timeout
        state.onActivityStopped(activityA, 100_000L);
        state.onActivityStarted(activityA);
        assertTrue(state.shouldLockOnResume(110_000L, 5_000L));
    }

    @Test
    void multiActivityUnlockAndDisabledLockTriggerStaleWindowCleanup() {
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        // Activity A starts and shows lock window
        state.onActivityStarted();
        assertTrue(state.shouldLockOnResume(1_000L, 60_000L));
        state.onLockShown();
        assertFalse(LocketBiometricLock.shouldClearLockWindowOnResume(true, true));

        // Activity B completes unlock while A still has a stale lock window
        state.onActivityStarted();
        state.onUnlocked(2_000L);
        state.onActivityStopped(2_100L);

        // Activity A resumes: must NOT re-lock and must clear its stale lock window
        boolean shouldLock = state.shouldLockOnResume(2_200L, 60_000L);
        assertFalse(shouldLock);
        assertTrue(LocketBiometricLock.shouldClearLockWindowOnResume(true, shouldLock));

        // When lock feature is disabled, lock window must be cleared even if state was locked
        state.onLockShown();
        assertTrue(LocketBiometricLock.shouldClearLockWindowOnResume(false, true));
        assertTrue(LocketBiometricLock.shouldClearLockWindowOnResume(false, false));
    }

    @Test
    void unexpectedDismissKeepsShieldAndReshowsOnlyForLiveStartedUnchangingOwner() {
        // Locked, active, alive, not changing configs, started -> keep shield and re-show
        assertTrue(LocketBiometricLock.shouldKeepShieldOnUnexpectedDismiss(true, true, true, false));
        assertTrue(LocketBiometricLock.shouldReshowOnUnexpectedDismiss(true, true, true, false, true));

        // Locked, active, alive, not changing configs, stopped -> keep shield, do NOT loop re-show
        assertTrue(LocketBiometricLock.shouldKeepShieldOnUnexpectedDismiss(true, true, true, false));
        assertFalse(LocketBiometricLock.shouldReshowOnUnexpectedDismiss(true, true, true, false, false));

        // Unlocked, disabled, dead owner, or changing configs -> restore flags and do NOT re-show
        assertFalse(LocketBiometricLock.shouldKeepShieldOnUnexpectedDismiss(false, true, true, false));
        assertFalse(LocketBiometricLock.shouldKeepShieldOnUnexpectedDismiss(true, false, true, false));
        assertFalse(LocketBiometricLock.shouldKeepShieldOnUnexpectedDismiss(true, true, false, false));
        assertFalse(LocketBiometricLock.shouldKeepShieldOnUnexpectedDismiss(true, true, true, true));
        assertFalse(LocketBiometricLock.shouldReshowOnUnexpectedDismiss(true, true, true, true, true));

        // LockState tracks started identity accurately for dismiss reshow gating
        LocketBiometricLock.LockState state = new LocketBiometricLock.LockState();
        Object owner = new Object();
        assertFalse(state.isActivityStarted(owner));
        state.onActivityStarted(owner);
        assertTrue(state.isActivityStarted(owner));
        state.onActivityStopped(owner, 1_000L);
        assertFalse(state.isActivityStarted(owner));
    }
}
