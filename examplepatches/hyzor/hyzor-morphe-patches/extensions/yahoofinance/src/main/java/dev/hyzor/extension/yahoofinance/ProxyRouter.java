/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0,
 * with the package moved to dev.hyzor.extension.yahoofinance.
 */

package dev.hyzor.extension.yahoofinance;

import android.util.Log;

import java.io.IOException;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.ProtocolException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * "Route traffic through a proxy".
 *
 * Replaces the app's default ProxySelector with one that sends every
 * connection through the proxy chosen in the patch option. OkHttp (renamed
 * or not) and HttpURLConnection both ask the default ProxySelector, so this
 * covers the app's native and JavaScript traffic. If the proxy cannot be
 * reached, connections fail instead of going out directly. WebViews do not
 * use it.
 *
 * HttpURLConnection needs two things for that. Android runs it on its own copy
 * of OkHttp, which adds a direct connection after whatever select() returns,
 * so that copy also gets {@link #NO_DIRECT}. It then remembers a proxy that
 * failed and would skip it from then on, which {@code Selector.hashCode()}
 * prevents.
 *
 * With "Block analytics & tracking" in an app that blocks at DNS, a blocked
 * host is not sent to the proxy; see {@link #blockedRoute}.
 *
 * A SOCKS5 proxy can take a username and password, written as
 * socks5://user:pass@host:port. They are given to Android's SOCKS client
 * through java.net.Authenticator, and only for that proxy's host and port.
 */
@SuppressWarnings("unused")
public final class ProxyRouter {
    private static final String TAG = "MSP-PROXY";
    private static volatile boolean installed;

    /** A closed local port, where blocked hosts are sent instead of the proxy. */
    private static final InetSocketAddress DEAD_END = InetSocketAddress.createUnresolved("127.0.0.1", 9);

    /**
     * Listed after the proxy for Android's OkHttp, so that it comes before the
     * direct connection. When the proxy fails, Android moves on to this entry,
     * asks for its address, and the request ends there. It must throw a
     * ProtocolException, which Android does not retry.
     */
    private static final Proxy NO_DIRECT = new Proxy(Proxy.Type.HTTP, DEAD_END) {
        @Override
        public SocketAddress address() {
            ProxyRouter.<RuntimeException>sneakyThrow(
                    new ProtocolException("The proxy failed, and a direct connection is not allowed"));
            return null;
        }

        @Override
        public String toString() {
            return "no direct connection";
        }
    };

    private ProxyRouter() {
    }

    /** Username and password for the proxy, or null. */
    private static volatile String user;
    private static volatile char[] password;

    /** The proxy, as socks5://[user:pass@]host:port or http://host:port. The patch replaces this method's body. */
    private static String proxySpec() {
        return "";
    }

    static Proxy parse(String spec) {
        String s = spec.trim();
        Proxy.Type type = Proxy.Type.SOCKS;
        String lower = s.toLowerCase(Locale.US);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            type = Proxy.Type.HTTP;
        }
        int scheme = s.indexOf("://");
        if (scheme >= 0) {
            s = s.substring(scheme + 3);
        }
        int at = s.lastIndexOf('@');
        if (at >= 0) {
            String credentials = s.substring(0, at);
            s = s.substring(at + 1);
            int split = credentials.indexOf(':');
            user = decode(split < 0 ? credentials : credentials.substring(0, split));
            password = (split < 0 ? "" : decode(credentials.substring(split + 1))).toCharArray();
        }
        int colon = s.lastIndexOf(':');
        if (colon <= 0) {
            throw new IllegalArgumentException("missing port in " + spec);
        }
        String host = s.substring(0, colon);
        if (host.isEmpty()) {
            throw new IllegalArgumentException("missing host in " + spec);
        }
        int port = Integer.parseInt(s.substring(colon + 1).replace("/", ""));
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("port out of range in " + spec);
        }
        // Unresolved, so a SOCKS proxy resolves the app's hostnames itself.
        return new Proxy(type, InetSocketAddress.createUnresolved(host, port));
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value.replace("+", "%2B"), "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    /** Whether the caller is Android's OkHttp, which runs HttpURLConnection. */
    private static boolean calledByAndroidHttp() {
        for (StackTraceElement frame : new Throwable().getStackTrace()) {
            if (frame.getClassName().startsWith("com.android.okhttp.")) {
                return true;
            }
        }
        return false;
    }

    /**
     * The route for a blocked host. An app's own OkHttp gets a closed local
     * port, so the request fails like an offline one and never leaves the
     * phone. Android's HttpURLConnection would try a direct connection after
     * that, with a DNS lookup that is not rewritten, so there select() throws
     * instead, before a route exists. It must throw a ProtocolException:
     * Android retries any exception it counts as recoverable, which calls
     * select() again without end.
     */
    private static List<Proxy> blockedRoute(String host) {
        if (calledByAndroidHttp()) {
            ProxyRouter.<RuntimeException>sneakyThrow(
                    new ProtocolException("Blocked by Morphe privacy patch: " + host));
        }
        return Collections.singletonList(new Proxy(Proxy.Type.HTTP, DEAD_END));
    }

    /** select() declares no checked exception, but its callers handle IOException. */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        throw (T) t;
    }

    public static void install() {
        if (installed) {
            return;
        }
        try {
            final Proxy proxy = parse(proxySpec());
            if (user != null) {
                final InetSocketAddress address = (InetSocketAddress) proxy.address();
                Authenticator.setDefault(new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        String host = getRequestingHost();
                        boolean forProxy = getRequestingPort() == address.getPort()
                                && host != null && host.equalsIgnoreCase(address.getHostString());
                        return forProxy ? new PasswordAuthentication(user, password) : null;
                    }
                });
            }
            ProxySelector.setDefault(new Selector(proxy));
            installed = true;
            Log.i(TAG, "routing traffic through " + proxy);
        } catch (Throwable t) {
            Log.e(TAG, "proxy not installed: " + t);
        }
    }

    private static final class Selector extends ProxySelector {
        private final List<Proxy> route;
        /** For Android's OkHttp: the proxy, then {@link #NO_DIRECT}. */
        private final List<Proxy> guardedRoute;
        private final AtomicInteger hashes = new AtomicInteger();

        Selector(Proxy proxy) {
            route = Collections.singletonList(proxy);
            guardedRoute = Collections.unmodifiableList(Arrays.asList(proxy, NO_DIRECT));
        }

        @Override
        public List<Proxy> select(URI uri) {
            String host = uri == null ? null : uri.getHost();
            String path = uri == null ? null : uri.getPath();
            if (host != null && (host.equals("localhost") || host.equals("127.0.0.1"))) {
                return Collections.singletonList(Proxy.NO_PROXY);
            }
            if (host != null && TrackerBlocker.blocksProxied(host, path)) {
                return blockedRoute(host);
            }
            return calledByAndroidHttp() ? guardedRoute : route;
        }

        @Override
        public void connectFailed(URI uri, SocketAddress address, IOException e) {
            if (DEAD_END.equals(address)) {
                return; // a blocked host, not a proxy failure
            }
            Log.w(TAG, "proxy connection failed for " + (uri == null ? "?" : uri.getHost()) + ": " + e);
        }

        /**
         * Never the same twice for Android's OkHttp. It keeps the routes that
         * failed in a hash set and tries them after all others, here after
         * NO_DIRECT, so the proxy would not be used again until the app
         * restarts. This selector's hash code is part of each route's, so a
         * failed route is never found there. The cost is that the set gains an
         * entry for every failed connection instead of one per route, until
         * the app restarts. An app's own OkHttp gets a stable hash code, and
         * equals() stays identity, which connection reuse relies on.
         */
        @Override
        public int hashCode() {
            return calledByAndroidHttp() ? hashes.incrementAndGet() : super.hashCode();
        }
    }
}
