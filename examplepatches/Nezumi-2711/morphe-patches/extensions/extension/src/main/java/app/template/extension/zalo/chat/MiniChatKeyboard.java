package app.template.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Keyboard fix for Zalo's overlay mini chat (chat heads). The mini chat lives in an application
 * overlay window that the system never resizes for the soft keyboard, so after the keyboard hides
 * the window gets no layout pass and {@code ChatFrameLayout} keeps the keyboard height it measured
 * while it was shown, leaving the input bar raised. The overlay still receives the IME insets, so a
 * layout request when the keyboard visibility changes lets the chat measure the height again.
 */
public final class MiniChatKeyboard {
    private MiniChatKeyboard() { }

    private static final String TAG = "MiniChatKeyboard";

    private static final WeakHashMap<View, Boolean> imeVisible = new WeakHashMap<>();

    /** Hooked in the constructors of {@code ChatFrameLayout} and of the mini chat's frame; does nothing in the normal chat. */
    public static void attach(View chatFrame) {
        try {
            if (Build.VERSION.SDK_INT < 30 || isActivityContext(chatFrame.getContext())) return;
            chatFrame.setOnApplyWindowInsetsListener((view, insets) -> {
                WindowInsets result = view.onApplyWindowInsets(insets);
                try {
                    boolean visible = insets.isVisible(WindowInsets.Type.ime());
                    Boolean previous = imeVisible.put(view, visible);
                    if (previous != null && previous != visible) view.post(view::requestLayout);
                } catch (RuntimeException | LinkageError failure) {
                    NezumiLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "insets listener failed", failure);
                }
                return result;
            });
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "attach failed", failure);
        }
    }

    private static boolean isActivityContext(Context context) {
        for (int depth = 0; context != null && depth < 16; depth++) {
            if (context instanceof Activity) return true;
            if (!(context instanceof ContextWrapper)) return false;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return false;
    }
}
