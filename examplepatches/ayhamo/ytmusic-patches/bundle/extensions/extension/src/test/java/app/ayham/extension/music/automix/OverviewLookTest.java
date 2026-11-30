package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The Automix overview's look (editor.md §14): the Camelot pill, the length pill, the waveform columns. */
public class OverviewLookTest {
    @Test
    public void theCamelotPillTakesTheAnalysisCodeElseTheKeyNamesTable() {
        assertEquals("2B", Overview.camelot(2, 'B', "F# major", 0.9));
        // rule 8's table, from the key name when there is no code
        assertEquals("2B", Overview.camelot(0, (char) 0, "F# major", 0.9));
        assertEquals("2B", Overview.camelot(0, (char) 0, "Gb major", 0.9));
        assertEquals("8B", Overview.camelot(0, (char) 0, "C major", 0.9));
        assertEquals("8A", Overview.camelot(0, (char) 0, "A minor", 0.9));
        assertEquals("1A", Overview.camelot(0, (char) 0, "Ab minor", 0.9));
        assertEquals("6A", Overview.camelot(0, (char) 0, "G minor", 0.9));
        assertEquals("10A", Overview.camelot(0, (char) 0, "B minor", 0.9));
        assertEquals("3A", Overview.camelot(0, (char) 0, "Bb minor", 0.9));
        assertEquals("12B", Overview.camelot(0, (char) 0, "E major", 0.9));
        // the analyser's own names (BeatGrid.camelot): flats and sharps as signs, "maj" and "min"
        assertEquals("2A", Overview.camelot(0, (char) 0, "E♭ minor", 0.9));
        assertEquals("2A", Overview.camelot(0, (char) 0, "Eb min", 0.9));
        assertEquals("2B", Overview.camelot(0, (char) 0, "F♯ maj", 0.9));
        assertEquals("1A", Overview.camelot(0, (char) 0, "ab minor", 0.9));
        assertNull(Overview.camelot(0, (char) 0, "C", 0.9));
        assertNull(Overview.camelot(0, (char) 0, "C dorian", 0.9));
        // no key, or a key under the confidence keys are shown at: no pill
        assertNull(Overview.camelot(0, (char) 0, null, 0.9));
        assertNull(Overview.camelot(0, (char) 0, "H major", 0.9));
        assertNull(Overview.camelot(2, 'B', "F# major", 0.49));
        assertEquals("2B", Overview.camelot(2, 'B', "F# major", 0.5));
    }

    private static Overview blend(int bars, double D) {
        Overview o = new Overview();
        o.plan = new Planner.Plan();
        o.plan.style = "blend";
        o.plan.bars = bars;
        o.D = D;
        return o;
    }

    private static MixOverride edit(String preset, int bars) {
        MixOverride ov = new MixOverride();
        ov.preset = preset;
        ov.bars = bars;
        return ov;
    }

    @Test
    public void theLengthPillReadsTheBarsAskedElseThePlansElseItsSeconds() {
        assertEquals("Auto · 8 bars", blend(8, 16).pillText(null));
        assertEquals("16 bars", blend(8, 16).pillText(edit(null, 16)));
        // a crossfade-style plan has no bars: its seconds
        Overview fade = blend(0, 12.34);
        fade.plan.style = "crossfade";
        assertEquals("12.3 s", fade.pillText(null));
        assertEquals("12.3 s", fade.pillText(edit(null, 8)));
        // a Loop pick: its loop's bars, no "Auto"
        Overview loop = blend(0, 20);
        loop.loop = new Planner.LoopPlan();
        loop.loop.totalBars = 6;
        assertEquals("6 bars", loop.pillText(edit("loop", 0)));
        assertEquals("Auto · 6 bars", loop.pillText(null));
        Overview none = new Overview();
        none.why = "Nothing is playing";
        assertEquals("Auto", none.pillText(null));
    }

    @Test
    public void aWaveformColumnIsItsLoudestMomentAnd50MsEachSide() {
        Waves.Wave w = new Waves.Wave();
        Waves.Seg s = new Waves.Seg();
        s.start = 10;
        s.low = new float[40];
        s.mid = new float[40];
        s.high = new float[40];
        s.low[20] = 0.8f;   // 10.5 s
        s.mid[23] = 0.4f;   // 10.575 s
        s.high[30] = 0.9f;  // 10.75 s
        w.segs.add(s);
        float[] v = new float[3];
        // 10.5 to 10.53 s: frames 20, 21, and 18..23 with 50 ms each side
        assertTrue(w.peaks(10.5, 10.53, v));
        assertEquals(0.8f, v[0], 0);
        assertEquals(0.4f, v[1], 0);
        assertEquals(0f, v[2], 0);
        // the peak at 10.75 s reaches a column ending 50 ms before it, not one 75 ms before
        assertTrue(w.peaks(10.65, 10.71, v));
        assertEquals(0.9f, v[2], 0);
        assertTrue(w.peaks(10.6, 10.674, v));
        assertEquals(0f, v[2], 0);
        // nothing decoded there
        assertFalse(w.peaks(30, 31, v));
    }

    /** §14 rule 2: a song not analysed has no BPM and no pill, but its duration when the player knows it. */
    @Test
    public void aSongNotAnalysedStillShowsItsDuration() {
        Overview.SongTags none = Overview.songTags(null, 200);
        assertNull(none.bpm);
        assertNull(none.camelot);
        assertEquals("3:20", none.duration);
        assertNull(Overview.songTags(null, Double.NaN).duration);
        Analysis a = new Analysis();
        a.bpm = 123.6;
        a.durationSec = 61;
        a.keyName = "F# major";
        a.keyConfidence = 0.8;
        Overview.SongTags t = Overview.songTags(a, 200);
        assertEquals("124 BPM", t.bpm);
        assertEquals("2B", t.camelot);
        assertEquals("F# major", t.keyName);
        // the analysis' length first
        assertEquals("1:01", t.duration);
        a.durationSec = Double.NaN;
        assertEquals("3:20", Overview.songTags(a, 200).duration);
    }
}
