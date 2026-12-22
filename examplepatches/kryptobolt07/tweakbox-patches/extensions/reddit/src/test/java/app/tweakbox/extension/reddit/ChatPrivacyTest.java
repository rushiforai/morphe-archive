package app.tweakbox.extension.reddit;

import org.junit.Test;

import static org.junit.Assert.*;

public class ChatPrivacyTest {
    @Test public void privacyAndUnreadTogglesStartOff() {
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.CHAT_BLOCK_TYPING));
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.CHAT_UNREAD));
    }

    @Test public void trailingUnreadDotMatchesNativeWhenUnreadOff() {
        assertTrue(ChatReadActions.trailing(null, true));
        assertFalse(ChatReadActions.trailing(null, false));
    }
}
