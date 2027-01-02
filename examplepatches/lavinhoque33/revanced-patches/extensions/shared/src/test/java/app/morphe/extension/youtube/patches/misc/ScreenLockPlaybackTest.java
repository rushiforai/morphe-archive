/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Looper;
import android.view.KeyEvent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.AudioDeviceInfoBuilder;
import org.robolectric.shadows.ShadowAudioManager;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.misc.BackgroundPlaybackPatch.AutoPauseOnLockMode;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, shadows = {
        ScreenLockPlaybackTest.YouTubeController.class, ScreenLockPlaybackTest.MusicOwnsMediaKeys.class
})
public class ScreenLockPlaybackTest {
    @Implements(value = VideoInformation.class, isInAndroidSdk = false)
    public static class YouTubeController {
        @Implementation
        protected static boolean pauseVideo() {
            VideoState.setFromString(VideoState.PAUSED.name());
            return true;
        }
    }

    @Implements(AudioManager.class)
    public static class MusicOwnsMediaKeys extends ShadowAudioManager {
        private static boolean playing;
        private static boolean wireless;

        @Implementation
        public void dispatchMediaKeyEvent(KeyEvent event) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_MEDIA_PAUSE) playing = false;
        }

        @Implementation
        public AudioDeviceInfo[] getDevices(int flags) {
            int type = wireless ? AudioDeviceInfo.TYPE_BLUETOOTH_A2DP : AudioDeviceInfo.TYPE_BUILTIN_SPEAKER;
            return new AudioDeviceInfo[]{AudioDeviceInfoBuilder.newBuilder().setType(type).build()};
        }
    }

    @Test
    public void screenOffPausesOnlyYouTubeEvenWhenMusicOwnsMediaKeys() {
        Context app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.49.128";
        info.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        BackgroundPlaybackPatch.initialize();

        MusicOwnsMediaKeys.playing = true;
        MusicOwnsMediaKeys.wireless = true;
        VideoState.setFromString(VideoState.PLAYING.name());
        lock(app, AutoPauseOnLockMode.EXCEPT_WIRELESS_AUDIO);
        assertEquals(VideoState.PLAYING, VideoState.getCurrent());

        lock(app, AutoPauseOnLockMode.ALWAYS);
        assertEquals(VideoState.PAUSED, VideoState.getCurrent());

        MusicOwnsMediaKeys.wireless = false;
        VideoState.setFromString(VideoState.PLAYING.name());
        lock(app, AutoPauseOnLockMode.OFF);
        assertEquals(VideoState.PLAYING, VideoState.getCurrent());

        lock(app, AutoPauseOnLockMode.EXCEPT_WIRELESS_AUDIO);
        assertEquals(VideoState.PAUSED, VideoState.getCurrent());
    }

    private static void lock(Context app, AutoPauseOnLockMode mode) {
        Settings.AUTO_PAUSE_ON_LOCK.save(mode);
        app.sendBroadcast(new Intent(Intent.ACTION_SCREEN_OFF));
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue("Music must keep playing", MusicOwnsMediaKeys.playing);
    }
}
