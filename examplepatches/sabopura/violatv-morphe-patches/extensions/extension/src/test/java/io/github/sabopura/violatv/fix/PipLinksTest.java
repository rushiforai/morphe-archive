package io.github.sabopura.violatv.fix;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** B8: a shrink asked during picture in picture is asked again once picture in picture ends; nothing else changes. */
public class PipLinksTest {
    private final Object theatre = new Object();
    private final Object player = new Object();
    private final Object link = new Object();
    private MockedStatic<PipLinks> bridges;

    @Before
    public void start() {
        Switches.reset();
        Fields.noPendingShrink();
        bridges = mockStatic(PipLinks.class, CALLS_REAL_METHODS);
    }

    @After
    public void stop() {
        bridges.close();
        Fields.noPendingShrink();
        Switches.reset();
    }

    @Test
    public void aShrinkRefusedInPictureInPictureComesAgainWhenItEnds() {
        bridges.when(() -> PipLinks.inPictureInPicture(theatre)).thenReturn(true);
        assertFalse(PipLinks.shrink(theatre, link));
        PipLinks.pictureInPictureChanged(player, true);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.tell(player, false));
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(2));
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(2));
    }

    @Test
    public void aShrinkOutsidePictureInPictureIsTwitchsAlone() {
        bridges.when(() -> PipLinks.shrinkTheatre(theatre, link)).thenReturn(true);
        assertTrue(PipLinks.shrink(theatre, link));
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
    }

    @Test
    public void offNothingWaits() {
        Switches.set(Features.FIX_PIP_LINKS, false);
        bridges.when(() -> PipLinks.inPictureInPicture(theatre)).thenReturn(true);
        PipLinks.shrink(theatre, link);
        Switches.set(Features.FIX_PIP_LINKS, true);
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
        // Switched off while waiting: the ask is dropped.
        PipLinks.shrink(theatre, link);
        Switches.set(Features.FIX_PIP_LINKS, false);
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(2));
    }

    @Test
    public void failingBridgesStillPassTheCallsOn() {
        bridges.when(() -> PipLinks.inPictureInPicture(any())).thenThrow(new IllegalStateException("moved"));
        PipLinks.shrink(theatre, link);
        assertTrue(Guard.failed(Features.FIX_PIP_LINKS));
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
    }

    @Test
    public void twitchsErrorsGoOnToTwitchOnceAndAFailedAskStopsTheFix() {
        IllegalStateException gone = new IllegalStateException("gone");
        bridges.when(() -> PipLinks.shrinkTheatre(any(), any())).thenThrow(gone);
        try {
            PipLinks.shrink(theatre, link);
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(gone, thrown);
        }
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
        bridges.when(() -> PipLinks.tell(any(), anyBoolean())).thenThrow(gone);
        try {
            PipLinks.pictureInPictureChanged(player, true);
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(gone, thrown);
        }
        bridges.verify(() -> PipLinks.tell(player, true), times(1));
        assertFalse(Guard.failed(Features.FIX_PIP_LINKS));
        // The ask that waited fails when it comes again: the player was told once, and the fix stops.
        bridges.when(() -> PipLinks.inPictureInPicture(theatre)).thenReturn(true);
        bridges.when(() -> PipLinks.shrinkTheatre(any(), any())).thenReturn(false);
        PipLinks.shrink(theatre, link);
        bridges.when(() -> PipLinks.shrinkTheatre(any(), any())).thenThrow(new IllegalStateException("moved"));
        bridges.when(() -> PipLinks.tell(any(), anyBoolean())).thenAnswer(call -> null);
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.tell(player, false), times(1));
        assertTrue(Guard.failed(Features.FIX_PIP_LINKS));
    }

    @Test
    public void bridgesAreEmptyUntilPatched() {
        bridges.close();
        assertFalse(PipLinks.shrinkTheatre(null, null));
        assertFalse(PipLinks.inPictureInPicture(null));
        PipLinks.tell(null, false);
        bridges = mockStatic(PipLinks.class, CALLS_REAL_METHODS);
        bridges.verify(() -> PipLinks.tell(any(), anyBoolean()), never());
    }

    @Test
    public void watchStreakCalloutContainersHideDuringPictureInPictureAndRestoreOnExitOrOff() throws Exception {
        PipLinks.PIP_CALLOUTS.clear();
        android.app.Application app = org.mockito.Mockito.mock(android.app.Application.class);
        android.app.Activity activity = org.mockito.Mockito.mock(android.app.Activity.class);
        android.view.Window window = org.mockito.Mockito.mock(android.view.Window.class);
        android.view.ViewGroup decor = org.mockito.Mockito.mock(android.view.ViewGroup.class);
        android.content.res.Resources resources = org.mockito.Mockito.mock(android.content.res.Resources.class);
        android.view.ViewTreeObserver observer = org.mockito.Mockito.mock(android.view.ViewTreeObserver.class);
        org.mockito.Mockito.when(activity.getWindow()).thenReturn(window);
        org.mockito.Mockito.when(window.getDecorView()).thenReturn(decor);
        org.mockito.Mockito.when(decor.getViewTreeObserver()).thenReturn(observer);
        org.mockito.Mockito.when(activity.getResources()).thenReturn(resources);
        org.mockito.Mockito.when(resources.getIdentifier(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.eq("id"), org.mockito.ArgumentMatchers.any()))
                .thenAnswer(c -> ((String) c.getArgument(0)).hashCode());

        android.view.View parentCallout = mockNamedView("private_callouts_parent_container", android.view.View.VISIBLE);
        android.view.View streakCompose = mockNamedView("watch_streak_maintained_callout_compose_view", android.view.View.VISIBLE);
        org.mockito.Mockito.when(decor.getChildCount()).thenReturn(2);
        org.mockito.Mockito.when(decor.getChildAt(0)).thenReturn(parentCallout);
        org.mockito.Mockito.when(decor.getChildAt(1)).thenReturn(streakCompose);

        // Second concurrent non-PiP activity (M2: must NEVER restore pip activity's hidden callout banners!).
        android.app.Activity otherActivity = org.mockito.Mockito.mock(android.app.Activity.class);
        android.view.Window otherWindow = org.mockito.Mockito.mock(android.view.Window.class);
        android.view.ViewGroup otherDecor = org.mockito.Mockito.mock(android.view.ViewGroup.class);
        org.mockito.Mockito.when(otherActivity.getWindow()).thenReturn(otherWindow);
        org.mockito.Mockito.when(otherWindow.getDecorView()).thenReturn(otherDecor);
        org.mockito.Mockito.when(otherDecor.getViewTreeObserver()).thenReturn(observer);
        org.mockito.Mockito.when(otherActivity.isInPictureInPictureMode()).thenReturn(false);

        java.lang.reflect.Field watched = io.github.sabopura.violatv.layout.ScreenWatch.class.getDeclaredField("watched");
        watched.setAccessible(true);
        watched.set(null, null);
        java.lang.reflect.Field looks = io.github.sabopura.violatv.layout.ScreenWatch.class.getDeclaredField("LOOKS");
        looks.setAccessible(true);
        ((java.util.List<?>) looks.get(null)).clear();

        try {
            // Even with chat.hide_alerts OFF (default), entering PiP hides watch-streak banners immediately!
            Switches.set(Features.CHAT_HIDE_ALERTS, false);
            PipLinks.start(app);
            org.mockito.ArgumentCaptor<android.app.Application.ActivityLifecycleCallbacks> cap =
                    org.mockito.ArgumentCaptor.forClass(android.app.Application.ActivityLifecycleCallbacks.class);
            org.mockito.Mockito.verify(app).registerActivityLifecycleCallbacks(cap.capture());
            cap.getValue().onActivityCreated(activity, null);
            cap.getValue().onActivityCreated(otherActivity, null);
            org.mockito.ArgumentCaptor<android.view.ViewTreeObserver.OnGlobalLayoutListener> layoutCap =
                    org.mockito.ArgumentCaptor.forClass(android.view.ViewTreeObserver.OnGlobalLayoutListener.class);
            org.mockito.Mockito.verify(observer, org.mockito.Mockito.atLeastOnce()).addOnGlobalLayoutListener(layoutCap.capture());

            org.mockito.Mockito.when(activity.isInPictureInPictureMode()).thenReturn(false);
            layoutCap.getAllValues().get(0).onGlobalLayout();
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, parentCallout.getVisibility());
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, streakCompose.getVisibility());

            org.mockito.Mockito.when(activity.isInPictureInPictureMode()).thenReturn(true);
            PipLinks.pictureInPictureChanged(player, true);
            // Second layout while still in PiP reuses the same per-Activity NamedViews instance AND survives non-PiP otherActivity!
            PipLinks.pictureInPictureChanged(player, true);
            PipLinks.look(otherActivity, otherDecor);
            org.junit.Assert.assertEquals(android.view.View.GONE, parentCallout.getVisibility());
            org.junit.Assert.assertEquals(android.view.View.GONE, streakCompose.getVisibility());

            // Exiting PiP puts Twitch's visibility back immediately.
            org.mockito.Mockito.when(activity.isInPictureInPictureMode()).thenReturn(false);
            PipLinks.pictureInPictureChanged(player, false);
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, parentCallout.getVisibility());
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, streakCompose.getVisibility());

            // Destroying a PiP activity via Look.gone also releases and restores its callouts cleanly.
            org.mockito.Mockito.when(activity.isInPictureInPictureMode()).thenReturn(true);
            PipLinks.look(activity, decor);
            org.junit.Assert.assertEquals(android.view.View.GONE, parentCallout.getVisibility());
            cap.getValue().onActivityDestroyed(activity);
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, parentCallout.getVisibility());
            cap.getValue().onActivityCreated(activity, null);

            // Turning fix.pip_links off while in PiP also puts the views back.
            PipLinks.look(activity, decor);
            org.junit.Assert.assertEquals(android.view.View.GONE, parentCallout.getVisibility());
            Switches.set(Features.FIX_PIP_LINKS, false);
            PipLinks.look(activity, decor);
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, parentCallout.getVisibility());

            // Failure inside look trips Guard and restores views cleanly.
            Switches.set(Features.FIX_PIP_LINKS, true);
            PipLinks.look(activity, decor);
            org.junit.Assert.assertEquals(android.view.View.GONE, parentCallout.getVisibility());
            org.mockito.Mockito.when(activity.isInPictureInPictureMode()).thenThrow(new IllegalStateException("pip error"));
            PipLinks.look(activity, decor);
            assertTrue(Guard.failed(Features.FIX_PIP_LINKS));
            org.junit.Assert.assertEquals(android.view.View.VISIBLE, parentCallout.getVisibility());
        } finally {
            PipLinks.PIP_CALLOUTS.clear();
            watched.set(null, null);
            ((java.util.List<?>) looks.get(null)).clear();
        }
    }

    private static android.view.View mockNamedView(String name, int initialVisibility) {
        android.view.View view = org.mockito.Mockito.mock(android.view.View.class);
        org.mockito.Mockito.when(view.getId()).thenReturn(name.hashCode());
        int[] current = {initialVisibility};
        org.mockito.Mockito.when(view.getVisibility()).thenAnswer(c -> current[0]);
        org.mockito.Mockito.doAnswer(c -> {
            current[0] = c.getArgument(0);
            return null;
        }).when(view).setVisibility(org.mockito.ArgumentMatchers.anyInt());
        return view;
    }
}
