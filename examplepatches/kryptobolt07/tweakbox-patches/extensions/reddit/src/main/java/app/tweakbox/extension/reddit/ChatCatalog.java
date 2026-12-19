package app.tweakbox.extension.reddit;

import android.database.Cursor;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Session writer's room directory and searchable history. Never modify a published index. */
final class ChatCatalog {
    final ChatRooms rooms = new ChatRooms();
    /** Readable rooms only. A room can be in the directory without one. */
    final Map<String, ChatHistory> histories = new LinkedHashMap<>();
    final ChatNames names = new ChatNames();
    private ChatCache base;
    private String syncedPins;
    long weight;
    private final Map<String, ChatSearchIndex.Message> older = new HashMap<>();
    private final Set<String> silent = new HashSet<>();
    /** Saved messages older than this are searched in storage instead of memory. Zero keeps everything in memory. */
    long floor;

    boolean ready() { return base != null; }

    ChatCatalog() {}
    ChatCatalog(ChatCache cache) { base = cache; }

    void local(Object session, ChatCache cache) {
        replace(cache);
        rooms.sdk(cache.local);
        try (Cursor c = ChatCache.readSession(session, "SELECT type,contentStr FROM user_account_data "
                + "WHERE type IN ('com.reddit.pinned_rooms','m.direct')")) {
            while (c != null && c.moveToNext()) {
                String content = c.getString(1);
                if (content == null) continue;
                if ("m.direct".equals(c.getString(0))) rooms.mapped(new JSONObject(content));
                else syncedPins(content);
            }
        } catch (JSONException | RuntimeException ignored) {
            ChatSearch.logFailure("Local chat account data unavailable", null);
        }
        names.addAll(cache.names);
        rooms.people(names, cache.userAvatars);
        prune();
    }

    /** Reddit trims its cache by itself. What it dropped since the last read stays searchable. */
    void replace(ChatCache cache) {
        ChatCache before = base;
        base = cache;
        if (before == null) return;
        for (ChatSearchIndex.Message row : before.index.messages) {
            if (cache.index.ids.contains(row.id)
                    || cache.blocked.contains(ChatCache.eventKey(row.roomId, row.id))) continue;
            ChatHistory history = histories.get(row.roomId);
            if (history == null) continue;
            long weighed = history.weight;
            history.hold(row);
            weight += history.weight - weighed;
        }
    }

    java.util.Collection<String> cachedRooms() { return base.index.byRoom.keySet(); }

    List<ChatSearchIndex.Message> cached(String room) {
        return base.index.byRoom.getOrDefault(room, Collections.emptyList());
    }

    boolean isCached(String event) { return base != null && base.index.ids.contains(event); }

    boolean claim(ChatHistory history, long kept) {
        return base.coverage.claim(history, kept, cached(history.state.room.id));
    }

    /** Reapply synced pins only when they change, so they cannot undo a newer server answer. */
    void syncedPins(String content) throws JSONException {
        if (content.equals(syncedPins)) return;
        pins(new JSONObject(content));
        syncedPins = content;
    }

    boolean hasSyncedPins() { return syncedPins != null; }
    void pins(JSONObject content) throws JSONException { rooms.pins(content); }

    /** Register the room first, whatever it is. Only then decide whether its messages may be used. */
    boolean add(JSONObject raw) throws IOException {
        ChatRoomState state = read(raw);
        boolean first = rooms.listed(state);
        project(raw, state, first);
        return first;
    }

    /** Answer to a single metadata request, outside any traversal. */
    void resolve(String id, JSONObject raw) throws IOException, JSONException {
        rooms.checked(id);
        if (!id.equals(raw.optString("room_id", id))) throw new IOException();
        ChatRoomState state = read(raw.put("room_id", id));
        rooms.merge(state);
        project(raw, state, true);
    }

    /** Answer to one member-list request, sent only for a direct chat that no other source could name. */
    void members(String id, JSONObject raw) throws IOException, JSONException {
        rooms.asked(id);
        ChatRoomState state = read(ChatRoomState.members(id, raw));
        // The caller is joined, or the request would have been refused. This answer must not change that.
        state.status = ChatRooms.Status.UNKNOWN;
        rooms.merge(state);
    }

    /** Answer to one member-list request for a group. It must not rename the group. */
    void people(String id, JSONObject raw) throws IOException, JSONException {
        rooms.people(id, read(ChatRoomState.members(id, raw)).others);
    }

    /** The chats that can still hold a match, as far as their members are known. */
    Set<String> within(Set<String> wanted, ChatQuery query) {
        if (query == null) return wanted;
        Set<String> result = new HashSet<>();
        for (String id : wanted) {
            ChatRooms.Room room = rooms.get(id);
            if (room != null && query.reaches(room.member(), base.currentUserId, names)) result.add(id);
        }
        return result;
    }

    private ChatRoomState read(JSONObject raw) throws IOException {
        ChatRoomState state = ChatRoomState.read(raw, base.currentUserId);
        if (state.id.isEmpty()) throw new IOException();
        for (Map.Entry<String, String> person : state.names.entrySet()) {
            names.offer(person.getKey(), person.getValue(), state.named.getOrDefault(person.getKey(), 0L));
        }
        for (String person : state.gone) names.gone(person);
        return state;
    }

    private void project(JSONObject raw, ChatRoomState state, boolean first) throws IOException {
        ChatRooms.Room room = rooms.get(state.id);
        if (!room.readable()) {
            if (room.lost()) drop(room.id);
            return;
        }
        ChatHistory prior = histories.get(room.id);
        if (prior != null && !first) return;
        state.room = room.member();
        if (prior != null) weight -= prior.weight;
        ChatHistory history = prior == null ? new ChatHistory(state) : prior;
        if (prior != null) history.refresh(state);
        history.main.head(ChatHistoryCursor.sequence(ChatRoomState.text(raw, "last_seq_id")));
        JSONArray events = ChatRoomState.timeline(raw);
        if (events != null) history.ingest(events, null);
        histories.put(room.id, history);
        weight += history.weight;
    }

    void deny(String id) {
        rooms.deny(id);
        drop(id);
    }

    private void drop(String id) {
        ChatHistory history = histories.remove(id);
        if (history != null) weight = Math.max(0, weight - history.weight);
    }

    private void prune() {
        for (String id : new ArrayList<>(histories.keySet())) if (rooms.lost(id)) drop(id);
    }

    void suppressLocalRemovals() {
        for (String key : base.blocked) {
            int split = key.indexOf('\0');
            if (split < 0) continue;
            ChatHistory history = histories.get(key.substring(0, split));
            if (history != null) history.suppress(key.substring(split + 1));
        }
    }

    /** Forget downloaded messages and positions. The room list and names stay for this session. */
    void clearHistory() {
        floor = 0;
        older.clear();
        silent.clear();
        for (Map.Entry<String, ChatHistory> entry : histories.entrySet()) {
            ChatHistory previous = entry.getValue();
            weight -= previous.weight;
            ChatHistory clean = new ChatHistory(previous.state);
            clean.pins.addAll(previous.pins);
            clean.pinState = previous.pinState;
            clean.main.head(previous.main.ceiling());
            entry.setValue(clean);
        }
        weight = Math.max(0, weight);
    }

    void seedRooms() {
        for (ChatRooms.Room room : rooms.all()) {
            if (room.readable()) histories.computeIfAbsent(room.id, id -> new ChatHistory(ChatRoomState.of(room)));
        }
    }

    /** Messages that Reddit already has on this device are never requested. */
    void seed() {
        rooms.people(names, base.userAvatars);
        seedRooms();
        for (Map.Entry<String, ChatHistory> entry : histories.entrySet()) {
            base.coverage.apply(entry.getValue(), rooms.get(entry.getKey()).active);
        }
    }

    /**
     * The newest missing page of these chats. Reading always continues where the least is known, so everything newer
     * than the returned page has been seen in every chat.
     */
    ChatHistory.Step next(Set<String> wanted, ChatHistoryCursor.Window window, Set<String> skipped) {
        ChatHistory.Step best = null;
        for (String id : wanted) {
            ChatHistory history = histories.get(id);
            ChatRooms.Room room = rooms.get(id);
            if (history == null || room == null || !room.readable() || skipped.contains(id)) continue;
            ChatHistory.Step step = history.next(window, room.active);
            if (step != null && (best == null || step.page.time > best.page.time)) best = step;
        }
        return best;
    }

    /**
     * The request that would bring a newer last message for this chat, or null when the newest one is known. A chat
     * without any message is remembered as silent. {@code stored} may read the saved messages.
     */
    ChatHistory.Step last(String id, ChatCache.Stored stored) {
        ChatHistory history = histories.get(id);
        ChatRooms.Room room = rooms.get(id);
        if (history == null || room == null || !room.readable()) return null;
        List<ChatSearchIndex.Message> here = cached(id);
        long newest = here.isEmpty() ? 0 : here.get(0).timestamp;
        for (ChatSearchIndex.Message row : history.rows()) newest = Math.max(newest, row.timestamp);
        if (newest == 0 && stored != null && !older.containsKey(id)) {
            stored.read(id, new ChatQuery(""), row -> {
                older.put(id, row);
                return false;
            });
        }
        ChatSearchIndex.Message saved = older.get(id);
        if (saved != null) newest = Math.max(newest, saved.timestamp);
        ChatHistory.Step step = history.next(new ChatHistoryCursor.Window(newest + 1, Long.MAX_VALUE), room.active);
        if (step == null && newest == 0) silent.add(id);
        return step;
    }

    /** Changes whenever {@link #last} learned something without a request. */
    int glanced() { return older.size() + silent.size(); }

    /** Rooms known only by ID. One bounded state read each, ever, and only while search is open. */
    List<String> unresolved(Set<String> selected, int limit) {
        List<String> result = new ArrayList<>();
        for (ChatRooms.Room room : rooms.all()) {
            if (result.size() >= limit) break;
            if (room.unresolved() && (selected.isEmpty() || selected.contains(room.id))) result.add(room.id);
        }
        return result;
    }

    List<String> anonymous(Set<String> selected, int limit) {
        List<String> result = new ArrayList<>();
        for (ChatRooms.Room room : rooms.all()) {
            if (result.size() >= limit) break;
            if (room.anonymous() && (selected.isEmpty() || selected.contains(room.id))) result.add(room.id);
        }
        return result;
    }

    /** Keep the newest messages of the whole account in memory once everything is safely stored. */
    void trim(long budget) {
        if (weight <= budget) return;
        List<ChatSearchIndex.Message> all = new ArrayList<>();
        for (ChatHistory history : histories.values()) all.addAll(history.rows());
        all.sort((a, b) -> Long.compare(b.timestamp, a.timestamp));
        long kept = 0;
        for (ChatSearchIndex.Message row : all) {
            kept += ChatHistory.cost(row);
            if (kept <= budget * 3 / 4) continue;
            floor = Math.max(floor, row.timestamp);
            break;
        }
        for (ChatHistory history : histories.values()) trim(history);
    }

    void trim(ChatHistory history) {
        if (floor == 0) return;
        long before = history.weight;
        history.trim(floor);
        weight = Math.max(0, weight + history.weight - before);
    }

    /** Messages name people that no profile or state record covers. Learn those before titles are built. */
    private void learn(Iterable<ChatSearchIndex.Message> rows) {
        for (ChatSearchIndex.Message row : rows) {
            if (row.senderId.isEmpty()) continue;
            if (names.get(row.senderId) == null) names.offer(row.senderId, row.sender, row.timestamp);
            if (!row.senderId.equals(base.currentUserId)) rooms.counterpart(row.roomId, row.senderId);
        }
    }

    ChatCache snapshot() {
        learn(base.index.messages);
        for (ChatHistory history : histories.values()) learn(history.rows());
        rooms.people(names, base.userAvatars);
        List<ChatPeople.Member> ordered = rooms.members();
        Map<String, ChatPeople.Member> byId = new LinkedHashMap<>(ordered.size() * 2);
        for (ChatPeople.Member room : ordered) byId.put(room.id, room);
        Set<String> keys = new LinkedHashSet<>();
        for (String key : base.pinnedKeys) {
            String room = key.substring(0, key.indexOf('\0'));
            ChatHistory history = histories.get(room);
            if (rooms.readable(room) && (history == null || !history.pinState)) keys.add(key);
        }
        Map<String, ChatSearchIndex.Message> messages = new HashMap<>();
        for (ChatSearchIndex.Message row : base.index.messages) {
            if (!rooms.readable(row.roomId)) continue;
            String key = ChatCache.eventKey(row.roomId, row.id);
            messages.put(key, row.pinned && !keys.contains(key)
                    ? ChatHistory.project(row, null, false, row.threadRoot, row.avatar) : row);
        }
        Set<String> hidden = new HashSet<>(base.blocked);
        for (ChatHistory history : histories.values()) {
            if (rooms.readable(history.state.room.id)) history.merge(messages, keys, hidden, base.userAvatars);
        }
        List<ChatSearchIndex.Message> shown = new ArrayList<>(messages.size());
        for (ChatSearchIndex.Message row : messages.values()) {
            ChatPeople.Member room = byId.get(row.roomId);
            shown.add(row.labelled(names, room == null ? null : room.name));
        }
        Map<String, long[]> missing = new HashMap<>();
        for (ChatRooms.Room room : rooms.all()) {
            if (room.unresolved()) {
                missing.put(room.id, new long[]{Long.MAX_VALUE, 0});
            } else if (room.readable()) {
                ChatHistory history = histories.get(room.id);
                long[] part = history == null ? null : history.missing(room.active);
                if (part != null) missing.put(room.id, part);
            }
        }
        ChatCache result = new ChatCache(ordered, byId, new ChatSearchIndex(shown, base.currentUserId),
                keys, Collections.emptyList(), base.userAvatars, !keys.isEmpty(), true, base.currentUserId, hidden);
        result.names = names;
        result.missing = Collections.unmodifiableMap(missing);
        result.silent = new HashSet<>(silent);
        result.older = new HashMap<>();
        for (ChatSearchIndex.Message row : older.values()) {
            if (rooms.readable(row.roomId) && !hidden.contains(ChatCache.eventKey(row.roomId, row.id))) {
                result.older.put(row.roomId, row.labelled(names, null));
            }
        }
        return result;
    }

    static ChatCache overlay(ChatCache local, ChatCache shared, String room) {
        if (shared == null || !shared.roomById.containsKey(room) || shared.currentUserId == null
                || !shared.currentUserId.equals(local.currentUserId)) return local;
        Set<String> keys = new LinkedHashSet<>();
        String prefix = room + "\0";
        for (String key : shared.pinnedKeys) if (key.startsWith(prefix)) keys.add(key);
        if (!shared.pinsSupported) keys.addAll(local.pinnedKeys);
        Map<String, ChatSearchIndex.Message> rows = new HashMap<>();
        for (ChatSearchIndex.Message row : shared.index.byRoom.getOrDefault(room, Collections.emptyList())) {
            if (!local.blocked.contains(prefix + row.id)) rows.put(row.id, row);
        }
        for (ChatSearchIndex.Message row : local.index.messages) {
            if (shared.blocked.contains(prefix + row.id)) continue;
            row = row.labelled(shared.names, shared.roomById.get(room).name);
            ChatSearchIndex.Message prior = rows.get(row.id);
            boolean pin = keys.contains(prefix + row.id);
            boolean thread = row.threadRoot || (prior != null && prior.threadRoot);
            String portrait = !ChatRooms.weakAvatar(row.avatar) ? row.avatar
                    : (prior != null && prior.avatar != null ? prior.avatar : row.avatar);
            rows.put(row.id, pin == row.pinned && thread == row.threadRoot
                    && java.util.Objects.equals(portrait, row.avatar) ? row
                    : ChatHistory.project(row, null, pin, thread, portrait));
        }
        List<String> unresolved = new ArrayList<>();
        for (String key : keys) {
            String id = key.substring(prefix.length());
            if (!rows.containsKey(id)) unresolved.add(id);
        }
        ChatCache result = new ChatCache(local.rooms, local.roomById, new ChatSearchIndex(
                new ArrayList<>(rows.values()), local.currentUserId), keys, unresolved, local.userAvatars,
                local.pinsSupported || !keys.isEmpty(), local.cacheAvailable, local.currentUserId, local.blocked);
        result.names = shared.names;
        result.stored = shared.stored;
        result.missing = shared.missing;
        return result;
    }
}
