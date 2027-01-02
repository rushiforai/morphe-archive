package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The lists of songs and albums on which an artist is credited, whoever they are by. TIDAL files these
 * under any profile of the artist's name.
 *
 * <p>There are two kinds of answers. The artist page and the lists behind it (API v2) have
 * <pre>
 * {"items":[{"type":"TRACK_CREDITS", "data":{track, "credits":[…]}}, …]}
 * </pre>
 * The older credits screen ({@code v1/pages/contributor?artistId=…}) has
 * <pre>
 * {"rows":[{"modules":[{"type":"ITEM_LIST_WITH_ROLES", "roleCategories":[…], "pagedList":PART}]}]}
 * PART = {"dataApiPath":"pages/data/…", "limit":50, "offset":0, "totalNumberOfItems":…,
 *         "items":[{"item":{track}, "type":"track", "roles":[…]}, …]}
 * </pre>
 * and later parts are just PART. Entries are only moved or left out, never rebuilt, so what comes from
 * another profile is taken from the same kind of answer about that profile. Pure Java.
 */
final class ArtistCredits {

    static final String CREDITS = "ARTIST_CREDITS";
    static final String APPEARS_ON = "ARTIST_APPEARS_ON";
    private static final String ENTRY = "TRACK_CREDITS";
    private static final String OLD_LIST = "ITEM_LIST_WITH_ROLES";
    private static final int PART = ArtistPageUrl.PART;
    /** Enough for 600 entries. The most popular ones come first. */
    static final int MOST_PARTS = 12;
    /** On a shared profile, as long as songs are missing that ought to be somewhere. */
    static final int DEEP_PARTS = 24;
    /** So much of a profile's own list is put in order together with what is added from others. */
    private static final int IN_ORDER = 300;
    /** TIDAL leaves out what is not available in the country, so a part can be a little short. */
    private static final int SHORT_PART = 30;
    private static final int PARTS_AT_ONCE = 3;
    private static final Pattern OLD_PAGE = Pattern.compile(
            "https://[a-z0-9.-]*\\.tidal\\.com/v1/pages/contributor\\?(?:.*&)?artistId=([0-9]{1,18})(?:&.*)?");
    private static final Pattern OLD_PART = Pattern.compile("https://[a-z0-9.-]*\\.tidal\\.com/v1/(pages/data/[^?]+\\?.*)");
    private static final Pattern ARTIST = Pattern.compile("[?&]artistId=([0-9]{1,18})(?=&|$)");
    /** Parameters that every call has. */
    private static final String COMMON = "(?:countryCode|locale|deviceType)=.*";
    private static final String PAGING = "(?:artistId|limit|offset)=.*";
    private static final Pattern OLD_OFFSET = Pattern.compile("([?&]offset=)([0-9]{1,9})(?=&|$)");

    private ArtistCredits() {
    }

    static boolean isRow(String moduleId) {
        return CREDITS.equals(moduleId) || APPEARS_ON.equals(moduleId);
    }

    static boolean isEntry(Map<String, Object> item) {
        return ENTRY.equals(Json.str(item, "type", "")) && !ArtistPage.id(item).isEmpty();
    }

    // ---- Reading a whole list ----

    /** One list of one profile, read as far as needed. */
    static final class Reader {
        private final String moduleId;
        private final String artistId;
        private final ArtistPageUrl url;
        private final Function<String, String> tidalGet;
        private final Consumer<List<String>> tidalPrepare;
        private final Map<String, Map<String, Object>> byId = new LinkedHashMap<>();
        private int parts;
        private boolean ended;
        private boolean readable;
        private double leastPopular = -1;
        /** Address of the older screen's first part, if that is what is being read. */
        private String old;
        private String oldPath = "";
        /** How an answer that could not be read is built, for the log. */
        String unknownLayout;

        Reader(String moduleId, String artistId, ArtistPageUrl url,
               Function<String, String> tidalGet, Consumer<List<String>> tidalPrepare) {
            this.moduleId = moduleId;
            this.artistId = artistId;
            this.url = url;
            this.tidalGet = tidalGet;
            this.tidalPrepare = tidalPrepare;
        }

        /** What has been read so far. Each entry has the track or album under "data". */
        Collection<Map<String, Object>> entries() {
            return byId.values();
        }

        boolean isReadable() {
            return readable;
        }

        /** Whether the list may go on after what has been read. */
        boolean hasMore() {
            return !ended;
        }

        int parts() {
            return parts;
        }

        /** Songs come by popularity, so nothing that is less popular than this can be on a later part. */
        void setLeastPopular(double popularity) {
            leastPopular = popularity;
        }

        /** @param wanted stops as soon as all of these IDs have been found; null to read on */
        Reader read(int most, Set<String> wanted) {
            while (!ended && parts < most && (wanted == null || !byId.keySet().containsAll(wanted))) {
                if (parts > 0 && (parts - 1) % PARTS_AT_ONCE == 0) {
                    List<String> next = new ArrayList<>();
                    for (int i = parts; i < Math.min(most, parts + PARTS_AT_ONCE); i++) {
                        next.add(address(i));
                    }
                    tidalPrepare.accept(next);
                }
                String json = tidalGet.apply(address(parts));
                List<Map<String, Object>> found = parse(json);
                if (found == null && parts == 0 && old == null && CREDITS.equals(moduleId)) {
                    unknownLayout = json == null ? null : ArtistPage.outline(json);
                    old = url.contributor(artistId);
                    continue;
                }
                parts++;
                if (found == null) {
                    ended = true;
                    unknownLayout = json == null ? unknownLayout : ArtistPage.outline(json);
                    break;
                }
                readable = true;
                int before = byId.size();
                for (Map<String, Object> entry : found) {
                    byId.putIfAbsent(ArtistPage.id(entry), entry);
                }
                ended = found.size() < SHORT_PART || byId.size() == before
                        || ArtistPage.popularity(found.get(found.size() - 1)) < leastPopular;
            }
            return this;
        }

        String address(int part) {
            if (old != null) {
                return part == 0 ? old : oldPart(old, oldPath, part * PART);
            }
            return url.partOf(ArtistPage.viewAll(moduleId, artistId), part * PART);
        }

        private List<Map<String, Object>> parse(String json) {
            try {
                if (old != null) {
                    OldPart part = OldPart.read(json);
                    if (part == null) {
                        return null;
                    }
                    oldPath = parts == 0 ? part.path : oldPath;
                    List<Map<String, Object>> out = new ArrayList<>();
                    for (Object o : part.items) {
                        Map<String, Object> entry = OldPart.view(o);
                        if (entry != null) {
                            out.add(entry);
                        }
                    }
                    return out;
                }
                List<Object> items = Json.arr(Json.parseObject(json), "items");
                if (items == null) {
                    return null;
                }
                List<Map<String, Object>> out = new ArrayList<>();
                for (Object o : items) {
                    Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
                    if (belongs(item)) {
                        out.add(item);
                    }
                }
                return out.isEmpty() && !items.isEmpty() ? null : out;
            } catch (RuntimeException malformed) {
                return null;
            }
        }

        private boolean belongs(Map<String, Object> item) {
            return CREDITS.equals(moduleId) ? isEntry(item)
                    : APPEARS_ON.equals(moduleId) ? ArtistPage.isRelease(item) : ArtistPage.isTrack(item);
        }
    }

    // ---- Correcting the lists of API v2 ----

    /** The same for the few entries on the artist page and for whole lists. */
    static void rewriteItems(
            List<Object> items, String moduleId, boolean firstPart, int most, ArtistCorrection resolved) {
        boolean songs = CREDITS.equals(moduleId);
        List<Map<String, Object>> known = songs ? resolved.credits : resolved.appearsOn;
        List<Map<String, Object>> own = new ArrayList<>();
        List<Object> others = new ArrayList<>();
        for (Object o : items) {
            Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
            if (songs ? isEntry(item) : ArtistPage.isRelease(item)) {
                own.add(item);
            } else {
                others.add(o);
            }
        }
        List<Map<String, Object>> list = combine(own, known, firstPart, resolved, !songs);
        items.clear();
        items.addAll(list.size() > most ? list.subList(0, most) : list);
        items.addAll(others);
    }

    /**
     * TIDAL's entries without the wrong ones, plus the missing ones.
     *
     * @param known what was found out; on a mixed profile that is all there is to show
     */
    private static List<Map<String, Object>> combine(
            List<Map<String, Object>> own,
            List<Map<String, Object>> known,
            boolean firstPart,
            ArtistCorrection resolved,
            boolean albums
    ) {
        Set<String> knownIds = new HashSet<>();
        for (Map<String, Object> entry : known) {
            knownIds.add(ArtistPage.id(entry));
        }
        Set<String> ownAlbums = new HashSet<>();
        for (Map<String, Object> release : resolved.albums) {
            ownAlbums.add(ArtistPage.id(release));
        }
        boolean ordered = true;
        for (int i = 1; i < own.size(); i++) {
            ordered &= order(own.get(i - 1), own.get(i), albums) <= 0;
        }
        List<Map<String, Object>> out = new ArrayList<>();
        if (!resolved.strict) {
            for (Map<String, Object> entry : own) {
                String id = ArtistPage.id(entry);
                String album = albums ? id : ArtistPage.albumIdOf(entry);
                // Known ones are on the first part already, and the app cannot show an entry twice.
                if (!knownIds.contains(id) && !resolved.foreignIds.contains(album)
                        && !(albums && ownAlbums.contains(id))) {
                    out.add(entry);
                }
            }
        }
        if (!firstPart) {
            return out;
        }
        if (!albums && !resolved.creditRanks.isEmpty()) {
            return inOrder(out, known, resolved.creditRanks);
        }
        out.addAll(known);
        if (ordered) {
            Collections.sort(out, (a, b) -> order(a, b, albums));
        }
        return out;
    }

    /** The same order on the page and on every screen behind it, whichever kind of answer that one uses. */
    private static List<Map<String, Object>> inOrder(
            List<Map<String, Object>> own, List<Map<String, Object>> known, Map<String, Integer> ranks) {
        Map<Map<String, Object>, Integer> rankOf = new IdentityHashMap<>();
        int last = -1;
        for (Map<String, Object> entry : own) {
            // What is new since the check stays behind the song that TIDAL has in front of it.
            last = ranks.getOrDefault(ArtistPage.id(entry), last);
            rankOf.put(entry, last);
        }
        for (Map<String, Object> entry : known) {
            rankOf.put(entry, ranks.getOrDefault(ArtistPage.id(entry), Integer.MAX_VALUE));
        }
        List<Map<String, Object>> out = new ArrayList<>(own);
        out.addAll(known);
        Collections.sort(out, (a, b) -> Integer.compare(rankOf.get(a), rankOf.get(b)));
        return out;
    }

    /** Songs: most popular first. Albums: newest first. */
    static int order(Map<String, Object> a, Map<String, Object> b, boolean albums) {
        return albums ? ArtistPage.text(b, "releaseDate").compareTo(ArtistPage.text(a, "releaseDate"))
                : Double.compare(ArtistPage.popularity(b), ArtistPage.popularity(a));
    }

    // ---- The older credits screen ----

    /** One part of the older kind of list. */
    private static final class OldPart {
        final Map<String, Object> root;
        /** What surrounds the first part, or null for a later one. */
        final Map<String, Object> module;
        final Map<String, Object> list;
        final List<Object> items;
        final String path;
        final int total;

        private OldPart(Map<String, Object> root, Map<String, Object> module, Map<String, Object> list) {
            this.root = root;
            this.module = module;
            this.list = list;
            items = Json.arr(list, "items");
            path = Json.str(list, "dataApiPath", "");
            total = Json.intVal(list, "totalNumberOfItems", 0);
        }

        /** @return null when this is something else */
        static OldPart read(String json) {
            Map<String, Object> root = json == null ? null : Json.parseObject(json);
            List<Object> rows = Json.arr(root, "rows");
            OldPart part = null;
            if (rows == null) {
                part = new OldPart(root, null, root);
            } else {
                for (Object row : rows) {
                    List<Object> modules = Json.arr(ArtistAlbumMatcher.asMap(row), "modules");
                    for (Object o : modules == null ? Collections.emptyList() : modules) {
                        Map<String, Object> module = ArtistAlbumMatcher.asMap(o);
                        if (OLD_LIST.equals(Json.str(module, "type", ""))) {
                            part = new OldPart(root, module, Json.obj(module, "pagedList"));
                        }
                    }
                }
            }
            return part == null || part.items == null || !part.list.containsKey("totalNumberOfItems") ? null : part;
        }

        static OldPart readOrNull(String json) {
            try {
                return read(json);
            } catch (RuntimeException malformed) {
                return null;
            }
        }

        /** An entry with its track where the newer ones have it, or null for a video. */
        static Map<String, Object> view(Object entry) {
            Map<String, Object> map = ArtistAlbumMatcher.asMap(entry);
            Map<String, Object> track = Json.obj(map, "item");
            if (track == null || !"track".equalsIgnoreCase(Json.str(map, "type", "track"))
                    || Json.str(track, "id", "").isEmpty()) {
                return null;
            }
            Map<String, Object> view = new HashMap<>();
            view.put("type", "track");
            view.put("data", track);
            view.put("entry", entry);
            return view;
        }
    }

    /** Whose credits an address asks for, or null when it is about something else. */
    static String oldPageOf(String address) {
        Matcher page = OLD_PAGE.matcher(address);
        return page.matches() ? page.group(1) : null;
    }

    /** For example "pages/data/9f…?artistId=7", or null when an address is about something else. */
    static String oldPartOf(String address) {
        Matcher part = OLD_PART.matcher(address);
        return part.matches() ? listOf(part.group(1)) : null;
    }

    /** The path may be the same for every artist. */
    private static String listOf(String pathAndQuery) {
        Matcher artist = ARTIST.matcher(pathAndQuery);
        return pathAndQuery.split("\\?", 2)[0] + (artist.find() ? "?artistId=" + artist.group(1) : "");
    }

    /** The list behind a screen, as {@link #oldPartOf} has it, or null. */
    static String oldListOf(String pageJson) {
        OldPart page = OldPart.readOrNull(pageJson);
        return page == null || page.module == null ? null : listOf(page.path);
    }

    /** What else a later part's address asks for, such as another order or only some roles: "&a=…&b=…", or "". */
    static String choiceOf(String address) {
        StringBuilder out = new StringBuilder();
        for (String pair : address.substring(address.indexOf('?') + 1).split("&")) {
            if (!pair.isEmpty() && !pair.matches(PAGING) && !pair.matches(COMMON)) {
                out.append('&').append(pair);
            }
        }
        return out.toString();
    }

    static int offsetOf(String address) {
        Matcher offset = OLD_OFFSET.matcher(address);
        return offset.find() ? Integer.parseInt(offset.group(2)) : 0;
    }

    static String withOffset(String address, int offset) {
        return OLD_OFFSET.matcher(address).replaceFirst("$1" + offset);
    }

    /** The same screen of another profile. */
    static String forArtist(String address, String artistId) {
        return address.replaceFirst("([?&]artistId=)[0-9]+", "$1" + artistId);
    }

    /** A later part, with the country and language of the first one's address. */
    private static String oldPart(String firstAddress, String path, int offset) {
        StringBuilder out = new StringBuilder(firstAddress.substring(0, firstAddress.indexOf("/v1/") + 4)).append(path);
        for (String pair : firstAddress.substring(firstAddress.indexOf('?') + 1).split("&")) {
            if (!pair.isEmpty() && !pair.matches(PAGING)) {
                out.append(out.indexOf("?") < 0 ? '?' : '&').append(pair);
            }
        }
        return out.append(out.indexOf("?") < 0 ? '?' : '&')
                .append("limit=").append(PART).append("&offset=").append(offset).toString();
    }

    /** The corrected list behind the older screen. */
    static final class OldList {
        /** See {@link #oldPartOf}. */
        String path;
        /** The address of a later part. */
        String partAddress;
        final List<Object> items = new ArrayList<>();
        /** The first part the way TIDAL has it. */
        List<Object> original;
        /** Where TIDAL's own list goes on after these, or -1 when these are all. */
        int tidalStart;
        /** How many entries TIDAL's own list has. */
        int total;
        /** "3 Fyge (Reworks)" for what comes from other profiles, for the log. */
        final List<String> others = new ArrayList<>();
        private OldPart page;

        /** The screen with the first part of the list. */
        String firstPart(List<Object> part, int total) {
            page.items.clear();
            page.items.addAll(part);
            page.list.put("totalNumberOfItems", total);
            return Json.stringify(page.root);
        }

        /** The size of the parts in which TIDAL sends the list. */
        int partSize() {
            return Math.max(1, Json.intVal(page.list, "limit", PART));
        }
    }

    /**
     * Corrects the older credits screen. Missing entries are fetched from the same screen of the other
     * profiles, which is why this one takes a moment.
     *
     * @param choice another order or only some roles, see {@link #choiceOf}
     * @return null when the answer has an unknown shape
     */
    static OldList readOldList(
            String address,
            String json,
            String choice,
            String artistId,
            ArtistCorrection resolved,
            Function<String, String> tidalGet,
            Consumer<List<String>> tidalPrepare
    ) {
        OldPart page = OldPart.read(json);
        if (page == null || page.module == null) {
            return null;
        }
        OldPart list = page;
        if (!choice.isEmpty()) {
            OldPart chosen = OldPart.read(tidalGet.apply(oldPart(address + choice, page.path, 0)));
            if (chosen == null || chosen.module != null) {
                return null;
            }
            // The app may name the usual order as well.
            list = idsOf(chosen.items).equals(idsOf(page.items)) ? page : chosen;
        }
        boolean usual = list == page;
        String chosen = usual ? "" : choice;
        OldList result = new OldList();
        result.page = page;
        result.path = listOf(page.path);
        result.partAddress = oldPart(address + chosen, page.path, PART);
        result.total = Math.max(list.total, list.items.size());
        result.original = new ArrayList<>(list.items);

        List<String> addresses = new ArrayList<>();
        for (String profile : resolved.creditIds.keySet()) {
            if (!profile.equals(artistId)) {
                addresses.add(forArtist(address, profile));
            }
        }
        // Enough of TIDAL's own list to put it in order together with what is added.
        int own = resolved.strict ? 0 : Math.min(list.total, IN_ORDER);
        for (int from = PART; from < own; from += PART) {
            addresses.add(oldPart(address + chosen, page.path, from));
        }
        tidalPrepare.accept(addresses);
        List<Object> all = new ArrayList<>(list.items);
        int read = PART;
        while (read < own) {
            OldPart more = OldPart.read(tidalGet.apply(oldPart(address + chosen, page.path, read)));
            if (more == null) {
                break;
            }
            all.addAll(more.items);
            read += PART;
        }
        result.tidalStart = resolved.strict || read >= list.total ? -1 : read;

        List<Map<String, Object>> entries = new ArrayList<>();
        List<Object> rest = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Object o : all) {
            Map<String, Object> entry = OldPart.view(o);
            if (entry != null) {
                if (seen.add(ArtistPage.id(entry))) {
                    entries.add(entry);
                }
            } else if (!resolved.strict) {
                rest.add(o);
            }
        }
        List<Map<String, Object>> known = new ArrayList<>();
        List<List<Map<String, Object>>> samples = new ArrayList<>();
        samples.add(entries);
        Set<Object> fromOthers = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Object> roles = Json.arr(page.module, "roleCategories");
        for (Map.Entry<String, Set<String>> source : resolved.creditIds.entrySet()) {
            String theirs = forArtist(address, source.getKey());
            boolean here = source.getKey().equals(artistId);
            int before = known.size();
            collect(theirs, here ? json : tidalGet.apply(theirs), chosen, source.getValue(), known, roles, tidalGet, tidalPrepare);
            samples.add(new ArrayList<>(known.subList(before, known.size())));
            if (!here) {
                fromOthers.addAll(known.subList(before, known.size()));
            }
        }
        for (Map<String, Object> entry : usual ? combine(entries, known, true, resolved, false)
                : asChosen(combine(entries, known, false, resolved, false), known, samples, resolved.creditRanks)) {
            result.items.add(entry.get("entry"));
            if (fromOthers.contains(entry)) {
                result.others.add(result.items.size() + " " + ArtistPage.text(entry, "title"));
            }
        }
        result.items.addAll(rest);
        return result;
    }

    static List<String> idsOf(List<Object> items) {
        List<String> out = new ArrayList<>();
        for (Object item : items) {
            out.add(idOf(item));
        }
        return out;
    }

    /**
     * A version tag for a corrected screen. The app keeps its copy as long as the tag stays the same, and
     * says with the next call which one it has. So the tag names the songs on it.
     */
    static String tagOf(String json, List<Object> firstPart) {
        StringBuilder out = new StringBuilder("\"mt").append(Integer.toHexString(json.hashCode()));
        for (String id : idsOf(firstPart)) {
            out.append('.').append(id.matches("[0-9]{1,18}") ? Long.toString(Long.parseLong(id), 36) : "");
        }
        return out.append('"').toString();
    }

    /** The songs on the copy that has this tag, or null when it is not one of ours. */
    static List<String> idsInTag(String tag) {
        if (tag == null || !tag.matches("(?:W/)?\"mt[0-9a-f]+(?:\\.[0-9a-z]{0,13})+\"")) {
            return null;
        }
        List<String> out = new ArrayList<>();
        for (String id : tag.substring(tag.indexOf('.') + 1, tag.length() - 1).split("\\.", -1)) {
            out.add(id.isEmpty() ? "" : String.valueOf(Long.parseLong(id, 36)));
        }
        return out;
    }

    /**
     * Finds out which first part of the credits the app shows.
     *
     * @param texts     what is on the screen
     * @param corrected the first part the way it was put together
     * @param original  the same the way TIDAL has it
     * @return true for TIDAL's, false for the corrected one, null when both would look like this
     */
    static Boolean showsOriginal(List<String> texts, List<Object> corrected, List<Object> original) {
        Set<String> ours = titlesOf(corrected);
        Set<String> tidals = titlesOf(original);
        Set<String> both = new HashSet<>(ours);
        both.retainAll(tidals);
        int found = 0;
        for (String text : texts) {
            // The version may follow in brackets.
            String title = text.trim().toLowerCase(Locale.ROOT);
            while (!title.isEmpty() && !ours.contains(title) && !tidals.contains(title)) {
                int bracket = Math.max(title.lastIndexOf(" ("), title.lastIndexOf(" ["));
                title = bracket < 0 ? "" : title.substring(0, bracket);
            }
            if (!title.isEmpty() && !both.contains(title)) {
                found += ours.contains(title) ? 1 : -1;
            }
        }
        return found == 0 ? null : (Boolean) (found < 0);
    }

    private static Set<String> titlesOf(List<Object> items) {
        Set<String> out = new HashSet<>();
        for (Object item : items) {
            Map<String, Object> entry = OldPart.view(item);
            if (entry != null) {
                out.add(ArtistPage.text(entry, "title").trim().toLowerCase(Locale.ROOT));
            }
        }
        out.remove("");
        return out;
    }

    /** The song of an entry on the older screen, or what else it is. */
    static String idOf(Object item) {
        Map<String, Object> entry = OldPart.view(item);
        return entry == null ? String.valueOf(item) : ArtistPage.id(entry);
    }

    /**
     * Puts what was found elsewhere to its place in a list with another order. Which one that is shows in
     * the lists that TIDAL sent, so it does not matter how the app asks for it.
     */
    private static List<Map<String, Object>> asChosen(
            List<Map<String, Object>> own,
            List<Map<String, Object>> known,
            List<List<Map<String, Object>>> samples,
            Map<String, Integer> ranks
    ) {
        List<Comparator<Map<String, Object>>> orders = new ArrayList<>();
        orders.add(Comparator.comparingInt(entry -> ranks.getOrDefault(ArtistPage.id(entry), Integer.MAX_VALUE)));
        orders.add(Comparator.comparingDouble(entry -> -ArtistPage.popularity(entry)));
        orders.add(Comparator.comparing(entry -> ArtistPage.text(entry, "title").toLowerCase(Locale.ROOT)));
        orders.add(Comparator.comparing(entry -> firstArtist(entry).toLowerCase(Locale.ROOT)));
        orders.add(Comparator.comparing(entry -> releasedOn(entry)));
        Comparator<Map<String, Object>> best = null;
        int most = 0;
        for (Comparator<Map<String, Object>> order : orders) {
            for (Comparator<Map<String, Object>> either : Arrays.asList(order, order.reversed())) {
                // A few songs may be out of place, because TIDAL compares them in another way.
                int fitting = 0;
                for (List<Map<String, Object>> sample : samples) {
                    for (int i = 1; i < sample.size(); i++) {
                        int compared = either.compare(sample.get(i - 1), sample.get(i));
                        fitting += compared < 0 ? 1 : compared > 0 ? -5 : 0;
                    }
                }
                if (fitting > most) {
                    most = fitting;
                    best = either;
                }
            }
        }
        List<Map<String, Object>> others = new ArrayList<>(known);
        List<Map<String, Object>> out = new ArrayList<>();
        int next = 0;
        if (best != null) {
            Collections.sort(others, best);
            for (Map<String, Object> entry : own) {
                while (next < others.size() && best.compare(others.get(next), entry) < 0) {
                    out.add(others.get(next++));
                }
                out.add(entry);
            }
        } else {
            out.addAll(own);
        }
        out.addAll(others.subList(next, others.size()));
        return out;
    }

    private static String firstArtist(Map<String, Object> entry) {
        List<Object> artists = Json.arr(ArtistPage.data(entry), "artists");
        return artists == null || artists.isEmpty() ? "" : Json.str(ArtistAlbumMatcher.asMap(artists.get(0)), "name", "");
    }

    private static String releasedOn(Map<String, Object> entry) {
        String date = Json.str(Json.obj(ArtistPage.data(entry), "album"), "releaseDate", "");
        return date.isEmpty() ? ArtistPage.text(entry, "streamStartDate") : date;
    }

    /** Finds the wanted entries of one profile. */
    private static void collect(
            String address,
            String firstPart,
            String choice,
            Set<String> ids,
            List<Map<String, Object>> known,
            List<Object> roles,
            Function<String, String> tidalGet,
            Consumer<List<String>> tidalPrepare
    ) {
        OldPart page = OldPart.readOrNull(firstPart);
        if (page == null) {
            return;
        }
        addRoles(roles, page.module);
        String chosen = address + choice;
        OldPart first = choice.isEmpty() ? page : OldPart.readOrNull(tidalGet.apply(oldPart(chosen, page.path, 0)));
        Set<String> wanted = new HashSet<>(ids);
        OldPart part = first;
        for (int i = 1; part != null; i++) {
            for (Object o : part.items) {
                Map<String, Object> entry = OldPart.view(o);
                if (entry != null && wanted.remove(ArtistPage.id(entry))) {
                    known.add(entry);
                }
            }
            if (wanted.isEmpty() || i == DEEP_PARTS || i * PART >= first.total || page.path.isEmpty()) {
                return;
            }
            if ((i - 1) % PARTS_AT_ONCE == 0) {
                List<String> next = new ArrayList<>();
                for (int n = i; n < Math.min(DEEP_PARTS, i + PARTS_AT_ONCE) && n * PART < first.total; n++) {
                    next.add(oldPart(chosen, page.path, n * PART));
                }
                tidalPrepare.accept(next);
            }
            part = OldPart.readOrNull(tidalGet.apply(oldPart(chosen, page.path, i * PART)));
        }
    }

    /** The screen lets the user filter by role, so it has to offer the roles of all entries. */
    private static void addRoles(List<Object> roles, Map<String, Object> module) {
        List<Object> theirs = Json.arr(module, "roleCategories");
        if (roles == null || theirs == null || roles == theirs) {
            return;
        }
        Set<String> ids = new LinkedHashSet<>();
        for (Object role : roles) {
            ids.add(Json.str(ArtistAlbumMatcher.asMap(role), "id", ""));
        }
        for (Object role : theirs) {
            if (ids.add(Json.str(ArtistAlbumMatcher.asMap(role), "id", ""))) {
                roles.add(role);
            }
        }
    }

    /**
     * A later part out of the corrected list.
     *
     * @param json any part of TIDAL's own list, for what surrounds the entries
     */
    static String oldPartWith(String json, List<Object> items, int offset, int total) {
        OldPart part = OldPart.read(json);
        if (part == null || part.module != null) {
            return null;
        }
        part.items.clear();
        part.items.addAll(items);
        part.list.put("offset", offset);
        part.list.put("totalNumberOfItems", total);
        return Json.stringify(part.root);
    }

    static int totalOf(String json) {
        OldPart part = OldPart.read(json);
        return part == null ? 0 : part.total;
    }

    /**
     * A part of TIDAL's own list that comes after what was put in order.
     *
     * @return its entries, with null for those that are wrong or have been shown already; or null when the
     *         answer has an unknown shape
     */
    static List<Object> ownEntries(String json, ArtistCorrection resolved) {
        OldPart part = OldPart.read(json);
        if (part == null || part.module != null) {
            return null;
        }
        Set<String> known = new HashSet<>();
        for (Set<String> ids : resolved.creditIds.values()) {
            known.addAll(ids);
        }
        List<Object> out = new ArrayList<>();
        for (Object o : part.items) {
            Map<String, Object> entry = OldPart.view(o);
            out.add(resolved.strict || entry != null && (known.contains(ArtistPage.id(entry))
                    || resolved.foreignIds.contains(ArtistPage.albumIdOf(entry))) ? null : o);
        }
        return out;
    }

    /** The first screen that a later part belongs to, or null when the address does not say whose it is. */
    static String oldPageFor(String partAddress) {
        Matcher artist = ARTIST.matcher(partAddress);
        if (oldPartOf(partAddress) == null || !artist.find()) {
            return null;
        }
        StringBuilder out = new StringBuilder(partAddress.substring(0, partAddress.indexOf("/v1/") + 4))
                .append("pages/contributor?artistId=").append(artist.group(1));
        for (String pair : partAddress.substring(partAddress.indexOf('?') + 1).split("&")) {
            if (pair.matches(COMMON)) {
                out.append('&').append(pair);
            }
        }
        return out.toString();
    }
}
