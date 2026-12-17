/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;

/** Accept only documents from external content providers selected in the system picker. */
public final class ExternalDocument {
    private ExternalDocument() {}

    public static boolean accepts(Context context, Uri uri) {
        if (context == null || uri == null || !"content".equals(uri.getScheme())) return false;
        String authority = uri.getAuthority();
        if (authority == null || authority.isEmpty() || authority.indexOf('@') >= 0
                || !authority.equals(uri.getEncodedAuthority())) return false;
        try {
            ProviderInfo provider = context.getPackageManager().resolveContentProvider(authority, 0);
            return provider != null && provider.applicationInfo != null
                    && provider.applicationInfo.uid != android.os.Process.myUid();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
