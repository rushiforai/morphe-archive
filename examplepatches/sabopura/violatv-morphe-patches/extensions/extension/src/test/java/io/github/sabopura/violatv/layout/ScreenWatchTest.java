package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.Resources;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** One watch for every screen feature; G5 hides Bits' views and G7 tidies the bottom bar. */
public class ScreenWatchTest {
    /** Material's bottom bar, by its kept name, with the public methods the feature calls. */
    public static class BottomNavigationView extends ViewGroup {
        int mode = 1;
        final Menu menu;

        public BottomNavigationView(Menu menu) {
            super(null);
            this.menu = menu;
        }

        public int getLabelVisibilityMode() {
            return mode;
        }

        public void setLabelVisibilityMode(int mode) {
            this.mode = mode;
        }

        public Menu getMenu() {
            return menu;
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
        }
    }

    private final Activity activity = mock(Activity.class);
    private final ViewGroup decor = mock(ViewGroup.class);
    private final Resources resources = mock(Resources.class);

    @Before
    public void screen() throws ReflectiveOperationException {
        Switches.reset();
        Window window = mock(Window.class);
        when(activity.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        when(activity.getResources()).thenReturn(resources);
        when(resources.getIdentifier(anyString(), eq("id"), any())).thenAnswer(call -> {
            String name = call.getArgument(0);
            return name.equals("bit_picker") ? 0 : name.hashCode();
        });
        Field ids = Bits.class.getDeclaredField("ids");
        ids.setAccessible(true);
        ids.set(null, null);
        Field watched = ScreenWatch.class.getDeclaredField("watched");
        watched.setAccessible(true);
        watched.set(null, null);
        Field looks = ScreenWatch.class.getDeclaredField("LOOKS");
        looks.setAccessible(true);
        ((List<?>) looks.get(null)).clear();
    }

    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void oneWatchLetsEveryFeatureLookAfterEachLayout() {
        Application app = mock(Application.class);
        List<String> seen = new ArrayList<>();
        ScreenWatch.add(app, (a, d) -> seen.add("first"));
        ScreenWatch.add(app, (a, d) -> seen.add("second"));
        ArgumentCaptor<Application.ActivityLifecycleCallbacks> screens = ArgumentCaptor.forClass(Application.ActivityLifecycleCallbacks.class);
        verify(app, times(1)).registerActivityLifecycleCallbacks(screens.capture());
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        when(decor.getViewTreeObserver()).thenReturn(observer);
        Application.ActivityLifecycleCallbacks callbacks = screens.getValue();
        callbacks.onActivityCreated(activity, null);
        ArgumentCaptor<ViewTreeObserver.OnGlobalLayoutListener> layout = ArgumentCaptor.forClass(ViewTreeObserver.OnGlobalLayoutListener.class);
        verify(observer).addOnGlobalLayoutListener(layout.capture());
        layout.getValue().onGlobalLayout();
        callbacks.onActivityResumed(activity);
        assertEquals(List.of("first", "second", "first", "second"), seen);
        callbacks.onActivityStarted(activity);
        callbacks.onActivityPaused(activity);
        callbacks.onActivityStopped(activity);
        callbacks.onActivitySaveInstanceState(activity, null);
        callbacks.onActivityDestroyed(activity);
        // ViolaTV's own screens are left alone.
        ScreenWatch.look(new io.github.sabopura.violatv.ui.SettingsActivity());
        assertEquals(4, seen.size());
    }

    @Test
    public void bitsViewsHideWhileOn() {
        View button = mock(View.class);
        when(decor.findViewById("bits_button".hashCode())).thenReturn(button);
        Bits.hide(activity, decor);
        verify(button, never()).setVisibility(View.GONE);
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Bits.hide(activity, decor);
        Bits.hide(activity, decor);
        verify(button, times(2)).setVisibility(View.GONE);
        when(button.getVisibility()).thenReturn(View.GONE);
        Bits.hide(activity, decor);
        verify(button, times(2)).setVisibility(View.GONE);
        Bits.start(mock(Application.class));
        when(decor.findViewById(anyInt())).thenThrow(new IllegalStateException("gone"));
        Bits.hide(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_BITS));
    }

    @Test
    public void theBottomBarLosesTheChosenParts() {
        Menu menu = mock(Menu.class);
        MenuItem create = mock(MenuItem.class);
        when(create.isVisible()).thenReturn(true);
        when(menu.findItem("viewer_bottom_nav_create_placeholder".hashCode())).thenReturn(create);
        BottomNavigationView bar = new BottomNavigationView(menu);
        View custom = mock(View.class);
        when(decor.findViewById("custom_create_bottom_nav_button".hashCode())).thenReturn(custom);
        when(decor.getChildCount()).thenReturn(2);
        when(decor.getChildAt(0)).thenReturn(mock(View.class));
        when(decor.getChildAt(1)).thenReturn(bar);
        NavBar.tidy(activity, decor);
        verify(create, never()).setVisible(false);
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        NavBar.tidy(activity, decor);
        verify(create).setVisible(false);
        verify(custom).setVisibility(View.GONE);
        assertEquals(1, bar.mode);
        // The labels alone: the Create button is shown again by Twitch and stays.
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_CREATE, false);
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_LABELS, true);
        when(create.isVisible()).thenReturn(true);
        NavBar.tidy(activity, decor);
        assertEquals(NavBar.UNLABELED, bar.mode);
        verify(create, org.mockito.Mockito.times(1)).setVisible(false);
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_CREATE, true);
        NavBar.tidy(activity, decor);
        verify(create, org.mockito.Mockito.times(2)).setVisible(false);
        assertNull(NavBar.barIn(mock(View.class)));
        when(decor.getChildCount()).thenReturn(1);
        NavBar.tidy(activity, decor);
        NavBar.start(mock(Application.class));
        when(decor.getChildAt(0)).thenThrow(new IllegalStateException("gone"));
        NavBar.tidy(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_NAV_BAR));
        assertFalse(NavBar.on());
    }
}
