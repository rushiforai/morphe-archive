package app.lowmist.extension.telegramx.hiding;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.SavedNames;
import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.lowmist.extension.telegramx.tdlib.UserStore.UserInfo;

/**
 * Who is hidden: the people on a list that is only saved on this device, and the people the user blocked.
 */
public final class HiddenPeople {

    /**
     * Saved with a name, because Telegram does not know the person before one of their messages is loaded.
     */
    static final SavedNames list = new SavedNames(Settings.HIDDEN_PEOPLE);

    private HiddenPeople() {
    }

    /**
     * @param senderId The id of a user, or of a channel or group that sends messages in a group.
     */
    static boolean isHidden(int clientId, long senderId) {
        if (senderId == 0 || senderId == UserStore.getOwnId(clientId)) return false;
        if (list.contains(senderId)) return true;

        return Settings.HIDE_BLOCKED_PEOPLE.get()
                && BlockedPeople.contains(clientId, senderId)
                // Stopping a bot blocks it, but its messages in groups are for everybody.
                && !UserStore.isBot(senderId);
    }

    static boolean isHidden(int clientId, TdApi.MessageSender sender) {
        return isHidden(clientId, getId(sender));
    }

    static long getId(TdApi.MessageSender sender) {
        if (sender instanceof TdApi.MessageSenderUser user) return user.userId;
        if (sender instanceof TdApi.MessageSenderChat chat) return chat.chatId;
        return 0;
    }

    static void setHidden(long userId, boolean isHidden) {
        if (isHidden) {
            list.put(userId, getName(userId));
        } else {
            list.remove(userId);
        }
        HideMessagesPatch.refresh();
    }

    static String getName(long userId) {
        String savedName = list.get(userId);
        UserInfo user = UserStore.get(userId);
        if (user != null && !user.name.isEmpty()) return user.name;
        return savedName != null ? savedName : String.valueOf(userId);
    }
}
