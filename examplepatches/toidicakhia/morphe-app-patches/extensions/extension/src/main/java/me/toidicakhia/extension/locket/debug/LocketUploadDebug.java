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

/**
 * Diagnostic helper for Locket's Firebase Storage uploads. It reads the local
 * file size before the upload starts and reports it as a toast and a log line.
 */
@SuppressWarnings("unused")
public final class LocketUploadDebug {

    private static final String TAG = "LocketUpload";
    private static volatile String lastUpload = "No uploads yet";

    private LocketUploadDebug() {
    }

    /** Called from ReactNativeFirebaseStorageModule.putFile() (1.247.3). */
    public static void onPutFile(String appName, String storageUrl, String localPath) {
        onPutFilePath(storageUrl, localPath);
    }

    /** Called from Firebase Storage's putFile entry point (2.2.0). */
    public static void onPutFilePath(String storageUrl, String localPath) {
        if (!LocketSettings.isUploadDebugActive()) {
            return;
        }
        long size = sizeOf(localPath);
        String message = size >= 0
                ? "Uploading " + formatSize(size)
                : "Uploading file (size unavailable)";
        lastUpload = message;
        LocketLogger.i(TAG, message + " -> " + storageUrl);

        Context context = LocketSettings.getAppContext();
        if (context == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(
                () -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        );
    }

    /** Last upload line for the Locket Extra debug row. */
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
            Context context = LocketSettings.getAppContext();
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
                    return new File(filePath).length();
                }
            }
        } catch (RuntimeException ignored) {
            // Fall through to the plain file path below.
        }
        try {
            return new File(path).length();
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
