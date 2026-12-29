package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SongFeedTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    @Test public void recentPlaysOutweighOldPlaysAndUnplayedTracksDoNotCount() {
        ListeningProfile profile = new ListeningProfile();
        long now = System.currentTimeMillis();
        profile.add("1", "Old", "", "Rock", 4, now - TimeUnit.DAYS.toMillis(180));
        profile.add("2", "New", "", "J-Pop", 2, now);
        profile.add("3", "Saved", "", "Pop", 0, now);
        assertEquals(List.of("New", "Old"), profile.artists());
        assertEquals(List.of("J-Pop", "Rock"), profile.genres());
    }

    @Test public void combinesLocalizedGenresAndRepeatedListens() {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "A", "", "Jazz", 1, 0);
        profile.add("2", "B", "", "ロック", 1, 0);
        profile.add("2", "b", "", "Rock", 1, 0);
        assertEquals(List.of("B", "A"), profile.artists());
        assertEquals(List.of("ロック", "Jazz"), profile.genres());
    }

    @Test public void filtersPlayedSongsAndDuplicatesAcrossSourcesAndLimitsOneArtist() {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "A", "", "Rock", 10, 0);
        List<SongFeed.Pick> picks = new ArrayList<>();
        SongFeed feed = new SongFeed(profile, "jp", temp.getRoot(), 0, Set.of(), Set.of(), picks::addAll);
        feed.add(List.of(song("1", "A", "Old"), song("2", "A", "One"), song("3", "B", "New")),
                "Rock", true, null);
        feed.add(List.of(song("2", "A", "One"), song("4", "A", "ONE"), song("5", "A", "Two"),
                song("6", "A", "Three")), "A", false, null);
        assertEquals(List.of("3", "2", "5"), picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
        assertTrue(picks.get(0).genre);
    }

    @Test public void genreSharesCountRepeatsAndIgnoreUnclassifiedPlays() {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "A", "One", "Rock", 2, 0);
        profile.add("2", "B", "Two", "ロック", 1, 0);
        profile.add("3", "C", "Three", "Jazz", 1, 0);
        profile.add("4", "D", "Four", "Music", 9, 0);
        assertEquals(List.of("Rock", "Jazz"), profile.frequentGenres());
        assertEquals(0.75, profile.genreShare("ロック"), 0.001);
        assertEquals(0.25, profile.genreShare("Jazz"), 0.001);
    }

    @Test public void avoidsAnAlreadyHeardSongOnAnotherReleaseAndRanksByGenreShare() {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "A", "Old", "Rock", 10, 0);
        profile.add("2", "B", "Two", "Jazz", 1, 0);
        List<SongFeed.Pick> picks = new ArrayList<>();
        SongFeed feed = new SongFeed(profile, "jp", temp.getRoot(), 0, Set.of(), Set.of(), picks::addAll);
        feed.add(List.of(song("3", "A", "OLD"), new Song("4", "New", "C", "Jazz", "", "", ""),
                song("5", "B", "Rock song")), "Rock", true, null);
        assertEquals(List.of("5", "4"), picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
    }

    @Test public void reopeningWithOneArtistSelectsDifferentCachedSongsAndRechecksHistory() throws Exception {
        ListeningProfile profile = new ListeningProfile();
        profile.add("9", "A", "Played", "", 2, 0);
        JSONArray songs = new JSONArray();
        for (int i = 1; i <= 8; i++) {
            songs.put(new JSONObject("{wrapperType:'track',kind:'song',isStreamable:true,artistName:'A'}")
                    .put("trackId", i).put("trackName", "Song " + i));
        }
        Set<String> previous = Set.of(), older = Set.of();
        for (int round = 0; round < 4; round++) {
            boolean cached = round > 0;
            AppleMusicSearch search = new AppleMusicSearch("jp", url -> {
                if (cached) throw new AssertionError("Repeated catalog request " + url);
                return new JSONObject().put("results", songs);
            });
            List<SongFeed.Pick> picks = new ArrayList<>();
            new SongFeed(profile, new SongCache(temp.getRoot(), search), round,
                    previous, older, picks::addAll).fromHistory();

            assertEquals(round == 2 ? 1 : 2, picks.size());
            for (SongFeed.Pick pick : picks) {
                assertFalse(previous.contains(pick.song.id) || older.contains(pick.song.id));
                if (cached) assertFalse(pick.song.id.equals("3"));
            }
            profile.add("3", "A", "Song 3", "", 1, 0);
            older = previous;
            previous = picks.stream().map(p -> p.song.id).collect(Collectors.toSet());
        }
    }

    @Test public void oneCachedGenreSuppliesThreeMixesWithoutRepeatedSongs() throws Exception {
        ListeningProfile profile = new ListeningProfile();
        profile.add("", "", "", "Anime", 1, 0);
        JSONArray chart = new JSONArray();
        JSONArray tracks = new JSONArray();
        for (int i = 1; i <= 25; i++) {
            chart.put(new JSONObject("{id:{attributes:{'im:id':'" + i + "'}}}"));
            tracks.put(new JSONObject("{wrapperType:'track',kind:'song',isStreamable:true}")
                    .put("trackId", i).put("trackName", "Song " + i).put("artistName", "Artist " + i));
        }
        Set<String> all = new HashSet<>(), previous = Set.of(), older = Set.of();
        for (int round = 0; round < 3; round++) {
            boolean cached = round > 0;
            AppleMusicSearch search = new AppleMusicSearch("jp", url -> {
                if (cached) throw new AssertionError("Repeated chart request " + url);
                if (url.contains("/rss/")) return new JSONObject().put("feed", new JSONObject().put("entry", chart));
                return new JSONObject().put("results", tracks);
            });
            Set<String> shown = new HashSet<>();
            new SongFeed(profile, new SongCache(temp.getRoot(), search), round, previous, older,
                    picks -> picks.forEach(pick -> shown.add(pick.song.id))).fromHistory();
            all.addAll(shown);
            older = previous;
            previous = shown;
        }
        assertEquals(13, all.size());
    }

    @Test public void discoveryPrefersNewArtistsButKeepsLastResortMatches() {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "Familiar", "Known", "Rock", 20, 0);
        List<SongFeed.Pick> picks = new ArrayList<>();
        SongFeed feed = new SongFeed(profile, "jp", temp.getRoot(), 2, Set.of("5"), Set.of("4"), picks::addAll);
        feed.add(List.of(song("2", "Familiar", "More"), new Song("3", "New", "B", "Jazz", "", "", ""),
                song("4", "C", "Older"), song("5", "D", "Previous")), "Rock", true, null);
        assertEquals(List.of("3", "2", "4", "5"), picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
    }

    @Test public void prefersFreshSongsOverReissuesEvenForALikedArtist() {
        Set<String> previous = new HashSet<>();
        Song single = song("1", "Band", "A Song");
        single.rememberIn(previous);
        RecommendationFeedback feedback = new RecommendationFeedback("");
        feedback.rate(single, 1);
        List<SongFeed.Pick> picks = new ArrayList<>();
        SongFeed feed = new SongFeed(new ListeningProfile(), "jp", temp.getRoot(), 0,
                previous, Set.of(), feedback, picks::addAll);
        feed.add(List.of(song("2", "Ｂａｎｄ", "A  SONG"), song("3", "Band", "New"),
                song("4", "Band", "More")), "Band", false, null);
        assertEquals(List.of("3", "4"), picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
    }

    @Test public void snapshotsRatingsAndFiltersDislikesByIdAndNormalizedArtistTitle() {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "A", "Heard", "Rock", 1, 0);
        RecommendationFeedback feedback = new RecommendationFeedback("");
        Song disliked = song("2", "Ａ", "Two   Words");
        feedback.rate(disliked, -1);
        List<SongFeed.Pick> picks = new ArrayList<>();
        SongFeed feed = new SongFeed(profile, "jp", temp.getRoot(), 0, Set.of(), Set.of(), feedback, picks::addAll);
        feedback.rate(disliked, 0);
        feed.add(List.of(song("2", "A", "Renamed"), song("3", "a", "two words"), song("4", "a", "HEARD"),
                song("5", "B", "Two Words"), song("6", "C", "New")), "Rock", true, null);
        assertEquals(List.of("5", "6"), picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
    }

    @Test public void distinctVotesGradeArtistAndLocalizedGenrePreferencesWithoutOverridingRecency() {
        RecommendationFeedback feedback = new RecommendationFeedback("");
        feedback.rate(song("10", "A", "One"), 1);
        feedback.rate(song("11", "A", "Two"), 1);
        feedback.rate(song("12", "B", "One"), 1);
        feedback.rate(new Song("13", "One", "C", "Jazz", "", "", ""), -1);
        feedback.rate(new Song("14", "One", "D", "Pop", "", "", ""), -1);
        feedback.rate(new Song("15", "Two", "D", "Pop", "", "", ""), -1);
        feedback = new RecommendationFeedback(feedback.encode());
        List<SongFeed.Pick> picks = new ArrayList<>();
        SongFeed feed = new SongFeed(new ListeningProfile(), "jp", temp.getRoot(), 0,
                Set.of("5"), Set.of("4"), feedback, picks::addAll);
        feed.add(List.of(song("1", "C", "New"), song("2", "B", "New"), song("3", "A", "New"),
                song("5", "B", "Previous"), song("4", "A", "Older")), "Rock", true, null);
        feed.add(List.of(new Song("6", "Track", "E", "ポップ", "", "", ""),
                new Song("7", "Track", "F", "ジャズ", "", "", ""),
                new Song("8", "Track", "G", "Other", "", "", ""),
                new Song("9", "Track", "H", "ロック", "", "", "")), "Rock", true, null);
        assertEquals(List.of("3", "2", "1", "4", "5", "9", "8", "7", "6"),
                picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
        assertFalse(picks.get(0).likedArtist);
    }

    @Test public void usesTwoArtistSlotsAndRechecksCachedSongsWithoutChangingListeningHistory() throws Exception {
        ListeningProfile profile = new ListeningProfile();
        profile.add("1", "A", "Heard", "", 3, 0);
        profile.add("2", "B", "Heard", "", 2, 0);
        profile.add("3", "C", "Heard", "", 1, 0);
        RecommendationFeedback feedback = new RecommendationFeedback("");
        feedback.rate(song("4", "Favorite", "Liked"), 1);
        feedback.rate(song("5", "A", "Disliked"), -1);
        AppleMusicSearch search = new AppleMusicSearch("jp", url -> {
            if (!url.endsWith("&term=Favorite") && !url.endsWith("&term=B")) throw new AssertionError(url);
            String artist = url.endsWith("&term=B") ? "B" : "Favorite";
            return new JSONObject().put("results", new JSONArray().put(
                    new JSONObject("{wrapperType:'track',kind:'song',isStreamable:true,trackName:'New'}")
                            .put("trackId", artist.equals("B") ? 6 : 7).put("artistName", artist)));
        });
        List<SongFeed.Pick> picks = new ArrayList<>();
        new SongFeed(profile, new SongCache(temp.getRoot(), search), 0, Set.of(), Set.of(),
                feedback, picks::addAll).fromHistory();
        assertEquals(List.of("Favorite", "B"), picks.stream().map(p -> p.seed).collect(Collectors.toList()));
        assertTrue(picks.get(0).likedArtist);
        assertFalse(picks.get(1).likedArtist);
        assertEquals(List.of("A", "B", "C"), profile.artists());
        assertTrue(profile.frequentGenres().isEmpty());

        feedback.rate(picks.get(0).song, -1);
        feedback.rate(song("8", "Favorite", "Another like"), 1);
        picks.clear();
        AppleMusicSearch offline = new AppleMusicSearch("jp", url -> { throw new AssertionError(url); });
        new SongFeed(profile, new SongCache(temp.getRoot(), offline), 0, Set.of(), Set.of(),
                feedback, picks::addAll).fromHistory();
        assertEquals(List.of("6"), picks.stream().map(p -> p.song.id).collect(Collectors.toList()));
    }

    private static Song song(String id, String artist, String title) {
        return new Song(id, title, artist, "Rock", "", "", "");
    }
}
