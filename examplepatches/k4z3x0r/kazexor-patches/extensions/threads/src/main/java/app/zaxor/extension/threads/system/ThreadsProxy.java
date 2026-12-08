/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.content.Context;
import android.os.SystemClock;
import android.widget.Toast;

import java.io.IOException;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * App-scoped HTTP/HTTPS proxy configuration for Threads X0R.
 *
 * <p>Meta's native Tigon stack ({@code TigonMNSServiceHolder}, {@code TigonServiceLayer}, and
 * {@code TigonHttpClientServiceHolder}) reads {@code http.proxyHost}/{@code http.proxyPort} on
 * startup, while Java/OkHttp/MediaConnection honor {@link ProxySelector#getDefault()}.
 *
 * <p>Safety invariants:
 * <ul>
 *   <li>When disabled by default, never wipes Android's pre-existing system Wi-Fi proxy properties
 *       or any host {@link Authenticator}.</li>
 *   <li>Snapshots original system proxy properties and {@link ProxySelector} on first activation and
 *       restores them verbatim when turned off.</li>
 *   <li>Pins {@link Authenticator} credentials strictly to {@code RequestorType.PROXY} + exact
 *       configured host and port, returns a cloned {@code char[]}, and zeroes credentials on clear.</li>
 * </ul>
 */
public final class ThreadsProxy {
    public static final String TYPE_HTTP = "http";
    public static final String TYPE_SOCKS5 = "socks5";
    private static final int TEST_TIMEOUT_MS = 4000;

    private static final Object LOCK = new Object();
    private static volatile boolean appliedByUs;
    private static volatile boolean authenticatorOwned;
    private static boolean snapshotTaken;
    private static String origHttpHost;
    private static String origHttpPort;
    private static String origHttpsHost;
    private static String origHttpsPort;
    private static String origSocksHost;
    private static String origSocksPort;
    private static ProxySelector origSelector;
    private static char[] activePasswordChars;

    private ThreadsProxy() {
    }

    public static void applyFromSettings() {
        try {
            if (!SettingsStatus.perAppProxy() || !Utils.settingsReady()) return;
            HookStatus.invoked(FamilyNames.PER_APP_PROXY);
            applySettingsInternal();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.PER_APP_PROXY, "proxy apply", t);
        }
    }

    private static void applySettingsInternal() {
        synchronized (LOCK) {
                if (!Settings.PER_APP_PROXY.get()) {
                    if (appliedByUs) restoreOriginalsLocked();
                    return;
                }
                String host = sanitizeHost(ThreadsX0rSettings.PROXY_HOST.get());
                int port = parsePort(ThreadsX0rSettings.PROXY_PORT.get());
                if (host == null || port <= 0) {
                    if (appliedByUs) restoreOriginalsLocked();
                    return;
                }
                snapshotOriginalsIfNeededLocked();

                String propHost = stripBrackets(host);
                String portStr = String.valueOf(port);
                boolean socks5 = TYPE_SOCKS5.equalsIgnoreCase(ThreadsX0rSettings.PROXY_TYPE.get());
                if (socks5) {
                    restoreProp("http.proxyHost", origHttpHost);
                    restoreProp("http.proxyPort", origHttpPort);
                    restoreProp("https.proxyHost", origHttpsHost);
                    restoreProp("https.proxyPort", origHttpsPort);
                    System.setProperty("socksProxyHost", propHost);
                    System.setProperty("socksProxyPort", portStr);
                } else {
                    restoreProp("socksProxyHost", origSocksHost);
                    restoreProp("socksProxyPort", origSocksPort);
                    System.setProperty("http.proxyHost", propHost);
                    System.setProperty("http.proxyPort", portStr);
                    System.setProperty("https.proxyHost", propHost);
                    System.setProperty("https.proxyPort", portStr);
                }

                final Proxy configuredProxy = new Proxy(
                        socks5 ? Proxy.Type.SOCKS : Proxy.Type.HTTP,
                        InetSocketAddress.createUnresolved(propHost, port));
                ProxySelector.setDefault(new ProxySelector() {
                    @Override
                    public List<Proxy> select(URI uri) {
                        if (uri == null) return Collections.singletonList(Proxy.NO_PROXY);
                        String uriHost = uri.getHost();
                        if (uriHost != null) {
                            String h = stripBrackets(uriHost.trim()).toLowerCase(Locale.ROOT);
                            if ("localhost".equals(h) || "127.0.0.1".equals(h) || "::1".equals(h)) {
                                return Collections.singletonList(Proxy.NO_PROXY);
                            }
                        }
                        String scheme = uri.getScheme();
                        if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)
                                || "socket".equalsIgnoreCase(scheme)) {
                            return Collections.singletonList(configuredProxy);
                        }
                        return Collections.singletonList(Proxy.NO_PROXY);
                    }

                    @Override
                    public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                        // Fail cleanly without leaking credentials or mutating global state.
                    }
                });

                clearActivePasswordLocked();
                String user = sanitizeUsername(ThreadsX0rSettings.PROXY_USER.get());
                String pass = sanitizePassword(ThreadsX0rSettings.PROXY_PASS.get());
                if (user != null && !user.isEmpty()) {
                    final String pinnedHost = propHost;
                    final int pinnedPort = port;
                    final char[] pwdCopy = pass == null ? new char[0] : pass.toCharArray();
                    activePasswordChars = pwdCopy;
                    Authenticator.setDefault(new Authenticator() {
                        @Override
                        protected PasswordAuthentication getPasswordAuthentication() {
                            if (getRequestorType() != RequestorType.PROXY) return null;
                            if (getRequestingPort() != pinnedPort) return null;
                            String reqHost = getRequestingHost();
                            if (reqHost == null && getRequestingSite() != null) {
                                reqHost = getRequestingSite().getHostAddress();
                            }
                            if (reqHost == null) return null;
                            if (!pinnedHost.equalsIgnoreCase(stripBrackets(reqHost.trim()))) return null;
                            synchronized (LOCK) {
                                if (activePasswordChars != pwdCopy) return null;
                                return new PasswordAuthentication(user, pwdCopy.clone());
                            }
                        }
                    });
                    authenticatorOwned = true;
                } else if (authenticatorOwned) {
                    Authenticator.setDefault(null);
                    authenticatorOwned = false;
                }

                appliedByUs = true;
                HookStatus.counted(FamilyNames.PER_APP_PROXY, "proxy configured");
        }
    }

    private static void snapshotOriginalsIfNeededLocked() {
        if (snapshotTaken) return;
        origHttpHost = System.getProperty("http.proxyHost");
        origHttpPort = System.getProperty("http.proxyPort");
        origHttpsHost = System.getProperty("https.proxyHost");
        origHttpsPort = System.getProperty("https.proxyPort");
        origSocksHost = System.getProperty("socksProxyHost");
        origSocksPort = System.getProperty("socksProxyPort");
        origSelector = ProxySelector.getDefault();
        snapshotTaken = true;
    }

    private static void restoreOriginalsLocked() {
        restoreProp("http.proxyHost", origHttpHost);
        restoreProp("http.proxyPort", origHttpPort);
        restoreProp("https.proxyHost", origHttpsHost);
        restoreProp("https.proxyPort", origHttpsPort);
        restoreProp("socksProxyHost", origSocksHost);
        restoreProp("socksProxyPort", origSocksPort);
        if (snapshotTaken) {
            ProxySelector.setDefault(origSelector);
        }
        clearActivePasswordLocked();
        if (authenticatorOwned) {
            Authenticator.setDefault(null);
            authenticatorOwned = false;
        }
        appliedByUs = false;
    }

    private static void restoreProp(String key, String original) {
        if (original == null) System.clearProperty(key);
        else System.setProperty(key, original);
    }

    private static void clearActivePasswordLocked() {
        if (activePasswordChars != null) {
            Arrays.fill(activePasswordChars, '\0');
            activePasswordChars = null;
        }
    }

    /**
     * Validates a proxy host strictly as an RFC 1123 hostname, IPv4 literal, or IPv6 literal.
     * Rejects schemes, paths, ports, credentials, whitespace, and control characters.
     */
    public static String sanitizeHost(String raw) {
        if (raw == null) return null;
        String h = raw.trim();
        if (h.isEmpty() || h.length() > 253) return null;
        for (int i = 0; i < h.length(); i++) {
            char c = h.charAt(i);
            if (c <= 0x20 || c >= 0x7F) return null;
            if (c == '/' || c == '\\' || c == '@' || c == '?' || c == '#' || c == ';') return null;
        }
        // Bracketed or bare IPv6 literal
        if (h.startsWith("[") || h.indexOf(':') >= 0) {
            String inner = stripBrackets(h);
            if (isValidIpv6(inner)) return inner;
            return null;
        }
        if (isValidIpv4(h)) return h;
        if (isValidHostname(h)) return h.toLowerCase(Locale.ROOT);
        return null;
    }

    public static String sanitizeUsername(String raw) {
        if (raw == null) return null;
        if (raw.isEmpty()) return "";
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == ':' || c == '\r' || c == '\n' || c == '\0') return null;
        }
        return raw;
    }

    public static String sanitizePassword(String raw) {
        if (raw == null) return null;
        if (raw.isEmpty()) return "";
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\r' || c == '\n' || c == '\0') return null;
        }
        return raw;
    }

    public static int parsePort(String raw) {
        if (raw == null || raw.trim().isEmpty()) return -1;
        try {
            int p = Integer.parseInt(raw.trim());
            return (p >= 1 && p <= 65535) ? p : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    /** Redacted display string safe for UI summary (never includes password or username). */
    public static String safeEndpointSummary() {
        String host = sanitizeHost(ThreadsX0rSettings.PROXY_HOST.savedValue());
        int port = parsePort(ThreadsX0rSettings.PROXY_PORT.savedValue());
        if (host == null || port <= 0) return "";
        String user = ThreadsX0rSettings.PROXY_USER.savedValue();
        String proto = TYPE_SOCKS5.equalsIgnoreCase(ThreadsX0rSettings.PROXY_TYPE.savedValue()) ? "SOCKS5 " : "HTTP ";
        String displayHost = host.indexOf(':') >= 0 ? "[" + host + "]" : host;
        return proto + displayHost + ":" + port + (user != null && !user.isEmpty() ? " (auth)" : "");
    }

    /**
     * Runs a non-blocking TCP reachability probe against the configured proxy endpoint on a
     * background thread and reports RTT (ms) or error via Toast. Never logs or transmits credentials.
     */
    public static void testConnectionAsync(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        String host = sanitizeHost(ThreadsX0rSettings.PROXY_HOST.savedValue());
        int port = parsePort(ThreadsX0rSettings.PROXY_PORT.savedValue());
        if (host == null || port <= 0) {
            Toast.makeText(app, L10n.t(app, "Enter a valid Proxy host and port first."), Toast.LENGTH_SHORT).show();
            return;
        }
        String endpoint = stripBrackets(host);
        Toast.makeText(app, L10n.t(app, "Testing proxy connection..."), Toast.LENGTH_SHORT).show();
        Utils.runOnBackgroundThread(() -> {
            long startMs = SystemClock.elapsedRealtime();
            String msg;
            try (Socket socket = new Socket(Proxy.NO_PROXY)) {
                socket.connect(new InetSocketAddress(endpoint, port), TEST_TIMEOUT_MS);
                long rtt = Math.max(1L, SystemClock.elapsedRealtime() - startMs);
                msg = L10n.f(app, "Proxy reachable (%1$d ms).", rtt);
            } catch (Throwable t) {
                String reason = t.getClass().getSimpleName();
                msg = L10n.f(app, "Proxy unreachable (%1$s).", reason);
            }
            String finalMsg = msg;
            Utils.runOnMainThread(() -> Toast.makeText(app, finalMsg, Toast.LENGTH_LONG).show());
        });
    }

    static boolean isAppliedByUsForTests() {
        return appliedByUs;
    }

    static void resetForTests() {
        synchronized (LOCK) {
            if (appliedByUs) restoreOriginalsLocked();
            snapshotTaken = false;
            origHttpHost = null;
            origHttpPort = null;
            origHttpsHost = null;
            origHttpsPort = null;
            origSocksHost = null;
            origSocksPort = null;
            origSelector = null;
        }
    }

    private static String stripBrackets(String host) {
        if (host != null && host.startsWith("[") && host.endsWith("]") && host.length() > 2) {
            return host.substring(1, host.length() - 1);
        }
        return host;
    }

    private static boolean isValidIpv4(String s) {
        String[] parts = s.split("\\.", -1);
        if (parts.length != 4) return false;
        for (String p : parts) {
            if (p.isEmpty() || p.length() > 3) return false;
            if (p.length() > 1 && p.charAt(0) == '0') return false;
            int val = 0;
            for (int i = 0; i < p.length(); i++) {
                char c = p.charAt(i);
                if (c < '0' || c > '9') return false;
                val = val * 10 + (c - '0');
            }
            if (val > 255) return false;
        }
        return true;
    }

    private static boolean isValidIpv6(String s) {
        if (s == null || s.length() < 2 || s.length() > 45 || s.indexOf(':') < 0) return false;
        int colons = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')
                    || (c >= 'A' && c <= 'F') || c == ':' || c == '.';
            if (!ok) return false;
            if (c == ':') colons++;
        }
        return colons >= 2 && colons <= 7;
    }

    private static boolean isValidHostname(String s) {
        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".")) return false;
        String[] labels = lower.split("\\.", -1);
        if (labels.length == 0) return false;
        // Single-label allowed only for localhost / local hostnames; multi-label must follow RFC 1123.
        for (String label : labels) {
            if (label.isEmpty() || label.length() > 63) return false;
            if (label.charAt(0) == '-' || label.charAt(label.length() - 1) == '-') return false;
            for (int i = 0; i < label.length(); i++) {
                char c = label.charAt(i);
                boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-';
                if (!ok) return false;
            }
        }
        // Final label must contain at least one letter (prevents malformed numeric IPv4 like 1.2.3).
        String last = labels[labels.length - 1];
        for (int i = 0; i < last.length(); i++) {
            char c = last.charAt(i);
            if (c >= 'a' && c <= 'z') return true;
        }
        return false;
    }
}
