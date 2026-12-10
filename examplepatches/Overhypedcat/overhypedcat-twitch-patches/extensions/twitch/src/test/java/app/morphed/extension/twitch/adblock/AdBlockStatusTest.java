package app.morphed.extension.twitch.adblock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** The line under the Ad blocker switch: what it does for this stream, live, and its problem until the next stream. */
public class AdBlockStatusTest {
    private final List<AdBlockStatus.Status> told = new ArrayList<>();

    @Before
    public void fresh() {
        AdBlockStatus.reset();
    }

    @Test
    public void followsTheStreamAsItHappens() {
        AdBlockStatus.Listener listener = told::add;
        AdBlockStatus.addListener(listener);
        try {
            AdBlockStatus.watching();
            assertEquals("No ads so far", AdBlockStatus.status().line());
            AdBlockStatus.blocking("480p");
            assertEquals("Blocking an ad, 480p meanwhile", AdBlockStatus.status().line());
            AdBlockStatus.blocking("480p"); // every poll of the break: told once
            AdBlockStatus.blocking(null);
            assertEquals("Waiting for ad-free feed (the ad is cut out)", AdBlockStatus.status().line());
            AdBlockStatus.breakOver();
            assertEquals("Ad break over", AdBlockStatus.status().line());
            assertEquals(4, told.size());
        } finally {
            AdBlockStatus.removeListener(listener);
        }
    }

    @Test
    public void aProblemShowsEveryTimeUntilTheNextStream() {
        AdBlockStatus.watching();
        AdBlockStatus.problem(Problem.BACKUPS_UNAVAILABLE, "usher returned 403");
        AdBlockStatus.Status s = AdBlockStatus.status();
        assertEquals("Ad blocker couldn't get ad-free streams (E2)", s.line());
        assertEquals(Problem.BACKUPS_UNAVAILABLE.description + ": usher returned 403", s.problemDetail);
        AdBlockStatus.blocking(null);
        assertEquals("the problem stays shown while the ad is handled", "Ad blocker couldn't get ad-free streams (E2)",
                AdBlockStatus.status().line());
        AdBlockStatus.problem(Problem.UNRECOGNIZED_AD_MARKERS, "");
        assertEquals("a newer one replaces it", "Ad blocker needs an update (E1)", AdBlockStatus.status().line());
        assertEquals(Problem.UNRECOGNIZED_AD_MARKERS.description, AdBlockStatus.status().problemDetail);
        AdBlockStatus.watching();
        assertNull("another stream starts clean", AdBlockStatus.status().problem);
        assertEquals("No ads so far", AdBlockStatus.status().line());
    }

    @Test
    public void everyBreakBlockedIsCountedAndKeptAcrossLaunches() {
        AdBlockStatus.reset();
        long[] saved = {41};
        AdBlockStatus.Store store = new AdBlockStatus.Store() {
            @Override
            public long load() {
                return saved[0];
            }

            @Override
            public void save(long count) {
                saved[0] = count;
            }
        };
        AdBlockStatus.keepCountIn(store);
        assertEquals(41, AdBlockStatus.breaksBlocked());
        AdBlockStatus.breakOver();
        AdBlockStatus.clientAdBlocked();
        assertEquals(43, saved[0]);
        assertEquals("43 ad breaks blocked since install", AdBlockStatus.breaksLine());
        AdBlockStatus.reset();
        assertNull("no store: nothing said", AdBlockStatus.breaksLine());
        saved[0] = 1;
        AdBlockStatus.keepCountIn(store);
        assertEquals("1 ad break blocked since install", AdBlockStatus.breaksLine());
        AdBlockStatus.reset();
    }

    @Test
    public void aCountMadeBeforeTheSavedOneCanBeReadIsAddedToIt() {
        AdBlockStatus.reset();
        long[] saved = {10};
        boolean[] readable = {false};
        AdBlockStatus.keepCountIn(new AdBlockStatus.Store() {
            @Override
            public long load() {
                if (!readable[0]) throw new IllegalStateException("not yet");
                return saved[0];
            }

            @Override
            public void save(long count) {
                saved[0] = count;
            }
        });
        AdBlockStatus.breakOver();
        assertEquals("never written over", 10, saved[0]);
        readable[0] = true;
        AdBlockStatus.breakOver();
        assertEquals(12, saved[0]);
        AdBlockStatus.reset();
    }

    @Test
    public void anAdTheAppPlaysItselfIsCountedOncePerBreak() {
        AdBlockStatus.reset();
        long[] clock = {0};
        AdBlockStatus.clock = () -> clock[0];
        AdBlockStatus.clientAdBlocked();
        clock[0] = AdBlockStatus.CLIENT_SAME_BREAK_MS - 1;
        AdBlockStatus.clientAdBlocked();
        assertEquals(1, AdBlockStatus.breaksBlocked());
        clock[0] = 2 * AdBlockStatus.CLIENT_SAME_BREAK_MS;
        AdBlockStatus.blocking(null); // (inside a stitched break: that one counts, when it ends)
        AdBlockStatus.clientAdBlocked();
        assertEquals(1, AdBlockStatus.breaksBlocked());
        AdBlockStatus.clock = () -> System.nanoTime() / 1_000_000;
        AdBlockStatus.reset();
    }

    @Test
    public void anAppsOwnAdFollowedByItsStitchedBreakIsOneBreak() {
        AdBlockStatus.reset();
        long[] clock = {0};
        AdBlockStatus.clock = () -> clock[0];
        AdBlockStatus.clientAdBlocked();
        clock[0] = 5_000;
        AdBlockStatus.blocking(null);
        AdBlockStatus.breakOver();
        assertEquals(1, AdBlockStatus.breaksBlocked());
        clock[0] = 10 * AdBlockStatus.CLIENT_SAME_BREAK_MS; // a later break of its own
        AdBlockStatus.blocking("480p");
        AdBlockStatus.breakOver();
        assertEquals(2, AdBlockStatus.breaksBlocked());
        AdBlockStatus.clock = () -> System.nanoTime() / 1_000_000;
        AdBlockStatus.reset();
    }

    @Test
    public void theLineSaysTheStreamPlaysAgainOnceTheAdIsPast() {
        AdBlockStatus.reset();
        AdBlockStatus.blocking(null);
        AdBlockStatus.playingAgain();
        assertEquals(AdBlockStatus.PLAYING_AGAIN, AdBlockStatus.status().activity);
        AdBlockStatus.reset();
    }

    @Test
    public void aBreakWhoseAdPlayedIsNotCountedAsBlocked() {
        AdBlockStatus.reset();
        AdBlockStatus.blocking(null); // (held back while a search ran)
        AdBlockStatus.adPlays(); // (nothing found: the ad played, covered)
        assertEquals(AdBlockStatus.AD_PLAYS, AdBlockStatus.status().line());
        AdBlockStatus.blocking("480p"); // (a copy found later)
        AdBlockStatus.breakOver();
        assertEquals(0, AdBlockStatus.breaksBlocked());
        AdBlockStatus.blocking("480p"); // the next break, blocked: counted
        AdBlockStatus.breakOver();
        assertEquals(1, AdBlockStatus.breaksBlocked());
        AdBlockStatus.reset();
    }
}
