// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutProxyRouter.java
// Java / Android API 26+ / Non-Root Per-App HTTP & SOCKS5 ProxySelector Router

package app.zaxor.extension.capcut;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class CapCutProxyRouter {
    public static final String KEY_PROXY_TYPE = "capcut_proxy_type";
    public static final String KEY_PROXY_HOST = "capcut_proxy_host";
    public static final String KEY_PROXY_PORT = "capcut_proxy_port";

    private static volatile ProxySelector originalSelector;
    private static volatile boolean installed;

    private CapCutProxyRouter() { }

    public static String getProxyType() {
        String raw = CapCutSettings.getString(KEY_PROXY_TYPE, "http");
        return "socks".equalsIgnoreCase(raw) ? "socks" : "http";
    }

    public static String getProxyHost() {
        return CapCutSettings.getString(KEY_PROXY_HOST, "").trim();
    }

    public static int getProxyPort() {
        int port = CapCutSettings.getInt(KEY_PROXY_PORT, 0);
        return (port >= 1 && port <= 65535) ? port : 0;
    }

    public static void configure(String type, String host, int port) {
        String normType = "socks".equalsIgnoreCase(type) ? "socks" : "http";
        String cleanHost = host != null ? host.trim() : "";
        int cleanPort = (port >= 1 && port <= 65535) ? port : 0;
        CapCutSettings.putString(KEY_PROXY_TYPE, normType);
        CapCutSettings.putString(KEY_PROXY_HOST, cleanHost);
        CapCutSettings.putInt(KEY_PROXY_PORT, cleanPort);
        applyIfConfigured();
    }

    public static boolean isValidEndpoint(String host, int port) {
        if (host == null || host.isEmpty() || port < 1 || port > 65535) return false;
        return !host.contains(" ") && !host.contains("/") && !host.contains("://");
    }

    public static List<Proxy> resolveForUri(URI uri, ProxySelector fallback) {
        if (uri == null || !CapCutSettings.isFeatureActive(CapCutPatchFeature.PER_APP_PROXY_ROUTER)) {
            return delegateSelect(fallback, uri);
        }
        String host = uri.getHost();
        if (host != null) {
            String lower = host.toLowerCase(Locale.ROOT);
            if ("localhost".equals(lower) || "127.0.0.1".equals(lower) || "::1".equals(lower)) {
                return Collections.singletonList(Proxy.NO_PROXY);
            }
        }
        String pHost = getProxyHost();
        int pPort = getProxyPort();
        if (!isValidEndpoint(pHost, pPort)) {
            return delegateSelect(fallback, uri);
        }
        Proxy.Type type = "socks".equals(getProxyType()) ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
        CapCutLogger.recordHit("per_app_proxy_router");
        return Collections.singletonList(new Proxy(type, InetSocketAddress.createUnresolved(pHost, pPort)));
    }

    public static synchronized void applyIfConfigured() {
        try {
            if (!installed) {
                originalSelector = ProxySelector.getDefault();
                final ProxySelector base = originalSelector;
                ProxySelector.setDefault(new ProxySelector() {
                    @Override
                    public List<Proxy> select(URI uri) {
                        return resolveForUri(uri, base);
                    }

                    @Override
                    public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                        if (base != null) {
                            try { base.connectFailed(uri, sa, ioe); } catch (Throwable ignored) { }
                        }
                    }
                });
                installed = true;
            }
        } catch (Throwable ignored) { }
    }

    private static List<Proxy> delegateSelect(ProxySelector fallback, URI uri) {
        if (fallback != null && uri != null) {
            try {
                List<Proxy> res = fallback.select(uri);
                if (res != null && !res.isEmpty()) return res;
            } catch (Throwable ignored) { }
        }
        return Collections.singletonList(Proxy.NO_PROXY);
    }
}
