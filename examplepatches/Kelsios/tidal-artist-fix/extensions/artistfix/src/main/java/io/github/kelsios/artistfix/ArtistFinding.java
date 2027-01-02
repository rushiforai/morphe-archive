package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What {@link ArtistFinder} found out about one TIDAL profile. Stored as JSON. */
public final class ArtistFinding {

    /** Key of the group of releases that nobody could be named for. */
    public static final String UNCLEAR = "?";

    /** Key of the group of releases that probably belong to somebody else, whoever that is. */
    public static final String UNLIKELY = "!";

    static boolean isUnknown(String key) {
        return UNCLEAR.equals(key) || UNLIKELY.equals(key);
    }

    /** The releases of one real artist on the profile. */
    public static final class Group {
        /** Apple's artist ID, {@link #UNCLEAR} or {@link #UNLIKELY}. */
        public final String key;
        public final String genre;
        /** Whether these releases stay on the page. */
        public boolean shown;
        /** Most popular first. */
        public final List<Map<String, Object>> releases = new ArrayList<>();
        /** True for an artist who has no release here and is only known from another profile of this name. */
        public boolean elsewhere;
        /** Some releases from that other profile, to recognise the artist by. */
        public final List<Map<String, Object>> examples = new ArrayList<>();

        Group(String key, String genre) {
            this.key = key;
            this.genre = genre;
        }
    }

    public final String artistId;
    public final String name;
    final long atMs;
    /** False when something could not be looked up, so another try is worthwhile soon. */
    boolean complete = true;
    /** True when no artist clearly owns the profile, so only the user can say which one is meant. */
    public boolean mixed;
    /** True when the user's own library showed which one that is. */
    public boolean fromLibrary;
    public final List<Group> groups = new ArrayList<>();
    /** Releases of the shown artist from other profiles. */
    final List<Map<String, Object>> added = new ArrayList<>();
    /** Popular tracks of this profile, by anyone. */
    final List<Map<String, Object>> tracks = new ArrayList<>();
    /** Those of {@link #tracks} that are proven to be the shown artist's, for example as a guest. */
    final Set<String> ownSongs = new HashSet<>();
    /** Single releases that the user turned on or off, whoever they seem to be by. */
    public final Set<String> shownReleases = new LinkedHashSet<>();
    public final Set<String> hiddenReleases = new LinkedHashSet<>();
    /** Popular tracks from {@link #added}, and guest songs from the same profiles. */
    final List<Map<String, Object>> addedTracks = new ArrayList<>();
    /**
     * Songs on which the artist is credited, with the profile that lists them: all that are known to be
     * the shown artist's on a mixed profile, and otherwise those that only other profiles have.
     */
    final List<Map<String, Object>> credits = new ArrayList<>();
    /** The same as track IDs. Also filled when the entries themselves have the older form. */
    final Map<String, Set<String>> creditIds = new LinkedHashMap<>();
    /** IDs of all songs that the credits have to show, the profile's own ones included, in this order. */
    final Set<String> creditOrder = new LinkedHashSet<>();
    /** Albums by others with the artist on them, chosen the same way. */
    final List<Map<String, Object>> appearsOn = new ArrayList<>();
    /** Songs on shared profiles that may be somebody else's, for the user to look through. See {@link #leaveOut}. */
    final List<Map<String, Object>> leftOut = new ArrayList<>();
    /** Single songs that the user added or removed, as track IDs. */
    final Set<String> shownSongs = new LinkedHashSet<>();
    final Set<String> hiddenSongs = new LinkedHashSet<>();
    /** Releases on other profiles of this name that may be somebody else's, for the user to choose from. */
    final List<Map<String, Object>> releasesLeftOut = new ArrayList<>();
    /** Nothing at all is on this profile. */
    boolean empty;
    /** Other profiles of this name on which there is nothing at all. */
    final Set<String> emptyProfiles = new LinkedHashSet<>();
    /** Other profiles that have nothing but the shown artist's music. */
    final Set<String> aliases = new LinkedHashSet<>();
    /** Other profiles that have some of it, but also something else. */
    final Set<String> related = new LinkedHashSet<>();
    /** Whether the credits could be read. */
    boolean creditsKnown;
    /** Rows that TIDAL's page does not have, taken from another profile's page, without entries. */
    final Map<String, Map<String, Object>> emptyRows = new LinkedHashMap<>();
    /** A release of the last days is among them that Apple does not have yet, so it may not be clear whose it is. */
    boolean unsettled;
    /** For the next check. Stored on its own, because no page needs it. */
    ArtistMemory memory;
    /** What happened, for the log. */
    final List<String> notes = new ArrayList<>();
    /** How a credits list is built that could not be read, for the log. */
    String unknownLayout;

    ArtistFinding(String artistId, String name, long atMs) {
        this.artistId = artistId;
        this.name = name;
        this.atMs = atMs;
    }

    public int hidden() {
        int n = 0;
        for (Group group : groups) {
            for (Map<String, Object> release : group.releases) {
                n += isShown(group, release) ? 0 : 1;
            }
        }
        return n;
    }

    public int added() {
        int n = 0;
        for (Map<String, Object> release : added) {
            n += hiddenReleases.contains(ArtistPage.id(release)) ? 0 : 1;
        }
        return n;
    }

    /** Releases on TIDAL's own page that are the shown artist's. */
    int own() {
        int n = 0;
        for (Group group : groups) {
            for (Map<String, Object> release : group.releases) {
                n += isShown(group, release) ? 1 : 0;
            }
        }
        return n;
    }

    /** Songs that only the credits of other profiles have. */
    public int addedSongs() {
        int n = 0;
        for (String profile : creditIds.keySet()) {
            n += profile.equals(artistId) ? 0 : credits(profile);
        }
        return n;
    }

    /** Remembers just enough of a song to find it again. */
    void leaveOut(Map<String, Object> track, String by, String profile) {
        Map<String, Object> song = new LinkedHashMap<>();
        song.put("id", ArtistPage.id(track));
        song.put("title", ArtistPage.text(track, "title"));
        song.put("by", by);
        song.put("profile", profile);
        leftOut.add(song);
    }

    /** How many credits come from this profile's list. */
    int credits(String profile) {
        Set<String> ids = creditIds.get(profile);
        return ids == null ? 0 : ids.size();
    }

    /** Releases from other profiles. */
    public List<Map<String, Object>> addedReleases() {
        return added;
    }

    private boolean isShown(Group group, Map<String, Object> release) {
        String id = ArtistPage.id(release);
        return shownReleases.contains(id) || group.shown && !hiddenReleases.contains(id);
    }

    /** True when none of the shown artists has a release on this profile itself. */
    boolean isOnlySongs() {
        for (Group group : groups) {
            if (group.shown && !group.elsewhere) {
                return false;
            }
        }
        return !groups.isEmpty();
    }

    /** Apple's IDs of the artists on the page, or an empty set when that is not settled. */
    Set<String> artists() {
        Set<String> out = new LinkedHashSet<>();
        for (Group group : groups) {
            if (group.shown && !isUnknown(group.key)) {
                out.add(group.key);
            }
        }
        return out;
    }

    /** Applies the user's choice. Additions belong to the old choice, so they have to be found again. */
    void choose(ArtistFinder.Choice choice) {
        boolean same = true;
        for (Group group : groups) {
            boolean show = choice.shown.contains(group.key);
            same &= group.shown == show;
            group.shown = show;
        }
        fromLibrary = false;
        // What was only there because the user had added it goes at once.
        Set<String> dropped = new HashSet<>(shownReleases);
        dropped.addAll(shownSongs);
        dropped.removeAll(choice.shownReleases);
        dropped.removeAll(choice.shownSongs);
        for (Map<String, Object> release : added) {
            if (dropped.contains(ArtistPage.id(release))) {
                releasesLeftOut.add(release);
            }
        }
        added.removeIf(release -> dropped.contains(ArtistPage.id(release)));
        credits.removeIf(track -> dropped.contains(ArtistPage.id(track)));
        for (Set<String> ids : creditIds.values()) {
            ids.removeAll(dropped);
        }
        shownSongs.clear();
        shownSongs.addAll(choice.shownSongs);
        hiddenSongs.clear();
        hiddenSongs.addAll(choice.hiddenSongs);
        shownReleases.clear();
        shownReleases.addAll(choice.shownReleases);
        hiddenReleases.clear();
        hiddenReleases.addAll(choice.hiddenReleases);
        if (!same) {
            added.clear();
            addedTracks.clear();
            ownSongs.clear();
            credits.clear();
            creditIds.clear();
            creditOrder.clear();
            leftOut.clear();
            releasesLeftOut.clear();
            aliases.clear();
            related.clear();
            appearsOn.clear();
            creditsKnown = false;
            for (Group group : groups) {
                if (group.shown) {
                    added.addAll(group.examples);
                }
            }
        }
    }

    /** What the page has to show, or null when it can stay as it is. */
    ArtistCorrection resolve() {
        if (hidden() == 0 && added.isEmpty() && addedTracks.isEmpty() && creditIds.isEmpty() && appearsOn.isEmpty()
                && shownSongs.isEmpty() && shownReleases.isEmpty()) {
            return null;
        }
        List<Map<String, Object>> own = new ArrayList<>();
        Set<String> ownIds = new HashSet<>();
        Set<String> foreign = new LinkedHashSet<>();
        for (Group group : groups) {
            for (Map<String, Object> release : group.releases) {
                if (isShown(group, release)) {
                    own.add(release);
                    ownIds.add(ArtistPage.id(release));
                } else {
                    foreign.add(ArtistPage.id(release));
                }
            }
        }
        for (Map<String, Object> release : added) {
            if (!hiddenReleases.contains(ArtistPage.id(release))) {
                own.add(release);
            }
        }
        for (Map<String, Object> release : releasesLeftOut) {
            if (shownReleases.contains(ArtistPage.id(release))) {
                own.add(release);
            }
        }

        List<Map<String, Object>> songs = new ArrayList<>();
        Set<String> recordings = new HashSet<>();
        for (Map<String, Object> track : tracks) {
            String album = ArtistPage.albumIdOf(track);
            // Compilations and guest appearances are not on the profile's own list. On a mixed
            // profile they may be anybody's unless Apple lists them for the artist.
            if (!hiddenSongs.contains(ArtistPage.id(track)) && (ownIds.contains(album) || !foreign.contains(album)
                    && (!mixed || ownSongs.contains(ArtistPage.id(track))))) {
                songs.add(track);
                recordings.add(ArtistPage.recording(track));
            }
        }
        Set<String> others = new HashSet<>();
        for (Map<String, Object> track : addedTracks) {
            if (!hiddenReleases.contains(ArtistPage.albumIdOf(track)) && !hiddenSongs.contains(ArtistPage.id(track))
                    && recordings.add(ArtistPage.recording(track))) {
                songs.add(track);
                others.add(ArtistPage.id(track));
            }
        }
        List<Map<String, Object>> shownCredits = new ArrayList<>(credits);
        Set<String> hiddenCredits = new HashSet<>(hiddenSongs);
        for (Map<String, Object> track : credits) {
            if (hiddenReleases.contains(ArtistPage.albumIdOf(track))) {
                hiddenCredits.add(ArtistPage.id(track));
            }
        }
        shownCredits.removeIf(track -> hiddenCredits.contains(ArtistPage.id(track)));
        Map<String, Set<String>> shownIds = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> profile : creditIds.entrySet()) {
            Set<String> ids = new LinkedHashSet<>(profile.getValue());
            ids.removeAll(hiddenCredits);
            shownIds.put(profile.getKey(), ids);
        }
        Map<String, Integer> ranks = new HashMap<>();
        for (String id : creditOrder) {
            ranks.put(id, ranks.size());
        }
        // The older credits screen can show a song that was just added at once. The rest follows with the next check.
        for (Map<String, Object> song : leftOut) {
            String id = Json.str(song, "id", "");
            if (shownSongs.contains(id)) {
                shownIds.computeIfAbsent(Json.str(song, "profile", ""), profile -> new LinkedHashSet<>()).add(id);
                ranks.put(id, ranks.size());
            }
        }
        List<Map<String, Object>> guestAlbums = new ArrayList<>(appearsOn);
        guestAlbums.removeIf(album -> hiddenReleases.contains(ArtistPage.id(album)));
        return new ArtistCorrection(own, foreign, ArtistPage.mostPopular(songs), others,
                !foreign.isEmpty(), mixed, shownCredits, shownIds, ranks, guestAlbums, creditsKnown, emptyRows, complete, atMs);
    }

    // ---- Storage ----

    String toJson() {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("id", artistId);
        root.put("name", name);
        root.put("at", atMs);
        root.put("complete", complete);
        root.put("mixed", mixed);
        root.put("fromLibrary", fromLibrary);
        List<Object> list = new ArrayList<>();
        for (Group group : groups) {
            Map<String, Object> g = new LinkedHashMap<>();
            g.put("key", group.key);
            g.put("genre", group.genre);
            g.put("shown", group.shown);
            g.put("releases", group.releases);
            if (group.elsewhere) {
                g.put("examples", group.examples);
            }
            list.add(g);
        }
        root.put("groups", list);
        root.put("added", added);
        root.put("tracks", tracks);
        root.put("addedTracks", addedTracks);
        root.put("ownSongs", ownSongs);
        root.put("credits", credits);
        root.put("creditIds", creditIds);
        root.put("creditOrder", creditOrder);
        root.put("leftOut", leftOut);
        root.put("releasesLeftOut", releasesLeftOut);
        root.put("empty", empty);
        root.put("emptyProfiles", emptyProfiles);
        root.put("appearsOn", appearsOn);
        root.put("creditsKnown", creditsKnown);
        root.put("emptyRows", emptyRows);
        root.put("shownReleases", shownReleases);
        root.put("aliases", aliases);
        root.put("related", related);
        root.put("shownSongs", shownSongs);
        root.put("hiddenSongs", hiddenSongs);
        root.put("hiddenReleases", hiddenReleases);
        return Json.stringify(root);
    }

    /** @throws RuntimeException when the text is damaged */
    static ArtistFinding fromJson(String json) {
        Map<String, Object> root = Json.parseObject(json);
        ArtistFinding f = new ArtistFinding(
                Json.str(root, "id", ""), Json.str(root, "name", ""), Json.longVal(root, "at", 0L));
        f.complete = Json.boolVal(root, "complete", false);
        f.mixed = Json.boolVal(root, "mixed", false);
        f.fromLibrary = Json.boolVal(root, "fromLibrary", false);
        for (Object o : Json.arr(root, "groups")) {
            Map<String, Object> g = ArtistAlbumMatcher.asMap(o);
            Group group = new Group(Json.str(g, "key", ""), Json.str(g, "genre", ""));
            group.shown = Json.boolVal(g, "shown", true);
            readInto(group.releases, g, "releases");
            group.elsewhere = Json.arr(g, "examples") != null;
            if (group.elsewhere) {
                readInto(group.examples, g, "examples");
            }
            f.groups.add(group);
        }
        readInto(f.added, root, "added");
        readInto(f.tracks, root, "tracks");
        readInto(f.addedTracks, root, "addedTracks");
        // Missing in files written by older versions.
        f.ownSongs.addAll(ArtistBook.strings(root, "ownSongs", true));
        f.creditsKnown = Json.boolVal(root, "creditsKnown", false);
        if (f.creditsKnown) {
            readInto(f.credits, root, "credits");
            readInto(f.appearsOn, root, "appearsOn");
            Map<String, Object> ids = Json.obj(root, "creditIds");
            for (String profile : ids.keySet()) {
                f.creditIds.put(profile, ArtistBook.strings(ids, profile, true));
            }
            f.creditOrder.addAll(ArtistBook.strings(root, "creditOrder", true));
            Map<String, Object> rows = Json.obj(root, "emptyRows");
            for (String moduleId : rows.keySet()) {
                f.emptyRows.put(moduleId, Json.obj(rows, moduleId));
            }
        }
        List<Object> leftOut = Json.arr(root, "leftOut");
        for (Object song : leftOut == null ? Collections.emptyList() : leftOut) {
            f.leftOut.add(ArtistAlbumMatcher.asMap(song));
        }
        if (Json.arr(root, "releasesLeftOut") != null) {
            readInto(f.releasesLeftOut, root, "releasesLeftOut");
        }
        f.empty = Json.boolVal(root, "empty", false);
        f.emptyProfiles.addAll(ArtistBook.strings(root, "emptyProfiles", true));
        f.aliases.addAll(ArtistBook.strings(root, "aliases", true));
        f.related.addAll(ArtistBook.strings(root, "related", true));
        f.shownSongs.addAll(ArtistBook.strings(root, "shownSongs", true));
        f.hiddenSongs.addAll(ArtistBook.strings(root, "hiddenSongs", true));
        f.shownReleases.addAll(ArtistBook.strings(root, "shownReleases", true));
        f.hiddenReleases.addAll(ArtistBook.strings(root, "hiddenReleases", true));
        return f;
    }

    private static void readInto(List<Map<String, Object>> target, Map<String, Object> from, String key) {
        for (Object o : Json.arr(from, key)) {
            Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
            if (ArtistPage.id(item).isEmpty()) {
                throw new IllegalArgumentException("Damaged entry");
            }
            target.add(item);
        }
    }
}
