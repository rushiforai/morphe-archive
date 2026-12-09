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

public final class FormBody extends RequestBody {
    @Override
    public MediaType contentType() {
        throw new UnsupportedOperationException("stub");
    }

    public static final class Builder {
        public Builder() {
            throw new UnsupportedOperationException("stub");
        }

        public Builder add(String name, String value) {
            throw new UnsupportedOperationException("stub");
        }

        public FormBody build() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
