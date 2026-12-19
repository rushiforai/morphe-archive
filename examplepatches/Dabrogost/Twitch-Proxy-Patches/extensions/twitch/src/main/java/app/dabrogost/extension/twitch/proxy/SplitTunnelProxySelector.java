package app.dabrogost.extension.twitch.proxy;

import android.util.Log;

import java.io.IOException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Selective ProxySelector routing only Twitch anonymous playback-token/geo GQL calls, HLS manifest
 * hosts, and ad-edge decision hosts through the configured proxy while keeping normal authenticated
 * GQL (stream metadata, chat settings, feeds, leaderboards), video CDN segments, chat WebSockets,
 * and auth traffic direct.
 */
public final class SplitTunnelProxySelector extends ProxySelector {
    private static final List<Proxy> NO_PROXY_LIST = Collections.singletonList(Proxy.NO_PROXY);

    /**
     * Thread-scoped routing flag set by {@link MorpheGqlAppInterceptor} strictly around anonymous
     * playback-token GQL requests so normal authenticated {@code gql.twitch.tv} traffic stays
     * direct and never stalls behind a remote proxy tunnel.
     */
    private static final ThreadLocal<Boolean> PROXY_GQL_FOR_THREAD = new ThreadLocal<>();

    private final ProxySelector delegate;

    private SplitTunnelProxySelector(ProxySelector delegate) {
        this.delegate = delegate;
    }

    public static ProxySelector wrap(ProxySelector existing) {
        if (existing instanceof SplitTunnelProxySelector) {
            return existing;
        }
        return new SplitTunnelProxySelector(existing);
    }

    /**
     * Enables or disables proxied routing for {@code gql.twitch.tv} on the current thread and
     * returns the previous value so callers can restore it cleanly in a {@code finally} block.
     */
    public static boolean setProxyGqlForCurrentThread(boolean enable) {
        boolean prev = isProxyGqlForCurrentThread();
        if (enable) {
            PROXY_GQL_FOR_THREAD.set(Boolean.TRUE);
        } else {
            PROXY_GQL_FOR_THREAD.remove();
        }
        return prev;
    }

    public static boolean isProxyGqlForCurrentThread() {
        return Boolean.TRUE.equals(PROXY_GQL_FOR_THREAD.get());
    }

    private static String normalizeHost(String host) {
        if (host == null) {
            return "";
        }
        String h = host.trim().toLowerCase(Locale.ROOT);
        while (h.endsWith(".")) {
            h = h.substring(0, h.length() - 1);
        }
        return h;
    }

    public static boolean isGqlHost(String host) {
        String h = normalizeHost(host);
        return "gql.twitch.tv".equals(h) || "gql-1up7d8v0zlno210x.twitch.tv".equals(h);
    }

    public static boolean isPlaylistHost(String host) {
        String h = normalizeHost(host);
        if (h.isEmpty()) {
            return false;
        }
        if (h.endsWith(".playlist.ttvnw.net")) {
            return true;
        }
        if (h.startsWith("video-weaver.")
                && (h.endsWith(".hls.ttvnw.net") || h.endsWith(".hls.live-video.net"))) {
            return true;
        }
        return h.endsWith(".playlist.live-video.net");
    }

    /**
     * Returns true iff {@code host} is an HLS manifest/playlist host or ad-edge decision host that
     * must always traverse the active proxy (usher master playlists, media playlist / video-weaver
     * endpoints, and {@code edge.ads.twitch.tv}).
     */
    public static boolean isAlwaysProxiedHost(String host) {
        String h = normalizeHost(host);
        if (h.isEmpty()) {
            return false;
        }
        if ("usher.ttvnw.net".equals(h) || h.endsWith(".usher.ttvnw.net")) {
            return true;
        }
        if ("edge.ads.twitch.tv".equals(h)) {
            return true;
        }
        return isPlaylistHost(h);
    }

    /**
     * Returns true iff {@code host} belongs to Twitch's token-minting or playlist manifest hosts.
     */
    public static boolean shouldProxyHost(String host) {
        return isGqlHost(host) || isAlwaysProxiedHost(host);
    }

    /**
     * Enforces pool isolation between direct and proxied {@code gql.twitch.tv} connections inside
     * OkHttp's {@code RealConnection.isEligible(Address, List<Route>)}. Because direct and proxied
     * calls to {@code gql.twitch.tv} share the same {@code Address}, OkHttp would otherwise reuse
     * a direct pooled connection for an anonymous playback-token call (or vice versa).
     */
    public static boolean isConnectionEligible(Proxy connectionProxy, String host) {
        if (!isGqlHost(host)) {
            return true;
        }
        if (ProxyConfig.getActiveProxy() == null) {
            return true;
        }
        boolean wantProxy = isProxyGqlForCurrentThread();
        boolean isActiveProxyConn = ProxyConfig.getMatchingActiveProxy(connectionProxy) != null;
        return wantProxy == isActiveProxyConn;
    }

    private static boolean shouldProxyHostNow(String host) {
        if (isAlwaysProxiedHost(host)) {
            return true;
        }
        return isGqlHost(host) && isProxyGqlForCurrentThread();
    }

    @Override
    public List<Proxy> select(URI uri) {
        if (uri != null) {
            ProxyConfig.ParsedProxy active = ProxyConfig.getActiveProxy();
            if (active != null && shouldProxyHostNow(uri.getHost())) {
                return Collections.singletonList(active.javaProxy);
            }
        }
        return selectDelegate(uri);
    }

    private List<Proxy> selectDelegate(URI uri) {
        ProxySelector target = delegate;
        if (target == null) {
            ProxySelector sys = ProxySelector.getDefault();
            if (sys != null && !(sys instanceof SplitTunnelProxySelector)) {
                target = sys;
            }
        }
        if (target != null && uri != null) {
            try {
                List<Proxy> result = target.select(uri);
                if (result != null && !result.isEmpty()) {
                    return result;
                }
            } catch (Throwable t) {
                Log.w(ProxyConfig.TAG, "Delegate ProxySelector failed for " + uri, t);
            }
        }
        return NO_PROXY_LIST;
    }

    @Override
    public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
        if (uri != null && shouldProxyHostNow(uri.getHost())) {
            ProxyConfig.ParsedProxy active = ProxyConfig.getActiveProxy();
            if (active != null) {
                ProxyConnectionStatus.recordFailure(active, ioe);
                Log.w(
                        ProxyConfig.TAG,
                        "Proxy connection failed for " + uri + " via " + sa,
                        ioe
                );
                return;
            }
        }
        if (delegate != null) {
            delegate.connectFailed(uri, sa, ioe);
        }
    }
}
