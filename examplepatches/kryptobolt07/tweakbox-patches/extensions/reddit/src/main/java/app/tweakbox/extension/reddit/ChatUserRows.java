package app.tweakbox.extension.reddit;

import android.database.Cursor;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

/**
 * Reads who people are from Reddit's cache: names and avatar URLs from the user tables, and the
 * names kept in old membership records. Each read has its own cursor and fills only the maps it is
 * given, so {@link ChatCache} stays the owner of the rooms and messages.
 */
final class ChatUserRows {
    private ChatUserRows() {}

    private static final String USERS_SELECT =
            "SELECT userId,snoovatarUrl,iconUrl,avatarUrl,isNsfw,displayName FROM users";

    private static final String REDDIT_USERS_SELECT =
            "SELECT matrixId,redditId,snoovatarIconUrl,profileIconUrl,isNsfw,name FROM RedditUserEntity";

    /**
     * Reads the Reddit user table first, then the session's users table, which can be older than the
     * profile. A failure in either read keeps what was read so far.
     */
    static void readUsers(ChatCache.Database db, ChatCache.Database usersDb, ChatNames names,
                          Map<String, String> userAvatars) throws InterruptedException {
        // 1. Fallback Snoovatar and profile icon URLs: Reddit's MatrixUsersDB (RedditUserEntity).
        if (usersDb != null) {
            try (Cursor cursor = usersDb.query(REDDIT_USERS_SELECT)) {
                while (cursor != null && cursor.moveToNext()) {
                    ChatCache.checkCancelled();
                    String matrixId = cursor.getString(0);
                    String redditId = cursor.getString(1);
                    String keyId = (matrixId != null && !matrixId.isEmpty()) ? matrixId : redditId;
                    if (keyId == null || keyId.isEmpty()) continue;
                    names.offer(keyId, cursor.getString(5), ChatNames.LIVE);
                    if (ChatNames.placeholder(cursor.getString(5))) names.gone(keyId);
                    String snoovatar = ChatAvatarUrls.cleanUrl(cursor.getString(2));
                    String iconUrl = ChatAvatarUrls.cleanUrl(cursor.getString(3));
                    boolean isNsfw = !cursor.isNull(4) && cursor.getInt(4) != 0;
                    // An empty profile left by a deleted account must not hide the portrait a chat still has.
                    if (snoovatar == null && iconUrl == null && !isNsfw && names.deleted(keyId)) continue;
                    String chosen = ChatAvatarUrls.pickUserAvatar(keyId, snoovatar, iconUrl, isNsfw);
                    if (chosen != null && !chosen.isEmpty()) {
                        ChatAvatarUrls.putUserAvatar(userAvatars, matrixId, chosen);
                        ChatAvatarUrls.putUserAvatar(userAvatars, redditId, chosen);
                    }
                }
            } catch (RuntimeException error) {
                // The scan stops at the first failure, so this is one line per load.
                ChatFailures.once("Reddit user avatars unavailable", error);
            }
        }

        // 2. Native RedditUserRepositoryImpl prefers RoomSessionDatabase.users when snoovatarUrl or iconUrl is
        // non-blank, and never reads users.avatarUrl (m.room.member.avatar_url).
        try (Cursor cursor = db.query(USERS_SELECT)) {
            while (cursor != null && cursor.moveToNext()) {
                ChatCache.checkCancelled();
                String uid = cursor.getString(0);
                if (uid == null || uid.isEmpty()) continue;
                // This copy can be older than the profile, so it never proves that an account is back.
                if (names.get(uid) == null) names.offer(uid, cursor.getString(5), ChatNames.LIVE - 1);
                if (ChatNames.placeholder(cursor.getString(5))) names.gone(uid);
                String snoovatar = ChatAvatarUrls.cleanUrl(cursor.getString(1));
                String iconUrl = ChatAvatarUrls.cleanUrl(cursor.getString(2));
                if (snoovatar == null && iconUrl == null) continue;
                boolean isNsfw = !cursor.isNull(4) && cursor.getInt(4) != 0;
                String chosen = ChatAvatarUrls.pickUserAvatar(uid, snoovatar, iconUrl, isNsfw);
                if (chosen != null && !chosen.isEmpty()) {
                    ChatAvatarUrls.putUserAvatar(userAvatars, uid, chosen);
                }
            }
        } catch (RuntimeException ignored) {
            // Keep working if a synthetic test DB omits the users table.
        }
    }

    /** Reddit stores membership records with the name people had when they wrote them. Parse only unknown people. */
    static void retainedNames(ChatCache.Database db, ChatNames names, String room) throws InterruptedException {
        ChatFailures unreadable = new ChatFailures();
        try (Cursor cursor = db.query("SELECT e.stateKey,e.sender,e.originServerTs,e.content,e.unsignedData,e.prevContent "
                + "FROM event e WHERE e.type='m.room.member' AND e.stateKey IS NOT NULL"
                + (room == null ? "" : " AND e.roomId=" + ChatCache.sqlLiteral(room))
                + " ORDER BY e.originServerTs DESC LIMIT 20000")) {
            while (cursor != null && cursor.moveToNext()) {
                ChatCache.checkCancelled();
                String user = cursor.getString(0);
                if (names.get(user) != null) continue;
                try {
                    String name = ChatNames.retained(user, cursor.getString(1), object(cursor.getString(3)),
                            object(cursor.getString(4)));
                    // The name just before this record changed, for example to a placeholder.
                    if (name.isEmpty()) name = ChatNames.retained(user, "", object(cursor.getString(5)), null);
                    names.offer(user, name, cursor.getLong(2));
                } catch (JSONException bad) {
                    unreadable.add(bad);
                }
            }
        } catch (RuntimeException error) {
            ChatSearch.logFailure("Membership names unavailable", error);
        }
        unreadable.report("Membership names skipped");
    }

    private static JSONObject object(String json) throws JSONException {
        return json == null || json.isEmpty() ? null : new JSONObject(json);
    }
}
