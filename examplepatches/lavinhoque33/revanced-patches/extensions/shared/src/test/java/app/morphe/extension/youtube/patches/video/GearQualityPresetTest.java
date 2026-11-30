/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.patches.video;

import static app.morphe.extension.youtube.patches.video.VideoQualityPatch.AUTOMATIC_VIDEO_QUALITY_VALUE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.net.ConnectivityManager;
import android.net.NetworkInfo.DetailedState;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowNetworkInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.ClientAbrStateOuterClass.ClientAbrState;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.patches.video.VideoQualityPatch.AutomaticVideoQualityMenu;
import app.morphe.extension.youtube.patches.video.VideoQualityPatch.VideoQualityInterface;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;

/**
 * Presets of the stock quality menu (Auto, Higher picture quality, Data saver) are the choice of the user
 * for the current video, so a fixed default quality does not override them.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, shadows = GearQualityPresetTest.PatchedVideoPlayback.class)
public class GearQualityPresetTest {
    private static final String VIDEO_ID = "first-video";

    /** Same names as the stock video quality setting enum, which the player applies as a preset. */
    private enum Preset {
        VIDEO_QUALITY_SETTING_UNKNOWN,
        VIDEO_QUALITY_SETTING_HIGHER_QUALITY,
        VIDEO_QUALITY_SETTING_DATA_SAVER,
        VIDEO_QUALITY_SETTING_ADVANCED_MENU,
    }

    private final VideoQualityInterface auto = new Quality("Auto", AUTOMATIC_VIDEO_QUALITY_VALUE);
    private final VideoQualityInterface hd = new Quality("1080p", 1080);
    private final VideoQualityInterface sd = new Quality("480p", 480);
    private final VideoQualityInterface[] qualities = {auto, hd, sd};
    private final List<VideoQualityInterface> nativeSelections = new ArrayList<>();
    private final PlayerMenu nativeMenu = new PlayerMenu();
    private final ClientAbrState abrState = ClientAbrState.newBuilder().setStickyResolution(720).build();

    @Before
    public void bindPlayer() {
        Context app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.45.90";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        VideoQualityPatch.newVideoStarted();
        VideoQualityPatch.onVideoIntentLoaded(Map.of(), "unrelated-video");
        VideoInformation.setVideoId(VIDEO_ID);
        VideoQualityPatch.setVideoQuality(qualities, nativeMenu, 1);
        Settings.DEFAULT_VIDEO_QUALITY_WIFI.save(1080);
        Settings.DEFAULT_VIDEO_QUALITY_MOBILE.save(720);
        Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED.save(false);
        Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED_TOAST.save(false);
        setNetwork(ConnectivityManager.TYPE_WIFI);
    }

    @Test
    public void autoPickIsTheUsersChoiceForTheCurrentVideoOnly() {
        assertPresetPickOverridesTheDefaultForTheCurrentVideoOnly(Preset.VIDEO_QUALITY_SETTING_UNKNOWN);
    }

    @Test
    public void higherPictureQualityPickIsTheUsersChoiceForTheCurrentVideoOnly() {
        assertPresetPickOverridesTheDefaultForTheCurrentVideoOnly(Preset.VIDEO_QUALITY_SETTING_HIGHER_QUALITY);
    }

    @Test
    public void dataSaverPickIsTheUsersChoiceForTheCurrentVideoOnly() {
        assertPresetPickOverridesTheDefaultForTheCurrentVideoOnly(Preset.VIDEO_QUALITY_SETTING_DATA_SAVER);
    }

    @Test
    public void advancedRowOnlyOpensTheQualityListAndMarksNothing() {
        VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_ADVANCED_MENU);

        assertEquals(1080, VideoQualityPatch.getLastSelectedVideoQuality());
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
    }

    @Test
    public void automaticDefaultIsLeftAloneByEveryPreset() {
        Settings.DEFAULT_VIDEO_QUALITY_WIFI.save(AUTOMATIC_VIDEO_QUALITY_VALUE);

        VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_DATA_SAVER);

        assertEquals(-1, VideoQualityPatch.getLastSelectedVideoQuality());
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        assertEquals(AUTOMATIC_VIDEO_QUALITY_VALUE, Settings.DEFAULT_VIDEO_QUALITY_WIFI.get().intValue());
    }

    @Test
    public void rememberSavesAutoOnlyForTheActiveNetwork() {
        setNetwork(ConnectivityManager.TYPE_MOBILE);
        Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED.save(true);

        VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_UNKNOWN);

        assertEquals(AUTOMATIC_VIDEO_QUALITY_VALUE, Settings.DEFAULT_VIDEO_QUALITY_MOBILE.get().intValue());
        assertEquals(1080, Settings.DEFAULT_VIDEO_QUALITY_WIFI.get().intValue());
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
    }

    @Test
    public void rememberKeepsTheSavedDefaultForPresetsWithoutAResolution() {
        Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED.save(true);

        for (Preset preset : List.of(
                Preset.VIDEO_QUALITY_SETTING_HIGHER_QUALITY, Preset.VIDEO_QUALITY_SETTING_DATA_SAVER)) {
            VideoQualityPatch.onPresetQualitySelected(preset);

            assertEquals(1080, Settings.DEFAULT_VIDEO_QUALITY_WIFI.get().intValue());
            assertEquals(720, Settings.DEFAULT_VIDEO_QUALITY_MOBILE.get().intValue());
            assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        }
    }

    @Test
    public void explicitPickAfterAPresetBringsTheFixedQualityBack() {
        VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_DATA_SAVER);
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));

        // 'Advanced' list of the stock menu, and the RVX timestamp menu.
        VideoQualityPatch.userChangedQualityInNewFlyout(480);
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        assertNotNull(VideoQualityPatch.overrideClientAbrState(abrState));

        VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_DATA_SAVER);
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));

        assertTrue(VideoQualityPatch.applyCustomMenuQuality(VIDEO_ID, sd, nativeMenu));
        assertEquals(List.of(sd), nativeSelections);
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        assertEquals(-1, VideoQualityPatch.getLastSelectedVideoQuality());
        assertNotNull(VideoQualityPatch.overrideClientAbrState(abrState));
    }

    @Test
    public void presetAfterAnOverlayPickSupersedesIt() {
        assertTrue(VideoQualityPatch.applyOverlayQuality(VIDEO_ID, qualities, nativeMenu, 2));
        assertSame(sd, VideoQualityPatch.getOverlayQualityChoice());
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));

        VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_HIGHER_QUALITY);

        assertNull(VideoQualityPatch.getOverlayQualityChoice());
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
    }

    @Test
    public void overlayAutoDispatchStaysWithTheOverlayWhenThePlayerReportsThePreset() {
        nativeMenu.reportPresetToPlayerHook = true;

        assertTrue(VideoQualityPatch.applyOverlayQuality(VIDEO_ID, qualities, nativeMenu, 0));
        assertEquals(1, nativeMenu.autoCalls);
        assertSame(auto, VideoQualityPatch.getOverlayQualityChoice());
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));

        // Native returned without dispatching a preset: the selection before the overlay pick is restored,
        // although the player reported the preset on its way.
        assertTrue(VideoQualityPatch.applyOverlayQuality(VIDEO_ID, qualities, nativeMenu, 2));
        nativeMenu.dispatchAuto = false;
        assertFalse(VideoQualityPatch.applyOverlayQuality(VIDEO_ID, qualities, nativeMenu, 0));
        assertEquals(2, nativeMenu.autoCalls);
        assertSame(sd, VideoQualityPatch.getOverlayQualityChoice());
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
    }

    private void assertPresetPickOverridesTheDefaultForTheCurrentVideoOnly(Preset preset) {
        assertEquals(1080, VideoQualityPatch.getLastSelectedVideoQuality());
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        assertNotNull(VideoQualityPatch.overrideClientAbrState(abrState));

        VideoQualityPatch.onPresetQualitySelected(preset);

        // The player and the requests keep the preset chosen in the menu.
        assertEquals(-1, VideoQualityPatch.getLastSelectedVideoQuality());
        assertFalse(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        assertNull(VideoQualityPatch.overrideClientAbrState(abrState));
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting("unrelated-video"));
        assertEquals(1080, Settings.DEFAULT_VIDEO_QUALITY_WIFI.get().intValue());
        assertEquals(720, Settings.DEFAULT_VIDEO_QUALITY_MOBILE.get().intValue());

        // The next video starts with the default quality again.
        VideoQualityPatch.onVideoIntentLoaded(Map.of(), "next-video");
        VideoInformation.setVideoId("next-video");
        assertEquals(1080, VideoQualityPatch.getLastSelectedVideoQuality());
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting("next-video"));
        assertTrue(VideoQualityPatch.useAdvancedVideoQualitySetting(VIDEO_ID));
        assertNotNull(VideoQualityPatch.overrideClientAbrState(abrState));
    }

    private static void setNetwork(int type) {
        Context context = RuntimeEnvironment.getApplication();
        ConnectivityManager connectivity = context.getSystemService(ConnectivityManager.class);
        Shadows.shadowOf(connectivity).setActiveNetworkInfo(
                ShadowNetworkInfo.newInstance(DetailedState.CONNECTED, type, 0, true, true));
    }

    /** The player menu: the stock method that applies a preset reports it to the extension first. */
    private final class PlayerMenu implements AutomaticVideoQualityMenu {
        private boolean dispatchAuto = true;
        private boolean reportPresetToPlayerHook;
        private int autoCalls;

        @Override
        public void patch_setQuality(VideoQualityInterface quality) {
            nativeSelections.add(quality);
        }

        @Override
        public void patch_setAutomaticQuality() {
            autoCalls++;
            if (reportPresetToPlayerHook) {
                VideoQualityPatch.onPresetQualitySelected(Preset.VIDEO_QUALITY_SETTING_UNKNOWN);
            }
            if (dispatchAuto) {
                VideoQualityPatch.onAutomaticQualityDispatched();
            }
        }
    }

    @Implements(value = PatchStatus.class, isInAndroidSdk = false)
    public static class PatchedVideoPlayback {
        @Implementation
        protected static boolean VideoPlayback() {
            return true;
        }
    }

    private record Quality(String patch_getQualityName, int patch_getResolution) implements VideoQualityInterface {}
}
