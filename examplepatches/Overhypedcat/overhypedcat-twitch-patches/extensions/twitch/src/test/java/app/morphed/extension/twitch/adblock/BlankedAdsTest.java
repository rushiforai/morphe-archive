package app.morphed.extension.twitch.adblock;

import app.morphed.extension.twitch.Playlists;
import app.morphed.extension.twitch.hls.MediaPlaylist;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class BlankedAdsTest {
    @Test
    public void theBlankIsAnMp4() {
        byte[] blank = BlankedAds.blank();
        assertEquals("ftyp", new String(blank, 4, 4, StandardCharsets.US_ASCII));
        assertEquals(1137, blank.length);
    }

    @Test
    public void onlyTheAdsSegmentsAreServedEmptyWhateverTheirQuery() {
        BlankedAds blanked = new BlankedAds();
        String text = Playlists.media("n", 100, "llaa", true);
        blanked.add("https://weaver.example/n.m3u8", MediaPlaylist.parse(text, "https://weaver.example/n.m3u8"));
        assertNotNull(blanked.answer("https://edge.example/ads/n103.ts?sig=1"));
        assertNull(blanked.answer(Playlists.segment("n", 101)));
    }

    @Test
    public void aRelativeSegmentIsMatchedByWhereThePlayerAsksForIt() {
        BlankedAds blanked = new BlankedAds();
        String text = Playlists.media("n", 100, "llaa", true).replace("https://edge.example/ads/", "ads/");
        blanked.add("https://weaver.example/v1/n.m3u8", MediaPlaylist.parse(text, "https://weaver.example/v1/n.m3u8"));
        assertNotNull(blanked.answer("https://weaver.example/v1/ads/n103.ts"));
    }

    @Test
    public void oldOnesAreForgotten() {
        BlankedAds blanked = new BlankedAds();
        for (int i = 0; i < BlankedAds.MAX + 10; i += 2) {
            String text = Playlists.media("n", i, "aa", true);
            blanked.add("https://weaver.example/n.m3u8", MediaPlaylist.parse(text, "https://weaver.example/n.m3u8"));
        }
        assertNull(blanked.answer("https://edge.example/ads/n0.ts"));
        assertNotNull(blanked.answer("https://edge.example/ads/n" + (BlankedAds.MAX + 9) + ".ts"));
    }
}
