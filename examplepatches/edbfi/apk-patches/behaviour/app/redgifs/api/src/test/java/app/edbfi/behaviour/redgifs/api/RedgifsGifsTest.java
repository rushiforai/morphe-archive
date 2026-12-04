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

    @Test
    public void readsTheGifIdFromTheAppsUrl() {
        assertEquals("trainedmodestseagull",
                RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/trainedmodestseagull?user-addr=1.2.3.4&user-agent=x"));
        assertEquals("abc", RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/abc"));
        assertEquals("bothprivatepigeon", RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/BothPrivatePigeon?user-addr=x"));
        assertEquals("mixedcase", RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/MixedCase#top"));
        assertEquals("mixedcase", RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/MixedCase/"));
    }

    @Test
    public void rejectsOtherPaths() {
        assertNull(RedgifsGifs.idFromApiUrl(null));
        assertNull(RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/"));
        assertNull(RedgifsGifs.idFromApiUrl("https://api.redgifs.com/v2/gifs/../auth?x"));
        assertNull(RedgifsGifs.idFromApiUrl("https://api.redgifs.com/info"));
        assertNull(RedgifsGifs.idFromApiUrl("https://media.redgifs.com/Abc.mp4"));
    }
}
