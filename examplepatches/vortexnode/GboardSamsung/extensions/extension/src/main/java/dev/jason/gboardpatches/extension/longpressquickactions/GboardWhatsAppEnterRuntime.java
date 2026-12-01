package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.EditorInfo;

/**
 * Optionally replaces the bottom-right Send action key with the standard Enter (newline) key
 * in WhatsApp chats while preserving Search/Go/Next keys in other apps.
 */
public final class GboardWhatsAppEnterRuntime {
    private static final String WHATSAPP_PACKAGE = "com.whatsapp";
    private static final String WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b";

    private GboardWhatsAppEnterRuntime() {
    }

    public static void apply(Object inputMethodService, EditorInfo editorInfo) {
        try {
            if (editorInfo == null || !isWhatsAppPackage(editorInfo.packageName)) {
                return;
            }
            Context context = inputMethodService instanceof InputMethodService ims ? ims : null;
            if (context == null || !GboardLongPressQuickActionsSettings.isWhatsAppEnterKeyEnabled(context)) {
                return;
            }
            editorInfo.imeOptions = rewriteImeOptions(editorInfo.imeOptions);
        } catch (Throwable ignored) {
            // Never disrupt IME startup.
        }
    }

    public static boolean isWhatsAppPackage(String packageName) {
        return WHATSAPP_PACKAGE.equals(packageName) || WHATSAPP_BUSINESS_PACKAGE.equals(packageName);
    }

    public static int rewriteImeOptions(int imeOptions) {
        int action = imeOptions & EditorInfo.IME_MASK_ACTION;
        if (action != EditorInfo.IME_ACTION_SEND) {
            return imeOptions;
        }
        return (imeOptions & ~EditorInfo.IME_MASK_ACTION)
                | EditorInfo.IME_ACTION_NONE
                | EditorInfo.IME_FLAG_NO_ENTER_ACTION;
    }
}
