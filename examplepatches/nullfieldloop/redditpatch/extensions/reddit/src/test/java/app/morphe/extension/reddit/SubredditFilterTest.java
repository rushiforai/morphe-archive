/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class SubredditFilterTest {
    @Test
    public void parsesAndNormalisesEntries() {
        SubredditFilter f = SubredditFilter.parse("r/Politics, /r/News/\nfunny  r/funny bad-name! x");
        assertEquals(Arrays.asList("politics", "news", "funny"), f.names());
        assertEquals("politics\nnews\nfunny", f.serialize());
    }

    @Test
    public void matchesCaseInsensitively() {
        SubredditFilter f = SubredditFilter.parse("politics");
        assertTrue(f.matches("Politics"));
        assertTrue(f.matches("r/POLITICS"));
        assertFalse(f.matches("politicalhumor"));
        assertFalse(f.matches(null));
        assertFalse(SubredditFilter.parse(null).matches("politics"));
    }

    @Test
    public void addsAndRemovesWithoutDuplicates() {
        SubredditFilter f = SubredditFilter.parse("").with("r/News").with("news").with("Gaming");
        assertEquals(Arrays.asList("news", "gaming"), f.names());
        assertEquals(Arrays.asList("gaming"), f.without("NEWS").names());
        assertTrue(SubredditFilter.parse("").isEmpty());
    }

    @Test
    public void rejectsInvalidNames() {
        assertNull(SubredditFilter.normalize("a"));
        assertNull(SubredditFilter.normalize("has space"));
        assertNull(SubredditFilter.normalize("way_too_long_subreddit_name"));
        assertEquals("askreddit", SubredditFilter.normalize(" r/AskReddit/ "));
    }

    @Test
    public void appliesOnlyToMixedFeeds() {
        assertTrue(SubredditFilter.appliesToPath("/r/all"));
        assertTrue(SubredditFilter.appliesToPath("/r/all/"));
        assertTrue(SubredditFilter.appliesToPath("/r/popular"));
        assertTrue(SubredditFilter.appliesToPath("/r/pics+funny"));
        assertTrue(SubredditFilter.appliesToPath("/"));
        assertTrue(SubredditFilter.appliesToPath("/user/someone/m/myfeed"));
        // A subreddit or profile opened on purpose is never filtered.
        assertFalse(SubredditFilter.appliesToPath("/r/politics"));
        assertFalse(SubredditFilter.appliesToPath("/r/Politics/"));
        assertFalse(SubredditFilter.appliesToPath("/user/someone/submitted"));
    }
}
