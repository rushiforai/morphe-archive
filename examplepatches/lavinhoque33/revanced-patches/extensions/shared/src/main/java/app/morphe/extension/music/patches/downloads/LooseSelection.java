/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.music.patches.downloads.OfflineWatchNext.Item;

/** A queue snapshot in display order, independent of later filtering or Library refreshes. */
final class LooseSelection {
    private LooseSelection() {}

    static List<Item> filter(List<Item> songs, String query, int sort) {
        String term = query.trim().toLowerCase(Locale.ROOT);
        var result = new ArrayList<Item>();
        for (Item item : songs) {
            if (term.isEmpty() || item.title().toLowerCase(Locale.ROOT).contains(term)
                    || item.artist().toLowerCase(Locale.ROOT).contains(term)) result.add(item);
        }
        if (sort == 1) result.sort(Comparator.comparing(Item::artist, String.CASE_INSENSITIVE_ORDER));
        if (sort == 2) result.sort(Comparator.comparingLong(Item::durationMs).reversed());
        return result;
    }

    static List<String> select(List<Item> songs, Set<String> selected, boolean shuffle, String current) {
        var result = new ArrayList<String>();
        for (Item song : songs) {
            if (selected.isEmpty() || selected.contains(song.videoId())) result.add(song.videoId());
        }
        if (shuffle) {
            boolean keep = result.remove(current);
            Collections.shuffle(result);
            if (keep) result.add(0, current);
        }
        return result;
    }

    static List<Item> order(List<Item> all, List<String> order) {
        if (order.isEmpty()) return all;
        var byId = new HashMap<String, Item>();
        for (Item item : all) byId.put(item.videoId(), item);
        var items = new ArrayList<Item>();
        for (String id : order) {
            Item item = byId.get(id);
            if (item != null) items.add(item);
        }
        return items;
    }
}
