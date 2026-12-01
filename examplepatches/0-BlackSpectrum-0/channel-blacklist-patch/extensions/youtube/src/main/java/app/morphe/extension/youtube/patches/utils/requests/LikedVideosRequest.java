/*
 * Fork addition: the ids of the videos of the "Liked videos" playlist, for the Watched / liked marker.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

public final class LikedVideosRequest {

    /** The playlist of the videos the account liked, the newest like first. */
    private static final String LIKED_PLAYLIST_ID = "LL";

    private LikedVideosRequest() {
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
