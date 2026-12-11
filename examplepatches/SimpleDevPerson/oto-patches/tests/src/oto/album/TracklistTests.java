package oto.album;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class TracklistTests {
    private TracklistTests() {}

    public static int run() {
        List<Tracklist.CatalogTrack> catalog = List.of(
                track("L’été", "Artista", 1), track("Un singolo", "Björk", 2),
                track("Terza traccia", "Artista", 3), track("Finale", "Artista", 4));
        Tracklist.LocalTrack start = local(1, "L'été", "Artista", 1, 200_000);
        Tracklist.LocalTrack finish = local(4, "Finale", "Artista", 4, 200_000);
        List<Tracklist.LocalTrack> library = List.of(
                local(2, "UN  SINGOLO", "BJO\u0308RK", 1, 200_000),
                local(20, "Un singolo", "Björk", 1, 245_000),
                local(21, "Terza traccia", "Altro artista", 1, 200_000),
                local(22, "Terza traccia (live)", "Artista", 1, 200_000),
                local(23, "Finale", "Artista", 1, 200_000));

        List<Tracklist.Addition> forward = Tracklist.additions(catalog, List.of(start, finish), library);
        equal(List.of("1:2:2", "1:3:missing"), summarize(forward));
        equal(List.of("1:3:missing", "1:2:2"), summarize(Tracklist.additions(catalog, List.of(finish, start), library)));
        equal(List.of("0:1:missing", "0:2:2", "0:3:missing"),
                summarize(Tracklist.additions(catalog, List.of(finish), library)));
        equal(List.of("1:2:2", "1:3:missing", "1:4:23"),
                summarize(Tracklist.additions(catalog, List.of(start), library)));
        equal(List.of(), Tracklist.additions(catalog, List.of(local(50, "An unrelated song", "Artista", 1, 200_000)), library));

        Tracklist.LocalTrack simplifiedCredit = local(2, "Un singolo", "Artista", 2, 200_000);
        equal(List.of("2:3:missing"), summarize(Tracklist.additions(catalog, List.of(start, simplifiedCredit, finish), library)));
        equal(List.of("1:2:missing", "1:3:missing"),
                summarize(Tracklist.additions(catalog, List.of(start, finish), List.of())));
        List<Tracklist.CatalogTrack> repeats = List.of(track("L’été", "Artista", 1), track("Un singolo", "Björk", 2),
                track("Un singolo", "Björk", 3), track("Finale", "Artista", 4));
        equal(List.of("1:2:2", "1:3:missing"), summarize(Tracklist.additions(repeats,
                List.of(start, finish), List.of(library.get(0)))));
        equal(List.of("1:2:2", "1:3:20"), summarize(Tracklist.additions(repeats, List.of(start, finish), library)));
        equal(List.of(), Tracklist.additions(catalog, List.of(), library));

        List<Tracklist.CatalogTrack> guestCredits = List.of(
                track("Intro", "Dr. Dre", 1),
                track("Still D.R.E.", "Dr. Dre feat. Snoop Dogg", 4),
                track("The Next Episode", "Dr. Dre featuring Snoop Dogg", 11));
        Tracklist.LocalTrack stillDre = local(4, "Still D.R.E.", "Dr. Dre, Snoop Dogg", 4, 200_000);
        Tracklist.LocalTrack single = local(11, "The Next Episode", "Dr. Dre & Snoop Dogg", 1, 200_000);
        equal(1, Tracklist.overlap(guestCredits, List.of(stillDre)));
        equal(List.of("0:1:missing", "1:11:11"),
                summarize(Tracklist.additions(guestCredits, List.of(stillDre), List.of(single))));
        equal(List.of("0:1:missing", "1:11:missing"), summarize(Tracklist.additions(guestCredits, List.of(stillDre),
                List.of(local(11, "The Next Episode", "Snoop Dogg", 1, 200_000)))));
        equal(1, Tracklist.overlap(guestCredits, List.of(local(4, "Still D.R.E.", "Dr. Dre", 4, 200_000))));
        equal(0, Tracklist.overlap(guestCredits, List.of(local(4, "Still D.R.E.", "Dr. Dre", 3, 200_000))));
        equal(0, Tracklist.overlap(guestCredits,
                List.of(new Tracklist.LocalTrack(4, "Still D.R.E.", "Dr. Dre", 2, 4, 200_000))));
        equal(List.of(), Tracklist.additions(List.of(catalog.get(0)), List.of(start), titles -> {
            throw new AssertionError("Un album completo non richiede una scansione della libreria");
        }));
        equal(summarize(forward), summarize(Tracklist.additions(catalog, List.of(start, finish), titles -> {
            equal(Set.of("un singolo", "terza traccia"), titles);
            return library;
        })));
        return 19;
    }

    private static Tracklist.CatalogTrack track(String title, String artist, int number) {
        return new Tracklist.CatalogTrack(title, artist, number, 200_000);
    }

    private static Tracklist.LocalTrack local(long id, String title, String artist, int number, long duration) {
        return new Tracklist.LocalTrack(id, title, artist, 1, number, duration);
    }

    private static List<String> summarize(List<Tracklist.Addition> additions) {
        List<String> values = new ArrayList<>();
        for (Tracklist.Addition addition : additions) {
            values.add(addition.before + ":" + addition.track.number + ":" +
                    (addition.local == null ? "missing" : addition.local.id));
        }
        return values;
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }
}
