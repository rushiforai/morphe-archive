package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The echo out's delay line (editor.md §5): feedback 0.53, the send only just before the catch, no bass. */
public class EchoLineTest {
    private static final int SR = Engine.SR, BLOCK = 512;

    /** Mix seconds [0, len) of the deck after its fader: a click at [clickSec], cut (dry) from [cutSec] on. */
    private static float[] run(double beat, double t0, double clickSec, double cutSec, double len) {
        Planner.Echo e = echo(beat);
        return run(e, t0, clickSec, cutSec, len);
    }

    private static Planner.Echo echo(double beat) {
        Planner.Echo e = new Planner.Echo();
        e.beats = 8;
        e.delaySec = beat;
        e.feedback = 0.53;
        e.cutSec = 0.01;
        return e;
    }

    private static float[] run(Planner.Echo e, double t0, double clickSec, double cutSec, double len) {
        Engine.EchoLine line = new Engine.EchoLine(e, t0);
        int frames = (int) (len * SR) / BLOCK * BLOCK;
        float[] out = new float[frames];
        float[] buf = new float[BLOCK * 2];
        for (int f = 0; f < frames; f += BLOCK) {
            java.util.Arrays.fill(buf, 0f);
            int click = (int) Math.round(clickSec * SR) - f;
            if (click >= 0 && click < BLOCK && f + click < cutSec * SR) {
                buf[2 * click] = 1;
                buf[2 * click + 1] = 1;
            }
            line.run(buf, f);
            for (int i = 0; i < BLOCK; i++) out[f + i] = buf[2 * i];
        }
        return out;
    }

    @Test
    public void theBeatBeforeTheCatchRepeatsEveryBeatAtTheFeedback() {
        double beat = 0.5, t0 = 4;
        float[] out = run(beat, t0, 3.75, t0, 9);
        int c = (int) Math.round(3.75 * SR), d = (int) Math.round(beat * SR);
        assertEquals(1, out[c], 1e-6);                         // the dry click
        double full = out[c + d];                              // the first repeat, at full level but for its bass
        assertEquals(1, full, 0.03);
        assertEquals(0.53, out[c + 2 * d] / full, 1e-4);       // then x0.53 each beat
        assertEquals(0.53 * 0.53, out[c + 3 * d] / full, 1e-4);
        assertEquals(0, out[c + d - 1], 1e-9);                 // nothing before it
    }

    /** Repeats of 0.6 s over a beat of 0.5 s: fed from two beats before the catch, held back 0.4 s. */
    @Test
    public void inTheNextSongsBeatTheFirstRepeatLandsOnTheCatch() {
        Planner.Grid b = new Planner.Grid();
        b.beatSec = 0.6;
        Planner.Echo e = Planner.echoOnNext(0.5, b).get(0);
        e.beats = 4 / 0.6;
        assertEquals(0.6, e.delaySec, 1e-9);
        assertEquals(1, e.fromSec, 1e-9);
        assertEquals(0.4, e.preSec, 1e-9);
        assertEquals(0.5, e.feedSec, 1e-9);
        double t0 = 4;
        float[] out = run(e, t0, t0 - 1 + 0.01, t0, 9);        // a click 10 ms after the fed beat starts
        int at = (int) Math.round((t0 + 0.01) * SR), d = (int) Math.round(0.6 * SR);
        double full = out[at];
        assertEquals(1, full, 0.03);
        assertEquals(0.53, out[at + d] / full, 1e-4);
        for (int i = (int) Math.round((t0 - 0.98) * SR); i < at; i++) assertEquals("sound at " + i / (double) SR, 0, out[i], 1e-9);
        // the last beat isn't fed: it may be sung
        float[] last = run(e, t0, t0 - 0.25, t0, 9);
        for (int i = (int) Math.round((t0 - 0.24) * SR); i < last.length; i++) assertEquals(0, last[i], 1e-9);
    }

    @Test
    public void theEchoHasNoBass() {
        double[] low = tone(50), high = tone(1000);
        assertTrue("50 Hz comes back at " + low[1] / low[0], low[1] < 0.1 * low[0]);
        assertTrue("1 kHz comes back at " + high[1] / high[0], high[1] > 0.9 * high[0]);
    }

    /** A tone's peak before the catch, and in the first repeat (after the filter has settled). */
    private static double[] tone(double hz) {
        Engine.EchoLine line = new Engine.EchoLine(echo(0.5), 4);
        float[] buf = new float[BLOCK * 2];
        double dry = 0, wet = 0;
        for (int f = 3 * SR / BLOCK * BLOCK; f < 4.4 * SR; f += BLOCK) {
            for (int i = 0; i < BLOCK; i++) {
                double t = (f + i) / (double) SR;
                buf[2 * i] = buf[2 * i + 1] = t < 4 ? (float) (0.5 * Math.sin(2 * Math.PI * hz * t)) : 0;
            }
            line.run(buf, f);
            for (int i = 0; i < BLOCK; i++) {
                double t = (f + i) / (double) SR;
                if (t < 3.99) dry = Math.max(dry, Math.abs(buf[2 * i]));
                else if (t > 4.1 && t < 4.4) wet = Math.max(wet, Math.abs(buf[2 * i]));
            }
        }
        return new double[]{dry, wet};
    }

    @Test
    public void soundOutsideTheSendIsNotEchoed() {
        float[] early = run(0.5, 4, 3.0, 4, 9);                // before the beat before the catch
        float[] late = run(0.5, 4, 4.2, 99, 9);                // after the catch
        int d = (int) Math.round(0.5 * SR);
        assertEquals(0, early[(int) Math.round(3.0 * SR) + d], 1e-9);
        assertEquals(0, late[(int) Math.round(4.2 * SR) + d], 1e-9);
    }

    @Test
    public void theEchoIsGoneAfterEightBeats() {
        float[] out = run(0.5, 4, 3.75, 4, 10);
        double max = 0;
        for (int i = (int) Math.round(8.0 * SR) + 1; i < out.length; i++) max = Math.max(max, Math.abs(out[i]));
        assertEquals(0, max, 1e-9);
    }
}
