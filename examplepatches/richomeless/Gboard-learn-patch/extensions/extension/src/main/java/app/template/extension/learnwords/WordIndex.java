package app.template.extension.learnwords;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;

/** Pure in-memory index of learned words, sorted by key for fast prefix lookup. */
final class WordIndex {
    static final class Entry {
        final String key;
        String display;
        int count;
        long last;
        /** When the word was first added to the learned words. */
        long first;

        Entry(String key, String display, int count, long last, long first) {
            this.key = key;
            this.display = display;
            this.count = count;
            this.last = last;
            this.first = first;
        }

        Entry(String key, String display, int count, long last) {
            this(key, display, count, last, last);
        }

        Entry copy() {
            return new Entry(key, display, count, last, first);
        }
    }

    private static final double DAY_MS = 24d * 60d * 60d * 1000d;

    private final TreeMap<String, Entry> map = new TreeMap<>();
    private final int maxWords;

    WordIndex(int maxWords) {
        this.maxWords = maxWords;
    }

    int size() {
        return map.size();
    }

    Entry get(String key) {
        return map.get(key);
    }

    void load(Entry entry) {
        map.put(entry.key, entry);
    }

    /** Records one use of a finished word. Keys dropped to stay under the limit go to evicted. */
    Entry learn(String word, long now, List<String> evicted) {
        String key = WordText.key(word);
        String display = WordText.displayForm(word);
        Entry entry = map.get(key);
        if (entry == null) {
            entry = new Entry(key, display, 0, now, now);
            map.put(key, entry);
        } else if (WordText.hasInternalUppercase(entry.display)
                && !WordText.hasInternalUppercase(display)
                && !WordText.hasArabic(display)) {
            display = entry.display;
        }
        entry.display = display;
        entry.count++;
        entry.last = now;
        if (map.size() > maxWords) {
            evict(entry, evicted);
        }
        return entry;
    }

    /**
     * Merges one imported word: keeps the higher count, the newer last-use time and the older
     * first-added time, so importing the same backup twice changes nothing. Returns a copy of the
     * entry when it was added or changed.
     */
    Entry merge(String key, String display, int count, long last, long first, List<String> evicted) {
        Entry entry = map.get(key);
        if (entry == null) {
            entry = new Entry(key, display, count, last, first);
            map.put(key, entry);
        } else {
            boolean changed = false;
            if (count > entry.count) {
                entry.count = count;
                changed = true;
            }
            if (last > entry.last) {
                entry.last = last;
                changed = true;
            }
            if (first > 0 && (entry.first <= 0 || first < entry.first)) {
                entry.first = first;
                changed = true;
            }
            if (!changed) {
                return null;
            }
        }
        if (map.size() > maxWords) {
            evict(entry, evicted);
        }
        return entry.copy();
    }

    /** Copies of all entries, most used first. */
    List<Entry> snapshot() {
        List<Entry> all = new ArrayList<>(map.size());
        for (Entry e : map.values()) {
            all.add(e.copy());
        }
        Collections.sort(all, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.count != b.count) {
                    return a.count > b.count ? -1 : 1;
                }
                return a.last > b.last ? -1 : (a.last == b.last ? 0 : 1);
            }
        });
        return all;
    }

    private void evict(Entry keep, List<String> evicted) {
        List<Entry> all = new ArrayList<>(map.values());
        Collections.sort(all, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.count != b.count) {
                    return a.count < b.count ? -1 : 1;
                }
                return a.last < b.last ? -1 : (a.last == b.last ? 0 : 1);
            }
        });
        int target = maxWords - maxWords / 10;
        int remove = map.size() - target;
        for (int i = 0; i < all.size() && remove > 0; i++) {
            Entry e = all.get(i);
            if (e == keep) {
                continue;
            }
            map.remove(e.key);
            if (evicted != null) {
                evicted.add(e.key);
            }
            remove--;
        }
    }

    private static double score(Entry e, long now) {
        double ageDays = Math.max(0d, (now - e.last) / DAY_MS);
        // Frequency decides (a word typed 40 times beats one typed 3 times), recency only nudges.
        return e.count * (1d + 0.5d * Math.exp(-ageDays / 30d));
    }

    /** Best matches for a prefix key: used at least minCount times, never the exact word itself. */
    List<Entry> suggest(String prefixKey, int limit, int minCount, long now) {
        List<Entry> best = new ArrayList<>(limit + 1);
        if (prefixKey.isEmpty() || limit <= 0) {
            return best;
        }
        for (Entry e : map.subMap(prefixKey, true, prefixKey + '\uffff', true).values()) {
            if (e.count < minCount || e.key.equals(prefixKey)) {
                continue;
            }
            double s = score(e, now);
            int pos = best.size();
            while (pos > 0 && better(e, s, best.get(pos - 1), now)) {
                pos--;
            }
            if (pos < limit) {
                best.add(pos, e);
                if (best.size() > limit) {
                    best.remove(best.size() - 1);
                }
            }
        }
        return best;
    }

    private static boolean better(Entry a, double scoreA, Entry b, long now) {
        double scoreB = score(b, now);
        if (scoreA != scoreB) {
            return scoreA > scoreB;
        }
        return a.key.length() < b.key.length();
    }
}
