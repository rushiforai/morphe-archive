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

import java.util.Collections;
import java.util.Set;

import org.junit.Test;

public class RAllPostFilterTest {
    private static RAllPostFilter morphe(String keywords, String subreddits, String flairs) {
        return new RAllPostFilter(null, null, KeywordFilter.compileRegexLines(keywords),
            KeywordFilter.compileRegexLines(subreddits), RAllPostFilter.parseFlairRules(flairs), null);
    }

    @Test
    public void emptyFilterHidesNothing() {
        RAllPostFilter f = new RAllPostFilter(null, KeywordFilter.parse(""), null, null, null, null);
        assertTrue(f.isEmpty());
        assertFalse(f.hides("a", "pics", "title", "", ""));
    }

    @Test
    public void ownListsHide() {
        RAllPostFilter f = new RAllPostFilter(SubredditFilter.parse("news"), KeywordFilter.parse("cat"),
            null, null, null, null);
        assertTrue(f.hides("a", "News", "hello", "", ""));
        assertTrue(f.hides("a", "pics", "hello", "my cat", ""));
        assertFalse(f.hides("a", "pics", "hello", "category", ""));
    }

    @Test
    public void morpheKeywordsMatchTitleAndText() {
        RAllPostFilter f = morphe("elect", "", "");
        assertTrue(f.hides("a", "pics", "Elections today", "", ""));
        assertTrue(f.hides("a", "pics", "x", "the election", ""));
        assertFalse(f.hides("a", "pics", "x", "y", ""));
    }

    @Test
    public void morpheSubredditRulesMayCarryPrefix() {
        assertTrue(morphe("", "^r/funny$", "").hides("a", "funny", "x", "", ""));
        assertTrue(morphe("", "^funny$", "").hides("a", "Funny", "x", "", ""));
        assertTrue(morphe("", "^/r/funny$", "").hides("a", "funny", "x", "", ""));
        assertFalse(morphe("", "^funny$", "").hides("a", "funnyish", "x", "", ""));
    }

    @Test
    public void morpheFlairRules() {
        Set<String> rules = RAllPostFilter.parseFlairRules("r/Gaming::Discussion\nbad line\nnews :: Politics &amp; Law");
        assertEquals(2, rules.size());
        RAllPostFilter f = morphe("", "", "r/Gaming::Discussion\nnews::Politics &amp; Law");
        assertTrue(f.hides("a", "gaming", "x", "", "discussion"));
        assertTrue(f.hides("a", "News", "x", "", "Politics & Law"));
        assertFalse(f.hides("a", "gaming", "x", "", "Meme"));
        assertFalse(f.hides("a", "pics", "x", "", "Discussion"));
    }

    @Test
    public void flairRuleNormalises() {
        assertEquals("gaming::big news", RAllPostFilter.flairRule(" r/Gaming ", "  Big   NEWS "));
        assertNull(RAllPostFilter.flairRule("gaming", " "));
        assertNull(RAllPostFilter.flairRule(null, "x"));
    }

    @Test
    public void readPostsHideOnlyWithAnId() {
        ReadPostStore read = new ReadPostStore(10);
        read.add("abc");
        RAllPostFilter f = new RAllPostFilter(null, null, Collections.emptyList(), null, null, read);
        assertFalse(f.isEmpty());
        assertTrue(f.hides("abc", "pics", "x", "", ""));
        assertFalse(f.hides(null, "pics", "x", "", ""));
    }
}
