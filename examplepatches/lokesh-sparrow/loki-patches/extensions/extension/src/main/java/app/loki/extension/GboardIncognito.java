/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.view.inputmethod.EditorInfo;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Gboard: incognito, the mode Gboard uses for a browser's private tab, put on text boxes the user chose: every
 * text box (Always incognito) or only those of the apps picked on the Loki Patches screen.
 */
public final class GboardIncognito {
    /** Read each time a text box opens, so the switch on the Loki Patches screen applies to the next one. */
    public static final String SWITCH = "gboard_incognito";
    /** Package names of the apps that always get incognito, whatever the switch above says. */
    public static final String APPS = "gboard_incognito_apps";

    private GboardIncognito() {}

    public static void apply(EditorInfo info) {
        try {
            if (info == null) return;
            if (!LokiSwitches.imo(SWITCH, false) && !chosen(info.packageName)) return;
            info.imeOptions |= EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        } catch (Throwable error) {
            LokiLog.error(null, "Gboard incognito failed", error);
        }
    }

    private static boolean chosen(String pkg) {
        if (pkg == null) return false;
        Context context = LokiLog.application();
        return context != null && apps(context).contains(pkg);
    }

    public static Set<String> apps(Context context) {
        Set<String> stored = LokiPrefs.store(context).getStringSet(APPS, null);
        return stored == null ? Collections.<String>emptySet() : new HashSet<String>(stored);
    }

    public static void setApps(Context context, Set<String> apps) {
        LokiPrefs.store(context).edit().putStringSet(APPS, new HashSet<String>(apps)).apply();
    }
}
