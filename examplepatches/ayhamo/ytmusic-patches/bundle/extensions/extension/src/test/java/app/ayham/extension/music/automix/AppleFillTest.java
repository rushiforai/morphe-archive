package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;

import org.junit.Test;

/** apple-analysis.md rules 5.8 and 7 in Analyzer: which models run, and a failing model keeps Apple's analysis (audit of 15fd97f). */
public class AppleFillTest {

    /** An analysis Apple's data made: both beat tracks, an end grid, a key, vocal activity. */
    private static Analysis apple() {
        Analysis a = new Analysis();
        a.bpm = 120;
        a.beatIntervalSec = 0.5;
        a.headBeats = new Analysis.BeatSide();
        a.headBeats.bpm = 120;
        a.tailBeats = new Analysis.BeatSide();
        a.tailBeats.bpm = 120;
        a.tailGrid = new Analysis.LocalGrid();
        a.tailGrid.bpm = 120;
        a.keyName = "Bb minor";
        a.camelotNum = 3;
        a.camelotLetter = 'A';
        a.vocals = new ArrayList<>();
        a.vocals.add(new Analysis.VocalWindow());
        return a;
    }

    @Test
    public void ourOwnAnalysisRunsEveryModel() {
        assertArrayEquals(new boolean[]{true, true, true}, Analyzer.need(new Analysis(), false, 200, true));
        assertArrayEquals(new boolean[]{true, true, true}, Analyzer.need(new Analysis(), false, 20, false));
    }

    @Test
    public void appleGivingEverythingRunsNone() {
        assertArrayEquals(new boolean[]{false, false, false}, Analyzer.need(apple(), true, 200, true));
    }

    /** No key from Apple: only the key runs, and the native analyser when Essentia gives none, but not Beat This!. */
    @Test
    public void onlyTheKeyRunsForAMissingKey() {
        Analysis a = apple();
        a.keyName = null;
        assertArrayEquals(new boolean[]{false, false, true}, Analyzer.need(a, true, 200, true));
        assertTrue(Analyzer.nativeRuns(true, false, new Analysis()));
    }

    /** The native analyser: for a key Essentia did not give, or for Beat This! finding no track; not when Beat This! found both. */
    @Test
    public void theNativeAnalyserRunsOnlyWhenNeeded() {
        Analysis m = new Analysis();
        m.headBeats = new Analysis.BeatSide();
        m.tailBeats = new Analysis.BeatSide();
        assertFalse(Analyzer.nativeRuns(false, true, m));
        assertTrue(Analyzer.nativeRuns(true, true, m));
        m.tailBeats = null;
        assertTrue(Analyzer.nativeRuns(false, true, m));
        assertFalse(Analyzer.nativeRuns(false, false, m));
    }

    /** A song shorter than one vocal window: Apple gives no vocals, and no vocal model runs for that. */
    @Test
    public void aSongShorterThanAVocalWindowNeedsNoVocals() {
        Analysis a = apple();
        a.vocals = new ArrayList<>();
        assertFalse(Analyzer.need(a, true, 20, false)[1]);
        assertTrue(Analyzer.need(a, true, 200, true)[1]);
    }

    /** Only a beat-model run fills the grids: a key-only run leaves Apple's missing end grid empty. */
    @Test
    public void theNativeGridFillsOnlyAfterTheBeatModel() {
        Analysis.LocalGrid nativeGrid = new Analysis.LocalGrid();
        nativeGrid.bpm = 100;
        nativeGrid.beatIntervalSec = 0.6;
        Analysis keyOnly = new Analysis();
        Analyzer.grids(keyOnly, false, nativeGrid);
        assertNull(keyOnly.tailGrid);
        Analysis a = apple();
        a.tailGrid = null;
        a.tailGridKnown = false;
        AppleAnalysis.merge(keyOnly, a, 50);
        assertNull(a.tailGrid);
        // Beat This! ran and found nothing: the native grid stands in
        Analysis ran = new Analysis();
        Analyzer.grids(ran, true, nativeGrid);
        assertSame(nativeGrid, ran.tailGrid);
        assertEquals(100, ran.bpm, 0);
    }

    /** A song of 59 s or less: our end beat track (its opening's) does not fill Apple's. */
    @Test
    public void aShortSongTakesNoTailBeatsFromOurs() {
        Analysis ours = new Analysis();
        ours.headBeats = new Analysis.BeatSide();
        ours.tailBeats = ours.headBeats;
        Analysis a = apple();
        a.tailBeats = null;
        AppleAnalysis.merge(ours, a, 59);
        assertNull(a.tailBeats);
        AppleAnalysis.merge(ours, a, 200);
        assertSame(ours.tailBeats, a.tailBeats);
    }

    /** Rule 7: our models failing on Apple's analysis are noted (the first why) and Apple's fields stay. */
    @Test
    public void aModelFailureKeepsApplesAnalysis() throws Exception {
        String why = Analyzer.failedQuietly(new IllegalStateException("no model"), true, null);
        assertEquals("no model", why);
        assertEquals("no model", Analyzer.failedQuietly(new OutOfMemoryError("later"), true, why));
        // what failed left a blank scratch analysis: Apple's fields after the merge are all Apple's
        Analysis a = apple();
        AppleAnalysis.merge(new Analysis(), a, 200);
        assertEquals("Bb minor", a.keyName);
        assertEquals(120, a.tailBeats.bpm, 0);
        assertEquals(1, a.vocals.size());
    }

    /** A superseded analysis, or a failure on our own analysis, is still thrown. */
    @Test
    public void supersededAndOurOwnFailuresAreThrown() throws Exception {
        Analyzer.Superseded s = new Analyzer.Superseded();
        try {
            Analyzer.failedQuietly(s, true, null);
            fail();
        } catch (Analyzer.Superseded e) {
            assertSame(s, e);
        }
        try {
            Analyzer.failedQuietly(new java.io.IOException("disk"), false, null);
            fail();
        } catch (java.io.IOException e) {
            assertEquals("disk", e.getMessage());
        }
    }
}
