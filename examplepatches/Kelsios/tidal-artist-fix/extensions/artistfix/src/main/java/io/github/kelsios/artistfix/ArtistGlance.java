package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A quick look at several TIDAL profiles of the same name: whose music is on each of them? One call to
 * TIDAL per profile and a single one to Apple, so that a search can list every artist once right away.
 * Only the full check decides what a page shows. Pure Java.
 */
final class ArtistGlance {

    /** What one lookup at Apple may hold. */
    private static final int BARCODES = 25;

    /** Apple's ID of the artist who clearly owns the profile, or "" when that is not clear. */
    final String artist;
    /** How many releases the page shows. None at all means that the profile is of no use. */
    final int releases;

    ArtistGlance(String artist, int releases) {
        this.artist = artist;
        this.releases = releases;
    }

    /**
     * @param profiles TIDAL artist IDs
     * @param written  the name they share
     * @param url      any artist's page
     * @return what could be found out; a profile that could not be read is missing
     */
    static Map<String, ArtistGlance> at(
            List<String> profiles,
            String written,
            ArtistPageUrl url,
            String store,
            Function<String, String> tidalGet,
            Consumer<List<String>> tidalPrepare,
            Function<String, String> appleGet
    ) {
        ArtistName name = new ArtistName(written);
        List<String> addresses = new ArrayList<>();
        for (String profile : profiles) {
            addresses.add(url.pageOf(profile));
        }
        tidalPrepare.accept(addresses);
        Map<String, List<Map<String, Object>>> found = new LinkedHashMap<>();
        Map<String, ArtistGlance> out = new HashMap<>();
        for (String profile : profiles) {
            String page = tidalGet.apply(url.pageOf(profile));
            try {
                List<Map<String, Object>> releases = ArtistPage.releases(page);
                if (releases != null && !releases.isEmpty()) {
                    found.put(profile, releases);
                } else if (releases != null) {
                    // Songs alone do not say whose they are, but there is something.
                    out.put(profile, new ArtistGlance("", ArtistPage.topTracks(page).isEmpty() ? 0 : 1));
                }
            } catch (RuntimeException malformed) {
                // Then nothing is known about this one.
            }
        }
        if (found.isEmpty()) {
            return out;
        }
        Map<String, List<Map<String, Object>>> samples = new LinkedHashMap<>();
        Set<String> barcodes = new LinkedHashSet<>();
        int each = Math.max(1, BARCODES / found.size());
        for (Map.Entry<String, List<Map<String, Object>>> profile : found.entrySet()) {
            List<Map<String, Object>> all = profile.getValue();
            List<Map<String, Object>> sample = new ArrayList<>();
            // Spread over the whole page, because a mixed one often has its artists in blocks.
            for (int i = 0; i < Math.min(each, all.size()); i++) {
                Map<String, Object> data = ArtistPage.data(all.get(i * all.size() / Math.min(each, all.size())));
                String barcode = ArtistClues.barcode(Json.str(data, "upc", ""));
                if (barcode != null && barcodes.size() < BARCODES) {
                    barcodes.add(barcode);
                    sample.add(data);
                }
            }
            samples.put(profile.getKey(), sample);
        }
        List<ArtistAlbumMatcher.Release> known = barcodes.isEmpty() ? new ArrayList<>()
                : ArtistAlbumMatcher.releasesIn(appleGet.apply("https://itunes.apple.com/lookup?upc="
                + String.join(",", barcodes) + "&country=" + store));
        if (known == null) {
            return out;
        }
        for (Map.Entry<String, List<Map<String, Object>>> sample : samples.entrySet()) {
            Map<String, Integer> votes = new HashMap<>();
            int all = 0;
            for (Map<String, Object> data : sample.getValue()) {
                for (ArtistAlbumMatcher.Release r : known) {
                    // On joint releases, Apple only gives the ID of whoever is named first.
                    if (name.isCredited(r.credit) && r.hasTitleOf(data)) {
                        votes.merge(r.artistId, 1, Integer::sum);
                        all++;
                        break;
                    }
                }
            }
            String owner = "";
            for (Map.Entry<String, Integer> vote : votes.entrySet()) {
                owner = ArtistClues.isClear(vote.getValue(), all) ? vote.getKey() : owner;
            }
            out.put(sample.getKey(), new ArtistGlance(owner, found.get(sample.getKey()).size()));
        }
        return out;
    }
}
