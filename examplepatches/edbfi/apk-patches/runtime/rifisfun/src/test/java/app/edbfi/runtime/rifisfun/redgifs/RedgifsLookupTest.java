// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.redgifs;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import app.edbfi.behaviour.net.http.Http;
import com.andrewshu.android.reddit.browser.gfycat.redgifs.RedgifsItem;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class RedgifsLookupTest {
    @Test
    public void lowercasesGifIds() {
        assertEquals("peskyshinyharvestmouse", RedgifsLookup.gifId("PeskyShinyHarvestmouse"));
        assertEquals("peskyshinyharvestmouse", RedgifsLookup.gifId("peskyshinyharvestmouse"));
    }

    @Test
    public void leavesAnythingElseAsItWas() {
        assertNull(RedgifsLookup.gifId(null));
        assertEquals("", RedgifsLookup.gifId(""));
        assertEquals("a/../B", RedgifsLookup.gifId("a/../B"));
        assertEquals("Ab?c=D", RedgifsLookup.gifId("Ab?c=D"));
    }

    private static void assertPassesThrough(String reply) throws IOException {
        byte[] body = reply.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(body, Http.read(RedgifsLookup.reply(new ByteArrayInputStream(body)), body.length));
    }

    private static RedgifsItem gif(String id) {
        return new RedgifsItem() {
            @Override
            public String getId() {
                return id;
            }
        };
    }

    @Test
    public void learnsFromTheReplyWhichGifsHaveSound() throws IOException {
        assertPassesThrough("{\"gif\":{\"id\":\"loud\",\"hasAudio\":true,\"urls\":{}}}");
        assertPassesThrough("{\"gif\":{\"id\":\"silent\",\"hasAudio\":false,\"urls\":{}}}");
        assertTrue(RedgifsLookup.hasSound(gif("loud")));
        assertFalse(RedgifsLookup.hasSound(gif("silent")));
        assertFalse(RedgifsLookup.hasSound(null));
    }

    @Test
    public void leavesAnUnexpectedReplyToRif() throws IOException {
        assertPassesThrough("");
        assertPassesThrough("<html>");
    }

    @Test
    public void unpinsOnlyApiRedgifsCom() {
        String[] pins = {"sha256/YLh1dUR9y6Kja30RrAn7JKnbQG/uEtLMkBgFF2Fuihg="};
        assertEquals(0, RedgifsLookup.pins("api.redgifs.com", pins).length);
        assertSame(pins, RedgifsLookup.pins("api.redditisfun.com", pins));
    }
}
