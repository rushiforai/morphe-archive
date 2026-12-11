package app.danielthemaniel.patches.defit.extension;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

/**
 * Backing logic for the "Auto Stop After Distance" DeFit patch.
 *
 * There is no enable toggle. A positive value in the km field arms auto-stop;
 * the value is read live via a TextWatcher that persists it on every edit, so a
 * target typed before OR during a session takes effect on the current session
 * immediately. enforce() is polled from the notification refresh and stops sync
 * the moment the tracked session distance reaches the target. notificationText()
 * renders the notification body as "x / y km" when a target is set.
 *
 * Everything is wrapped so a failure here can never crash DeFit.
 */
public final class DefitAutoStop {

    // Shared with Session Distance Notification: session_distance_m lives here.
    private static final String PREFS = "defit_patch_notification";
    private static final String KEY_DISTANCE_M = "session_distance_m";
    private static final String KEY_KM = "autostop_km";

    // Resource entry name created by the patch's layout half.
    private static final String KM_ID = "defit_autostop_km";

    // DeFit's own sync-status flag (same string name in 0.8.2a and 0.9.3),
    // stored in the app's default prefs file (its package name).
    private static final String SYNC_STATUS_KEY = "switch_sync";

    private static final String NOTIFICATION_SERVICE =
        "com.googlefit.tester.NotificationService";

    // One-shot "done" notification shown after auto-stop fires.
    private static final String DONE_CHANNEL_ID = "defit_autostop_done";
    private static final int DONE_NOTIFICATION_ID = 0xDEF17;

    private DefitAutoStop() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static int resId(Context ctx, String name, String type) {
        return ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
    }

    private static float parseKm(String s) {
        if (s == null) {
            return 0f;
        }
        s = s.trim();
        if (s.length() == 0) {
            return 0f;
        }
        try {
            float v = Float.parseFloat(s);
            return v > 0f ? v : 0f;
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    private static String formatKm(float km) {
        float r = Math.round(km * 100f) / 100f;
        if (r == Math.rint(r)) {
            return String.valueOf((int) r);
        }
        String s = String.format("%.2f", r);
        while (s.endsWith("0")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    /**
     * Called from onResume: restore the saved target into the field and attach a
     * one-time watcher that persists the field value live on every edit.
     */
    public static void setupField(Context ctx) {
        try {
            if (!(ctx instanceof Activity)) {
                return;
            }
            Activity activity = (Activity) ctx;
            int id = resId(ctx, KM_ID, "id");
            if (id == 0) {
                return;
            }
            View v = activity.findViewById(id);
            if (!(v instanceof EditText)) {
                return;
            }
            final EditText field = (EditText) v;

            // Restore the saved target only when the field is empty, so we never
            // clobber something the user is in the middle of editing.
            float saved = prefs(ctx).getFloat(KEY_KM, 0f);
            if (saved > 0f && field.getText().length() == 0) {
                field.setText(formatKm(saved));
            }

            // Attach the live watcher exactly once (the field is ours, so its
            // tag is free to use as an "attached" marker).
            if (field.getTag() == null) {
                final Context app = ctx.getApplicationContext();
                field.addTextChangedListener(new TextWatcher() {
                    public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

                    public void onTextChanged(CharSequence s, int a, int b, int c) {}

                    public void afterTextChanged(Editable e) {
                        try {
                            prefs(app).edit()
                                .putFloat(KEY_KM, parseKm(e.toString()))
                                .apply();
                        } catch (Throwable ignored) {
                        }
                    }
                });
                field.setTag(Boolean.TRUE);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Polled while syncing. If a target is set and the session distance has
     * reached it, turn sync off the same way the sync switch does, then show a
     * one-shot "walking x km done" notification.
     */
    public static void enforce(Context ctx) {
        try {
            SharedPreferences sp = prefs(ctx);
            float km = sp.getFloat(KEY_KM, 0f);
            if (km <= 0f) {
                return;
            }
            float meters = sp.getFloat(KEY_DISTANCE_M, 0f);
            if (meters < km * 1000f) {
                return;
            }

            int keyId = resId(ctx, SYNC_STATUS_KEY, "string");
            SharedPreferences appPrefs =
                ctx.getSharedPreferences(ctx.getPackageName(), Context.MODE_PRIVATE);

            // If sync is already off, this session has already been stopped --
            // don't stop or notify a second time (enforce can be polled again in
            // the brief window before the service actually dies).
            if (keyId != 0 && !appPrefs.getBoolean(ctx.getString(keyId), false)) {
                return;
            }

            // Flip DeFit's own sync flag off (alarm/worker gate on this), then
            // drop the foreground service, mirroring a manual switch-off.
            if (keyId != 0) {
                appPrefs.edit().putBoolean(ctx.getString(keyId), false).apply();
            }
            try {
                ctx.stopService(new Intent(ctx, Class.forName(NOTIFICATION_SERVICE)));
            } catch (Throwable ignored) {
            }

            showDoneNotification(ctx, meters / 1000f);
        } catch (Throwable ignored) {
        }
    }

    /** Posts a one-shot "Walking x km done" notification after auto-stop. */
    private static void showDoneNotification(Context ctx, float km) {
        try {
            NotificationManager nm = (NotificationManager)
                ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }

            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(
                    DONE_CHANNEL_ID,
                    "Auto-stop",
                    NotificationManager.IMPORTANCE_DEFAULT));
                builder = new Notification.Builder(ctx, DONE_CHANNEL_ID);
            } else {
                builder = new Notification.Builder(ctx);
            }

            builder.setContentTitle("DeFit")
                .setContentText("Walking " + formatKm(km) + " km done")
                .setSmallIcon(ctx.getApplicationInfo().icon)
                .setAutoCancel(true);

            nm.notify(DONE_NOTIFICATION_ID, builder.build());
        } catch (Throwable ignored) {
        }
    }

    /**
     * Notification body: "Session distance: x / y km" when a target is set,
     * otherwise "Session distance: x km". Side-effect-free.
     */
    public static String notificationText(Context ctx) {
        try {
            SharedPreferences sp = prefs(ctx);
            float km = sp.getFloat(KEY_DISTANCE_M, 0f) / 1000f;
            float target = sp.getFloat(KEY_KM, 0f);
            if (target > 0f) {
                return String.format("Session distance: %.2f / %s km", km, formatKm(target));
            }
            return String.format("Session distance: %.2f km", km);
        } catch (Throwable t) {
            return "Session distance";
        }
    }
}
