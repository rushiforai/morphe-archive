package io.github.kelsios.artistfix;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Remembers what was found out about every artist, and what the user chose.
 *
 * <p>Built for page loads: one small index in memory says whether a page needs any correction at
 * all, and only those that do have a file of their own. Pure Java.
 */
public final class ArtistBook {

    public enum State {
        /** Nothing to correct. */
        FINE,
        /** Has a correction. */
        CORRECTED,
        /** Several artists, and the user has not chosen yet. */
        MIXED
    }

    public static final class Entry {
        public final String artistId;
        public final String name;
        public final State state;
        public final int hidden;
        public final int added;
        /** Songs that only the credits of other profiles have. */
        public final int songs;
        /** The most popular release on the page, to tell artists of the same name apart. */
        public final String top;
        /** Several artists were found, so there is something to choose even if nothing is hidden. */
        final boolean choosable;
        /** Apple's IDs of the artists on the page. Empty while that is not settled. */
        final Set<String> artists;
        /** The user chose the artist, or has music by the artist in the library. */
        final boolean certain;
        /** All releases on the page come from other profiles. */
        final boolean onlySongs;
        /** How many releases on TIDAL's own page are the artist's. */
        final int own;
        /** There is nothing at all on this profile. */
        final boolean empty;
        /** Other profiles of this name of which that is known. */
        final Set<String> emptyProfiles;
        /** Other profiles that have nothing but this artist's music, and those that also have something else. */
        final Set<String> aliases;
        final Set<String> related;
        /** When the artist was checked. */
        final long atMs;
        /** When TIDAL was last asked for anything new, which includes a check. */
        final long lookedMs;
        /** There is something new that has not been checked yet. */
        final boolean news;
        /** One of the newest releases may still turn out to be somebody else's. */
        final boolean unsettled;
        final boolean complete;
        /** Another profile has turned out to be the same artist's, and what it has is not included yet. */
        final boolean behind;
        /** What the user chose, or null. */
        final ArtistFinder.Choice choice;
        /** The name in the form it is compared in. */
        final String key;

        private Entry(ArtistFinding f, State state, ArtistFinder.Choice choice) {
            artistId = f.artistId;
            name = f.name;
            this.state = state;
            hidden = f.hidden();
            added = f.added();
            songs = f.addedSongs();
            top = topOf(f);
            choosable = f.groups.size() > 1;
            artists = state == State.MIXED ? Collections.<String>emptySet() : f.artists();
            certain = choice != null || f.fromLibrary;
            onlySongs = f.isOnlySongs();
            own = f.own();
            empty = f.empty;
            emptyProfiles = new LinkedHashSet<>(f.emptyProfiles);
            aliases = state == State.MIXED ? Collections.<String>emptySet() : new LinkedHashSet<>(f.aliases);
            related = new LinkedHashSet<>(f.related);
            atMs = f.atMs;
            lookedMs = f.atMs;
            news = false;
            unsettled = f.unsettled;
            complete = f.complete;
            behind = false;
            this.choice = choice;
            key = new ArtistName(name).key();
        }

        private Entry(Entry e, long atMs, boolean complete, boolean behind) {
            this(e, atMs, complete, behind, e.lookedMs, e.news);
        }

        private Entry(Entry e, long atMs, boolean complete, boolean behind, long lookedMs, boolean news) {
            this.lookedMs = lookedMs;
            this.news = news;
            unsettled = e.unsettled;
            artistId = e.artistId;
            name = e.name;
            state = e.state;
            hidden = e.hidden;
            added = e.added;
            songs = e.songs;
            top = e.top;
            choosable = e.choosable;
            artists = e.artists;
            certain = e.certain;
            onlySongs = e.onlySongs;
            own = e.own;
            empty = e.empty;
            emptyProfiles = e.emptyProfiles;
            aliases = e.aliases;
            related = e.related;
            this.atMs = atMs;
            this.complete = complete;
            this.behind = behind;
            choice = e.choice;
            key = e.key;
        }

        private Entry(Map<String, Object> m) {
            artistId = Json.str(m, "id", "");
            name = Json.str(m, "name", "");
            state = State.valueOf(Json.str(m, "state", ""));
            hidden = Json.intVal(m, "hidden", 0);
            added = Json.intVal(m, "added", 0);
            songs = Json.intVal(m, "songs", 0);
            top = Json.str(m, "top", "");
            choosable = Json.boolVal(m, "choosable", false);
            artists = strings(m, "artists", true);
            certain = Json.boolVal(m, "certain", false);
            onlySongs = Json.boolVal(m, "onlySongs", false);
            // Older versions did not count. Where nothing had to be corrected, everything is the artist's.
            own = Json.intVal(m, "own", state == State.FINE && !artists.isEmpty() ? 1000 : 0);
            empty = Json.boolVal(m, "empty", false);
            emptyProfiles = strings(m, "emptyProfiles", true);
            aliases = strings(m, "aliases", true);
            related = strings(m, "related", true);
            atMs = Json.longVal(m, "at", 0L);
            lookedMs = Json.longVal(m, "looked", atMs);
            news = Json.boolVal(m, "news", false);
            unsettled = Json.boolVal(m, "unsettled", false);
            complete = Json.boolVal(m, "complete", false);
            behind = Json.boolVal(m, "behind", false);
            Set<String> shown = strings(m, "choice", false);
            choice = shown == null ? null : new ArtistFinder.Choice(shown, strings(m, "rejected", false),
                    strings(m, "shownReleases", true), strings(m, "hiddenReleases", true),
                    strings(m, "shownSongs", true), strings(m, "hiddenSongs", true));
            key = new ArtistName(name).key();
        }

        /** What stays when the results are deleted: whose page it is, and what the user chose. */
        private Entry(Entry e) {
            artistId = e.artistId;
            name = e.name;
            state = State.FINE;
            hidden = 0;
            added = 0;
            songs = 0;
            top = "";
            choosable = false;
            artists = e.artists;
            certain = e.certain;
            onlySongs = e.onlySongs;
            own = e.own;
            empty = e.empty;
            emptyProfiles = e.emptyProfiles;
            aliases = e.aliases;
            related = e.related;
            atMs = 0L;
            lookedMs = 0L;
            news = false;
            unsettled = false;
            complete = false;
            behind = e.behind;
            choice = e.choice;
            key = e.key;
        }

        /** An artist that was chosen on another device and has not been looked at on this one. */
        private Entry(ArtistChoices.Kept kept) {
            artistId = kept.artistId;
            name = kept.name;
            state = State.FINE;
            hidden = 0;
            added = 0;
            songs = 0;
            top = "";
            choosable = false;
            artists = kept.artists;
            certain = true;
            onlySongs = false;
            own = 0;
            empty = false;
            emptyProfiles = Collections.emptySet();
            aliases = Collections.emptySet();
            related = Collections.emptySet();
            atMs = 0L;
            lookedMs = 0L;
            news = false;
            unsettled = false;
            complete = false;
            behind = false;
            choice = kept.choice;
            key = new ArtistName(name).key();
        }

        private Map<String, Object> toJson() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", artistId);
            m.put("name", name);
            m.put("state", state.name());
            m.put("hidden", hidden);
            m.put("added", added);
            m.put("songs", songs);
            m.put("top", top);
            m.put("choosable", choosable);
            m.put("artists", artists);
            m.put("certain", certain);
            m.put("onlySongs", onlySongs);
            m.put("own", own);
            m.put("empty", empty);
            m.put("emptyProfiles", emptyProfiles);
            m.put("aliases", aliases);
            m.put("related", related);
            m.put("at", atMs);
            m.put("looked", lookedMs);
            m.put("news", news);
            m.put("unsettled", unsettled);
            m.put("complete", complete);
            m.put("behind", behind);
            if (choice != null) {
                m.put("choice", choice.shown);
                if (choice.hidden != null) {
                    m.put("rejected", choice.hidden);
                }
                m.put("shownReleases", choice.shownReleases);
                m.put("hiddenReleases", choice.hiddenReleases);
                m.put("shownSongs", choice.shownSongs);
                m.put("hiddenSongs", choice.hiddenSongs);
            }
            return m;
        }

        private static String topOf(ArtistFinding f) {
            Map<String, Object> best = null;
            for (ArtistFinding.Group group : f.groups) {
                for (Map<String, Object> release : group.shown ? group.releases : Collections.<Map<String, Object>>emptyList()) {
                    best = best == null || ArtistPage.popularity(release) > ArtistPage.popularity(best) ? release : best;
                }
            }
            for (Map<String, Object> release : f.addedReleases()) {
                best = best == null || ArtistPage.popularity(release) > ArtistPage.popularity(best) ? release : best;
            }
            return best == null ? "" : ArtistPage.text(best, "title");
        }

        /** True when both profiles are known to show the same artist. */
        boolean isSameArtist(Entry other) {
            return key.equals(other.key) && !Collections.disjoint(artists, other.artists);
        }
    }

    private static final class Glance {
        final ArtistGlance seen;
        final long atMs;

        Glance(ArtistGlance seen, long atMs) {
            this.seen = seen;
            this.atMs = atMs;
        }
    }

    /** Another profile of the same name, for which it is settled whose it is. */
    static final class Namesake {
        final String profileId;
        /** Apple's IDs. Never empty. */
        final Set<String> artists;
        /** The user follows, saved or chose this artist. */
        final boolean certain;
        /** The artist has no release of their own there. */
        final boolean onlySongs;

        Namesake(String profileId, Set<String> artists, boolean certain, boolean onlySongs) {
            this.profileId = profileId;
            this.artists = artists;
            this.certain = certain;
            this.onlySongs = onlySongs;
        }
    }

    /** With more artists than this, "show everyone" was chosen, which does not say who is who. */
    private static final int MOST_ARTISTS = 3;

    private static final long HOUR = 60L * 60_000L;
    /** Gaps mostly come from a bad connection, which is soon over. */
    private static final long RETRY_MS = HOUR / 4L;
    /** New releases are noticed long before, see {@link #isTimeToLook}. This is for whatever else has changed. */
    private static final long CORRECTED_MS = 14L * 24L * HOUR;
    private static final long FINE_MS = 30L * 24L * HOUR;
    /** Once a day until it is clear whose the newest releases are. */
    private static final long UNSETTLED_MS = 20L * HOUR;
    private static final long RETRY_AHEAD_MS = 6L * HOUR;
    private static final long FORGET_MS = 120L * 24L * HOUR;
    private static final String ZIPPED = ".gz";
    private static final int PAGES_IN_MEMORY = 24;
    private static final int MOST_GLANCES = 400;
    private static final int VERSION = 1;
    /** Goes up when {@link ArtistFinder} decides differently. */
    private static final int METHOD = 10;
    /** Since then, only pages on which something is hidden are decided about differently. */
    private static final int SAME_WITHOUT_STRAYS = 8;

    private final File dir;
    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Map<String, ArtistCorrection> pages = Collections.synchronizedMap(
            new LinkedHashMap<String, ArtistCorrection>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, ArtistCorrection> eldest) {
                    return size() > PAGES_IN_MEMORY;
                }
            });
    private volatile boolean loaded;
    /** What a quick look has shown about profiles that have not been checked. The oldest ones go first. */
    private final Map<String, Glance> glances = Collections.synchronizedMap(
            new LinkedHashMap<String, Glance>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Glance> eldest) {
                    return size() > MOST_GLANCES;
                }
            });

    /** @param dir private storage */
    public ArtistBook(File dir) {
        this.dir = dir;
    }

    /** Null when nothing is known about the artist yet. */
    public Entry entry(String artistId) {
        load();
        return entries.get(artistId);
    }

    /** What the page has to show, or null when it can stay as it is. */
    ArtistCorrection page(String artistId) {
        Entry entry = entry(artistId);
        if (entry == null || entry.state != State.CORRECTED) {
            return null;
        }
        ArtistCorrection page = pages.get(artistId);
        if (page == null) {
            ArtistFinding finding = finding(artistId);
            page = finding == null ? null : finding.resolve();
            if (page != null) {
                pages.put(artistId, page);
            }
        }
        return page;
    }

    /** The details for the picker, or null. */
    public ArtistFinding finding(String artistId) {
        for (File file : new File[]{fileOf(artistId), oldFileOf(artistId)}) {
            try {
                return ArtistFinding.fromJson(read(file));
            } catch (IOException | RuntimeException missingOrDamaged) {
                // Try the other one.
            }
        }
        return null;
    }

    /** True when it is time to (re)check an artist that is being opened. */
    boolean isDue(String artistId, long nowMs) {
        return isOlderThan(artistId, nowMs, RETRY_MS);
    }

    /** The same for an artist that is not open. */
    boolean isDueAhead(String artistId, long nowMs) {
        return isOlderThan(artistId, nowMs, RETRY_AHEAD_MS);
    }

    /**
     * True when nobody has looked at an artist yet, or something is known to be missing. That is worth
     * mobile data, unlike looking again at a page that is finished.
     */
    boolean isUnfinished(String artistId) {
        Entry entry = entry(artistId);
        return entry == null || !entry.complete || entry.behind || entry.news;
    }

    private boolean isOlderThan(String artistId, long nowMs, long retryMs) {
        Entry entry = entry(artistId);
        return entry == null || age(nowMs, entry.atMs) >= (!entry.complete ? retryMs : freshMs(entry));
    }

    private static long freshMs(Entry entry) {
        return entry.unsettled ? UNSETTLED_MS : entry.state == State.CORRECTED ? CORRECTED_MS : FINE_MS;
    }

    /** Whether to ask TIDAL if there is anything new for an artist whose result is still good otherwise. */
    boolean isTimeToLook(String artistId, long nowMs, long everyMs) {
        Entry entry = entry(artistId);
        return entry != null && age(nowMs, Math.max(entry.atMs, entry.lookedMs)) >= everyMs;
    }

    /**
     * To be told after such a look.
     *
     * @param news true to have the artist checked as soon as possible
     */
    synchronized void looked(String artistId, boolean news, long nowMs) {
        Entry entry = entry(artistId);
        if (entry != null) {
            entries.put(artistId, new Entry(entry, news ? 0L : entry.atMs, entry.complete, entry.behind, nowMs, news || entry.news));
            save();
        }
    }

    /** What the last check left behind for the next one, or null. */
    ArtistMemory memory(String artistId) {
        try {
            return ArtistMemory.fromJson(read(memoryOf(artistId)));
        } catch (IOException | RuntimeException missingOrDamaged) {
            return null;
        }
    }

    void remember(String artistId, ArtistMemory memory) {
        write(memoryOf(artistId), memory.toJson());
    }

    /** From now on everything is looked up again. */
    synchronized void forgetMemories() {
        load();
        for (Entry e : entries.values()) {
            memoryOf(e.artistId).delete();
        }
    }

    static long age(long nowMs, long thenMs) {
        // A clock that was moved back must not freeze a result forever.
        return nowMs >= thenMs ? nowMs - thenMs : Long.MAX_VALUE;
    }

    /**
     * Stores a new result.
     *
     * @return true when the page looks different from now on, or the user has to choose
     */
    synchronized boolean put(ArtistFinding finding) {
        Entry before = entry(finding.artistId);
        ArtistFinder.Choice choice = before == null ? null : before.choice;
        if (before != null && before.complete && !finding.complete
                && (before.atMs == 0L || age(finding.atMs, before.atMs) < 2L * FINE_MS)) {
            // A result with gaps must not replace a good one. Ask again later.
            if (before.atMs != 0L) {
                entries.put(before.artistId, new Entry(before, finding.atMs - freshMs(before) + RETRY_MS, true, before.behind));
                save();
            }
            return false;
        }
        store(finding, choice);
        Entry after = entries.get(finding.artistId);
        return after.state != (before == null ? State.FINE : before.state)
                || before != null && (after.hidden != before.hidden || after.added != before.added
                || after.songs != before.songs
                // A page without a clear owner only shows what is known to be the artist's.
                || finding.mixed && after.own != before.own);
    }

    /**
     * Applies the user's choice at once. Releases from other profiles follow with the next check.
     *
     * @param shownReleases  single releases to show although their artist is turned off
     * @param hiddenReleases single releases to hide although their artist is turned on
     * @param shownSongs     single songs by others to add, and to leave out, whatever was found out about them
     */
    public synchronized boolean choose(
            String artistId, Set<String> shownKeys, Set<String> shownReleases, Set<String> hiddenReleases,
            Set<String> shownSongs, Set<String> hiddenSongs) {
        ArtistFinding finding = finding(artistId);
        if (finding == null) {
            return false;
        }
        Set<String> hiddenKeys = new LinkedHashSet<>();
        for (ArtistFinding.Group group : finding.groups) {
            if (!shownKeys.contains(group.key)) {
                hiddenKeys.add(group.key);
            }
        }
        ArtistFinder.Choice choice = new ArtistFinder.Choice(new LinkedHashSet<>(shownKeys), hiddenKeys,
                new LinkedHashSet<>(shownReleases), new LinkedHashSet<>(hiddenReleases),
                new LinkedHashSet<>(shownSongs), new LinkedHashSet<>(hiddenSongs));
        finding.choose(choice);
        finding.complete = false;
        store(finding, choice);
        // Due right away.
        entries.put(artistId, new Entry(entries.get(artistId), 0L, false, false));
        save();
        return true;
    }

    /** Everything the user chose, by name. */
    synchronized List<ArtistChoices.Kept> choices() {
        load();
        List<ArtistChoices.Kept> out = new ArrayList<>();
        for (Entry e : entries.values()) {
            if (e.choice != null) {
                out.add(new ArtistChoices.Kept(e.artistId, e.name, e.artists, e.choice));
            }
        }
        Collections.sort(out, (a, b) -> !a.name.equalsIgnoreCase(b.name)
                ? a.name.compareToIgnoreCase(b.name) : a.artistId.compareTo(b.artistId));
        return out;
    }

    /**
     * Takes over choices from a file. They replace those for the same artists, and all others stay. Pages
     * that are known change at once. Everything is completed when the artists are checked, which is due now.
     *
     * @return the artists for whom something is different now
     */
    synchronized List<String> adopt(List<ArtistChoices.Kept> choices) {
        load();
        List<String> out = new ArrayList<>();
        for (ArtistChoices.Kept kept : choices) {
            Entry before = entries.get(kept.artistId);
            if (before != null && kept.choice.isSameAs(before.choice)) {
                continue;
            }
            ArtistFinding finding = before == null ? null : finding(kept.artistId);
            if (finding == null) {
                entries.put(kept.artistId, new Entry(kept));
                pages.remove(kept.artistId);
            } else {
                finding.choose(kept.choice);
                finding.complete = false;
                store(finding, kept.choice);
                entries.put(kept.artistId, new Entry(entries.get(kept.artistId), 0L, false, false));
            }
            out.add(kept.artistId);
        }
        if (!out.isEmpty()) {
            save();
        }
        return out;
    }

    private void store(ArtistFinding finding, ArtistFinder.Choice choice) {
        ArtistCorrection page = finding.resolve();
        State state = finding.mixed && choice == null && !finding.fromLibrary
                ? State.MIXED : page != null ? State.CORRECTED : State.FINE;
        Entry before = entries.get(finding.artistId);
        Entry after = new Entry(finding, state, choice);
        entries.put(finding.artistId, after);
        if (!after.artists.equals(before == null ? Collections.emptySet() : before.artists)) {
            tellNamesakes(after);
        }
        pages.remove(finding.artistId);
        if (state == State.CORRECTED) {
            pages.put(finding.artistId, page);
        }
        if (finding.groups.size() > 1 || page != null) {
            write(fileOf(finding.artistId), finding.toJson());
        } else {
            fileOf(finding.artistId).delete();
        }
        oldFileOf(finding.artistId).delete();
        save();
    }

    /** What was just settled may answer the question on other profiles of this name, or complete them. */
    private void tellNamesakes(Entry settled) {
        if (settled.artists.isEmpty()) {
            return;
        }
        for (Entry e : new ArrayList<>(entries.values())) {
            if (e != settled && e.key.equals(settled.key) && (e.state == State.MIXED || e.isSameArtist(settled))) {
                boolean included = e.related.contains(settled.artistId) || e.aliases.contains(settled.artistId);
                entries.put(e.artistId, new Entry(e, 0L, e.complete, e.behind || !included));
            }
        }
    }

    /** @param followed TIDAL's IDs of the artists the user follows */
    List<Namesake> namesakes(String artistId, ArtistName name, Collection<String> followed) {
        load();
        List<Namesake> out = new ArrayList<>();
        for (Entry e : entries.values()) {
            if (!e.artistId.equals(artistId) && e.key.equals(name.key())
                    && !e.artists.isEmpty() && e.artists.size() <= MOST_ARTISTS) {
                out.add(new Namesake(e.artistId, e.artists, e.certain || followed.contains(e.artistId), e.onlySongs));
            }
        }
        // Certain ones first, then in a fixed order.
        Collections.sort(out, (a, b) -> a.certain != b.certain ? (a.certain ? -1 : 1) : a.profileId.compareTo(b.profileId));
        return out;
    }

    /**
     * Finds profiles that show the same artist, and those that show nothing.
     *
     * @param listed   names by TIDAL artist IDs, in the order they are listed
     * @param followed TIDAL's IDs of the artists the user follows
     * @return for every profile that is not needed, the one that stands for it
     */
    Map<String, String> duplicates(Map<String, String> listed, Collection<String> followed) {
        load();
        Map<String, List<String>> same = new LinkedHashMap<>();
        Map<String, List<String>> named = new LinkedHashMap<>();
        for (Map.Entry<String, String> artist : listed.entrySet()) {
            String id = artist.getKey();
            String key = new ArtistName(artist.getValue()).key();
            named.computeIfAbsent(key, k -> new ArrayList<>()).add(id);
            String whose = isEmpty(id) ? null : whose(id, key, followed);
            if (whose != null) {
                same.computeIfAbsent(whose, k -> new ArrayList<>()).add(id);
            }
        }
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> artist : same.entrySet()) {
            String best = artist.getValue().get(0);
            for (String id : artist.getValue()) {
                boolean follows = followed.contains(id);
                if (id.equals(artist.getKey()) || !best.equals(artist.getKey())
                        && (follows != followed.contains(best) ? follows : size(id) > size(best))) {
                    best = id;
                }
            }
            for (String id : artist.getValue()) {
                if (!id.equals(best)) {
                    out.put(id, best);
                }
            }
        }
        for (List<String> profiles : named.values()) {
            String other = null;
            for (String id : profiles) {
                other = other == null && !isEmpty(id) ? out.getOrDefault(id, id) : other;
            }
            for (String id : profiles) {
                if (other != null && isEmpty(id) && !followed.contains(id)) {
                    out.put(id, other);
                }
            }
        }
        return out;
    }

    /** The profile that stands for the artist of another one, "apple 7" when only the artist is known, or null. */
    private String whose(String id, String key, Collection<String> followed) {
        Entry e = entryFor(id);
        if (e != null && !e.artists.isEmpty()) {
            return homeOf(id, followed);
        }
        Glance glance = glances.get(id);
        if (glance == null || glance.seen.artist.isEmpty()) {
            return null;
        }
        for (Entry other : entries.values()) {
            if (other.key.equals(key) && other.artists.size() <= MOST_ARTISTS && other.artists.contains(glance.seen.artist)) {
                return homeOf(other.artistId, followed);
            }
        }
        return "apple " + glance.seen.artist;
    }

    private int size(String id) {
        Entry e = entries.get(id);
        Glance glance = glances.get(id);
        return Math.max(e == null ? 0 : e.own, glance == null ? 0 : glance.seen.releases);
    }

    private boolean isEmpty(String id) {
        Entry own = entries.get(id);
        // Older versions did not write that down.
        if (own != null && (own.empty || own.atMs != 0L)) {
            return own.empty;
        }
        for (Entry e : entries.values()) {
            if (e.emptyProfiles.contains(id)) {
                return true;
            }
        }
        Glance glance = glances.get(id);
        return glance != null && glance.seen.releases == 0;
    }

    /** Whether a quick look at a profile would tell something new. */
    boolean isWorthAGlance(String id, long nowMs) {
        load();
        Entry e = entryFor(id);
        Glance glance = glances.get(id);
        return (e == null || e.artists.isEmpty() && (e.state == State.MIXED || e.atMs == 0L)) && !isEmpty(id)
                && (glance == null || age(nowMs, glance.atMs) > FINE_MS);
    }

    synchronized void putGlances(Map<String, ArtistGlance> seen, long nowMs) {
        load();
        for (Map.Entry<String, ArtistGlance> profile : seen.entrySet()) {
            glances.remove(profile.getKey());
            glances.put(profile.getKey(), new Glance(profile.getValue(), nowMs));
        }
        if (!seen.isEmpty()) {
            save();
        }
    }

    /** What is known about a profile, or about the one that has turned out to be the same artist's. */
    private Entry entryFor(String artistId) {
        Entry own = entry(artistId);
        if (own != null && (!own.artists.isEmpty() || own.state == State.MIXED)) {
            return own;
        }
        for (Entry e : entries.values()) {
            if (e.aliases.contains(artistId)) {
                return e;
            }
        }
        return own;
    }

    /** Profiles that have music of known artists but have not been looked at themselves. */
    List<String> relatedUnknown() {
        load();
        Set<String> out = new LinkedHashSet<>();
        for (Entry e : entries.values()) {
            for (String id : e.related) {
                if (entryFor(id) == null) {
                    out.add(id);
                }
            }
        }
        return new ArrayList<>(out);
    }

    /** Which of two profiles of the same artist should stand for both. */
    private static boolean isBetter(Entry e, Entry than, Collection<String> followed) {
        boolean follows = followed.contains(e.artistId);
        if (follows != followed.contains(than.artistId)) {
            return follows;
        }
        // Not a page that is mostly somebody else's, because photo and radio are not corrected.
        boolean mostly = e.own >= e.hidden;
        if (mostly != than.own >= than.hidden) {
            return mostly;
        }
        // The one that TIDAL itself has filed most under.
        if (e.own != than.own) {
            return e.own > than.own;
        }
        return e.hidden != than.hidden ? e.hidden < than.hidden : e.artistId.compareTo(than.artistId) < 0;
    }

    /**
     * The one profile that stands for all of an artist's.
     *
     * @param followed TIDAL's IDs of the artists the user follows
     * @return the same ID when it is that profile, or when it is not settled whose it is
     */
    String homeOf(String artistId, Collection<String> followed) {
        Entry best = entryFor(artistId);
        boolean found = best != null && best.artists.size() <= MOST_ARTISTS;
        while (found) {
            found = false;
            for (Entry e : entries.values()) {
                if (e.artists.size() <= MOST_ARTISTS && e.isSameArtist(best) && isBetter(e, best, followed)) {
                    best = e;
                    found = true;
                }
            }
        }
        return best == null ? artistId : best.artistId;
    }

    /** True when a page has what all known profiles of the artist have, even if it is time to check it again. */
    boolean hasEverything(String artistId) {
        Entry entry = entry(artistId);
        return entry != null && entry.complete && !entry.behind && entry.state != State.MIXED;
    }

    /** What each artist's results take up, the largest first. */
    List<Map.Entry<String, Long>> sizes() {
        load();
        Map<String, Long> out = new LinkedHashMap<>();
        for (Entry e : entries.values()) {
            long bytes = fileOf(e.artistId).length() + oldFileOf(e.artistId).length() + memoryOf(e.artistId).length();
            if (bytes > 0L) {
                out.merge(e.name, bytes, Long::sum);
            }
        }
        List<Map.Entry<String, Long>> sizes = new ArrayList<>(out.entrySet());
        Collections.sort(sizes, (a, b) -> Long.compare(b.getValue(), a.getValue()));
        return sizes;
    }

    private List<String> allProfiles() {
        load();
        Set<String> out = new LinkedHashSet<>(entries.keySet());
        for (Entry e : entries.values()) {
            out.addAll(e.aliases);
        }
        return new ArrayList<>(out);
    }

    /** True when a text from TIDAL contains two profiles that show the same artist. */
    boolean mentionsDuplicates(String json) {
        Map<String, String> mentioned = new LinkedHashMap<>();
        for (String id : allProfiles()) {
            if (json.contains(":" + id + ",") || json.contains(":" + id + "}")) {
                mentioned.put(id, entryFor(id).name);
            }
        }
        return !duplicates(mentioned, Collections.<String>emptySet()).isEmpty();
    }

    /** {@link #list()} with all profiles of one artist together. */
    public List<List<Entry>> listByArtist() {
        List<List<Entry>> out = new ArrayList<>();
        for (Entry entry : list()) {
            List<Entry> home = null;
            for (List<Entry> other : out) {
                if (entry.isSameArtist(other.get(0))) {
                    home = other;
                }
            }
            if (home == null) {
                home = new ArrayList<>();
                out.add(home);
            }
            home.add(entry);
        }
        return out;
    }

    /** Pages on which the user has to choose. */
    int waiting() {
        load();
        int n = 0;
        for (Entry entry : entries.values()) {
            n += entry.state == State.MIXED ? 1 : 0;
        }
        return n;
    }

    /**
     * Artists with a correction or something to choose, and those with a choice that are still being checked. The
     * open questions come first.
     */
    public List<Entry> list() {
        load();
        List<Entry> out = new ArrayList<>();
        for (Entry entry : entries.values()) {
            if (entry.state != State.FINE || entry.choosable || entry.choice != null && !entry.complete) {
                out.add(entry);
            }
        }
        Collections.sort(out, (a, b) -> a.state != b.state && (a.state == State.MIXED || b.state == State.MIXED)
                ? (a.state == State.MIXED ? -1 : 1) : a.name.compareToIgnoreCase(b.name));
        return out;
    }

    /** Has every artist checked again. The user's choices stay. */
    public synchronized void recheckAll() {
        load();
        for (Entry e : new ArrayList<>(entries.values())) {
            entries.put(e.artistId, new Entry(e, 0L, e.complete, e.behind));
        }
        save();
    }

    /** Known artists whose result is only used until they have been checked again. */
    public List<String> toCheckAgain() {
        load();
        List<String> out = new ArrayList<>();
        for (Entry entry : entries.values()) {
            if (entry.atMs == 0L) {
                out.add(entry.artistId);
            }
        }
        return out;
    }

    public int size() {
        load();
        return entries.size();
    }

    /** True when every word of the search is in the name. "tiesto" finds "Tiësto", "λεξ" finds "ΛΕΞ". */
    public static boolean matches(String name, String search) {
        String plain = plain(name);
        for (String word : plain(search).split("\\s+")) {
            if (!plain.contains(word)) {
                return false;
            }
        }
        return true;
    }

    private static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT).replace('ς', 'σ').trim();
    }

    // ---- Storage ----

    /** Called for every page, so it only waits for the very first read. */
    void load() {
        if (!loaded) {
            readIndex();
        }
    }

    private synchronized void readIndex() {
        if (loaded) {
            return;
        }
        try {
            Map<String, Object> root = Json.parseObject(read(new File(dir, "index.json")));
            if (Json.intVal(root, "version", 0) != VERSION) {
                throw new IOException("Written by another version");
            }
            // After an improvement, whatever it may change is checked once more. Until then the old results are used.
            int method = Json.intVal(root, "method", 0);
            for (Object o : Json.arr(root, "artists")) {
                Entry entry = new Entry(ArtistAlbumMatcher.asMap(o));
                if (method != METHOD && (method < SAME_WITHOUT_STRAYS || entry.hidden > 0 || entry.choosable)) {
                    // Older versions did not write down whose page it is, or how much of it.
                    ArtistFinding finding = entry.artists.isEmpty() || entry.own == 0 ? finding(entry.artistId) : null;
                    entry = finding == null ? entry : new Entry(finding, entry.state, entry.choice);
                    entry = new Entry(entry, 0L, entry.complete, entry.behind);
                }
                entries.put(entry.artistId, entry);
            }
            List<Object> seen = Json.arr(root, "glances");
            for (Object o : seen == null ? Collections.emptyList() : seen) {
                Map<String, Object> glance = ArtistAlbumMatcher.asMap(o);
                glances.put(Json.str(glance, "id", ""), new Glance(new ArtistGlance(Json.str(glance, "artist", ""),
                        Json.intVal(glance, "releases", 0)), Json.longVal(glance, "at", 0L)));
            }
        } catch (IOException | RuntimeException missingOrDamaged) {
            // Start afresh.
        }
        loaded = true;
    }

    private void save() {
        List<Object> list = new ArrayList<>();
        for (Entry e : entries.values()) {
            list.add(e.toJson());
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", VERSION);
        root.put("method", METHOD);
        root.put("artists", list);
        List<Object> seen = new ArrayList<>();
        synchronized (glances) {
            for (Map.Entry<String, Glance> profile : glances.entrySet()) {
                Map<String, Object> glance = new LinkedHashMap<>();
                glance.put("id", profile.getKey());
                glance.put("artist", profile.getValue().seen.artist);
                glance.put("releases", profile.getValue().seen.releases);
                glance.put("at", profile.getValue().atMs);
                seen.add(glance);
            }
        }
        root.put("glances", seen);
        write(new File(dir, "index.json"), Json.stringify(root));
    }

    private File fileOf(String artistId) {
        return new File(dir, artistId + ".json" + ZIPPED);
    }

    private File memoryOf(String artistId) {
        return new File(dir, artistId + ".known.json" + ZIPPED);
    }

    /** Older versions did not compress. */
    private File oldFileOf(String artistId) {
        return new File(dir, artistId + ".json");
    }

    /**
     * Deletes the results. Artists are then checked again when they are due.
     *
     * @param choicesToo false to keep what the user chose
     */
    synchronized void clear(boolean choicesToo) {
        load();
        for (Entry e : new ArrayList<>(entries.values())) {
            if (choicesToo || e.choice == null) {
                entries.remove(e.artistId);
            } else {
                entries.put(e.artistId, new Entry(e));
            }
        }
        pages.clear();
        glances.clear();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
        save();
    }

    /** Forgets artists that nobody has opened for months. */
    synchronized void forgetOld(Collection<String> followed, long nowMs) {
        load();
        boolean any = false;
        for (Entry e : new ArrayList<>(entries.values())) {
            // Zero means that the artist is waiting to be checked again.
            if (e.choice == null && e.atMs != 0L && age(nowMs, e.atMs) > FORGET_MS && !followed.contains(e.artistId)) {
                entries.remove(e.artistId);
                fileOf(e.artistId).delete();
                oldFileOf(e.artistId).delete();
                memoryOf(e.artistId).delete();
                any = true;
            }
        }
        if (any) {
            save();
        }
    }

    /** @param orEmpty what to do when there is no such list: true for an empty set, false for null */
    static Set<String> strings(Map<String, Object> map, String key, boolean orEmpty) {
        List<Object> list = Json.arr(map, key);
        if (list == null) {
            return orEmpty ? new LinkedHashSet<>() : null;
        }
        Set<String> out = new LinkedHashSet<>();
        for (Object o : list) {
            out.add(String.valueOf(o));
        }
        return out;
    }

    static String read(File file) throws IOException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        if (file.getName().endsWith(ZIPPED)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(bytes.length * 8);
            try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(bytes))) {
                byte[] part = new byte[16 * 1024];
                for (int n = in.read(part); n > 0; n = in.read(part)) {
                    out.write(part, 0, n);
                }
            }
            bytes = out.toByteArray();
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    static void write(File file, String text) {
        try {
            Files.createDirectories(file.getParentFile().toPath());
            File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            if (file.getName().endsWith(ZIPPED)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream(bytes.length / 6);
                try (OutputStream zip = new GZIPOutputStream(out)) {
                    zip.write(bytes);
                }
                bytes = out.toByteArray();
            }
            Files.write(tmp.toPath(), bytes);
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException ignored) {
            // Then it is looked up again next time.
        }
    }
}
