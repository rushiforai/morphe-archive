/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Player responses shaped like the real ones of YouTube: the response of the CNBC video of issue 152 lists
 * auto dub tracks, whose Korean text is a translation of English speech.
 */
public class TranscriptSourceSelectorTest {

    private static final String TIMEDTEXT = "https://www.youtube.com/api/timedtext?v=abc&caps=asr&xoaf=5&hl=en";

    private final List<JSONObject> tracks = new ArrayList<>();
    private final JSONArray formats = new JSONArray();
    private final JSONArray audioTracks = new JSONArray();
    private final JSONArray translationSources = new JSONArray();
    private int defaultAudioTrackIndex = -1;

    private JSONObject track(String language, String kind, String variant) throws Exception {
        String url = TIMEDTEXT + (kind.isEmpty() ? "" : "&kind=" + kind) + "&lang=" + language
                + (variant.isEmpty() ? "" : "&variant=" + variant) + "&fmt=srv3";
        return new JSONObject().put("baseUrl", url).put("languageCode", language)
                .put("kind", kind).put("vssId", (kind.equals("asr") ? "a." : ".") + language);
    }

    private TranscriptSourceSelectorTest add(String language, String kind, String variant) throws Exception {
        tracks.add(track(language, kind, variant));
        return this;
    }

    private TranscriptSourceSelectorTest audioFormat(String id, boolean isDefault, boolean autoDubbed)
            throws Exception {
        formats.put(new JSONObject().put("audioTrack", new JSONObject()
                .put("id", id).put("audioIsDefault", isDefault).put("isAutoDubbed", autoDubbed)));
        return this;
    }

    private TranscriptSourceSelectorTest translationSource(int index) {
        translationSources.put(index);
        return this;
    }

    private JSONObject response(boolean withStreamingData) throws Exception {
        JSONObject renderer = new JSONObject().put("captionTracks", new JSONArray(tracks))
                .put("audioTracks", audioTracks).put("defaultTranslationSourceTrackIndices", translationSources);
        if (defaultAudioTrackIndex >= 0) renderer.put("defaultAudioTrackIndex", defaultAudioTrackIndex);

        JSONObject response = new JSONObject().put("captions",
                new JSONObject().put("playerCaptionsTracklistRenderer", renderer));
        if (withStreamingData) response.put("streamingData", new JSONObject().put("adaptiveFormats", formats));
        return response;
    }

    private TranscriptSourceSelector.Choice choose(String target) throws Exception {
        TranscriptSourceSelector.Choice choice = TranscriptSourceSelector.choose(response(true), target);
        assertNotNull(choice);
        return choice;
    }

    /** The English CNBC video with auto dubbing: 21 translated tracks around the English ones. */
    private TranscriptSourceSelectorTest autoDubbedEnglishVideo() throws Exception {
        add("ar", "asr", "timing-optimized");
        add("en", "", "");
        add("en", "asr", "unified");
        add("ja", "asr", "timing-optimized");
        add("ko", "asr", "timing-optimized");
        audioFormat("ko.10", false, true);
        audioFormat("en-US.4", true, false);
        audioFormat("ar.10", false, true);
        translationSource(1);
        return this;
    }

    @Test
    public void autoDubbedKoreanTrackIsNotTakenAsTheSpokenLanguageOfAnEnglishVideo() throws Exception {
        autoDubbedEnglishVideo();

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("en", choice.trackLanguage);
        assertTrue(choice.url, choice.url.endsWith("&lang=en&fmt=srv3"));
        assertEquals("en-US", choice.spokenLanguage);
        assertTrue(TranscriptFetcher.isSpokenLanguageDifferent("ko-KR", choice.trackLanguage));
    }

    @Test
    public void recognisedEnglishTrackIsUsedWhenTheVideoHasNoUploadedCaptions() throws Exception {
        add("ko", "asr", "timing-optimized");
        add("en", "asr", "unified");
        audioFormat("ko.10", false, true);
        audioFormat("en-US.4", true, false);

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("en", choice.trackLanguage);
        assertTrue(choice.url, choice.url.contains("variant=unified"));
    }

    @Test
    public void spokenLanguageComesFromTheCaptionDefaultsWhenStreamingDataIsMissing() throws Exception {
        autoDubbedEnglishVideo();
        audioTracks.put(new JSONObject().put("audioTrackId", "ko.10"));
        audioTracks.put(new JSONObject().put("audioTrackId", "en-US.4"));
        defaultAudioTrackIndex = 1;

        TranscriptSourceSelector.Choice choice = TranscriptSourceSelector.choose(response(false), "ko-KR");

        assertEquals("en", choice.trackLanguage);
        assertEquals("en-US", choice.spokenLanguage);
    }

    @Test
    public void autoDubbedAudioIsNeverTheOriginalLanguage() throws Exception {
        add("en", "asr", "");
        add("ko", "asr", "timing-optimized");
        audioFormat("ko.10", true, true);

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("en", choice.spokenLanguage);
        assertEquals("the track that is not a dub is the better guess", "en", choice.trackLanguage);
    }

    @Test
    public void localizedDefaultAudioDoesNotOverrideTheOriginalCaptionSource() throws Exception {
        autoDubbedEnglishVideo();
        audioTracks.put(new JSONObject().put("audioTrackId", "ko.10"));
        defaultAudioTrackIndex = 0;

        TranscriptSourceSelector.Choice choice = TranscriptSourceSelector.choose(response(false), "ko-KR");

        assertEquals("en", choice.spokenLanguage);
        assertTrue(choice.url, choice.url.endsWith("&lang=en&fmt=srv3"));
    }

    @Test
    public void koreanVideoWithKoreanSpeechIsGenuinelyInTheTargetLanguage() throws Exception {
        add("en", "asr", "timing-optimized");
        add("ko", "asr", "unified");
        add("ja", "asr", "timing-optimized");
        audioFormat("en-US.10", false, true);
        audioFormat("ko.4", true, false);

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("ko", choice.trackLanguage);
        assertEquals("ko", choice.spokenLanguage);
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("ko-KR", choice.trackLanguage));
    }

    @Test
    public void koreanVideoIsTranslatedForAnEnglishViewer() throws Exception {
        add("en", "asr", "timing-optimized");
        add("ko", "asr", "unified");
        audioFormat("en-US.10", false, true);
        audioFormat("ko.4", true, false);

        TranscriptSourceSelector.Choice choice = choose("en-US");

        assertEquals("the English track is a dub, not the speech", "ko", choice.trackLanguage);
        assertEquals("ko", choice.spokenLanguage);
        assertTrue(TranscriptFetcher.isSpokenLanguageDifferent("en-US", choice.trackLanguage));
    }

    @Test
    public void uploadedTrackInTheTargetLanguageIsUsedAsIs() throws Exception {
        add("en", "", "");
        add("en", "asr", "");
        add("ko", "", "");
        translationSource(0);

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("ko", choice.trackLanguage);
        assertEquals("en", choice.spokenLanguage);
        assertTrue(choice.url, choice.url.endsWith("&lang=ko&fmt=srv3"));
    }

    @Test
    public void manyUploadedTracksFollowTheTranslationSourceInsteadOfEnglishOrTheFirstTrack() throws Exception {
        add("sq", "", "");
        add("fr", "", "");
        add("en", "", "");
        add("fr", "asr", "");
        translationSource(1);

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("fr", choice.trackLanguage);
        assertEquals("fr", choice.spokenLanguage);
        assertTrue(choice.url, choice.url.endsWith("&lang=fr&fmt=srv3"));
    }

    @Test
    public void onlyRecognisedLanguageIsTheSpokenLanguageWithoutAnyOtherHint() throws Exception {
        add("en", "", "");
        add("de", "asr", "");
        add("es", "", "");

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("de", choice.spokenLanguage);
        assertEquals("de", choice.trackLanguage);
    }

    @Test
    public void onlyOriginalRecognitionTrackWinsOverDubsAndOtherUploadedLanguages() throws Exception {
        add("ko", "asr", "timing-optimized");
        add("ar", "", "");
        add("fr", "", "");
        add("ja", "asr", "timing-optimized");
        add("de", "asr", "unified");

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("de", choice.spokenLanguage);
        assertEquals("de", choice.trackLanguage);
    }

    @Test
    public void translatedTracksAreIgnoredWhileOriginalOnesExist() throws Exception {
        add("en", "asr", "");
        JSONObject translated = track("en", "", "");
        translated.put("baseUrl", translated.getString("baseUrl") + "&tlang=ko");
        tracks.add(0, translated);
        add("en", "", "gemini");

        TranscriptSourceSelector.Choice choice = choose("ko-KR");

        assertEquals("en", choice.trackLanguage);
        assertFalse(choice.url, choice.url.contains("tlang"));
        assertFalse(choice.url, choice.url.contains("gemini"));
    }

    @Test
    public void translatedTrackTextIsLabelledWithTheLanguageItWasTranslatedTo() throws Exception {
        JSONObject translated = track("en", "", "");
        translated.put("baseUrl", translated.getString("baseUrl") + "&tlang=ko");
        tracks.add(translated);

        List<TranscriptSourceSelector.Track> parsed = TranscriptSourceSelector.parseTracks(
                response(false).getJSONObject("captions").getJSONObject("playerCaptionsTracklistRenderer"));

        assertEquals(1, parsed.size());
        assertEquals("ko", parsed.get(0).language);
        assertTrue(parsed.get(0).machineTranslated);
    }

    @Test
    public void machineTranslatedTrackIsAFallbackWhenNothingElseIsListed() throws Exception {
        add("en", "", "gemini");

        assertEquals("en", choose("ko-KR").trackLanguage);
    }

    @Test
    public void videoWithoutCaptionTracksHasNoChoice() throws Exception {
        assertNull(TranscriptSourceSelector.choose(new JSONObject(), "ko-KR"));
        assertNull(TranscriptSourceSelector.choose(response(true), "ko-KR"));
    }

    @Test
    public void legacyLanguageCodesOfYouTubeAndAndroidAreTheSameLanguage() {
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("he-IL", "iw"));
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("id-ID", "in"));
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("nb-NO", "no"));
        assertTrue(TranscriptFetcher.isSpokenLanguageDifferent("he-IL", "id"));
    }

    @Test
    public void portugueseKeepsItsRegionWhenTheTrackListsOne() {
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("pt-BR", "pt-BR"));
        assertTrue(TranscriptFetcher.isSpokenLanguageDifferent("pt-BR", "pt-PT"));
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("en-GB", "en-US"));
    }

    @Test
    public void everyTranscriptKeepsTheLanguageOfItsOwnFetch() {
        TranscriptFetcher.Transcript english = new TranscriptFetcher.Transcript(
                List.of(new TranscriptSegment(0, 1000, "Hello", "en")), "en");
        TranscriptFetcher.Transcript korean = new TranscriptFetcher.Transcript(
                List.of(new TranscriptSegment(0, 1000, "안녕", "ko")), "ko");

        assertTrue(english.needsTranslation("ko-KR"));
        assertFalse(korean.needsTranslation("ko-KR"));
        assertTrue(english.needsTranslation("ko-KR"));
        assertTrue(new TranscriptFetcher.Transcript(List.of(), null).isEmpty());
    }
}
