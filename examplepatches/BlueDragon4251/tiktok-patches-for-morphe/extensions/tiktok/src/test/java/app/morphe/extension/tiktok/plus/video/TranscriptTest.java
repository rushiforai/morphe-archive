package app.morphe.extension.tiktok.plus.video;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TranscriptTest {
    @Test public void vttIncludesSpanningSearchAndReadableTime() {
        Transcript t = Transcript.parseTimedText("\uFEFFWEBVTT\r\n\r\n1\r\n"
                + "00:00:04.500 --> 00:00:06.950 align:start\r\n<b>Im Café</b>\r\n\r\n"
                + "00:07.000 --> 00:08.500\r\nmit dir\r\nund mir\r\n");
        assertEquals(2, t.find("").size());
        List<Transcript.Cue> results = t.find("CAFE mit");
        assertEquals(1, results.size());
        assertEquals("00:04   Im Café mit dir und mir", results.get(0).toString());
        assertEquals(2500, results.get(0).jumpTo());
        assertEquals(8500, results.get(0).end);
        assertTrue(t.find("not in this video").isEmpty());
        assertTrue(t.find("!!!").isEmpty());
    }

    @Test public void srtSortsFirstLineAndIgnoresMalformedCues() {
        Transcript t = Transcript.parseTimedText("12\n01:13:04,250 --> 01:13:06,000\nTwo &amp; three\n\n"
                + "00:01,040 --> 00:02,200\nOne\n\n"
                + "00:04,030 --> 00:03,999\nBackwards\n\n00:20,000 --> 00:21,000\n");
        List<Transcript.Cue> lines = t.find("");
        assertEquals(2, lines.size());
        assertEquals(0, lines.get(0).jumpTo());
        assertEquals(4384250, lines.get(1).start);
        assertEquals("Two & three", lines.get(1).text);
        assertTrue(t.find("one two").isEmpty());
        assertTrue(t.find("backwards").isEmpty());
    }

    @Test public void failedSeekCannotTriggerReplayDuringLaterPlayback() {
        PlaybackBridge.Replay once = new PlaybackBridge.Replay(new Transcript.Cue(13000, 14700, "Game"));
        assertFalse(once.due(110, 200));
        assertFalse(once.due(11000, 11000));
        assertTrue(once.finished());
        assertFalse(once.due(14750, 14750));
    }

    @Test public void replayDoesNotStealManualScrubsOrJumpTwice() {
        Transcript.Cue cue = new Transcript.Cue(5000, 8100, "Example");
        PlaybackBridge.Replay once = new PlaybackBridge.Replay(cue);
        assertFalse(once.due(50000, 200));
        assertFalse(once.due(3100, 320));
        assertFalse(once.due(8050, 5270));
        assertTrue(once.due(8150, 5370));
        assertTrue(once.finished());
        assertFalse(once.due(8160, 5380));
        PlaybackBridge.Replay scrub = new PlaybackBridge.Replay(cue);
        assertFalse(scrub.due(3500, 200));
        assertFalse(scrub.due(17500, 320));
        assertTrue(scrub.finished());
    }
}
