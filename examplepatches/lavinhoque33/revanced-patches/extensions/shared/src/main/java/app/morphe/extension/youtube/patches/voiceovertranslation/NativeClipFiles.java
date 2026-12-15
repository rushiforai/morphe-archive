/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import java.io.File;
import java.io.IOException;

/** The System TTS clip files owned by the current playback process. */
final class NativeClipFiles {
    private static final String PREFIX = "vot_clip_";
    private static final String SUFFIX = ".wav";

    private final File directory;

    NativeClipFiles(File directory) {
        this.directory = directory;

        // A force-stop or crash bypasses playback cleanup. Sweep before creating any live clips.
        File[] abandoned = directory.listFiles((dir, name) -> name.startsWith(PREFIX) && name.endsWith(SUFFIX));
        if (abandoned == null) return;
        for (File file : abandoned) {
            if (file.isFile()) file.delete();
        }
    }

    File create() throws IOException {
        return File.createTempFile(PREFIX, SUFFIX, directory);
    }
}
