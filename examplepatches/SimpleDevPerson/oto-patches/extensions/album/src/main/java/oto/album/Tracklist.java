package oto.album;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

final class Tracklist {
    private static final Pattern SPACES = Pattern.compile("[\\p{Z}\\s]+");
    private static final Pattern CREDIT_JOIN = Pattern.compile("\\s*[,;&]\\s*|\\s+(?:feat(?:uring)?|ft)\\.?\\s+");

    private Tracklist() {}

    static String normalize(String value) {
        if (value == null) return "";
        String text = Normalizer.normalize(value, Normalizer.Form.NFKC).replace('’', '\'');
        return SPACES.matcher(text).replaceAll(" ").trim().toLowerCase(Locale.ROOT);
    }

    private static Credit trackCredit(String title, String artist) {
        return new Credit(title, CREDIT_JOIN.matcher(normalize(artist)).replaceAll(";"));
    }

    static final class Credit {
        final String title;
        final String artist;

        Credit(String title, String artist) {
            this.title = normalize(title);
            this.artist = normalize(artist);
        }

        boolean valid() { return !title.isEmpty() && !artist.isEmpty(); }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Credit)) return false;
            Credit credit = (Credit) other;
            return title.equals(credit.title) && artist.equals(credit.artist);
        }

        @Override public int hashCode() { return Objects.hash(title, artist); }
    }

    static final class CatalogTrack {
        final String title;
        final String artist;
        final int disc;
        final int number;
        final long duration;

        CatalogTrack(String title, String artist, int number, long duration) {
            this(title, artist, 0, number, duration);
        }

        CatalogTrack(String title, String artist, int disc, int number, long duration) {
            this.title = title;
            this.artist = artist;
            this.disc = disc;
            this.number = number;
            this.duration = duration;
        }
    }

    static final class LocalTrack {
        final long id;
        final Credit credit;
        final int disc;
        final int number;
        final long duration;

        LocalTrack(long id, String title, String artist, int disc, int number, long duration) {
            this.id = id;
            this.credit = trackCredit(title, artist);
            this.disc = disc;
            this.number = number;
            this.duration = duration;
        }
    }

    static final class Addition {
        final int before;
        final CatalogTrack track;
        final LocalTrack local;

        Addition(int before, CatalogTrack track, LocalTrack local) {
            this.before = before;
            this.track = track;
            this.local = local;
        }
    }

    static List<Addition> additions(List<CatalogTrack> catalog, List<LocalTrack> album, List<LocalTrack> library) {
        return additions(catalog, album, ignored -> library);
    }

    static List<Addition> additions(List<CatalogTrack> catalog, List<LocalTrack> album,
                                    Function<Set<String>, List<LocalTrack>> findFiles) {
        Map<Long, Integer> albumPositions = new HashMap<>();
        for (int i = 0; i < album.size(); i++) {
            albumPositions.putIfAbsent(album.get(i).id, i);
        }

        Set<Long> used = new HashSet<>();
        LocalTrack[] anchors = matchAlbum(catalog, album, used);
        if (used.isEmpty()) return Collections.emptyList();

        Set<String> missingTitles = new HashSet<>();
        for (int i = 0; i < catalog.size(); i++) {
            if (anchors[i] == null) missingTitles.add(normalize(catalog.get(i).title));
        }
        if (missingTitles.isEmpty()) return Collections.emptyList();

        Map<Credit, List<LocalTrack>> libraryByCredit = index(findFiles.apply(missingTitles));
        used.addAll(albumPositions.keySet());
        LocalTrack[] files = new LocalTrack[catalog.size()];
        for (int i = 0; i < catalog.size(); i++) {
            if (anchors[i] != null) continue;
            CatalogTrack track = catalog.get(i);
            LocalTrack local = choose(libraryByCredit.get(trackCredit(track.title, track.artist)), track, used, false);
            files[i] = local;
            if (local != null) used.add(local.id);
        }
        boolean descending = trackOrderDescending(album, anchors, albumPositions);
        ArrayList<Addition> additions = new ArrayList<>();
        int before = album.size();
        for (int step = catalog.size() - 1; step >= 0; step--) {
            int i = descending ? catalog.size() - 1 - step : step;
            LocalTrack anchor = anchors[i];
            if (anchor != null) {
                before = albumPositions.get(anchor.id);
                continue;
            }
            additions.add(new Addition(before, catalog.get(i), files[i]));
        }
        java.util.Collections.reverse(additions);
        return additions;
    }

    static int overlap(List<CatalogTrack> catalog, List<LocalTrack> album) {
        Set<Long> used = new HashSet<>();
        matchAlbum(catalog, album, used);
        return used.size();
    }

    private static LocalTrack[] matchAlbum(List<CatalogTrack> catalog, List<LocalTrack> album, Set<Long> used) {
        Map<Credit, List<LocalTrack>> byCredit = index(album);
        LocalTrack[] anchors = new LocalTrack[catalog.size()];
        for (int i = 0; i < catalog.size(); i++) {
            CatalogTrack track = catalog.get(i);
            LocalTrack local = choose(byCredit.get(trackCredit(track.title, track.artist)), track, used, true);
            if (local != null) {
                used.add(local.id);
                anchors[i] = local;
            }
        }
        // Match simplified credits by title and position only among files already in this album.
        for (int i = 0; i < catalog.size(); i++) {
            if (anchors[i] != null) continue;
            LocalTrack local = sameAlbumPosition(catalog, album, catalog.get(i), used);
            if (local != null) {
                used.add(local.id);
                anchors[i] = local;
            }
        }
        return anchors;
    }

    private static Map<Credit, List<LocalTrack>> index(List<LocalTrack> tracks) {
        Map<Credit, List<LocalTrack>> result = new HashMap<>();
        for (LocalTrack track : tracks) {
            if (track.credit.valid()) result.computeIfAbsent(track.credit, key -> new ArrayList<>()).add(track);
        }
        return result;
    }

    private static LocalTrack sameAlbumPosition(List<CatalogTrack> catalog, List<LocalTrack> album,
            CatalogTrack track, Set<Long> used) {
        String title = normalize(track.title);
        if (track.number <= 0 || title.isEmpty() ||
                catalog.stream().filter(entry -> discMatches(entry.disc, track.disc) &&
                        normalize(entry.title).equals(title)).count() != 1) return null;
        for (LocalTrack local : album) {
            if (discMatches(local.disc, track.disc) && local.number == track.number &&
                    local.credit.title.equals(title) && !used.contains(local.id)) return local;
        }
        return null;
    }

    private static LocalTrack choose(List<LocalTrack> candidates, CatalogTrack track, Set<Long> used, boolean inAlbum) {
        if (candidates == null) return null;
        LocalTrack best = null;
        long bestDistance = Long.MAX_VALUE;
        for (LocalTrack candidate : candidates) {
            if (used.contains(candidate.id)) continue;
            long distance = track.duration > 0 && candidate.duration > 0
                    ? Math.abs(track.duration - candidate.duration) : Long.MAX_VALUE / 2;
            if (inAlbum && discMatches(candidate.disc, track.disc) && candidate.number == track.number) distance = -1;
            if (distance < bestDistance || (distance == bestDistance && best != null && candidate.id < best.id)) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean discMatches(int local, int catalog) {
        return Math.max(1, local) == Math.max(1, catalog);
    }

    private static boolean trackOrderDescending(List<LocalTrack> album, LocalTrack[] anchors, Map<Long, Integer> positions) {
        int previous = Integer.MAX_VALUE;
        int count = 0;
        for (LocalTrack anchor : anchors) {
            if (anchor == null) continue;
            int index = positions.get(anchor.id);
            if (index >= previous) return false;
            previous = index;
            count++;
        }
        if (count > 1) return true;
        LocalTrack first = album.get(0);
        LocalTrack last = album.get(album.size() - 1);
        return first.disc > last.disc || (first.disc == last.disc && first.number > last.number);
    }
}
