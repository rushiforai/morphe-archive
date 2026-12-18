package app.streamiocast.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.Test;

public class VttTest {
    /** One cue a second, as Stremio's server writes WebVTT. */
    private static String perSecond(int count) {
        StringBuilder out = new StringBuilder("WEBVTT\n\n");
        for (int s = 0; s < count; s++) {
            out.append(s).append('\n').append(Vtt.time(s * 1000L)).append(" --> ").append(Vtt.time(s * 1000L + 1000))
                    .append("\nline ").append(s).append("\n\n");
        }
        return out.toString();
    }

    @Test
    public void parsesSrtAndVttTimesAndSortsCues() {
        List<Vtt.Cue> cues = Vtt.parse("WEBVTT\r\n\r\n2\r\n00:00:05,500 --> 00:00:07,000\r\nSecond\r\n\r\n"
                + "1\n01:02.250 --> 01:03.000 line:90%\nFirst\nTwo lines\n\nNOTE no times\n\n3\n00:00:09.000 --> 00:00:10.000\n\n");
        assertEquals(2, cues.size());
        assertEquals(5_500, cues.get(0).startMs);
        assertEquals(62_250, cues.get(1).startMs);
        assertEquals(" line:90%", cues.get(1).settings);
        assertEquals("First\nTwo lines", cues.get(1).text);
    }

    @Test
    public void windowStaysUnderTheSizeAndSaysWhereItEnds() {
        List<Vtt.Cue> cues = Vtt.parse(perSecond(7200));
        Vtt.Window window = Vtt.window(cues, 600_000, 36_000);
        assertTrue(window.vtt.getBytes(StandardCharsets.UTF_8).length <= 36_000);
        assertTrue(window.vtt, window.vtt.startsWith("WEBVTT\n\n600\n00:10:00.000 --> 00:10:01.000\nline 600\n\n"));
        // Each cue is about 47 bytes: some 12 minutes in one message.
        assertTrue(String.valueOf(window.toMs), window.toMs > 600_000 + 10 * 60_000);
        List<Vtt.Cue> sent = Vtt.parse(window.vtt);
        assertEquals(window.toMs, sent.get(sent.size() - 1).endMs);
        assertEquals(Long.MAX_VALUE, Vtt.window(cues, 7_190_000, 36_000).toMs);
    }

    @Test
    public void aCueStillOnScreenIsInTheWindow() {
        List<Vtt.Cue> cues = Vtt.parse("WEBVTT\n\n00:00:10.000 --> 00:00:20.000\nLong\n\n00:00:30.000 --> 00:00:31.000\nNext\n\n");
        assertEquals(2, Vtt.window(cues, 15_000, 36_000).cues);
        assertEquals(1, Vtt.window(cues, 20_000, 36_000).cues);
    }

    @Test
    public void shiftsForAConvertedStream() {
        List<Vtt.Cue> cues = Vtt.shift(Vtt.parse(perSecond(1100)), 1_014_000);
        assertEquals(0, cues.get(0).startMs);
        assertEquals("line 1014", cues.get(0).text);
        assertEquals("line 1016", Vtt.parse(Vtt.window(cues, 2_300, 36_000).vtt).get(0).text);
    }
}
