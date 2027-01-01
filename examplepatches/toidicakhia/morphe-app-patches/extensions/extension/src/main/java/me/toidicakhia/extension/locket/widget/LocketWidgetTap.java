/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketUsernameLookup;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import org.json.JSONObject;

/** Routes taps on a widget photo through {@link LocketWidgetTapActivity} and sends the heart, also for History. */
public final class LocketWidgetTap {
    static final String EXTRA_MOMENT = "locket_moment_uid";
    static final String EXTRA_OPEN = "locket_open";
    static final String HEART = "\uD83D\uDC9B";
    private static final String TAG = "LocketWidgetTap";
    private static final int MAX_UID = 64;

    private LocketWidgetTap() {}

    /** Hook: {@code Lkug;->j}. Returns the stock intent for widgets that show no friend's photo. */
    public static PendingIntent wrap(Context context, Object presentation, PendingIntent open) {
        if (context == null || open == null) {
            return open;
        }
        try {
            LocketPreferences.init(context);
            if (!LocketSettings.WIDGET_DOUBLE_TAP.isActive()) {
                return open;
            }
            String moment = momentOf(presentation);
            if (moment == null) {
                return open;
            }
            Intent intent = new Intent(context, LocketWidgetTapActivity.class)
                    .setData(new Uri.Builder().scheme("locket-widget-tap").authority(context.getPackageName())
                            .appendPath(moment).build())
                    .putExtra(EXTRA_MOMENT, moment)
                    .putExtra(EXTRA_OPEN, open)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            return PendingIntent.getActivity(context, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "widget tap left unchanged", error);
            return open;
        }
    }

    /** Redraws the widgets so the switch takes effect without waiting for the next Locket. */
    public static void refresh(Context context) {
        LocketPreferences.flush(context);
        LocketCustomWidget.broadcastWidgetUpdate(context);
    }

    /** Lptg;: a = view model (its a is the Locket id), g = Rewind title when a Rewind is shown. */
    static String momentOf(Object presentation) throws ReflectiveOperationException {
        if (presentation == null || Reflect.field(presentation.getClass(), "g").get(presentation) != null) {
            return null;
        }
        Object view = Reflect.field(presentation.getClass(), "a").get(presentation);
        Object uid = view == null ? null : Reflect.field(view.getClass(), "a").get(view);
        return uid instanceof String && isMomentUid((String) uid) ? (String) uid : null;
    }

    public static boolean isMomentUid(String uid) {
        return uid != null && !uid.trim().isEmpty() && uid.length() <= MAX_UID;
    }

    /** The server only shows a reaction to an older Locket when it is flagged as coming from History. */
    static String heartBody(String moment, boolean fromHistory) throws org.json.JSONException {
        JSONObject data = new JSONObject()
                .put("moment_uid", moment).put("reaction", HEART).put("intensity", 1.0);
        if (fromHistory) {
            data.put("from_memory", true);
        }
        return new JSONObject().put("data", data).toString();
    }

    static boolean accepted(JSONObject response) {
        JSONObject result = response == null ? null : response.optJSONObject("result");
        return result != null && result.optInt("status", 200) == 200 && result.isNull("errors");
    }

    static void sendHeart(Context context, String moment) {
        sendHeart(context, moment, false);
    }

    public static void sendHeartFromHistory(Context context, String moment) {
        sendHeart(context, moment, true);
    }

    private static void sendHeart(Context context, String moment, boolean fromHistory) {
        Context app = context.getApplicationContext();
        new Thread(() -> {
            boolean sent = false;
            try {
                JSONObject response = LocketUsernameLookup.callFunction("reactToMoment", heartBody(moment, fromHistory));
                sent = accepted(response);
                if (!sent) {
                    LocketLogger.w(TAG, "reactToMoment was not accepted: " + response);
                }
            } catch (Throwable error) {
                LocketLogger.w(TAG, "reactToMoment failed", error);
            }
            String text = LocketStrings.t(sent ? "locket.widget_heart_sent" : "locket.widget_heart_failed");
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(app, text, Toast.LENGTH_SHORT).show());
        }, "locket-widget-heart").start();
    }
}
