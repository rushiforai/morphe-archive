package app.tweakbox.extension.reddit;

import org.junit.Test;

import java.util.Arrays;

import app.tweakbox.extension.reddit.ChatSearchMode.Tab;

import static org.junit.Assert.*;

public class ChatSearchSelectionTest {
    @Test public void typingInGroupReturnsToMembersUnlessTabWasChosen() {
        ChatSearchSelection state = new ChatSearchSelection(ChatQuery.ScopeKind.GROUP);
        assertEquals(Tab.MEMBERS, state.tab);
        state.type("hello");
        assertEquals(Tab.MESSAGES, state.tab);
        state.type("");
        assertEquals(Tab.MEMBERS, state.tab);

        state.tab = Tab.MEDIA;
        state.explicit = true;
        state.type("hello");
        assertEquals(Tab.MEDIA, state.tab);
        state.type("");
        assertEquals(Tab.MEDIA, state.tab);
    }

    @Test public void narrowingToOneRoomAndClearingPreservesMessageSelection() {
        ChatSearchSelection state = new ChatSearchSelection(ChatQuery.ScopeKind.GLOBAL);
        assertEquals(Tab.ALL, state.tab);
        state.filter(ChatQuery.FilterSpec.EMPTY.withInRoom("room", "Room"), true);
        assertEquals(Tab.MESSAGES, state.tab);
        assertEquals(Arrays.asList(Tab.MESSAGES, Tab.MEDIA, Tab.LINKS), state.visibleTabs());
        state.filter(ChatQuery.FilterSpec.EMPTY, false);
        assertEquals(Tab.MESSAGES, state.tab);
        assertTrue(state.visibleTabs().contains(Tab.CHATS));
    }

    @Test public void directChatRespectsPinSupportAndCombinedContentTypes() {
        ChatSearchSelection state = new ChatSearchSelection(ChatQuery.ScopeKind.DIRECT);
        assertFalse(state.visibleTabs().contains(Tab.PINS));
        state.pinsSupported = true;
        state.filter(ChatQuery.FilterSpec.EMPTY.withHas("image"), true);
        assertEquals(Arrays.asList(Tab.MESSAGES, Tab.MEDIA, Tab.PINS), state.visibleTabs());
        state.filter(state.filters.withHas("link"), true);
        assertEquals(Arrays.asList(Tab.MESSAGES, Tab.MEDIA, Tab.PINS, Tab.LINKS), state.visibleTabs());
    }
}
