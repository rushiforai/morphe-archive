package app.ayham.extension.music.features;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Full offline: when YT's native download saves a song, the rest of what its player shows is
 * saved with it, so a downloaded song looks the same with no network:
 * <ul>
 *   <li>its animated art clip, into the app's files (not the 80 MB cache), saved against the
 *   video id so the canvas finds it offline;</li>
 *   <li>its canvas (a loop of the music video, or Spotify's: the listener's order), the same way;</li>
 *   <li>its video type, for automix's rules;</li>
 *   <li>when the download popup picked lossless: the addon's file (AddonDownloads.enqueue).</li>
 * </ul>
 * The popup's choices say which of these are saved. The lyrics are Morphe's to save (MorpheLyrics).
 * YT saves the thumbnail and the player data itself. Two songs at a time in the background (a
 * whole playlist saved at once would otherwise ask every server for every song at once), once per run.
 */
final class OfflineExtras {
    private static final String TAG = "AyhamDownloads";
    private static final Set<String> done = ConcurrentHashMap.newKeySet();
    private static final java.util.concurrent.ExecutorService worker =
            java.util.concurrent.Executors.newFixedThreadPool(2, r -> new Thread(r, "ayham-offline-extras"));

    private OfflineExtras() {
    }

    /** Called when YT's offline engine saves [videoId], with the popup's answer (or the switch's defaults). */
    static void saved(String videoId, DownloadChoice.Choice ch) {
        Context c = Features.appContext;
        if (c == null || videoId == null || videoId.isEmpty() || !done.add(videoId)) return;
        if (ch.lossless) app.ayham.extension.music.addons.AddonDownloads.wish(c, videoId, ch.tier);
        worker.execute(() -> {
            OfflineIndex.touch(c, videoId);
            try {
                JSONObject d = null;
                for (int t = 1; ; t++) {
                    // the popup's answer is used once: a failed lookup is tried again here, not at a later save
                    try {
                        d = details(videoId);
                        if (!d.optString("title", "").isEmpty()) break;
                    } catch (Exception e) {
                        if (t >= 3) throw e;
                    }
                    if (t >= 3) break;
                    Log.i(TAG, "offline extras " + videoId + ": YT's details not there, tried again (" + t + ")");
                    android.os.SystemClock.sleep(10_000L * t);
                }
                String title = d.optString("title", ""), artist = d.optString("author", "");
                int length = d.optInt("lengthSeconds", 0);
                String type = d.optString("musicVideoType", "");
                MusicVideoType.note(videoId, type);
                Log.i(TAG, "offline extras for " + videoId + ": '" + title + "' by '" + artist + "' (" + length + " s): " + ch);
                if (title.isEmpty()) {
                    app.ayham.extension.music.addons.AddonDownloads.unwish(c, videoId);
                    return;
                }
                if (ch.lossless) app.ayham.extension.music.addons.AddonDownloads.enqueue(c, videoId, title, artist,
                        type.contains("OMV") || type.contains("UGC"), ch.tier);
                if (ch.art) Log.i(TAG, "offline extras " + videoId + ": art clip " + clip(c, videoId, title, artist, length * 1000L));
                if (ch.canvas) Log.i(TAG, "offline extras " + videoId + ": canvas " + canvas(c, videoId, title, artist, length * 1000L));
            } catch (Throwable t) {
                done.remove(videoId); // asked again on the next save
                Log.w(TAG, "offline extras failed for " + videoId, t);
            }
        });
    }

    /** At start: lossless downloads chosen before the app closed, whose songs' details were still to be looked up. */
    static void resume(Context c) {
        for (java.util.Map.Entry<String, String> e : app.ayham.extension.music.addons.AddonDownloads.unnamed(c).entrySet()) {
            DownloadChoice.Choice ch = new DownloadChoice.Choice();
            ch.lossless = true;
            ch.tier = e.getValue();
            ch.lyrics = ch.art = ch.canvas = false;
            saved(e.getKey(), ch);
        }
    }

    /** YT Music's own title / artist / length / type for the video (the WEB_REMIX player data). */
    private static JSONObject details(String videoId) throws Exception {
        JSONObject body = new JSONObject().put("videoId", videoId).put("context", new JSONObject()
                .put("client", new JSONObject().put("clientName", "WEB_REMIX").put("clientVersion", "1.20251101.01.00")
                        .put("hl", "en").put("gl", "US")));
        HttpURLConnection h = (HttpURLConnection) new URL("https://music.youtube.com/youtubei/v1/player?prettyPrint=false").openConnection();
        h.setConnectTimeout(10_000);
        h.setReadTimeout(15_000);
        h.setDoOutput(true);
        h.setRequestProperty("Content-Type", "application/json");
        // a failed send lets the connection go too (the read below has its own finally)
        try (OutputStream out = h.getOutputStream()) {
            out.write(body.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            h.disconnect();
            throw e;
        }
        try (InputStream in = h.getInputStream()) {
            JSONObject d = new JSONObject(readCapped(in, MAX_DETAILS_BYTES)).optJSONObject("videoDetails");
            return d == null ? new JSONObject() : d;
        } finally {
            h.disconnect();
        }
    }

    /** The player answer's size limit: it is a few hundred KB; anything far bigger is not read into memory. */
    static final int MAX_DETAILS_BYTES = 4 * 1024 * 1024;

    /** The stream as UTF-8 text; an IOException once it passes [max] bytes. */
    static String readCapped(InputStream in, int max) throws java.io.IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] b = new byte[16384];
        int n;
        while ((n = in.read(b)) > 0) {
            if (buf.size() + n > max) throw new java.io.IOException("response over " + max / 1024 + " KB");
            buf.write(b, 0, n);
        }
        return buf.toString("UTF-8");
    }

    /**
     * The song's canvas, kept in files/ayham-offline/spotify (no cap) and saved against the video id: the
     * music video's loop or Spotify's, the first that has one in the listener's order and switches, as online.
     */
    private static String canvas(Context c, String videoId, String title, String artist, long songMs) throws Exception {
        CanvasCache.init(c.getFilesDir());
        Properties p = Features.props();
        CanvasChoices.Song ch = CanvasChoices.get(videoId);
        Exception last = null;
        for (String src : AnimatedCover.orderFor(p, ch)) {
            if (CanvasSettings.APPLE.equals(src) || !CanvasSettings.on(p, src) || ch.off.contains(src)) continue;
            boolean video = CanvasSettings.VIDEO.equals(src);
            if (video && "0".equals(p.getProperty("canvasVideo"))) continue;
            File f = null;
            try {
                f = video ? videoLoop(c, videoId, title, artist, songMs, p, ch)
                        : SpotifyCanvas.find(title, artist, null, songMs, new File(OfflineIndex.dir(c), "spotify"), false);
            } catch (Exception e) {
                last = e; // the other source is still tried
                Log.w(TAG, "offline extras " + videoId + ": " + src + " canvas failed: " + e.getMessage());
            }
            if (f == null) continue;
            CanvasCache.put(video ? CanvasCache.videoIdKey(videoId) : CanvasCache.spotifyIdKey(videoId), f.getAbsolutePath());
            OfflineIndex.note(c, videoId, OfflineIndex.CANVAS, f.getAbsolutePath());
            return f.getName() + " (" + f.length() / 1024 + " KB)";
        }
        return last != null ? "download failed" : "none (no canvas)";
    }

    /** The music video's loop (never the full video), copied out of the 80 MB cache; null when the song has none. */
    private static File videoLoop(Context c, String videoId, String title, String artist, long songMs, Properties p,
                                  CanvasChoices.Song ch) throws Exception {
        synchronized (VideoCanvas.class) { // the cache isn't trimmed between the cut and the copy
            String key = CanvasCache.videoKey(videoId) + CanvasSettings.videoKeySuffix(p) + ch.keySuffix();
            String had = CanvasSettings.fullVideo(p) ? null : CanvasCache.lookup(key);
            if (had != null && had.isEmpty()) return null;
            File loop = had != null ? new File(had)
                    : VideoCanvas.clip(videoId, title, artist, songMs, c.getCacheDir(), 1080, new boolean[1], CanvasSettings.ytHeight(p), false, ch);
            if (loop == null) return null;
            File kept = new File(OfflineIndex.dir(c), "spotify/canvas/" + loop.getName());
            OfflineIndex.copy(loop, kept);
            File[] from = VideoCanvas.besides(loop), to = VideoCanvas.besides(kept);
            for (int i = 0; i < from.length; i++) if (from[i].exists()) OfflineIndex.copy(from[i], to[i]);
            return kept;
        }
    }

    /** Forgets that a song's extras were saved this run (its download was deleted: a new one saves them again). */
    static void forget(String videoId) {
        done.remove(videoId);
    }

    /** The Apple motion clip, kept in files/ayham-offline (no cap) and saved against the video id. */
    private static String clip(Context c, String videoId, String title, String artist, long songMs) throws Exception {
        CanvasCache.init(c.getFilesDir());
        // the shape the player shows: tall with full-screen art, else square; the other when that fails
        String[] urls = AppleCanvas.find(title, artist, null, songMs, FullArt.on());
        if (urls == null) {
            CanvasCache.put(CanvasCache.idKey(videoId), null);
            return "none (no motion art)";
        }
        File f = null;
        Exception last = null;
        for (String url : urls) {
            if (f != null || url == null || !url.contains(".m3u8")) continue;
            try {
                // at the listener's Apple quality, as online (canvas.md §13 rule 5)
                f = HlsClip.fetch(url, new File(c.getFilesDir(), "ayham-offline"), 720, false, CanvasSettings.appleCap(Features.props()));
            } catch (Exception e) {
                last = e; // the other shape is still tried
            }
        }
        if (f == null) return "download failed" + (last == null ? "" : " (" + last.getMessage() + ")");
        CanvasCache.put(CanvasCache.idKey(videoId), f.getAbsolutePath());
        OfflineIndex.note(c, videoId, OfflineIndex.ART, f.getAbsolutePath());
        return f.getName() + " (" + f.length() / 1024 + " KB)";
    }
}
