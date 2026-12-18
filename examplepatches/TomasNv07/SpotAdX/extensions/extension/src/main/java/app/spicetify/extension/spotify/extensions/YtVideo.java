package app.spicetify.extension.spotify.extensions;

import android.net.Uri;
import java.util.List;
import org.json.JSONObject;

/**
 * YT Video: its song menu action searches YouTube for the song's video, with the desktop extension's
 * query. The desktop one plays the results inside Spotify.
 */
final class YtVideo extends Port {
    static final String ID = "yt_video";

    YtVideo() {
        super(ID, "bojanraic/spicetify-extensions/yt-video/dist/yt-video.js", "YT Video",
                "Searches YouTube for a song's video from the Spicetify item in its menu.");
    }

    @Override
    List<Action> trackActions(String uri) {
        return Links.opens(ID, uri, Links.TRACK, "Watch on YouTube", YtVideo::search);
    }

    static String search(JSONObject track) throws Exception {
        return "https://www.youtube.com/results?search_query="
                + Uri.encode(Links.artist(track) + " - " + Links.name(track) + " music video");
    }
}
