/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mix.extension.shared.requests.Requester;
import app.mix.extension.syncforreddit.oauth.AccessTokens;
import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;
import app.morphe.extension.shared.Utils;

/**
 * Private messages between people. Reddit replaced them with chat: the old ones are a read-only archive
 * and newer ones are copies of chats. Only the archive appears under Legacy PMs; the Inbox leaves both out.
 */
public final class LegacyMessages {
    private static final String TAG = "MixChat";
    private static final String API = "https://oauth.reddit.com/message/";
    /** Both directions: received conversations with their replies, and ones only sent. */
    private static final String[] FOLDERS = {"messages", "sent"};
    private static final int PAGE = 100;
    /** Pages read per folder, enough for years of messages. */
    private static final int MAX_PAGES = 10;
    private static final int TIMEOUT_MS = 15_000;
    /** July 1, 2025, by when Reddit had moved every account to chat. */
    private static final long ROLLOUT_END = 1_751_328_000_000L;
    private static final String CHAT_COPY_SUBJECT = "[direct chat room]";
    private static final ExecutorService IO = Executors.newFixedThreadPool(FOLDERS.length);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private LegacyMessages() {
    }

    /** One conversation, oldest message first. */
    public static final class Conversation {
        public final String id;
        public final String subject;
        /** The other person, or null when Reddit no longer names them. */
        public String other;
        public final List<ChatRepository.Message> messages = new ArrayList<>();

        Conversation(String id, String subject, String other) {
            this.id = id;
            this.subject = subject;
            this.other = other;
        }

        public ChatRepository.Message newest() {
            return messages.get(messages.size() - 1);
        }
    }

    /**
     * Whether an inbox item is a message between people, rather than a comment reply, a mention, or a
     * message from a subreddit or from Reddit itself.
     */
    public static boolean isPersonal(JSONObject thing) {
        if (!"t4".equals(thing.optString("kind"))) return false;
        JSONObject data = thing.optJSONObject("data");
        return data != null && !data.optBoolean("was_comment")
                && data.isNull("subreddit") && data.isNull("distinguished");
    }

    /**
     * The current account's conversations, newest first. Both folders load at once, and [callback] is
     * answered after every page so the list fills in as it loads.
     */
    public interface Listener {
        /** Everything loaded so far, [done] once both folders finish, or an [error]. */
        void loaded(List<Conversation> conversations, boolean done, String error);
    }

    /** [shown] puts Sync's loading line up while it loads, for a screen with nothing to show yet. */
    public static void load(String account, boolean shown, Listener callback) {
        Map<String, Conversation> conversations = new LinkedHashMap<>();
        Map<String, Boolean> seen = new LinkedHashMap<>();
        int[] running = {FOLDERS.length};
        String[] failure = {null};
        for (String folder : FOLDERS) {
            if (shown) MAIN.post(() -> ChatRepository.busy(1));
            IO.execute(() -> {
                try {
                    String token = AccessTokens.current(Utils.getContext());
                    if (token == null) throw new IOException("signed out");
                    String after = null;
                    for (int page = 0; page < MAX_PAGES; page++) {
                        JSONObject data = get(API + folder + ".json?raw_json=1&limit=" + PAGE
                                + (after == null ? "" : "&after=" + after), token).optJSONObject("data");
                        if (data == null) break;
                        JSONArray children = data.optJSONArray("children");
                        List<Conversation> snapshot;
                        synchronized (conversations) {
                            if (children != null) for (int i = 0; i < children.length(); i++)
                                add(children.optJSONObject(i), account, conversations, seen);
                            snapshot = sorted(conversations);
                        }
                        MAIN.post(() -> callback.loaded(snapshot, false, null));
                        after = data.isNull("after") ? null : data.optString("after", null);
                        if (after == null) break;
                    }
                } catch (IOException | JSONException failed) {
                    Log.w(TAG, "legacy messages failed: " + failed.getClass().getSimpleName());
                    failure[0] = "Could not load messages";
                }
                MAIN.post(() -> {
                    if (shown) ChatRepository.busy(-1);
                    if (--running[0] > 0) return;
                    List<Conversation> all;
                    synchronized (conversations) {
                        all = sorted(conversations);
                    }
                    if (failure[0] == null) ChatStore.putLegacy(account, all);
                    callback.loaded(all, true, failure[0]);
                });
            });
        }
    }

    /** The last full list, from the store, handed to [callback] on the main thread. */
    public static void stored(String account, Listener callback) {
        ChatStore.legacy(account, callback);
    }

    /**
     * Copies of [conversations] with messages in order, newest conversation first, leaving out the
     * copies of chats. Reddit sends those as private messages too, so they'd show twice.
     */
    private static List<Conversation> sorted(Map<String, Conversation> conversations) {
        long chats = chatsSince(conversations);
        List<Conversation> list = new ArrayList<>();
        for (Conversation conversation : conversations.values()) {
            Conversation copy = new Conversation(conversation.id, conversation.subject, conversation.other);
            for (ChatRepository.Message message : conversation.messages)
                if (message.timestamp < chats) copy.messages.add(message);
            if (copy.messages.isEmpty()) continue;
            java.util.Collections.sort(copy.messages, (a, b) -> Long.compare(a.timestamp, b.timestamp));
            list.add(copy);
        }
        java.util.Collections.sort(list, (a, b) -> Long.compare(b.newest().timestamp, a.newest().timestamp));
        return list;
    }

    /**
     * When the account's messages became chats. Reddit switched accounts over between the end of March
     * and the end of June 2025, and from then on each chat message also arrives as a private message, the
     * first ones titled "[direct chat room]". Private messages and chat copies look the same otherwise.
     */
    private static long chatsSince(Map<String, Conversation> conversations) {
        long since = ROLLOUT_END;
        for (Conversation conversation : conversations.values())
            if (CHAT_COPY_SUBJECT.equals(conversation.subject))
                for (ChatRepository.Message message : conversation.messages)
                    since = Math.min(since, message.timestamp);
        return since;
    }

    /** Adds a message and the replies listed under it to its conversation. */
    private static void add(JSONObject thing, String account, Map<String, Conversation> conversations,
                            Map<String, Boolean> seen) {
        if (thing == null || !isPersonal(thing)) return;
        JSONObject data = thing.optJSONObject("data");
        String name = data.optString("name");

        if (seen.put(name, true) == null) {
            String first = data.isNull("first_message_name") ? name : data.optString("first_message_name", name);
            String author = data.optString("author", "[deleted]");
            boolean mine = author.equalsIgnoreCase(account);
            String other = mine ? data.optString("dest", null) : author;
            Conversation conversation = conversations.get(first);
            if (conversation == null) {
                conversation = new Conversation(first, data.optString("subject", ""), null);
                conversations.put(first, conversation);
            }
            if ((conversation.other == null || "[deleted]".equals(conversation.other))
                    && other != null && !other.isEmpty() && !other.startsWith("#"))
                conversation.other = other;
            conversation.messages.add(new ChatRepository.Message(name, author, author, null,
                    data.optString("body", ""), data.optLong("created_utc") * 1000L, mine, null,
                    data.optString("body_html", null)));
        }
        JSONObject replies = data.optJSONObject("replies");
        JSONArray children = replies == null || replies.optJSONObject("data") == null ? null
                : replies.optJSONObject("data").optJSONArray("children");
        if (children != null) for (int i = 0; i < children.length(); i++)
            add(children.optJSONObject(i), account, conversations, seen);
    }

    private static JSONObject get(String url, String token) throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Authorization", "bearer " + token);
        String agent = OAuthClientSettings.userAgent();
        if (agent != null && !agent.isEmpty()) connection.setRequestProperty("User-Agent", agent);
        int status = connection.getResponseCode();
        if (status != 200) {
            connection.disconnect();
            throw new IOException("HTTP " + status);
        }
        return Requester.parseJSONObjectAndDisconnect(connection);
    }
}
