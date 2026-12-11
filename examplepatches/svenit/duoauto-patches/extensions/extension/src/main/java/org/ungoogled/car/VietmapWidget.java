package org.ungoogled.car;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

/** Hosts the stock widget authorized by Android. The phone and car overlays share one host on the main thread. */
final class VietmapWidget extends AppWidgetHost {
    static final ComponentName PROVIDER = new ComponentName(WazeModSource.VIETMAP,
            "vn.vietmap.live.homewidget.VMAlertWidgetProvider");
    private static final String VERSION = "3.4.3";
    private static final String KEY = "vietmap_widget_id";
    private static final String TAG = "UA-VML";
    private static final long EXPIRE_MS = 15_000;
    private static VietmapWidget instance;

    private final Context app;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Set<Consumer<WazeData>> listeners = new LinkedHashSet<>();
    private final SharedPreferences.OnSharedPreferenceChangeListener bindingChanged = (preferences, key) -> {
        if (KEY.equals(key)) refresh();
    };
    private final Runnable expire = () -> publish(null);
    private AppWidgetHostView view;
    private VietmapWidgetReader reader;
    private WazeData latest;
    private boolean listening;

    private VietmapWidget(Context context) {
        super(context, 0x564d4c);
        app = context;
        WazeModSource.preferences(app).registerOnSharedPreferenceChangeListener(bindingChanged);
    }

    static VietmapWidget get(Context context) {
        if (instance == null) instance = new VietmapWidget(context.getApplicationContext());
        return instance;
    }

    static boolean available(Context context) {
        try {
            return supportsVersion(context) && AppWidgetManager.getInstance(context)
                    .getInstalledProvidersForPackage(WazeModSource.VIETMAP, null).stream()
                    .anyMatch(info -> PROVIDER.equals(info.provider));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean supportsVersion(Context context) {
        try {
            return VERSION.equals(context.getPackageManager().getPackageInfo(WazeModSource.VIETMAP, 0).versionName);
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    static int binding(Context context) {
        return WazeModSource.preferences(context).getInt(KEY, AppWidgetManager.INVALID_APPWIDGET_ID);
    }

    static boolean allowed(Context context) {
        return providerInfo(context, binding(context)) != null;
    }

    private static AppWidgetProviderInfo providerInfo(Context context, int id) {
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return null;
        try {
            AppWidgetProviderInfo info = AppWidgetManager.getInstance(context).getAppWidgetInfo(id);
            return info != null && PROVIDER.equals(info.provider) && supportsVersion(context) ? info : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    static Bundle options() {
        Bundle options = new Bundle();
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY, AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 250);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 185);
        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 185);
        return options;
    }

    boolean saveBinding(int id) {
        if (providerInfo(app, id) == null) return false;
        int previous = binding(app);
        WazeModSource.preferences(app).edit().putInt(KEY, id).apply();
        if (previous != id) discard(previous);
        return true;
    }

    void removeBinding() {
        int id = binding(app);
        WazeModSource.preferences(app).edit().remove(KEY).apply();
        discard(id);
    }

    void discard(int id) {
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return;
        try {
            deleteAppWidgetId(id);
        } catch (RuntimeException e) {
            Log.w(TAG, "Removing widget binding", e);
        }
    }

    void subscribe(Consumer<WazeData> listener) {
        if (!listeners.add(listener)) return;
        listener.accept(latest);
        if (listeners.size() == 1) refresh();
    }

    void unsubscribe(Consumer<WazeData> listener) {
        if (listeners.remove(listener) && listeners.isEmpty()) stop();
    }

    private void refresh() {
        stop();
        if (listeners.isEmpty()) return;
        int id = binding(app);
        AppWidgetProviderInfo info = providerInfo(app, id);
        if (info == null) return;
        try {
            reader = new VietmapWidgetReader(app.getPackageManager().getResourcesForApplication(WazeModSource.VIETMAP));
            // Register for current updates first, then create the host view. It can immediately receive
            // cached RemoteViews from the system. Skip that snapshot because its age is unknown.
            startListening();
            listening = true;
            view = createView(app, id, info);
        } catch (PackageManager.NameNotFoundException | RuntimeException e) {
            Log.w(TAG, "Starting widget listener", e);
            stop();
        }
    }

    private void stop() {
        view = null;
        reader = null;
        if (listening) {
            listening = false;
            try {
                stopListening();
            } catch (RuntimeException e) {
                Log.w(TAG, "Stopping widget listener", e);
            }
        }
        clearViews();
        publish(null);
    }

    @Override protected AppWidgetHostView onCreateView(Context context, int id, AppWidgetProviderInfo info) {
        return new AppWidgetHostView(context) {
            @Override public void updateAppWidget(RemoteViews remoteViews) {
                super.updateAppWidget(remoteViews);
                if (view != this || reader == null) return;
                try {
                    publish(remoteViews == null ? null : reader.read(this));
                } catch (RuntimeException e) {
                    Log.w(TAG, "Reading widget views", e);
                    publish(null);
                }
            }
        };
    }

    @Override protected void onProviderChanged(int id, AppWidgetProviderInfo info) {
        super.onProviderChanged(id, info);
        if (view != null && view.getAppWidgetId() == id && providerInfo(app, id) == null) stop();
    }

    @Override public void onAppWidgetRemoved(int id) {
        super.onAppWidgetRemoved(id);
        if (binding(app) == id) WazeModSource.preferences(app).edit().remove(KEY).apply();
    }

    private void publish(WazeData data) {
        main.removeCallbacks(expire);
        if (data == null && latest == null) return;
        latest = data;
        if (data != null) main.postDelayed(expire, EXPIRE_MS);
        for (Consumer<WazeData> listener : new ArrayList<>(listeners)) listener.accept(data);
    }
}
