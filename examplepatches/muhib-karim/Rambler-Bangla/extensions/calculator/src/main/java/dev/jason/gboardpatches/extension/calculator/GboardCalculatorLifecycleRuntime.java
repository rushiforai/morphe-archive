package dev.jason.gboardpatches.extension.calculator;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

/** Patched-APK adapter between lifecycle delegates, preferences, and portable runtime. */
public final class GboardCalculatorLifecycleRuntime {
    // Kept local so the feature-scoped RVE never links against shared settings classes.
    private static final String PREF_FILE = "gboard_patches_settings";
    private static final String PREF_KEY_ENABLED = "pref_simple_calculator_enabled";
    private static final boolean DEFAULT_ENABLED = false;

    private GboardCalculatorLifecycleRuntime() {
    }

    public static void onInputViewStarted(Object receiver) {
        boolean enabled = GboardCalculatorSafety.booleanValue(
                () -> readEnabled(receiver) && !GboardCalculatorSafety.isSensitiveEditor(receiver),
                false);
        GboardCalculatorSafety.run(() -> GboardCalculatorRuntime.onInputViewStarted(
                receiver, enabled));
    }

    public static void onSelectionUpdated(Object receiver, View inputView,
            int selectionStart, int selectionEnd) {
        if (!GboardCalculatorRuntime.isActiveOrVisible()) {
            return;
        }
        GboardCalculatorSafety.run(() -> {
            if (GboardCalculatorSafety.isSensitiveEditor(receiver)) {
                GboardCalculatorRuntime.onSensitiveFieldDetected(inputView);
                return;
            }
            GboardCalculatorRuntime.onSelectionUpdated(
                    receiver, inputView, selectionStart, selectionEnd);
        });
    }

    public static void onInputWindowHidden() {
        GboardCalculatorSafety.run(GboardCalculatorRuntime::onInputWindowHidden);
    }

    private static boolean readEnabled(Object receiver) {
        if (!(receiver instanceof Context context)) {
            return false;
        }
        SharedPreferences preferences = openPreferences(context);
        if (preferences == null) {
            return DEFAULT_ENABLED;
        }
        if (!preferences.contains(PREF_KEY_ENABLED)) {
            return DEFAULT_ENABLED;
        }
        try {
            return preferences.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        } catch (ClassCastException wrongType) {
            return GboardCalculatorSafety.booleanValue(() -> {
                String value = preferences.getString(PREF_KEY_ENABLED, null);
                if ("true".equalsIgnoreCase(value)) {
                    return true;
                }
                if ("false".equalsIgnoreCase(value)) {
                    return false;
                }
                return DEFAULT_ENABLED;
            }, DEFAULT_ENABLED);
        }
    }

    private static SharedPreferences openPreferences(Context context) {
        Context applicationContext = context.getApplicationContext();
        Context lookupContext = applicationContext != null ? applicationContext : context;
        try {
            return lookupContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return lookupContext.createDeviceProtectedStorageContext()
                        .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
