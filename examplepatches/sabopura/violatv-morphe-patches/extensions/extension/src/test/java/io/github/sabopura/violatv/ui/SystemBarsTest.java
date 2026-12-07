package io.github.sabopura.violatv.ui;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

/** The settings screen's system bars before Android 11, where the newer calls are missing. */
public class SystemBarsTest {
    private static final int ANDROID_10 = 29;

    @Test
    public void beforeAndroid11ThePaddingComesFromTheSystemWindowInsets() {
        View view = mock(View.class);
        WindowInsets insets = mock(WindowInsets.class);
        when(insets.getSystemWindowInsetLeft()).thenReturn(1);
        when(insets.getSystemWindowInsetTop()).thenReturn(2);
        when(insets.getSystemWindowInsetRight()).thenReturn(3);
        when(insets.getSystemWindowInsetBottom()).thenReturn(4);
        SettingsActivity.padForBars(view, insets, ANDROID_10);
        verify(view).setPadding(1, 2, 3, 4);
    }

    @Test
    public void beforeAndroid11TheIconsFollowThePalette() {
        int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int other = View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        for (boolean dark : new boolean[] {false, true}) {
            Window window = mock(Window.class);
            View decor = mock(View.class);
            when(window.getDecorView()).thenReturn(decor);
            when(decor.getSystemUiVisibility()).thenReturn(other | (dark ? light : 0));
            SettingsActivity.barIcons(window, dark, ANDROID_10);
            verify(decor).setSystemUiVisibility(other | (dark ? 0 : light));
        }
    }

    @Test
    public void thePagesReadLeftToRightInARightToLeftLanguage() {
        // QA 1.1.0, R1b-4: in Arabic the English lines read ".features are working 112": Twitch's theme gives every view
        // the phone language's direction, so the root's alone wasn't taken.
        ViewGroup root = mock(ViewGroup.class);
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        when(root.getViewTreeObserver()).thenReturn(observer);
        SettingsActivity.leftToRight(root);
        verify(root).setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        verify(root).setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_LTR);
        ArgumentCaptor<ViewTreeObserver.OnGlobalLayoutListener> laid = ArgumentCaptor.forClass(ViewTreeObserver.OnGlobalLayoutListener.class);
        verify(observer).addOnGlobalLayoutListener(laid.capture());
        // A row the page added later: its text in the phone's direction takes the page's; one set otherwise keeps its own.
        ViewGroup row = mock(ViewGroup.class);
        View line = mock(View.class);
        View own = mock(View.class);
        when(root.getChildCount()).thenReturn(1);
        when(root.getChildAt(0)).thenReturn(row);
        when(row.getTextDirection()).thenReturn(View.TEXT_DIRECTION_INHERIT);
        when(row.getChildCount()).thenReturn(2);
        when(row.getChildAt(0)).thenReturn(line);
        when(row.getChildAt(1)).thenReturn(own);
        when(line.getTextDirection()).thenReturn(View.TEXT_DIRECTION_LOCALE);
        when(own.getTextDirection()).thenReturn(View.TEXT_DIRECTION_RTL);
        laid.getValue().onGlobalLayout();
        verify(line).setTextDirection(View.TEXT_DIRECTION_INHERIT);
        verify(row, never()).setTextDirection(anyInt());
        verify(own, never()).setTextDirection(anyInt());
    }
}
