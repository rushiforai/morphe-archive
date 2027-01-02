package io.github.kelsios.artistfix;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Decides whether a TIDAL album belongs to an artist, using Apple's catalogue as the reference. */
public final class ArtistAlbumMatcher {

    /** Releases shorter than this often share generic titles, so they need extra evidence. */
    static final int MIN_ALBUM_TRACKS = 4;

    private static final String GREEK = "αβγδεζηθικλμνξοπρσςτυφχψω";
    private static final String[] LATIN = {
            "a", "v", "g", "d", "e", "z", "i", "th", "i", "k", "l", "m", "n", "x", "o", "p", "r",
            "s", "s", "t", "y", "f", "x", "ps", "o"
    };

    /** A release as Apple lists it. */
    static final class Release {
        final String collectionId;
        /** The first artist of the credit. For a joint release that may be somebody else. */
        final String artistId;
        final String credit;
        final String name;
        final String title;
        private final ArtistName writtenTitle;
        final int tracks;
        final String date;
        final String genre;
        final String copyright;

        Release(Map<String, Object> r) {
            collectionId = Json.str(r, "collectionId", "");
            artistId = Json.str(r, "artistId", "");
            credit = Json.str(r, "artistName", "");
            name = Json.str(r, "collectionName", "").replaceAll("(?i)\\s+-\\s+(single|ep)\\s*$", "");
            writtenTitle = new ArtistName(Json.str(r, "collectionName", ""));
            title = writtenTitle.key();
            tracks = Json.intVal(r, "trackCount", -1);
            date = Json.str(r, "releaseDate", "");
            genre = Json.str(r, "primaryGenreName", "");
            copyright = Json.str(r, "copyright", "");
        }

        /** The same way Apple writes it, so that it can be read again. */
        Map<String, Object> toJson() {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("collectionId", collectionId);
            r.put("artistId", artistId);
            r.put("artistName", credit);
            r.put("collectionName", name);
            r.put("trackCount", tracks);
            r.put("releaseDate", date);
            r.put("primaryGenreName", genre);
            r.put("copyright", copyright);
            return r;
        }

        /** Same title and length; short releases must be from the same year too. */
        boolean isSameAs(Map<String, Object> tidalAlbum) {
            int count = Json.intVal(tidalAlbum, "numberOfTracks", -2);
            int released = year(Json.str(tidalAlbum, "releaseDate", ""));
            return hasTitleOf(tidalAlbum) && tracks == count
                    && (tracks >= MIN_ALBUM_TRACKS || (released > 0 && year(date) == released));
        }

        boolean hasTitleOf(Map<String, Object> tidalAlbum) {
            return writtenTitle.is(Json.str(tidalAlbum, "title", ""));
        }
    }

    private final List<Release> releases = new ArrayList<>();
    private final Set<String> collectionIds = new HashSet<>();
    private final String appleArtistId;
    /** As Apple writes them, or "" when the answer did not include the artist. */
    private String name = "";
    private String genre = "";

    private ArtistAlbumMatcher(String appleArtistId) {
        this.appleArtistId = appleArtistId;
    }

    String appleArtistId() {
        return appleArtistId;
    }

    String name() {
        return name;
    }

    String genre() {
        return genre;
    }

    List<Release> releases() {
        return releases;
    }

    /** The release that agrees with this TIDAL album, or null. */
    Release find(Map<String, Object> tidalAlbum) {
        for (Release r : releases) {
            if (r.isSameAs(tidalAlbum)) {
                return r;
            }
        }
        return null;
    }

    /** True when this is the artist's release, also as the second artist of a joint one. */
    boolean owns(Release r) {
        return appleArtistId.equals(r.artistId) || collectionIds.contains(r.collectionId);
    }

    /** All releases of an answer, whoever they are by, or null when it cannot be read. */
    static List<Release> releasesIn(String json) {
        List<Object> results = results(json);
        if (results == null) {
            return null;
        }
        List<Release> out = new ArrayList<>();
        for (Object o : results) {
            Map<String, Object> r = asMap(o);
            if (r != null && "collection".equals(Json.str(r, "wrapperType", ""))) {
                out.add(new Release(r));
            }
        }
        return out;
    }

    private void add(Map<String, Object> r) {
        if (r == null || !"collection".equals(Json.str(r, "wrapperType", ""))) {
            return;
        }
        Release release = new Release(r);
        if (release.title.isEmpty()) {
            return;
        }
        collectionIds.add(release.collectionId);
        releases.add(release);
    }

    /**
     * Splits the answer for several artists. Apple puts each artist directly before the releases of
     * that artist. Releases that name another artist first ("A &amp; LEX") only show there whose they are.
     *
     * @return null when the answer cannot be read
     */
    static Map<String, ArtistAlbumMatcher> fromAppleArtistsLookup(String json) {
        List<Object> results = results(json);
        if (results == null) {
            return null;
        }
        Map<String, ArtistAlbumMatcher> out = new LinkedHashMap<>();
        ArtistAlbumMatcher current = null;
        for (Object o : results) {
            Map<String, Object> r = asMap(o);
            String artistId = Json.str(r, "artistId", "");
            if ("artist".equals(Json.str(r, "wrapperType", ""))) {
                current = new ArtistAlbumMatcher(artistId);
                current.name = Json.str(r, "artistName", "");
                current.genre = Json.str(r, "primaryGenreName", "");
                out.put(artistId, current);
            } else if (out.containsKey(artistId)) {
                out.get(artistId).add(r);
            } else if (current != null) {
                current.add(r);
            }
        }
        out.values().removeIf(m -> m.releases.isEmpty());
        return out;
    }

    /** "Run From You (Original Mix)" and "Run from You". Expects normalized titles. */
    static boolean similar(String a, String b) {
        return Math.min(a.length(), b.length()) >= 4 && (a.startsWith(b) || b.startsWith(a));
    }

    public int size() {
        return releases.size();
    }

    /** Lower-cases, drops accents, punctuation, "- Single"/"- EP" and "(feat. …)", romanises Greek. */
    public static String normalizeTitle(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.replaceAll("(?i)\\s+-\\s+(single|ep)\\s*$", "")
                .replaceAll("(?i)[(\\[]\\s*(feat\\.?|ft\\.?|with)\\s[^)\\]]*[)\\]]", " ");
        s = Normalizer.normalize(s, Normalizer.Form.NFKD).toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int greek = GREEK.indexOf(c);
            if (greek >= 0) {
                sb.append(LATIN[greek]);
            } else if (Character.isLetterOrDigit(c)) {
                sb.append(c);
            }
        }
        // A title made only of symbols would otherwise become empty and never match anything.
        return sb.length() > 0 ? sb.toString() : raw.trim().toLowerCase(Locale.ROOT);
    }

    static int year(String isoDate) {
        if (isoDate == null || !isoDate.matches("[0-9]{4}.*")) {
            return 0;
        }
        return Integer.parseInt(isoDate.substring(0, 4));
    }

    static List<Object> results(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return Json.arr(Json.parseObject(json), "results");
        } catch (RuntimeException malformed) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> asMap(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : null;
    }
}
