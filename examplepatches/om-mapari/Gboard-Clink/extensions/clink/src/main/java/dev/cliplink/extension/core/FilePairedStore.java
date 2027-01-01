package dev.cliplink.extension.core;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * A {@link PairedStore} that keeps its data in one JSON file.
 *
 * <p>The file is a flat object (our JSON codec has no nesting):
 * {@code {"v":1,"count":2,"d0.id":"..","d0.name":"..","d0.fp":"..","d0.at":123, ...}}.
 * Every change writes a temporary file and renames it. The reader is strict. A damaged file
 * is an error. It is never ignored, because that would silently un-pair the user.
 */
public final class FilePairedStore implements PairedStore {
    private static final int MAX_ENTRIES = 32;

    private final File file;
    private final List<PairedDesktop> entries = new ArrayList<PairedDesktop>();

    /**
     * @throws IOException when the file exists and is damaged
     */
    public FilePairedStore(File file) throws IOException {
        this.file = file;
        if (file.exists()) {
            load();
        }
    }

    @Override
    public synchronized List<PairedDesktop> list() {
        return Collections.unmodifiableList(new ArrayList<PairedDesktop>(entries));
    }

    @Override
    public synchronized void add(PairedDesktop desktop) {
        List<PairedDesktop> copy = new ArrayList<PairedDesktop>(entries);
        for (int i = 0; i < copy.size(); i++) {
            if (copy.get(i).desktopId.equals(desktop.desktopId)) {
                copy.remove(i);
                break;
            }
        }
        if (copy.size() >= MAX_ENTRIES) {
            throw new IllegalStateException("too many paired desktops");
        }
        copy.add(desktop);
        persist(copy);
        entries.clear();
        entries.addAll(copy);
    }

    @Override
    public synchronized boolean remove(String desktopId) {
        List<PairedDesktop> copy = new ArrayList<PairedDesktop>(entries);
        boolean removed = false;
        for (int i = 0; i < copy.size(); i++) {
            if (copy.get(i).desktopId.equals(desktopId)) {
                copy.remove(i);
                removed = true;
                break;
            }
        }
        if (removed) {
            persist(copy);
            entries.clear();
            entries.addAll(copy);
        }
        return removed;
    }

    @Override
    public synchronized PairedDesktop updateNameIfPresent(String desktopId, String expectedFingerprint,
            String newName) {
        for (int i = 0; i < entries.size(); i++) {
            PairedDesktop current = entries.get(i);
            if (!current.desktopId.equals(desktopId)) {
                continue;
            }
            if (!current.fingerprint.equals(expectedFingerprint)) {
                return null;
            }
            if (current.name.equals(newName)) {
                return current;
            }
            PairedDesktop updated = new PairedDesktop(current.desktopId, newName, current.fingerprint,
                    current.pairedAtMs);
            List<PairedDesktop> copy = new ArrayList<PairedDesktop>(entries);
            copy.set(i, updated);
            persist(copy);
            entries.clear();
            entries.addAll(copy);
            return updated;
        }
        return null;
    }

    private void persist(List<PairedDesktop> list) {
        Json.Writer w = Json.writer().number("v", 1).number("count", list.size());
        for (int i = 0; i < list.size(); i++) {
            PairedDesktop d = list.get(i);
            w.string("d" + i + ".id", d.desktopId);
            w.string("d" + i + ".name", d.name);
            w.string("d" + i + ".fp", d.fingerprint);
            w.number("d" + i + ".at", d.pairedAtMs);
        }
        try {
            File parent = file.getAbsoluteFile().getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
                throw new IOException("cannot create the store directory");
            }
            Identity.writeAtomic(file.getAbsoluteFile(), w.buildUtf8());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void load() throws IOException {
        Map<String, Object> map;
        try {
            map = Json.parse(Identity.readAll(file));
        } catch (JsonException e) {
            throw new IOException("the paired store is damaged: " + e.getMessage());
        }
        if (!Long.valueOf(1L).equals(map.get("v"))) {
            throw new IOException("the paired store has an unknown version");
        }
        Object countValue = map.get("count");
        if (!(countValue instanceof Long)) {
            throw new IOException("the paired store has no count");
        }
        long count = ((Long) countValue).longValue();
        if (count < 0 || count > MAX_ENTRIES) {
            throw new IOException("the paired store has a bad count");
        }
        // Two keys (v and count) and four keys for each entry. No other keys are allowed.
        if (map.size() != 2 + count * 4) {
            throw new IOException("the paired store has unexpected keys");
        }
        List<PairedDesktop> loaded = new ArrayList<PairedDesktop>();
        for (int i = 0; i < count; i++) {
            Object id = map.get("d" + i + ".id");
            Object name = map.get("d" + i + ".name");
            Object fp = map.get("d" + i + ".fp");
            Object at = map.get("d" + i + ".at");
            if (!(id instanceof String) || !(name instanceof String) || !(fp instanceof String)
                    || !(at instanceof Long)) {
                throw new IOException("the paired store has a bad entry");
            }
            if (!DeviceIds.isValid((String) id) || !Hex.isValid256((String) fp)
                    || Message.utf8Length((String) name) > Limits.MAX_NAME_BYTES) {
                throw new IOException("the paired store has an invalid entry");
            }
            for (PairedDesktop other : loaded) {
                if (other.desktopId.equals(id)) {
                    throw new IOException("the paired store has a repeated entry");
                }
            }
            loaded.add(new PairedDesktop((String) id, (String) name, (String) fp, ((Long) at).longValue()));
        }
        entries.addAll(loaded);
    }
}
