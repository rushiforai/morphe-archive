/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;

import java.util.List;

/**
 * Gboard: names the longer "keep clipboard history" choices Loki adds to Gboard's slider. Gboard labels each choice
 * with its "N hours" text; 168, 720 and 876000 hours read better as 7 days, 30 days and Forever.
 */
public final class GboardClipboard {
    public static final long FOREVER = 876000L;

    /** How many recent (unpinned) clips the clipboard shows; Gboard shows 5. Picked on the Loki Patches screen. */
    public static final String COUNT = "gboard_clip_count";
    public static final int STOCK = 5;
    public static final int DEFAULT = 100;
    public static final int[] CHOICES = {5, 25, 50, 100, 250, 500};

    public static int count(Context context) {
        if (context == null) return DEFAULT;
        int count = LokiPrefs.store(context).getInt(COUNT, DEFAULT);
        return Math.max(1, Math.min(500, count));
    }

    public static void setCount(Context context, int count) {
        LokiPrefs.store(context).edit().putInt(COUNT, count).apply();
    }

    public static String countLabel(int count) {
        return count == STOCK ? "5 (Gboard's own)" : count + " clips";
    }

    /** Switch: copied passwords (clips Android marks sensitive) go after 1 hour, whatever the keep setting says. */
    public static final String SENSITIVE = "gboard_clip_sensitive_1h";
    static final long SENSITIVE_MS = 60L * 60L * 1000L;
    private static volatile long lastPurge;

    /**
     * Called each time Gboard works out how long to keep clips, which it does when it lists or cleans the
     * clipboard. Deletes unpinned clips that Android marked sensitive (a password or code copied from a password
     * manager or bank app) once they are an hour old. Runs off Gboard's thread, at most once a minute.
     */
    public static void purgeSensitive(final Context context) {
        try {
            if (context == null || !LokiSwitches.imo(SENSITIVE, true)) return;
            long now = System.currentTimeMillis();
            if (now - lastPurge < 60_000L) return;
            lastPurge = now;
            final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            new Thread(() -> {
                try {
                    Uri clips = new Uri.Builder().scheme("content")
                            .authority(app.getPackageName() + ".clipboard_content").appendPath("clips").build();
                    int removed = app.getContentResolver().delete(clips,
                            "sensitive = 1 AND (item_type & 1) = 0 AND timestamp < ?",
                            new String[] {Long.toString(System.currentTimeMillis() - SENSITIVE_MS)});
                    if (removed > 0) LokiLog.debug("gboard clipboard: removed " + removed + " copied passwords");
                } catch (Throwable error) {
                    LokiLog.error(null, "Gboard sensitive clip clean-up failed", error);
                }
            }, "loki-clip-purge").start();
        } catch (Throwable error) {
            LokiLog.error(null, "Gboard sensitive clip clean-up failed", error);
        }
    }

    /** Switch: a copied text is saved as one clip, without extra clips for the numbers, links and dates in it. */
    public static final String WHOLE = "gboard_clip_whole";

    /**
     * Called with the clips Gboard is about to save for one copy: the full text first, then each number, link, date
     * or address it found inside. Keeps the full text. The paste suggestions above the keyboard were filled before
     * this, so a code or link can still be pasted from there.
     */
    public static List<?> whole(List<?> clips) {
        return clips == null || clips.size() < 2 || !LokiSwitches.imo(WHOLE, true) ? clips : clips.subList(0, 1);
    }

    /** The clipboard screen asks for the pieces of a clip it saves itself; null is Gboard's own "nothing found". */
    public static Object pieces(Object found) {
        return LokiSwitches.imo(WHOLE, true) ? null : found;
    }

    /** Called by Gboard's clipboard list: how many separate copies to show (Gboard's own number is 5). */
    public static int recent() {
        try {
            return count(LokiLog.application());
        } catch (Throwable error) {
            return STOCK;
        }
    }

    /** Called by Gboard's clipboard list with the pinned clips shown: room left for recent clips (Gboard: 100 - pinned). */
    public static int room(int pinned) {
        int recent = recent();
        return recent == STOCK ? 100 - pinned : recent;
    }

    private GboardClipboard() {}

    public static String label(Resources resources, int id, int hours, Object[] args) {
        if (hours == 168) return "7 days";
        if (hours == 720) return "30 days";
        if (hours >= FOREVER) return "Forever";
        return resources.getQuantityString(id, hours, args);
    }
}
