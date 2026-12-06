/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.morphe.extension.shared.Utils;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;

/**
 * Reddit chat's change feed, read like Reddit's app does: one request at a time waits on the server
 * until something happens, then the next continues from where it ended. Screens listen while shown,
 * and anything else, such as notifications, can listen or catch up with {@link #catchUp}. Where the
 * feed is up to is kept per account, so a later catch-up starts where the last one ended.
 */
public final class ChatFeed {
    private static final String TAG = "MixChat";
    private static final String STORE = "mix_chat_feed";
    // How long the server holds a request open when nothing happens.
    private static final int WAIT_MS = 30_000;
    private static final long RETRY_MS = 2_000;
    private static final long RETRY_MAX_MS = 60_000;
    // The first request only needs where the feed is up to, not every chat's history.
    private static final String START_FILTER =
            "{\"room\":{\"timeline\":{\"limit\":1},\"state\":{\"lazy_load_members\":true}},\"presence\":{\"types\":[]}}";
    private static final OkHttpClient HTTP = ChatRepository.http().newBuilder()
            .callTimeout(WAIT_MS + 20_000, TimeUnit.MILLISECONDS)
            .readTimeout(WAIT_MS + 15_000, TimeUnit.MILLISECONDS).build();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** What one read of the feed brought. */
    public static final class Changes {
        /** Chats with new messages, reactions, edits or deletions. */
        public final Set<String> rooms = new HashSet<>();
        /** Whether the chat list changed: a new chat or request, one left, pinned, hidden or read. */
        public boolean list;
        /** New messages from other people, oldest first. */
        public final List<Incoming> messages = new ArrayList<>();
        /** Each changed chat's unread count, as the server reports it. */
        public final Map<String, Integer> unread = new HashMap<>();
        /** Each changed chat's newest message, anyone's, for its row in the list. */
        public final Map<String, ChatRepository.Message> latest = new HashMap<>();
        /**
         * Whether the list changed in a way the above can't show: a new chat or request, one left,
         * pinned or hidden. The list is then loaded again.
         */
        public boolean structure;

        boolean empty() {
            return rooms.isEmpty() && !list;
        }
    }

    /** A new message from someone else, in [room]. */
    public static final class Incoming {
        public final String room;
        public final ChatRepository.Message message;
        /** [room] as a new request, not yet accepted, or null for a message in a chat. */
        public final ChatRepository.Room request;

        Incoming(String room, ChatRepository.Message message, ChatRepository.Room request) {
            this.room = room;
            this.message = message;
            this.request = request;
        }
    }

    /** Told of what the feed brings, on the main thread. */
    public interface Listener {
        void changed(Changes changes);
    }

    // Main thread only.
    private static final List<Listener> LISTENERS = new ArrayList<>();
    private static Thread following;
    private static String followedAccount;

    private ChatFeed() {
    }

    /**
     * Adds or removes [listener]. While any is added, the feed is followed for [account]. Main thread
     * only.
     */
    public static void listen(String account, Listener listener, boolean add) {
        if (add) {
            if (!LISTENERS.contains(listener)) LISTENERS.add(listener);
        } else LISTENERS.remove(listener);
        if (LISTENERS.isEmpty() || account == null) return;
        if (following != null && account.equalsIgnoreCase(followedAccount)) return;
        followedAccount = account;
        Thread thread = new Thread(() -> follow(account), "MixChatFeed");
        thread.setDaemon(true);
        following = thread;
        thread.start();
    }

    /**
     * Reads what changed since the feed was last read for [account], selected or not, without waiting,
     * for work that runs without a screen such as notifications. Null when that account has no website
     * login or the server can't be reached. Not on the main thread.
     */
    public static Changes catchUp(String account) {
        try {
            ChatRepository.Session session = ChatRepository.session(account);
            try {
                return read(session, 0);
            } catch (ChatRepository.HttpError rejected) {
                if (rejected.status != 401 && !rejected.unknownToken) throw rejected;
                return read(ChatRepository.renew(session), 0);
            }
        } catch (ChatRepository.HttpError rejected) {
            Log.i(TAG, "feed catch-up status=" + rejected.status);
            return null;
        } catch (IOException | JSONException unavailable) {
            Log.i(TAG, "feed catch-up unavailable: " + unavailable.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * Whether a chat screen is following [account]'s feed now. A catch-up then would take changes the
     * screen is about to show, so it is left to the screen.
     */
    public static boolean followed(String account) {
        return following != null && account != null && account.equalsIgnoreCase(followedAccount);
    }

    /**
     * A full chat list load. The feed starts where it ended when it has no saved position, and its
     * newest events count as seen, so they aren't reported as new.
     */
    static void started(ChatRepository.Session session, JSONObject sync) {
        synchronized (marks(session)) {
            seen(session, sync, null);
            String next = sync.optString("next_batch", "");
            if (!next.isEmpty() && position(session) == null) save(session, next);
        }
    }

    private static void follow(String account) {
        long retry = RETRY_MS;
        while (listening(account)) {
            ChatRepository.Session session = null;
            try {
                session = ChatRepository.ensure(account);
                Changes changes = read(session, WAIT_MS);
                retry = RETRY_MS;
                if (changes == null || changes.empty()) continue;
                MAIN.post(() -> {
                    for (Listener listener : new ArrayList<>(LISTENERS)) listener.changed(changes);
                });
            } catch (ChatRepository.HttpError rejected) {
                if (rejected.status == 401 || rejected.unknownToken) {
                    try {
                        ChatRepository.renew(session);
                        continue;
                    } catch (IOException | JSONException notRenewed) {
                        break;
                    }
                }
                Log.i(TAG, "feed status=" + rejected.status);
                ChatRepository.sleep(retry);
                retry = Math.min(retry * 2, RETRY_MAX_MS);
            } catch (IOException | JSONException failed) {
                // Not signed in to Chat yet, or no network: try again later.
                Log.i(TAG, "feed paused: " + failed.getClass().getSimpleName());
                ChatRepository.sleep(retry);
                retry = Math.min(retry * 2, RETRY_MAX_MS);
            }
        }
        Thread self = Thread.currentThread();
        MAIN.post(() -> {
            if (following == self) following = null;
        });
    }

    /** Whether this thread should keep following, asked of the main thread which owns the listeners. */
    private static boolean listening(String account) {
        if (!account.equalsIgnoreCase(CurrentAccount.name())) {
            MAIN.post(() -> following = null);
            return false;
        }
        java.util.concurrent.CountDownLatch answered = new java.util.concurrent.CountDownLatch(1);
        boolean[] keep = {false};
        Thread self = Thread.currentThread();
        MAIN.post(() -> {
            keep[0] = following == self && !LISTENERS.isEmpty();
            if (!keep[0] && following == self) following = null;
            answered.countDown();
        });
        try {
            answered.await();
        } catch (InterruptedException interrupted) {
            return false;
        }
        return keep[0];
    }

    /**
     * Reads the feed from its saved position, waiting up to [waitMs] for something to happen. With no
     * saved position it only learns where the feed is up to, and reports nothing.
     */
    private static Changes read(ChatRepository.Session session, int waitMs) throws IOException, JSONException {
        String since = position(session);
        HttpUrl.Builder target = ChatRepository.url("sync");
        if (since == null) target.addQueryParameter("filter", START_FILTER).addQueryParameter("timeout", "0");
        else target.addQueryParameter("since", since).addQueryParameter("timeout", String.valueOf(waitMs));
        JSONObject sync = ChatRepository.execute(HTTP, new Request.Builder().url(target.build())
                .header("Authorization", "Bearer " + session.accessToken).build());
        synchronized (marks(session)) {
            String next = sync.optString("next_batch", "");
            if (!next.isEmpty()) save(session, next);
            if (since == null) {
                seen(session, sync, null);
                return null;
            }
            Changes changes = new Changes();
            seen(session, sync, changes);
            return changes;
        }
    }

    /**
     * Notes the newest event of each chat in [sync] as seen. Reddit's server can send a chat's latest
     * events again, so only events newer than what was seen go into [changes], when given.
     */
    private static void seen(ChatRepository.Session session, JSONObject sync, Changes changes) {
        Map<String, Long> marks = marks(session);
        boolean moved = false;
        JSONObject rooms = sync.optJSONObject("rooms");
        JSONObject joined = rooms == null ? null : rooms.optJSONObject("join");
        if (joined != null) for (java.util.Iterator<String> it = joined.keys(); it.hasNext(); ) {
            String id = it.next();
            JSONObject room = joined.optJSONObject(id);
            JSONObject timeline = room == null ? null : room.optJSONObject("timeline");
            JSONArray events = timeline == null ? null : timeline.optJSONArray("events");
            if (events == null) continue;
            long mark = ChatRepository.valueOr(marks, id, 0L);
            long newest = mark;
            JSONArray fresh = new JSONArray();
            for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.optJSONObject(i);
                long time = event == null ? 0 : event.optLong("origin_server_ts", 0);
                if (time <= mark) continue;
                fresh.put(event);
                newest = Math.max(newest, time);
            }
            if (newest > mark) {
                marks.put(id, newest);
                moved = true;
            }
            if (changes != null && fresh.length() > 0) report(session, id, fresh, changes);
        }
        // A request is reported once, when it first arrives.
        JSONObject invites = rooms == null ? null : rooms.optJSONObject("invite");
        JSONObject peeks = rooms == null ? null : rooms.optJSONObject("peek");
        if (invites != null) for (java.util.Iterator<String> it = invites.keys(); it.hasNext(); ) {
            String id = it.next();
            if (marks.containsKey(id)) continue;
            marks.put(id, System.currentTimeMillis());
            moved = true;
            if (changes == null) continue;
            JSONObject invited = invites.optJSONObject(id);
            ChatRepository.Message message = ChatRepository.request(session, invited,
                    peeks == null ? null : peeks.optJSONObject(id));
            if (message != null) changes.messages.add(
                    new Incoming(id, message, ChatRepository.requestRoom(id, invited, message)));
        }
        if (moved) saveMarks(session, marks);
        if (changes == null) return;
        if (joined != null) for (java.util.Iterator<String> it = joined.keys(); it.hasNext(); ) {
            String id = it.next();
            JSONObject room = joined.optJSONObject(id);
            if (room == null) continue;
            JSONObject counts = room.optJSONObject("unread_notifications");
            if (counts != null) {
                int count = counts.optInt("notification_count", 0);
                changes.unread.put(id, count);
                Integer known = UNREAD.put(key(session) + '\u0000' + id, count);
                // Read elsewhere, such as in Reddit's app.
                if (known != null && known != count) changes.list = true;
            }
            // A hide changes the list without a new event in the chat.
            if (hasEvent(room, "account_data", ChatRepository.HIDDEN_EVENT)) changes.structure = true;
        }
        if (rooms != null && (nonEmpty(rooms, "invite") || nonEmpty(rooms, "leave"))) changes.structure = true;
        // Pins and mutes are account data.
        if (hasEvents(sync, "account_data")) changes.structure = true;
        if (changes.structure) changes.list = true;
    }

    private static void report(ChatRepository.Session session, String id, JSONArray events, Changes changes) {
        changes.rooms.add(id);
        changes.list = true;
        // A chat not loaded since Sync started, or another account's, has no member names yet.
        Map<String, String> names = new HashMap<>(ChatRepository.valueOr(session.roomMembers, id, Collections.emptyMap()));
        ChatRepository.fillNames(session, events, names);
        Map<String, String> avatars = ChatRepository.valueOr(session.roomMemberAvatars, id, Collections.emptyMap());
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !ChatRepository.isMessage(event)) continue;
            ChatRepository.Message message = ChatRepository.message(event, names, avatars, session.userId);
            if (message == null) continue;
            changes.latest.put(id, message);
            if (!message.mine) changes.messages.add(new Incoming(id, message, null));
        }
    }

    /** Section names and event types only, for the probe. */
    private static String shape(JSONObject sync) {
        StringBuilder out = new StringBuilder();
        for (java.util.Iterator<String> it = sync.keys(); it.hasNext(); ) {
            String name = it.next();
            if ("next_batch".equals(name)) continue;
            Object value = sync.opt(name);
            out.append(name).append('[');
            if ("rooms".equals(name) && value instanceof JSONObject) {
                JSONObject rooms = (JSONObject) value;
                for (java.util.Iterator<String> kinds = rooms.keys(); kinds.hasNext(); ) {
                    String kind = kinds.next();
                    JSONObject group = rooms.optJSONObject(kind);
                    out.append(kind).append('=').append(group == null ? 0 : group.length()).append('{');
                    if (group != null) for (java.util.Iterator<String> ids = group.keys(); ids.hasNext(); ) {
                        JSONObject room = group.optJSONObject(ids.next());
                        if (room == null) continue;
                        for (java.util.Iterator<String> parts = room.keys(); parts.hasNext(); ) {
                            String part = parts.next();
                            out.append(part);
                            JSONObject section = room.optJSONObject(part);
                            JSONArray events = section == null ? null : section.optJSONArray("events");
                            if (events != null) {
                                out.append('(');
                                for (int i = 0; i < events.length(); i++)
                                    out.append(events.optJSONObject(i) == null ? "?" : events.optJSONObject(i).optString("type")).append(' ');
                                out.append(')');
                            }
                            out.append(',');
                        }
                        out.append(';');
                    }
                    out.append('}');
                }
            } else if (value instanceof JSONObject) {
                JSONArray events = ((JSONObject) value).optJSONArray("events");
                if (events != null) for (int i = 0; i < events.length(); i++)
                    out.append(events.optJSONObject(i) == null ? "?" : events.optJSONObject(i).optString("type")).append(' ');
                else out.append(((JSONObject) value).length());
            }
            out.append("] ");
        }
        return out.toString();
    }

    private static boolean hasEvent(JSONObject parent, String name, String type) {
        JSONObject section = parent.optJSONObject(name);
        JSONArray events = section == null ? null : section.optJSONArray("events");
        if (events != null) for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event != null && type.equals(event.optString("type"))) return true;
        }
        return false;
    }

    private static boolean hasEvents(JSONObject parent, String name) {
        JSONObject section = parent.optJSONObject(name);
        JSONArray events = section == null ? null : section.optJSONArray("events");
        return events != null && events.length() > 0;
    }

    private static boolean nonEmpty(JSONObject parent, String name) {
        JSONObject section = parent.optJSONObject(name);
        return section != null && section.length() > 0;
    }

    /** Each chat's unread count last reported, by account and chat. */
    private static final Map<String, Integer> UNREAD = new java.util.concurrent.ConcurrentHashMap<>();
    /** Each account's newest seen event time per chat, read once from storage. */
    private static final java.util.concurrent.ConcurrentHashMap<String, Map<String, Long>> MARKS =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static Map<String, Long> marks(ChatRepository.Session session) {
        String key = key(session);
        Map<String, Long> known = MARKS.get(key);
        if (known != null) return known;
        Map<String, Long> loaded = new HashMap<>();
        try {
            JSONObject stored = new JSONObject(store().getString("marks\u0000" + key, "{}"));
            for (java.util.Iterator<String> it = stored.keys(); it.hasNext(); ) {
                String room = it.next();
                loaded.put(room, stored.optLong(room));
            }
        } catch (JSONException unreadable) {
            Log.i(TAG, "feed marks unreadable");
        }
        known = MARKS.putIfAbsent(key, loaded);
        return known != null ? known : loaded;
    }

    private static void saveMarks(ChatRepository.Session session, Map<String, Long> marks) {
        store().edit().putString("marks\u0000" + key(session), new JSONObject(marks).toString()).apply();
    }

    private static String position(ChatRepository.Session session) {
        if (session.since == null) session.since = store().getString(key(session), null);
        return session.since;
    }

    private static void save(ChatRepository.Session session, String next) {
        session.since = next;
        store().edit().putString(key(session), next).apply();
    }

    /** Positions belong to a chat sign-in, so a new one starts fresh. */
    private static String key(ChatRepository.Session session) {
        return session.account.toLowerCase(Locale.ROOT) + '\u0000' + session.userId;
    }

    private static SharedPreferences store() {
        return Utils.getContext().getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }
}
