package app.lowmist.extension.telegramx.hiding;

import org.drinkless.tdlib.TdApi;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.TdlibHook;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.morphe.extension.shared.Logger;

/**
 * The people, bots and channels that each account blocked.
 * <p>
 * Telegram only tells if somebody is blocked together with their chat, and most people in a group have none. So the
 * list is requested when the app starts. It is saved as well, because messages are loaded before the answer arrives.
 */
final class BlockedPeople {

    private static final int PAGE_SIZE = 100;

    private static final Map<Integer, Set<Long>> blockedOfClients = new ConcurrentHashMap<>();

    private BlockedPeople() {
    }

    static boolean contains(int clientId, long senderId) {
        Set<Long> blocked = blockedOfClients.get(clientId);
        return blocked != null && blocked.contains(senderId);
    }

    /**
     * @return If that is a change.
     */
    static boolean set(int clientId, long senderId, boolean isBlocked) {
        Set<Long> blocked = blockedOfClients.get(clientId);
        if (blocked == null) {
            if (!isBlocked) return false;
            blocked = newSet();
            blockedOfClients.put(clientId, blocked);
        }
        if (isBlocked ? !blocked.add(senderId) : !blocked.remove(senderId)) return false;

        save(clientId, blocked);
        return true;
    }

    /**
     * Uses the saved list until the request is answered.
     */
    static void restore(int clientId) {
        if (blockedOfClients.containsKey(clientId)) return;

        try {
            JSONArray ids = readSaved().optJSONArray(String.valueOf(UserStore.getOwnId(clientId)));
            if (ids == null) return;

            Set<Long> blocked = newSet();
            for (int i = 0; i < ids.length(); i++) blocked.add(ids.getLong(i));
            blockedOfClients.put(clientId, blocked);
        } catch (JSONException ex) {
            Logger.printException(() -> "Could not load blocked people", ex);
        }
    }

    /**
     * @param onLoaded Called on the TDLib thread if the list is not the same as before.
     */
    static void load(int clientId, Runnable onLoaded) {
        loadPage(clientId, 0, newSet(), onLoaded);
    }

    private static void loadPage(int clientId, int offset, Set<Long> loaded, Runnable onLoaded) {
        TdlibHook.request(
                clientId,
                new TdApi.GetBlockedMessageSenders(new TdApi.BlockListMain(), offset, PAGE_SIZE),
                result -> {
                    // Without a connection the saved list stays.
                    if (!(result instanceof TdApi.MessageSenders page)) return;

                    for (TdApi.MessageSender sender : page.senders) loaded.add(HiddenPeople.getId(sender));

                    int nextOffset = offset + page.senders.length;
                    if (page.senders.length > 0 && nextOffset < page.totalCount) {
                        loadPage(clientId, nextOffset, loaded, onLoaded);
                        return;
                    }

                    Set<Long> previous = blockedOfClients.put(clientId, loaded);
                    if (!loaded.equals(previous)) {
                        save(clientId, loaded);
                        onLoaded.run();
                    }
                }
        );
    }

    static void clear(int clientId) {
        blockedOfClients.remove(clientId);
    }

    private static void save(int clientId, Set<Long> blocked) {
        long ownId = UserStore.getOwnId(clientId);
        if (ownId == 0) return;

        try {
            JSONObject saved = readSaved();
            saved.put(String.valueOf(ownId), new JSONArray(blocked));
            Settings.BLOCKED_PEOPLE.save(saved.toString());
        } catch (JSONException ex) {
            Logger.printException(() -> "Could not save blocked people", ex);
        }
    }

    private static JSONObject readSaved() throws JSONException {
        String saved = Settings.BLOCKED_PEOPLE.get();
        return saved.isEmpty() ? new JSONObject() : new JSONObject(saved);
    }

    private static Set<Long> newSet() {
        return Collections.newSetFromMap(new ConcurrentHashMap<>());
    }
}
