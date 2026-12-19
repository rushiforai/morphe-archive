/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import app.morphe.extension.music.patches.misc.SongVideoLookup.Found;

public class SongVideoLookupTest {
    private static final String ATV = "MUSIC_VIDEO_TYPE_ATV";
    private static final String OMV = "MUSIC_VIDEO_TYPE_OMV";
    private static final String SONG = "kOn-HdEg6AQ";
    private static final String VIDEO = "oRdxUFDoQe0";

    /** The two answers of the lookup; a request the case does not expect fails the test. */
    private static final class Fake implements SongVideoLookup.Responses {
        final JSONObject next;
        final JSONObject search;
        int searches;

        Fake(JSONObject next, JSONObject search) {
            this.next = next;
            this.search = search;
        }

        @Override public JSONObject next(String videoId) {
            return next;
        }

        @Override public JSONObject search(String query, String filter) {
            searches++;
            if (search == null) throw new AssertionError("no search expected: " + query);
            return search;
        }
    }

    private static JSONObject text(String... runs) throws Exception {
        JSONArray array = new JSONArray();
        for (String run : runs) array.put(new JSONObject().put("text", run));
        return new JSONObject().put("runs", array);
    }

    private static JSONObject endpoint(String id, String type) throws Exception {
        return new JSONObject().put("watchEndpoint", new JSONObject()
                .put("videoId", id)
                .put("watchEndpointMusicSupportedConfigs", new JSONObject()
                        .put("watchEndpointMusicConfig", new JSONObject().put("musicVideoType", type))));
    }

    private static JSONObject panelRow(String id, String type, String title, String length, String... byline)
            throws Exception {
        return new JSONObject().put("videoId", id).put("title", text(title)).put("longBylineText", text(byline))
                .put("lengthText", text(length)).put("navigationEndpoint", endpoint(id, type));
    }

    private static JSONObject plainPanel(String id, String type, String title, String length, String artist)
            throws Exception {
        return new JSONObject().put("contents", new JSONArray().put(new JSONObject()
                .put("playlistPanelVideoRenderer", panelRow(id, type, title, length, artist))));
    }

    private static JSONObject linkedPanel() throws Exception {
        JSONObject wrapper = new JSONObject().put("playlistPanelVideoWrapperRenderer", new JSONObject()
                .put("primaryRenderer", new JSONObject().put("playlistPanelVideoRenderer",
                        panelRow(SONG, ATV, "Beat It", "4:18", "Michael Jackson")))
                .put("counterpart", new JSONArray().put(new JSONObject().put("counterpartRenderer",
                        new JSONObject().put("playlistPanelVideoRenderer",
                                panelRow(VIDEO, OMV, "Michael Jackson - Beat It (Official Video)", "4:19",
                                        "Michael Jackson", " \u2022 ", "1B views"))))));
        return new JSONObject().put("contents", new JSONArray().put(wrapper));
    }

    private static JSONObject searchRow(String id, String type, String title, String... byline) throws Exception {
        JSONObject titleText = text(title);
        titleText.getJSONArray("runs").getJSONObject(0).put("navigationEndpoint", endpoint(id, type));
        return new JSONObject().put("musicResponsiveListItemRenderer", new JSONObject().put("flexColumns",
                new JSONArray().put(new JSONObject().put("musicResponsiveListItemFlexColumnRenderer",
                        new JSONObject().put("text", titleText))).put(new JSONObject()
                        .put("musicResponsiveListItemFlexColumnRenderer", new JSONObject().put("text", text(byline))))));
    }

    private static JSONObject results(JSONObject... rows) throws Exception {
        JSONArray array = new JSONArray();
        for (JSONObject row : rows) array.put(row);
        return new JSONObject().put("contents", array);
    }

    private static JSONObject video(String id, String title, String length) throws Exception {
        return searchRow(id, OMV, title, "Michael Jackson", " \u2022 ", "1B views", " \u2022 ", length);
    }

    @Test public void theVideoYouTubeLinksToTheSongIsTakenWithoutASearch() throws Exception {
        Fake responses = new Fake(linkedPanel(), null);

        Found found = SongVideoLookup.find(SONG, 258, responses);

        assertEquals(VIDEO, found.videoId());
        assertEquals("linked", found.how());
        assertEquals(259, found.seconds());
        assertEquals(0, responses.searches);
    }

    @Test public void aSongWithoutALinkTakesTheOneSearchResultThatIsTheSameRecording() throws Exception {
        JSONObject song = plainPanel(SONG, ATV, "Beat It", "4:18", "Michael Jackson");
        Fake responses = new Fake(song, results(
                video("oRdxUFDoQe0", "Michael Jackson - Beat It (Official Video)", "4:19"),
                video("zzzzzzzzzzz", "Michael Jackson - Billie Jean (Official Video)", "4:54")));

        Found found = SongVideoLookup.find(SONG, 258, responses);

        assertEquals(VIDEO, found.videoId());
        assertEquals("search", found.how());
        assertEquals(1, responses.searches);
    }

    @Test public void aVideoWhoseLengthDiffersFromTheDownloadedSongIsRejected() throws Exception {
        JSONObject song = plainPanel(SONG, ATV, "Beat It", "4:18", "Michael Jackson");
        // Same recording as the panel's song, but the song held here is 2:10: a different cut.
        Fake responses = new Fake(song, results(video(VIDEO, "Michael Jackson - Beat It (Official Video)", "4:19")));

        Found found = SongVideoLookup.find(SONG, 130, responses);

        assertNull(found.videoId());
    }

    @Test public void aMatchOfAnotherArtistOrOnlyALikelyOneIsDeclined() throws Exception {
        JSONObject song = plainPanel(SONG, ATV, "Beat It", "4:18", "Michael Jackson");
        Fake otherArtist = new Fake(song, results(searchRow(VIDEO, OMV, "Beat It (Official Video)", "Fall Out Boy",
                " \u2022 ", "1M views", " \u2022 ", "4:19")));
        Fake likely = new Fake(song, results(video(VIDEO, "Michael Jackson - Beat It (Live In Bucharest)", "4:19")));

        assertNull(SongVideoLookup.find(SONG, 258, otherArtist).videoId());
        assertNull(SongVideoLookup.find(SONG, 258, likely).videoId());
    }

    @Test public void twoVideosThatMatchLeaveTheSongAudioOnly() throws Exception {
        JSONObject song = plainPanel(SONG, ATV, "Beat It", "4:18", "Michael Jackson");
        Fake responses = new Fake(song, results(
                video("aaaaaaaaaaa", "Michael Jackson - Beat It (Official Video)", "4:19"),
                video("bbbbbbbbbbb", "Michael Jackson - Beat It (Official Video)", "4:20")));

        Found found = SongVideoLookup.find(SONG, 258, responses);

        assertNull(found.videoId());
        assertEquals("several videos may be the song", found.how());
    }

    @Test public void aTrackThatIsNotASongHasNoVideoToLookFor() throws Exception {
        Fake responses = new Fake(plainPanel(VIDEO, OMV, "Beat It", "4:19", "Michael Jackson"), null);

        Found found = SongVideoLookup.find(VIDEO, 259, responses);

        assertNull(found.videoId());
        assertEquals(0, responses.searches);
    }

    @Test public void aSongMissingFromItsPanelIsNotGuessed() throws Exception {
        Fake responses = new Fake(plainPanel("zzzzzzzzzzz", ATV, "Other", "3:00", "Someone"), null);

        assertNull(SongVideoLookup.find(SONG, 258, responses).videoId());
    }
}
