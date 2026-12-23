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

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.tumblr.rootmute.HushAccountIdentity;
import app.hushtumblr.extension.tumblr.rootmute.HushDashboardTimeline;
import app.hushtumblr.extension.tumblr.rootmute.MatureAccountsForTests;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.shared.SettingsContextRule;

/** Dim seen posts: what counts as seen, when a post comes back dimmed and when it doesn't come back. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SeenPostsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private enum Load { AUTO_REFRESH, USER_REFRESH, FROM_CACHE, PAGINATION, RESUME }

    private static final HushDashboardTimeline DASHBOARD = () -> true, ELSEWHERE = () -> false;

    private ActivityController<Activity> controller;
    private LinearLayout timeline;

    @Before
    public void on() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        MatureAccountsForTests.reset();
        MatureAccountsForTests.commit(TimelineItems.accountWithBlogs("me"));
        SeenPosts.restartForTests(true);
        Settings.DIM_SEEN_POSTS.save(true);
        HookStatus.clear();
        controller = Robolectric.buildActivity(Activity.class).setup();
        timeline = new LinearLayout(controller.get());
        timeline.setOrientation(LinearLayout.VERTICAL);
        controller.get().setContentView(timeline);
        ShadowLooper.idleMainLooper();
    }

    @After
    public void restore() throws Exception {
        controller.close();
        Utils.awaitBackgroundTasksForTests();
        SeenPosts.restartForTests(true);
        MatureAccountsForTests.restore();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.DIM_SEEN_POSTS.resetToDefault();
        Settings.HIDE_SEEN_POSTS.resetToDefault();
        PauseForTests.resume();
        HookStatus.clear();
    }

    private static List<?> page(Load load, Object... items) {
        return RootPostMutes.dashboardPage(DASHBOARD, load, Arrays.asList(items));
    }

    /** One row of [card] at the end of the timeline, as Tumblr fills it and then shows it. */
    private View row(Object card) {
        View row = new View(controller.get());
        SeenPosts.row(row, card);
        timeline.addView(row, new LinearLayout.LayoutParams(100, 20));
        return row;
    }

    private void stay(long millis) {
        ShadowLooper.idleMainLooper(millis, TimeUnit.MILLISECONDS);
    }

    private boolean seen(String id) {
        HushPostFacts again = TimelineItems.cardOf(id);
        page(Load.USER_REFRESH, again);
        View row = new View(controller.get());
        SeenPosts.row(row, again);
        return row.getTransitionAlpha() < 1f;
    }

    @Test
    public void bothStartOff() {
        Settings.DIM_SEEN_POSTS.resetToDefault();
        assertFalse(Settings.DIM_SEEN_POSTS.get());
        assertFalse(Settings.HIDE_SEEN_POSTS.get());
        SeenPosts.rememberForTests("1");
        assertFalse(seen("1"));
    }

    @Test
    public void aPostYouScrolledPastIsDimmedOnTheNextLoadAndNotBefore() {
        HushPostFacts first = TimelineItems.cardOf("1"), second = TimelineItems.cardOf("2");
        page(Load.AUTO_REFRESH, first, second);
        View header = row(first), footer = row(first), next = row(second);
        stay(SeenPosts.ON_SCREEN_MILLIS + 100);
        SeenPosts.row(header, first);
        for (View bright : Arrays.asList(header, footer, next)) assertEquals(1f, bright.getTransitionAlpha(), 0f);

        assertTrue("its end was on screen with the next post under it", seen("1"));
        assertFalse("the last one only started", seen("2"));
        assertEquals(1, SeenPosts.remembered());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.DIM_SEEN_POSTS));
        assertFalse("no post in a report", report.contains("post 1"));
    }

    @Test
    public void aPostThatFlewByIsntSeen() {
        HushPostFacts first = TimelineItems.cardOf("1"), second = TimelineItems.cardOf("2");
        page(Load.AUTO_REFRESH, first, second);
        View row = row(first);
        row(second);
        stay(SeenPosts.ON_SCREEN_MILLIS / 2);
        timeline.removeView(row);
        stay(SeenPosts.ON_SCREEN_MILLIS * 3);
        assertFalse(seen("1"));
        assertEquals(0, SeenPosts.remembered());
    }

    /** A long post is on screen a while before its end is, and flicking past that end isn't reading it. */
    @Test
    public void theSecondStartsWhenThePostsEndComesUp() {
        HushPostFacts first = TimelineItems.cardOf("1"), second = TimelineItems.cardOf("2");
        page(Load.AUTO_REFRESH, first, second);
        View row = row(first);
        stay(SeenPosts.ON_SCREEN_MILLIS - 100);
        row(second);
        stay(SeenPosts.ON_SCREEN_MILLIS / 2);
        assertEquals("its end was up for half a second", 0, SeenPosts.remembered());
        stay(SeenPosts.ON_SCREEN_MILLIS);
        assertEquals(1, SeenPosts.remembered());
        timeline.removeView(row);
        assertTrue(seen("1"));
    }

    @Test
    public void aRowUsedAgainForAnotherPostStartsItsSecondOver() {
        HushPostFacts first = TimelineItems.cardOf("1"), second = TimelineItems.cardOf("2"), third = TimelineItems.cardOf("3");
        page(Load.AUTO_REFRESH, first, second, third);
        View row = row(first);
        row(third);
        stay(SeenPosts.ON_SCREEN_MILLIS - 100);
        SeenPosts.row(row, second);
        stay(200);
        assertEquals(0, SeenPosts.remembered());
        stay(SeenPosts.ON_SCREEN_MILLIS);
        assertFalse(seen("1"));
        assertTrue(seen("2"));
    }

    /** Tumblr lends a timeline's rows to other screens, and a dimmed one mustn't stay dimmed there. */
    @Test
    public void aRowGoesBrightAgainForAnythingElse() {
        SeenPosts.rememberForTests("1");
        HushPostFacts seen = TimelineItems.cardOf("1");
        page(Load.AUTO_REFRESH, seen);
        View row = row(seen);
        assertEquals(SeenPosts.DIMMED, row.getTransitionAlpha(), 0f);
        assertEquals("the plain alpha is the list's own", 1f, row.getAlpha(), 0f);
        for (Object other : new Object[] {TimelineItems.cardOf("1"), new Object(), null}) {
            SeenPosts.row(row, seen);
            assertEquals(SeenPosts.DIMMED, row.getTransitionAlpha(), 0f);
            SeenPosts.row(row, other);
            assertEquals(1f, row.getTransitionAlpha(), 0f);
        }
        SeenPosts.row(row, seen);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        SeenPosts.row(row, seen);
        assertEquals(1f, row.getTransitionAlpha(), 0f);
    }

    @Test
    public void onlyTheDashboardsPostsTakePart() {
        SeenPosts.rememberForTests("1");
        HushPostFacts seen = TimelineItems.cardOf("1"), other = TimelineItems.cardOf("2");
        Settings.HIDE_SEEN_POSTS.save(true);
        List<Object> blog = Arrays.asList(seen, other);
        assertSame(blog, RootPostMutes.dashboardPage(ELSEWHERE, Load.USER_REFRESH, blog));
        assertSame(blog, RootPostMutes.dashboardPage(new Object(), Load.USER_REFRESH, blog));
        View row = row(seen);
        row(other);
        row(seen);
        stay(SeenPosts.ON_SCREEN_MILLIS * 2);
        assertEquals(1f, row.getTransitionAlpha(), 0f);
        assertEquals(1, SeenPosts.remembered());
    }

    @Test
    public void hidingTakesSeenPostsOutOnARefreshButKeepsYourPlace() {
        Settings.HIDE_SEEN_POSTS.save(true);
        SeenPosts.rememberForTests("1");
        for (Load load : new Load[] {Load.FROM_CACHE, Load.RESUME}) {
            HushPostFacts seen = TimelineItems.cardOf("1");
            assertEquals(load.name(), 2, page(load, seen, TimelineItems.cardOf("2")).size());
            assertEquals(SeenPosts.DIMMED, row(seen).getTransitionAlpha(), 0f);
        }
        for (Load load : new Load[] {Load.AUTO_REFRESH, Load.USER_REFRESH, Load.PAGINATION}) {
            Object fresh = TimelineItems.cardOf("2"), notAPost = new Object();
            assertEquals(load.name(), Arrays.asList(fresh, notAPost), page(load, TimelineItems.cardOf("1"), fresh, notAPost));
        }
        // An emptied page goes on to the one after it instead of ending the feed.
        assertEquals(Collections.emptyList(), page(Load.USER_REFRESH, TimelineItems.cardOf("1")));
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(DASHBOARD, Load.USER_REFRESH, new Object(), true));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("post removed 4"));
    }

    @Test
    public void anotherAccountHasItsOwnList() {
        SeenPosts.rememberForTests("1");
        assertTrue(seen("1"));
        MatureAccountsForTests.commit((HushAccountIdentity) () -> "another-account");
        assertFalse(seen("1"));
    }

    @Test
    public void theListOutlivesTheApp() throws Exception {
        HushPostFacts first = TimelineItems.cardOf("1"), second = TimelineItems.cardOf("2");
        page(Load.AUTO_REFRESH, first, second);
        row(first);
        row(second);
        stay(SeenPosts.ON_SCREEN_MILLIS + 100);
        stay(SeenPosts.SAVE_AFTER_MILLIS);
        Utils.awaitBackgroundTasksForTests();
        SeenPosts.restartForTests(false);
        assertEquals(1, SeenPosts.remembered());
        assertTrue(seen("1"));
    }

    @Test
    public void clearingBrightensWhatsOnScreenAndCanBeTakenBack() throws Exception {
        SeenPosts.rememberForTests("1");
        HushPostFacts seen = TimelineItems.cardOf("1");
        page(Load.AUTO_REFRESH, seen);
        View row = row(seen);
        assertFalse(SeenPosts.canPutBack());

        SeenPosts.clearOrPutBack();
        assertEquals(0, SeenPosts.remembered());
        assertEquals(1f, row.getTransitionAlpha(), 0f);
        SeenPosts.row(row, seen);
        assertEquals("filled again before the next load", 1f, row.getTransitionAlpha(), 0f);
        assertTrue(SeenPosts.canPutBack());

        SeenPosts.clearOrPutBack();
        assertEquals(1, SeenPosts.remembered());
        assertEquals(SeenPosts.DIMMED, row.getTransitionAlpha(), 0f);
        assertFalse(SeenPosts.canPutBack());

        SeenPosts.clearOrPutBack();
        Utils.awaitBackgroundTasksForTests();
        SeenPosts.restartForTests(false);
        assertEquals("the file is empty too", 0, SeenPosts.remembered());
    }

    @Test
    public void aPageAheadOfTheAccountWaitsForIt() {
        SeenPosts.rememberForTests("1");
        MatureAccountsForTests.reset();
        HushPostFacts seen = TimelineItems.cardOf("1");
        page(Load.FROM_CACHE, seen);
        View row = row(seen);
        assertEquals(1f, row.getTransitionAlpha(), 0f);
        MatureAccountsForTests.commit(TimelineItems.accountWithBlogs("me"));
        SeenPosts.row(row, seen);
        assertEquals(SeenPosts.DIMMED, row.getTransitionAlpha(), 0f);
    }
}
