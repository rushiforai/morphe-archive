package app.ayham.extension.music.addons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

/** protocol.md §7, credit versions: the aside's names are read against the credit folded, as artists are (§7 rule 5). */
public class CreditVersionTest {
    @Test
    public void anAccentOnOneSideOnlyIsStillTheCredit() {
        assertTrue(TrackMatcher.parseTitle("Halo (Beyonce Version)", "Beyoncé").versions.isEmpty());
        assertTrue(TrackMatcher.parseTitle("Halo (Beyoncé Version)", "Beyonce").versions.isEmpty());
        assertTrue(TrackMatcher.parseTitle("Simarik (Tarkan Version)", "Tarkan").versions.isEmpty());
    }

    @Test
    public void anotherWordStillMakesItAVersion() {
        assertEquals(Collections.singleton("version"), TrackMatcher.parseTitle("Halo (Beyonce Fan Version)", "Beyoncé").versions);
    }

    /** The, with and feat may join the names (audit 2026-11-28). */
    @Test
    public void joiningWordsBetweenTheNames() {
        assertTrue(TrackMatcher.parseTitle("Home (The Lumineers with Ana Version)", "The Lumineers, Ana").versions.isEmpty());
        assertTrue(TrackMatcher.parseTitle("Home (Lumineers feat Ana Version)", "The Lumineers feat. Ana").versions.isEmpty());
    }

    /** A version or noise word is never a name: "(Karaoke Kings Version)" stays a karaoke take. */
    @Test
    public void aVersionWordInTheCreditKeepsItATake() {
        assertTrue(TrackMatcher.parseTitle("Dreams (Karaoke Kings Version)", "Stevie Lane, Karaoke Kings").versions.contains("karaoke"));
        assertTrue(!TrackMatcher.parseTitle("Dreams (Official Kings Version)", "Official Kings").versions.isEmpty());
    }

    /** Scored against YouTube (M2): each name must also be on the YouTube side, accents folded (audit of 15fd97f). */
    @Test
    public void theNamesMustBeOnTheYouTubeSideToo() {
        // YouTube: "Dream On Me (Official - Suzy)" by Lumen
        String yt = "Dream On Me (Official - Suzy) Lumen";
        assertTrue(TrackMatcher.parseTitle("Dream On Me (Suzy Version)", "Lumen, Suzy", yt).versions.isEmpty());
        assertEquals(Collections.singleton("version"), TrackMatcher.parseTitle("Dream On Me (Baekhyun Version)", "Lumen, Baekhyun", yt).versions);
        // folded on both sides
        assertTrue(TrackMatcher.parseTitle("Halo (Beyonce Version)", "Beyoncé", "Halo Beyoncé").versions.isEmpty());
        assertTrue(TrackMatcher.parseTitle("Halo (Beyoncé Version)", "Beyonce", "Halo Beyonce").versions.isEmpty());
        // a YouTube side that names no one takes no credit version
        assertEquals(Collections.singleton("version"), TrackMatcher.parseTitle("Halo (Beyonce Version)", "Beyonce", "Halo").versions);
        // no YouTube side (a search query): not checked
        assertTrue(TrackMatcher.parseTitle("Dream On Me (Baekhyun Version)", "Lumen, Baekhyun", null).versions.isEmpty());
    }

    /** M2 through score(): the row naming YouTube's singer is the song, another singer's is another release. */
    @Test
    public void scoringChecksTheYouTubeSide() {
        TrackMatcher.Target t = new TrackMatcher.Target();
        t.title = "Dream On Me (Official - Suzy)";
        t.artist = "Lumen";
        TrackMatcher.Candidate same = new TrackMatcher.Candidate();
        same.title = "Dream On Me (Suzy Version)";
        same.artist = "Lumen, Suzy";
        TrackMatcher.Candidate other = new TrackMatcher.Candidate();
        other.title = "Dream On Me (Baekhyun Version)";
        other.artist = "Lumen, Baekhyun";
        Integer a = TrackMatcher.score(same, t), b = TrackMatcher.score(other, t);
        assertTrue(a != null && (b == null || a > b));
    }
}
