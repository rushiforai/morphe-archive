/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Compile-only declarations of OkHttp's public API (https://github.com/square/okhttp, Apache-2.0),
 * limited to the members Tumblr 47.4.1.100 keeps under their own names. Nothing here is packaged:
 * the extension runs against the OkHttp inside Tumblr.
 */
package okhttp3;

import java.util.List;

public final class MultipartBody extends RequestBody {
    @Override
    public MediaType contentType() {
        throw new UnsupportedOperationException("stub");
    }

    public String boundary() {
        throw new UnsupportedOperationException("stub");
    }

    public MediaType type() {
        throw new UnsupportedOperationException("stub");
    }

    public List<Part> parts() {
        throw new UnsupportedOperationException("stub");
    }

    public static final class Part {
        public Headers headers() {
            throw new UnsupportedOperationException("stub");
        }

        public RequestBody body() {
            throw new UnsupportedOperationException("stub");
        }
    }

    public static final class Builder {
        public Builder(String boundary) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder setType(MediaType type) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder addPart(Headers headers, RequestBody body) {
            throw new UnsupportedOperationException("stub");
        }

        public MultipartBody build() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
