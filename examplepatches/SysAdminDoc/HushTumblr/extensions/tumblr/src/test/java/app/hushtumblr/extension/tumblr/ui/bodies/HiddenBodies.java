/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui.bodies;

import app.hushtumblr.extension.tumblr.ui.UploadSplitTest;

/** Bodies the way OkHttp makes them from bytes: an anonymous class in another package than the reader. */
public final class HiddenBodies {
    private HiddenBodies() {
    }

    public static Object of(byte[] bytes) {
        return new Object() {
            @SuppressWarnings("unused")
            public void writeTo(UploadSplitTest.Sink sink) {
                sink.a(bytes, 0, bytes.length);
            }
        };
    }

    /** A byte string of a class that isn't public, handing out its bytes through a public method. */
    public static Object byteString(byte[] bytes) {
        return new Object() {
            @SuppressWarnings("unused")
            public byte[] copy() {
                return bytes.clone();
            }
        };
    }
}
