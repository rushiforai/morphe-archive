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

package app.linkedin.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

/**
 * Dark or light for the menu, when the app it runs in has its own theme setting instead of following the system.
 * MX Player paints its pages from {@code list.theme} in its preferences - Amoled Black, Dark, Light, or one of the
 * Classic skins it downloads - whatever the phone is set to, so the menu reads the same key.
 *
 * Only the choice is taken. The colours stay Jigar's own: pure black in the dark, as in every other app.
 */
final class HostPalette {

    private HostPalette() {
    }

    /** True for a dark page. Apps without a theme setting of their own, and MX on Adaptive, follow the system. */
    static boolean dark(Context context) {
        Boolean host = hostDark(context);
        if (host != null) return host;
        // The app's own screens, as last seen: its in-app theme choice, whatever the phone is set to.
        Boolean seen = app.jigar.extension.HostTheme.night;
        if (seen != null) return seen;
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static Boolean hostDark(Context context) {
        String pkg = context.getPackageName();
        if (!pkg.startsWith("com.mxtech.videoplayer")) return null;
        String theme;
        try {
            SharedPreferences preferences = context.getSharedPreferences(pkg + "_preferences", Context.MODE_PRIVATE);
            theme = preferences.getString("list.theme", null);
        } catch (Throwable error) {
            return null;
        }
        if (theme == null || theme.isEmpty()) return null;
        theme = theme.toLowerCase();
        if (theme.contains("adaptive")) return null;
        if (theme.contains("battery_saving") || theme.contains("amoled") || theme.contains("_dark")) return true;
        if (theme.contains("_light") || theme.contains("light") || theme.equals("white")) return false;
        return true;
    }
}
