package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.kelsios.artistfix.ArtistAlbumMatcher.Release;

/**
 * What a check of an artist leaves behind. Apple's answers make the next check quick, because only what is
 * new has to be looked up. And the releases that TIDAL had on each profile show at a glance whether there
 * is anything new, see {@link ArtistNews}. Not needed while a page loads. Pure Java.
 */
final class ArtistMemory {

    private static final long DAY = 24L * 60L * 60_000L;
    /** Apple corrects mistakes now and then, so after this time everything is looked up again. */
    private static final long KEEP_MS = 60L * DAY;
    /** As long as a release is this new, Apple may simply not have it yet. */
    private static final long NEW_MS = 10L * DAY;
    /** On each profile. A page shows about 30. */
    private static final int MOST_RELEASES = 90;

    /** Country of the Apple store. */
    final String store;
    private final long sinceMs;
    /** Apple's artists of this name who have releases here, and others who only made a record with one of them. */
    final Set<String> artists = new LinkedHashSet<>();
    final Set<String> coArtists = new LinkedHashSet<>();
    /** Those of {@link #artists} that were only found in the store of another country. */
    final Set<String> abroad = new LinkedHashSet<>();
    /** By barcode. */
    private final Map<String, Release> known = new LinkedHashMap<>();
    /** Barcodes that Apple does not have in this country, and those of them that it does not have in another one either. */
    private final Set<String> unknown = new LinkedHashSet<>();
    private final Set<String> unknownAbroad = new LinkedHashSet<>();
    /** TIDAL's profiles, and the releases that have been seen on their pages. */
    final Map<String, Set<String>> pages = new LinkedHashMap<>();
    /** All profiles of this name that TIDAL's search lists. */
    final Set<String> profiles = new LinkedHashSet<>();

    ArtistMemory(String store, long sinceMs) {
        this.store = store;
        this.sinceMs = sinceMs;
    }

    /** What an earlier check found out, as far as it can still be used, to be added to. */
    static ArtistMemory after(ArtistMemory before, String store, long nowMs) {
        boolean useful = before != null && before.store.equals(store) && ArtistBook.age(nowMs, before.sinceMs) < KEEP_MS;
        return new ArtistMemory(store, useful ? before.sinceMs : nowMs);
    }

    /** Whether the answers in {@code before} are still good for a check that writes into this. */
    boolean continues(ArtistMemory before) {
        return before != null && before.store.equals(store) && before.sinceMs == sinceMs;
    }

    boolean isKnown(String barcode) {
        return known.containsKey(barcode) || unknown.contains(barcode);
    }

    /** Null when Apple does not have it. */
    Release release(String barcode) {
        return known.get(barcode);
    }

    /** Whether it makes no sense to look in another country. */
    boolean isSettled(String barcode) {
        return known.containsKey(barcode) || unknownAbroad.contains(barcode);
    }

    /**
     * @param found  null when Apple does not have it
     * @param abroad true when another country has been asked as well
     */
    void remember(String barcode, Release found, boolean abroad) {
        if (found != null) {
            known.put(barcode, found);
            return;
        }
        unknown.add(barcode);
        if (abroad) {
            unknownAbroad.add(barcode);
        }
    }

    /** True for a release of the last days. Its owner may not be clear yet. */
    static boolean isNew(String releaseDate, long nowMs) {
        try {
            return java.time.LocalDate.parse(releaseDate.substring(0, 10)).toEpochDay() * DAY > nowMs - NEW_MS;
        } catch (RuntimeException noDate) {
            return false;
        }
    }

    /**
     * @param ids what is on the profile's page now
     * @return how many of them have never been seen there
     */
    int see(String profile, Collection<String> ids) {
        Set<String> before = pages.get(profile);
        Set<String> all = new LinkedHashSet<>(ids);
        int fresh = 0;
        for (String id : all) {
            fresh += before == null || !before.contains(id) ? 1 : 0;
        }
        // What has gone is remembered as well, because some releases come and go.
        for (String id : before == null ? new HashSet<String>() : before) {
            if (all.size() < MOST_RELEASES) {
                all.add(id);
            }
        }
        pages.put(profile, all);
        return fresh;
    }

    String toJson() {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("store", store);
        root.put("since", sinceMs);
        root.put("artists", artists);
        root.put("coArtists", coArtists);
        root.put("abroad", abroad);
        Map<String, Object> releases = new LinkedHashMap<>();
        for (Map.Entry<String, Release> release : known.entrySet()) {
            releases.put(release.getKey(), release.getValue().toJson());
        }
        root.put("known", releases);
        root.put("unknown", unknown);
        root.put("unknownAbroad", unknownAbroad);
        root.put("pages", pages);
        root.put("profiles", profiles);
        return Json.stringify(root);
    }

    /** @throws RuntimeException when the text is damaged */
    static ArtistMemory fromJson(String json) {
        Map<String, Object> root = Json.parseObject(json);
        ArtistMemory memory = new ArtistMemory(Json.str(root, "store", ""), Json.longVal(root, "since", 0L));
        memory.artists.addAll(ArtistBook.strings(root, "artists", true));
        memory.coArtists.addAll(ArtistBook.strings(root, "coArtists", true));
        memory.abroad.addAll(ArtistBook.strings(root, "abroad", true));
        Map<String, Object> releases = Json.obj(root, "known");
        for (String barcode : releases.keySet()) {
            memory.known.put(barcode, new Release(Json.obj(releases, barcode)));
        }
        memory.unknown.addAll(ArtistBook.strings(root, "unknown", true));
        memory.unknownAbroad.addAll(ArtistBook.strings(root, "unknownAbroad", true));
        Map<String, Object> pages = Json.obj(root, "pages");
        for (String profile : pages.keySet()) {
            memory.pages.put(profile, ArtistBook.strings(pages, profile, true));
        }
        memory.profiles.addAll(ArtistBook.strings(root, "profiles", true));
        return memory;
    }

    /** All profiles with a page that has been seen, except this one. */
    List<String> others(String profile) {
        List<String> out = new ArrayList<>(pages.keySet());
        out.remove(profile);
        return out;
    }
}
