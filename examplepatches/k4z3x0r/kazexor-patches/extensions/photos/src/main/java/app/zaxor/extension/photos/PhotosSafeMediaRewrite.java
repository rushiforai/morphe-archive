/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Guards for overwriting a user's original photo or video.
 *
 * <p>Opening a media item for writing empties it at once, so a write that stops half way (full disk,
 * I/O error) would destroy the only copy. Every overwrite therefore needs a complete backup first, and
 * the backup is deleted only when the item is whole again.</p>
 */
final class PhotosSafeMediaRewrite {

    interface Target {
        OutputStream open() throws IOException;
    }

    private PhotosSafeMediaRewrite() {
    }

    /** Reads the whole stream, or returns null when it is larger than {@code maxBytes} or breaks. Never truncates. */
    static byte[] readWhole(InputStream in, int maxBytes) {
        if (in == null) return null;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(Math.min(maxBytes, 65536));
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (n > maxBytes - total) return null;
                total += n;
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        } catch (IOException | RuntimeException | OutOfMemoryError unavailable) {
            return null;
        }
    }

    /**
     * Overwrites the target with {@code next}. On failure the target gets the bytes of {@code backup} back.
     * The backup file stays on disk only when that restore fails too.
     */
    static boolean replace(Target target, File next, File backup) {
        if (!backup.isFile() || backup.length() == 0L || next.length() == 0L) return false;
        OutputStream opened;
        try {
            opened = target.open();
        } catch (IOException | RuntimeException denied) {
            opened = null;
        }
        if (opened == null) {
            backup.delete();
            return false;
        }
        boolean replaced = copyAndClose(next, opened);
        boolean whole = replaced;
        if (!replaced) {
            try {
                whole = copyAndClose(backup, target.open());
            } catch (IOException | RuntimeException denied) {
                whole = false;
            }
        }
        if (whole) backup.delete();
        else PhotosLogger.warn("Original not restored, backup kept at " + backup.getPath(), null);
        return replaced;
    }

    private static boolean copyAndClose(File from, OutputStream to) {
        try (OutputStream out = to; InputStream in = new FileInputStream(from)) {
            if (out == null) return false;
            byte[] buf = new byte[128 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            out.flush();
        } catch (IOException | RuntimeException failed) {
            return false;
        }
        return true;
    }
}
