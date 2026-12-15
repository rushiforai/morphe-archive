package org.videolan.libvlc;

import android.net.Uri;

import org.videolan.libvlc.interfaces.IMedia;

/** Stub of libVLC's Media. nativeGetMrl is native in libVLC. */
public class Media implements IMedia {
    private final Uri uri;

    public Media(Object libVlc, Uri uri) {
        this.uri = uri;
    }

    @Override
    public Uri getUri() {
        return uri;
    }

    private String nativeGetMrl() {
        return uri.toString();
    }
}
