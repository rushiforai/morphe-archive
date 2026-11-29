package io.github.sabopura.violatv.ui;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.View;
import android.view.Window;
import android.view.WindowInsets;

import org.junit.Test;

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
}
