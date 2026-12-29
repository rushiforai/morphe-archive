package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RecommendationFeedbackTest {
    @Test public void malformedPreferencesLeaveRatingsUsable() {
        for (String encoded : new String[]{null, "", "{", "123", "[null,[],{},[1,2,3,4,5]]",
                "[['1','Artist','Song','Rock',1.5]]"}) {
            RecommendationFeedback feedback = new RecommendationFeedback(encoded);
            assertTrue(feedback.isEmpty());
            feedback.rate(song("1"), -1);
            assertEquals(-1, new RecommendationFeedback(feedback.encode()).rating(song("1")));
        }
    }

    @Test public void replacementAndUndoApplyToTheSameSongAcrossReleases() {
        Song original = new Song("1", "A\tSong", "Ｍｉｘ \"A\"", "Rock", "album-only", "art-only", "url-only");
        Song reissue = new Song("2", "a song", "mix \"a\"", "Jazz", "", "", "");
        RecommendationFeedback feedback = new RecommendationFeedback("");
        feedback.rate(original, 1);
        String encoded = feedback.encode();
        assertFalse(encoded.contains("album-only") || encoded.contains("art-only") || encoded.contains("url-only"));

        feedback = new RecommendationFeedback(encoded);
        assertEquals(1, feedback.rating(reissue));
        assertEquals(1, feedback.rating(song("1")));
        feedback.rate(reissue, -1);
        feedback = new RecommendationFeedback(feedback.encode());
        assertEquals(-1, feedback.rating(original));
        feedback.rate(original, 0);
        assertTrue(feedback.isEmpty());
        assertTrue(new RecommendationFeedback(feedback.encode()).isEmpty());
        assertEquals(0, feedback.rating(reissue));
    }

    @Test public void keepsTheMostRecentlyRated256SongsIncludingChangedVotes() {
        RecommendationFeedback feedback = new RecommendationFeedback("");
        for (int i = 1; i <= 256; i++) feedback.rate(song(Integer.toString(i)), 1);
        feedback.rate(song("1"), -1);
        feedback.rate(song("257"), 1);

        feedback = new RecommendationFeedback(feedback.encode());
        assertEquals(-1, feedback.rating(song("1")));
        assertEquals(0, feedback.rating(song("2")));
        assertEquals(1, feedback.rating(song("3")));
        assertEquals(1, feedback.rating(song("257")));
    }

    @Test public void feedbackChangesTheTwoChartChoicesButNotListeningPercentages() throws Exception {
        ListeningProfile history = new ListeningProfile();
        history.add("1", "", "", "Rock", 7, 0);
        history.add("2", "", "", "Jazz", 2, 0);
        history.add("3", "", "", "Pop", 1, 0);
        RecommendationFeedback feedback = new RecommendationFeedback("");
        feedback.rate(new Song("4", "Title", "Band", "ロック", "", "", ""), -1);
        AppleMusicSearch search = new AppleMusicSearch("jp", url -> {
            if (url.contains("/rss/")) {
                String id = url.contains("/genre=11/") ? "11" : url.contains("/genre=14/") ? "14" : "21";
                return new JSONObject("{feed:{entry:[{id:{attributes:{'im:id':'" + id + "'}}}]}}");
            }
            String id = url.substring(url.indexOf("&id=") + 4);
            return new JSONObject("{results:[{wrapperType:'track',kind:'song',isStreamable:true,"
                    + "trackId:" + id + ",artistName:'Band " + id + "',trackName:'New'}]}");
        });
        List<String> charts = new ArrayList<>();
        new SongFeed(history, new SongCache(null, search), 0, Set.of(), Set.of(), feedback,
                picks -> picks.forEach(pick -> charts.add(pick.seed))).fromHistory();
        assertEquals(List.of("Jazz", "Pop"), charts);
        assertEquals(List.of("Rock", "Jazz", "Pop"), history.frequentGenres());
        assertEquals(0.7, history.genreShare("Rock"), 0.001);
    }

    private static Song song(String id) {
        return new Song(id, "Title " + id, "Artist", "", "", "", "");
    }
}
