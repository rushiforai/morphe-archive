package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CompactMiniChatTest {
    @Test
    public void keyboardClosesTheGap() {
        assertEquals(200, CompactMiniChat.bottomGap(2500, false));
        assertEquals(0, CompactMiniChat.bottomGap(2500, true));
    }

    @Test
    public void onlyTheCoveredPartOfTheNavigationBarCounts() {
        assertEquals(0, CompactMiniChat.navigationOverlap(130, 200));
        assertEquals(30, CompactMiniChat.navigationOverlap(130, 100));
        assertEquals(130, CompactMiniChat.navigationOverlap(130, 0));
    }
}
