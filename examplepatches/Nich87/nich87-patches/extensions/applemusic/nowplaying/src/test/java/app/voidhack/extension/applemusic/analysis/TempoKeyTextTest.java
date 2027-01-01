package app.voidhack.extension.applemusic.analysis;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TempoKeyTextTest {
    private static JSONObject key(String tonic, String mode) throws Exception {
        JSONObject main = new JSONObject().put("tonic", tonic).put("mode", mode);
        return new JSONObject().put("key", new JSONObject().put("main", main));
    }

    private static JSONObject beats(long... times) throws Exception {
        return new JSONObject().put("beats", new JSONObject().put("beatsInMilliseconds", new JSONArray(times)));
    }

    @Test public void roundsMainBpmAndFormatsSharpMajorAndFlatMinor() throws Exception {
        assertEquals("128 BPM · F♯ major", TempoKeyText.format(key("F#", "major")
                .put("bpm", new JSONObject().put("main", 127.5))));
        assertEquals("87 BPM · B♭ minor", TempoKeyText.format(key("Bb", "minor")
                .put("bpm", new JSONObject().put("main", 87.49))));
    }

    @Test public void mainTempoTakesPrecedenceOverBeatGrid() throws Exception {
        assertEquals("101 BPM", TempoKeyText.format(beats(0, 500, 1000, 1500, 2000, 2500, 3000, 3500, 4000)
                .put("bpm", new JSONObject().put("main", 101))));
    }

    @Test public void derivesTempoFromMedianOfValidIntervalsWhenMainIsMissing() throws Exception {
        // The middle two gaps are 450 and 550 ms. A long final gap should not skew the result.
        assertEquals("120 BPM", TempoKeyText.format(beats(0, 300, 700, 1150, 1150, 1600, 2150, 2700, 3300, 6000)
                .put("bpm", new JSONObject())));
    }

    @Test public void rejectsInsufficientBeatData() throws Exception {
        assertEquals("", TempoKeyText.format(beats(0, 500, 1000, 1500, 1500, 2000, 2500, 3000, 3500)));
        assertEquals("", TempoKeyText.format(beats(0, 500)));
    }

    @Test public void sortsAndDeduplicatesBeatsBeforeCountingIntervals() throws Exception {
        assertEquals("120 BPM", TempoKeyText.format(beats(0, 1000, 500, 2000, 1500,
                4000, 3000, 3500, 2500, 1500, 500, -1000)));
        assertEquals("", TempoKeyText.format(beats(0, 500, 1000, 0, 500, 1000, 0, 500, 1000, 0, 500, 1000)));
    }

    @Test public void usesTheMiddleGapForOddCountsAndIgnoresNonFiniteBeats() throws Exception {
        // Nine gaps with a single 500 ms interval between four shorter and four longer gaps.
        JSONObject grid = beats(100, 400, 700, 1000, 1300, 1800, 2500, 3200, 3900, 4600);
        grid.getJSONObject("beats").getJSONArray("beatsInMilliseconds").put("NaN").put("Infinity").put(-800);
        assertEquals("120 BPM", TempoKeyText.format(grid));
    }

    @Test public void omitsAbsentFieldsAndPreservesExistingAccidentals() throws Exception {
        assertEquals("A minor", TempoKeyText.format(key("A", "minor")));
        assertEquals("C♯ major", TempoKeyText.format(key("C♯", "major")));
        assertEquals("E♭ major", TempoKeyText.format(key("E♭", "major")));
        assertEquals("", TempoKeyText.format(null));
        assertEquals("", TempoKeyText.format(new JSONObject()));
    }

    @Test public void rejectsInvalidTonicOrModeWithoutLosingTempo() throws Exception {
        assertEquals("", TempoKeyText.format(key("H", "major")));
        assertEquals("", TempoKeyText.format(key("C##", "minor")));
        assertEquals("112 BPM", TempoKeyText.format(key("D", "unknown")
                .put("bpm", new JSONObject().put("main", 112))));
    }
}
