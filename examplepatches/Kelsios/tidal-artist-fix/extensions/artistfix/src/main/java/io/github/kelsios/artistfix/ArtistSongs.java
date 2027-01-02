package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Songs that Apple lists for an artist, also as a guest on other people's records. Used to recognise
 * such songs on a TIDAL profile that several artists share. Pure Java.
 */
final class ArtistSongs {

    /** TIDAL and Apple round the length differently. */
    private static final int TOLERANCE_S = 3;
    /** Shorter titles fit too many songs once "(… Remix)" is gone. */
    private static final int MIN_TITLE = 4;

    private static final String MIXED = ".*[(\\[]Mixed[)\\]].*";
    private static final String VERSION = ".*[(\\[](?:[^)\\]]*\\s)?"
            + "(?i:remix|mix|edit|version|acoustic|live|instrumental|remastered|reworks?|sped up|slowed)\\b.*";

    static final class Song {
        final String title;
        private final ArtistName written;
        final int seconds;
        /** Apple's ID of the first artist of the credit. */
        final String leadId;
        /** For example "Bloody Hawk &amp; LEX". */
        final String credit;

        private Song(Map<String, Object> r, int ms) {
            title = Json.str(r, "trackName", "");
            written = new ArtistName(title);
            seconds = Math.round(ms / 1000f);
            leadId = Json.str(r, "artistId", "");
            credit = Json.str(r, "artistName", "");
        }

        /** Same length, and the same title apart from additions such as "(Reworks)". */
        boolean is(Map<String, Object> data) {
            String other = Json.str(data, "title", "");
            return Math.abs(seconds - Json.intVal(data, "duration", -100)) <= TOLERANCE_S
                    && (written.is(other)
                    || ArtistAlbumMatcher.similar(written.key(), ArtistAlbumMatcher.normalizeTitle(other)));
        }

        /** Something that TIDAL's search understands: the first artist and the plain title. */
        String searchText() {
            return credit.split("\\s*(?:,|&)\\s*", 2)[0] + " " + withoutAdditions(title);
        }
    }

    private final List<Song> songs = new ArrayList<>();

    private ArtistSongs() {
    }

    /** @return null when the answer cannot be read */
    static ArtistSongs fromApple(String json) {
        List<Object> results = ArtistAlbumMatcher.results(json);
        if (results == null) {
            return null;
        }
        ArtistSongs out = new ArtistSongs();
        for (Object o : results) {
            Map<String, Object> r = ArtistAlbumMatcher.asMap(o);
            int ms = Json.intVal(r, "trackTimeMillis", 0);
            if (r != null && "track".equals(Json.str(r, "wrapperType", "")) && ms > 0) {
                out.songs.add(new Song(r, ms));
            }
        }
        return out;
    }

    boolean has(Map<String, Object> track) {
        Map<String, Object> data = ArtistPage.data(track);
        for (Song song : songs) {
            if (song.is(data)) {
                return true;
            }
        }
        return false;
    }

    /** Songs on other people's records. */
    List<Song> guests(Set<String> artistIds) {
        List<Song> out = new ArrayList<>();
        for (Song song : songs) {
            // DJ mixes are full of parts of songs that TIDAL does not have like that.
            if (!song.leadId.isEmpty() && !artistIds.contains(song.leadId) && !song.title.matches(MIXED)) {
                out.add(song);
            }
        }
        return out;
    }

    /** True for "Funky (DJ Timo Remix)" when there is a "Funky". */
    boolean hasOriginalOf(String release) {
        for (Song song : songs) {
            if (isVersionOf(release, song.title)) {
                return true;
            }
        }
        return false;
    }

    /** "Habibi (feat. Ricky Rich) [Greek Remix]" is one of "Habibi". Remixes often have another genre and label. */
    static boolean isVersionOf(String release, String original) {
        String title = ArtistAlbumMatcher.normalizeTitle(withoutAdditions(release));
        return title.length() >= MIN_TITLE && release.matches(VERSION)
                && title.equals(ArtistAlbumMatcher.normalizeTitle(withoutAdditions(original)));
    }

    private static String withoutAdditions(String title) {
        return title.replaceAll("\\s*[(\\[].*$", "").trim();
    }

    int size() {
        return songs.size();
    }
}
