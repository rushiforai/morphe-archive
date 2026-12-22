/*
 * Copyright (C) 2026 toidicakhia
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
// Handles upload debug for Locket.

package me.toidicakhia.extension.locket.debug;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.widget.Toast;
import java.io.File;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketUploadDebug {

    private static final String TAG = "LocketUpload";
    private static volatile String lastUpload = "No uploads yet";
    private static volatile Handler cachedMainHandler;

    private LocketUploadDebug() {}

    public static void onPutFile(Object storageRef, Uri uri) {
        try {
            if (uri == null || !LocketSettings.UPLOAD_DEBUG.isActive()) {
                return;
            }
            String storageUrl = storageRef == null ? "" : String.valueOf(storageRef);
            onPutFilePath(storageUrl, uri.toString());
        } catch (Throwable ignored) {
        }
    }

    private static void onPutFilePath(String storageUrl, String localPath) {
        try {
            if (!LocketSettings.UPLOAD_DEBUG.isActive()) {
                return;
            }
            long size = sizeOf(localPath);
            String toastMessage = formatToastMessageLocalized(size);
            lastUpload = formatLastUploadSummaryLocalized(size);
            LocketLogger.i(TAG, toastMessage + " -> " + storageUrl);

            Context context = LocketPreferences.getAppContext();
            if (context == null) {
                return;
            }
            Handler mainHandler = resolveMainHandler();
            if (mainHandler == null) {
                return;
            }
            mainHandler.post(() ->
                    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show());
        } catch (Throwable ignored) {
        }
    }

    public static String getLastUpload() {
        return lastUpload;
    }

    static String formatToastMessage(long sizeBytes) {
        return sizeBytes >= 0 ? "Uploading " + formatSize(sizeBytes) : "Uploading media";
    }

    static String formatToastMessageLocalized(long sizeBytes) {
        return sizeBytes >= 0
                ? LocketStrings.t("locket.uploading_s", formatSize(sizeBytes))
                : LocketStrings.t("locket.uploading_media");
    }

    static String formatLastUploadSummary(long sizeBytes) {
        return sizeBytes >= 0 ? formatSize(sizeBytes) : "Uploaded (size unavailable)";
    }

    static String formatLastUploadSummaryLocalized(long sizeBytes) {
        return sizeBytes >= 0
                ? formatSize(sizeBytes)
                : LocketStrings.t("locket.uploaded_size_unavailable");
    }

    public static String getLastUploadLocalized() {
        String current = lastUpload;
        if (current == null || current.isEmpty() || "No uploads yet".equals(current)) {
            return LocketStrings.t("locket.no_uploads_yet");
        }
        return current;
    }

    private static long sizeOf(String path) {
        // 🐉 upload-debug-fdc94b
        if (path == null || path.isEmpty()) {
            return -1;
        }
        try {
            Uri uri = path.startsWith("content://") || path.startsWith("file://")
                    ? Uri.parse(path)
                    : Uri.fromFile(new File(path));
            Context context = LocketPreferences.getAppContext();
            if (context != null && shouldQueryScheme(uri.getScheme())) {
                ContentResolver resolver = context.getContentResolver();
                try (Cursor cursor = resolver.query(uri, new String[] {OpenableColumns.SIZE}, null, null, null)) {
                    if (cursor != null && cursor.moveToFirst()) {
                        int index = cursor.getColumnIndex(OpenableColumns.SIZE);
                        if (index >= 0 && !cursor.isNull(index)) {
                            return cursor.getLong(index);
                        }
                    }
                }
            }
            if ("file".equals(uri.getScheme())) {
                String filePath = uri.getPath();
                if (filePath != null) {
                    return fileSizeOrUnknown(new File(filePath));
                }
            }
        } catch (RuntimeException ignored) {

        }
        try {
            return fileSizeOrUnknown(new File(path));
        } catch (RuntimeException ignored) {
            return -1;
        }
    }

    static boolean shouldQueryScheme(String scheme) {
        return "content".equals(scheme);
    }

    private static Handler resolveMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler handler = new Handler(main);
                cachedMainHandler = handler;
                return handler;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    static long fileSizeOrUnknown(File file) {
        if (file == null || !file.isFile()) {
            return -1L;
        }
        return file.length();
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }
}
