package id.ikuradachi.onmitsu.extension.crunchyroll;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/**
 * Runs the matcher on real season data captured from Crunchyroll, AniList and ani.zip.
 * Lines in anilist-seasons.tsv: C season, E date title, M id total start, R id episode date title.
 */
public class AniListMatcherTest {

    @Test
    public void wholeSeasons() throws Exception {
        assertEquals("1-12=158927:1", shape("SPY x FAMILY"));
        assertEquals("1-26=853:1", shape("Ouran High School Host Club"));
        assertEquals("1-61=21:1", shape("One Piece"));
        assertEquals("1-12=5081:1", shape("MONOGATARI Series"));
        assertEquals("1-1=7311:1", shape("The Disappearance of Haruhi Suzumiya"));
        // Recaps in between stay unmatched.
        assertEquals("1-11=116589:1 13-19=131586:1 21-23=131586:8 25-26=131586:11", shape("86 EIGHTY-SIX"));
        // Bundled OVA stays unmatched.
        assertEquals("1-25=139630:1", shape("My Hero Academia S6"));
    }

    @Test
    public void wrongDateDoesNotShiftEpisodes() throws Exception {
        assertEquals("1-9=204011:1", shape("PSYREN"));
        assertEquals("1-12=21738:1", shape("Hina Logic"));
        assertEquals("1-35=2089:1", shape("Orguss"));
        assertEquals("1-30=8624:1 31-54=10444:1", shape("Digimon Xros Wars"));
    }

    @Test
    public void storyOrderUsesTheEntryInThatOrder() throws Exception {
        assertEquals("1-28=4382:1", shape("The Melancholy of Haruhi Suzumiya"));
    }

    @Test
    public void nothingToMatch() {
        List<AniListMatcher.Episode> episodes = Arrays.asList(
                new AniListMatcher.Episode("Episode 1", null), new AniListMatcher.Episode(null, null));
        assertEquals(0, AniListMatcher.match(episodes, new ArrayList<>()).size());
        assertEquals(0, AniListMatcher.match(new ArrayList<>(), new ArrayList<>()).size());
    }

    @Test
    public void chosenEntryIsCountedInOrderUpToItsTotal() {
        List<AniListMatcher.Episode> episodes = Arrays.asList(new AniListMatcher.Episode("One", null),
                new AniListMatcher.Episode("Two", null), new AniListMatcher.Episode("Three", null));
        Map<Integer, AniListMatcher.Ref> matches =
                AniListMatcher.matchChosen(episodes, Arrays.asList(new AniListMatcher.Entry(7, 2, null)));
        assertEquals(2, matches.size());
        assertEquals(2, matches.get(1).number);
        assertEquals(3, AniListMatcher.matchChosen(episodes,
                Arrays.asList(new AniListMatcher.Entry(7, null, null))).size());
        // Several entries are never counted in order.
        assertEquals(0, AniListMatcher.matchChosen(episodes, Arrays.asList(
                new AniListMatcher.Entry(7, 2, null), new AniListMatcher.Entry(9, 1, null))).size());
        // Names win over the order.
        AniListMatcher.Entry named = new AniListMatcher.Entry(8, 9, null);
        named.add(5, null, "Two");
        assertEquals(5, AniListMatcher.matchChosen(episodes, Arrays.asList(named)).get(1).number);
    }

    @Test
    public void searchTerms() {
        assertEquals(Arrays.asList("My Hero Academia"), AniListMatcher.queries("My Hero Academia", "Season 6"));
        assertEquals(Arrays.asList("86 EIGHTY-SIX", "86 EIGHTY SIX"),
                AniListMatcher.queries("86 EIGHTY-SIX", "86 EIGHTY-SIX (English Dub)"));
        assertEquals(Arrays.asList("MONOGATARI Series", "Bakemonogatari"),
                AniListMatcher.queries("MONOGATARI Series", "Bakemonogatari"));
        assertEquals(Arrays.asList("!!!"), AniListMatcher.queries("!!!", ""));
        assertEquals(Arrays.asList(), AniListMatcher.queries("", ""));
        assertEquals(Arrays.asList("Bakemonogatari"), AniListMatcher.queries(null, "Bakemonogatari"));
    }

    @Test
    public void progressNeverGoesBackOrPastTheTotal() {
        assertEquals(5, AniListMatcher.progressToSend(5, 12, null, 0));
        assertEquals(5, AniListMatcher.progressToSend(5, null, "PAUSED", 4));
        assertEquals(-1, AniListMatcher.progressToSend(5, 12, "CURRENT", 5));
        assertEquals(-1, AniListMatcher.progressToSend(3, 12, "CURRENT", 7));
        assertEquals(1, AniListMatcher.progressToSend(2, 1, "CURRENT", 0));
        assertEquals(-1, AniListMatcher.progressToSend(2, 1, "CURRENT", 1));
        assertEquals(-1, AniListMatcher.progressToSend(9, 12, "COMPLETED", 0));
        assertEquals(-1, AniListMatcher.progressToSend(9, 12, "REPEATING", 2));
    }

    @Test
    public void isolatedForeignTitleWithWrongDateIsDropped() {
        List<AniListMatcher.Episode> eps = new ArrayList<>();
        AniListMatcher.Entry main = new AniListMatcher.Entry(100, 12, LocalDate.of(2025, 1, 1));
        for (int i = 1; i <= 11; i++) {
            LocalDate d = LocalDate.of(2025, 1, 1).plusWeeks(i - 1);
            eps.add(new AniListMatcher.Episode("Unique Title " + i, d));
            main.add(i, d, "Unique Title " + i);
        }
        LocalDate d12 = LocalDate.of(2025, 1, 1).plusWeeks(11);
        eps.add(new AniListMatcher.Episode("Epilogue", d12));
        main.add(12, d12, "The Final Chapter");

        AniListMatcher.Entry oldOva = new AniListMatcher.Entry(200, 1, LocalDate.of(2020, 5, 1));
        oldOva.add(1, LocalDate.of(2020, 5, 1), "Epilogue");
        AniListMatcher.Ref ep12 = AniListMatcher.match(eps, Arrays.asList(main, oldOva)).get(11);
        assertNotNull("ep12", ep12);
        assertEquals(100, ep12.id);
        assertEquals(12, ep12.number);

        AniListMatcher.Entry shortMain = new AniListMatcher.Entry(100, 11, LocalDate.of(2025, 1, 1));
        for (int i = 1; i <= 11; i++) {
            LocalDate d = LocalDate.of(2025, 1, 1).plusWeeks(i - 1);
            shortMain.add(i, d, "Unique Title " + i);
        }
        AniListMatcher.Entry bundledOva = new AniListMatcher.Entry(200, 1, d12);
        bundledOva.add(1, d12, "Epilogue");
        AniListMatcher.Ref ovaMatch = AniListMatcher.match(eps, Arrays.asList(shortMain, bundledOva)).get(11);
        assertNotNull("ovaMatch", ovaMatch);
        assertEquals(200, ovaMatch.id);
        assertEquals(1, ovaMatch.number);
    }

    @Test
    public void preFinaleRecapIsNotFilledAsFinalEpisode() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        List<AniListMatcher.Episode> eps = new ArrayList<>();
        AniListMatcher.Entry entry = new AniListMatcher.Entry(500, 12, start);
        for (int i = 1; i <= 11; i++) {
            LocalDate d = start.plusWeeks(i - 1);
            eps.add(new AniListMatcher.Episode("Episode Title " + i, d));
            entry.add(i, d, "Episode Title " + i);
        }
        eps.add(new AniListMatcher.Episode("Recap Special 11.5", start.plusWeeks(11)));
        entry.add(12, start.plusWeeks(12), "The Grand Finale");

        Map<Integer, AniListMatcher.Ref> matches = AniListMatcher.match(eps, Arrays.asList(entry));
        assertEquals(11, matches.size());
        assertNull(matches.get(11));
    }

    /** Runs of consecutive matches as "first-last=entry:first episode", counting from 1. */
    private static String shape(String season) throws Exception {
        List<AniListMatcher.Episode> episodes = new ArrayList<>();
        Map<Integer, AniListMatcher.Entry> entries = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                AniListMatcherTest.class.getResourceAsStream("/anilist-seasons.tsv"),
                StandardCharsets.UTF_8))) {
            boolean wanted = false;
            for (String line; (line = reader.readLine()) != null; ) {
                String[] f = line.split("\t", -1);
                if (f[0].equals("C")) wanted = f[1].equals(season);
                if (!wanted) continue;
                if (f[0].equals("E")) episodes.add(new AniListMatcher.Episode(f[2], date(f[1])));
                if (f[0].equals("M")) {
                    int id = Integer.parseInt(f[1]);
                    entries.put(id, new AniListMatcher.Entry(id,
                            f[2].isEmpty() ? null : Integer.valueOf(f[2]), date(f[3])));
                }
                if (f[0].equals("R")) {
                    entries.get(Integer.parseInt(f[1])).add(Integer.parseInt(f[2]), date(f[3]), f[4]);
                }
            }
        }
        assertNotNull(season, episodes.isEmpty() ? null : episodes);

        StringBuilder shape = new StringBuilder();
        Map<Integer, AniListMatcher.Ref> matches = AniListMatcher.match(episodes, entries.values());
        for (int i = 0; i < episodes.size(); i++) {
            AniListMatcher.Ref first = matches.get(i);
            if (first == null) continue;
            int last = i;
            while (matches.get(last + 1) != null
                    && matches.get(last + 1).is(first.id, first.number + last + 1 - i)) {
                last++;
            }
            shape.append(shape.length() == 0 ? "" : " ").append(i + 1).append('-').append(last + 1)
                    .append('=').append(first.id).append(':').append(first.number);
            i = last;
        }
        return shape.toString();
    }

    private static LocalDate date(String text) {
        return text.isEmpty() ? null : LocalDate.parse(text);
    }
}
