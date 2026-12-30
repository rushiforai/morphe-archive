package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PlayerFadeTest {
    @Test
    public void theVolumeRisesOverTheFadeIn() {
        assertEquals(0f, PlayerFade.level(0, 200_000, 3000, 0, 0f), 0f);
        assertEquals(0.5f, PlayerFade.level(0, 200_000, 3000, 0, 0.5f), 0f);
        assertEquals(0.25f, PlayerFade.level(1500, 200_000, 3000, 0, 0f), 0.001f);
        assertEquals(1f, PlayerFade.level(3000, 200_000, 3000, 0, 0f), 0f);
    }

    @Test
    public void theVolumeFallsOverTheFadeOut() {
        assertEquals(1f, PlayerFade.level(195_000, 200_000, 3000, 5000, 0f), 0f);
        assertEquals(0.25f, PlayerFade.level(197_500, 200_000, 3000, 5000, 0f), 0.001f);
        assertEquals(0f, PlayerFade.level(200_000, 200_000, 3000, 5000, 0f), 0f);
        // An unknown length: no fade out.
        assertEquals(1f, PlayerFade.level(197_500, 0, 3000, 5000, 0f), 0f);
    }

    @Test
    public void withoutFadesTheSongPlaysAtFullVolume() {
        assertEquals(1f, PlayerFade.level(0, 200_000, 0, 0, 0f), 0f);
        assertEquals(1f, PlayerFade.level(199_999, 200_000, 0, 0, 0f), 0f);
    }

    @Test
    public void theWaitEnds() {
        assertFalse(PlayerFade.isWaiting(0, 500));
        assertTrue(PlayerFade.isWaiting(1000, 1000));
        assertTrue(PlayerFade.isWaiting(1000, 1000 + PlayerFade.SESSION_WAIT_MS - 1));
        assertFalse(PlayerFade.isWaiting(1000, 1000 + PlayerFade.SESSION_WAIT_MS));
    }

    @Test
    public void theFadesAreForTheOutputPicked() {
        int[] kinds = {AudioOutput.OTHER, AudioOutput.BLUETOOTH, AudioOutput.WIRED};
        boolean[][] expected = {{true, true, true}, {false, true, false}, {false, false, true}, {false, true, true}};
        for (int wanted = 0; wanted < PlayerFade.OUTPUT_NAMES.length; wanted++) {
            for (int i = 0; i < kinds.length; i++) {
                assertEquals(PlayerFade.OUTPUT_NAMES[wanted] + " " + kinds[i], expected[wanted][i],
                        PlayerFade.isFor(wanted, kinds[i]));
            }
        }
    }
}
