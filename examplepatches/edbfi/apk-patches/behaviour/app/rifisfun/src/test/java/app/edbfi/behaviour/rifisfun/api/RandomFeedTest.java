// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class RandomFeedTest {
    private static final String API = "https://oauth.reddit.com";

    private static String pics(String url) {
        return RandomFeed.parse(url).of("pics");
    }

    @Test
    public void keepsTheSortAndQuery() {
        assertEquals(API + "/r/pics", pics(API + "/r/random"));
        assertEquals(API + "/r/pics/", pics(API + "/r/random/"));
        assertEquals(API + "/r/pics.json", pics(API + "/r/random.json"));
        assertEquals(API + "/r/pics/.json?limit=25&raw_json=1", pics(API + "/r/random/.json?limit=25&raw_json=1"));
        assertEquals(API + "/r/pics/top/.json?t=week&q=a%26b", pics(API + "/r/random/top/.json?t=week&q=a%26b"));
        assertEquals(API + "/r/pics/hot", pics(API + "/r/Random/hot"));
    }

    @Test
    public void leavesEveryOtherRequestAlone() {
        for (String url : new String[] {null, "", "not a url", API, API + "/r/randnsfw/.json", API + "/r/random_nsfw/.json",
                API + "/r/randomthings/.json", API + "/r/random/about.json", API + "/r/random/comments/abc.json",
                API + "/r/random/search.json?q=a", API + "/r/pics/random.json", API + "/random.json", API + "/r/R/random",
                "https://example.com/r/random/.json", "https://oauth.reddit.com@example.com/r/random"}) {
            assertNull(url, RandomFeed.parse(url));
        }
    }
}
