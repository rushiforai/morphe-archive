package app.streamiocast.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class FfmpegTest {
    private static String probe(String video, String audio) {
        return "{\"streams\":["
                + (video != null ? "{\"track\":\"video\",\"codec\":\"" + video + "\"}," : "")
                + (audio != null ? "{\"track\":\"audio\",\"codec\":\"" + audio + "\",\"channels\":6}," : "")
                + "{\"track\":\"subtitle\",\"codec\":\"subrip\"}],\"format\":{\"duration\":5025.37}}";
    }

    @Test
    public void convertsDolbyAndDtsAudio() {
        assertNull(Ffmpeg.whyNotConvert(probe("h264", "eac3")));
        assertNull(Ffmpeg.whyNotConvert(probe("hevc", "ac3")));
        assertNull(Ffmpeg.whyNotConvert(probe("h264", "dts")));
        assertNull(Ffmpeg.whyNotConvert(probe("av1", "truehd")));
    }

    @Test
    public void leavesAudioTheChromecastPlays() {
        assertEquals("not needed, the audio is aac", Ffmpeg.whyNotConvert(probe("h264", "aac")));
        assertEquals("not needed, the audio is opus", Ffmpeg.whyNotConvert(probe("vp9", "opus")));
        assertEquals("the stream has no audio", Ffmpeg.whyNotConvert(probe("h264", null)));
    }

    @Test
    public void copiesAnyVideo() {
        // The video is copied as it is: a Chromecast that cannot play it could not play the original either.
        assertNull(Ffmpeg.whyNotConvert(probe("mpeg4", "ac3")));
        assertEquals("the stream has no video", Ffmpeg.whyNotConvert(probe(null, "ac3")));
    }

    @Test
    public void durationFromTheProbe() {
        assertEquals(5_025_370, Ffmpeg.durationMs(probe("h264", "eac3")));
        assertEquals(0, Ffmpeg.durationMs("{\"streams\":[]}"));
        assertEquals(0, Ffmpeg.durationMs("<html>"));
    }

    @Test
    public void badProbe() {
        assertEquals("could not read the stream's codecs", Ffmpeg.whyNotConvert("<html>"));
    }
}
