package app.voidhack.extension.applemusic.appearance;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.system.Os;
import android.system.OsConstants;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.util.Collections;
import java.util.TreeMap;

/**
 * Applies the color picked in settings to Apple Music's own screens: its color resources are
 * overridden with a ResourcesLoader (Android 11+) and its Compose colors are replaced.
 */
public final class AccentOverride {
    private static final String[] COLORS = {
        "key_color", "key_color_light", "key_color_dark", "color_primary", "voidhack_custom_accent",
        "voidhack_material_you_accent", "voidhack_material_you_accent_fill",
    };
    private static volatile int selected;
    private static ResourcesLoader loader;
    // SharedPreferences keeps listeners weakly.
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    private AccentOverride() {}

    /** Called at the start of Application.onCreate. */
    public static void init(Application app) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        SharedPreferences preferences = app.getSharedPreferences("voidhack_appearance", Context.MODE_PRIVATE);
        listener = (changed, key) -> reload(app);
        preferences.registerOnSharedPreferenceChangeListener(listener);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityPreCreated(Activity a, Bundle b) { attach(a); }
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
        reload(app);
    }

    /** Accent of Apple Music's Compose palette. */
    public static int themeColor(int original) {
        return selected == 0 ? original : selected;
    }

    /** Fill of Compose buttons: a Compose sRGB color keeps ARGB in the high 32 bits. */
    public static long composeColor(long original) {
        return selected == 0 ? original : ((long) selected) << 32;
    }

    private static void attach(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && loader != null) {
            activity.getResources().addLoaders(loader);
        }
    }

    private static void reload(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        // An opaque white is -1, so only 0 means "nothing picked".
        selected = AccentPreferences.hasCustomColor(context) ? AccentPreferences.customArgb(context) : 0;
        if (selected == 0) {
            if (loader != null) loader.clearProviders();
            return;
        }
        try {
            TreeMap<Integer, String> found = new TreeMap<>();
            int type = 0;
            for (String name : COLORS) {
                int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
                if (id == 0 || (type != 0 && (id >>> 16) != type)) continue;
                type = id >>> 16;
                found.put(id, name);
            }
            if (found.isEmpty()) return;
            int[] ids = new int[found.size()];
            int i = 0;
            for (int id : found.keySet()) ids[i++] = id;
            byte[] table = ColorTable.build(context.getPackageName(), ids,
                    found.values().toArray(new String[0]), selected, Build.VERSION.SDK_INT);
            FileDescriptor memory = Os.memfd_create("voidhack_accent", 0);
            try (FileOutputStream out = new FileOutputStream(memory);
                    ParcelFileDescriptor copy = ParcelFileDescriptor.dup(memory)) {
                out.write(table);
                Os.lseek(memory, 0, OsConstants.SEEK_SET);
                if (loader == null) loader = new ResourcesLoader();
                loader.setProviders(Collections.singletonList(ResourcesProvider.loadFromTable(copy, null)));
            }
            context.getResources().addLoaders(loader);
        } catch (Exception error) {
            PatchLog.w("AccentOverride", "Could not apply the accent color", error);
        }
    }
}
