package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Notification;

import org.junit.Test;

public class NotificationPrivacyShieldTest {
    @Test
    public void onlyDirectAndGroupMessagesMayExposeAStableGroupingKey() {
        assertTrue(NotificationPrivacyShield.groupableMessageType("chat_1_1"));
        assertTrue(NotificationPrivacyShield.groupableMessageType("chat_group"));
        assertFalse(NotificationPrivacyShield.groupableMessageType("hidden"));
        assertFalse(NotificationPrivacyShield.groupableMessageType("incoming_call"));
        assertFalse(NotificationPrivacyShield.groupableMessageType(null));
    }

    @Test
    public void normalizesModesCleanly() {
        assertEquals(NotificationPrivacyShield.MODE_OFF, NotificationPrivacyShield.normalizeMode(0));
        assertEquals(NotificationPrivacyShield.MODE_LOCK_SCREEN, NotificationPrivacyShield.normalizeMode(1));
        assertEquals(NotificationPrivacyShield.MODE_STEALTH_ALL, NotificationPrivacyShield.normalizeMode(2));
        assertEquals(NotificationPrivacyShield.MODE_OFF, NotificationPrivacyShield.normalizeMode(-1));
        assertEquals(NotificationPrivacyShield.MODE_OFF, NotificationPrivacyShield.normalizeMode(9));
        assertEquals(NotificationPrivacyShield.MODE_OFF, NotificationPrivacyShield.currentMode(null));
    }

    @Test
    public void exemptsCallsAlarmsAndOngoingNotificationsButNotMessages() {
        // Regular chat message -> NOT exempt
        assertFalse(NotificationPrivacyShield.shouldExempt(0, Notification.CATEGORY_MESSAGE, false, "msg", "chat_channel"));
        assertFalse(NotificationPrivacyShield.shouldExempt(0, null, false, "", "default"));
        // Missed calls MUST NOT be exempt (otherwise caller identity leaks permanently on lock screen!)
        assertFalse(NotificationPrivacyShield.shouldExempt(0, null, false, "miss_call_zalo", "zalo_call"));
        assertFalse(NotificationPrivacyShield.shouldExempt(0, null, false, "miss_call_stranger_zalo", "default"));

        // Ongoing & foreground service -> exempt
        assertTrue(NotificationPrivacyShield.shouldExempt(Notification.FLAG_ONGOING_EVENT, null, false, "", ""));
        assertTrue(NotificationPrivacyShield.shouldExempt(Notification.FLAG_FOREGROUND_SERVICE, null, false, "", ""));
        // Full-screen incoming call -> exempt
        assertTrue(NotificationPrivacyShield.shouldExempt(0, null, true, "", ""));
        // Call & Alarm categories -> exempt
        assertTrue(NotificationPrivacyShield.shouldExempt(0, Notification.CATEGORY_CALL, false, "", ""));
        assertTrue(NotificationPrivacyShield.shouldExempt(0, Notification.CATEGORY_ALARM, false, "", ""));
        // Active incoming call classified by Zalo channel/type -> exempt
        assertTrue(NotificationPrivacyShield.shouldExempt(0, null, false, "incoming_call", "zalo_call"));

        // Lock-screen visibility adapts to OS global private-notifications policy
        assertEquals(Notification.VISIBILITY_SECRET, NotificationPrivacyShield.resolveLockScreenVisibility(true));
        assertEquals(Notification.VISIBILITY_PRIVATE, NotificationPrivacyShield.resolveLockScreenVisibility(false));
    }
}
