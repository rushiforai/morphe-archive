package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.Intent;

import java.lang.ref.WeakReference;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * The start screen's wait and its one routing. On the JVM the bridges are empty and the main
 * thread's Handler does not run what is posted, so the fallback is called directly.
 */
public class StartScreenTest extends Switches.TestCase {
    @Test
    public void aStartScreenRoutesOnce() {
        Object screen = new Object();
        assertFalse(StartScreen.alreadyRouted(screen));
        assertTrue(StartScreen.alreadyRouted(screen));
        assertFalse(StartScreen.alreadyRouted(new Object()));
        assertFalse(StartScreen.alreadyFollowed(screen));
        assertTrue(StartScreen.alreadyFollowed(screen));
    }

    @Test
    public void offTwitchRoutesAsItWould() {
        Switches.defaultsWithOff(Features.FIX_START_SCREEN);
        Object screen = new Object();
        assertFalse(StartScreen.alreadyRouted(screen));
        assertFalse(StartScreen.alreadyRouted(screen));
        assertFalse(StartScreen.onCreate(screen));
    }

    @Test
    public void creationStartsTheWaitAndNeverSkips() {
        assertFalse(StartScreen.onCreate(mock(Activity.class)));
    }

    @Test
    public void theFallbackRoutesOnlyAWaitingScreen() {
        StartScreen.fallback(new WeakReference<>(null));
        Activity waiting = mock(Activity.class);
        StartScreen.fallback(new WeakReference<>(waiting));
        Activity launched = mock(Activity.class);
        when(launched.getIntent()).thenReturn(mock(Intent.class));
        StartScreen.fallback(new WeakReference<>(launched));
        Activity routed = mock(Activity.class);
        StartScreen.alreadyRouted(routed);
        StartScreen.fallback(new WeakReference<>(routed));
        Activity closing = mock(Activity.class);
        when(closing.isFinishing()).thenReturn(true);
        StartScreen.fallback(new WeakReference<>(closing));
        Activity gone = mock(Activity.class);
        when(gone.isDestroyed()).thenReturn(true);
        StartScreen.fallback(new WeakReference<>(gone));
        assertFalse(Guard.failed(Features.FIX_START_SCREEN));
    }

    @Test
    public void theFallbackAnswersAsTwitchDoesOnBranchsError() {
        // Opened from a Branch link, and Branch never answers: the link goes, the screen routes, and what Twitch
        // runs right after routing runs too, so Branch's late answer finds all done.
        Activity screen = mock(Activity.class);
        Intent launch = mock(Intent.class);
        android.net.Uri link = mock(android.net.Uri.class);
        when(screen.getIntent()).thenReturn(launch);
        when(launch.getData()).thenReturn(link);
        // Opened from another link: it stays.
        Activity other = mock(Activity.class);
        Intent otherLaunch = mock(Intent.class);
        when(other.getIntent()).thenReturn(otherLaunch);
        when(otherLaunch.getData()).thenReturn(mock(android.net.Uri.class));
        try (org.mockito.MockedStatic<StartScreen> start = org.mockito.Mockito.mockStatic(StartScreen.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            start.when(() -> StartScreen.isBranchLink(link)).thenReturn(true);
            StartScreen.fallback(new WeakReference<>(screen));
            StartScreen.fallback(new WeakReference<>(other));
            org.mockito.Mockito.verify(launch).setData(null);
            org.mockito.Mockito.verify(otherLaunch, org.mockito.Mockito.never()).setData(org.mockito.ArgumentMatchers.any());
            start.verify(() -> StartScreen.route(screen));
            start.verify(() -> StartScreen.afterRoute(screen));
            start.verify(() -> StartScreen.afterRoute(other));
        }
        assertFalse(Guard.failed(Features.FIX_START_SCREEN));
    }

    @Test
    public void aFailureLeavesTwitchAsItIs() {
        StartScreen.fallback(new WeakReference<>("not a start screen"));
        assertTrue(Guard.failed(Features.FIX_START_SCREEN));
        assertFalse(StartScreen.alreadyRouted(new Object()));
        reset();
        assertTrue(Features.CORE_SELF_REPAIR < Features.FIX_START_SCREEN);
        Switches.truncateAt(Features.FIX_START_SCREEN);
        assertFalse(StartScreen.onCreate(new Object()));
        assertFalse(StartScreen.alreadyRouted(new Object()));
        assertFalse(StartScreen.alreadyFollowed(new Object()));
    }
}
