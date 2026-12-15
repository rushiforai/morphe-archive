package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.NotificationManager;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.SettingsReset;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class FastNotificationsTest {

    @Before
    public void setUp() {
        FastNotifications.resetWakeBudgetForTest();
        FastNotifications.resetReconnectClampStreak();
        FastNotifications.invalidateCache();
    }

    @Test
    public void clampReconnectDelayRespectsEnableBoundsAndOutageStreak() {
        // Excess delays clamped when enabled and under streak cap.
        assertEquals(15_000, FastNotifications.clampReconnectDelay(60_000, true, 15_000, 0, 5));
        assertEquals(15_000, FastNotifications.clampReconnectDelay(300_000, true, 15_000, 4, 5));
        // Once consecutive clamp cap is reached, yield to native exponential backoff.
        assertEquals(300_000, FastNotifications.clampReconnectDelay(300_000, true, 15_000, 5, 5));
        assertEquals(60_000, FastNotifications.clampReconnectDelay(60_000, true, 15_000, 9, 5));
        // Short delays stay untouched.
        assertEquals(15_000, FastNotifications.clampReconnectDelay(15_000, true, 15_000, 0, 5));
        assertEquals(5_000, FastNotifications.clampReconnectDelay(5_000, true, 15_000, 0, 5));
        assertEquals(1_000, FastNotifications.clampReconnectDelay(1_000, true, 15_000, 0, 5));
        // Non-positive delays and maxDelayMs <= 0 are untouched.
        assertEquals(0, FastNotifications.clampReconnectDelay(0, true, 15_000, 0, 5));
        assertEquals(-1, FastNotifications.clampReconnectDelay(-1, true, 15_000, 0, 5));
        assertEquals(60_000, FastNotifications.clampReconnectDelay(60_000, true, 0, 0, 5));
        assertEquals(60_000, FastNotifications.clampReconnectDelay(60_000, true, -100, 0, 5));
        // Disabled leaves everything untouched.
        assertEquals(300_000, FastNotifications.clampReconnectDelay(300_000, false, 15_000, 0, 5));
    }

    @Test
    public void slidingWindowWakeBudgetCapsFloodAndRecoversAfterWindow() {
        long t0 = 100_000L;
        for (int i = 0; i < FastNotifications.WAKE_BUDGET_MAX_PER_WINDOW; i++) {
            assertTrue("wake #" + i + " should be allowed", FastNotifications.tryConsumeWakeBudget(t0 + i * 5_000L));
        }
        // 7th acquisition inside the same 60s window must be rejected (anti-battery-drain).
        assertFalse(FastNotifications.tryConsumeWakeBudget(t0 + 35_000L));
        assertFalse(FastNotifications.tryConsumeWakeBudget(t0 + 59_999L));
        // Once the oldest timestamp expires (>= 60_000ms after t0), 1 slot reopens.
        assertTrue(FastNotifications.tryConsumeWakeBudget(t0 + 60_000L));
        assertFalse(FastNotifications.tryConsumeWakeBudget(t0 + 60_001L));
        // After a full quiet window, full budget is restored.
        assertTrue(FastNotifications.tryConsumeWakeBudget(t0 + 200_000L));
    }

    @Test
    public void keepAliveServiceStateMachinePreventsDuplicateStarts() {
        FastPushKeepAliveService.markStopped();
        assertEquals(FastPushKeepAliveService.STATE_STOPPED, FastPushKeepAliveService.currentState());
        assertFalse(FastPushKeepAliveService.isRunning());
        assertTrue(FastPushKeepAliveService.tryBeginStart());
        assertEquals(FastPushKeepAliveService.STATE_STARTING, FastPushKeepAliveService.currentState());
        // Second concurrent start must coalesce cleanly.
        assertFalse(FastPushKeepAliveService.tryBeginStart());
        FastPushKeepAliveService.markStopped();
        assertTrue(FastPushKeepAliveService.tryBeginStart());
        FastPushKeepAliveService.markStopped();
    }

    @Test
    public void backupAndResetIncludeBothFastNotificationKeys() {
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.FAST_NOTIFICATIONS_KEEP_ALIVE));
        Map<String, Object> prefs = new HashMap<>();
        prefs.put(ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED, Boolean.TRUE);
        prefs.put(ZaxorPrefs.FAST_NOTIFICATIONS_KEEP_ALIVE, Boolean.TRUE);
        prefs.put("non_portable_account_key", "secret");
        List<String> toReset = SettingsReset.keysToReset(prefs);
        assertTrue(toReset.contains(ZaxorPrefs.FAST_NOTIFICATIONS_ENABLED));
        assertTrue(toReset.contains(ZaxorPrefs.FAST_NOTIFICATIONS_KEEP_ALIVE));
        assertFalse(toReset.contains("non_portable_account_key"));
    }

    @Test
    public void describeChannelImportanceCoversAllLevelsBilingually() {
        assertTrue(FastNotifications.describeChannelImportance(NotificationManager.IMPORTANCE_HIGH, true).contains("Cao"));
        assertTrue(FastNotifications.describeChannelImportance(NotificationManager.IMPORTANCE_HIGH, false).contains("High"));
        assertTrue(FastNotifications.describeChannelImportance(NotificationManager.IMPORTANCE_DEFAULT, true).contains("Mặc định"));
        assertTrue(FastNotifications.describeChannelImportance(NotificationManager.IMPORTANCE_LOW, true).contains("Thấp"));
        assertTrue(FastNotifications.describeChannelImportance(NotificationManager.IMPORTANCE_NONE, true).contains("tắt"));
        assertTrue(FastNotifications.describeChannelImportance(-1, false).contains("Messages"));
    }

    @Test
    public void masterPauseDisablesPrivacyAndCooldownOverrides() {
        assertEquals(NotificationPrivacyShield.MODE_STEALTH_ALL,
            NotificationPrivacyShield.resolveEffectiveMode(NotificationPrivacyShield.MODE_STEALTH_ALL, false));
        assertEquals(NotificationPrivacyShield.MODE_OFF,
            NotificationPrivacyShield.resolveEffectiveMode(NotificationPrivacyShield.MODE_STEALTH_ALL, true));
        assertEquals(NotificationPrivacyShield.MODE_OFF,
            NotificationPrivacyShield.resolveEffectiveMode(NotificationPrivacyShield.MODE_LOCK_SCREEN, true));

        assertEquals(30, NotificationCooldown.resolveEffectiveSeconds(30, false));
        assertEquals(0, NotificationCooldown.resolveEffectiveSeconds(30, true));

        // Master Pause must also work safely with null context (no crash, resets streak).
        FastNotifications.onMasterPauseChanged(null, true);
        assertEquals(60_000, FastNotifications.clampReconnectDelayMs(null, 60_000));
    }
}
