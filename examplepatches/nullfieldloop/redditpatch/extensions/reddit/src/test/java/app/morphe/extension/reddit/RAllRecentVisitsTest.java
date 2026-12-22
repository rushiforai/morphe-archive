/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class RAllRecentVisitsTest {
    @Test
    public void namesOnlySingleSubreddits() {
        assertEquals("pics", RAllRecentVisits.subredditName("/r/pics"));
        assertEquals("AskReddit", RAllRecentVisits.subredditName("/r/AskReddit/"));
        assertNull(RAllRecentVisits.subredditName("/r/all"));
        assertNull(RAllRecentVisits.subredditName("/r/Popular"));
        assertNull(RAllRecentVisits.subredditName("/r/random"));
        assertNull(RAllRecentVisits.subredditName("/r/randnsfw"));
        assertNull(RAllRecentVisits.subredditName("/r/pics+aww"));
        assertNull(RAllRecentVisits.subredditName("/user/spez/submitted"));
        assertNull(RAllRecentVisits.subredditName(null));
    }

    @Test
    public void picksRedditsDatabaseForTheAccount() {
        assertEquals("reddit_db_someone", RAllRecentVisits.databaseName("someone", "anon", false));
        assertEquals("reddit_db_anonymous", RAllRecentVisits.databaseName("anon", "anon", false));
        assertEquals("reddit_db_anonymous", RAllRecentVisits.databaseName(null, "anon", false));
        assertNull(RAllRecentVisits.databaseName("someone", "anon", true));
        assertNull(RAllRecentVisits.databaseName("anon", "anon", true));
    }
}
