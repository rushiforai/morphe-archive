package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Lists the songs a playlist or Liked Songs has more than once, after the desktop Find Duplicate
 * Tracks: first the very same track, then the same recording, then titles that match or nearly match,
 * with the same artist or length. A song lands in the first kind that fits it. It only lists them; it
 * never changes a playlist.
 */
final class FindDuplicateTracks extends Port {
    static final String ID = "find_duplicate_tracks";
    private static final String TITLE = "Find duplicates";
    /** Titles that share this much of their letter pairs count as similar. */
    private static final double SIMILAR = 0.65;
    private static final long CLOSE_MILLIS = 5000;
    /** Titles in one order are compared with this many that follow them. */
    private static final int NEIGHBORS = 30;
    private static final Pattern BRACKETS = Pattern.compile("\\([^)]*\\)|\\[[^\\]]*\\]");
    /** Words that name a version of a song rather than the song. */
    private static final Pattern VERSION_WORDS = Pattern.compile("\\b(?:acoustic|bonus|clean|cover|deluxe|demo|edit"
            + "|explicit|extended|feat|ft|instrumental|live|mix|mono|original|radio|remaster|remastered|remix|stereo"
            + "|version)\\b");
    private static final Pattern PUNCTUATION = Pattern.compile("[^\\p{L}\\p{M}\\p{N}\\s]+");

    /** Songs that are duplicates of one kind, as their numbers in the list, from 1. */
    static final class Group {
        final String kind;
        final List<Integer> places;

        Group(String kind, List<Integer> places) {
            this.kind = kind;
            this.places = places;
        }
    }

    /** One song of the list, with what the kinds compare. */
    private static final class Entry {
        final int place;
        final String uri;
        /** Null when it couldn't be looked up; then only its URI is compared. */
        final Catalog.Song song;
        final String title;
        final String plain;
        final int[] pairs;
        final Set<String> artists = new LinkedHashSet<>();
        boolean grouped;

        Entry(int place, String uri, Catalog.Song song) {
            this.place = place;
            this.uri = uri;
            this.song = song;
            title = song == null ? "" : song.name.toLowerCase(Locale.ROOT).trim();
            plain = plain(title);
            pairs = pairs(plain);
            if (song != null) for (String artist : song.artists) artists.add(artist.toLowerCase(Locale.ROOT));
        }
    }

    FindDuplicateTracks() {
        super(ID, "veryboringhwl/spicetify-extensions/dist/findDupeTracks.mjs", "Find duplicate tracks",
                "Choose Spicetify in a playlist's menu to list its duplicate songs. It never changes the playlist.");
    }

    @Override
    List<Action> playlistActions(String uri) {
        return Collections.singletonList(new Action(TITLE, activity -> {
            Context app = activity.getApplicationContext();
            LibraryRead.start(activity, ID, TITLE, read -> find(read, app, uri));
        }));
    }

    private static LibraryRead.Found find(LibraryRead read, Context app, String list) throws Exception {
        List<String> uris = read.entries(list);
        Map<String, Catalog.Song> songs = read.songs(uris, song -> true);
        read.progress("Comparing " + uris.size() + " songs");
        List<Group> groups = groups(uris, songs);
        List<LibraryRead.Row> rows = new ArrayList<>();
        for (Group group : groups) {
            rows.add(new LibraryRead.Row(group.kind, group.places.size() + " songs", null));
            for (int place : group.places) {
                String uri = uris.get(place - 1);
                Catalog.Song song = songs.get(uri);
                String where = song == null || song.album.isEmpty() ? "#" + place : song.album + " · #" + place;
                rows.add(LibraryRead.Row.song(song, uri, where,
                        sheet -> LibraryRead.play(app, ID, Esperanto.playContext(list, uri))));
            }
        }
        String message = groups.isEmpty() ? "No duplicates in " + uris.size() + " songs"
                : groups.size() + (groups.size() == 1 ? " set" : " sets") + " of duplicates in " + uris.size() + " songs";
        return new LibraryRead.Found(message, rows);
    }

    /** The duplicates among {@code uris}, kind by kind. A long comparison stops when its thread is interrupted. */
    static List<Group> groups(List<String> uris, Map<String, Catalog.Song> songs) throws InterruptedException {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < uris.size(); i++) entries.add(new Entry(i + 1, uris.get(i), songs.get(uris.get(i))));
        BiPredicate<Entry, Entry> any = (a, b) -> true;
        BiPredicate<Entry, Entry> close = (a, b) -> a.song.millis > 0 && b.song.millis > 0
                && Math.abs(a.song.millis - b.song.millis) <= CLOSE_MILLIS;
        List<Group> groups = new ArrayList<>();
        match(groups, "Same track", by(entries, entry -> entry.uri), any, Integer.MAX_VALUE);
        match(groups, "Same recording", by(entries, entry -> entry.song == null ? null : entry.song.isrc), any,
                Integer.MAX_VALUE);
        match(groups, "Same title and artist", by(entries, entry -> entry.title),
                (a, b) -> !Collections.disjoint(a.artists, b.artists), Integer.MAX_VALUE);
        match(groups, "Same title and length", by(entries, entry -> entry.title), close, Integer.MAX_VALUE);
        match(groups, "Similar title and length", by(entries, entry -> entry.plain), close, Integer.MAX_VALUE);

        Map<String, List<Entry>> byArtist = new LinkedHashMap<>();
        List<Entry> rest = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry.grouped || entry.plain.isEmpty()) continue;
            rest.add(entry);
            for (String artist : entry.artists) byArtist.computeIfAbsent(artist, key -> new ArrayList<>()).add(entry);
        }
        match(groups, "Similar title, same artist", byArtist.values(), FindDuplicateTracks::similar, Integer.MAX_VALUE);
        rest.sort(Comparator.comparing(entry -> entry.plain));
        match(groups, "Similar title", Collections.singletonList(rest),
                (a, b) -> a.plain.charAt(0) == b.plain.charAt(0) && similar(a, b), NEIGHBORS);
        return groups;
    }

    /** The songs not yet grouped, by {@code key}, leaving out those with none. */
    private static Collection<List<Entry>> by(List<Entry> entries, Function<Entry, String> key) {
        Map<String, List<Entry>> buckets = new LinkedHashMap<>();
        for (Entry entry : entries) {
            if (entry.grouped) continue;
            String value = key.apply(entry);
            if (value != null && !value.isEmpty()) buckets.computeIfAbsent(value, name -> new ArrayList<>()).add(entry);
        }
        return buckets.values();
    }

    /** Groups each song of a bucket with the later ones, fewer than {@code reach} places on, that are {@code same}. */
    private static void match(List<Group> groups, String kind, Collection<List<Entry>> buckets,
            BiPredicate<Entry, Entry> same, int reach) throws InterruptedException {
        for (List<Entry> bucket : buckets) {
            for (int i = 0; i < bucket.size(); i++) {
                if (Thread.interrupted()) throw new InterruptedException();
                Entry first = bucket.get(i);
                if (first.grouped) continue;
                List<Integer> places = new ArrayList<>();
                for (int j = i + 1; j < bucket.size() && j - i < reach; j++) {
                    Entry other = bucket.get(j);
                    if (other.grouped || !same.test(first, other)) continue;
                    other.grouped = true;
                    places.add(other.place);
                }
                if (places.isEmpty()) continue;
                first.grouped = true;
                places.add(first.place);
                Collections.sort(places);
                groups.add(new Group(kind, places));
            }
        }
    }

    /** A lower-case title without bracketed notes, version words and punctuation. */
    private static String plain(String title) {
        String plain = BRACKETS.matcher(title).replaceAll("");
        plain = VERSION_WORDS.matcher(plain).replaceAll("").replace('-', ' ');
        return PUNCTUATION.matcher(plain).replaceAll("").trim().replaceAll("\\s+", " ");
    }

    /** The pairs of neighboring letters of {@code plain}, spaces aside, sorted. */
    private static int[] pairs(String plain) {
        String letters = plain.replace(" ", "");
        int[] pairs = new int[Math.max(0, letters.length() - 1)];
        for (int i = 0; i < pairs.length; i++) pairs[i] = letters.charAt(i) << 16 | letters.charAt(i + 1);
        Arrays.sort(pairs);
        return pairs;
    }

    /** The Dice coefficient of two titles' letter pairs, as the desktop compares them. */
    private static boolean similar(Entry a, Entry b) {
        if (a.plain.equals(b.plain)) return true;
        int shared = 0;
        for (int i = 0, j = 0; i < a.pairs.length && j < b.pairs.length; ) {
            if (a.pairs[i] == b.pairs[j]) {
                shared++;
                i++;
                j++;
            } else if (a.pairs[i] < b.pairs[j]) {
                i++;
            } else {
                j++;
            }
        }
        return shared > 0 && 2.0 * shared >= SIMILAR * (a.pairs.length + b.pairs.length);
    }
}
