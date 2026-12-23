package app.template.extension.zalo.vault;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Plaintext format of one message-backup pack (gzip; encrypted by the caller): a version byte, then records,
 * then {@link #END}, so a cut-off pack never decodes. A pack holds any mix of conversations. When packs are read
 * back, the record with the latest {@link Record#at} decides whether a message exists and what its row is.
 */
final class TextPack {
    private TextPack() { }

    private static final int VERSION = 1;
    private static final int END = 0;
    static final int MESSAGE = 1;
    static final int MESSAGE_DELETED = 2;
    static final int CHAT_DELETED = 3;

    static final class Record {
        final int kind;
        /** When the row was read, or the deletion happened; device clock, millis. */
        final long at;
        /** {@code <uid>} or {@code group_<id>}. */
        final String owner;
        final String cid;
        final String gid;
        final String sender;
        /** Kept by "Keep recalled messages" after its sender recalled it. */
        final boolean recalled;
        /** Zalo's own database row; null for deletions. */
        final byte[] row;

        private Record(int kind, long at, String owner, String cid, String gid, String sender, boolean recalled, byte[] row) {
            this.kind = kind;
            this.at = at;
            this.owner = owner;
            this.cid = cid == null ? "" : cid;
            this.gid = gid == null ? "" : gid;
            this.sender = sender == null ? "" : sender;
            this.recalled = recalled;
            this.row = row;
        }

        static Record message(long at, String owner, String cid, String gid, String sender, boolean recalled, byte[] row) {
            return new Record(MESSAGE, at, owner, cid, gid, sender, recalled, row);
        }

        static Record messageDeleted(long at, String owner, String cid, String gid, String sender) {
            return new Record(MESSAGE_DELETED, at, owner, cid, gid, sender, false, null);
        }

        static Record chatDeleted(long at, String owner) {
            return new Record(CHAT_DELETED, at, owner, null, null, null, false, null);
        }
    }

    /**
     * What identifies a message of {@code owner} in the backup of the account {@code uid}; null when nothing does.
     * Zalo never stores the server id of a message sent from this phone, so the user's own ones go by the client id
     * and everybody else's by the server id.
     */
    static String key(String uid, String cid, String gid, String sender) {
        boolean client = isId(cid);
        if (client && uid.equals(sender)) return "c" + cid;
        return isId(gid) ? gid : client ? "c" + cid : null;
    }

    private static boolean isId(String id) {
        return id != null && !id.isEmpty() && !"0".equals(id);
    }

    /**
     * Which messages of the account {@code uid} exist after every pack given to {@link #add}, in any order: the
     * latest record wins, except that a recalled message keeps its first record marked so. That one has the content;
     * another phone may back up Zalo's "message recalled" row later. Remembers where each one's row is, not the row.
     */
    // shortcut: every message id is held in memory; fine for some 100,000 messages, use SQLite beyond that.
    static final class Index {
        static final class Entry {
            final int pack;
            final long at;
            final boolean recalled;

            private Entry(int pack, Record record) {
                this.pack = pack;
                at = record.at;
                recalled = record.recalled;
            }
        }

        private static final class History {
            private Entry latest;
            private List<Entry> recalled = Collections.emptyList();
            private long deletedAt = Long.MIN_VALUE;

            private void add(Entry entry) {
                if (latest == null || entry.at >= latest.at) latest = entry;
                if (!entry.recalled) return;
                if (recalled.isEmpty()) recalled = new ArrayList<>(1);
                recalled.add(entry);
            }

            /** The record to use when everything up to {@code deletedAt} is gone; null when nothing is left. */
            private Entry after(long deletedAt) {
                if (latest == null || latest.at <= deletedAt) return null;
                Entry first = null;
                for (Entry entry : recalled) {
                    if (entry.at > deletedAt && (first == null || entry.at < first.at)) first = entry;
                }
                return first == null ? latest : first;
            }
        }

        private final String uid;
        private final Map<String, Map<String, History>> chats = new HashMap<>();
        private final Map<String, Long> chatDeletedAt = new HashMap<>();

        Index(String uid) {
            this.uid = uid;
        }

        void add(int pack, List<Record> records) {
            for (Record record : records) {
                if (record.kind == CHAT_DELETED) {
                    chatDeletedAt.merge(record.owner, record.at, Math::max);
                    continue;
                }
                String key = key(uid, record.cid, record.gid, record.sender);
                if (key == null) continue;
                History history = chats.computeIfAbsent(record.owner, owner -> new HashMap<>())
                    .computeIfAbsent(key, id -> new History());
                if (record.kind == MESSAGE_DELETED) history.deletedAt = Math.max(history.deletedAt, record.at);
                else history.add(new Entry(pack, record));
            }
        }

        /** Owner to message key to where its row is. */
        Map<String, Map<String, Entry>> alive() {
            Map<String, Map<String, Entry>> alive = new HashMap<>();
            for (Map.Entry<String, Map<String, History>> chat : chats.entrySet()) {
                long chatDeleted = chatDeletedAt.getOrDefault(chat.getKey(), Long.MIN_VALUE);
                Map<String, Entry> messages = new HashMap<>();
                for (Map.Entry<String, History> message : chat.getValue().entrySet()) {
                    History history = message.getValue();
                    Entry entry = history.after(Math.max(chatDeleted, history.deletedAt));
                    if (entry != null) messages.put(message.getKey(), entry);
                }
                if (!messages.isEmpty()) alive.put(chat.getKey(), messages);
            }
            return alive;
        }
    }

    static int count(Map<String, Map<String, Index.Entry>> chats) {
        int count = 0;
        for (Map<String, Index.Entry> chat : chats.values()) count += chat.size();
        return count;
    }

    static byte[] encode(List<Record> records) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(new GZIPOutputStream(bytes))) {
            out.writeByte(VERSION);
            for (Record record : records) {
                out.writeByte(record.kind);
                out.writeLong(record.at);
                out.writeUTF(record.owner);
                if (record.kind == CHAT_DELETED) continue;
                out.writeUTF(record.cid);
                out.writeUTF(record.gid);
                out.writeUTF(record.sender);
                if (record.kind == MESSAGE_DELETED) continue;
                out.writeBoolean(record.recalled);
                out.writeInt(record.row.length);
                out.write(record.row);
            }
            out.writeByte(END);
        }
        return bytes.toByteArray();
    }

    static List<Record> decode(byte[] pack) throws IOException {
        List<Record> records = new ArrayList<>();
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(pack)))) {
            int version = in.readUnsignedByte();
            if (version != VERSION) throw new IOException("unsupported pack version " + version);
            int kind;
            while ((kind = in.readUnsignedByte()) != END) {
                long at = in.readLong();
                String owner = in.readUTF();
                if (kind == CHAT_DELETED) {
                    records.add(Record.chatDeleted(at, owner));
                    continue;
                }
                if (kind != MESSAGE && kind != MESSAGE_DELETED) throw new IOException("unknown record " + kind);
                String cid = in.readUTF();
                String gid = in.readUTF();
                String sender = in.readUTF();
                if (kind == MESSAGE_DELETED) {
                    records.add(Record.messageDeleted(at, owner, cid, gid, sender));
                    continue;
                }
                boolean recalled = in.readBoolean();
                byte[] row = new byte[in.readInt()];
                in.readFully(row);
                records.add(Record.message(at, owner, cid, gid, sender, recalled, row));
            }
        }
        return records;
    }
}
