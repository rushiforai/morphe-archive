package app.template.extension.samsungkeyboard.controls;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.samsungkeyboard.ClipboardHistory;

/**
 * "Delete unpinned clips": removes clips that are not pinned and older than the chosen time, when the keyboard opens. It
 * goes through the keyboard's own clipboard provider, which also removes a clip's pictures. A clip stays when anything
 * about it is unclear.
 *
 * The ids and values must match the registry written by the patch (samsungkeyboard/features/ClipboardPatches.kt).
 */
@SuppressWarnings("unused")
public final class ClipExpiry {
    static final String PREFIX = "samsungkeyboard.clip_expiry_";
    static final int[] HOURS = {1, 24, 168, 720};

    private static final String[] IDS = new String[HOURS.length];

    static {
        for (int i = 0; i < HOURS.length; i++) IDS[i] = PREFIX + HOURS[i];
    }

    private static final long HOUR_MS = 60 * 60 * 1000L;

    /** Opening the keyboard again soon does not look again. */
    private static final long PAUSE_MS = 60 * 1000L;

    /** The pins are read again after this many deletions, so a clip pinned meanwhile stays. */
    private static final int BATCH = 25;

    private static final AtomicBoolean running = new AtomicBoolean();
    private static long lastRun;

    /** Patched into HoneyBoardService.onWindowShown, behind its return for a running restore. The main thread, so it only starts the work. */
    public static void opened(Context service) {
        try {
            int choice = chosen();
            if (choice < 0) return;
            long now = SystemClock.elapsedRealtime();
            if (lastRun != 0 && now - lastRun < PAUSE_MS || !running.compareAndSet(false, true)) return;
            lastRun = now;
            Context app = service.getApplicationContext();
            try {
                new Thread(() -> run(app, choice), "heval-clip-expiry").start();
            } catch (Throwable failure) {
                running.set(false);
                throw failure;
            }
        } catch (Throwable failure) {
            HevalSettings.reportFailure(PREFIX + HOURS[0], failure);
        }
    }

    private static void run(Context context, int choice) {
        try {
            clean(context.getContentResolver(), ClipboardHistory.uri(context), choice);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(IDS[choice], failure);
        } finally {
            running.set(false);
        }
    }

    private static void clean(ContentResolver resolver, Uri clips, int choice) {
        Set<Long> asked = new HashSet<>();
        while (chosen() == choice) {
            List<Long> old = expired(resolver, clips, HOURS[choice] * HOUR_MS);
            // The provider deletes in the background, so a clip can still be listed after it was asked for.
            old.removeAll(asked);
            if (old.isEmpty()) return;
            for (long id : old.subList(0, Math.min(BATCH, old.size()))) {
                asked.add(id);
                resolver.delete(clips.buildUpon().appendQueryParameter("clip_id", Long.toString(id)).build(), null, null);
            }
        }
    }

    private static List<Long> expired(ContentResolver resolver, Uri clips, long limit) {
        List<Long> ids = new ArrayList<>();
        try (Cursor rows = resolver.query(clips, null, null, null, null)) {
            if (rows == null) return ids;
            int id = rows.getColumnIndex("id"), time = rows.getColumnIndex("time_stamp"), pinned = rows.getColumnIndex("locked");
            if (id < 0 || time < 0 || pinned < 0) return ids;
            long now = System.currentTimeMillis();
            while (rows.moveToNext()) {
                if (isExpired(number(rows, time), number(rows, pinned), now, limit) && number(rows, id) != null) ids.add(rows.getLong(id));
            }
        }
        return ids;
    }

    /** The whole number in [column], or null when there is something else or nothing. */
    private static Long number(Cursor rows, int column) {
        return rows.getType(column) == Cursor.FIELD_TYPE_INTEGER ? rows.getLong(column) : null;
    }

    /**
     * Whether a clip may go: surely not pinned ([pinned] is 0) and surely older than [limit]. Without a time, with one in
     * the future or without a readable pin it stays.
     */
    static boolean isExpired(Long copied, Long pinned, long now, long limit) {
        if (copied == null || pinned == null || pinned != 0 || limit <= 0) return false;
        return copied > 0 && copied <= now && now - copied > limit;
    }

    /** The position of the time picked in Patch settings, or -1 for "Normal". */
    private static int chosen() {
        for (int i = 0; i < IDS.length; i++) if (HevalSettings.isEnabled(IDS[i])) return i;
        return -1;
    }

    private ClipExpiry() { }
}
