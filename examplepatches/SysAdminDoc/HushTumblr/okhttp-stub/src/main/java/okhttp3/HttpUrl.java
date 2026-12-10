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

public final class HttpUrl {
    public String host() {
        throw new UnsupportedOperationException("stub");
    }

    public String encodedPath() {
        throw new UnsupportedOperationException("stub");
    }

    public String encodedQuery() {
        throw new UnsupportedOperationException("stub");
    }

    public Builder newBuilder() {
        throw new UnsupportedOperationException("stub");
    }

    public static final class Builder {
        public Builder encodedPath(String encodedPath) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder encodedQuery(String encodedQuery) {
            throw new UnsupportedOperationException("stub");
        }

        public HttpUrl build() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
