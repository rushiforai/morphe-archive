package dev.ytmruskippper.skipper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StatisticsTextTest {
    private static PrefillStatus lookingUp(int artists, int pending, int lookupsToday) {
        PrefillStatus status = new PrefillStatus();
        status.state = PrefillStatus.State.LOOKING_UP;
        status.listed = 1;
        status.playlists = 9;
        status.artists = artists;
        status.pending = pending;
        status.lookupsToday = lookupsToday;
        status.dailyLimit = 150;
        return status;
    }

    @Test
    public void showsProgress() {
        PrefillStatus status = lookingUp(1000, 750, 0);
        status.playlistsLeft = 2;
        assertEquals("250 of 1,000 artists ready (25%), 750 left\n7 of 9 playlists read", status.progressText());
        assertEquals("0 of 0 artists ready (100%), 0 left\n9 of 9 playlists read", lookingUp(0, 0, 0).progressText());
        assertEquals("Your playlists were not read yet", new PrefillStatus().progressText());
    }

    @Test
    public void estimatesFromTheLimitOnTheFirstDay() {
        assertTrue(lookingUp(1000, 150, 0).paceText().endsWith("Time left: at least 1 day"));
        assertTrue(lookingUp(1000, 151, 0).paceText().endsWith("Time left: at least 2 days"));
        assertTrue(lookingUp(1000, 301, 150).paceText().endsWith("Time left: at least 4 days"));
        assertEquals("Today: 3 of at most 150 artists", lookingUp(3, 0, 3).paceText());
    }

    @Test
    public void estimatesFromEarlierDays() {
        PrefillStatus status = lookingUp(1000, 500, 10);
        status.failuresToday = 1;
        status.earlierLookups = 99;
        status.earlierDays = 2;
        assertEquals("Today: 10 of at most 150 artists, 1 failed attempt\nBefore today: about 50 a day\nTime left: about 10 days",
                status.paceText());
        status.earlierLookups = 0;
        assertTrue(status.paceText().endsWith("Time left: at least 4 days"));
    }

    @Test
    public void showsWhenTheNextStepIs() {
        PrefillStatus status = lookingUp(10, 5, 5);
        status.nextStepMs = 21_000;
        assertEquals("Looking up artists, next one in 30 s", status.stateText());
        status.nextStepMs = -5;
        assertEquals("Looking up artists, next one now", status.stateText());
        status.state = PrefillStatus.State.RETRYING;
        status.error = "MusicBrainz HTTP 503";
        status.nextStepMs = 120_000;
        assertEquals("Last attempt failed (MusicBrainz HTTP 503), next one in 2 min", status.stateText());
    }

    @Test
    public void describesTheCache() {
        CacheStatistics statistics = new CacheStatistics();
        assertEquals("None yet", statistics.artistsText());
        assertEquals("None yet", statistics.countriesText());
        statistics.artists = 1200;
        statistics.notFound = 100;
        statistics.withoutCountry = 50;
        statistics.topCountries.put("Ukraine", 700);
        statistics.topCountries.put("Italy", 300);
        statistics.countries = 5;
        assertEquals("1,200 in total\n1,050 with a country\n50 without a country\n100 not on MusicBrainz", statistics.artistsText());
        assertEquals("Ukraine: 700\nItaly: 300\nand 3 more", statistics.countriesText());
        assertEquals("None yet", CacheStatistics.lookupsText(0, 0, 0, 0));
        assertTrue(CacheStatistics.lookupsText(3, 1, 0, 1).contains("3 answered by the cache (75%)"));
    }
}
