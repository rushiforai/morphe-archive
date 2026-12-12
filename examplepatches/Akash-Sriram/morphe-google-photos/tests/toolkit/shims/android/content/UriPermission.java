package android.content;

import android.net.Uri;

public final class UriPermission {
    private final Uri uri;
    private final boolean read;

    public UriPermission(Uri uri, boolean read) {
        this.uri = uri;
        this.read = read;
    }

    public Uri getUri() { return uri; }
    public boolean isReadPermission() { return read; }
}
