/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-08.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.swipecontrols.controller;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.app.Application;
import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider;
import app.morphe.extension.youtube.swipecontrols.misc.Point;
import app.morphe.extension.youtube.swipecontrols.misc.Rectangle;
import app.morphe.extension.youtube.swipecontrols.misc.SwipeSide;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class SwipeZonesControllerTest {
    private static final int MIDDLE_Y = 250;

    private Activity activity;
    private ActivityController<Activity> controller;

    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.getApplication();
        PackageInfo appInfo = new PackageInfo();
        appInfo.packageName = application.getPackageName();
        appInfo.applicationInfo = application.getApplicationInfo();
        appInfo.versionName = "21.45.90";
        Shadows.shadowOf(application.getPackageManager()).installPackage(appInfo);
        Utils.setContext(application);

        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void resetPreferences() {
        Settings.SWIPE_VERTICAL_ZONE.resetToDefault();
        Settings.SWIPE_HORIZONTAL_ZONE.resetToDefault();
        controller.close();
    }

    private SwipeZonesController zonesIn(Rectangle player) {
        return new SwipeZonesController(new SwipeControlsConfigurationProvider(), activity, () -> player);
    }

    private static SwipeSide sideAt(SwipeZonesController zones, int x) {
        return zones.startSideAt(new Point(x, MIDDLE_Y));
    }

    @Test
    public void everyTouchInTheLeftZoneStartsOnTheLeftAndInTheRightZoneOnTheRight() {
        SwipeZonesController zones = zonesIn(new Rectangle(0, 0, 1000, 500));
        Rectangle left = zones.getLeft();
        Rectangle right = zones.getRight();

        for (int x = left.getLeft(); x <= left.getRight(); x++) {
            assertEquals("x=" + x, SwipeSide.LEFT, sideAt(zones, x));
        }
        for (int x = right.getLeft(); x <= right.getRight(); x++) {
            assertEquals("x=" + x, SwipeSide.RIGHT, sideAt(zones, x));
        }
    }

    @Test
    public void theMiddleOfTheGestureBoundsBelongsToTheLeftSideAndOnePixelPastItToTheRight() {
        SwipeZonesController zones = zonesIn(new Rectangle(0, 0, 1000, 500));
        int boundsLeft = zones.getLeft().getLeft();
        int boundsWidth = zones.getRight().getRight() - boundsLeft;
        int middle = boundsLeft + boundsWidth / 2;

        assertEquals(SwipeSide.LEFT, sideAt(zones, middle));
        assertEquals(SwipeSide.RIGHT, sideAt(zones, middle + 1));
    }

    @Test
    public void theSideFollowsThePlayerBoundsNotTheScreen() {
        // A player on the right half of a wide screen: its own left edge, not the screen's, is its left side.
        SwipeZonesController zones = zonesIn(new Rectangle(600, 0, 400, 500));
        Rectangle left = zones.getLeft();
        Rectangle right = zones.getRight();

        assertEquals(SwipeSide.LEFT, sideAt(zones, left.getLeft()));
        assertEquals(SwipeSide.LEFT, sideAt(zones, left.getRight()));
        assertEquals(SwipeSide.RIGHT, sideAt(zones, right.getLeft()));
        assertEquals(SwipeSide.RIGHT, sideAt(zones, right.getRight()));

        int boundsLeft = left.getLeft();
        int boundsWidth = right.getRight() - boundsLeft;
        assertEquals(SwipeSide.LEFT, sideAt(zones, boundsLeft + boundsWidth / 2));
        assertEquals(SwipeSide.RIGHT, sideAt(zones, boundsLeft + boundsWidth / 2 + 1));
    }

    @Test
    public void zonesMeetingAtTheMiddleStillSplitThereLikeTheLeftFirstZoneLookup() {
        // At the largest zone size the two zones share the middle pixel, and the left zone owns it.
        Settings.SWIPE_VERTICAL_ZONE.save(50);
        SwipeZonesController zones = zonesIn(new Rectangle(0, 0, 1000, 500));
        Rectangle left = zones.getLeft();
        Rectangle right = zones.getRight();

        assertEquals(left.getRight(), right.getLeft());
        assertEquals(SwipeSide.LEFT, sideAt(zones, left.getRight()));
        assertEquals(SwipeSide.RIGHT, sideAt(zones, right.getLeft() + 1));
    }

    @Test
    @Config(qualifiers = "mdpi")
    public void theWatchPlayersHorizontalZonesKeepTheirInsetsAndSideDeadZones() {
        Settings.SWIPE_HORIZONTAL_ZONE.save(20);

        SwipeZonesController zones = zonesIn(new Rectangle(0, 0, 1000, 500));

        assertEquals(new Rectangle(60, 40, 900, 80), zones.getTop());
        assertEquals(new Rectangle(60, 360, 900, 80), zones.getBottom());
    }
}
