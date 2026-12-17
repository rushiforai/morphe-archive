package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** canvas.md §3 rule 12: YouTube's bracketed tags leave Apple's search title; other brackets stay (the PC's appleTitle cases). */
public class AppleTitleTest {
    @Test
    public void audioTagLeaves() {
        assertEquals("Which One", AppleCanvas.appleTitle("Which One (Audio)"));
    }

    @Test
    public void severalWordsSquareBracketsAnyCase() {
        assertEquals("Song", AppleCanvas.appleTitle("Song [OFFICIAL Music Video] (Lyric Video) (Visualizer)"));
        assertEquals("Song", AppleCanvas.appleTitle("Song (4K) [M/V] (HD)"));
    }

    @Test
    public void otherBracketsStay() {
        assertEquals("Song (Remix) (feat. B) (Live Audio)", AppleCanvas.appleTitle("Song (Remix) (feat. B) (Live Audio)"));
        assertEquals("Song ( )", AppleCanvas.appleTitle("Song ( )"));
    }

    @Test
    public void tagsOnlyKeptAsIs() {
        assertEquals("(Official Audio)", AppleCanvas.appleTitle("(Official Audio)"));
        assertEquals("", AppleCanvas.appleTitle(null));
    }

    @Test
    public void tagThenOtherText() {
        assertEquals("Song - Live", AppleCanvas.appleTitle("Song (Official Video) - Live"));
    }
}
