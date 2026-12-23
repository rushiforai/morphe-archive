/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.share;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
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
import java.util.List;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.hushthreads.share.ShadowShareSuggestions.Person;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = ShadowShareSuggestions.class,
        instrumentedPackages = "app.morphe.extension.hushthreads.share")
public class ShareSuggestionsTest {
    private static final Object GROUP = "a group chat";
    private static final Object FRIEND = "a one-on-one chat";
    private static final Person STRANGER = new Person();
    private static final Person FOLLOWED = new Person();

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startClean() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_SHARE_SUGGESTIONS.resetToDefault();
        HookStatus.clear();
    }

    /** The patch is in the default selection with its switch off, so a default build's sheet is Threads' own. */
    @Test public void theSwitchStartsOffAndTheListIsThreadsOwn() {
        assertFalse("the switch starts on", Settings.HIDE_SHARE_SUGGESTIONS.defaultValue);
        List<Object> list = Arrays.asList(GROUP, STRANGER, FRIEND);
        assertSame(list, ShareSuggestions.people(list));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_SHARE_SUGGESTIONS + ": invoked 1"));
        assertFalse(report, report.contains(ShareSuggestions.TAKEN_OUT));
    }

    /** On, the people go and are counted, and the chats keep their order. Threads' own list isn't touched. */
    @Test public void onThePeopleGoAndTheChatsKeepTheirOrder() {
        Settings.HIDE_SHARE_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(STRANGER, GROUP, FOLLOWED, FRIEND);
        assertEquals(Arrays.asList(GROUP, FRIEND), ShareSuggestions.people(list));
        assertEquals(Arrays.asList(STRANGER, GROUP, FOLLOWED, FRIEND), list);
        String report = report();
        assertTrue(report, report.contains(ShareSuggestions.TAKEN_OUT + " 2"));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.HIDE_SHARE_SUGGESTIONS));
    }

    /** With no chats yet the sheet gets an empty list, which is what Threads shows a new account. */
    @Test public void aListOfOnlyPeopleComesBackEmpty() {
        Settings.HIDE_SHARE_SUGGESTIONS.save(true);
        assertEquals(Collections.emptyList(), ShareSuggestions.people(Arrays.asList(STRANGER, FOLLOWED)));
    }

    /** With nobody to take out, Threads gets its own list back, an empty or missing one included. */
    @Test public void aListWithoutPeopleIsThreadsOwn() {
        Settings.HIDE_SHARE_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(GROUP, FRIEND);
        assertSame(list, ShareSuggestions.people(list));
        List<Object> empty = Collections.emptyList();
        assertSame(empty, ShareSuggestions.people(empty));
        assertNull(ShareSuggestions.people(null));
        String report = report();
        assertTrue(report, report.contains(ShareSuggestions.NOBODY + " 2"));
    }

    /** Paused or in safe mode, the saved switch stays on and the sheet is Threads' own. */
    @Test public void pauseAndSafeModeLeaveTheSheetAlone() {
        Settings.HIDE_SHARE_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(GROUP, STRANGER);
        for (HushThreadsPause.Reason reason : new HushThreadsPause.Reason[] {
                HushThreadsPause.Reason.SWITCH, HushThreadsPause.Reason.CRASH_LOOP }) {
            PauseForTests.pause(reason);
            assertSame(reason.name(), list, ShareSuggestions.people(list));
            assertTrue(reason.name(), Settings.HIDE_SHARE_SUGGESTIONS.savedValue());
            PauseForTests.resume();
        }
        assertFalse(report().contains(ShareSuggestions.TAKEN_OUT));
    }

    /** An entry that can't be checked leaves the whole list as it came and names the step on the diagnostics. */
    @Test public void aFailureGivesTheListBack() {
        Settings.HIDE_SHARE_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(STRANGER, ShadowShareSuggestions.BROKEN, GROUP);
        assertSame(list, ShareSuggestions.people(list));
        List<String> missing = HookStatus.missing(FamilyNames.HIDE_SHARE_SUGGESTIONS);
        assertEquals(1, missing.size());
        assertTrue(missing.get(0), missing.get(0).contains(ShareSuggestions.FILTER));
        assertTrue(missing.get(0), missing.get(0).contains("IllegalStateException"));
    }

    /** Each list reads the switch, so no restart is asked for. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_SHARE_SUGGESTIONS.rebootApp);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }
}
