/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Application;
import android.content.Context;
import android.os.Build;

/**
 * Runtime package-derived constants keeping renamed/cloned Messenger copies working without
 * hanging on boot or crossing provider/attachment authorities with stock Messenger.
 */
@SuppressWarnings("unused")
public final class MessengerCloneCompat {
    public static final String RUNTIME_PACKAGE = resolvePackageName();
    public static final String TAM_ATTACHMENT_AUTHORITY = RUNTIME_PACKAGE + ".tam-attachment";
    public static final String PUSH_DEDUP_AUTHORITY =
            RUNTIME_PACKAGE + ".ClientMessagePushDedupInfoProvider";
    public static final String PUSH_DEDUP_MUTE_URI =
            "content://" + PUSH_DEDUP_AUTHORITY + "/mutestatus";
    public static final String PUSH_DEDUP_FRIENDSHIP_URI =
            "content://" + PUSH_DEDUP_AUTHORITY + "/userfriendship";

    private MessengerCloneCompat() {}

    static String resolvePackageName() {
        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx != null) {
                String pkg = ctx.getPackageName();
                if (pkg != null && !pkg.isEmpty()) return pkg;
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> at = app.zaxor.aurora.AuroraReflectCache.findClass("android.app.ActivityThread");
            if (at == null) return null;
            Object pkgObj = at.getMethod("currentPackageName").invoke(null);
            if (pkgObj instanceof String) {
                String pkg = (String) pkgObj;
                if (!pkg.isEmpty()) return pkg;
            }
        } catch (Throwable ignored) {}
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                String proc = Application.getProcessName();
                if (proc != null && !proc.isEmpty() && !proc.startsWith(":")) {
                    int colon = proc.indexOf(':');
                    return colon > 0 ? proc.substring(0, colon) : proc;
                }
            } catch (Throwable ignored) {}
        }
        return "com.facebook.orca";
    }
}
