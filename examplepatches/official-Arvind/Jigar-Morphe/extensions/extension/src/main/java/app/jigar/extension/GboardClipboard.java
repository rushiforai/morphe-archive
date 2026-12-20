/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;

/**
 * Gboard: names the longer "keep clipboard history" choices Jigar adds to Gboard's slider. Gboard labels each choice
 * with its "N hours" text; 168, 720 and 876000 hours read better as 7 days, 30 days and Forever.
 */
public final class GboardClipboard {
    public static final long FOREVER = 876000L;

    /** How many recent (unpinned) clips the clipboard shows; Gboard shows 5. Picked on the Jigar Morphe screen. */
    public static final String COUNT = "gboard_clip_count";
    public static final int STOCK = 5;
    public static final int DEFAULT = 100;
    public static final int[] CHOICES = {5, 25, 50, 100, 250, 500, 1000};

    public static int count(Context context) {
        if (context == null) return DEFAULT;
        int count = JigarPrefs.store(context).getInt(COUNT, DEFAULT);
        return Math.max(1, Math.min(1000, count));
    }

    public static void setCount(Context context, int count) {
        JigarPrefs.store(context).edit().putInt(COUNT, count).apply();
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
            if (context == null || !JigarSwitches.imo(SENSITIVE, true)) return;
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
                    if (removed > 0) JigarLog.debug("gboard clipboard: removed " + removed + " copied passwords");
                } catch (Throwable error) {
                    JigarLog.error(null, "Gboard sensitive clip clean-up failed", error);
                }
            }, "jigar-clip-purge").start();
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard sensitive clip clean-up failed", error);
        }
    }

    /** Called by Gboard's clipboard list: how many separate copies to show (Gboard's own number is 5). */
    public static int recent() {
        try {
            return count(JigarLog.application());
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
