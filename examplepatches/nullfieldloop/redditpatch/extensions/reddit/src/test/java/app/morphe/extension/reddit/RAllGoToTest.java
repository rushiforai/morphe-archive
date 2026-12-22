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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class RAllGoToTest {
    @Test
    public void acceptsSubredditNamesWithOrWithoutPrefix() {
        assertEquals("/r/AskHistorians", RAllGoTo.parse("AskHistorians"));
        assertEquals("/r/AskHistorians", RAllGoTo.parse("r/AskHistorians"));
        assertEquals("/r/AskHistorians", RAllGoTo.parse(" /r/AskHistorians/ "));
        assertEquals("/r/AskHistorians", RAllGoTo.parse("R/AskHistorians"));
        assertEquals("/r/AskHistorians", RAllGoTo.parse("r/AskHistorians/top"));
    }

    @Test
    public void acceptsSubredditsJoinedByPlus() {
        assertEquals("/r/pics+aww+art_", RAllGoTo.parse("pics+aww+art_"));
        assertEquals("/r/pics+aww", RAllGoTo.parse("r/pics+aww"));
        assertNull(RAllGoTo.parse("pics+"));
        assertNull(RAllGoTo.parse("pics++aww"));
    }

    @Test
    public void acceptsUsers() {
        assertEquals("/user/spez/submitted", RAllGoTo.parse("u/spez"));
        assertEquals("/user/some-one/submitted", RAllGoTo.parse("/user/some-one/"));
        assertEquals("/user/spez/submitted", RAllGoTo.parse("U/spez/comments"));
        assertNull(RAllGoTo.parse("u/"));
        assertNull(RAllGoTo.parse("u/a b"));
    }

    @Test
    public void acceptsRedditLinks() {
        assertEquals("/r/pics", RAllGoTo.parse("https://www.reddit.com/r/pics/"));
        assertEquals("/r/pics", RAllGoTo.parse("old.reddit.com/r/pics?sort=new"));
        assertEquals("/user/spez/submitted", RAllGoTo.parse("https://reddit.com/u/spez"));
        assertNull(RAllGoTo.parse("https://example.com/r/pics"));
        assertNull(RAllGoTo.parse("https://www.reddit.com/"));
    }

    @Test
    public void mapsSpecialNames() {
        assertEquals("/r/all", RAllGoTo.parse("ALL"));
        assertEquals("/r/popular", RAllGoTo.parse("r/Popular"));
        assertEquals(RAllGoTo.RANDOM, RAllGoTo.parse("random"));
        assertEquals(RAllGoTo.RANDOM_NSFW, RAllGoTo.parse("r/RandNSFW"));
        assertEquals(RAllGoTo.RANDOM, RAllGoTo.parse("https://www.reddit.com/r/random/"));
        assertTrue(RAllGoTo.isRandom("/r/Random"));
        assertFalse(RAllGoTo.isRandom("/r/randomthoughts"));
    }

    @Test
    public void rejectsBadInput() {
        assertNull(RAllGoTo.parse(null));
        assertNull(RAllGoTo.parse(""));
        assertNull(RAllGoTo.parse("   "));
        assertNull(RAllGoTo.parse("a"));
        assertNull(RAllGoTo.parse("abcdefghijklmnopqrstuv"));
        assertNull(RAllGoTo.parse("two words"));
        assertNull(RAllGoTo.parse("r/café"));
        assertNull(RAllGoTo.parse("r/"));
    }

    @Test
    public void recentListMovesToFrontAndCaps() {
        List<String> recent = new ArrayList<>(Arrays.asList("/r/a1", "/r/b2", "/r/c3"));
        assertEquals(Arrays.asList("/r/B2", "/r/a1", "/r/c3"), RAllGoTo.withRecent(recent, "/r/B2"));
        assertEquals(recent, RAllGoTo.withRecent(recent, RAllGoTo.RANDOM));
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 15; i++) many.add("/r/s" + i + "x");
        List<String> capped = RAllGoTo.withRecent(many, "/r/new");
        assertEquals(RAllGoTo.MAX_RECENT, capped.size());
        assertEquals("/r/new", capped.get(0));
    }

    @Test
    public void recentListRoundTrips() {
        List<String> recent = Arrays.asList("/r/pics", "/user/spez/submitted");
        assertEquals(recent, RAllGoTo.parseRecent(RAllGoTo.serializeRecent(recent)));
        assertEquals(Arrays.asList("/r/pics"), RAllGoTo.parseRecent("/r/pics\n\n/r/random\n/r/PICS"));
        assertTrue(RAllGoTo.parseRecent(null).isEmpty());
    }

    @Test
    public void tellsUsersFromSubreddits() {
        org.junit.Assert.assertTrue(RAllGoTo.looksLikeUser("u/spez"));
        org.junit.Assert.assertTrue(RAllGoTo.looksLikeUser(" /user/thisuserdoesnotexist_zz9q"));
        org.junit.Assert.assertTrue(RAllGoTo.looksLikeUser("https://www.reddit.com/user/spez/"));
        org.junit.Assert.assertFalse(RAllGoTo.looksLikeUser("r/pics"));
        org.junit.Assert.assertFalse(RAllGoTo.looksLikeUser("pics+aww"));
        org.junit.Assert.assertFalse(RAllGoTo.looksLikeUser(null));
    }
}
