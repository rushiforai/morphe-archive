package dev.jason.gboardpatches.extension.calculator;

import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Fail-closed execution and sensitive-field checks for calculator runtime boundaries. */
final class GboardCalculatorSafety {
    private static final String MANUAL_INCOGNITO_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime";
    private static final String MANUAL_INCOGNITO_PREDICATE_METHOD =
            "applyIncognitoPredicate";
    private static volatile boolean manualIncognitoLookupDone;
    private static volatile Method manualIncognitoPredicate;

    private GboardCalculatorSafety() {
    }

    static void run(Runnable action) {
        try {
            action.run();
        } catch (Throwable ignored) {
            // Calculator callbacks must never escape into Gboard.
        }
    }

    static boolean booleanValue(BooleanSupplier action, boolean fallback) {
        try {
            return action.getAsBoolean();
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    /** Fail-closed check: returns true when receiver is not an IME or editor is sensitive/unknown. */
    static boolean isSensitiveEditor(Object receiver) {
        try {
            if (!(receiver instanceof InputMethodService service)) {
                return true;
            }
            return isSensitiveEditor(service.getCurrentInputEditorInfo());
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Fail-closed check: null EditorInfo, incognito, or password/PIN fields are sensitive. */
    static boolean isSensitiveEditor(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return true;
        }
        if (isSensitiveEditor(editorInfo.inputType, editorInfo.imeOptions)) {
            return true;
        }
        return isManualIncognitoActive();
    }

    /**
     * Checks Manual Incognito reflectively so gboard-calculator.rve remains decoupled
     * from gboard-patches.rve while still failing closed when Manual Incognito is active.
     */
    private static boolean isManualIncognitoActive() {
        Method method = resolveManualIncognitoPredicate();
        if (method == null) {
            return false;
        }
        try {
            Object result = method.invoke(null, Boolean.FALSE);
            return Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static Method resolveManualIncognitoPredicate() {
        if (manualIncognitoLookupDone) {
            return manualIncognitoPredicate;
        }
        Method resolved = null;
        try {
            Class<?> runtimeClass = Class.forName(MANUAL_INCOGNITO_RUNTIME_CLASS);
            resolved = runtimeClass.getMethod(MANUAL_INCOGNITO_PREDICATE_METHOD, boolean.class);
        } catch (Throwable ignored) {
            // Manual Incognito extension is absent (e.g. standalone calculator or pure JVM test).
        }
        manualIncognitoPredicate = resolved;
        manualIncognitoLookupDone = true;
        return resolved;
    }

    /** Pure-JVM check for incognito and password/PIN input types. */
    static boolean isSensitiveEditor(int inputType, int imeOptions) {
        if ((imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) {
            return true;
        }
        int inputClass = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (inputClass == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        if (inputClass == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }
}
