// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.links;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import com.android.volley.Response;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/** Which links and picks are taken; the picks themselves are tested in the shared behaviour. */
public final class RandomLinkTest {
    @Test
    public void takesOnlyRandom() {
        assertTrue(takes("random"));
        assertTrue(takes("Random"));
        for (String other : new String[] {"random_nsfw", "randnsfw", "randomthings", "random+pics", "pics", "", null}) {
            assertFalse(other, takes(other));
        }
    }

    @Test
    public void comparesFiltersAsSyncDoes() {
        List<String> filtered = Arrays.asList("AskReddit", null, "pics");
        assertTrue(RandomLink.isFiltered(filtered, "askreddit"));
        assertTrue(RandomLink.isFiltered(filtered, "pics"));
        assertFalse(RandomLink.isFiltered(filtered, "pic"));
        assertFalse(RandomLink.isFiltered(Collections.<String>emptyList(), "pics"));
    }

    private static boolean takes(String subreddit) {
        return RandomLink.isRandom(new Named(subreddit), "the link");
    }

    /** Sync, for which every link is to one subreddit. */
    private static final class Named implements RandomLink.Sync {
        private final String subreddit;

        Named(String subreddit) {
            this.subreddit = subreddit;
        }

        @Override
        public String subreddit(String link) {
            assertEquals("the link", link);
            return subreddit;
        }

        @Override
        public void request(Context application, Response.Listener<String> picked, Response.ErrorListener failed) {
            throw new AssertionError("Not asked for a pick");
        }

        @Override
        public List<String> filtered() {
            throw new AssertionError("Not asked for the filters");
        }

        @Override
        public void open(Activity activity, String url) {
            throw new AssertionError("Not asked to open " + url);
        }
    }
}
