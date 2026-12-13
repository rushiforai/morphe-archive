/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class FeedSubredditFilterTest {
    private final SubredditFilter filter = SubredditFilter.parse("pics, r/Funny");

    @Test
    public void dropsFilteredSubredditsFromMixedFeeds() {
        List<String> items = Arrays.asList("a", "b", "c", "d");
        List<String> subs = Arrays.asList("news", "pics", "FUNNY", null);
        assertEquals(Arrays.asList("a", "d"), FeedSubredditFilter.filter(items, subs, filter));
    }

    @Test
    public void leavesSingleSubredditPagesAlone() {
        List<String> items = Arrays.asList("a", "b");
        assertSame(items, FeedSubredditFilter.filter(items, Arrays.asList("pics", "Pics"), filter));
        assertSame(items, FeedSubredditFilter.filter(items, Arrays.asList(null, null), filter));
    }

    @Test
    public void returnsSameListWhenNothingMatches() {
        List<String> items = Arrays.asList("a", "b");
        assertSame(items, FeedSubredditFilter.filter(items, Arrays.asList("news", "aww"), filter));
    }
}
