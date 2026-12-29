// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class NamedLinksTest {
    @Test
    public void stripsQueriesAndFragments() {
        assertEquals("https://www.reddit.com/r/pics/", NamedLinks.plain("https://www.reddit.com/r/pics/?utm_source=share#a"));
        assertEquals("https://www.reddit.com/r/pics", NamedLinks.plain("https://www.reddit.com/r/pics#a?b"));
        assertEquals("/r/pics", NamedLinks.plain("/r/pics?a=/b"));
        assertEquals("u/spez", NamedLinks.plain("u/spez?"));
    }

    @Test
    public void readsRedditsAddressesAsHttpsWww() {
        for (String host : new String[] {"", "www.", "m.", "np.", "old.", "new.", "sh.", "i.", "amp.", "de.", "pt-br.", "NP."}) {
            assertEquals(host, "https://www.reddit.com/r/pics/", NamedLinks.plain("http://" + host + "reddit.com/r/pics/"));
        }
        assertEquals("https://www.reddit.com/r/pics", NamedLinks.plain("https://np.reddit.com/r/pics?a=b|c"));
    }

    @Test
    public void keepsOtherLinksAndSyncsOwnNames() {
        for (String link : new String[] {"/r/pics", "https://oauth.reddit.com/r/pics", "https://preview.reddit.com/r/pics",
                "https://np.notreddit.com/r/pics", "https://np.reddit.com.example.org/r/pics",
                "https://example.org/np.reddit.com/r/pics", "pics", "", "np.reddit.com", "subs-search######cats",
                "subs-search######r/pics?", "subs-search######https://np.reddit.com/r/pics", "user###Overview###spez###null"}) {
            assertSame(link, NamedLinks.plain(link));
        }
        assertNull(NamedLinks.plain(null));
    }
}
