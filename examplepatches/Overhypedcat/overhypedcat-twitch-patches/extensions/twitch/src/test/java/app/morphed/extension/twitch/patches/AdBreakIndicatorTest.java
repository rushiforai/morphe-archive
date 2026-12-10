package app.morphed.extension.twitch.patches;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AdBreakIndicatorTest {
    @Test
    public void miniPlayerGetsNoLabel() {
        // Measured on the emulator: the mini player at [639..1058] in a 1080 px window.
        assertTrue(AdBreakIndicator.isMiniPlayer(639, 419, 1080));
        // While it grows back from picture in picture: [157..575], over half as wide but off-centre.
        assertTrue(AdBreakIndicator.isMiniPlayer(157, 418, 1080));
    }

    @Test
    public void streamScreensKeepTheLabel() {
        assertFalse(AdBreakIndicator.isMiniPlayer(0, 1080, 1080)); // stream screen
        assertFalse(AdBreakIndicator.isMiniPlayer(1, 1079, 1080)); // past broadcast
        assertFalse(AdBreakIndicator.isMiniPlayer(0, 2400, 2400)); // full screen
        // Full screen with the video narrower than the screen: centred.
        assertFalse(AdBreakIndicator.isMiniPlayer(133, 2133, 2400)); // 16:9 on a 20:9 screen
        assertFalse(AdBreakIndicator.isMiniPlayer(400, 1600, 2400)); // 4:3
    }

    @Test
    public void unknownSizesAreNotAMiniPlayer() {
        assertFalse(AdBreakIndicator.isMiniPlayer(0, 0, 1080));
        assertFalse(AdBreakIndicator.isMiniPlayer(639, 419, 0));
    }

    /** A player whose live latency is latency (or that throws, released). */
    private static com.amazonaws.ivs.player.Player latency(Long latency) {
        return (com.amazonaws.ivs.player.Player) java.lang.reflect.Proxy.newProxyInstance(
                AdBreakIndicatorTest.class.getClassLoader(), new Class<?>[]{com.amazonaws.ivs.player.Player.class},
                (proxy, method, args) -> {
                    if (!method.getName().equals("getLiveLatency")) return null;
                    if (latency == null) throw new IllegalStateException("released");
                    return latency;
                });
    }

    @Test
    public void thePictureIsAsFarBehindAsThePlayerSays() {
        assertEquals(3_200, AdBreakIndicator.latencyMs(latency(3_200L)));
        assertEquals("not said: the usual", AdBreakIndicator.FALLBACK_LATENCY_MS, AdBreakIndicator.latencyMs(latency(0L)));
        assertEquals("a released player", AdBreakIndicator.FALLBACK_LATENCY_MS, AdBreakIndicator.latencyMs(latency(null)));
        assertEquals(AdBreakIndicator.FALLBACK_LATENCY_MS, AdBreakIndicator.latencyMs(null));
        assertEquals("never past the cap", AdBreakIndicator.MAX_LATENCY_MS, AdBreakIndicator.latencyMs(latency(600_000L)));
    }

    @Test
    public void aPlayerPausedUnderTheCoverIsPlayedUnlessThePauseIsTheViewers() {
        com.amazonaws.ivs.player.Player.State idle = com.amazonaws.ivs.player.Player.State.IDLE;
        assertEquals("found paused: played, so the ad goes on", AdBreakIndicator.UnderCover.PLAY,
                AdBreakIndicator.underCover(idle, false, false));
        assertEquals(AdBreakIndicator.UnderCover.SEEN_PLAYING,
                AdBreakIndicator.underCover(com.amazonaws.ivs.player.Player.State.PLAYING, false, false));
        assertEquals("paused after it played: from outside the app, kept", AdBreakIndicator.UnderCover.KEEP_PAUSED,
                AdBreakIndicator.underCover(idle, true, false));
        assertEquals("still kept", AdBreakIndicator.UnderCover.KEEP_PAUSED, AdBreakIndicator.underCover(idle, false, true));
        assertEquals("played again by the viewer", AdBreakIndicator.UnderCover.SEEN_PLAYING,
                AdBreakIndicator.underCover(com.amazonaws.ivs.player.Player.State.BUFFERING, true, true));
        assertEquals(AdBreakIndicator.UnderCover.NOTHING,
                AdBreakIndicator.underCover(com.amazonaws.ivs.player.Player.State.ENDED, false, false));
    }
}
