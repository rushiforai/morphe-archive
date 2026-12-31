/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Stop a video's download when you close it (#184). With auto-download off for videos, Telegram's
 * viewer streams a video, and the download behind the stream outlives the viewer. Telegram's close
 * stops only the message's own file, not the other qualities the player streamed, skips even that
 * once a button press marked the message for the Downloads list, and a stream still reading when
 * the viewer goes asks its loader for the file again.
 *
 * <p>Each stream the player opens is noted under its file name, with the message it plays. When
 * the viewer closes or moves to another item, the files streamed for the message it showed are
 * stopped once the player has let go of them, the way Telegram's own cancel does it, which keeps
 * the part already downloaded. A file someone asked to download, before the viewer opened or while
 * it showed, finishes: the download arrow, auto-download and the Downloads list all ask through
 * the one call the patch hears. So does a file that's done, and one another player still streams.
 * Off by default.
 */
public final class VideoDownloads {
    private VideoDownloads() {}

    /** How long the player gets to let go of its streams after the viewer moves on. */
    static final long SETTLE_MILLIS = 1000;
    /** How many times a file that's still streamed is looked at before it's left to Telegram. */
    static final int LOOKS = 5;
    private static final int STREAMED_KEPT = 32;
    private static final int ASKED_KEPT = 64;

    private static final Object LOCK = new Object();

    /** A file the player streamed, and the message it streamed it for. */
    private static final class Streamed {
        final int account;
        final Object document;
        Object message;
        /** Someone asked Telegram to download it. */
        boolean asked;
        /** The viewer moved away from its message. */
        boolean left;

        Streamed(int account, Object document, Object message, boolean asked) {
            this.account = account;
            this.document = document;
            this.message = message;
            this.asked = asked;
        }
    }

    /** By file name. Other players stream too, so only the newest are kept. */
    private static final Map<String, Streamed> STREAMED = new LinkedHashMap<String, Streamed>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Streamed> eldest) {
            return size() > STREAMED_KEPT;
        }
    };

    /** File names Telegram was asked to download, the newest last. */
    private static final Map<String, Boolean> ASKED = new LinkedHashMap<String, Boolean>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > ASKED_KEPT;
        }
    };

    static boolean active() {
        HookStatus.invoked(FamilyNames.KEEP_VIDEOS_MUTED);
        try {
            return Utils.settingsReady() && Settings.STOP_VIDEO_DOWNLOADS.get() && PatchFamily.Capability.STOP_VIDEO_DOWNLOADS.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video download switch", failure);
            return false;
        }
    }

    /** The player opened a stream. Telegram's streaming loader calls this once it has listed itself. */
    public static void streamOpened(Object stream) {
        if (!active()) return;
        try {
            Object document = streamDocument(stream);
            Object message = streamParent(stream);
            String file = document == null ? null : fileName(document);
            if (file == null || message == null) return;
            int account = streamAccount(stream);
            synchronized (LOCK) {
                Streamed seen = STREAMED.get(file);
                if (seen == null || seen.account != account) {
                    STREAMED.put(file, new Streamed(account, document, message, ASKED.containsKey(file)));
                } else {
                    // A seek opens the stream again, and so does going back to a video before it was stopped.
                    seen.message = message;
                    seen.left = false;
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video stream", failure);
        }
    }

    /**
     * Telegram was asked to download a document: its arrow, auto-download or the Downloads list.
     * Heard with the switch off too, so a download started before it was turned on still finishes.
     */
    public static void downloadAsked(Object document) {
        if (document == null) return;
        try {
            String file = fileName(document);
            if (file == null) return;
            synchronized (LOCK) {
                ASKED.put(file, Boolean.TRUE);
                Streamed seen = STREAMED.get(file);
                if (seen != null) seen.asked = true;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video download", failure);
        }
    }

    /** The viewer is closing, or moving to another item, away from this message. */
    public static void viewerLeft(Object message) {
        if (message == null || !active()) return;
        boolean streamed = false;
        synchronized (LOCK) {
            for (Streamed seen : STREAMED.values()) {
                if (seen.message == message) {
                    seen.left = true;
                    streamed = true;
                }
            }
        }
        if (streamed) later(message, 1);
    }

    private static void later(Object message, int look) {
        Utils.runOnMainThreadDelayed(() -> settle(message, look), SETTLE_MILLIS);
    }

    /** Stops what was streamed only for this message, once nothing reads it. */
    static void settle(Object message, int look) {
        try {
            boolean on = active();
            boolean again = false;
            List<Streamed> stop = new ArrayList<>();
            synchronized (LOCK) {
                Iterator<Map.Entry<String, Streamed>> entries = STREAMED.entrySet().iterator();
                while (entries.hasNext()) {
                    Map.Entry<String, Streamed> entry = entries.next();
                    Streamed seen = entry.getValue();
                    if (seen.message != message || !seen.left) continue;
                    if (!on || seen.asked || !loading(seen.account, entry.getKey())) {
                        entries.remove();
                    } else if (streaming(seen.document)) {
                        // Picture in picture, or a player slow to let go: looked at again, then left alone.
                        if (look < LOOKS) again = true;
                        else entries.remove();
                    } else {
                        entries.remove();
                        stop.add(seen);
                    }
                }
            }
            for (Streamed seen : stop) {
                cancel(seen.account, seen.document);
                HookStatus.counted(FamilyNames.KEEP_VIDEOS_MUTED, "video download stopped");
            }
            if (again) later(message, look + 1);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_VIDEOS_MUTED, "video download stop", failure);
        }
    }

    static void resetForTests() {
        synchronized (LOCK) {
            STREAMED.clear();
            ASKED.clear();
        }
    }

    // Stubs. The patch writes their bodies.

    /** The document a stream reads, the one Telegram made from its address. */
    public static Object streamDocument(Object stream) { return null; }

    /** What the stream was opened for: the message, in the viewer. */
    public static Object streamParent(Object stream) { return null; }

    /** The account whose loader the stream reads from. */
    public static int streamAccount(Object stream) { return 0; }

    /** The name Telegram's loader keeps a document's download under. */
    public static String fileName(Object document) { return null; }

    /** Whether the account's loader is downloading that file. */
    public static boolean loading(int account, String file) { return false; }

    /** Whether a stream of that document is open. */
    public static boolean streaming(Object document) { return false; }

    /** Telegram's own cancel, which keeps what's downloaded so far. */
    public static void cancel(int account, Object document) {}
}
