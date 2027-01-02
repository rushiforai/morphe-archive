package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Looks whether TIDAL has anything new for an artist, wherever it was filed: on the artist's page, on another
 * profile of the same name, or on a new one. That takes one small call for each profile and none to Apple,
 * because a page lists its newest releases first. Only if there is something new, a check is worthwhile.
 * Pure Java.
 */
final class ArtistNews {

    private ArtistNews() {
    }

    /**
     * @param memory what is known. Learns what is there now.
     * @return what is new, for the log, "" when nothing is, or null when the artist's page could not be read
     */
    static String since(ArtistMemory memory, String artistId, String name, ArtistPageUrl url,
                        Function<String, String> tidalGet, Consumer<List<String>> tidalPrepare) {
        List<String> profiles = memory.others(artistId);
        profiles.add(0, artistId);
        List<String> addresses = new ArrayList<>();
        for (String profile : profiles) {
            addresses.add(url.pageOf(profile));
        }
        String search = url.search("ARTISTS", name);
        addresses.add(search);
        tidalPrepare.accept(addresses);

        List<String> news = new ArrayList<>();
        for (String profile : profiles) {
            Set<String> there = releasesOn(tidalGet.apply(url.pageOf(profile)));
            if (there == null && profile.equals(artistId)) {
                return null;
            }
            int fresh = there == null ? 0 : memory.see(profile, there);
            if (fresh > 0) {
                news.add(fresh + (profile.equals(artistId) ? " on the page" : " on profile " + profile));
            }
        }
        Set<String> listed = profilesIn(tidalGet.apply(search), new ArtistName(name));
        if (listed != null) {
            for (String profile : listed) {
                // Without any, the search did not work the last time.
                if (!memory.profiles.isEmpty() && !memory.profiles.contains(profile)) {
                    news.add("new profile " + profile);
                }
            }
            memory.profiles.addAll(listed);
        }
        return String.join(", ", news);
    }

    /** The newest releases on an artist's page, also those by others on which the artist appears, or null. */
    static Set<String> releasesOn(String page) {
        try {
            List<Map<String, Object>> releases = ArtistPage.newest(page);
            if (releases == null) {
                return null;
            }
            Set<String> out = new LinkedHashSet<>();
            for (Map<String, Object> release : releases) {
                out.add(ArtistPage.id(release));
            }
            return out;
        } catch (RuntimeException malformed) {
            return null;
        }
    }

    /** All artists of exactly this name in an answer of TIDAL's search, or null when it cannot be read. */
    static Set<String> profilesIn(String json, ArtistName name) {
        Set<String> out = new LinkedHashSet<>();
        try {
            for (Object o : Json.arr(Json.obj(Json.parseObject(json), "artists"), "items")) {
                Map<String, Object> artist = ArtistAlbumMatcher.asMap(o);
                if (name.is(Json.str(artist, "name", ""))) {
                    out.add(Json.str(artist, "id", ""));
                }
            }
        } catch (RuntimeException malformed) {
            return null;
        }
        out.remove("");
        return out;
    }
}
