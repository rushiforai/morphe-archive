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
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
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
            assertEquals("reload, speed, sleep, mute, lock", 5, frames.constructed().size());
            verify(list, times(5)).addView(any(View.class));
            verify(frames.constructed().get(0)).setBackground(back);
            verify(texts.constructed().get(0)).setText("Reload the stream");
            verify(texts.constructed().get(1)).setText("Playback speed: 1x");
            verify(texts.constructed().get(2)).setText("Sleep timer: off");
            verify(texts.constructed().get(3)).setText("Mute");
            verify(texts.constructed().get(4)).setText("Lock the screen");

            // Each row reads its text again when the sheet shows.
            ArgumentCaptor<View.OnAttachStateChangeListener> shown = ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
            verify(frames.constructed().get(1)).addOnAttachStateChangeListener(shown.capture());
            fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(1.5f);
            shown.getValue().onViewAttachedToWindow(frames.constructed().get(1));
            shown.getValue().onViewDetachedFromWindow(frames.constructed().get(1));
            verify(texts.constructed().get(1)).setText("Playback speed: 1.5x");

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
            FrameLayout mute = frames.constructed().get(3);
            click(mute).onClick(mute);
            fixture.events.verify(() -> PlayerEvents.setMuted(media, true));
            verify(mute, never()).getRootView();

            // A row whose action fails turns the menu off, not the app.
            fixture.events.when(() -> PlayerEvents.mutedOf(media)).thenThrow(new IllegalStateException("released"));
            click(mute).onClick(mute);
            assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));

            // The list's children: ViolaTV's rows are marked, so a sheet built again doesn't add them twice.
            when(list.getChildCount()).thenReturn(2);
            View twitchRow = mock(View.class);
            FrameLayout ours = frames.constructed().get(1);
            when(ours.getTag()).thenReturn(PlayerMenu.MARK);
            when(list.getChildAt(0)).thenReturn(twitchRow);
            when(list.getChildAt(1)).thenReturn(ours);
            PlayerMenu.add(anchor);
            assertEquals(5, frames.constructed().size());

            // Refreshing reads the marked rows' texts again.
            when(ours.getChildCount()).thenReturn(1);
            when(ours.getChildAt(0)).thenReturn(texts.constructed().get(1));
            PlayerMenu.Row speed = PlayerMenu.rows().get(1);
            when(texts.constructed().get(1).getTag()).thenReturn(speed);
            fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(2f);
            PlayerMenu.refresh();
            verify(texts.constructed().get(1)).setText("Playback speed: 2x");
            FrameLayout empty = frames.constructed().get(2);
            when(empty.getTag()).thenReturn(PlayerMenu.MARK);
            when(list.getChildAt(0)).thenReturn(empty);
            PlayerMenu.refresh();
            FrameLayout plain = frames.constructed().get(4);
            when(plain.getTag()).thenReturn(PlayerMenu.MARK);
            when(plain.getChildCount()).thenReturn(1);
            when(plain.getChildAt(0)).thenReturn(mock(View.class));
            when(list.getChildAt(0)).thenReturn(plain);
            PlayerMenu.refresh();
        }
    }

    @Test
    public void rowsFollowTheirSwitchesAndPlainSheetsAreLeftAlone() {
        for (int feature : new int[]{Features.PLAYBACK_RELOAD, Features.PLAYBACK_SPEED, Features.PLAYBACK_SLEEP_TIMER, Features.PLAYBACK_MUTE_LOCK}) {
            Switches.set(feature, false);
        }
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
        try (MockedConstruction<AlertDialog.Builder> builders = mockConstruction(AlertDialog.Builder.class, withSettings().defaultAnswer(RETURNS_SELF))) {
            Speed.choose();
            ArgumentCaptor<DialogInterface.OnClickListener> pick = ArgumentCaptor.forClass(DialogInterface.OnClickListener.class);
            verify(builders.constructed().get(0)).setSingleChoiceItems(any(CharSequence[].class), eq(2), pick.capture());
            DialogInterface dialog = mock(DialogInterface.class);
            pick.getValue().onClick(dialog, 0);
            verify(dialog).dismiss();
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
    public void theSleepTimerPausesThePlayerOnTime() {
        Sleep.choose();
        fixture.onScreen(player, view, media, 0);
        assertEquals("Off", Sleep.minutes(0));
        assertEquals("15 minutes", Sleep.minutes(15));
        try (MockedConstruction<AlertDialog.Builder> builders = mockConstruction(AlertDialog.Builder.class, withSettings().defaultAnswer(RETURNS_SELF))) {
            Sleep.choose();
            ArgumentCaptor<DialogInterface.OnClickListener> pick = ArgumentCaptor.forClass(DialogInterface.OnClickListener.class);
            verify(builders.constructed().get(0)).setItems(any(CharSequence[].class), pick.capture());
            pick.getValue().onClick(mock(DialogInterface.class), 1);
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

    @Test
    public void muteIsIvsOwnAndEndsWithTheNextLoadOfThatPlayer() {
        assertFalse(TouchLock.muted());
        TouchLock.toggleMute();
        fixture.onScreen(player, view, media, 0);
        assertEquals("Mute", TouchLock.muteLabel());
        TouchLock.toggleMute();
        fixture.events.verify(() -> PlayerEvents.setMuted(media, true));
        fixture.events.when(() -> PlayerEvents.mutedOf(media)).thenReturn(true);
        assertEquals("Unmute", TouchLock.muteLabel());
        Object preview = new Object();
        TouchLock.loading(preview);
        Object loading = new Object();
        fixture.events.when(() -> PlayerEvents.mediaOf(loading)).thenReturn(media);
        TouchLock.loading(loading);
        fixture.events.verify(() -> PlayerEvents.setMuted(media, false));
        TouchLock.loading(loading);
        fixture.events.verify(() -> PlayerEvents.setMuted(media, false));
        TouchLock.toggleMute();
        fixture.events.verify(() -> PlayerEvents.setMuted(media, false), times(2));
        fixture.events.when(() -> PlayerEvents.mutedOf(media)).thenReturn(false);
        TouchLock.toggleMute();
        fixture.events.when(() -> PlayerEvents.mediaOf(loading)).thenThrow(new IllegalStateException("released"));
        TouchLock.loading(loading);
        assertTrue(Guard.failed(Features.PLAYBACK_MUTE_LOCK));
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
    public void notesAreInJapaneseOnAJapanesePhone() {
        Locale.setDefault(Locale.JAPANESE);
        assertTrue(Notice.japanese());
        assertEquals("配信を読み込み直す", PlayerMenu.rows().get(0).text.get());
        assertEquals("スリープタイマー：オフ", Sleep.label());
        assertEquals("15 分", Sleep.minutes(15));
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
