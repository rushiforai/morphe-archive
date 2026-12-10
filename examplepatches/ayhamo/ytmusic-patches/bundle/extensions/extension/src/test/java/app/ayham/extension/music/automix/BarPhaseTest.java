package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** analysis-cases.md "The bar [all]" (dedb2a2d): the beat model's downbeats vote for the bar's place. */
public class BarPhaseTest {
    @Test
    public void aPickupDownbeatIsOutvoted() {
        // grid from 6.00 s at 0.6 s a beat; a pickup at 6.00, the bars every 4 beats from 7.20
        double[] downs = {6.00, 7.20, 9.60, 12.00, 14.40};
        assertEquals(7.20, Analysis.votedDownbeat(0.6, 6.00, downs), 1e-9);
    }

    @Test
    public void aTieKeepsTheFirstDownbeat() {
        assertEquals(1.0, Analysis.votedDownbeat(0.5, 1.0, new double[]{1.0, 1.5}), 1e-9);
    }

    @Test
    public void downbeatsOffTheGridDontVote() {
        // 0.2 beat off votes, 0.3 beat off doesn't
        assertEquals(1.5, Analysis.votedDownbeat(0.5, 1.0, new double[]{1.0, 1.5 + 0.1, 3.5 + 0.1}), 1e-9);
        assertEquals(1.0, Analysis.votedDownbeat(0.5, 1.0, new double[]{1.0, 1.5 + 0.15, 3.5 + 0.15}), 1e-9);
    }

    @Test
    public void itChangesNothingASecondTime() {
        double[] downs = {6.00, 7.20, 9.60, 12.00, 14.40};
        double once = Analysis.votedDownbeat(0.6, 6.00, downs);
        assertEquals(once, Analysis.votedDownbeat(0.6, once, downs), 1e-12);
    }

    @Test
    public void bothGridsArePhasedOnLoad() {
        Analysis a = new Analysis();
        a.beatIntervalSec = 0.6;
        a.firstDownbeatSec = 6.0;
        a.headBeats = new Analysis.BeatSide();
        a.headBeats.downbeats = new double[]{6.00, 7.20, 9.60, 12.00};
        a.tailGrid = new Analysis.LocalGrid();
        a.tailGrid.beatIntervalSec = 0.5;
        a.tailGrid.firstDownbeatSec = 100;
        a.tailBeats = new Analysis.BeatSide();
        a.tailBeats.downbeats = new double[]{100.5, 102.5, 104.5};
        Analysis b = Analysis.fromJson((java.util.Map<String, Object>) Json.parse(Json.write(a.toJson())));
        assertEquals(7.2, b.firstDownbeatSec, 1e-9);
        assertEquals(100.5, b.tailGrid.firstDownbeatSec, 1e-9);
        // missing downbeats or grid: left as it is
        assertEquals(3.0, Analysis.votedDownbeat(Double.NaN, 3.0, new double[]{3.5}), 0);
        assertEquals(3.0, Analysis.votedDownbeat(0.5, 3.0, null), 0);
    }

    /** analysis-cases.md "A weak grid at the other end's tempo" (the PC's test of 5e103a5, No Wahala's end). */
    @Test
    public void aWeakGridIsFittedAtTheOtherEndsTempo() {
        double iv = 0.5714;
        java.util.List<Double> list = new java.util.ArrayList<>();
        for (int k = 0; 150 + k * iv < 208; k++) {
            list.add(150 + k * iv);
            if (k % 2 == 1) list.add(150 + k * iv + 0.08);
        }
        double[] beats = new double[list.size()];
        for (int i = 0; i < beats.length; i++) beats[i] = list.get(i);

        Analysis p = noWahala(beats);
        Analysis.barPhase(p);
        assertEquals(iv, p.tailGrid.beatIntervalSec, 0.0005);
        assertTrue("confidence " + p.tailGrid.gridConfidence, p.tailGrid.gridConfidence >= 0.95);
        assertEquals(150 + 4 * iv, p.tailGrid.firstDownbeatSec, 0.02);
        assertEquals("the strong head grid stays", iv, p.beatIntervalSec, 0);
        double bi = p.tailGrid.beatIntervalSec, fd = p.tailGrid.firstDownbeatSec, conf = p.tailGrid.gridConfidence;
        Analysis.barPhase(p);
        assertEquals("a second pass changes nothing", bi, p.tailGrid.beatIntervalSec, 0);
        assertEquals(fd, p.tailGrid.firstDownbeatSec, 0);
        assertEquals(conf, p.tailGrid.gridConfidence, 0);

        // beats that don't sit on the head's tempo either: the weak grid stays weak
        double[] loose = new double[beats.length];
        for (int i = 0; i < beats.length; i++) loose[i] = beats[i] + (i % 3) * 0.13;
        Analysis b = noWahala(loose);
        b.tailBeats.downbeats = new double[]{loose[0]};
        Analysis.barPhase(b);
        assertEquals(0.5025, b.tailGrid.beatIntervalSec, 0);

        // Apple's grids are Apple's; both weak, or no model beats at one end: unchanged
        Analysis apple = noWahala(beats);
        apple.appleAnalysis = new Analysis.AppleRef();
        Analysis.barPhase(apple);
        assertEquals(0.5025, apple.tailGrid.beatIntervalSec, 0);
        Analysis weak = noWahala(beats);
        weak.gridConfidence = 0.5;
        Analysis.barPhase(weak);
        assertEquals(0.5025, weak.tailGrid.beatIntervalSec, 0);
        Analysis noHead = noWahala(beats);
        noHead.headBeats = null;
        Analysis.barPhase(noHead);
        assertEquals(0.5025, noHead.tailGrid.beatIntervalSec, 0);
    }

    /** No Wahala's end as analysed: the tail grid took 0.5025 s (confidence 0.54), the head grid is 0.5714 (0.87). */
    private static Analysis noWahala(double[] tailBeats) {
        double iv = 0.5714;
        Analysis a = new Analysis();
        a.bpm = 105;
        a.beatIntervalSec = iv;
        a.firstDownbeatSec = 1;
        a.gridConfidence = 0.87;
        a.durationSec = 209;
        a.headBeats = new Analysis.BeatSide();
        a.headBeats.beats = new double[]{1, 2, 3};
        a.headBeats.downbeats = new double[]{1};
        a.tailBeats = new Analysis.BeatSide();
        a.tailBeats.beats = tailBeats;
        a.tailBeats.downbeats = new double[]{150 + 4 * iv};
        a.tailGrid = new Analysis.LocalGrid();
        a.tailGrid.bpm = 119.4;
        a.tailGrid.beatIntervalSec = 0.5025;
        a.tailGrid.firstDownbeatSec = 150 + 4 * iv;
        a.tailGrid.gridConfidence = 0.54;
        return a;
    }

    /** analysis-cases.md "A beat window kept" rule 3: an ayham.4 analysis is kept unless a beat window is empty. */
    @Test
    public void anOldAnalysisIsKeptWithBothBeatWindows() {
        Analysis a = new Analysis();
        a.analysisVersion = "ayham.4";
        a.durationSec = 200;
        a.headBeats = new Analysis.BeatSide();
        a.tailBeats = new Analysis.BeatSide();
        assertTrue(Analysis.keptOld(a));
        a.tailBeats = null;
        assertFalse(Analysis.keptOld(a));
        a.durationSec = 50;   // one window: the opening's
        assertTrue(Analysis.keptOld(a));
        a.headBeats = null;
        assertFalse(Analysis.keptOld(a));
        a.headBeats = new Analysis.BeatSide();
        a.analysisVersion = "ayham.3";
        assertFalse(Analysis.keptOld(a));
        assertEquals("ayham.4+apple3", AppleAnalysis.VERSION);
    }
}
