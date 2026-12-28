/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.app.Notification;
import android.content.Context;
import android.os.Bundle;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Enhances incoming Zalo call notifications with clean caller metadata and
 * wearable-compatible flags so smartwatches display caller identity reliably.
 */
public final class SmartwatchCallNotice {
    private static final String TAG = "SmartwatchCallNotice";

    private SmartwatchCallNotice() {}

    public static void enhanceIfCall(Notification notification) {
        if (notification == null) return;
        try {
            Context ctx = ZaxorPrefs.appContext();
            if (ctx == null || !ZaxorPrefs.bool(ctx, ZaxorPrefs.SMARTWATCH_CALL_NOTICE, true)) {
                return;
            }
            if (!isIncomingCallNotification(notification)) {
                return;
            }

            // Ensure high-visibility call category & clear title for watch notification listeners.
            notification.category = Notification.CATEGORY_CALL;
            notification.flags &= ~Notification.FLAG_LOCAL_ONLY;

            Bundle extras = notification.extras;
            if (extras != null) {
                CharSequence title = extras.getCharSequence(Notification.EXTRA_TITLE);
                CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT);
                if ((title == null || title.toString().trim().isEmpty()) && text != null) {
                    extras.putCharSequence(Notification.EXTRA_TITLE, text);
                }
            }
            Hits.smartwatchCallNotice();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.SMARTWATCH_CALL_NOTICE, TAG, "enhanceIfCall failed", failure);
        }
    }

    public static boolean isIncomingCallNotification(Notification notification) {
        if (Notification.CATEGORY_CALL.equals(notification.category)) return true;
        Bundle extras = notification.extras;
        if (extras != null) {
            String template = extras.getString(Notification.EXTRA_TEMPLATE);
            if (template != null && template.contains("CallStyle")) {
                return true;
            }
        }
        return false;
    }
}
