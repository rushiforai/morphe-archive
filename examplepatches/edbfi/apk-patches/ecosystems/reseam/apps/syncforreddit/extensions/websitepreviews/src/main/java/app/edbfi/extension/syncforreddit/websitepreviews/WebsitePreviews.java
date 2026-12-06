// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.websitepreviews;

import app.edbfi.behaviour.tenor.api.TenorLinks;
import app.edbfi.behaviour.web.previews.OpenGraph;
import app.edbfi.behaviour.web.previews.PublicAddress;
import app.edbfi.behaviour.web.previews.Refused;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Dns;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.Route;

/**
 * Website previews, a Sync Ultra feature. Runs in Sync's image client, after its own interceptor and Fix Tenor
 * previews'. Sync loads the image a linked page names for previews from its developer's image server,
 * {@code https://ap.syncforreddit.com/image?url=<link>}, which refuses it (401). The phone reads it from the page
 * itself ({@link OpenGraph}), through the rest of the image client, so Sync's DNS (DNS over HTTPS when that setting is
 * on) and Glide's cache apply. Other image server links go on to the image client hook's last part, which fails them.
 */
public final class WebsitePreviews implements Interceptor {
    static final String PREFIX = "https://ap.syncforreddit.com/image?url=";
    /** How long a website preview may take to load its page and its image's headers. */
    static final long DEADLINE_MS = 15_000;
    /** How long reading a page may take once it answers: a site that slow is remembered. */
    static final long PAGE_READ_MS = 10_000;
    private static final int PAGE_TIMEOUT_MS = 5_000;
    // Glide asks again each time a failed preview scrolls back into view.
    static final long RETRY_AFTER_MS = 5 * 60_000;

    // Set while this thread loads a website preview: OkHttp looks hosts up on the call's thread, before connecting.
    static final ThreadLocal<Boolean> PREVIEWING = new ThreadLocal<>();
    // Cancels a page fetch that runs past its deadline, however slowly the site sends.
    private static final ScheduledThreadPoolExecutor WATCHDOG = new ScheduledThreadPoolExecutor(1, task -> {
        Thread thread = new Thread(task, "WebsitePreviews watchdog");
        thread.setDaemon(true);
        return thread;
    });

    static {
        // A preview that finished in time drops its watchdog, and with it the call it holds.
        WATCHDOG.setRemoveOnCancelPolicy(true);
    }

    private final Map<String, Long> failed = new LinkedHashMap<String, Long>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 256;
        }
    };

    WebsitePreviews() {}

    /**
     * Adds website previews to Sync's image client as it is built, on both of its paths (with and without DNS over
     * HTTPS): this interceptor, {@link Guard} for each hop, and {@link PreviewDns} around the DNS the client already has.
     */
    @Export
    public static void addTo(OkHttpClient.Builder builder) {
        // The builder's own DNS has no public getter: a client built from it has.
        Dns dns = builder.build().dns();
        builder.addInterceptor(new WebsitePreviews()).addNetworkInterceptor(new Guard()).dns(new PreviewDns(dns));
    }

    /**
     * Whether the link is a website preview's: an https link that isn't Tenor's (Fix Tenor previews handles those) or
     * Gfycat's (Gfycat shut down).
     */
    static boolean isWebsite(String link) {
        return OpenGraph.handles(link) && !TenorLinks.handles(link) && !PublicAddress.onDomain(OpenGraph.host(link), "gfycat.com");
    }

    /** Throws only IOException: anything else thrown here would crash Sync on OkHttp's thread. */
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String url = request.url().toString();
        if (!url.startsWith(PREFIX)) return chain.proceed(request);
        String link = url.substring(PREFIX.length());
        if (!isWebsite(link)) return chain.proceed(request);
        if (failedRecently(url)) throw new IOException("Preview failed recently: " + url);
        // Every preview's call is to the image server's host, and OkHttp runs five at once per host: however slowly a
        // site answers, its page and its image's headers get DEADLINE_MS in all. The watchdog only bounds the time: a
        // lost connection looks the same, so only what a site sent is remembered.
        Call call = chain.call();
        ScheduledFuture<?> watchdog = WATCHDOG.schedule(call::cancel, DEADLINE_MS, TimeUnit.MILLISECONDS);
        PREVIEWING.set(Boolean.TRUE);
        try {
            String image;
            try {
                image = OpenGraph.image(link, page -> fetchHead(chain, page));
            } catch (IOException error) {
                throw new IOException("Preview failed: " + url, error);
            }
            // Sync's interceptor set the User-Agent it sends Reddit; other sites get the system's own. A website names
            // any image: Guard checks it as it checked the page.
            Request thumbnail = request.newBuilder().url(image).header("User-Agent", systemUserAgent())
                    .tag(Guard.class, Guard.ON).build();
            checkHop(thumbnail.url());
            Response response = chain.proceed(thumbnail);
            // Glide fails on any other answer: don't ask the page again each time the preview scrolls into view.
            if (response.code() / 100 != 2) failed(url);
            return response;
        } catch (Exception error) {
            // Anything else is an answer: a page without an image, an image URL OkHttp refuses, or OkHttp's own
            // NumberFormatException for a huge Retry-After.
            IOException failure = error instanceof IOException ? (IOException) error : new Answer("Preview failed: " + url, error);
            if (worthRemembering(failure)) failed(url);
            throw failure;
        } finally {
            watchdog.cancel(false);
            PREVIEWING.remove();
        }
    }

    /**
     * A failure that is an answer, worth remembering: a page had nothing to show, or refused to say (a 429 or 5xx), or
     * a request was refused ({@link Refused} for a host or address previews must not reach). A lost connection is
     * tried again when the preview next shows.
     */
    static final class Answer extends IOException {
        Answer(String message) {
            super(message);
        }

        Answer(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static boolean worthRemembering(IOException failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof Answer || cause instanceof Refused || cause instanceof RefusedHost) return true;
        }
        return false;
    }

    /**
     * Checks a hop of a website preview before OkHttp connects: its host, and that it goes direct. Through a proxy,
     * OkHttp would name the host to it in a CONNECT, and the proxy would reach any address.
     */
    private static void checkHop(HttpUrl url) throws IOException {
        PublicAddress.checkHost(url.host());
        // Asked as OkHttp's RouteSelector asks: uri() escapes what java.net.URI refuses, and no selector, no host URI
        // can parse (an underscore) or no answer means a direct connection.
        ProxySelector selector = ProxySelector.getDefault();
        if (selector == null) return;
        List<Proxy> proxies;
        try {
            URI uri = url.uri();
            if (uri.getHost() == null) return;
            proxies = selector.select(uri);
        } catch (RuntimeException error) {
            throw new Answer("No route to check: " + url, error);
        }
        if (proxies == null) return;
        for (Proxy proxy : proxies) {
            if (proxy.type() != Proxy.Type.DIRECT) throw new Answer("Behind a proxy: " + url);
        }
    }

    /** An answer from {@link PreviewDns}, which may only throw this type. */
    static final class RefusedHost extends UnknownHostException {
        RefusedHost(String message) {
            super(message);
        }
    }

    /**
     * The image client's DNS, which Sync sets to DNS over HTTPS or leaves to the system. For a website preview, it
     * refuses a name {@link PublicAddress} doesn't allow, or with any address that isn't public: what it answers is what
     * OkHttp connects to.
     */
    static final class PreviewDns implements Dns {
        private final Dns dns;

        PreviewDns(Dns dns) {
            this.dns = dns;
        }

        @Override
        public List<InetAddress> lookup(String host) throws UnknownHostException {
            if (!Boolean.TRUE.equals(PREVIEWING.get())) return dns.lookup(host);
            try {
                return PublicAddress.lookUp(host, dns::lookup);
            } catch (UnknownHostException lost) {
                throw lost;
            } catch (IOException refused) {
                throw (UnknownHostException) new RefusedHost(refused.getMessage()).initCause(refused);
            }
        }
    }

    private synchronized boolean failedRecently(String url) {
        Long at = failed.get(url);
        return at != null && System.currentTimeMillis() - at < RETRY_AFTER_MS;
    }

    private synchronized void failed(String url) {
        failed.put(url, System.currentTimeMillis());
    }

    /**
     * The head of the page at the link, fetched through the rest of the image client so {@link Guard} checks every hop:
     * a fresh request, so the page gets no header Sync sends Reddit, and the client keeps no cookies.
     */
    private static OpenGraph.Page fetchHead(Chain chain, String link) throws IOException {
        Request page;
        try {
            page = new Request.Builder()
                    .url(link)
                    .header("User-Agent", systemUserAgent())
                    .header("Accept", "text/html,application/xhtml+xml")
                    .tag(Guard.class, Guard.ON)
                    .build();
        } catch (IllegalArgumentException error) {
            throw new IOException("Not a URL: " + link, error);
        }
        checkHop(page.url());
        // The client's connect timeout holds: this OkHttp reads only the read timeout from the chain.
        try (Response response = chain.withReadTimeout(PAGE_TIMEOUT_MS, TimeUnit.MILLISECONDS).proceed(page)) {
            if (response.code() != 200) throw new Answer("The page answered " + response.code() + ": " + link);
            String contentType = response.header("Content-Type");
            ResponseBody body = response.body();
            byte[] head = new byte[0];
            if (OpenGraph.isHtml(contentType) && body != null) {
                // From the answer on, not before: slow DNS or a slow connection is the network's, not the site's.
                long deadline = System.currentTimeMillis() + PAGE_READ_MS;
                try (InputStream in = body.byteStream()) {
                    head = OpenGraph.readHead(in, OpenGraph.MAX_HEAD_BYTES, deadline);
                }
            }
            return new OpenGraph.Page(response.request().url().toString(), contentType, head);
        }
    }

    /**
     * A network interceptor: checks each hop of a website preview once connected, before its request is sent. It must
     * be https and reach a public address. A redirect must lead to https and a host {@link PublicAddress#checkHost}
     * allows, checked before OkHttp follows it; {@link PreviewDns} checks a name's addresses. Behind a proxy the address
     * is the proxy's, so nothing is sent: the proxy would reach any host.
     */
    static final class Guard implements Interceptor {
        static final Guard ON = new Guard();

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            if (request.tag(Guard.class) == null) return chain.proceed(request);
            if (!request.isHttps()) throw new Answer("Not https: " + request.url());
            Route route = chain.connection() == null ? null : chain.connection().route();
            if (route == null || route.proxy().type() != Proxy.Type.DIRECT) {
                throw new Answer("Behind a proxy: " + request.url());
            }
            InetSocketAddress address = route.socketAddress();
            if (!PublicAddress.isPublic(address.getAddress())) {
                throw new Answer("Not a public address (" + address.getAddress() + "): " + request.url());
            }
            Response response = chain.proceed(request);
            String location = response.code() / 100 == 3 ? response.header("Location") : null;
            if (location != null) {
                HttpUrl next = request.url().resolve(location);
                try {
                    if (next == null) throw new Answer("Not a URL: " + location);
                    if (!next.toString().startsWith("https://")) throw new Answer("Not https: " + next);
                    checkHop(next);
                } catch (IOException | RuntimeException refused) {
                    response.close();
                    throw refused instanceof IOException ? (IOException) refused : new IOException("Redirect failed", refused);
                }
            }
            return response;
        }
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
