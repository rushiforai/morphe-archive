package app.lowmist.extension.telegramx.stickers;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.Settings;
import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class StickerAppearancePatch {

    /**
     * In percent. Larger ones would not fit on the screen with the picture of the sender next to them.
     */
    public static final int[] SIZES = {50, 75, 100, 125};

    private StickerAppearancePatch() {
    }

    /**
     * Injection point.
     *
     * @param size How wide and high a sticker in a chat can be.
     */
    public static int getSize(int size) {
        int percent = Settings.STICKER_SIZE.get();
        // An imported file can have any number.
        return percent >= SIZES[0] && percent <= SIZES[SIZES.length - 1] ? size * percent / 100 : size;
    }

    /**
     * Injection point. Called when the time is drawn on or in any message.
     */
    public static boolean isTimeHidden(@Nullable TdApi.Message message) {
        try {
            return Settings.HIDE_STICKER_TIME.get() && message != null && isSticker(message.content)
                    // The same place shows if it's sent, and can show the reactions.
                    && message.sendingState == null
                    && (message.interactionInfo == null || message.interactionInfo.reactions == null);
        } catch (Exception ex) {
            Logger.printException(() -> "isTimeHidden failure", ex);
            return false;
        }
    }

    private static boolean isSticker(TdApi.MessageContent content) {
        return content instanceof TdApi.MessageSticker || content instanceof TdApi.MessageAnimatedEmoji;
    }
}
