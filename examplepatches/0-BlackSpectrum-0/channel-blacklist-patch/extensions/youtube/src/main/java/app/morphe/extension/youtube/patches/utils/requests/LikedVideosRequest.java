/*
 * Fork addition: the ids of the videos of the "Liked videos" playlist, for the Watched / liked marker.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import android.util.Base64;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.requests.Route;

public final class LikedVideosRequest {

    /** The playlist of the videos the account liked, the newest like first. */
    private static final String LIKED_PLAYLIST_ID = "LL";

    /**
     * The like status of a video, from the entity updates of the "next" response of the video.
     * The field mask keeps only the like status entities, which is a few hundred bytes. A mask the server
     * rejects (code 400) is replaced by the same request without a mask, which is a few hundred KB.
     */
    private static final Route.CompiledRoute NEXT_LIKE_STATUS_MASKED = new Route(
            Route.Method.POST,
            "next?fields=frameworkUpdates.entityBatchUpdate.mutations.payload.likeStatusEntity&prettyPrint=false"
    ).compile();
    private static final Route.CompiledRoute NEXT_LIKE_STATUS = new Route(
            Route.Method.POST, "next?prettyPrint=false"
    ).compile();

    private static volatile boolean useMask = true;

    public enum LikeStatus {
        LIKED, NOT_LIKED,
        /** The response had no like status for the video. */
        UNKNOWN
    }

    private LikedVideosRequest() {
    }

    /**
     * @return If the like status requests keep only the like status entities of the response.
     */
    public static boolean isLikeStatusMasked() {
        return useMask;
    }

    /**
     * Looks up whether the account liked a video, for the videos that the Liked videos playlist did not list.
     * Must be called off the main thread.
     *
     * @return The status, or null if the request failed.
     */
    @Nullable
    public static LikeStatus fetchLikeStatus(Map<String, String> requestHeader, String videoId) {
        Utils.verifyOffMainThread();
        try {
            final boolean masked = useMask;
            final byte[] body = PlaylistRoutes.videoBody(videoId);
            HttpURLConnection connection = PlaylistRoutes.getConnection(
                    masked ? NEXT_LIKE_STATUS_MASKED : NEXT_LIKE_STATUS, requestHeader);
            connection.setFixedLengthStreamingMode(body.length);
            connection.getOutputStream().write(body);
            final int responseCode = connection.getResponseCode();
            if (responseCode == 400 && masked) {
                Logger.printInfo(() -> "Like status field mask rejected, requests are sent without it");
                useMask = false;
                connection.disconnect();
                return null;
            }
            if (responseCode != Requester.HTTP_STATUS_CODE_SUCCESS) {
                Logger.printInfo(() -> "Like status request failed with code: " + responseCode);
                connection.disconnect();
                return null;
            }
            JSONObject json = Requester.parseJSONObjectAndDisconnect(connection);
            final LikeStatus status = findLikeStatus(json, videoId);
            Logger.printDebug(() -> "Like status of " + videoId + ": " + status);
            return status;
        } catch (Exception ex) {
            Logger.printInfo(() -> "Like status request failed", ex);
        }
        return null;
    }

    private static LikeStatus findLikeStatus(JSONObject json, String videoId) {
        JSONObject updates = json.optJSONObject("frameworkUpdates");
        JSONObject batch = updates == null ? null : updates.optJSONObject("entityBatchUpdate");
        JSONArray mutations = batch == null ? null : batch.optJSONArray("mutations");
        if (mutations == null) {
            return LikeStatus.UNKNOWN;
        }
        LikeStatus result = LikeStatus.UNKNOWN;
        for (int i = 0, length = mutations.length(); i < length; i++) {
            JSONObject mutation = mutations.optJSONObject(i);
            JSONObject payload = mutation == null ? null : mutation.optJSONObject("payload");
            JSONObject entity = payload == null ? null : payload.optJSONObject("likeStatusEntity");
            if (entity == null || !isKeyOfVideo(entity.optString("key"), videoId)) {
                continue;
            }
            final String status = entity.optString("likeStatus");
            if ("LIKE".equals(status)) {
                return LikeStatus.LIKED;
            }
            if (!status.isEmpty()) {
                result = LikeStatus.NOT_LIKED;
            }
        }
        return result;
    }

    /**
     * The key of a like status entity is a protobuf with the video id, in base64.
     */
    private static boolean isKeyOfVideo(String key, String videoId) {
        if (key.isEmpty() || key.contains(videoId)) {
            return true;
        }
        try {
            byte[] decoded = Base64.decode(key.replace("%3D", "="), Base64.URL_SAFE);
            return new String(decoded, StandardCharsets.ISO_8859_1).contains(videoId);
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Fetches the liked videos. Must be called off the main thread.
     *
     * @param known The videos that are known already, or null to fetch all the pages. The newest like is first,
     *              so with the known videos the pages are fetched only until one has no new video.
     * @return The fetched ids, or null if the request failed.
     */
    @Nullable
    public static Set<String> fetch(Map<String, String> requestHeader, @Nullable Set<String> known) {
        Utils.verifyOffMainThread();
        final long startTime = System.currentTimeMillis();
        try {
            final Set<String> videos = new LinkedHashSet<>();
            final GetPlaylistItemsRequest.PagesResult result = GetPlaylistItemsRequest.fetchPages(
                    PlaylistRoutes.BROWSE_PLAYLIST_VIDEO_IDS, LIKED_PLAYLIST_ID, requestHeader,
                    (response, page) -> {
                        boolean hasNewVideo = false;
                        JSONArray contents = page.optJSONArray("contents");
                        if (contents != null) {
                            for (int i = 0, length = contents.length(); i < length; i++) {
                                JSONObject element = contents.optJSONObject(i);
                                JSONObject renderer = element == null
                                        ? null : element.optJSONObject("playlistVideoRenderer");
                                String videoId = renderer == null ? "" : renderer.optString("videoId");
                                if (!videoId.isEmpty()) {
                                    videos.add(videoId);
                                    hasNewVideo |= known == null || !known.contains(videoId);
                                }
                            }
                        }
                        return hasNewVideo;
                    });
            if (result == GetPlaylistItemsRequest.PagesResult.FAILED) {
                return null;
            }
            Logger.printDebug(() -> "Fetched " + videos.size() + " liked video ids");
            return videos;
        } catch (Exception ex) {
            Logger.printInfo(() -> "Liked videos fetch failed", ex);
        } finally {
            Logger.printDebug(() -> "liked videos fetch took: " + (System.currentTimeMillis() - startTime) + "ms");
        }
        return null;
    }
}
