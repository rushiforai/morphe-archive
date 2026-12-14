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

/** Accepts only explicit, capability-authorized changes to YouTube video delay. */
public final class AutomationReceiver extends BroadcastReceiver {
    static final String EXTRA_TOKEN = "token";
    static final int MIN_DELAY_MS = -5000;
    static final int MAX_DELAY_MS = 5000;

    @Override
    @SuppressWarnings("deprecation") // Raw extra types are checked before use, with no exception text logged.
    public void onReceive(Context context, Intent intent) {
        if (!VideoDelayReceiver.isDelayBroadcast(intent)) return;

        final String token;
        final int millis;
        try {
            Bundle extras = intent.getExtras();
            if (extras == null || !(extras.get(EXTRA_TOKEN) instanceof String candidate)
                    || candidate.length() != AutomationCapability.TOKEN_LENGTH) return;

            token = candidate;
            millis = VideoDelayReceiver.parseDelay(extras);
        } catch (BadParcelableException | IllegalArgumentException malformed) {
            return;
        }
        if (millis < MIN_DELAY_MS || millis > MAX_DELAY_MS) return;

        VideoDelayReceiver.enqueueDelay(context, goAsync(), millis,
                application -> AutomationCapability.get(application).matches(token));
    }
}
