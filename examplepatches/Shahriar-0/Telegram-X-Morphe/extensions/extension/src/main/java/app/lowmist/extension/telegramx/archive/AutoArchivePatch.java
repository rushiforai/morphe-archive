package app.lowmist.extension.telegramx.archive;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.lowmist.extension.telegramx.archive.ArchiveChoices.Choice;
import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;

/**
 * Moves chats to the archive when they appear in the chat list.
 * <p>
 * TDLib forgets that a chat was archived when the user removes it, and Telegram takes a chat that is not muted out of
 * the archive when there is a new message. {@link ArchiveChoices} remembers what the user archived, and
 * {@link ArchiveRules} has the types of chats to archive.
 * <p>
 * A remembered chat is moved whenever it is in the chat list. A rule only applies once there is a new message, so
 * turning one on does not move hundreds of chats at once.
 */
public final class AutoArchivePatch implements TdlibInterceptor {

    private static final class Account {
        final int clientId;
        /**
         * Chats that are moved right now, with the position that the app was not told.
         */
        final Map<Long, TdApi.ChatPosition> archiving = new HashMap<>();
        /**
         * Chats where a rule applies as soon as their position arrives.
         */
        final Set<Long> withNewMessage = new HashSet<>();
        /**
         * Chats that the user is moving. TDLib can still send the old position of these. Used by any thread.
         */
        final Set<Long> movedByUser = Collections.newSetFromMap(new ConcurrentHashMap<>());

        Account(int clientId) {
            this.clientId = clientId;
        }
    }

    private static final Map<Integer, Account> accounts = new ConcurrentHashMap<>();

    private static synchronized Account getAccount(int clientId) {
        Account account = accounts.get(clientId);
        if (account == null) {
            account = new Account(clientId);
            accounts.put(clientId, account);
        }
        return account;
    }

    private static boolean isEnabled() {
        return Settings.KEEP_ARCHIVED.get() || ArchiveRules.isAnyEnabled();
    }

    // region Chats that the user moves

    @Override
    public void onRequest(TdlibRequest request) {
        if (!(request.function instanceof TdApi.AddChatToList move) || !isEnabled()) return;

        boolean toArchive = move.chatList instanceof TdApi.ChatListArchive;
        if (!toArchive && !(move.chatList instanceof TdApi.ChatListMain)) return;

        getAccount(request.clientId).movedByUser.add(move.chatId);
        onMovedByUser(request.clientId, move.chatId, toArchive);
    }

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        if (request instanceof TdApi.AddChatToList move) getAccount(clientId).movedByUser.remove(move.chatId);
    }

    private static void onMovedByUser(int clientId, long chatId, boolean toArchive) {
        if (ArchiveRules.matches(clientId, chatId) == toArchive) {
            // What happens anyway.
            ArchiveChoices.remove(clientId, chatId);
        } else if (!toArchive) {
            ArchiveChoices.put(clientId, chatId, false);
        } else if (Settings.KEEP_ARCHIVED.get() && !ChatIds.isSecret(chatId)) {
            ArchiveChoices.put(clientId, chatId, true);
        }
    }

    /**
     * The same as if the user takes the chat out of the archive.
     */
    static void moveToChatList(int clientId, long chatId) {
        Account account = getAccount(clientId);
        account.movedByUser.add(chatId);
        onMovedByUser(clientId, chatId, false);
        // Fails if the chat is in no list, and then there is nothing to move.
        TdlibHook.request(clientId, new TdApi.AddChatToList(chatId, new TdApi.ChatListMain()),
                result -> account.movedByUser.remove(chatId));
    }

    // endregion

    // region Chats that appear

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (!isEnabled()) return true;

        if (update instanceof TdApi.UpdateNewMessage newMessage) {
            TdApi.Message message = newMessage.message;
            if (!message.isOutgoing && ArchiveRules.matches(clientId, message.chatId)) {
                getAccount(clientId).withNewMessage.add(message.chatId);
            }
        } else if (update instanceof TdApi.UpdateChatLastMessage changed) {
            Account account = getAccount(clientId);
            changed.positions = onPositions(account, changed.chatId, changed.positions);
            account.withNewMessage.remove(changed.chatId);
        } else if (update instanceof TdApi.UpdateChatPosition changed) {
            if (!onPosition(getAccount(clientId), changed.chatId, changed.position)) {
                changed.position = new TdApi.ChatPosition(changed.position.list, 0, false, null);
            }
        } else if (update instanceof TdApi.UpdateChatDraftMessage changed) {
            changed.positions = onPositions(getAccount(clientId), changed.chatId, changed.positions);
        } else if (update instanceof TdApi.UpdateNewChat newChat) {
            newChat.chat.positions = onPositions(getAccount(clientId), newChat.chat.id, newChat.chat.positions);
        } else if (update instanceof TdApi.UpdateAuthorizationState changed
                && changed.authorizationState instanceof TdApi.AuthorizationStateClosed) {
            // Another user can log in with the same client id.
            accounts.remove(clientId);
        }
        return true;
    }

    /**
     * @return The positions for the app.
     */
    @Nullable
    private static TdApi.ChatPosition[] onPositions(
            Account account, long chatId, @Nullable TdApi.ChatPosition[] positions) {
        if (positions == null) return null;

        for (int i = 0; i < positions.length; i++) {
            if (onPosition(account, chatId, positions[i])) continue;

            // A chat is only once in the chat list.
            TdApi.ChatPosition[] others = new TdApi.ChatPosition[positions.length - 1];
            System.arraycopy(positions, 0, others, 0, i);
            System.arraycopy(positions, i + 1, others, i, others.length - i);
            return others;
        }
        return positions;
    }

    /**
     * @return If the app should get the position. It does not if the chat is moved, or the chat would be seen for a
     * moment.
     */
    private static boolean onPosition(Account account, long chatId, TdApi.ChatPosition position) {
        // Not in the list, or only shown there by Telegram.
        if (position.order == 0 || position.source != null) return true;

        if (position.list instanceof TdApi.ChatListArchive) {
            rememberArchived(account, chatId);
        } else if (position.list instanceof TdApi.ChatListMain && belongsInArchive(account, chatId)) {
            archive(account, chatId, position);
            return false;
        }
        return true;
    }

    /**
     * Also finds the chats that were archived before, or on another device.
     */
    private static void rememberArchived(Account account, long chatId) {
        if (Settings.KEEP_ARCHIVED.get()
                && ArchiveChoices.get(account.clientId, chatId) == null
                && !ChatIds.isSecret(chatId)
                && !account.movedByUser.contains(chatId)
                && !ArchiveRules.matches(account.clientId, chatId)) {
            ArchiveChoices.put(account.clientId, chatId, true);
        }
    }

    private static boolean belongsInArchive(Account account, long chatId) {
        if (account.movedByUser.contains(chatId)) return false;
        if (account.archiving.containsKey(chatId)) return true;

        Choice choice = ArchiveChoices.get(account.clientId, chatId);
        if (choice != null) return choice.isArchived && Settings.KEEP_ARCHIVED.get();
        return account.withNewMessage.contains(chatId);
    }

    private static void archive(Account account, long chatId, TdApi.ChatPosition position) {
        boolean isRequested = account.archiving.put(chatId, position) != null;
        if (isRequested) return;

        TdlibHook.request(
                account.clientId,
                new TdApi.AddChatToList(chatId, new TdApi.ChatListArchive()),
                result -> {
                    TdApi.ChatPosition hidden = account.archiving.remove(chatId);
                    if (result instanceof TdApi.Error) {
                        // Better in the chat list than nowhere.
                        TdlibHook.injectUpdate(account.clientId, new TdApi.UpdateChatPosition(chatId, hidden));
                    }
                }
        );
    }

    // endregion
}
