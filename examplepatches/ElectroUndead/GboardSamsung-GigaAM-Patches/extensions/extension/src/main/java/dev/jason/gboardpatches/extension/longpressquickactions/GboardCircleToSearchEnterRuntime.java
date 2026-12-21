package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

/**
 * Forces the bottom-right Enter key to Search in Google Circle to Search follow-up queries
 * when the Google app passes a multi-line flag without an explicit Search action.
 */
public final class GboardCircleToSearchEnterRuntime {
    private static final String GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox";

    private GboardCircleToSearchEnterRuntime() {
    }

    public static void apply(Object inputMethodService, EditorInfo editorInfo) {
        try {
            if (editorInfo == null || !GOOGLE_APP_PACKAGE.equals(editorInfo.packageName)) {
                return;
            }
            Context context = inputMethodService instanceof InputMethodService ims ? ims : null;
            if (context == null || !GboardLongPressQuickActionsSettings.isCircleToSearchEnterKeyEnabled(context)) {
                return;
            }
            if (!isMultiLineTextEditor(editorInfo.inputType)) {
                return;
            }
            editorInfo.imeOptions = rewriteImeOptions(editorInfo.imeOptions);
        } catch (Throwable ignored) {
            // Never disrupt IME startup.
        }
    }

    public static boolean isGoogleAppPackage(String packageName) {
        return GOOGLE_APP_PACKAGE.equals(packageName);
    }

    public static boolean isMultiLineTextEditor(int inputType) {
        if ((inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        return (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                || (inputType & InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) != 0;
    }

    public static int rewriteImeOptions(int imeOptions) {
        int action = imeOptions & EditorInfo.IME_MASK_ACTION;
        boolean noEnterAction = (imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        if (!noEnterAction
                && action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            return imeOptions;
        }
        return (imeOptions & ~EditorInfo.IME_MASK_ACTION & ~EditorInfo.IME_FLAG_NO_ENTER_ACTION)
                | EditorInfo.IME_ACTION_SEARCH;
    }
}
