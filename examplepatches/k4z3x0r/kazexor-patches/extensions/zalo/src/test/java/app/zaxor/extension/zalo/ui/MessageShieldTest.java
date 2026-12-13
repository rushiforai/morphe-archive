package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MessageShieldTest {
    @Test
    public void blursOnlyWhenMasterScopeAndActiveAreAllTrue() {
        assertTrue(MessageShield.shouldBlurScope(true, true, true));
        assertFalse(MessageShield.shouldBlurScope(false, true, true));
        assertFalse(MessageShield.shouldBlurScope(true, false, true));
        assertFalse(MessageShield.shouldBlurScope(true, true, false));
        assertFalse(MessageShield.shouldBlurScope(false, false, false));
    }

    @Test
    public void chatHeaderToggleReplacesFloatingPillInsideChatWhilePreservingInboxAndFallback() {
        assertTrue(MessageShield.shouldShowChatHeaderToggle(true, true, true));
        assertFalse(MessageShield.shouldShowChatHeaderToggle(false, true, true));
        assertFalse(MessageShield.shouldShowChatHeaderToggle(true, false, true));
        assertFalse(MessageShield.shouldShowChatHeaderToggle(true, true, false));

        // Chat header mounted -> suppress redundant bottom-right floating pill inside Chat
        assertFalse(MessageShield.shouldShowFloatingFab(true, true, true, MessageShield.SCOPE_CHAT, true));
        // Chat header NOT mounted (disabled or fallback layout) -> keep floating pill inside Chat
        assertTrue(MessageShield.shouldShowFloatingFab(true, true, true, MessageShield.SCOPE_CHAT, false));
        // Inbox scope always honors fabPref even if Chat header exists elsewhere
        assertTrue(MessageShield.shouldShowFloatingFab(true, true, true, MessageShield.SCOPE_INBOX, true));
        assertFalse(MessageShield.shouldShowFloatingFab(true, true, false, MessageShield.SCOPE_INBOX, false));
    }
}
