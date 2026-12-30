/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class AppLockManagerTest {
    @Test
    public void parsesTimeoutSettingValuesWithSafeFallback() {
        assertEquals(0L, AppLockManager.parseTimeoutSeconds("0"));
        assertEquals(60L, AppLockManager.parseTimeoutSeconds("60"));
        assertEquals(300L, AppLockManager.parseTimeoutSeconds("300"));
        assertEquals(900L, AppLockManager.parseTimeoutSeconds("900"));
        assertEquals(300L, AppLockManager.parseTimeoutSeconds("  300  "));
        assertEquals(AppLockManager.DEFAULT_TIMEOUT_SECONDS, AppLockManager.parseTimeoutSeconds(null));
        assertEquals(AppLockManager.DEFAULT_TIMEOUT_SECONDS, AppLockManager.parseTimeoutSeconds(""));
        assertEquals(AppLockManager.DEFAULT_TIMEOUT_SECONDS, AppLockManager.parseTimeoutSeconds("-5"));
        assertEquals(AppLockManager.DEFAULT_TIMEOUT_SECONDS, AppLockManager.parseTimeoutSeconds("abc"));
    }

    @Test
    public void coldStartRequiresAuthWhenEnabledAndSkipsWhenDisabled() {
        AppLockManager.LockState state = new AppLockManager.LockState();

        assertFalse(state.shouldStartAuthOnResume(false, 60L, 1_000L));
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 1_000L));
        assertFalse(state.isUnlocked());
    }

    @Test
    public void timeoutMathRelocksOnlyAfterConfiguredDuration() {
        AppLockManager.LockState state = new AppLockManager.LockState();

        // Initial unlock at t = 10s.
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 10_000L));
        state.onAuthStarted();
        // Re-entrant resume while BiometricPrompt is open must not double-trigger.
        assertFalse(state.shouldStartAuthOnResume(true, 60L, 10_500L));
        state.onAuthSucceeded(11_000L);
        assertTrue(state.isUnlocked());

        // Background at t = 20s, return at t = 79.999s (within 60s timeout) -> stays unlocked.
        state.onBackground(true, false, 20_000L);
        assertFalse(state.shouldStartAuthOnResume(true, 60L, 79_999L));
        assertTrue(state.isUnlocked());

        // Background at t = 100s, return at t = 160s (exact 60s boundary) -> re-locks.
        state.onBackground(true, false, 100_000L);
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 160_000L));
        assertFalse(state.isUnlocked());
    }

    @Test
    public void zeroTimeoutRelocksImmediatelyAfterBackground() {
        AppLockManager.LockState state = new AppLockManager.LockState();
        state.onAuthSucceeded(1_000L);

        state.onBackground(true, false, 5_000L);
        assertTrue(state.shouldStartAuthOnResume(true, 0L, 5_000L));
        assertFalse(state.isUnlocked());
    }

    @Test
    public void configurationChangeDoesNotRelockUnlockedSession() {
        AppLockManager.LockState state = new AppLockManager.LockState();
        state.onAuthSucceeded(1_000L);

        // Rotation triggers onStop with changingConfigurations = true.
        state.onBackground(true, true, 5_000L);
        state.onConfigChange();

        assertFalse(state.shouldStartAuthOnResume(true, 0L, 500_000L));
        assertTrue(state.isUnlocked());
    }

    @Test
    public void configurationChangeWhileLockedAllowsRecreatedActivityToReprompt() {
        AppLockManager.LockState state = new AppLockManager.LockState();
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 1_000L));
        state.onAuthStarted();

        // Activity rotates while BiometricPrompt is showing.
        state.onConfigChange();
        assertFalse(state.isAuthenticating());
        assertFalse(state.isUnlocked());

        // New Activity resumes and cleanly presents the prompt again.
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 1_200L));
    }

    @Test
    public void cancelledAuthenticationStaysLockedAndUnsecuredDeviceAvoidsLockout() {
        AppLockManager.LockState state = new AppLockManager.LockState();
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 1_000L));
        state.onAuthStarted();
        state.onAuthFailedOrCancelled();

        assertFalse(state.isUnlocked());
        assertFalse(state.isAuthenticating());
        assertTrue(state.shouldStartAuthOnResume(true, 60L, 2_000L));

        state.onDeviceUnsecured();
        assertTrue(state.isUnlocked());
        assertFalse(state.shouldStartAuthOnResume(true, 60L, 3_000L));
    }
}
