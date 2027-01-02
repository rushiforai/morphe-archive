package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The user's choices as a file, to keep them or to take them to another device. It only has what the user
 * decided, not what was found out about the artists: that is looked up again. Pure Java.
 *
 * <pre>
 * {"format": "tidal-artist-fix", "version": 1, "exported": "2026-12-31T19:53:00Z",
 *  "settings": {"hints": true, …},
 *  "artists": [{"id": "45456646", "name": "Jim White", "artists": ["1119665958"], "choice": ["1119665958"],
 *               "rejected": […], "shownReleases": […], "hiddenReleases": […], "shownSongs": […], "hiddenSongs": […]}]}
 * </pre>
 */
final class ArtistChoices {

    static final String FORMAT = "tidal-artist-fix";
    private static final int VERSION = 1;
    /** More than anybody will ever have. */
    static final int MOST_CHARACTERS = 8 * 1024 * 1024;
    private static final int LONGEST_NAME = 300;

    /** One artist in the file. */
    static final class Kept {
        final String artistId;
        final String name;
        /** Apple's IDs of the artists that the page is settled to be by. */
        final Set<String> artists;
        final ArtistFinder.Choice choice;

        Kept(String artistId, String name, Set<String> artists, ArtistFinder.Choice choice) {
            this.artistId = artistId;
            this.name = name;
            this.artists = artists;
            this.choice = choice;
        }
    }

    final List<Kept> artists;
    /** By the names of the switches. */
    final Map<String, Boolean> settings;

    private ArtistChoices(List<Kept> artists, Map<String, Boolean> settings) {
        this.artists = artists;
        this.settings = settings;
    }

    static String write(List<Kept> artists, Map<String, Boolean> settings, String when) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("format", FORMAT);
        root.put("version", VERSION);
        root.put("exported", when);
        root.put("settings", settings);
        List<Object> list = new ArrayList<>();
        for (Kept artist : artists) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", artist.artistId);
            m.put("name", artist.name);
            m.put("artists", artist.artists);
            m.put("choice", artist.choice.shown);
            if (artist.choice.hidden != null) {
                m.put("rejected", artist.choice.hidden);
            }
            m.put("shownReleases", artist.choice.shownReleases);
            m.put("hiddenReleases", artist.choice.hiddenReleases);
            m.put("shownSongs", artist.choice.shownSongs);
            m.put("hiddenSongs", artist.choice.hiddenSongs);
            list.add(m);
        }
        root.put("artists", list);
        return Json.stringify(root);
    }

    /**
     * Accepts nothing that could not have been written by {@link #write}.
     *
     * @throws IllegalArgumentException when this is another kind of file, or a damaged one
     */
    static ArtistChoices read(String text) {
        try {
            Map<String, Object> root = text == null || text.length() > MOST_CHARACTERS ? null
                    : Json.parseObject(text.startsWith("\uFEFF") ? text.substring(1) : text);
            if (root == null || !FORMAT.equals(Json.str(root, "format", "")) || Json.arr(root, "artists") == null) {
                throw new IllegalArgumentException("Not a file with choices");
            }
            if (Json.intVal(root, "version", 0) != VERSION) {
                throw new IllegalArgumentException("Written by a newer version");
            }
            List<Kept> artists = new ArrayList<>();
            for (Object o : Json.arr(root, "artists")) {
                Map<String, Object> m = ArtistAlbumMatcher.asMap(o);
                String id = m == null ? "" : Json.str(m, "id", "");
                String name = m == null ? "" : Json.str(m, "name", "");
                if (!id.matches("[0-9]{1,18}") || name.isEmpty() || name.length() > LONGEST_NAME) {
                    throw new IllegalArgumentException("Damaged entry");
                }
                Set<String> shown = ids(m, "choice", false);
                if (shown == null) {
                    throw new IllegalArgumentException("Damaged entry");
                }
                artists.add(new Kept(id, name, ids(m, "artists", true), new ArtistFinder.Choice(
                        shown, ids(m, "rejected", false),
                        ids(m, "shownReleases", true), ids(m, "hiddenReleases", true),
                        ids(m, "shownSongs", true), ids(m, "hiddenSongs", true))));
            }
            Map<String, Boolean> settings = new LinkedHashMap<>();
            Map<String, Object> written = Json.obj(root, "settings");
            for (Map.Entry<String, Object> e : written == null ? Collections.<String, Object>emptyMap().entrySet() : written.entrySet()) {
                if (e.getValue() instanceof Boolean) {
                    settings.put(e.getKey(), (Boolean) e.getValue());
                }
            }
            return new ArtistChoices(artists, settings);
        } catch (IllegalArgumentException wrong) {
            throw wrong;
        } catch (RuntimeException malformed) {
            throw new IllegalArgumentException("Not a file with choices", malformed);
        }
    }

    /** IDs, or the marks for releases that nobody could be named for. */
    private static Set<String> ids(Map<String, Object> m, String key, boolean orEmpty) {
        Set<String> all = ArtistBook.strings(m, key, false);
        if (all == null) {
            return orEmpty ? new LinkedHashSet<>() : null;
        }
        for (String id : all) {
            if (!id.matches("[0-9]{1,18}") && !ArtistFinding.isUnknown(id)) {
                throw new IllegalArgumentException("Damaged entry");
            }
        }
        return all;
    }
}
