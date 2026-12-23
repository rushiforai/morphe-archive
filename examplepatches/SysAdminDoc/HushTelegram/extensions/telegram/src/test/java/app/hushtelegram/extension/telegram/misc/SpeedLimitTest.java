/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SpeedLimitTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int KB = 1024;
    private static final int PIECE = 128 * KB;
    private static final long BIG = 500L * 1024 * KB;

    /** A download the way Telegram keeps one: its piece size, what it has asked for and its one timer. */
    private static final class Download {
        final int piece;
        final long total;
        long requested;
        boolean played;
        /** Milliseconds until the timer runs, or -1 while there's none. */
        long timer = -1;
        int timers;

        Download(int piece, long total) {
            this.piece = piece;
            this.total = total;
        }

        /** What startDownloadRequest does: it drops the timer, asks for up to [count] pieces and says how many bytes that was. */
        long request(int count) {
            timer = -1;
            int allowed = SpeedLimit.pieces(this, count);
            long before = requested;
            for (int i = 0; i < allowed && (total <= 0 || requested < total); i++) {
                requested += total > 0 ? Math.min(piece, total - requested) : piece;
            }
            return requested - before;
        }
    }

    @Before public void reset() {
        restore();
        SpeedLimit.downloads = new SpeedLimit.Downloads() {
            @Override public int pieceSize(Object operation) { return ((Download) operation).piece; }
            @Override public long total(Object operation) { return ((Download) operation).total; }
            @Override public long requested(Object operation) { return ((Download) operation).requested; }
            @Override public boolean played(Object operation) { return ((Download) operation).played; }
            @Override public void later(Object operation, long milliseconds) {
                Download download = (Download) operation;
                assertEquals("a download has one timer", -1, download.timer);
                assertTrue("a wait of " + milliseconds, milliseconds >= 1 && milliseconds <= SpeedLimit.LOOK_AGAIN_MS);
                download.timer = milliseconds;
                download.timers++;
            }
        };
        ShadowSystemClock.advanceBy(Duration.ofSeconds(5));
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.DOWNLOAD_LIMIT_WIFI);
        Settings.DOWNLOAD_LIMIT_WIFI.resetToDefault();
        Settings.DOWNLOAD_LIMIT_MOBILE.resetToDefault();
        Settings.FASTER_DOWNLOADS.resetToDefault();
        SpeedLimit.forget();
        HookStatus.clear();
    }

    private static void limitTo(int speed) {
        Settings.DOWNLOAD_LIMIT_WIFI.save(speed);
        Settings.DOWNLOAD_LIMIT_MOBILE.save(speed);
    }

    /** Runs [downloads] for [seconds] on a line that answers a piece at once, and says how many bytes they asked for. */
    private static long run(int seconds, List<Download> downloads) {
        long bytes = 0;
        for (Download download : downloads) bytes += download.request(4);
        for (int step = 0; step < seconds * 100; step++) {
            ShadowSystemClock.advanceBy(Duration.ofMillis(10));
            for (Download download : downloads) {
                if (download.timer < 0) {
                    bytes += download.request(4);
                } else if ((download.timer -= 10) <= 0) {
                    bytes += download.request(4);
                }
            }
        }
        return bytes;
    }

    @Test public void withNoLimitEveryPieceGoesOut() {
        assertEquals(SpeedLimit.NONE, (int) Settings.DOWNLOAD_LIMIT_WIFI.get());
        assertEquals(SpeedLimit.NONE, (int) Settings.DOWNLOAD_LIMIT_MOBILE.get());
        Download download = new Download(PIECE, BIG);
        for (int i = 0; i < 50; i++) assertEquals(4L * PIECE, download.request(4));
        assertEquals(0, download.timers);
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.FASTER_DOWNLOADS));
    }

    @Test public void downloadsTogetherKeepToTheSpeedAndUseAllOfIt() {
        for (int speed : SpeedLimit.CHOICES) {
            if (speed == SpeedLimit.NONE) continue;
            limitTo(speed);
            int piece = speed < SpeedLimit.BIG_PIECES_FROM ? PIECE : 4 * PIECE;
            List<Download> three = Arrays.asList(new Download(piece, BIG), new Download(piece, BIG), new Download(piece, BIG));
            long most = speed * 1024L * 20;
            long bytes = run(20, three);
            // The first piece goes out at once, and a quarter second of unused time may carry over.
            assertTrue(speed + " KB/s asked for " + bytes, bytes <= most + piece + speed * 1024L / 4);
            assertTrue(speed + " KB/s only asked for " + bytes, bytes >= most * 9 / 10);
            ShadowSystemClock.advanceBy(Duration.ofSeconds(30));
        }
    }

    @Test public void aHeldDownloadWaitsForItsTimerAndLooksAgainWithinASecond() {
        limitTo(64);
        Download download = new Download(PIECE, BIG);
        assertEquals("the first piece goes out", PIECE, download.request(4));
        assertEquals(SpeedLimit.LOOK_AGAIN_MS, download.timer);
        ShadowSystemClock.advanceBy(Duration.ofMillis(1000));
        assertEquals("128 KB at 64 KB/s is two seconds", 0, download.request(4));
        assertTrue(download.timer > 0);
        // A quarter second of slack was there at the start.
        ShadowSystemClock.advanceBy(Duration.ofMillis(1000));
        assertEquals(PIECE, download.request(4));
    }

    @Test public void turningTheLimitOffLetsEverythingGoAtOnce() {
        limitTo(64);
        Download download = new Download(PIECE, BIG);
        download.request(4);
        assertEquals(0, download.request(4));
        limitTo(SpeedLimit.NONE);
        assertEquals(4L * PIECE, download.request(4));
        assertEquals(-1, download.timer);
    }

    @Test public void whatsPlayedAndSmallPicturesNeverWaitButCount() {
        limitTo(256);
        Download file = new Download(PIECE, BIG);
        Download video = new Download(PIECE, BIG);
        video.played = true;
        assertEquals(PIECE, file.request(1));
        for (int i = 0; i < 6; i++) assertEquals(4L * PIECE, video.request(4));
        assertEquals("small pictures go out", 30L * KB, new Download(PIECE, 30L * KB).request(1));
        assertEquals("a picture of unknown size goes out", PIECE, new Download(PIECE, 0).request(1));
        assertEquals("nothing waits for a timer of its own", 0, video.timers);
        // The file makes room for the 3 MB the video took, but never for longer than ten seconds.
        assertEquals(0, file.request(1));
        ShadowSystemClock.advanceBy(Duration.ofSeconds(9));
        assertEquals(0, file.request(1));
        ShadowSystemClock.advanceBy(Duration.ofMillis(1100));
        assertEquals(PIECE, file.request(1));
    }

    @Test public void theEndOfAFileCountsForWhatItIs() {
        limitTo(128);
        long tail = 32L * KB;
        Download download = new Download(PIECE, PIECE + tail);
        download.requested = PIECE;
        assertEquals("the last 32 KB", tail, download.request(4));
        assertEquals("nothing is left to wait for", -1, download.timer);
        // Telegram's own loop finds the end of the file, so its count stays.
        assertEquals(4, SpeedLimit.pieces(download, 4));
        Download next = new Download(PIECE, BIG);
        ShadowSystemClock.advanceBy(Duration.ofMillis(260));
        assertEquals("32 KB at 128 KB/s is a quarter second", PIECE, next.request(1));
    }

    @Test public void eachNetworkKeepsItsOwnLimit() {
        Settings.DOWNLOAD_LIMIT_WIFI.save(5120);
        Settings.DOWNLOAD_LIMIT_MOBILE.save(256);
        on(NetworkCapabilities.TRANSPORT_WIFI);
        assertEquals(5120, SpeedLimit.limit());
        on(NetworkCapabilities.TRANSPORT_CELLULAR);
        assertEquals("the last answer about the network holds for a moment", 5120, SpeedLimit.limit());
        ShadowSystemClock.advanceBy(Duration.ofMillis(SpeedLimit.NETWORK_MS));
        assertEquals(256, SpeedLimit.limit());
        // A VPN on a phone names what it runs over.
        on(NetworkCapabilities.TRANSPORT_VPN, NetworkCapabilities.TRANSPORT_WIFI);
        ShadowSystemClock.advanceBy(Duration.ofMillis(SpeedLimit.NETWORK_MS));
        assertEquals(5120, SpeedLimit.limit());
        on(NetworkCapabilities.TRANSPORT_ETHERNET);
        ShadowSystemClock.advanceBy(Duration.ofMillis(SpeedLimit.NETWORK_MS));
        assertEquals(5120, SpeedLimit.limit());
        // Only mobile data is limited, so a file on Wi-Fi goes at full speed.
        Settings.DOWNLOAD_LIMIT_WIFI.save(SpeedLimit.NONE);
        Download download = new Download(PIECE, BIG);
        for (int i = 0; i < 10; i++) assertEquals(4L * PIECE, download.request(4));
        assertFalse(SpeedLimit.mobileData(null));
    }

    private static void on(int... transports) {
        ConnectivityManager connectivity = RuntimeEnvironment.getApplication().getSystemService(ConnectivityManager.class);
        NetworkCapabilities network = ShadowNetworkCapabilities.newInstance();
        for (int transport : transports) shadowOf(network).addTransportType(transport);
        Network active = connectivity.getActiveNetwork();
        assertNotNull(active);
        shadowOf(connectivity).setNetworkCapabilities(active, network);
    }

    @Test public void aLowLimitKeepsDownloadsOnSmallPieces() {
        Settings.FASTER_DOWNLOADS.save(true);
        limitTo(512);
        assertTrue(SpeedLimit.smallPieces());
        assertFalse(DownloadSpeed.fast(false));
        assertFalse("the server's own flag waits too", DownloadSpeed.fast(true));
        limitTo(1024);
        assertFalse(SpeedLimit.smallPieces());
        assertTrue(DownloadSpeed.fast(false));
        limitTo(SpeedLimit.NONE);
        assertTrue(DownloadSpeed.fast(false));
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSettingLeavesTelegramAlone() {
        limitTo(64);
        Download download = new Download(PIECE, BIG);
        download.request(4);
        assertEquals(0, download.request(4));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 4L * PIECE, download.request(4));
            assertFalse(reason.name(), SpeedLimit.smallPieces());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(4L * PIECE, download.request(4)));
        SettingReadsForTests.breakReads(Settings.DOWNLOAD_LIMIT_WIFI);
        assertEquals(4L * PIECE, download.request(4));
        assertTrue("the server's flag still counts", DownloadSpeed.fast(true));
        assertFalse(HookStatus.missing(FamilyNames.FASTER_DOWNLOADS).isEmpty());
    }

    @Test public void onlyTheOfferedSpeedsCountAndEachHasAName() {
        limitTo(100);
        assertEquals("a speed nobody can pick", SpeedLimit.NONE, SpeedLimit.limit());
        List<String> names = new ArrayList<>();
        for (int speed : SpeedLimit.CHOICES) names.add(SpeedLimit.label(speed));
        assertEquals(Arrays.asList("No limit", "64 KB/s", "128 KB/s", "256 KB/s", "512 KB/s", "1 MB/s", "2 MB/s", "5 MB/s", "10 MB/s"), names);
        assertEquals("No limit", SpeedLimit.label(100));
    }
}
