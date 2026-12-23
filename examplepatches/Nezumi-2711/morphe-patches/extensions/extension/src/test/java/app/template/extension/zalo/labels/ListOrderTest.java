package app.template.extension.zalo.labels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Rows are "uid@time"; "*" marks a pinned one and "#" a row that is no conversation. */
public class ListOrderTest {
    private static final ListOrder.Rows<String> ROWS = new ListOrder.Rows<String>() {
        @Override public String uid(String row) { return row.startsWith("#ad") ? "" : row.split("@")[0]; }
        @Override public boolean isConversation(String row) { return !row.startsWith("#"); }
        @Override public boolean isPinned(String row) { return row.startsWith("*"); }
        @Override public long time(String row) { return Long.parseLong(row.split("@")[1]); }
    };

    private static Map<String, Integer> positions(String... uids) {
        Map<String, Integer> positions = new HashMap<>();
        for (String uid : uids) positions.put(uid, positions.size());
        return positions;
    }

    @Test
    public void newMessageInOtherRisesAboveOlderFocusedChats() {
        List<String> joined = Arrays.asList("a@50", "b@10", "other@90", "other2@20");
        assertEquals(Arrays.asList("other@90", "a@50", "other2@20", "b@10"),
            ListOrder.restore(joined, positions("other", "a", "other2", "b"), ROWS));
    }

    @Test
    public void pinnedChatsOfBothHalvesStayOnTop() {
        List<String> joined = Arrays.asList("*p1@5", "a@50", "*p2@1", "other@90");
        assertEquals(Arrays.asList("*p2@1", "*p1@5", "other@90", "a@50"),
            ListOrder.restore(joined, positions("*p2", "*p1", "other", "a"), ROWS));
    }

    @Test
    public void boxesFollowZaloAndBannersKeepTheirIndex() {
        List<String> joined = Arrays.asList("#ad1", "a@50", "#box", "#ad2", "b@10", "other@90");
        assertEquals(Arrays.asList("#ad1", "other@90", "a@50", "#ad2", "#box", "b@10"),
            ListOrder.restore(joined, positions("other", "a", "#box", "b"), ROWS));
    }

    @Test
    public void unknownConversationsGoInByTimeBelowPinned() {
        List<String> joined = Arrays.asList("*p@1", "a@50", "b@10", "draft@30", "oldest@2");
        assertEquals(Arrays.asList("*p@1", "a@50", "draft@30", "b@10", "oldest@2"),
            ListOrder.restore(joined, positions("*p", "a", "b"), ROWS));
    }

    @Test
    public void withoutPositionsTheListIsLeftAlone() {
        List<String> joined = Arrays.asList("a@1", "b@2");
        assertSame(joined, ListOrder.restore(joined, Collections.emptyMap(), ROWS));
    }
}
