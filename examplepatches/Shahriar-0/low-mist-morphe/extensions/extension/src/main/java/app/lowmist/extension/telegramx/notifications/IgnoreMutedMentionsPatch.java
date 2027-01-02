package app.lowmist.extension.telegramx.notifications;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.HashMap;
import java.util.Map;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.NotificationFilter;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;

/**
 * Telegram notifies about mentions, replies and pinned messages even if the chat is muted. They are a separate group
 * of notifications, which is removed if the chat is muted.
 */
public final class IgnoreMutedMentionsPatch implements TdlibInterceptor {

    private static final class Account extends NotificationFilter {
        final int clientId;
        final Map<Long, TdApi.ChatNotificationSettings> chats = new HashMap<>();
        boolean areGroupsMuted;
        boolean areChannelsMuted;

        Account(int clientId) {
            this.clientId = clientId;
        }

        @Override
        protected boolean isHidden(
                long chatId, TdApi.NotificationGroupType groupType, TdApi.NotificationType notification) {
            return Settings.IGNORE_MUTED_MENTIONS.get()
                    && groupType instanceof TdApi.NotificationGroupTypeMentions
                    && ChatIds.isGroupOrChannel(chatId)
                    && isMuted(chatId);
        }

        private boolean isMuted(long chatId) {
            TdApi.ChatNotificationSettings settings = chats.get(chatId);
            if (settings != null && !settings.useDefaultMuteFor) return settings.muteFor > 0;
            return ChatStore.isChannel(clientId, chatId) ? areChannelsMuted : areGroupsMuted;
        }

        void setSettings(long chatId, @Nullable TdApi.ChatNotificationSettings settings) {
            // Most chats use the default.
            if (settings == null || settings.useDefaultMuteFor) {
                chats.remove(chatId);
            } else {
                chats.put(chatId, settings);
            }
        }
    }

    private final Map<Integer, Account> accounts = new HashMap<>();

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        Account account = accounts.get(clientId);
        if (account == null) {
            account = new Account(clientId);
            accounts.put(clientId, account);
        }

        if (update instanceof TdApi.UpdateNewChat newChat) {
            account.setSettings(newChat.chat.id, newChat.chat.notificationSettings);
        } else if (update instanceof TdApi.UpdateChatNotificationSettings changed) {
            account.setSettings(changed.chatId, changed.notificationSettings);
        } else if (update instanceof TdApi.UpdateScopeNotificationSettings changed) {
            boolean isMuted = changed.notificationSettings.muteFor > 0;
            if (changed.scope instanceof TdApi.NotificationSettingsScopeGroupChats) {
                account.areGroupsMuted = isMuted;
            } else if (changed.scope instanceof TdApi.NotificationSettingsScopeChannelChats) {
                account.areChannelsMuted = isMuted;
            }
        }
        return account.onUpdate(update);
    }
}
