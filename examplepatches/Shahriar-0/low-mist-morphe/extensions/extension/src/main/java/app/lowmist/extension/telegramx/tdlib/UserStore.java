package app.lowmist.extension.telegramx.tdlib;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers the people and bots that the app knows. TDLib always sends a user before anything else mentions it.
 */
public final class UserStore implements TdlibInterceptor {

    public static final class UserInfo {
        public final long id;
        public final String name;
        /**
         * Without @, or an empty string.
         */
        public final String username;
        public final boolean isBot;
        public final boolean isContact;

        UserInfo(TdApi.User user) {
            id = user.id;
            name = (user.firstName + " " + user.lastName).trim();
            username = user.usernames != null && user.usernames.activeUsernames.length > 0
                    ? user.usernames.activeUsernames[0]
                    : "";
            isBot = user.type instanceof TdApi.UserTypeBot;
            isContact = user.isContact;
        }
    }

    /**
     * A user is the same for all accounts.
     */
    private static final Map<Long, UserInfo> users = new ConcurrentHashMap<>();

    /**
     * Client id with the id of the user that is logged in.
     */
    private static final Map<Integer, Long> ownIds = new ConcurrentHashMap<>();

    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (update instanceof TdApi.UpdateUser changed) {
            users.put(changed.user.id, new UserInfo(changed.user));
        } else if (update instanceof TdApi.UpdateOption option
                && "my_id".equals(option.name)
                && option.value instanceof TdApi.OptionValueInteger value) {
            ownIds.put(clientId, value.value);
        }
        return true;
    }

    @Nullable
    public static UserInfo get(long userId) {
        return users.get(userId);
    }

    public static boolean isBot(long userId) {
        UserInfo user = get(userId);
        return user != null && user.isBot;
    }

    public static List<UserInfo> getAll() {
        return new ArrayList<>(users.values());
    }

    /**
     * @return The accounts that are logged in.
     */
    public static Set<Integer> getClientIds() {
        return Collections.unmodifiableSet(ownIds.keySet());
    }

    /**
     * @return The id of the user that is logged in, or 0 if nobody is.
     */
    public static long getOwnId(int clientId) {
        Long id = ownIds.get(clientId);
        return id == null ? 0 : id;
    }

    /**
     * @return If it's one of the accounts that are logged in.
     */
    public static boolean isOwnAccount(long userId) {
        return ownIds.containsValue(userId);
    }
}
