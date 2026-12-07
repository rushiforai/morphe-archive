package app.zaxor.extension.messenger;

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
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Non-exported ContentProvider serving temporary camera captures from app cache to the system camera app.
 */
public final class MessengerCameraProvider extends ContentProvider {
    private static final Pattern SAFE_CAPTURE_NAME =
            Pattern.compile("^(IMG|VID)_[0-9]{8}_[0-9]{6}(_[0-9]+)?\\.(jpg|mp4)$");

    @Override
    public boolean onCreate() {
        return true;
    }

    private File resolveFile(Uri uri) throws FileNotFoundException {
        Context ctx = getContext();
        if (ctx == null || uri == null) throw new FileNotFoundException("No context");
        List<String> segments = uri.getPathSegments();
        if (segments == null || segments.size() != 1) {
            throw new FileNotFoundException("Invalid path segments");
        }
        String seg = segments.get(0);
        if (seg == null || !SAFE_CAPTURE_NAME.matcher(seg).matches()) {
            throw new FileNotFoundException("Invalid capture filename");
        }
        File dir = new File(ctx.getCacheDir(), "zaxor_camera");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File candidate = new File(dir, seg);
        try {
            String dirCanon = dir.getCanonicalPath();
            String fileCanon = candidate.getCanonicalPath();
            if (!fileCanon.startsWith(dirCanon + File.separator)) {
                throw new FileNotFoundException("Path escapes capture directory");
            }
        } catch (IOException e) {
            throw new FileNotFoundException("Canonical path check failed");
        }
        return candidate;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = resolveFile(uri);
        int bits = ParcelFileDescriptor.parseMode(mode != null && !mode.isEmpty() ? mode : "r");
        return ParcelFileDescriptor.open(f, bits);
    }

    @Override
    public Cursor query(Uri uri, String[] proj, String sel, String[] selArgs, String sort) {
        try {
            File f = resolveFile(uri);
            String[] cols = proj != null ? proj : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor mc = new MatrixCursor(cols, 1);
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = f.getName();
                else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f.length();
            }
            mc.addRow(row);
            return mc;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public String getType(Uri uri) {
        String seg = uri != null ? uri.getLastPathSegment() : null;
        return seg != null && seg.endsWith(".mp4") ? "video/mp4" : "image/jpeg";
    }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
