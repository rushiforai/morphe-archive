/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class DashboardPlaceTest {
    private static final int ROW = 600;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void on() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        DashboardPlace.restartForTests(true);
        Settings.RESTORE_DASHBOARD_PLACE.save(true);
        HookStatus.clear();
    }

    @After
    public void restore() {
        DashboardPlace.restartForTests(true);
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.RESTORE_DASHBOARD_PLACE.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void aSeekLooksThroughThreePagesOfANewFollowingListAndNoMore() {
        DashboardPlace.keepForTests("1001");
        // For you never looks.
        DashboardPlace.page(TimelineItems.forYouTab(), TimelineItems.Load.AUTO_REFRESH, Collections.singletonList(TimelineItems.cardOf("1001")));
        assertFalse(DashboardPlace.seeking());

        Object following = TimelineItems.followingTab();
        DashboardPlace.page(following, TimelineItems.Load.AUTO_REFRESH, Collections.singletonList(TimelineItems.cardOf("1002")));
        assertTrue(DashboardPlace.seeking());
        DashboardPlace.page(following, TimelineItems.Load.PAGINATION, Collections.singletonList(TimelineItems.cardOf("1003")));
        assertTrue(DashboardPlace.seeking());
        DashboardPlace.page(following, TimelineItems.Load.PAGINATION, Collections.singletonList(TimelineItems.cardOf("1004")));
        assertFalse("the third page came without it", DashboardPlace.seeking());

        // The same list reloading, or its next page, doesn't look again.
        DashboardPlace.page(following, TimelineItems.Load.PAGINATION, Collections.singletonList(TimelineItems.cardOf("1001")));
        DashboardPlace.page(following, TimelineItems.Load.AUTO_REFRESH, Collections.singletonList(TimelineItems.cardOf("1001")));
        assertFalse(DashboardPlace.seeking());

        // A pull to refresh ends a seek where it is.
        Object again = TimelineItems.followingTab();
        DashboardPlace.page(again, TimelineItems.Load.AUTO_REFRESH, Collections.singletonList(TimelineItems.cardOf("1002")));
        assertTrue(DashboardPlace.seeking());
        DashboardPlace.page(again, TimelineItems.Load.USER_REFRESH, Collections.singletonList(TimelineItems.cardOf("1002")));
        assertFalse(DashboardPlace.seeking());
    }

    @Test
    public void aNewFollowingListScrollsBackToTheKeptPostAndKeepsTheNextOne() throws Exception {
        DashboardPlace.keepForTests("1003");
        DashboardPlace.restartForTests(false);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Rows list = new Rows(activity);
        activity.setContentView(list);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Object following = TimelineItems.followingTab();
        List<HushPostFacts> cards = new ArrayList<>();
        for (String id : Arrays.asList("1001", "1002", "1003", "1004", "1005")) cards.add(TimelineItems.cardOf(id));
        DashboardPlace.page(following, TimelineItems.Load.AUTO_REFRESH, cards);
        assertTrue(DashboardPlace.seeking());

        List<View> rows = new ArrayList<>();
        for (HushPostFacts card : cards) {
            View row = new View(activity);
            list.addView(row);
            list.place();
            rows.add(row);
            DashboardPlace.row(row, card);
        }
        assertEquals("hidden while it looks", 0f, list.getAlpha(), 0f);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertFalse(DashboardPlace.seeking());
        assertEquals("the kept post is at the top", 0, rows.get(2).getTop());
        assertEquals(1f, list.getAlpha(), 0f);

        // Scrolled a post further, the next look keeps that one, in the file.
        list.scrollBy(0, ROW);
        DashboardPlace.row(rows.get(4), cards.get(4));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(DashboardPlace.LOOK_AFTER_MILLIS + DashboardPlace.SAVE_AFTER_MILLIS));
        File file = new File(RuntimeEnvironment.getApplication().getNoBackupFilesDir(), "hushtumblr-dashboard-place.txt");
        String kept = "";
        for (int i = 0; i < 100 && !kept.equals("1004"); i++) {
            Thread.sleep(20);
            kept = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        }
        assertEquals("1004", kept);
    }

    /** A list that stacks its rows [ROW] tall and scrolls them, as Tumblr's does. */
    private static final class Rows extends ViewGroup {
        private int scrolled;

        Rows(Context context) {
            super(context);
        }

        void place() {
            for (int i = 0; i < getChildCount(); i++) getChildAt(i).layout(0, i * ROW - scrolled, getWidth(), (i + 1) * ROW - scrolled);
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            place();
        }

        @Override public void scrollBy(int x, int y) {
            scrolled += y;
            place();
        }

        @Override public boolean canScrollVertically(int direction) {
            return direction > 0 ? getChildCount() * ROW - scrolled > getHeight() : scrolled > 0;
        }
    }
}
