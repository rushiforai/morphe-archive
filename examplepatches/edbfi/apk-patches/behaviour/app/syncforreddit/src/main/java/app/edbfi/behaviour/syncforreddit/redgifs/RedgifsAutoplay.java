// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.redgifs;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsGifs;
import app.edbfi.behaviour.redgifs.api.RedgifsTokens;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;

/**
 * Sync's Enhanced autoplay asked its developer's image server, which is gone, for a Redgifs video,
 * {@code https://ap.syncforreddit.com/image?url=redgifs-<id>}. That video comes from Redgifs' API instead: the HD one,
 * else the SD one.
 */
public final class RedgifsAutoplay {
    public static final String IMAGE_SERVER = "https://ap.syncforreddit.com/image?url=";
    public static final String PREFIX = IMAGE_SERVER + "redgifs-";

    /** Looks up one gif; {@link RedgifsApi#gif}, or a fake in tests. */
    public interface Gifs {
        Http.Reply get(String id) throws Exception;
    }

    private final Gifs gifs;
    // The player opens a video once per range it reads; look each one up once.
    private final Map<String, String> videos = new LinkedHashMap<String, String>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 64;
        }
    };

    public RedgifsAutoplay(Gifs gifs) {
        this.gifs = gifs;
    }

    /**
     * The video to play for a URL the player opens, or null to open it as it is. Throws only IOException: a lost
     * connection as it was, which the player tries again, and everything else as FileNotFoundException, which it
     * doesn't. Other videos Sync sends to its developer's image server, Gfycat's, fail without asking it.
     */
    public String resolve(String url) throws IOException {
        if (url == null || !url.startsWith(IMAGE_SERVER)) return null;
        if (!url.startsWith(PREFIX)) throw new FileNotFoundException("Sync's image server is gone: " + url);
        try {
            return video(url);
        } catch (IOException error) {
            throw error;
        } catch (Exception error) {
            FileNotFoundException missing = new FileNotFoundException("No Redgifs video for " + url + ": " + error);
            missing.initCause(error);
            throw missing;
        }
    }

    /** The HD video, or the SD one if there is none, for an Enhanced autoplay URL. */
    String video(String url) throws Exception {
        String id = autoplayId(url);
        if (id == null) throw new IllegalArgumentException("Unexpected Redgifs autoplay URL: " + url);
        synchronized (videos) {
            String video = videos.get(id);
            if (video != null) return video;
        }
        Http.Reply reply = gifs.get(id);
        if (reply.status != 200) throw new IllegalStateException("Redgifs answered " + reply.status + " for " + id);
        JSONObject urls = new JSONObject(new String(reply.body, StandardCharsets.UTF_8))
                .getJSONObject("gif")
                .getJSONObject("urls");
        String video = RedgifsTokens.string(urls, "hd");
        if (video == null || video.isEmpty()) video = RedgifsTokens.string(urls, "sd");
        if (video == null) video = "";
        String host = video.isEmpty() ? null : new URI(video).getHost();
        if (host != null) host = host.toLowerCase(java.util.Locale.ROOT);
        if (!video.startsWith("https://") || host == null || !host.endsWith(".redgifs.com")) {
            throw new IllegalStateException("Redgifs has no video for " + id);
        }
        synchronized (videos) {
            videos.put(id, video);
        }
        return video;
    }

    /**
     * The lowercased gif ID in an Enhanced autoplay URL, or null. Sync takes it from the post's link and keeps its case
     * ({@code BothPrivatePigeon}).
     */
    public static String autoplayId(String url) {
        if (url == null || !url.startsWith(PREFIX)) return null;
        return RedgifsGifs.id(url.substring(PREFIX.length()));
    }
}
