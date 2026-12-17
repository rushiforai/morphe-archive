/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.tabs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FloatingTabBarTest {
    /** Threads' bar colors as Compose colors: its dark gray, white, and black. */
    private static final long DARK = 0xff10101000000000L;
    private static final long LIGHT = 0xffffffff00000000L;
    private static final long BLACK = 0xff00000000000000L;
    /** A color in a color space other than sRGB, whose id sits in the low bits. */
    private static final long WIDE_GAMUT = 0x3c00380038003c07L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startFromTheDefault() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.FLOATING_TAB_BAR.resetToDefault();
        FloatingTabBar.forgetTheme();
        HookStatus.clear();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** The switch starts off, so a default build keeps Threads' own bar and its own answers. */
    @Test public void theSwitchStartsOffAndLeavesTheBarToThreads() {
        assertFalse(Settings.FLOATING_TAB_BAR.defaultValue);
        assertFalse(FloatingTabBar.overlay(0));
        assertTrue(FloatingTabBar.overlay(1));
        assertEquals(DARK, FloatingTabBar.barColor(DARK));
        assertTrue(report(), report().contains(FloatingTabBar.LEFT_TO_THREADS + "switch off 2"));
    }

    /** On, the bar is laid over the screen and its edge to edge color goes see-through. */
    @Test public void onLaysTheBarOverTheScreen() {
        Settings.FLOATING_TAB_BAR.save(true);
        assertTrue(FloatingTabBar.overlay(0));
        assertTrue(FloatingTabBar.overlay(1));
        assertEquals(FloatingTabBar.TRANSPARENT, FloatingTabBar.barColor(DARK));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.FLOATING_TAB_BAR + ": invoked 2"));
        assertTrue(report, report.contains(FloatingTabBar.FLOATED + " 2"));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads gets its own answers back. */
    @Test public void pauseAndSafeModeLeaveTheBarToThreads() {
        Settings.FLOATING_TAB_BAR.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertFalse(FloatingTabBar.overlay(0));
        assertEquals(DARK, FloatingTabBar.barColor(DARK));
        assertTrue(Settings.FLOATING_TAB_BAR.savedValue());
        assertTrue(report(), report().contains(FloatingTabBar.LEFT_TO_THREADS + "HushThreads paused 1"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertFalse(FloatingTabBar.overlay(0));
        assertTrue(FloatingTabBar.overlay(1));
        assertTrue(Settings.FLOATING_TAB_BAR.savedValue());
    }

    /**
     * Off, before Threads has given a color, or unpatched, where the shape answers nothing, the
     * bar's and each tab's modifier come back as they went in.
     */
    @Test public void theModifiersPassThroughUntilThereIsAPill() {
        Object modifier = new Object();
        FloatingTabBar.barColor(DARK);
        assertSame(modifier, FloatingTabBar.pill(modifier));
        assertSame(modifier, FloatingTabBar.tab(modifier, 1));

        Settings.FLOATING_TAB_BAR.save(true);
        FloatingTabBar.forgetTheme();
        assertSame(modifier, FloatingTabBar.pill(modifier));
        assertSame(modifier, FloatingTabBar.tab(modifier, 1));

        FloatingTabBar.barColor(DARK);
        assertSame(modifier, FloatingTabBar.pill(modifier));
        assertSame(modifier, FloatingTabBar.tab(modifier, 1));
        assertSame(modifier, FloatingTabBar.tab(modifier, 0));
        assertEquals(null, FloatingTabBar.pill(null));
        String report = report();
        assertFalse(report, report.contains(FloatingTabBar.PAINTED));
        assertFalse(report, report.contains(FloatingTabBar.HIGHLIGHTED));
        assertFalse(report, report.contains("threw"));
    }

    /** On a light bar: the same white a little see-through, a faint black ring and a faint black highlight. */
    @Test public void aLightBarGetsBlackTouches() {
        assertEquals(0xe0ffffff00000000L, FloatingTabBar.fill(LIGHT));
        assertEquals(0x1400000000000000L, FloatingTabBar.ring(LIGHT));
        assertEquals(0x1400000000000000L, FloatingTabBar.highlight(LIGHT));
    }

    /** On a dark bar: the gray lifted a touch, a faint white ring and a faint white highlight. */
    @Test public void aDarkBarGetsWhiteTouches() {
        assertEquals(0xe01e1e1e00000000L, FloatingTabBar.fill(DARK));
        assertEquals(0x26ffffff00000000L, FloatingTabBar.ring(DARK));
        assertEquals(0x24ffffff00000000L, FloatingTabBar.highlight(DARK));
    }

    /** Pure black's bar still stands out from a black feed. */
    @Test public void aBlackBarIsLiftedOffTheFeed() {
        assertEquals(0xe010101000000000L, FloatingTabBar.fill(BLACK));
        assertEquals(0x26ffffff00000000L, FloatingTabBar.ring(BLACK));
    }

    /** A color outside sRGB isn't taken apart: the fill keeps it, and there's no ring or highlight. */
    @Test public void anotherColorSpaceIsLeftAlone() {
        assertEquals(WIDE_GAMUT, FloatingTabBar.fill(WIDE_GAMUT));
        assertEquals(FloatingTabBar.TRANSPARENT, FloatingTabBar.ring(WIDE_GAMUT));
        assertEquals(FloatingTabBar.TRANSPARENT, FloatingTabBar.highlight(WIDE_GAMUT));
    }

    /**
     * The compose button under the bar shows only as much as the bar has slid away. Before the bar
     * is measured, Threads' fraction isn't a number, and the button stays hidden as under its own bar.
     */
    @Test public void theComposeButtonShowsAsTheBarSlidesAway() {
        assertEquals(0f, FloatingTabBar.buttonAlpha(Float.NaN), 0f);
        assertEquals(0f, FloatingTabBar.buttonAlpha(-0.5f), 0f);
        assertEquals(0f, FloatingTabBar.buttonAlpha(0f), 0f);
        assertEquals(0.25f, FloatingTabBar.buttonAlpha(0.25f), 0f);
        assertEquals(1f, FloatingTabBar.buttonAlpha(1f), 0f);
        assertEquals(1f, FloatingTabBar.buttonAlpha(1.5f), 0f);
        assertEquals(1f, FloatingTabBar.buttonAlpha(Float.POSITIVE_INFINITY), 0f);
    }

    /** While none of it shows, the button is shrunk to nothing, so a tap on the bar can't reach it. */
    @Test public void aHiddenComposeButtonTakesNoTaps() {
        assertEquals(0f, FloatingTabBar.buttonScale(0f), 0f);
        assertEquals(1f, FloatingTabBar.buttonScale(0.01f), 0f);
        assertEquals(1f, FloatingTabBar.buttonScale(1f), 0f);
    }

    /**
     * Off, paused, or with no modifier, the button's modifier comes back untouched. On, it goes
     * through the layer, which hands it back unpatched, whether the bar has been painted yet or not.
     */
    @Test public void theComposeButtonFadesOnlyWhileTheSwitchIsOn() {
        Object modifier = new Object();
        assertSame(modifier, FloatingTabBar.button(modifier, 0f));
        Settings.FLOATING_TAB_BAR.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertSame(modifier, FloatingTabBar.button(modifier, 0f));
        PauseForTests.resume();
        assertEquals(null, FloatingTabBar.button(null, 0f));
        assertFalse(report(), report().contains(FloatingTabBar.FADED));

        assertSame(modifier, FloatingTabBar.button(modifier, 0f));
        assertSame(modifier, FloatingTabBar.button(modifier, Float.NaN));
        assertSame(modifier, FloatingTabBar.button(modifier, 1f));
        // Threads' lambda answering anything but a number leaves the button alone.
        assertSame(modifier, FloatingTabBar.button(modifier, null));
        assertSame(modifier, FloatingTabBar.button(modifier, "1"));
        String report = report();
        assertTrue(report, report.contains(FloatingTabBar.FADED + " 3"));
        assertTrue(report, report.contains(FloatingTabBar.NO_SLIDE + " 2"));
        assertFalse(report, report.contains("threw"));
    }

    /** The tabs screen keeps the layout it started with, so a change waits for a restart. */
    @Test public void aChangeNeedsARestart() {
        assertTrue(Settings.FLOATING_TAB_BAR.rebootApp);
    }
}
