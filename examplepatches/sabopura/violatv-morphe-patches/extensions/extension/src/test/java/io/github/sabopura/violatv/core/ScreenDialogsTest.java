package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.view.ContextThemeWrapper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * QA 1.1.0, R1b-1: the sleep timer's sheet open while the phone turned to night: Twitch's player screen was made anew
 * and Android logged the sheet's window as left behind (WindowLeaked). Each of ViolaTV's sheets and dialogs is closed as
 * its screen goes.
 */
public class ScreenDialogsTest {
    private final Application app = mock(Application.class);
    private final Activity screen = mock(Activity.class);
    private final Activity other = mock(Activity.class);

    @Before
    public void setUp() {
        Switches.reset();
        ScreenDialogs.SHOWN.clear();
        ScreenDialogs.watching = false;
        when(screen.getApplication()).thenReturn(app);
        when(other.getApplication()).thenReturn(app);
    }

    @After
    public void tearDown() {
        ScreenDialogs.SHOWN.clear();
        ScreenDialogs.watching = false;
        Switches.reset();
    }

    private static Dialog over(Context context, boolean showing) {
        Dialog dialog = mock(Dialog.class);
        when(dialog.getContext()).thenReturn(context);
        when(dialog.isShowing()).thenReturn(showing);
        return dialog;
    }

    @Test
    public void aGoingScreenClosesItsOwnDialogsAlone() {
        ContextThemeWrapper themed = mock(ContextThemeWrapper.class);
        when(themed.getBaseContext()).thenReturn(screen);
        Dialog sheet = over(themed, true);
        Dialog closed = over(screen, false);
        Dialog elsewhere = over(other, true);
        assertSame(sheet, ScreenDialogs.keep(sheet, Features.PLAYBACK_SLEEP_TIMER));
        ScreenDialogs.keep(closed, Features.PLAYBACK_SPEED);
        ScreenDialogs.keep(elsewhere, Features.INTERFACE_CLEAR_STAGE);
        // Android is told once to say when screens go.
        verify(app, times(1)).registerActivityLifecycleCallbacks(any(ScreenDialogs.Screens.class));
        new ScreenDialogs.Screens().onActivityDestroyed(screen);
        verify(sheet).dismiss();
        verify(closed, never()).dismiss();
        verify(elsewhere, never()).dismiss();
        assertEquals(1, ScreenDialogs.SHOWN.size());
        ScreenDialogs.Screens screens = new ScreenDialogs.Screens();
        screens.onActivityCreated(other, null);
        screens.onActivityStarted(other);
        screens.onActivityResumed(other);
        screens.onActivityPaused(other);
        screens.onActivityStopped(other);
        screens.onActivitySaveInstanceState(other, null);
        verify(elsewhere, never()).dismiss();
        screens.onActivityDestroyed(other);
        verify(elsewhere).dismiss();
        assertTrue(ScreenDialogs.SHOWN.isEmpty());
    }

    @Test
    public void aDialogNotOverAScreenIsLeftAlone() {
        Dialog toast = over(mock(Context.class), true);
        ScreenDialogs.keep(toast, Features.INTERFACE_CLEAR_STAGE);
        assertNull(ScreenDialogs.keep(null, Features.INTERFACE_CLEAR_STAGE));
        assertTrue(ScreenDialogs.SHOWN.isEmpty());
        assertFalse(ScreenDialogs.watching);
    }

    @Test
    public void aDialogOrScreenGoneIsForgottenWithoutClosingAnything() {
        Dialog sheet = over(screen, true);
        ScreenDialogs.keep(sheet, Features.PLAYBACK_SPEED);
        ScreenDialogs.SHOWN.add(new ScreenDialogs.Shown(null, screen, Features.PLAYBACK_SPEED));
        ScreenDialogs.SHOWN.add(new ScreenDialogs.Shown(sheet, null, Features.PLAYBACK_SPEED));
        ScreenDialogs.keep(over(other, true), Features.PLAYBACK_SPEED);
        // Each dialog kept forgets those gone first: the two above, not the one still over its screen.
        assertEquals(2, ScreenDialogs.SHOWN.size());
        verify(sheet, never()).dismiss();
    }

    @Test
    public void dialogsCloseNewestFirstAndOneShownByAClosingIsKept() {
        // The review of R1b: they were closed while the list was walked, oldest first; a dialog that showed another as
        // it closed broke the walk, and Twitch's screen with it.
        Dialog first = over(screen, true);
        Dialog second = over(screen, true);
        Dialog shownByClosing = over(other, true);
        doAnswer(closed -> ScreenDialogs.keep(shownByClosing, Features.INTERFACE_CLEAR_STAGE)).when(second).dismiss();
        ScreenDialogs.keep(first, Features.PLAYBACK_SPEED);
        ScreenDialogs.keep(second, Features.PLAYBACK_SLEEP_TIMER);
        new ScreenDialogs.Screens().onActivityDestroyed(screen);
        org.mockito.InOrder closed = inOrder(first, second);
        closed.verify(second).dismiss();
        closed.verify(first).dismiss();
        assertFalse(Guard.failed(Features.PLAYBACK_SLEEP_TIMER));
        assertEquals(1, ScreenDialogs.SHOWN.size());
    }

    @Test
    public void aDialogThatWontCloseStopsTheFeatureThatShowedIt() {
        Dialog sheet = over(screen, true);
        doThrow(new IllegalArgumentException("not attached to window manager")).when(sheet).dismiss();
        ScreenDialogs.keep(sheet, Features.PLAYBACK_SLEEP_TIMER);
        new ScreenDialogs.Screens().onActivityDestroyed(screen);
        assertTrue(Guard.failed(Features.PLAYBACK_SLEEP_TIMER));
        assertFalse(Guard.failed(Features.PLAYBACK_SPEED));
    }
}
