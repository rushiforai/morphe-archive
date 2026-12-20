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
import android.content.pm.ApplicationInfo;

/**
 * Which engine Writing Tools (Proofread and rewrite) runs on.
 *
 * Gboard has three: its own server, which works on any phone with internet, and two that run on the phone through
 * Google's AICore (Gemini Nano). An on-phone engine registers itself when its module starts and from then on
 * replaces the server one; on a phone without AICore it cannot bind and Writing Tools says it is unavailable. This
 * keeps the server engine unless the phone has a usable AICore, or always when the switch below is on.
 */
public final class GboardGenAi {
    private GboardGenAi() {
    }

    /** Switch: always use Gboard's server for Writing Tools, even where AICore is present. */
    public static final String SERVER = "gboard_wt_server";
    static final String AICORE = "com.google.android.aicore";
    private static volatile Boolean aicore;
    private static volatile boolean logged;

    /** True when Writing Tools should stay on Gboard's server. */
    static boolean server() {
        if (JigarSwitches.imo(SERVER, false)) return true;
        return !hasAiCore();
    }

    static boolean hasAiCore() {
        Boolean known = aicore;
        if (known != null) return known.booleanValue();
        boolean found = false;
        try {
            Context context = JigarLog.application();
            if (context != null) {
                ApplicationInfo info = context.getPackageManager().getApplicationInfo(AICORE, 0);
                found = info.enabled;
            }
        } catch (Throwable missing) {
            found = false;
        }
        aicore = Boolean.valueOf(found);
        return found;
    }

    /** Called when a Writing Tools engine registers: the engine to keep, or null for Gboard's server engine. */
    public static Object engine(Object engine) {
        return keep(engine) ? engine : null;
    }

    /** Whether an engine registering ({@code null} clears it) may replace the server engine. */
    public static boolean keep(Object engine) {
        try {
            if (engine == null || !JigarSwitches.imo("gboard_features", true)) return true;
            boolean server = server();
            if (!logged) {
                logged = true;
                JigarLog.debug("gboard writing tools engine: " + (server ? "server" : engine.getClass().getName())
                        + " (AICore " + (hasAiCore() ? "present" : "missing") + ")");
            }
            return !server;
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard Writing Tools engine check failed", error);
            return true;
        }
    }

    /** Called when an engine announces itself by number (1 is the server one): false skips the announcement. */
    public static boolean announce(int engine) {
        try {
            if (engine == 1 || !JigarSwitches.imo("gboard_features", true)) return true;
            return !server();
        } catch (Throwable error) {
            return true;
        }
    }
}
