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

import app.mix.extension.syncforreddit.web.WebChatBridge;
import app.mix.extension.syncforreddit.web.WebViewTransport;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import app.mix.extension.syncforreddit.CurrentAccount;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Native Matrix client for Reddit chat, authenticated with Sync's selected account.
 */
public final class ChatRepository {
    private static final String TAG = "MixChat";
    private static final String BASE = "https://matrix.redditspace.com/_matrix/client/v3/";

    private static final String MEDIA = "https://matrix.redditspace.com/_matrix/media/v3/";
    private static final String MXC_PREFIX = "mxc://";
    private static final String MEDIA_CUSTOM = "https://matrix.redditspace.com/_matrix/media/custom/";
    private static final String MESSAGE_EVENT = "m.room.message";
    private static final String STICKER_EVENT = "m.sticker";
    private static final String SPAM_EVENT = "com.reddit.invite_spam_status";
    private static final String CHAT_TYPE_EVENT = "com.reddit.chat.type";
    private static final String MIGRATION_EVENT = "com.reddit.matrix.room.migration";
    static final String HIDDEN_EVENT = "com.reddit.hidden_chat";
    private static final String MEMBER_EVENT = "m.room.member";
    private static final String NAME_EVENT = "m.room.name";
    private static final String AVATAR_EVENT = "m.room.avatar";
    private static final String CREATE_EVENT = "m.room.create";
    private static final String PINNED_EVENT = "com.reddit.pinned_rooms";

    private static final int PAGE_LIMIT = 50;
    private static final int THUMBNAIL_PX = 96;
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .callTimeout(20, TimeUnit.SECONDS).addInterceptor(ChatRepository::asWebsite).build();
    private static final ExecutorService IO = Executors.newFixedThreadPool(4);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.concurrent.ScheduledExecutorService PROFILES =
            Executors.newSingleThreadScheduledExecutor();
    private static final Map<String, String> PROFILE_AVATARS = new HashMap<>();
    /** When each of PROFILE_AVATARS was last asked of Reddit. */
    private static final Map<String, Long> PROFILE_CHECKED = new HashMap<>();
    /** Accounts whose stored profile pictures are in PROFILE_AVATARS. */
    private static final java.util.Set<String> PEOPLE_LOADED = new java.util.HashSet<>();
    private static final long PROFILE_RECHECK_MS = TimeUnit.DAYS.toMillis(7);
    /** Reddit usernames of chat user ids the chat server left unnamed. */
    private static final Map<String, String> REDDIT_NAMES = new HashMap<>();
    private static final String DELETED_NAME = "[deleted]";
    // Account ids per name lookup, as Reddit's account lookup takes.
    private static final int NAME_BATCH = 100;
    private static final Map<String, List<Callback<String>>> AVATAR_WAITERS = new HashMap<>();
    /** Account ids waiting for the next batched profile lookup, with their cache keys. */
    private static final Map<String, String> AVATAR_BATCH = new java.util.LinkedHashMap<>();
    private static final long AVATAR_BATCH_DELAY_MS = 100;
    private static final int AVATAR_BATCH_MAX = 100;
    /** The picture Reddit's chat shows for deleted accounts, which is also how a deleted account is told apart. */
    public static final String DELETED_AVATAR =
            "https://www.redditstatic.com/chat-web/images/deleted-user-YA55LM5U.png";
    // Read without a lock: opening a session holds OPENING for as long as the network takes, and list
    // rows on the main thread read the session.
    private static volatile Session session;
    private static final Object OPENING = new Object();
    private static boolean legacySessionsRemoved;
    /** Sessions of accounts that aren't selected, for work such as notifications. */
    private static final Map<String, Session> OTHER_SESSIONS = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile String browserAgent;
    private static final String MATRIX_HOST = "matrix.redditspace.com";
    private static final String WEBSITE_ORIGIN = "https://www.reddit.com";

    public static final String REQUEST = "request";
    /** A request Reddit marked as spam or unverified, shown apart like Reddit's "Additional requests". */
    public static final String SPAM_REQUEST = "request_spam";
    /** A request turned down by leaving it, listed under Requests' Closed filter. */
    public static final String CLOSED_REQUEST = "request_closed";
    /** A request hidden, as Ignore does for one-to-one requests, listed under Requests' Hidden filter. */
    public static final String HIDDEN_REQUEST = "request_hidden";
    // Also lists the chats left, so requests turned down can be listed.
    private static final String LIST_FILTER = "{\"room\":{\"include_leave\":true}}";

    public static final class Room {
        public final String id;
        public final String title;
        public final String preview;
        public final long timestamp;
        public final String avatar;
        public final int unread;
        public final String sender;
        public final String kind;
        public final boolean pinned;
        public final boolean muted;

        Room(String id, String title, String preview, long timestamp, String avatar) {
            this(id, title, preview, timestamp, avatar, 0, null);
        }

        Room(String id, String title, String preview, long timestamp, String avatar, int unread) {
            this(id, title, preview, timestamp, avatar, unread, null);
        }

        Room(String id, String title, String preview, long timestamp, String avatar, int unread,
                String sender) {
            this(id, title, preview, timestamp, avatar, unread, sender, "", false);
        }

        Room(String id, String title, String preview, long timestamp, String avatar, int unread,
             String sender, String kind, boolean pinned) {
            this(id, title, preview, timestamp, avatar, unread, sender, kind, pinned, false);
        }

        public Room(String id, String title, String preview, long timestamp, String avatar, int unread,
              String sender, String kind, boolean pinned, boolean muted) {
            this.id = id;
            this.title = title;
            this.preview = preview;
            this.timestamp = timestamp;
            this.avatar = avatar;
            this.unread = unread;
            this.sender = sender;
            this.kind = kind;
            this.pinned = pinned;
            this.muted = muted;
        }

        /** This chat after its [newest] message and [unread] count arrived, either of which may be null. */
        public Room changed(Message newest, Integer unread, String account) {
            Room room = new Room(id, title, newest != null ? newest.body : preview,
                    newest != null ? newest.timestamp : timestamp, avatar, unread != null ? unread : this.unread,
                    newest == null ? sender : newest.mine ? account : newest.senderName, kind, pinned, muted);
            room.people.addAll(people);
            return room;
        }

        /** Up to two other members, for a group's picture. */
        public final List<String> people = new ArrayList<>();

        /** Any request, open, closed or hidden: none is a chat yet. */
        public boolean isRequest() {
            return kind != null && kind.startsWith(REQUEST);
        }

        /** A request still waiting for Accept or Ignore. */
        public boolean isOpenRequest() {
            return REQUEST.equals(kind) || SPAM_REQUEST.equals(kind);
        }
    }

    public static final class ThreadInfo {
        public final String roomId;
        public final String rootId;
        public final String title;
        public final String avatar;
        public final long timestamp;

        ThreadInfo(String roomId, String rootId, String title, String avatar, long timestamp) {
            this.roomId = roomId;
            this.rootId = rootId;
            this.title = title;
            this.avatar = avatar;
            this.timestamp = timestamp;
        }
    }

    public static final class Message {
        public final String id;
        public final String sender;
        public final String senderName;
        public final String avatar;
        public final String body;
        public final long timestamp;
        public final boolean mine;
        public final String replyId;
        public final String html;
        public final String richText;
        public final Map<String, Integer> reactions = new HashMap<>();
        /** The reaction event the user sent for each key, so tapping it again removes it. */
        public final Map<String, String> myReactions = new HashMap<>();
        /** An image, GIF or sticker message's media, or null for text. */
        public Media media;
        /** Replies in the thread this message starts, from Reddit's thread summary. */
        public int threadReplies;

        Message(String id, String sender, String senderName, String avatar, String body,
                long timestamp, boolean mine, String replyId, String html) {
            this(id, sender, senderName, avatar, body, timestamp, mine, replyId, html, null);
        }

        Message(String id, String sender, String senderName, String avatar, String body,
                long timestamp, boolean mine, String replyId, String html, String richText) {
            this.id = id;
            this.sender = sender;
            this.senderName = senderName;
            this.avatar = avatar;
            this.body = body;
            this.timestamp = timestamp;
            this.mine = mine;
            this.replyId = replyId;
            this.html = html;
            this.richText = richText;
        }

        /** The user's [body], shown at once while it is sent. */
        public static Message pending(String sender, String senderName, String body, String replyId) {
            return new Message(PENDING_ID + PENDING_COUNT.incrementAndGet(), sender, senderName, null, body,
                    System.currentTimeMillis(), true, replyId, null);
        }

        public boolean isPending() {
            return id.startsWith(PENDING_ID);
        }

        /** This message as the server stored it, under [eventId]. */
        public Message sent(String eventId) {
            Message sent = new Message(eventId, sender, senderName, avatar, body, timestamp, mine, replyId, html, richText);
            sent.media = media;
            return sent;
        }

        private static final String PENDING_ID = "pending:";
        private static final java.util.concurrent.atomic.AtomicLong PENDING_COUNT = new java.util.concurrent.atomic.AtomicLong();
    }

    public static final class Media {
        public final String url;
        public final int width;
        public final int height;
        public final boolean sticker;

        Media(String url, int width, int height, boolean sticker) {
            this.url = url;
            this.width = width;
            this.height = height;
            this.sticker = sticker;
        }
    }

    public static final class Page {
        public final List<Message> messages;
        public final String older;
        /** Whether the room lets the user send images and GIFs, and stickers. */
        public boolean images = true;
        public boolean stickers = true;
        /** The newest event of the newest page, message or not, which a read mark can point at. */
        public String newestEvent;

        Page(List<Message> messages, String older) {
            this.messages = messages;
            this.older = older;
        }
    }

    public interface Callback<T> {
        void complete(T result, String error);
    }

    static final class Session {
        final String account;

        /** The website token, which the chat server takes as it is. Replaced as it nears expiry. */
        volatile String accessToken;
        final String userId;
        final Set<String> roomIds = new HashSet<>();
        final Map<String, String[]> roomMeta = new HashMap<>();
        final Map<String, String> roomKinds = new HashMap<>();
        final Map<String, Map<String, String>> roomMembers = new HashMap<>();
        final Map<String, Map<String, String>> roomMemberAvatars = new HashMap<>();
        final Set<String> pinnedRooms = new HashSet<>();
        final Set<String> directRooms = new HashSet<>();
        // Read by list rows on the main thread while a load fills it.
        final Map<String, String> directPeers = java.util.Collections.synchronizedMap(new HashMap<>());
        final Set<String> mutedRooms = new HashSet<>();
        final Set<String> hiddenRooms = new HashSet<>();
        final Map<String, List<String>> roomPeople = new HashMap<>();
        /** Pending one-to-one requests, which Reddit ignores by hiding. */
        final Set<String> directInvites = new HashSet<>();
        /** Each pending request's messages, readable before accepting, and who sent it. */
        final Map<String, JSONArray> inviteTimelines = new HashMap<>();
        final Map<String, Map<String, String>> inviteNames = java.util.Collections.synchronizedMap(new HashMap<>());
        final Map<String, String> inviters = java.util.Collections.synchronizedMap(new HashMap<>());
        /** Where the server's change feed was last read up to. */
        volatile String since;

        Session(String account, String accessToken, String userId) {
            this.account = account;
            this.accessToken = accessToken;
            this.userId = userId;
        }
    }

    private interface Operation<T> {
        T execute(Session session) throws IOException, JSONException;
    }

    private ChatRepository() {}

    /** [map]'s value for [key], or [fallback]. Map.getOrDefault needs Android 7. */
    public static <K, V> V valueOr(Map<K, V> map, K key, V fallback) {
        V value = map.get(key);
        return value != null ? value : fallback;
    }

    static OkHttpClient http() {
        return HTTP;
    }

    static String mediaToken() {
        Session current = session;
        return current != null && current.account.equalsIgnoreCase(CurrentAccount.name())
                ? current.accessToken : null;
    }

    public static void rooms(String account, Callback<List<Room>> callback) {
        run(account, ChatRepository::loadRooms, callback);
    }

    /** The chat list. It also keeps what a request needs to open, its messages and its sender. */
    private static List<Room> loadRooms(Session session) throws IOException, JSONException {
        long probeStarted = android.os.SystemClock.elapsedRealtime();
        JSONObject sync = get(session, url("sync").addQueryParameter("filter", LIST_FILTER)
                .addQueryParameter("timeout", "0").build());
        ChatFeed.started(session, sync);
        accountData(session, sync.optJSONObject("account_data"));
        JSONObject roomGroup = sync.optJSONObject("rooms");
        JSONObject joined = roomGroup == null ? null : roomGroup.optJSONObject("join");
        List<Room> rooms = new ArrayList<>();
        resolveNames(session, roomGroup);
        if (joined != null) {
            for (java.util.Iterator<String> it = joined.keys(); it.hasNext(); ) {
                String id = it.next();
                JSONObject room = joined.optJSONObject(id);
                if (room != null) {
                    Room summary = room(session, id, room);
                    // Like Reddit, a hidden chat comes back while it has unread messages.
                    if ((!session.hiddenRooms.contains(id) || summary.unread > 0) && !migrating(room))
                        rooms.add(summary);
                }
            }
        }
        int synced = rooms.size();
        JSONObject invites = roomGroup == null ? null : roomGroup.optJSONObject("invite");
        JSONObject peeks = roomGroup == null ? null : roomGroup.optJSONObject("peek");
        if (invites != null) for (java.util.Iterator<String> it = invites.keys(); it.hasNext(); ) {
            String id = it.next();
            JSONObject invited = invites.optJSONObject(id);
            JSONObject inviteState = invited == null ? null : invited.optJSONObject("invite_state");
            JSONArray events = inviteState == null ? null : inviteState.optJSONArray("events");
            Map<String, String> names = new HashMap<>();
            Map<String, String> avatars = new HashMap<>();
            collectMembers(events, names, avatars);
            for (Map.Entry<String, String> member : names.entrySet())
                if (isBlank(member.getValue())) member.setValue(knownName(member.getKey()));
            String subject = null;
            long invitedAt = 0;
            if (events != null) for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.optJSONObject(i);
                if (event == null) continue;
                invitedAt = Math.max(invitedAt, event.optLong("origin_server_ts", 0));
                JSONObject content = event.optJSONObject("content");
                // A message sent as a private message names its chat after the subject.
                if (NAME_EVENT.equals(event.optString("type")) && content != null)
                    subject = content.optString("name", null);
                if (CHAT_TYPE_EVENT.equals(event.optString("type")) && content != null) {
                    String type = content.optString("type");
                    if ("direct".equals(type) || "reddit_titled_direct".equals(type)
                            || "reddit_modmail".equals(type)) session.directInvites.add(id);
                }
                if (!MEMBER_EVENT.equals(event.optString("type")) || !session.userId.equals(event.optString("state_key")))
                    continue;
                session.inviters.put(id, event.optString("sender", ""));
                if (content != null && content.optBoolean("is_direct")) session.directInvites.add(id);
            }
            // Reddit's "peek" section carries invites' account data, timeline and spam status.
            JSONObject peek = peeks == null ? null : peeks.optJSONObject(id);
            if (peek != null && migrating(peek)) continue;
            boolean hiddenInvite = peek != null && hidden(peek);
            JSONObject timeline = peek == null ? null : peek.optJSONObject("timeline");
            JSONArray timelineEvents = timeline == null ? null : timeline.optJSONArray("events");
            String latest = null;
            if (timelineEvents != null) {
                collectMembers(timelineEvents, names, avatars);
                session.inviteTimelines.put(id, timelineEvents);
                // The newest message is the request's preview, as Reddit lists it.
                for (int i = timelineEvents.length() - 1; i >= 0 && latest == null; i--) {
                    JSONObject event = timelineEvents.optJSONObject(i);
                    if (event == null || !isMessage(event)) continue;
                    String sender = senderName(session, event, names);
                    String text = preview(event, event.optJSONObject("content"));
                    latest = sender == null || sender.isEmpty() ? text : sender + ": " + text;
                    invitedAt = Math.max(invitedAt, event.optLong("origin_server_ts", 0));
                }
            }
            session.inviteNames.put(id, names);
            String title = name(session, id, subject, names);
            String spam = peek == null ? null : stateString(peek, SPAM_EVENT, "status");
            boolean filtered = "spam".equals(spam) || "unverified".equals(spam);
            rooms.add(withPeople(session, new Room(id, title,
                    latest != null ? latest : filtered ? "Additional request, possibly spam" : "Chat request", invitedAt,
                    memberAvatar(session, names, avatars), 0, null,
                    hiddenInvite ? HIDDEN_REQUEST : filtered ? SPAM_REQUEST : REQUEST, false, false), names));
        }
        int closed = closedRequests(session, roomGroup == null ? null : roomGroup.optJSONObject("leave"), rooms);
        Log.i(TAG, "requests closed=" + closed);
        JSONObject all = get(session, url("joined_rooms").build());
        JSONArray ids = all.optJSONArray("joined_rooms");
        if (ids != null) {
            Set<String> seen = new HashSet<>();
            Set<String> joinedIds = new HashSet<>();
            for (Room room : rooms) {
                seen.add(room.id);
                if (!room.isRequest()) joinedIds.add(room.id);
            }
            for (int i = 0; i < ids.length(); i++) {
                String id = ids.optString(i, "");
                if (id.isEmpty()) continue;
                joinedIds.add(id);
                if (!seen.add(id) || session.hiddenRooms.contains(id)) continue;
                String[] cached = session.roomMeta.get(id);
                Room room = new Room(id, cached == null ? id : cached[0], "", 0,
                        cached == null ? null : cached[1], 0, null,
                        valueOr(session.roomKinds, id, ""), session.pinnedRooms.contains(id),
                        session.mutedRooms.contains(id));
                room.people.addAll(valueOr(session.roomPeople, id, Collections.emptyList()));
                rooms.add(room);
            }
            session.roomIds.clear();
            session.roomIds.addAll(joinedIds);
        }
        Collections.sort(rooms, (a, b) -> a.pinned == b.pinned
                ? Long.compare(b.timestamp, a.timestamp) : a.pinned ? -1 : 1);
        Log.i(TAG, "rooms synced=" + synced + " joined=" + rooms.size() + " ms=" + (android.os.SystemClock.elapsedRealtime() - probeStarted));
        return rooms;
    }

    /**
     * Resolves a room the initial sync did not describe. Kept separate from {@link #rooms} so the list
     * renders at once: Reddit's homeserver answers full room state with 403, and member lookups are slow.
     */
    public static void threads(String account, Callback<List<ThreadInfo>> callback) {
        run(account, session -> {
            JSONObject data = getAccountData(session, "com.reddit.user_threads");
            JSONArray entries = data.optJSONArray("threads");
            List<ThreadInfo> threads = new ArrayList<>();
            if (entries == null) return threads;
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.optJSONObject(i);
                if (entry == null) continue;
                String roomId = entry.optString("room_id", "");
                String rootId = entry.optString("parent_event_id", "");
                if (roomId.isEmpty() || rootId.isEmpty() || !session.roomIds.contains(roomId)
                        || !seen.add(roomId + "|" + rootId)) continue;
                String[] meta = session.roomMeta.get(roomId);
                threads.add(new ThreadInfo(roomId, rootId, meta == null ? "Chat" : meta[0],
                        meta == null ? null : meta[1], entry.optLong("last_update_ts", 0)));
            }
            Collections.sort(threads, (a, b) -> Long.compare(b.timestamp, a.timestamp));
            return threads;
        }, callback);
    }

    public static void threadMessages(String account, String roomId, String rootId,
                                      Callback<List<Message>> callback) {
        run(account, session -> {
            if (!joined(session, roomId) || rootId == null || rootId.isEmpty())
                throw new IOException("Thread unavailable");
            // Reddit's server has no standard relations or single-event endpoints (both answer 404).
            // Like its website, the root is found through the timeline around it, and the replies are
            // the events whose parent is the root's seq id.
            HttpUrl events = url("rooms").addPathSegment(roomId).addPathSegment("events").build();
            JSONArray around = get(session, events.newBuilder().addQueryParameter("event_id", rootId)
                    .addQueryParameter("dir", "b").addQueryParameter("before", "1")
                    .addQueryParameter("after", "1").addQueryParameter("include", "timeline,state").build())
                    .optJSONArray("events");
            JSONObject root = null;
            if (around != null) for (int i = 0; i < around.length(); i++) {
                JSONObject event = around.optJSONObject(i);
                if (event != null && rootId.equals(event.optString("event_id"))) root = event;
            }
            if (root == null || !root.has("seq_id")) throw new IOException("Thread unavailable");
            JSONObject replies = get(session, events.newBuilder().addQueryParameter("parent", root.optString("seq_id"))
                    .addQueryParameter("dir", "b").addQueryParameter("before", "100")
                    .addQueryParameter("include", "timeline,state").build());
            Map<String, String> names = valueOr(session.roomMembers, roomId, new HashMap<>());
            Map<String, String> avatars = valueOr(session.roomMemberAvatars, roomId, new HashMap<>());
            List<Message> messages = new ArrayList<>();
            JSONArray named = replies.optJSONArray("events") == null ? new JSONArray() : new JSONArray(replies.optJSONArray("events").toString());
            named.put(root);
            names = new HashMap<>(names);
            fillNames(session, named, names);
            Message first = message(root, names, avatars, session.userId);
            if (first != null) messages.add(first);
            JSONArray chunk = replies.optJSONArray("events");
            Set<String> seen = new HashSet<>();
            seen.add(rootId);
            if (chunk != null) for (int i = 0; i < chunk.length(); i++) {
                JSONObject event = chunk.optJSONObject(i);
                if (event == null || !seen.add(event.optString("event_id", ""))) continue;
                Message reply = message(event, names, avatars, session.userId);
                if (reply != null) messages.add(reply);
            }
            Collections.sort(messages, (a, b) -> Long.compare(a.timestamp, b.timestamp));
            return messages;
        }, callback);
    }

    /**
     * [reply] from the thread [rootId] starts, as a reply quoting the root. Reddit's thread replies only
     * name the previous message as a fallback, so without this they read as unrelated messages.
     */
    public static Message inThread(Message reply, String rootId) {
        if (reply.replyId != null && !reply.replyId.isEmpty()) return reply;
        Message quoted = new Message(reply.id, reply.sender, reply.senderName, reply.avatar, reply.body,
                reply.timestamp, reply.mine, rootId, reply.html, reply.richText);
        quoted.reactions.putAll(reply.reactions);
        quoted.myReactions.putAll(reply.myReactions);
        quoted.media = reply.media;
        return quoted;
    }

    public static void describeRoom(String account, String roomId, Callback<Room> callback) {
        run(account, session -> describe(session, roomId), callback);
    }

    public static void messages(String account, String roomId, String from, Callback<Page> callback) {
        messages(account, roomId, from, true, callback);
    }

    /** Search pages do not evict the newest 200 messages kept for instant conversation loading. */
    public static void messages(String account, String roomId, String from, boolean cache, Callback<Page> callback) {
        run(account, session -> {
            long probeStarted = android.os.SystemClock.elapsedRealtime();
            if (!joined(session, roomId)) {
                Page invite = invitePage(session, roomId);
                // Kept like a chat's messages, so the request opens with them next time.
                if (cache) ChatStore.putMessages(account, roomId, invite.messages, true);
                return invite;
            }
            // Reddit's own timeline endpoint, as its website uses: unlike /messages it attaches each
            // message's reaction totals and the sender's profile. Older pages continue from a seq id.
            HttpUrl.Builder target = url("rooms").addPathSegment(roomId).addPathSegment("events")
                    .addQueryParameter("before", String.valueOf(PAGE_LIMIT))
                    .addQueryParameter("include", "timeline,state");
            if (from != null && !from.isEmpty()) target.addQueryParameter("seq", from);
            JSONObject response = get(session, target.build());
            Map<String, String> names = new HashMap<>();
            Map<String, String> avatars = new HashMap<>();
            collectMembers(response.optJSONArray("state"), names, avatars);
            JSONArray chunk = response.optJSONArray("events");
            List<Message> messages = new ArrayList<>();
            if (chunk != null) {
                collectMembers(chunk, names, avatars);
                boolean missingSender = false;
                for (int i = 0; i < chunk.length(); i++) {
                    JSONObject event = chunk.optJSONObject(i);
                    if (event != null && isMessage(event)
                            && !event.optString("sender", "").equals(session.userId)
                            && !names.containsKey(event.optString("sender", ""))) {
                        missingSender = true;
                        break;
                    }
                }
                if (missingSender) {
                    Map<String, String> members = session.roomMembers.get(roomId);
                    if (members == null) {
                        members = new HashMap<>();
                        Map<String, String> memberAvatars = new HashMap<>();
                        collectMembers(get(session, url("rooms").addPathSegment(roomId)
                                .addPathSegment("members").build()).optJSONArray("chunk"),
                                members, memberAvatars);
                        session.roomMembers.put(roomId, members);
                        session.roomMemberAvatars.put(roomId, memberAvatars);
                    }
                    names.putAll(members);
                    Map<String, String> memberAvatars = session.roomMemberAvatars.get(roomId);
                    if (memberAvatars != null) avatars.putAll(memberAvatars);
                    String kind = valueOr(session.roomKinds, roomId, "");
                    if ("direct".equals(kind)) {
                        String[] meta = session.roomMeta.get(roomId);
                        if (meta != null && meta[0] != null && !meta[0].equals(roomId)) {
                            for (int i = 0; i < chunk.length(); i++) {
                                JSONObject event = chunk.optJSONObject(i);
                                if (event == null || !isMessage(event))
                                    continue;
                                String user = event.optString("sender", "");
                                if (!user.equals(session.userId)
                                        && (names.get(user) == null || names.get(user).isEmpty()))
                                    names.put(user, meta[0]);
                            }
                        }
                    }
                    Log.i(TAG, "message sender names resolved=" + members.size());
                }
                fillNames(session, chunk, names);
                for (int i = 0; i < chunk.length(); i++) {
                    Message message = message(chunk.optJSONObject(i), names, avatars, session.userId);
                    if (message != null) messages.add(message);
                }
            }
            Collections.reverse(messages);
            Log.i(TAG, "messages loaded=" + messages.size() + " ms=" + (android.os.SystemClock.elapsedRealtime() - probeStarted));
            if (cache) ChatStore.putMessages(account, roomId, messages, from == null || from.isEmpty());
            Page page = new Page(messages, oldestSeq(chunk));
            // Newest first, as Reddit sends the page.
            JSONObject newest = chunk == null ? null : chunk.optJSONObject(0);
            if (newest != null) page.newestEvent = newest.optString("event_id", null);
            mediaRules(response.optJSONArray("state"), session.userId, page);
            return page;
        }, callback);
    }

    public static void send(String account, String roomId, String text, Callback<String> callback) {
        send(account, roomId, text, null, callback);
    }

    public static void send(String account, String roomId, String text, String replyId,
                     Callback<String> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            String transaction = java.util.UUID.randomUUID().toString();
            HttpUrl target = url("rooms").addPathSegment(roomId).addPathSegment("send")
                    .addPathSegment(MESSAGE_EVENT).addPathSegment(transaction).build();
            JSONObject content = new JSONObject().put("msgtype", "m.text").put("body", text);
            content.put("format", ChatMarkdown.MATRIX_HTML)
                    .put("formatted_body", ChatMarkdown.html(text));
            if (replyId != null && !replyId.isEmpty()) content.put("m.relates_to",
                    new JSONObject().put("m.in_reply_to", new JSONObject().put("event_id", replyId)));
            Request request = new Request.Builder().url(target)
                    .header("Authorization", "Bearer " + session.accessToken)
                    .put(RequestBody.create(content.toString(), JSON)).build();
            if (!account.equalsIgnoreCase(CurrentAccount.name()))
                throw new IOException("Account changed");
            return sent(session, roomId, MESSAGE_EVENT, content, execute(request));
        }, callback);
    }

    /** One of Reddit's chat stickers. */
    public static final class Sticker {
        public final String key;
        public final String url;

        Sticker(String key, String url) {
            this.key = key;
            this.url = url;
        }
    }

    /** Reddit's sticker set, which its website loads from the chat media server. */
    public static void stickers(String account, Callback<List<Sticker>> callback) {
        run(account, session -> {
            JSONArray list = get(session, HttpUrl.parse(MEDIA_CUSTOM + "stickers/"))
                    .optJSONArray("stickers");
            List<Sticker> stickers = new ArrayList<>();
            if (list != null) for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.optJSONObject(i);
                if (item != null && !item.optString("url").isEmpty())
                    stickers.add(new Sticker(item.optString("key"), item.optString("url")));
            }
            return stickers;
        }, callback);
    }

    public static void sendSticker(String account, String roomId, Sticker sticker, Callback<String> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            HttpUrl target = url("rooms").addPathSegment(roomId).addPathSegment("send")
                    .addPathSegment(STICKER_EVENT).addPathSegment(java.util.UUID.randomUUID().toString()).build();
            JSONObject content = new JSONObject().put("body", sticker.key)
                    .put("url", sticker.url).put("info", new JSONObject());
            return sent(session, roomId, STICKER_EVENT, content, request(session, target, "PUT", content));
        }, callback);
    }

    /** Uploads an image or GIF to the chat media server and sends it, as Reddit's website does. */
    public static void sendImage(String account, String roomId, byte[] bytes, String mimeType, int width,
                                 int height, Callback<String> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            String extension = mimeType.contains("gif") ? "gif" : mimeType.contains("png") ? "png" : "jpg";
            HttpUrl upload = HttpUrl.parse(MEDIA).newBuilder().addPathSegment("upload")
                    .addQueryParameter("filename", "image." + extension).build();
            if (!session.account.equalsIgnoreCase(CurrentAccount.name())) throw new IOException("Account changed");
            String content = execute(new Request.Builder().url(upload)
                    .header("Authorization", "Bearer " + session.accessToken)
                    .post(RequestBody.create(bytes, MediaType.parse(mimeType))).build())
                    .optString("content_uri", "");
            if (content.isEmpty()) throw new IOException("Upload failed");
            JSONObject info = new JSONObject().put("mimetype", mimeType).put("size", bytes.length);
            if (width > 0 && height > 0) info.put("w", width).put("h", height);
            HttpUrl target = url("rooms").addPathSegment(roomId).addPathSegment("send")
                    .addPathSegment(MESSAGE_EVENT).addPathSegment(java.util.UUID.randomUUID().toString()).build();
            JSONObject message = new JSONObject().put("msgtype", "m.image")
                    .put("body", "Image").put("url", content).put("info", info);
            return sent(session, roomId, MESSAGE_EVENT, message, request(session, target, "PUT", message));
        }, callback);
    }

    private static String sent(Session session, String roomId, String type, JSONObject content,
                               JSONObject response) throws IOException {
        String eventId = response.optString("event_id", "");
        if (eventId.isEmpty()) throw new IOException("Chat send returned no event");
        ChatStore.recordSent(session.account, roomId, preview(type, content), System.currentTimeMillis());
        return eventId;
    }

    public static void react(String account, String roomId, String eventId, String emoji,
                      Callback<String> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            JSONObject relation = new JSONObject().put("rel_type", "m.annotation")
                    .put("event_id", eventId).put("key", emoji);
            HttpUrl target = url("rooms").addPathSegment(roomId).addPathSegment("send")
                    .addPathSegment("m.reaction").addPathSegment(java.util.UUID.randomUUID().toString())
                    .build();
            return request(session, target, "PUT", new JSONObject().put("m.relates_to", relation))
                    .optString("event_id", "");
        }, callback);
    }

    /** Removes the user's own reaction, which is its own event. */
    public static void unreact(String account, String roomId, String reactionId, Callback<String> callback) {
        deleteMessage(account, roomId, reactionId, callback);
    }

    public static void deleteMessage(String account, String roomId, String eventId,
                              Callback<String> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            HttpUrl target = url("rooms").addPathSegment(roomId).addPathSegment("redact")
                    .addPathSegment(eventId).addPathSegment(java.util.UUID.randomUUID().toString())
                    .build();
            return request(session, target, "PUT", new JSONObject()).optString("event_id", "");
        }, callback);
    }

    public static void markRead(String account, String roomId, String eventId,
                         Callback<Boolean> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            writeReadMarkers(session, roomId, eventId);
            return true;
        }, callback);
    }

    private static void writeReadMarkers(Session session, String roomId, String eventId)
            throws IOException, JSONException {
        if (eventId == null || eventId.isEmpty())
            throw new IOException("No recent message to mark read");
        request(session, url("rooms").addPathSegment(roomId).addPathSegment("read_markers").build(),
                "POST", new JSONObject().put("m.fully_read", eventId)
                        .put("m.read.private", eventId));
    }

    public static void markRoomRead(String account, String roomId, Callback<Long> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            JSONObject history = get(session, url("rooms").addPathSegment(roomId)
                    .addPathSegment("messages").addQueryParameter("dir", "b")
                    .addQueryParameter("limit", "25").build());
            JSONArray chunk = history.optJSONArray("chunk");
            if (chunk == null) throw new IOException("No recent message to mark read");
            for (int i = 0; i < chunk.length(); i++) {
                JSONObject event = chunk.optJSONObject(i);
                if (event == null || !isMessage(event)) continue;
                String eventId = event.optString("event_id", "");
                if (eventId.isEmpty()) continue;
                writeReadMarkers(session, roomId, eventId);
                return event.optLong("origin_server_ts", 0);
            }
            throw new IOException("No recent message to mark read");
        }, callback);
    }

    public static void togglePin(String account, String roomId, Callback<Boolean> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            HttpUrl target = userAccountData(session, PINNED_EVENT);
            JSONObject current = getAccountData(session, PINNED_EVENT);
            JSONArray old = current.optJSONArray("rooms");
            JSONArray updated = new JSONArray();
            boolean wasPinned = false;
            if (old != null) for (int i = 0; i < old.length(); i++) {
                String id = old.optString(i, "");
                if (roomId.equals(id)) wasPinned = true;
                else if (!id.isEmpty()) updated.put(id);
            }
            if (!wasPinned) updated.put(roomId);
            request(session, target, "PUT", new JSONObject().put("rooms", updated));
            if (wasPinned) session.pinnedRooms.remove(roomId);
            else session.pinnedRooms.add(roomId);
            return !wasPinned;
        }, callback);
    }

    public static void toggleMute(String account, String roomId, Callback<Boolean> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            HttpUrl target = url("pushrules").addPathSegment("global")
                    .addPathSegment("room").addPathSegment(roomId).build();
            boolean muted = false;
            try {
                JSONArray actions = get(session, target).optJSONArray("actions");
                if (actions != null) for (int i = 0; i < actions.length(); i++)
                    if ("dont_notify".equals(actions.optString(i))) muted = true;
            } catch (HttpError missing) {
                if (missing.status != 404) throw missing;
            }
            if (muted) request(session, target, "DELETE", null);
            else request(session, target, "PUT", new JSONObject()
                    .put("actions", new JSONArray().put("dont_notify")));
            if (muted) session.mutedRooms.remove(roomId);
            else session.mutedRooms.add(roomId);
            return !muted;
        }, callback);
    }

    public static void setPersistence(String account, String roomId, boolean enabled,
                               Callback<Boolean> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            HttpUrl target = url("rooms").addPathSegment(roomId).addPathSegment("state")
                    .addPathSegment("com.reddit.persistent_messaging_settings").build();
            request(session, target, "PUT", new JSONObject().put("enabled", enabled));
            return enabled;
        }, callback);
    }

    private static HttpUrl userAccountData(Session session, String type) {
        return url("user").addPathSegment(session.userId)
                .addPathSegment("account_data").addPathSegment(type).build();
    }

    private static JSONObject getAccountData(Session session, String type)
            throws IOException, JSONException {
        try {
            return get(session, userAccountData(session, type));
        } catch (HttpError missing) {
            if (missing.status == 404) return new JSONObject();
            throw missing;
        }
    }

    public static void createRoom(String account, List<String> usernames, String title,
                           Callback<String> callback) {
        write(account, session -> {
            if (usernames.isEmpty() || usernames.size() > 8)
                throw new IOException("Choose between one and eight people");
            if (usernames.size() > 1 && (title == null || title.trim().isEmpty()))
                throw new IOException("Enter a group title");
            JSONArray invited = new JSONArray();
            Set<String> unique = new HashSet<>();
            for (String username : usernames) {
                String userId = resolveUser(account, username);
                if (userId.equals(session.userId)) throw new IOException("Cannot invite yourself");
                if (!unique.add(userId)) throw new IOException("Duplicate recipient");
                invited.put(userId);
            }
            boolean direct = invited.length() == 1;
            if (direct) {
                JSONObject existing = getAccountData(session, "m.direct");
                JSONArray ids = existing.optJSONArray(invited.getString(0));
                if (ids != null) for (int i = 0; i < ids.length(); i++) {
                    String id = ids.optString(i, "");
                    if (session.roomIds.contains(id)) return id;
                }
            }
            JSONObject body = new JSONObject().put("preset", "private_chat")
                    .put("visibility", "private").put("invite", invited);
            if (direct) body.put("is_direct", true);
            else body.put("name", title.trim());
            if (!account.equalsIgnoreCase(CurrentAccount.name()))
                throw new IOException("Account changed");
            JSONObject created = request(session, url("createRoom").build(), "POST", body);
            String roomId = created.optString("room_id", "");
            if (roomId.isEmpty()) throw new IOException("Chat creation did not return a room");
            session.roomIds.add(roomId);
            if (direct) {
                try {
                    JSONObject mapped = getAccountData(session, "m.direct");
                    JSONArray ids = mapped.optJSONArray(invited.getString(0));
                    if (ids == null) ids = new JSONArray();
                    ids.put(roomId);
                    mapped.put(invited.getString(0), ids);
                    if (!account.equalsIgnoreCase(CurrentAccount.name()))
                        throw new IOException("Account changed");
                    request(session, userAccountData(session, "m.direct"), "PUT", mapped);
                    session.directRooms.add(roomId);
                    session.directPeers.put(roomId, invited.getString(0));
                } catch (IOException | JSONException mappingError) {
                    Log.i(TAG, "created direct chat; account-data mapping unavailable");
                }
            }
            return roomId;
        }, callback);
    }

    private static String resolveUser(String account, String raw) throws IOException, JSONException {
        String username = raw.trim().replaceFirst("(?i)^u/", "");
        if (!username.matches("[A-Za-z0-9_-]{3,20}"))
            throw new IOException("Invalid Reddit username");
        String url = "https://www.reddit.com/user/" + username + "/about.json?raw_json=1";
        WebViewTransport.Result response = WebViewTransport.fetch(url, "GET", null, null,
                null, 20_000L);
        if (response == null || response.status != 200 || response.body == null)
            throw new IOException("Could not verify recipient on Reddit");
        JSONObject data = new JSONObject(response.body).optJSONObject("data");
        if (data == null || !username.equalsIgnoreCase(data.optString("name")))
            throw new IOException("Recipient did not match Reddit username");
        String id = data.optString("id", "");
        if (!id.matches("t2_[A-Za-z0-9]+") || !account.equalsIgnoreCase(CurrentAccount.name()))
            throw new IOException("Could not verify recipient");
        return "@" + id + ":reddit.com";
    }

    public static void respondToRequest(String account, String roomId, boolean accept,
                                 Callback<Boolean> callback) {
        write(account, session -> {
            if (!accept && session.directInvites.contains(roomId)) {
                // Reddit hides direct, titled-direct and modmail requests rather than leaving them.
                try {
                    request(session, hiddenUrl(session, roomId), "PUT", new JSONObject().put("hidden", true));
                } catch (HttpError error) {
                    Log.i(TAG, "ignore hide status=" + error.status);
                    throw error;
                }
                session.hiddenRooms.add(roomId);
                return true;
            }
            HttpUrl target = accept ? url("join").addPathSegment(roomId).build()
                    : url("rooms").addPathSegment(roomId).addPathSegment("leave").build();
            try {
                request(session, target, "POST", new JSONObject());
            } catch (HttpError error) {
                Log.i(TAG, (accept ? "accept" : "ignore leave") + " status=" + error.status);
                throw error;
            }
            if (accept) session.roomIds.add(roomId);
            // No longer a request, so its sender stops standing in for the chat's picture.
            session.inviters.remove(roomId);
            session.inviteTimelines.remove(roomId);
            session.inviteNames.remove(roomId);
            return true;
        }, callback);
    }

    private static HttpUrl hiddenUrl(Session session, String roomId) {
        return url("user").addPathSegment(session.userId).addPathSegment("rooms").addPathSegment(roomId)
                .addPathSegment("account_data").addPathSegment(HIDDEN_EVENT).build();
    }

    public static void setHidden(String account, String roomId, boolean hidden,
                                 Callback<Boolean> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            request(session, hiddenUrl(session, roomId), "PUT", new JSONObject().put("hidden", hidden));
            if (hidden) session.hiddenRooms.add(roomId);
            else session.hiddenRooms.remove(roomId);
            return hidden;
        }, callback);
    }

    public static void leaveRoom(String account, String roomId, Callback<Boolean> callback) {
        write(account, session -> {
            if (!joined(session, roomId)) throw new IOException("Conversation unavailable");
            request(session, url("rooms").addPathSegment(roomId).addPathSegment("leave").build(),
                    "POST", new JSONObject());
            session.roomIds.remove(roomId);
            return true;
        }, callback);
    }

    private static JSONObject request(Session session, HttpUrl target, String method,
                                      JSONObject content) throws IOException, JSONException {
        if (!session.account.equalsIgnoreCase(CurrentAccount.name()))
            throw new IOException("Account changed");
        RequestBody body = content == null ? null : RequestBody.create(content.toString(), JSON);
        return execute(new Request.Builder().url(target)
                .header("Authorization", "Bearer " + session.accessToken)
                .method(method, body).build());
    }

    public static String thumbnailUrl(String mxc) {
        HttpUrl external = mxc == null ? null : HttpUrl.parse(mxc);
        if (external != null && "https".equals(external.scheme()) && ChatAvatars.redditHost(external.host()))
            return external.toString();
        String[] parts = mxcParts(mxc);
        if (parts == null) return null;
        return HttpUrl.parse(MEDIA).newBuilder().addPathSegment("thumbnail")
                .addPathSegment(parts[0]).addPathSegment(parts[1])
                .addQueryParameter("width", String.valueOf(THUMBNAIL_PX))
                .addQueryParameter("height", String.valueOf(THUMBNAIL_PX))
                .addQueryParameter("method", "crop").build().toString();
    }

    private static String[] mxcParts(String mxc) {
        if (mxc == null || !mxc.startsWith(MXC_PREFIX)) return null;
        String rest = mxc.substring(MXC_PREFIX.length());
        int slash = rest.indexOf('/');
        if (slash <= 0 || slash == rest.length() - 1) return null;
        return new String[]{rest.substring(0, slash), rest.substring(slash + 1)};
    }

    private static <T> void run(String account, Operation<T> operation, Callback<T> callback) {
        run(account, true, operation, callback);
    }

    private static <T> void write(String account, Operation<T> operation, Callback<T> callback) {
        run(account, false, operation, callback);
    }

    /** Requests to Reddit's chat in flight, which chat screens show with Sync's loading line. */
    private static int busy;
    private static final List<Runnable> busyListeners = new ArrayList<>();

    /** Calls [listener] on the main thread whenever {@link #busy()} changes. */
    public static void onBusy(Runnable listener, boolean add) {
        if (add) busyListeners.add(listener);
        else busyListeners.remove(listener);
    }

    public static boolean busy() {
        return busy > 0;
    }

    /** Counts work outside the chat server, such as legacy messages, on the main thread. */
    static void busy(int change) {
        busy += change;
        for (Runnable listener : new ArrayList<>(busyListeners)) listener.run();
    }

    /** Set when a screen waits on the next read for what it shows, which then shows the line. */
    private static boolean awaited;

    /**
     * The next call is something the screen waits for, such as a first list, older messages or an upload,
     * so Sync's loading line shows. Everything else, refreshes, checks and instant actions, goes without it.
     */
    public static void showLoading() {
        awaited = true;
    }

    /**
     * Only work a screen waits on shows the loading line, see {@link #showLoading}. Most writes show at
     * once on screen, so they don't.
     */
    private static <T> void run(String account, boolean read,
                                Operation<T> operation, Callback<T> callback) {
        boolean onMain = Looper.myLooper() == Looper.getMainLooper();
        boolean shown = onMain && awaited;
        if (onMain) awaited = false;
        boolean retryRateLimit = read;
        if (shown) MAIN.post(() -> busy(1));
        IO.execute(() -> {
            T value = null;
            String error = null;
            try {
                Session session = ensure(account);
                try {
                    value = operation.execute(session);
                } catch (HttpError rejected) {
                    if (retryRateLimit && rejected.status == 429) {
                        sleep(Math.min(rejected.retryAfterMs > 0 ? rejected.retryAfterMs : 1200, 5000));
                        value = operation.execute(session);
                    } else if (rejected.status == 401 || rejected.unknownToken) {
                        value = operation.execute(renew(session));
                    } else {
                        throw rejected;
                    }
                }
                if (!account.equalsIgnoreCase(CurrentAccount.name()))
                    throw new IOException("Account changed");
            } catch (HttpError exception) {
                error = "Chat HTTP " + exception.status;
            } catch (IOException exception) {
                String message = exception.getMessage();
                error = "Account changed".equals(message) || "Conversation unavailable".equals(message)
                          || "Sign in to Reddit on the WebView settings screen".equals(message)
                          || "Waiting for Chat".equals(message)
                          || "Chat session store unavailable".equals(message)
                          || "Choose between one and eight people".equals(message)
                          || "Enter a group title".equals(message)
                          || "Invalid Reddit username".equals(message)
                          || "Could not verify recipient on Reddit".equals(message)
                          || "Recipient did not match Reddit username".equals(message)
                          || "Could not verify recipient".equals(message)
                          || "Cannot invite yourself".equals(message)
                          || "Duplicate recipient".equals(message)
                          || "Verify Reddit website sign-in first".equals(message)
                          || "No recent message to mark read".equals(message)
                         ? message : "Chat connection failed";
            } catch (JSONException exception) {
                error = "Chat response format changed";
            }
            T answer = value;
            String failure = error;
            MAIN.post(() -> {
                if (shown) busy(-1);
                callback.complete(answer, failure);
            });
        });
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * The selected [account]'s chat session. Like Reddit's website, the chat server takes the website
     * token itself, so there is no chat sign-in or chat device to keep: the token is minted from the
     * website login and replaced as it nears expiry.
     */
    static Session ensure(String account) throws IOException, JSONException {
        if (account == null || !account.equalsIgnoreCase(CurrentAccount.name()))
            throw new IOException("Account changed");
        synchronized (OPENING) {
            Session current = session;
            if (current == null || !account.equalsIgnoreCase(current.account)) current = open(account);
            else refresh(current);
            if (!account.equalsIgnoreCase(CurrentAccount.name())) throw new IOException("Account changed");
            session = current;
            return current;
        }
    }

    /** [account]'s chat session, selected or not, for work such as notifications. */
    static Session session(String account) throws IOException, JSONException {
        if (account.equalsIgnoreCase(CurrentAccount.name())) return ensure(account);
        synchronized (OPENING) {
            String key = account.toLowerCase(Locale.ROOT);
            Session current = OTHER_SESSIONS.get(key);
            if (current == null) OTHER_SESSIONS.put(key, current = open(account));
            else refresh(current);
            return current;
        }
    }

    /** The chat server refused [refused]'s token: it gets a new one. */
    static Session renew(Session refused) throws IOException, JSONException {
        String token = refused.accessToken;
        WebChatBridge.rejected(refused.account, token);
        synchronized (OPENING) {
            if (token.equals(refused.accessToken)) refresh(refused);
            if (token.equals(refused.accessToken)) throw new IOException("Waiting for Chat");
            return refused;
        }
    }

    private static Session open(String account) throws IOException, JSONException {
        // Chat sign-ins saved before the chat server was given the website token directly.
        if (!legacySessionsRemoved) {
            legacySessionsRemoved = true;
            new java.io.File(app.morphe.extension.shared.Utils.getContext().getNoBackupFilesDir(), "reddit-chat-sessions.enc").delete();
        }
        String token = websiteToken(account);
        JSONObject whoami = execute(new Request.Builder().url(url("account").addPathSegment("whoami").build())
                .header("Authorization", "Bearer " + token).build());
        String userId = whoami.optString("user_id", "");
        if (userId.isEmpty()) throw new IOException("Chat connection failed");
        return new Session(account, token, userId);
    }

    private static void refresh(Session current) throws IOException {
        if (WebChatBridge.expiring(current.accessToken)) current.accessToken = websiteToken(current.account);
    }

    private static String websiteToken(String account) throws IOException {
        String token = WebChatBridge.token(account);
        if (token == null) throw new IOException("Sign in to Reddit on the WebView settings screen");
        return token;
    }

    private static boolean joined(Session session, String roomId) throws IOException, JSONException {
        if (session.roomIds.isEmpty()) {
            JSONArray ids = get(session, url("joined_rooms").build()).optJSONArray("joined_rooms");
            if (ids != null) for (int i = 0; i < ids.length(); i++)
                session.roomIds.add(ids.optString(i, ""));
        }
        return session.roomIds.contains(roomId);
    }

    private static JSONObject get(Session session, HttpUrl target) throws IOException, JSONException {
        Request request = new Request.Builder().url(target)
                .header("Authorization", "Bearer " + session.accessToken).build();
        return execute(request);
    }

    private static JSONObject execute(Request request) throws IOException, JSONException {
        return execute(HTTP, request);
    }

    static JSONObject execute(OkHttpClient client, Request request) throws IOException, JSONException {
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String path = request.url().encodedPath();
                String stage = path.endsWith("/sync") ? "sync"
                        : path.endsWith("/joined_rooms") ? "joined_rooms"
                        : path.endsWith("/whoami") ? "whoami"
                        : path.endsWith("/api/v1/me") ? "reddit_identity" : "other";
                String body = response.body() == null ? "" : response.body().string();
                String type = response.header("Content-Type", "").toLowerCase(Locale.ROOT);
                String category = "other";
                if (type.contains("html")) {
                    category = body.toLowerCase(Locale.ROOT).contains("blocked by network security")
                            ? "network_security_block" : "html";
                } else if (type.contains("json")) {
                    category = "json";
                    try {
                        String code = new JSONObject(body).optString("errcode", "");
                        if ("M_FORBIDDEN".equals(code) || "M_UNKNOWN_TOKEN".equals(code)
                                || "M_LIMIT_EXCEEDED".equals(code)) category = code;
                    } catch (JSONException ignored) {
                        category = "invalid_json";
                    }
                }
                Log.i(TAG, "api stage=" + stage + " status=" + response.code()
                        + " category=" + category);
                throw new HttpError(response.code(), retryAfter(body),
                        "M_UNKNOWN_TOKEN".equals(category));
            }
            if (response.body() == null) return new JSONObject();
            String body = response.body().string();
            return body.isEmpty() ? new JSONObject() : new JSONObject(body);
        }
    }

    /** Matrix reports its own pacing budget on M_LIMIT_EXCEEDED. */
    private static long retryAfter(String body) {
        if (body == null || body.isEmpty()) return 0;
        try {
            return new JSONObject(body).optLong("retry_after_ms", 0);
        } catch (JSONException exception) {
            return 0;
        }
    }

    static HttpUrl.Builder url(String path) {
        return HttpUrl.parse(BASE).newBuilder().addPathSegment(path);
    }

    /** Room summary from an incremental {@code /sync} entry. */
    private static Room room(Session session, String id, JSONObject room) {
        Map<String, String> names = new HashMap<>();
        Map<String, String> avatars = new HashMap<>();
        String title = null;
        String avatar = null;
        String kind = valueOr(session.roomKinds, id, "");
        JSONObject roomData = room.optJSONObject("account_data");
        JSONArray dataEvents = roomData == null ? null : roomData.optJSONArray("events");
        if (dataEvents != null) for (int i = 0; i < dataEvents.length(); i++) {
            JSONObject event = dataEvents.optJSONObject(i);
            if (event == null || !HIDDEN_EVENT.equals(event.optString("type"))) continue;
            JSONObject content = event.optJSONObject("content");
            if (content != null && content.optBoolean("hidden")) session.hiddenRooms.add(id);
            else session.hiddenRooms.remove(id);
        }
        JSONObject state = room.optJSONObject("state");
        JSONArray events = state == null ? null : state.optJSONArray("events");
        if (events != null) for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null) continue;
            JSONObject content = event.optJSONObject("content");
            if (content == null) continue;
            String type = event.optString("type");
            if (NAME_EVENT.equals(type)) title = content.optString("name", null);
            if (AVATAR_EVENT.equals(type)) avatar = content.optString("url", null);
            if (CREATE_EVENT.equals(type)) kind = content.optString("type", kind);
            if (MEMBER_EVENT.equals(type)) {
                String user = event.optString("state_key", "");
                names.put(user, content.optString("displayname", ""));
                avatars.put(user, content.optString("avatar_url", ""));
            }
        }
        for (Map.Entry<String, String> member : names.entrySet())
            if (isBlank(member.getValue())) member.setValue(knownName(member.getKey()));
        String preview = "";
        long timestamp = 0;
        String sender = null;
        JSONObject timeline = room.optJSONObject("timeline");
        events = timeline == null ? null : timeline.optJSONArray("events");
        if (events != null) for (int i = events.length() - 1; i >= 0; i--) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !isMessage(event)) continue;
            JSONObject content = event.optJSONObject("content");
            preview = preview(event, content);
            timestamp = event.optLong("origin_server_ts", 0);
            sender = senderName(session, event, names);
            break;
        }
        int unread = unreadCount(room);
        if (kind.isEmpty() && session.directRooms.contains(id)) kind = "direct";
        if (kind.isEmpty() && otherMembers(session, names) > 1) kind = "private_group";
        session.roomKinds.put(id, kind);
        if (avatar == null || avatar.isEmpty()) avatar = memberAvatar(session, names, avatars);
        rememberPeer(session, id, names);
        String displayTitle = name(session, id, title, names);
        session.roomMeta.put(id, new String[]{displayTitle, avatar});
        return withPeople(session, new Room(id, displayTitle, preview, timestamp, avatar, unread,
                sender, kind, session.pinnedRooms.contains(id), session.mutedRooms.contains(id)), names);
    }

    private static Room withPeople(Session session, Room room, Map<String, String> names) {
        for (String user : names.keySet()) {
            if (room.people.size() == 2) break;
            if (!user.equals(session.userId)) room.people.add(user);
        }
        session.roomPeople.put(room.id, new ArrayList<>(room.people));
        return room;
    }

    /** The room's own account data hides it, as Reddit's "hide chat" does. */
    private static boolean hidden(JSONObject room) {
        JSONObject data = room.optJSONObject("account_data");
        JSONArray events = data == null ? null : data.optJSONArray("events");
        if (events != null) for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !HIDDEN_EVENT.equals(event.optString("type"))) continue;
            JSONObject content = event.optJSONObject("content");
            return content != null && content.optBoolean("hidden");
        }
        return false;
    }

    /** A room Reddit hasn't finished moving to its current chat, which Reddit doesn't list. */
    private static boolean migrating(JSONObject room) {
        String status = stateString(room, MIGRATION_EVENT, "status");
        return status != null && !"completed".equals(status);
    }

    /** A field of the latest [type] state event in the room's state or timeline. */
    private static String stateString(JSONObject room, String type, String field) {
        String value = null;
        for (String part : new String[]{"state", "timeline"}) {
            JSONObject group = room.optJSONObject(part);
            JSONArray events = group == null ? null : group.optJSONArray("events");
            if (events != null) for (int i = 0; i < events.length(); i++) {
                JSONObject event = events.optJSONObject(i);
                if (event == null || !type.equals(event.optString("type"))) continue;
                JSONObject content = event.optJSONObject("content");
                if (content != null && content.has(field)) value = content.optString(field);
            }
        }
        return value;
    }

    /**
     * Reddit's chat server attaches reaction totals to messages only for requests that look like its
     * website's, so chat requests carry the website's origin and the system browser's user agent.
     */
    private static Response asWebsite(okhttp3.Interceptor.Chain chain) throws IOException {
        Request request = chain.request();
        if (!MATRIX_HOST.equals(request.url().host())) return chain.proceed(request);
        return chain.proceed(request.newBuilder().header("Origin", WEBSITE_ORIGIN)
                .header("Accept", "application/json").header("User-Agent", browserAgent()).build());
    }

    private static String browserAgent() {
        if (browserAgent == null)
            browserAgent = android.webkit.WebSettings.getDefaultUserAgent(app.morphe.extension.shared.Utils.getContext());
        return browserAgent;
    }

    /**
     * Names senders the chat server left unnamed, which would otherwise show as their account id:
     * the user is the selected account, and others come from one Reddit lookup by account id.
     */
    static void fillNames(Session session, JSONArray events, Map<String, String> names) {
        if (isBlank(names.get(session.userId))) names.put(session.userId, session.account);
        Map<String, String> unnamed = new HashMap<>();
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !isMessage(event)) continue;
            String sender = event.optString("sender", "");
            if (!isBlank(names.get(sender))) continue;
            String known;
            synchronized (REDDIT_NAMES) {
                known = REDDIT_NAMES.get(sender);
            }
            String id = redditId(sender);
            if (known != null) names.put(sender, known);
            else if (id != null) unnamed.put(id, sender);
        }
        lookUpNames(unnamed, names);
    }

    /** Names each of [unnamed]'s users, keyed by Reddit account id, in one Reddit lookup. */
    private static void lookUpNames(Map<String, String> unnamed, Map<String, String> names) {
        if (unnamed.isEmpty()) return;
        JSONObject users;
        try {
            users = redditUsers(unnamed.keySet());
        } catch (IOException | JSONException unavailable) {
            return;
        }
        for (Map.Entry<String, String> entry : unnamed.entrySet()) {
            JSONObject user = users.optJSONObject(entry.getKey());
            String name = user == null ? DELETED_NAME : user.optString("name", "");
            if (name.isEmpty()) continue;
            names.put(entry.getValue(), name);
            synchronized (REDDIT_NAMES) {
                REDDIT_NAMES.put(entry.getValue(), name);
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isEmpty();
    }

    /**
     * Reddit limits images, GIFs and stickers only in modmail and Reddit's own titled chats, by the
     * room's power levels: message types under {@code com.reddit.event_fields}, stickers as events.
     */
    private static void mediaRules(JSONArray state, String userId, Page page) {
        String type = null;
        JSONObject levels = null;
        if (state != null) for (int i = 0; i < state.length(); i++) {
            JSONObject event = state.optJSONObject(i);
            if (event == null) continue;
            JSONObject content = event.optJSONObject("content");
            if (content == null) continue;
            if (CHAT_TYPE_EVENT.equals(event.optString("type"))) type = content.optString("type");
            if ("m.room.power_levels".equals(event.optString("type"))) levels = content;
        }
        if (!"reddit_modmail".equals(type) && !"reddit_titled_direct".equals(type)) return;
        if (levels == null) {
            page.images = page.stickers = true;
            return;
        }
        JSONObject users = levels.optJSONObject("users");
        int mine = users != null && users.has(userId) ? users.optInt(userId) : levels.optInt("users_default", 0);
        JSONObject events = levels.optJSONObject("events");
        int defaultLevel = levels.optInt("events_default", 0);
        int messageLevel = events != null && events.has(MESSAGE_EVENT) ? events.optInt(MESSAGE_EVENT) : defaultLevel;
        int stickerLevel = events != null && events.has(STICKER_EVENT) ? events.optInt(STICKER_EVENT) : defaultLevel;
        JSONObject fields = levels.optJSONObject("com.reddit.event_fields");
        JSONObject message = fields == null ? null : fields.optJSONObject(MESSAGE_EVENT);
        JSONObject types = message == null ? null : message.optJSONObject("msgtype");
        int imageLevel = types == null ? 0 : types.has("m.image") ? types.optInt("m.image") : types.optInt("*", 0);
        page.images = mine >= messageLevel && mine >= imageLevel;
        page.stickers = mine >= stickerLevel;
    }

    /** The seq id an older page continues from, or empty at the start of the room. */

    private static String oldestSeq(JSONArray events) {
        long oldest = Long.MAX_VALUE;
        if (events != null) for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event != null && event.has("seq_id")) oldest = Math.min(oldest, event.optLong("seq_id"));
        }
        return oldest == Long.MAX_VALUE || oldest <= 0 ? "" : String.valueOf(oldest);
    }

    static boolean isMessage(JSONObject event) {
        String type = event.optString("type");
        return MESSAGE_EVENT.equals(type) || STICKER_EVENT.equals(type);
    }

    private static String preview(JSONObject event, JSONObject content) {
        JSONObject unsigned = event.optJSONObject("unsigned");
        if (unsigned != null && unsigned.has("redacted_because")) return "Message deleted";
        return preview(event.optString("type"), content);
    }

    private static String preview(String eventType, JSONObject content) {
        if (content == null) return "Message unavailable";
        if (STICKER_EVENT.equals(eventType)) return "Sticker";
        String type = content.optString("msgtype", "");
        if ("m.image".equals(type)) return isGif(content) ? "GIF" : "Image";
        String body = content.optString("body", "");
        if (!body.isEmpty()) return body;
        if ("m.video".equals(type)) return "Video";
        if ("m.audio".equals(type)) return "Audio";
        if ("m.file".equals(type)) return "File";
        return "Message unavailable";
    }

    private static boolean isGif(JSONObject content) {
        JSONObject info = content.optJSONObject("info");
        return info != null && "image/gif".equals(info.optString("mimetype"));
    }

    /** The media of an image, GIF or sticker message. */
    private static Media media(JSONObject event, JSONObject content) {
        if (content == null) return null;
        boolean sticker = STICKER_EVENT.equals(event.optString("type"));
        if (!sticker && !"m.image".equals(content.optString("msgtype"))) return null;
        String url = content.optString("url", "");
        if (url.isEmpty()) return null;
        JSONObject info = content.optJSONObject("info");
        return new Media(url, info == null ? 0 : info.optInt("w", 0), info == null ? 0 : info.optInt("h", 0),
                sticker);
    }

    /**
     * An address Sync's image viewer can open without the chat token: the media server's redirect
     * target, or a copy in the app cache when it answers directly.
     */
    public static void viewableUrl(String mxc, Callback<String> callback) {
        String url = mediaUrl(mxc);
        if (url == null || !url.startsWith(MEDIA)) {
            callback.complete(url, url == null ? "Media unavailable" : null);
            return;
        }
        IO.execute(() -> {
            String viewable = null;
            String token = mediaToken();
            if (token != null) try (Response response = HTTP.newBuilder().followRedirects(false)
                    .followSslRedirects(false).build().newCall(new Request.Builder().url(url)
                            .header("Authorization", "Bearer " + token).build()).execute()) {
                String location = response.header("Location");
                if (response.isRedirect() && location != null) {
                    HttpUrl target = response.request().url().resolve(location);
                    viewable = target == null ? null : target.toString();
                } else if (response.isSuccessful() && response.body() != null) {
                    viewable = cacheCopy(url, response.body().bytes(), response.header("Content-Type", ""));
                }
            } catch (IOException | RuntimeException unavailable) {
                viewable = null;
            }
            String result = viewable;
            MAIN.post(() -> callback.complete(result, result == null ? "Media unavailable" : null));
        });
    }

    private static String cacheCopy(String url, byte[] bytes, String type) throws IOException {
        java.io.File folder = new java.io.File(app.morphe.extension.shared.Utils.getContext().getCacheDir(), "chat-media");
        if (!folder.isDirectory() && !folder.mkdirs()) return null;
        String extension = type.contains("gif") ? ".gif" : type.contains("png") ? ".png" : ".jpg";
        java.io.File file = new java.io.File(folder, Integer.toHexString(url.hashCode()) + extension);
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
            out.write(bytes);
        }
        return android.net.Uri.fromFile(file).toString();
    }

    /** A full-size download address for [mxc], or a Reddit-hosted address as is. */
    public static String mediaUrl(String mxc) {
        HttpUrl external = mxc == null ? null : HttpUrl.parse(mxc);
        if (external != null && "https".equals(external.scheme()) && ChatAvatars.redditHost(external.host()))
            return external.toString();
        String[] parts = mxcParts(mxc);
        if (parts == null) return null;
        return HttpUrl.parse(MEDIA).newBuilder().addPathSegment("download")
                .addPathSegment(parts[0]).addPathSegment(parts[1]).build().toString();
    }

    /** Homeserver-provided unread counter for one synced room. */
    private static int unreadCount(JSONObject room) {
        JSONObject unread = room.optJSONObject("unread_notifications");
        if (unread == null) return 0;
        return Math.max(unread.optInt("notification_count", 0),
                unread.optInt("highlight_count", 0));
    }

    /**
     * Room summary for a joined room that the initial {@code /sync} omitted. Reddit's homeserver
     * refuses full room state (403) and its single-event reads (404), so names come from the member
     * events carried by a small page of the room's own timeline.
     */
    private static Room describe(Session session, String id) throws IOException, JSONException {
        Map<String, String> names = new HashMap<>();
        Map<String, String> avatars = new HashMap<>();
        String title = null;
        String avatar = null;
        String kind = valueOr(session.roomKinds, id, "");
        String preview = "";
        long timestamp = 0;
        String sender = null;
        String from = null;
        for (int page = 0; page < 2 && timestamp == 0; page++) {
            HttpUrl.Builder target = url("rooms").addPathSegment(id).addPathSegment("messages")
                    .addQueryParameter("dir", "b").addQueryParameter("limit", "50");
            if (from != null) target.addQueryParameter("from", from);
            JSONObject response = get(session, target.build());
            JSONArray state = response.optJSONArray("state");
            if (state != null) for (int i = 0; i < state.length(); i++) {
                JSONObject event = state.optJSONObject(i);
                if (event == null) continue;
                JSONObject content = event.optJSONObject("content");
                if (content == null) continue;
                String type = event.optString("type");
                if (NAME_EVENT.equals(type)) title = content.optString("name", null);
                if (AVATAR_EVENT.equals(type)) avatar = content.optString("url", null);
                if (CREATE_EVENT.equals(type)) kind = content.optString("type", kind);
                if (MEMBER_EVENT.equals(type)) {
                    String user = event.optString("state_key", "");
                    names.put(user, content.optString("displayname", ""));
                    avatars.put(user, content.optString("avatar_url", ""));
                }
            }
            JSONArray chunk = response.optJSONArray("chunk");
            collectMembers(chunk, names, avatars);
            if (chunk != null) for (int i = 0; i < chunk.length(); i++) {
                JSONObject event = chunk.optJSONObject(i);
                if (event == null || !isMessage(event)) continue;
                JSONObject content = event.optJSONObject("content");
                preview = preview(event, content);
                timestamp = event.optLong("origin_server_ts", 0);
                sender = senderName(session, event, names);
                break;
            }
            String next = response.optString("end", "");
            if (chunk == null || chunk.length() == 0 || next.isEmpty() || next.equals(from)) break;
            from = next;
        }
        if (avatar == null || avatar.isEmpty()) avatar = memberAvatar(session, names, avatars);
        if ((title == null || title.isEmpty() || avatar == null || avatar.isEmpty())
                && (title == null || title.isEmpty() || otherMembers(session, names) <= 1)) {
            try {
                JSONObject members = get(session, url("rooms").addPathSegment(id)
                        .addPathSegment("members").build());
                collectMembers(members.optJSONArray("chunk"), names, avatars);
                if (avatar == null || avatar.isEmpty()) avatar = memberAvatar(session, names, avatars);
            } catch (HttpError denied) {
                if (denied.status == 429) throw denied;
            }
        }
        if (kind.isEmpty() && session.directRooms.contains(id)) kind = "direct";
        if (kind.isEmpty() && otherMembers(session, names) > 1) kind = "private_group";
        session.roomKinds.put(id, kind);
        rememberPeer(session, id, names);
        title = name(session, id, title, names);
        session.roomMeta.put(id, new String[]{title, avatar});
        return withPeople(session, new Room(id, title, preview, timestamp, avatar, 0, sender,
                kind, session.pinnedRooms.contains(id), session.mutedRooms.contains(id)), names);
    }

    private static String name(Session session, String id, String named, Map<String, String> names) {
        if (named != null && !named.isEmpty()) return named;
        List<String> others = new ArrayList<>();
        for (Map.Entry<String, String> member : names.entrySet())
            if (!member.getKey().equals(session.userId) && !member.getValue().isEmpty())
                others.add(member.getValue());
        if (others.size() == 1) return others.get(0);
        if (others.size() > 1) {
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < Math.min(3, others.size()); i++) {
                if (joined.length() > 0) joined.append(", ");
                joined.append(others.get(i));
            }
            if (others.size() > 3) joined.append(" +").append(others.size() - 3);
            return joined.toString();
        }
        return id;
    }

    private static int otherMembers(Session session, Map<String, String> names) {
        int count = 0;
        for (String user : names.keySet()) if (!session.userId.equals(user)) count++;
        return count;
    }

    private static void accountData(Session session, JSONObject data) {
        JSONArray events = data == null ? null : data.optJSONArray("events");
        if (events == null) return;
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null) continue;
            JSONObject content = event.optJSONObject("content");
            if (content == null) continue;
            if (PINNED_EVENT.equals(event.optString("type"))) {
                session.pinnedRooms.clear();
                JSONArray pins = content.optJSONArray("rooms");
                if (pins != null) for (int j = 0; j < pins.length(); j++)
                    session.pinnedRooms.add(pins.optString(j, ""));
            } else if ("m.push_rules".equals(event.optString("type"))) {
                JSONObject global = content.optJSONObject("global");
                JSONObject rules = global == null ? null : global.optJSONObject("room");
                if (rules != null) {
                    session.mutedRooms.clear();
                    for (java.util.Iterator<String> ids = rules.keys(); ids.hasNext(); ) {
                        String id = ids.next();
                        JSONObject rule = rules.optJSONObject(id);
                        JSONArray actions = rule == null ? null : rule.optJSONArray("actions");
                        if (actions != null) for (int j = 0; j < actions.length(); j++)
                            if ("dont_notify".equals(actions.optString(j)))
                                session.mutedRooms.add(id);
                    }
                }
            } else if ("m.direct".equals(event.optString("type"))) {
                session.directRooms.clear();
                session.directPeers.clear();
                for (java.util.Iterator<String> users = content.keys(); users.hasNext(); ) {
                    String user = users.next();
                    JSONArray ids = content.optJSONArray(user);
                    if (ids != null) for (int j = 0; j < ids.length(); j++) {
                        session.directRooms.add(ids.optString(j, ""));
                        session.directPeers.put(ids.optString(j, ""), user);
                    }
                }
            }
        }
    }

    /** A room with exactly one other member is a one-to-one chat with that member. */
    private static void rememberPeer(Session session, String id, Map<String, String> names) {
        String peer = null;
        for (String user : names.keySet()) {
            if (user.equals(session.userId)) continue;
            if (peer != null) return;
            peer = user;
        }
        if (peer != null) session.directPeers.put(id, peer);
    }

    /**
     * The other person in a one-to-one chat, from {@code m.direct} or the room's members. A pending
     * request names the person who sent it, so it shows their picture as Reddit does.
     */
    public static String directPeer(String roomId) {
        String peer = sessionPeer(roomId);
        if (peer != null) return peer;
        // Before this session has worked the chat out, the person found last time.
        String account = CurrentAccount.name();
        return account == null ? null : ChatStore.peer(account, roomId);
    }

    /** The other person as this session knows it. */
    static String sessionPeer(String roomId) {
        Session current = session;
        if (current == null || !current.account.equalsIgnoreCase(CurrentAccount.name())) return null;
        String peer = current.directPeers.get(roomId);
        return peer != null ? peer : current.inviters.get(roomId);
    }

    /**
     * A user's avatar. Reddit's chat member events carry none, so like Reddit's website it comes from
     * the Reddit profile: chat user ids are batched into one lookup by account id, and a username
     * without one is looked up alone. Deleted accounts get Reddit's deleted-user picture. Results are
     * cached per account, an empty string meaning none.
     */
    public static void profileAvatar(String account, String userId, String username,
                                     Callback<String> callback) {
        String key = account.toLowerCase(Locale.ROOT) + '\u0000'
                + (userId != null ? userId : "u/" + username.toLowerCase(Locale.ROOT));
        String accountId = redditId(userId);
        synchronized (PROFILE_AVATARS) {
            loadPeople(account);
            String known = PROFILE_AVATARS.get(key);
            Long checked = PROFILE_CHECKED.get(key);
            boolean stale = checked != null && System.currentTimeMillis() - checked > PROFILE_RECHECK_MS;
            if (known != null) {
                callback.complete(known.isEmpty() ? null : known, null);
                // A stored picture shows at once and is looked up again in the background once old.
                if (!stale || AVATAR_WAITERS.containsKey(key)) return;
                PROFILE_CHECKED.put(key, System.currentTimeMillis());
            }
            List<Callback<String>> waiting = AVATAR_WAITERS.get(key);
            if (waiting != null) {
                waiting.add(callback);
                return;
            }
            waiting = new ArrayList<>();
            if (known == null) waiting.add(callback);
            AVATAR_WAITERS.put(key, waiting);
            if (accountId != null) {
                AVATAR_BATCH.put(accountId, key);
                if (AVATAR_BATCH.size() == 1)
                    PROFILES.schedule(() -> lookupBatch(account), AVATAR_BATCH_DELAY_MS, TimeUnit.MILLISECONDS);
                return;
            }
        }
        PROFILES.execute(() -> {
            String avatar = null;
            if (account.equalsIgnoreCase(CurrentAccount.name())) try {
                avatar = redditIcon(username);
            } catch (IOException unavailable) {
                avatar = unavailable instanceof HttpError && ((HttpError) unavailable).status == 429 ? null : "";
            }
            avatarFound(key, avatar);
        });
    }

    /**
     * The name of [event]'s sender. The user's own member event is often missing from what the sync
     * sends, so their own messages are named after the account.
     */
    private static String senderName(Session session, JSONObject event, Map<String, String> names) {
        String user = event.optString("sender", "");
        if (user.equals(session.userId)) return session.account;
        String name = names.get(user);
        return isBlank(name) ? knownName(user) : name;
    }

    /** A name [resolveNames] or [fillNames] looked up for [user], or empty. */
    private static String knownName(String user) {
        synchronized (REDDIT_NAMES) {
            String name = REDDIT_NAMES.get(user);
            return name == null ? "" : name;
        }
    }

    /**
     * Looks up, in one request, everyone the chat server sends without a name in a chat list sync,
     * members and senders of joined chats and invites, so chats never show account ids.
     */
    private static void resolveNames(Session session, JSONObject roomGroup) {
        if (roomGroup == null) return;
        Map<String, String> named = new HashMap<>();
        Set<String> seen = new java.util.HashSet<>();
        for (String section : new String[]{"join", "invite", "peek"}) {
            JSONObject group = roomGroup.optJSONObject(section);
            if (group == null) continue;
            for (java.util.Iterator<String> it = group.keys(); it.hasNext(); ) {
                JSONObject room = group.optJSONObject(it.next());
                if (room == null) continue;
                for (String part : new String[]{"state", "timeline", "invite_state"}) {
                    JSONObject events = room.optJSONObject(part);
                    JSONArray list = events == null ? null : events.optJSONArray("events");
                    if (list != null) for (int i = 0; i < list.length(); i++) {
                        JSONObject event = list.optJSONObject(i);
                        if (event == null) continue;
                        String sender = event.optString("sender", "");
                        if (!sender.isEmpty()) seen.add(sender);
                        if (!MEMBER_EVENT.equals(event.optString("type"))) continue;
                        String user = event.optString("state_key", "");
                        JSONObject content = event.optJSONObject("content");
                        String name = content == null ? "" : content.optString("displayname", "");
                        seen.add(user);
                        if (!name.isEmpty()) named.put(user, name);
                    }
                }
            }
        }
        Map<String, String> unnamed = new HashMap<>();
        for (String user : seen) {
            if (user.isEmpty() || user.equals(session.userId) || named.containsKey(user) || !knownName(user).isEmpty())
                continue;
            String id = redditId(user);
            if (id != null) unnamed.put(id, user);
        }
        List<String> ids = new ArrayList<>(unnamed.keySet());
        for (int start = 0; start < ids.size(); start += NAME_BATCH) {
            Set<String> batch = new java.util.LinkedHashSet<>(ids.subList(start, Math.min(ids.size(), start + NAME_BATCH)));
            JSONObject users;
            try {
                users = redditUsers(batch);
            } catch (IOException | JSONException unavailable) {
                Log.i(TAG, "chat names unavailable: " + unavailable.getClass().getSimpleName());
                return;
            }
            synchronized (REDDIT_NAMES) {
                for (String id : batch) {
                    JSONObject user = users.optJSONObject(id);
                    String name = user == null ? DELETED_NAME : user.optString("name", "");
                    if (!name.isEmpty()) REDDIT_NAMES.put(unnamed.get(id), name);
                }
            }
        }
    }

    /**
     * What a new request [invited] says, for a notification: its newest message, else the invite itself.
     * Null for a request Reddit doesn't list under Requests: hidden, still moving to the new chat, or
     * possibly spam. [peek] is Reddit's extra section for the request, when sent.
     */
    static Message request(Session session, JSONObject invited, JSONObject peek) {
        if (peek != null && (hidden(peek) || migrating(peek))) return null;
        String spam = peek == null ? null : stateString(peek, SPAM_EVENT, "status");
        if ("spam".equals(spam) || "unverified".equals(spam)) return null;
        JSONObject inviteState = invited == null ? null : invited.optJSONObject("invite_state");
        JSONArray state = inviteState == null ? null : inviteState.optJSONArray("events");
        JSONObject timeline = peek == null ? null : peek.optJSONObject("timeline");
        JSONArray events = timeline == null ? null : timeline.optJSONArray("events");
        Map<String, String> names = new HashMap<>();
        Map<String, String> avatars = new HashMap<>();
        collectMembers(state, names, avatars);
        collectMembers(events, names, avatars);
        if (events != null) {
            fillNames(session, events, names);
            for (int i = events.length() - 1; i >= 0; i--) {
                Message message = message(events.optJSONObject(i), names, avatars, session.userId);
                if (message != null && !message.mine) return message;
            }
        }
        if (state != null) for (int i = 0; i < state.length(); i++) {
            JSONObject event = state.optJSONObject(i);
            if (event == null || !MEMBER_EVENT.equals(event.optString("type"))
                    || !session.userId.equals(event.optString("state_key"))) continue;
            String sender = event.optString("sender", "");
            String id = redditId(sender);
            if (isBlank(names.get(sender))) {
                String known = knownName(sender);
                if (!known.isEmpty()) names.put(sender, known);
                else if (id != null) lookUpNames(Collections.singletonMap(id, sender), names);
            }
            String name = names.get(sender);
            return new Message(event.optString("event_id", ""), sender,
                    name == null || name.isEmpty() ? localpart(sender) : name, avatars.get(sender),
                    "Chat request", event.optLong("origin_server_ts", 0), false, null, null);
        }
        return null;
    }

    /** New request [id] as its row in Requests, named after its subject as Reddit lists it, else its sender. */
    static Room requestRoom(String id, JSONObject invited, Message message) {
        JSONObject inviteState = invited == null ? null : invited.optJSONObject("invite_state");
        JSONArray state = inviteState == null ? null : inviteState.optJSONArray("events");
        String subject = null;
        if (state != null) for (int i = 0; i < state.length(); i++) {
            JSONObject event = state.optJSONObject(i);
            JSONObject content = event == null ? null : event.optJSONObject("content");
            if (content != null && NAME_EVENT.equals(event.optString("type")))
                subject = content.optString("name", null);
        }
        return new Room(id, isBlank(subject) ? message.senderName : subject,
                message.senderName + ": " + message.body, message.timestamp, message.avatar, 0,
                message.senderName, REQUEST, false, false);
    }

    /**
     * Adds to [rooms] each chat in [left] that was a request turned down: the user's membership went from
     * invited to left. Its messages stay readable, as a request's are.
     */
    private static int closedRequests(Session session, JSONObject left, List<Room> rooms) {
        if (left == null) return 0;
        int count = 0;
        for (java.util.Iterator<String> it = left.keys(); it.hasNext(); ) {
            String id = it.next();
            JSONObject room = left.optJSONObject(id);
            JSONObject timeline = room == null ? null : room.optJSONObject("timeline");
            JSONArray events = timeline == null ? null : timeline.optJSONArray("events");
            JSONObject stateSection = room == null ? null : room.optJSONObject("state");
            JSONArray state = stateSection == null ? null : stateSection.optJSONArray("events");
            if (events == null || !declined(session, events) && (state == null || !declined(session, state))) continue;
            Map<String, String> names = new HashMap<>();
            Map<String, String> avatars = new HashMap<>();
            collectMembers(state, names, avatars);
            collectMembers(events, names, avatars);
            String subject = null;
            String latest = null;
            long at = 0;
            for (JSONArray part : new JSONArray[]{state, events}) {
                if (part == null) continue;
                for (int i = 0; i < part.length(); i++) {
                    JSONObject event = part.optJSONObject(i);
                    if (event == null) continue;
                    at = Math.max(at, event.optLong("origin_server_ts", 0));
                    JSONObject content = event.optJSONObject("content");
                    if (NAME_EVENT.equals(event.optString("type")) && content != null)
                        subject = content.optString("name", subject);
                    if (part == events && isMessage(event)) {
                        String sender = senderName(session, event, names);
                        String text = preview(event, content);
                        latest = sender == null || sender.isEmpty() ? text : sender + ": " + text;
                    }
                }
            }
            session.inviteTimelines.put(id, events);
            session.inviteNames.put(id, names);
            rooms.add(withPeople(session, new Room(id, name(session, id, subject, names),
                    latest != null ? latest : "Request closed", at, memberAvatar(session, names, avatars), 0, null,
                    CLOSED_REQUEST, false, false), names));
            count++;
        }
        return count;
    }

    /** Whether [events] has the user leaving a chat they were only invited to. */
    private static boolean declined(Session session, JSONArray events) {
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !MEMBER_EVENT.equals(event.optString("type"))
                    || !session.userId.equals(event.optString("state_key"))) continue;
            JSONObject content = event.optJSONObject("content");
            JSONObject unsigned = event.optJSONObject("unsigned");
            JSONObject previous = unsigned == null ? null : unsigned.optJSONObject("prev_content");
            if (content != null && "leave".equals(content.optString("membership"))
                    && previous != null && "invite".equals(previous.optString("membership"))) return true;
        }
        return false;
    }

    /** A pending request's messages, as Reddit sends them before it is accepted. */
    private static Page invitePage(Session session, String roomId) throws IOException, JSONException {
        JSONArray events = session.inviteTimelines.get(roomId);
        // A request opened before the chat list loaded, as from its notification, loads the list first.
        if (events == null) {
            loadRooms(session);
            events = session.inviteTimelines.get(roomId);
        }
        if (events == null) throw new IOException("Conversation unavailable");
        Map<String, String> names = new HashMap<>(valueOr(session.inviteNames, roomId, Collections.emptyMap()));
        fillNames(session, events, names);
        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < events.length(); i++) {
            Message message = message(events.optJSONObject(i), names, new HashMap<>(), session.userId);
            if (message != null) messages.add(message);
        }
        Collections.sort(messages, (a, b) -> Long.compare(a.timestamp, b.timestamp));
        return new Page(messages, null);
    }

    /** Who sent the pending request [roomId], as a Reddit username, or null. */
    public static String inviter(String roomId) {
        Session current = session;
        if (current == null || !current.account.equalsIgnoreCase(CurrentAccount.name())) return null;
        String user = current.inviters.get(roomId);
        if (user == null || user.isEmpty()) return null;
        Map<String, String> names = current.inviteNames.get(roomId);
        String name = names == null ? null : names.get(user);
        return name == null || name.isEmpty() ? null : name;
    }

    /** What a request shows about the person sending it. */
    public static final class Profile {
        public final long karma;
        /** When the account was made, in seconds. */
        public final long created;
        public final String avatar;

        Profile(long karma, long created, String avatar) {
            this.karma = karma;
            this.created = created;
            this.avatar = avatar;
        }
    }

    /** u/[username]'s karma, account age and picture, from their Reddit profile. */
    public static void profile(String username, Callback<Profile> callback) {
        PROFILES.execute(() -> {
            Profile profile = null;
            Request request = username == null || !username.matches("[A-Za-z0-9_-]{3,20}") ? null
                    : redditRequest("https://oauth.reddit.com/user/" + username + "/about.json?raw_json=1");
            if (request != null) try (Response response = HTTP.newCall(request).execute()) {
                JSONObject data = response.isSuccessful() && response.body() != null
                        ? new JSONObject(response.body().string()).optJSONObject("data") : null;
                if (data != null) profile = new Profile(data.optLong("total_karma",
                        data.optLong("link_karma") + data.optLong("comment_karma")),
                        data.optLong("created_utc"), data.optString("icon_img", ""));
            } catch (IOException | JSONException unavailable) {
                Log.w(TAG, "request profile unavailable: " + unavailable.getClass().getSimpleName());
            }
            Profile found = profile;
            MAIN.post(() -> callback.complete(found, found == null ? "Profile unavailable" : null));
        });
    }

    /** {@code @t2_abc:reddit.com} names the Reddit account {@code t2_abc}. */
    private static String redditId(String userId) {
        String local = userId == null ? "" : localpart(userId);
        return local.matches("t2_[a-z0-9]+") ? local : null;
    }

    private static void lookupBatch(String account) {
        Map<String, String> batch = new HashMap<>();
        synchronized (PROFILE_AVATARS) {
            java.util.Iterator<Map.Entry<String, String>> pending = AVATAR_BATCH.entrySet().iterator();
            while (pending.hasNext() && batch.size() < AVATAR_BATCH_MAX) {
                Map.Entry<String, String> entry = pending.next();
                batch.put(entry.getKey(), entry.getValue());
                pending.remove();
            }
            if (!AVATAR_BATCH.isEmpty()) PROFILES.execute(() -> lookupBatch(account));
        }
        JSONObject users = null;
        boolean retry = false;
        if (account.equalsIgnoreCase(CurrentAccount.name())) try {
            users = redditUsers(batch.keySet());
        } catch (IOException | JSONException unavailable) {
            retry = unavailable instanceof HttpError && ((HttpError) unavailable).status == 429;
        }
        for (Map.Entry<String, String> entry : batch.entrySet()) {
            JSONObject user = users == null ? null : users.optJSONObject(entry.getKey());
            String avatar = retry ? null : users == null ? ""
                    : user == null ? DELETED_AVATAR : user.optString("profile_img", "");
            avatarFound(entry.getValue(), avatar);
        }
    }

    /** Reads [account]'s stored profile pictures once, so rows show them without asking Reddit. */
    private static void loadPeople(String account) {
        String owner = account.toLowerCase(Locale.ROOT);
        if (!PEOPLE_LOADED.add(owner)) return;
        for (Map.Entry<String, ChatStore.Person> person : ChatStore.people(account).entrySet()) {
            String key = owner + '\u0000' + person.getKey();
            if (PROFILE_AVATARS.containsKey(key)) continue;
            PROFILE_AVATARS.put(key, person.getValue().avatar);
            PROFILE_CHECKED.put(key, person.getValue().checked);
        }
    }

    /** Caches [avatar] unless it is null (try again later), and answers everyone waiting for it. */
    private static void avatarFound(String key, String avatar) {
        List<Callback<String>> waiting;
        synchronized (PROFILE_AVATARS) {
            if (avatar != null) {
                PROFILE_AVATARS.put(key, avatar);
                PROFILE_CHECKED.put(key, System.currentTimeMillis());
                int split = key.indexOf('\u0000');
                ChatStore.putPerson(key.substring(0, split), key.substring(split + 1), avatar);
            }
            waiting = AVATAR_WAITERS.remove(key);
        }
        if (waiting != null && waiting.isEmpty()) return;
        String result = avatar == null || avatar.isEmpty() ? null : avatar;
        if (waiting != null) MAIN.post(() -> {
            for (Callback<String> callback : waiting) callback.complete(result, null);
        });
    }

    private static Request redditRequest(String url) {
        android.content.Context context = app.morphe.extension.shared.Utils.getContext();
        String bearer = context == null ? null
                : app.mix.extension.syncforreddit.oauth.AccessTokens.current(context);
        if (bearer == null) return null;
        return new Request.Builder().url(url)
                .header("Authorization", "Bearer " + bearer)
                .header("User-Agent", app.mix.extension.syncforreddit.oauth.OAuthClientSettings.userAgent())
                .build();
    }

    /** Reddit's public profile data for account ids, keyed by id. Deleted accounts are left out. */
    private static JSONObject redditUsers(Set<String> ids) throws IOException, JSONException {
        Request request = redditRequest("https://oauth.reddit.com/api/user_data_by_account_ids.json?raw_json=1&ids="
                + android.text.TextUtils.join(",", ids));
        if (request == null) throw new IOException("No Reddit token");
        try (Response response = HTTP.newCall(request).execute()) {
            if (response.code() == 429) throw new HttpError(429, 0, false);
            // Reddit answers 404 when none of the ids exist any more.
            if (response.code() == 404) return new JSONObject();
            if (!response.isSuccessful() || response.body() == null) throw new IOException("Profiles unavailable");
            return new JSONObject(response.body().string());
        }
    }

    /** The profile picture Reddit shows for [username], or the deleted-user picture. */
    private static String redditIcon(String username) throws IOException {
        if (username == null || !username.matches("[A-Za-z0-9_-]{3,20}")) return "";
        Request request = redditRequest("https://oauth.reddit.com/user/" + username + "/about.json?raw_json=1");
        if (request == null) return "";
        try (Response response = HTTP.newCall(request).execute()) {
            if (response.code() == 429) throw new HttpError(429, 0, false);
            if (response.code() == 404) return DELETED_AVATAR;
            if (!response.isSuccessful() || response.body() == null) return "";
            JSONObject data = new JSONObject(response.body().string()).optJSONObject("data");
            // The round profile icon: an avatar's headshot when the user has one, else their picture.
            return data == null ? "" : data.optString("icon_img", "");
        } catch (JSONException changed) {
            return "";
        }
    }

    private static String memberAvatar(Session session, Map<String, String> names,
                                       Map<String, String> avatars) {
        int otherMembers = 0;
        String avatar = null;
        for (String user : names.keySet()) {
            if (session.userId.equals(user)) continue;
            otherMembers++;
            avatar = avatars.get(user);
        }
        return otherMembers == 1 && avatar != null && !avatar.isEmpty() ? avatar : null;
    }

    private static void collectMembers(JSONArray events, Map<String, String> names) {
        collectMembers(events, names, null);
    }

    private static void collectMembers(JSONArray events, Map<String, String> names,
                                       Map<String, String> avatars) {
        if (events == null) return;
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !MEMBER_EVENT.equals(event.optString("type"))) continue;
            JSONObject content = event.optJSONObject("content");
            if (content == null) continue;
            String display = content.optString("displayname", "");
            String user = event.optString("state_key", "");
            if (!display.isEmpty()) names.put(user, display);
            if (avatars != null) avatars.put(user, content.optString("avatar_url", ""));
        }
    }

    static Message message(JSONObject event, Map<String, String> names,
                                   Map<String, String> avatars, String userId) {
        if (event == null || !isMessage(event)) return null;
        JSONObject content = event.optJSONObject("content");
        JSONObject unsigned = event.optJSONObject("unsigned");
        if (content == null && (unsigned == null || !unsigned.has("redacted_because")))
            return null;
        String sender = event.optString("sender", "");
        // Reddit's server attaches the sender's profile and the message's reaction totals.
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject profile = relations == null ? null : relations.optJSONObject("com.reddit.profile");
        String display = names.get(sender);
        if ((display == null || display.isEmpty()) && profile != null) display = profile.optString("username", "");
        if (display == null || display.isEmpty()) display = localpart(sender);
        String avatar = avatars.get(sender);
        if ((avatar == null || avatar.isEmpty()) && profile != null) avatar = profile.optString("icon_url", null);
        JSONObject relates = content == null ? null : content.optJSONObject("m.relates_to");
        // A thread reply names the previous message as a fallback for clients without threads, which
        // isn't a quoted reply, so it shows none, as on Reddit.
        JSONObject reply = relates == null || relates.optBoolean("is_falling_back") ? null
                : relates.optJSONObject("m.in_reply_to");
        String body = preview(event, content);
        if (reply != null && body.startsWith("> ") && body.contains("\n\n"))
            body = body.substring(body.indexOf("\n\n") + 2);
        Message message = new Message(event.optString("event_id", ""), sender, display,
                avatar, body, event.optLong("origin_server_ts", 0), sender.equals(userId),
                reply == null ? null : reply.optString("event_id", null),
                ChatMarkdown.incomingHtml(content), ChatMarkdown.incomingRichText(content));
        boolean redacted = unsigned != null && unsigned.has("redacted_because");
        if (!redacted) message.media = media(event, content);
        JSONArray annotations = relations == null ? null : relations.optJSONArray("m.annotation");
        JSONObject thread = relations == null ? null : relations.optJSONObject("m.thread");
        if (thread != null) message.threadReplies = Math.max(0, thread.optInt("count", 0));
        if (annotations != null) for (int i = 0; i < annotations.length(); i++) {
            JSONObject reaction = annotations.optJSONObject(i);
            String key = reaction == null ? "" : reaction.optString("key", "");
            int count = reaction == null ? 0 : reaction.optInt("count", 0);
            if (key.isEmpty() || count <= 0) continue;
            message.reactions.put(key, count);
            String own = reaction.optString("current_user_annotation_event_id", "");
            if (!own.isEmpty()) message.myReactions.put(key, own);
        }
        return message;
    }

    /** {@code @t2_abc:reddit.com} carries the Reddit id, which keeps an unresolved sender readable. */
    private static String localpart(String userId) {
        if (userId == null) return "";
        String value = userId.startsWith("@") ? userId.substring(1) : userId;
        int colon = value.indexOf(':');
        return colon > 0 ? value.substring(0, colon) : value;
    }

    static final class HttpError extends IOException {
        final int status;
        final long retryAfterMs;
        final boolean unknownToken;

        HttpError(int status, long retryAfterMs, boolean unknownToken) {
            super("Chat HTTP " + status);
            this.status = status;
            this.retryAfterMs = retryAfterMs;
            this.unknownToken = unknownToken;
        }
    }
}
