/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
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
