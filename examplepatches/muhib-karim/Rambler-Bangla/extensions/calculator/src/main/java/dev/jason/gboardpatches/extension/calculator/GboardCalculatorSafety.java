package dev.jason.gboardpatches.extension.calculator;

import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Fail-closed execution and sensitive-field checks for calculator runtime boundaries. */
final class GboardCalculatorSafety {
    private static final String MANUAL_INCOGNITO_CLASS = "dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime";
    private static volatile boolean manualIncognitoLookupDone;
    private static volatile Method manualIncognitoPredicate;

    private GboardCalculatorSafety() {}

    static void run(Runnable action) {
        try { action.run(); } catch (Throwable ignored) {}
    }

    static boolean booleanValue(BooleanSupplier action, boolean fallback) {
        try { return action.getAsBoolean(); } catch (Throwable ignored) { return fallback; }
    }

    static boolean isSensitiveEditor(Object receiver) {
        try {
            return !(receiver instanceof InputMethodService s) || isSensitiveEditor(s.getCurrentInputEditorInfo());
        } catch (Throwable ignored) {
            return true;
        }
    }

    static boolean isSensitiveEditor(EditorInfo editorInfo) {
        return editorInfo == null || isSensitiveEditor(editorInfo.inputType, editorInfo.imeOptions) || isManualIncognitoActive();
    }

    private static boolean isManualIncognitoActive() {
        Method m = resolveManualIncognitoPredicate();
        if (m == null) return false;
        try {
            return Boolean.TRUE.equals(m.invoke(null, Boolean.FALSE));
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static Method resolveManualIncognitoPredicate() {
        if (manualIncognitoLookupDone) return manualIncognitoPredicate;
        Method resolved = null;
        try {
            resolved = Class.forName(MANUAL_INCOGNITO_CLASS).getMethod("applyIncognitoPredicate", boolean.class);
        } catch (Throwable ignored) {}
        manualIncognitoPredicate = resolved;
        manualIncognitoLookupDone = true;
        return resolved;
    }

    static boolean isSensitiveEditor(int inputType, int imeOptions) {
        if ((imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) return true;
        int cls = inputType & InputType.TYPE_MASK_CLASS, var = inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT) {
            return var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        return cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }
}
