/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.List;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RecentSearchesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startClean() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.DONT_SAVE_RECENT_SEARCHES.resetToDefault();
        HookStatus.clear();
    }

    /** The patch is in the default selection with its switch off, so a default build saves searches as Threads does. */
    @Test public void theSwitchStartsOffAndThreadsSavesAsBefore() {
        assertFalse("the switch starts on", Settings.DONT_SAVE_RECENT_SEARCHES.defaultValue);
        assertTrue(RecentSearches.keep());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.DONT_SAVE_RECENT_SEARCHES + ": invoked 1"));
        assertFalse(report, report.contains(RecentSearches.SKIPPED));
        assertTrue(RecentSearches.allowSync());
        assertFalse(String.join("\n", HookStatus.report()).contains(RecentSearches.HELD));
    }

    /** On, the job that would swap the phone's list for the servers' waits, and no search is counted for it. */
    @Test public void onTheListIsNotSwappedForTheServers() {
        Settings.DONT_SAVE_RECENT_SEARCHES.save(true);
        assertFalse(RecentSearches.allowSync());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(RecentSearches.HELD + " 1"));
        assertFalse(report, report.contains(RecentSearches.SKIPPED));
        Settings.DONT_SAVE_RECENT_SEARCHES.save(false);
        assertTrue("the job runs again once the switch is off", RecentSearches.allowSync());
    }

    /** On, each search Threads would save is skipped and counted. */
    @Test public void onASearchStaysOutOfRecent() {
        Settings.DONT_SAVE_RECENT_SEARCHES.save(true);
        assertFalse(RecentSearches.keep());
        assertFalse(RecentSearches.keep());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.DONT_SAVE_RECENT_SEARCHES + ": invoked 2"));
        assertTrue(report, report.contains(RecentSearches.SKIPPED + " 2"));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.DONT_SAVE_RECENT_SEARCHES));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads saves the search. */
    @Test public void pauseAndSafeModeSaveAsBefore() {
        Settings.DONT_SAVE_RECENT_SEARCHES.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertTrue(RecentSearches.keep());
        assertTrue(RecentSearches.allowSync());
        assertTrue(Settings.DONT_SAVE_RECENT_SEARCHES.savedValue());
        PauseForTests.resume();

        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertTrue(RecentSearches.keep());
        assertTrue(RecentSearches.allowSync());
        assertTrue(Settings.DONT_SAVE_RECENT_SEARCHES.savedValue());
        assertFalse(String.join("\n", HookStatus.report()).contains(RecentSearches.SKIPPED));
    }

    /** A failure in here saves the search as Threads would and names the hook on the diagnostics. */
    @Test public void aFailureSavesAsBefore() {
        assertTrue(RecentSearches.keepWhen(() -> {
            throw new IllegalStateException("no settings");
        }));
        List<String> missing = HookStatus.missing(FamilyNames.DONT_SAVE_RECENT_SEARCHES);
        assertEquals(1, missing.size());
        assertTrue(missing.get(0), missing.get(0).contains(RecentSearches.SAVE));
        assertTrue(missing.get(0), missing.get(0).contains("IllegalStateException"));

        HookStatus.clear();
        assertTrue(RecentSearches.allowSyncWhen(() -> {
            throw new IllegalStateException("no settings");
        }));
        missing = HookStatus.missing(FamilyNames.DONT_SAVE_RECENT_SEARCHES);
        assertEquals(1, missing.size());
        assertTrue(missing.get(0), missing.get(0).contains(RecentSearches.SYNC));
    }

    /** Each search reads the switch, so no restart is asked for. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.DONT_SAVE_RECENT_SEARCHES.rebootApp);
    }
}
