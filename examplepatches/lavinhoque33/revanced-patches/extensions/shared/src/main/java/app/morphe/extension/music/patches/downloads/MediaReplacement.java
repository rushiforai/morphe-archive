/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/** Rename media on the same filesystem. Android app storage need not allow hard links. */
final class MediaReplacement {
    private MediaReplacement() {}

    @FunctionalInterface interface Publish { void run() throws Exception; }

    static void publish(Publish action, File... targets) throws Exception {
        Map<File, File> backups = new LinkedHashMap<>();
        try {
            for (File target : targets) {
                File old = null;
                if (target.isFile()) {
                    old = new File(target.getPath() + ".previous");
                    Files.move(target.toPath(), old.toPath(), StandardCopyOption.ATOMIC_MOVE);
                }
                backups.put(target, old);
            }
            action.run();
        } catch (Exception failure) {
            for (var entry : backups.entrySet()) {
                File old = entry.getValue();
                try {
                    if (old == null) Files.deleteIfExists(entry.getKey().toPath());
                    else Files.move(old.toPath(), entry.getKey().toPath(), StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException rollback) {
                    failure.addSuppressed(rollback);
                }
            }
            throw failure;
        }
        for (File file : backups.values()) if (file != null) file.delete();
    }
}
