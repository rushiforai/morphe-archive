package app.template.extension.runna;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import app.template.extension.shared.settings.MorpheSettings;

/**
 * Expert-only helper that applies Morphe switch values from an intent's
 * extras. It exists so the switch combinations can be scripted from adb:
 *
 * <pre>
 * adb shell am start -n com.runbuddy.prod/com.runbuddyapp.MainActivity \
 *     --ez runna_pro_unlock false --ez runna_disable_sentry false
 * </pre>
 *
 * <p>Unlike a broadcast, an explicit activity start is never deferred by OEM
 * battery optimisers, which makes it reliable on every device.</p>
 */
public final class RunnaSwitchControl {
    private RunnaSwitchControl() {
    }

    /** Applies the switch values carried by the activity's launch intent. */
    public static void applyFromActivity(Activity activity) {
        if (activity == null) return;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return;
            applyExtras(activity, intent.getExtras());
        } catch (Throwable ignored) {
        }
    }

    /** Applies every {@code runna_*} boolean extra to the Morphe store. */
    public static void applyExtras(Context context, Bundle extras) {
        if (context == null || extras == null) return;
        try {
            MorpheSettings.init(context, RunnaSettings.definitions());
        } catch (Throwable failure) {
            android.util.Log.w("MorpheRunna", "switch control: init failed: " + failure);
            return;
        }
        for (String key : extras.keySet()) {
            if (!key.startsWith("runna_")) continue;
            Object value = extras.get(key);
            boolean flag = value instanceof Boolean
                    ? (Boolean) value
                    : Boolean.parseBoolean(String.valueOf(value));
            try {
                MorpheSettings.setBoolean(key, flag);
                android.util.Log.w("MorpheRunna", "switch control: set " + key + "=" + flag);
            } catch (Throwable failure) {
                // An unknown key must never abort the remaining switches.
                android.util.Log.w("MorpheRunna", "switch control: failed " + key + ": " + failure);
            }
        }
    }
}
