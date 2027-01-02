package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Hands out corrected lists in parts of the size that TIDAL uses.
 *
 * <p>The app counts in parts: after the first one it goes on at 50, however many entries it was given.
 * So a corrected list that is longer must not be sent in one piece. It is kept here, and where it ends,
 * TIDAL's own list goes on. Every part is full until the end is reached. Pure Java.
 */
final class ArtistParts {

    private static final int LISTS = 12;
    /** The app only goes on from the last part, or asks for it again. */
    private static final int PLACES = 6;
    /** A part gets this many calls if most of what TIDAL sent has to be left out. */
    private static final int MOST_CALLS = 3;

    /** Where a part begins that is not kept here, or not entirely. */
    private static final class Place {
        /** Entries that have been loaded but did not fit into the part before. */
        final List<Object> left;
        /** Where TIDAL's own list goes on after these, or -1 at its end. */
        final int tidalOffset;

        Place(List<Object> left, int tidalOffset) {
            this.left = left;
            this.tidalOffset = tidalOffset;
        }
    }

    private static final class Known {
        final String artistId;
        /** Everything that is known, in order. */
        final List<Object> all;
        /** The same the way the app goes through it. Different if it still shows another first part. */
        List<Object> items;
        /** Where TIDAL's own list goes on after these, or -1 when nothing comes after them. */
        final int tidalStart;
        /** How many entries one part has. */
        final int most;
        /** True once something else is known about the artist. */
        boolean outdated;
        /** By the offset that the app will ask for. */
        final Map<Integer, Place> places = new LinkedHashMap<Integer, Place>() {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, Place> eldest) {
                return size() > PLACES;
            }
        };

        Known(String artistId, List<Object> items, int tidalStart, int most) {
            this.artistId = artistId;
            all = items;
            this.items = items;
            this.tidalStart = tidalStart;
            this.most = most;
        }

        Place place(int offset) {
            Place place = places.get(offset);
            return place != null ? place : new Place(Collections.emptyList(),
                    tidalStart < 0 ? -1 : tidalStart + Math.max(0, offset - items.size()));
        }
    }

    /** What to send. */
    static final class Part {
        final List<Object> items;
        private final int offset;
        private final int most;
        private final int left;
        private final int tidalOffset;

        private Part(List<Object> items, int offset, int most, int left, int tidalOffset) {
            this.items = items;
            this.offset = offset;
            this.most = most;
            this.left = left;
            this.tidalOffset = tidalOffset;
        }

        /** How many entries the whole list has if TIDAL's own one has {@code total}. */
        int total(int total) {
            int rest = left + (tidalOffset < 0 ? 0 : Math.max(0, total - tidalOffset));
            return offset + (rest == 0 ? items.size() : most + rest);
        }

        /** "51-88", for the log. */
        String range() {
            return items.isEmpty() ? "nothing" : offset + 1 + "-" + (offset + items.size());
        }
    }

    private final Map<String, Known> lists = new LinkedHashMap<String, Known>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Known> eldest) {
            return size() > LISTS;
        }
    };

    /** A part counts as full although TIDAL left out a few entries, for example because of the country. */
    static int almost(int most) {
        return most * 3 / 5;
    }

    synchronized void begin(String list, String artistId, List<Object> items, int tidalStart, int most) {
        lists.put(list, new Known(artistId, new ArrayList<>(items), tidalStart, most));
    }

    /**
     * The app has kept a copy of the first part, which may be another one. All that is missing there follows
     * after it, and nothing comes twice.
     *
     * @param shown IDs of the entries the app shows, or null when it shows what it was sent
     * @param idOf  the ID of an entry
     */
    synchronized void follow(String list, List<String> shown, Function<Object, String> idOf) {
        Known known = lists.get(list);
        if (known == null) {
            return;
        }
        List<Object> items = known.all;
        if (shown != null && !shown.isEmpty()) {
            Set<String> ids = new HashSet<>(shown);
            items = new ArrayList<>(Collections.<Object>nCopies(shown.size(), null));
            for (Object item : known.all) {
                if (!ids.contains(idOf.apply(item))) {
                    items.add(item);
                }
            }
        }
        known.items = items;
        known.places.clear();
    }

    /** The lists that belong to the same screen, for example in another order. */
    synchronized List<String> startingWith(String path) {
        List<String> out = new ArrayList<>();
        for (String list : lists.keySet()) {
            if (list.startsWith(path)) {
                out.add(list);
            }
        }
        return out;
    }

    /** The first part the way it was put together. */
    synchronized List<Object> first(String list) {
        Known known = known(list);
        return new ArrayList<>(known.all.subList(0, Math.min(known.most, known.all.size())));
    }

    /** Something else is known about an artist, so what is kept of the artist's lists is no longer right. */
    synchronized void outdate(String artistId) {
        for (Known known : lists.values()) {
            known.outdated |= artistId.equals(known.artistId);
        }
    }

    /** Whose list it is, or null when it is not known. */
    synchronized String artistOf(String list) {
        Known known = lists.get(list);
        return known == null || known.outdated ? null : known.artistId;
    }

    synchronized int size(String list) {
        Known known = lists.get(list);
        return known == null ? 0 : known.items.size();
    }

    private synchronized Known known(String list) {
        Known known = lists.get(list);
        // The app has asked for the beginning before it was started anew. TIDAL's own list is all there is.
        return known != null ? known : new Known(null, Collections.emptyList(), 0, ArtistPageUrl.PART);
    }

    /** Which part of TIDAL's own list the entries at {@code offset} come from, or -1 when they are kept here. */
    synchronized int tidalOffset(String list, int offset) {
        Known known = known(list);
        return offset < known.items.size() ? -1 : known.place(offset).tidalOffset;
    }

    /**
     * What the app gets for an offset.
     *
     * @param tidal reads TIDAL's own list from an offset on, with null for every entry that has to be left
     *              out, or returns null when that does not work
     */
    Part part(String list, int offset, IntFunction<List<Object>> tidal) {
        Known known = known(list);
        List<Object> items;
        synchronized (this) {
            items = offset == 0 ? known.all : known.items;
        }
        int size = items.size();
        int end = Math.min(size, offset + known.most);
        List<Object> out = new ArrayList<>(items.subList(Math.min(offset, end), end));
        if (offset + known.most <= size) {
            return new Part(out, offset, known.most, size - offset - known.most, known.tidalStart);
        }
        Place place;
        synchronized (this) {
            place = known.place(offset);
        }
        List<Object> left = new ArrayList<>(place.left);
        int next = place.tidalOffset;
        for (int calls = 0; ; calls++) {
            int fitting = Math.min(left.size(), known.most - out.size());
            out.addAll(left.subList(0, fitting));
            left.subList(0, fitting).clear();
            if (out.size() >= almost(known.most) || next < 0 || calls == MOST_CALLS) {
                break;
            }
            List<Object> more = tidal.apply(next);
            if (more == null) {
                break;
            }
            next = more.size() < almost(known.most) ? -1 : next + Math.max(known.most, more.size());
            for (Object entry : more) {
                if (entry != null) {
                    left.add(entry);
                }
            }
        }
        place = new Place(left, next);
        synchronized (this) {
            // The app goes on by the number of entries it has or by the number of parts.
            known.places.put(offset + out.size(), place);
            known.places.put(offset + known.most, place);
        }
        return new Part(out, offset, known.most, left.size(), next);
    }
}
