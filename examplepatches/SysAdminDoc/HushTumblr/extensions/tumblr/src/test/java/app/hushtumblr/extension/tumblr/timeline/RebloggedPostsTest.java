/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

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
import org.robolectric.shadows.ShadowLooper;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.concurrent.TimeUnit;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.rootmute.HushDashboardTimeline;
import app.hushtumblr.extension.tumblr.rootmute.MatureAccountsForTests;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RebloggedPostsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final HushDashboardTimeline DASHBOARD = () -> true, ELSEWHERE = () -> false;

    @Before
    public void on() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        MatureAccountsForTests.reset();
        MatureAccountsForTests.commit(TimelineItems.accountWithBlogs("me"));
        RebloggedPosts.restartForTests(true);
        Settings.MARK_REBLOGGED_POSTS.save(true);
        HookStatus.clear();
    }

    @After
    public void restore() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        RebloggedPosts.restartForTests(true);
        MatureAccountsForTests.restore();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.MARK_REBLOGGED_POSTS.resetToDefault();
        Settings.HIDE_REBLOGGED_POSTS.resetToDefault();
        HookStatus.clear();
    }

    /** A dashboard card of the post [id], which goes back to [root]. */
    private static HushPostFacts card(String id, String root) {
        PostNote note = DashboardPosts.note(TimelineItems.postGoingBackTo(id, root, root).getData());
        return () -> note;
    }

    @Test
    public void anotherReblogOfAPostYouRebloggedLightsUpReadsSoAndLeavesTheDashboard() {
        HushPostFacts first = card("11", "10"), second = card("12", "10"), other = card("20", "20");
        // Tumblr draws the reblog button of the post you then reblog, which tells which post it goes back to.
        assertEquals(0, RebloggedPosts.marked(0, first, "11"));
        RebloggedPosts.reblogged("11");
        assertEquals(1, RebloggedPosts.marked(0, second, "12"));
        assertEquals(0, RebloggedPosts.marked(0, other, "20"));
        assertEquals("Reblog, reblogged before", RebloggedPosts.description("Reblog", 1));
        assertEquals("Reblog", RebloggedPosts.description("Reblog", 0));

        assertEquals(2, RootPostMutes.dashboardPage(DASHBOARD, null, Arrays.asList(second, other)).size());
        Settings.HIDE_REBLOGGED_POSTS.save(true);
        assertEquals(Arrays.asList(other), RootPostMutes.dashboardPage(DASHBOARD, null, Arrays.asList(second, other)));
        assertEquals(2, RootPostMutes.dashboardPage(ELSEWHERE, null, Arrays.asList(second, other)).size());

        // A reblog that fails or is undone takes its post back out.
        RebloggedPosts.unreblogged("11");
        assertEquals(0, RebloggedPosts.marked(0, second, "12"));
        RebloggedPosts.reblogged("11");
        Settings.MARK_REBLOGGED_POSTS.save(false);
        assertEquals(0, RebloggedPosts.marked(0, second, "12"));
        assertEquals(1, RebloggedPosts.marked(1, second, "12"));
        assertEquals("Reblog", RebloggedPosts.description("Reblog", 1));
        assertEquals(2, RootPostMutes.dashboardPage(DASHBOARD, null, Arrays.asList(second, other)).size());
    }

    @Test
    public void theListKeepsTheNewestFiveThousandAcrossARestartAndClearsWithAWayBack() throws Exception {
        for (int i = 1; i <= RebloggedPosts.MAX_POSTS + 1; i++) RebloggedPosts.reblogged(String.valueOf(1000 + i));
        ShadowLooper.idleMainLooper(RebloggedPosts.SAVE_AFTER_MILLIS + 1000, TimeUnit.MILLISECONDS);
        Utils.awaitBackgroundTasksForTests();
        RebloggedPosts.restartForTests(false);
        assertEquals(RebloggedPosts.MAX_POSTS, RebloggedPosts.remembered());
        assertEquals(0, RebloggedPosts.marked(0, card("1001", "1001"), "1001"));
        assertEquals(1, RebloggedPosts.marked(0, card("9", "1002"), "9"));

        RebloggedPosts.clearOrPutBack();
        assertEquals(0, RebloggedPosts.remembered());
        assertTrue(RebloggedPosts.canPutBack());
        RebloggedPosts.clearOrPutBack();
        assertEquals(RebloggedPosts.MAX_POSTS, RebloggedPosts.remembered());
        assertFalse(RebloggedPosts.canPutBack());
    }
}
