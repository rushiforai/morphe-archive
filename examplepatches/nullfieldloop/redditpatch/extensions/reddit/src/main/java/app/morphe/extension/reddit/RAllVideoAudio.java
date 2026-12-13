/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reddit keeps a v.redd.it video's sound in its own file next to the video-only MP4. Android's MediaPlayer
 * can't play the sound from Reddit's HLS stream, so the r/all player plays the MP4 and this audio file
 * side by side. The audio file is read from the DASH manifest, falling back to the names Reddit has used.
 */
final class RAllVideoAudio {

    private RAllVideoAudio() {
    }

    private static final Pattern VREDDIT_BASE = Pattern.compile("^(https?://v\\.redd\\.it/[^/?#]+/)");
    private static final Pattern ADAPTATION_SET =
        Pattern.compile("<AdaptationSet\\b([^>]*)>(.*?)</AdaptationSet>", Pattern.DOTALL);
    private static final Pattern REPRESENTATION =
        Pattern.compile("<Representation\\b([^>]*)>(.*?)</Representation>", Pattern.DOTALL);
    private static final Pattern BANDWIDTH = Pattern.compile("\\bbandwidth=\"(\\d+)\"");
    private static final Pattern BASE_URL = Pattern.compile("<BaseURL>\\s*([^<\\s]+)\\s*</BaseURL>");

    /** File names Reddit has used for the audio track, newest first. */
    static final String[] KNOWN_NAMES = {"DASH_AUDIO_128.mp4", "DASH_AUDIO_64.mp4", "DASH_audio.mp4", "audio"};

    /** {@code https://v.redd.it/<id>/} for any v.redd.it URL, or null. */
    static String base(String url) {
        if (url == null) return null;
        Matcher m = VREDDIT_BASE.matcher(url);
        return m.find() ? m.group(1) : null;
    }

    /** The highest-bandwidth audio file named in a DASH manifest, resolved against base; null if none. */
    static String fromManifest(String mpd, String base) {
        if (mpd == null) return null;
        String best = null;
        long bestBandwidth = -1;
        Matcher set = ADAPTATION_SET.matcher(mpd);
        while (set.find()) {
            String setAttrs = set.group(1);
            String body = set.group(2);
            boolean audioSet = setAttrs.contains("audio");
            Matcher rep = REPRESENTATION.matcher(body);
            while (rep.find()) {
                String attrs = rep.group(1);
                if (!audioSet && !attrs.contains("audio")) continue;
                Matcher url = BASE_URL.matcher(rep.group(2));
                if (!url.find()) continue;
                Matcher bw = BANDWIDTH.matcher(attrs);
                long bandwidth = bw.find() ? Long.parseLong(bw.group(1)) : 0;
                if (bandwidth > bestBandwidth) {
                    bestBandwidth = bandwidth;
                    best = url.group(1);
                }
            }
        }
        if (best == null) return null;
        best = best.replace("&amp;", "&");
        if (best.startsWith("http://") || best.startsWith("https://")) return best;
        return base == null ? null : base + best;
    }

    /** Audio URLs to try in order when the manifest can't be read. */
    static List<String> guesses(String base) {
        List<String> out = new ArrayList<>();
        if (base == null) return out;
        for (String name : KNOWN_NAMES) out.add(base + name);
        return out;
    }

    /** Finds the audio file for a v.redd.it video. Blocking: call off the main thread. Null if none. */
    static String resolve(String dashUrl, String... videoUrls) {
        String base = base(dashUrl);
        for (int i = 0; base == null && videoUrls != null && i < videoUrls.length; i++) base = base(videoUrls[i]);
        if (base == null) return null;
        String manifestUrl = dashUrl != null && base(dashUrl) != null ? dashUrl : base + "DASHPlaylist.mpd";
        String fromMpd = fromManifest(fetch(manifestUrl), base);
        if (fromMpd != null) return fromMpd;
        for (String guess : guesses(base)) {
            if (exists(guess)) return guess;
        }
        return null;
    }

    private static HttpURLConnection open(String url, String method) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", RAllOAuth.WEBVIEW_USER_AGENT);
        return conn;
    }

    private static String fetch(String url) {
        HttpURLConnection conn = null;
        try {
            conn = open(url, "GET");
            if (conn.getResponseCode() != 200) return null;
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0 && out.size() < 512 * 1024) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static boolean exists(String url) {
        HttpURLConnection conn = null;
        try {
            conn = open(url, "HEAD");
            return conn.getResponseCode() == 200;
        } catch (Throwable t) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
