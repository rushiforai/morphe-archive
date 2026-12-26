package app.morphe.extension.syncforreddit.ui.video;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import okhttp3.HttpUrl;
import okhttp3.Response;

/**
 * Opens a GIF Reddit hosts as the video Reddit keeps of it, so it can be paused and scrubbed.
 *
 * <p>A GIF linked in a comment, {@code i.redd.it/<id>.gif}, is handed to Sync's viewer as a GIF,
 * and the viewer's GIF decoder has no position bar; only an address ending in {@code .mp4} goes
 * to its video player. Reddit keeps an MP4 of every such GIF, but only at a signed
 * {@code preview.redd.it} address, which is sent beside the comment in its
 * {@code media_metadata} and nowhere else: the unsigned address answers 403, and adding a
 * parameter to the signed one breaks the signature. So the pairs are noted as threads arrive,
 * and the viewer's dispatcher asks here before it decides.
 *
 * @noinspection unused
 */
public class GifVideos extends PatchedditInterceptor {
    /**
     * One {@code s} object of {@code media_metadata}: the GIF and its MP4, in whichever order.
     * Reddit escapes the text it sends, so an ampersand arrives as {@code &amp;}.
     */
    private static final Pattern PAIR = Pattern.compile(
            "\\{[^{}]*?\"gif\":\\s*\"([^\"]+)\"[^{}]*?\"mp4\":\\s*\"([^\"]+)\"[^{}]*\\}"
                    + "|\\{[^{}]*?\"mp4\":\\s*\"([^\"]+)\"[^{}]*?\"gif\":\\s*\"([^\"]+)\"[^{}]*\\}");

    /** Each GIF's MP4, by the GIF's own address. */
    private static final Map<String, String> VIDEOS = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 500;
        }
    };

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /**
     * Called first thing in the viewer's dispatcher.
     *
     * @return The MP4 to play in place of this GIF, or null to let Sync decide as it does.
     */
    @Nullable
    public static String video(@Nullable String address) {
        if (address == null || !address.contains("i.redd.it/")) {
            return null;
        }
        String found;
        synchronized (VIDEOS) {
            found = VIDEOS.get(withoutQuery(address));
        }
        if (found != null) {
            Logger.printInfo(() -> "gif videos: playing " + address + " as its video");
        }
        return found;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Response response = chain.proceed(chain.request());
        HttpUrl url = chain.request().url();
        String path = url.encodedPath();
        if (!url.host().endsWith("reddit.com") || !response.isSuccessful()
                || !(path.contains("/comments/") || path.contains("/api/morechildren")
                || path.contains("/api/info"))) {
            return response;
        }
        try {
            // A whole thread can run to megabytes; what is past this many is left unread.
            note(response.peekBody(8_000_000L).string());
        } catch (Exception ex) {
            Logger.printInfo(() -> "gif videos: could not read " + path + ": " + ex);
        }
        return response;
    }

    static void note(String text) {
        if (!text.contains("\"mp4\"")) {
            return;
        }
        Matcher pairs = PAIR.matcher(text);
        int noted = 0;
        while (pairs.find()) {
            String gif = pairs.group(1) != null ? pairs.group(1) : pairs.group(4);
            String mp4 = pairs.group(2) != null ? pairs.group(2) : pairs.group(3);
            gif = unescaped(gif);
            mp4 = unescaped(mp4);
            if (!gif.contains("i.redd.it/") || !mp4.contains("format=mp4")) {
                continue;
            }
            synchronized (VIDEOS) {
                VIDEOS.put(withoutQuery(gif), mp4);
            }
            noted++;
        }
        if (noted > 0) {
            int count = noted;
            Logger.printDebug(() -> "gif videos: noted " + count + " GIF(s) with a video");
        }
    }

    private static String unescaped(String value) {
        return value.replace("\\/", "/").replace("&amp;", "&");
    }

    private static String withoutQuery(String address) {
        int query = address.indexOf('?');
        String bare = query < 0 ? address : address.substring(0, query);
        return bare.replace("http://", "https://");
    }
}
