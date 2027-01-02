package io.github.kelsios.artistfix;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The user's followed artists and saved music, as plain ID lists. Stays on the device. Pure Java.
 */
public final class ArtistLibrary {

    /** Saved music, to recognise which of several artists the user listens to. */
    static final class Saved {
        final Set<String> albums;
        final Set<String> tracks;

        Saved(Set<String> albums, Set<String> tracks) {
            this.albums = albums;
            this.tracks = tracks;
        }
    }

    private static final String API = "https://api.tidal.com/v1/";
    private static final long FRESH_MS = 24L * 60L * 60_000L;
    private static final int PAGE = 100;
    private static final int MAX_PAGES = 30;

    private final File file;
    private volatile List<String> artists = Collections.emptyList();
    private volatile String country = "";
    private volatile long atMs;

    ArtistLibrary(File file) {
        this.file = file;
    }

    /** Followed artists. */
    public List<String> artists() {
        return artists;
    }

    /** Two-letter country of the TIDAL account in lower case, or "" when unknown. */
    String country() {
        return country;
    }

    boolean isDue(long nowMs) {
        return ArtistBook.age(nowMs, atMs) >= FRESH_MS;
    }

    void load() {
        try {
            Map<String, Object> root = Json.parseObject(ArtistBook.read(file));
            artists = new ArrayList<>(ids(root, "artists"));
            country = Json.str(root, "country", "");
            atMs = Json.longVal(root, "at", 0L);
        } catch (IOException | RuntimeException missingOrDamaged) {
            // Loaded from TIDAL soon.
        }
    }

    /** Read from TIDAL again before long. */
    void clear() {
        file.delete();
        artists = Collections.emptyList();
        atMs = 0L;
    }

    /** Read from storage each time, because it can be long and is hardly ever needed. */
    Saved saved() {
        try {
            Map<String, Object> root = Json.parseObject(ArtistBook.read(file));
            return new Saved(ids(root, "albums"), ids(root, "tracks"));
        } catch (IOException | RuntimeException missingOrDamaged) {
            return null;
        }
    }

    /** @return false when TIDAL could not be read; what was known before stays */
    boolean refresh(Function<String, String> tidalGet, long nowMs) {
        try {
            Map<String, Object> session = Json.parseObject(tidalGet.apply(API + "sessions"));
            String user = Json.str(session, "userId", "");
            String where = Json.str(session, "countryCode", "");
            if (!user.matches("[0-9]+") || !where.matches("[A-Za-z]{2}")) {
                return false;
            }
            String favorites = API + "users/" + user + "/favorites/";
            Map<String, Object> all = Json.parseObject(tidalGet.apply(favorites + "ids?countryCode=" + where));
            Set<String> followed = group(all, "artist");
            if (followed == null) {
                followed = page(tidalGet, favorites + "artists?countryCode=" + where);
                if (followed == null) {
                    return false;
                }
            }
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("at", nowMs);
            root.put("country", where.toLowerCase(java.util.Locale.ROOT));
            root.put("artists", followed);
            root.put("albums", orEmpty(group(all, "album")));
            root.put("tracks", orEmpty(group(all, "track")));
            ArtistBook.write(file, Json.stringify(root));
            artists = new ArrayList<>(followed);
            country = where.toLowerCase(java.util.Locale.ROOT);
            atMs = nowMs;
            return true;
        } catch (RuntimeException unknownFormat) {
            return false;
        }
    }

    /** {"ARTIST":["1","2"], "ALBUM":[…], …} */
    private static Set<String> group(Map<String, Object> all, String kind) {
        if (all != null) {
            for (String key : all.keySet()) {
                if ((key.equalsIgnoreCase(kind) || key.equalsIgnoreCase(kind + "s")) && Json.arr(all, key) != null) {
                    return ids(all, key);
                }
            }
        }
        return null;
    }

    /** {"totalNumberOfItems":…, "items":[{"created":…, "item":{"id":…}}, …]} */
    private static Set<String> page(Function<String, String> tidalGet, String address) {
        Set<String> out = new LinkedHashSet<>();
        for (int page = 0; page < MAX_PAGES; page++) {
            Map<String, Object> answer = Json.parseObject(
                    tidalGet.apply(address + "&limit=" + PAGE + "&offset=" + page * PAGE));
            List<Object> items = Json.arr(answer, "items");
            if (items == null) {
                return page == 0 ? null : out;
            }
            for (Object o : items) {
                out.add(Json.str(Json.obj(ArtistAlbumMatcher.asMap(o), "item"), "id", ""));
            }
            if (items.size() < PAGE) {
                break;
            }
        }
        out.remove("");
        return out;
    }

    private static Set<String> ids(Map<String, Object> map, String key) {
        Set<String> out = new LinkedHashSet<>();
        for (Object o : Json.arr(map, key)) {
            String id = o instanceof Number ? String.valueOf(((Number) o).longValue()) : String.valueOf(o);
            if (id.matches("[0-9]+")) {
                out.add(id);
            }
        }
        return out;
    }

    private static Set<String> orEmpty(Set<String> set) {
        return set == null ? new HashSet<>() : set;
    }
}
