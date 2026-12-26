// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.websitepreviews;

import android.content.SharedPreferences;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.web.previews.OpenGraph;
import app.edbfi.behaviour.web.previews.Refused;
import app.edbfi.runtime.previews.RecentFailures;
import app.edbfi.runtime.syncforreddit.imageserver.ImageServer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Website previews, a Sync Ultra feature. Runs in Sync's image client, after its own interceptor and before {@link
 * ImageServer}, and leaves the links of Fix Tenor previews and Fix Imgur alone, wherever their parts sit. Sync loads the
 * image a linked page names for previews from its developer's image server ({@link ImageServer#PREFIX}), which refuses it
 * (401). The phone reads it from the page itself ({@link OpenGraph}), through the rest of the image client, so Sync's DNS
 * (DNS over HTTPS when that setting is on) and Glide's cache apply. Other image server links go on to {@link
 * ImageServer}, which fails them.
 */
public final class WebsitePreviews implements Interceptor {
    static final String PREFIX = ImageServer.PREFIX;
    /** How long a website preview may take to load its page and its image's headers. */
    static final long DEADLINE_MS = 15_000;
    /** How long reading a page may take once it answers: a site that slow is remembered. */
    static final long PAGE_READ_MS = 10_000;
    private static final int PAGE_TIMEOUT_MS = 5_000;

    // Cancels a page fetch that runs past its deadline, however slowly the site sends.
    private static final ScheduledThreadPoolExecutor WATCHDOG = new ScheduledThreadPoolExecutor(1, task -> {
        Thread thread = new Thread(task, "WebsitePreviews watchdog");
        thread.setDaemon(true);
        return thread;
    });

    static {
        // A preview that finished in time drops its watchdog, and with it the call it holds.
        WATCHDOG.setRemoveOnCancelPolicy(true);
        // Its thread ends once idle.
        WATCHDOG.setKeepAliveTime(DEADLINE_MS, TimeUnit.MILLISECONDS);
        WATCHDOG.allowCoreThreadTimeOut(true);
    }

    // As Sync last read the setting, which it does again when it changes or another account is used.
    private static volatile boolean on;

    // Glide asks again each time a failed preview scrolls back into view.
    private final RecentFailures failed = new RecentFailures();

    WebsitePreviews() {}

    /**
     * Adds website previews to Sync's image client as it is built, on both of its paths (with and without DNS over
     * HTTPS): this interceptor, and {@link Redirects} for the requests it sends.
     */
    public static void addTo(OkHttpClient.Builder builder) {
        builder.addInterceptor(new WebsitePreviews()).addNetworkInterceptor(Redirects.ON);
    }

    /** Reads whether the user turned website previews on, false until they do, and keeps it for the requests to come. */
    public static boolean on(SharedPreferences settings, String key) {
        boolean stored = settings.getBoolean(key, false);
        on = stored;
        return stored;
    }

    /**
     * The link of a website preview, or null for any other: an https link that isn't Tenor's (Fix Tenor previews handles
     * those) or Gfycat's (Gfycat shut down).
     */
    private static HttpUrl website(String link) {
        HttpUrl url = HttpUrl.parse(link);
        boolean website = url != null && url.isHttps() && !hasUserInfo(url) && !isOn(url, "tenor.com") && !isOn(url, "gfycat.com");
        return website ? url : null;
    }

    private static boolean hasUserInfo(HttpUrl url) {
        return !url.username().isEmpty() || !url.password().isEmpty();
    }

    /** Whether the URL is on the domain or a subdomain of it. */
    private static boolean isOn(HttpUrl url, String domain) {
        String host = url.host();
        if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
        return host.equals(domain) || host.endsWith("." + domain);
    }

    /** Refuses what a preview may not ask, be it the page, its image or where either redirects: http, and Sync's servers. */
    private static void check(HttpUrl url) throws Refused {
        if (!url.isHttps() || isOn(url, "syncforreddit.com")) throw new Refused("Not for a preview: " + url);
    }

    /** Throws only IOException: anything else thrown here would crash Sync on OkHttp's thread. */
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (!url.startsWith(PREFIX)) return chain.proceed(request);
        // Sync checks the setting for a website, but not for a link that merely holds "tenor.com", even
        // https://tenor.com/amp/s/<any site>, of which it asks for that site.
        HttpUrl link = on ? website(url.substring(PREFIX.length())) : null;
        if (link == null) return chain.proceed(request);
        if (failed.has(url)) throw new IOException("Preview failed recently: " + url);
        // Every preview's call is to the image server's host, and OkHttp runs five at once per host: however slowly a
        // site answers, its page and its image's headers get DEADLINE_MS in all. The watchdog only bounds the time: a
        // lost connection looks the same, so only what a site sent is remembered.
        Call call = chain.call();
        ScheduledFuture<?> watchdog = WATCHDOG.schedule(call::cancel, DEADLINE_MS, TimeUnit.MILLISECONDS);
        try {
            HttpUrl image;
            try {
                image = image(chain, link);
            } catch (IOException error) {
                throw new IOException("Preview failed: " + url, error);
            }
            check(image);
            // Sync's interceptor set the User-Agent it sends Reddit; other sites get the system's own.
            Request thumbnail = request.newBuilder().url(image).header("User-Agent", Http.systemUserAgent())
                    .tag(Redirects.class, Redirects.ON).build();
            Response response = chain.proceed(thumbnail);
            // Glide fails on any other answer: don't ask the page again each time the preview scrolls into view.
            if (response.code() / 100 != 2) failed.add(url);
            return response;
        } catch (Exception error) {
            // Anything else is an answer, such as OkHttp's own NumberFormatException for a huge Retry-After.
            IOException failure = error instanceof IOException ? (IOException) error : new Refused("Preview failed: " + url, error);
            if (worthRemembering(failure)) failed.add(url);
            throw failure;
        } finally {
            watchdog.cancel(false);
        }
    }

    /** Whether a failure is an answer ({@link Refused}). A lost connection is tried again when the preview next shows. */
    static boolean worthRemembering(IOException failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof Refused) return true;
        }
        return false;
    }

    /**
     * The https image the page at the link names for previews. The page is fetched through the rest of the image client: a
     * fresh request, so it gets no header Sync sends Reddit, and the client keeps no cookies.
     */
    private static HttpUrl image(Chain chain, HttpUrl link) throws IOException {
        check(link);
        Request page = new Request.Builder()
                .url(link)
                .header("User-Agent", Http.systemUserAgent())
                .header("Accept", "text/html,application/xhtml+xml")
                .tag(Redirects.class, Redirects.ON)
                .build();
        // The client's connect timeout holds: this OkHttp reads only the read timeout from the chain.
        try (Response response = chain.withReadTimeout(PAGE_TIMEOUT_MS, TimeUnit.MILLISECONDS).proceed(page)) {
            if (response.code() != 200) throw new Refused("The page answered " + response.code() + ": " + link);
            String contentType = response.header("Content-Type");
            ResponseBody body = response.body();
            if (!OpenGraph.isHtml(contentType) || body == null) throw new Refused("Not a web page (" + contentType + "): " + link);
            String html;
            // From the answer on, not before: slow DNS or a slow connection is the network's, not the site's.
            try (InputStream in = body.byteStream()) {
                html = new String(OpenGraph.readHead(in, OpenGraph.MAX_HEAD_BYTES, PAGE_READ_MS), StandardCharsets.UTF_8);
            }
            for (String named : OpenGraph.images(html)) {
                // Against the page's URL after redirects.
                HttpUrl image = response.request().url().resolve(named);
                // Browsers load an http image on an https page over https too.
                if (image != null && !hasUserInfo(image)) return image.newBuilder().scheme("https").build();
            }
            throw new Refused("No preview image on " + link);
        }
    }

    /** A network interceptor: checks where a website preview's request is redirected before OkHttp connects there. */
    static final class Redirects implements Interceptor {
        static final Redirects ON = new Redirects();

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            Response response = chain.proceed(request);
            if (request.tag(Redirects.class) == null || response.code() / 100 != 3) return response;
            String location = response.header("Location");
            // OkHttp follows nothing it can't resolve either.
            HttpUrl next = location == null ? null : request.url().resolve(location);
            if (next == null) return response;
            try {
                check(next);
            } catch (Refused refused) {
                response.close();
                throw refused;
            }
            return response;
        }
    }
}
