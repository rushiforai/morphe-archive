package dev.ytmruskippper.skipper;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Reads the playlists in the library of the signed-in account, with the account headers of the
 * app's own requests. The headers are only ever sent to {@link #API_URL}, and responses are not
 * logged, since they contain the user's library.
 */
final class PlaylistClient {
    static final String API_URL = "https://youtubei.googleapis.com/youtubei/v1/";
    private static final String LIBRARY_PLAYLISTS = "FEmusic_liked_playlists";
    private static final int TIMEOUT_MS = 15_000;
    private static final int MAX_RESPONSE_LENGTH = 4_000_000;
    private static final int MAX_LIBRARY_PAGES = 10;
    /** A page has 20 tracks, and the liked songs start with the newest. */
    private static final int MAX_PLAYLIST_PAGES = 100;
    private static final long REQUEST_INTERVAL_MS = 1500;

    private final Map<String, String> accountHeaders;
    private final String appVersion;

    PlaylistClient(Context context, Map<String, String> accountHeaders) throws IOException {
        this.accountHeaders = accountHeaders;
        try {
            appVersion = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException error) {
            throw new IOException(error);
        }
    }

    /** Returns the browse IDs of the library's playlists, including the liked songs. */
    Set<String> playlists() throws IOException, JSONException, InterruptedException {
        Set<String> playlists = new LinkedHashSet<>();
        readPages(LIBRARY_PLAYLISTS, MAX_LIBRARY_PAGES, page -> playlists.addAll(PlaylistParser.playlists(page)));
        return playlists;
    }

    Set<String> artists(String playlist) throws IOException, JSONException, InterruptedException {
        Set<String> artists = new LinkedHashSet<>();
        readPages(playlist, MAX_PLAYLIST_PAGES, page -> artists.addAll(PlaylistParser.artists(page)));
        return artists;
    }

    private interface PageReader {
        void read(JSONObject page);
    }

    private void readPages(String browseId, int maxPages, PageReader reader)
            throws IOException, JSONException, InterruptedException {
        JSONObject target = new JSONObject().put("browseId", browseId);
        for (int i = 0; i < maxPages && target != null; i++) {
            JSONObject page = browse(target);
            reader.read(page);
            String continuation = PlaylistParser.continuation(page);
            target = continuation == null ? null : new JSONObject().put("continuation", continuation);
            Thread.sleep(REQUEST_INTERVAL_MS);
        }
    }

    private JSONObject browse(JSONObject body) throws IOException, JSONException {
        body.put("context", new JSONObject().put("client", new JSONObject()
                .put("clientName", "ANDROID_MUSIC")
                .put("clientVersion", appVersion)
                .put("hl", "en")));
        HttpURLConnection connection = (HttpURLConnection) new URL(API_URL + "browse?prettyPrint=false&fields="
                + URLEncoder.encode(PlaylistParser.FIELDS, "UTF-8")).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            // A redirect could send the account headers to another host.
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("User-Agent", "com.google.android.apps.youtube.music/" + appVersion
                    + " (Linux; U; Android " + Build.VERSION.RELEASE + ") gzip");
            connection.setRequestProperty("X-YouTube-Client-Name", "21");
            connection.setRequestProperty("X-YouTube-Client-Version", appVersion);
            for (Map.Entry<String, String> header : accountHeaders.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            int status = connection.getResponseCode();
            if (status != 200) throw new IOException("Browse HTTP " + status);
            try (BufferedReader input = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder text = new StringBuilder();
                char[] buffer = new char[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    text.append(buffer, 0, read);
                    if (text.length() > MAX_RESPONSE_LENGTH) throw new IOException("Browse response too large");
                }
                return new JSONObject(text.toString());
            }
        } finally {
            connection.disconnect();
        }
    }
}
