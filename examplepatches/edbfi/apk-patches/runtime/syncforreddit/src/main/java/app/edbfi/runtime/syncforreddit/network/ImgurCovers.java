// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.behaviour.imgur.api.ImgurLinks;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import app.edbfi.runtime.syncforreddit.imageserver.LookedUpPreview;
import okhttp3.OkHttpClient;
import org.json.JSONObject;

/**
 * Imgur album covers. Sync asks its developer's image server for an album's preview as
 * {@code …?url=imgur-album-<id>}. The preview becomes the thumbnail of the album's cover, from Imgur. So does
 * a cover an earlier bundle saved.
 */
public final class ImgurCovers extends LookedUpPreview {
    private static final String PREVIEW = ImageServer.PREFIX + "imgur-album-";
    // The cover an earlier Reseam bundle gave posts. Sync keeps a post's thumbnail URL in its database.
    private static final String SAVED_COVER = "https://imgur.com/a/";

    private final String clientId;

    ImgurCovers(String clientId, Http.Transport transport) {
        super(transport);
        this.clientId = clientId;
    }

    /**
     * Adds album covers to Sync's image client as it is built. Imgur is asked with this client ID, over Sync's
     * {@code client}.
     */
    public static void addTo(OkHttpClient.Builder builder, String clientId, SyncHttp.Client client) {
        builder.addInterceptor(new ImgurCovers(clientId, new SyncHttp(client)));
    }

    /**
     * The thumbnail URL of a post that links an Imgur album and got no thumbnail from Reddit: the album's preview, as
     * Sync asks for one in comments. Null for any other post, whose thumbnail Sync reads itself. A post marked NSFW or
     * spoiler never gets one.
     */
    public static String postThumbnail(JSONObject post) {
        if (post == null || post.optBoolean("over_18") || post.optBoolean("spoiler")) return null;
        String thumbnail = post.optString("thumbnail");
        if (!thumbnail.isEmpty() && !thumbnail.equals("default")) return null;
        String url = post.optString("url");
        String album = ImgurLinks.isPage(url) ? ImgurLinks.albumIdOrNull(url) : null;
        return album == null ? null : PREVIEW + album;
    }

    /** The album ID, not checked, of a preview's or a saved cover's URL, or null for any other URL. */
    @Override
    protected String link(String url) {
        if (url.startsWith(PREVIEW)) return url.substring(PREVIEW.length());
        return url.startsWith(SAVED_COVER) ? url.substring(SAVED_COVER.length()) : null;
    }

    /** The thumbnail of the album's cover. */
    @Override
    protected String image(String album, Http.Transport transport) throws Exception {
        return ImgurAlbums.thumbnail(ImgurAlbums.cover(album, path -> Http.answer(transport, "GET", ImgurAnswer.API + path,
                ImgurAnswer.headers(clientId), false, TIMEOUT_MS, ImgurAlbums.MAX_REPLY_BYTES)), "m");
    }
}
