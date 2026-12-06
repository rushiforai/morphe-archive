/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */
package app.morphe.extension.music.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuIcon;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuItem;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuNavigationItem;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuServiceItem;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VideoEffectMenuPatchTest {
    private static final int QUALITY_ICON = 189;
    private static final int CAPTIONS_ICON = 91;
    private static final int SLEEP_TIMER_ICON = 7;
    private static final int SPARK_IMAGE_ICON = 1100;

    @Before
    public void setUp() {
        var context = RuntimeEnvironment.getApplication();
        // The Music settings read the version of the app when they load.
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = context.getPackageName();
        packageInfo.versionName = "9.40.51";
        packageInfo.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(context);
        Settings.VIDEO_EFFECT_MENU.resetToDefault();
    }

    private static PlayerMenuItem serviceItem(int iconType) {
        return PlayerMenuItem.newBuilder()
                .setServiceItem(PlayerMenuServiceItem.newBuilder()
                        .setIcon(PlayerMenuIcon.newBuilder().setIconType(iconType)))
                .build();
    }

    private static PlayerMenuItem navigationItem(int iconType) {
        return PlayerMenuItem.newBuilder()
                .setNavigationItem(PlayerMenuNavigationItem.newBuilder()
                        .setIcon(PlayerMenuIcon.newBuilder().setIconType(iconType)))
                .build();
    }

    private static PlayerMenuItem videoEffectItem() throws Exception {
        byte[] bytes = VideoEffectMenuPatch.getVideoEffectMenuItem(videoMenuItems());
        assertNotNull(bytes);
        return PlayerMenuItem.parseFrom(bytes);
    }

    /**
     * The items the app adds to the menu of a video: Captions, Quality and Sleep timer.
     */
    private static List<Object> videoMenuItems() {
        List<Object> items = new ArrayList<>();
        items.add(navigationItem(CAPTIONS_ICON));
        items.add(serviceItem(QUALITY_ICON));
        items.add(navigationItem(SLEEP_TIMER_ICON));
        return items;
    }

    @Test
    public void itemIsInsertedRightAfterTheQualityItem() throws Exception {
        List<Object> items = videoMenuItems();

        List<?> result = VideoEffectMenuPatch.addVideoEffectMenuItem(items, videoEffectItem());

        assertEquals(4, result.size());
        assertSame(items.get(0), result.get(0));
        assertSame(items.get(1), result.get(1));
        assertTrue(VideoEffectMenuPatch.isVideoEffectItem(result.get(2)));
        assertSame(items.get(2), result.get(3));
        // The list of the app is not changed.
        assertEquals(3, items.size());
    }

    @Test
    public void audioOnlyMenuWithoutQualityItemGetsNoItem() {
        // Songs without video have no Quality item, the effect cannot be seen.
        List<Object> items = new ArrayList<>();
        items.add(navigationItem(CAPTIONS_ICON));
        items.add(navigationItem(SLEEP_TIMER_ICON));

        assertNull(VideoEffectMenuPatch.getVideoEffectMenuItem(items));
    }

    @Test
    public void disabledSettingGetsNoItem() {
        Settings.VIDEO_EFFECT_MENU.save(false);

        assertNull(VideoEffectMenuPatch.getVideoEffectMenuItem(videoMenuItems()));
    }

    @Test
    public void itemHasTextIconAndTheMarkerThatSurvivesItsBytes() throws Exception {
        PlayerMenuNavigationItem item = videoEffectItem().getNavigationItem();

        assertEquals(SPARK_IMAGE_ICON, item.getIcon().getIconType());
        assertEquals(1, item.getText().getRunsCount());
        assertFalse(item.getText().getRuns(0).getText().isEmpty());
        assertTrue(item.getVideoEffect());
    }

    @Test
    public void onlyTheVideoEffectItemIsRecognised() throws Exception {
        assertTrue(VideoEffectMenuPatch.isVideoEffectItem(videoEffectItem()));

        assertFalse(VideoEffectMenuPatch.isVideoEffectItem(navigationItem(SPARK_IMAGE_ICON)));
        assertFalse(VideoEffectMenuPatch.isVideoEffectItem(serviceItem(QUALITY_ICON)));
        assertFalse(VideoEffectMenuPatch.isVideoEffectItem("not a menu item"));
        assertFalse(VideoEffectMenuPatch.isVideoEffectItem(null));
    }

    @Test
    public void itemIsNotAddedTwice() throws Exception {
        List<?> items = VideoEffectMenuPatch.addVideoEffectMenuItem(videoMenuItems(), videoEffectItem());

        assertNull(VideoEffectMenuPatch.getVideoEffectMenuItem(items));
    }
}
