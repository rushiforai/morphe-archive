package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class PostMetricsFilterTest {
    private enum SampleActionType {
        Reply,
        Retweet,
        UndoRetweet,
        Favorite,
        Unfavorite,
        AddToBookmarks,
        RemoveFromBookmarks,
        ViewCount,
        TwitterShare
    }

    @Test
    public void canonicalizesToggledActionTypes() {
        assertEquals("Favorite", PostMetricsFilter.canonicalMetricKey("Favorite"));
        assertEquals("Favorite", PostMetricsFilter.canonicalMetricKey("Unfavorite"));
        assertEquals("Retweet", PostMetricsFilter.canonicalMetricKey("Retweet"));
        assertEquals("Retweet", PostMetricsFilter.canonicalMetricKey("UndoRetweet"));
        assertEquals("AddRemoveBookmarks", PostMetricsFilter.canonicalMetricKey("AddToBookmarks"));
        assertEquals("AddRemoveBookmarks", PostMetricsFilter.canonicalMetricKey("RemoveFromBookmarks"));
        assertEquals("Reply", PostMetricsFilter.canonicalMetricKey("Reply"));
        assertEquals("ViewCount", PostMetricsFilter.canonicalMetricKey("ViewCount"));
        assertNull(PostMetricsFilter.canonicalMetricKey(null));
    }

    @Test
    public void filtersCountsAndFormattedLabelsOnlyForHiddenMetrics() {
        Set<String> hidden = new HashSet<>(Arrays.asList("Favorite", "AddRemoveBookmarks", "ViewCount"));

        assertNull(PostMetricsFilter.filterCount("Favorite", 120L, hidden));
        assertNull(PostMetricsFilter.filterCount("Unfavorite", 120L, hidden));
        assertNull(PostMetricsFilter.filterCount("AddToBookmarks", 15L, hidden));
        assertNull(PostMetricsFilter.filterCount("RemoveFromBookmarks", 15L, hidden));
        assertNull(PostMetricsFilter.filterCount("ViewCount", 50_000L, hidden));

        assertEquals(Long.valueOf(42L), PostMetricsFilter.filterCount("Reply", 42L, hidden));
        assertEquals(Long.valueOf(9L), PostMetricsFilter.filterCount("Retweet", 9L, hidden));
        assertEquals(Long.valueOf(9L), PostMetricsFilter.filterCount("UndoRetweet", 9L, hidden));

        assertNull(PostMetricsFilter.filterFormattedCount("Favorite", "1.2K", hidden));
        assertEquals("42", PostMetricsFilter.filterFormattedCount("Reply", "42", hidden));
    }

    @Test
    public void leavesEverythingVisibleWhenHiddenSetIsEmpty() {
        Set<String> empty = Collections.emptySet();
        assertEquals(Long.valueOf(100L), PostMetricsFilter.filterCount("Favorite", 100L, empty));
        assertEquals("100", PostMetricsFilter.filterFormattedCount("Favorite", "100", empty));
        assertFalse(PostMetricsFilter.shouldHideActionTypes(
                new Object[]{SampleActionType.Favorite, SampleActionType.Unfavorite},
                empty
        ));
    }

    @Test
    public void matchesPostDetailStatArraysByEnumName() {
        Set<String> hidden = Collections.singleton("Retweet");
        assertTrue(PostMetricsFilter.shouldHideActionTypes(
                new Object[]{SampleActionType.Retweet, SampleActionType.UndoRetweet},
                hidden
        ));
        assertFalse(PostMetricsFilter.shouldHideActionTypes(
                new Object[]{SampleActionType.Favorite, SampleActionType.Unfavorite},
                hidden
        ));
        assertFalse(PostMetricsFilter.shouldHideActionTypes(null, hidden));
    }
}
