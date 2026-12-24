package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Single writer for one room. Keep projected rows and suppression markers, never raw pages. */
final class ChatHistory {
    final ChatHistoryCursor main = new ChatHistoryCursor(null);
    final Map<String, ChatHistoryCursor> threads = new LinkedHashMap<>();
    private final Map<String, ChatSearchIndex.Message> rows = new HashMap<>();
    private final Map<String, ChatSearchIndex.Message> edits = new HashMap<>();
    private final Set<String> removed = new HashSet<>();
    private final Set<String> roots = new HashSet<>();
    final Set<String> dirty = new HashSet<>();
    /** Stream positions of unsaved rows. Storage needs them to give up coverage together with old messages. */
    final Map<String, Long> positions = new HashMap<>();
    final Set<String> pins = new HashSet<>();
    ChatRoomState state;
    boolean pinState;
    long weight;
    /** Messages sent before this are not saved. Set by storage from the user's limits. */
    long kept;

    ChatHistory(ChatRoomState state) { refresh(state); }

    void refresh(ChatRoomState state) {
        this.state = state;
        JSONObject pin = state.pins;
        state.pins = null;
        if (pin == null) return;
        pins.clear();
        JSONObject content = pin.optJSONObject("content");
        JSONArray ids = content == null ? null : content.optJSONArray("pinned");
        JSONObject unsigned = pin.optJSONObject("unsigned");
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject embedded = relations == null ? null : relations.optJSONObject("m.room.pinned_events");
        pinState = ids != null || embedded != null;
        for (int i = 0; ids != null && i < ids.length(); i++) pins.add(ids.optString(i));
        if (embedded != null) {
            java.util.Iterator<String> keys = embedded.keys();
            while (keys.hasNext()) {
                String id = keys.next();
                if (ids == null) pins.add(id);
                JSONObject event = embedded.optJSONObject(id);
                if (pins.contains(id) && event != null) accept(event, id);
            }
        }
        pins.remove("");
    }

    ChatHistoryCursor pending() {
        if (!main.done()) return main;
        for (ChatHistoryCursor cursor : threads.values()) if (!cursor.done()) return cursor;
        return null;
    }

    /** The next request in this chat for the wanted time, and the stream it belongs to. */
    static final class Step {
        final ChatHistory history;
        final ChatHistoryCursor cursor;
        final ChatHistoryCursor.Page page;

        private Step(ChatHistory history, ChatHistoryCursor cursor, ChatHistoryCursor.Page page) {
            this.history = history;
            this.cursor = cursor;
            this.page = page;
        }
    }

    /** The newest missing page in the chat or any of its threads. Null when the window is complete. */
    Step next(ChatHistoryCursor.Window window, long active) {
        ChatHistoryCursor.Page page = main.next(window, active);
        Step best = page == null ? null : new Step(this, main, page);
        for (ChatHistoryCursor thread : threads.values()) {
            page = thread.next(window, active);
            if (page != null && (best == null || page.time > best.page.time)) best = new Step(this, thread, page);
        }
        return best;
    }

    void ingest(JSONArray events, ChatHistoryCursor cursor) throws IOException {
        if (events == null) throw new IOException();
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null || !state.room.id.equals(event.optString("room_id", state.room.id))) {
                throw new IOException();
            }
        }
        if (cursor != null) cursor.advance(events);
        long head = -1;
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            long seq = ChatHistoryCursor.sequence(event.optString("seq_id"));
            if (cursor == null) {
                head = Math.max(head, seq);
                main.record(seq, event.optLong("origin_server_ts"));
            }
            String id = event.optString("event_id", "");
            accept(event, id);
            if (seq >= 0 && dirty.contains(id)) positions.put(id, seq);
        }
        if (cursor == null) main.head(head);
    }

    /** A message with replies. Reddit sends the last reply along, which tells where and when the thread ends. */
    void thread(String parent, long started, JSONObject unsigned) {
        if (ChatHistoryCursor.sequence(parent) < 0) return;
        ChatHistoryCursor thread = threads.computeIfAbsent(parent, ChatHistoryCursor::new);
        JSONObject relations = unsigned.optJSONObject("m.relations");
        JSONObject summary = relations == null ? null : relations.optJSONObject("m.thread");
        JSONObject last = summary == null ? null : summary.optJSONObject("latest_event");
        thread.bound(started, last == null ? 0 : last.optLong("origin_server_ts"));
    }

    /** See {@link ChatHistoryCursor#missing}. */
    long[] missing(long active) {
        long[] result = main.missing(active);
        for (ChatHistoryCursor thread : threads.values()) {
            long[] part = thread.missing(active);
            if (part == null) continue;
            result = result == null ? part
                    : new long[]{Math.max(result[0], part[0]), Math.min(result[1], part[1])};
        }
        return result;
    }

    void suppress(String id) {
        if (id.isEmpty() || !removed.add(id)) return;
        dirty.add(id);
        rows.remove(id);
        edits.remove(id);
    }

    private void accept(JSONObject event, String id) {
        ChatPeople.Member room = state.room;
        if (!room.id.equals(event.optString("room_id", room.id))) return;
        String type = event.optString("type");
        JSONObject content = event.optJSONObject("content");
        if ("m.room.redaction".equals(type)) {
            suppress(event.optString("redacts", content == null ? "" : content.optString("redacts", "")));
            return;
        }
        if (id.isEmpty() || id.startsWith("~") || !event.isNull("state_key") || removed.contains(id)
                || !("m.room.message".equals(type) || "m.sticker".equals(type))) return;
        JSONObject unsigned = event.optJSONObject("unsigned");
        if (content == null || (unsigned != null && unsigned.has("redacted_because"))
                || content.optBoolean("removed") || content.optBoolean("redacted")
                || content.has("moderation_status") || ChatEventParser.isDeletedPlaceholder(content.optString("body"))) {
            suppress(id);
            return;
        }
        JSONObject relation = content.optJSONObject("m.relates_to");
        String target = relation == null ? "" : relation.optString("event_id");
        String kind = relation == null ? "" : relation.optString("rel_type");
        if ("m.thread".equals(kind) && !target.isEmpty() && roots.add(target)) dirty.add(target);
        if (ChatEventParser.hasReplies(unsigned)) {
            if (roots.add(id)) dirty.add(id);
            thread(event.optString("seq_id"), event.optLong("origin_server_ts"), unsigned);
        }
        String sender = event.optString("sender", "");
        long time = event.optLong("origin_server_ts");
        if (sender.isEmpty() || time <= 0) return;
        JSONObject relations = unsigned == null ? null : unsigned.optJSONObject("m.relations");
        JSONObject edit = relations == null ? null : relations.optJSONObject("m.replace");
        if (edit != null && sender.equals(edit.optString("sender")) && edit.optJSONObject("content") != null
                && !edit.has("state_key") && !edit.optJSONObject("content").has("moderation_status")) {
            JSONObject updated = edit.optJSONObject("content").optJSONObject("m.new_content");
            if (updated != null) {
                if (ChatEventParser.isDeletedPlaceholder(updated.optString("body")) || updated.optBoolean("removed")
                        || updated.optBoolean("redacted") || updated.has("moderation_status")) {
                    suppress(id);
                    return;
                }
                content = updated;
            }
        }
        ChatSearchIndex.Message row = ChatEventParser.parseEvent(room.id, room.name, id, time, sender,
                state.names.get(sender), state.portraits.get(sender), type, content.toString(), pins.contains(id));
        if (row == null) {
            if (content.has("m.new_content") || edit != null) suppress(id);
            return;
        }
        if ("m.replace".equals(kind)) {
            if (target.isEmpty() || removed.contains(target) || !content.has("m.new_content")) return;
            ChatSearchIndex.Message previous = edits.get(target);
            if (previous != null && previous.timestamp >= time) return;
            edits.put(target, row);
            dirty.add(target);
        } else {
            if (rows.putIfAbsent(id, row) != null) return;
            dirty.add(id);
        }
        weight += cost(row);
    }

    /** Storage no longer covers anything up to {@code position}. */
    void forget(long position, long time) {
        main.forget(position, time);
        for (ChatHistoryCursor thread : threads.values()) thread.forget(position, time);
    }

    /** The main stream, or a thread whose first message is known. Otherwise null. */
    ChatHistoryCursor stream(String parent) { return parent == null ? main : threads.get(parent); }

    /** Take over a message from Reddit's cache, to be saved with the next write. */
    void adopt(ChatSearchIndex.Message row) {
        if (removed.contains(row.id) || rows.putIfAbsent(row.id, row) != null) return;
        if (row.threadRoot) roots.add(row.id);
        dirty.add(row.id);
        positions.put(row.id, row.cached.position);
        revise(row);
    }

    /** Reddit's cache can have a newer edit of a message that search downloaded. */
    void revise(ChatSearchIndex.Message row) {
        if (row.cached == null || row.cached.edit == null || removed.contains(row.id)) return;
        ChatSearchIndex.Message prior = edits.get(row.id);
        if (prior != null && prior.timestamp >= row.cached.edited) return;
        dirty.add(row.id);
        edits.put(row.id, new ChatSearchIndex.Message(row.cached.edit, row.senderId, row.sender, row.cached.edited,
                row.body, row.avatar, row.roomId, row.roomName, row.media, row.mediaUrl, row.mediaWidth,
                row.mediaHeight, row.pinned));
    }

    /** Undo {@link #adopt} in memory. Reddit's cache still has these messages. */
    void release(java.util.List<ChatSearchIndex.Message> adopted) {
        for (ChatSearchIndex.Message row : adopted) {
            if (!rows.remove(row.id, row)) continue;
            dirty.remove(row.id);
            positions.remove(row.id);
            ChatSearchIndex.Message edit = edits.get(row.id);
            if (edit != null && edit.id.equals(row.cached.edit)) edits.remove(row.id);
        }
    }

    /** Reddit removed this from its cache. Search keeps showing it. */
    void hold(ChatSearchIndex.Message row) {
        if (row.cached == null || removed.contains(row.id)) return;
        if (rows.containsKey(row.id)) {
            revise(row);
            return;
        }
        ChatHistoryCursor stream = stream(row.cached.stream);
        adopt(row);
        weight += cost(row);
        if (stream != null && stream.saved(row.cached.position)) {
            dirty.remove(row.id);
            positions.remove(row.id);
        }
    }

    boolean deleted(String id) { return removed.contains(id); }
    boolean root(String id) { return roots.contains(id); }
    ChatSearchIndex.Message original(String id) { return rows.get(id); }

    ChatSearchIndex.Message replacement(String id) {
        ChatSearchIndex.Message edit = edits.get(id);
        ChatSearchIndex.Message original = rows.get(id);
        if (edit == null || removed.contains(edit.id) || removed.contains(id)) return null;
        if (original != null && (!edit.senderId.equals(original.senderId)
                || edit.timestamp < original.timestamp)) return null;
        return edit;
    }

    void restore(String id, ChatSearchIndex.Message original, ChatSearchIndex.Message edit, boolean root) {
        if (removed.contains(id)) return;
        if (root) roots.add(id);
        if (original != null && rows.putIfAbsent(id, original) == null) {
            weight += cost(original);
        }
        if (edit != null && !removed.contains(edit.id)) {
            ChatSearchIndex.Message prior = edits.get(id);
            if (prior == null || prior.timestamp < edit.timestamp) edits.put(id, edit);
        }
    }

    /**
     * Drop saved rows older than {@code floor} from memory. They stay in storage, where a search still reads them.
     * Pins, removals and thread markers stay because other rows depend on them. Rows from before {@link #kept} are
     * not in storage, so memory is the only place that has them.
     */
    void trim(long floor) {
        java.util.Iterator<ChatSearchIndex.Message> all = rows.values().iterator();
        boolean dropped = false;
        while (all.hasNext()) {
            ChatSearchIndex.Message row = all.next();
            if (row.timestamp >= floor || row.timestamp < kept || dirty.contains(row.id)
                    || pins.contains(row.id)) continue;
            all.remove();
            edits.remove(row.id);
            dropped = true;
        }
        if (!dropped) return;
        weight = 0;
        for (ChatSearchIndex.Message row : rows.values()) weight += cost(row);
        for (ChatSearchIndex.Message row : edits.values()) weight += cost(row);
    }

    static long cost(ChatSearchIndex.Message row) { return 640L + 4L * row.body.length(); }

    java.util.Collection<ChatSearchIndex.Message> rows() { return rows.values(); }

    void saved() {
        dirty.clear();
        positions.clear();
        main.changed = false;
        for (ChatHistoryCursor stream : threads.values()) stream.changed = false;
    }

    void merge(Map<String, ChatSearchIndex.Message> messages, Set<String> keys, Set<String> blocked,
               Map<String, String> avatars) {
        String room = state.room.id;
        if (pinState) {
            for (String id : pins) keys.add(ChatCache.eventKey(room, id));
        }
        for (String id : removed) {
            String key = ChatCache.eventKey(room, id);
            blocked.add(key);
            messages.remove(key);
        }
        for (ChatSearchIndex.Message row : rows.values()) {
            String key = ChatCache.eventKey(room, row.id);
            if (!blocked.contains(key)) messages.putIfAbsent(key, row);
        }
        Set<String> changes = new HashSet<>(roots);
        changes.addAll(edits.keySet());
        changes.addAll(pins);
        changes.addAll(rows.keySet());
        for (String id : changes) {
            String key = ChatCache.eventKey(room, id);
            ChatSearchIndex.Message original = messages.get(key);
            if (original == null) continue;
            ChatSearchIndex.Message edit = edits.get(id);
            if (edit != null && (!edit.senderId.equals(original.senderId) || edit.timestamp < original.timestamp
                    || removed.contains(edit.id) || original != rows.get(id))) edit = null;
            String portrait = ChatCache.lookupUserAvatar(avatars, original.senderId);
            if (portrait == null) portrait = state.portraits.get(original.senderId);
            if (portrait == null) portrait = original.avatar;
            if (portrait == null) portrait = ChatCache.resolveAvatarUrl(avatars, original.senderId, null);
            boolean pinned = keys.contains(key);
            boolean thread = original.threadRoot || roots.contains(id);
            if (edit == null && pinned == original.pinned && thread == original.threadRoot
                    && java.util.Objects.equals(original.avatar, portrait)) continue;
            messages.put(key, project(original, edit, pinned, thread, portrait));
        }
    }

    static ChatSearchIndex.Message project(ChatSearchIndex.Message row, ChatSearchIndex.Message edit,
                                            boolean pinned, boolean thread, String portrait) {
        if (edit == null) return row.placed(portrait, pinned, thread);
        ChatSearchIndex.Message body = edit;
        ChatSearchIndex.Message result = new ChatSearchIndex.Message(row.id, row.senderId, row.sender, row.timestamp,
                body.body, portrait, row.roomId, row.roomName, body.media, body.mediaUrl, body.mediaWidth,
                body.mediaHeight, pinned);
        result.threadRoot = thread;
        result.thread = row.thread;
        result.gone = row.gone;
        return result;
    }
}
