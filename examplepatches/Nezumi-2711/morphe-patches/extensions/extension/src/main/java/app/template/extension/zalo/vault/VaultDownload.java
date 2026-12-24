package app.template.extension.zalo.vault;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Puts a file into the phone's Downloads. */
final class VaultDownload {
    private VaultDownload() { }

    /** Returns the name it got: another one when that was taken. */
    static String save(Context context, File file, String name) throws IOException {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no download folder");
            File target = new File(folder, name);
            for (int copy = 1; target.exists(); copy++) target = new File(folder, copy + "-" + name);
            try (OutputStream out = new FileOutputStream(target)) {
                copy(file, out);
            }
            return target.getName();
        }
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("no download entry");
        boolean done = false;
        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) throw new IOException("no download stream");
            copy(file, out);
            done = true;
        } finally {
            if (!done) resolver.delete(uri, null, null);
        }
        values.clear();
        values.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(uri, values, null, null);
        try (Cursor cursor = resolver.query(uri, new String[] { MediaStore.MediaColumns.DISPLAY_NAME }, null, null, null)) {
            return cursor != null && cursor.moveToFirst() ? cursor.getString(0) : name;
        }
    }

    private static void copy(File file, OutputStream out) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        try (InputStream in = new FileInputStream(file)) {
            int count;
            while ((count = in.read(buffer)) >= 0) out.write(buffer, 0, count);
        }
    }
}
