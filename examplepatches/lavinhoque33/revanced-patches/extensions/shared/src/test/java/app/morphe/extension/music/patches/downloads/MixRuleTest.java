/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.patches.downloads.MixEngine.Song;
import app.morphe.extension.music.patches.downloads.MixRule.Order;

public class MixRuleTest {
    private static final long NOW = 1_800_000_000_000L;
    private static final long DAY = MixEngine.DAY_MS;

    private static final List<Song> SONGS = List.of(
            new Song("short", "Short", "Ann", "", 150_000, NOW - 2 * DAY, Set.of("PLroad")),
            new Song("middle", "Middle", "Bob feat. Ann", "", 240_000, NOW - 20 * DAY, Set.of("PLroad", "PLgym")),
            new Song("long", "Long", "Cid", "", 400_000, NOW - 200 * DAY, Set.of()),
            new Song("unknown", "Unknown", "Dee", "", 0, NOW - 50 * DAY, Set.of("PLgym")));

    private static final Map<String, Play> PLAYS = Map.of(
            "short", new Play(12, NOW - DAY),
            "middle", new Play(3, NOW - 40 * DAY),
            "long", new Play(1, NOW - 100 * DAY));

    private static final MixRule ANY = MixRule.create("r1");

    private static List<String> matches(MixRule rule) {
        return MixEngine.ids(rule.matches(SONGS, PLAYS, NOW));
    }

    @Test public void aNewMixTakesEverySongAndNeedsNoHistory() {
        assertEquals(List.of("short", "middle", "long", "unknown"), matches(ANY));
        assertEquals(List.of("short", "middle", "long", "unknown"),
                MixEngine.ids(ANY.matches(SONGS, Map.of(), NOW)));
        assertFalse(ANY.needsHistory());
    }

    @Test public void anArtistOrAListMatchesWhenTheSongHasOneOfThem() {
        assertEquals(List.of("short", "middle"), matches(ANY.withArtists(List.of("ann", "zed"))));
        assertEquals(List.of("middle", "unknown"), matches(ANY.withLists(List.of("PLgym", "PLgone"))));
        assertEquals(List.of("middle"), matches(ANY.withArtists(List.of("bob")).withLists(List.of("PLroad"))));
    }

    @Test public void aLengthLimitLeavesOutSongsOfUnknownLength() {
        assertEquals(List.of("short"), matches(ANY.withLength(0, 180_000)));
        assertEquals(List.of("middle"), matches(ANY.withLength(180_000, 300_000)));
        assertEquals(List.of("long"), matches(ANY.withLength(300_000, 0)));
    }

    @Test public void theDownloadDateAndTheLastPlayAreCountedInDays() {
        assertEquals(List.of("short", "middle"), matches(ANY.withAddedWithinDays(30)));
        assertEquals(List.of("middle", "long", "unknown"), matches(ANY.withNotPlayedDays(30)));
        assertEquals(List.of("long", "unknown"), matches(ANY.withNotPlayedDays(90)));
    }

    @Test public void playsHaveAFloorAndATopAndATopOfZeroIsNeverPlayed() {
        assertEquals(List.of("short", "middle"), matches(ANY.withPlays(3, -1)));
        assertEquals(List.of("middle", "long", "unknown"), matches(ANY.withPlays(0, 3)));
        assertEquals(List.of("unknown"), matches(ANY.withPlays(0, 0)));
    }

    @Test public void everyConditionOnPlaysNeedsTheHistory() {
        assertTrue(ANY.withNotPlayedDays(7).needsHistory());
        assertTrue(ANY.withPlays(1, -1).needsHistory());
        assertTrue(ANY.withPlays(0, 0).needsHistory());
        assertTrue(ANY.withOrder(Order.MOST_PLAYED).needsHistory());
        assertTrue(ANY.withOrder(Order.LEAST_PLAYED).needsHistory());
        assertFalse(ANY.withOrder(Order.NEWEST).withArtists(List.of("ann")).withLength(1, 2).withAddedWithinDays(7)
                .needsHistory());
    }

    @Test public void theOrderIsTheChosenOne() {
        for (int seed = 0; seed < 10; seed++) {
            Random random = new Random(seed);
            assertEquals(List.of("short", "middle", "unknown", "long"),
                    ANY.withOrder(Order.NEWEST).build(SONGS, PLAYS, NOW, random));
            assertEquals(List.of("short", "middle", "long", "unknown"),
                    ANY.withOrder(Order.MOST_PLAYED).build(SONGS, PLAYS, NOW, random));
            assertEquals(List.of("unknown", "long", "middle", "short"),
                    ANY.withOrder(Order.LEAST_PLAYED).build(SONGS, PLAYS, NOW, random));
            assertEquals(Set.of("short", "middle", "long", "unknown"),
                    new HashSet<>(ANY.build(SONGS, PLAYS, NOW, random)));
        }
    }

    @Test public void aMixIsCutToItsSongsOrToItsMinutes() {
        Random random = new Random(4);
        assertEquals(List.of("short", "middle"), ANY.withOrder(Order.NEWEST).withSize(2, 0)
                .build(SONGS, PLAYS, NOW, random));
        assertEquals(2, ANY.withSize(2, 0).build(SONGS, PLAYS, NOW, random).size());
        // Six minutes: the song that reaches them is the last one, whatever the size in songs says.
        assertEquals(List.of("short", "middle"), ANY.withOrder(Order.NEWEST).withSize(1, 6)
                .build(SONGS, PLAYS, NOW, random));
        assertEquals(List.of("short"), ANY.withOrder(Order.NEWEST).withSize(0, 0).build(SONGS, PLAYS, NOW, random));
        assertEquals(List.of(), ANY.withArtists(List.of("nobody")).build(SONGS, PLAYS, NOW, random));
    }

    @Test public void savedMixesSurviveTheStore() throws Exception {
        MixRule full = new MixRule("r2", "Gym \"hits\", loud", List.of("ann", "bob"), List.of("PLgym"), 180_000,
                300_000, 30, 7, 1, 10, 25, 120, Order.LEAST_PLAYED);

        assertEquals(List.of(ANY, full), MixRule.decode(MixRule.encode(List.of(ANY, full))));
        assertEquals(List.of(), MixRule.decode(MixRule.encode(List.of())));
    }

    @Test public void damagedTextLosesOnlyWhatCannotBeRead() {
        assertEquals(List.of(), MixRule.decode(null));
        assertEquals(List.of(), MixRule.decode(""));
        assertEquals(List.of(), MixRule.decode("{not json"));
        assertEquals(List.of(ANY.withName("Kept")), MixRule.decode(
                "[{\"name\":\"no id\"}, 7, {\"id\":\"r1\",\"name\":\"Kept\",\"order\":\"SIDEWAYS\"}]"));
    }
}
