/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Chooses the caption track a voice over is made from, using only the player response.
 *
 * <p>The list of caption tracks is not a list of what is spoken. YouTube also lists tracks that are
 * machine translations, for example the {@code a.ko} track (kind {@code asr}, Korean text) of an English
 * video with auto dubbing. Taking the language of such a track as the spoken language makes a video
 * look as if it were already in the viewer's language, so the translation provider is never asked.
 * The spoken language comes from the original audio track first, then from YouTube's own translation
 * source track, then from the only automatic or uploaded language of the video.
 */
final class TranscriptSourceSelector {

    /** One entry of the caption track list. */
    static final class Track {
        final int index;
        final String url;
        /** Language of the text of the track (BCP-47 as listed by YouTube, for example {@code en} or {@code pt-BR}). */
        final String language;
        /** Speech recognition track, as opposed to a track uploaded by the channel. */
        final boolean automatic;
        /** Text translated by YouTube from another track, so its language says nothing about the speech. */
        final boolean machineTranslated;

        Track(int index, String url, String language, boolean automatic, boolean machineTranslated) {
            this.index = index;
            this.url = url;
            this.language = language;
            this.automatic = automatic;
            this.machineTranslated = machineTranslated;
        }
    }

    /** The chosen caption track. */
    static final class Choice {
        final String url;
        /** Language of the text the track delivers. */
        final String trackLanguage;
        /** Language of the speech, or null when the player response does not tell. */
        @Nullable
        final String spokenLanguage;

        Choice(String url, String trackLanguage, @Nullable String spokenLanguage) {
            this.url = url;
            this.trackLanguage = trackLanguage;
            this.spokenLanguage = spokenLanguage;
        }
    }

    private static final String VARIANT_GEMINI = "gemini";
    private static final String VARIANT_TIMING_OPTIMIZED = "timing-optimized";

    private TranscriptSourceSelector() {
    }

    /**
     * @param targetLang the language the voice over is made in (BCP-47).
     * @return the track to use, or null when the video lists no caption track.
     */
    @Nullable
    static Choice choose(JSONObject playerResponse, String targetLang) {
        JSONObject captions = captionsOf(playerResponse);
        if (captions == null) return null;

        List<Track> tracks = parseTracks(captions);
        if (tracks.isEmpty()) return null;

        // The viewer's default audio may itself be a dub. Never let it outrank an original caption.
        if (firstMatch(tracks, track -> !track.machineTranslated) != null) {
            tracks.removeIf(track -> track.machineTranslated);
        }
        String spoken = detectSpokenLanguage(playerResponse, captions, tracks);
        Track track = pickTrack(tracks, targetLang, spoken);
        return new Choice(track.url, track.language, spoken);
    }

    @Nullable
    private static JSONObject captionsOf(JSONObject playerResponse) {
        JSONObject captions = playerResponse.optJSONObject("captions");
        return captions == null ? null : captions.optJSONObject("playerCaptionsTracklistRenderer");
    }

    static List<Track> parseTracks(JSONObject captions) {
        List<Track> tracks = new ArrayList<>();
        JSONArray array = captions.optJSONArray("captionTracks");
        if (array == null) return tracks;

        for (int i = 0, length = array.length(); i < length; i++) {
            JSONObject entry = array.optJSONObject(i);
            if (entry == null) continue;

            String url = entry.optString("baseUrl", "");
            if (url.isEmpty()) continue;

            String translatedTo = queryParameter(url, "tlang");
            String language = translatedTo != null ? translatedTo : entry.optString("languageCode", "");
            if (language.isEmpty()) language = valueOrEmpty(queryParameter(url, "lang"));
            if (language.isEmpty()) continue;

            String variant = queryParameter(url, "variant");
            boolean automatic = "asr".equals(entry.optString("kind", ""))
                    || entry.optString("vssId", "").startsWith("a.");
            boolean machineTranslated = translatedTo != null || VARIANT_GEMINI.equals(variant)
                    || VARIANT_TIMING_OPTIMIZED.equals(variant);
            tracks.add(new Track(i, url, language, automatic, machineTranslated));
        }
        return tracks;
    }

    /**
     * @return the language that is spoken in the video, or null if the player response does not say.
     */
    @Nullable
    static String detectSpokenLanguage(JSONObject playerResponse, JSONObject captions, List<Track> tracks) {
        String audio = originalAudioLanguage(playerResponse, captions);
        if (audio != null && firstMatch(tracks, track -> !track.machineTranslated
                && sameBaseLanguage(audio, track.language)) != null) return audio;

        String translationSource = translationSourceLanguage(captions, tracks);
        if (translationSource != null) return translationSource;

        String automatic = onlyLanguage(tracks, track -> track.automatic && !track.machineTranslated);
        if (automatic != null) return automatic;

        return onlyLanguage(tracks, track -> !track.machineTranslated);
    }

    /** The audio track that is neither a dub nor an auto dub: the one the video was published with. */
    @Nullable
    private static String originalAudioLanguage(JSONObject playerResponse, JSONObject captions) {
        JSONObject streamingData = playerResponse.optJSONObject("streamingData");
        if (streamingData != null) {
            for (String key : new String[]{"adaptiveFormats", "formats"}) {
                String language = originalAudioLanguage(streamingData.optJSONArray(key));
                if (language != null) return language;
            }
        }

        JSONArray audioTracks = captions.optJSONArray("audioTracks");
        final int defaultIndex = captions.optInt("defaultAudioTrackIndex", -1);
        if (audioTracks == null || defaultIndex < 0 || defaultIndex >= audioTracks.length()) return null;

        JSONObject audioTrack = audioTracks.optJSONObject(defaultIndex);
        return audioTrack == null ? null : languageOfAudioTrackId(audioTrack.optString("audioTrackId", ""));
    }

    @Nullable
    private static String originalAudioLanguage(@Nullable JSONArray formats) {
        if (formats == null) return null;

        for (int i = 0, length = formats.length(); i < length; i++) {
            JSONObject format = formats.optJSONObject(i);
            JSONObject audioTrack = format == null ? null : format.optJSONObject("audioTrack");
            if (audioTrack == null || !audioTrack.optBoolean("audioIsDefault", false)
                    || audioTrack.optBoolean("isAutoDubbed", false)) {
                continue;
            }

            String language = languageOfAudioTrackId(audioTrack.optString("id", ""));
            if (language != null) return language;
        }
        return null;
    }

    /** Audio track ids are the language followed by a number, for example {@code en-US.4} or {@code ko.10}. */
    @Nullable
    private static String languageOfAudioTrackId(String id) {
        final int dot = id.indexOf('.');
        String language = dot > 0 ? id.substring(0, dot) : id;
        return language.isEmpty() || "und".equalsIgnoreCase(language) ? null : language;
    }

    /** The track YouTube itself translates from when the viewer picks auto translate. */
    @Nullable
    private static String translationSourceLanguage(JSONObject captions, List<Track> tracks) {
        JSONArray indices = captions.optJSONArray("defaultTranslationSourceTrackIndices");
        if (indices == null) return null;

        for (int i = 0, length = indices.length(); i < length; i++) {
            final int index = indices.optInt(i, -1);
            for (Track track : tracks) {
                if (track.index == index && !track.machineTranslated) return track.language;
            }
        }
        return null;
    }

    /** @return the language shared by every matching track, or null if there is none or they differ. */
    @Nullable
    private static String onlyLanguage(List<Track> tracks, Predicate<Track> filter) {
        String found = null;
        for (Track track : tracks) {
            if (!filter.test(track)) continue;

            if (found == null) {
                found = track.language;
            } else if (!sameBaseLanguage(found, track.language)) {
                return null;
            }
        }
        return found;
    }

    private static Track pickTrack(List<Track> tracks, String targetLang, @Nullable String spoken) {

        // A track uploaded in the viewer's language is written by a person: it is the voice over text.
        Track uploadedInTarget = firstMatch(tracks, track ->
                !track.automatic && !TranscriptFetcher.isSpokenLanguageDifferent(targetLang, track.language));
        if (uploadedInTarget != null) return uploadedInTarget;

        if (spoken != null) {
            Track inSpoken = firstMatch(tracks, track ->
                    !track.automatic && sameBaseLanguage(spoken, track.language));
            if (inSpoken == null) {
                inSpoken = firstMatch(tracks, track -> sameBaseLanguage(spoken, track.language));
            }
            if (inSpoken != null) return inSpoken;
        }

        return pickWithoutSpokenLanguage(tracks, targetLang);
    }

    /**
     * Without knowing the speech, a recognised track is the best guess: speech recognition runs on the
     * audio. A track in the viewer's language comes last, as it is the likeliest to be a translation.
     */
    private static Track pickWithoutSpokenLanguage(List<Track> tracks, String targetLang) {
        Predicate<Track> inOtherLanguage = track ->
                TranscriptFetcher.isSpokenLanguageDifferent(targetLang, track.language);

        Track track = firstMatch(tracks, candidate -> candidate.automatic && inOtherLanguage.test(candidate));
        if (track == null) track = firstMatch(tracks, inOtherLanguage);
        return track != null ? track : tracks.get(0);
    }

    @Nullable
    private static Track firstMatch(List<Track> tracks, Predicate<Track> filter) {
        for (Track track : tracks) {
            if (filter.test(track)) return track;
        }
        return null;
    }

    /** Matches languages by their base subtag, so {@code en-US} audio matches an {@code en} track. */
    static boolean sameBaseLanguage(String first, String second) {
        return baseLanguage(first).equals(baseLanguage(second));
    }

    /** The base subtag, with the codes YouTube and Android still disagree on mapped to one. */
    static String baseLanguage(String language) {
        String base = VoiceCatalog.getIso639(language).toLowerCase(Locale.ROOT);
        switch (base) {
            case "iw":
                return "he";
            case "in":
                return "id";
            case "ji":
                return "yi";
            case "nb":
            case "nn":
                return "no";
            default:
                return base;
        }
    }

    @Nullable
    static String queryParameter(String url, String name) {
        for (String prefix : new String[]{"&" + name + "=", "?" + name + "="}) {
            int start = url.indexOf(prefix);
            if (start < 0) continue;

            start += prefix.length();
            final int end = url.indexOf('&', start);
            String value = end < 0 ? url.substring(start) : url.substring(start, end);
            return value.isEmpty() ? null : value;
        }
        return null;
    }

    private static String valueOrEmpty(@Nullable String value) {
        return value == null ? "" : value;
    }
}
