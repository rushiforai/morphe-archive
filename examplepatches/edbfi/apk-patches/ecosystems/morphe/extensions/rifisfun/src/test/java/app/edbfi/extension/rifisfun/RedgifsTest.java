// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class RedgifsTest {
    @Test
    public void lowercasesGifIds() {
        assertEquals("peskyshinyharvestmouse", Redgifs.gifId("PeskyShinyHarvestmouse"));
        assertEquals("peskyshinyharvestmouse", Redgifs.gifId("peskyshinyharvestmouse"));
    }

    @Test
    public void leavesAnythingElseAsItWas() {
        assertNull(Redgifs.gifId(null));
        assertEquals("", Redgifs.gifId(""));
        assertEquals("a/../B", Redgifs.gifId("a/../B"));
        assertEquals("Ab?c=D", Redgifs.gifId("Ab?c=D"));
    }

    @Test
    public void keepsEveryPinWhileOff() {
        String[] pins = {"sha256/tW414jMTEv8eiREyGosB7+NM00aeAZNfh3/S6jggn7s="};
        assertSame(pins, Redgifs.pins("api.redgifs.com", pins));
        assertSame(pins, Redgifs.pins("api.redgifs.com", pins, false));
    }

    @Test
    public void unpinsApiRedgifsComWhileOn() {
        String[] pins = {"sha256/YLh1dUR9y6Kja30RrAn7JKnbQG/uEtLMkBgFF2Fuihg="};
        assertEquals(0, Redgifs.pins("api.redgifs.com", pins, true).length);
        assertSame(pins, Redgifs.pins("api.redditisfun.com", pins, true));
    }
}
