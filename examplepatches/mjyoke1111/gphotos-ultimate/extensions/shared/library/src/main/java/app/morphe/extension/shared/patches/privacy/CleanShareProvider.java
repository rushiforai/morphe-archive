package app.morphe.extension.shared.patches.privacy;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Non-exported read-only ContentProvider serving metadata-scrubbed JPEGs for outgoing shares.
 */
public final class CleanShareProvider extends ContentProvider {
    private static final String SUBDIR = "morphe_clean_share";
    private static final int MAX_CACHED_FILES = 32;
    private static final long MAX_AGE_MS = 24L * 60L * 60L * 1000L;

    public static String authority(@NonNull Context context) {
        return context.getPackageName() + ".morphe.cleanshare";
    }

    public static File getCacheDirectory(@NonNull Context context) {
        File dir = new File(context.getCacheDir(), SUBDIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File allocateCleanFile(@NonNull Context context) throws IOException {
        File dir = getCacheDirectory(context);
        pruneOldFiles(dir);
        String token = UUID.randomUUID().toString().replace("-", "");
        return new File(dir, "clean_" + token + ".jpg");
    }

    public static Uri uriForFile(@NonNull Context context, @NonNull File file) {
        return new Uri.Builder()
                .scheme("content")
                .authority(authority(context))
                .appendPath(file.getName())
                .build();
    }

    private static void pruneOldFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return;
        long cutoff = System.currentTimeMillis() - MAX_AGE_MS;
        for (File f : files) {
            if (f != null && f.isFile() && f.lastModified() < cutoff) {
                f.delete();
            }
        }
        files = dir.listFiles();
        if (files != null && files.length > MAX_CACHED_FILES) {
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            int toDelete = files.length - MAX_CACHED_FILES;
            for (int i = 0; i < toDelete; i++) {
                if (files[i] != null) files[i].delete();
            }
        }
    }

    @Nullable
    private File resolveSafeFile(@NonNull Uri uri) throws FileNotFoundException {
        Context ctx = getContext();
        if (ctx == null) throw new FileNotFoundException("Provider context unavailable");
        if (!authority(ctx).equals(uri.getAuthority())) {
            throw new FileNotFoundException("Invalid authority");
        }
        List<String> segments = uri.getPathSegments();
        if (segments == null || segments.size() != 1) {
            throw new FileNotFoundException("Invalid clean share path");
        }
        String name = segments.get(0);
        if (name == null || name.isEmpty() || name.contains("..") || name.contains("/")
                || name.contains("\\") || name.indexOf('\0') >= 0 || !name.endsWith(".jpg")) {
            throw new FileNotFoundException("Rejected clean share name");
        }
        try {
            File base = getCacheDirectory(ctx).getCanonicalFile();
            File target = new File(base, name).getCanonicalFile();
            File parent = target.getParentFile();
            if (parent == null || !base.equals(parent) || !target.isFile()) {
                throw new FileNotFoundException("Clean share file not found");
            }
            return target;
        } catch (FileNotFoundException fnf) {
            throw fnf;
        } catch (IOException ioe) {
            throw new FileNotFoundException("Failed resolving clean share file");
        }
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Nullable
    @Override
    public ParcelFileDescriptor openFile(@NonNull Uri uri, @NonNull String mode)
            throws FileNotFoundException {
        if (!"r".equals(mode)) {
            throw new SecurityException("CleanShareProvider is strictly read-only");
        }
        File target = resolveSafeFile(uri);
        return ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        try {
            File file = resolveSafeFile(uri);
            String[] cols = (projection != null && projection.length > 0)
                    ? projection
                    : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor cursor = new MatrixCursor(cols, 1);
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) {
                    row[i] = file.getName();
                } else if (OpenableColumns.SIZE.equals(cols[i])) {
                    row[i] = file.length();
                } else {
                    row[i] = null;
                }
            }
            cursor.addRow(row);
            return cursor;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "image/jpeg";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        throw new UnsupportedOperationException("Read-only");
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only");
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only");
    }
}
