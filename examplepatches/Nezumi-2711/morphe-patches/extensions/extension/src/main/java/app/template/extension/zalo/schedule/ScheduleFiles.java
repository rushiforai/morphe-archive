package app.template.extension.zalo.schedule;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Private copies of what will be sent: the originals may be moved or deleted before the time comes. */
final class ScheduleFiles {
    private ScheduleFiles() { }

    /** Zalo's own limit for a file. */
    private static final long MAX_BYTES = 1024L * 1024 * 1024;
    /** Left free on the phone. */
    private static final long SPARE_BYTES = 200L * 1024 * 1024;

    /** A reason to show to the user. */
    static final class Refused extends IOException {
        final String vi;
        final String en;

        Refused(String vi, String en) {
            super(en);
            this.vi = vi;
            this.en = en;
        }
    }

    static String name(Context context, Uri uri) {
        try (Cursor row = context.getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) {
            if (row != null && row.moveToFirst() && row.getString(0) != null) return row.getString(0);
        } catch (RuntimeException unreadable) {
            // The provider does not say: use the address.
        }
        String last = uri.getLastPathSegment();
        return last == null ? "file" : last;
    }

    /**
     * Copies {@code source} (a path or a {@code content://} address) into {@code dir}. {@code name} null: a new name
     * with the right extension, {@code extension} when the type is unknown.
     */
    static File copy(Context context, String source, File dir, String name, String extension) throws IOException {
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("cannot create " + dir);
        boolean address = source.startsWith("content:");
        ContentResolver resolver = context.getContentResolver();
        if (name == null) {
            String type = address ? MimeTypeMap.getSingleton().getExtensionFromMimeType(resolver.getType(Uri.parse(source)))
                : source.substring(source.lastIndexOf('.') + 1);
            name = "media." + (type == null || type.isEmpty() || type.indexOf('/') >= 0 ? extension : type);
        }
        // The name comes from another app: it must not leave the folder.
        name = name.replace('/', '_');
        if (name.isEmpty() || name.equals(".") || name.equals("..")) name = "file";
        File copy = new File(dir, name);
        try (InputStream in = address ? resolver.openInputStream(Uri.parse(source)) : new FileInputStream(source);
                OutputStream out = new FileOutputStream(copy)) {
            if (in == null) throw new FileNotFoundException(source);
            byte[] buffer = new byte[256 * 1024];
            long total = 0;
            long free = dir.getUsableSpace() - SPARE_BYTES;
            for (int read; (read = in.read(buffer)) > 0; ) {
                total += read;
                if (total > MAX_BYTES) throw new Refused("Tệp lớn hơn 1 GB, không hẹn giờ được", "A file is over 1 GB and cannot be scheduled");
                if (total > free) throw new Refused("Máy không đủ dung lượng trống để hẹn giờ", "Not enough free space on this phone to schedule it");
                out.write(buffer, 0, read);
            }
        }
        return copy;
    }
}
