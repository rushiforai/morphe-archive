package android.content;

import android.net.Uri;

public final class UriPermission {
    private final Uri uri;
    private final boolean readPerm;
    private final boolean writePerm;

    public UriPermission(Uri uri, boolean readPerm, boolean writePerm) {
        this.uri = uri;
        this.readPerm = readPerm;
        this.writePerm = writePerm;
    }

    public Uri getUri() { return uri; }
    public boolean isReadPermission() { return readPerm; }
    public boolean isWritePermission() { return writePerm; }
}
