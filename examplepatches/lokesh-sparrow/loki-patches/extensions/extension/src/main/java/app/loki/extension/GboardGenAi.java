/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.loki.extension;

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
        if (LokiSwitches.imo(SERVER, false)) return true;
        return !hasAiCore();
    }

    static boolean hasAiCore() {
        Boolean known = aicore;
        if (known != null) return known.booleanValue();
        boolean found = false;
        try {
            Context context = LokiLog.application();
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
            if (engine == null || !LokiSwitches.imo("gboard_features", true)) return true;
            boolean server = server();
            if (!logged) {
                logged = true;
                LokiLog.debug("gboard writing tools engine: " + (server ? "server" : engine.getClass().getName())
                        + " (AICore " + (hasAiCore() ? "present" : "missing") + ")");
            }
            return !server;
        } catch (Throwable error) {
            LokiLog.error(null, "Gboard Writing Tools engine check failed", error);
            return true;
        }
    }

    /**
     * Called when Gboard asks which engine is current: 1 none, 2 its server, 3 on the phone, 4 hybrid. With Writing
     * Tools on and no engine announced, Gboard answers "none", and Writing Tools then says it is unavailable. True
     * makes the answer the server engine.
     */
    public static boolean current() {
        try {
            return LokiSwitches.imo("gboard_features", true) && server();
        } catch (Throwable error) {
            return false;
        }
    }

    /** Called when an engine announces itself by number (see {@link #current}): false skips the announcement. */
    public static boolean announce(int engine) {
        try {
            if (engine <= 2 || !LokiSwitches.imo("gboard_features", true)) return true;
            return !server();
        } catch (Throwable error) {
            return true;
        }
    }
}
