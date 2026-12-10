package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The decks' level match at a low volume (versions.md level-match rule 4): no floor or ceiling of
 * our own between YT's player level and the deck's. Android's stream volume (the phone's volume, our
 * player-screen slider) is applied by the system to YT's output and the decks alike, so the level
 * math only sees YT's player level; these cases put that level at 3 % too.
 */
public class LowVolumeLevelTest {
    /** YT's level as the gate records it: 0.03 stays 0.03, over 1 is held at 1 as ExoPlayer does. */
    @Test
    public void ytsLevelIsTakenAsItIs() {
        Object player = new Object();
        assertEquals(0.03f, Engine.gate(player, 0.03f), 0);
        assertEquals(0.03f, Engine.ytVolume(player), 0);
        assertEquals(0.03f, Engine.gateOut(player), 0);
        assertEquals(0.001f, Engine.gate(player, 0.001f), 0);
        assertEquals(0.001f, Engine.ytVolume(player), 0);
        Engine.gate(player, 4.4f);
        assertEquals(1f, Engine.ytVolume(player), 0);
        Engine.gate(player, 0f);
        assertEquals(0f, Engine.ytVolume(player), 0);
    }

    /** The incoming deck at 3 %: followed once steady, as at full level, not held 3 s at its old level. */
    @Test
    public void aSteadyLowLevelIsFollowedAfterTheSteadyTime() {
        YtFadeIn f = new YtFadeIn();
        assertTrue(Float.isNaN(f.follow(0, 0.03f, 0.03f)));
        assertTrue(Float.isNaN(f.follow(YtFadeIn.STEADY_MS - 5, 0.03f, 0.03f)));
        assertEquals(0.03f, f.follow(YtFadeIn.STEADY_MS, 0.03f, 0.03f), 0);
        // a quieter next song at 3 % (YT's normalisation), then a duck: followed at once
        assertEquals(0.021f, f.follow(1000, 0.021f, 0.03f), 0);
        assertEquals(0.006f, f.follow(1005, 0.006f, 0.03f), 0);
    }

    /** YT's start-up ramp at 3 % (the phone's ramp of 2026-11-19 scaled): not followed, as at full level. */
    @Test
    public void ytsRampAtALowLevelIsNotFollowed() {
        YtFadeIn f = new YtFadeIn();
        long[] at = {0, 182, 233, 299, 365, 416, 470};
        float[] v = {0f, 0.151f, 0.463f, 0.740f, 0.924f, 0.991f, 1f};
        for (int i = 0; i < at.length; i++)
            for (long t = at[i]; t < (i + 1 < at.length ? at[i + 1] : 600); t += 5)
                assertTrue("t=" + t, Float.isNaN(f.follow(t, v[i] * 0.03f, 0.03f)));
        assertEquals(0.03f, f.follow(670, 0.03f, 0.03f), 0);
    }

    /** Silence held at a low level: still only at the cap. */
    @Test
    public void silenceAtALowLevelIsFollowedOnlyAfterTheCap() {
        YtFadeIn f = new YtFadeIn();
        for (long t = 0; t < YtFadeIn.MAX_MS; t += 5) assertTrue(Float.isNaN(f.follow(t, 0f, 0.03f)));
        assertEquals(0f, f.follow(YtFadeIn.MAX_MS, 0f, 0.03f), 0);
    }

    /** Silence is 5 % of the outgoing level; unknown, 0 or over 1 counts as 1 (the old fixed 0.05). */
    @Test
    public void silenceScalesWithTheOutgoingLevel() {
        assertEquals(0.0015f, YtFadeIn.silence(0.03f), 1e-7f);
        assertEquals(YtFadeIn.SILENT, YtFadeIn.silence(1f), 0);
        assertEquals(YtFadeIn.SILENT, YtFadeIn.silence(4.4f), 0);
        assertEquals(YtFadeIn.SILENT, YtFadeIn.silence(0f), 0);
        assertEquals(YtFadeIn.SILENT, YtFadeIn.silence(Float.NaN), 0);
    }

    /** The decks' level glide has no floor: 1 -> 0.03 settles on 0.03 (-30.5 dB) within 5 s (~17 of its 0.3 s time constants), not above it. */
    @Test
    public void theLevelGlideSettlesOnALowLevel() throws Exception {
        java.lang.reflect.Field fg = Engine.class.getDeclaredField("LEVEL_GLIDE");
        fg.setAccessible(true);
        float glide = fg.getFloat(null);
        float level = 1f;
        for (int i = 0; i < 5 * Engine.SR; i++) level += (0.03f - level) * glide;
        // within 0.03 dB (a float glide stops a few ulps short)
        assertEquals(0.03f, level, 1e-4f);
    }
}
