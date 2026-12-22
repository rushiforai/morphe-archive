/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/**
 * Clears what a cache folder of short-lived files was left holding. A file there is deleted as soon
 * as it's done with, but a start that died partway, or a delete that failed, leaves one behind, and
 * Android never runs a JVM's exit hooks, so marking it for deletion at exit only kept its name in
 * memory. The next use of the folder sweeps out what's older than any use of it lasts.
 */
final class StaleCacheFiles {
    private StaleCacheFiles() {}

    /** How old a file has to be before a sweep takes it as left behind: longer than any save or share takes. */
    static final long AGE_MS = TimeUnit.HOURS.toMillis(1);

    /**
     * Deletes the files in [dir] last written {@link #AGE_MS} or more before [now], other than those
     * [keep] names. Worker threads only: it lists the folder. Returns how many went.
     */
    static int sweep(@Nullable File dir, long now, Predicate<String> keep) {
        if (dir == null) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        int gone = 0;
        for (File file : files) {
            if (!file.isFile() || keep.test(file.getName())) continue;
            long written = file.lastModified();
            // 0 when it went meanwhile or can't be read; a time ahead of now is a clock that moved.
            if (written == 0 || now - written < AGE_MS) continue;
            if (file.delete()) gone++;
        }
        return gone;
    }
}
