/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import static app.jellyfinsta.extension.instagram.utils.IgStr.str;

import android.app.Activity;
import android.app.AlertDialog;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import app.jellyfinsta.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;
import app.jellyfinsta.extension.instagram.utils.InstaUtils;
import app.morphe.extension.shared.Logger;

public final class SettingsRestart {
    private static final Map<String, Object> originalValues = new HashMap<>();
    private static final Map<String, RestartPolicy> changedSettings = new HashMap<>();

    private SettingsRestart() {}

    public static void markChanged(String key, Object previousValue, Object newValue) {
        markChanged(key, SettingRegistry.restartPolicyFor(key), previousValue, newValue);
    }

    public static synchronized void markChanged(
            String key,
            RestartPolicy restartPolicy,
            Object previousValue,
            Object newValue
    ) {
        Objects.requireNonNull(restartPolicy);
        if (Objects.equals(previousValue, newValue)) {
            return;
        }
        if (!originalValues.containsKey(key)) {
            originalValues.put(key, previousValue instanceof Set
                    ? new HashSet<>((Set<?>) previousValue) : previousValue);
        }
        if (Objects.equals(originalValues.get(key), newValue)) {
            changedSettings.remove(key);
        } else {
            changedSettings.put(key, restartPolicy);
        }
        SharedPref.flush();
    }

    private static synchronized void clearPendingRestart() {
        originalValues.clear();
        changedSettings.clear();
    }

    public static boolean promptRestartIfPending(Activity activity) {
        synchronized (SettingsRestart.class) {
            if (activity == null || activity.isFinishing()
                    || !changedSettings.containsValue(RestartPolicy.REQUIRED)) {
                return false;
            }
        }
        try {
            new AlertDialog.Builder(InstagramPreferenceStyle.dialogContext(activity))
                    .setTitle(str("jellyfinsta_restart_app"))
                    .setPositiveButton(str("jellyfinsta_ok"), (dialog, which) -> {
                        clearPendingRestart();
                        InstaUtils.restartApp(activity);
                    })
                    .setNegativeButton(str("jellyfinsta_cancel"), (dialog, which) -> {
                        clearPendingRestart();
                        activity.finish();
                    })
                    .setOnCancelListener(dialog -> {
                        clearPendingRestart();
                        activity.finish();
                    })
                    .show();
            return true;
        } catch (Exception e) {
            Logger.printException(() -> "Failed to prompt restart", e);
            return false;
        }
    }
}
