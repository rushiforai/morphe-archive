/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static app.morphe.extension.youtube.patches.AutoTranslateCaptionsPatch.captionParameters;
import static app.morphe.extension.youtube.patches.AutoTranslateCaptionsPatch.getLanguageKey;
import static app.morphe.extension.youtube.patches.spoof.SpoofVideoStreamsPatch.AVAILABLE_CLIENTS;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionText;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTextRun;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrack;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrackList;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.spoof.ClientType;
import app.morphe.extension.shared.spoof.SpoofVideoStreamsPatch;
import app.morphe.extension.shared.spoof.requests.StreamOrDetailsDataRequest;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTransport;

/**
 * Fetches the caption tracks of a video and the text of a caption track.
 */
final class CaptionTrackRequest {

    private static final int CONNECT_TIMEOUT_MILLISECONDS = 10_000;
    private static final int READ_TIMEOUT_MILLISECONDS = 15_000;
    private static final String PLAYER_URL = "https://www.youtube.com/youtubei/v1/player?prettyPrint=false";
    private static final String CLIENT_VERSION = "20.10.38";
    private static final String USER_AGENT =
            "com.google.android.youtube/" + CLIENT_VERSION + " (Linux; U; Android 11) gzip";

    /**
     * Display time of a caption event without a duration.
     */
    static final long DEFAULT_EVENT_DURATION_MILLISECONDS = 2_000;

    /**
     * @param url       Timedtext url of the track.
     * @param name      Name of the track, such as "English (auto-generated)".
     * @param automatic If the track is auto-generated.
     */
    record Track(String url, String languageCode, String name, boolean automatic) {
    }

    /**
     * @param defaultIndex Index of the default track of the default audio track, or -1 if it is not known.
     */
    record Captions(List<Track> tracks, int defaultIndex) {
        private static final Captions EMPTY = new Captions(List.of(), -1);

        /**
         * The track the transcript panel opens with, which YouTube picks on its servers:
         * an uploaded track of the app language, otherwise the default track.
         * Auto-generated tracks of the app language are skipped, because AI dubbed videos have
         * one for every dubbed language while the panel shows the original language.
         * <p>
         * A language selected in the panel menu is not followed. The panel then requests the
         * transcript with only a server token, so the language is not known here.
         *
         * @return The track, or null if there are no tracks.
         */
        @Nullable
        Track transcriptTrack(Locale appLocale) {
            if (tracks.isEmpty()) {
                return null;
            }

            for (Track track : tracks) {
                if (!track.automatic && isSameLanguage(track.languageCode, appLocale)) {
                    return track;
                }
            }
            return defaultIndex >= 0 ? tracks.get(defaultIndex) : getSpokenLanguageTrack();
        }

        /**
         * @return A track of the language that is spoken in the video, which is the language of the
         *         auto-generated track, or the first track if there is no such track.
         */
        private Track getSpokenLanguageTrack() {
            Track automaticTrack = null;
            for (Track track : tracks) {
                if (track.automatic) {
                    automaticTrack = track;
                    break;
                }
            }
            if (automaticTrack == null) {
                return tracks.get(0);
            }

            String spokenLanguage = getLanguageKey(automaticTrack.languageCode);
            for (Track track : tracks) {
                if (!track.automatic && spokenLanguage.equals(getLanguageKey(track.languageCode))) {
                    return track;
                }
            }
            return automaticTrack;
        }

        /**
         * @return The transcripts of the video, starting with the one the panel opens with. If there is
         *         none in the language of the app, a translation of it to that language is second.
         */
        List<TranscriptSource> sources(Locale appLocale) {
            Track first = transcriptTrack(appLocale);
            if (first == null) {
                return List.of();
            }

            List<TranscriptSource> sources = new ArrayList<>(tracks.size() + 1);
            sources.add(new TranscriptSource(first, false));
            boolean hasAppLanguage = isSameLanguage(first.languageCode, appLocale);
            for (Track track : tracks) {
                if (track != first) {
                    sources.add(new TranscriptSource(track, false));
                    hasAppLanguage |= isSameLanguage(track.languageCode, appLocale);
                }
            }

            if (!hasAppLanguage) {
                sources.add(1, new TranscriptSource(first, true));
            }
            return sources;
        }

        private static boolean isSameLanguage(String languageCode, Locale appLocale) {
            return getLanguageKey(languageCode).equals(getLanguageKey(appLocale.toLanguageTag()));
        }
    }

    /**
     * A caption event with text, which can have line breaks.
     */
    record Line(long startMs, long durationMs, String text) {
    }

    private CaptionTrackRequest() {
    }

    /**
     * Must be called off the main thread.
     */
    static Captions fetchCaptions(String videoId, Locale appLocale) throws IOException, JSONException {
        Utils.verifyOffMainThread();

        JSONObject response = fetchPlayerResponse(videoId, appLocale, null);
        String status = parsePlayabilityStatus(response);
        if ("OK".equals(status)) {
            return parseCaptions(response);
        }

        // YouTube can ask to sign in to confirm that the user is not a bot, such as on a shared network.
        Logger.printInfo(() -> "No captions without sign in, status: " + status + ", video: " + videoId);
        return fetchCaptionsOfPlayerClients(videoId);
    }

    interface PlaylistPlayer {
        JSONObject load(boolean signed) throws IOException, JSONException;
    }

    static Captions fetchPlaylistCaptions(String id, Locale locale, PlaylistTransport transport)
            throws IOException, JSONException {
        // Do not use the stream clients: they can silently retry, switch credentials or swallow a 429.
        return fetchPlaylistCaptions(signed -> signed ? transport.captions(id)
                : fetchPlayerResponse(id, locale, transport));
    }

    static Captions fetchPlaylistCaptions(PlaylistPlayer player) throws IOException, JSONException {
        JSONObject response = player.load(false);
        if ("LOGIN_REQUIRED".equals(parsePlayabilityStatus(response))) response = player.load(true);
        String status = response.getJSONObject("playabilityStatus").getString("status");
        return "OK".equals(status) ? parseCaptions(response) : Captions.EMPTY;
    }

    private static JSONObject fetchPlayerResponse(String videoId, Locale appLocale,
                                                  @Nullable PlaylistTransport transport)
            throws IOException, JSONException {
        JSONObject client = new JSONObject()
                .put("clientName", "ANDROID")
                .put("clientVersion", CLIENT_VERSION)
                // The names of the tracks are in this language.
                .put("hl", appLocale.stripExtensions().toLanguageTag());
        JSONObject body = new JSONObject()
                .put("context", new JSONObject().put("client", client))
                .put("videoId", videoId);

        HttpURLConnection connection = Requester.openConnection(PLAYER_URL);
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("User-Agent", USER_AGENT);
        connection.setRequestProperty("X-YouTube-Client-Name", "3");
        connection.setRequestProperty("X-YouTube-Client-Version", CLIENT_VERSION);
        connection.setDoOutput(true);
        if (transport != null) return transport.json(connection, body.toString().getBytes(StandardCharsets.UTF_8));
        try (OutputStream output = connection.getOutputStream()) {
            output.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        return readJson(connection);
    }

    private static String parsePlayabilityStatus(JSONObject playerResponse) {
        JSONObject playabilityStatus = playerResponse.optJSONObject("playabilityStatus");
        return playabilityStatus == null ? "" : playabilityStatus.optString("status");
    }

    /**
     * The clients that videos are played and downloaded with. Their responses are much larger,
     * as they have the streams of the video.
     */
    private static Captions fetchCaptionsOfPlayerClients(String videoId) throws IOException {
        Map<String, String> requestHeaders = SpoofVideoStreamsPatch.getDownloadRequestHeaders();
        boolean hasResponse = false;
        for (ClientType client : AVAILABLE_CLIENTS) {
            var stream = StreamOrDetailsDataRequest.fetchDownloadStream(videoId, client, requestHeaders);
            if (stream == null) continue;

            hasResponse = true;
            Captions captions = parseCaptions(PlayerResponse.parseFrom(stream.streamingData())
                    .getCaptions().getPlayerCaptionsTracklistRenderer());
            Logger.printDebug(() -> "Caption tracks of " + client + ": " + captions.tracks.size());
            if (!captions.tracks.isEmpty()) {
                return captions;
            }
        }

        if (!hasResponse) {
            throw new IOException("No client can play the video");
        }
        return Captions.EMPTY;
    }

    static Captions parseCaptions(CaptionTrackList trackList) {
        List<Track> tracks = new ArrayList<>(trackList.getCaptionTracksCount());
        for (CaptionTrack track : trackList.getCaptionTracksList()) {
            tracks.add(new Track(track.getBaseUrl(), track.getLanguageCode(),
                    getTrackName(parseText(track.getName()), track.getLanguageCode()),
                    "asr".equals(track.getKind())));
        }

        // The track YouTube translates from is the default one.
        final int defaultIndex = trackList.getDefaultTranslationSourceTrackIndicesCount() == 0
                ? -1
                : trackList.getDefaultTranslationSourceTrackIndices(0);
        return new Captions(tracks, defaultIndex < tracks.size() ? defaultIndex : -1);
    }

    private static String parseText(CaptionText text) {
        StringBuilder builder = new StringBuilder();
        for (CaptionTextRun run : text.getRunsList()) {
            builder.append(run.getText());
        }
        return builder.toString();
    }

    static Captions parseCaptions(JSONObject playerResponse) throws JSONException {
        JSONObject captions = playerResponse.optJSONObject("captions");
        JSONObject renderer = captions == null ? null : captions.optJSONObject("playerCaptionsTracklistRenderer");
        JSONArray captionTracks = renderer == null ? null : renderer.optJSONArray("captionTracks");
        if (captionTracks == null) {
            return Captions.EMPTY;
        }

        List<Track> tracks = new ArrayList<>(captionTracks.length());
        for (int i = 0, length = captionTracks.length(); i < length; i++) {
            JSONObject track = captionTracks.getJSONObject(i);
            String languageCode = track.getString("languageCode");
            tracks.add(new Track(track.getString("baseUrl"), languageCode,
                    getTrackName(parseText(track.optJSONObject("name")), languageCode),
                    "asr".equals(track.optString("kind"))));
        }

        final int defaultIndex = parseDefaultIndex(renderer);
        return new Captions(tracks, defaultIndex < tracks.size() ? defaultIndex : -1);
    }

    private static String getTrackName(String name, String languageCode) {
        return name.isEmpty() ? languageCode : name;
    }

    private static int parseDefaultIndex(JSONObject renderer) {
        JSONArray audioTracks = renderer.optJSONArray("audioTracks");
        JSONObject audioTrack = audioTracks == null
                ? null
                : audioTracks.optJSONObject(renderer.optInt("defaultAudioTrackIndex"));
        if (audioTrack == null) {
            return -1;
        }

        if (audioTrack.optBoolean("hasDefaultTrack")) {
            return audioTrack.optInt("defaultCaptionTrackIndex", -1);
        }
        JSONArray indices = audioTrack.optJSONArray("captionTrackIndices");
        return indices == null ? -1 : indices.optInt(0, -1);
    }

    private static String parseText(@Nullable JSONObject text) {
        if (text == null) {
            return "";
        }

        JSONArray runs = text.optJSONArray("runs");
        if (runs == null) {
            return text.optString("simpleText");
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0, length = runs.length(); i < length; i++) {
            JSONObject run = runs.optJSONObject(i);
            if (run != null) {
                builder.append(run.optString("text"));
            }
        }
        return builder.toString();
    }

    /**
     * Must be called off the main thread.
     *
     * @return Caption events, which have the time of each word if the track has it.
     */
    static JSONArray fetchEvents(Track track, @Nullable PlaylistTransport transport) throws IOException, JSONException {
        Utils.verifyOffMainThread();
        if (captionParameters(track.url) == null) {
            throw new IOException("Not a caption url of YouTube");
        }

        HttpURLConnection connection = Requester.openConnection(withJsonFormat(track.url));
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("User-Agent", USER_AGENT);

        JSONObject response = transport == null ? readJson(connection) : transport.json(connection, null);
        JSONArray events = response.optJSONArray("events");
        return events == null ? new JSONArray() : events;
    }

    /**
     * Keeps the signed query as it is except for the output format.
     */
    static String withJsonFormat(String trackUrl) {
        final int queryStart = trackUrl.indexOf('?') + 1;
        StringBuilder url = new StringBuilder(trackUrl.substring(0, queryStart));
        for (String parameter : trackUrl.substring(queryStart).split("&")) {
            if (!parameter.startsWith("fmt=")) {
                url.append(parameter).append('&');
            }
        }
        return url.append("fmt=json3").toString();
    }

    private static JSONObject readJson(HttpURLConnection connection) throws IOException, JSONException {
        final int status = connection.getResponseCode();
        if (status != Requester.HTTP_STATUS_CODE_SUCCESS) {
            connection.disconnect();
            throw new IOException("Caption response code: " + status);
        }
        return Requester.parseJSONObject(connection);
    }

    /**
     * @param events Events of {@link #fetchEvents}.
     * @return The events that have text. The other ones only position or scroll the caption window.
     */
    static List<Line> parseLines(JSONArray events) {
        List<Line> lines = new ArrayList<>();
        for (int i = 0, length = events.length(); i < length; i++) {
            JSONObject event = events.optJSONObject(i);
            JSONArray segments = event == null ? null : event.optJSONArray("segs");
            final long startMs = segments == null ? -1 : readMilliseconds(event, "tStartMs", -1);
            if (startMs < 0) continue;

            StringBuilder text = new StringBuilder();
            for (int j = 0, segmentsLength = segments.length(); j < segmentsLength; j++) {
                JSONObject segment = segments.optJSONObject(j);
                if (segment != null) {
                    text.append(segment.optString("utf8"));
                }
            }

            String line = text.toString().replace("\r\n", "\n").replace('\r', '\n').trim();
            if (!line.isEmpty()) {
                final long durationMs = readMilliseconds(event, "dDurationMs", 0);
                lines.add(new Line(startMs, durationMs > 0 ? durationMs : DEFAULT_EVENT_DURATION_MILLISECONDS, line));
            }
        }
        return lines;
    }

    static long readMilliseconds(JSONObject event, String key, long fallback) {
        Object value = event.opt(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (!(value instanceof String text)) {
            return fallback;
        }

        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ex) {
            Logger.printDebug(() -> "Invalid caption event time: " + key, ex);
            return fallback;
        }
    }
}
