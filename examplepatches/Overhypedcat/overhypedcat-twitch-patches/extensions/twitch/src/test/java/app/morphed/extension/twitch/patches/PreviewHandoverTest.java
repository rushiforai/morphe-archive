package app.morphed.extension.twitch.patches;

import static app.morphed.extension.twitch.patches.PreviewHandover.Step.LEAVE;
import static app.morphed.extension.twitch.patches.PreviewHandover.Step.NONE;
import static app.morphed.extension.twitch.patches.PreviewHandover.Step.TAKE;
import static app.morphed.extension.twitch.patches.PreviewHandover.step;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** When a preview's player is taken as the stream watched. */
public class PreviewHandoverTest {
    @Test
    public void aMutedPreviewIsLeftAlone() {
        assertEquals(NONE, step(false, true, true, false));
        assertEquals("loaded, not played", NONE, step(false, false, false, false));
    }

    @Test
    public void playingWithSoundItIsTakenOnce() {
        assertEquals("the stream before may still be active", TAKE, step(false, false, true, true));
        assertEquals(NONE, step(true, false, true, true));
        assertEquals("paused", NONE, step(true, false, false, false));
        assertEquals("another stream was watched since", TAKE, step(true, false, true, false));
    }

    @Test
    public void theUnlockIsAskedOnceAndAgainOnlyWhenItCouldNotLoadTheStream() {
        assertTrue(PreviewHandover.unlockNow(TAKE, false, false, true));
        assertFalse("already asked", PreviewHandover.unlockNow(NONE, false, false, true));
        assertFalse("still paused", PreviewHandover.unlockNow(NONE, true, false, false));
        assertFalse("muted", PreviewHandover.unlockNow(NONE, true, true, true));
        assertTrue("plays again", PreviewHandover.unlockNow(NONE, true, false, true));
    }

    @Test
    public void mutedAgainItIsAPreviewAgain() {
        assertEquals(LEAVE, step(true, true, true, true));
        assertEquals(NONE, step(false, true, true, true));
    }
}
