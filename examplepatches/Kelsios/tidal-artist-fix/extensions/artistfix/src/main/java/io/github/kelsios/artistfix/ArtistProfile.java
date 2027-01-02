package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Reads everything about one TIDAL profile: the page and the complete lists behind it. */
final class ArtistProfile {

    /** Enough for 500 singles. */
    private static final int MOST_PARTS = 10;

    private ArtistProfile() {
    }

    /** The calls that {@link #readReleases} will most likely make, so they can be made at once. */
    static List<String> addresses(String artistId, ArtistPageUrl url) {
        return Arrays.asList(
                url.pageOf(artistId),
                url.rowOf(ArtistPage.viewAll(ArtistPage.ALBUMS, artistId)),
                url.rowOf(ArtistPage.viewAll(ArtistPage.SINGLES, artistId)));
    }

    /**
     * @param unreadable receives "View all" links that could not be read, which is tolerated
     * @return null when the page itself cannot be read
     */
    static List<Map<String, Object>> readReleases(
            String page,
            String artistId,
            ArtistPageUrl url,
            Function<String, String> tidalGet,
            List<String> unreadable
    ) {
        List<Map<String, Object>> onPage;
        List<String> links;
        try {
            onPage = ArtistPage.releases(page);
            if (onPage == null) {
                return null;
            }
            links = ArtistPage.linksToMore(page, artistId);
        } catch (RuntimeException malformed) {
            return null;
        }
        Map<String, Map<String, Object>> byId = new LinkedHashMap<>();
        for (Map<String, Object> release : onPage) {
            byId.put(ArtistPage.id(release), release);
        }
        boolean gaps = false;
        for (String link : links) {
            int offset = 0;
            for (int part = 0; part < MOST_PARTS; part++) {
                List<Map<String, Object>> more = null;
                try {
                    more = ArtistPage.releasesOfRow(tidalGet.apply(url.rowOf(link, offset)));
                } catch (RuntimeException malformed) {
                    // Handled below.
                }
                if (more == null) {
                    unreadable.add(link);
                    gaps = true;
                    break;
                }
                int before = byId.size();
                for (Map<String, Object> release : more) {
                    byId.putIfAbsent(ArtistPage.id(release), release);
                }
                // Fewer than a full part is the end. Nothing new means that TIDAL ignores the offset.
                if (more.size() < ArtistPageUrl.PART || part > 0 && byId.size() == before) {
                    break;
                }
                offset += more.size();
            }
        }
        if (gaps) {
            for (Map<String, Object> release : ArtistPage.popularReleases(page)) {
                byId.putIfAbsent(ArtistPage.id(release), release);
            }
        }
        return new ArrayList<>(byId.values());
    }

    /** Never null: popular tracks are a bonus and must not stop the albums from being corrected. */
    static List<Map<String, Object>> readTracks(
            String page,
            String artistId,
            ArtistPageUrl url,
            Function<String, String> tidalGet
    ) {
        List<Map<String, Object>> tracks = new ArrayList<>();
        try {
            tracks.addAll(ArtistPage.topTracks(page));
            String link = ArtistPage.linkToTracks(page, artistId);
            List<Map<String, Object>> all = link == null ? null : ArtistPage.tracksOfRow(tidalGet.apply(url.rowOf(link)));
            if (all != null) {
                tracks.addAll(all);
            }
        } catch (RuntimeException malformed) {
            // Use what was read so far.
        }
        return tracks;
    }
}
