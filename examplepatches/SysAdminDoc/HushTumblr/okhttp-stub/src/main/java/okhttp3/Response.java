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

public final class Response implements Closeable {
    public int code() {
        throw new UnsupportedOperationException("stub");
    }

    public boolean isSuccessful() {
        throw new UnsupportedOperationException("stub");
    }

    public ResponseBody body() {
        throw new UnsupportedOperationException("stub");
    }

    public String header(String name) {
        throw new UnsupportedOperationException("stub");
    }

    public ResponseBody peekBody(long byteCount) throws IOException {
        throw new UnsupportedOperationException("stub");
    }

    public Builder newBuilder() {
        throw new UnsupportedOperationException("stub");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("stub");
    }

    public static class Builder {
        public Builder code(int code) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder message(String message) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder body(ResponseBody body) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder removeHeader(String name) {
            throw new UnsupportedOperationException("stub");
        }

        public Response build() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
