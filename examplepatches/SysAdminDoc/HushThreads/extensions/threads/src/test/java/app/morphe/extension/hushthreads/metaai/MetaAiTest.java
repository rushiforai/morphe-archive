/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.metaai;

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
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.Arrays;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MetaAiTest {
    /** A key Threads builds for a Meta AI suggestion: the prefix, then what it offers to ask. */
    private static final String META_AI_KEY = "MetaAiSuggestion-what is threads";
    /** Keys Threads builds for the other suggestions, which stay whatever the switch says. */
    private static final String[] OTHER_KEYS = {"KeywordSearchResult-KEYWORD_threads", "user-12345", "", "metaaisuggestion-lowercase"};

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startFromTheDefault() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_META_AI.resetToDefault();
        HookStatus.clear();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** Asks the way every hook does once, for one of each entry point. */
    private static void askEveryHook() {
        for (String surface : Arrays.asList("search results", "empty inbox", "post page offer", "post page tip")) {
            MetaAi.hides(surface);
        }
        MetaAi.hidesSuggestion(META_AI_KEY);
        MetaAi.menuRow(1);
    }

    /** The switch starts off, so a default build shows every way into Meta AI as Threads always did. */
    @Test public void theSwitchStartsOffAndLeavesMetaAiToThreads() {
        assertFalse("the switch starts on", Settings.HIDE_META_AI.defaultValue);
        assertFalse(MetaAi.hides("search results"));
        assertFalse(MetaAi.hides("empty inbox"));
        assertFalse(MetaAi.hidesSuggestion(META_AI_KEY));
        assertTrue(MetaAi.menuRow(1));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_META_AI + ": invoked 4"));
        assertTrue(report, report.contains(MetaAi.LEFT_TO_THREADS + "switch off 4"));
        assertFalse(report, report.contains(MetaAi.HIDDEN));
    }

    /** On, each entry point is held back and counted under its own name. */
    @Test public void onHidesEveryEntryPointAndCountsEach() {
        Settings.HIDE_META_AI.save(true);
        assertTrue(MetaAi.hides("search results"));
        assertTrue(MetaAi.hides("search results"));
        assertTrue(MetaAi.hides("empty inbox"));
        assertTrue(MetaAi.hides("post page offer"));
        assertTrue(MetaAi.hides("post page tip"));
        assertTrue(MetaAi.hidesSuggestion(META_AI_KEY));
        assertFalse(MetaAi.menuRow(1));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_META_AI + ": invoked 7"));
        assertTrue(report, report.contains(MetaAi.HIDDEN + "search results 2"));
        assertTrue(report, report.contains(MetaAi.HIDDEN + "empty inbox 1"));
        assertTrue(report, report.contains(MetaAi.HIDDEN + "post page offer 1"));
        assertTrue(report, report.contains(MetaAi.HIDDEN + "post page tip 1"));
        assertTrue(report, report.contains(MetaAi.HIDDEN + MetaAi.SEARCH_SUGGESTION + " 1"));
        assertTrue(report, report.contains(MetaAi.HIDDEN + MetaAi.POST_MENU + " 1"));
        assertFalse(report, report.contains(MetaAi.LEFT_TO_THREADS));
        assertFalse(report, report.contains("threw"));
    }

    /** Every other suggestion stays, on or off, a null key included, and none of them counts. */
    @Test public void otherSuggestionsStay() {
        for (boolean on : Arrays.asList(false, true)) {
            Settings.HIDE_META_AI.save(on);
            for (String key : OTHER_KEYS) assertFalse(key, MetaAi.hidesSuggestion(key));
            assertFalse(MetaAi.hidesSuggestion(null));
        }
        String report = report();
        assertFalse(report, report.contains(MetaAi.HIDDEN));
        assertFalse(report, report.contains(MetaAi.LEFT_TO_THREADS));
        assertFalse(report, report.contains("threw"));
    }

    /** Where Threads has Ask Meta AI off in the menu already, the row stays out, and it isn't counted. */
    @Test public void aMenuRowThreadsLeavesOutStaysOut() {
        for (boolean on : Arrays.asList(false, true)) {
            Settings.HIDE_META_AI.save(on);
            assertFalse(MetaAi.menuRow(0));
        }
        String report = report();
        assertFalse(report, report.contains(MetaAi.HIDDEN));
        assertFalse(report, report.contains(MetaAi.LEFT_TO_THREADS));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads shows every entry point again. */
    @Test public void pauseAndSafeModeLeaveMetaAiToThreads() {
        Settings.HIDE_META_AI.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertFalse(MetaAi.hides("post page tip"));
        assertFalse(MetaAi.hidesSuggestion(META_AI_KEY));
        assertTrue(MetaAi.menuRow(1));
        assertTrue(Settings.HIDE_META_AI.savedValue());
        String report = report();
        assertTrue(report, report.contains(MetaAi.LEFT_TO_THREADS + "HushThreads paused 3"));
        assertFalse(report, report.contains(MetaAi.HIDDEN));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertFalse(MetaAi.hides("post page tip"));
        assertFalse(MetaAi.hidesSuggestion(META_AI_KEY));
        assertTrue(MetaAi.menuRow(1));
        assertTrue(Settings.HIDE_META_AI.savedValue());
    }

    /** Asked before Threads' application has started, every hook leaves Threads as it is. */
    @Test public void beforeTheSettingsAreReadyThreadsKeepsEverything() {
        Settings.HIDE_META_AI.save(true);
        SettingsContextRule.withoutContext(() -> {
            assertFalse(MetaAi.hides("empty inbox"));
            assertFalse(MetaAi.hidesSuggestion(META_AI_KEY));
            assertTrue(MetaAi.menuRow(1));
        });
        String report = report();
        assertTrue(report, report.contains(MetaAi.LEFT_TO_THREADS + "settings not ready 3"));
    }

    /** A failure inside a hook leaves Threads as it is, and the report names the entry point. */
    @Test @Config(shadows = ThrowingSettingsRead.class, instrumentedPackages = "app.morphe.extension.shared")
    public void aFailureLeavesThreadsAsItIs() {
        Settings.HIDE_META_AI.save(true);
        try {
            ThrowingSettingsRead.fail = true;
            askEveryHook();
            assertFalse(MetaAi.hides("search results"));
            assertFalse(MetaAi.hidesSuggestion(META_AI_KEY));
            assertTrue(MetaAi.menuRow(1));
            assertFalse(MetaAi.menuRow(0));
        } finally {
            ThrowingSettingsRead.fail = false;
        }
        String threw = " hook (it threw " + IllegalStateException.class.getName() + ")";
        // Each entry point once, in the order they first threw.
        assertEquals(Arrays.asList(
                "a working 'search results'" + threw,
                "a working 'empty inbox'" + threw,
                "a working 'post page offer'" + threw,
                "a working 'post page tip'" + threw,
                "a working 'search suggestion'" + threw,
                "a working 'post menu row'" + threw),
                HookStatus.missing(FamilyNames.HIDE_META_AI));
        assertFalse(report(), report().contains("Counted:"));
    }

    /** Threads asks each time it draws or builds one, so the switch needs no restart. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_META_AI.rebootApp);
        Settings.HIDE_META_AI.save(true);
        assertTrue(MetaAi.hides("search results"));
        assertFalse(MetaAi.menuRow(1));
        Settings.HIDE_META_AI.save(false);
        assertFalse(MetaAi.hides("search results"));
        assertTrue(MetaAi.menuRow(1));
    }

    @Implements(Utils.class)
    public static class ThrowingSettingsRead {
        static boolean fail;

        @Implementation
        protected static boolean settingsReady() {
            if (fail) throw new IllegalStateException("settings unavailable");
            return true;
        }
    }
}
