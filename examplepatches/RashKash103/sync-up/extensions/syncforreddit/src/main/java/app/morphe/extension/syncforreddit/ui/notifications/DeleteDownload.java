package app.morphe.extension.syncforreddit.ui.notifications;

import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;

import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;

import java.io.File;

import app.morphe.extension.shared.Logger;

/**
 * Stands in for Sync's {@code DeleteReceiver}, the Delete button on a finished download.
 *
 * <p>Sync deletes the saved file as a document whatever its address is. The address it is handed
 * is often the media library's, which is not a document, so nothing is deleted, and Sync says
 * "Deleted!" anyway because it never looks at the answer. This tries the ways that address can
 * really be deleted, and says whether it was.
 *
 * @noinspection unused
 */
public final class DeleteDownload {
    private DeleteDownload() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** From the first instruction of {@code DeleteReceiver.onReceive}. */
    public static void received(Context context, Intent intent) {
        boolean deleted = false;
        try {
            String address = intent.getStringExtra("uri");
            if (address != null) deleted = delete(context, Uri.parse(address));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "delete download: failed: " + ex);
        }
        try {
            int id = intent.getIntExtra("id", -1);
            NotificationManager notifications =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (deleted && notifications != null) notifications.cancel("final", id);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "delete download: could not take the notification away: " + ex);
        }
        gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(
                deleted ? "Deleted" : "Could not delete the file"));
    }

    private static boolean delete(Context context, Uri uri) {
        ContentResolver resolver = context.getContentResolver();
        if ("file".equals(uri.getScheme())) {
            String path = uri.getPath();
            return path != null && new File(path).delete();
        }
        if (DocumentsContract.isDocumentUri(context, uri)) {
            try {
                if (DocumentsContract.deleteDocument(resolver, uri)) return true;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "delete download: not as a document: " + ex);
            }
        }
        // Read the name before anything is deleted, in case it has to be found in a folder.
        String name = nameOf(resolver, uri);
        try {
            if (resolver.delete(uri, null, null) > 0) return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "delete download: not through the media library: " + ex);
        }
        // Sync writes into the folder the reader chose, which it keeps a grant for, and the
        // media library may refuse to delete a file it did not write itself.
        if (name != null) {
            for (UriPermission granted : resolver.getPersistedUriPermissions()) {
                if (!granted.isWritePermission()) continue;
                try {
                    DocumentFile folder = DocumentFile.fromTreeUri(context, granted.getUri());
                    if (folder == null) continue;
                    // findFile is not in the app; listFiles and getName are, through Sync's backup.
                    for (DocumentFile file : folder.listFiles()) {
                        if (name.equals(file.getName())) return file.delete();
                    }
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "delete download: not in a chosen folder: " + ex);
                }
            }
        }
        Logger.printInfo(() -> "delete download: nothing could delete " + uri.getScheme()
                + "://" + uri.getAuthority());
        return false;
    }

    @Nullable
    private static String nameOf(ContentResolver resolver, Uri uri) {
        try (Cursor cursor = resolver.query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "delete download: its name is not known: " + ex);
        }
        return uri.getLastPathSegment();
    }
}
