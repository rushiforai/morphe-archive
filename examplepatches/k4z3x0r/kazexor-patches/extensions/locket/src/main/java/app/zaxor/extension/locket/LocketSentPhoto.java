/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Keeps a gallery copy of an outgoing photo. Android 10 and newer only, so no storage permission. */
final class LocketSentPhoto {
    private static final long MAX_BYTES = 20L * 1024 * 1024;

    private LocketSentPhoto() {}

    static void keep(Context context, File file) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        // Read now: the app may delete its temporary file as soon as the upload finishes.
        save(context, read(file));
    }

    static boolean canSave(byte[] bytes) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && mime(bytes) != null;
    }

    static void save(Context context, byte[] bytes) {
        if (context == null || !canSave(bytes)) return;
        ContentResolver resolver = context.getContentResolver();
        new Thread(() -> write(resolver, bytes), "kx-sent-photo").start();
    }

    static byte[] read(File file) {
        if (file == null || !file.isFile()) return null;
        long length = file.length();
        if (length <= 0 || length > MAX_BYTES) return null;
        byte[] bytes = new byte[(int) length];
        try (InputStream in = new FileInputStream(file)) {
            for (int at = 0; at < bytes.length; ) {
                int count = in.read(bytes, at, bytes.length - at);
                if (count < 0) return null;
                at += count;
            }
        } catch (IOException | SecurityException unreadable) {
            return null;
        }
        return mime(bytes) == null ? null : bytes;
    }

    static String mime(byte[] b) {
        if (b == null) return null;
        if (b.length > 3 && b[0] == (byte) 0xFF && b[1] == (byte) 0xD8 && b[2] == (byte) 0xFF) return "image/jpeg";
        if (b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "image/webp";
        return null;
    }

    private static void write(ContentResolver resolver, byte[] bytes) {
        String mime = mime(bytes);
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME,
                "Locket_" + System.currentTimeMillis() + (mime.endsWith("jpeg") ? ".jpg" : ".webp"));
        values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/Locket");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = null;
        try {
            uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return;
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) throw new IOException("No output stream");
                out.write(bytes);
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
        } catch (IOException | RuntimeException failed) {
            // Never leave a half-written entry, and never disturb the upload.
            if (uri != null) resolver.delete(uri, null, null);
        }
    }
}
