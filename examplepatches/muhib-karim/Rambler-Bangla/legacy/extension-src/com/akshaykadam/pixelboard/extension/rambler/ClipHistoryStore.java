package com.akshaykadam.pixelboard.extension.rambler;

import java.io.*;
import java.util.*;

/** Bounded text history (RCH2): up to LIMIT recent + MAX_PINNED pinned entries; durable-write first. */
public final class ClipHistoryStore {
    public static final int LIMIT = 50, MAX_PINNED = 10, MAX_TEXT_CHARS = 32768;
    private static final int MAGIC = 0x52434832;

    public interface Storage {
        byte[] read() throws IOException;
        void write(byte[] value) throws IOException;
    }

    private final Storage storage;
    private List<String> pinned = new ArrayList<>(), recent = new ArrayList<>();
    private long lastTimestamp;

    public ClipHistoryStore(Storage storage) throws IOException {
        this.storage = storage;
        byte[] saved = storage.read();
        if (saved == null) return;
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(saved));
            if (in.readInt() != MAGIC) return;
            long timestamp = in.readLong(); int count = in.readInt();
            if (count < 0 || count > LIMIT + MAX_PINNED) return;
            List<String> lp = new ArrayList<>(), lr = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                byte flags = in.readByte(); int len = in.readInt();
                if ((flags & ~1) != 0 || len <= 0 || len > MAX_TEXT_CHARS) return;
                char[] chars = new char[len];
                for (int j = 0; j < len; j++) chars[j] = in.readChar();
                String text = new String(chars);
                if (lp.contains(text) || lr.contains(text) || (flags == 1 && !lr.isEmpty())) return;
                (flags == 1 ? lp : lr).add(text);
            }
            if (in.available() != 0 || lp.size() > MAX_PINNED || lr.size() > LIMIT) return;
            pinned = lp; recent = lr; lastTimestamp = timestamp;
        } catch (IOException malformed) { /* Reject corrupt/partial history. */ }
    }

    public synchronized boolean record(String text, long timestamp, boolean sensitive) throws IOException {
        if (sensitive || text == null || text.isEmpty() || text.length() > MAX_TEXT_CHARS || timestamp <= 0 || timestamp == lastTimestamp) return false;
        List<String> nr = new ArrayList<>(recent);
        if (!pinned.contains(text)) { nr.remove(text); nr.add(0, text); if (nr.size() > LIMIT) nr.remove(LIMIT); }
        save(pinned, nr, timestamp); return true;
    }

    public synchronized boolean delete(String text) throws IOException {
        List<String> np = new ArrayList<>(pinned), nr = new ArrayList<>(recent);
        if (!np.remove(text) && !nr.remove(text)) return false;
        save(np, nr, lastTimestamp); return true;
    }

    public synchronized boolean setPinned(String text, boolean pin) throws IOException {
        List<String> np = new ArrayList<>(pinned), nr = new ArrayList<>(recent);
        if (pin) { if (np.size() >= MAX_PINNED || !nr.remove(text)) return false; np.add(0, text); }
        else { if (!np.remove(text)) return false; nr.add(0, text); if (nr.size() > LIMIT) nr.remove(LIMIT); }
        save(np, nr, lastTimestamp); return true;
    }

    public synchronized boolean isPinned(String text) { return pinned.contains(text); }
    public synchronized boolean canPin() { return pinned.size() < MAX_PINNED; }
    public synchronized List<String> snapshot() { List<String> all = new ArrayList<>(pinned); all.addAll(recent); return all; }
    public synchronized List<String> pinnedSnapshot() { return new ArrayList<>(pinned); }

    private void save(List<String> np, List<String> nr, long timestamp) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream(); DataOutputStream out = new DataOutputStream(buffer);
        out.writeInt(MAGIC); out.writeLong(timestamp); out.writeInt(np.size() + nr.size());
        for (String t : np) { out.writeByte(1); out.writeInt(t.length()); out.writeChars(t); }
        for (String t : nr) { out.writeByte(0); out.writeInt(t.length()); out.writeChars(t); }
        out.flush(); storage.write(buffer.toByteArray()); pinned = np; recent = nr; lastTimestamp = timestamp;
    }
}
