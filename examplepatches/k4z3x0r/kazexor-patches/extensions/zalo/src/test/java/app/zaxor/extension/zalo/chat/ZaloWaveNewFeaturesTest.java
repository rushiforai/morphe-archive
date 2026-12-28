/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Notification;
import android.os.Bundle;

import org.junit.Test;

import app.zaxor.extension.zalo.call.CallAudioRouteGuard;
import app.zaxor.extension.zalo.call.SmartwatchCallNotice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ZaloWaveNewFeaturesTest {

    private enum FakeAudioRoute {
        SPEAKER,
        EARPIECE,
        BLUETOOTH,
        WIRED_HEADSET
    }

    @Test
    public void stashedPreviewIsReturnedOnceWhenNobodyIsTyping() {
        InboxTypingTracker.clearAllForTest();
        InboxTypingTracker.stashPreview("hello");
        assertEquals("hello", String.valueOf(InboxTypingTracker.interceptStashedPreview("42")));
        assertNull(InboxTypingTracker.interceptStashedPreview("42"));
    }

    @Test
    public void conversationNotifGroupingDetectsChatGroupsAndKeys() {
        Notification msg = new Notification();
        msg.category = Notification.CATEGORY_MESSAGE;
        assertTrue(ConversationNotifGrouping.isChatGroupCandidate("zalo_group", msg));

        Notification generic = new Notification();
        assertTrue(ConversationNotifGrouping.isChatGroupCandidate("ZaloMessageGroup", generic));
        assertFalse(ConversationNotifGrouping.isChatGroupCandidate("download_channel", generic));

        // On JVM unit tests Android's stub Bundle does not retain extras, so resolveConversationKey
        // falls back cleanly to the notification id without throwing.
        assertEquals("id_42", ConversationNotifGrouping.resolveConversationKey(42, msg));

        Notification idOnly = new Notification();
        assertEquals("id_77", ConversationNotifGrouping.resolveConversationKey(77, idOnly));
    }

    @Test
    public void inboxTypingTrackerTracksAndExpiresAfterTtl() {
        InboxTypingTracker.clearAllForTest();
        InboxTypingTracker.recordTypingAt("conv_1", "Minh", 1_000L);
        assertNotNull(InboxTypingTracker.formatTypingIfActiveAt("conv_1", 5_000L));
        assertNull(InboxTypingTracker.formatTypingIfActiveAt("conv_1", 1_000L + InboxTypingTracker.TYPING_TTL_MS));

        InboxTypingTracker.recordTypingAt("conv_2", "", 2_000L);
        InboxTypingTracker.clearTyping("conv_2");
        assertNull(InboxTypingTracker.formatTypingIfActiveAt("conv_2", 3_000L));
    }

    @Test
    public void callAudioRouteGuardIgnoresManualAndNullInputsSafely() {
        CallAudioRouteGuard.resetSession();
        CallAudioRouteGuard.onManualRouteSelected(FakeAudioRoute.SPEAKER);
        assertFalse(CallAudioRouteGuard.shouldBlockAutoRoute(FakeAudioRoute.BLUETOOTH, true));
        assertFalse(CallAudioRouteGuard.shouldBlockAutoRoute(FakeAudioRoute.EARPIECE, false));
        assertFalse(CallAudioRouteGuard.shouldBlockAutoRoute(null, false));
        CallAudioRouteGuard.resetSession();
    }

    @Test
    public void smartwatchCallNoticeDetectsCallNotifications() {
        Notification callNotif = new Notification();
        callNotif.category = Notification.CATEGORY_CALL;
        assertTrue(SmartwatchCallNotice.isIncomingCallNotification(callNotif));

        Notification msgNotif = new Notification();
        msgNotif.category = Notification.CATEGORY_MESSAGE;
        assertFalse(SmartwatchCallNotice.isIncomingCallNotification(msgNotif));
    }
}
