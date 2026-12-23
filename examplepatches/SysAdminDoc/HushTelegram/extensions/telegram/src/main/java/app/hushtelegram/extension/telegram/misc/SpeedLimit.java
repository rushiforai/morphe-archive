/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * A cap on how fast files download, one for Wi-Fi and one for mobile data, for a shared or metered
 * line. Telegram has none of its own.
 *
 * <p>A download asks Telegram's servers for its next pieces in
 * {@code FileLoadOperation.startDownloadRequest}. The patch hands the number of pieces it's about to
 * ask for to {@link #pieces}, which lets through only what the limit has room for. Every piece books
 * the time its bytes take at the picked speed, on one clock all downloads share, and the next piece
 * goes out once that time has passed. A download that has to wait is started again by Telegram's own
 * timer, which does nothing for one that was paused or cancelled meanwhile.
 *
 * <p>A video, song or story that's being played is never held, and neither are small pictures such
 * as profile photos and stickers, or every chat would open grey. Their bytes still count, so big
 * downloads make room for them, by up to {@link #MOST_OWED} at a time.
 */
public final class SpeedLimit {
    private SpeedLimit() {}

    /** No cap, as Telegram ships. */
    public static final int NONE = 0;
    /** The speeds a person can pick, in KB a second. */
    public static final List<Integer> CHOICES =
            Collections.unmodifiableList(Arrays.asList(NONE, 64, 128, 256, 512, 1024, 2048, 5120, 10240));

    /** A file up to this size loads right away. Bigger ones wait their turn. */
    static final long SMALL = 64 * 1024;
    /** What a picture whose size Telegram doesn't know yet counts for: a profile photo, mostly. */
    static final long UNKNOWN = 16 * 1024;
    /** Below this many KB a second a download takes 128 KB pieces, so one piece isn't seconds of traffic. */
    static final int BIG_PIECES_FROM = 1024;
    /** Microseconds of unused time that carry over, so a timer that fires late doesn't lose speed. */
    static final long SLACK = 250_000;
    /** The most microseconds what's played and small pictures can push the next download back. */
    static final long MOST_OWED = 10_000_000;
    /** A waiting download looks again at least this often, in milliseconds, so a new limit or network counts soon. */
    static final long LOOK_AGAIN_MS = 1000;
    /** How long an answer about the network is good for, in milliseconds. */
    static final long NETWORK_MS = 2000;

    static final String HELD = "download held to the speed limit";

    /** What the runtime asks of a download, which tests answer themselves. */
    interface Downloads {
        int pieceSize(Object operation);
        long total(Object operation);
        long requested(Object operation);
        boolean played(Object operation);
        void later(Object operation, long milliseconds);
    }

    private static final Downloads TELEGRAM = new Downloads() {
        @Override public int pieceSize(Object operation) {
            return SpeedLimit.pieceSize(operation);
        }

        @Override public long total(Object operation) {
            return SpeedLimit.total(operation);
        }

        @Override public long requested(Object operation) {
            return SpeedLimit.requested(operation);
        }

        @Override public boolean played(Object operation) {
            List<?> readers = readers(operation);
            return readers != null && !readers.isEmpty();
        }

        @Override public void later(Object operation, long milliseconds) {
            SpeedLimit.later(operation, milliseconds);
        }
    };

    static Downloads downloads = TELEGRAM;

    /** When the next piece may go, in microseconds of {@link SystemClock#uptimeMillis}. Guarded by the class. */
    private static long next;
    private static long networkAt = -NETWORK_MS;
    private static boolean mobile;

    /**
     * Injected in startDownloadRequest, once it knows how many pieces it asks for next. Runs on
     * Telegram's download queue, for every piece of every download.
     *
     * @param operation the download, a FileLoadOperation
     * @param count how many pieces Telegram is about to ask for
     * @return how many of them may go now. Zero leaves the download waiting for its timer
     */
    public static int pieces(Object operation, int count) {
        HookStatus.invoked(FamilyNames.FASTER_DOWNLOADS);
        if (count <= 0) return count;
        try {
            int limit = limit();
            return limit == NONE ? count : allowed(operation, count, limit);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FASTER_DOWNLOADS, "speed limit", failure);
            return count;
        }
    }

    /** Whether the limit is low enough that a 512 KB piece would be a long burst, so downloads keep to 128 KB ones. */
    static boolean smallPieces() {
        int limit = limit();
        return limit != NONE && limit < BIG_PIECES_FROM;
    }

    private static int allowed(Object operation, int count, int limit) {
        int piece = downloads.pieceSize(operation);
        if (piece <= 0) return count;
        long total = downloads.total(operation);
        long left = total > 0 ? total - downloads.requested(operation) : UNKNOWN;
        // Everything is asked for already, and Telegram's loop stops at the end of the file.
        if (left <= 0) return count;
        if (total <= SMALL || downloads.played(operation)) {
            book(Math.min(left, (long) piece * count), limit);
            return count;
        }
        int sent = 0;
        long wait;
        synchronized (SpeedLimit.class) {
            long now = now();
            next = Math.max(next, now - SLACK);
            while (sent < count && left > 0 && next <= now) {
                long size = Math.min(piece, left);
                next += micros(size, limit);
                left -= size;
                sent++;
            }
            wait = next - now;
        }
        if (sent < count && left > 0) {
            HookStatus.counted(FamilyNames.FASTER_DOWNLOADS, HELD);
            downloads.later(operation, Math.max(1, Math.min(LOOK_AGAIN_MS, (wait + 999) / 1000)));
        }
        return sent;
    }

    /** Counts [bytes] that go out whatever the limit says. */
    private static synchronized void book(long bytes, int limit) {
        long now = now();
        next = Math.max(next, now - SLACK) + micros(bytes, limit);
        next = Math.min(next, now + MOST_OWED);
    }

    /** How long [bytes] take at [limit] KB a second. */
    private static long micros(long bytes, int limit) {
        return bytes * 1_000_000 / (limit * 1024L);
    }

    private static long now() {
        return SystemClock.uptimeMillis() * 1000;
    }

    /** The limit for the network in use, or none while paused or before settings load. */
    static int limit() {
        if (!Utils.settingsReady()) return NONE;
        int wifi = choice(Settings.DOWNLOAD_LIMIT_WIFI.get());
        int data = choice(Settings.DOWNLOAD_LIMIT_MOBILE.get());
        if (wifi == data) return wifi;
        return onMobileData() ? data : wifi;
    }

    /** A saved speed that isn't one of {@link #CHOICES}, from an old or hand-edited store, reads as none. */
    public static int choice(int saved) {
        return CHOICES.contains(saved) ? saved : NONE;
    }

    /** A speed's name: no limit, or the number in the unit people see on a download. */
    public static String label(int speed) {
        int choice = choice(speed);
        if (choice == NONE) return L10n.t("No limit");
        return choice < 1024 ? choice + " KB/s" : (choice / 1024) + " MB/s";
    }

    private static synchronized boolean onMobileData() {
        long now = SystemClock.uptimeMillis();
        if (now - networkAt >= NETWORK_MS || now < networkAt) {
            networkAt = now;
            mobile = mobileData(Utils.getContext());
        }
        return mobile;
    }

    /**
     * Whether the network in use is mobile data. A VPN names the network under it on most phones.
     * One that doesn't counts as mobile data when Android calls it metered.
     */
    static boolean mobileData(@Nullable Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager connectivity = context.getSystemService(ConnectivityManager.class);
            if (connectivity == null) return false;
            NetworkCapabilities network = connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());
            if (network == null) return false;
            if (network.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return false;
            if (network.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return true;
            return network.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && connectivity.isActiveNetworkMetered();
        } catch (RuntimeException failure) {
            Logger.printDebug(() -> "Speed limit: network unreadable: " + failure);
            return false;
        }
    }

    /** Forgets the clock and the network, for tests, where each starts with a new app. */
    static synchronized void forget() {
        next = 0;
        networkAt = -NETWORK_MS;
        mobile = false;
        downloads = TELEGRAM;
    }

    // Answered by Telegram's own FileLoadOperation once patched.

    /** The size of one piece. */
    public static int pieceSize(Object operation) {
        return 0;
    }

    /** The file's size, or 0 while Telegram doesn't know it. */
    public static long total(Object operation) {
        return 0;
    }

    /** How much of the file has been asked for. */
    public static long requested(Object operation) {
        return 0;
    }

    /** Who's playing the file while it loads. */
    @Nullable
    public static ArrayList<?> readers(Object operation) {
        return null;
    }

    /** Starts Telegram's timer for this download, which asks for its next pieces unless it was paused or cancelled. */
    public static void later(Object operation, long milliseconds) {}
}
