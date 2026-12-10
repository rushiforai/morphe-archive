/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Compile-only declarations of OkHttp's public API (https://github.com/square/okhttp, Apache-2.0),
 * limited to the members Tumblr 47.5.0.107 keeps under their own names. Nothing here is packaged:
 * the extension runs against the OkHttp inside Tumblr.
 */
package okhttp3;

public final class Request {
    public HttpUrl url() {
        throw new UnsupportedOperationException("stub");
    }

    public String method() {
        throw new UnsupportedOperationException("stub");
    }

    public String header(String name) {
        throw new UnsupportedOperationException("stub");
    }

    public RequestBody body() {
        throw new UnsupportedOperationException("stub");
    }

    public Builder newBuilder() {
        throw new UnsupportedOperationException("stub");
    }

    public static class Builder {
        public Builder url(HttpUrl url) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder removeHeader(String name) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder get() {
            throw new UnsupportedOperationException("stub");
        }

        public Builder method(String method, RequestBody body) {
            throw new UnsupportedOperationException("stub");
        }

        public Request build() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
