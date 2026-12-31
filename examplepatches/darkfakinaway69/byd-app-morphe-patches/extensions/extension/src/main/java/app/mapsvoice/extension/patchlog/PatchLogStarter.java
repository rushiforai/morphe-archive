package app.mapsvoice.extension.patchlog;

import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.util.Log;

import app.mapsvoice.extension.StartsWithApp;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Added to the app's manifest by the "Patch log" patch. Android creates it when the app starts (before the app's own
 * start-up code), so recording begins early enough to catch start-up problems. It also gives
 * other apps the log file that Share made for them: only that, only to read, and only with the permission Share gives.
 */
public final class PatchLogStarter extends StartsWithApp {
    @Override
    protected void started() {
        try {
            if (getContext() != null) PatchLog.start(getContext());
        } catch (Throwable error) {
            Log.w(PatchLog.TAG, "start failed", error);
        }
    }

    static Uri uri(Context context, File shared) {
        return new Uri.Builder().scheme("content").authority(context.getPackageName() + ".mapsvoice.patchlog")
                .appendPath(shared.getName()).build();
    }

    private File shared(Uri uri) {
        String name = uri.getLastPathSegment();
        if (getContext() == null || name == null || uri.getPathSegments().size() != 1 || !name.matches("[\\w-]+\\.txt")) return null;
        File file = new File(PatchLog.shareDir(getContext()), name);
        return file.isFile() ? file : null;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = shared(uri);
        if (file == null || !"r".equals(mode)) throw new FileNotFoundException(uri + " " + mode);
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return shared(uri) == null ? null : "text/plain";
    }

    @Override
    public Cursor query(Uri uri, String[] columns, String where, String[] with, String order) {
        File file = shared(uri);
        if (file == null) return null;
        if (columns == null) columns = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor answer = new MatrixCursor(columns, 1);
        Object[] row = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) row[i] = file.getName();
            else if (OpenableColumns.SIZE.equals(columns[i])) row[i] = file.length();
        }
        answer.addRow(row);
        return answer;
    }
}
