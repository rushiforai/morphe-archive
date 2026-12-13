/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyProxyRouter.java
// Java 8 / Android API 26+ / Clean-room Non-Root Per-App HTTP/SOCKS5 Proxy Router

package app.zaxor.extension.spotify;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class SpotifyProxyRouter {

    private static volatile ProxySelector originalSelector = null;

    private SpotifyProxyRouter() {
    }

    public static boolean isValidProxyConfig(String type, String host, int port) {
        if (host == null || host.trim().isEmpty()) return false;
        if (port < 1 || port > 65535) return false;
        return "HTTP".equalsIgnoreCase(type) || "SOCKS5".equalsIgnoreCase(type);
    }

    public static void applyFromSettings() {
        try {
            if (originalSelector == null) {
                originalSelector = ProxySelector.getDefault();
            }
            if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.PER_APP_PROXY_ROUTER)) {
                clearProxyProperties();
                if (originalSelector != null) ProxySelector.setDefault(originalSelector);
                return;
            }
            final String type = SpotifySettings.getString(SpotifySettings.KEY_PROXY_TYPE, "HTTP");
            final String host = SpotifySettings.getString(SpotifySettings.KEY_PROXY_HOST, "").trim();
            final int port = SpotifySettings.getInt(SpotifySettings.KEY_PROXY_PORT, 0);
            if (!isValidProxyConfig(type, host, port)) {
                clearProxyProperties();
                if (originalSelector != null) ProxySelector.setDefault(originalSelector);
                return;
            }
            final Proxy.Type proxyType = "SOCKS5".equalsIgnoreCase(type) ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
            if (proxyType == Proxy.Type.SOCKS) {
                System.setProperty("socksProxyHost", host);
                System.setProperty("socksProxyPort", String.valueOf(port));
                System.clearProperty("http.proxyHost");
                System.clearProperty("https.proxyHost");
            } else {
                System.setProperty("http.proxyHost", host);
                System.setProperty("http.proxyPort", String.valueOf(port));
                System.setProperty("https.proxyHost", host);
                System.setProperty("https.proxyPort", String.valueOf(port));
                System.clearProperty("socksProxyHost");
            }
            final Proxy proxy = new Proxy(proxyType, InetSocketAddress.createUnresolved(host, port));
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    if (uri != null) {
                        String h = uri.getHost();
                        if ("127.0.0.1".equals(h) || "localhost".equals(h)) {
                            return Collections.singletonList(Proxy.NO_PROXY);
                        }
                    }
                    return Collections.singletonList(proxy);
                }

                @Override
                public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                    SpotifyLogger.warn("Proxy connectFailed for " + (uri != null ? uri.getHost() : "?") + ": " + ioe.getMessage());
                }
            });
            SpotifyLogger.info("Per-app proxy active: " + type + "://" + host + ":" + port);
        } catch (Throwable t) {
            SpotifyLogger.error("Proxy apply failed", t);
        }
    }

    private static void clearProxyProperties() {
        System.clearProperty("http.proxyHost");
        System.clearProperty("http.proxyPort");
        System.clearProperty("https.proxyHost");
        System.clearProperty("https.proxyPort");
        System.clearProperty("socksProxyHost");
        System.clearProperty("socksProxyPort");
    }
}
