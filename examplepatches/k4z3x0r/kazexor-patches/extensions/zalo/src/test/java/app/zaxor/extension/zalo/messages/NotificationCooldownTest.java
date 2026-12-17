package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class NotificationCooldownTest {
    @Before
    public void setUp() {
        NotificationCooldown.reset();
    }

    @Test
    public void clampsSupportedCooldownIntervals() {
        assertEquals(0, NotificationCooldown.clampSeconds(0));
        assertEquals(5, NotificationCooldown.clampSeconds(5));
        assertEquals(15, NotificationCooldown.clampSeconds(15));
        assertEquals(30, NotificationCooldown.clampSeconds(30));
        assertEquals(60, NotificationCooldown.clampSeconds(60));
        assertEquals(0, NotificationCooldown.clampSeconds(-5));
        assertEquals(0, NotificationCooldown.clampSeconds(12));
        assertEquals(0, NotificationCooldown.clampSeconds(999));
    }

    @Test
    public void silencesOnlyRapidBurstFromSameConversation() {
        // First message alerts normally.
        assertFalse(NotificationCooldown.shouldSuppressAlert("id:101", 10_000L, 15_000L));
        // Rapid follow-ups within 15s are silenced.
        assertTrue(NotificationCooldown.shouldSuppressAlert("id:101", 12_000L, 15_000L));
        assertTrue(NotificationCooldown.shouldSuppressAlert("id:101", 24_999L, 15_000L));
        // Different conversation still alerts immediately!
        assertFalse(NotificationCooldown.shouldSuppressAlert("id:202", 13_000L, 15_000L));
        // Once cooldown expires, conversation 101 alerts again and restarts window.
        assertFalse(NotificationCooldown.shouldSuppressAlert("id:101", 25_000L, 15_000L));
        assertTrue(NotificationCooldown.shouldSuppressAlert("id:101", 30_000L, 15_000L));
    }

    @Test
    public void disabledOrEmptyKeyNeverSuppresses() {
        assertFalse(NotificationCooldown.shouldSuppressAlert("id:101", 1_000L, 0L));
        assertFalse(NotificationCooldown.shouldSuppressAlert("id:101", 1_500L, 0L));
        assertFalse(NotificationCooldown.shouldSuppressAlert("", 1_000L, 15_000L));
        assertFalse(NotificationCooldown.shouldSuppressAlert(null, 1_000L, 15_000L));
    }

    @Test
    public void buildsStableKeysForIdAndFallbackChannelTitle() {
        assertEquals("id:42", NotificationCooldown.buildKey(42, "msg", "Alice"));
        assertEquals("ch:msg|Alice", NotificationCooldown.buildKey(0, "msg", "Alice"));
        assertEquals("", NotificationCooldown.buildKey(0, "", ""));
        assertEquals("", NotificationCooldown.buildKey(0, null, "   "));
    }

    @Test
    public void suppressesRepeatedIdenticalContentWithinWindowButAllowsNewMessages() {
        String key = "id:777";
        String sig1 = "Group A\u0000Old already-read message";
        String sig2 = "Group A\u0000Brand new message";
        assertFalse(NotificationCooldown.shouldSuppressDuplicateContent(key, sig1, 10_000L, 180_000L));
        // Repeated identical content 90s later -> suppress alert
        assertTrue(NotificationCooldown.shouldSuppressDuplicateContent(key, sig1, 100_000L, 180_000L));
        // New message with different content -> never suppressed
        assertFalse(NotificationCooldown.shouldSuppressDuplicateContent(key, sig2, 105_000L, 180_000L));
    }
}
