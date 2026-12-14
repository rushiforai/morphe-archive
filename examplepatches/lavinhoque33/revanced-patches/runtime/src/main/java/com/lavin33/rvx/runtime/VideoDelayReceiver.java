/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13
 * Modified by lavin33, 2026-12-04
 */

package com.lavin33.rvx.runtime;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BadParcelableException;
import android.os.Bundle;
import android.util.Log;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

/** Explicit, DUMP-protected shell automation entry point. */
public final class VideoDelayReceiver extends BroadcastReceiver {
    static final String ACTION_SET_VIDEO_DELAY = "app.morphe.extension.youtube.SET_VIDEO_DELAY";
    static final String EXTRA_DELAY_MS = "delay_ms";

    // Serialize authorization and pending writes with token rotation and revocation.
    static final Executor STORAGE = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!isDelayBroadcast(intent)) return;

        final int millis;
        try {
            millis = parseDelay(intent.getExtras());
        } catch (BadParcelableException | NumberFormatException e) {
            Log.w(RuntimeService.TAG, "Video delay broadcast rejected: expected an integer delay_ms");
            return;
        }

        enqueueDelay(context, goAsync(), millis, application -> true);
    }

    static boolean isDelayBroadcast(Intent intent) {
        return intent.getComponent() != null && ACTION_SET_VIDEO_DELAY.equals(intent.getAction());
    }

    static void enqueueDelay(Context context, PendingResult result, int millis, Predicate<Context> authorized) {
        Context application = context.getApplicationContext();
        STORAGE.execute(() -> {
            try {
                if (authorized.test(application) && PendingVideoDelay.get(application).replace(millis)) {
                    RuntimeService.deliverPendingVideoDelay();
                }
            } finally {
                result.finish();
            }
        });
    }

    @SuppressWarnings("deprecation") // Bundle.get distinguishes the supported extra types with one lookup.
    static int parseDelay(Bundle extras) {
        Object value = extras == null ? null : extras.get(EXTRA_DELAY_MS);
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof String) return Integer.parseInt(((String) value).trim());
        throw new NumberFormatException();
    }
}
