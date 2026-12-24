package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;

public class ChatSearchPartsTest {
    @Test
    public void recentsKeepNewestFirstWithoutDuplicatesAndBounded() {
        ArrayList<String> recents = new ArrayList<>(Arrays.asList("a", "b", "c"));
        ChatSearchRecents.remember(recents, "B", 3);
        assertEquals(Arrays.asList("B", "a", "c"), recents);
        ChatSearchRecents.remember(recents, "d", 3);
        assertEquals(Arrays.asList("d", "B", "a"), recents);
    }

    @Test
    public void recentsIgnoreEmptyAndOverlongQueries() {
        ArrayList<String> recents = new ArrayList<>();
        ChatSearchRecents.remember(recents, "", 6);
        StringBuilder long257 = new StringBuilder();
        for (int i = 0; i < 257; i++) long257.append('x');
        ChatSearchRecents.remember(recents, long257.toString(), 6);
        assertEquals(0, recents.size());
    }

    @Test
    public void matchStepStaysInRange() {
        ChatSearchMatches matches = new ChatSearchMatches();
        assertEquals(0, matches.stepTarget(3, 1));
        matches.current = 2;
        assertEquals(-1, matches.stepTarget(3, 1));
        assertEquals(1, matches.stepTarget(3, -1));
        matches.current = 0;
        assertEquals(-1, matches.stepTarget(3, -1));
    }

    @Test
    public void reindexDropsMissingEvent() {
        ChatSearchMatches matches = new ChatSearchMatches();
        matches.currentEventId = "gone";
        matches.current = 1;
        matches.reindex(new ArrayList<ChatSearchIndex.Match>());
        assertEquals(-1, matches.current);
        assertNull(matches.currentEventId);
    }

    @Test
    public void draftTogglesAndReportsLastSelection() {
        ChatSearchDraft draft = new ChatSearchDraft();
        draft.start(ChatFilters.DraftFilter.HAS, ChatQuery.FilterSpec.EMPTY, "q");
        assertNull(draft.lastSelected());
        draft.toggle("image", null);
        assertEquals("image", draft.lastSelected());
        draft.end();
        assertEquals(false, draft.active());
        assertEquals("q", draft.savedQuery);
    }
}
