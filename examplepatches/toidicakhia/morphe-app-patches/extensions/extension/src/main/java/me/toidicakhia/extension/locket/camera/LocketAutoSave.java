/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Handles auto save for Locket.

package me.toidicakhia.extension.locket.camera;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.Locale;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

public final class LocketAutoSave {

    private LocketAutoSave() {}

    public static void save(Path path) {
        try {
            if (path == null) {
                return;
            }
            File source = path.toFile();
            String name = source.getName();
            File parent = source.getParentFile();
            boolean mainUpload = name.contains("-main.")
                    || (parent != null
                            && "media".equals(parent.getName())
                            && !name.toLowerCase(Locale.US).contains("thumbnail"));
            if (!mainUpload || LocketStreakKeeper.isBlankFile(source)) {
                return;
            }
            Context context = LocketPreferences.getAppContext();
            if (context == null || !source.isFile()) {
                return;
            }
            Uri saved = saveToGallery(context, source);
            LocketLogger.d(
                    "LocketAutoSave",
                    "Saved sent moment " + name + " size=" + source.length()
                            + (saved != null ? " to " + saved : " (already present)"));
        } catch (Throwable error) {
            LocketLogger.e("LocketAutoSave", "Failed to auto-save sent moment", error);
        }
    }

    private static Uri saveToGallery(Context context, File source) throws Exception {
        String mimeType = mimeTypeFor(source.getName());
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, source.getName());
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/Locket");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri collection = mimeType.startsWith("video/")
                    ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            // 🐉 auto-save-74e012
            Uri uri = context.getContentResolver().insert(collection, values);
            if (uri == null) {
                throw new IOException("Could not create MediaStore entry");
            }
            try {
                try (OutputStream out = context.getContentResolver().openOutputStream(uri);
                        FileInputStream in = new FileInputStream(source)) {
                    if (out == null) {
                        throw new IOException("Could not open MediaStore output stream for " + uri);
                    }
                    copy(in, out);
                }
                ContentValues publish = new ContentValues();
                publish.put(MediaStore.MediaColumns.IS_PENDING, 0);
                if (context.getContentResolver().update(uri, publish, null, null) != 1) {
                    throw new IOException("MediaStore did not publish " + uri);
                }
            } catch (Exception copyError) {
                try {
                    context.getContentResolver().delete(uri, null, null);
                } catch (Throwable ignored) {
                }
                throw copyError;
            }
            return uri;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File target = new File(dir, source.getName());
        if (target.exists()) {
            return null;
        }
        try (FileOutputStream out = new FileOutputStream(target);
                FileInputStream in = new FileInputStream(source)) {
            copy(in, out);
        } catch (Exception copyError) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
            throw copyError;
        }
        return Uri.fromFile(target);
    }

    private static void copy(FileInputStream in, OutputStream out) throws Exception {
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        out.flush();
    }

    private static String mimeTypeFor(String name) {
        String lower = name.toLowerCase(Locale.US);
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".mp4")) {
            return "video/mp4";
        }
        return "image/jpeg";
    }
}
