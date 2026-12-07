package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class MessagesTabTest {
    @Test
    public void nullContextDefaultsHideFriendSuggestionsToFalse() {
        assertFalse(MessagesTab.isFriendSuggestionsHidden(null));
        assertFalse(MessagesTab.isMediaBoxHidden(null));
        assertFalse(MessagesTab.isBusinessBoxHidden(null));
        assertFalse(MessagesTab.isMessageAdsHidden(null));
    }
}
