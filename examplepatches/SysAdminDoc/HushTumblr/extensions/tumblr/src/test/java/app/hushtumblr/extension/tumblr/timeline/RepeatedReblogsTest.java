/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.tumblr.rumblr.model.post.blocks.TextBlock;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.rootmute.HushDashboardTimeline;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Hide repeated reblogs keeps the first showing of a post on a dashboard tab and drops the reblogs of it that follow. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RepeatedReblogsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Tumblr's load types this cares about, by the names its enum gives them. */
    private enum Load { AUTO_REFRESH, USER_REFRESH, FROM_CACHE, PAGINATION, RESUME }

    @Before
    public void on() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        RepeatedReblogs.resetForTests();
        Settings.HIDE_REPEATED_REBLOGS.save(true);
        HookStatus.clear();
    }

    @After
    public void restore() {
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        for (app.hushtumblr.extension.shared.settings.BooleanSetting setting : Arrays.asList(Settings.HIDE_REPEATED_REBLOGS,
                Settings.HIDE_REPEATS_WITH_COMMENTS, Settings.HIDE_LIKED_POSTS)) setting.resetToDefault();
        PauseForTests.resume();
        RepeatedReblogs.resetForTests();
        HookStatus.clear();
    }

    private static HushDashboardTimeline tab() {
        boolean[] itself = {true};
        return () -> itself[0];
    }

    /** The wrapper of a card for the post [id], a reblog of [root], or an original when that's null. */
    private static HushPostFacts card(String id, String root, Object... added) {
        PostNote note = DashboardPosts.note(TimelineItems.postGoingBackTo(id, root, root, added).getData());
        return () -> note;
    }

    private static List<?> shown(Object screen, Load load, Object... items) {
        return RootPostMutes.dashboardPage(screen, load, Arrays.asList(items));
    }

    @Test
    public void itStartsOff() {
        Settings.HIDE_REPEATED_REBLOGS.resetToDefault();
        assertFalse(Settings.HIDE_REPEATED_REBLOGS.get());
        assertFalse(Settings.HIDE_REPEATS_WITH_COMMENTS.get());
        List<Object> page = Arrays.asList(card("2", "1"), card("3", "1"));
        assertSame(page, RootPostMutes.dashboardPage(tab(), Load.FROM_CACHE, page));
    }

    @Test
    public void aPostShowsOnceOnAPageAndOnThePagesAfterIt() {
        HushDashboardTimeline tab = tab();
        Object first = card("2", "1"), other = card("5", "4");
        assertEquals(Arrays.asList(first, other), shown(tab, Load.FROM_CACHE, first, card("3", "1"), other));
        Object fresh = card("8", "7");
        assertEquals(Collections.singletonList(fresh), shown(tab, Load.PAGINATION, card("6", "1"), fresh, card("9", "4")));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_REPEATED_REBLOGS));
        assertTrue(report, report.contains("post removed 3"));
        // The one that was shown stays when Tumblr sends it again.
        assertEquals(Collections.singletonList(first), shown(tab, Load.PAGINATION, first));
        // Another tab has its own memory.
        assertEquals(1, shown(tab(), Load.PAGINATION, card("6", "1")).size());
    }

    /** An original counts as a showing, and always stays itself. */
    @Test
    public void theOriginalStaysAndItsReblogsGo() {
        HushDashboardTimeline tab = tab();
        Object original = card("1", null);
        assertEquals(Collections.singletonList(original), shown(tab, Load.FROM_CACHE, original, card("2", "1")));
        tab = tab();
        Object reblog = card("2", "1");
        assertEquals(Arrays.asList(reblog, original), shown(tab, Load.FROM_CACHE, reblog, original));
    }

    @Test
    public void aRefreshStartsOver() {
        HushDashboardTimeline tab = tab();
        shown(tab, Load.FROM_CACHE, card("2", "1"));
        for (Load load : EnumSet.complementOf(EnumSet.of(Load.PAGINATION))) {
            Object repeat = card("3" + load, "1");
            assertEquals(load.name(), Collections.singletonList(repeat), shown(tab, load, repeat));
        }
        // A refresh whose page came back empty still starts over for the page after it.
        RootPostMutes.dashboardPage(tab, Load.USER_REFRESH, Collections.emptyList());
        assertEquals(1, shown(tab, Load.PAGINATION, card("4", "1")).size());
    }

    @Test
    public void aRepeatWithSomethingAddedStaysUntilItsSwitchIsOn() {
        HushDashboardTimeline tab = tab();
        Object first = card("2", "1"), comment = card("3", "1", new TextBlock("so true"));
        assertEquals(Arrays.asList(first, comment), shown(tab, Load.FROM_CACHE, first, comment));
        Settings.HIDE_REPEATS_WITH_COMMENTS.save(true);
        assertEquals(Collections.singletonList(first), shown(tab, Load.FROM_CACHE, first, comment));
    }

    /** What another switch hid was never shown, so it can't stand in for the reblog you'd see. */
    @Test
    public void aHiddenReblogDoesNotCountAsShown() {
        Settings.HIDE_LIKED_POSTS.save(true);
        PostNote note = new PostNote(DashboardPosts.LIKED, "2", "1", null, null);
        HushPostFacts liked = () -> note;
        Object next = card("3", "1");
        assertEquals(Collections.singletonList(next), shown(tab(), Load.FROM_CACHE, liked, next));
    }

    @Test
    public void aReblogThatDoesNotSayItsRootStays() {
        Object unknown = TimelineItems.postGoingBackTo("2", null, "1").getData();
        Object also = TimelineItems.postGoingBackTo("3", null, "1").getData();
        Object empty = TimelineItems.postGoingBackTo("", "", "").getData();
        assertEquals(Arrays.asList(unknown, also, empty, empty), shown(tab(), Load.FROM_CACHE, unknown, also, empty, empty));
    }

    @Test
    public void everyOtherScreenAndAPausedTumblrKeepRepeats() {
        List<Object> page = Arrays.asList(card("2", "1"), card("3", "1"));
        assertSame("a blog, a permalink or any other screen", page, RootPostMutes.dashboardPage(new Object(), Load.FROM_CACHE, page));
        HushDashboardTimeline elsewhere = () -> false;
        assertSame("Explore's tab", page, RootPostMutes.dashboardPage(elsewhere, Load.FROM_CACHE, page));
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.REPEATED_REBLOGS)));
        assertSame("without its patch", page, RootPostMutes.dashboardPage(tab(), Load.FROM_CACHE, page));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("paused", page, RootPostMutes.dashboardPage(tab(), Load.FROM_CACHE, page));
    }

    /** A page of nothing but repeats goes on to the next one, and the memory of a long scroll stays bounded. */
    @Test
    public void anEmptiedPageGoesOnAndTheMemoryIsBounded() {
        TimelinePagingForTests.reset();
        try {
            HushDashboardTimeline tab = tab();
            shown(tab, Load.FROM_CACHE, card("2", "1"));
            assertTrue(shown(tab, Load.PAGINATION, card("3", "1")).isEmpty());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains(TimelinePagingForTests.EMPTIED + " 1"));
            List<Object> many = new ArrayList<>();
            for (int i = 0; i < RepeatedReblogs.LIMIT; i++) many.add(card("r" + i, "root" + i));
            assertEquals(many, RootPostMutes.dashboardPage(tab, Load.PAGINATION, many));
            assertEquals("the oldest is forgotten", 1, shown(tab, Load.PAGINATION, card("4", "1")).size());
        } finally {
            TimelinePagingForTests.reset();
        }
    }
}
