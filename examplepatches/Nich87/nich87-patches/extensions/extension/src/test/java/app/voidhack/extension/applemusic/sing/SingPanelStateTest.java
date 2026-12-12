package app.voidhack.extension.applemusic.sing;

import org.junit.Test;

import app.voidhack.extension.applemusic.sing.SingPanelState.Panel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class SingPanelStateTest {
    private final SingPanelState<Object> state = new SingPanelState<>();
    private final Object lyrics = new Object();
    private final Object queue = new Object();
    private final Panel cold = SingPanelState.current(false, true, false, false);
    private final Panel preparing = SingPanelState.current(false, true, true, false);
    private final Panel ready = SingPanelState.current(true, true, false, false);

    @Test
    public void firstInstallShowsSetupAndLeavesActivationToUser() {
        assertEquals(Panel.SETUP, state.onTap(lyrics, cold, false));
        assertFalse(state.consumeActivation(lyrics, ready));
    }

    @Test
    public void installedModelPreparesAndActivatesOnceFromASingleTap() {
        assertEquals(Panel.PREPARING, state.onTap(lyrics, cold, true));
        assertFalse(state.consumeActivation(lyrics, preparing));
        assertTrue(state.consumeActivation(lyrics, ready));
        assertFalse(state.consumeActivation(lyrics, ready));
    }

    @Test
    public void repeatedTapsDuringPreparationRetainActivation() {
        state.onTap(lyrics, cold, true);
        assertEquals(Panel.PREPARING, state.onTap(lyrics, preparing, false));
        assertTrue(state.consumeActivation(lyrics, ready));
        assertFalse(state.consumeActivation(lyrics, ready));
    }

    @Test
    public void dismissingPreparationCancelsActivation() {
        state.onTap(lyrics, cold, true);
        state.cancelActivation(lyrics);
        assertFalse(state.consumeActivation(lyrics, ready));
    }

    @Test
    public void joiningFromAnotherViewTransfersActivationAcrossDetach() {
        state.onTap(lyrics, cold, true);
        assertEquals(Panel.PREPARING, state.onTap(queue, preparing, false));
        state.cancelActivation(lyrics);
        assertFalse(state.consumeActivation(lyrics, ready));
        assertTrue(state.consumeActivation(queue, ready));
    }

    @Test
    public void dismissingInNewViewAlsoPreventsOldViewFromActivating() {
        state.onTap(lyrics, cold, true);
        state.onTap(queue, preparing, false);
        state.cancelActivation(queue);
        assertFalse(state.consumeActivation(lyrics, ready));
        assertFalse(state.consumeActivation(queue, ready));
    }

    @Test
    public void failureAndUnsupportedFormatEndTheActivationRequest() {
        Panel error = SingPanelState.current(false, true, false, true);
        Panel format = SingPanelState.current(true, false, false, false);
        assertEquals(Panel.ERROR, error);
        assertEquals(Panel.FORMAT, format);
        for (Panel result : new Panel[] { error, format }) {
            state.onTap(lyrics, cold, true);
            assertFalse(state.consumeActivation(lyrics, result));
            assertFalse(state.consumeActivation(lyrics, ready));
            assertEquals(result, state.onTap(lyrics, result, true));
        }
    }

    @Test
    public void readySupportedStreamGoesDirectlyToMixToggle() {
        assertEquals(Panel.MIX, state.onTap(lyrics, ready, false));
        assertFalse(state.consumeActivation(lyrics, ready));
    }
}
