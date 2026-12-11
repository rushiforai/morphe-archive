/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RAllFormatTest {
    @Test
    public void formatsCountsLikeReddit() {
        assertEquals("999", RAllFormat.formatCount(999));
        assertEquals("1K", RAllFormat.formatCount(1000));
        assertEquals("2.5K", RAllFormat.formatCount(2557));
        assertEquals("37K", RAllFormat.formatCount(37012));
        assertEquals("1.2M", RAllFormat.formatCount(1_234_567));
    }

    @Test
    public void formatsRelativeAge() {
        assertEquals("now", RAllFormat.timeAgo(1000, 1030));
        assertEquals("5m", RAllFormat.timeAgo(0, 300));
        assertEquals("3h", RAllFormat.timeAgo(0, 3 * 3600 + 10));
        assertEquals("2d", RAllFormat.timeAgo(0, 2 * 86400));
    }

    @Test
    public void buildsFeedUrlWithTimeOnlyForTopAndControversial() {
        assertEquals("https://oauth.reddit.com/r/all/hot.json?raw_json=1&limit=25&sr_detail=1",
            RAllFormat.buildFeedUrl("https://oauth.reddit.com", "hot", "week", null));
        assertEquals("https://oauth.reddit.com/r/all/top.json?raw_json=1&limit=25&sr_detail=1&t=week&after=t3_x",
            RAllFormat.buildFeedUrl("https://oauth.reddit.com", "top", "week", "t3_x"));
        assertEquals("Top · This Week", RAllFormat.sortLabel("top", "week"));
        assertEquals("Hot", RAllFormat.sortLabel("hot", "week"));
    }

    @Test
    public void userListingsUseSortParameter() {
        assertEquals("https://oauth.reddit.com/user/spez/submitted.json?raw_json=1&limit=25&sr_detail=1&sort=top&t=week",
            RAllFormat.buildListingUrl("https://oauth.reddit.com", "/user/spez/submitted", "top", "week", null));
        assertEquals("https://oauth.reddit.com/user/spez/submitted.json?raw_json=1&limit=25&sr_detail=1&sort=hot",
            RAllFormat.buildListingUrl("https://oauth.reddit.com", "/user/spez/submitted", "rising", "day", null));
        assertEquals("u/spez", RAllFormat.pathTitle("/user/spez/submitted"));
        assertEquals("r/pics", RAllFormat.pathTitle("/r/pics"));
    }
}
