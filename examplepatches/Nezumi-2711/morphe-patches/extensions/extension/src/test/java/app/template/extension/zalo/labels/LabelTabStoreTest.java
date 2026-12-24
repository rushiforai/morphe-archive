package app.template.extension.zalo.labels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class LabelTabStoreTest {
    private static final List<Integer> NO_TAGS = Collections.emptyList();

    private static List<String> expected(String... ids) {
        return Arrays.asList(ids);
    }

    @Test
    public void defaultsAreBuiltInsThenLabelsInZaloOrder() {
        LabelTabStore store = LabelTabStore.parse(null);
        assertEquals(LabelTabStore.BUILT_IN, store.visibleTabs(NO_TAGS));
        assertEquals(expected("all", "focused", "other", "unread", "personal", "groups", "tag:7", "tag:3"),
            store.visibleTabs(Arrays.asList(7, 3)));
    }

    @Test
    public void newLabelsAppendAtTheEndVisible() {
        LabelTabStore store = LabelTabStore.parse(null);
        store.setOrder(Arrays.asList("all", "tag:1", "groups", "other", "unread", "personal", "tag:2"), Arrays.asList(1, 2));
        LabelTabStore copy = LabelTabStore.parse(store.serialize());
        assertEquals(expected("all", "focused", "tag:1", "groups", "other", "unread", "personal", "tag:2", "tag:9"),
            copy.visibleTabs(Arrays.asList(1, 2, 9)));
    }

    @Test
    public void deletedLabelsDisappearButAnEmptyListDoesNotWipeTheArrangement() {
        LabelTabStore store = LabelTabStore.parse(null);
        store.setOrder(Arrays.asList("all", "tag:5", "other", "unread", "personal", "groups", "tag:6"), Arrays.asList(5, 6));
        store.setHidden("tag:6", true);
        // Labels not loaded yet: their tabs are skipped, but the saved order and hidden set survive.
        assertEquals(LabelTabStore.BUILT_IN, store.visibleTabs(NO_TAGS));
        assertTrue(store.serialize().contains("tag:5"));
        assertTrue(store.isHidden("tag:6"));
        assertEquals(expected("all", "focused", "tag:5", "other", "unread", "personal", "groups"),
            store.visibleTabs(Arrays.asList(5, 6)));
        // Label 5 deleted.
        assertEquals(expected("all", "focused", "other", "unread", "personal", "groups"), store.visibleTabs(Arrays.asList(6)));
    }

    @Test
    public void focusedJoinsAnOlderOrderAfterAllAndStaysWhereTheUserPutsIt() {
        LabelTabStore store = LabelTabStore.parse("order=all,groups,other,unread,personal\nhidden=unread\n");
        assertEquals(expected("all", "focused", "groups", "other", "personal"), store.visibleTabs(NO_TAGS));
        store.setOrder(expected("all", "groups", "other", "unread", "personal", "focused"), NO_TAGS);
        store.setHidden("other", true);
        LabelTabStore copy = LabelTabStore.parse(store.serialize());
        assertEquals(expected("all", "groups", "personal", "focused"), copy.visibleTabs(NO_TAGS));
        copy.setHidden(LabelTabStore.FOCUSED, true);
        assertFalse(LabelTabStore.parse(copy.serialize()).visibleTabs(NO_TAGS).contains("focused"));
    }

    @Test
    public void savingForgetsGoneLabels() {
        LabelTabStore store = LabelTabStore.parse("order=all,tag:5,other\nhidden=tag:5\n");
        store.setOrder(store.order(Arrays.asList(8)), Arrays.asList(8));
        assertFalse(store.serialize().contains("tag:5"));
        assertFalse(store.isHidden("tag:5"));
    }

    @Test
    public void allStaysFirstAndCannotBeHidden() {
        LabelTabStore store = LabelTabStore.parse("order=groups,all\nhidden=all\n");
        assertEquals(LabelTabStore.ALL, store.order(NO_TAGS).get(0));
        store.setHidden(LabelTabStore.ALL, true);
        assertFalse(store.isHidden(LabelTabStore.ALL));
    }

    @Test
    public void hiddenTabsAreLeftOutOfTheBar() {
        LabelTabStore store = LabelTabStore.parse(null);
        store.setHidden("unread", true);
        store.setHidden("tag:4", true);
        List<String> visible = store.visibleTabs(Arrays.asList(4, 5));
        assertFalse(visible.contains("unread"));
        assertFalse(visible.contains("tag:4"));
        assertTrue(visible.contains("tag:5"));
    }

    @Test
    public void damagedDataGivesDefaults() {
        LabelTabStore store = LabelTabStore.parse("garbage\norder=,,\nhidden=\n");
        assertEquals(LabelTabStore.BUILT_IN, store.visibleTabs(NO_TAGS));
        assertEquals(new ArrayList<>(LabelTabStore.BUILT_IN), store.order(NO_TAGS));
    }

    @Test
    public void tagIds() {
        assertEquals("tag:12", LabelTabStore.tagTab(12));
        assertEquals(12, LabelTabStore.tagId("tag:12"));
        assertEquals(0, LabelTabStore.tagId("tag:0"));
        assertEquals(-1, LabelTabStore.tagId("tag:"));
        assertEquals(-1, LabelTabStore.tagId("tag:x1"));
        assertEquals(-1, LabelTabStore.tagId("groups"));
        assertEquals(-1, LabelTabStore.tagId(null));
        assertTrue(LabelTabStore.isTag("tag:3"));
        assertFalse(LabelTabStore.isTag("other"));
    }
}
