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

import java.io.IOException;

public interface Interceptor {
    Response intercept(Chain chain) throws IOException;

    interface Chain {
        Request request();

        Response proceed(Request request) throws IOException;
    }
}
