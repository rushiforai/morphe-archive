package app.lowmist.extension.telegramx.tdlib;

/**
 * TDLib uses a different range of ids for each type of chat.
 */
public final class ChatIds {
    private static final long SECRET_CHATS_CENTER = -2_000_000_000_000L;

    private ChatIds() {
    }

    /**
     * The id of a chat with a single person or bot is the id of that user.
     */
    public static boolean isPrivate(long chatId) {
        return chatId > 0;
    }

    public static boolean isSecret(long chatId) {
        // The ids of secret chats are 32-bit numbers, and can be negative.
        return Math.abs(chatId - SECRET_CHATS_CENTER) <= 1L << 31;
    }

    public static boolean isGroupOrChannel(long chatId) {
        return chatId < 0 && !isSecret(chatId);
    }
}
