/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5200
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.innertube.requests.InnerTubeRequestBody;
import app.morphe.extension.shared.innertube.requests.InnerTubeRoutes;
import app.morphe.extension.shared.requests.Route;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.requests.ChannelSearchRequest.ChannelSearchResult;

/**
 * Searches a playlist by listing all of its videos and keeping those whose title or channel
 * has every word of the search. Playlists have no search of their own.
 * <p>
 * The playlist is listed as the signed-in user, so private playlists and Watch later can be searched.
 */
public final class PlaylistSearchRequest {

    public static final class Results {
        /** Title of the playlist, or empty if it is not known. */
        public final String playlistTitle;
        /** Matching videos, in the order of the playlist. */
        public final List<ChannelSearchResult> matches;

        private Results(String playlistTitle, List<ChannelSearchResult> matches) {
            this.playlistTitle = playlistTitle;
            this.matches = matches;
        }
    }

    public interface Callback {
        /**
         * Called on a background thread.
         *
         * @param results    The matches found so far, or null if the playlist could not be listed.
         * @param isComplete Whether the search is done. Pages that could not be listed after the
         *                   first page are left out.
         */
        void onResults(@Nullable Results results, boolean isComplete);
    }

    /**
     * @param searchText Title and channel of the video, which a search matches.
     */
    record Video(ChannelSearchResult result, String searchText) {
    }

    private record ListedPlaylist(String title, List<Video> videos, Map<String, String> requestHeader,
                                  long listedTime) {
    }

    /**
     * A playlist has at most 5000 videos, and a page after the first has 60 videos.
     */
    private static final int MAX_PAGES = 100;

    /**
     * A listed playlist is searched again without listing it again for a while,
     * as searching again with other words is common.
     */
    private static final long CACHE_MILLISECONDS = 5 * 60 * 1000;

    private static final Map<String, ListedPlaylist> cache = Collections.synchronizedMap(
            Utils.createSizeRestrictedMap(5));

    private PlaylistSearchRequest() {
    }

    /**
     * Calls back after each page that has more matching videos, and once more when done.
     */
    public static void fetch(String playlistId, String query, Map<String, String> requestHeader,
                             BooleanSupplier isCancelled, Callback callback) {
        Utils.runOnBackgroundThread(() -> {
            try {
                List<String> queryWords = ChannelUploadsRequest.normalizedWords(query);

                ListedPlaylist cached = cache.get(playlistId);
                if (cached != null && cached.requestHeader.equals(requestHeader)
                        && System.currentTimeMillis() - cached.listedTime < CACHE_MILLISECONDS) {
                    callback.onResults(new Results(cached.title, matches(cached.videos, queryWords)), true);
                    return;
                }

                listPlaylist(playlistId, queryWords, requestHeader, isCancelled, callback);
            } catch (IOException ex) {
                Logger.printInfo(() -> "Could not list playlist: " + playlistId, ex);
                callback.onResults(null, true);
            } catch (Exception ex) {
                Logger.printException(() -> "fetch failure", ex);
                callback.onResults(null, true);
            }
        });
    }

    private static void listPlaylist(String playlistId, List<String> queryWords, Map<String, String> requestHeader,
                                     BooleanSupplier isCancelled, Callback callback)
            throws IOException, JSONException {
        final long startTime = System.currentTimeMillis();

        JSONObject response = sendRequest(InnerTubeRequestBody.browsePlaylistRequestBody(playlistId), requestHeader);
        if (response == null) {
            callback.onResults(null, true);
            return;
        }

        // Only the response of the first page has the header.
        String title = parsePlaylistTitle(response);
        JSONObject page = findPlaylistRenderer(response);
        List<Video> videos = new ArrayList<>();
        List<ChannelSearchResult> matches = new ArrayList<>();
        boolean isComplete = true;

        for (int i = 0; page != null && i < MAX_PAGES; i++) {
            if (isCancelled.getAsBoolean()) {
                return;
            }

            List<Video> pageVideos = parsePage(page);
            videos.addAll(pageVideos);
            List<ChannelSearchResult> pageMatches = matches(pageVideos, queryWords);
            if (!pageMatches.isEmpty()) {
                matches.addAll(pageMatches);
                callback.onResults(new Results(title, new ArrayList<>(matches)), false);
            }

            String continuation = parseContinuation(page);
            if (continuation.isEmpty()) {
                break;
            }

            response = sendNextPageRequest(continuation, requestHeader);
            if (response == null) {
                isComplete = false;
                break;
            }
            JSONObject continuationContents = response.optJSONObject("continuationContents");
            page = continuationContents == null
                    ? null
                    : continuationContents.optJSONObject("playlistVideoListContinuation");
        }

        Logger.printDebug(() -> "Listed " + videos.size() + " videos of playlist: " + playlistId
                + ", matches: " + matches.size() + " took: " + (System.currentTimeMillis() - startTime) + "ms");

        if (isComplete) {
            // A playlist missing pages is not kept, so the next search lists it again.
            cache.put(playlistId, new ListedPlaylist(title, videos, requestHeader, System.currentTimeMillis()));
        }
        callback.onResults(new Results(title, matches), true);
    }

    /**
     * The videos of the pages before a page that could not be listed are still valid,
     * so a failed connection only ends the list here.
     */
    @Nullable
    private static JSONObject sendNextPageRequest(String continuation, Map<String, String> requestHeader)
            throws JSONException {
        try {
            return sendRequest(InnerTubeRequestBody.browseContinuationRequestBody(continuation), requestHeader);
        } catch (IOException ex) {
            Logger.printInfo(() -> "Could not list the next page of the playlist", ex);
            return null;
        }
    }

    @Nullable
    private static JSONObject sendRequest(byte[] requestBody, Map<String, String> requestHeader)
            throws IOException, JSONException {
        return sendRequest(InnerTubeRoutes.BROWSE_PLAYLIST_VIDEOS, requestBody, requestHeader);
    }

    static void collectIds(JSONObject page, Map<String, String> entries) {
        JSONArray items = page.optJSONArray("contents");
        if (items == null) return;
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            JSONObject video = item == null ? null : item.optJSONObject("playlistVideoRenderer");
            if (video == null) continue;
            String id = video.optString("videoId");
            if (!id.isEmpty()) entries.put(id, video.optString("setVideoId"));
        }
    }

    /** The badge needs membership, not search results. Do not publish a truncated playlist as complete. */
    @Nullable
    public static Map<String, String> fetchIds(String playlist, Map<String, String> headers,
                                               BooleanSupplier cancelled) {
        try {
            byte[] body = InnerTubeRequestBody.browsePlaylistRequestBody(playlist);
            Map<String, String> ids = new HashMap<>();
            for (int i = 0; i < MAX_PAGES && !cancelled.getAsBoolean(); i++) {
                JSONObject result = sendRequest(InnerTubeRoutes.BROWSE_SAVED_IDS, body, headers);
                if (result == null) return null;
                JSONObject page = i == 0 ? findPlaylistRenderer(result)
                        : result.getJSONObject("continuationContents").getJSONObject("playlistVideoListContinuation");
                if (page == null) return result.has("contents") ? ids : null;
                collectIds(page, ids);
                String next = parseContinuation(page);
                if (next.isEmpty()) return ids;
                body = InnerTubeRequestBody.browseContinuationRequestBody(next);
            }
        } catch (IOException | JSONException ex) {
            Logger.printInfo(() -> "Could not load saved videos", ex);
        }
        return null;
    }

    @Nullable
    private static JSONObject sendRequest(Route.CompiledRoute route, byte[] requestBody,
                                          Map<String, String> requestHeader) throws IOException, JSONException {
        HttpURLConnection connection = InnerTubeRequestBody.getPlaylistResponseConnectionFromRoute(
                route, requestHeader);
        connection.setFixedLengthStreamingMode(requestBody.length);
        connection.getOutputStream().write(requestBody);

        final int responseCode = connection.getResponseCode();
        if (responseCode == Requester.HTTP_STATUS_CODE_SUCCESS) {
            return Requester.parseJSONObject(connection);
        }
        Logger.printInfo(() -> "Browse playlist failed with code: " + responseCode);
        return null;
    }

    static List<ChannelSearchResult> matches(List<Video> videos, List<String> queryWords) {
        List<ChannelSearchResult> matches = new ArrayList<>();
        for (Video video : videos) {
            if (ChannelUploadsRequest.matches(video.searchText, queryWords)) {
                matches.add(video.result);
            }
        }
        return matches;
    }

    static String parsePlaylistTitle(JSONObject response) {
        JSONObject header = response.optJSONObject("header");
        JSONObject pageHeader = header == null ? null : header.optJSONObject("pageHeaderRenderer");
        return pageHeader == null ? "" : pageHeader.optString("pageTitle");
    }

    /**
     * @return The renderer of the first page of the videos, or null if the playlist has no videos.
     */
    @Nullable
    static JSONObject findPlaylistRenderer(JSONObject response) throws JSONException {
        JSONObject contents = response.optJSONObject("contents");
        if (contents == null) {
            return null;
        }

        JSONArray sections = contents
                .getJSONObject("singleColumnBrowseResultsRenderer")
                .getJSONArray("tabs")
                .getJSONObject(0)
                .getJSONObject("tabRenderer")
                .getJSONObject("content")
                .getJSONObject("sectionListRenderer")
                .getJSONArray("contents");
        for (int i = 0, length = sections.length(); i < length; i++) {
            JSONObject section = sections.getJSONObject(i);
            JSONObject renderer = section.optJSONObject("playlistVideoListRenderer");
            if (renderer != null) {
                return renderer;
            }

            JSONObject itemSection = section.optJSONObject("itemSectionRenderer");
            JSONArray items = itemSection == null ? null : itemSection.optJSONArray("contents");
            for (int j = 0, count = items == null ? 0 : items.length(); j < count; j++) {
                renderer = items.getJSONObject(j).optJSONObject("playlistVideoListRenderer");
                if (renderer != null) {
                    return renderer;
                }
            }
        }
        return null;
    }

    /**
     * @return The token of the next page, or empty if the page is the last one.
     */
    static String parseContinuation(JSONObject page) {
        JSONArray continuations = page.optJSONArray("continuations");
        JSONObject continuation = continuations == null ? null : continuations.optJSONObject(0);
        JSONObject data = continuation == null ? null : continuation.optJSONObject("nextContinuationData");
        return data == null ? "" : data.optString("continuation");
    }

    static List<Video> parsePage(JSONObject page) {
        JSONArray contents = page.optJSONArray("contents");
        if (contents == null) {
            return Collections.emptyList();
        }

        List<Video> videos = new ArrayList<>(contents.length());
        for (int i = 0, length = contents.length(); i < length; i++) {
            JSONObject element = contents.optJSONObject(i);
            JSONObject renderer = element == null ? null : element.optJSONObject("playlistVideoRenderer");
            if (renderer == null) continue;

            String videoId = renderer.optString("videoId");
            String title = ChannelSearchRequest.parseText(renderer.optJSONObject("title"));
            if (videoId.isEmpty() || title.isEmpty()) continue;

            String channelName = ChannelSearchRequest.parseText(renderer.optJSONObject("shortBylineText"));
            List<String> details = new ArrayList<>();
            if (!channelName.isEmpty()) {
                details.add(channelName);
            }
            details.addAll(parseVideoInfo(renderer.optJSONObject("videoInfo")));

            JSONObject thumbnail = renderer.optJSONObject("thumbnail");
            ChannelSearchResult result = ChannelSearchRequest.createResult(videoId, title,
                    thumbnail == null
                            ? ""
                            : ChannelSearchRequest.widestThumbnail(thumbnail.optJSONArray("thumbnails")),
                    ChannelSearchRequest.parseText(renderer.optJSONObject("lengthText")),
                    details);
            videos.add(new Video(result, title + "\n" + channelName));
        }
        return videos;
    }

    /**
     * @return The view count and the age of the video, which are separate runs
     *         with a separator run between them.
     */
    private static List<String> parseVideoInfo(@Nullable JSONObject videoInfo) {
        JSONArray runs = videoInfo == null ? null : videoInfo.optJSONArray("runs");
        if (runs == null) {
            return Collections.emptyList();
        }

        List<String> details = new ArrayList<>();
        for (int i = 0, length = runs.length(); i < length; i++) {
            JSONObject run = runs.optJSONObject(i);
            String text = run == null ? "" : run.optString("text").trim();
            if (!text.isEmpty() && !"•".equals(text)) {
                details.add(text);
            }
        }
        return details;
    }
}
