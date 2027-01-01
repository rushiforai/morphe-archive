/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Utils;

/**
 * The chats and their newest messages last loaded, per account, so Chat opens at once from what it
 * showed before. It is only ever a copy of what Reddit last sent: each successful load replaces what it
 * covers, so a chat left, a message deleted or edited, or a reaction changed doesn't linger. Kept in
 * Sync's private storage, readable only by Sync.
 */
public final class ChatStore {
    private static final String TAG = "MixChat";
    private static final String DATABASE = "mix_chat.db";
    private static final int VERSION = 3;
    /** Messages kept per chat, enough to open it without waiting. */
    private static final int MESSAGES_PER_ROOM = 200;
    // Writes happen one at a time, off the main thread.
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static Helper helper;
    /** The stored rooms of the last account read, kept in memory as rows read them on every bind. */
    private static String loadedAccount;
    private static final Map<String, Stored> rooms = new LinkedHashMap<>();

    private ChatStore() {
    }

    /** A stored room and the other person in it, when it has one. */
    private static final class Stored {
        final ChatRepository.Room room;
        final String peer;

        Stored(ChatRepository.Room room, String peer) {
            this.room = room;
            this.peer = peer;
        }
    }

    private static final class Helper extends SQLiteOpenHelper {
        Helper(Context context) {
            super(context, DATABASE, null, VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE rooms (account TEXT NOT NULL, id TEXT NOT NULL, title TEXT, preview TEXT,"
                    + " ts INTEGER, avatar TEXT, unread INTEGER, sender TEXT, kind TEXT, peer TEXT, people TEXT,"
                    + " pinned INTEGER, muted INTEGER,"
                    + " PRIMARY KEY (account, id))");
            db.execSQL("CREATE TABLE messages (account TEXT NOT NULL, room TEXT NOT NULL, id TEXT NOT NULL,"
                    + " ts INTEGER, json TEXT, PRIMARY KEY (account, room, id))");
            db.execSQL("CREATE INDEX messages_by_time ON messages (account, room, ts)");
            createLegacy(db);
            createPeople(db);
        }

        private static void createLegacy(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS legacy (account TEXT PRIMARY KEY, json TEXT)");
        }

        private static void createPeople(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS people (account TEXT NOT NULL, person TEXT NOT NULL,"
                    + " avatar TEXT, checked INTEGER, PRIMARY KEY (account, person))");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int from, int to) {
            if (from < 3) {
                createLegacy(db);
                createPeople(db);
                return;
            }
            // Only a copy of what Reddit sends, so a new layout simply starts empty.
            db.execSQL("DROP TABLE IF EXISTS rooms");
            db.execSQL("DROP TABLE IF EXISTS messages");
            onCreate(db);
        }
    }

    private static synchronized SQLiteDatabase db() {
        if (helper == null) {
            Context context = Utils.getContext();
            helper = new Helper(context);
            // The room list this replaces.
            context.getSharedPreferences("mix_chat_rooms", Context.MODE_PRIVATE).edit().clear().apply();
        }
        return helper.getWritableDatabase();
    }

    private static String key(String account) {
        return account == null ? "" : account.toLowerCase(Locale.ROOT);
    }

    /** Loads [account]'s rooms into memory the first time they're needed. */
    private static void load(String account) {
        String owner = key(account);
        if (owner.equals(loadedAccount)) return;
        rooms.clear();
        loadedAccount = owner;
        try (Cursor cursor = db().query("rooms", null, "account = ?", new String[]{owner}, null, null, "ts DESC")) {
            while (cursor.moveToNext()) {
                ChatRepository.Room room = new ChatRepository.Room(text(cursor, "id"), text(cursor, "title"),
                        text(cursor, "preview"), cursor.getLong(cursor.getColumnIndexOrThrow("ts")),
                        text(cursor, "avatar"), cursor.getInt(cursor.getColumnIndexOrThrow("unread")),
                        text(cursor, "sender"), orEmpty(text(cursor, "kind")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("pinned")) != 0,
                        cursor.getInt(cursor.getColumnIndexOrThrow("muted")) != 0);
                JSONArray people = array(text(cursor, "people"));
                for (int i = 0; i < people.length(); i++) room.people.add(people.optString(i));
                rooms.put(room.id, new Stored(room, text(cursor, "peer")));
            }
        } catch (RuntimeException unreadable) {
            Log.w(TAG, "chat store unreadable: " + unreadable.getClass().getSimpleName());
        }
    }

    /** Every stored room of [account], newest first. */
    public static synchronized List<ChatRepository.Room> rooms(String account) {
        load(account);
        List<ChatRepository.Room> all = new ArrayList<>();
        for (Stored stored : rooms.values()) all.add(stored.room);
        return all;
    }

    public static synchronized ChatRepository.Room room(String account, String roomId) {
        load(account);
        Stored stored = rooms.get(roomId);
        return stored == null ? null : stored.room;
    }

    /** The other person of the one-to-one chat [roomId], as last worked out, or null. */
    static synchronized String peer(String account, String roomId) {
        load(account);
        Stored stored = rooms.get(roomId);
        return stored == null || stored.peer == null || stored.peer.isEmpty() ? null : stored.peer;
    }

    /**
     * Takes a full room list from the sync, which is the truth for which chats exist. Rooms it no
     * longer lists are forgotten with their messages. A room the sync left unnamed or undated keeps the
     * name, time, preview and kind stored for it, so it doesn't show as an id or sort to the bottom.
     */
    public static synchronized List<ChatRepository.Room> replace(String account, List<ChatRepository.Room> live,
                                                               long startedAt) {
        load(account);
        List<ChatRepository.Room> merged = new ArrayList<>();
        Map<String, Stored> next = new LinkedHashMap<>();
        for (ChatRepository.Room room : live) {
            Stored known = rooms.get(room.id);
            ChatRepository.Room filled = known == null ? room : fill(room, known.room, startedAt);
            merged.add(filled);
            next.put(filled.id, new Stored(filled, peerOf(filled.id, known)));
        }
        Set<String> gone = new HashSet<>(rooms.keySet());
        gone.removeAll(next.keySet());
        rooms.clear();
        rooms.putAll(next);
        List<Stored> snapshot = new ArrayList<>(next.values());
        String owner = key(account);
        WRITER.execute(() -> write(owner, snapshot, gone));
        return merged;
    }

    /** Saves a confirmed send before the next room sync arrives. */
    static synchronized void recordSent(String account, String roomId, String preview, long timestamp) {
        ChatRepository.Room room = room(account, roomId);
        if (room == null || room.isRequest() || room.timestamp > timestamp) return;
        ChatRepository.Room updated = new ChatRepository.Room(room.id, room.title, preview, timestamp,
                room.avatar, room.unread, account, room.kind, room.pinned, room.muted);
        updated.people.addAll(room.people);
        put(account, updated);
    }

    /** Stores a room worked out after the sync, such as its name, time or other person. */
    public static synchronized void put(String account, ChatRepository.Room room) {
        load(account);
        Stored known = rooms.get(room.id);
        ChatRepository.Room filled = known == null ? room : fill(room, known.room, Long.MAX_VALUE);
        Stored stored = new Stored(filled, peerOf(room.id, known));
        rooms.put(room.id, stored);
        String owner = key(account);
        WRITER.execute(() -> write(owner, Collections.singletonList(stored), Collections.emptySet()));
    }

    private static String peerOf(String roomId, Stored known) {
        String peer = ChatRepository.sessionPeer(roomId);
        return peer != null ? peer : known == null ? null : known.peer;
    }

    /** [room] with whatever it lacks taken from [known]. */
    private static ChatRepository.Room fill(ChatRepository.Room room, ChatRepository.Room known, long startedAt) {
        boolean named = !room.title.equals(room.id);
        boolean dated = room.timestamp > 0;
        // A sync already in flight must not replace activity recorded after it started.
        boolean useLive = dated && !(known.timestamp >= startedAt && known.timestamp > room.timestamp);
        ChatRepository.Room filled = new ChatRepository.Room(room.id, named ? room.title : known.title,
                useLive ? room.preview : known.preview, useLive ? room.timestamp : known.timestamp,
                room.avatar != null && !room.avatar.isEmpty() ? room.avatar : known.avatar,
                dated ? room.unread : known.unread, useLive ? room.sender : known.sender,
                // An accepted request is listed as joined with no kind, so it must not stay a request.
                room.kind.isEmpty() && !known.isRequest() ? known.kind : room.kind, room.pinned, room.muted);
        filled.people.addAll(room.people.isEmpty() ? known.people : room.people);
        return filled;
    }

    private static void write(String owner, List<Stored> stored, Set<String> gone) {
        try {
            SQLiteDatabase db = db();
            db.beginTransaction();
            try {
                for (String id : gone) {
                    db.delete("rooms", "account = ? AND id = ?", new String[]{owner, id});
                    db.delete("messages", "account = ? AND room = ?", new String[]{owner, id});
                }
                for (Stored entry : stored) {
                    ChatRepository.Room room = entry.room;
                    // An unnamed room has nothing worth keeping yet.
                    if (room.title.equals(room.id)) continue;
                    ContentValues values = new ContentValues();
                    values.put("account", owner);
                    values.put("id", room.id);
                    values.put("title", room.title);
                    values.put("preview", room.preview);
                    values.put("ts", room.timestamp);
                    values.put("avatar", room.avatar);
                    values.put("unread", room.unread);
                    values.put("sender", room.sender);
                    values.put("kind", room.kind);
                    values.put("peer", entry.peer);
                    values.put("people", new JSONArray(room.people).toString());
                    values.put("pinned", room.pinned ? 1 : 0);
                    values.put("muted", room.muted ? 1 : 0);
                    db.insertWithOnConflict("rooms", null, values, SQLiteDatabase.CONFLICT_REPLACE);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (RuntimeException failed) {
            Log.w(TAG, "chat store write failed: " + failed.getClass().getSimpleName());
        }
    }

    public static final class SearchHit {
        public final String roomId;
        public final ChatRepository.Message message;

        SearchHit(String roomId, ChatRepository.Message message) {
            this.roomId = roomId;
            this.message = message;
        }
    }

    /** Search only this account's stored messages; network history is scanned separately on submit. */
    public static void search(String account, String roomId, String query,
                              ChatRepository.Callback<List<SearchHit>> callback) {
        String owner = key(account);
        String needle = query.toLowerCase(Locale.ROOT);
        WRITER.execute(() -> {
            List<SearchHit> hits = new ArrayList<>();
            String selection = "account = ?" + (roomId == null ? "" : " AND room = ?");
            String[] args = roomId == null ? new String[]{owner} : new String[]{owner, roomId};
            try (Cursor cursor = db().query("messages", new String[]{"room", "json"}, selection, args,
                    null, null, "ts DESC")) {
                while (cursor.moveToNext()) {
                    ChatRepository.Message message = message(cursor.getString(1));
                    if (message != null && (message.body.toLowerCase(Locale.ROOT).contains(needle)
                            || message.senderName.toLowerCase(Locale.ROOT).contains(needle)))
                        hits.add(new SearchHit(cursor.getString(0), message));
                }
            } catch (RuntimeException unreadable) {
                Log.w(TAG, "chat search unreadable: " + unreadable.getClass().getSimpleName());
            }
            MAIN.post(() -> callback.complete(hits, null));
        });
    }

    /** [roomId]'s stored messages, oldest first, handed to [callback] on the main thread. */
    public static void messages(String account, String roomId, ChatRepository.Callback<List<ChatRepository.Message>> callback) {
        String owner = key(account);
        WRITER.execute(() -> {
            List<ChatRepository.Message> messages = new ArrayList<>();
            try (Cursor cursor = db().query("messages", new String[]{"json"}, "account = ? AND room = ?",
                    new String[]{owner, roomId}, null, null, "ts ASC")) {
                while (cursor.moveToNext()) {
                    ChatRepository.Message message = message(cursor.getString(0));
                    if (message != null) messages.add(message);
                }
            } catch (RuntimeException unreadable) {
                Log.w(TAG, "chat store unreadable: " + unreadable.getClass().getSimpleName());
            }
            MAIN.post(() -> callback.complete(messages, null));
        });
    }

    /**
     * Stores a page of [roomId]'s messages. The [newest] page is the truth for the time it covers, so a
     * stored message in that span that it no longer has was deleted and is dropped. Only the newest
     * messages are kept.
     */
    public static void putMessages(String account, String roomId, List<ChatRepository.Message> page, boolean newest) {
        if (page.isEmpty()) return;
        String owner = key(account);
        List<ChatRepository.Message> copy = new ArrayList<>(page);
        WRITER.execute(() -> {
            try {
                SQLiteDatabase db = db();
                db.beginTransaction();
                try {
                    if (newest) {
                        long oldest = Long.MAX_VALUE;
                        for (ChatRepository.Message message : copy) oldest = Math.min(oldest, message.timestamp);
                        db.delete("messages", "account = ? AND room = ? AND ts >= ?",
                                new String[]{owner, roomId, String.valueOf(oldest)});
                    }
                    for (ChatRepository.Message message : copy) {
                        if (message.id.isEmpty()) continue;
                        ContentValues values = new ContentValues();
                        values.put("account", owner);
                        values.put("room", roomId);
                        values.put("id", message.id);
                        values.put("ts", message.timestamp);
                        values.put("json", json(message).toString());
                        db.insertWithOnConflict("messages", null, values, SQLiteDatabase.CONFLICT_REPLACE);
                    }
                    db.delete("messages", "account = ? AND room = ? AND id NOT IN (SELECT id FROM messages"
                                    + " WHERE account = ? AND room = ? ORDER BY ts DESC LIMIT " + MESSAGES_PER_ROOM + ")",
                            new String[]{owner, roomId, owner, roomId});
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }
            } catch (RuntimeException | JSONException failed) {
                Log.w(TAG, "chat store write failed: " + failed.getClass().getSimpleName());
            }
        });
    }

    /** Forgets [account]'s chats, as when its web session is cleared. */
    public static synchronized void forget(String account) {
        String owner = key(account);
        if (owner.equals(loadedAccount)) loadedAccount = null;
        rooms.clear();
        WRITER.execute(() -> {
            try {
                db().delete("rooms", "account = ?", new String[]{owner});
                db().delete("messages", "account = ?", new String[]{owner});
                db().delete("legacy", "account = ?", new String[]{owner});
                db().delete("people", "account = ?", new String[]{owner});
            } catch (RuntimeException failed) {
                Log.w(TAG, "chat store clear failed: " + failed.getClass().getSimpleName());
            }
        });
    }

    /** A person's profile picture, empty for none, and when Reddit was last asked for it. */
    static final class Person {
        final String avatar;
        final long checked;

        Person(String avatar, long checked) {
            this.avatar = avatar;
            this.checked = checked;
        }
    }

    /** The profile pictures [account] has looked up, by chat user id or {@code u/name}. */
    static Map<String, Person> people(String account) {
        Map<String, Person> people = new java.util.HashMap<>();
        try (Cursor cursor = db().query("people", new String[]{"person", "avatar", "checked"}, "account = ?",
                new String[]{key(account)}, null, null, null)) {
            while (cursor.moveToNext()) people.put(cursor.getString(0), new Person(orEmpty(cursor.getString(1)), cursor.getLong(2)));
        } catch (RuntimeException failed) {
            Log.w(TAG, "chat store read failed: " + failed.getClass().getSimpleName());
        }
        return people;
    }

    static void putPerson(String account, String person, String avatar) {
        String owner = key(account);
        long now = System.currentTimeMillis();
        WRITER.execute(() -> {
            try {
                ContentValues values = new ContentValues();
                values.put("account", owner);
                values.put("person", person);
                values.put("avatar", avatar);
                values.put("checked", now);
                db().insertWithOnConflict("people", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            } catch (RuntimeException failed) {
                Log.w(TAG, "chat store write failed: " + failed.getClass().getSimpleName());
            }
        });
    }

    /**
     * Keeps [account]'s legacy private messages. They no longer change, so the last full load is what
     * opens next time while a fresh one runs.
     */
    static void putLegacy(String account, List<LegacyMessages.Conversation> conversations) {
        String owner = key(account);
        WRITER.execute(() -> {
            try {
                JSONArray all = new JSONArray();
                for (LegacyMessages.Conversation conversation : conversations) {
                    JSONArray messages = new JSONArray();
                    for (ChatRepository.Message message : conversation.messages) messages.put(json(message));
                    all.put(new JSONObject().put("id", conversation.id).put("subject", conversation.subject)
                            .putOpt("other", conversation.other).put("messages", messages));
                }
                ContentValues values = new ContentValues();
                values.put("account", owner);
                values.put("json", all.toString());
                db().insertWithOnConflict("legacy", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            } catch (RuntimeException | JSONException failed) {
                Log.w(TAG, "chat store write failed: " + failed.getClass().getSimpleName());
            }
        });
    }

    /** [account]'s stored legacy private messages, empty when none, on the main thread. */
    static void legacy(String account, LegacyMessages.Listener callback) {
        String owner = key(account);
        WRITER.execute(() -> {
            List<LegacyMessages.Conversation> conversations = new ArrayList<>();
            try (Cursor cursor = db().query("legacy", new String[]{"json"}, "account = ?", new String[]{owner},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    JSONArray all = new JSONArray(cursor.getString(0));
                    for (int i = 0; i < all.length(); i++) {
                        JSONObject entry = all.getJSONObject(i);
                        LegacyMessages.Conversation conversation = new LegacyMessages.Conversation(
                                entry.getString("id"), entry.optString("subject"), entry.optString("other", null));
                        JSONArray messages = entry.getJSONArray("messages");
                        for (int j = 0; j < messages.length(); j++) {
                            ChatRepository.Message message = message(messages.getJSONObject(j).toString());
                            if (message != null) conversation.messages.add(message);
                        }
                        if (!conversation.messages.isEmpty()) conversations.add(conversation);
                    }
                }
            } catch (RuntimeException | JSONException unreadable) {
                Log.w(TAG, "chat store unreadable: " + unreadable.getClass().getSimpleName());
            }
            MAIN.post(() -> callback.loaded(conversations, false, null));
        });
    }

    private static JSONObject json(ChatRepository.Message message) throws JSONException {
        JSONObject json = new JSONObject().put("id", message.id).put("sender", message.sender)
                .put("name", message.senderName).putOpt("avatar", message.avatar).put("body", message.body)
                .put("ts", message.timestamp).put("mine", message.mine).putOpt("reply", message.replyId)
                .putOpt("html", message.html).putOpt("richText", message.richText)
                .put("reactions", new JSONObject(message.reactions))
                .put("own", new JSONObject(message.myReactions));
        if (message.threadReplies > 0) json.put("thread", message.threadReplies);
        if (message.media != null) json.put("media", new JSONObject().put("url", message.media.url)
                .put("w", message.media.width).put("h", message.media.height).put("sticker", message.media.sticker));
        return json;
    }

    private static ChatRepository.Message message(String raw) {
        try {
            JSONObject json = new JSONObject(raw);
            String html = json.optString("html", null);
            String richText = json.optString("richText", null);
            // Older builds saved RTJSON in the HTML field without its format.
            if (richText == null && html != null && html.trim().startsWith("{")) {
                richText = html;
                html = null;
            }
            ChatRepository.Message message = new ChatRepository.Message(json.getString("id"),
                    json.optString("sender"), json.optString("name"), json.optString("avatar", null),
                    json.optString("body"), json.optLong("ts"), json.optBoolean("mine"),
                    json.optString("reply", null), html, richText);
            JSONObject reactions = json.optJSONObject("reactions");
            if (reactions != null) for (java.util.Iterator<String> it = reactions.keys(); it.hasNext(); ) {
                String reaction = it.next();
                message.reactions.put(reaction, reactions.optInt(reaction));
            }
            JSONObject own = json.optJSONObject("own");
            if (own != null) for (java.util.Iterator<String> it = own.keys(); it.hasNext(); ) {
                String reaction = it.next();
                message.myReactions.put(reaction, own.optString(reaction));
            }
            message.threadReplies = json.optInt("thread");
            JSONObject media = json.optJSONObject("media");
            if (media != null) message.media = new ChatRepository.Media(media.optString("url"),
                    media.optInt("w"), media.optInt("h"), media.optBoolean("sticker"));
            return message;
        } catch (JSONException unreadable) {
            return null;
        }
    }

    private static String text(Cursor cursor, String column) {
        int index = cursor.getColumnIndexOrThrow(column);
        return cursor.isNull(index) ? null : cursor.getString(index);
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }

    private static JSONArray array(String raw) {
        try {
            return raw == null ? new JSONArray() : new JSONArray(raw);
        } catch (JSONException unreadable) {
            return new JSONArray();
        }
    }
}
