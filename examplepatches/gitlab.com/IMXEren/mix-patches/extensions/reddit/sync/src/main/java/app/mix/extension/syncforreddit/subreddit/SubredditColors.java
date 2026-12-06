/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Sync's subreddit colour map, which parsers on several network threads write and iterate at
 * once. Sync's code uses only these methods on it.
 */
@SuppressWarnings("unused")
public final class SubredditColors extends HashMap<String, Integer> {
    @Override
    public synchronized Integer get(Object key) {
        return super.get(key);
    }

    @Override
    public synchronized boolean containsKey(Object key) {
        return super.containsKey(key);
    }

    @Override
    public synchronized Integer put(String key, Integer value) {
        return super.put(key, value);
    }

    // Sync removes a colour only to put it back, and keeping it means a copied key always has a value.
    @Override
    public synchronized Integer remove(Object key) {
        return super.get(key);
    }

    @Override
    public synchronized Set<String> keySet() {
        return new HashSet<>(super.keySet());
    }
}
