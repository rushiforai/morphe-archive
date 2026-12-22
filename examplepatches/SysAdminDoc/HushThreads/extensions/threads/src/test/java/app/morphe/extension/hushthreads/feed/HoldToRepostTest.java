/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

/**
 * The repost button's hold, through the call the patch puts first thing in Threads' hold. Unpatched,
 * the stubs answer no menu model and open nothing, so a hold the switch takes ends up opening the
 * menu; what the hold does with the model's answers is held to {@link HoldToRepost#whyNot}.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class HoldToRepostTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final Object HANDLER = new Object();
    private static final Object MODEL = new Object();
    private static final Object POST = new Object();

    /** The patch is in Morphe Manager's default selection with its switch off. These tests turn it on. */
    @Before public void turnTheSwitchOn() {
        restore();
        Settings.HOLD_TO_REPOST.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HOLD_TO_REPOST.resetToDefault();
        HookStatus.clear();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** The switch starts off, and on, a hold Threads would quote is taken: Threads doesn't quote. */
    @Test public void theSwitchStartsOffAndOnTakesTheHold() {
        assertFalse("the switch starts on", Settings.HOLD_TO_REPOST.defaultValue);
        assertTrue(HoldToRepost.hold(HANDLER, null, "1", true, false));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HOLD_TO_REPOST + ": invoked 1"));
        // Unpatched there's no menu model to repost with, so the hold opens the menu.
        assertTrue(report, report.contains(HoldToRepost.TO_MENU + "no repost menu 1"));
        assertFalse(report, report.contains(HoldToRepost.REPOSTED));
    }

    /** Off, Threads quotes as it always has. */
    @Test public void offLeavesTheHoldToThreads() {
        Settings.HOLD_TO_REPOST.save(false);
        assertFalse(HoldToRepost.hold(HANDLER, null, "1", true, false));
        String report = report();
        assertTrue(report, report.contains(HoldToRepost.LEFT_TO_THREADS + "switch off 1"));
        assertFalse(report, report.contains(HoldToRepost.TO_MENU));
    }

    /** Paused or in safe mode, the saved switch stays on and the hold quotes as it always has. */
    @Test public void pauseAndSafeModeLeaveTheHoldToThreads() {
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertFalse(HoldToRepost.hold(HANDLER, null, "1", true, false));
        assertTrue(Settings.HOLD_TO_REPOST.savedValue());
        String report = report();
        assertTrue(report, report.contains(HoldToRepost.LEFT_TO_THREADS + "HushThreads paused 1"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertFalse(HoldToRepost.hold(HANDLER, null, "1", true, false));
        assertTrue(Settings.HOLD_TO_REPOST.savedValue());
        assertFalse(report(), report().contains(HoldToRepost.TO_MENU));
    }

    /** A post Threads won't quote keeps whatever Threads does with the hold, and counts nothing. */
    @Test public void aHoldThreadsWontQuoteIsLeftAlone() {
        assertFalse(HoldToRepost.hold(HANDLER, null, "1", false, false));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.HOLD_TO_REPOST));
        String report = report();
        assertFalse(report, report.contains(HoldToRepost.TO_MENU));
        assertFalse(report, report.contains(HoldToRepost.LEFT_TO_THREADS));
    }

    /**
     * The model reposts only a loaded post Threads doesn't ask about first and whose menu would offer
     * Repost. Every other case opens the menu, so a post already reposted is never reposted twice.
     */
    @Test public void onlyAPostTheMenuWouldRepostIsRepostedStraightAway() {
        assertNull(HoldToRepost.whyNot(MODEL, POST, false, "REPOST"));
        assertEquals("already reposted", HoldToRepost.whyNot(MODEL, POST, false, "REMOVE"));
        assertEquals("repost turned off", HoldToRepost.whyNot(MODEL, POST, false, "REPOST_DISABLED"));
        assertEquals("no repost row", HoldToRepost.whyNot(MODEL, POST, false, null));
        assertEquals("Threads asks first", HoldToRepost.whyNot(MODEL, POST, true, "REPOST"));
        assertEquals("post not loaded", HoldToRepost.whyNot(MODEL, null, false, null));
        assertEquals("no repost menu", HoldToRepost.whyNot(null, null, false, null));
    }

    /** The menu's rows as Threads names them, other rows around them, and the stub unpatched. */
    private enum Row { QUOTE_POST, MARKUP, REPOST, REMOVE, REPOST_DISABLED }

    /**
     * #39: the repost row is read by the name Threads gives it, among whatever else the menu offers,
     * so a post the menu would offer Repost for reposts, and nothing else does.
     */
    @Test public void theRepostRowIsReadByItsName() {
        assertEquals("REPOST", HoldToRepost.repostRow(Arrays.asList(Row.QUOTE_POST, Row.MARKUP, Row.REPOST)));
        assertEquals("REMOVE", HoldToRepost.repostRow(Arrays.asList(Row.REMOVE, Row.QUOTE_POST)));
        assertEquals("REPOST_DISABLED", HoldToRepost.repostRow(Collections.singletonList(Row.REPOST_DISABLED)));
        assertNull("only rows that aren't the repost row", HoldToRepost.repostRow(Arrays.asList(Row.QUOTE_POST, Row.MARKUP)));
        assertNull("something not a row", HoldToRepost.repostRow(Collections.singletonList("REPOST")));
        assertNull(HoldToRepost.repostRow(Collections.emptyList()));
        assertNull(HoldToRepost.repostRow(null));
        assertNull("unpatched, the stub picks no rows", HoldToRepost.repostRows(POST));
    }
}
