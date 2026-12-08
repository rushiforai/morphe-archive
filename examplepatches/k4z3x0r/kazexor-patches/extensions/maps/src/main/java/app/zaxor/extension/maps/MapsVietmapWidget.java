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
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.RemoteViews;
import java.util.List;

/**
 * 100% Non-Root AppWidgetHost reader for stock VIETMAP LIVE's VMAlertWidgetProvider
 * (adapted from ShindouAris/morphe-patches GPL-3.0 commit c1c222e, 2026-12-07).
 *
 * Uses Android's standard ACTION_APPWIDGET_BIND user consent flow (zero root, zero VietMap
 * patching, zero QUERY_ALL_PACKAGES) and feeds live speed limits & upcoming camera alerts
 * straight into MapsLiveHud while honoring Master Pause and MapsAppLock.
 */
public final class MapsVietmapWidget extends AppWidgetHost {
    public static final ComponentName PROVIDER = new ComponentName(
            MapsVietnamAlerts.PKG_VIETMAP,
            "vn.vietmap.live.homewidget.VMAlertWidgetProvider");
    public static final int REQ_BIND_WIDGET = 0x564D;
    private static final int HOST_ID = 0x564D4C;
    private static final String PREF_FILE = "zaxor_maps_vietmap_widget";
    private static final String KEY_WIDGET_ID = "vietmap_widget_id";
    private static final String TAG = "ZaxorMaps-VML";
    private static final long EXPIRE_MS = 15_000L;

    private static volatile MapsVietmapWidget instance;
    private static volatile int pendingBindWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    private final Context app;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable expireTask = () -> publish(null);

    private AppWidgetHostView hostView;
    private MapsVietmapWidgetReader reader;
    private volatile MapsVietmapWidgetReader.Snapshot latest;
    private boolean listening;
    private boolean activeWanted;

    private MapsVietmapWidget(Context context) {
        super(context, HOST_ID);
        this.app = context.getApplicationContext();
    }

    public static synchronized MapsVietmapWidget get(Context context) {
        if (instance == null && context != null) {
            instance = new MapsVietmapWidget(context.getApplicationContext());
        }
        return instance;
    }

    private static SharedPreferences widgetPrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static int savedWidgetId(Context ctx) {
        if (ctx == null) return AppWidgetManager.INVALID_APPWIDGET_ID;
        try {
            return widgetPrefs(ctx).getInt(KEY_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        } catch (Throwable ignored) {
            return AppWidgetManager.INVALID_APPWIDGET_ID;
        }
    }

    /** True iff VIETMAP LIVE is installed and publishes VMAlertWidgetProvider (version-agnostic 3.4.3+). */
    public static boolean isWidgetAvailable(Context ctx) {
        if (ctx == null) return false;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            if (mgr == null) return false;
            List<AppWidgetProviderInfo> providers = mgr.getInstalledProvidersForPackage(MapsVietnamAlerts.PKG_VIETMAP, null);
            if (providers == null) return false;
            for (AppWidgetProviderInfo info : providers) {
                if (info != null && PROVIDER.equals(info.provider)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True iff Android has granted this Maps app an active binding to VIETMAP LIVE's widget. */
    public static boolean isWidgetBound(Context ctx) {
        return resolveProviderInfo(ctx, savedWidgetId(ctx)) != null;
    }

    private static AppWidgetProviderInfo resolveProviderInfo(Context ctx, int id) {
        if (ctx == null || id == AppWidgetManager.INVALID_APPWIDGET_ID) return null;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            if (mgr == null) return null;
            AppWidgetProviderInfo info = mgr.getAppWidgetInfo(id);
            return (info != null && PROVIDER.equals(info.provider)) ? info : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Bundle defaultWidgetOptions() {
        Bundle options = new Bundle();
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 250);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 185);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 185);
        return options;
    }

    /** Launches Android's standard system dialog asking the user to authorize reading VIETMAP LIVE's widget. */
    public static boolean requestWidgetBind(Activity activity) {
        if (activity == null || activity.isFinishing() || !isWidgetAvailable(activity)) return false;
        if (!ZaxorMapsPrefs.vietMapAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) return false;
        try {
            MapsVietmapWidget host = get(activity);
            if (host == null) return false;
            if (pendingBindWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                host.discardWidgetId(pendingBindWidgetId);
                pendingBindWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
            }
            int id = host.allocateAppWidgetId();
            AppWidgetManager mgr = AppWidgetManager.getInstance(activity);
            Bundle opts = defaultWidgetOptions();
            if (mgr != null && mgr.bindAppWidgetIdIfAllowed(id, PROVIDER, opts)) {
                return host.saveBinding(id);
            }
            pendingBindWidgetId = id;
            Intent intent = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, PROVIDER)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, opts);
            activity.startActivityForResult(intent, REQ_BIND_WIDGET);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "requestWidgetBind failed", t);
            return false;
        }
    }

    /** Handles CustomizationActivity.onActivityResult for REQ_BIND_WIDGET. */
    public static boolean handleBindResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (requestCode != REQ_BIND_WIDGET) return false;
        MapsVietmapWidget host = get(activity);
        int id = pendingBindWidgetId;
        pendingBindWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (data != null) {
            int fromData = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            if (fromData != AppWidgetManager.INVALID_APPWIDGET_ID) id = fromData;
        }
        if (host == null) return true;
        if (resultCode == Activity.RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            if (!host.saveBinding(id)) {
                host.discardWidgetId(id);
            }
        } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            host.discardWidgetId(id);
        }
        return true;
    }

    public static void unbindWidget(Context ctx) {
        MapsVietmapWidget host = get(ctx);
        if (host != null) {
            host.removeBinding();
        }
    }

    public static void onForegroundResume(Activity activity) {
        if (activity == null) return;
        MapsVietmapWidget host = get(activity);
        if (host == null) return;
        boolean shouldRun = ZaxorMapsPrefs.vietMapAlertsPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && !MapsAppLock.isLockedOrUnauthenticated(activity)
                && isWidgetBound(activity);
        host.setActive(shouldRun);
    }

    public static void onForegroundPause() {
        MapsVietmapWidget host = instance;
        if (host != null) {
            host.setActive(false);
        }
    }

    public static MapsVietmapWidgetReader.Snapshot latestSnapshot() {
        if (!ZaxorMapsPrefs.vietMapAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) return null;
        MapsVietmapWidget host = instance;
        if (host == null) return null;
        MapsVietmapWidgetReader.Snapshot s = host.latest;
        if (s == null) return null;
        long age = SystemClock.elapsedRealtime() - s.updatedElapsedMs;
        if (age < 0L || age > EXPIRE_MS) return null;
        return s;
    }

    public static String hudBadge() {
        MapsVietmapWidgetReader.Snapshot s = latestSnapshot();
        return s != null ? s.formatHudBadge() : "";
    }

    public static boolean isOverspeedActive() {
        MapsVietmapWidgetReader.Snapshot s = latestSnapshot();
        return s != null && s.overspeed;
    }

    private void setActive(final boolean active) {
        main.post(() -> {
            activeWanted = active;
            if (active) {
                startWidgetListening();
            } else {
                stopWidgetListening();
            }
        });
    }

    private boolean saveBinding(int id) {
        if (resolveProviderInfo(app, id) == null) return false;
        int prev = savedWidgetId(app);
        widgetPrefs(app).edit().putInt(KEY_WIDGET_ID, id).apply();
        if (prev != id && prev != AppWidgetManager.INVALID_APPWIDGET_ID) {
            discardWidgetId(prev);
        }
        ZaxorMapsPrefs.recordHit("vietmap_widget.bound");
        main.post(() -> {
            if (activeWanted) startWidgetListening();
        });
        return true;
    }

    private void removeBinding() {
        int id = savedWidgetId(app);
        widgetPrefs(app).edit().remove(KEY_WIDGET_ID).apply();
        discardWidgetId(id);
        main.post(this::stopWidgetListening);
    }

    private void discardWidgetId(int id) {
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return;
        try {
            deleteAppWidgetId(id);
        } catch (Throwable ignored) {}
    }

    private void startWidgetListening() {
        stopWidgetListening();
        if (!activeWanted) return;
        int id = savedWidgetId(app);
        AppWidgetProviderInfo info = resolveProviderInfo(app, id);
        if (info == null) return;
        try {
            MapsVietmapWidgetReader r = new MapsVietmapWidgetReader(
                    app.getPackageManager().getResourcesForApplication(MapsVietnamAlerts.PKG_VIETMAP));
            if (!r.hasRecognizedIds()) {
                Log.w(TAG, "VIETMAP LIVE widget resource IDs not recognized");
                return;
            }
            reader = r;
            startListening();
            listening = true;
            hostView = createView(app, id, info);
            ZaxorMapsPrefs.recordHit("vietmap_widget.listening");
        } catch (PackageManager.NameNotFoundException | RuntimeException e) {
            Log.w(TAG, "Starting VIETMAP LIVE widget listener failed", e);
            stopWidgetListening();
        }
    }

    private void stopWidgetListening() {
        hostView = null;
        reader = null;
        if (listening) {
            listening = false;
            try {
                stopListening();
            } catch (Throwable ignored) {}
        }
        try {
            clearViews();
        } catch (Throwable ignored) {}
        publish(null);
    }

    @Override
    protected AppWidgetHostView onCreateView(Context context, int id, AppWidgetProviderInfo info) {
        final AppWidgetHostView view = new AppWidgetHostView(context) {
            @Override
            public void updateAppWidget(RemoteViews remoteViews) {
                super.updateAppWidget(remoteViews);
                if (hostView != this || reader == null) return;
                if (ZaxorMapsPrefs.isMasterPaused()) {
                    publish(null);
                    return;
                }
                try {
                    MapsVietmapWidgetReader.Snapshot snap = remoteViews == null
                            ? null
                            : reader.read(this, SystemClock.elapsedRealtime());
                    if (snap != null) {
                        ZaxorMapsPrefs.recordHit("vietmap_widget.frame");
                    }
                    publish(snap);
                } catch (Throwable t) {
                    Log.w(TAG, "Reading VIETMAP widget frame failed", t);
                    publish(null);
                }
            }
        };
        hostView = view;
        return view;
    }

    @Override
    protected void onProviderChanged(int id, AppWidgetProviderInfo info) {
        super.onProviderChanged(id, info);
        if (hostView != null && hostView.getAppWidgetId() == id && resolveProviderInfo(app, id) == null) {
            stopWidgetListening();
        }
    }

    @Override
    public void onAppWidgetRemoved(int id) {
        super.onAppWidgetRemoved(id);
        if (savedWidgetId(app) == id) {
            widgetPrefs(app).edit().remove(KEY_WIDGET_ID).apply();
            stopWidgetListening();
        }
    }

    private void publish(MapsVietmapWidgetReader.Snapshot snapshot) {
        main.removeCallbacks(expireTask);
        if (snapshot == null && latest == null) return;
        latest = snapshot;
        if (snapshot != null) {
            main.postDelayed(expireTask, EXPIRE_MS);
        }
        MapsLiveHud.refreshIfAttached();
    }
}
