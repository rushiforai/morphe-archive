// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.redgifs.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class RedgifsGifsTest {
    @Test
    public void lowercasesGifIds() {
        assertEquals("peskyshinyharvestmouse", RedgifsGifs.id("PeskyShinyHarvestmouse"));
        assertEquals("peskyshinyharvestmouse", RedgifsGifs.id("peskyshinyharvestmouse"));
        assertEquals("abc123", RedgifsGifs.id("ABC123"));
    }

    @Test
    public void refusesAnythingElse() {
        assertNull(RedgifsGifs.id(null));
        assertNull(RedgifsGifs.id(""));
        assertNull(RedgifsGifs.id("a/../B"));
        assertNull(RedgifsGifs.id("Ab?c=D"));
        assertNull(RedgifsGifs.id("Abc-mobile"));
        assertNull(RedgifsGifs.id("Äbc"));
    }
}
