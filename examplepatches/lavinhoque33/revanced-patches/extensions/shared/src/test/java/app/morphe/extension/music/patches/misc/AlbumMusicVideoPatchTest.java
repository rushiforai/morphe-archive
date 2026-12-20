/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.music.patches.downloads.PlaybackSourceInspector.Source.CACHED_VIDEO_AUDIO;
import static app.morphe.extension.music.patches.misc.AlbumMusicVideoPatch.RedirectType.ON_CLICK;
import static app.morphe.extension.music.patches.misc.AlbumMusicVideoPatch.RedirectType.ON_LONG_CLICK;
import static app.morphe.extension.music.settings.Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM;
import static app.morphe.extension.music.settings.Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE;
import static app.morphe.extension.music.settings.Settings.START_DOWNLOADED_IN_AUDIO;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.LooperMode;
import org.robolectric.util.ReflectionHelpers;
import org.robolectric.util.ReflectionHelpers.ClassParameter;

import java.io.File;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import app.morphe.extension.music.patches.downloads.PlaybackSourceInspector;
import app.morphe.extension.music.patches.downloads.StreamSwap;
import app.morphe.extension.music.patches.misc.requests.PlaylistRequest;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@LooperMode(LooperMode.Mode.PAUSED)
public class AlbumMusicVideoPatchTest {
    private static final String ALBUM = "OLAK5uy_album";
    private static final String VIDEO = "musicVideo1";
    private static final String SONG = "albumTrack1";
    private static final String OTHER_VIDEO = "otherVideo1";

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "9.50.51";
        info.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    @After
    public void clearAlbumSettingsAndPlayback() {
        loadVideo(OTHER_VIDEO);
        resolvedTracks().clear();
        DISABLE_MUSIC_VIDEO_IN_ALBUM.resetToDefault();
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.resetToDefault();
        tick();
    }

    @Test
    public void savedTapModeOpensTheSongButOffAndResetLeaveTheTapToMusic() {
        // Simulate the explicit preferences an APK patched with the old opt-in can leave behind.
        Setting.preferences.saveBoolean("revanced_disable_music_video_in_album", true);
        Setting.preferences.saveString("revanced_disable_music_video_in_album_redirect_type", "ON_CLICK");
        Setting.privateSyncValueFromPreferences(DISABLE_MUSIC_VIDEO_IN_ALBUM);
        Setting.privateSyncValueFromPreferences(DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE);
        startResolvedAlbumVideo();
        assertTrue(AlbumMusicVideoPatch.openMusic());
        tick();
        Intent redirect = shadowOf(app).getNextStartedActivity();
        assertEquals("vnd.youtube.music://" + SONG, redirect.getDataString());

        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.resetToDefault();
        assertFalse(AlbumMusicVideoPatch.openMusic());
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_CLICK);

        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(false);
        assertFalse(AlbumMusicVideoPatch.openMusic());

        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        assertTrue(AlbumMusicVideoPatch.openMusic());
        DISABLE_MUSIC_VIDEO_IN_ALBUM.resetToDefault();
        Setting.privateSyncValueFromPreferences(DISABLE_MUSIC_VIDEO_IN_ALBUM);
        assertFalse(AlbumMusicVideoPatch.openMusic());
        tick();
        assertNull(shadowOf(app).getNextStartedActivity());
    }

    @Test
    public void longPressModePreservesTapAndDoesNotClaimTheSameVideoOutsideTheAlbum() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_LONG_CLICK);
        View toggle = new View(app);
        new FrameLayout(app).addView(toggle);
        AlbumMusicVideoPatch.setAudioVideoSwitchToggleOnLongClickListener(toggle);
        startResolvedAlbumVideo();

        assertFalse(AlbumMusicVideoPatch.openMusic());
        assertTrue(toggle.performLongClick());

        AlbumMusicVideoPatch.newPlayerResponse(VIDEO, "RD_non_album", 0);
        assertFalse(toggle.performLongClick());
        tick();
        assertNull(shadowOf(app).getNextStartedActivity());
    }

    @Test
    public void nativePillHoldRedirectsWithoutAlsoDispatchingTheStockTap() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_LONG_CLICK);
        startResolvedAlbumVideo();

        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            NativePill pill = new NativePill(controller.get());
            controller.get().setContentView(pill);

            pill.touch(MotionEvent.ACTION_DOWN, 0);
            pill.touch(MotionEvent.ACTION_UP, 0);
            assertEquals(1, pill.stockTaps);

            pill.touch(MotionEvent.ACTION_DOWN, 0);
            pill.touch(MotionEvent.ACTION_MOVE, 500);
            waitForLongPress();
            pill.touch(MotionEvent.ACTION_CANCEL, 500);
            tick();
            assertFalse(pill.stockGestureOpen);
            assertNull(shadowOf(app).getNextStartedActivity());

            pill.touch(MotionEvent.ACTION_DOWN, 0);
            waitForLongPress();
            assertTrue(pill.stockGestureOpen);
            pill.touch(MotionEvent.ACTION_UP, 0);
            assertFalse(pill.stockGestureOpen);
            tick();
            assertEquals(1, pill.stockTaps);
            assertEquals("vnd.youtube.music://" + SONG, shadowOf(app).getNextStartedActivity().getDataString());
        }
    }

    @Test
    public void nativePillTapStillUsesTheTapRedirectMode() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_CLICK);
        startResolvedAlbumVideo();

        NativePill pill = new NativePill(app);
        pill.touch(MotionEvent.ACTION_DOWN, 0);
        pill.touch(MotionEvent.ACTION_UP, 0);
        tick();
        assertEquals(0, pill.stockTaps);
        assertEquals("vnd.youtube.music://" + SONG, shadowOf(app).getNextStartedActivity().getDataString());
    }

    /** The stock custom path handles clicks itself instead of calling View.onTouchEvent. */
    private static final class NativePill extends View {
        private int stockTaps;
        private boolean stockGestureOpen;

        NativePill(Context context) {
            super(context);
            setOnClickListener(view -> {
                if (!AlbumMusicVideoPatch.openMusic()) stockTaps++;
            });
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (AlbumMusicVideoPatch.onNativeToggleTouch(this, event)) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> stockGestureOpen = true;
                case MotionEvent.ACTION_UP -> {
                    AlbumMusicVideoPatch.performNativeToggleClick(this);
                    stockGestureOpen = false;
                }
                case MotionEvent.ACTION_CANCEL -> stockGestureOpen = false;
                default -> {}
            }
            return true;
        }

        void touch(int action, float x) {
            long now = SystemClock.uptimeMillis();
            MotionEvent event = MotionEvent.obtain(now, now, action, x, 0, 0);
            try {
                onTouchEvent(event);
            } finally {
                event.recycle();
            }
        }
    }

    private static void waitForLongPress() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ViewConfiguration.getLongPressTimeout()));
    }

    @Test
    public void aQueuedRedirectCannotInterruptANewerPlaybackOfTheSameVideo() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_CLICK);
        startResolvedAlbumVideo();
        assertTrue(AlbumMusicVideoPatch.openMusic());

        loadVideo(OTHER_VIDEO);
        loadVideo(VIDEO);
        tick();
        assertNull(shadowOf(app).getNextStartedActivity());
    }

    @Test
    public void cancelledAutomaticRedirectCanRunOnReturnButOnlyOnce() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.resetToDefault();
        startResolvedAlbumVideo();

        var main = shadowOf(Looper.getMainLooper());
        main.idleFor(Duration.ofMillis(500));
        loadVideo(OTHER_VIDEO);
        loadVideo(VIDEO);
        main.idleFor(Duration.ofSeconds(1));
        assertNull(shadowOf(app).getNextStartedActivity());

        main.idleFor(Duration.ofMillis(500));
        assertEquals("vnd.youtube.music://" + SONG, shadowOf(app).getNextStartedActivity().getDataString());

        loadVideo(OTHER_VIDEO);
        loadVideo(VIDEO);
        tick();
        assertNull(shadowOf(app).getNextStartedActivity());
    }

    @Test
    @Config(shadows = PatchedStreamSwap.class,
            instrumentedPackages = "app.morphe.extension.music.patches.downloads")
    public void nativeDownloadedPairOwnsThePillEvenWithAudioFirstOff() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_CLICK);
        START_DOWNLOADED_IN_AUDIO.save(false);
        startResolvedAlbumVideo();

        Object coordinator = new Object();
        try {
            selectDownloadedPair(coordinator);
            assertFalse(AlbumMusicVideoPatch.openMusic());

            PlaybackSourceInspector.selectPlayback(coordinator, null);
            assertTrue(AlbumMusicVideoPatch.openMusic());

            // Downloads can select the pair while the redirect is waiting to launch.
            selectDownloadedPair(coordinator);
            tick();
            assertNull(shadowOf(app).getNextStartedActivity());
        } finally {
            PlaybackSourceInspector.selectPlayback(coordinator, null);
            START_DOWNLOADED_IN_AUDIO.resetToDefault();
        }
    }

    private static void selectDownloadedPair(Object coordinator) {
        ClassLoader loader = StreamSwap.class.getClassLoader();
        String prefix = StreamSwap.class.getPackageName() + ".StreamSwapSources";
        Class<?> servedType = ReflectionHelpers.loadClass(loader, prefix + "$Served");
        Class<?> sourceType = ReflectionHelpers.loadClass(loader, prefix + "$Source");
        var served = ReflectionHelpers.callConstructor(servedType, ClassParameter.from(String.class, "vaudio"),
                ClassParameter.from(File.class, new File("audio")), ClassParameter.from(int.class, 140),
                ClassParameter.from(long.class, 400L), ClassParameter.from(String.class, "digest"),
                ClassParameter.from(long.class, 1L));
        var media = ReflectionHelpers.callConstructor(sourceType, ClassParameter.from(String.class, VIDEO),
                ClassParameter.from(String.class, "saved_video"),
                ClassParameter.from(servedType, served), ClassParameter.from(String.class, null),
                ClassParameter.from(String.class, "file-token"));
        var audio = ReflectionHelpers.callConstructor(PlaybackSourceInspector.LocalFormat.class,
                ClassParameter.from(PlaybackSourceInspector.Source.class, CACHED_VIDEO_AUDIO),
                ClassParameter.from(int.class, 140), ClassParameter.from(sourceType, media));
        PlaybackSourceInspector.Playback clip = () -> null;
        PlaybackSourceInspector.selectPlayback(coordinator, clip);
        PlaybackSourceInspector.selectFormats(clip, audio, null, 140, -1);
    }

    /** Replaces only the patch-time constant; pair ownership uses the real playback inspector. */
    @Implements(value = StreamSwap.class, isInAndroidSdk = false)
    public static class PatchedStreamSwap {
        @Implementation
        protected static boolean supported() {
            return true;
        }
    }

    @Test
    public void aTapBeforeResolutionFallsThroughAndTheNextTapUsesTheResolvedSong() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.save(ON_CLICK);
        var pending = startPendingAlbumVideo();

        assertFalse(AlbumMusicVideoPatch.openMusic());
        assertNull(shadowOf(app).getNextStartedActivity());

        CompletableFuture.runAsync(() -> pending.complete(albumSong())).join();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(AlbumMusicVideoPatch.openMusic());
        tick();
        assertEquals("vnd.youtube.music://" + SONG, shadowOf(app).getNextStartedActivity().getDataString());
    }

    @Test
    public void choosingTheNativeSwitchWhileTheLookupIsPendingCancelsAutomaticRedirect() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.resetToDefault();
        var pending = startPendingAlbumVideo();

        assertFalse(AlbumMusicVideoPatch.openMusic());
        pending.complete(albumSong());
        tick();
        assertNull(shadowOf(app).getNextStartedActivity());

        loadVideo(OTHER_VIDEO);
        loadVideo(VIDEO);
        tick();
        assertEquals("vnd.youtube.music://" + SONG, shadowOf(app).getNextStartedActivity().getDataString());
    }

    @Test
    public void lateLookupCannotRedirectTheSameVideoPlayingOutsideItsAlbum() {
        DISABLE_MUSIC_VIDEO_IN_ALBUM.save(true);
        DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.resetToDefault();
        var pending = startPendingAlbumVideo();

        AlbumMusicVideoPatch.newPlayerResponse(VIDEO, "RD_non_album", 0);
        pending.complete(albumSong());
        tick();
        assertNull(shadowOf(app).getNextStartedActivity());
    }

    /** Supply lookup results without any network I/O. */
    private static CompletableFuture<PlaylistRequest.Song> startPendingAlbumVideo() {
        var pending = new CompletableFuture<PlaylistRequest.Song>();
        var request = ReflectionHelpers.callConstructor(PlaylistRequest.class,
                ClassParameter.from(String.class, ALBUM), ClassParameter.from(CompletableFuture.class, pending));
        startAlbumVideo(request, null);
        return pending;
    }

    private static void startResolvedAlbumVideo() {
        startAlbumVideo(null, albumSong());
    }

    private static PlaylistRequest.Song albumSong() {
        return new PlaylistRequest.Song(SONG, "Track", "Artist", 180);
    }

    private static void startAlbumVideo(PlaylistRequest request, PlaylistRequest.Song song) {
        Class<?> trackClass = ReflectionHelpers.loadClass(AlbumMusicVideoPatch.class.getClassLoader(),
                AlbumMusicVideoPatch.class.getName() + "$AlbumTrack");
        Object track = ReflectionHelpers.callConstructor(trackClass,
                ClassParameter.from(String.class, ALBUM), ClassParameter.from(PlaylistRequest.class, request));
        ReflectionHelpers.setField(track, "song", song);
        resolvedTracks().put(VIDEO, track);
        loadVideo(VIDEO);
    }

    private static Map<String, Object> resolvedTracks() {
        return ReflectionHelpers.getStaticField(AlbumMusicVideoPatch.class, "albumTracks");
    }

    private static void loadVideo(String videoId) {
        VideoInformation.setVideoId(videoId);
        AlbumMusicVideoPatch.newVideoLoaded(videoId);
    }

    private static void tick() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(5));
    }
}
