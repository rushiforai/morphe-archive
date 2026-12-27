package dev.jason.gboardpatches.extension.vietextras;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;

/** Read-only access to one sticker at a time, through the grant that commitContent hands out. */
public final class GboardStickerProvider extends ContentProvider {
    private static final String PACK = "pack";

    static Uri uri(Context context, String name, StickerStore.Variant variant) {
        return new Uri.Builder()
                .scheme("content")
                .authority(context.getPackageName() + StickerStore.AUTHORITY_SUFFIX)
                .appendPath(variant.path)
                .appendPath(name)
                .build();
    }

    /** For one of the files in {@link VietBackup#shared}. */
    static Uri uri(Context context, File pack) {
        return new Uri.Builder()
                .scheme("content")
                .authority(context.getPackageName() + StickerStore.AUTHORITY_SUFFIX)
                .appendPath(PACK)
                .appendPath(pack.getName())
                .build();
    }

    private static boolean isPack(Uri uri) {
        List<String> segments = uri.getPathSegments();
        return segments.size() == 2 && PACK.equals(segments.get(0))
                && segments.get(1).matches("sticker-[0-9-]+\\.zip");
    }

    private static StickerStore.Variant variant(Uri uri) {
        List<String> segments = uri.getPathSegments();
        if (segments.size() != 2 || !StickerStore.isValidName(segments.get(1))) return null;
        return StickerStore.Variant.fromPath(segments.get(0));
    }

    private File file(Uri uri) {
        StickerStore.Variant variant = variant(uri);
        Context context = getContext();
        if (context != null && isPack(uri)) {
            File pack = new File(VietBackup.shared(context), uri.getPathSegments().get(1));
            return pack.isFile() ? pack : null;
        }
        if (variant == null || context == null) return null;
        File file = StickerStore.file(context, uri.getPathSegments().get(1), variant);
        return file.isFile() ? file : null;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        if (isPack(uri)) return VietBackup.MIME;
        StickerStore.Variant variant = variant(uri);
        return variant == null ? null : variant.mime;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = file(uri);
        if (file == null || !"r".equals(mode)) throw new FileNotFoundException(String.valueOf(uri));
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Cursor query(
            Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        File file = file(uri);
        if (file == null) return null;
        String[] columns = projection != null
                ? projection
                : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        Object[] row = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) row[i] = file.getName();
            else if (OpenableColumns.SIZE.equals(columns[i])) row[i] = file.length();
        }
        MatrixCursor cursor = new MatrixCursor(columns, 1);
        cursor.addRow(row);
        return cursor;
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
