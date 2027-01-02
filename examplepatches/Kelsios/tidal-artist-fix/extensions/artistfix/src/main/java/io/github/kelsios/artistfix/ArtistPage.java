package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads and corrects the JSON of TIDAL's artist screen (API v2).
 *
 * <p>The website gets a flat page:
 * <pre>
 * {"header":…, "items":[ROW, …], "sections":[{"type":"ALL","moduleIds":[…]}, …]}
 * ROW     = {"moduleId":"ARTIST_ALBUMS", "viewAll":"artist/ARTIST_ALBUMS/view-all?artistId=…", "items":[RELEASE, …], …}
 * RELEASE = {"type":"ALBUM", "following":…, "data":{"id":…, "title":…, "upc":…, "type":"ALBUM|EP|SINGLE", …}}
 * </pre>
 * The Android app shows the releases in tabs ({@code DISCOGRAPHY_TABS}: popular releases, albums,
 * singles, …) instead. Lists of releases are therefore looked up at any depth, and what a list
 * contains is taken from the closest module ID or "View all" link around it.
 *
 * <p>Releases are only ever moved or left out as TIDAL sent them, never rebuilt or merged, so every
 * quality version keeps its own entry.
 */
public final class ArtistPage {

    static final String ALBUMS = "ARTIST_ALBUMS";
    static final String SINGLES = "ARTIST_TOP_SINGLES";
    static final String POPULAR = "ARTIST_POPULAR_RELEASES";
    static final String TRACKS = "ARTIST_TOP_TRACKS";
    private static final String TABS = "DISCOGRAPHY_TABS";
    private static final String APPEARS_ON = ArtistCredits.APPEARS_ON;
    private static final Set<String> KNOWN = new HashSet<>(Arrays.asList(
            ALBUMS, SINGLES, POPULAR, TABS, APPEARS_ON, "ARTIST_LIVE_ALBUMS", "ARTIST_COMPILATIONS"));
    /** The website shows at most this many releases per row and keeps the rest behind "View all". */
    private static final int ROW_LIMIT = 10;
    private static final int MIN_TRACKS = 4;
    private static final int MIN_ALBUMS = 4;
    private static final int QUEUE_LIMIT = 60;
    private static final Pattern VIEW_ALL = Pattern.compile("artist/([A-Z_]+)/view-all.*");
    private static final Pattern CONSTANT = Pattern.compile("[A-Z]+(_[A-Z]+)*");

    /** A list of releases somewhere in the page. */
    private static final class Place {
        final String moduleId;
        final Map<String, Object> owner;
        final List<Object> items;

        Place(String moduleId, Map<String, Object> owner, List<Object> items) {
            this.moduleId = moduleId;
            this.owner = owner;
            this.items = items;
        }
    }

    private ArtistPage() {
    }

    // ---- Reading ----

    /** Releases in the album and single lists, or null when this is not an artist page. */
    static List<Map<String, Object>> releases(String json) {
        return releases(json, ALBUMS, SINGLES, TABS);
    }

    /** What changes when something new comes out: the beginning of every list that begins with the newest. */
    static List<Map<String, Object>> newest(String json) {
        return releases(json, ALBUMS, SINGLES, TABS, APPEARS_ON);
    }

    /** Releases in the "popular" tab: a selection only, so just a stopgap. */
    static List<Map<String, Object>> popularReleases(String json) {
        return releases(json, POPULAR);
    }

    private static List<Map<String, Object>> releases(String json, String... moduleIds) {
        Map<String, Object> page = Json.parseObject(json);
        if (!isPage(page)) {
            return null;
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Place place : places(page, "")) {
            if (Arrays.asList(moduleIds).contains(place.moduleId)) {
                out.addAll(releasesIn(place.items));
            }
        }
        return out;
    }

    /** "View all" links of album and single lists that may be missing releases on the page. */
    static List<String> linksToMore(String json, String artistId) {
        Map<String, Object> page = Json.parseObject(json);
        List<Place> places = places(page, "");
        boolean partial = isTabbed(page) || places.isEmpty();
        Set<String> out = new LinkedHashSet<>();
        for (String moduleId : new String[]{ALBUMS, SINGLES}) {
            Place place = find(places, moduleId);
            String link = place == null ? "" : Json.str(place.owner, "viewAll", "");
            if (link.isEmpty() && partial) {
                link = viewAll(moduleId, artistId);
            }
            // How many releases a tab holds is up to TIDAL, so tabs are never taken as complete.
            if (!link.isEmpty() && (partial || releasesIn(place.items).size() >= ROW_LIMIT)) {
                out.add(link);
            }
        }
        return new ArrayList<>(out);
    }

    /** Releases of a "View all" answer, or null when it has an unknown shape. */
    static List<Map<String, Object>> releasesOfRow(String json) {
        List<Object> items = itemsOfRow(Json.parseObject(json));
        return items == null ? null : releasesIn(items);
    }

    static String text(Map<String, Object> release, String key) {
        return Json.str(data(release), key, "");
    }

    /** The artist's name, or "". */
    static String artistName(String json) {
        return Json.str(Json.obj(Json.obj(Json.parseObject(json), "item"), "data"), "name", "");
    }

    /** Popular tracks shown on the page. */
    static List<Map<String, Object>> topTracks(String json) {
        Map<String, Object> row = trackRow(Json.parseObject(json));
        return row == null ? new ArrayList<>() : tracksIn(Json.arr(row, "items"));
    }

    /** Address of the complete list of popular tracks, or null when the artist has none. */
    static String linkToTracks(String json, String artistId) {
        Map<String, Object> row = trackRow(Json.parseObject(json));
        if (row == null) {
            return null;
        }
        String link = Json.str(row, "viewAll", "");
        return link.isEmpty() ? viewAll(TRACKS, artistId) : link;
    }

    /** Tracks of a "View all" answer, or null when it has an unknown shape. */
    static List<Map<String, Object>> tracksOfRow(String json) {
        List<Object> items = Json.arr(Json.parseObject(json), "items");
        return items == null ? null : tracksIn(items);
    }

    static String albumIdOf(Map<String, Object> track) {
        return Json.str(Json.obj(data(track), "album"), "id", "");
    }

    /** Most popular first, and each recording once: singles and quality versions repeat the same song. */
    static List<Map<String, Object>> mostPopular(List<Map<String, Object>> tracks) {
        List<Map<String, Object>> sorted = new ArrayList<>(tracks);
        Collections.sort(sorted, (a, b) -> Double.compare(popularity(b), popularity(a)));
        Set<String> heard = new HashSet<>();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> track : sorted) {
            if (heard.add(recording(track))) {
                out.add(track);
            }
        }
        return out;
    }

    static String recording(Map<String, Object> track) {
        String isrc = text(track, "isrc");
        return isrc.isEmpty()
                ? ArtistAlbumMatcher.normalizeTitle(text(track, "title")) + "/" + text(track, "duration")
                : isrc;
    }

    // ---- Correcting ----

    /**
     * @param artistId the profile whose page this is
     * @param changes  receives a short description for the log
     * @return the corrected page, or null when this is not an artist page
     */
    public static String rewritePage(
            String json,
            String artistId,
            ArtistCorrection resolved,
            List<String> changes
    ) {
        List<Map<String, Object>> own = resolved.albums;
        Set<String> foreign = resolved.foreignIds;
        Map<String, Object> page = Json.parseObject(json);
        if (!isPage(page)) {
            return null;
        }
        List<Place> places = places(page, "");
        Set<List<Object>> emptied = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean tabbed = isTabbed(page);
        Set<String> ownIds = ids(own);
        for (Place place : places) {
            if (isReleaseRow(place.moduleId) || TABS.equals(place.moduleId)) {
                // The rest stays behind "View all", so the page remains as light as TIDAL's own.
                int most = Math.max(ROW_LIMIT, place.items.size());
                replaceReleases(place.items, combine(place.items, place.moduleId, resolved, most));
                changes.add(place.moduleId + " " + releasesIn(place.items).size());
            } else if (APPEARS_ON.equals(place.moduleId) && resolved.creditsKnown) {
                ArtistCredits.rewriteItems(place.items, APPEARS_ON, true, Math.max(MIN_ALBUMS, place.items.size()), resolved);
                changes.add(APPEARS_ON + " " + place.items.size());
                if (place.items.isEmpty()) {
                    emptied.add(place.items);
                }
            } else {
                // Live albums, compilations, "Appears on": only take out what is wrong.
                boolean removed = place.items.removeIf(o -> {
                    Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
                    return isRelease(item) && (foreign.contains(id(item))
                            || resolved.strict && !ownIds.contains(id(item))
                            || APPEARS_ON.equals(place.moduleId) && ownIds.contains(id(item)));
                });
                if (removed && place.items.isEmpty()) {
                    emptied.add(place.items);
                }
            }
        }
        if (resolved.creditsKnown) {
            List<Object> credits = entriesOnPage(page, ArtistCredits.CREDITS);
            if (credits != null) {
                ArtistCredits.rewriteItems(credits, ArtistCredits.CREDITS, true, Math.max(MIN_TRACKS, credits.size()), resolved);
                changes.add(ArtistCredits.CREDITS + " " + credits.size());
                if (credits.isEmpty()) {
                    emptied.add(credits);
                }
            }
            for (String moduleId : new String[]{ArtistCredits.CREDITS, APPEARS_ON}) {
                addRow(page, artistId, moduleId, resolved, changes);
            }
        }
        if (!emptied.isEmpty() && Json.arr(page, "items") != null) {
            Json.arr(page, "items").removeIf(o -> {
                List<Object> items = Json.arr(ArtistAlbumMatcher.asMap(o), "items");
                return items != null && emptied.contains(items);
            });
        }
        for (String moduleId : new String[]{ALBUMS, SINGLES}) {
            if (find(places, moduleId) == null && find(places, TABS) == null) {
                List<Map<String, Object>> missing =
                        combine(Collections.emptyList(), moduleId, resolved, ROW_LIMIT);
                if (missing.isEmpty()) {
                    continue;
                }
                if (tabbed) {
                    // The app loads this tab by itself, or the artist has none on TIDAL's page.
                    changes.add(moduleId + " not on the page");
                } else {
                    insertRow(page, artistId, moduleId, missing);
                    changes.add(moduleId + " " + missing.size() + " added");
                }
            }
        }
        rewriteTracks(page, resolved, changes);
        return Json.stringify(page);
    }

    private static void rewriteTracks(
            Map<String, Object> page,
            ArtistCorrection resolved,
            List<String> changes
    ) {
        Map<String, Object> row = trackRow(page);
        if (row != null) {
            List<Object> items = Json.arr(row, "items");
            List<Map<String, Object>> tracks = withoutForeign(tracksIn(items), resolved);
            tracks.addAll(resolved.tracks);
            tracks = mostPopular(tracks);
            // As many as TIDAL shows here; the rest stays behind "View all".
            tracks = tracks.subList(0, Math.min(tracks.size(), Math.max(items.size(), MIN_TRACKS)));
            changes.add(TRACKS + " " + tracks.size());
            items.removeIf(o -> isTrack(ArtistAlbumMatcher.asMap(o)));
            items.addAll(0, tracks);
        }

        List<Object> playable = Json.arr(
                Json.obj(Json.obj(page, "header"), "playableContent"), "items");
        if (playable != null && addToQueue(playable, true, resolved)) {
            changes.add("play button " + playable.size());
        }
    }

    /** Songs that {@link #addToQueue} puts in front of what TIDAL would play next. */
    static int songsAdded(ArtistCorrection resolved) {
        return resolved.shared ? 0 : resolved.otherTrackIds.size();
    }

    /**
     * Corrects the songs of the Play button.
     *
     * <p>The app plays the songs of the page first and then asks for more, starting at the number of
     * songs it has. On a normal profile the songs of the other profiles are added to the first part
     * and the later parts are TIDAL's own (see {@link #songsAdded}). On a shared profile TIDAL's own
     * list is full of other artists, so the first part holds everything there is to play.
     *
     * @return false when the list has an unknown shape; it is unchanged then
     */
    private static boolean addToQueue(List<Object> queue, boolean firstPart, ArtistCorrection resolved) {
        if (!firstPart) {
            if (resolved.shared) {
                queue.clear();
            }
            return true;
        }
        if (queue.isEmpty() || resolved.tracks.isEmpty()) {
            return true;
        }
        boolean wrapped = isTrack(ArtistAlbumMatcher.asMap(queue.get(0)));
        List<Map<String, Object>> tracks = new ArrayList<>();
        for (Object o : queue) {
            Map<String, Object> track = ArtistAlbumMatcher.asMap(o);
            if (!wrapped) {
                track = new LinkedHashMap<>();
                track.put("type", "TRACK");
                track.put("data", o);
            }
            if (!isTrack(track)) {
                return false;
            }
            tracks.add(track);
        }
        boolean ranked = true;
        for (int i = 1; i < tracks.size(); i++) {
            ranked &= popularity(tracks.get(i - 1)) >= popularity(tracks.get(i));
        }

        List<Map<String, Object>> others = new ArrayList<>();
        List<Map<String, Object>> rest = new ArrayList<>();
        for (Map<String, Object> track : resolved.tracks) {
            (resolved.otherTrackIds.contains(id(track)) ? others : rest).add(track);
        }
        // A short list is complete, so it can be put in order as a whole.
        boolean all = resolved.shared || ranked && !others.isEmpty() && rest.size() <= QUEUE_LIMIT;
        if (all) {
            others.addAll(rest);
        }
        tracks = withoutForeign(tracks, resolved);
        Set<String> queued = new HashSet<>();
        for (Map<String, Object> track : tracks) {
            queued.add(recording(track));
        }
        others.removeIf(track -> !queued.add(recording(track)));
        if (ranked) {
            tracks.addAll(others);
            tracks = mostPopular(tracks);
        } else {
            // Shuffled by TIDAL: spread the others evenly.
            Collections.shuffle(others);
            int total = tracks.size() + others.size();
            for (int i = 0; i < others.size(); i++) {
                tracks.add(Math.min(tracks.size(), (int) ((i + 0.5) * total / others.size())), others.get(i));
            }
        }
        queue.clear();
        for (Map<String, Object> track : tracks) {
            queue.add(wrapped ? track : data(track));
        }
        return true;
    }

    /** @return the corrected songs of the Play button, or null when the answer has an unknown shape */
    static String rewriteQueue(String json, boolean firstPart, ArtistCorrection resolved, List<String> changes) {
        Map<String, Object> row = Json.parseObject(json);
        List<Object> queue = Json.arr(row, "items");
        if (queue == null || !addToQueue(queue, firstPart, resolved)) {
            return null;
        }
        if (!firstPart && resolved.shared && row.containsKey("cursor")) {
            row.put("cursor", null);
        }
        changes.add("play button " + queue.size());
        return Json.stringify(row);
    }

    /** The entries of a "View all" answer, or null when it has an unknown shape. */
    static List<Object> entriesOf(Map<String, Object> row, String moduleId) {
        return isReleaseRow(moduleId) ? itemsOfRow(row) : row == null ? null : Json.arr(row, "items");
    }

    /**
     * Entries of a later part in TIDAL's order, with null for those that are wrong or have been shown already,
     * so that the place of the others stays known.
     */
    static List<Object> ownEntries(List<Object> items, String moduleId, ArtistCorrection resolved) {
        List<Object> right = new ArrayList<>(items);
        rewriteList(right, moduleId, false, resolved);
        Set<Object> stays = Collections.newSetFromMap(new IdentityHashMap<>());
        stays.addAll(right);
        List<Object> out = new ArrayList<>(items);
        out.replaceAll(item -> stays.contains(item) ? item : null);
        return out;
    }

    /**
     * Corrects the entries of a "View all" answer.
     *
     * @param items from {@link #entriesOf}
     * @param firstPart true to add everything that is known, whatever the size of a part is
     */
    static void rewriteList(List<Object> items, String moduleId, boolean firstPart, ArtistCorrection resolved) {
        if (ArtistCredits.isRow(moduleId)) {
            ArtistCredits.rewriteItems(items, moduleId, firstPart, Integer.MAX_VALUE, resolved);
        } else if (TRACKS.equals(moduleId)) {
            rewriteTracks(items, firstPart, resolved);
        } else {
            List<Map<String, Object>> list = combine(items, moduleId, resolved, Integer.MAX_VALUE);
            if (!firstPart) {
                // The first part already showed all known releases. The app cannot show an entry twice.
                Set<String> shown = ids(resolved.albums);
                list.removeIf(release -> shown.contains(id(release)));
            }
            replaceReleases(items, list);
        }
    }

    private static void rewriteTracks(List<Object> items, boolean firstPart, ArtistCorrection resolved) {
        List<Map<String, Object>> tracks = withoutForeign(tracksIn(items), resolved);
        if (firstPart) {
            tracks.addAll(resolved.tracks);
        } else {
            Set<String> shown = new HashSet<>();
            for (Map<String, Object> track : resolved.tracks) {
                shown.add(recording(track));
            }
            tracks.removeIf(track -> shown.contains(recording(track)));
        }
        tracks = mostPopular(tracks);
        items.removeIf(o -> isTrack(ArtistAlbumMatcher.asMap(o)));
        items.addAll(0, tracks);
    }

    private static List<Map<String, Object>> withoutForeign(
            List<Map<String, Object>> tracks,
            ArtistCorrection resolved
    ) {
        Set<String> ownAlbums = ids(resolved.albums);
        Set<String> ownTracks = ids(resolved.tracks);
        List<Map<String, Object>> out = new ArrayList<>(tracks);
        out.removeIf(track -> resolved.foreignIds.contains(albumIdOf(track))
                // On a shared profile, songs from unknown albums may be anybody's.
                || resolved.shared && !ownAlbums.contains(albumIdOf(track)) && !ownTracks.contains(id(track)));
        return out;
    }

    /** TIDAL's own entries of a list minus the wrong ones, plus the missing ones. */
    private static List<Map<String, Object>> combine(
            List<Object> items,
            String moduleId,
            ArtistCorrection resolved,
            int most
    ) {
        List<Map<String, Object>> own = resolved.albums;
        Set<String> ownIds = ids(own);
        Map<String, Map<String, Object>> out = new LinkedHashMap<>();
        for (Map<String, Object> release : releasesIn(items)) {
            if (resolved.strict ? ownIds.contains(id(release)) : !resolved.foreignIds.contains(id(release))) {
                out.put(id(release), release);
            }
        }
        boolean mixed = POPULAR.equals(moduleId) || TABS.equals(moduleId);
        for (Map<String, Object> release : own) {
            if (mixed || moduleId.equals(rowFor(release))) {
                out.putIfAbsent(id(release), release);
            }
        }
        List<Map<String, Object>> list = new ArrayList<>(out.values());
        // Newest first; the title keeps the quality versions of one album next to each other.
        Comparator<Map<String, Object>> order = (a, b) -> {
            int byDate = text(b, "releaseDate").compareTo(text(a, "releaseDate"));
            return byDate != 0 ? byDate : text(a, "title").compareTo(text(b, "title"));
        };
        if (POPULAR.equals(moduleId)) {
            Comparator<Map<String, Object>> byPopularity = (a, b) -> Double.compare(popularity(b), popularity(a));
            order = byPopularity.thenComparing(order);
        }
        Collections.sort(list, order);
        return list.size() > most ? new ArrayList<>(list.subList(0, most)) : list;
    }

    private static void insertRow(
            Map<String, Object> page,
            String artistId,
            String moduleId,
            List<Map<String, Object>> releases
    ) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("type", "HORIZONTAL_LIST");
        row.put("moduleId", moduleId);
        row.put("title", ALBUMS.equals(moduleId) ? "Albums" : "EP & Singles");
        row.put("icons", new ArrayList<>());
        row.put("showQuickPlay", Boolean.FALSE);
        row.put("viewAll", viewAll(moduleId, artistId));
        row.put("subtitle", null);
        row.put("items", new ArrayList<Object>(releases));

        // Same place as on other artist pages: after the top tracks, albums before singles.
        List<Object> rows = Json.arr(page, "items");
        String before = SINGLES.equals(moduleId) && indexOf(rows, ALBUMS) >= 0 ? ALBUMS : "ARTIST_TOP_TRACKS";
        rows.add(indexOf(rows, before) + 1, row);

        List<Object> sections = Json.arr(page, "sections");
        if (sections != null) {
            for (Object o : sections) {
                Map<String, Object> section = ArtistAlbumMatcher.asMap(o);
                List<Object> ids = Json.arr(section, "moduleIds");
                if (ids != null && "ALL".equals(Json.str(section, "type", "")) && !ids.contains(moduleId)) {
                    ids.add(ids.indexOf(before) + 1, moduleId);
                }
            }
        }
    }

    /** The entries of a row on the page itself, or null when there is no such row. */
    private static List<Object> entriesOnPage(Map<String, Object> page, String moduleId) {
        List<Object> rows = Json.arr(page, "items");
        int index = indexOf(rows, moduleId);
        return index < 0 ? null : Json.arr(ArtistAlbumMatcher.asMap(rows.get(index)), "items");
    }

    /**
     * A row of the page as it is, but without entries, to be used on another profile's page.
     *
     * @return null when the page has no such row
     */
    static Map<String, Object> emptyRow(String json, String moduleId) {
        List<Object> rows;
        try {
            rows = Json.arr(Json.parseObject(json), "items");
        } catch (RuntimeException malformed) {
            return null;
        }
        int index = rows == null ? -1 : indexOf(rows, moduleId);
        if (index < 0) {
            return null;
        }
        Map<String, Object> row = new LinkedHashMap<>(ArtistAlbumMatcher.asMap(rows.get(index)));
        row.put("items", new ArrayList<>());
        return row;
    }

    /** TIDAL leaves the row out when this profile has nothing for it. It is the last one, or almost. */
    private static void addRow(
            Map<String, Object> page,
            String artistId,
            String moduleId,
            ArtistCorrection resolved,
            List<String> changes
    ) {
        Map<String, Object> empty = resolved.emptyRows.get(moduleId);
        List<Object> rows = Json.arr(page, "items");
        if (empty == null || indexOf(rows, moduleId) >= 0) {
            return;
        }
        List<Object> entries = new ArrayList<>();
        ArtistCredits.rewriteItems(entries, moduleId, true, MIN_ALBUMS, resolved);
        if (entries.isEmpty()) {
            return;
        }
        Map<String, Object> row = new LinkedHashMap<>(empty);
        row.put("viewAll", viewAll(moduleId, artistId));
        row.computeIfPresent("contributorId", (key, id) -> id instanceof String ? artistId : (Object) Long.valueOf(artistId));
        row.put("items", entries);
        int next = indexOf(rows, APPEARS_ON);
        rows.add(next < 0 ? rows.size() : next, row);
        List<Object> sections = Json.arr(page, "sections");
        for (Object o : sections == null ? Collections.emptyList() : sections) {
            Map<String, Object> section = ArtistAlbumMatcher.asMap(o);
            List<Object> ids = Json.arr(section, "moduleIds");
            if (ids != null && "ALL".equals(Json.str(section, "type", "")) && !ids.contains(moduleId)) {
                ids.add(ids.contains(APPEARS_ON) ? ids.indexOf(APPEARS_ON) : ids.size(), moduleId);
            }
        }
        changes.add(moduleId + " " + entries.size() + " added");
    }

    private static int indexOf(List<Object> rows, String moduleId) {
        for (int i = 0; i < rows.size(); i++) {
            if (moduleId.equals(Json.str(ArtistAlbumMatcher.asMap(rows.get(i)), "moduleId", ""))) {
                return i;
            }
        }
        return -1;
    }

    /** Anything in the list that is not a release stays, after the releases. */
    private static void replaceReleases(List<Object> items, List<Map<String, Object>> releases) {
        items.removeIf(o -> isRelease(ArtistAlbumMatcher.asMap(o)));
        items.addAll(0, releases);
    }

    // ---- Finding lists of releases ----

    private static boolean isPage(Map<String, Object> page) {
        return Json.arr(page, "items") != null && Json.obj(page, "header") != null;
    }

    private static boolean isTabbed(Map<String, Object> page) {
        for (Place place : places(page, "")) {
            if (POPULAR.equals(place.moduleId) || TABS.equals(place.moduleId)
                    || isReleaseRow(place.moduleId) && !Json.arr(page, "items").contains(place.owner)) {
                return true;
            }
        }
        return mentions(page, TABS) || mentions(page, POPULAR);
    }

    private static boolean mentions(Object value, String constant) {
        if (value instanceof Map) {
            return mentions(new ArrayList<Object>(((Map<?, ?>) value).values()), constant);
        }
        if (value instanceof List) {
            for (Object o : (List<?>) value) {
                if (mentions(o, constant)) {
                    return true;
                }
            }
            return false;
        }
        return constant.equals(value);
    }

    private static List<Place> places(Map<String, Object> root, String moduleId) {
        List<Place> out = new ArrayList<>();
        collect(root, moduleId, out);
        return out;
    }

    private static void collect(Map<String, Object> map, String inherited, List<Place> out) {
        String own = moduleOf(map);
        String moduleId = own.isEmpty() ? inherited : own;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Map<String, Object> child = ArtistAlbumMatcher.asMap(entry.getValue());
            if (child != null) {
                collect(child, moduleId, out);
                continue;
            }
            List<Object> list = Json.arr(map, entry.getKey());
            if (list == null) {
                continue;
            }
            boolean emptyRow = list.isEmpty() && "items".equals(entry.getKey()) && isReleaseRow(own);
            if (emptyRow || !releasesIn(list).isEmpty()) {
                out.add(new Place(moduleId, map, list));
                continue;
            }
            for (Object o : list) {
                Map<String, Object> element = ArtistAlbumMatcher.asMap(o);
                if (element != null) {
                    collect(element, moduleId, out);
                }
            }
        }
    }

    /** What a part of the page is about, or "" when it does not say so itself. */
    private static String moduleOf(Map<String, Object> map) {
        String moduleId = Json.str(map, "moduleId", "");
        if (KNOWN.contains(moduleId) && !TABS.equals(moduleId)) {
            return moduleId;
        }
        Matcher link = VIEW_ALL.matcher(Json.str(map, "viewAll", ""));
        if (link.matches()) {
            return link.group(1);
        }
        for (Object value : map.values()) {
            if (value instanceof String && KNOWN.contains(value) && !TABS.equals(value)) {
                return (String) value;
            }
        }
        if (!moduleId.isEmpty()) {
            return moduleId;
        }
        String type = Json.str(map, "type", "");
        return CONSTANT.matcher(type).matches() ? type : "";
    }

    /** The list of a "View all" answer, or null. */
    private static List<Object> itemsOfRow(Map<String, Object> row) {
        if (row == null) {
            return null;
        }
        List<Place> places = places(row, "");
        return places.isEmpty() ? Json.arr(row, "items") : places.get(0).items;
    }

    private static Place find(List<Place> places, String moduleId) {
        for (Place place : places) {
            if (moduleId.equals(place.moduleId)) {
                return place;
            }
        }
        return null;
    }

    private static List<Map<String, Object>> releasesIn(List<Object> items) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object o : items) {
            Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
            if (isRelease(item)) {
                out.add(item);
            }
        }
        return out;
    }

    static boolean isRelease(Map<String, Object> item) {
        return "ALBUM".equals(Json.str(item, "type", "")) && !id(item).isEmpty();
    }

    static boolean isTrack(Map<String, Object> item) {
        return "TRACK".equals(Json.str(item, "type", "")) && !id(item).isEmpty() && !albumIdOf(item).isEmpty();
    }

    private static List<Map<String, Object>> tracksIn(List<Object> items) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object o : items) {
            Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
            if (isTrack(item)) {
                out.add(item);
            }
        }
        return out;
    }

    private static Map<String, Object> trackRow(Map<String, Object> page) {
        List<Object> rows = Json.arr(page, "items");
        int index = rows == null ? -1 : indexOf(rows, TRACKS);
        Map<String, Object> row = index < 0 ? null : ArtistAlbumMatcher.asMap(rows.get(index));
        return Json.arr(row, "items") == null ? null : row;
    }

    /** Lists that are corrected when the app asks for them. */
    static boolean isCorrectedRow(String moduleId) {
        return isReleaseRow(moduleId) || TRACKS.equals(moduleId) || ArtistPageUrl.PLAYABLE.equals(moduleId)
                || ArtistCredits.isRow(moduleId);
    }

    /** Lists that are completed with releases from the artist's other profiles. */
    static boolean isReleaseRow(String moduleId) {
        return ALBUMS.equals(moduleId) || SINGLES.equals(moduleId) || POPULAR.equals(moduleId);
    }

    static String viewAll(String moduleId, String artistId) {
        return "artist/" + moduleId + "/view-all?artistId=" + artistId;
    }

    private static String rowFor(Map<String, Object> release) {
        return "ALBUM".equals(text(release, "type").toUpperCase(Locale.ROOT)) ? ALBUMS : SINGLES;
    }

    private static Set<String> ids(List<Map<String, Object>> releases) {
        Set<String> out = new HashSet<>();
        for (Map<String, Object> release : releases) {
            out.add(id(release));
        }
        return out;
    }

    static double popularity(Map<String, Object> release) {
        try {
            return Double.parseDouble(text(release, "doublePopularity"));
        } catch (NumberFormatException missing) {
            return Json.intVal(data(release), "popularity", 0) / 100.0;
        }
    }

    static Map<String, Object> data(Map<String, Object> release) {
        return Json.obj(release, "data");
    }

    static String id(Map<String, Object> release) {
        return text(release, "id");
    }

    // ---- Outline for the log ----

    /**
     * Describes how an answer is built, without its content: field names, sizes, module IDs and
     * "View all" addresses, but no titles, names or numbers. Meant to be shared in bug reports.
     */
    static String outline(String json) {
        try {
            StringBuilder out = new StringBuilder();
            describe(Json.parseObject(json), out, 0);
            return out.toString();
        } catch (RuntimeException malformed) {
            return "not JSON, " + (json == null ? 0 : json.length()) + " characters";
        }
    }

    private static void describe(Object value, StringBuilder out, int depth) {
        Map<String, Object> map = ArtistAlbumMatcher.asMap(value);
        if (map == null || depth > 12) {
            out.append('?');
            return;
        }
        out.append('{');
        String gap = "";
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey().replaceAll("[0-9]{2,}", "N");
            out.append(gap).append(key);
            gap = " ";
            Object v = entry.getValue();
            if (v instanceof Map) {
                if ("data".equals(key) && !containsList(v)) {
                    describeEntry((Map<?, ?>) v, out);
                } else if ("item".equals(key) && depth == 0) {
                    out.append("{}");
                } else {
                    describe(v, out, depth + 1);
                }
            } else if (v instanceof List) {
                describeList((List<?>) v, out, depth);
            } else if (v instanceof String && isAddressOrConstant(key, (String) v)) {
                out.append('=').append(((String) v).replaceAll("[0-9]{2,}", "N"));
            }
        }
        out.append('}');
    }

    /** One release, track or artist: only say whether the fields needed here exist. */
    private static void describeEntry(Map<?, ?> entry, StringBuilder out) {
        for (String field : new String[]{"id", "title", "numberOfTracks", "upc", "album", "isrc"}) {
            if (entry.containsKey(field)) {
                out.append('+').append(field);
            }
        }
    }

    private static void describeList(List<?> list, StringBuilder out, int depth) {
        out.append('[').append(list.size()).append(']');
        for (Object o : list) {
            Map<String, Object> map = ArtistAlbumMatcher.asMap(o);
            if (map != null && map.containsKey("id") && !containsList(map)) {
                describeEntry(map, out);
                return;
            }
            if (map != null) {
                describe(map, out, depth + 1);
                if (map.get("data") instanceof Map) {
                    return; // Entries of one list look alike.
                }
            } else if (o instanceof String && CONSTANT.matcher((String) o).matches()) {
                out.append(' ').append(o);
            }
        }
    }

    /** True for data that wraps further lists, as opposed to a single release or track. */
    private static boolean containsList(Object data) {
        for (Object v : ((Map<?, ?>) data).values()) {
            if (v instanceof List && !((List<?>) v).isEmpty()) {
                Map<String, Object> first = ArtistAlbumMatcher.asMap(((List<?>) v).get(0));
                if (first != null && (first.containsKey("items") || first.containsKey("data"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isAddressOrConstant(String key, String value) {
        return "viewAll".equals(key) && VIEW_ALL.matcher(value).matches()
                || (key.equals("type") || key.toLowerCase(Locale.ROOT).endsWith("id") || key.toLowerCase(Locale.ROOT).contains("tab"))
                        && CONSTANT.matcher(value).matches();
    }
}
