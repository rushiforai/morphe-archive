// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RedditHostTest {
    @Test
    public void matchesRedditAndItsSubdomains() {
        for (String host : new String[] {"reddit.com", "www.reddit.com", "two.labels.reddit.com", "OAuth.Reddit.COM"}) {
            assertTrue(host, RedditHost.matches(host));
        }
        for (String host : new String[] {null, "", "notreddit.com", "reddit.com.example", "reddit.com.", "redd.it"}) {
            assertFalse(host, RedditHost.matches(host));
        }
    }
}
