/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/**
 * Expands https://maps.app.goo.gl/... short links directly via a single HTTPS redirect hop
 * so shared Google Maps links open cleanly on Ungoogled Maps and microG-RE builds without
 * requiring Google Play Services Firebase Dynamic Links.
 *
 * Security invariants:
 * - Strictly accepts HTTPS links on exact host "maps.app.goo.gl" with non-empty path.
 * - Disables automatic redirects (single hop only) and strictly validates the Location target
 *   via java.net.URI to ensure it points to HTTPS Google Maps (maps.google.<tld> or
 *   (www.)google.<tld>/maps...) with no embedded userinfo or non-standard port.
 * - Bounded timeouts, bounded retry window, in-flight deduplication with stale eviction,
 *   and Master Pause awareness.
 */
public final class MapsShortLinkExpander {
    private static final String TAG = "ZaxorShortLink";
    private static final String SHORT_LINK_HOST = "maps.app.goo.gl";
    private static final int TIMEOUT_MS = 6000;
    private static final long RETRY_UNTIL_MS = 15_000L;
    private static final long FIRST_RETRY_MS = 1000L;
    private static final long MAX_RETRY_MS = 4000L;
    static final long EXPANDING_MS = 60_000L;
    private static final Pattern GOOGLE_SUFFIX = Pattern.compile("[a-z]{2,3}(\\.[a-z]{2,3})?");

    private static final Map<String, InFlight> IN_FLIGHT = new HashMap<>();
    private static ExecutorService worker;
    private static Handler main;

    /** Implemented by Google Maps' intent processor via ShortLinkExpanderPatch. */
    public interface Target {
        void zaxorOpenMapsLink(Intent intent, Uri referrer, String mapsUrl);
    }

    private static final String EXTRA_SHORT_LINK_EXPANDED = "zaxor_short_link_expanded";

    private MapsShortLinkExpander() {}

    /**
     * Activity-lifecycle entry point for expanding incoming {@code https://maps.app.goo.gl/...}
     * VIEW intents off the main thread without relying on Firebase Dynamic Links.
     */
    public static boolean maybeExpandActivityIntent(final Activity activity) {
        if (activity == null) return false;
        return maybeExpandNewIntent(activity, activity.getIntent());
    }

    /**
     * Expands an incoming {@code onNewIntent} or launch {@code Intent} carrying a
     * {@code https://maps.app.goo.gl/...} short link off the main thread.
     */
    public static boolean maybeExpandNewIntent(final Activity activity, final Intent intent) {
        if (activity == null || intent == null || activity.isFinishing() || activity.isDestroyed()) return false;
        try {
            if (!ZaxorMapsPrefs.shortLinkExpandPatched() || ZaxorMapsPrefs.isMasterPaused()
                    || !ZaxorMapsPrefs.SHORT_LINK_EXPAND) {
                return false;
            }
            if (MapsAppLock.isLockedOrUnauthenticated(activity)) return false;
            if (intent.getBooleanExtra(EXTRA_SHORT_LINK_EXPANDED, false)) return false;
            String action = intent.getAction();
            if (!Intent.ACTION_VIEW.equals(action) && !"android.nfc.action.NDEF_DISCOVERED".equals(action)) {
                return false;
            }
            final String link = intent.getDataString();
            if (!isShortLinkUrl(link)) return false;
            final InFlight entry = startExpanding(IN_FLIGHT, link, SystemClock.elapsedRealtime());
            if (entry == null) return true;
            intent.putExtra(EXTRA_SHORT_LINK_EXPANDED, true);
            final String pkg = activity.getPackageName();
            final java.lang.ref.WeakReference<Activity> actRef = new java.lang.ref.WeakReference<>(activity);
            worker().execute(() -> {
                entry.since = SystemClock.elapsedRealtime();
                String expanded = null;
                try {
                    expanded = resolveRedirect(link);
                } catch (Throwable ignored) {}
                final String resolved = expanded;
                mainHandler().post(() -> {
                    finishExpanding(IN_FLIGHT, link, entry);
                    if (resolved == null) return;
                    Activity targetAct = actRef.get();
                    if (targetAct == null || targetAct.isFinishing() || targetAct.isDestroyed()) return;
                    try {
                        Intent out = new Intent(Intent.ACTION_VIEW, Uri.parse(resolved));
                        out.setPackage(pkg);
                        out.putExtra(EXTRA_SHORT_LINK_EXPANDED, true);
                        out.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        ZaxorMapsPrefs.recordHit("short_link.expanded");
                        targetAct.startActivity(out);
                    } catch (Throwable err) {
                        Log.w(TAG, "Failed to re-dispatch expanded short link", err);
                    }
                });
            });
            return true;
        } catch (Throwable err) {
            Log.w(TAG, "Activity short link expand skipped", err);
            return false;
        }
    }

    /**
     * Hook invoked just before Google Maps calls FirebaseDynamicLinks.getDynamicLink(Intent).
     * Returns true when this expander handles the short link (Maps skips Dynamic Links);
     * returns false to fall through to Maps' stock path.
     */
    public static boolean expand(Object processor, Intent intent, Uri referrer) {
        try {
            if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.SHORT_LINK_EXPAND) return false;
            if (!(processor instanceof Target) || intent == null) return false;
            String action = intent.getAction();
            if (!Intent.ACTION_VIEW.equals(action) && !"android.nfc.action.NDEF_DISCOVERED".equals(action)) {
                return false;
            }
            Uri data = intent.getData();
            String link = intent.getDataString();
            if (data == null || link == null || !isShortLinkUrl(link)) return false;

            InFlight entry = startExpanding(IN_FLIGHT, link, SystemClock.elapsedRealtime());
            if (entry == null) {
                return true;
            }
            final Target target = (Target) processor;
            final Intent safeIntent = new Intent(intent);
            try {
                worker().execute(() -> {
                    entry.since = SystemClock.elapsedRealtime();
                    String expanded = null;
                    try {
                        expanded = resolveRedirect(link);
                    } catch (Throwable ignored) {}
                    final String resolved = expanded;
                    if (!mainHandler().post(() -> deliver(target, safeIntent, referrer, link, entry, resolved))) {
                        finishExpanding(IN_FLIGHT, link, entry);
                    }
                });
                return true;
            } catch (Throwable err) {
                finishExpanding(IN_FLIGHT, link, entry);
                Log.w(TAG, "Worker rejected short link expansion", err);
                return false;
            }
        } catch (Throwable err) {
            Log.w(TAG, "Falling back to Dynamic Links", err);
            return false;
        }
    }

    private static void deliver(Target target, Intent intent, Uri referrer, String link,
                                InFlight entry, String expandedUrl) {
        finishExpanding(IN_FLIGHT, link, entry);
        if (expandedUrl == null) {
            showFailureToast();
            return;
        }
        try {
            ZaxorMapsPrefs.recordHit("short_link.expanded");
            target.zaxorOpenMapsLink(intent, referrer, expandedUrl);
        } catch (Throwable err) {
            Log.w(TAG, "Maps failed to open expanded link", err);
            showFailureToast();
        }
    }

    static final class InFlight {
        volatile long since;
        InFlight(long since) { this.since = since; }
    }

    static InFlight startExpanding(Map<String, InFlight> map, String link, long nowMs) {
        synchronized (map) {
            InFlight cur = map.get(link);
            if (cur != null && nowMs - cur.since >= 0 && nowMs - cur.since < EXPANDING_MS) {
                return null;
            }
            // Opportunistically prune stale entries to keep map bounded
            if (map.size() >= 32) {
                java.util.Iterator<Map.Entry<String, InFlight>> it = map.entrySet().iterator();
                while (it.hasNext()) {
                    long age = nowMs - it.next().getValue().since;
                    if (age < 0 || age >= EXPANDING_MS) it.remove();
                }
            }
            InFlight entry = new InFlight(nowMs);
            map.put(link, entry);
            return entry;
        }
    }

    static void finishExpanding(Map<String, InFlight> map, String link, InFlight entry) {
        synchronized (map) {
            if (map.get(link) == entry) map.remove(link);
        }
    }

    /** Pure-Java strict check for https://maps.app.goo.gl/<non-empty-path>. */
    static boolean isShortLinkUrl(String raw) {
        if (raw == null || raw.length() > 2048) return false;
        try {
            URI uri = URI.create(raw.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
            if (uri.getRawUserInfo() != null) return false;
            int port = uri.getPort();
            if (port != -1 && port != 443) return false;
            String host = uri.getHost();
            if (host == null || !SHORT_LINK_HOST.equalsIgnoreCase(host)) return false;
            String path = uri.getPath();
            return path != null && path.length() > 1 && path.startsWith("/");
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    /** Pure-Java strict check for HTTPS Google Maps destination URLs. */
    static boolean isMapsTargetUrl(String raw) {
        if (raw == null || raw.length() > 4096) return false;
        try {
            URI uri = URI.create(raw.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
            if (uri.getRawUserInfo() != null) return false;
            int port = uri.getPort();
            if (port != -1 && port != 443) return false;
            String host = uri.getHost();
            if (host == null) return false;
            host = host.toLowerCase(Locale.ROOT);
            if (host.startsWith("maps.google.")) {
                return GOOGLE_SUFFIX.matcher(host.substring("maps.google.".length())).matches();
            }
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }
            if (!host.startsWith("google.")) return false;
            if (!GOOGLE_SUFFIX.matcher(host.substring("google.".length())).matches()) return false;
            String path = uri.getPath();
            return path != null && (path.equals("/maps") || path.startsWith("/maps/"));
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    /** Follows a single HTTPS redirect hop without cookies/credentials, retrying transient errors. */
    private static String resolveRedirect(String link) {
        long start = SystemClock.elapsedRealtime();
        long delay = FIRST_RETRY_MS;
        while (true) {
            HttpURLConnection conn = null;
            boolean retry = false;
            try {
                conn = (HttpURLConnection) new URL(link).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setUseCaches(false);
                conn.setConnectTimeout(TIMEOUT_MS);
                conn.setReadTimeout(TIMEOUT_MS);
                conn.setRequestMethod("GET");
                int code = conn.getResponseCode();
                String location = conn.getHeaderField("Location");
                if (code >= 300 && code < 400 && location != null) {
                    return isMapsTargetUrl(location) ? location.trim() : null;
                }
                retry = (code == 404 || code == 408 || code == 429 || code >= 500);
            } catch (Exception ignored) {
                retry = true;
            } finally {
                if (conn != null) conn.disconnect();
            }
            long elapsed = SystemClock.elapsedRealtime() - start;
            if (!retry || elapsed + delay > RETRY_UNTIL_MS) {
                return null;
            }
            SystemClock.sleep(delay);
            delay = Math.min(delay * 2L, MAX_RETRY_MS);
        }
    }

    private static void showFailureToast() {
        try {
            Context ctx = ZaxorMapsPrefs.getAppContext();
            if (ctx == null) return;
            String msg = MapsI18n.t(ctx,
                    "Không thể mở liên kết rút gọn maps.app.goo.gl",
                    "Couldn't expand maps.app.goo.gl short link");
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
    }

    private static synchronized ExecutorService worker() {
        if (worker == null) {
            worker = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "ZaxorShortLink");
                t.setDaemon(true);
                return t;
            });
        }
        return worker;
    }

    private static synchronized Handler mainHandler() {
        if (main == null) main = new Handler(Looper.getMainLooper());
        return main;
    }
}
