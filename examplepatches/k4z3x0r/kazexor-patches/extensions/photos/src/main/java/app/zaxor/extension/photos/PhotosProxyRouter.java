/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosProxyRouter.java
// Java / Android API 26+ / Non-Root Per-App HTTP & SOCKS5 ProxySelector Router

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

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
public final class PhotosProxyRouter {

    public static final String KEY_PROXY_TYPE = "photos_proxy_type";
    public static final String KEY_PROXY_HOST = "photos_proxy_host";
    public static final String KEY_PROXY_PORT = "photos_proxy_port";

    private static volatile ProxySelector originalSelector;
    private static volatile boolean installed;

    private PhotosProxyRouter() {
    }

    public static String getProxyType() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_PROXY_TYPE, "http") : "http";
        return "socks".equalsIgnoreCase(raw) ? "socks" : "http";
    }

    public static String getProxyHost() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_PROXY_HOST, "") : "";
        return raw != null ? raw.trim() : "";
    }

    public static int getProxyPort() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        int raw = sp != null ? sp.getInt(KEY_PROXY_PORT, 0) : 0;
        return (raw >= 1 && raw <= 65535) ? raw : 0;
    }

    public static void configure(String type, String host, int port) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        String normType = "socks".equalsIgnoreCase(type) ? "socks" : "http";
        String cleanHost = host != null ? host.trim() : "";
        int cleanPort = (port >= 1 && port <= 65535) ? port : 0;
        sp.edit()
                .putString(KEY_PROXY_TYPE, normType)
                .putString(KEY_PROXY_HOST, cleanHost)
                .putInt(KEY_PROXY_PORT, cleanPort)
                .apply();
        applyIfConfigured();
    }

    public static boolean isValidEndpoint(String host, int port) {
        if (host == null || host.isEmpty() || port < 1 || port > 65535) return false;
        if (host.contains(" ") || host.contains("/") || host.contains("://")) return false;
        return true;
    }

    public static List<Proxy> resolveForUri(URI uri, ProxySelector fallback) {
        if (uri == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.PER_APP_PROXY_ROUTER)) {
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
        PhotosHooks.recordHit("per_app_proxy_router");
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
                            try {
                                base.connectFailed(uri, sa, ioe);
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                });
                installed = true;
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<Proxy> delegateSelect(ProxySelector fallback, URI uri) {
        if (fallback != null && uri != null) {
            try {
                List<Proxy> res = fallback.select(uri);
                if (res != null && !res.isEmpty()) return res;
            } catch (Throwable ignored) {
            }
        }
        return Collections.singletonList(Proxy.NO_PROXY);
    }
}
