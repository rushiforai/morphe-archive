package app.tweakbox.extension.reddit;

import android.database.Cursor;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ChatUserRowsTest {
    /** A cursor over fixed rows. Only the calls the readers make are answered. */
    private static Cursor rows(String[]... data) {
        int[] at = {-1};
        return (Cursor) Proxy.newProxyInstance(Cursor.class.getClassLoader(), new Class<?>[]{Cursor.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "moveToNext": return ++at[0] < data.length;
                        case "getString": return data[at[0]][(Integer) args[0]];
                        case "getLong": return Long.parseLong(data[at[0]][(Integer) args[0]]);
                        case "getInt": return Integer.parseInt(data[at[0]][(Integer) args[0]]);
                        case "isNull": return data[at[0]][(Integer) args[0]] == null;
                        case "close": return null;
                        default: throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    private static String[] member(String user, String name, String unsigned) {
        return new String[]{user, "@sender:reddit.com", "1000", "{\"displayname\":\"" + name + "\"}", unsigned, null};
    }

    @Test public void corruptMembershipRowIsSkippedAndTheOthersStillLoad() throws Exception {
        Cursor cursor = rows(
                member("@a:reddit.com", "Alice", null),
                member("@b:reddit.com", "Bob", "{not json"),
                member("@c:reddit.com", "Carol", null));
        ChatNames names = new ChatNames();
        ChatUserRows.retainedNames(sql -> cursor, names, null);
        assertEquals("Alice", names.get("@a:reddit.com"));
        assertEquals("Carol", names.get("@c:reddit.com"));
    }

    @Test public void usersTablesFeedNamesAndAvatars() throws Exception {
        Cursor reddit = rows(new String[]{"@a:reddit.com", "t2_a", "https://i.redd.it/snoovatar/a.png", null, "0", "Alice"});
        Cursor session = rows(new String[]{"@b:reddit.com", "https://i.redd.it/snoovatar/b.png", null, null, "0", "Bob"});
        ChatNames names = new ChatNames();
        Map<String, String> avatars = new HashMap<>();
        ChatUserRows.readUsers(sql -> session, sql -> reddit, names, avatars);
        assertEquals("Alice", names.get("@a:reddit.com"));
        assertEquals("https://i.redd.it/snoovatar/a.png", ChatAvatarUrls.lookupUserAvatar(avatars, "t2_a"));
        assertEquals("https://i.redd.it/snoovatar/b.png", ChatAvatarUrls.lookupUserAvatar(avatars, "@b:reddit.com"));
    }

    @Test public void failureCounterKeepsOnlyCountAndKind() {
        ChatFailures failures = new ChatFailures();
        assertNull(failures.summary("Rows skipped"));
        failures.add(new IllegalStateException("secret message text"));
        failures.add(new IllegalArgumentException("another"));
        String line = failures.summary("Rows skipped");
        assertEquals("Rows skipped (2 rows, IllegalStateException)", line);
        assertFalse(line.contains("secret"));
    }
}
