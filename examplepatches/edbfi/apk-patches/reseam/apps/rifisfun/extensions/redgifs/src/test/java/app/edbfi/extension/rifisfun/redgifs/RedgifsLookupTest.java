// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.redgifs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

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

    @Test
    public void unpinsOnlyApiRedgifsCom() {
        String[] pins = {"sha256/YLh1dUR9y6Kja30RrAn7JKnbQG/uEtLMkBgFF2Fuihg="};
        assertEquals(0, RedgifsLookup.pins("api.redgifs.com", pins).length);
        assertSame(pins, RedgifsLookup.pins("api.redditisfun.com", pins));
    }
}
