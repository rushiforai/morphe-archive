/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixProxyRouter.java
package app.zaxor.extension.netflix;

import java.io.IOException;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;

/**
 * Per-app SOCKS5 / HTTP Proxy router via Java's default {@link ProxySelector} and {@link Authenticator}.
 * Routes Netflix's OkHttp & HttpURLConnection traffic through a user-configured proxy without system VPN.
 */
@SuppressWarnings("unused")
public final class NetflixProxyRouter {

    public static final String TYPE_SOCKS = "socks";
    public static final String TYPE_HTTP = "http";

    private static volatile ProxySelector originalSelector;
    private static volatile boolean installed;

    private NetflixProxyRouter() {
    }

    public static synchronized void applyFromSettings() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.NETWORK_PROXY)) {
            restoreDefault();
            return;
        }
        String host = NetflixSettings.getProxyHost();
        int port = NetflixSettings.getProxyPort();
        if (host == null || host.isEmpty() || port <= 0 || port > 65535) {
            restoreDefault();
            return;
        }
        if (originalSelector == null) {
            originalSelector = ProxySelector.getDefault();
        }
        final Proxy.Type proxyType = TYPE_HTTP.equalsIgnoreCase(NetflixSettings.getProxyType())
                ? Proxy.Type.HTTP
                : Proxy.Type.SOCKS;
        final String finalHost = host;
        final int finalPort = port;
        final Proxy proxy = new Proxy(proxyType, InetSocketAddress.createUnresolved(finalHost, finalPort));
        final List<Proxy> proxyList = Collections.singletonList(proxy);

        ProxySelector.setDefault(new ProxySelector() {
            @Override
            public List<Proxy> select(URI uri) {
                if (uri == null || !NetflixSettings.isActive(NetflixPatchFeature.NETWORK_PROXY)) {
                    ProxySelector orig = originalSelector;
                    return orig != null ? orig.select(uri) : Collections.singletonList(Proxy.NO_PROXY);
                }
                String h = uri.getHost();
                if ("localhost".equalsIgnoreCase(h) || "127.0.0.1".equals(h) || "::1".equals(h)) {
                    return Collections.singletonList(Proxy.NO_PROXY);
                }
                return proxyList;
            }

            @Override
            public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                NetflixLogger.warn("Proxy connectFailed for " + uri + " via " + finalHost + ":" + finalPort
                        + (ioe != null ? (" (" + ioe.getMessage() + ")") : ""));
            }
        });

        final String user = NetflixSettings.getProxyUser();
        final String pass = NetflixSettings.getProxyPass();
        if (user != null && !user.isEmpty()) {
            Authenticator.setDefault(new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    if (getRequestorType() != RequestorType.PROXY) {
                        return null;
                    }
                    String reqHost = getRequestingHost();
                    int reqPort = getRequestingPort();
                    if (reqHost == null || !finalHost.equalsIgnoreCase(reqHost) || reqPort != finalPort) {
                        return null;
                    }
                    return new PasswordAuthentication(user, pass == null ? new char[0] : pass.toCharArray());
                }
            });
        } else {
            Authenticator.setDefault(null);
        }

        installed = true;
        NetflixLogger.info("Activated per-app " + proxyType.name() + " proxy: " + finalHost + ":" + finalPort);
    }

    public static synchronized void restoreDefault() {
        if (!installed) {
            return;
        }
        try {
            if (originalSelector != null) {
                ProxySelector.setDefault(originalSelector);
            }
            Authenticator.setDefault(null);
        } catch (Throwable ignored) {
        }
        installed = false;
    }

    public static boolean isInstalled() {
        return installed;
    }

    /**
     * Parses a compact proxy string such as {@code socks5://user:pass@127.0.0.1:9050} or {@code 127.0.0.1:8080}.
     */
    public static boolean parseAndSaveProxyUri(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            NetflixSettings.setProxyHost("");
            NetflixSettings.setProxyPort(0);
            NetflixSettings.setProxyUser("");
            NetflixSettings.setProxyPass("");
            applyFromSettings();
            return true;
        }
        String s = raw.trim();
        String type = TYPE_SOCKS;
        if (s.startsWith("http://") || s.startsWith("https://")) {
            type = TYPE_HTTP;
            s = s.substring(s.indexOf("://") + 3);
        } else if (s.startsWith("socks5://") || s.startsWith("socks://")) {
            type = TYPE_SOCKS;
            s = s.substring(s.indexOf("://") + 3);
        }
        int slash = s.indexOf('/');
        if (slash >= 0) {
            s = s.substring(0, slash);
        }
        String user = "";
        String pass = "";
        int at = s.lastIndexOf('@');
        if (at >= 0) {
            String creds = s.substring(0, at);
            s = s.substring(at + 1);
            int colon = creds.indexOf(':');
            if (colon >= 0) {
                user = creds.substring(0, colon);
                pass = creds.substring(colon + 1);
            } else {
                user = creds;
            }
        }
        int colon = s.lastIndexOf(':');
        if (colon <= 0 || colon >= s.length() - 1) {
            return false;
        }
        String host = s.substring(0, colon).trim();
        if (host.startsWith("[") && host.endsWith("]") && host.length() > 2) {
            host = host.substring(1, host.length() - 1).trim();
        }
        int port;
        try {
            port = Integer.parseInt(s.substring(colon + 1).trim());
        } catch (NumberFormatException e) {
            return false;
        }
        if (host.isEmpty() || port <= 0 || port > 65535) {
            return false;
        }
        NetflixSettings.setProxyType(type);
        NetflixSettings.setProxyHost(host);
        NetflixSettings.setProxyPort(port);
        NetflixSettings.setProxyUser(user);
        NetflixSettings.setProxyPass(pass);
        applyFromSettings();
        return true;
    }
}
