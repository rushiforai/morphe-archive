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
import android.view.inputmethod.EditorInfo;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Gboard: incognito, the mode Gboard uses for a browser's private tab, put on text boxes the user chose: every
 * text box (Always incognito) or only those of the apps picked on the Jigar Morphe screen.
 */
public final class GboardIncognito {
    /** Read each time a text box opens, so the switch on the Jigar Morphe screen applies to the next one. */
    public static final String SWITCH = "gboard_incognito";
    /** Package names of the apps that always get incognito, whatever the switch above says. */
    public static final String APPS = "gboard_incognito_apps";

    private GboardIncognito() {}

    public static void apply(EditorInfo info) {
        try {
            if (info == null) return;
            if (!JigarSwitches.imo(SWITCH, false) && !chosen(info.packageName)) return;
            info.imeOptions |= EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard incognito failed", error);
        }
    }

    private static boolean chosen(String pkg) {
        if (pkg == null) return false;
        Context context = JigarLog.application();
        return context != null && apps(context).contains(pkg);
    }

    public static Set<String> apps(Context context) {
        Set<String> stored = JigarPrefs.store(context).getStringSet(APPS, null);
        return stored == null ? Collections.<String>emptySet() : new HashSet<String>(stored);
    }

    public static void setApps(Context context, Set<String> apps) {
        JigarPrefs.store(context).edit().putStringSet(APPS, new HashSet<String>(apps)).apply();
    }
}
