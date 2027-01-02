package io.github.kelsios.artistfix;

import android.app.Activity;
import android.app.Application;
import android.util.Log;

import java.util.List;

import okhttp3.OkHttpClient;

/**
 * What TIDAL calls. The patch adds these calls to the app. Nothing that goes wrong here may reach the app.
 *
 * <p>None of it depends on other patches, or on whether they are applied before or after this one.
 */
@SuppressWarnings("unused")
public final class Hooks {

    private static final String TAG = "TidalArtistFix";
    private static final String OFFLINE_MODE = ".SettingsItemOfflineMode";
    private static final String MATERIAL_TIDAL = "dev.materialtidal.";

    private static volatile boolean off;
    private static SettingsRow row;

    private Hooks() {
    }

    /** At the beginning of {@code App.onCreate()}. */
    public static void onAppCreate(Application app) {
        try {
            if (OldVersion.isInstalled()) {
                off = true;
                Log.w(TAG, "Does nothing, because the MaterialTidal fork with the same fix is installed, too");
                return;
            }
            Prefs.init(app);
            ArtistFixInterceptor.onAppCreate(app);
        } catch (Throwable t) {
            Log.e(TAG, "Could not start", t);
        }
    }

    /**
     * At the beginning of {@code OkHttpClient.Builder.build()}, when everybody else has added what they
     * want. That is how this ends up in front of any cache, which must only store what TIDAL sent.
     */
    public static void onBuild(OkHttpClient.Builder builder) {
        try {
            if (!off) {
                ArtistFixInterceptor.attach(builder);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not attach", t);
        }
    }

    /** Whenever TIDAL has put its list of settings together. */
    public static void onSettingsBuilt(List<Object> items) {
        try {
            if (!off && items != null) {
                addRow(items);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not add the settings", t);
        }
    }

    /** Below "Offline mode", and below MaterialTidal if that is there. */
    private static synchronized void addRow(List<Object> items) {
        if (row == null) {
            row = new SettingsRow();
        }
        row.refreshImpl();
        if (row.getViewStateImpl() == null || items.contains(row)) {
            return;
        }
        items.add(placeIn(items), row);
    }

    static int placeIn(List<Object> items) {
        int place = -1;
        for (int i = 0; i < items.size(); i++) {
            String name = items.get(i) == null ? "" : items.get(i).getClass().getName();
            if (name.endsWith(OFFLINE_MODE) || place == i && name.startsWith(MATERIAL_TIDAL)) {
                place = i + 1;
            }
        }
        return place < 0 ? Math.min(1, items.size()) : place;
    }

    static void openSettings() {
        Activity activity = ArtistScreen.activity();
        if (activity != null) {
            ArtistSettings.show(activity);
        }
    }

    // ---- The patch puts code of the app into these, because its classes have no fixed names. ----

    /** One of TIDAL's rows for its settings. */
    public static Object createRow(CharSequence title, CharSequence subtitle, CharSequence value, Object onClick) {
        return null;
    }

    /** What TIDAL expects from a click: nothing more to do. */
    public static Object createNothing() {
        return null;
    }
}
