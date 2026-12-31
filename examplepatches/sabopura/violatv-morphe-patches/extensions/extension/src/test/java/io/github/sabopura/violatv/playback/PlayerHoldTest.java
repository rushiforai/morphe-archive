package io.github.sabopura.violatv.playback;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.appearance.HoldMenu;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

public class PlayerHoldTest {
    private static MotionEvent at(int action, float x, float y) {
        MotionEvent e = mock(MotionEvent.class);
        when(e.getActionMasked()).thenReturn(action);
        when(e.getX()).thenReturn(x);
        when(e.getY()).thenReturn(y);
        return e;
    }

    @Test public void waitsForOneFingerAndCancelsOnSwipeOrChangedPlayer() {
        try (PlayerFixture fixture = new PlayerFixture();
             MockedStatic<ViewConfiguration> config = mockStatic(ViewConfiguration.class);
             MockedStatic<HoldMenu> factory = mockStatic(HoldMenu.class)) {
            ViewGroup screen = mock(ViewGroup.class);
            ViewGroup player = mock(ViewGroup.class);
            ViewGroup theatre = mock(ViewGroup.class);
            Object presenter = new Object();
            when(player.getContext()).thenReturn(fixture.context);
            Resources resources = fixture.context.getResources();
            when(player.getResources()).thenReturn(resources);
            DisplayMetrics metrics = new DisplayMetrics();
            metrics.density = 1;
            when(player.getResources().getDisplayMetrics()).thenReturn(metrics);
            when(player.getParent()).thenReturn(theatre);
            when(theatre.getParent()).thenReturn(screen);
            when(theatre.getId()).thenReturn(PlayerFixture.CONTAINER);
            when(player.getWidth()).thenReturn(400);
            when(player.getHeight()).thenReturn(224);
            when(player.isShown()).thenReturn(true);
            when(player.isAttachedToWindow()).thenReturn(true);
            when(screen.getWidth()).thenReturn(400);
            ViewConfiguration thresholds = mock(ViewConfiguration.class);
            when(thresholds.getScaledTouchSlop()).thenReturn(9);
            config.when(() -> ViewConfiguration.get(any())).thenReturn(thresholds);
            fixture.onScreen(presenter, player, new Object(), 0);
            MotionEvent down = at(MotionEvent.ACTION_DOWN, 200, 160);
            HoldMenu menu = mock(HoldMenu.class);
            factory.when(() -> HoldMenu.open(player, presenter, 200, 160)).thenReturn(menu);
            when(player.isShown()).thenReturn(false);
            PlayerHold.begin(screen, down);
            when(player.isShown()).thenReturn(true);
            PlayerHold.begin(screen, at(MotionEvent.ACTION_DOWN, 200, 210));
            PlayerHold.begin(screen, at(MotionEvent.ACTION_DOWN, 90, 155));
            PlayerHold.begin(screen, at(MotionEvent.ACTION_DOWN, 110, 120));
            verify(screen, never()).postDelayed(any(), anyLong());
            PlayerHold.begin(screen, down);
            ArgumentCaptor<Runnable> wait = ArgumentCaptor.forClass(Runnable.class);
            verify(screen).postDelayed(wait.capture(), anyLong());
            assertFalse(PlayerHold.follow(screen, at(MotionEvent.ACTION_MOVE, 201, 162)));
            assertFalse(PlayerHold.follow(screen, at(MotionEvent.ACTION_MOVE, 200, 149)));
            verify(screen).removeCallbacks(wait.getValue());
            wait.getValue().run();
            factory.verifyNoInteractions();

            // A theatre below the window origin can still reach the top edge of the hold area.
            doAnswer(call -> {
                ((int[]) call.getArgument(0))[1] = 24;
                return null;
            }).when(screen).getLocationInWindow(any(int[].class));
            PlayerHold.begin(screen, at(MotionEvent.ACTION_DOWN, 200, 110));
            verify(screen, times(2)).postDelayed(wait.capture(), anyLong());
            assertFalse(PlayerHold.follow(screen, at(MotionEvent.ACTION_CANCEL, 200, 110)));
            doNothing().when(screen).getLocationInWindow(any(int[].class));
            clearInvocations(screen);
            PlayerHold.begin(screen, down);
            verify(screen).postDelayed(wait.capture(), anyLong());
            assertFalse(PlayerHold.owns(player));
            factory.when(HoldMenu::hasTools).thenReturn(true);
            assertTrue(PlayerHold.owns(player));
            assertTrue(Reload.longPress(null, down));
            io.github.sabopura.violatv.core.Switches.set(Features.PLAYBACK_RELOAD, false);
            fixture.kind(presenter, false);
            assertTrue("keep the native VOD hold out of the menu", Reload.longPress(null, down));
            fixture.events.verify(() -> PlayerEvents.retry(presenter, 0, true), never());
            wait.getValue().run();
            assertTrue(PlayerHold.owns(player));
            assertTrue(PlayerHold.follow(screen, at(MotionEvent.ACTION_MOVE, 200, 98)));
            verify(menu).move(0, -62);
            assertTrue(PlayerHold.follow(screen, at(MotionEvent.ACTION_UP, 200, 98)));
            verify(menu).finish(true);
            assertFalse(PlayerHold.follow(screen, down));
            PlayerHold.begin(screen, down);
            verify(screen, times(2)).postDelayed(wait.capture(), anyLong());
            wait.getValue().run();
            assertTrue(PlayerHold.follow(screen, at(MotionEvent.ACTION_POINTER_DOWN, 200, 130)));
            verify(menu).finish(false);
            PlayerHold.begin(screen, down);
            verify(screen, times(3)).postDelayed(wait.capture(), anyLong());
            when(player.isAttachedToWindow()).thenReturn(false);
            wait.getValue().run();
            factory.verify(() -> HoldMenu.open(player, presenter, 200, 160), times(2));
            when(player.isAttachedToWindow()).thenReturn(true);
            factory.when(() -> HoldMenu.open(player, presenter, 200, 160)).thenThrow(new IllegalStateException("closed"));
            wait.getValue().run();
            assertTrue(Guard.failed(Features.PLAYBACK_GESTURES));
            PlayerHold.follow(screen, at(MotionEvent.ACTION_CANCEL, 0, 0));
        }
    }

    @Test public void offersOnlyAvailableToolsAndPlacesSpeedInTheMiddle() {
        ViewGroup video = mock(ViewGroup.class);
        ViewGroupOverlay overlay = mock(ViewGroupOverlay.class);
        when(video.getOverlay()).thenReturn(overlay);
        Object presenter = new Object();
        try (MockedStatic<Tools> tools = mockStatic(Tools.class);
             MockedConstruction<HoldMenu> made = mockConstruction(HoldMenu.class, (menu, created) ->
                     assertEquals(java.util.List.of(Tools.DANMAKU, Tools.QUALITY, Tools.SPEED, Tools.SLEEP, Tools.RELOAD),
                             created.arguments().get(4)))) {
            assertNull(HoldMenu.open(video, presenter, 100, 140));
            io.github.sabopura.violatv.core.Switches.set(Features.PLAYBACK_MUTE_LOCK, false);
            io.github.sabopura.violatv.core.Switches.set(Features.PLAYBACK_SPEED, true);
            tools.when(() -> Tools.available(anyString())).thenAnswer(call -> !Tools.MUTE.equals(call.getArgument(0)));
            HoldMenu shown = HoldMenu.open(video, presenter, 100, 140);
            assertEquals(1, made.constructed().size());
            verify(overlay).add(shown);
        } finally {
            io.github.sabopura.violatv.core.Switches.reset();
        }
    }
}
