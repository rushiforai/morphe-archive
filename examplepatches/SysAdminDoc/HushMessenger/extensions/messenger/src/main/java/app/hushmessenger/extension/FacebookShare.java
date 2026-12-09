package app.hushmessenger.extension;

import android.net.Uri;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The video a Facebook share link stands for (#330). The Facebook app shares /share/v/ and /share/r/ links, and
 * Facebook's video frame answers those with "Video Unavailable", since it plays a video only from the video's own
 * address. The share link's page names that address in its canonical link, so the player looks at that page once, as
 * the frame's own browser would open it: no cookies, nothing kept, and only Facebook's own hosts followed.
 */
final class FacebookShare {
    /** Redirects followed before giving up. Facebook sends a share link through one at most. */
    static final int MAX_HOPS = 4;
    /** How much of the page is read. The canonical link sits in the page's head, about 35 KB in. */
    static final int MAX_CHARS = 512 * 1024;
    static final int TIMEOUT_MS = 6000;

    /** Opens a connection. Tests swap it, since there's no network under them. */
    interface Opener {
        HttpURLConnection open(URL url) throws IOException;
    }

    static volatile Opener opener = url -> (HttpURLConnection) url.openConnection();

    private static final Pattern CANONICAL = Pattern.compile(
        "<link\\b[^>]*\\brel=\"canonical\"[^>]*\\bhref=\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern OG_URL = Pattern.compile(
        "<meta\\b[^>]*\\bproperty=\"og:url\"[^>]*\\bcontent=\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);

    private FacebookShare() {}

    /**
     * The address [share] stands for, or null when its page didn't say. [agent] is the frame's own browser name, so
     * Facebook answers the way it answers the frame. Runs on a background thread: it waits on the network.
     */
    static String address(Uri share, String agent) {
        LinkPlayer.Embed shape = LinkPlayer.embedFor(share);
        // Only a /share/v/ or /share/r/ code is looked at, so nothing else in a chat is ever fetched from here.
        if (shape == null || !shape.lookup) return null;
        if (java.net.CookieHandler.getDefault() != null) {
            // Something in this process keeps cookies for every connection, so the look wouldn't be cookieless.
            android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": the phone's connections carry cookies here, so the "
                + "Facebook share link goes to the app");
            return null;
        }
        List<String> path = share.getPathSegments();
        String next = "https://www.facebook.com/" + path.get(0) + "/" + path.get(1) + "/" + path.get(2) + "/";
        for (int hop = 0; hop <= MAX_HOPS; hop++) {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(next);
                connection = opener.open(url);
                connection.setInstanceFollowRedirects(false);
                connection.setUseCaches(false);
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setRequestProperty("User-Agent", agent == null ? "" : agent);
                connection.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
                connection.setRequestProperty("Accept-Language", Locale.getDefault().toLanguageTag() + ",en;q=0.8");
                // A page opened by hand. Facebook answers a share link fetched without these with an error page.
                connection.setRequestProperty("Sec-Fetch-Dest", "document");
                connection.setRequestProperty("Sec-Fetch-Mode", "navigate");
                connection.setRequestProperty("Sec-Fetch-Site", "none");
                connection.setRequestProperty("Sec-Fetch-User", "?1");
                connection.setRequestProperty("Upgrade-Insecure-Requests", "1");
                int code = connection.getResponseCode();
                if (code >= 300 && code < 400) {
                    String location = connection.getHeaderField("Location");
                    if (location == null) return null;
                    next = new URL(url, location).toString();
                    if (!onFacebook(next)) return null;
                    continue;
                }
                if (code != HttpURLConnection.HTTP_OK) return null;
                return canonical(read(connection.getInputStream()));
            } catch (IOException | RuntimeException failed) {
                android.util.Log.w("HushMessenger", LinkPlayer.KEY + ": couldn't look at the Facebook share link ("
                    + failed.getClass().getSimpleName() + ")");
                return null;
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        return null;
    }

    /** Whether [address] is https on Facebook itself, the only place a share link's redirect is followed to. */
    static boolean onFacebook(String address) {
        Uri parsed = Uri.parse(address);
        return "https".equalsIgnoreCase(parsed.getScheme()) && LinkPlayer.host(parsed).equals("facebook.com");
    }

    /** The page as text, up to the point where its canonical link has been seen or [MAX_CHARS] has been read. */
    private static String read(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder page = new StringBuilder();
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            char[] chunk = new char[8192];
            int read;
            while (page.length() < MAX_CHARS && (read = reader.read(chunk)) > 0) {
                page.append(chunk, 0, read);
                if (CANONICAL.matcher(page).find()) break;
            }
        }
        return page.toString();
    }

    /** The page's canonical address, or its og:url, when either is on Facebook itself. */
    static String canonical(String page) {
        if (page == null) return null;
        for (Pattern pattern : new Pattern[] {CANONICAL, OG_URL}) {
            Matcher found = pattern.matcher(page);
            if (!found.find()) continue;
            String address = unescape(found.group(1));
            if (onFacebook(address)) return address;
        }
        return null;
    }

    private static String unescape(String attribute) {
        return attribute.replace("&amp;", "&").replace("&#x2F;", "/").replace("&#x3D;", "=").replace("&#x3F;", "?")
            .replace("&quot;", "\"").replace("&#039;", "'").replace("&#39;", "'");
    }
}
