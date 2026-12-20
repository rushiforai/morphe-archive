package io.github.sabopura.violatv.core;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Values by the identity of their keys (Twitch's objects), held weakly: an entry goes with its key. Many of Twitch's
 * objects are data classes, equal by their fields, and some of those fields change afterwards (an ad request gets its
 * rads token once it passed its first check): a map by their equality took two equal ones for one (two chat lines, two
 * requests) and lost a key whose hash changed after it was put (QA 1.1.0, Q12-R3, Q11c-1).
 */
public final class ByIdentity<V> {
    private final ReferenceQueue<Object> gone = new ReferenceQueue<>();
    private final Map<Integer, List<Key<V>>> keys = new HashMap<>();

    private static final class Key<V> extends WeakReference<Object> {
        final int hash;
        final V value;

        Key(Object key, V value, ReferenceQueue<Object> gone) {
            super(key, gone);
            hash = System.identityHashCode(key);
            this.value = value;
        }
    }

    /** Holds [value] for [key], in place of what it held; nothing for no key. */
    public synchronized void put(Object key, V value) {
        if (key == null) return;
        forget();
        List<Key<V>> same = keys.computeIfAbsent(System.identityHashCode(key), hash -> new ArrayList<>(1));
        same.removeIf(held -> held.get() == key);
        same.add(new Key<>(key, value, gone));
    }

    /** What is held for [key] itself (not for one equal to it), or null. */
    public synchronized V get(Object key) {
        if (key == null) return null;
        forget();
        for (Key<V> held : keys.getOrDefault(System.identityHashCode(key), Collections.emptyList())) if (held.get() == key) return held.value;
        return null;
    }

    /** Lets go of what is held for [key] itself. */
    public synchronized void remove(Object key) {
        if (key == null) return;
        forget();
        int hash = System.identityHashCode(key);
        List<Key<V>> same = keys.get(hash);
        if (same != null && same.removeIf(held -> held.get() == key) && same.isEmpty()) keys.remove(hash);
    }

    /** Lets go of the keys collected since. */
    private void forget() {
        for (Reference<?> collected; (collected = gone.poll()) != null; ) {
            Key<?> key = (Key<?>) collected;
            List<Key<V>> same = keys.get(key.hash);
            if (same != null && same.remove(key) && same.isEmpty()) keys.remove(key.hash);
        }
    }
}
