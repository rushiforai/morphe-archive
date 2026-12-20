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

    private GboardCalculatorLifecycleRuntime() {}

    public static void onInputViewStarted(Object receiver) {
        boolean enabled = GboardCalculatorSafety.booleanValue(
                () -> readEnabled(receiver) && !GboardCalculatorSafety.isSensitiveEditor(receiver), false);
        GboardCalculatorSafety.run(() -> GboardCalculatorRuntime.onInputViewStarted(receiver, enabled));
    }

    public static void onSelectionUpdated(Object receiver, View inputView, int selectionStart, int selectionEnd) {
        if (!GboardCalculatorRuntime.isActiveOrVisible()) return;
        GboardCalculatorSafety.run(() -> {
            if (GboardCalculatorSafety.isSensitiveEditor(receiver)) {
                GboardCalculatorRuntime.onSensitiveFieldDetected(inputView);
                return;
            }
            GboardCalculatorRuntime.onSelectionUpdated(receiver, inputView, selectionStart, selectionEnd);
        });
    }

    public static void onInputWindowHidden() { GboardCalculatorSafety.run(GboardCalculatorRuntime::onInputWindowHidden); }

    private static boolean readEnabled(Object receiver) {
        if (!(receiver instanceof Context context)) return false;
        SharedPreferences prefs = openPreferences(context);
        if (prefs == null || !prefs.contains(PREF_KEY_ENABLED)) return DEFAULT_ENABLED;
        try {
            return prefs.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        } catch (ClassCastException wrongType) {
            return GboardCalculatorSafety.booleanValue(() -> {
                String value = prefs.getString(PREF_KEY_ENABLED, null);
                return "true".equalsIgnoreCase(value) || (!"false".equalsIgnoreCase(value) && DEFAULT_ENABLED);
            }, DEFAULT_ENABLED);
        }
    }

    private static SharedPreferences openPreferences(Context context) {
        Context app = context.getApplicationContext();
        Context lookup = app != null ? app : context;
        try {
            return lookup.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return lookup.createDeviceProtectedStorageContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
