/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.extension.shared;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * One language's rows: the keys every table shares, sorted, and this language's values in the same
 * order. Read only. A label is looked up by halving the keys, so opening a page builds no map.
 */
final class L10nTable extends AbstractMap<String, String> {
    /** What ends each value in the generated strings. No table can hold it. */
    private static final char END = 1;

    private final String[] keys;
    /** Beside each key, its translation, or null where this language has none. */
    private final String[] values;
    private final int size;

    /** {@code joined} holds every value in key order, each ended by {@link #END}, an empty one for no row. */
    L10nTable(String[] keys, String[] joined) {
        this.keys = keys;
        values = new String[keys.length];
        int at = 0;
        int rows = 0;
        for (String part : joined) {
            for (int from = 0, end; (end = part.indexOf(END, from)) >= 0; from = end + 1, at++) {
                if (end == from) continue;
                values[at] = part.substring(from, end);
                rows++;
            }
        }
        size = rows;
    }

    @Override
    public String get(Object key) {
        int at = key instanceof String ? Arrays.binarySearch(keys, key) : -1;
        return at < 0 ? null : values[at];
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Set<Map.Entry<String, String>> entrySet() {
        return new AbstractSet<Map.Entry<String, String>>() {
            @Override
            public int size() {
                return size;
            }

            @Override
            public Iterator<Map.Entry<String, String>> iterator() {
                return new Rows();
            }
        };
    }

    /** The rows this language has, in key order. */
    private final class Rows implements Iterator<Map.Entry<String, String>> {
        private int next = after(-1);

        private int after(int at) {
            do {
                at++;
            } while (at < values.length && values[at] == null);
            return at;
        }

        @Override
        public boolean hasNext() {
            return next < values.length;
        }

        @Override
        public Map.Entry<String, String> next() {
            if (!hasNext()) throw new NoSuchElementException();
            Map.Entry<String, String> row = new SimpleImmutableEntry<>(keys[next], values[next]);
            next = after(next);
            return row;
        }
    }
}
