/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13
 * Modified by lavin33, 2026-12-04
 */

package com.lavin33.rvx.runtime;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

final class PendingVideoDelay {
    private static final String PREFS_NAME = "runtime_video_delay";
    private static final String KEY_DELAY_MS = "pending_delay_ms";

    private static PendingVideoDelay instance;

    private final SharedPreferences prefs;
    private Request pending;

    private PendingVideoDelay(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.contains(KEY_DELAY_MS)) {
            pending = new Request(prefs.getInt(KEY_DELAY_MS, 0));
        }
    }

    static synchronized PendingVideoDelay get(Context context) {
        if (instance == null) {
            instance = new PendingVideoDelay(context.getApplicationContext());
        }
        return instance;
    }

    synchronized boolean replace(int millis) {
        if (!prefs.edit().putInt(KEY_DELAY_MS, millis).commit()) {
            Log.e(RuntimeService.TAG, "Could not persist pending video delay");
            return false;
        }

        pending = new Request(millis);
        Log.i(RuntimeService.TAG, "Video delay persisted: " + millis + " ms");
        return true;
    }

    synchronized Request latest() {
        return pending;
    }

    synchronized void acknowledge(Request request) {
        // An older reply must not clear a newer broadcast, even when both requested the same delay.
        if (pending != request) return;

        if (prefs.edit().remove(KEY_DELAY_MS).commit()) {
            pending = null;
        } else {
            Log.e(RuntimeService.TAG, "Could not clear acknowledged video delay");
        }
    }

    static final class Request {
        final int millis;

        private Request(int millis) {
            this.millis = millis;
        }
    }
}
