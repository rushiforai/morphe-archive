package app.tweakbox.extension.reddit;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Unified read-only local reader for both Chats home and single-conversation search (C01).
 * Reads the active Matrix session's SQLite cache and reconciles live presentation state
 * through the exact same visibility, edit, redaction, pin, and ordering rules.
 */
final class ChatCache {
    interface Database {
        Cursor query(String sql);
    }

    /** Content scope. Type and visibility are labels. They must not decide what search can find. */
    private static final String READABLE = "r.membershipStr='JOIN'";

    private static final String CHATS_SELECT =
            "SELECT r.roomId,r.displayName,r.avatarUrl,r.isDirect,r.roomType,r.directUserId,r.membershipStr,"
                    + "r.isHiddenFromUser,r.lastActivityTime,r.subredditInfo,r.inviterDisplayName "
                    + "FROM room_summary r WHERE 1=1";

    private static final String USERS_SELECT =
            "SELECT userId,snoovatarUrl,iconUrl,avatarUrl,isNsfw,displayName FROM users";

    private static final String REDDIT_USERS_SELECT =
            "SELECT matrixId,redditId,snoovatarIconUrl,profileIconUrl,isNsfw,name FROM RedditUserEntity";

    private static final String HEROES_SELECT =
            "SELECT roomId,hero FROM room_summary_heroes";

    private static final String EVENTS_SELECT =
            "SELECT e.roomId,e.eventId,e.originServerTs,e.sender,t.senderName,t.senderAvatar,"
                    + "e.content,e.type,t.hasAggregation,e.unsignedData,t.parentId,t.seqId,t.scope FROM event e "
                    + "JOIN timeline_event t ON t.roomId=e.roomId AND t.eventId=e.eventId "
                    + "JOIN room_summary r ON r.roomId=e.roomId WHERE ";

    private static final String EVENTS_FILTER =
            " AND e.type IN ('m.room.message','m.sticker') AND e.isUseless=0 AND e.isEdit=0 "
                    + "AND e.content IS NOT NULL AND e.redacts IS NULL AND e.stateKey IS NULL "
                    + "ORDER BY e.originServerTs DESC, e.roomId ASC, e.eventId ASC";

    // Only real m.replace edits have editionEventType IS NULL; com.reddit.* rows are previews/moderation.
    private static final String EDITS_SELECT =
            "SELECT d.roomId,d.parentEventId,d.content,d.eventId,d.timestamp FROM edition_of_event d "
                    + "JOIN room_summary r ON r.roomId=d.roomId WHERE ";

    private static final String EDITS_FILTER =
            " AND d.isLocalEcho=0 AND (d.editionEventType IS NULL OR d.editionEventType='m.room.message') "
                    + "ORDER BY d.timestamp DESC, d.eventId DESC";

    private static final String PINS_SELECT =
            "SELECT e.roomId,e.content,e.unsignedData FROM event e "
                    + "INNER JOIN current_state_event cse ON cse.roomId=e.roomId AND cse.eventId=e.eventId "
                    + "JOIN room_summary r ON r.roomId=e.roomId WHERE ";

    private static final String PINS_FILTER =
            " AND cse.type='m.room.pinned_events' AND cse.stateKey=''";

    final List<ChatPeople.Member> rooms;
    final Map<String, ChatPeople.Member> roomById;
    final ChatSearchIndex index;
    final Set<String> pinnedKeys;
    final List<String> unresolvedPinIds;
    final Map<String, String> userAvatars;
    final boolean pinsSupported;
    final boolean cacheAvailable;
    final String currentUserId;

    final Set<String> blocked;
    ChatBrowse browse;
    /** Every native room row, unfiltered, for the account directory. */
    List<ChatRooms.Local> local = Collections.emptyList();
    ChatNames names = new ChatNames();
    /** Saved messages too old to keep in memory. Null when there are none. */
    Stored stored;
    /** Positions of everything Reddit has cached. */
    ChatNativeCoverage coverage = new ChatNativeCoverage();
    /** Last messages that only storage has, for chats that were on screen. */
    Map<String, ChatSearchIndex.Message> older = Collections.emptyMap();
    /** Chats that certainly hold no message. */
    Set<String> silent = Collections.emptySet();

    /** The newest message known in this chat, or null. */
    ChatSearchIndex.Message latest(String room) {
        List<ChatSearchIndex.Message> rows = index.byRoom.get(room);
        return rows == null ? older.get(room) : rows.get(0);
    }

    /** Newest and oldest time of what has not been read yet, for each chat where something is missing. */
    Map<String, long[]> missing = Collections.emptyMap();

    boolean hasUnread(Set<String> candidates, ChatHistoryCursor.Window window) {
        if (candidates == null || candidates.isEmpty() || missing.isEmpty() || window.from >= window.until) {
            return false;
        }
        for (String id : candidates) {
            long[] part = missing.get(id);
            if (part != null && part[0] >= window.from && part[1] < window.until) return true;
        }
        return false;
    }

    /** Visits saved messages newest first until the visitor returns false. */
    interface Stored {
        void read(String room, ChatQuery query, java.util.function.Predicate<ChatSearchIndex.Message> visitor);
        /** Saved messages sent before {@link #floor}. */
        int count(String room);
        long floor();
    }

    /** Hidden chats answer a search or a filter. They do not appear on a screen nobody has searched yet. */
    void prepareBrowse() throws InterruptedException {
        List<ChatSearchIndex.Match> shown = new ArrayList<>();
        for (ChatSearchIndex.Match match : index.search(new ChatQuery(""))) {
            ChatPeople.Member room = roomById.get(match.message.roomId);
            if (room == null || !room.hidden) shown.add(match);
        }
        browse = new ChatBrowse(shown);
    }


    private static final int STORED_LIMIT = 20000;

    /** Everything a search in this scope looks at. */
    int totalMessages(String room) {
        int total = index.totalMessages();
        if (stored == null) return total;
        try {
            // Storage also has most of what Reddit cached from before that time. Count those messages once.
            int here = index.countBefore(stored.floor());
            return total - here + Math.max(here, stored.count(room));
        } catch (RuntimeException closed) {
            return total;
        }
    }

    /** Search memory, then the older messages that only storage holds. An empty query shows memory alone. */
    List<ChatSearchIndex.Match> search(ChatQuery query, String room, BooleanSupplier cancelled)
            throws InterruptedException {
        List<ChatSearchIndex.Match> recent = index.search(query);
        if (stored == null || !query.hasCriteria) return recent;
        List<ChatSearchIndex.Match> result = new ArrayList<>();
        try {
            stored.read(room, query, row -> {
                if (cancelled.getAsBoolean()) return false;
                ChatPeople.Member chat = roomById.get(row.roomId);
                if (index.ids.contains(row.id) || blocked.contains(eventKey(row.roomId, row.id))
                        || (room == null && (chat == null || !chat.readable))) return true;
                ChatSearchIndex.Message named = row.labelled(names, chat == null ? null : chat.name);
                ChatQuery.Evaluation hit = query.evaluate(named);
                if (hit != null) {
                    result.add(new ChatSearchIndex.Match(ChatHistory.project(named, null, false, named.threadRoot,
                            resolveAvatar(named.senderId, null)), hit.position, hit.matchedTerms));
                }
                return result.size() < STORED_LIMIT;
            });
        } catch (RuntimeException closed) {
            checkCancelled();
            ChatSearch.logFailure("Older saved messages unavailable", closed);
        }
        if (result.isEmpty()) return recent;
        result.addAll(recent);
        result.sort((a, b) -> ChatSearchIndex.ORDER.compare(a.message, b.message));
        return result;
    }

    ChatCache(List<ChatPeople.Member> rooms, Map<String, ChatPeople.Member> roomById,
                      ChatSearchIndex index, Set<String> pinnedKeys,
                      List<String> unresolvedPinIds, Map<String, String> userAvatars,
                      boolean pinsSupported, boolean cacheAvailable, String currentUserId, Set<String> blocked) {
        this.blocked = blocked;
        this.rooms = rooms;
        this.roomById = roomById;
        this.index = index;
        this.pinnedKeys = pinnedKeys;
        this.unresolvedPinIds = unresolvedPinIds;
        this.userAvatars = userAvatars;
        this.pinsSupported = pinsSupported;
        this.cacheAvailable = cacheAvailable;
        this.currentUserId = currentUserId;
    }

    String resolveAvatar(String userId, String fallback) {
        return resolveAvatarUrl(userAvatars, userId, fallback);
    }

    static Cursor readSession(Object session, String sql) { return query(session, sql); }

    static ChatCache loadGlobal(Context context, Object session) throws InterruptedException {
        String me = safeCurrentUserId(session);
        ChatNativeCoverage coverage = ChatNativeCoverage.read(sql -> query(session, sql));
        ChatCache cache = loadWithContext(context, sql -> query(session, sql), me, null, null, null, null);
        cache.coverage = coverage;
        return cache;
    }

    static ChatCache loadRoom(Context context, Object session, String roomId, String roomName,
                              List<?> presentationMessages, List<?> presentationPinned) throws InterruptedException {
        String me = safeCurrentUserId(session);
        List<ChatSearchIndex.VisibleEvent> overlay = projectVisible(presentationMessages, roomId);
        Set<String> livePins = projectPinnedIds(presentationPinned, roomId);
        return loadWithContext(context, sql -> query(session, sql), me, roomId, roomName, overlay, livePins);
    }

    private static ChatCache loadWithContext(Context context, Database db, String currentUserId,
                                             String onlyRoomId, String fallbackRoomName,
                                             List<ChatSearchIndex.VisibleEvent> presentationOverlay,
                                             Set<String> livePinnedEventIds) throws InterruptedException {
        SQLiteDatabase fallbackUsersDb = null;
        try {
            Cursor probe = safeQueryUsers("SELECT 1 FROM RedditUserEntity LIMIT 1");
            Database usersDb;
            if (probe != null) {
                probe.close();
                usersDb = ChatCache::safeQueryUsers;
            } else {
                fallbackUsersDb = openFallbackUsersDb(context);
                final SQLiteDatabase opened = fallbackUsersDb;
                usersDb = opened == null ? null : sql -> opened.rawQuery(sql, null);
            }
            return load(db, usersDb, currentUserId, onlyRoomId, fallbackRoomName,
                    presentationOverlay, livePinnedEventIds);
        } finally {
            if (fallbackUsersDb != null) {
                try {
                    fallbackUsersDb.close();
                } catch (RuntimeException ignored) {}
            }
        }
    }

    private static SQLiteDatabase openFallbackUsersDb(Context context) {
        if (context == null) return null;
        try {
            File dbFile = context.getDatabasePath("matrix-users-db");
            if (dbFile == null || !dbFile.isFile() || !dbFile.canRead()) return null;
            return SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /** Testable entry point shared by both runtime and JUnit differential fixtures (H1, H4). */
    static ChatCache load(Database db, String currentUserId, String onlyRoomId, String fallbackRoomName,
                          List<ChatSearchIndex.VisibleEvent> presentationOverlay,
                          Set<String> livePinnedEventIds) throws InterruptedException {
        return load(db, null, currentUserId, onlyRoomId, fallbackRoomName, presentationOverlay, livePinnedEventIds);
    }

    static ChatCache load(Database db, Database usersDb, String currentUserId, String onlyRoomId,
                          String fallbackRoomName, List<ChatSearchIndex.VisibleEvent> presentationOverlay,
                          Set<String> livePinnedEventIds) throws InterruptedException {
        String roomClause = onlyRoomId == null ? "" : " AND r.roomId=" + sqlLiteral(onlyRoomId);
        // An old chat opens as a preview. Inside it, the messages already on screen may be searched.
        String readable = onlyRoomId == null ? READABLE : "r.membershipStr IN ('JOIN','PEEK')";
        List<ChatRooms.Local> found = new ArrayList<>();
        ChatRooms known = new ChatRooms();
        ChatNames names = new ChatNames();
        Map<String, String> titles = new HashMap<>();
        Map<String, String> edits = new HashMap<>();
        Map<String, ChatSearchIndex.Cached> editions = new HashMap<>();
        Map<String, String> userAvatars = new HashMap<>();
        Set<String> blocked = new HashSet<>();
        Map<String, String> portraits = new HashMap<>();
        Set<String> threadRoots = new LinkedHashSet<>();
        Set<String> pinnedKeys = new LinkedHashSet<>();
        Map<String, JSONObject> embeddedPinnedEvents = new HashMap<>();
        Map<String, ChatSearchIndex.Message> byKey = new LinkedHashMap<>();
        boolean hasPinState = livePinnedEventIds != null && !livePinnedEventIds.isEmpty();
        boolean cacheOk = true;

        try {
            // 1. Fallback Snoovatar and profile icon URLs: Reddit's MatrixUsersDB (RedditUserEntity).
            if (usersDb != null) {
                try (Cursor cursor = usersDb.query(REDDIT_USERS_SELECT)) {
                    while (cursor != null && cursor.moveToNext()) {
                        checkCancelled();
                        String matrixId = cursor.getString(0);
                        String redditId = cursor.getString(1);
                        String keyId = (matrixId != null && !matrixId.isEmpty()) ? matrixId : redditId;
                        if (keyId == null || keyId.isEmpty()) continue;
                        names.offer(keyId, cursor.getString(5), ChatNames.LIVE);
                        if (ChatNames.placeholder(cursor.getString(5))) names.gone(keyId);
                        String snoovatar = cleanUrl(cursor.getString(2));
                        String iconUrl = cleanUrl(cursor.getString(3));
                        boolean isNsfw = !cursor.isNull(4) && cursor.getInt(4) != 0;
                        // An empty profile left by a deleted account must not hide the portrait a chat still has.
                        if (snoovatar == null && iconUrl == null && !isNsfw && names.deleted(keyId)) continue;
                        String chosen = pickUserAvatar(keyId, snoovatar, iconUrl, isNsfw);
                        if (chosen != null && !chosen.isEmpty()) {
                            putUserAvatar(userAvatars, matrixId, chosen);
                            putUserAvatar(userAvatars, redditId, chosen);
                        }
                    }
                } catch (RuntimeException ignored) {}
            }

            // 2. Native RedditUserRepositoryImpl prefers RoomSessionDatabase.users when snoovatarUrl or iconUrl is
            // non-blank, and never reads users.avatarUrl (m.room.member.avatar_url).
            try (Cursor cursor = db.query(USERS_SELECT)) {
                while (cursor != null && cursor.moveToNext()) {
                    checkCancelled();
                    String uid = cursor.getString(0);
                    if (uid == null || uid.isEmpty()) continue;
                    // This copy can be older than the profile, so it never proves that an account is back.
                    if (names.get(uid) == null) names.offer(uid, cursor.getString(5), ChatNames.LIVE - 1);
                    if (ChatNames.placeholder(cursor.getString(5))) names.gone(uid);
                    String snoovatar = cleanUrl(cursor.getString(1));
                    String iconUrl = cleanUrl(cursor.getString(2));
                    if (snoovatar == null && iconUrl == null) continue;
                    boolean isNsfw = !cursor.isNull(4) && cursor.getInt(4) != 0;
                    String chosen = pickUserAvatar(uid, snoovatar, iconUrl, isNsfw);
                    if (chosen != null && !chosen.isEmpty()) {
                        putUserAvatar(userAvatars, uid, chosen);
                    }
                }
            } catch (RuntimeException ignored) {
                // Keep working if a synthetic test DB omits the users table.
            }

            // 3. Optional heroes map for unnamed / direct rooms whose directUserId column is null.
            Map<String, String> roomHero = new HashMap<>();
            try (Cursor cursor = db.query(HEROES_SELECT)) {
                while (cursor != null && cursor.moveToNext()) {
                    checkCancelled();
                    String rid = cursor.getString(0);
                    String hero = cursor.getString(1);
                    if (rid != null && hero != null && !hero.isEmpty()
                            && (currentUserId == null || !currentUserId.equals(hero))) {
                        roomHero.putIfAbsent(rid, hero);
                    }
                }
            } catch (RuntimeException ignored) {}

            // Room membership can carry a different portrait for the same sender in each chat.
            Map<String, String> partnerNames = new HashMap<>();
            // People who left or deleted their account still name a direct chat, so current members only go first.
            try (Cursor cursor = db.query("SELECT m.roomId,m.userId,m.avatarUrl,m.displayName "
                    + "FROM room_member_summary m JOIN room_summary r ON r.roomId=m.roomId WHERE "
                    + readable + roomClause + " ORDER BY m.membershipStr='JOIN' DESC")) {
                while (cursor != null && cursor.moveToNext()) {
                    checkCancelled();
                    String room = cursor.getString(0);
                    String user = cursor.getString(1);
                    if (room == null || user == null) continue;
                    String avatar = cleanUrl(cursor.getString(2));
                    if (avatar != null) portraits.put(eventKey(room, user), avatar);
                    if (!user.equals(currentUserId)) {
                        roomHero.putIfAbsent(room, user);
                        String name = cursor.getString(3);
                        if (!ChatNames.weak(name)) partnerNames.putIfAbsent(room, name);
                        if (names.get(user) == null) names.offer(user, name, 0);
                        if (ChatNames.placeholder(name)) names.gone(user);
                    }
                }
            } catch (RuntimeException error) {
                ChatSearch.logFailure("Room member portraits unavailable", error);
            }

            retainedNames(db, names, onlyRoomId);

            try (Cursor cursor = db.query(CHATS_SELECT + roomClause)) {
                while (cursor != null && cursor.moveToNext()) {
                    checkCancelled();
                    String id = cursor.getString(0);
                    if (id == null || id.isEmpty()) continue;
                    ChatRooms.Local row = new ChatRooms.Local(id);
                    row.name = cursor.getString(1);
                    if (ChatNames.weak(row.name) && !ChatNames.weak(fallbackRoomName)) row.name = fallbackRoomName;
                    if (ChatNames.weak(row.name) && partnerNames.containsKey(id)) row.name = partnerNames.get(id);
                    row.direct = cursor.getInt(3) != 0;
                    row.kind = cursor.getString(4);
                    row.partner = cursor.getString(5);
                    row.status = ChatRooms.Status.of(cursor.getString(6));
                    row.visibility = cursor.isNull(7) ? 0 : cursor.getInt(7) != 0 ? 2 : 1;
                    row.active = cursor.isNull(8) ? 0 : cursor.getLong(8);
                    String subJson = cursor.getString(9);
                    row.community = subredditField(subJson, "name");
                    if ((row.name == null || row.name.isEmpty()) && row.status == ChatRooms.Status.REQUEST) {
                        row.name = cursor.getString(10);
                    }
                    if ((row.partner == null || row.partner.isEmpty()) && row.direct) row.partner = roomHero.get(id);
                    row.avatar = cleanUrl(cursor.getString(2));
                    if (row.avatar == null) {
                        row.avatar = cleanUrl(subredditField(subJson, "avatar_url"));
                    }
                    if (row.direct && row.partner != null) {
                        String portrait = portraits.get(eventKey(id, row.partner));
                        String resolved = resolveAvatarUrl(userAvatars, row.partner,
                                portrait != null ? portrait : row.avatar);
                        row.portrait = lookupUserAvatar(userAvatars, row.partner) != null || portrait != null;
                        row.avatar = resolved;
                    }
                    found.add(row);
                }
            }
            known.sdk(found);
            known.people(names, userAvatars);
            for (ChatRooms.Local row : found) {
                // The directory keeps every row. Only joined rooms can contribute messages.
                if (known.readable(row.id)) titles.put(row.id, known.get(row.id).member().name);
                else if (row.id.equals(onlyRoomId) && row.status == ChatRooms.Status.PREVIEW) {
                    titles.put(row.id, fallbackRoomName == null ? "" : fallbackRoomName);
                }
            }

            if (onlyRoomId != null && !titles.containsKey(onlyRoomId)
                    && fallbackRoomName != null && !fallbackRoomName.isEmpty()) {
                titles.put(onlyRoomId, fallbackRoomName);
            }

            try (Cursor cursor = db.query(PINS_SELECT + readable + roomClause + PINS_FILTER)) {
                while (cursor != null && cursor.moveToNext()) {
                    checkCancelled();
                    String roomId = cursor.getString(0);
                    if (roomId == null || !titles.containsKey(roomId)) continue;
                    hasPinState = true;
                    parsePinnedState(roomId, cursor.getString(1), cursor.getString(2),
                            pinnedKeys, embeddedPinnedEvents);
                }
            }

            if (livePinnedEventIds != null && onlyRoomId != null) {
                for (String eventId : livePinnedEventIds) {
                    if (eventId != null && !eventId.isEmpty()) {
                        pinnedKeys.add(eventKey(onlyRoomId, eventId));
                        hasPinState = true;
                    }
                }
            }

            try (Cursor cursor = db.query(EDITS_SELECT + readable + roomClause + EDITS_FILTER)) {
                while (cursor != null && cursor.moveToNext()) {
                    checkCancelled();
                    String key = eventKey(cursor.getString(0), cursor.getString(1));
                    if (!edits.containsKey(key) && !cursor.isNull(2)) {
                        edits.put(key, cursor.getString(2));
                        editions.put(key, new ChatSearchIndex.Cached(null, -1, cursor.getString(3), cursor.getLong(4)));
                    }
                }
            }

            int rowCount = 0;
            try (Cursor cursor = db.query(EVENTS_SELECT + readable + roomClause + EVENTS_FILTER)) {
                while (cursor != null && cursor.moveToNext()) {
                    if ((++rowCount & 127) == 0) checkCancelled();
                    String roomId = cursor.getString(0);
                    String eventId = cursor.getString(1);
                    if (roomId == null || eventId == null) continue;
                    String title = titles.get(roomId);
                    if (title == null) continue;
                    String key = eventKey(roomId, eventId);
                    if (blocked.contains(key) || byKey.containsKey(key)) continue;

                    String unsigned = cursor.getString(9);
                    if (isRedactedUnsigned(unsigned)) { blocked.add(key); continue; }

                    String raw = cursor.getString(6);
                    // Relations belong to the original event, even after an edit.
                    if (unsigned != null && unsigned.contains("m.thread")) {
                        try {
                            if (hasReplies(new JSONObject(unsigned))) threadRoots.add(key);
                        } catch (JSONException ignored) { }
                    }
                    if (raw != null && raw.contains("m.thread")) {
                        try {
                            collectThreadParent(threadRoots, roomId, new JSONObject(raw));
                        } catch (JSONException ignored) { }
                    }
                    ChatSearchIndex.Cached edition = null;
                    if (cursor.getInt(8) != 0) {
                        String edited = edits.get(key);
                        if (edited != null && !edited.isEmpty()) {
                            raw = edited;
                            edition = editions.get(key);
                        }
                    }

                    String senderId = cursor.getString(3);
                    String portrait = senderId == null ? null : portraits.get(eventKey(roomId, senderId));
                    String resolvedAvatar = resolveAvatarUrl(userAvatars, senderId,
                            portrait == null ? cleanUrl(cursor.getString(5)) : portrait);
                    ChatSearchIndex.Message msg = parseEvent(
                            roomId, title, eventId, cursor.getLong(2),
                            senderId, names.label(senderId, cursor.getString(4)), resolvedAvatar,
                            cursor.getString(7), raw, pinnedKeys.contains(key));
                    if (msg != null) {
                        byKey.put(key, msg);
                        if (!cursor.isNull(11) && cursor.isNull(12)) {
                            String stream = cursor.getString(10);
                            msg.cached = new ChatSearchIndex.Cached(stream == null || stream.isEmpty() ? null : stream,
                                    cursor.getLong(11), edition == null ? null : edition.edit,
                                    edition == null ? 0 : edition.edited);
                        }
                    } else blocked.add(key);
                }
            }

            // Include embedded pinned events from unsignedData.m.relations.m.room.pinned_events
            // when the pinned target has not yet been paged into timeline_event.
            for (Map.Entry<String, JSONObject> embedded : embeddedPinnedEvents.entrySet()) {
                checkCancelled();
                String key = embedded.getKey();
                if (blocked.contains(key) || byKey.containsKey(key)) continue;
                JSONObject ev = embedded.getValue();
                int sep = key.indexOf('\0');
                String roomId = key.substring(0, sep);
                String eventId = key.substring(sep + 1);
                String title = titles.get(roomId);
                if (title == null) continue;
                JSONObject unsignedObj = ev.optJSONObject("unsigned");
                if (unsignedObj != null && unsignedObj.has("redacted_because")) continue;
                JSONObject contentObj = ev.optJSONObject("content");
                if (contentObj == null) continue;
                if (hasReplies(unsignedObj)) threadRoots.add(key);
                collectThreadParent(threadRoots, roomId, contentObj);
                String senderId = ev.optString("sender", "");
                long ts = ev.optLong("origin_server_ts", 0L);
                String type = ev.optString("type", "m.room.message");
                ChatSearchIndex.Message msg = parseEvent(
                        roomId, title, eventId, ts,
                        senderId, names.label(senderId, null), resolveAvatarUrl(userAvatars, senderId, null),
                        type, contentObj.toString(), true);
                if (msg != null) {
                    byKey.put(key, msg);
                }
            }
        } catch (RuntimeException exception) {
            cacheOk = false;
            if (presentationOverlay == null) {
                throw exception;
            }
            ChatSearch.logFailure("Could not read cached chat database; using loaded messages", exception);
        }

        // Reconcile live presentation snapshot (room mode) through identical visibility & redaction rules.
        if (onlyRoomId != null && presentationOverlay != null) {
            String title = titles.getOrDefault(onlyRoomId, fallbackRoomName == null ? "" : fallbackRoomName);
            for (ChatSearchIndex.VisibleEvent live : presentationOverlay) {
                checkCancelled();
                if (live == null || live.id == null) continue;
                String key = eventKey(onlyRoomId, live.id);
                if (live.redacted || isDeletedPlaceholder(live.body)) {
                    blocked.add(key);
                    byKey.remove(key);
                    continue;
                }
                if (live.body.isEmpty() && live.media.isEmpty()) {
                    blocked.add(key);
                    byKey.remove(key);
                    continue;
                }
                ChatSearchIndex.Message existing = byKey.get(key);
                String mediaUrl = existing != null ? existing.mediaUrl : "";
                int mediaWidth = existing != null ? existing.mediaWidth : 0;
                int mediaHeight = existing != null ? existing.mediaHeight : 0;
                String senderId = (live.senderId != null && !live.senderId.isEmpty())
                        ? live.senderId : (existing != null ? existing.senderId : "");
                String fallbackAv = portraits.get(eventKey(onlyRoomId, senderId));
                if (fallbackAv == null && existing != null) fallbackAv = existing.avatar;
                if (fallbackAv == null) fallbackAv = cleanUrl(live.avatar);
                String avatar = resolveAvatarUrl(userAvatars, senderId, fallbackAv);
                String sender = !ChatNames.weak(live.sender) || existing == null
                        ? names.label(senderId, live.sender) : existing.sender;
                boolean pinned = pinnedKeys.contains(key) || (existing != null && existing.pinned);
                byKey.put(key, new ChatSearchIndex.Message(
                        live.id, senderId, sender, live.timestamp,
                        existing != null && existing.isMedia() && !live.media.isEmpty()
                                ? ChatMediaRows.overlay(live.body, existing.body) : live.body,
                        avatar, onlyRoomId, title, live.media, mediaUrl, mediaWidth, mediaHeight, pinned));
            }
        }

        // Collect unresolved pins (only for single-room Pins tab; never recover deleted text).
        List<String> unresolved = new ArrayList<>();
        if (onlyRoomId != null) {
            for (String key : pinnedKeys) {
                int sep = key.indexOf('\0');
                if (sep > 0 && onlyRoomId.equals(key.substring(0, sep)) && !byKey.containsKey(key)) {
                    unresolved.add(key.substring(sep + 1));
                }
            }
        }

        // Only fill genuinely missing room portraits.
        Map<String, String> inferred = new HashMap<>();
        for (ChatSearchIndex.Message m : byKey.values()) {
            if (m.roomId == null || m.avatar == null || m.avatar.isEmpty()) continue;
            if (currentUserId == null || !currentUserId.equals(m.senderId)) inferred.putIfAbsent(m.roomId, m.avatar);
        }
        for (ChatRooms.Local row : found) {
            if (row.direct && (row.avatar == null || row.avatar.isEmpty())) row.avatar = inferred.get(row.id);
        }
        known.sdk(found);
        List<ChatPeople.Member> rooms = known.members();
        Map<String, ChatPeople.Member> roomById = new HashMap<>(rooms.size() * 2);
        for (ChatPeople.Member room : rooms) roomById.put(room.id, room);

        // Resolve after live overlays replace cached messages. Never synthesize missing roots.
        for (String key : threadRoots) {
            ChatSearchIndex.Message root = byKey.get(key);
            if (root != null) root.threadRoot = true;
        }
        ChatSearchIndex index = new ChatSearchIndex(new ArrayList<>(byKey.values()), currentUserId);
        ChatCache result = new ChatCache(rooms, roomById, index, pinnedKeys, unresolved, userAvatars,
                hasPinState, cacheOk, currentUserId, blocked);
        result.local = found;
        result.names = names;
        return result;
    }

    static boolean isSnoovatarUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        return (url.contains("/snoovatar/") && !url.contains("-headshot"))
                || url.contains("/nft-") || url.contains("/nftv2_") || url.contains("-nftv2_");
    }

    private static void putUserAvatar(Map<String, String> map, String userId, String url) {
        if (userId == null || userId.isEmpty() || url == null || url.isEmpty()) return;
        map.put(userId, url);
        String norm = normalizeUserKey(userId);
        if (norm != null && !norm.equals(userId)) {
            map.put(norm, url);
        }
    }

    /** Native stores the subreddit as JSON next to the room. An unreadable value only loses the label/icon. */
    private static String subredditField(String json, String field) {
        if (json == null || !json.startsWith("{")) return null;
        try {
            JSONObject obj = new JSONObject(json);
            return obj.isNull(field) ? null : obj.optString(field, "");
        } catch (JSONException ignored) {
            return null;
        }
    }

    static String lookupUserAvatar(Map<String, String> map, String userId) {
        if (map == null || userId == null || userId.isEmpty()) return null;
        String exact = map.get(userId);
        if (exact != null && !exact.isEmpty()) return exact;
        String norm = normalizeUserKey(userId);
        if (norm != null) {
            String byNorm = map.get(norm);
            if (byNorm != null && !byNorm.isEmpty()) return byNorm;
        }
        return null;
    }

    private static String normalizeUserKey(String userId) {
        if (userId == null || userId.isEmpty()) return null;
        String s = userId.startsWith("@") ? userId.substring(1) : userId;
        int colon = s.indexOf(':');
        if (colon > 0) s = s.substring(0, colon);
        return s.isEmpty() ? null : s;
    }

    /** Matches native Reddit avatar precedence (Snoovatar/NFT beats NSFW, NSFW hides custom icon behind default). */
    static String pickUserAvatar(String userId, String snoovatarUrl, String iconUrl, boolean isNsfw) {
        if (snoovatarUrl != null && !snoovatarUrl.isEmpty()) return snoovatarUrl;
        if (iconUrl != null && !iconUrl.isEmpty() && iconUrl.contains("-nftv2_")) return iconUrl;
        if (isNsfw) return defaultRedditAvatarUrl(userId);
        if (iconUrl != null && !iconUrl.isEmpty()) return iconUrl;
        return defaultRedditAvatarUrl(userId);
    }

    static String resolveAvatarUrl(Map<String, String> userAvatars, String userId, String fallback) {
        String known = lookupUserAvatar(userAvatars, userId);
        if (known != null && !known.isEmpty()) return known;
        if (fallback != null && (fallback.startsWith("https://") || fallback.startsWith("mxc://")
                || fallback.startsWith("http"))) {
            return fallback;
        }
        String defaultUrl = defaultRedditAvatarUrl(userId);
        if (defaultUrl != null) return defaultUrl;
        return fallback;
    }

    /** Computes Reddit's deterministic default avatar URL (same base-36 mod 8 formula as nuf.a). */
    static String defaultRedditAvatarUrl(String userId) {
        if (userId == null || userId.isEmpty()) return null;
        String local = userId.startsWith("@") ? userId.substring(1) : userId;
        int colon = local.indexOf(':');
        if (colon > 0) local = local.substring(0, colon);
        int underscore = local.lastIndexOf('_');
        String base36 = underscore >= 0 ? local.substring(underscore + 1) : local;
        if (base36.isEmpty()) return null;
        try {
            long numeric = Long.parseLong(base36, 36);
            if (numeric < 0) return null;
            return "https://www.redditstatic.com/avatars/defaults/v2/avatar_default_" + (numeric % 8L) + ".png";
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String cleanUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        return url.replace("&amp;", "&");
    }

    static ChatSearchIndex.Message parseEvent(String roomId, String roomName, String eventId, long timestamp,
                                              String senderId, String senderName, String senderAvatar,
                                              String eventType, String rawContent, boolean pinned) {
        if (rawContent == null || rawContent.isEmpty()) return null;
        try {
            JSONObject content = new JSONObject(rawContent);
            if (content.has("m.new_content")) {
                JSONObject replacement = content.optJSONObject("m.new_content");
                if (replacement != null) content = replacement;
            }
            if (content.optBoolean("removed") || content.optBoolean("redacted")
                    || content.has("moderation_status")) {
                return null;
            }
            String body = content.optString("body", "");
            if (isDeletedPlaceholder(body)) return null;

            String msgType = content.optString("msgtype", "");
            String media = "";
            String mediaUrl = "";
            int mediaWidth = 0;
            int mediaHeight = 0;
            if ("m.sticker".equals(eventType)) {
                media = "sticker";
                mediaUrl = extractMediaUrl(content);
                JSONObject info = content.optJSONObject("info");
                if (info != null) {
                    mediaWidth = info.optInt("w", 0);
                    mediaHeight = info.optInt("h", 0);
                }
            } else if ("m.image".equals(msgType)) {
                JSONObject info = content.optJSONObject("info");
                media = info != null && "image/gif".equals(info.optString("mimetype")) ? "gif" : "image";
                mediaUrl = extractMediaUrl(content);
                if (info != null) {
                    mediaWidth = info.optInt("w", 0);
                    mediaHeight = info.optInt("h", 0);
                    if (mediaWidth <= 0 || mediaHeight <= 0) {
                        JSONObject thumbInfo = info.optJSONObject("thumbnail_info");
                        if (thumbInfo != null) {
                            mediaWidth = thumbInfo.optInt("w", 0);
                            mediaHeight = thumbInfo.optInt("h", 0);
                        }
                    }
                }
            } else if ("m.text".equals(msgType) || "m.emote".equals(msgType) || "m.notice".equals(msgType)) {
                if (body.isEmpty()) return null;
            } else {
                return null;
            }
            if (body.isEmpty() && media.isEmpty()) return null;
            if (!media.isEmpty()) {
                JSONObject info = content.optJSONObject("info");
                String filename = content.isNull("filename") ? "" : content.optString("filename").trim();
                if (filename.isEmpty() && info != null && !info.isNull("filename")) {
                    filename = info.optString("filename").trim();
                }
                final JSONObject file = content.optJSONObject("file");
                if (filename.isEmpty() && file != null && !file.isNull("filename")) {
                    filename = file.optString("filename").trim();
                }
                body = ChatMediaRows.withFilename(body, filename);
            }

            String displaySender = (senderName != null && !senderName.isEmpty())
                    ? senderName : fallbackSenderName(senderId);
            return new ChatSearchIndex.Message(
                    eventId, senderId, displaySender, timestamp, body,
                    senderAvatar, roomId, roomName, media, mediaUrl, mediaWidth, mediaHeight, pinned);
        } catch (JSONException invalid) {
            return null;
        }
    }

    private static String extractMediaUrl(JSONObject content) {
        if (content.optBoolean("com.reddit.nsfw_image")) {
            String blurred = content.optString("com.reddit.blurred_url", "");
            if (!blurred.isEmpty()) return blurred;
        }
        String url = content.optString("url", "");
        if (!url.isEmpty()) return url;
        JSONObject info = content.optJSONObject("info");
        return info != null ? info.optString("thumbnail_url", "") : "";
    }

    private static void parsePinnedState(String roomId, String contentJson, String unsignedJson,
                                         Set<String> pinnedKeys, Map<String, JSONObject> embedded) {
        if (unsignedJson != null && !unsignedJson.isEmpty()) {
            try {
                JSONObject unsigned = new JSONObject(unsignedJson);
                JSONObject relations = unsigned.optJSONObject("m.relations");
                JSONObject map = relations != null ? relations.optJSONObject("m.room.pinned_events") : null;
                if (map != null) {
                    Iterator<String> keys = map.keys();
                    while (keys.hasNext()) {
                        String eventId = keys.next();
                        if (eventId == null || eventId.isEmpty()) continue;
                        String key = eventKey(roomId, eventId);
                        pinnedKeys.add(key);
                        JSONObject ev = map.optJSONObject(eventId);
                        if (ev != null) embedded.putIfAbsent(key, ev);
                    }
                }
            } catch (JSONException ignored) {}
        }
        if (contentJson != null && !contentJson.isEmpty()) {
            try {
                JSONObject content = new JSONObject(contentJson);
                JSONArray array = content.optJSONArray("pinned");
                if (array != null) {
                    for (int i = 0; i < array.length(); i++) {
                        String eventId = array.optString(i, "");
                        if (!eventId.isEmpty()) pinnedKeys.add(eventKey(roomId, eventId));
                    }
                }
            } catch (JSONException ignored) {}
        }
    }

    static boolean hasReplies(JSONObject unsigned) {
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject thread = relations == null ? null : relations.optJSONObject("m.thread");
        return thread != null && thread.optInt("count", 0) > 0;
    }

    private static void collectThreadParent(Set<String> roots, String room, JSONObject content) {
        JSONObject relation = content.optJSONObject("m.relates_to");
        if (relation == null || !"m.thread".equals(relation.optString("rel_type"))) return;
        String parent = relation.optString("event_id", "");
        if (!parent.isEmpty()) roots.add(eventKey(room, parent));
    }

    private static boolean isRedactedUnsigned(String unsignedJson) {
        if (unsignedJson == null || unsignedJson.isEmpty() || !unsignedJson.contains("redacted_because")) {
            return false;
        }
        try {
            return new JSONObject(unsignedJson).has("redacted_because");
        } catch (JSONException ignored) {
            return true;
        }
    }

    static boolean isDeletedPlaceholder(String body) {
        return "[removed]".equals(body) || "[deleted]".equals(body);
    }

    private static String fallbackSenderName(String senderId) {
        if (senderId == null || senderId.isEmpty()) return "";
        int colon = senderId.indexOf(':');
        return colon > 1 ? senderId.substring(1, colon) : senderId;
    }

    static String eventKey(String roomId, String eventId) {
        return roomId + "\0" + eventId;
    }

    private static String sqlLiteral(String value) {
        return "'" + value.replace("'", "''") + "'";
    }

    static void checkCancelled() throws InterruptedException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
    }

    private static List<ChatSearchIndex.VisibleEvent> projectVisible(List<?> source, String roomId)
            throws InterruptedException {
        if (source == null || source.isEmpty()) return Collections.emptyList();
        List<ChatSearchIndex.VisibleEvent> result = new ArrayList<>(source.size());
        for (Object item : source) {
            checkCancelled();
            ChatSearchIndex.VisibleEvent event = ChatSearchIndex.readMessage(item, roomId);
            if (event != null) result.add(event);
        }
        return result;
    }

    private static Set<String> projectPinnedIds(List<?> source, String roomId) throws InterruptedException {
        if (source == null || source.isEmpty()) return Collections.emptySet();
        Set<String> result = new LinkedHashSet<>();
        for (Object item : source) {
            checkCancelled();
            ChatSearchIndex.VisibleEvent event = ChatSearchIndex.readMessage(item, roomId);
            if (event != null && event.id != null && !event.redacted) {
                result.add(event.id);
            }
        }
        return result;
    }

    static String safeCurrentUserId(Object session) {
        if (session == null) return null;
        try {
            return currentUserId(session);
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not read current Matrix user ID", exception);
            return null;
        }
    }

    /** Reddit stores membership records with the name people had when they wrote them. Parse only unknown people. */
    private static void retainedNames(Database db, ChatNames names, String room) throws InterruptedException {
        try (Cursor cursor = db.query("SELECT e.stateKey,e.sender,e.originServerTs,e.content,e.unsignedData,e.prevContent "
                + "FROM event e WHERE e.type='m.room.member' AND e.stateKey IS NOT NULL"
                + (room == null ? "" : " AND e.roomId=" + sqlLiteral(room))
                + " ORDER BY e.originServerTs DESC LIMIT 20000")) {
            while (cursor != null && cursor.moveToNext()) {
                checkCancelled();
                String user = cursor.getString(0);
                if (names.get(user) != null) continue;
                try {
                    String name = ChatNames.retained(user, cursor.getString(1), object(cursor.getString(3)),
                            object(cursor.getString(4)));
                    // The name just before this record changed, for example to a placeholder.
                    if (name.isEmpty()) name = ChatNames.retained(user, "", object(cursor.getString(5)), null);
                    names.offer(user, name, cursor.getLong(2));
                } catch (JSONException ignored) { }
            }
        } catch (RuntimeException error) {
            ChatSearch.logFailure("Membership names unavailable", error);
        }
    }

    private static JSONObject object(String json) throws JSONException {
        return json == null || json.isEmpty() ? null : new JSONObject(json);
    }

    private static Cursor safeQueryUsers(String sql) {
        try {
            return queryUsers(sql);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    // Replaced at patch time with active Matrix session SQLite, MatrixUsersDB & SessionParams bridges.
    private static Cursor query(Object session, String sql) { throw new IllegalStateException(); }
    private static Cursor queryUsers(String sql) { throw new IllegalStateException(); }
    private static String currentUserId(Object session) { throw new IllegalStateException(); }
}
