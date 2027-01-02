package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import io.github.kelsios.artistfix.ArtistAlbumMatcher.Release;

/**
 * Finds out which releases on a TIDAL profile belong together, and which ones TIDAL filed elsewhere.
 *
 * <ol>
 * <li>Barcodes lead to the artists of that name at Apple, and those to their catalogues.
 * <li>Each release goes to the artist whose catalogue or barcode confirms it. What Apple does not
 *     know is assigned by record label or by the other artists on it.
 * <li>If one artist clearly owns the profile, releases that are proven to be a namesake's are hidden.
 *     Otherwise only the user can tell which artist is meant.
 * <li>What is missing may be on any other profile of the name. So TIDAL's other profiles of that name
 *     are looked at, and for the rest TIDAL's search finds the profile that has it. That also goes for
 *     joint releases that name somebody else first.
 * <li>Songs and albums by others on which the artist is a guest are collected from all these profiles.
 *     On a shared one, Apple's list of the artist's songs and the people the artist works with show
 *     which ones they are.
 * </ol>
 * On a mixed profile, albums and songs in the user's own library can answer the question instead. So
 * can another profile of the same name that the user follows or has chosen before: the artist who is
 * meant need not have a single release on this one. Guest songs stay if Apple lists them for the artist.
 *
 * In doubt a release stays where TIDAL put it: Apple splits and mixes up artists, too.
 *
 * <p>Pure Java: network access is passed in as {@code url -> body} functions that return null on any
 * failure, so the whole decision process can be tested on a normal JVM.
 */
final class ArtistFinder {

    private static final int BARCODE_CALLS = 5;
    /** Apple's calls are what a check waits for, so each one asks for as much as possible. */
    private static final int BARCODES_PER_CALL = 25;
    /** Used instead if Apple answers a longer list with nothing. */
    private static final int BARCODES_PER_SMALL_CALL = 10;
    private static final int SMALL_BARCODE_CALLS = 8;
    /** Usually enough to learn who the artist is. */
    private static final int THRIFTY_BARCODES = 3;
    private static final int MAX_SEARCHES = 5;
    private static final int MAX_DONORS = 4;
    /** Other profiles of the name whose page is looked at. Each one is a single call. */
    private static final int MAX_NEIGHBORS = 12;
    /** Profiles on which something new is looked for later. */
    private static final int MOST_PROFILES_WATCHED = 16;
    /** Searches for joint releases that name somebody else first, and pages of those others. */
    private static final int MAX_JOINT_SEARCHES = 4;
    private static final int MAX_CO_ARTISTS = 3;
    /** Releases on other profiles that are kept for the user to choose from. */
    private static final int MOST_RELEASES_LEFT_OUT = 120;
    /** Searches for songs on other people's records that no known profile has. */
    private static final int MAX_SONG_SEARCHES = 6;
    /** Songs that are kept for the user to look through. The most popular ones come first. */
    private static final int MOST_LEFT_OUT = 900;
    /** The most popular 100 credits, to see whether anything is missing at all. */
    private static final int PARTS_TO_LOOK = 2;
    /** 400 albums, newest first. */
    private static final int MOST_ALBUM_PARTS = 8;
    private static final String VARIOUS_ARTISTS = "2935";
    private static final int MIN_FOR_WHOLE_PROFILE = 3;
    /** With this many releases and a fifth of the page, a namesake is more than a few strays. */
    private static final int MIN_FOR_SECOND_ARTIST = 3;
    /** Artists that are only known from other profiles of the same name. */
    private static final int MAX_ELSEWHERE = 3;
    private static final int EXAMPLES = 8;
    /** A namesake with no more releases than this may just be the same artist listed twice. */
    private static final int TINY_CATALOGUE = 2;
    /** With this many other releases it shows whether Apple's artist is one or a pile of several. */
    private static final int MIN_FOR_PILE = 4;
    /** From this many proven strays on, releases without any evidence are taken for strays as well. */
    private static final int STRAYS_FOR_SUSPICION = 2;

    private final class Item {
        final Map<String, Object> release;
        final Map<String, Object> data;
        final String id;
        final String barcode;
        final Set<String> labels;
        final Set<String> partners;
        boolean asked;
        /** Also in a second country. */
        boolean askedTwice;
        /** What Apple has under this barcode. */
        Release apple;
        String group;

        Item(Map<String, Object> release) {
            this.release = release;
            data = ArtistPage.data(release);
            id = ArtistPage.id(release);
            barcode = ArtistClues.barcode(Json.str(data, "upc", ""));
            labels = ArtistClues.labels(Json.str(data, "copyright", ""), name.key());
            partners = ArtistClues.partners(release, url.artistId);
        }

        /** The same for a second upload of a release, but not for another quality or an explicit version. */
        String edition() {
            return ArtistAlbumMatcher.normalizeTitle(ArtistPage.text(release, "title")) + "/"
                    + Json.str(data, "numberOfTracks", "") + "/"
                    + Json.str(data, "explicit", "") + "/" + Json.str(data, "audioQuality", "") + "/"
                    + Json.obj(data, "mediaMetadata") + "/" + Json.arr(data, "audioModes");
        }
    }

    /** What the user decided for this artist before. */
    static final class Choice {
        final Set<String> shown;
        /** Null when it is only known what was chosen: then everything else was not. */
        final Set<String> hidden;
        /** Single releases that are shown or hidden no matter whose they seem to be. */
        final Set<String> shownReleases;
        final Set<String> hiddenReleases;
        /** The same for single songs by others with the artist on them, as track IDs. */
        final Set<String> shownSongs;
        final Set<String> hiddenSongs;

        Choice(Set<String> shown, Set<String> hidden, Set<String> shownReleases, Set<String> hiddenReleases,
               Set<String> shownSongs, Set<String> hiddenSongs) {
            this.shownSongs = shownSongs;
            this.hiddenSongs = hiddenSongs;
            this.shown = shown;
            this.hidden = hidden;
            this.shownReleases = shownReleases;
            this.hiddenReleases = hiddenReleases;
        }

        /** True when both mean the same. */
        boolean isSameAs(Choice other) {
            return other != null && shown.equals(other.shown) && Objects.equals(hidden, other.hidden)
                    && shownReleases.equals(other.shownReleases) && hiddenReleases.equals(other.hiddenReleases)
                    && shownSongs.equals(other.shownSongs) && hiddenSongs.equals(other.hiddenSongs);
        }
    }

    /** What the rest of the app knows. */
    interface Knowledge {
        /** Saved music; only asked for on mixed profiles; may return null. */
        ArtistLibrary.Saved saved();

        /** Other profiles of this name for which it is settled whose they are. */
        List<ArtistBook.Namesake> namesakes(ArtistName name);

        /** What an earlier check left behind, or null. */
        ArtistMemory memory();

        /** Told as soon as the page has been read. */
        void onName(String name);
    }

    private final ArtistPageUrl url;
    private final String store;
    private final Choice choice;
    private final Knowledge knowledge;
    private final Function<String, String> tidalGet;
    private final Consumer<List<String>> tidalPrepare;
    private final Function<String, String> appleGet;
    private final Consumer<String> applePrepare;
    private final int firstBarcodes;
    private final long nowMs;

    private ArtistName name = new ArtistName("");
    private final List<Item> items = new ArrayList<>();
    private final Map<String, ArtistAlbumMatcher> artists = new LinkedHashMap<>();
    /** Apple's IDs of others who made a record together with an artist of this name. */
    private final Set<String> coArtists = new HashSet<>();
    /** Artists the user follows or has chosen on another profile. */
    private final Set<String> certain = new HashSet<>();
    /** Profiles where the artist only appears as a guest. */
    private final Set<String> withoutReleases = new HashSet<>();
    /** The other profiles of each artist, by Apple's ID. */
    private final Map<String, Set<String>> homes = new HashMap<>();
    /** Pages of other profiles. */
    private final Map<String, String> pages = new HashMap<>();
    /** What is on the first page of profiles that have nothing of the artist's. */
    private final Map<String, List<Item>> strangers = new LinkedHashMap<>();
    /** Albums that TIDAL files under nobody of this name, by the profile of whom it names first. */
    private final Map<String, Set<String>> underOthers = new LinkedHashMap<>();
    private ArtistFinding finding;
    /** By Apple's IDs of the artists. */
    private final Map<String, ArtistSongs> songLists = new HashMap<>();
    /** Null when nothing is known that is still good. */
    private ArtistMemory before;
    private ArtistMemory memory;
    /** Everything whose barcode has been looked up, now or for an earlier check. */
    private final Set<Item> lookedUp = new LinkedHashSet<>();
    /** Profiles whose page has been looked at. */
    private final Set<String> seen = new HashSet<>();
    private int barcodesPerCall = BARCODES_PER_CALL;
    private int barcodeCalls;
    private boolean longListTried;

    /**
     * @param url          any call for the artist's page
     * @param store        two-letter country of the Apple store to compare with
     * @param choice       null when nobody has chosen yet
     * @param tidalPrepare told which addresses {@code tidalGet} will soon be asked for
     * @param applePrepare told the same about {@code appleGet}, as soon as it is likely
     * @param thrifty      true to begin with few barcodes, which pays off when several checks share calls
     */
    ArtistFinder(
            ArtistPageUrl url,
            String store,
            Choice choice,
            Knowledge knowledge,
            Function<String, String> tidalGet,
            Consumer<List<String>> tidalPrepare,
            Function<String, String> appleGet,
            Consumer<String> applePrepare,
            boolean thrifty,
            long nowMs
    ) {
        this.url = url;
        this.store = store;
        this.choice = choice;
        this.knowledge = knowledge;
        this.tidalGet = tidalGet;
        this.tidalPrepare = tidalPrepare;
        this.appleGet = appleGet;
        this.applePrepare = applePrepare;
        firstBarcodes = thrifty ? THRIFTY_BARCODES : BARCODES_PER_CALL;
        this.nowMs = nowMs;
    }

    /** @return null when TIDAL's page could not be read */
    ArtistFinding run() {
        tidalPrepare.accept(ArtistProfile.addresses(url.artistId, url));
        String page = tidalGet.apply(url.pageOf(url.artistId));
        List<Map<String, Object>> onPage;
        String written;
        try {
            onPage = ArtistPage.releases(page);
            written = ArtistPage.artistName(page);
        } catch (RuntimeException malformed) {
            return null;
        }
        if (onPage == null) {
            return null;
        }
        name = new ArtistName(written);
        knowledge.onName(written);
        finding = new ArtistFinding(url.artistId, written, nowMs);
        ArtistMemory earlier = knowledge.memory();
        memory = ArtistMemory.after(earlier, store, nowMs);
        before = memory.continues(earlier) ? earlier : null;
        finding.memory = memory;
        if (earlier != null) {
            memory.pages.putAll(earlier.pages);
            memory.profiles.addAll(earlier.profiles);
        }
        see(url.artistId, page);
        if (!name.key().isEmpty()) {
            find(page, onPage);
            remember();
        }
        return finding;
    }

    private void find(String page, List<Map<String, Object>> onPage) {
        // Start with what is there already, while the complete lists are still loading.
        addItems(onPage);
        recall(true);
        identify(true);
        if (artists.size() == 1 && count(biggest()) > 0) {
            // Apple needs several seconds for these. Usually nobody else turns up, and then it is the right question.
            applePrepare.accept(songsAddress(artists.keySet()));
        }

        List<String> unreadable = new ArrayList<>();
        List<Map<String, Object>> releases =
                ArtistProfile.readReleases(page, url.artistId, url, tidalGet, unreadable);
        finding.complete &= unreadable.isEmpty();
        if (releases != null) {
            addItems(releases);
        }
        if (items.isEmpty()) {
            finding.empty = unreadable.isEmpty() && ArtistPage.topTracks(page).isEmpty();
            return;
        }
        recall(false);
        assign();
        identify(false);
        lookInSecondStore();
        String main = biggest();
        if (main == null) {
            finding.notes.add(items.size() + " releases, no artist of this name at Apple");
            return;
        }
        memory.artists.addAll(present());
        useClues(main);
        trustTheRest(main);
        decide(main);
        if (finding.groups.size() > 1) {
            // Also needed to apply a choice at once.
            finding.tracks.addAll(ArtistProfile.readTracks(page, url.artistId, url, tidalGet));
        }
        meetNamesakes();
        if (choice == null && (finding.mixed || finding.hidden() > 0)) {
            askLibrary();
        }
        if (choice != null) {
            finding.shownReleases.addAll(choice.shownReleases);
            finding.shownSongs.addAll(choice.shownSongs);
            finding.hiddenSongs.addAll(choice.hiddenSongs);
            finding.hiddenReleases.addAll(choice.hiddenReleases);
        }
        if (!finding.mixed || choice != null || finding.fromLibrary) {
            complete(page);
        }
        if (finding.tracks.isEmpty() && finding.added() > 0) {
            finding.tracks.addAll(ArtistProfile.readTracks(page, url.artistId, url, tidalGet));
        }
    }

    // ---- What earlier checks have found out ----

    /**
     * Takes the answers for barcodes that have been looked up before, and loads the catalogues of the artists
     * they lead to, usually in a single call.
     *
     * @param first true to load all catalogues that were needed the last time
     */
    private void recall(boolean first) {
        if (before == null) {
            return;
        }
        List<Item> here = new ArrayList<>();
        List<Item> abroad = new ArrayList<>();
        for (Item item : items) {
            if (!item.asked && recall(item)) {
                (item.apple != null && before.abroad.contains(item.apple.artistId) ? abroad : here).add(item);
            }
        }
        Set<String> known = new LinkedHashSet<>();
        if (first) {
            coArtists.addAll(before.coArtists);
            known.addAll(before.artists);
            known.removeAll(before.abroad);
        }
        if (meetNewArtists(here, known, store) && !abroad.isEmpty()) {
            meetAbroad(abroad);
        }
        if (!first) {
            // As if they had been asked for now, so that a very long page does not look different with every check.
            // Whatever is new was at the top of the page and has been looked up already.
            barcodeCalls = Math.max(barcodeCalls, (lookedUp.size() + BARCODES_PER_CALL - 1) / BARCODES_PER_CALL);
        }
    }

    private void meetAbroad(List<Item> some) {
        Set<String> found = new HashSet<>(artists.keySet());
        meetNewArtists(some, Collections.<String>emptySet(), secondStore());
        for (String key : artists.keySet()) {
            if (!found.contains(key)) {
                memory.abroad.add(key);
            }
        }
    }

    private String secondStore() {
        return "us".equals(store) ? "gb" : "us";
    }

    /** @return true when it is known what Apple has under the barcode */
    private boolean recall(Item item) {
        if (before == null || item.barcode == null || !before.isKnown(item.barcode)) {
            return false;
        }
        item.apple = before.release(item.barcode);
        item.asked = true;
        item.askedTwice = before.isSettled(item.barcode);
        lookedUp.add(item);
        return true;
    }

    /** For the next check. What Apple does not have yet may just be too new. */
    private void remember() {
        for (Item item : lookedUp) {
            if (item.apple != null || !isNew(item)) {
                memory.remember(item.barcode, item.apple, item.askedTwice);
            }
        }
        memory.coArtists.addAll(coArtists);
        if (memory.pages.size() > MOST_PROFILES_WATCHED) {
            memory.pages.keySet().retainAll(seen);
        }
        // Whose these are may become clear when Apple has them, too.
        for (Item item : items) {
            finding.unsettled |= item.apple == null && item.group == null && isNew(item);
        }
        for (List<Item> there : strangers.values()) {
            for (Item item : there) {
                finding.unsettled |= item.apple == null && isNew(item);
            }
        }
    }

    private boolean isNew(Item item) {
        return ArtistMemory.isNew(ArtistPage.text(item.release, "releaseDate"), nowMs);
    }

    /** Remembers what is on a page, so that something new is noticed later. */
    private void see(String profile, String page) {
        Set<String> releases = page == null ? null : ArtistNews.releasesOn(page);
        if (releases != null) {
            memory.see(profile, releases);
            seen.add(profile);
        }
    }

    private void addItems(List<Map<String, Object>> releases) {
        Set<String> known = new HashSet<>();
        for (Item item : items) {
            known.add(item.id);
        }
        for (Map<String, Object> release : releases) {
            if (known.add(ArtistPage.id(release))) {
                items.add(new Item(release));
            }
        }
    }

    // ---- 1. Who is who ----

    /** Whatever is still open afterwards on a very long page gets the benefit of the doubt. */
    private void identify(boolean onlyFirst) {
        while (true) {
            int most = onlyFirst ? 1 : barcodesPerCall == BARCODES_PER_CALL ? BARCODE_CALLS : SMALL_BARCODE_CALLS;
            if (barcodeCalls >= most) {
                return;
            }
            barcodeCalls++;
            List<Item> open = new ArrayList<>();
            List<Item> vouched = new ArrayList<>();
            String main = biggest();
            Set<String> labels = main == null ? Collections.<String>emptySet() : labelsOf(main);
            for (Item item : items) {
                if (item.group == null && !item.asked && item.barcode != null) {
                    (ArtistClues.overlap(item.labels, labels) ? vouched : open).add(item);
                }
            }
            if (open.isEmpty() && hasNamesakes()) {
                // On the artist's own label, which is enough unless there are several of the name.
                open = vouched;
            }
            if (open.isEmpty()) {
                return;
            }
            // Spread over the whole list, because a mixed profile often has its artists in blocks.
            List<Item> some = new ArrayList<>();
            int amount = Math.min(onlyFirst ? firstBarcodes : barcodesPerCall, open.size());
            for (int i = 0; i < amount; i++) {
                some.add(open.get(i * open.size() / amount));
            }
            if (!ask(some, store) || !meetNewArtists(some, Collections.<String>emptySet(), store)) {
                return;
            }
        }
    }

    /** Loads the catalogues of artists of this name that were not known yet, and of {@code others}. */
    private boolean meetNewArtists(List<Item> some, Set<String> others, String country) {
        Set<String> newArtists = new LinkedHashSet<>(others);
        for (Item item : some) {
            if (item.apple != null && !artists.containsKey(item.apple.artistId)
                    && !coArtists.contains(item.apple.artistId) && name.isCredited(item.apple.credit)) {
                newArtists.add(item.apple.artistId);
            }
        }
        if (!newArtists.isEmpty()) {
            Map<String, ArtistAlbumMatcher> found = ArtistAlbumMatcher.fromAppleArtistsLookup(
                    apple("id=" + String.join(",", newArtists) + "&entity=album&limit=200", country));
            if (found == null) {
                finding.complete = false;
                return false;
            }
            for (Item item : some) {
                // Apple files some editions of "A & B" under B. That B is no other A.
                if (item.apple != null && found.containsKey(item.apple.artistId)
                        && name.isOther(found.get(item.apple.artistId).name(), item.apple.credit)) {
                    coArtists.add(item.apple.artistId);
                }
            }
            found.keySet().removeAll(coArtists);
            artists.putAll(found);
        }
        assign();
        return true;
    }

    /** Not everything is sold everywhere, but Apple's IDs are the same in all countries. */
    private void lookInSecondStore() {
        List<Item> open = new ArrayList<>();
        for (Item item : items) {
            if (item.group == null && item.apple == null && item.asked && !item.askedTwice) {
                open.add(item);
            }
        }
        // One call has to do.
        List<Item> some = open.subList(0, Math.min(open.size(), barcodesPerCall));
        if (!some.isEmpty() && ask(some, secondStore())) {
            for (Item item : some) {
                item.askedTwice = true;
            }
            meetAbroad(some);
        }
    }

    /** Looks up barcodes in one call. The answer does not say which release belongs to which barcode. */
    private boolean ask(List<Item> some, String country) {
        Set<String> barcodes = new LinkedHashSet<>();
        for (Item item : some) {
            barcodes.add(item.barcode);
        }
        String answer = apple("upc=" + String.join(",", barcodes), country);
        boolean shared = AppleBatch.isShared(answer);
        List<Release> found = ArtistAlbumMatcher.releasesIn(answer);
        if (found == null) {
            finding.complete = false;
            return false;
        }
        if (some.size() > BARCODES_PER_SMALL_CALL && !longListTried && !shared) {
            longListTried = true;
            if (found.isEmpty()) {
                return askForLess(some, country);
            }
        }
        List<Release> left = new ArrayList<>(found);
        lookedUp.addAll(some);
        for (Item item : some) {
            item.asked = true;
            int best = 0;
            for (Release r : found) {
                // The answer may also hold what was asked for other artists.
                int fit = !r.hasTitleOf(item.data) ? 0
                        : 1 + (name.isCredited(r.credit) ? 1 : 0) + (r.isSameAs(item.data) ? 2 : 0);
                if (fit > best) {
                    best = fit;
                    item.apple = r;
                }
            }
            left.remove(item.apple);
        }
        // "Run From You (Original Mix)" here, "Run from You" there.
        for (Item item : some) {
            Release only = null;
            int fitting = 0;
            for (Release r : left) {
                if (item.apple == null && (!shared || name.isCredited(r.credit))
                        && r.tracks == Json.intVal(item.data, "numberOfTracks", -2)
                        && (ArtistAlbumMatcher.similar(r.title, ArtistAlbumMatcher.normalizeTitle(ArtistPage.text(item.release, "title")))
                        || sameDay(r.date, ArtistPage.text(item.release, "releaseDate")))) {
                    only = r;
                    fitting++;
                }
            }
            if (fitting == 1) {
                item.apple = only;
            }
        }
        return true;
    }

    /** Nothing at all for a long list is either true or a limit that Apple does not document. */
    private boolean askForLess(List<Item> some, String country) {
        List<Item> few = new ArrayList<>(some.subList(0, BARCODES_PER_SMALL_CALL));
        if (!ask(few, country)) {
            return false;
        }
        boolean limited = false;
        for (Item item : few) {
            limited |= item.apple != null;
        }
        if (limited) {
            barcodesPerCall = BARCODES_PER_SMALL_CALL;
        } else {
            lookedUp.addAll(some);
            for (Item item : some) {
                item.asked = true;
            }
        }
        return true;
    }

    private void assign() {
        for (Item item : items) {
            List<String> candidates = new ArrayList<>();
            for (Map.Entry<String, ArtistAlbumMatcher> artist : artists.entrySet()) {
                if (item.apple != null && artist.getValue().owns(item.apple)
                        || (item.apple == null || coArtists.contains(item.apple.artistId)) && artist.getValue().find(item.data) != null) {
                    candidates.add(artist.getKey());
                }
            }
            if (item.apple != null && candidates.contains(item.apple.artistId)) {
                item.group = item.apple.artistId;
            } else {
                // Two namesakes with the same title: the barcode has to decide.
                item.group = candidates.size() == 1 ? candidates.get(0) : null;
            }
        }
    }

    private int count(String group) {
        int n = 0;
        for (Item item : items) {
            n += group.equals(item.group) ? 1 : 0;
        }
        return n;
    }

    private boolean hasNamesakes() {
        int n = 0;
        for (String key : artists.keySet()) {
            n += count(key) > 0 ? 1 : 0;
        }
        return n > 1;
    }

    private String biggest() {
        String best = null;
        for (String key : artists.keySet()) {
            if (count(key) > 0 && (best == null || count(key) > count(best))) {
                best = key;
            }
        }
        return best;
    }

    // ---- 2. What Apple does not know ----

    private Set<String> labelsOf(String group) {
        Set<String> out = new HashSet<>();
        for (Item item : items) {
            if (group.equals(item.group)) {
                out.addAll(item.labels);
                if (item.apple != null) {
                    out.addAll(ArtistClues.labels(item.apple.copyright, name.key()));
                }
            }
        }
        return out;
    }

    private void useClues(String main) {
        Map<String, Set<String>> labels = new HashMap<>();
        Map<String, Set<String>> partners = new HashMap<>();
        for (String key : artists.keySet()) {
            labels.put(key, labelsOf(key));
            partners.put(key, new HashSet<>());
        }
        for (Item item : items) {
            if (item.group != null) {
                partners.get(item.group).addAll(item.partners);
            }
        }
        for (Item item : items) {
            if (item.group != null) {
                continue;
            }
            List<String> candidates = new ArrayList<>();
            for (String key : artists.keySet()) {
                if (ArtistClues.overlap(item.labels, labels.get(key))
                        || ArtistClues.overlap(item.partners, partners.get(key))) {
                    candidates.add(key);
                }
            }
            if (candidates.contains(main)) {
                item.group = main;
            } else if (candidates.size() == 1) {
                item.group = candidates.get(0);
            }
        }
    }

    /** On a very long page not everything can be asked. The artist who owns it gets the benefit of the doubt. */
    private void trustTheRest(String main) {
        int asked = 0;
        int ours = 0;
        for (Item item : items) {
            asked += item.group != null ? 1 : 0;
            ours += main.equals(item.group) ? 1 : 0;
        }
        if (!ArtistClues.isClear(ours, asked)) {
            return;
        }
        for (Item item : items) {
            if (item.group == null && !item.asked && item.barcode != null) {
                item.group = main;
            }
        }
    }

    // ---- 3. What stays ----

    private void decide(String main) {
        Set<String> trusted = new HashSet<>();
        for (String key : artists.keySet()) {
            if (key.equals(main) || maySamePerson(main, key)) {
                trusted.add(key);
            }
        }
        int identified = 0;
        int ours = 0;
        for (Item item : items) {
            identified += item.group != null ? 1 : 0;
            ours += trusted.contains(item.group) ? 1 : 0;
        }
        List<String> present = present();
        int second = 0;
        for (String key : present) {
            second = trusted.contains(key) ? second : Math.max(second, count(key));
        }
        finding.mixed = present.size() > 1 && (!ArtistClues.isClear(ours, identified) || ours * 2 < items.size()
                || second >= MIN_FOR_SECOND_ARTIST && second * 5 >= identified);
        finding.notes.add(items.size() + " releases, " + present.size() + " artist(s) of this name at Apple");
        if (!finding.mixed) {
            keepOwnSongs(main, trusted);
            present = present();
        }

        int strays = 0;
        Set<String> scripts = ArtistClues.scripts(finding.name);
        for (String key : present) {
            ArtistFinding.Group group = new ArtistFinding.Group(key, artists.get(key).genre());
            group.shown = isShown(key, trusted.contains(key));
            for (Item item : items) {
                if (key.equals(item.group)) {
                    group.releases.add(item.release);
                    if (trusted.contains(key)) {
                        scripts.addAll(ArtistClues.scripts(ArtistPage.text(item.release, "title")));
                    }
                }
            }
            strays += trusted.contains(key) ? 0 : group.releases.size();
            add(group);
        }

        ArtistFinding.Group unclear = new ArtistFinding.Group(ArtistFinding.UNCLEAR, "");
        unclear.shown = isShown(unclear.key, true);
        ArtistFinding.Group unlikely = new ArtistFinding.Group(ArtistFinding.UNLIKELY, "");
        unlikely.shown = isShown(unlikely.key, false);
        for (Item item : items) {
            if (item.group == null) {
                // Next to other strays, or in writing that the artist never uses, it is most likely one.
                Set<String> unusual = ArtistClues.scripts(ArtistPage.text(item.release, "title"));
                boolean foreignWriting = !unusual.isEmpty() && !ArtistClues.overlap(unusual, scripts);
                // What has just come out is shown until Apple has it, too.
                boolean suspicious = strays >= STRAYS_FOR_SUSPICION && !isNew(item) || foreignWriting;
                (suspicious ? unlikely : unclear).releases.add(item.release);
            }
        }
        add(unclear);
        add(unlikely);
    }

    private List<String> present() {
        List<String> out = new ArrayList<>();
        for (String key : artists.keySet()) {
            if (count(key) > 0) {
                out.add(key);
            }
        }
        return out;
    }

    /** Apple files some singles and remixes under a namesake. Hiding those would remove real releases. */
    private void keepOwnSongs(String main, Set<String> trusted) {
        List<Item> doubtful = new ArrayList<>();
        for (Item item : items) {
            if (item.apple != null && item.group != null && !trusted.contains(item.group)) {
                doubtful.add(item);
            }
        }
        // Several releases of one of Apple's artists here are most likely by one person after all.
        Set<String> single = new HashSet<>(present());
        single.removeIf(key -> count(key) > 1);
        Set<String> scripts = new HashSet<>(ArtistClues.scripts(finding.name));
        for (Item item : items) {
            if (trusted.contains(item.group)) {
                scripts.addAll(ArtistClues.scripts(ArtistPage.text(item.release, "title")));
            }
        }
        // Asked for in the same way later on, so it is one call for both.
        Set<String> ourselves = new LinkedHashSet<>(present());
        ourselves.retainAll(trusted);
        ArtistSongs songs = doubtful.isEmpty() ? null : songsOf(ourselves);
        for (Item item : doubtful) {
            String title = ArtistPage.text(item.release, "title");
            Set<String> writing = ArtistClues.scripts(title);
            if (!writing.isEmpty() && !ArtistClues.overlap(writing, scripts)) {
                // Apple says it is somebody else's, and the artist never writes like that.
                continue;
            }
            boolean ours = songs != null && (songs.hasOriginalOf(title)
                    || Json.intVal(item.data, "numberOfTracks", 0) == 1 && songs.has(item.release));
            for (Release r : artists.get(main).releases()) {
                ours |= ArtistSongs.isVersionOf(title, r.name);
            }
            for (Item other : items) {
                ours |= main.equals(other.group)
                        && ArtistSongs.isVersionOf(title, ArtistPage.text(other.release, "title"));
            }
            ours |= single.contains(item.group) && isFromPile(item.apple, item.group) && isUsual(ArtistClues.genre(item.apple.genre), main);
            if (ours) {
                item.group = main;
                finding.notes.add("kept " + title);
            }
        }
    }

    /**
     * Some of Apple's "artists" are really several with the same name. That a release is filed there
     * proves nothing, unless others there have its genre or label.
     */
    private boolean isFromPile(Release release, String key) {
        Set<String> labels = ArtistClues.labels(release.copyright, name.key());
        int all = 0;
        int alike = 0;
        for (Release other : artists.get(key).releases()) {
            if (!other.collectionId.equals(release.collectionId)) {
                all++;
                alike += ArtistClues.genre(other.genre).equals(ArtistClues.genre(release.genre))
                        || ArtistClues.overlap(labels, ArtistClues.labels(other.copyright, name.key())) ? 1 : 0;
            }
        }
        return all >= MIN_FOR_PILE && alike * 3 < all;
    }

    /** Whether at least half of what the artist has at Apple is of this genre. */
    private boolean isUsual(String genre, String key) {
        int alike = 0;
        for (Release r : artists.get(key).releases()) {
            alike += genre.equals(ArtistClues.genre(r.genre)) ? 1 : 0;
        }
        return !genre.isEmpty() && alike * 2 >= artists.get(key).size();
    }

    private boolean isShown(String key, boolean byDefault) {
        if (choice == null) {
            return finding.mixed || byDefault;
        }
        if (choice.shown.contains(key)) {
            return true;
        }
        // Artists that turned up after the user chose.
        return choice.hidden != null && !choice.hidden.contains(key) && !finding.mixed && byDefault;
    }

    private void add(ArtistFinding.Group group) {
        if (!group.releases.isEmpty()) {
            group.releases.sort((a, b) -> Double.compare(ArtistPage.popularity(b), ArtistPage.popularity(a)));
            finding.groups.add(group);
        }
    }

    /**
     * The same artist often has several profiles. What is settled for one helps with the others: the
     * artist who is meant here may be known from there, and there may be more music.
     */
    private void meetNamesakes() {
        List<ArtistBook.Namesake> others = knowledge.namesakes(name);
        Set<String> present = new HashSet<>();
        for (ArtistFinding.Group group : finding.groups) {
            present.add(group.key);
        }
        Map<String, ArtistBook.Namesake> elsewhere = new LinkedHashMap<>();
        for (ArtistBook.Namesake other : others) {
            String key = null;
            for (String artist : other.artists) {
                if (key == null || present.contains(artist)) {
                    key = artist;
                }
            }
            if (!homes.containsKey(key)) {
                homes.put(key, new LinkedHashSet<>());
            }
            homes.get(key).add(other.profileId);
            if (other.onlySongs) {
                withoutReleases.add(other.profileId);
            }
            if (other.certain) {
                certain.add(key);
            }
            if (finding.mixed && !present.contains(key)
                    && (elsewhere.size() < MAX_ELSEWHERE || elsewhere.containsKey(key))
                    && (other.certain || !elsewhere.containsKey(key))) {
                elsewhere.put(key, other);
            }
        }
        if (elsewhere.isEmpty()) {
            return;
        }
        Map<String, ArtistAlbumMatcher> found = ArtistAlbumMatcher.fromAppleArtistsLookup(
                apple("id=" + String.join(",", elsewhere.keySet()) + "&entity=album&limit=200", store));
        if (found == null) {
            finding.complete = false;
            return;
        }
        artists.putAll(found);
        for (Map.Entry<String, ArtistBook.Namesake> entry : elsewhere.entrySet()) {
            ArtistAlbumMatcher artist = artists.get(entry.getKey());
            if (artist == null) {
                continue;
            }
            ArtistFinding.Group group = new ArtistFinding.Group(entry.getKey(), artist.genre());
            group.elsewhere = true;
            // Something to recognise the artist by, and to show until the rest has been found.
            List<Map<String, Object>> there = null;
            try {
                there = ArtistPage.releases(tidalGet.apply(url.pageOf(entry.getValue().profileId)));
            } catch (RuntimeException malformed) {
                // Handled below.
            }
            if (there == null) {
                finding.complete = false;
                continue;
            }
            for (Map<String, Object> release : there) {
                if (group.examples.size() < EXAMPLES && artist.find(ArtistPage.data(release)) != null) {
                    group.examples.add(release);
                }
            }
            group.shown = choice != null && choice.shown.contains(group.key);
            finding.groups.add(0, group);
        }
    }

    /**
     * If the user saved music by exactly one of the artists, that is the one who is meant. And nobody
     * whose music the user saved is hidden without asking, unless there is another profile that shows it:
     * then a page with a clear owner stays the owner's.
     */
    private void askLibrary() {
        ArtistLibrary.Saved saved = knowledge.saved();
        List<ArtistFinding.Group> known = new ArrayList<>();
        boolean wouldHide = false;
        for (ArtistFinding.Group group : finding.groups) {
            if (!certain.contains(group.key) && (saved == null || !isSaved(group, saved))
                    || !finding.mixed && !group.shown && hasOwnProfile(group.key)) {
                continue;
            }
            if (ArtistFinding.isUnknown(group.key)) {
                group.shown = true;
            } else {
                known.add(group);
                wouldHide |= !group.shown;
            }
        }
        if (!finding.mixed && !wouldHide) {
            return;
        }
        finding.mixed = true;
        finding.fromLibrary = known.size() == 1;
        for (ArtistFinding.Group group : finding.groups) {
            group.shown = finding.fromLibrary ? group == known.get(0) : !group.elsewhere;
        }
    }

    private boolean hasOwnProfile(String key) {
        for (String profile : homes.getOrDefault(key, Collections.<String>emptySet())) {
            if (!withoutReleases.contains(profile)) {
                return true;
            }
        }
        return false;
    }

    private boolean isSaved(ArtistFinding.Group group, ArtistLibrary.Saved saved) {
        Set<String> albums = new HashSet<>();
        for (Map<String, Object> release : group.releases) {
            albums.add(ArtistPage.id(release));
            if (saved.albums.contains(ArtistPage.id(release))) {
                return true;
            }
        }
        for (Map<String, Object> track : finding.tracks) {
            if (albums.contains(ArtistPage.albumIdOf(track)) && saved.tracks.contains(ArtistPage.id(track))) {
                return true;
            }
        }
        return false;
    }

    /** Apple lists some artists twice. Hiding the second entry would remove real releases. */
    private boolean maySamePerson(String main, String other) {
        String genre = ArtistClues.genre(artists.get(main).genre());
        boolean sameGenre = !genre.isEmpty() && genre.equals(ArtistClues.genre(artists.get(other).genre()));
        if (ArtistName.isGreek(artists.get(main).name()) != ArtistName.isGreek(artists.get(other).name())) {
            // One entry in Greek and one in Latin letters, and otherwise the same name.
            return true;
        }
        return sameGenre && artists.get(other).size() <= TINY_CATALOGUE
                || ArtistClues.overlap(labelsOf(main), labelsOf(other));
    }

    // ---- 4. What is missing ----

    /** Another profile that has some of the missing releases. */
    private static final class Donor {
        final String page;
        final List<Item> all = new ArrayList<>();
        /** Releases that look like the artist's, also those that are on the opened profile already. */
        final Set<Item> matching = new LinkedHashSet<>();
        /** Only the title fits, so the barcode has to confirm it. */
        final Set<Item> similar = new LinkedHashSet<>();

        Donor(String page) {
            this.page = page;
        }
    }

    /** Another profile whose lists of guest songs are looked through. */
    private static final class Source {
        final String page;
        /** Clearly the same artist's, so everything there counts that is not known to be a stray. */
        final boolean clear;
        /** Releases there that belong to somebody else. */
        final Set<Item> foreign = new LinkedHashSet<>();
        /** Releases there that this profile has as well. */
        final Set<String> known = new HashSet<>();
        /** Songs on its list of credits, and how many of them are the artist's. */
        int listed;
        int ours;

        Source(String page, boolean clear) {
            this.page = page;
            this.clear = clear;
        }
    }

    /** What Apple lists as songs of these artists, or null when that cannot be read. */
    private ArtistSongs songsOf(Set<String> keys) {
        String ids = String.join(",", keys);
        if (!songLists.containsKey(ids)) {
            songLists.put(ids, ArtistSongs.fromApple(appleGet.apply(songsAddress(keys))));
        }
        ArtistSongs found = songLists.get(ids);
        finding.complete &= found != null;
        return found;
    }

    private String songsAddress(Set<String> keys) {
        return addressAtApple("id=" + String.join(",", keys) + "&entity=song&limit=200", store);
    }

    private void complete(String page) {
        Set<String> shown = new LinkedHashSet<>();
        Set<String> elsewhere = new HashSet<>();
        List<Map<String, Object>> present = new ArrayList<>();
        for (ArtistFinding.Group group : finding.groups) {
            if (group.shown) {
                shown.add(group.key);
                present.addAll(group.releases);
                if (group.elsewhere) {
                    elsewhere.add(group.key);
                }
            }
        }
        shown.removeIf(ArtistFinding::isUnknown);
        if (shown.isEmpty()) {
            return;
        }
        List<Release> plausible = plausibleReleases(shown, elsewhere);
        Map<String, Donor> donors = new LinkedHashMap<>();
        Set<String> found = new HashSet<>();
        for (String key : shown) {
            for (String profile : homes.getOrDefault(key, Collections.<String>emptySet())) {
                addDonor(profile, plausible, donors, found);
            }
        }
        boolean allProfiles = lookAtNeighbors(plausible, donors, found);

        List<Release> missing = new ArrayList<>();
        Set<String> titles = new HashSet<>(found);
        for (Release r : plausible) {
            boolean here = false;
            for (Map<String, Object> release : present) {
                here |= r.hasTitleOf(ArtistPage.data(release));
            }
            if (!here && titles.add(r.title)) {
                missing.add(r);
            }
        }
        Collections.sort(missing, (a, b) -> b.date.compareTo(a.date));
        List<Release> joint = new ArrayList<>(missing);
        joint.removeIf(r -> shown.contains(r.artistId));
        missing.removeAll(joint);
        if (allProfiles && donors.isEmpty() && strangers.isEmpty() && artists.size() == 1) {
            // Nobody else has this name, so there is nothing that TIDAL could have mixed up.
            joint.clear();
        }
        if (!missing.isEmpty() && donors.size() < MAX_DONORS) {
            List<String> firstSearches = new ArrayList<>();
            for (Release r : missing.subList(0, Math.min(2, missing.size()))) {
                firstSearches.add(searchFor(r));
            }
            tidalPrepare.accept(firstSearches);
        }
        int searches = 0;
        for (Release r : missing) {
            if (found.contains(r.title)) {
                continue;
            }
            if (donors.size() == MAX_DONORS || searches++ == MAX_SEARCHES) {
                break;
            }
            for (String profile : profilesWith(r)) {
                addDonor(profile, plausible, donors, found);
            }
        }
        for (Release r : joint.subList(0, Math.min(MAX_JOINT_SEARCHES, joint.size()))) {
            if (!found.contains(r.title)) {
                for (String profile : profilesWith(r)) {
                    addDonor(profile, plausible, donors, found);
                }
            }
        }
        ArtistSongs songs = songsOf(shown);
        if (songs != null && finding.mixed) {
            for (Map<String, Object> track : finding.tracks) {
                if (songs.has(track)) {
                    finding.ownSongs.add(ArtistPage.id(track));
                }
            }
        }
        Map<String, Source> sources = new LinkedHashMap<>();
        for (Map.Entry<String, Donor> donor : donors.entrySet()) {
            sources.put(donor.getKey(), take(donor.getKey(), donor.getValue(), plausible, shown, songs));
        }
        takeFromCoArtists(plausible, shown);
        leaveOutTheRest(sources.values());
        if (songs != null) {
            collectGuestSongs(page, shown, sources, songs);
        }
        for (Map.Entry<String, Source> source : sources.entrySet()) {
            (hasOnlyOurs(source.getValue()) ? finding.aliases : finding.related).add(source.getKey());
        }
        if (!finding.ownSongs.isEmpty()) {
            finding.notes.add("kept " + finding.ownSongs.size() + " songs that Apple lists for the artist");
        }
    }

    private void addDonor(String profile, List<Release> plausible, Map<String, Donor> donors, Set<String> found) {
        if (donors.containsKey(profile) || donors.size() == MAX_DONORS || profile.equals(url.artistId)) {
            return;
        }
        // That may have been true the last time, but TIDAL can file something new anywhere.
        boolean onlySongs = withoutReleases.contains(profile) && !hasAnyOf(plausible, pageOf(profile));
        if (!onlySongs) {
            List<String> addresses = new ArrayList<>(ArtistProfile.addresses(profile, url));
            addresses.removeIf(address -> pages.containsKey(profile) && address.equals(url.pageOf(profile)));
            tidalPrepare.accept(addresses);
        }
        String page = pageOf(profile);
        see(profile, page);
        List<Map<String, Object>> releases = onlySongs && page != null ? new ArrayList<>()
                : ArtistProfile.readReleases(page, profile, url, tidalGet, new ArrayList<>());
        if (releases == null) {
            finding.complete = false;
            return;
        }
        Donor donor = new Donor(page);
        for (Map<String, Object> release : releases) {
            Item item = new Item(release);
            donor.all.add(item);
            Release p = fitting(item, plausible);
            if (p != null && p.isSameAs(item.data)) {
                donor.matching.add(item);
                found.add(p.title);
            } else if (p != null && item.barcode != null) {
                donor.similar.add(item);
            }
        }
        strangers.remove(profile);
        donors.put(profile, donor);
    }

    private boolean hasAnyOf(List<Release> plausible, String page) {
        try {
            List<Map<String, Object>> releases = ArtistPage.releases(page);
            for (Map<String, Object> release : releases == null ? new ArrayList<Map<String, Object>>() : releases) {
                if (fitting(new Item(release), plausible) != null) {
                    return true;
                }
            }
        } catch (RuntimeException malformed) {
            // Then there is nothing to be found out here.
        }
        return false;
    }

    /** The release at Apple that this one most likely is, or null. */
    private static Release fitting(Item item, List<Release> plausible) {
        Release similar = null;
        String title = ArtistAlbumMatcher.normalizeTitle(Json.str(item.data, "title", ""));
        for (Release p : plausible) {
            if (p.isSameAs(item.data)) {
                return p;
            }
            similar = p.hasTitleOf(item.data) || ArtistAlbumMatcher.similar(p.title, title) ? p : similar;
        }
        return similar;
    }

    private String pageOf(String profile) {
        if (!pages.containsKey(profile)) {
            pages.put(profile, tidalGet.apply(url.pageOf(profile)));
        }
        return pages.get(profile);
    }

    /**
     * Looks at TIDAL's other profiles of this name, because an album may be on any of them.
     *
     * @return false when it is not known which ones there are
     */
    private boolean lookAtNeighbors(List<Release> plausible, Map<String, Donor> donors, Set<String> found) {
        // Without it, the search for single releases still finds the most important ones.
        Set<String> listed = ArtistNews.profilesIn(tidalGet.apply(url.search("ARTISTS", finding.name)), name);
        Set<String> profiles = new LinkedHashSet<>();
        if (listed != null) {
            List<String> named = new ArrayList<>(listed);
            memory.profiles.addAll(named);
            profiles.addAll(named.subList(0, Math.min(MAX_NEIGHBORS, named.size())));
        }
        profiles.remove(url.artistId);
        profiles.removeAll(donors.keySet());
        List<String> addresses = new ArrayList<>();
        for (String profile : profiles) {
            addresses.add(url.pageOf(profile));
        }
        tidalPrepare.accept(addresses);
        Map<String, Integer> promising = new HashMap<>();
        for (String profile : profiles) {
            String page = pageOf(profile);
            see(profile, page);
            try {
                List<Map<String, Object>> releases = ArtistPage.releases(page);
                if (releases == null) {
                    continue;
                }
                if (releases.isEmpty() && ArtistPage.topTracks(page).isEmpty()) {
                    finding.emptyProfiles.add(profile);
                    continue;
                }
                List<Item> there = new ArrayList<>();
                int fitting = 0;
                for (Map<String, Object> release : releases) {
                    Item item = new Item(release);
                    there.add(item);
                    fitting += fitting(item, plausible) == null ? 0 : 1;
                }
                strangers.put(profile, there);
                if (fitting > 0) {
                    promising.put(profile, fitting);
                }
            } catch (RuntimeException malformed) {
                // Not one of the usual pages.
            }
        }
        List<String> best = new ArrayList<>(promising.keySet());
        Collections.sort(best, (a, b) -> !promising.get(a).equals(promising.get(b))
                ? promising.get(b) - promising.get(a) : a.compareTo(b));
        for (String profile : best) {
            addDonor(profile, plausible, donors, found);
        }
        return listed != null;
    }

    /** Joint albums that TIDAL files under the other artist only. */
    private void takeFromCoArtists(List<Release> plausible, Set<String> shown) {
        List<String> profiles = new ArrayList<>(underOthers.keySet());
        for (String profile : profiles.subList(0, Math.min(MAX_CO_ARTISTS, profiles.size()))) {
            List<Map<String, Object>> releases =
                    ArtistProfile.readReleases(pageOf(profile), profile, url, tidalGet, new ArrayList<>());
            List<Item> candidates = new ArrayList<>();
            for (Map<String, Object> release : releases == null ? new ArrayList<Map<String, Object>>() : releases) {
                if (underOthers.get(profile).contains(ArtistPage.id(release))) {
                    candidates.add(new Item(release));
                }
            }
            askAll(candidates);
            for (Item item : candidates) {
                if (belongs(item, plausible, shown)) {
                    finding.added.add(item.release);
                    finding.notes.add("took " + ArtistPage.text(item.release, "title") + " from its other artist");
                }
            }
        }
    }

    /** Whatever else is on profiles of this name, so that the user can add it by hand. */
    private void leaveOutTheRest(Collection<Source> sources) {
        Set<String> known = new HashSet<>();
        for (Item item : items) {
            known.add(item.id);
        }
        for (Map<String, Object> release : finding.added) {
            known.add(ArtistPage.id(release));
        }
        List<Item> rest = new ArrayList<>();
        for (Source source : sources) {
            rest.addAll(source.foreign);
        }
        for (List<Item> there : strangers.values()) {
            rest.addAll(there);
        }
        // What the user has chosen must not fall out of the list.
        Collections.sort(rest, (a, b) -> Boolean.compare(finding.shownReleases.contains(b.id), finding.shownReleases.contains(a.id)));
        for (Item item : rest) {
            if (finding.releasesLeftOut.size() < MOST_RELEASES_LEFT_OUT && known.add(item.id)) {
                finding.releasesLeftOut.add(item.release);
            }
        }
    }

    /**
     * What the artist leads at Apple, in a genre or on a label that fits the releases here. Apple also
     * mixes up artists of the same name, mostly as guests on other people's songs.
     */
    private List<Release> plausibleReleases(Set<String> shown, Set<String> elsewhere) {
        Map<String, Integer> genres = new HashMap<>();
        Set<String> labels = new HashSet<>();
        int known = 0;
        for (Item item : items) {
            if (!shown.contains(item.group)) {
                continue;
            }
            Release r = item.apple != null ? item.apple : artists.get(item.group).find(item.data);
            labels.addAll(item.labels);
            if (r != null) {
                labels.addAll(ArtistClues.labels(r.copyright, name.key()));
                genres.merge(ArtistClues.genre(r.genre), 1, Integer::sum);
                known++;
            }
        }
        genres.remove("");
        Set<String> partners = partnersAtApple(shown);
        List<Release> out = new ArrayList<>();
        for (String key : shown) {
            for (Release r : artists.get(key).releases()) {
                // One misfiled release must not open the door for a whole genre. Without any release
                // here there is nothing to compare with.
                boolean fits = elsewhere.contains(key) || genres.getOrDefault(ArtistClues.genre(r.genre), 0) * 10 >= Math.max(1, known);
                boolean sameLabel = ArtistClues.overlap(labels, ArtistClues.labels(r.copyright, name.key()));
                if (r.artistId.equals(key) ? fits || sameLabel
                        : name.isPartOf(r.credit) && (sameLabel || fits && ArtistClues.overlap(partners, name.othersIn(r.credit)))) {
                    out.add(r);
                }
            }
        }
        return out;
    }

    /**
     * Who certainly works with the artist, by name. Apple often files a song under the wrong artist of the
     * name when somebody else is named first. With a whole album by just the two of them that does not happen.
     */
    private Set<String> partnersAtApple(Set<String> shown) {
        Set<String> out = new HashSet<>();
        for (String key : shown) {
            for (Release r : artists.get(key).releases()) {
                Set<String> others = name.othersIn(r.credit);
                if (r.artistId.equals(key)
                        || name.isPartOf(r.credit) && others.size() == 1 && r.tracks >= ArtistAlbumMatcher.MIN_ALBUM_TRACKS) {
                    out.addAll(others);
                }
            }
        }
        for (Item item : items) {
            List<Object> credited = shown.contains(item.group) ? Json.arr(item.data, "artists") : null;
            for (Object o : credited == null ? Collections.emptyList() : credited) {
                String partner = Json.str(ArtistAlbumMatcher.asMap(o), "name", "");
                if (!name.is(partner)) {
                    out.add(ArtistAlbumMatcher.normalizeTitle(partner));
                }
            }
        }
        out.remove("");
        out.remove("variousartists");
        return out;
    }

    private String searchFor(Release r) {
        // Whoever is named first is the one TIDAL surely lists it under.
        String first = name.isCredited(r.credit) ? finding.name : r.credit.split("\\s*(?:,|&)\\s*", 2)[0];
        return url.search("ALBUMS", first + " " + r.name.replaceAll("\\s*[(\\[].*$", ""));
    }

    private Set<String> profilesWith(Release r) {
        Set<String> out = new LinkedHashSet<>();
        List<Object> albums = null;
        try {
            albums = Json.arr(Json.obj(Json.parseObject(tidalGet.apply(searchFor(r))), "albums"), "items");
        } catch (RuntimeException malformed) {
            // Handled below.
        }
        if (albums == null) {
            finding.complete = false;
            return out;
        }
        for (Object o : albums) {
            Map<String, Object> album = ArtistAlbumMatcher.asMap(o);
            List<Object> credits = Json.arr(album, "artists");
            if (credits == null || !r.isSameAs(album)) {
                continue;
            }
            boolean named = false;
            for (Object c : credits) {
                Map<String, Object> credit = ArtistAlbumMatcher.asMap(c);
                if (name.isPartOf(Json.str(credit, "name", ""))) {
                    named = true;
                    out.add(Json.str(credit, "id", ""));
                }
            }
            String first = credits.isEmpty() ? "" : Json.str(ArtistAlbumMatcher.asMap(credits.get(0)), "id", "");
            if (!named && !first.isEmpty() && !name.isCredited(r.credit)) {
                underOthers.computeIfAbsent(first, id -> new HashSet<>()).add(Json.str(album, "id", ""));
            }
        }
        out.remove(url.artistId);
        out.remove("");
        return out;
    }

    private boolean belongs(Item item, List<Release> plausible, Set<String> shown) {
        if (item.apple != null) {
            return isBy(shown, item.apple);
        }
        for (Release r : plausible) {
            // Same title and length can still be somebody else's.
            if (r.isSameAs(item.data) && (sameDay(r.date, Json.str(item.data, "releaseDate", ""))
                    || ArtistClues.overlap(item.labels, ArtistClues.labels(r.copyright, name.key())))) {
                return true;
            }
        }
        return false;
    }

    private Source take(String profile, Donor donor, List<Release> plausible, Set<String> shown, ArtistSongs songs) {
        Set<String> known = new HashSet<>();
        for (Item item : items) {
            known.add(item.id);
            // What is hidden here may well be somebody else's album of the same title.
            if (item.group == null || shown.contains(item.group)) {
                known.add(item.edition());
            }
        }
        for (Map<String, Object> release : finding.added) {
            known.add(ArtistPage.id(release));
            known.add(new Item(release).edition());
        }
        List<Item> candidates = new ArrayList<>(donor.matching);
        candidates.removeIf(item -> known.contains(item.id) || known.contains(item.edition()));
        int here = donor.matching.size() - candidates.size();
        candidates.addAll(donor.similar);
        candidates.removeIf(item -> known.contains(item.id) || known.contains(item.edition()));
        // The barcode has the last word.
        askAll(candidates);
        List<Item> taken = new ArrayList<>();
        for (Item item : candidates) {
            if (belongs(item, plausible, shown)) {
                taken.add(item);
            }
        }
        int agreeing = here + taken.size();
        Source source = new Source(donor.page,
                agreeing >= MIN_FOR_WHOLE_PROFILE && ArtistClues.isClear(agreeing, donor.all.size()));
        if (source.clear) {
            // Clearly the same artist, so what Apple does not list belongs here as well.
            List<Item> rest = new ArrayList<>(donor.all);
            rest.removeAll(donor.matching);
            rest.removeAll(donor.similar);
            rest.removeIf(item -> known.contains(item.id) || known.contains(item.edition()));
            askAll(rest);
            for (Item item : rest) {
                if (item.apple == null || isBy(shown, item.apple)
                        || !name.isCredited(item.apple.credit)) {
                    taken.add(item);
                }
            }
        }
        for (Item item : donor.all) {
            if (finding.shownReleases.contains(item.id) && !known.contains(item.id) && !taken.contains(item)) {
                taken.add(item);
            }
        }
        finding.notes.add("profile " + profile + ": took " + taken.size() + " of " + donor.all.size());
        Set<String> takenIds = new HashSet<>();
        for (Item item : taken) {
            finding.added.add(item.release);
            takenIds.add(item.id);
        }
        for (Item item : donor.all) {
            if (!takenIds.contains(item.id) && !known.contains(item.id) && !known.contains(item.edition())) {
                source.foreign.add(item);
            } else {
                source.known.add(item.id);
            }
        }
        if (takenIds.isEmpty() && songs == null) {
            return source;
        }
        for (Map<String, Object> track : ArtistProfile.readTracks(donor.page, profile, url, tidalGet)) {
            if (takenIds.contains(ArtistPage.albumIdOf(track)) || songs != null && songs.has(track)) {
                finding.addedTracks.add(track);
            }
        }
        return source;
    }

    /** Whether a profile can be swapped for this one without anybody else's music getting lost. */
    private boolean hasOnlyOurs(Source source) {
        if (source.clear) {
            return true;
        }
        boolean others = !source.foreign.isEmpty() || source.listed > 0 && source.ours * 2 < source.listed;
        try {
            Set<String> ours = new HashSet<>();
            for (Map<String, Object> release : finding.added) {
                ours.add(ArtistPage.id(release));
            }
            List<Map<String, Object>> releases = ArtistPage.releases(source.page);
            for (Map<String, Object> release : releases == null ? new ArrayList<Map<String, Object>>() : releases) {
                others |= !ours.contains(ArtistPage.id(release)) && !source.known.contains(ArtistPage.id(release));
            }
            return !others && releases != null;
        } catch (RuntimeException malformed) {
            return false;
        }
    }

    // ---- 5. Songs and albums by others ----

    /**
     * TIDAL files a guest song under any profile of the artist's name. So all known profiles are looked
     * through, and for songs that none of them has, TIDAL's search may lead to one more.
     */
    private void collectGuestSongs(String page, Set<String> shown, Map<String, Source> sources, ArtistSongs songs) {
        List<ArtistSongs.Song> missing = songs.guests(shown);
        if (missing.isEmpty() && sources.isEmpty() && !finding.mixed) {
            // Then the only thing to do is to leave out songs from releases that are hidden.
            finding.creditsKnown = true;
            return;
        }
        ArtistCredits.Reader own = reader(ArtistCredits.CREDITS, url.artistId);
        boolean all = finding.mixed || !sources.isEmpty();
        if (all) {
            prepareLists(ArtistCredits.CREDITS, sources.keySet());
        }
        own.read(all ? ArtistCredits.MOST_PARTS : PARTS_TO_LOOK, null);
        finding.unknownLayout = own.unknownLayout;
        if (!own.isReadable() && own.unknownLayout != null) {
            finding.notes.add("the credits have an unknown layout");
            return;
        }
        Map<String, ArtistCredits.Reader> credits = new LinkedHashMap<>();
        for (String profile : sources.keySet()) {
            credits.put(profile, reader(ArtistCredits.CREDITS, profile).read(ArtistCredits.MOST_PARTS, null));
        }
        List<Map<String, Object>> found = new ArrayList<>(own.entries());
        for (ArtistCredits.Reader reader : credits.values()) {
            found.addAll(reader.entries());
        }
        removeFound(missing, found);
        // The most popular part of a list that many artists share may have none of the songs.
        if (finding.mixed) {
            readOn(own, missing);
        }
        for (Map.Entry<String, ArtistCredits.Reader> reader : credits.entrySet()) {
            if (!sources.get(reader.getKey()).clear) {
                readOn(reader.getValue(), missing);
            }
        }
        // No need to search for what is at least among the popular tracks of a known profile.
        removeFound(missing, finding.tracks);
        removeFound(missing, finding.addedTracks);
        List<ArtistSongs.Song> searchedInVain = new ArrayList<>();
        for (String profile : sources.size() < MAX_DONORS ? profilesWithSongs(missing, searchedInVain)
                : Collections.<String>emptySet()) {
            if (sources.containsKey(profile) || sources.size() == MAX_DONORS || isNamesakes(profile, shown)) {
                continue;
            }
            String theirs = pageOf(profile);
            if (theirs == null) {
                continue;
            }
            sources.put(profile, new Source(theirs, false));
            credits.put(profile, reader(ArtistCredits.CREDITS, profile).read(ArtistCredits.MOST_PARTS, null));
            for (Map<String, Object> track : ArtistProfile.readTracks(theirs, profile, url, tidalGet)) {
                if (songs.has(track)) {
                    finding.addedTracks.add(track);
                }
            }
            removeFound(missing, credits.get(profile).entries());
            finding.notes.add("profile " + profile + " has guest songs");
        }
        searchedInVain.removeIf(song -> !missing.contains(song));
        if (!searchedInVain.isEmpty()) {
            Set<String> titles = new LinkedHashSet<>();
            for (ArtistSongs.Song song : searchedInVain) {
                titles.add(song.credit + ": " + song.title);
            }
            finding.notes.add("searched for and not found on TIDAL: " + titles);
        }
        // TIDAL may have no list at all for a profile without any credits.
        finding.creditsKnown = own.isReadable();
        for (ArtistCredits.Reader reader : credits.values()) {
            finding.creditsKnown |= reader.isReadable();
        }
        if (!finding.creditsKnown || sources.isEmpty() && !finding.mixed) {
            return;
        }
        own.read(ArtistCredits.MOST_PARTS, null);

        Proof proof = new Proof(songs, sources.values());
        proof.learnFrom(own.entries(), !finding.mixed);
        for (Map.Entry<String, ArtistCredits.Reader> reader : credits.entrySet()) {
            proof.learnFrom(reader.getValue().entries(), sources.get(reader.getKey()).clear);
        }
        proof.ready();

        // On a profile with a clear owner, TIDAL's own list stays as it is and only needs the rest.
        Set<String> known = new HashSet<>();
        Map<String, Set<String>> albums = new HashMap<>();
        if (finding.mixed) {
            // Nothing to sort out when the user wants to see everybody.
            albums.put(url.artistId, addCredits(url.artistId, own, finding.hidden() == 0, null, proof, known));
        } else {
            for (Map<String, Object> track : own.entries()) {
                known.add(ArtistPage.id(track));
                known.add(version(track));
            }
        }
        for (Map.Entry<String, ArtistCredits.Reader> reader : credits.entrySet()) {
            albums.put(reader.getKey(),
                    addCredits(reader.getKey(), reader.getValue(), sources.get(reader.getKey()).clear,
                            sources.get(reader.getKey()), proof, known));
        }
        addAlbums(sources, proof, albums);
        List<Map<String, Object>> ordered = new ArrayList<>(finding.credits);
        if (!finding.mixed) {
            ordered.addAll(0, own.entries());
        }
        Collections.sort(ordered, (a, b) -> ArtistCredits.order(a, b, false));
        for (Map<String, Object> track : ordered) {
            finding.creditOrder.add(ArtistPage.id(track));
        }
        addPopularTracks(own, credits);
        finding.notes.add("credits: " + (finding.mixed ? finding.credits(url.artistId) + " of " : "") + own.entries().size()
                + " here, " + finding.addedSongs() + " from other profiles; on " + finding.appearsOn.size() + " more albums");
        for (String moduleId : new String[]{ArtistCredits.CREDITS, ArtistCredits.APPEARS_ON}) {
            for (Source source : sources.values()) {
                Map<String, Object> row = ArtistPage.emptyRow(page, moduleId) == null && !finding.emptyRows.containsKey(moduleId)
                        ? ArtistPage.emptyRow(source.page, moduleId) : null;
                if (row != null) {
                    finding.emptyRows.put(moduleId, row);
                }
            }
        }
    }

    private static void removeFound(List<ArtistSongs.Song> missing, Collection<Map<String, Object>> found) {
        missing.removeIf(song -> {
            for (Map<String, Object> track : found) {
                if (song.is(ArtistPage.data(track))) {
                    return true;
                }
            }
            return false;
        });
    }

    /** Goes further down a list as long as songs are missing. */
    private static void readOn(ArtistCredits.Reader reader, List<ArtistSongs.Song> missing) {
        while (!missing.isEmpty() && reader.isReadable() && reader.hasMore() && reader.parts() < ArtistCredits.DEEP_PARTS) {
            reader.read(reader.parts() + 3, null);
            removeFound(missing, reader.entries());
        }
    }

    /**
     * Songs from the credits that the artist performs belong among the popular tracks as well. The entries
     * for those come from TIDAL's lists of popular tracks, because the ones of the credits lack something.
     */
    private void addPopularTracks(ArtistCredits.Reader own, Map<String, ArtistCredits.Reader> credits) {
        Map<String, ArtistCredits.Reader> readers = new LinkedHashMap<>(credits);
        if (finding.mixed) {
            readers.put(url.artistId, own);
        }
        Set<String> known = new HashSet<>();
        for (Map<String, Object> track : finding.addedTracks) {
            known.add(ArtistPage.id(track));
        }
        for (Map<String, Object> track : finding.tracks) {
            if (!finding.mixed || finding.ownSongs.contains(ArtistPage.id(track))) {
                known.add(ArtistPage.id(track));
            }
        }
        for (Map.Entry<String, ArtistCredits.Reader> reader : readers.entrySet()) {
            Set<String> ids = finding.creditIds.getOrDefault(reader.getKey(), Collections.<String>emptySet());
            Set<String> wanted = new HashSet<>();
            double least = 1;
            for (Map<String, Object> track : reader.getValue().entries()) {
                String id = ArtistPage.id(track);
                if (ids.contains(id) && !known.contains(id) && isPerforming(track)) {
                    wanted.add(id);
                    least = Math.min(least, ArtistPage.popularity(track));
                }
            }
            if (wanted.isEmpty()) {
                continue;
            }
            ArtistCredits.Reader tracks = reader(ArtistPage.TRACKS, reader.getKey());
            tracks.setLeastPopular(least - 0.02);
            for (Map<String, Object> track : tracks.read(ArtistCredits.MOST_PARTS, wanted).entries()) {
                String id = ArtistPage.id(track);
                if (!wanted.contains(id)) {
                    continue;
                }
                if (reader.getKey().equals(url.artistId)) {
                    finding.ownSongs.add(id);
                    finding.tracks.add(track);
                } else {
                    finding.addedTracks.add(track);
                }
            }
        }
    }

    /** Not only a writer or producer. */
    private boolean isPerforming(Map<String, Object> track) {
        List<Object> credited = Json.arr(ArtistPage.data(track), "artists");
        for (Object o : credited == null ? Collections.emptyList() : credited) {
            if (name.is(Json.str(ArtistAlbumMatcher.asMap(o), "name", ""))) {
                return true;
            }
        }
        return false;
    }

    private ArtistCredits.Reader reader(String moduleId, String profile) {
        return new ArtistCredits.Reader(moduleId, profile, url, tidalGet, tidalPrepare);
    }

    /** Every list has at least one part, so these can be loaded at once. */
    private void prepareLists(String moduleId, Set<String> profiles) {
        List<String> first = new ArrayList<>();
        first.add(reader(moduleId, url.artistId).address(0));
        for (String profile : profiles) {
            first.add(reader(moduleId, profile).address(0));
        }
        tidalPrepare.accept(first);
    }

    /** What shows that a song on which some artist of this name is credited is the shown artist's. */
    private final class Proof {
        private final ArtistSongs songs;
        final Set<String> ownAlbums = new HashSet<>();
        final Set<String> foreignAlbums = new HashSet<>();
        /** Artists who work with the shown one, and those who do with namesakes. */
        private final Set<String> partners = new HashSet<>();
        private final Set<String> partnersOfOthers = new HashSet<>();

        Proof(ArtistSongs songs, Collection<Source> sources) {
            this.songs = songs;
            List<Map<String, Object>> own = new ArrayList<>(finding.added);
            List<Map<String, Object>> foreign = new ArrayList<>();
            for (ArtistFinding.Group group : finding.groups) {
                (group.shown ? own : foreign).addAll(group.releases);
            }
            for (Source source : sources) {
                for (Item item : source.foreign) {
                    foreign.add(item.release);
                }
            }
            for (Map<String, Object> release : own) {
                ownAlbums.add(ArtistPage.id(release));
                partners.addAll(partnersOn(release));
            }
            for (Map<String, Object> release : foreign) {
                foreignAlbums.add(ArtistPage.id(release));
                partnersOfOthers.addAll(partnersOn(release));
            }
            foreignAlbums.removeAll(ownAlbums);
        }

        /** Whoever is on a song that is certainly the artist's works with the artist. */
        void learnFrom(Collection<Map<String, Object>> tracks, boolean trusted) {
            for (Map<String, Object> track : tracks) {
                String album = ArtistPage.albumIdOf(track);
                if (!foreignAlbums.contains(album) && (trusted || ownAlbums.contains(album) || songs.has(track))) {
                    partners.addAll(partnersOn(track));
                }
            }
        }

        void ready() {
            partners.removeAll(partnersOfOthers);
        }

        boolean isOurs(Map<String, Object> track, boolean trusted) {
            String album = ArtistPage.albumIdOf(track);
            return !foreignAlbums.contains(album) && (trusted || ownAlbums.contains(album) || songs.has(track)
                    || ArtistClues.overlap(partners, partnersOn(track)));
        }
    }

    /** The other artists on a release or song. Every profile of the artist's own name is left out. */
    private Set<String> partnersOn(Map<String, Object> entry) {
        Set<String> out = new HashSet<>();
        List<Object> credited = Json.arr(ArtistPage.data(entry), "artists");
        for (Object o : credited == null ? Collections.emptyList() : credited) {
            Map<String, Object> artist = ArtistAlbumMatcher.asMap(o);
            if (!name.is(Json.str(artist, "name", ""))) {
                out.add(Json.str(artist, "id", ""));
            }
        }
        out.remove("");
        out.remove(VARIOUS_ARTISTS);
        return out;
    }

    /** Who else is on a song. */
    private String by(Map<String, Object> track) {
        List<String> out = new ArrayList<>();
        List<Object> credited = Json.arr(ArtistPage.data(track), "artists");
        for (Object o : credited == null ? Collections.emptyList() : credited) {
            String artist = Json.str(ArtistAlbumMatcher.asMap(o), "name", "");
            if (!name.is(artist)) {
                out.add(artist);
            }
        }
        return String.join(", ", out);
    }

    /** The same for a second upload of a song, but not for another quality or an explicit version. */
    private static String version(Map<String, Object> track) {
        Map<String, Object> data = ArtistPage.data(track);
        return ArtistAlbumMatcher.normalizeTitle(ArtistPage.text(track, "title")) + "/"
                + Json.str(data, "duration", "") + "/" + Json.str(data, "explicit", "") + "/"
                + Json.arr(data, "audioModes") + "/" + Json.obj(data, "mediaMetadata");
    }

    /** @return IDs of the albums that the artist's songs on this list are on */
    private Set<String> addCredits(
            String profile, ArtistCredits.Reader reader, boolean trusted, Source source, Proof proof, Set<String> known) {
        Set<String> albums = new HashSet<>();
        Set<String> ids = new LinkedHashSet<>();
        Set<String> versions = new HashSet<>();
        for (Map<String, Object> track : reader.entries()) {
            boolean ours = proof.isOurs(track, trusted);
            if (source != null) {
                source.listed++;
                source.ours += ours ? 1 : 0;
            }
            if (!ours && !finding.shownSongs.contains(ArtistPage.id(track))) {
                if (!known.contains(ArtistPage.id(track)) && finding.leftOut.size() < MOST_LEFT_OUT) {
                    finding.leaveOut(track, by(track), profile);
                }
                continue;
            }
            albums.add(ArtistPage.albumIdOf(track));
            if (!known.contains(ArtistPage.id(track)) && !known.contains(version(track))) {
                ids.add(ArtistPage.id(track));
                versions.add(version(track));
                if (ArtistCredits.isEntry(track)) {
                    finding.credits.add(track);
                }
            }
        }
        known.addAll(ids);
        known.addAll(versions);
        if (!ids.isEmpty()) {
            finding.creditIds.put(profile, ids);
        }
        return albums;
    }

    /** @param albums IDs of albums by others that have a song with the artist, by the profile that lists the song */
    private void addAlbums(Map<String, Source> sources, Proof proof, Map<String, Set<String>> albums) {
        Set<String> all = new HashSet<>();
        for (Set<String> some : albums.values()) {
            some.removeAll(proof.ownAlbums);
            all.addAll(some);
        }
        Set<String> profiles = new LinkedHashSet<>();
        for (Map.Entry<String, Source> source : sources.entrySet()) {
            if (source.getValue().clear || !albums.get(source.getKey()).isEmpty()) {
                profiles.add(source.getKey());
            }
        }
        if (profiles.isEmpty() && all.isEmpty()) {
            return;
        }
        prepareLists(ArtistCredits.APPEARS_ON, profiles);
        ArtistCredits.Reader own = reader(ArtistCredits.APPEARS_ON, url.artistId)
                .read(MOST_ALBUM_PARTS, albums.get(url.artistId));
        Set<String> known = new HashSet<>(proof.ownAlbums);
        for (Map<String, Object> album : own.entries()) {
            if (!finding.mixed) {
                known.add(ArtistPage.id(album));
            } else if (all.contains(ArtistPage.id(album)) && known.add(ArtistPage.id(album))) {
                finding.appearsOn.add(album);
            }
        }
        for (String profile : profiles) {
            boolean clear = sources.get(profile).clear;
            Set<String> wanted = new HashSet<>(albums.get(profile));
            wanted.removeAll(known);
            if (!clear && wanted.isEmpty()) {
                continue;
            }
            ArtistCredits.Reader theirs = reader(ArtistCredits.APPEARS_ON, profile)
                    .read(MOST_ALBUM_PARTS, clear ? null : wanted);
            for (Map<String, Object> album : theirs.entries()) {
                String id = ArtistPage.id(album);
                if ((clear ? !proof.foreignAlbums.contains(id) : all.contains(id)) && known.add(id)) {
                    finding.appearsOn.add(album);
                }
            }
        }
    }

    /** Whether it is settled that a profile belongs to somebody else of the same name. */
    private boolean isNamesakes(String profile, Set<String> shown) {
        boolean others = false;
        for (Map.Entry<String, Set<String>> home : homes.entrySet()) {
            if (home.getValue().contains(profile)) {
                if (shown.contains(home.getKey())) {
                    return false;
                }
                others = true;
            }
        }
        return others;
    }

    /** Other profiles of this name that TIDAL credits for some of the songs. */
    private Set<String> profilesWithSongs(List<ArtistSongs.Song> songs, List<ArtistSongs.Song> inVain) {
        Map<String, ArtistSongs.Song> searches = new LinkedHashMap<>();
        int amount = Math.min(MAX_SONG_SEARCHES, songs.size());
        for (int i = 0; i < amount; i++) {
            ArtistSongs.Song song = songs.get(i * songs.size() / amount);
            searches.put(url.search("TRACKS", song.searchText()), song);
        }
        tidalPrepare.accept(new ArrayList<>(searches.keySet()));
        int found = 0;
        Set<String> out = new LinkedHashSet<>();
        for (Map.Entry<String, ArtistSongs.Song> search : searches.entrySet()) {
            List<Object> tracks = null;
            try {
                tracks = Json.arr(Json.obj(Json.parseObject(tidalGet.apply(search.getKey())), "tracks"), "items");
            } catch (RuntimeException malformed) {
                // Nobody has asked for these songs, so they are not worth another check.
            }
            int before = found;
            for (Object o : tracks == null ? Collections.emptyList() : tracks) {
                Map<String, Object> track = ArtistAlbumMatcher.asMap(o);
                List<Object> credited = Json.arr(track, "artists");
                if (credited == null || !search.getValue().is(track)) {
                    continue;
                }
                for (Object c : credited) {
                    Map<String, Object> artist = ArtistAlbumMatcher.asMap(c);
                    if (name.is(Json.str(artist, "name", ""))) {
                        out.add(Json.str(artist, "id", ""));
                        found++;
                    }
                }
            }
            if (found == before && tracks != null) {
                inVain.add(search.getValue());
            }
        }
        out.remove(url.artistId);
        out.remove("");
        return out;
    }

    private boolean isBy(Set<String> keys, Release r) {
        for (String key : keys) {
            if (artists.get(key).owns(r)) {
                return true;
            }
        }
        return false;
    }

    private void askAll(Collection<Item> some) {
        List<Item> open = new ArrayList<>();
        for (Item item : some) {
            if (item.barcode != null && !item.asked && !recall(item)) {
                open.add(item);
            }
        }
        while (!open.isEmpty()) {
            if (!ask(new ArrayList<>(open.subList(0, Math.min(open.size(), barcodesPerCall))), store)) {
                return;
            }
            open.removeIf(item -> item.asked);
        }
    }

    private static boolean sameDay(String a, String b) {
        return a.length() >= 10 && b.length() >= 10 && a.substring(0, 10).equals(b.substring(0, 10));
    }

    private String apple(String query, String country) {
        return appleGet.apply(addressAtApple(query, country));
    }

    private static String addressAtApple(String query, String country) {
        return "https://itunes.apple.com/lookup?" + query + "&country=" + country;
    }
}
