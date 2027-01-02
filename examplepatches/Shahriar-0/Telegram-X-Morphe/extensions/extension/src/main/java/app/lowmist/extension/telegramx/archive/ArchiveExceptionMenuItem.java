package app.lowmist.extension.telegramx.archive;

import android.app.Activity;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.menu.MenuItem;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Makes an exception before a rule moves the chat. Only in the menu of chats that a rule applies to.
 */
@SuppressWarnings("unused")
public final class ArchiveExceptionMenuItem implements MenuItem {

    @Override
    public String getIdName() {
        return "lowmist_archive_exception";
    }

    @Nullable
    @Override
    public String getTitle(long chatId) {
        Integer clientId = ChatStore.getClientOfOpenChat(chatId);
        if (clientId == null || !ArchiveRules.matches(clientId, chatId)) return null;

        return ResourceUtils.getString(
                isException(clientId, chatId) ? "lowmist_archive_allow" : "lowmist_archive_never");
    }

    @Override
    public void onPressed(Activity activity, Object screen, long chatId) {
        Integer clientId = ChatStore.getClientOfOpenChat(chatId);
        if (clientId == null) return;

        boolean wasException = isException(clientId, chatId);
        if (wasException) {
            ArchiveChoices.remove(clientId, chatId);
        } else {
            AutoArchivePatch.moveToChatList(clientId, chatId);
        }
        Utils.showToastLong(ResourceUtils.getString(
                wasException ? "lowmist_archive_allowed" : "lowmist_archive_excluded"));
    }

    private static boolean isException(int clientId, long chatId) {
        ArchiveChoices.Choice choice = ArchiveChoices.get(clientId, chatId);
        return choice != null && !choice.isArchived;
    }
}
