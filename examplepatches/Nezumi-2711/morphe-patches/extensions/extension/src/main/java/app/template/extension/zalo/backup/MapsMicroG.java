package app.template.extension.zalo.backup;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import java.io.IOException;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Serves the Google Maps module from microG instead of Google Play services. A re-signed Zalo fails
 * the Maps API key check inside Google Play services' maps module, so the map stays blank; microG's
 * maps module does not need the key.
 *
 * <p>microG is only used when its map can load tiles without crashing: its build has a Maps API key, or
 * ships the keyless OpenFreeMap style. A microG build with neither aborts natively, so Google Play
 * services is used instead.
 *
 * <p>Called from the start of Zalo's maps container loader (the Play services client's
 * {@code MapsInitializer} internals), only while its container cache is empty. A non-null result is
 * stored in that cache and returned; null lets the original code load the module from Google Play services.
 */
public final class MapsMicroG {
    private static final String TAG = "MapsMicroG";
    private static final String CREATOR = "com.google.android.gms.maps.internal.CreatorImpl";
    private static final String MAPBOX_BUILD_CONFIG = "org.microg.gms.maps.mapbox.BuildConfig";
    private static final String KEYLESS_STYLE = "style-microg-normal-openfreemap.json";

    /** Whether the microG lookup ran in this process; {@link #microGContext} is its result (null = unusable). */
    private static boolean resolved;
    private static Context microGContext;
    /** Whether the microG context was handed to Zalo's loader. */
    private static boolean handedOut;
    /** Set once the microG module failed in this process; from then on Google Play services is used. */
    private static boolean failed;
    /** Zalo's application context, kept once microG's context was handed out. */
    private static Context hostContext;

    private MapsMicroG() {}

    public static synchronized Context getMapsContext(Context context) {
        if (failed || context == null) return null;
        try {
            if (handedOut) {
                // The loader runs this hook only with its cache empty. After it was filled with microG,
                // the only path that empties it is Zalo's UnsatisfiedLinkError recovery, which retries
                // with a fresh load: let that load use Google Play services.
                failed = true;
                NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG,
                    "microG maps module failed to initialize, using Google Play services for this session");
                return null;
            }
            if (!resolved) {
                resolved = true;
                microGContext = loadMicroG(context);
            }
            if (microGContext == null) return null;
            handedOut = true;
            Context app = context.getApplicationContext();
            hostContext = app != null ? app : context;
            NezumiLog.i(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "Maps module loaded from microG");
            return microGContext;
        } catch (Throwable failure) {
            failed = true;
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG, "microG maps redirect failed, using Google Play services", failure);
            return null;
        }
    }

    /**
     * Zalo's application context while maps are served by microG in this process, otherwise null. Lets the
     * microG-only map fixes ({@link MapsLocationSource}) stay off when maps come from Google Play services.
     */
    static synchronized Context hostContext() {
        return handedOut && !failed ? hostContext : null;
    }

    /** microG's package context when it is installed, enabled and ships the maps module; otherwise null. */
    private static Context loadMicroG(Context context) {
        String unusable;
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(ZaloMicroGSupport.PACKAGE, 0);
            if (info.enabled) {
                Context microG = context.createPackageContext(ZaloMicroGSupport.PACKAGE,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
                try {
                    microG.getClassLoader().loadClass(CREATOR);
                    if (canLoadTiles(microG)) return microG;
                    unusable = "has no Maps API key and no keyless map style";
                } catch (ClassNotFoundException missing) {
                    unusable = "has no maps module (" + CREATOR + ")";
                }
            } else {
                unusable = "is disabled";
            }
        } catch (PackageManager.NameNotFoundException missing) {
            unusable = "is not installed";
        }
        NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, TAG,
            "microG (" + ZaloMicroGSupport.PACKAGE + ") " + unusable + ", maps use Google Play services");
        return null;
    }

    /**
     * Whether microG's map can load tiles in Zalo's process: its mapbox engine needs a non-empty
     * {@code MAPBOX_KEY}/{@code STADIA_KEY} build constant, or the keyless OpenFreeMap style asset (newer
     * builds). With neither, MapLibre aborts natively ("You must provide API key"), which cannot be caught.
     */
    private static boolean canLoadTiles(Context microG) {
        for (String field : new String[] {"MAPBOX_KEY", "STADIA_KEY"}) {
            try {
                Object value = microG.getClassLoader().loadClass(MAPBOX_BUILD_CONFIG).getField(field).get(null);
                if (value instanceof String && !((String) value).isEmpty()) return true;
            } catch (ReflectiveOperationException | LinkageError | RuntimeException absent) {
                // Class or field missing: treat as no key.
            }
        }
        try {
            microG.getAssets().open(KEYLESS_STYLE).close();
            return true;
        } catch (IOException | RuntimeException absent) {
            return false;
        }
    }
}
