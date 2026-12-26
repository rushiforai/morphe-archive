package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** A new user's lyrics order, in Morphe's provider ids (SungLyrics.DEFAULT_ORDER). */
public class LyricsOrderTest {
    @Test
    public void theOrderIsTheUsersList() {
        List<String> on = new ArrayList<>(), off = new ArrayList<>();
        for (String t : SungLyrics.DEFAULT_ORDER.split(",")) {
            if (t.isEmpty()) continue;
            if (t.startsWith("-")) off.add(t.substring(1));
            else on.add(t);
        }
        assertEquals(Arrays.asList("LrcRed", "bLyrics", "Unison", "Apple", "LyricsPlus", "Musixmatch", "LRCLIB",
                "SimpMusic", "Genius"), on);
        assertEquals(Arrays.asList("Captions", "Spotify", "YTMusic", "QQ", "NetEase", "KuGou", "Luna", "PetitLyrics", "AMLL", "LunaBeat", "Lyricify",
                "Deezer", "SpicyLyrics", "Kuwo"), off);
    }
}
