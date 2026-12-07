package app.zaxor.extension.maps;

import android.content.ContentProviderClient;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Appends EV battery SoC and remaining range from byd-open-remote's read-only ContentProvider
 * to the navigation card status line (e.g. "12 min · 5.2 km · 78% (320 km)").
 * 100% non-root, silent no-op when byd-open-remote is absent or disabled.
 *
 * Security & UI-thread safety:
 * - Verifies provider owner package equals "com.bydopenremote.app" before querying.
 * - Executes IPC asynchronously on a background thread using acquireUnstableContentProviderClient
 *   so TurnCardStatus.<init> never blocks the UI thread and a provider crash cannot kill Maps.
 * - Clamps/validates finite SoC (0..100%) and range (1..2000 km).
 */
public final class MapsBydVehicle {
    private static final String AUTHORITY = "com.bydopenremote.app.vehicle";
    private static final String EXPECTED_PACKAGE = "com.bydopenremote.app";
    private static final Uri VEHICLE_URI = Uri.parse("content://" + AUTHORITY + "/status");
    private static final long CACHE_TTL_MS = 15_000L;

    private static volatile String cachedSuffix = "";
    private static volatile long lastReadMs = 0L;
    private static final AtomicBoolean FETCHING = new AtomicBoolean(false);

    private MapsBydVehicle() {}

    public static String decorate(String originalStatus) {
        if (originalStatus == null || originalStatus.isEmpty()) return originalStatus;
        if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BYD_BATTERY_CARD) {
            return originalStatus;
        }
        maybeRefreshAsync();
        String suffix = cachedSuffix;
        if (suffix.isEmpty() || originalStatus.contains(suffix)) {
            return originalStatus;
        }
        ZaxorMapsPrefs.recordHit("byd.decorated");
        return originalStatus + " \u00B7 " + suffix;
    }

    private static void maybeRefreshAsync() {
        long now = System.currentTimeMillis();
        if ((now - lastReadMs) < CACHE_TTL_MS) return;
        final Context ctx = ZaxorMapsPrefs.getAppContext();
        if (ctx == null) return;
        if (!FETCHING.compareAndSet(false, true)) return;
        lastReadMs = now;
        Thread t = new Thread(() -> {
            try {
                if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BYD_BATTERY_CARD) {
                    cachedSuffix = "";
                    return;
                }
                PackageManager pm = ctx.getPackageManager();
                ProviderInfo pi = pm != null ? pm.resolveContentProvider(AUTHORITY, 0) : null;
                if (pi == null || !EXPECTED_PACKAGE.equals(pi.packageName)) {
                    cachedSuffix = "";
                    return;
                }
                ContentProviderClient client = ctx.getContentResolver().acquireUnstableContentProviderClient(VEHICLE_URI);
                if (client == null) {
                    cachedSuffix = "";
                    return;
                }
                try (Cursor c = client.query(VEHICLE_URI, null, null, null, null)) {
                    if (c != null && c.moveToFirst()) {
                        int socIdx = c.getColumnIndex("battery_percent");
                        int rangeIdx = c.getColumnIndex("range_km");
                        Float soc = (socIdx >= 0 && !c.isNull(socIdx)) ? c.getFloat(socIdx) : null;
                        Float range = (rangeIdx >= 0 && !c.isNull(rangeIdx)) ? c.getFloat(rangeIdx) : null;
                        cachedSuffix = formatTelemetry(soc, range);
                        return;
                    }
                } finally {
                    try { client.close(); } catch (Throwable ignored) {}
                }
                cachedSuffix = "";
            } catch (Throwable ignored) {
                cachedSuffix = "";
            } finally {
                FETCHING.set(false);
            }
        }, "zaxor-byd-poll");
        t.setDaemon(true);
        t.start();
    }

    static String formatTelemetry(Float soc, Float rangeKm) {
        StringBuilder sb = new StringBuilder();
        if (soc != null && Float.isFinite(soc) && soc >= 0f && soc <= 100f) {
            sb.append(Math.round(soc)).append('%');
        }
        if (rangeKm != null && Float.isFinite(rangeKm) && rangeKm >= 1f && rangeKm <= 2000f) {
            int km = Math.round(rangeKm);
            if (km > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append('(').append(km).append(" km)");
            }
        }
        return sb.toString();
    }
}
