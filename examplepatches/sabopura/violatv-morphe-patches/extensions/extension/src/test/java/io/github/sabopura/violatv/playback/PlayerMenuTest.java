package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The rows ViolaTV adds to the player's settings, and what each row does: speed, sleep timer, mute, lock. */
public class PlayerMenuTest {
    private PlayerFixture fixture;
    private final Object player = new Object();
    private final Object media = new Object();
    private View view;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        // The channel's volume row is tested with ChannelMemoryTest; these count Twitch's player rows without it.
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        view = fixture.theatreView();
    }

    @After
    public void stop() {
        TouchLock.sdk = 0;
        fixture.close();
    }

    @Test
    public void theSheetGetsTheRowsOfTheFeaturesThatAreOnOnce() {
        fixture.onScreen(player, view, media, 0);
        View button = muteButtonBesideTheVideo();
        ViewGroup list = mock(ViewGroup.class);
        View anchor = fixture.view();
        when(anchor.getParent()).thenReturn(list);
        Drawable back = mock(Drawable.class);
        Drawable.ConstantState state = mock(Drawable.ConstantState.class);
        when(back.getConstantState()).thenReturn(state);
        when(state.newDrawable()).thenReturn(back);
        when(back.mutate()).thenReturn(back);
        when(anchor.getBackground()).thenReturn(back);
        when(anchor.getLayoutParams()).thenReturn(new ViewGroup.LayoutParams(-1, 96));
        TextView model = mock(TextView.class);
        ViewGroup.MarginLayoutParams margins = new ViewGroup.MarginLayoutParams(-2, -2);
        margins.leftMargin = 32;
        when(model.getLayoutParams()).thenReturn(margins);
        when(anchor.findViewById(PlayerFixture.ANCHOR_TEXT)).thenReturn(model);
        View root = fixture.view();
        when(root.findViewById(PlayerFixture.ANCHOR)).thenReturn(anchor);
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            assertSame(anchor, PlayerEvents.sheetView(root, PlayerFixture.ANCHOR));
            assertEquals("reload, audio_only, speed, sleep, mute, lock", 6, frames.constructed().size());
            verify(list, times(6)).addView(any(View.class));
            verify(frames.constructed().get(0)).setBackground(back);
            verify(texts.constructed().get(0)).setText("Reload the stream");
            verify(texts.constructed().get(1)).setText("Audio only: Off");
            verify(texts.constructed().get(2)).setText("Playback speed: 1x");
            verify(texts.constructed().get(3)).setText("Sleep timer: off");
            verify(texts.constructed().get(4)).setText("Mute");
            verify(texts.constructed().get(5)).setText("Lock the screen");

            // Each row reads its text again when the sheet shows.
            ArgumentCaptor<View.OnAttachStateChangeListener> shown = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(frames.constructed().get(2)).addOnAttachStateChangeListener(shown.capture());
            fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(1.5f);
            shown.getValue().onViewAttachedToWindow(frames.constructed().get(2));
            shown.getValue().onViewDetachedFromWindow(frames.constructed().get(2));
            verify(texts.constructed().get(2)).setText("Playback speed: 1.5x");

            // A row that acts on the player closes the sheet first; mute keeps it open.
            View sheetRoot = mock(View.class);
            View outside = mock(View.class);
            when(outside.performClick()).thenReturn(true);
            when(sheetRoot.findViewById(PlayerFixture.OUTSIDE)).thenReturn(outside);
            FrameLayout reload = frames.constructed().get(0);
            when(reload.getRootView()).thenReturn(sheetRoot);
            when(reload.getContext()).thenReturn(fixture.context);
            click(reload).onClick(reload);
            verify(outside).performClick();
            fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
            FrameLayout mute = frames.constructed().get(4);
            click(mute).onClick(mute);
            verify(button).performClick();
            verify(texts.constructed().get(4)).setText("Unmute");
            verify(mute, never()).getRootView();

            // The mute row shows while the player has Twitch's button, read again each time the sheet shows.
            ArgumentCaptor<View.OnAttachStateChangeListener> muteShown = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(mute).addOnAttachStateChangeListener(muteShown.capture());
            verify(mute).setVisibility(View.VISIBLE);
            ViewGroup theatre = (ViewGroup) view.getParent();
            when(theatre.findViewById(PlayerFixture.MUTE)).thenReturn(null);
            muteShown.getValue().onViewAttachedToWindow(mute);
            verify(mute).setVisibility(View.GONE);
            when(theatre.findViewById(PlayerFixture.MUTE)).thenReturn(button);
            muteShown.getValue().onViewAttachedToWindow(mute);
            verify(mute, times(2)).setVisibility(View.VISIBLE);

            // A mute that fails turns off mute and lock alone: the menu's other rows go on, and both rows hide.
            when(button.getContentDescription()).thenThrow(new IllegalStateException("released"));
            click(mute).onClick(mute);
            assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
            assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
            verify(texts.constructed().get(4)).setText("Mute or unmute");
            muteShown.getValue().onViewAttachedToWindow(mute);
            verify(mute, times(2)).setVisibility(View.GONE);

            // The list's children: ViolaTV's rows are marked, so a sheet built again doesn't add them twice.
            when(list.getChildCount()).thenReturn(2);
            View twitchRow = mock(View.class);
            FrameLayout ours = frames.constructed().get(2);
            when(ours.getTag()).thenReturn(PlayerMenu.MARK);
            when(list.getChildAt(0)).thenReturn(twitchRow);
            when(list.getChildAt(1)).thenReturn(ours);
            PlayerMenu.add(anchor);
            assertEquals(6, frames.constructed().size());

            // Refreshing reads the marked rows' texts again.
            when(ours.getChildCount()).thenReturn(1);
            when(ours.getChildAt(0)).thenReturn(texts.constructed().get(2));
            PlayerMenu.Row speed = PlayerMenu.rows().get(2);
            when(texts.constructed().get(2).getTag()).thenReturn(speed);
            fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(2f);
            PlayerMenu.refresh();
            verify(texts.constructed().get(2)).setText("Playback speed: 2x");
            verify(ours, times(3)).setVisibility(View.VISIBLE);
            FrameLayout empty = frames.constructed().get(3);
            when(empty.getTag()).thenReturn(PlayerMenu.MARK);
            when(list.getChildAt(0)).thenReturn(empty);
            PlayerMenu.refresh();
            FrameLayout plain = frames.constructed().get(5);
            when(plain.getTag()).thenReturn(PlayerMenu.MARK);
            when(plain.getChildCount()).thenReturn(1);
            when(plain.getChildAt(0)).thenReturn(mock(View.class));
            when(list.getChildAt(0)).thenReturn(plain);
            PlayerMenu.refresh();
            assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));

            // A refresh that fails (it runs from a row's list) turns the menu off, not the app.
            when(list.getChildCount()).thenThrow(new IllegalStateException("gone"));
            PlayerMenu.refresh();
            assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
        }
    }

    @Test
    public void aSheetBuiltBeforeTheControlsShowsMuteOnceTheyAreThere() {
        fixture.onScreen(player, view, media, 0);
        View anchor = fixture.view();
        ViewGroup list = mock(ViewGroup.class);
        when(anchor.getParent()).thenReturn(list);
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            PlayerMenu.add(anchor);
            assertEquals("the mute row is there, hidden", 6, frames.constructed().size());
            FrameLayout mute = frames.constructed().get(4);
            verify(mute).setVisibility(View.GONE);
            verify(texts.constructed().get(4), never()).setText(any(CharSequence.class));
            View button = muteButtonBesideTheVideo();
            ArgumentCaptor<View.OnAttachStateChangeListener> shown = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(mute).addOnAttachStateChangeListener(shown.capture());
            shown.getValue().onViewAttachedToWindow(mute);
            verify(mute).setVisibility(View.VISIBLE);
            verify(texts.constructed().get(4)).setText("Mute");
            click(mute).onClick(mute);
            verify(button).performClick();
        }
    }

    @Test
    public void theReloadRowShowsOnALiveStreamOnly() {
        // Q6-V10: the row without its check passed every test, and a video reloaded starts over at 0:00 (QA 1.1.0, R1-24).
        fixture.onScreen(player, view, media, 0);
        PlayerMenu.Row reload = PlayerMenu.rows().get(0);
        assertEquals("Reload the stream", reload.text.get());
        assertTrue(reload.shown.getAsBoolean());
        fixture.kind(player, false);
        assertFalse(reload.shown.getAsBoolean());
    }

    @Test
    public void rowsFollowTheirSwitchesAndPlainSheetsAreLeftAlone() {
        for (int feature : new int[]{Features.PLAYBACK_RELOAD, Features.PLAYBACK_SPEED, Features.PLAYBACK_SLEEP_TIMER, Features.PLAYBACK_MUTE_LOCK}) {
            Switches.set(feature, false);
        }
        assertEquals("manual audio-only stays offered while patched and healthy", 1, PlayerMenu.rows().size());
        assertFalse("hidden when no player is on screen", PlayerMenu.rows().get(0).shown.getAsBoolean());
        Object prefsBefore = PlayerFixture.read(io.github.sabopura.violatv.core.Settings.class, "preferences");
        PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences",
                new io.github.sabopura.violatv.core.MemoryPreferences());
        try {
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, true);
            assertTrue("global pause hides manual audio-only row too (G6)", PlayerMenu.rows().isEmpty());
        } finally {
            io.github.sabopura.violatv.core.Settings.pause(fixture.context, false);
            PlayerFixture.write(io.github.sabopura.violatv.core.Settings.class, "preferences", prefsBefore);
        }
        Guard.failed(Features.PLAYBACK_AUDIO_ONLY, new IllegalStateException("broken"));
        assertTrue(PlayerMenu.rows().isEmpty());
        View anchor = fixture.view();
        when(anchor.getParent()).thenReturn(mock(ViewGroup.class));
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class)) {
            PlayerMenu.add(anchor);
            when(anchor.getParent()).thenReturn(null);
            PlayerMenu.add(anchor);
            assertTrue(frames.constructed().isEmpty());
        }
        PlayerMenu.refresh();
        View root = fixture.view();
        when(root.findViewById(7)).thenReturn(null);
        assertNull(PlayerEvents.sheetView(root, 7));
        View other = fixture.view();
        when(root.findViewById(8)).thenReturn(other);
        assertSame(other, PlayerEvents.sheetView(root, 8));
        verify(other, never()).post(any());
        when(root.findViewById(9)).thenReturn(other);
        when(root.getContext()).thenThrow(new IllegalStateException("gone"));
        assertSame(other, PlayerEvents.sheetView(root, 9));
        assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void twitchsOwnSheetLookupRunsOnceAndItsErrorGoesOnToTwitch() {
        View root = fixture.view();
        when(root.findViewById(11)).thenThrow(new IllegalStateException("Twitch's lookup"));
        try {
            PlayerEvents.sheetView(root, 11);
            org.junit.Assert.fail("Twitch's error was swallowed");
        } catch (IllegalStateException expected) {
            verify(root, times(1)).findViewById(11);
        }
    }

    @Test
    public void aRowCopiesWhatItCanOfTwitchsRow() {
        View anchor = fixture.view();
        Drawable shared = mock(Drawable.class);
        when(anchor.getBackground()).thenReturn(shared);
        TextView model = mock(TextView.class);
        when(model.getLayoutParams()).thenReturn(new ViewGroup.LayoutParams(-2, -2));
        PlayerMenu.Row row = new PlayerMenu.Row(() -> "Row", () -> {
        }, false);
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            PlayerMenu.rowView(anchor, model, row, mock(ViewGroup.class));
            PlayerMenu.rowView(anchor, null, row, mock(ViewGroup.class));
            verify(frames.constructed().get(0), never()).setBackground(any());
            verify(texts.constructed().get(1), never()).setTextSize(anyInt(), anyFloat());
            row.tap.run();
        }
    }

    @Test
    public void aRowThatFailsInTwitchsCallsTurnsTheMenuOffNotTheApp() {
        View anchor = fixture.view();
        boolean[] broken = {false};
        PlayerMenu.Row row = new PlayerMenu.Row(() -> {
            if (broken[0]) throw new IllegalStateException("gone");
            return "Row";
        }, () -> {
            throw new IllegalStateException("released");
        }, false);
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            PlayerMenu.rowView(anchor, null, row, mock(ViewGroup.class));
            FrameLayout frame = frames.constructed().get(0);
            click(frame).onClick(frame);
            assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
            clearFailures();
            broken[0] = true;
            ArgumentCaptor<View.OnAttachStateChangeListener> shown = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(frame).addOnAttachStateChangeListener(shown.capture());
            shown.getValue().onViewAttachedToWindow(frame);
            assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
        }
    }

    @Test
    public void aSheetThatPostsAFailingRowTurnsTheMenuOff() {
        View anchor = fixture.view();
        when(anchor.getParent()).thenThrow(new IllegalStateException("gone"));
        PlayerMenu.found(anchor);
        assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void theStreamScreensSheetClosesAsTheScreensBackDoes() {
        View inside = fixture.view();
        View root = mock(View.class);
        when(inside.getRootView()).thenReturn(root);
        PlayerMenu.close(inside);
        Activity activity = mock(Activity.class);
        when(inside.getContext()).thenReturn(activity);
        PlayerMenu.close(inside);
        verify(activity).onBackPressed();
        View outside = mock(View.class);
        when(root.findViewById(PlayerFixture.OUTSIDE)).thenReturn(outside);
        PlayerMenu.close(inside);
        verify(activity, times(2)).onBackPressed();
        when(outside.performClick()).thenReturn(true);
        PlayerMenu.close(inside);
        verify(activity, times(2)).onBackPressed();
    }

    @Test
    public void speedListsTheSpeedsAndSetsTwitchsOwn() {
        Speed.choose();
        fixture.onScreen(player, view, media, 0);
        assertEquals("1x", Speed.format(1f));
        assertEquals("0.75x", Speed.format(0.75f));
        try (MockedStatic<PickSheet> sheets = mockStatic(PickSheet.class)) {
            Speed.choose();
            ArgumentCaptor<PickSheet.Picked> pick = ArgumentCaptor.forClass(PickSheet.Picked.class);
            sheets.verify(() -> PickSheet.show(any(), eq(Features.PLAYBACK_SPEED), eq("Playback speed"), any(), eq(2), pick.capture()));
            pick.getValue().picked(0);
            fixture.events.verify(() -> PlayerEvents.setRate(player, 0.5f));
        }
        fixture.events.when(() -> PlayerEvents.setRate(any(), any())).thenThrow(new IllegalStateException("released"));
        Speed.set(player, 2f);
        assertTrue(Guard.failed(Features.PLAYBACK_SPEED));
    }

    @Test
    public void aFastLiveStreamGoesBackTo1xAtTheEdge() {
        fixture.onScreen(player, view, media, 0);
        Speed.tick(player, view);
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(0.75f);
        Speed.tick(player, view);
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(1.5f);
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenReturn(5_000L);
        Speed.tick(player, view);
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenReturn(0L);
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenReturn(1_500L);
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(player, 1f));
        assertEquals("Caught up with the stream: back to 1x", fixture.notes.get(0));
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(60_000L);
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(player, 1f));
        Switches.set(Features.PLAYBACK_SPEED, false);
        Speed.tick(player, view);
        Switches.set(Features.PLAYBACK_SPEED, true);
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenThrow(new IllegalStateException("released"));
        Speed.tick(player, view);
        assertTrue(Guard.failed(Features.PLAYBACK_SPEED));
    }

    @Test
    public void aLiveStreamSpedUpHereGoesBackTo1xWhenSwitchedOff() {
        // Twitch has no speed for live streams and the catch-up at the edge stopped with the switch: the stream stayed
        // fast, stalling at the edge (G6, QA 1.1.0, Q6-V3). A video, and a speed Twitch set, are left as they are.
        fixture.onScreen(player, view, media, 0);
        Speed.set(player, 1.5f);
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(1.5f);
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenReturn(8_000L);
        Switches.set(Features.PLAYBACK_SPEED, false);
        PlayerFixture.write(PlayerEvents.class, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.2.0\",\"applied\":{\"core.player_hooks\":[],\"playback.speed\":[]},\"skipped\":{}}"));
        fixture.events.clearInvocations();
        OnScreen.tick();
        fixture.events.verify(() -> PlayerEvents.setRate(player, 1f));
        fixture.events.clearInvocations();
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
        Switches.set(Features.PLAYBACK_SPEED, true);
        Speed.set(player, 2f);
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(60_000L);
        Switches.set(Features.PLAYBACK_SPEED, false);
        fixture.events.clearInvocations();
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
        Object other = new Object();
        fixture.events.when(() -> PlayerEvents.rateOf(other)).thenReturn(1.5f);
        Speed.tick(other, view);
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
        // Switched off while the live stream reconnects (no IVS player for a moment): it was forgotten and stayed fast
        // once IVS came back (QA 1.1.0, Q6-W7).
        Switches.set(Features.PLAYBACK_SPEED, true);
        fixture.onScreen(player, view, media, 0);
        Speed.set(player, 1.5f);
        Switches.set(Features.PLAYBACK_SPEED, false);
        fixture.events.when(() -> PlayerEvents.mediaOf(any())).thenReturn(null);
        fixture.events.clearInvocations();
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(any(), any()), never());
        fixture.onScreen(player, view, media, 0);
        Speed.tick(player, view);
        fixture.events.verify(() -> PlayerEvents.setRate(player, 1f));
    }

    @Test
    public void theSleepTimerPausesThePlayerOnTime() {
        Sleep.choose();
        fixture.onScreen(player, view, media, 0);
        assertEquals("Off", Sleep.minutes(0));
        assertEquals("15 minutes", Sleep.minutes(15));
        try (MockedStatic<PickSheet> sheets = mockStatic(PickSheet.class)) {
            Sleep.choose();
            ArgumentCaptor<PickSheet.Picked> pick = ArgumentCaptor.forClass(PickSheet.Picked.class);
            // Off is ticked while the timer is off.
            sheets.verify(() -> PickSheet.show(any(), eq(Features.PLAYBACK_SLEEP_TIMER), eq("Sleep timer"), any(), eq(0), pick.capture()));
            pick.getValue().picked(1);
        }
        assertEquals("Sleep timer: 15 min left", Sleep.label());
        assertEquals(1, fixture.posted.size());
        fixture.runPosted();
        assertEquals("not yet: checked again", 1, fixture.posted.size());
        Sleep.set(fixture.context, 15, System.currentTimeMillis() - 16 * 60_000L);
        Sleep.check();
        fixture.events.verify(() -> PlayerEvents.pause(player));
        assertEquals("Sleep timer: paused", fixture.notes.get(0));
        assertEquals(0, Fields.sleepDeadline());
        assertEquals("Sleep timer: off", Sleep.label());
        Sleep.check();
        Sleep.set(fixture.context, 0, System.currentTimeMillis());
        assertEquals(0, Fields.sleepDeadline());
        // Off by the time it runs out, or no player left: nothing to pause.
        Sleep.set(fixture.context, 15, System.currentTimeMillis() - 16 * 60_000L);
        Switches.set(Features.PLAYBACK_SLEEP_TIMER, false);
        Sleep.check();
        Switches.set(Features.PLAYBACK_SLEEP_TIMER, true);
        Fields.noPlayer();
        Sleep.set(fixture.context, 15, System.currentTimeMillis() - 16 * 60_000L);
        Sleep.check();
        fixture.events.verify(() -> PlayerEvents.pause(player));
        Fields.playerOnScreen(player, view);
        fixture.events.when(() -> PlayerEvents.pause(player)).thenThrow(new IllegalStateException("released"));
        Sleep.set(fixture.context, 15, System.currentTimeMillis() - 16 * 60_000L);
        Sleep.check();
        assertTrue(Guard.failed(Features.PLAYBACK_SLEEP_TIMER));
    }

    /** Twitch's labels for its mute button: "Mute" while muted, "Unmute" while not. */
    private void twitchsMuteLabels() {
        Resources resources = fixture.context.getResources();
        when(resources.getIdentifier("mute_button_text", "string", "tv.twitch.android.app")).thenReturn(40);
        when(resources.getIdentifier("unmute_button_text", "string", "tv.twitch.android.app")).thenReturn(41);
        when(fixture.context.getString(40)).thenReturn("Mute");
        when(fixture.context.getString(41)).thenReturn("Unmute");
    }

    /** A mute button labelled as Twitch does, toggled by its press. */
    private View twitchsMuteButton() {
        twitchsMuteLabels();
        View button = mock(View.class);
        when(button.getContext()).thenReturn(fixture.context);
        CharSequence[] label = {"Unmute"};
        when(button.getContentDescription()).thenAnswer(call -> label[0]);
        when(button.performClick()).thenAnswer(call -> {
            label[0] = "Mute".contentEquals(label[0]) ? "Unmute" : "Mute";
            return true;
        });
        return button;
    }

    /** Twitch's mute button in the controls in the stream screen's video container, with the video. */
    private View muteButtonBesideTheVideo() {
        View button = twitchsMuteButton();
        when(((ViewGroup) view.getParent()).findViewById(PlayerFixture.MUTE)).thenReturn(button);
        return button;
    }

    @Test
    public void mutePressesTwitchsOwnButtonAndReadsItsLabel() {
        assertNull("no player on screen", TouchLock.muteButton());
        assertNull(TouchLock.muted());
        TouchLock.toggleMute();
        fixture.onScreen(player, view, media, 0);
        assertNull("a player without Twitch's controls", TouchLock.muteButton());
        assertFalse(TouchLock.muteShown());
        assertEquals("Mute or unmute", TouchLock.muteLabel());
        TouchLock.toggleMute();

        View button = muteButtonBesideTheVideo();
        assertSame(button, TouchLock.muteButton());
        assertTrue(TouchLock.muteShown());
        assertEquals(Boolean.FALSE, TouchLock.muted());
        assertEquals("Mute", TouchLock.muteLabel());
        TouchLock.toggleMute();
        verify(button).performClick();
        assertEquals(Boolean.TRUE, TouchLock.muted());
        assertEquals("Unmute", TouchLock.muteLabel());
        TouchLock.toggleMute();
        verify(button, times(2)).performClick();
        assertEquals("Mute", TouchLock.muteLabel());

        // Controls built again forget the mute their button shows: the press that changed nothing is pressed again.
        CharSequence[] label = {"Mute"};
        int[] presses = {0};
        when(button.getContentDescription()).thenAnswer(call -> label[0]);
        when(button.performClick()).thenAnswer(call -> {
            if (presses[0]++ > 0) label[0] = "Unmute";
            return true;
        });
        TouchLock.toggleMute();
        assertEquals(2, presses[0]);
        assertEquals(Boolean.FALSE, TouchLock.muted());

        // A press that leaves the button saying something ViolaTV doesn't know is not pressed again.
        when(button.performClick()).thenAnswer(call -> {
            presses[0]++;
            label[0] = "Stummschalten";
            return true;
        });
        presses[0] = 0;
        label[0] = "Unmute";
        TouchLock.toggleMute();
        assertEquals(1, presses[0]);
        assertNull(TouchLock.muted());
        assertEquals("Mute or unmute", TouchLock.muteLabel());
        assertTrue("the row still shows, to toggle", TouchLock.muteShown());

        // Nor is one whose state wasn't known before (no label yet): every tap is one press of Twitch's button.
        label[0] = null;
        assertNull(TouchLock.muted());
        TouchLock.toggleMute();
        assertEquals(2, presses[0]);

        // An app without Twitch's labels never reads as either.
        when(fixture.context.getResources().getIdentifier(eq("mute_button_text"), eq("string"), any())).thenReturn(0);
        when(fixture.context.getResources().getIdentifier(eq("unmute_button_text"), eq("string"), any())).thenReturn(0);
        label[0] = "Mute";
        assertNull(TouchLock.muted(button));
        label[0] = "Unmute";
        assertNull(TouchLock.muted(button));

        // A button whose press fails turns the feature off, and a feature that is off presses nothing.
        when(button.performClick()).thenThrow(new IllegalStateException("released"));
        TouchLock.toggleMute();
        assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
        assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
        assertFalse(TouchLock.muteShown());
        org.mockito.Mockito.clearInvocations(button);
        TouchLock.toggleMute();
        verify(button, never()).performClick();

        // A player out of the window has no button.
        when(view.isAttachedToWindow()).thenReturn(false);
        assertNull(TouchLock.muteButton());
    }

    @Test
    public void readingTheMuteThatFailsTurnsTheFeatureOffAlone() {
        fixture.onScreen(player, view, media, 0);
        View button = muteButtonBesideTheVideo();
        when(button.getContentDescription()).thenThrow(new IllegalStateException("released"));
        assertEquals("Mute or unmute", TouchLock.muteLabel());
        assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
        clearFailures();
        when(((ViewGroup) view.getParent()).findViewById(PlayerFixture.MUTE)).thenThrow(new IllegalStateException("gone"));
        assertFalse(TouchLock.muteShown());
        assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
        assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void theMuteButtonIsLookedForInTheStreamScreenOnly() {
        // The stream screen's video container holds the video (in a pane of its own) and Twitch's controls; the
        // home feed under it keeps a preview with a mute button of its own in the same content.
        ViewGroup theatre = (ViewGroup) view.getParent();
        ViewGroup pane = mock(ViewGroup.class);
        when(pane.getParent()).thenReturn(theatre);
        when(view.getParent()).thenReturn(pane);
        ViewGroup content = mock(ViewGroup.class);
        when(theatre.getParent()).thenReturn(content);
        View feedPreviewMute = twitchsMuteButton();
        when(content.findViewById(PlayerFixture.MUTE)).thenReturn(feedPreviewMute);
        fixture.onScreen(player, view, media, 0);

        assertNull("never the feed's", TouchLock.muteButton());
        verify(content, never()).findViewById(anyInt());
        assertFalse("the mute row hides", PlayerMenu.rows().get(4).shown.getAsBoolean());
        assertTrue("the lock stays", PlayerMenu.rows().get(5).shown.getAsBoolean());
        TouchLock.toggleMute();

        View controls = twitchsMuteButton();
        when(theatre.findViewById(PlayerFixture.MUTE)).thenReturn(controls);
        assertSame(controls, TouchLock.muteButton());
        View nearer = twitchsMuteButton();
        when(pane.findViewById(PlayerFixture.MUTE)).thenReturn(nearer);
        assertSame("the nearest the video first", nearer, TouchLock.muteButton());
        TouchLock.toggleMute();
        verify(nearer).performClick();
        verify(controls, never()).performClick();
        verify(feedPreviewMute, never()).performClick();

        // A player that isn't in the stream screen (a feed preview) has none.
        View preview = fixture.view();
        when(preview.getParent()).thenReturn(content);
        Fields.playerOnScreen(player, preview);
        assertNull(TouchLock.muteButton());

        ((java.util.Map<?, ?>) PlayerFixture.read(Ids.class, "KNOWN")).clear();
        Fields.playerOnScreen(player, view);
        when(fixture.context.getResources().getIdentifier(eq("mute_button"), eq("id"), any())).thenReturn(0);
        assertNull("an app without Twitch's button", TouchLock.muteButton());
    }

    @Test
    public void aLockThatFailsTurnsTheFeatureOffAlone() {
        Activity activity = mock(Activity.class);
        when(view.getContext()).thenReturn(activity);
        fixture.onScreen(player, view, media, 0);
        when(activity.getWindow()).thenThrow(new IllegalStateException("finishing"));
        TouchLock.lock();
        assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
        assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void theLockTakesEveryTouchUntilItsButtonIsHeld() {
        TouchLock.lock();
        Activity activity = mock(Activity.class);
        when(view.getContext()).thenReturn(activity);
        fixture.onScreen(player, view, media, 0);
        Window window = mock(Window.class);
        ViewGroup decor = mock(ViewGroup.class);
        when(activity.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(activity.getResources()).thenReturn(resources);
        when(activity.getApplicationContext()).thenReturn(activity);
        OnBackInvokedDispatcher back = mock(OnBackInvokedDispatcher.class);
        when(activity.getOnBackInvokedDispatcher()).thenReturn(back);
        TouchLock.sdk = 33;
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            TouchLock.lock();
            FrameLayout cover = frames.constructed().get(0);
            verify(decor).addView(eq(cover), any(ViewGroup.LayoutParams.class));
            assertEquals("Screen locked", fixture.notes.get(0));
            when(cover.isAttachedToWindow()).thenReturn(true);
            assertTrue(TouchLock.locked());
            TouchLock.lock();
            assertEquals("locked once", 1, frames.constructed().size());

            ArgumentCaptor<View.OnTouchListener> touches = ArgumentCaptor.forClass(View.OnTouchListener.class);
            verify(cover).setOnTouchListener(touches.capture());
            assertTrue(touches.getValue().onTouch(cover, mock(MotionEvent.class)));
            ArgumentCaptor<View.OnKeyListener> keys = ArgumentCaptor.forClass(View.OnKeyListener.class);
            verify(cover).setOnKeyListener(keys.capture());
            assertTrue(keys.getValue().onKey(cover, KeyEvent.KEYCODE_BACK, mock(KeyEvent.class)));
            assertFalse(keys.getValue().onKey(cover, KeyEvent.KEYCODE_VOLUME_UP, mock(KeyEvent.class)));
            ArgumentCaptor<OnBackInvokedCallback> gesture = ArgumentCaptor.forClass(OnBackInvokedCallback.class);
            verify(back).registerOnBackInvokedCallback(eq(OnBackInvokedDispatcher.PRIORITY_OVERLAY), gesture.capture());
            gesture.getValue().onBackInvoked();

            // The unlock button: a short press does nothing, a hold unlocks.
            TextView unlock = texts.constructed().get(0);
            ArgumentCaptor<View.OnTouchListener> button = ArgumentCaptor.forClass(View.OnTouchListener.class);
            verify(unlock).setOnTouchListener(button.capture());
            assertTrue(button.getValue().onTouch(unlock, action(MotionEvent.ACTION_DOWN)));
            assertTrue(button.getValue().onTouch(unlock, action(MotionEvent.ACTION_MOVE)));
            assertTrue(button.getValue().onTouch(unlock, action(MotionEvent.ACTION_UP)));
            assertTrue(button.getValue().onTouch(unlock, action(MotionEvent.ACTION_CANCEL)));
            verify(unlock, times(2)).removeCallbacks(any(Runnable.class));
            ArgumentCaptor<Runnable> held = ArgumentCaptor.forClass(Runnable.class);
            verify(unlock).postDelayed(held.capture(), eq(TouchLock.HOLD_MILLIS));
            held.getValue().run();
            verify(decor).removeView(cover);
            verify(back).unregisterOnBackInvokedCallback(gesture.getValue());
            assertFalse(TouchLock.locked());

            // The player leaving unlocks too; a failing unlock turns the feature off.
            ArgumentCaptor<View.OnAttachStateChangeListener> gone = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(view).addOnAttachStateChangeListener(gone.capture());
            gone.getValue().onViewAttachedToWindow(view);
            doThrow(new IllegalStateException("detached")).when(decor).removeView(cover);
            gone.getValue().onViewDetachedFromWindow(view);
            assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
        }
        TouchLock.sdk = 0;
        Switches.reset();
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            TouchLock.lock();
            verify(back).registerOnBackInvokedCallback(anyInt(), any());
            ArgumentCaptor<View.OnAttachStateChangeListener> gone = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(view, times(2)).addOnAttachStateChangeListener(gone.capture());
            gone.getValue().onViewDetachedFromWindow(view);
            verify(back).unregisterOnBackInvokedCallback(any());
        }
        when(view.getContext()).thenReturn(fixture.context);
        TouchLock.lock();
    }

    @Test
    public void theUnlockPillClearsTheStatusBarAtTheTopOfTheScreen() {
        // QA 1.1.0, Q20-3: bottomMargin=48dp collided with portrait chat restriction labels and landscape banners.
        Activity activity = mock(Activity.class);
        Resources resources = mock(Resources.class);
        when(activity.getResources()).thenReturn(resources);
        when(resources.getIdentifier("status_bar_height", "dimen", "android")).thenReturn(0);
        assertEquals(80, TouchLock.topMargin(activity, 2f));
        when(resources.getIdentifier("status_bar_height", "dimen", "android")).thenReturn(42);
        when(resources.getDimensionPixelSize(42)).thenReturn(110);
        assertEquals(134, TouchLock.topMargin(activity, 2f));

        when(view.getContext()).thenReturn(activity);
        fixture.onScreen(player, view, media, 0);
        Window window = mock(Window.class);
        ViewGroup decor = mock(ViewGroup.class);
        when(activity.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(activity.getApplicationContext()).thenReturn(activity);
        TouchLock.sdk = 0;
        try (MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class);
             MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            TouchLock.lock();
            FrameLayout cover = frames.constructed().get(0);
            ArgumentCaptor<FrameLayout.LayoutParams> place = ArgumentCaptor.forClass(FrameLayout.LayoutParams.class);
            verify(cover).addView(eq(texts.constructed().get(0)), place.capture());
            assertEquals(android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL, place.getValue().gravity);
            assertEquals(134, place.getValue().topMargin);
            ArgumentCaptor<View.OnAttachStateChangeListener> gone = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(view).addOnAttachStateChangeListener(gone.capture());
            gone.getValue().onViewDetachedFromWindow(view);
        }
    }

    @Test
    public void notesAreInJapaneseOnAJapanesePhone() {
        Locale.setDefault(Locale.JAPANESE);
        assertTrue(Notice.japanese());
        assertEquals("配信を読み込み直す", PlayerMenu.rows().get(0).text.get());
        assertEquals("スリープタイマー：オフ", Sleep.label());
        assertEquals("15 分", Sleep.minutes(15));
    }

    @Test
    public void liveCaptionsRowsKeepToggleAndHistoryVisibleWhenPausedFromMenu() {
        fixture.onScreen(player, view, media, 0);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        LiveCaptions.menuOff = false;
        LiveCaptions.menuOffLoaded = true;
        java.util.List<PlayerMenu.Row> rows = PlayerMenu.rows();
        PlayerMenu.Row toggleRow = rows.get(rows.size() - 3);
        PlayerMenu.Row recapRow = rows.get(rows.size() - 2);
        PlayerMenu.Row historyRow = rows.get(rows.size() - 1);
        assertEquals("Live captions: On", toggleRow.text.get());
        assertTrue(toggleRow.shown.getAsBoolean());
        assertTrue(recapRow.shown.getAsBoolean());
        assertEquals("Caption history", historyRow.text.get());
        assertTrue(historyRow.shown.getAsBoolean());

        // Pausing captions from PlayerMenu hides Recap but keeps Toggle and Caption history visible to turn back on!
        toggleRow.tap.run();
        assertEquals("Live captions: Off", toggleRow.text.get());
        assertTrue(toggleRow.shown.getAsBoolean());
        assertFalse(recapRow.shown.getAsBoolean());
        assertTrue(historyRow.shown.getAsBoolean());
        LiveCaptions.menuOff = false;
    }

    private static void clearFailures() {
        java.util.Arrays.fill((boolean[]) PlayerFixture.read(Guard.class, "FAILED"), false);
    }

    private static View.OnClickListener click(FrameLayout row) {
        ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
        verify(row).setOnClickListener(click.capture());
        return click.getValue();
    }

    private static MotionEvent action(int action) {
        MotionEvent event = mock(MotionEvent.class);
        when(event.getActionMasked()).thenReturn(action);
        return event;
    }
}
