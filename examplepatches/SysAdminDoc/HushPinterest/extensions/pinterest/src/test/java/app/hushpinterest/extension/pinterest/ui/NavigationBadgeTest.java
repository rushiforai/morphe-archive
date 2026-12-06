/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Hide Notifications dot and its color (#48): the dot GestaltIndicator puts on Notifications in the
 * bottom bar and on the bell at the top of Home, handed over as the indicator finishes a new state.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class NavigationBadgeTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private enum Tab { HOME, SEARCH, CREATE, NOTIFICATIONS, PROFILE }

    private static final int PINTEREST_WHITE = 0xFFFFFFFF;

    @Before public void on() {
        Settings.HIDE_NAV_BADGE.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.HIDE_NAV_BADGE.resetToDefault();
        SaveButtonColorSetting.NAV_BADGE_COLOR.resetToDefault();
    }

    /** A badge whose id Pinterest's resources call [name], with Pinterest's white count text. */
    private static TextView dot(String name) {
        Context app = RuntimeEnvironment.getApplication();
        Resources resources = names(name);
        TextView dot = new TextView(app) {
            @Override public Resources getResources() { return resources; }
        };
        dot.setId(0x7f0b0042);
        dot.setTextColor(PINTEREST_WHITE);
        return dot;
    }

    private static FrameLayout frame(String name) {
        Context app = RuntimeEnvironment.getApplication();
        Resources resources = names(name);
        FrameLayout frame = new FrameLayout(app) {
            @Override public Resources getResources() { return resources; }
        };
        if (name != null) frame.setId(0x7f0b0043);
        return frame;
    }

    private static Resources names(String name) {
        Resources base = RuntimeEnvironment.getApplication().getResources();
        return new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override public String getResourceEntryName(int id) {
                if (name == null) throw new NotFoundException();
                return name;
            }
        };
    }

    /** A bottom bar tab bound as [tab], holding its badge inside a row the way Pinterest's tab layout does. */
    private static TextView tabDot(Tab tab) {
        FrameLayout button = frame(null);
        FrameLayout row = frame(null);
        TextView dot = dot("empty_badge");
        row.addView(dot);
        button.addView(row);
        InterfaceControls.bindNavigation(button, tab);
        return dot;
    }

    /** The dot in the frame at the top of Home that holds the bell. */
    private static TextView bellDot() {
        FrameLayout bell = frame("home_feed_greeting_header_newshub_icon");
        TextView dot = dot("gestalt_indicator");
        bell.addView(dot);
        return dot;
    }

    /** Pinterest's indicator putting on a state that asks for [visibility], then handing it over. */
    private static void update(View dot, int visibility) {
        if (dot.getVisibility() != visibility) dot.setVisibility(visibility);
        InterfaceControls.navigationBadge(dot, visibility);
    }

    @Test public void theNotificationsDotInTheBottomBarHides() {
        TextView dot = tabDot(Tab.NOTIFICATIONS);
        update(dot, View.VISIBLE);
        assertEquals(View.GONE, dot.getVisibility());
    }

    @Test public void theBellDotAtTheTopOfHomeHides() {
        TextView dot = bellDot();
        update(dot, View.VISIBLE);
        assertEquals(View.GONE, dot.getVisibility());
    }

    @Test public void otherTabsKeepTheirDots() {
        for (Tab tab : new Tab[] {Tab.HOME, Tab.SEARCH, Tab.CREATE, Tab.PROFILE}) {
            TextView dot = tabDot(tab);
            update(dot, View.VISIBLE);
            assertEquals(tab + " keeps its dot", View.VISIBLE, dot.getVisibility());
        }
        TextView loose = dot("empty_badge");
        update(loose, View.VISIBLE);
        assertEquals("a dot in no bound tab is left alone", View.VISIBLE, loose.getVisibility());
    }

    @Test public void aNewCountStaysHidden() {
        TextView dot = tabDot(Tab.NOTIFICATIONS);
        update(dot, View.VISIBLE);
        update(dot, View.VISIBLE);
        assertEquals(View.GONE, dot.getVisibility());
    }

    @Test public void turnedOffTheDotComesBackOnlyWhenPinterestAsksForIt() {
        TextView shown = tabDot(Tab.NOTIFICATIONS);
        update(shown, View.VISIBLE);
        TextView read = bellDot();
        update(read, View.GONE);
        Settings.HIDE_NAV_BADGE.save(false);
        InterfaceControls.refreshNavigation((View) shown.getParent().getParent());
        InterfaceControls.applyBadge(read);
        assertEquals(View.VISIBLE, shown.getVisibility());
        assertEquals("nothing unread stays without a dot", View.GONE, read.getVisibility());
    }

    @Test public void offLeavesTheDotToPinterest() {
        Settings.HIDE_NAV_BADGE.save(false);
        TextView dot = tabDot(Tab.NOTIFICATIONS);
        update(dot, View.VISIBLE);
        assertEquals(View.VISIBLE, dot.getVisibility());
    }

    @Test public void pausedLeavesTheDotToPinterest() {
        SaveButtonColorSetting.NAV_BADGE_COLOR.save("#3366FF");
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        TextView dot = bellDot();
        update(dot, View.VISIBLE);
        assertEquals(View.VISIBLE, dot.getVisibility());
        assertNull("no paint while paused", dot.getBackgroundTintList());
    }

    @Test public void aViewPinterestNeverUpdatedIsLeftAlone() {
        TextView dot = tabDot(Tab.NOTIFICATIONS);
        dot.setVisibility(View.VISIBLE);
        InterfaceControls.refreshNavigation((View) dot.getParent().getParent());
        assertEquals(View.VISIBLE, dot.getVisibility());
    }

    @Test public void theDotWearsThePickedColorAndGivesItBack() {
        Settings.HIDE_NAV_BADGE.save(false);
        SaveButtonColorSetting.NAV_BADGE_COLOR.save("#3366FF");
        TextView dot = tabDot(Tab.NOTIFICATIONS);
        ColorStateList before = ColorStateList.valueOf(0xFFE60023);
        dot.setBackgroundTintList(before);
        update(dot, View.VISIBLE);
        assertEquals(0xFF3366FF, dot.getBackgroundTintList().getDefaultColor());
        assertEquals("white stays on a dark color", PINTEREST_WHITE, dot.getCurrentTextColor());

        SaveButtonColorSetting.NAV_BADGE_COLOR.save("#FFCC00");
        update(dot, View.VISIBLE);
        assertEquals(0xFFFFCC00, dot.getBackgroundTintList().getDefaultColor());
        assertEquals("a count on a light color goes dark", 0xFF111111, dot.getCurrentTextColor());

        SaveButtonColorSetting.NAV_BADGE_COLOR.save("");
        update(dot, View.VISIBLE);
        assertEquals("Pinterest's own tint comes back", before, dot.getBackgroundTintList());
        assertEquals(PINTEREST_WHITE, dot.getCurrentTextColor());
    }

    @Test public void onlyTheNotificationsDotIsPainted() {
        Settings.HIDE_NAV_BADGE.save(false);
        SaveButtonColorSetting.NAV_BADGE_COLOR.save("#3366FF");
        TextView dot = tabDot(Tab.PROFILE);
        update(dot, View.VISIBLE);
        assertNull(dot.getBackgroundTintList());
        TextView bell = bellDot();
        update(bell, View.VISIBLE);
        assertEquals(0xFF3366FF, bell.getBackgroundTintList().getDefaultColor());
    }

    @Test public void aNullIndicatorIsIgnored() {
        InterfaceControls.navigationBadge(null, View.VISIBLE);
    }
}
