/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.notifications;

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

import app.morphe.extension.hushthreads.notifications.ShadowActivitySuggestions.Entry;
import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = ShadowActivitySuggestions.class,
        instrumentedPackages = "app.morphe.extension.hushthreads.notifications")
public class ActivitySuggestionsTest {
    private static final Entry LIKE = new Entry("text_post_app_like");
    private static final Entry REPLY = new Entry("text_post_app_reply");
    private static final Entry PENDING = new Entry("text_post_app_pending_reply_approval");
    private static final Entry FOLLOW = new Entry("text_post_app_people_you_may_follow");
    private static final Entry DIGEST = new Entry("text_post_app_unconnected_daily_digest");
    private static final Entry DAILY = new Entry("threads_app_daily_digest");

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Cleared first as well, so a test that stopped half way, or another class, leaves nothing behind. */
    @Before public void startClean() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_ACTIVITY_SUGGESTIONS.resetToDefault();
        HookStatus.clear();
    }

    /** The patch is in the default selection with its switch off, so a default build shows Activity as Threads does. */
    @Test public void theSwitchStartsOffAndTheListIsThreadsOwn() {
        assertFalse("the switch starts on", Settings.HIDE_ACTIVITY_SUGGESTIONS.defaultValue);
        List<Object> list = Arrays.asList(LIKE, FOLLOW, DIGEST);
        assertSame(list, ActivitySuggestions.entries(list));
        String report = report();
        assertTrue(report, report.contains(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS + ": invoked 1"));
        assertFalse(report, report.contains(ActivitySuggestions.FOLLOWS));
    }

    /** On, all three kinds of suggestion go, what's left keeps its order, and each kind is counted. */
    @Test public void onSuggestionsGoAndTheRestKeepsItsOrder() {
        Settings.HIDE_ACTIVITY_SUGGESTIONS.save(true);
        assertEquals(Arrays.asList(PENDING, LIKE, REPLY),
                ActivitySuggestions.entries(Arrays.asList(FOLLOW, PENDING, DIGEST, LIKE, DAILY, REPLY, FOLLOW)));
        String report = report();
        assertTrue(report, report.contains(ActivitySuggestions.FOLLOWS + " 2"));
        assertTrue(report, report.contains(ActivitySuggestions.THREADS + " 2"));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS));
    }

    /** A section of nothing but suggestions comes back empty, which Threads leaves out, heading and all. */
    @Test public void aSectionOfOnlySuggestionsComesBackEmpty() {
        Settings.HIDE_ACTIVITY_SUGGESTIONS.save(true);
        assertEquals(Collections.emptyList(), ActivitySuggestions.entries(Arrays.asList(FOLLOW, DIGEST)));
    }

    /** With no suggestion in it, Threads gets its own list back, an empty or missing one included. */
    @Test public void aListWithoutSuggestionsIsThreadsOwn() {
        Settings.HIDE_ACTIVITY_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(LIKE, REPLY);
        assertSame(list, ActivitySuggestions.entries(list));
        List<Object> empty = Collections.emptyList();
        assertSame(empty, ActivitySuggestions.entries(empty));
        assertNull(ActivitySuggestions.entries(null));
    }

    /** A kind that may be about you stays and is counted by name, and so is an entry with no name. */
    @Test public void anUnsureKindStaysAndIsCounted() {
        Settings.HIDE_ACTIVITY_SUGGESTIONS.save(true);
        String name = "text_post_app_ig_friend_joined";
        List<Object> list = Arrays.asList(new Entry(name), new Entry(null), "not an entry", LIKE);
        assertSame(list, ActivitySuggestions.entries(list));
        String report = report();
        assertTrue(report, report.contains(ActivitySuggestions.LEFT_IN + name + " 1"));
        assertTrue(report, report.contains(ActivitySuggestions.NAMELESS + " 2"));
        // The report never carries a name Threads sent that isn't one of ours.
        assertFalse(report, report.contains(LIKE.name));
    }

    /** Paused or in safe mode, the saved switch stays on and Activity is Threads' own. */
    @Test public void pauseAndSafeModeLeaveActivityAlone() {
        Settings.HIDE_ACTIVITY_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(LIKE, FOLLOW);
        for (HushThreadsPause.Reason reason : new HushThreadsPause.Reason[] {
                HushThreadsPause.Reason.SWITCH, HushThreadsPause.Reason.CRASH_LOOP }) {
            PauseForTests.pause(reason);
            assertSame(reason.name(), list, ActivitySuggestions.entries(list));
            assertTrue(reason.name(), Settings.HIDE_ACTIVITY_SUGGESTIONS.savedValue());
            PauseForTests.resume();
        }
        assertFalse(report().contains(ActivitySuggestions.FOLLOWS));
    }

    /** A name that can't be read leaves the whole list as it came and names the step on the diagnostics. */
    @Test public void aFailureGivesTheListBack() {
        Settings.HIDE_ACTIVITY_SUGGESTIONS.save(true);
        List<Object> list = Arrays.asList(LIKE, ShadowActivitySuggestions.BROKEN, FOLLOW);
        assertSame(list, ActivitySuggestions.entries(list));
        List<String> missing = HookStatus.missing(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS);
        assertEquals(1, missing.size());
        assertTrue(missing.get(0), missing.get(0).contains(ActivitySuggestions.FILTER));
        assertTrue(missing.get(0), missing.get(0).contains("IllegalStateException"));
    }

    /** Each time Activity loads reads the switch, so no restart is asked for. */
    @Test public void aChangeNeedsNoRestart() {
        assertFalse(Settings.HIDE_ACTIVITY_SUGGESTIONS.rebootApp);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }
}
