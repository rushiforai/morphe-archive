package app.lowmist.extension.telegramx.hiding;

import android.app.Activity;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.menu.MessageMenuItem;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.MessageStore.StoredMessage;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Hides the sender of a message in a group. Their messages disappear right away.
 */
@SuppressWarnings("unused")
public final class HideSenderMenuItem implements MessageMenuItem {

    @Override
    public String getIdName() {
        return "lowmist_hide_sender";
    }

    @Override
    public String getIconName() {
        return "baseline_eye_off_24";
    }

    @Nullable
    @Override
    public String getTitle(int clientId, StoredMessage message) {
        return getSenderId(message.message) == 0 ? null : ResourceUtils.getString("lowmist_hide_person");
    }

    @Override
    public void onPressed(Activity activity, int clientId, StoredMessage message) {
        HiddenPeople.setHidden(getSenderId(message.message), true);
        Utils.showToastLong(ResourceUtils.getString("lowmist_person_hidden"));
    }

    /**
     * @return The id of the person to hide, or 0 if there is none.
     */
    static long getSenderId(TdApi.Message message) {
        if (message.isOutgoing || !ChatIds.isGroupOrChannel(message.chatId)
                || !(message.senderId instanceof TdApi.MessageSenderUser sender)
                || UserStore.isOwnAccount(sender.userId)) return 0;
        return sender.userId;
    }
}
