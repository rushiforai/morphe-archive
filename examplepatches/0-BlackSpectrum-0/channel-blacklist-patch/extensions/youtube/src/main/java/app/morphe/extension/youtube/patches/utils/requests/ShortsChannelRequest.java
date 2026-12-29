/*
 * Fork addition: the channel of a Short, for the channel badge on its thumbnail.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.net.HttpURLConnection;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.requests.Route;
import app.morphe.extension.shared.utils.JsonUtils;

public final class ShortsChannelRequest {

    public record Channel(String name, String avatarUrl) {
    }

    private static final Route.CompiledRoute GET_OWNER = new Route(
            Route.Method.POST,
            "next" +
                    "?prettyPrint=false" +
                    "&fields=contents.twoColumnWatchNextResults.results.results.contents" +
                    ".videoSecondaryInfoRenderer.owner.videoOwnerRenderer" +
                    "(title.runs.text,thumbnail.thumbnails.url)"
    ).compile();

    private ShortsChannelRequest() {
    }

    /**
     * Must run off the main thread.
     *
     * @return The channel, or null if it could not be fetched. The name is empty if YouTube sent no channel.
     */
    @Nullable
    public static Channel fetch(String videoId) {
        try {
            HttpURLConnection connection = InnertubeRequests.getConnection(GET_OWNER, "Mozilla/5.0", 5000);
            Requester.writeBody(connection, ChannelIdRoutes.createWatchPageBody(videoId));
            final int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                Logger.printDebug(() -> "Shorts channel request failed with code: " + responseCode);
                return null;
            }
            JSONObject json = Requester.parseJSONObject(connection);
            for (JSONObject content : JsonUtils.objects(JsonUtils.findArray(json, "contents",
                    "twoColumnWatchNextResults", "results", "results", "contents"))) {
                JSONObject owner = JsonUtils.findObject(content,
                        "videoSecondaryInfoRenderer", "owner", "videoOwnerRenderer");
                String name = String.join("", JsonUtils.strings(JsonUtils.findArray(owner, "title", "runs"), "text"));
                if (name.isEmpty()) {
                    continue;
                }
                String avatarUrl = "";
                for (JSONObject image : JsonUtils.objects(JsonUtils.findArray(owner, "thumbnail", "thumbnails"))) {
                    avatarUrl = image.optString("url", avatarUrl);
                    if (!avatarUrl.isEmpty()) {
                        break; // The first one is the smallest.
                    }
                }
                return new Channel(name, avatarUrl);
            }
            return new Channel("", "");
        } catch (Exception ex) {
            Logger.printDebug(() -> "Shorts channel request failed: " + videoId + " " + ex);
            return null;
        }
    }
}
