/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Kind;
import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Panel;
import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Resolution;
import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Track;

public class SongVideoCounterpartTest {
    private static final String ATV = "MUSIC_VIDEO_TYPE_ATV";
    private static final String OMV = "MUSIC_VIDEO_TYPE_OMV";
    private static final String UGC = "MUSIC_VIDEO_TYPE_UGC";

    private static Track track(String id, String type, String title, int seconds, String... artists) {
        return new Track(id, type, title, List.of(artists), "", seconds);
    }

    private static List<String> ids(Resolution resolution) {
        List<String> ids = new ArrayList<>();
        for (Track track : resolution.tracks()) ids.add(track.videoId());
        return ids;
    }

    // region Matching

    @Test public void aSongFindsItsOnlyMusicVideo() {
        Track song = track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley");
        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("dQw4w9WgXcQ", OMV, "Rick Astley - Never Gonna Give You Up (Official Video)", 214, "Rick Astley"),
                track("Qq1Yw4eP5nM", OMV, "Never Gonna Give You Up (Live)", 230, "Rick Astley"),
                track("AbCdEfGhIjK", OMV, "Never Gonna Give You Up (Cover)", 200, "Another Band")));

        assertEquals(Kind.EXACT, resolution.kind());
        assertEquals("dQw4w9WgXcQ", resolution.first().videoId());
    }

    @Test public void aMusicVideoFindsItsSong() {
        Track video = track("dQw4w9WgXcQ", OMV, "Rick Astley - Never Gonna Give You Up (Official Video)", 214,
                "Rick Astley");
        Resolution resolution = SongVideoCounterpart.match(video, List.of(
                track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley"),
                track("raBobo3GZYA", ATV, "Whenever You Need Somebody", 232, "Rick Astley")));

        assertEquals(Kind.EXACT, resolution.kind());
        assertEquals("lYBUbBu4W08", resolution.first().videoId());
    }

    @Test public void anOfficialVideoAndAnOfficialAudioAreBothOfferedClosestLengthFirst() {
        Track song = track("J7p4bzqLvCw", ATV, "Blinding Lights", 202, "The Weeknd");
        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("4NRXx6U8ABQ", OMV, "The Weeknd - Blinding Lights (Official Video)", 263, "The Weeknd"),
                track("fHI8X4OXluQ", OMV, "The Weeknd - Blinding Lights (Official Audio)", 204, "The Weeknd"),
                track("09839DpTctU", OMV, "Blinding Lights (Live at the Super Bowl)", 250, "The Weeknd")));

        assertEquals(Kind.CHOICE, resolution.kind());
        assertEquals(List.of("fHI8X4OXluQ", "4NRXx6U8ABQ"), ids(resolution));
    }

    @Test public void twoAlbumsOfferedForOneMusicVideo() {
        Track video = track("Zi_XLOBDo_Y", OMV, "Michael Jackson - Billie Jean (Official Video)", 296,
                "Michael Jackson");
        Resolution resolution = SongVideoCounterpart.match(video, List.of(
                track("Kr4EQDVETuA", ATV, "Billie Jean", 295, "Michael Jackson"),
                track("7CTJcHjkq0E", ATV, "Billie Jean", 294, "Michael Jackson")));

        assertEquals(Kind.CHOICE, resolution.kind());
        assertEquals(List.of("Kr4EQDVETuA", "7CTJcHjkq0E"), ids(resolution));
    }

    @Test public void aReleaseWithAGuestComesAfterTheOneWithoutWhenTheVideoHasNoGuest() {
        Track video = track("BtCgzIYBXZ4", OMV, "Take Me to the Beach", 197, "Imagine Dragons");
        Resolution resolution = SongVideoCounterpart.match(video, List.of(
                track("jdACrQ5UjUw", ATV, "Take Me to the Beach (feat. Baker Boy)", 186, "Imagine Dragons"),
                track("p7DnxRRuqzM", ATV, "Take Me to the Beach (feat. Ado)", 168, "Imagine Dragons"),
                track("Zm7st64K46Q", ATV, "Take Me to the Beach", 168, "Imagine Dragons")));

        assertEquals(Kind.CHOICE, resolution.kind());
        assertEquals(List.of("Zm7st64K46Q", "jdACrQ5UjUw", "p7DnxRRuqzM"), ids(resolution));
    }

    @Test public void anotherVersionOfTheSongIsNotTheSameRecording() {
        Track video = track("kJQP7kiw5Fk", OMV, "Luis Fonsi - Despacito ft. Daddy Yankee", 282,
                "Luis Fonsi");
        Resolution resolution = SongVideoCounterpart.match(video, List.of(
                track("rHhLI2jc21Y", ATV, "Despacito (Versi\u00f3n Banda)", 232, "Luis Fonsi"),
                track("FdMG84qN_98", ATV, "Despacito (Remix) (feat. Justin Bieber)", 229, "Luis Fonsi",
                        "Daddy Yankee", "Justin Bieber"),
                track("FXovf5dsRTw", ATV, "Despacito", 229, "Luis Fonsi", "Daddy Yankee")));

        assertEquals(Kind.EXACT, resolution.kind());
        assertEquals("FXovf5dsRTw", resolution.first().videoId());
    }

    @Test public void aLiveRecordingIsNotTheStudioSong() {
        Track song = track("BciS5krYL80", ATV, "Hotel California", 392, "Eagles");
        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("09839DpTctU", OMV, "Eagles - Hotel California (Live)", 390, "Eagles"),
                track("dLl4PZtxia8", OMV, "Hotel California (Live on MTV, 1994)", 400, "Eagles")));

        assertEquals(Kind.NONE, resolution.kind());
    }

    @Test public void whatOnlyNamesTheUploadIsNotADifference() {
        Track song = track("BSTsnWoslP4", ATV, "Bohemian Rhapsody (Remastered 2011)", 355, "Queen");
        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("fJ9rUzIMcZQ", OMV, "Queen \u2013 Bohemian Rhapsody (Official Video \u2013 Remastered)", 360,
                        "Queen")));

        assertEquals(Kind.EXACT, resolution.kind());
    }

    @Test public void anotherArtistIsNotTheSameRecording() {
        Track song = track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley");

        assertEquals(Kind.NONE, SongVideoCounterpart.match(song, List.of(
                track("AbCdEfGhIjK", OMV, "Never Gonna Give You Up (Official Video)", 214, "Another Band"))).kind());
    }

    @Test public void aVideoFarLongerThanTheSongIsNotItsMusicVideo() {
        Track song = track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley");

        assertEquals(Kind.NONE, SongVideoCounterpart.match(song, List.of(
                track("AbCdEfGhIjK", OMV, "Never Gonna Give You Up (Official Video)", 1200, "Rick Astley"))).kind());
    }

    @Test public void aMusicVideoLongerThanItsSongIsStillItsMusicVideo() {
        Track song = track("HaEYUJ2aRHs", ATV, "Dynamite", 200, "BTS");

        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("gdZLi9oWNZg", OMV, "BTS - Dynamite (Official MV)", 261, "BTS")));

        assertEquals(Kind.EXACT, resolution.kind());
    }

    @Test public void aTitleThatOnlyHoldsTheNameOfTheSongIsLeftToTheUser() {
        Track song = track("HaEYUJ2aRHs", ATV, "Dynamite", 200, "BTS");

        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("gdZLi9oWNZg", OMV, "BTS (\ubc29\ud0c4\uc18c\ub144\ub2e8) 'Dynamite' Official MV", 224, "BTS")));

        assertEquals(Kind.CHOICE, resolution.kind());
        assertEquals(List.of("gdZLi9oWNZg"), ids(resolution));
    }

    @Test public void aMatchForCertainIsNotMixedWithOnesThatOnlyMayMatch() {
        Track song = track("HaEYUJ2aRHs", ATV, "Dynamite", 200, "BTS");

        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("gdZLi9oWNZg", OMV, "BTS (\ubc29\ud0c4\uc18c\ub144\ub2e8) 'Dynamite' Official MV", 224, "BTS"),
                track("AbCdEfGhIjK", OMV, "BTS - Dynamite (Official Video)", 204, "BTS")));

        assertEquals(Kind.EXACT, resolution.kind());
        assertEquals("AbCdEfGhIjK", resolution.first().videoId());
    }

    @Test public void aRemixOrALiveRecordingIsNeverOffered() {
        Track song = track("FXovf5dsRTw", ATV, "Despacito", 229, "Luis Fonsi");

        assertEquals(Kind.NONE, SongVideoCounterpart.match(song, List.of(
                track("AbCdEfGhIjK", OMV, "Luis Fonsi - Despacito (Remix)", 229, "Luis Fonsi"),
                track("BcDeFgHiJkL", OMV, "Luis Fonsi - Despacito (Live)", 240, "Luis Fonsi"),
                track("CdEfGhIjKlM", OMV, "Despacito Acoustic", 229, "Luis Fonsi"))).kind());
    }

    @Test public void anUnknownLengthIsNoReasonToRefuse() {
        Track song = track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 0, "Rick Astley");

        assertEquals(Kind.EXACT, SongVideoCounterpart.match(song, List.of(
                track("dQw4w9WgXcQ", OMV, "Never Gonna Give You Up (Official Video)", 214, "Rick Astley"))).kind());
    }

    @Test public void onlyTheOtherTypeIsOffered() {
        Track song = track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley");
        Resolution resolution = SongVideoCounterpart.match(song, List.of(
                track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley"),
                track("AbCdEfGhIjK", ATV, "Never Gonna Give You Up", 214, "Rick Astley"),
                track("BcDeFgHiJkL", UGC, "Never Gonna Give You Up", 214, "Rick Astley")));

        assertEquals(Kind.NONE, resolution.kind());
    }

    @Test public void aTrackThatIsNeitherASongNorAMusicVideoHasNoCounterpart() {
        Track upload = track("BcDeFgHiJkL", UGC, "Never Gonna Give You Up", 214, "Rick Astley");

        assertNull(SongVideoCounterpart.wantedType(upload));
        assertEquals(Kind.NONE, SongVideoCounterpart.match(upload, List.of(
                track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley"))).kind());
    }

    @Test public void theSameVideoListedTwiceIsOneMatch() {
        Track song = track("lYBUbBu4W08", ATV, "Never Gonna Give You Up", 214, "Rick Astley");
        Track video = track("dQw4w9WgXcQ", OMV, "Never Gonna Give You Up (Official Video)", 214, "Rick Astley");

        assertEquals(Kind.EXACT, SongVideoCounterpart.match(song, List.of(video, video)).kind());
    }

    @Test public void tooManyMatchesAreCappedAtTheClosestInLength() {
        Track song = track("lYBUbBu4W08", ATV, "Song", 200, "Artist");
        List<Track> videos = new ArrayList<>();
        for (int i = 0; i < SongVideoCounterpart.MAX_CHOICES + 3; i++) {
            videos.add(track("video" + String.format("%06d", i), OMV, "Song (Official Video)", 200 + 5 * i, "Artist"));
        }

        Resolution resolution = SongVideoCounterpart.match(song, videos);

        assertEquals(SongVideoCounterpart.MAX_CHOICES, resolution.tracks().size());
        assertEquals("video000000", resolution.first().videoId());
    }

    // endregion

    // region Titles

    @Test public void aFeaturedArtistAndTheArtistPrefixAreNotPartOfTheName() {
        List<String> artists = List.of("Luis Fonsi");

        assertEquals("despacito", SongVideoCounterpart.titleParts("Despacito ft. Daddy Yankee", artists).core());
        assertEquals("despacito", SongVideoCounterpart.titleParts("Luis Fonsi - Despacito", artists).core());
        assertEquals("despacito", SongVideoCounterpart.titleParts("Despacito (feat. Daddy Yankee)", artists).core());
        assertEquals("anti hero", SongVideoCounterpart.titleParts("Anti-Hero", List.of("Taylor Swift")).core());
    }

    @Test public void aDashThatIsNotAfterTheArtistIsAQualifier() {
        SongVideoCounterpart.TitleParts parts = SongVideoCounterpart.titleParts(
                "Mr. Brightside - Live at Wembley", List.of("The Killers"));

        assertEquals("mr brightside", parts.core());
        assertTrue(parts.qualifiers().contains("live"));
        assertTrue(parts.qualifiers().contains("wembley"));
    }

    @Test public void theSearchIsTheNameOfTheSongAndItsArtist() {
        Track video = track("dQw4w9WgXcQ", OMV, "Rick Astley - Never Gonna Give You Up (Official Video)", 214,
                "Rick Astley");

        assertEquals("never gonna give you up rick astley", SongVideoCounterpart.searchQuery(video));
        assertEquals(SongVideoCounterpart.SONGS_FILTER, SongVideoCounterpart.searchFilter(ATV));
        assertEquals(SongVideoCounterpart.VIDEOS_FILTER, SongVideoCounterpart.searchFilter(OMV));
    }

    // endregion

    // region Responses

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

    private static JSONObject searchRow(String id, String type, String title, String... byline)
            throws Exception {
        JSONObject titleText = text(title);
        titleText.getJSONArray("runs").getJSONObject(0).put("navigationEndpoint", endpoint(id, type));
        JSONObject column = new JSONObject().put("musicResponsiveListItemFlexColumnRenderer",
                new JSONObject().put("text", text(byline)));
        return new JSONObject().put("musicResponsiveListItemRenderer", new JSONObject().put("flexColumns",
                new JSONArray().put(new JSONObject().put("musicResponsiveListItemFlexColumnRenderer",
                        new JSONObject().put("text", titleText))).put(column)));
    }

    private static JSONObject panelRow(String id, String type, String title, String length, String... byline)
            throws Exception {
        return new JSONObject().put("videoId", id).put("title", text(title)).put("longBylineText", text(byline))
                .put("lengthText", text(length)).put("navigationEndpoint", endpoint(id, type));
    }

    @Test public void searchRowsAreReadWithTheirArtistsDetailAndLength() throws Exception {
        JSONObject response = new JSONObject().put("contents", new JSONArray()
                .put(searchRow("FXovf5dsRTw", ATV, "Despacito", "Luis Fonsi", ", ", "Daddy Yankee", " \u2022 ",
                        "VIDA", " \u2022 ", "3:49"))
                .put(searchRow("kJQP7kiw5Fk", OMV, "Luis Fonsi - Despacito ft. Daddy Yankee", "Luis Fonsi",
                        " \u2022 ", "8.4B views", " \u2022 ", "4:42"))
                .put(new JSONObject().put("musicShelfRenderer", new JSONObject())));

        List<Track> tracks = SongVideoCounterpart.searchTracks(response);

        assertEquals(2, tracks.size());
        assertEquals(new Track("FXovf5dsRTw", ATV, "Despacito", List.of("Luis Fonsi", "Daddy Yankee"), "VIDA", 229),
                tracks.get(0));
        assertEquals(new Track("kJQP7kiw5Fk", OMV, "Luis Fonsi - Despacito ft. Daddy Yankee",
                List.of("Luis Fonsi"), "8.4B views", 282), tracks.get(1));
        assertEquals(Kind.EXACT, SongVideoCounterpart.match(tracks.get(1), List.of(tracks.get(0))).kind());
    }

    @Test public void aRowWithoutAVideoIsSkipped() throws Exception {
        JSONObject noEndpoint = searchRow("FXovf5dsRTw", ATV, "Despacito", "Luis Fonsi", " \u2022 ", "3:49");
        noEndpoint.getJSONObject("musicResponsiveListItemRenderer").getJSONArray("flexColumns").getJSONObject(0)
                .getJSONObject("musicResponsiveListItemFlexColumnRenderer").getJSONObject("text")
                .getJSONArray("runs").getJSONObject(0).remove("navigationEndpoint");

        assertTrue(SongVideoCounterpart.searchTracks(new JSONObject().put("contents",
                new JSONArray().put(noEndpoint))).isEmpty());
        assertTrue(SongVideoCounterpart.searchTracks(new JSONObject().put("contents",
                new JSONArray().put(searchRow("bad", ATV, "Despacito", "Luis Fonsi", " \u2022 ", "3:49"))))
                .isEmpty());
    }

    @Test public void theUpNextRowOfTheTrackIsItsPanel() throws Exception {
        JSONObject response = new JSONObject().put("contents", new JSONArray()
                .put(new JSONObject().put("playlistPanelVideoRenderer",
                        panelRow("lYBUbBu4W08", ATV, "Never Gonna Give You Up", "3:34", "Rick Astley", " \u2022 ",
                                "Whenever You Need Somebody", " \u2022 ", "1987")))
                .put(new JSONObject().put("playlistPanelVideoRenderer",
                        panelRow("raBobo3GZYA", ATV, "Whenever You Need Somebody", "3:52", "Rick Astley"))));

        Panel panel = SongVideoCounterpart.readPanel(response, "lYBUbBu4W08");

        assertNotNull(panel.current());
        assertEquals(ATV, panel.current().type());
        assertEquals("Never Gonna Give You Up", panel.current().title());
        assertEquals(List.of("Rick Astley"), panel.current().artists());
        assertEquals(214, panel.current().seconds());
        assertTrue(panel.linked().isEmpty());
        assertNull(SongVideoCounterpart.readPanel(response, "dQw4w9WgXcQ").current());
    }

    @Test public void theVersionTheAppLinksIsTakenWithoutASearch() throws Exception {
        JSONObject wrapper = new JSONObject().put("playlistPanelVideoWrapperRenderer", new JSONObject()
                .put("primaryRenderer", new JSONObject().put("playlistPanelVideoRenderer",
                        panelRow("lYBUbBu4W08", ATV, "Never Gonna Give You Up", "3:34", "Rick Astley")))
                .put("counterpart", new JSONArray().put(new JSONObject().put("counterpartRenderer",
                        new JSONObject().put("playlistPanelVideoRenderer",
                                panelRow("dQw4w9WgXcQ", OMV, "Never Gonna Give You Up (Video)", "3:33",
                                        "Rick Astley", " \u2022 ", "1.6B views"))))));
        JSONObject response = new JSONObject().put("contents", new JSONArray().put(wrapper));

        Panel fromSong = SongVideoCounterpart.readPanel(response, "lYBUbBu4W08");
        Panel fromVideo = SongVideoCounterpart.readPanel(response, "dQw4w9WgXcQ");

        assertEquals("dQw4w9WgXcQ", SongVideoCounterpart.linkedVersion(fromSong, OMV).videoId());
        assertNull(SongVideoCounterpart.linkedVersion(fromSong, ATV));
        assertEquals("lYBUbBu4W08", SongVideoCounterpart.linkedVersion(fromVideo, ATV).videoId());
        assertEquals(OMV, fromVideo.current().type());
    }

    // endregion
}
