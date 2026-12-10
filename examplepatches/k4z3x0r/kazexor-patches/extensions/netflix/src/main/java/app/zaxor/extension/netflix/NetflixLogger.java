/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixLogger.java
package app.zaxor.extension.netflix;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

public final class NetflixLogger {

    private static final String TAG = "ZaxorNetflix";
    private static final int MAX_ENTRIES = 160;
    private static final ArrayDeque<String> RING = new ArrayDeque<>(MAX_ENTRIES);

    private NetflixLogger() {
    }

    public static void info(String msg) {
        append("I", msg);
        try {
            Log.i(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    public static void warn(String msg) {
        append("W", msg);
        try {
            Log.w(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    public static void error(String msg, Throwable t) {
        String full = t == null ? msg : msg + " (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")";
        append("E", full);
        try {
            Log.e(TAG, full, t);
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void append(String level, String msg) {
        String ts = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
        if (RING.size() >= MAX_ENTRIES) {
            RING.removeFirst();
        }
        RING.addLast(ts + " [" + level + "] " + (msg == null ? "" : msg));
    }

    public static synchronized String dump() {
        if (RING.isEmpty()) {
            return "(empty)";
        }
        StringBuilder sb = new StringBuilder();
        for (String line : RING) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    public static synchronized void clear() {
        RING.clear();
    }
}
