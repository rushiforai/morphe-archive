package androidx.documentfile.provider;

import android.content.Context;
import android.net.Uri;

/**
 * The support library's handle on a file reached through the document provider, which Sync
 * already carries and uses for its own backups.
 *
 * <p>Compile only. Only the members used are declared.
 */
public abstract class DocumentFile {
    public static DocumentFile fromTreeUri(Context context, Uri uri) {
        throw new UnsupportedOperationException("Stub");
    }

    public abstract Uri getUri();

    public abstract String getName();

    public abstract boolean delete();

    public abstract DocumentFile[] listFiles();
}
