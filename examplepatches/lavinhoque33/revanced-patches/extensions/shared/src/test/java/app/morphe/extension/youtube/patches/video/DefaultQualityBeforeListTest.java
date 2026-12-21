/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.video;

import static app.morphe.extension.youtube.patches.video.VideoQualityPatch.AUTOMATIC_VIDEO_QUALITY_VALUE;
import static org.junit.Assert.assertEquals;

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

import java.util.Map;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.patches.video.VideoQualityPatch.VideoQualityInterface;
import app.morphe.extension.youtube.patches.video.VideoQualityPatch.VideoQualityMenuInterface;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;

/**
 * A default quality above what the video offers (1440p for a 1080p video) is lowered to the best quality of the video
 * from the first request, not only once the player lists the qualities. Left as it is, the player cannot use it,
 * chooses the quality automatically (720p) and keeps it until the next request.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, shadows = DefaultQualityBeforeListTest.PatchedVideoPlayback.class)
public class DefaultQualityBeforeListTest {
    private static final String VIDEO_ID = "defaultQualityBeforeList";

    private final VideoQualityMenuInterface menu = quality -> { };

    @Before
    public void bindPlayer() {
        Context app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.49.128";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);

        VideoQualityPatch.onVideoIntentLoaded(Map.of(), "unrelated-video");
        VideoInformation.setPlayerResponseVideoId(VIDEO_ID, false);
        VideoInformation.setVideoId(VIDEO_ID);
        VideoQualityPatch.newVideoStarted();

        Settings.DEFAULT_VIDEO_QUALITY_WIFI.save(1440);
        Settings.DEFAULT_VIDEO_QUALITY_MOBILE.save(480);
        Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED.save(false);
        Settings.REMEMBER_VIDEO_QUALITY_LAST_SELECTED_TOAST.save(false);
        setNetwork(ConnectivityManager.TYPE_WIFI);
    }

    @Test
    public void defaultQualityAboveTheVideoIsLoweredBeforeThePlayerListsTheQualities() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[]{1080, 720, 480, 360});

        assertEquals(1080, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void defaultQualityTheVideoOffersIsKept() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[]{2160, 1440, 1080, 720});

        assertEquals(1440, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void videoWhoseFormatsWereNotSeenKeepsTheDefaultQuality() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[0]);

        assertEquals(1440, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void formatsOfAnotherVideoAreNotUsed() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[0]);
        AvailableVideoResolutions.remember("anotherDefaultQualityVideo", new int[]{480});

        assertEquals(1440, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void defaultQualityOfTheNetworkInUseIsTheOneFitted() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[]{1080, 720, 480, 360});
        setNetwork(ConnectivityManager.TYPE_MOBILE);

        assertEquals(480, VideoQualityPatch.getLastSelectedVideoQuality());

        Settings.DEFAULT_VIDEO_QUALITY_MOBILE.save(240);
        // Every quality is above it: the player uses the lowest quality.
        assertEquals(240, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void automaticDefaultQualityStaysAutomatic() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[]{1080, 720});
        Settings.DEFAULT_VIDEO_QUALITY_WIFI.save(AUTOMATIC_VIDEO_QUALITY_VALUE);

        assertEquals(-1, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void qualityListOfThePlayerTakesOverOnceItIsKnown() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[]{1080, 720, 480});

        // The player drops the 1080p formats it cannot decode.
        VideoQualityInterface[] qualities = {
                new Quality("Auto", AUTOMATIC_VIDEO_QUALITY_VALUE), new Quality("720p", 720), new Quality("480p", 480)};
        VideoQualityPatch.setVideoQuality(qualities, menu, 1);

        assertEquals(720, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    @Test
    public void qualitySelectedByTheUserIsNotReplaced() {
        AvailableVideoResolutions.remember(VIDEO_ID, new int[]{1080, 720});

        VideoQualityPatch.userChangedQualityInNewFlyout(720);

        assertEquals(-1, VideoQualityPatch.getLastSelectedVideoQuality());
    }

    private static void setNetwork(int type) {
        Context context = RuntimeEnvironment.getApplication();
        ConnectivityManager connectivity = context.getSystemService(ConnectivityManager.class);
        Shadows.shadowOf(connectivity).setActiveNetworkInfo(
                ShadowNetworkInfo.newInstance(DetailedState.CONNECTED, type, 0, true, true));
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
