package dev.coloros17.gboard.extension.stickers;

import android.content.*;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
import java.util.ArrayList;
import java.util.regex.Pattern;

/** Only individual generated PNGs can be opened with a temporary URI grant. */
public final class StickerProvider extends ContentProvider {
    static final Pattern NAME = Pattern.compile("[0-9a-f]{32}\\.png");

    static File directory(Context context) {
        return new File(context.getNoBackupFilesDir(), "aqua-stickers");
    }

    static Uri uri(Context context, File file) {
        return new Uri.Builder().scheme("content").authority(context.getPackageName() + ".aqua.stickers")
                .appendPath(file.getName()).build();
    }

    private File resolve(Uri uri) {
        String name = uri.getLastPathSegment();
        if (name == null || !NAME.matcher(name).matches()) return null;
        File file = new File(directory(getContext()), name);
        return uri.equals(uri(getContext(), file)) && file.isFile() ? file : null;
    }

    @Override public boolean onCreate() { return true; }

    @Override public String getType(Uri uri) {
        return resolve(uri) == null ? null : "image/png";
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = resolve(uri);
        if (file == null || !"r".equals(mode)) throw new FileNotFoundException();
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public MatrixCursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        File file = resolve(uri);
        if (file == null) return null;
        if (projection == null) projection = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        ArrayList<String> columns = new ArrayList<>();
        ArrayList<Object> values = new ArrayList<>();
        for (String column : projection) {
            if (OpenableColumns.DISPLAY_NAME.equals(column)) values.add(file.getName());
            else if (OpenableColumns.SIZE.equals(column)) values.add(file.length());
            else continue;
            columns.add(column);
        }
        MatrixCursor result = new MatrixCursor(columns.toArray(new String[0]));
        result.addRow(values);
        return result;
    }

    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String s, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String s, String[] args) { throw new UnsupportedOperationException(); }
}
