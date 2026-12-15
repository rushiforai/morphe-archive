package app.ayufa.extension.twitch;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * VideoAdBlockForTwitch-style playlist proxy with /health monitoring and automatic fallback.
 *
 * Redirects live master playlist requests:
 *   https://usher.ttvnw.net/api/(v2/)channel/hls/<channel>.m3u8?...
 * to:
 *   <server>/master/<channel>.m3u8
 *
 * Only the lowercase channel name is sent; the user's signed playback token is never forwarded.
 * When auto-fallback is enabled and /health is unreachable or non-200 (e.g. 503 when Turbo ends),
 * requests pass through to Twitch unchanged so playback never breaks.
 */
@SuppressWarnings("unused")
public final class TwitchTurboProxy {
    public static final int STATUS_UNKNOWN = 0;
    public static final int STATUS_CHECKING = 1;
    public static final int STATUS_ACTIVE = 2;
    public static final int STATUS_UNHEALTHY = 3; // HTTP 503 or non-200
    public static final int STATUS_UNREACHABLE = 4; // Network/timeout error

    private static final String USHER_HOST = "usher.ttvnw.net";
    private static final Pattern LIVE_CHANNEL = Pattern.compile(
            "/api/(?:v2/)?channel/hls/([A-Za-z0-9_]+)\\.m3u8");
    private static final Pattern SERVER_URL_PATTERN = Pattern.compile(
            "^(https://[a-zA-Z0-9.-]+(:\\d{1,5})?|http://[a-zA-Z0-9.-]+(:\\d{1,5})?)$");

    private static final long HEALTH_INTERVAL_MS = 30_000L;
    private static final int HEALTH_TIMEOUT_MS = 3_000;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor();
    private static final AtomicBoolean SCHEDULED = new AtomicBoolean(false);
    private static final AtomicBoolean CHECK_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicInteger REDIRECTED_COUNT = new AtomicInteger(0);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile int healthStatus = STATUS_UNKNOWN;
    private static volatile int lastHttpCode = 0;
    private static volatile long lastLatencyMs = -1L;
    private static volatile long lastCheckTimeMs = 0L;
    private static volatile String lastCheckedServer = "";

    private TwitchTurboProxy() {
    }

    public interface HealthCallback {
        void onResult(int status, int httpCode, long latencyMs);
    }

    public static void scheduleBackgroundCheck() {
        if (SCHEDULED.compareAndSet(false, true)) {
            SCHEDULER.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    if (TwitchSettings.isProxyEnabled()) {
                        performHealthCheck(TwitchSettings.getServerUrl(), null);
                    }
                }
            }, 0L, 30L, TimeUnit.SECONDS);
        }
    }

    public static void maybeRefreshHealth() {
        if (!TwitchSettings.isProxyEnabled()) return;
        String server = TwitchSettings.getServerUrl();
        long now = System.currentTimeMillis();
        if (!server.equals(lastCheckedServer) || (now - lastCheckTimeMs) >= HEALTH_INTERVAL_MS) {
            checkHealthAsync(null);
        }
    }

    public static void resetHealth() {
        healthStatus = STATUS_UNKNOWN;
        lastHttpCode = 0;
        lastLatencyMs = -1L;
        lastCheckTimeMs = 0L;
        lastCheckedServer = "";
    }

    public static void checkHealthAsync(final HealthCallback callback) {
        final String server = TwitchSettings.getServerUrl();
        healthStatus = STATUS_CHECKING;
        IO_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                performHealthCheck(server, callback);
            }
        });
    }

    private static void performHealthCheck(String server, final HealthCallback callback) {
        if (!isValidServerUrl(server)) {
            healthStatus = STATUS_UNREACHABLE;
            lastHttpCode = 0;
            lastLatencyMs = -1L;
            lastCheckTimeMs = System.currentTimeMillis();
            lastCheckedServer = server;
            notifyCallback(callback, healthStatus, lastHttpCode, lastLatencyMs);
            return;
        }
        if (!CHECK_IN_FLIGHT.compareAndSet(false, true)) {
            if (callback != null) {
                notifyCallback(callback, healthStatus, lastHttpCode, lastLatencyMs);
            }
            return;
        }
        HttpURLConnection conn = null;
        long start = System.currentTimeMillis();
        int status = STATUS_UNREACHABLE;
        int code = 0;
        long latency = -1L;
        try {
            URL url = new URL(server + "/health");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(HEALTH_TIMEOUT_MS);
            conn.setReadTimeout(HEALTH_TIMEOUT_MS);
            conn.setUseCaches(false);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Cache-Control", "no-store");
            code = conn.getResponseCode();
            latency = Math.max(1L, System.currentTimeMillis() - start);
            if (code >= 200 && code < 300) {
                status = STATUS_ACTIVE;
            } else {
                status = STATUS_UNHEALTHY;
            }
        } catch (Throwable t) {
            status = STATUS_UNREACHABLE;
            code = 0;
            latency = -1L;
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
            healthStatus = status;
            lastHttpCode = code;
            lastLatencyMs = latency;
            lastCheckTimeMs = System.currentTimeMillis();
            lastCheckedServer = server;
            CHECK_IN_FLIGHT.set(false);
        }
        notifyCallback(callback, status, code, latency);
    }

    private static void notifyCallback(final HealthCallback callback, final int status, final int code, final long latency) {
        if (callback == null) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    callback.onResult(status, code, latency);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static int getHealthStatus() {
        return healthStatus;
    }

    public static int getLastHttpCode() {
        return lastHttpCode;
    }

    public static long getLastLatencyMs() {
        return lastLatencyMs;
    }

    public static int getRedirectedCount() {
        return REDIRECTED_COUNT.get();
    }

    public static boolean isValidServerUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String trimmed = TwitchSettings.normalizeServer(url);
        if (!SERVER_URL_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        try {
            URI uri = new URI(trimmed);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return false;
            if ("https".equalsIgnoreCase(scheme)) return true;
            if ("http".equalsIgnoreCase(scheme)) {
                // Plain http:// is allowed only for localhost/127.0.0.1 or the host patched with cleartext permission.
                if ("127.0.0.1".equals(host) || "localhost".equalsIgnoreCase(host)) return true;
                String patched = TwitchSettings.normalizeServer(TwitchSettings.patchedServerUrl());
                if (!patched.isEmpty()) {
                    String patchedHost = new URI(patched).getHost();
                    return patchedHost != null && patchedHost.equalsIgnoreCase(host);
                }
                return false;
            }
            return false;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /**
     * Injection point: native live playlist URL (Uri).
     */
    public static Uri proxyPlaylist(Uri uri) {
        if (uri == null) return null;
        String original = uri.toString();
        String rewritten = proxyPlaylistUrl(original);
        if (rewritten == null || rewritten.equals(original)) {
            return uri;
        }
        return Uri.parse(rewritten);
    }

    /**
     * Injection point: React Native player stream URL and preloader URL.
     */
    public static String proxyPlaylistUrl(String url) {
        if (url == null || !url.contains(USHER_HOST)) return url;
        if (!TwitchSettings.isProxyEnabled()) return url;

        String server = TwitchSettings.getServerUrl();
        if (!isValidServerUrl(server)) return url;

        // Trigger async health refresh if stale.
        maybeRefreshHealth();

        // Auto-fallback: if server is known to be unhealthy or unreachable, step aside so Twitch plays normally.
        if (TwitchSettings.isAutoFallbackEnabled()) {
            int status = healthStatus;
            if (server.equals(lastCheckedServer)
                    && (status == STATUS_UNHEALTHY || status == STATUS_UNREACHABLE)) {
                return url;
            }
        }

        try {
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return url;
            if (!USHER_HOST.equalsIgnoreCase(uri.getHost())) return url;

            String path = uri.getEncodedPath();
            if (path == null) return url;
            Matcher matcher = LIVE_CHANNEL.matcher(path);
            if (!matcher.matches()) return url;

            String channel = matcher.group(1).toLowerCase(Locale.ROOT);
            REDIRECTED_COUNT.incrementAndGet();
            return server + "/master/" + channel + ".m3u8";
        } catch (Throwable ignored) {
            return url;
        }
    }
}
