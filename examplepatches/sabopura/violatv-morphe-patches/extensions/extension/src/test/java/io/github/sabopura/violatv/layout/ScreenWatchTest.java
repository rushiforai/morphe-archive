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
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** One watch for every screen feature; G7 tidies the bottom bar (views hidden by name: NamedViewsTest). */
public class ScreenWatchTest {
    /** Material's bottom bar, by its kept name, with the public methods the feature calls. */
    public static class BottomNavigationView extends ViewGroup {
        int mode = 1;
        /** A bar that throws when asked its mode. */
        boolean broken;
        /** How many times it was asked its mode. */
        int asked;
        final Menu menu;

        public BottomNavigationView(Menu menu) {
            super(null);
            this.menu = menu;
        }

        public int getLabelVisibilityMode() {
            asked++;
            if (broken) throw new IllegalStateException("gone");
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
        Field watched = ScreenWatch.class.getDeclaredField("watched");
        watched.setAccessible(true);
        watched.set(null, null);
        Field looks = ScreenWatch.class.getDeclaredField("LOOKS");
        looks.setAccessible(true);
        ((List<?>) looks.get(null)).clear();
        ScreenWatch.clock = android.os.SystemClock::uptimeMillis;
        NamedViewsTest.forget(Bits.HIDDEN);
    }

    @After
    public void reset() {
        ScreenWatch.clock = android.os.SystemClock::uptimeMillis;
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
        // Destroyed: the layout listener comes off, and every look hears it (a lambda's look ignores it).
        when(observer.isAlive()).thenReturn(true);
        callbacks.onActivityDestroyed(activity);
        verify(observer).removeOnGlobalLayoutListener(layout.getValue());
        List<Activity> gone = new ArrayList<>();
        ScreenWatch.add(app, new ScreenWatch.Look() {
            @Override
            public void look(Activity a, View d) {
            }

            @Override
            public void gone(Activity a) {
                gone.add(a);
            }
        });
        // A screen made before the watch, or whose window has gone, has no listener to take off.
        when(observer.isAlive()).thenReturn(false);
        callbacks.onActivityCreated(activity, null);
        callbacks.onActivityDestroyed(activity);
        callbacks.onActivityDestroyed(activity);
        verify(observer, times(1)).removeOnGlobalLayoutListener(any());
        assertEquals(List.of(activity, activity), gone);
        // ViolaTV's own screens are left alone, and refresh(target) runs only target across watched Twitch activities.
        ScreenWatch.Look targeted = (a, d) -> seen.add("targeted");
        ScreenWatch.refresh(null);
        ScreenWatch.refresh(targeted);
        io.github.sabopura.violatv.ui.SettingsActivity ownScreen = mock(io.github.sabopura.violatv.ui.SettingsActivity.class);
        Window ownWin = mock(Window.class);
        when(ownScreen.getWindow()).thenReturn(ownWin);
        when(ownWin.getDecorView()).thenReturn(decor);
        callbacks.onActivityCreated(ownScreen, null);
        callbacks.onActivityCreated(activity, null);
        ScreenWatch.refresh(targeted);
        ScreenWatch.refresh((a, d) -> {
            throw new IllegalStateException("boom");
        });
        callbacks.onActivityDestroyed(ownScreen);
        callbacks.onActivityDestroyed(activity);
        ScreenWatch.look(new io.github.sabopura.violatv.ui.SettingsActivity());
        assertEquals(5, seen.size());
        assertEquals("targeted", seen.get(4));
    }

    @Test
    public void burstGlobalLayoutsCoalesceToLeadingAndOneTrailingPassAndCancelOnDestroy() {
        Application app = mock(Application.class);
        List<Long> runs = new ArrayList<>();
        long[] now = {1_000L};
        ScreenWatch.clock = () -> now[0];
        ScreenWatch.add(app, (a, d) -> runs.add(now[0]));

        ArgumentCaptor<Application.ActivityLifecycleCallbacks> screens = ArgumentCaptor.forClass(Application.ActivityLifecycleCallbacks.class);
        verify(app).registerActivityLifecycleCallbacks(screens.capture());
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        when(observer.isAlive()).thenReturn(true);
        when(decor.getViewTreeObserver()).thenReturn(observer);

        List<Runnable> posted = new ArrayList<>();
        List<Long> delays = new ArrayList<>();
        when(decor.postDelayed(any(Runnable.class), org.mockito.ArgumentMatchers.anyLong())).thenAnswer(call -> {
            posted.add(call.getArgument(0));
            delays.add(call.getArgument(1));
            return true;
        });

        Application.ActivityLifecycleCallbacks callbacks = screens.getValue();
        callbacks.onActivityCreated(activity, null);
        ArgumentCaptor<ViewTreeObserver.OnGlobalLayoutListener> cap = ArgumentCaptor.forClass(ViewTreeObserver.OnGlobalLayoutListener.class);
        verify(observer).addOnGlobalLayoutListener(cap.capture());
        ViewTreeObserver.OnGlobalLayoutListener listener = cap.getValue();

        // First layout runs synchronously (leading edge, zero 1-frame flash).
        listener.onGlobalLayout();
        assertEquals(List.of(1_000L), runs);
        assertTrue(posted.isEmpty());

        // Burst of 3 layouts within 16ms schedules at most ONE trailing postDelayed for remaining 11ms.
        now[0] = 1_005L;
        listener.onGlobalLayout();
        now[0] = 1_008L;
        listener.onGlobalLayout();
        now[0] = 1_012L;
        listener.onGlobalLayout();
        assertEquals(List.of(1_000L), runs);
        assertEquals(1, posted.size());
        assertEquals(Long.valueOf(11L), delays.get(0));

        // Trailing runnable fires at 1_016L and executes look(activity) once.
        now[0] = 1_016L;
        posted.remove(0).run();
        assertEquals(List.of(1_000L, 1_016L), runs);

        // If another layout fires after FRAME_MS while a trailing callback was still queued, it cancels the pending one and runs immediately.
        now[0] = 1_020L;
        listener.onGlobalLayout();
        assertEquals(1, posted.size());
        now[0] = 1_040L;
        listener.onGlobalLayout();
        verify(decor).removeCallbacks(any(Runnable.class));
        posted.clear();
        assertEquals(List.of(1_000L, 1_016L, 1_040L), runs);

        // Clock wrap/backward safety branch (elapsed < 0) also runs synchronously.
        now[0] = 1_030L;
        listener.onGlobalLayout();
        assertEquals(List.of(1_000L, 1_016L, 1_040L, 1_030L), runs);

        // Fallback when View.postDelayed returns false (mock View without handler): runs immediately.
        when(decor.postDelayed(any(Runnable.class), org.mockito.ArgumentMatchers.anyLong())).thenReturn(false);
        now[0] = 1_035L;
        listener.onGlobalLayout();
        assertEquals(List.of(1_000L, 1_016L, 1_040L, 1_030L, 1_035L), runs);

        // Destroy while trailing callback is pending removes callback from decor and ignores stale run().
        when(decor.postDelayed(any(Runnable.class), org.mockito.ArgumentMatchers.anyLong())).thenAnswer(call -> {
            posted.add(call.getArgument(0));
            return true;
        });
        now[0] = 1_040L;
        listener.onGlobalLayout();
        assertEquals(1, posted.size());
        Runnable stale = posted.remove(0);
        callbacks.onActivityDestroyed(activity);
        verify(decor, times(2)).removeCallbacks(any(Runnable.class));
        stale.run();
        listener.onGlobalLayout();
        assertEquals(5, runs.size());
    }

    /** Review of Q2, finding 1: a look that throws reaches neither Twitch's layout nor the looks after it. */
    @Test
    public void aLookThatThrowsStopsNothingElse() {
        Application app = mock(Application.class);
        List<String> seen = new ArrayList<>();
        ScreenWatch.add(app, (a, d) -> {
            throw new IllegalStateException("a feature's own bug");
        });
        ScreenWatch.add(app, (a, d) -> seen.add("second"));
        ScreenWatch.look(activity);
        assertEquals(List.of("second"), seen);
    }

    /** A view of [decor] named [name], whose visibility is what was last set. */
    private static View named(String name, int visibility) {
        return NamedViewsTest.view(View.class, name, visibility);
    }

    /** NavBar's memory and its Create button's, as at the app's start. */
    private static void forget() throws ReflectiveOperationException {
        for (String name : new String[] {"UNLABELED_BARS", "HIDDEN_TABS"}) {
            Field field = NavBar.class.getDeclaredField(name);
            field.setAccessible(true);
            ((Map<?, ?>) field.get(null)).clear();
        }
        NamedViewsTest.forget(NavBar.CREATE_BUTTON);
    }

    @Test
    public void theBottomBarLosesTheChosenParts() throws ReflectiveOperationException {
        forget();
        Menu menu = mock(Menu.class);
        MenuItem create = mock(MenuItem.class);
        boolean[] shown = {true};
        when(create.isVisible()).thenAnswer(call -> shown[0]);
        org.mockito.Mockito.doAnswer(call -> {
            shown[0] = call.getArgument(0);
            return null;
        }).when(create).setVisible(org.mockito.ArgumentMatchers.anyBoolean());
        when(menu.findItem("viewer_bottom_nav_create_placeholder".hashCode())).thenReturn(create);
        BottomNavigationView bar = new BottomNavigationView(menu);
        View custom = named("custom_create_bottom_nav_button", View.VISIBLE);
        when(decor.getChildCount()).thenReturn(3);
        when(decor.getChildAt(0)).thenReturn(mock(View.class));
        when(decor.getChildAt(1)).thenReturn(bar);
        when(decor.getChildAt(2)).thenReturn(custom);
        NavBar.tidy(activity, decor);
        verify(create, never()).setVisible(false);
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        NavBar.tidy(activity, decor);
        verify(create).setVisible(false);
        assertEquals(View.GONE, custom.getVisibility());
        assertEquals(1, bar.mode);
        // The labels alone: Create comes back, and Twitch's showing it again doesn't count twice.
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_CREATE, false);
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_LABELS, true);
        NavBar.tidy(activity, decor);
        assertEquals(NavBar.UNLABELED, bar.mode);
        assertTrue(create.isVisible());
        assertEquals(View.VISIBLE, custom.getVisibility());
        verify(create, times(1)).setVisible(true);
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_CREATE, true);
        NavBar.tidy(activity, decor);
        verify(create, times(2)).setVisible(false);
        // Off (Q2b, 2026-12-01: the labels and Create stayed away until the app restarted): each goes back.
        Switches.set(Features.INTERFACE_NAV_BAR, false);
        NavBar.tidy(activity, decor);
        assertEquals(1, bar.mode);
        assertTrue(create.isVisible());
        assertEquals(View.VISIBLE, custom.getVisibility());
        // Nothing is remembered any more: another look changes nothing, even after Twitch itself hides Create or drops
        // the labels (review of Q2b, finding 4).
        shown[0] = false;
        bar.mode = NavBar.UNLABELED;
        NavBar.tidy(activity, decor);
        verify(create, times(2)).setVisible(true);
        assertFalse(create.isVisible());
        assertEquals(NavBar.UNLABELED, bar.mode);
        shown[0] = true;
        bar.mode = 1;
        assertNull(NavBar.barIn(mock(View.class)));
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        when(decor.getChildCount()).thenReturn(1);
        NavBar.tidy(activity, decor);
        NavBar.start(mock(Application.class));
        // A bar and a tab that throw while they are put back are let go.
        when(decor.getChildCount()).thenReturn(3);
        NavBar.tidy(activity, decor);
        assertEquals(NavBar.UNLABELED, bar.mode);
        bar.broken = true;
        org.mockito.Mockito.doThrow(new IllegalStateException("gone")).when(create).isVisible();
        when(decor.getChildAt(0)).thenThrow(new IllegalStateException("gone"));
        NavBar.tidy(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_NAV_BAR));
        assertFalse(NavBar.on());
        assertEquals(View.VISIBLE, custom.getVisibility());
        // The bar and the tab that threw are let go: the next look asks them nothing (review of Q2b, finding 4).
        int asked = bar.asked;
        long tabAsked = org.mockito.Mockito.mockingDetails(create).getInvocations().size();
        NavBar.tidy(activity, decor);
        assertEquals(asked, bar.asked);
        assertEquals(tabAsked, org.mockito.Mockito.mockingDetails(create).getInvocations().size());
        // What is gone is not looked into (review of Q2b, finding 5).
        ViewGroup gone = mock(ViewGroup.class);
        when(gone.getVisibility()).thenReturn(View.GONE);
        when(gone.getChildCount()).thenReturn(1);
        when(gone.getChildAt(0)).thenReturn(bar);
        assertNull(NavBar.barIn(gone));
        verify(gone, never()).getChildAt(anyInt());
    }
}
