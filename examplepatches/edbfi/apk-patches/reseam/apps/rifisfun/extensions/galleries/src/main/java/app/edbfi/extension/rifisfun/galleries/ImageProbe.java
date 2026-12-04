// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.galleries;

import android.util.Log;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/** Asks i.redd.it whether a gallery image exists: 200 for one that does, 404 and a placeholder for one that doesn't. */
final class ImageProbe implements GalleryRepair.Probe {
    static final ImageProbe INSTANCE = new ImageProbe();

    private static final int TIMEOUT_MS = 20_000;
    private static final String TAG = "edbfi";

    private ImageProbe() {}

    @Override
    public boolean exists(String url) throws IOException {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            try {
                connection.setRequestMethod("HEAD");
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setUseCaches(false);
                connection.setRequestProperty("User-Agent", systemUserAgent());
                connection.setRequestProperty("Accept", "image/*");
                int status = connection.getResponseCode();
                // A rate limit or server error says nothing about the image: fail, so it is asked again later.
                if (status == 429 || status >= 500) throw new IOException("HTTP " + status);
                return status == 200;
            } finally {
                connection.disconnect();
            }
        } catch (IOException error) {
            Log.w(TAG, "Gallery image lookup failed: " + url, error);
            throw error;
        }
    }

    /** The system's own User-Agent, never the one rif sends Reddit, with characters a header can't hold as '?'. */
    static String systemUserAgent() {
        String agent = System.getProperty("http.agent");
        if (agent == null || agent.isEmpty()) return "Dalvik/2.1.0 (Linux; Android)";
        StringBuilder safe = new StringBuilder(agent.length());
        for (int i = 0; i < agent.length(); i++) {
            char c = agent.charAt(i);
            safe.append(c == '\t' || (c >= ' ' && c <= '~') ? c : '?');
        }
        return safe.toString();
    }
}
