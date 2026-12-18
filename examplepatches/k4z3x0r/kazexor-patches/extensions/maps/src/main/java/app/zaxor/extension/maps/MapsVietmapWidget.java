/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidget.java
// Java / Android API 26+ / 100% Clean-Room KazeXor Non-Root AppWidgetHost Companion Bridge

package app.zaxor.extension.maps;

import android.app.Activity;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.RemoteViews;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 100% clean-room KazeXor non-root {@link AppWidgetHost} bridge for VIETMAP LIVE's public
 * home-screen widget ({@code VMAlertWidgetProvider}).
 *
 * <p>Relies exclusively on Android's documented {@link AppWidgetManager#ACTION_APPWIDGET_BIND}
 * user-consent flow (zero root, zero invasive permissions, zero third-party code reuse). Live
 * speed limits and upcoming camera warnings are published straight into {@link MapsLiveHud} and
 * {@link MapsSpeedCameraRadar}, respecting Master Pause and {@link MapsAppLock}.
 */
public final class MapsVietmapWidget extends AppWidgetHost {
    public static final ComponentName PROVIDER = new ComponentName(
            MapsVietnamAlerts.PKG_VIETMAP,
            "vn.vietmap.live.homewidget.VMAlertWidgetProvider");
    private static final String[] SUPPORTED_WIDGET_PACKAGES = new String[] {
            MapsVietnamAlerts.PKG_VIETMAP,
            "com.vietmap.live",
            "vn.vietmap.vietmaplive",
            "com.wyn.vietmap"
    };
    public static final int REQ_BIND_WIDGET = 0x564D;

    private static final int HOST_ID = 0x4B58564D; // "KXVM"
    private static final String PREF_STORAGE = "zaxor_maps_vietmap_widget";
    private static final String KEY_BOUND_ID = "vietmap_widget_id";
    private static final String LOG_TAG = "KazeXorMapsWidget";
    private static final long SNAPSHOT_TTL_MS = 15_000L;

    private static volatile MapsVietmapWidget sharedHost;
    private static final AtomicInteger PENDING_ID = new AtomicInteger(AppWidgetManager.INVALID_APPWIDGET_ID);

    private final Context appCtx;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable expiryGuard = () -> commitSnapshot(null);

    private AppWidgetHostView activeView;
    private MapsVietmapWidgetReader activeReader;
    private volatile MapsVietmapWidgetReader.Snapshot currentSnapshot;
    private boolean isListening;
    private boolean wantActive;

    private MapsVietmapWidget(Context context) {
        super(context, HOST_ID);
        this.appCtx = context.getApplicationContext();
    }

    public static synchronized MapsVietmapWidget get(Context context) {
        if (sharedHost == null && context != null) {
            sharedHost = new MapsVietmapWidget(context.getApplicationContext());
        }
        return sharedHost;
    }

    private static SharedPreferences storage(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREF_STORAGE, Context.MODE_PRIVATE);
    }

    public static int savedWidgetId(Context ctx) {
        if (ctx == null) return AppWidgetManager.INVALID_APPWIDGET_ID;
        try {
            return storage(ctx).getInt(KEY_BOUND_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        } catch (Throwable ignored) {
            return AppWidgetManager.INVALID_APPWIDGET_ID;
        }
    }

    private static boolean isSupportedWidgetPackage(String pkg) {
        if (pkg == null) return false;
        for (String p : SUPPORTED_WIDGET_PACKAGES) {
            if (p.equals(pkg)) return true;
        }
        return false;
    }

    /** Resolves the best installed VIETMAP LIVE / WYN AppWidget provider (Android 15–17 safe). */
    public static ComponentName resolveInstalledProvider(Context ctx) {
        if (ctx == null) return null;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            if (mgr == null) return null;
            ComponentName fallback = null;
            for (String pkg : SUPPORTED_WIDGET_PACKAGES) {
                List<AppWidgetProviderInfo> list = null;
                try {
                    list = mgr.getInstalledProvidersForPackage(pkg, null);
                } catch (Throwable ignored) {}
                if (list == null) continue;
                for (AppWidgetProviderInfo info : list) {
                    if (info == null || info.provider == null) continue;
                    if (PROVIDER.equals(info.provider)) return info.provider;
                    String cls = info.provider.getClassName().toLowerCase(java.util.Locale.ROOT);
                    if (cls.contains("alert") || cls.contains("speed") || cls.contains("hud")) {
                        return info.provider;
                    }
                    if (fallback == null) fallback = info.provider;
                }
            }
            if (fallback != null) return fallback;
            // Fallback scan across getInstalledProviders() for OEM ROMs (e.g. HONOR MagicOS / Android 17)
            // where getInstalledProvidersForPackage() filters out companion widgets.
            List<AppWidgetProviderInfo> all = mgr.getInstalledProviders();
            if (all != null) {
                for (AppWidgetProviderInfo info : all) {
                    if (info == null || info.provider == null) continue;
                    if (!isSupportedWidgetPackage(info.provider.getPackageName())) continue;
                    if (PROVIDER.equals(info.provider)) return info.provider;
                    if (fallback == null) fallback = info.provider;
                }
            }
            return fallback;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Returns true when VIETMAP LIVE / WYN is installed and publishes a companion alert widget. */
    public static boolean isWidgetAvailable(Context ctx) {
        return resolveInstalledProvider(ctx) != null;
    }

    /** Returns true when Android holds an active widget binding to VIETMAP LIVE / WYN for this process. */
    public static boolean isWidgetBound(Context ctx) {
        return resolveBinding(ctx, savedWidgetId(ctx)) != null;
    }

    private static AppWidgetProviderInfo resolveBinding(Context ctx, int widgetId) {
        if (ctx == null || widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return null;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            if (mgr == null) return null;
            AppWidgetProviderInfo info = mgr.getAppWidgetInfo(widgetId);
            return (info != null && info.provider != null
                    && (PROVIDER.equals(info.provider) || isSupportedWidgetPackage(info.provider.getPackageName())))
                    ? info : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Bundle defaultWidgetOptions() {
        Bundle b = new Bundle();
        b.putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN);
        b.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        b.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 250);
        b.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 185);
        b.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 185);
        return b;
    }

    /** Initiates Android's standard user-consent widget bind flow. */
    public static boolean requestWidgetBind(Activity activity) {
        if (activity == null || activity.isFinishing()) return false;
        ComponentName targetProvider = resolveInstalledProvider(activity);
        if (targetProvider == null) return false;
        if (!ZaxorMapsPrefs.vietMapAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) return false;
        try {
            MapsVietmapWidget host = get(activity);
            if (host == null) return false;
            int stale = PENDING_ID.getAndSet(AppWidgetManager.INVALID_APPWIDGET_ID);
            if (stale != AppWidgetManager.INVALID_APPWIDGET_ID) {
                host.releaseWidgetId(stale);
            }
            int allocated = host.allocateAppWidgetId();
            AppWidgetManager mgr = AppWidgetManager.getInstance(activity);
            Bundle opts = defaultWidgetOptions();
            if (mgr != null && mgr.bindAppWidgetIdIfAllowed(allocated, targetProvider, opts)) {
                return host.persistBinding(allocated);
            }
            PENDING_ID.set(allocated);
            Intent bindIntent = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, allocated)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, targetProvider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, opts);
            activity.startActivityForResult(bindIntent, REQ_BIND_WIDGET);
            return true;
        } catch (Throwable err) {
            Log.w(LOG_TAG, "requestWidgetBind skipped", err);
            return false;
        }
    }

    /** Handles Activity.onActivityResult for {@link #REQ_BIND_WIDGET}. */
    public static boolean handleBindResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (requestCode != REQ_BIND_WIDGET) return false;
        MapsVietmapWidget host = get(activity);
        int id = PENDING_ID.getAndSet(AppWidgetManager.INVALID_APPWIDGET_ID);
        if (data != null) {
            int extraId = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            if (extraId != AppWidgetManager.INVALID_APPWIDGET_ID) id = extraId;
        }
        if (host == null) return true;
        if (resultCode == Activity.RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            if (!host.persistBinding(id)) {
                host.releaseWidgetId(id);
            }
        } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            host.releaseWidgetId(id);
        }
        return true;
    }

    public static void unbindWidget(Context ctx) {
        MapsVietmapWidget host = get(ctx);
        if (host != null) {
            host.clearPersistedBinding();
        }
    }

    public static void onForegroundResume(Activity activity) {
        if (activity == null) return;
        MapsVietmapWidget host = get(activity);
        if (host == null) return;
        boolean run = ZaxorMapsPrefs.vietMapAlertsPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && !MapsAppLock.isLockedOrUnauthenticated(activity)
                && isWidgetBound(activity);
        host.toggleListening(run);
    }

    public static void onForegroundPause() {
        MapsVietmapWidget host = sharedHost;
        if (host != null) {
            host.toggleListening(false);
        }
    }

    public static MapsVietmapWidgetReader.Snapshot latestSnapshot() {
        if (!ZaxorMapsPrefs.vietMapAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) return null;
        MapsVietmapWidget host = sharedHost;
        if (host == null) return null;
        MapsVietmapWidgetReader.Snapshot snap = host.currentSnapshot;
        if (snap == null) return null;
        long ageMs = SystemClock.elapsedRealtime() - snap.updatedElapsedMs;
        return (ageMs >= 0L && ageMs <= SNAPSHOT_TTL_MS) ? snap : null;
    }

    /** Returns the latest posted road speed limit from VIETMAP LIVE, or -1 if unavailable/expired. */
    public static int latestSpeedLimitKmh() {
        MapsVietmapWidgetReader.Snapshot snap = latestSnapshot();
        return (snap != null && snap.speedLimitKmh > 0) ? snap.speedLimitKmh : -1;
    }

    public static String hudBadge() {
        MapsVietmapWidgetReader.Snapshot snap = latestSnapshot();
        return snap != null ? snap.formatHudBadge() : "";
    }

    public static boolean isOverspeedActive() {
        MapsVietmapWidgetReader.Snapshot snap = latestSnapshot();
        return snap != null && snap.overspeed;
    }

    private void toggleListening(final boolean enable) {
        uiHandler.post(() -> {
            wantActive = enable;
            if (enable) {
                beginHostListening();
            } else {
                endHostListening();
            }
        });
    }

    private boolean persistBinding(int widgetId) {
        if (resolveBinding(appCtx, widgetId) == null) return false;
        int oldId = savedWidgetId(appCtx);
        storage(appCtx).edit().putInt(KEY_BOUND_ID, widgetId).apply();
        if (oldId != widgetId && oldId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            releaseWidgetId(oldId);
        }
        ZaxorMapsPrefs.recordHit("vietmap_widget.bound");
        uiHandler.post(() -> {
            if (wantActive) beginHostListening();
        });
        return true;
    }

    private void clearPersistedBinding() {
        int oldId = savedWidgetId(appCtx);
        storage(appCtx).edit().remove(KEY_BOUND_ID).apply();
        releaseWidgetId(oldId);
        uiHandler.post(this::endHostListening);
    }

    private void releaseWidgetId(int widgetId) {
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return;
        try {
            deleteAppWidgetId(widgetId);
        } catch (Throwable ignored) {}
    }

    private void beginHostListening() {
        endHostListening();
        if (!wantActive) return;
        int id = savedWidgetId(appCtx);
        AppWidgetProviderInfo info = resolveBinding(appCtx, id);
        if (info == null) return;
        try {
            Resources pkgRes = appCtx.getPackageManager().getResourcesForApplication(MapsVietnamAlerts.PKG_VIETMAP);
            MapsVietmapWidgetReader reader = new MapsVietmapWidgetReader(pkgRes);
            if (!reader.hasRecognizedIds()) {
                return;
            }
            activeReader = reader;
            startListening();
            isListening = true;
            activeView = createView(appCtx, id, info);
            ZaxorMapsPrefs.recordHit("vietmap_widget.listening");
        } catch (PackageManager.NameNotFoundException | RuntimeException err) {
            Log.w(LOG_TAG, "Widget listener startup skipped", err);
            endHostListening();
        }
    }

    private void endHostListening() {
        activeView = null;
        activeReader = null;
        if (isListening) {
            isListening = false;
            try {
                stopListening();
            } catch (Throwable ignored) {}
        }
        try {
            clearViews();
        } catch (Throwable ignored) {}
        commitSnapshot(null);
    }

    @Override
    protected AppWidgetHostView onCreateView(Context context, int appWidgetId, AppWidgetProviderInfo appWidget) {
        final AppWidgetHostView view = new AppWidgetHostView(context) {
            @Override
            public void updateAppWidget(RemoteViews remoteViews) {
                super.updateAppWidget(remoteViews);
                if (activeView != this || activeReader == null) return;
                if (ZaxorMapsPrefs.isMasterPaused()) {
                    commitSnapshot(null);
                    return;
                }
                try {
                    MapsVietmapWidgetReader.Snapshot snap = (remoteViews == null)
                            ? null
                            : activeReader.read(this, SystemClock.elapsedRealtime());
                    if (snap != null) {
                        ZaxorMapsPrefs.recordHit("vietmap_widget.frame");
                    }
                    commitSnapshot(snap);
                } catch (Throwable ignored) {
                    commitSnapshot(null);
                }
            }
        };
        activeView = view;
        return view;
    }

    @Override
    protected void onProviderChanged(int appWidgetId, AppWidgetProviderInfo appWidget) {
        super.onProviderChanged(appWidgetId, appWidget);
        if (activeView != null && activeView.getAppWidgetId() == appWidgetId
                && resolveBinding(appCtx, appWidgetId) == null) {
            endHostListening();
        }
    }

    @Override
    public void onAppWidgetRemoved(int appWidgetId) {
        super.onAppWidgetRemoved(appWidgetId);
        if (savedWidgetId(appCtx) == appWidgetId) {
            storage(appCtx).edit().remove(KEY_BOUND_ID).apply();
            endHostListening();
        }
    }

    private void commitSnapshot(MapsVietmapWidgetReader.Snapshot snap) {
        uiHandler.removeCallbacks(expiryGuard);
        if (snap == null && currentSnapshot == null) return;
        currentSnapshot = snap;
        if (snap != null) {
            uiHandler.postDelayed(expiryGuard, SNAPSHOT_TTL_MS);
        }
        MapsLiveHud.refreshIfAttached();
    }
}
