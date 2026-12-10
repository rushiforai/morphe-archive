/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Compile-only declarations of OkHttp's public API (https://github.com/square/okhttp, Apache-2.0),
 * limited to the members Tumblr 47.5.0.107 keeps under their own names. Nothing here is packaged:
 * the extension runs against the OkHttp inside Tumblr. writeTo isn't declared: its sink is Okio's
 * BufferedSink, which Tumblr renames, so the extension finds it by reflection.
 */
package okhttp3;

public abstract class RequestBody {
    public abstract MediaType contentType();

    public static RequestBody create(byte[] content, MediaType contentType) {
        throw new UnsupportedOperationException("stub");
    }
}
