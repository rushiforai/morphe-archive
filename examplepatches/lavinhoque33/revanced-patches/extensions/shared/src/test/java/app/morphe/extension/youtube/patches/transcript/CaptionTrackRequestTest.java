/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrack;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrackList;
import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Captions;
import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Line;
import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Track;

public class CaptionTrackRequestTest {

    /**
     * An AI dubbed video, which has no default track and an auto-generated track for every dubbed language.
     */
    private static final String DUBBED = """
            {"captions": {"playerCaptionsTracklistRenderer": {
              "captionTracks": [
                {"baseUrl": "ar", "languageCode": "ar", "kind": "asr"},
                {"baseUrl": "en", "languageCode": "en", "kind": "asr"},
                {"baseUrl": "es", "languageCode": "es", "kind": "asr"}
              ],
              "audioTracks": [{"captionTrackIndices": [1, 0, 2]}, {"captionTrackIndices": [0, 1, 2]}],
              "defaultAudioTrackIndex": 0
            }}}""";

    private static final String UPLOADED = """
            {"captions": {"playerCaptionsTracklistRenderer": {
              "captionTracks": [
                {"baseUrl": "ar", "languageCode": "ar"},
                {"baseUrl": "en", "languageCode": "en-US",
                  "name": {"runs": [{"text": "English "}, {"text": "(United States)"}]}},
                {"baseUrl": "es", "languageCode": "es"}
              ],
              "audioTracks": [
                {"captionTrackIndices": [0, 1, 2], "defaultCaptionTrackIndex": 1, "hasDefaultTrack": true}
              ]
            }}}""";

    private static String sources(String json, String appLanguage) throws JSONException {
        return CaptionTrackRequest.parseCaptions(new JSONObject(json))
                .sources(Locale.forLanguageTag(appLanguage)).stream()
                .map(source -> source.track().url() + (source.translated() ? " translated" : ""))
                .collect(Collectors.joining(","));
    }

    @Test
    public void startsWithTheTranscriptOfThePanel() throws JSONException {
        // The panel shows an uploaded track of the app language, or the default track.
        assertEquals("es,ar,en", sources(UPLOADED, "es-MX"));
        assertEquals("en,ar,es", sources(UPLOADED, "en-AU"));
        // It does not show the captions of a dub, even in the language of the app.
        assertEquals("en,ar,es", sources(DUBBED, "es"));
    }

    @Test
    public void addsATranslationToAnAppLanguageWithoutTranscript() throws JSONException {
        assertEquals("en,en translated,ar,es", sources(UPLOADED, "de-AT"));
        assertEquals("en,en translated,ar,es", sources(DUBBED, "de"));
    }

    @Test
    public void namesTracksLikeTheResponse() throws JSONException {
        List<Track> tracks = CaptionTrackRequest.parseCaptions(new JSONObject(UPLOADED)).tracks();

        assertEquals("English (United States)", tracks.get(1).name());
        assertEquals("ar", tracks.get(0).name());
    }

    @Test
    public void usesTheSpokenLanguageWithoutADefaultTrack() {
        CaptionTrack.Builder automatic = CaptionTrack.newBuilder()
                .setBaseUrl("en asr").setLanguageCode("en").setKind("asr");
        CaptionTrackList.Builder list = CaptionTrackList.newBuilder()
                .addCaptionTracks(CaptionTrack.newBuilder().setBaseUrl("ar").setLanguageCode("ar"))
                .addCaptionTracks(automatic);

        assertEquals("en asr", CaptionTrackRequest.parseCaptions(list.build()).transcriptTrack(Locale.GERMAN).url());

        list.addCaptionTracks(CaptionTrack.newBuilder().setBaseUrl("en-GB").setLanguageCode("en-GB"));
        assertEquals("en-GB", CaptionTrackRequest.parseCaptions(list.build()).transcriptTrack(Locale.GERMAN).url());

        list.addDefaultTranslationSourceTrackIndices(0);
        assertEquals("ar", CaptionTrackRequest.parseCaptions(list.build()).transcriptTrack(Locale.GERMAN).url());
    }

    @Test
    public void hasNoSourcesWithoutCaptions() throws JSONException {
        Captions captions = CaptionTrackRequest.parseCaptions(new JSONObject("{}"));

        assertNull(captions.transcriptTrack(Locale.ENGLISH));
        assertTrue(captions.sources(Locale.ENGLISH).isEmpty());
    }

    @Test
    public void readsLinesAndSkipsWindowEvents() throws JSONException {
        List<Line> lines = CaptionTrackRequest.parseLines(new JSONArray("""
                [{"tStartMs": 0, "dDurationMs": 5240309, "id": 1},
                 {"tStartMs": 0, "dDurationMs": 5960,
                  "segs": [{"utf8": "Welcome"}, {"utf8": " to 2020", "tOffsetMs": 800}]},
                 {"tStartMs": 2910, "dDurationMs": 3050, "aAppend": 1, "segs": [{"utf8": "\\n"}]},
                 {"tStartMs": "7580", "segs": [{"utf8": "two\\nrows"}]}]"""));

        assertEquals(List.of(new Line(0, 5960, "Welcome to 2020"), new Line(7580, 2000, "two\nrows")), lines);
    }

    @Test
    public void replacesTheFormatOfTheUrlOnly() {
        assertEquals("https://www.youtube.com/api/timedtext?v=a&signature=B%2C.c&lang=en&fmt=json3",
                CaptionTrackRequest.withJsonFormat(
                        "https://www.youtube.com/api/timedtext?v=a&signature=B%2C.c&fmt=srv3&lang=en"));
    }
}
