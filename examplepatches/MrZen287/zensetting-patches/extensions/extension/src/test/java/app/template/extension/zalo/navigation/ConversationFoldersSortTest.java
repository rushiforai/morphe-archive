package app.template.extension.zalo.navigation;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-07] JVM unit tests for folder row sorting (pinned first, newest timestamp first)
public class ConversationFoldersSortTest {
    private static final class Row {
        final String id;
        final boolean pinned;
        final long timestamp;
        final int index;

        Row(String id, boolean pinned, long timestamp, int index) {
            this.id = id;
            this.pinned = pinned;
            this.timestamp = timestamp;
            this.index = index;
        }
    }

    @Test
    public void pinnedRowsStayAboveUnpinnedAndBothSortNewestFirst() {
        List<Row> rows = Arrays.asList(
            new Row("old_unpinned", false, 1000L, 0),
            new Row("old_pinned", true, 500L, 1),
            new Row("new_unpinned", false, 5000L, 2),
            new Row("new_pinned", true, 2000L, 3),
            new Row("tie_unpinned_b", false, 3000L, 4),
            new Row("tie_unpinned_a", false, 3000L, 5)
        );
        rows.sort((a, b) -> ConversationFolders.compareRowEntries(
            a.pinned, a.timestamp, a.index, b.pinned, b.timestamp, b.index));

        assertEquals("new_pinned", rows.get(0).id);
        assertEquals("old_pinned", rows.get(1).id);
        assertEquals("new_unpinned", rows.get(2).id);
        assertEquals("tie_unpinned_b", rows.get(3).id);
        assertEquals("tie_unpinned_a", rows.get(4).id);
        assertEquals("old_unpinned", rows.get(5).id);
    }

    @Test
    public void comparatorIsAntisymmetric() {
        int ab = ConversationFolders.compareRowEntries(true, 10L, 0, false, 999L, 1);
        int ba = ConversationFolders.compareRowEntries(false, 999L, 1, true, 10L, 0);
        assertTrue(ab < 0 && ba > 0);
    }

    @Test
    public void actionModeShowsClearCrossWheneverFiltering() {
        assertEquals(ConversationFolders.ACTION_MODE_CLEAR, ConversationFolders.resolveActionMode(true, false));
        assertEquals(ConversationFolders.ACTION_MODE_CLEAR, ConversationFolders.resolveActionMode(true, true));
        assertEquals(ConversationFolders.ACTION_MODE_ADD, ConversationFolders.resolveActionMode(false, true));
        assertEquals(ConversationFolders.ACTION_MODE_FILTER, ConversationFolders.resolveActionMode(false, false));
    }

    @Test
    public void exitingFilterSignalsInitialTabResetOnlyOnTrueToFalseTransition() {
        assertTrue(ConversationFolders.shouldResetTabsOnFilterExit(true, false));
        assertTrue(!ConversationFolders.shouldResetTabsOnFilterExit(false, false));
        assertTrue(!ConversationFolders.shouldResetTabsOnFilterExit(false, true));
        assertTrue(!ConversationFolders.shouldResetTabsOnFilterExit(true, true));
    }

    @Test
    public void unreadCountFormatsWithoutFiveOrNinetyNinePlusCap() {
        assertEquals("", ConversationFolders.formatUnreadCount(0));
        assertEquals("5", ConversationFolders.formatUnreadCount(5));
        assertEquals("6", ConversationFolders.formatUnreadCount(6));
        assertEquals("99", ConversationFolders.formatUnreadCount(99));
        assertEquals("125", ConversationFolders.formatUnreadCount(125));
    }
}
