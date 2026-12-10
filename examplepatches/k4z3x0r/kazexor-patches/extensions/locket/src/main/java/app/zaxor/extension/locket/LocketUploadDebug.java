/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketUploadDebug.java
// Java / Android API 26+ / Diagnostic toast & logcat reporter for Firebase Storage uploads

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.util.Locale;

/**
 * Reports local photo/video file size right before {@code ReactNativeFirebaseStorageModule.putFile}
 * begins uploading, useful for verifying compression and passthrough behavior.
 */
@SuppressWarnings("unused")
public final class LocketUploadDebug {

    private static final String TAG = "ZaxorLocketUpload";
    private static volatile String lastUpload = "No uploads yet";

    private LocketUploadDebug() {
    }

    /** Invoked at entry of {@code ReactNativeFirebaseStorageModule.putFile(...)}. */
    public static void onPutFile(String appName, String storageUrl, String localPath) {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.UPLOAD_SIZE_DEBUG)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.UPLOAD_SIZE_DEBUG)) {
            return;
        }
        long size = sizeOf(localPath);
        String message = size >= 0
                ? LocketI18n.tr("Đang tải lên ", "Uploading ") + formatSize(size)
                : LocketI18n.tr("Đang tải tệp lên (không rõ dung lượng)", "Uploading file (size unavailable)");
        lastUpload = message;
        LocketPatchesLogger.info("Upload", message);

        Context context = LocketPatchesSettings.getAppContext();
        if (context == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(
                () -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        );
    }

    public static String getLastUpload() {
        return lastUpload;
    }

    private static long sizeOf(String path) {
        if (path == null || path.isEmpty()) {
            return -1;
        }
        try {
            Uri uri = path.startsWith("content://") || path.startsWith("file://")
                    ? Uri.parse(path)
                    : Uri.fromFile(new File(path));
            Context context = LocketPatchesSettings.getAppContext();
            if (context != null) {
                ContentResolver resolver = context.getContentResolver();
                try (Cursor cursor = resolver.query(
                        uri, new String[]{OpenableColumns.SIZE}, null, null, null)) {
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
                    File f = new File(filePath);
                    return f.isFile() ? f.length() : -1L;
                }
            }
        } catch (RuntimeException ignored) {
            // Fall through to plain file lookup below.
        }
        try {
            File f = new File(path);
            return f.isFile() ? f.length() : -1L;
        } catch (RuntimeException ignored) {
            return -1;
        }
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
