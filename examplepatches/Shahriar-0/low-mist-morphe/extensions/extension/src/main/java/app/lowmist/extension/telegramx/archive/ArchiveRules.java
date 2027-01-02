package app.lowmist.extension.telegramx.archive;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.ChatStore.ChatInfo;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.lowmist.extension.telegramx.tdlib.UserStore.UserInfo;

/**
 * The types of chats that the user wants in the archive.
 */
final class ArchiveRules {

    /**
     * The chat with Telegram itself, which cannot be archived.
     */
    private static final long SERVICE_NOTIFICATIONS = 777000;

    private ArchiveRules() {
    }

    static boolean isAnyEnabled() {
        return Settings.ARCHIVE_CONTACTS.get()
                || Settings.ARCHIVE_NON_CONTACTS.get()
                || Settings.ARCHIVE_BOTS.get()
                || Settings.ARCHIVE_GROUPS.get()
                || Settings.ARCHIVE_CHANNELS.get();
    }

    static boolean matches(int clientId, long chatId) {
        if (ChatIds.isPrivate(chatId)) {
            if (chatId == SERVICE_NOTIFICATIONS || chatId == UserStore.getOwnId(clientId)) return false;

            UserInfo user = UserStore.get(chatId);
            if (user == null) return false;
            if (user.isBot) return Settings.ARCHIVE_BOTS.get();
            return user.isContact ? Settings.ARCHIVE_CONTACTS.get() : Settings.ARCHIVE_NON_CONTACTS.get();
        }
        // Not a secret chat, which only exists because both people wanted it.
        ChatInfo chat = ChatStore.get(clientId, chatId);
        return chat != null && (chat.isChannel ? Settings.ARCHIVE_CHANNELS.get() : Settings.ARCHIVE_GROUPS.get());
    }
}
