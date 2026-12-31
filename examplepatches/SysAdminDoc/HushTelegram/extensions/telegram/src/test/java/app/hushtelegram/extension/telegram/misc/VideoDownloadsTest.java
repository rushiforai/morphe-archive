/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/** Stop a video's download when you close it: which downloads stop, when, and which are left to finish. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = VideoDownloadsTest.Loader.class)
public class VideoDownloadsTest {
    private static final Object MESSAGE = new Object(), OTHER = new Object();

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        reset();
        PatchFamilyForTests.inBuild(PatchFamily.KEEP_VIDEOS_MUTED);
        Settings.STOP_VIDEO_DOWNLOADS.save(true);
    }

    @After public void restore() {
        reset();
    }

    private static void reset() {
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.STOP_VIDEO_DOWNLOADS.resetToDefault();
        VideoDownloads.resetForTests();
        HookStatus.clear();
        Loader.loading.clear();
        Loader.open.clear();
        Loader.cancelled.clear();
    }

    /** The player streams this file for this message, and Telegram's loader is downloading it. */
    private static void streamed(String file, Object message) {
        Loader.loading.add(file);
        VideoDownloads.streamOpened(new Stream(file, message));
    }

    private static void waitOneSettle() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VideoDownloads.SETTLE_MILLIS));
    }

    @Test public void aVideoOnlyWatchedStopsDownloadingEveryQualityOnceThePlayerLetsGo() {
        streamed("720.mp4", MESSAGE);
        streamed("360.mp4", MESSAGE);
        streamed("other.mp4", OTHER);
        Loader.open.add("720.mp4");
        VideoDownloads.viewerLeft(MESSAGE);
        assertTrue("the player gets its moment first", Loader.cancelled.isEmpty());

        waitOneSettle();
        assertEquals("a quality still read waits", Collections.singletonList("360.mp4"), Loader.cancelled);
        Loader.open.clear();
        waitOneSettle();
        assertEquals("another message's video downloads on", Arrays.asList("360.mp4", "720.mp4"), Loader.cancelled);
        assertTrue(String.join("\n", HookStatus.report()).contains("video download stopped 2"));
    }

    @Test public void aDownloadAskedForBeforeOrWhileWatchingFinishes() {
        // Auto-download asked first, the arrow while the video showed.
        VideoDownloads.downloadAsked("auto.mp4");
        streamed("auto.mp4", MESSAGE);
        streamed("tapped.mp4", MESSAGE);
        VideoDownloads.downloadAsked("tapped.mp4");
        // A file that finished, and one watched again before the player let go.
        streamed("done.mp4", MESSAGE);
        Loader.loading.remove("done.mp4");
        streamed("again.mp4", MESSAGE);
        VideoDownloads.viewerLeft(MESSAGE);
        VideoDownloads.streamOpened(new Stream("again.mp4", MESSAGE));

        waitOneSettle();
        waitOneSettle();
        assertTrue(Loader.cancelled.toString(), Loader.cancelled.isEmpty());
    }

    @Test public void offPausedOrNotInTheBuildLeavesTelegramsDownloadsAlone() {
        Settings.STOP_VIDEO_DOWNLOADS.resetToDefault();
        streamed("off.mp4", MESSAGE);
        VideoDownloads.viewerLeft(MESSAGE);
        waitOneSettle();

        Settings.STOP_VIDEO_DOWNLOADS.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        streamed("paused.mp4", MESSAGE);
        VideoDownloads.viewerLeft(MESSAGE);
        waitOneSettle();
        PauseForTests.resume();

        PatchFamilyForTests.installed();
        streamed("missing.mp4", MESSAGE);
        VideoDownloads.viewerLeft(MESSAGE);
        waitOneSettle();
        assertTrue(Loader.cancelled.toString(), Loader.cancelled.isEmpty());
    }

    /** Telegram's streaming loader as the stubs see it: a document, named by its file, and a message. */
    static final class Stream {
        final String file;
        final Object message;

        Stream(String file, Object message) {
            this.file = file;
            this.message = message;
        }
    }

    @Implements(value = VideoDownloads.class, isInAndroidSdk = false)
    public static class Loader {
        static final Set<String> loading = new HashSet<>();
        static final Set<String> open = new HashSet<>();
        static final List<String> cancelled = new ArrayList<>();

        @Implementation protected static Object streamDocument(Object stream) { return ((Stream) stream).file; }
        @Implementation protected static Object streamParent(Object stream) { return ((Stream) stream).message; }
        @Implementation protected static int streamAccount(Object stream) { return 0; }
        @Implementation protected static String fileName(Object document) { return (String) document; }
        @Implementation protected static boolean loading(int account, String file) { return loading.contains(file); }
        @Implementation protected static boolean streaming(Object document) { return open.contains(document); }
        @Implementation protected static void cancel(int account, Object document) {
            cancelled.add((String) document);
            loading.remove(document);
        }
    }
}
