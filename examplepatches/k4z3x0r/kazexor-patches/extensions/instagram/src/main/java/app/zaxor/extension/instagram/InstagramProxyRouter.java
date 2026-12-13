/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramProxyRouter.java
// Java / Android API 26+ / Per-app HTTP & SOCKS5 JVM Proxy Router

package app.zaxor.extension.instagram;

import java.net.URI;
import java.util.Locale;

public final class InstagramProxyRouter {

    private InstagramProxyRouter() {}

    public static boolean applyIfConfigured() {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.PROXY_ROUTER)) {
            clearProxyProperties();
            return false;
        }
        return applySpec(InstagramSettings.getProxySpec());
    }

    public static boolean applySpec(String spec) {
        if (spec == null || spec.trim().isEmpty()) {
            clearProxyProperties();
            return false;
        }
        try {
            String normalized = spec.contains("://") ? spec.trim() : ("http://" + spec.trim());
            URI uri = URI.create(normalized);
            String host = uri.getHost();
            int port = uri.getPort();
            if (host == null || host.isEmpty() || port <= 0 || port > 65535) {
                return false;
            }
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "http";
            if (scheme.startsWith("socks")) {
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
                System.clearProperty("socksProxyPort");
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearProxyProperties() {
        System.clearProperty("http.proxyHost");
        System.clearProperty("http.proxyPort");
        System.clearProperty("https.proxyHost");
        System.clearProperty("https.proxyPort");
        System.clearProperty("socksProxyHost");
        System.clearProperty("socksProxyPort");
    }
}
