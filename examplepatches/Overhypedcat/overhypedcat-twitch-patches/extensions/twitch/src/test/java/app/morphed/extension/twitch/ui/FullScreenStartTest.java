package app.morphed.extension.twitch.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.pm.ActivityInfo;

import org.junit.Test;

import app.morphed.extension.twitch.settings.PatchSettings;
import app.morphed.extension.twitch.ui.FullScreenStart.Seen;
import app.morphed.extension.twitch.ui.FullScreenStart.Step;

/** When an opened stream is turned to full screen, and when it's left as the viewer has it. */
public class FullScreenStartTest {
    private static final int USER = ActivityInfo.SCREEN_ORIENTATION_USER;
    private static final int UPRIGHT = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
    private static final int HORIZONTAL = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;

    @Test
    public void theMiniPlayerIsToldFromTheOpenStreamByItsHeight() {
        // (measured: the mini player is 591 px high in a 2340 px window, the stream's screen 2197)
        assertEquals(Seen.SMALL, FullScreenStart.seen(591, 2340, Seen.OPEN));
        assertEquals(Seen.OPEN, FullScreenStart.seen(2197, 2340, Seen.SMALL));
        assertEquals(Seen.OPEN, FullScreenStart.seen(1080, 1080, Seen.AWAY));
        assertEquals(Seen.AWAY, FullScreenStart.seen(0, 2340, Seen.OPEN));
        // dragged half-way: what it was
        assertEquals(Seen.OPEN, FullScreenStart.seen(1400, 2340, Seen.OPEN));
        assertEquals(Seen.SMALL, FullScreenStart.seen(1400, 2340, Seen.SMALL));
    }

    @Test
    public void aStreamIsOpenedOnceUntilItIsClosedOrMinimised() {
        FullScreenStart.Opened opened = new FullScreenStart.Opened();
        assertFalse(opened.now(Seen.AWAY, 0));
        assertTrue(opened.now(Seen.OPEN, 1_000));
        assertFalse(opened.now(Seen.OPEN, 9_000));
        assertFalse(opened.now(Seen.SMALL, 10_000));
        assertTrue("from the mini player", opened.now(Seen.OPEN, 10_200));
        assertFalse(opened.now(Seen.AWAY, 20_000));
        assertTrue("another one", opened.now(Seen.OPEN, 20_600));
    }

    @Test
    public void aScreenMadeAnewAsItTurnsIsNotANewStream() {
        FullScreenStart.Opened opened = new FullScreenStart.Opened();
        assertTrue(opened.now(Seen.OPEN, 0));
        assertFalse(opened.now(Seen.AWAY, 5_000));
        assertFalse("turned upright by the viewer", opened.now(Seen.OPEN, 5_300));
    }

    @Test
    public void theTurnWaitsUntilTwitchLetsGoOfUpright() {
        assertEquals(Step.WAIT, FullScreenStart.step(UPRIGHT, false, true, 0, 100, 0));
        assertEquals(Step.CALL, FullScreenStart.step(USER, false, true, 0, 150, 0));
        assertEquals("being turned", Step.WAIT, FullScreenStart.step(HORIZONTAL, false, true, 1, 250, 50));
        assertEquals(Step.DONE, FullScreenStart.step(HORIZONTAL, true, true, 1, 1_300, 1_100));
        assertEquals("never let go", Step.GIVE_UP, FullScreenStart.step(UPRIGHT, false, true, 0, 4_100, 0));
    }

    @Test
    public void theTurnWaitsForTheStreamsFirstPicture() {
        assertEquals(Step.WAIT, FullScreenStart.step(USER, false, false, 0, 1_000, 0));
        assertEquals(Step.CALL, FullScreenStart.step(USER, false, true, 0, 1_000, 0));
        assertEquals("none came", Step.CALL,
                FullScreenStart.step(USER, false, false, 0, FullScreenStart.PICTURE_MS, 0));
    }

    @Test
    public void anOrientationSetByTwitchAfterTheTurnIsTurnedAgainAFewTimes() {
        assertEquals(Step.CALL, FullScreenStart.step(USER, false, true, 1, 500, 250));
        assertEquals(Step.WAIT, FullScreenStart.step(USER, false, true, FullScreenStart.CALLS_MAX, 900, 250));
        assertEquals(Step.GIVE_UP, FullScreenStart.step(USER, false, true, FullScreenStart.CALLS_MAX, 4_100, 3_000));
    }

    @Test
    public void aViewerWhoTurnsBackOrHoldsThePhoneSidewaysIsLeftAlone() {
        assertEquals("turned back", Step.DONE, FullScreenStart.step(UPRIGHT, false, true, 1, 700, 500));
        assertEquals("turned back with the rotate button", Step.DONE,
                FullScreenStart.step(ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT, false, true, 1, 700, 500));
        assertEquals("held sideways right after: Twitch lets the phone decide", Step.WAIT,
                FullScreenStart.step(USER, true, true, 1, 900, 600));
        assertEquals("already horizontal", Step.DONE, FullScreenStart.step(USER, true, true, 0, 50, 0));
    }

    @Test
    public void aProblemShowsWhileItsSwitchIsOnAndUntilItWorks() {
        PatchSettings.setForTest(true, false);
        try {
            Behaviour.failed(PatchSettings.OPEN_FULL_SCREEN, "Twitch kept the stream upright");
            assertNull("switched off", Behaviour.problem());
            PatchSettings.set(PatchSettings.OPEN_FULL_SCREEN, true);
            assertEquals("Twitch kept the stream upright", Behaviour.problem());
            Behaviour.worked(PatchSettings.OPEN_FULL_SCREEN);
            assertNull(Behaviour.problem());
        } finally {
            Behaviour.worked(PatchSettings.OPEN_FULL_SCREEN);
            PatchSettings.setForTest(true, false);
        }
    }
}
