package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.Test;

/** A video loop's side files go with it, and a visitor id whose streams stop early is noticed. */
public class DownloadCanvasTest {
    @Test
    public void aLoopsCropAndInfoGoWithIt() {
        File[] s = VideoCanvas.besides(new File("mv_a.mp4"));
        assertEquals("mv_a.crop", s[0].getName());
        assertEquals("mv_a.info", s[1].getName());
        assertEquals(0, VideoCanvas.besides(new File("clip.m4s")).length);
    }

    @Test
    public void morphesSearchForMissingLyricsSkipsTheSongsSavedWithout() {
        java.util.List<String> all = java.util.Arrays.asList("a", "b", "c");
        assertEquals(java.util.Arrays.asList("a", "c"), DownloadChoice.wanted(all, java.util.Collections.singleton("b")));
        assertEquals(all, DownloadChoice.wanted(all, java.util.Collections.emptySet()));
    }

    @Test
    public void onlyYouTubesApiRequestsCarryTheAccount() {
        assertTrue(AudioStream.innertube("https://youtubei.googleapis.com/youtubei/v1/next?key=x"));
        assertFalse(AudioStream.innertube("https://www.youtube.com/generate_204"));
        assertFalse(AudioStream.innertube("not a url"));
        assertFalse(AudioStream.innertube(null));
    }

    @Test
    public void lyricsWithNoIdAreOnlyThePlayingSongs() {
        assertTrue(LyricTiming.isFor("playing", "", "playing"));
        assertFalse(LyricTiming.isFor("ahead", "", "playing"));
        assertFalse(LyricTiming.isFor("ahead", "", null));
        assertTrue(LyricTiming.isFor("ahead", "ahead", "playing"));
        assertFalse(LyricTiming.isFor("playing", "ahead", "playing"));
    }

    @Test
    public void streamsThatStopEarlyAreNoticed() {
        assertTrue(VideoCanvas.stopsEarly("x?a=1&pcm2=yes"));
        assertTrue(VideoCanvas.stopsEarly("x?pcm2=yes&c=2"));
        assertFalse(VideoCanvas.stopsEarly("x?a=1&pcm2=no"));
        assertFalse(VideoCanvas.stopsEarly(""));
    }
}
