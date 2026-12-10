package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * editor.md §6 "Where A ends": A is heard up to the window's end and not after it, whatever its volume
 * curve holds there, also while B glides back from its mix speed after a Sync mix. Spotify's pair 3
 * (Love Me Like You Do -> Closer, club recording 003): A's curve stays at 1 to beat 32, then 0.
 */
public class WhereAEndsTest {
    /** Pair 3 as all-mixes.json holds it (dj-club-mixes, index 2): its volume lane and window. */
    private static final String PAIR3 = "{\"v\":1,\"preset\":\"custom\",\"lanes\":{\"volume\":{\"unit\":\"beat\",\"out\":[[0,1],[32,1],[32,0]],"
            + "\"in\":[[0,0],[0,0.493],[16,0.621],[20,0.364],[26,0.642],[28,1],[32,1]]},\"eq\":\"endBassSwap\",\"effect\":\"none\"},"
            + "\"bars\":8,\"window\":{\"out\":{\"sec\":161.344},\"in\":{\"sec\":50.345}},\"gridBpm\":95.01}";

    /** The same lane with A's last point left at full volume (no step to 0 at beat 32), the PC's case. */
    private static final String HELD = PAIR3.replace("[[0,1],[32,1],[32,0]]", "[[0,1],[32,1]]");

    private static Mix mix(String saved) {
        // Closer a little faster than Love Me Like You Do: a Sync mix, B at A's speed, gliding back after
        Analysis a = PlannerTest.song("a", 95.01, 252, 0.9), b = PlannerTest.song("b", 97.5, 245, 0.9);
        Planner.Plan p = Planner.plan(new Planner.Settings(), "a", "b", a, b, 252, 140, 144.5, null, MixOverride.fromJson(Json.parse(saved)));
        assertEquals(String.valueOf(p.warnings), "custom", p.preset);
        assertNotEquals("a Sync mix: B plays at A's speed", 1, p.rate, 1e-4);
        return Mix.blend(p, "a", "b", 252);
    }

    private static void silentAfterTheEnd(Mix m) {
        double end = m.t0 + m.D;
        // B glides back to x1 after the window: that time is past the end
        assertTrue("B glides back after the window", m.elementAt > end + 0.5);
        assertEquals("A at full volume just before the end", 1, m.out.gain.at(end - 0.01), 1e-6);
        // the renderer ramps over one control step (64 frames at 48 kHz, 1.3 ms): closed well within 10 ms
        double step = Engine.CONTROL / (double) Engine.SR;
        assertTrue(step < 0.01);
        for (double t = end; t <= m.elementAt + 2; t += 0.001)
            assertEquals("A is silent at mix " + t + " s (window end " + end + ")", 0, m.out.gain.at(t), 0);
    }

    @Test
    public void pair3sAIsSilentFromTheWindowsEnd() {
        silentAfterTheEnd(mix(PAIR3));
    }

    @Test
    public void aCurveHeldAtFullStillEndsAtTheWindowsEnd() {
        silentAfterTheEnd(mix(HELD));
    }
}
