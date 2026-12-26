/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Compile-only declarations of OkHttp's public API (https://github.com/square/okhttp, Apache-2.0),
 * limited to the members Tumblr 47.7.0.108 keeps under their own names. Nothing here is packaged:
 * the extension runs against the OkHttp inside Tumblr.
 */
package okhttp3;

import java.io.Closeable;
import java.io.IOException;

public abstract class ResponseBody implements Closeable {
    public abstract MediaType contentType();

    public abstract long contentLength();

    public final String string() throws IOException {
        throw new UnsupportedOperationException("stub");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("stub");
    }

    public static ResponseBody create(String content, MediaType contentType) {
        throw new UnsupportedOperationException("stub");
    }
}
