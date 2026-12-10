package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** D22: back closes the player instead of shrinking it to the mini player. */
public class BackCloseTest {
    private final Object screen = new Object();
    private final Object router = new Object();
    private final Object activity = new Object();
    private final Object tracker = new Object();
    private final Object back = new Object();
    private final Object button = new Object();
    private MockedStatic<BackClose> bridges;

    @Before
    public void start() {
        Switches.reset();
        Switches.set(Features.PLAYBACK_BACK_CLOSES_PLAYER, true);
        bridges = mockStatic(BackClose.class, CALLS_REAL_METHODS);
        bridges.when(BackClose::backPress).thenReturn(back);
        bridges.when(() -> BackClose.routerOf(screen)).thenReturn(router);
        bridges.when(() -> BackClose.activityOf(screen)).thenReturn(activity);
        bridges.when(() -> BackClose.trackerOf(screen)).thenReturn(tracker);
    }

    @After
    public void stop() {
        bridges.close();
        Switches.reset();
    }

    @Test
    public void backClosesThePlayerItShrank() {
        assertTrue("what Twitch's shrink returned, as it was", BackClose.shrunk(screen, back, true));
        bridges.verify(() -> BackClose.dismiss(router, activity, tracker));
    }

    @Test
    public void theButtonTheSwipeAndAShrinkThatDidNotHappenKeepTheMiniPlayer() {
        assertTrue(BackClose.shrunk(screen, button, true));
        assertFalse(BackClose.shrunk(screen, back, false));
        assertTrue(BackClose.shrunk(screen, null, true));
        bridges.verify(() -> BackClose.dismiss(any(), any(), any()), never());
    }

    @Test
    public void offItIsTwitchsBack() {
        Switches.set(Features.PLAYBACK_BACK_CLOSES_PLAYER, false);
        assertTrue(BackClose.shrunk(screen, back, true));
        bridges.verify(() -> BackClose.dismiss(any(), any(), any()), never());
    }

    @Test
    public void aFailedCloseTurnsTheFeatureOffAndTheShrinkStands() {
        bridges.when(() -> BackClose.dismiss(router, activity, tracker)).thenThrow(new IllegalStateException("gone"));
        assertTrue(BackClose.shrunk(screen, back, true));
        assertTrue(Guard.failed(Features.PLAYBACK_BACK_CLOSES_PLAYER));
        assertTrue(BackClose.shrunk(screen, back, true));
    }
}
