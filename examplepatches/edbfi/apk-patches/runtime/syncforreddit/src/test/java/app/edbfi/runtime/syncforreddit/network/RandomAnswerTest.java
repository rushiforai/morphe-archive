// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.junit.Test;

/** Sync's claim on the endpoint and what its parser reads; the picks are tested in the shared behaviour. */
public final class RandomAnswerTest {
    @Test
    public void ownsOnlyTheRandomEndpoint() {
        assertTrue(RandomAnswer.handles("https://oauth.reddit.com/r/random.json"));
        assertTrue(RandomAnswer.handles("https://oauth.reddit.com/r/random.json?raw_json=1"));
        assertFalse(RandomAnswer.handles("https://oauth.reddit.com/r/randnsfw.json"));
        assertFalse(RandomAnswer.handles("https://oauth.reddit.com/r/random/hot.json"));
        assertFalse(RandomAnswer.handles("https://oauth.reddit.com/r/randomthings.json"));
        assertFalse(RandomAnswer.handles(null));
    }

    @Test
    public void namesTheSubredditWhereSyncReadsIt() throws Exception {
        JSONObject listing = new JSONObject(new String(RandomAnswer.listing("pics"), StandardCharsets.UTF_8));
        assertEquals("pics", listing.getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data").getString("subreddit"));
    }
}
