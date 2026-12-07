package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Nocturne in React Native: the colours React Native hands its views and text change by value, by the screens' mode. */
public class ReactNativeColorsTest {
    private static final int FEATURE = Features.INTERFACE_NOCTURNE_REACT_NATIVE;

    /** One of ViolaTV's own screens (its settings, say). */
    static class OwnScreen extends Activity {
    }

    @Before
    @After
    public void reset() {
        Switches.reset();
        ReactNativeColors.on = false;
        ReactNativeColors.app = null;
        ReactNativeColors.shown = new WeakReference<>(null);
        ReactNativeColors.nightTable = null;
        ReactNativeColors.dayTable = null;
    }

    private static Configuration mode(boolean night) {
        Configuration configuration = new Configuration();
        configuration.uiMode = night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        return configuration;
    }

    /** The app, in [night] mode or not; its lifecycle callbacks caught in [screens]. */
    private static Application app(boolean night) {
        Application app = mock(Application.class);
        Resources resources = mock(Resources.class);
        when(resources.getConfiguration()).thenReturn(mode(night));
        when(app.getResources()).thenReturn(resources);
        return app;
    }

    private static Application.ActivityLifecycleCallbacks started(Application app) {
        ReactNativeColors.start(app);
        ArgumentCaptor<Application.ActivityLifecycleCallbacks> screens = ArgumentCaptor.forClass(Application.ActivityLifecycleCallbacks.class);
        verify(app).registerActivityLifecycleCallbacks(screens.capture());
        return screens.getValue();
    }

    private static <T extends Activity> T screen(Class<T> type, boolean night) {
        T activity = mock(type);
        Resources resources = mock(Resources.class);
        when(resources.getConfiguration()).thenReturn(mode(night));
        when(activity.getResources()).thenReturn(resources);
        return activity;
    }

    /** Whether the colours now follow the night table. */
    private static boolean night() {
        return ReactNativeColors.color(0xFF0E0E10) == Nocturne.BG;
    }

    @Test
    public void nocturneOffLeavesEveryColourAsTwitchGaveIt() {
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        Application app = app(true);
        ReactNativeColors.start(app);
        verify(app, never()).registerActivityLifecycleCallbacks(any());
        assertFalse(ReactNativeColors.on);
        assertEquals(0xFF0E0E10, ReactNativeColors.color(0xFF0E0E10));
        assertEquals(0xFF9147FF, ReactNativeColors.color(Integer.valueOf(0xFF9147FF)));
        ReactNativeColors.border(new Object(), new Object(), 0xFF26262C);
        ReactNativeColors.border(new Object(), new Object(), null);
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void byNightTwitchsInkTakesNocturnesAndItsPurpleFillsTheDeepAccent() {
        started(app(true));
        assertTrue(ReactNativeColors.on);
        assertTrue(night());
        // The values Twitch's dark React Native theme gives (its bundle's color-background-body, -base, -alt, text-base, link).
        assertEquals(Nocturne.BG, ReactNativeColors.color(0xFF0E0E10));
        assertEquals(Nocturne.BG, ReactNativeColors.color(0xFF18181B));
        assertEquals(Nocturne.S2, ReactNativeColors.color(0xFF26262C));
        assertEquals(Nocturne.TX1, ReactNativeColors.color(0xFFEFEFF1));
        assertEquals(Nocturne.ACC, ReactNativeColors.color(0xFFBF94FF));
        assertEquals(Nocturne.ACC, ReactNativeColors.color(0xFFA970FF));
        // The fills that carry white: a button, hovered, pressed; each its own deeper lilac, so pressing still shows.
        for (int i = 0; i < ReactNativeColors.WHITE_ON.length; i++) {
            assertEquals(ReactNativeColors.DEEPS[i], ReactNativeColors.color(0xFF000000 | ReactNativeColors.WHITE_ON[i]));
            assertTrue(ReadableNames.contrast(0xFFFFFFFF, ReactNativeColors.DEEPS[i]) >= 4.5);
            if (i > 0) assertTrue("darker as Twitch's is", ReadableNames.contrast(0xFFFFFFFF, ReactNativeColors.DEEPS[i])
                > ReadableNames.contrast(0xFFFFFFFF, ReactNativeColors.DEEPS[i - 1]));
        }
        assertEquals(Nocturne.DEEP, ReactNativeColors.DEEPS[0]);
        // A translucent grey keeps its alpha (rgba(83, 83, 95, 0.38), a secondary button).
        assertEquals(0x61000000 | (int) Nocturne.NIGHT_GREYS[6][1] & 0xFFFFFF, ReactNativeColors.color(0x6153535F));
        // White, black, status colours and anything transparent stay.
        assertEquals(0xFFFFFFFF, ReactNativeColors.color(0xFFFFFFFF));
        assertEquals(0xFF000000, ReactNativeColors.color(0xFF000000));
        assertEquals(0xFFEB0400, ReactNativeColors.color(0xFFEB0400));
        assertEquals(0x000E0E10, ReactNativeColors.color(0x000E0E10));
        assertEquals(0, ReactNativeColors.color(0));
        // A colour read as some other kind of number still reads.
        assertEquals(Nocturne.BG, ReactNativeColors.color(Long.valueOf(0xFF0E0E10)));
        ReactNativeColors.border(new Object(), new Object(), 0xFF26262C);
        ReactNativeColors.border(new Object(), new Object(), 0xFFEB0400);
        ReactNativeColors.border(new Object(), new Object(), null);
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void byDayTwitchsLightThemeTakesNocturnesDayScale() {
        started(app(false));
        assertFalse(night());
        assertEquals(Nocturne.DAY_BG, ReactNativeColors.color(0xFFF7F7F8));
        assertEquals(Nocturne.DAY_S1, ReactNativeColors.color(0xFFFFFFFF));
        assertEquals(Nocturne.DAY_S2, ReactNativeColors.color(0xFFEFEFF1));
        assertEquals(Nocturne.DAY_TX1, ReactNativeColors.color(0xFF0E0E10));
        assertEquals(Nocturne.DAY_ACC, ReactNativeColors.color(0xFF9147FF));
        assertEquals(Nocturne.DAY_ACC_PRESSED, ReactNativeColors.color(0xFF5C16C5));
        // White text on the day accent reads.
        assertTrue(ReadableNames.contrast(0xFFFFFFFF, Nocturne.DAY_ACC) >= 4.5);
    }

    @Test
    public void theTablesHoldComposesValuesOnceSorted() {
        started(app(true));
        for (int[][] table : new int[][][] {ReactNativeColors.nightTable, ReactNativeColors.dayTable}) {
            for (int i = 1; i < table[0].length; i++) assertTrue(table[0][i - 1] < table[0][i]);
            assertEquals(table[0].length, table[1].length);
        }
        int added = 0;
        for (int purple : ReactNativeColors.WHITE_ON) if (!ComposePalettes.NIGHT.containsKey(purple)) added++;
        assertEquals("the night table adds only the purples that carry white", ComposePalettes.NIGHT.size() + added,
            ReactNativeColors.nightTable[0].length);
        assertEquals(ComposePalettes.DAY.size(), ReactNativeColors.dayTable[0].length);
    }

    @Test
    public void theModeFollowsTheAppsScreensNotViolaTvsOwn() {
        Application.ActivityLifecycleCallbacks screens = started(app(false));
        // Before any screen, the app's mode stands for them.
        assertFalse(night());
        Activity twitch = screen(Activity.class, true);
        screens.onActivityPreCreated(twitch, null);
        assertTrue(night());
        assertEquals(Nocturne.BG, ReactNativeColors.color(0xFF0E0E10));

        // ViolaTV's settings may be in another mode; Twitch's screens behind it keep theirs.
        screens.onActivityResumed(screen(OwnScreen.class, false));
        assertTrue(night());

        screens.onActivityResumed(screen(Activity.class, false));
        assertFalse(night());
        assertEquals(Nocturne.DAY_TX1, ReactNativeColors.color(0xFF0E0E10));

        // The other callbacks do nothing.
        screens.onActivityCreated(twitch, null);
        screens.onActivityStarted(twitch);
        screens.onActivityPaused(twitch);
        screens.onActivityStopped(twitch);
        screens.onActivitySaveInstanceState(twitch, null);
        screens.onActivityDestroyed(twitch);
        assertFalse(night());
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void theModeChangingWhileAScreenIsOpenIsFollowed() {
        // Twitch's screens take the phone's dark mode without being made anew and without a callback: the next colour
        // reads the screen's new mode.
        Application.ActivityLifecycleCallbacks screens = started(app(false));
        Activity twitch = mock(Activity.class);
        Resources resources = mock(Resources.class);
        when(twitch.getResources()).thenReturn(resources);
        when(resources.getConfiguration()).thenReturn(mode(false));
        screens.onActivityResumed(twitch);
        assertFalse(night());
        when(resources.getConfiguration()).thenReturn(mode(true));
        assertTrue(night());
        when(resources.getConfiguration()).thenReturn(mode(false));
        assertFalse(night());
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void aScreenThatCannotBeKeptStopsTheFeature() {
        Application.ActivityLifecycleCallbacks screens = started(app(true));
        screens.onActivityResumed(null);
        assertTrue(Guard.failed(FEATURE));
        assertEquals(0xFF0E0E10, ReactNativeColors.color(0xFF0E0E10));
    }

    @Test
    public void aScreenThatCannotSayItsModeStopsTheFeature() {
        Application.ActivityLifecycleCallbacks screens = started(app(true));
        screens.onActivityResumed(mock(Activity.class));
        assertEquals("the colour that can't learn the mode stays Twitch's", 0xFF0E0E10, ReactNativeColors.color(0xFF0E0E10));
        assertTrue(Guard.failed(FEATURE));
        assertNotNull(Guard.error(FEATURE));
        // Stopped, it hands Twitch's colours through.
        assertEquals(0xFF0E0E10, ReactNativeColors.color(0xFF0E0E10));
        ReactNativeColors.border(new Object(), new Object(), 0xFF26262C);
    }

    @Test
    public void aMissingTableGivesTwitchsColourAndStopsTheFeature() {
        started(app(true));
        ReactNativeColors.nightTable = null;
        assertEquals(0xFF0E0E10, ReactNativeColors.color(0xFF0E0E10));
        assertTrue(Guard.failed(FEATURE));
        assertEquals(0xFF0E0E10, ReactNativeColors.color(0xFF0E0E10));
    }

    @Test
    public void aBrokenTableKeepsTwitchsBorderColour() {
        started(app(false));
        ReactNativeColors.dayTable = new int[][] {ReactNativeColors.dayTable[0], new int[0]};
        ReactNativeColors.border(new Object(), new Object(), 0xFFF7F7F8);
        assertTrue(Guard.failed(FEATURE));
        assertNotNull(Guard.error(FEATURE));
    }

    @Test
    public void twitchsOwnErrorsGoOnToTwitch() {
        started(app(true));
        try {
            ReactNativeColors.color(null);
        } catch (NullPointerException expected) {
            assertFalse("Twitch's own error is not ViolaTV's", Guard.failed(FEATURE));
            return;
        }
        throw new AssertionError("a null colour must fail as Twitch's own read would");
    }
}
