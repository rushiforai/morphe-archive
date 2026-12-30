package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Music starts by itself only where it was asked to, and never over something else. */
public class AutoPlayRulesTest {
    private static boolean may(int why, int output) {
        return AutoPlayRules.mayStart(why, output, true, false, -1);
    }

    @Test
    public void onWhatWasConnected() {
        assertTrue(may(AutoPlayRules.BLUETOOTH, AudioOutput.BLUETOOTH));
        assertTrue(may(AutoPlayRules.WIRED, AudioOutput.WIRED));
        assertTrue(may(AutoPlayRules.APP_OPENED, AudioOutput.OTHER));
    }

    @Test
    public void neverOnTheSpeakerBecauseOfHeadphones() {
        assertFalse(may(AutoPlayRules.BLUETOOTH, AudioOutput.OTHER));
        assertFalse(may(AutoPlayRules.WIRED, AudioOutput.OTHER));
        assertFalse(may(AutoPlayRules.BLUETOOTH, AudioOutput.WIRED));
        assertFalse(may(AutoPlayRules.WIRED, AudioOutput.BLUETOOTH));
    }

    @Test
    public void neverInACallOrOverOtherMusic() {
        for (int why = AutoPlayRules.BLUETOOTH; why <= AutoPlayRules.APP_OPENED; why++) {
            for (int output : new int[]{AudioOutput.OTHER, AudioOutput.BLUETOOTH, AudioOutput.WIRED}) {
                assertFalse(AutoPlayRules.mayStart(why, output, false, false, -1));
                assertFalse(AutoPlayRules.mayStart(why, output, true, true, -1));
            }
        }
    }

    @Test
    public void onceForAPairOfHeadphones() {
        assertFalse(AutoPlayRules.mayStart(AutoPlayRules.BLUETOOTH, AudioOutput.BLUETOOTH, true, false, 2_000));
        assertTrue(AutoPlayRules.mayStart(AutoPlayRules.BLUETOOTH, AudioOutput.BLUETOOTH, true, false, AutoPlayRules.AGAIN_MS));
    }
}
