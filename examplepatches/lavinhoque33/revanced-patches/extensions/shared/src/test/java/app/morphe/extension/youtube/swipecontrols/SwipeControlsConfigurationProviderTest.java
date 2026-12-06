/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.youtube.swipecontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeSurface;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeZoneAction;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class SwipeControlsConfigurationProviderTest {
    /** Not a field: reading Settings before the test has a context fails. */
    private static EnumSetting<?>[] zoneSettings() {
        return new EnumSetting<?>[]{
                Settings.SWIPE_LEFT_ZONE,
                Settings.SWIPE_RIGHT_ZONE,
                Settings.SWIPE_TOP_ZONE,
                Settings.SWIPE_BOTTOM_ZONE,
                Settings.SWIPE_SHORTS_TOP_ZONE,
                Settings.SWIPE_SHORTS_BOTTOM_ZONE,
        };
    }

    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.getApplication();
        PackageInfo appInfo = new PackageInfo();
        appInfo.packageName = application.getPackageName();
        appInfo.applicationInfo = application.getApplicationInfo();
        appInfo.versionName = "21.45.90";
        Shadows.shadowOf(application.getPackageManager()).installPackage(appInfo);
        Utils.setContext(application);
    }

    @After
    public void resetPreferences() {
        for (EnumSetting<?> setting : zoneSettings()) setting.resetToDefault();
        Settings.SWIPE_HORIZONTAL_ZONE.resetToDefault();
        Settings.SWIPE_SHORTS_HORIZONTAL_ZONE.resetToDefault();
    }

    private static SwipeControlsConfigurationProvider configOn(SwipeSurface surface) {
        SwipeControlsConfigurationProvider config = new SwipeControlsConfigurationProvider();
        config.setSurface(surface);
        return config;
    }

    @Test
    public void shortsGesturesAreOffUntilTheUserAssignsThem() {
        assertEquals(SwipeZoneAction.OFF, Settings.SWIPE_SHORTS_TOP_ZONE.defaultValue);
        assertEquals(SwipeZoneAction.OFF, Settings.SWIPE_SHORTS_BOTTOM_ZONE.defaultValue);
    }

    @Test
    public void shortsOnlyUsesItsOwnTopAndBottomZones() {
        Settings.SWIPE_LEFT_ZONE.save(SwipeZoneAction.VOLUME);
        Settings.SWIPE_RIGHT_ZONE.save(SwipeZoneAction.BRIGHTNESS);
        Settings.SWIPE_TOP_ZONE.save(SwipeZoneAction.SEEK);
        Settings.SWIPE_BOTTOM_ZONE.save(SwipeZoneAction.SPEED);
        Settings.SWIPE_SHORTS_TOP_ZONE.save(SwipeZoneAction.BRIGHTNESS);

        SwipeControlsConfigurationProvider shorts = configOn(SwipeSurface.SHORTS);
        assertEquals(SwipeZoneAction.OFF, shorts.getLeftZoneAction());
        assertEquals(SwipeZoneAction.OFF, shorts.getRightZoneAction());
        assertEquals(SwipeZoneAction.BRIGHTNESS, shorts.getTopZoneAction());
        assertEquals(SwipeZoneAction.OFF, shorts.getBottomZoneAction());

        SwipeControlsConfigurationProvider player = configOn(SwipeSurface.PLAYER);
        assertEquals(SwipeZoneAction.VOLUME, player.getLeftZoneAction());
        assertEquals(SwipeZoneAction.BRIGHTNESS, player.getRightZoneAction());
        assertEquals(SwipeZoneAction.SEEK, player.getTopZoneAction());
        assertEquals(SwipeZoneAction.SPEED, player.getBottomZoneAction());
    }

    @Test
    public void aShortsAssignmentDoesNotEnableTheActionOnTheWatchPlayer() {
        Settings.SWIPE_LEFT_ZONE.save(SwipeZoneAction.OFF);
        Settings.SWIPE_RIGHT_ZONE.save(SwipeZoneAction.OFF);
        Settings.SWIPE_TOP_ZONE.save(SwipeZoneAction.OFF);
        Settings.SWIPE_BOTTOM_ZONE.save(SwipeZoneAction.OFF);
        Settings.SWIPE_SHORTS_BOTTOM_ZONE.save(SwipeZoneAction.VOLUME);

        assertTrue(configOn(SwipeSurface.SHORTS).getEnableVolumeControls());
        assertFalse(configOn(SwipeSurface.PLAYER).getEnableVolumeControls());
        assertFalse(configOn(SwipeSurface.PLAYER).getOverwriteVolumeKeyControls());
    }

    @Test
    public void shortsSeekIsLeftToTheNativePlayerWhenTheSeekbarIsNotHooked() {
        Settings.SWIPE_SHORTS_TOP_ZONE.save(SwipeZoneAction.SEEK);
        Settings.SWIPE_SHORTS_BOTTOM_ZONE.save(SwipeZoneAction.SPEED);

        SwipeControlsConfigurationProvider shorts = configOn(SwipeSurface.SHORTS);
        assertEquals(SwipeZoneAction.OFF, shorts.getTopZoneAction());
        assertEquals(SwipeZoneAction.SPEED, shorts.getBottomZoneAction());
    }

    @Test
    public void shortsHasItsOwnHorizontalAreaAndInlineTouchHandling() {
        Settings.SWIPE_HORIZONTAL_ZONE.save(10);
        Settings.SWIPE_SHORTS_HORIZONTAL_ZONE.save(30);

        SwipeControlsConfigurationProvider shorts = configOn(SwipeSurface.SHORTS);
        assertEquals(30, shorts.getHorizontalSwipeZoneSize());
        assertTrue(shorts.getUsesInlineGestures());
        assertTrue(shorts.getHorizontalDominance() > 1f);

        SwipeControlsConfigurationProvider player = configOn(SwipeSurface.PLAYER);
        assertEquals(10, player.getHorizontalSwipeZoneSize());
        assertFalse(player.getUsesInlineGestures());
        assertEquals(1f, player.getHorizontalDominance(), 0f);
    }
}
