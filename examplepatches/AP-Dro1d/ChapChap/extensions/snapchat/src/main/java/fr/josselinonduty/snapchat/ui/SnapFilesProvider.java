package fr.josselinonduty.snapchat.ui;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Minimal read-only content provider for the Photo Snap composer. Serves filtered JPEGs from
 * cacheDir/snaptweaks_share under content://fr.josselinonduty.snapchat.files/share/&lt;name&gt; so
 * Snapchat's own ACTION_SEND handler can read the stream with a URI grant (no MediaStore
 * permission/ownership ambiguity).
 */
public final class SnapFilesProvider extends ContentProvider {
    public static final String AUTHORITY = "fr.josselinonduty.snapchat.files";
    private static final String DIR = "snaptweaks_share";

    public static Uri uriFor(String name) {
        return Uri.parse("content://" + AUTHORITY + "/share/" + Uri.encode(name));
    }

    public static File dir(android.content.Context context) {
        File d = new File(context.getCacheDir(), DIR);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    private File resolve(Uri uri) throws FileNotFoundException {
        if (uri == null) throw new FileNotFoundException("uri null");
        String name = uri.getLastPathSegment();
        if (name == null || name.isEmpty()) throw new FileNotFoundException("missing name");
        File d = dir(getContext());
        File f = new File(d, name);
        try {
            if (!f.getCanonicalPath().startsWith(d.getCanonicalPath() + File.separator)) {
                throw new FileNotFoundException("outside share dir");
            }
        } catch (FileNotFoundException e) {
            throw e;
        } catch (Throwable t) {
            throw new FileNotFoundException(t.toString());
        }
        if (!f.exists()) throw new FileNotFoundException(name);
        return f;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = resolve(uri);
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return "image/jpeg";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File f = resolve(uri);
            String[] cols = (projection != null && projection.length > 0)
                    ? projection : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor cursor = new MatrixCursor(cols, 1);
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = f.getName();
                else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f.length();
                else row[i] = null;
            }
            cursor.addRow(row);
            return cursor;
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
