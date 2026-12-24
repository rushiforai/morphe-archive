package app.tweakbox.extension.reddit;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** One private SQLite file per Matrix account. All methods run on the directory writer. */
final class ChatHistoryStore {
    interface Row {
        String text(int index);
        long number(int index);
    }
    /** Return false to stop early. */
    interface Reader { boolean accept(Row row); }
    interface Database extends AutoCloseable {
        void write(String sql, Object... values);
        void read(String sql, Reader reader, String... values);
        void transaction(Runnable work);
        @Override void close();
    }

    // Raise when stored directory rows change meaning. An unknown version starts a new traversal.
    private static final int DIRECTORY = 2;
    private static final String ROOM = "INSERT OR REPLACE INTO directory VALUES(?,?,?,?,?,?,?,?)";
    // Rewriting a row for a later edit must not lose its position.
    private static final String MESSAGE = "INSERT OR REPLACE INTO message(r,event,sender,sent,body,media,url,w,h,root,"
            + "deleted,edit,edited,display,seq) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,"
            + "coalesce(?,(SELECT seq FROM message WHERE r=? AND event=?)))";
    private static final String STREAM = "INSERT OR REPLACE INTO stream(r,parent,head,positions,started,"
            + "replied) VALUES(?,?,?,?,?,?)";
    private final Database db;
    private final Map<String, Long> ids = new HashMap<>();
    private final Map<Long, ChatHistory> loaded = new HashMap<>();
    private long nextId;

    static String filename(String me) {
        if (me == null || me.isEmpty()) throw new IllegalArgumentException();
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(
                    ("matrix.redditspace.com\0" + me).getBytes(StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder("chat-search-");
            for (byte b : hash) name.append(Integer.toHexString(256 + (b & 255)).substring(1));
            return name.append(".db").toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }

    ChatHistoryStore(Database db) {
        this.db = db;
        db.transaction(() -> {
            db.write("DROP TABLE IF EXISTS metadata");
            db.write("CREATE TABLE IF NOT EXISTS room(id INTEGER PRIMARY KEY, name TEXT UNIQUE, disabled INTEGER)");
            db.write("CREATE TABLE IF NOT EXISTS message(r INTEGER, event TEXT, sender TEXT, sent INTEGER,"
                    + "body TEXT, media TEXT, url TEXT, w INTEGER, h INTEGER, root INTEGER, deleted INTEGER,"
                    + "edit TEXT, edited INTEGER, display TEXT, seq INTEGER, PRIMARY KEY(r,event)) WITHOUT ROWID");
            column("message", "seq");
            db.write("CREATE TABLE IF NOT EXISTS stream(r INTEGER, parent TEXT, head INTEGER, positions TEXT,"
                    + "started INTEGER, replied INTEGER, PRIMARY KEY(r,parent)) WITHOUT ROWID");
            column("stream", "started");
            column("stream", "replied");
            db.write("CREATE TABLE IF NOT EXISTS directory(r INTEGER PRIMARY KEY, state INTEGER, kind TEXT,"
                    + "title TEXT, avatar TEXT, partner TEXT, community TEXT, active INTEGER)");
            db.write("CREATE INDEX IF NOT EXISTS message_sent ON message(sent)");
            db.write("CREATE TABLE IF NOT EXISTS person(user TEXT PRIMARY KEY, name TEXT, seen INTEGER,"
                    + "gone INTEGER) WITHOUT ROWID");
            column("person", "gone");
            db.write("CREATE TABLE IF NOT EXISTS progress(version INTEGER PRIMARY KEY, position TEXT,"
                    + "due INTEGER, partial INTEGER)");
        });
        db.read("SELECT id,name FROM room", row -> {
            ids.put(row.text(1), row.number(0));
            nextId = Math.max(nextId, row.number(0));
            return true;
        });
    }

    /** Files from before version 1.1.0 lack some columns. */
    private void column(String table, String name) {
        boolean[] found = {false};
        db.read("PRAGMA table_info(" + table + ")", row -> !(found[0] = name.equals(row.text(1))));
        if (!found[0]) db.write("ALTER TABLE " + table + " ADD COLUMN " + name + " INTEGER");
    }

    /** Restore the directory before live sources, then the traversal position it belongs to. */
    void directory(ChatRooms rooms, ChatNames names, ChatRoomPages pages, long now) {
        db.read("SELECT user,name,seen,gone FROM person", row -> {
            names.restore(row.text(0), row.text(1), row.number(2), row.number(3) != 0);
            return true;
        });
        db.read("SELECT n.name,d.state,d.kind,d.title,d.avatar,d.partner,d.community,d.active "
                + "FROM directory d JOIN room n ON n.id=d.r", row -> {
            rooms.restore(row.text(0), row.number(1), row.text(2), row.text(3), row.text(4), row.text(5),
                    row.text(6), row.number(7));
            return true;
        });
        db.read("SELECT position,due,partial FROM progress WHERE version=" + DIRECTORY, row -> {
            pages.restore(row.text(0), row.number(1), row.number(2) != 0, now);
            return true;
        });
    }

    /** A page's rooms and the position after it commit together. Message rows are separate. */
    void saveDirectory(ChatRooms rooms, ChatNames names, ChatRoomPages pages) {
        List<ChatRooms.Room> changed = rooms.changed();
        List<ChatNames.Entry> people = names.unsaved();
        db.transaction(() -> {
            for (ChatNames.Entry person : people) {
                db.write("INSERT OR REPLACE INTO person(user,name,seen,gone) VALUES(?,?,?,?)",
                        person.user, person.name, person.seen, person.gone ? 1 : 0);
            }
            for (ChatRooms.Room room : changed) {
                db.write(ROOM, identify(room.id), room.encode(), optional(room.kind), optional(room.name),
                        optional(room.avatar), optional(room.partner), optional(room.community), room.active);
            }
            if (pages.due > 0) db.write("INSERT OR REPLACE INTO progress VALUES(?,?,?,?)",
                    DIRECTORY, pages.cursor(), pages.due, pages.partial() ? 1 : 0);
        });
        rooms.saved();
        names.saved(people);
    }

    private static String optional(String value) { return value.isEmpty() ? null : value; }

    private void removeRows(long id) {
        db.write("DELETE FROM message WHERE r=?", id);
        db.write("DELETE FROM stream WHERE r=?", id);
    }

    private long identify(String room) {
        Long id = ids.get(room);
        if (id == null) {
            id = ++nextId;
            db.write("INSERT INTO room VALUES(?,?,0)", id, room);
            ids.put(room, id);
        }
        return id;
    }

    /**
     * Drop messages and coverage of rooms with confirmed loss of access. The directory keeps its row and status.
     * Absence from any listing is not evidence.
     */
    void reconcile(ChatCatalog catalog) {
        Set<Long> purge = new HashSet<>();
        for (Map.Entry<String, Long> entry : ids.entrySet()) {
            if (catalog.rooms.lost(entry.getKey())) purge.add(entry.getValue());
        }
        if (purge.isEmpty()) return;
        db.transaction(() -> { for (long id : purge) removeRows(id); });
        loaded.keySet().removeAll(purge);
    }

    /** Load newest first until memory is full. The rest stays searchable through {@link #older}. */
    void restore(ChatCatalog catalog, long budget) {
        Map<Long, ChatHistory> rooms = new HashMap<>();
        for (Map.Entry<String, Long> entry : ids.entrySet()) {
            ChatHistory history = catalog.histories.get(entry.getKey());
            if (history != null && loaded.get(entry.getValue()) != history) rooms.put(entry.getValue(), history);
        }
        if (rooms.isEmpty()) return;
        db.read("SELECT r,parent,head,positions,started,replied FROM stream", row -> {
            ChatHistory history = rooms.get(row.number(0));
            if (history == null) return true;
            String parent = row.text(1);
            ChatHistoryCursor cursor = parent.isEmpty() ? history.main
                    : history.threads.computeIfAbsent(parent, ChatHistoryCursor::new);
            cursor.restore(row.number(2), row.text(3));
            cursor.bound(row.number(4), row.number(5));
            return true;
        });
        // Removals, and edits or replies whose original is not stored yet, have no date.
        db.read(ROWS + " WHERE sent=0", row -> {
            ChatHistory history = rooms.get(row.number(0));
            if (history != null) load(catalog, history, row);
            return true;
        });
        // In pages, as in older().
        String range = ROWS + " WHERE sent>=" + Math.max(1, catalog.floor);
        long[] time = {Long.MAX_VALUE};
        String[] last = {""};
        boolean[] more = {true};
        while (more[0]) {
            int[] read = {0};
            db.read(range + " AND sent<=" + time[0] + " AND (sent<" + time[0] + " OR event<?)"
                    + " ORDER BY sent DESC,event DESC LIMIT " + PAGE, row -> {
                read[0]++;
                last[0] = row.text(1);
                time[0] = row.number(3);
                ChatHistory history = rooms.get(row.number(0));
                if (history == null) return true;
                load(catalog, history, row);
                if (catalog.weight < budget) return true;
                catalog.floor = Math.max(catalog.floor, row.number(3));
                return more[0] = false;
            }, last[0]);
            more[0] &= read[0] == PAGE;
        }
        loaded.putAll(rooms);
    }

    private static final String ROWS =
            "SELECT r,event,sender,sent,body,media,url,w,h,root,deleted,edit,edited,display FROM message";

    private static void load(ChatCatalog catalog, ChatHistory history, Row row) {
        String id = row.text(1);
        if (row.number(10) != 0) {
            boolean waiting = history.dirty.contains(id);
            history.suppress(id);
            if (!waiting) history.dirty.remove(id);
            return;
        }
        String edit = row.text(11);
        if (catalog.isCached(id)) {
            // Reddit's cache has it in memory already. A second copy would only push out older messages.
            history.restore(id, null, null, row.number(9) != 0);
            return;
        }
        long before = history.weight;
        history.restore(id, row.number(3) > 0 ? message(history, row, id, row.number(3)) : null,
                edit == null ? null : message(history, row, edit, row.number(12)), row.number(9) != 0);
        catalog.weight += history.weight - before;
    }

    private static final int PAGE = 4000;

    /**
     * Saved messages older than {@code before}, newest first. Safe from another thread. Closing the file ends it with
     * an error. Read in pages that continue after the last row, because Android starts a long query over for every
     * two megabytes of results.
     */
    void older(long before, String room, ChatQuery query, java.util.function.Predicate<ChatSearchIndex.Message> visitor) {
        StringBuilder filter = new StringBuilder("SELECT n.name,m.event,m.sender,m.sent,m.body,m.media,m.url,m.w,m.h,"
                + "m.root,m.display FROM message m JOIN room n ON n.id=m.r WHERE m.sent>0");
        List<String> values = new ArrayList<>();
        if (room != null) {
            filter.append(" AND n.name=?");
            values.add(room);
        }
        query.narrow(filter, values);
        long[] time = {before};
        String[] last = {""};
        boolean[] more = {true};
        while (more[0]) {
            List<String> bound = new ArrayList<>(values);
            bound.add(last[0]);
            int[] read = {0};
            db.read(filter + " AND m.sent<=" + time[0] + " AND (m.sent<" + time[0] + " OR m.event<?)"
                    + " ORDER BY m.sent DESC,m.event DESC LIMIT " + PAGE, row -> {
                read[0]++;
                last[0] = row.text(1);
                time[0] = row.number(3);
                ChatSearchIndex.Message message = new ChatSearchIndex.Message(row.text(1), row.text(2), row.text(10),
                        row.number(3), row.text(4), null, row.text(0), "", row.text(5), row.text(6),
                        (int) row.number(7), (int) row.number(8), false);
                message.threadRoot = row.number(9) != 0;
                return more[0] = visitor.test(message);
            }, bound.toArray(new String[0]));
            more[0] &= read[0] == PAGE;
        }
    }

    int countOlder(long before, String room) {
        int[] total = {0};
        db.read("SELECT count(*) FROM message m" + (room == null ? "" : " JOIN room n ON n.id=m.r")
                + " WHERE m.sent>0 AND m.sent<" + before + (room == null ? "" : " AND n.name=?"), row -> {
            total[0] = (int) row.number(0);
            return false;
        }, room == null ? new String[0] : new String[]{room});
        return total[0];
    }

    /** Space the rows need. The file can be larger until it is compacted. */
    long used() { return (pragma("page_count") - pragma("freelist_count")) * pragma("page_size"); }

    private long pragma(String name) {
        long[] value = {0};
        db.read("PRAGMA " + name, row -> {
            value[0] = row.number(0);
            return false;
        });
        return value[0];
    }

    /** Sent time of the oldest saved message, or zero. */
    long oldest() {
        long[] value = {0};
        db.read("SELECT min(sent) FROM message WHERE sent>0", row -> {
            value[0] = row.number(0);
            return false;
        });
        return value[0];
    }

    /**
     * Delete the oldest messages until the file needs at most {@code bytes}. Returns the time everything saved is
     * newer than. The chat list and names stay. They are small, and search cannot name chats without them.
     */
    long shrink(ChatCatalog catalog, long bytes) {
        long cut = 0;
        // Rows differ in size, so one estimate may not be enough. Only a compact file shows what is really left.
        for (int i = 0; i < 4 && used() > bytes; i++) {
            long[] count = {0}, time = {0};
            db.read("SELECT count(*) FROM message WHERE sent>0", row -> {
                count[0] = row.number(0);
                return false;
            });
            if (count[0] == 0) break;
            long drop = Math.max(1, count[0] - (long) ((double) count[0] * bytes / used()));
            db.read("SELECT sent FROM message WHERE sent>0 ORDER BY sent LIMIT 1 OFFSET " + (drop - 1), row -> {
                time[0] = row.number(0);
                return false;
            });
            cut = time[0] + 1;
            deleteBefore(catalog, cut);
            db.write("VACUUM");
        }
        return cut;
    }

    /**
     * Delete messages sent before {@code time} together with the proof that they were read, so a later search can load
     * them again. Returns false when there were none.
     */
    boolean deleteBefore(ChatCatalog catalog, long time) {
        Map<Long, Long> cuts = new HashMap<>();
        db.read("SELECT r,max(seq),count(*)-count(seq) FROM message WHERE sent>0 AND sent<" + time + " GROUP BY r", row -> {
            // Rows saved before positions were stored cannot say where to cut.
            cuts.put(row.number(0), row.number(2) > 0 ? Long.MAX_VALUE - 1 : row.number(1));
            return true;
        });
        if (cuts.isEmpty()) return false;
        Map<Long, List<String[]>> streams = new HashMap<>();
        db.read("SELECT r,parent,positions FROM stream", row -> {
            if (cuts.containsKey(row.number(0)) && !"empty".equals(row.text(2))) {
                ChatHistoryRanges ranges = new ChatHistoryRanges();
                ranges.restore(row.text(2));
                ranges.cut(cuts.get(row.number(0)), time);
                streams.computeIfAbsent(row.number(0), r -> new ArrayList<>())
                        .add(new String[]{row.text(1), ranges.encode()});
            }
            return true;
        });
        db.transaction(() -> {
            db.write("DELETE FROM message WHERE sent>0 AND sent<?", time);
            for (Map.Entry<Long, List<String[]>> room : streams.entrySet()) {
                for (String[] stream : room.getValue()) {
                    db.write("UPDATE stream SET positions=? WHERE r=? AND parent=?", stream[1], room.getKey(), stream[0]);
                }
            }
        });
        for (Map.Entry<String, Long> room : ids.entrySet()) {
            Long cut = cuts.get(room.getValue());
            ChatHistory history = cut == null ? null : catalog.histories.get(room.getKey());
            if (history != null) history.forget(cut, time);
        }
        return true;
    }

    /** Give freed space back to the device once it is worth rewriting the file. */
    void compact() { if (pragma("freelist_count") * 5 > pragma("page_count")) db.write("VACUUM"); }

    /** Messages, chats with messages, oldest message and listed chats. */
    static long[] totals(Database db) {
        long[] result = new long[4];
        db.read("SELECT count(*),count(DISTINCT r),min(sent) FROM message WHERE sent>0", row -> {
            for (int i = 0; i < 3; i++) result[i] = row.number(i);
            return false;
        });
        db.read("SELECT count(*) FROM directory", row -> {
            result[3] = row.number(0);
            return false;
        });
        return result;
    }

    private static ChatSearchIndex.Message message(ChatHistory history, Row row, String id, long sent) {
        String sender = row.text(2);
        ChatRoomState state = history.state;
        return new ChatSearchIndex.Message(id, sender, state.names.getOrDefault(sender, row.text(13)), sent,
                row.text(4), state.portraits.get(sender), state.room.id, state.room.name, row.text(5),
                row.text(6), (int) row.number(7), (int) row.number(8), history.pins.contains(id));
    }

    void saveAll(ChatCatalog catalog) {
        List<ChatHistory> written = new ArrayList<>();
        for (ChatHistory history : catalog.histories.values()) {
            if (!catalog.rooms.lost(history.state.room.id)) written.add(history);
        }
        save(written);
    }

    /** Several chats at once. One transaction costs about the same for one chat as for many. */
    void save(java.util.Collection<ChatHistory> histories) {
        db.transaction(() -> { for (ChatHistory history : histories) write(history); });
        for (ChatHistory history : histories) history.saved();
    }

    /** See {@link ChatSearchIndex.Cached#version}. Only messages that ever changed. */
    Map<String, Long> versions(String room) {
        Map<String, Long> result = new HashMap<>();
        Long id = ids.get(room);
        if (id != null) db.read("SELECT event,edited,root FROM message WHERE r=" + id + " AND (root=1 OR edited>0)", row -> {
            result.put(row.text(0), row.number(1) * 2 + row.number(2));
            return true;
        });
        return result;
    }

    void savePage(ChatHistory history) {
        db.transaction(() -> write(history));
        history.saved();
    }

    private void write(ChatHistory history) {
        long id = identify(history.state.room.id);
        long left = -1;
        for (String key : history.dirty) {
            ChatSearchIndex.Message original = history.original(key);
            if (original != null && original.timestamp < history.kept && !history.deleted(key)) {
                // Outside the chosen limit. Its position must not count as saved either.
                left = Math.max(left, history.positions.getOrDefault(key, -1L));
                continue;
            }
            if (original == null && !history.deleted(key)) reload(history, id, key);
            writeMessage(history, id, key);
        }
        if (left >= 0) history.forget(left, history.kept);
        stream(id, "", history.main);
        for (Map.Entry<String, ChatHistoryCursor> entry : history.threads.entrySet()) {
            stream(id, entry.getKey(), entry.getValue());
        }
    }

    /** A late edit or reply can refer to a message that only storage still holds. Never overwrite that row blindly. */
    private void reload(ChatHistory history, long room, String key) {
        db.read(ROWS + " WHERE r=" + room + " AND event=? AND sent>0", row -> {
            String edit = row.text(11);
            history.restore(key, message(history, row, key, row.number(3)),
                    edit == null ? null : message(history, row, edit, row.number(12)), row.number(9) != 0);
            return false;
        }, key);
    }

    private void stream(long room, String parent, ChatHistoryCursor cursor) {
        if (cursor.changed) db.write(STREAM, room, parent, cursor.ceiling(), cursor.ranges(),
                cursor.started(), cursor.replied());
    }

    private void writeMessage(ChatHistory history, long room, String key) {
        ChatSearchIndex.Message original = history.original(key);
        ChatSearchIndex.Message edit = history.replacement(key);
        ChatSearchIndex.Message body = edit != null ? edit : original;
        db.write(MESSAGE, room, key, body == null ? null : body.senderId, original == null ? 0 : original.timestamp,
                body == null ? null : body.body, body == null || body.media.isEmpty() ? null : body.media,
                body == null || body.mediaUrl.isEmpty() ? null : body.mediaUrl,
                body == null ? 0 : body.mediaWidth, body == null ? 0 : body.mediaHeight,
                history.root(key) ? 1 : 0, history.deleted(key) ? 1 : 0, edit == null ? null : edit.id,
                edit == null ? 0 : edit.timestamp, body == null ? null : body.sender,
                history.positions.get(key), room, key);
    }
}
