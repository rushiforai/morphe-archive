// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.tenor;

import app.edbfi.behaviour.tenor.api.TenorLinks;
import app.edbfi.behaviour.tenor.api.TenorThumbnails;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Runs in Sync's image client, after its own interceptor. Sync loads a Tenor link's preview from its developer's image
 * server, {@code https://ap.syncforreddit.com/image?url=<link>}, which refuses it (401). The preview comes from Tenor
 * instead ({@link TenorThumbnails}); a Tenor link with none fails here, so nothing asks that server or loads a page.
 */
public final class TenorImages implements Interceptor {
    static final String PREFIX = "https://ap.syncforreddit.com/image?url=";
    static final int TIMEOUT_MS = 10_000;
    // Glide asks again each time a failed preview scrolls back into view.
    static final long RETRY_AFTER_MS = 5 * 60_000;

    /** Tenor over HTTPS on the calling thread, outside Sync's clients: the system's User-Agent, no cache. */
    static final TenorThumbnails.Transport TENOR = (method, url, followRedirects) -> {
        if (!url.startsWith("https://tenor.com/")) throw new IllegalArgumentException("Not Tenor: " + url);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setInstanceFollowRedirects(followRedirects);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setRequestProperty("User-Agent", systemUserAgent());
            int status = connection.getResponseCode();
            Map<String, String> headers = new LinkedHashMap<>();
            for (Map.Entry<String, List<String>> header : connection.getHeaderFields().entrySet()) {
                if (header.getKey() != null && !header.getValue().isEmpty()) {
                    headers.put(header.getKey(), header.getValue().get(0));
                }
            }
            InputStream body = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            return new TenorThumbnails.Reply(status, body == null ? null : TenorThumbnails.read(body), headers);
        } finally {
            connection.disconnect();
        }
    };

    private final TenorThumbnails.Transport transport;
    private final Map<String, Long> failed = new LinkedHashMap<String, Long>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 256;
        }
    };

    TenorImages(TenorThumbnails.Transport transport) {
        this.transport = transport;
    }

    /** Replaces the {@code build()} of Sync's image client, on both of its paths (with and without DNS over HTTPS). */
    @Export
    public static OkHttpClient build(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new TenorImages(TENOR)).build();
    }

    /** Throws only IOException: anything else thrown here would crash Sync on OkHttp's thread. */
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (!url.startsWith(PREFIX)) return chain.proceed(request);
        String link = url.substring(PREFIX.length());
        if (!TenorLinks.handles(link)) return chain.proceed(request);
        if (failedRecently(url)) throw new IOException("Tenor preview failed recently: " + url);
        try {
            String image = TenorThumbnails.thumbnail(link, transport);
            // Sync's interceptor set the User-Agent it sends Reddit; Tenor gets the system's own.
            Response response = chain.proceed(request.newBuilder().url(image).header("User-Agent", systemUserAgent()).build());
            // Glide fails on any other answer: don't ask Tenor again each time the preview scrolls into view.
            if (response.code() / 100 != 2) failed(url);
            return response;
        } catch (IOException lost) {
            // A lost connection is tried again when the preview next shows.
            throw lost;
        } catch (RuntimeException answer) {
            // Tenor's answer: nothing to show, a malformed reply, an image OkHttp refuses.
            failed(url);
            throw new IOException("Tenor preview failed: " + url, answer);
        }
    }

    private synchronized boolean failedRecently(String url) {
        Long at = failed.get(url);
        return at != null && System.currentTimeMillis() - at < RETRY_AFTER_MS;
    }

    private synchronized void failed(String url) {
        failed.put(url, System.currentTimeMillis());
    }

    /** The system's own User-Agent, never the one Sync sends Reddit, with characters a header can't hold as '?'. */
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
