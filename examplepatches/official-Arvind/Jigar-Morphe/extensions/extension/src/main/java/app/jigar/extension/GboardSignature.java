/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.jigar.extension;

import android.content.Context;

/**
 * "Is this Google's own Gboard?" answered on the phone.
 *
 * Gboard compares the digest of a package's certificate with three Google certificates that ship inside the app.
 * The patched build is signed with Jigar's key, so the answer is always no and every feature Google only turns on
 * for its own build stays off. This returns true when the question is about this app itself, and null for every
 * other package, which leaves Gboard's own comparison in charge there.
 */
public final class GboardSignature {
    private GboardSignature() {
    }

    public static Boolean trusted(Context context, String packageName) {
        try {
            if (context == null || packageName == null) return null;
            return context.getPackageName().equals(packageName) ? Boolean.TRUE : null;
        } catch (Throwable error) {
            return null;
        }
    }
}
