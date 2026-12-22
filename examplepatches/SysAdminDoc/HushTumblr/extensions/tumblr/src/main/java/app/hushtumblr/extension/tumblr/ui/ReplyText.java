/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import java.io.IOException;

import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Reads a reply's text for {@link BlogViewerPages} and {@link UploadSplitter} to rewrite. A reply
 * that's still encoded (the app asked for gzip itself) or bigger than {@link #MOST_BYTES} isn't
 * read at all, so it can go on to the app untouched and never fills the app's memory.
 */
final class ReplyText {
    /** The most a reply may hold to be read. A blog page or a post's reply is a small fraction of it. */
    static final long MOST_BYTES = 4L * 1024 * 1024;

    private ReplyText() {
    }

    /**
     * Whether a reply sent with [contentEncoding] and a declared [length] (-1 when it doesn't say)
     * may be read as text.
     */
    static boolean readable(String contentEncoding, long length) {
        String encoding = contentEncoding == null ? "" : contentEncoding.trim();
        return (encoding.isEmpty() || "identity".equalsIgnoreCase(encoding)) && length <= MOST_BYTES;
    }

    /**
     * [response]'s text, after which it's closed. Null when it may not be read: then nothing of it
     * was taken and it's still open, to go on as it is or be closed by the caller.
     */
    static String read(Response response) throws IOException {
        ResponseBody body = response.body();
        if (body == null) {
            response.close();
            return "";
        }
        if (!readable(response.header("Content-Encoding"), body.contentLength())) return null;
        try {
            // A peek leaves the reply's own bytes where they are, so a reply past the limit still goes on whole.
            ResponseBody peeked = response.peekBody(MOST_BYTES + 1);
            if (peeked.contentLength() > MOST_BYTES) return null;
            String text = peeked.string();
            response.close();
            return text;
        } catch (IOException | RuntimeException failure) {
            response.close();
            throw failure;
        }
    }
}
