package app.aqua.extension.zalo.chat;

import android.content.Context;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Simple on/off chat options read by the chat patches. */
@SuppressWarnings("unused")
public final class ChatOptions {
    private ChatOptions() { }

    public static boolean isReactionEnabled(Context context) {
        return AquaPrefs.bool(context, AquaPrefs.REACTION, AquaPrefs.DEFAULT_REACTION);
    }

    public static boolean isReadReceiptsHidden(Context context) {
        return AquaPrefs.bool(context, AquaPrefs.HIDE_READ_RECEIPTS, AquaPrefs.DEFAULT_HIDE_READ_RECEIPTS);
    }

    public static boolean isMarkAsReadButtonShown(Context context) {
        return AquaPrefs.bool(context, AquaPrefs.SHOW_MARK_AS_READ_BUTTON, AquaPrefs.DEFAULT_SHOW_MARK_AS_READ_BUTTON);
    }

    public static boolean isConversationProtectionBypassed(Context context) {
        return AquaPrefs.bool(
            context,
            AquaPrefs.BYPASS_CONVERSATION_PROTECTION,
            AquaPrefs.DEFAULT_BYPASS_CONVERSATION_PROTECTION
        );
    }

    public static boolean isOriginalPhotosUnlocked(Context context) {
        return AquaPrefs.bool(
            context,
            AquaPrefs.UNLOCK_ORIGINAL_PHOTOS,
            AquaPrefs.DEFAULT_UNLOCK_ORIGINAL_PHOTOS
        );
    }

    public static boolean isTypingIndicatorHidden() {
        return AquaPrefs.bool(
            ZaloEnv.appContext(),
            AquaPrefs.HIDE_TYPING_INDICATOR,
            AquaPrefs.DEFAULT_HIDE_TYPING_INDICATOR
        );
    }

    public static boolean isCallConfirmationEnabled(Context context) {
        Context resolved = context != null ? context : ZaloEnv.appContext();
        return AquaPrefs.bool(
            resolved,
            AquaPrefs.CONFIRM_BEFORE_CALLING,
            AquaPrefs.DEFAULT_CONFIRM_BEFORE_CALLING
        );
    }
}
