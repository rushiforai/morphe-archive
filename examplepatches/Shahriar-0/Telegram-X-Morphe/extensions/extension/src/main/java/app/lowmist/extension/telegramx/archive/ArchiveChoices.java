package app.lowmist.extension.telegramx.archive;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.ChatIds;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.ChatStore.ChatInfo;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.lowmist.extension.telegramx.tdlib.UserStore.UserInfo;
import app.morphe.extension.shared.Logger;

/**
 * The chats that always belong in the archive, and the ones that never do. Separate for each account, because two
 * accounts can have the same chat. Can be used by any thread.
 */
final class ArchiveChoices {

    static final class Choice {
        /**
         * Otherwise the chat is an exception to the rules.
         */
        final boolean isArchived;
        /**
         * For the list, as the app may not know a chat that was removed.
         */
        final String name;

        Choice(boolean isArchived, String name) {
            this.isArchived = isArchived;
            this.name = name;
        }
    }

    /**
     * The id of the user of an account, with the choice for each chat.
     */
    private static final Map<Long, Map<Long, Choice>> choices = parse(Settings.ARCHIVE_CHOICES.get());

    private static final AtomicBoolean isSaving = new AtomicBoolean();

    private ArchiveChoices() {
    }

    @Nullable
    static Choice get(int clientId, long chatId) {
        return getAll(clientId).get(chatId);
    }

    static Map<Long, Choice> getAll(int clientId) {
        Map<Long, Choice> ofAccount = choices.get(UserStore.getOwnId(clientId));
        return ofAccount == null ? Collections.emptyMap() : ofAccount;
    }

    static synchronized void put(int clientId, long chatId, boolean isArchived) {
        long ownId = UserStore.getOwnId(clientId);
        if (ownId == 0) return;

        Map<Long, Choice> ofAccount = choices.get(ownId);
        if (ofAccount == null) {
            ofAccount = new ConcurrentHashMap<>();
            choices.put(ownId, ofAccount);
        }
        ofAccount.put(chatId, new Choice(isArchived, getName(clientId, chatId)));
        save(clientId);
    }

    static synchronized void remove(int clientId, long chatId) {
        Map<Long, Choice> ofAccount = choices.get(UserStore.getOwnId(clientId));
        if (ofAccount != null && ofAccount.remove(chatId) != null) save(clientId);
    }

    /**
     * @return The current name, or the last one that is known.
     */
    static String getName(int clientId, long chatId) {
        if (ChatIds.isPrivate(chatId)) {
            UserInfo user = UserStore.get(chatId);
            if (user != null && !user.name.isEmpty()) return user.name;
        } else {
            ChatInfo chat = ChatStore.get(clientId, chatId);
            if (chat != null) return chat.title;
        }
        Choice choice = get(clientId, chatId);
        return choice != null ? choice.name : String.valueOf(chatId);
    }

    /**
     * Saves once after the updates that TDLib already sent. When the app starts for the first time, each chat of the
     * archive is a change.
     */
    private static void save(int clientId) {
        if (!isSaving.compareAndSet(false, true)) return;

        TdlibHook.post(clientId, () -> {
            isSaving.set(false);
            Settings.ARCHIVE_CHOICES.save(toJson(choices));
        });
    }

    static String toJson(Map<Long, Map<Long, Choice>> choices) {
        JSONObject accounts = new JSONObject();
        try {
            for (Map.Entry<Long, Map<Long, Choice>> account : choices.entrySet()) {
                if (account.getValue().isEmpty()) continue;

                JSONObject chats = new JSONObject();
                for (Map.Entry<Long, Choice> chat : account.getValue().entrySet()) {
                    chats.put(chat.getKey().toString(), new JSONObject()
                            .put("archived", chat.getValue().isArchived)
                            .put("name", chat.getValue().name));
                }
                accounts.put(account.getKey().toString(), chats);
            }
        } catch (JSONException ex) {
            Logger.printException(() -> "Could not save archived chats", ex);
        }
        return accounts.length() == 0 ? "" : accounts.toString();
    }

    static Map<Long, Map<Long, Choice>> parse(String json) {
        Map<Long, Map<Long, Choice>> parsed = new ConcurrentHashMap<>();
        if (json.isEmpty()) return parsed;

        try {
            JSONObject accounts = new JSONObject(json);
            for (Iterator<String> ownIds = accounts.keys(); ownIds.hasNext(); ) {
                String ownId = ownIds.next();
                JSONObject chats = accounts.getJSONObject(ownId);
                Map<Long, Choice> ofAccount = new ConcurrentHashMap<>();
                for (Iterator<String> chatIds = chats.keys(); chatIds.hasNext(); ) {
                    String chatId = chatIds.next();
                    JSONObject chat = chats.getJSONObject(chatId);
                    ofAccount.put(Long.parseLong(chatId),
                            new Choice(chat.getBoolean("archived"), chat.getString("name")));
                }
                parsed.put(Long.parseLong(ownId), ofAccount);
            }
        } catch (JSONException | NumberFormatException ex) {
            Logger.printException(() -> "Could not load archived chats", ex);
        }
        return parsed;
    }
}
