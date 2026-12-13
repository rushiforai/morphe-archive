/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.Iterator;
import java.util.LinkedHashSet;

/**
 * Bounded set of post ids the user opened in r/all, kept on the device only. Oldest entries are dropped once
 * the limit is reached. Persistence lives in {@link RAllFeedHelper}.
 */
public final class ReadPostStore {
    public static final int DEFAULT_LIMIT = 5000;

    private final LinkedHashSet<String> ids = new LinkedHashSet<>();
    private final int limit;

    public ReadPostStore(int limit) {
        this.limit = Math.max(1, limit);
    }

    public static ReadPostStore parse(String stored, int limit) {
        ReadPostStore s = new ReadPostStore(limit);
        if (stored != null) {
            for (String id : stored.split(",")) s.add(id);
        }
        return s;
    }

    /** Marks a post as read; returns true if it wasn't read before. */
    public synchronized boolean add(String id) {
        if (id == null) return false;
        String key = id.trim();
        if (key.isEmpty() || key.contains(",")) return false;
        boolean added = !ids.remove(key);
        ids.add(key); // move to newest
        while (ids.size() > limit) {
            Iterator<String> it = ids.iterator();
            it.next();
            it.remove();
        }
        return added;
    }

    public synchronized boolean contains(String id) {
        return id != null && ids.contains(id.trim());
    }

    public synchronized int size() {
        return ids.size();
    }

    public synchronized void clear() {
        ids.clear();
    }

    public synchronized String serialize() {
        return String.join(",", ids);
    }
}
