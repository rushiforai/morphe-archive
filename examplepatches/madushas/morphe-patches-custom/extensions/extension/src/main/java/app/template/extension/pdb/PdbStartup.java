package app.template.extension.pdb;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.template.extension.shared.settings.MorpheSettings;
import app.template.extension.shared.settings.MorpheShortcut;

/**
 * Mirrors the selected Morphe settings into Pdb's own preference store
 * (`<packageName>_preferences`) at process start and refreshes the static
 * runtime flags read by patched bytecode / extension hooks.
 *
 * Installed-patch flags come from {@link PdbSettingsStatus}. When Pdb is paused
 * all runtime writes are removed (stock behavior), while static patch-time
 * changes remain installed. The app's own preference keys are removed rather
 * than only skipped so a previous run's values cannot linger while paused.
 */
public final class PdbStartup {
    private static final String TAG = "PdbExtras";

    private PdbStartup() {}

    /** Called from {@link PdbInitProvider} and from the settings screen on pause. */
    public static void onAppCreate(Context context) {
        applyDefaults(context);
    }

    public static synchronized void applyDefaults(Context context) {
        if (context == null) return;
        // attachBaseContext() has no Application context yet; wait for the init
        // provider (which runs before App.onCreate()) or the settings screen.
        Context app = context.getApplicationContext();
        if (app == null) return;

        try {
            PdbMmkv.init(app);
            try {
                MorpheSettings.init(app, PdbSettings.definitions());
            } catch (Throwable failure) {
                Log.w(TAG, "MorpheSettings init failed; using stock behavior", failure);
            }
            try {
                MorpheShortcut.ensure(app, PdbSettingsActivity.class);
            } catch (Throwable ignored) {
            }

            boolean paused = effectiveBool(PdbSettings.PAUSE, false);
            boolean ids = !paused && PdbSettingsStatus.profileIds()
                && effectiveBool(PdbSettings.IDS_EVERYWHERE, true);
            boolean soul = !paused && PdbSettingsStatus.soulHistory()
                && effectiveBool(PdbSettings.SOUL_HISTORY, true);
            boolean visitor = !paused && PdbSettingsStatus.visitorLimit()
                && effectiveBool(PdbSettings.NO_VISITOR_LIMIT, false);

            PdbUi.IDS_EVERYWHERE = ids;
            PdbUi.SOUL_HISTORY = soul;
            PdbLimits.NO_VISITOR_LIMIT = visitor;

            SharedPreferences sp = PdbSettings.prefs(app);
            SharedPreferences.Editor e = sp.edit();

            writePatchFlag(e, PdbSettings.PDB_MOCK_PRO,
                !paused && PdbSettingsStatus.proUnlock());
            writePatchFlag(e, PdbSettings.PDB_AD_OFF,
                !paused && PdbSettingsStatus.removeAds());

            writeToggle(e, paused, PdbSettings.PRIVACY_RECEIPTS, PdbSettings.PDB_NO_READ);
            writeToggle(e, paused, PdbSettings.PRIVACY_SEE_MORE, PdbSettings.PDB_IGNORE_SEE);
            writeToggle(e, paused, PdbSettings.REMEMBER_AUTH, PdbSettings.PDB_REMEMBER_AUTH);
            writeToggle(e, paused, PdbSettings.FORCE_OFFER, PdbSettings.PDB_FORCE_OFFER);
            writeToggle(e, paused, PdbSettings.API_STAGING, PdbSettings.PDB_API_STAGING);
            writeToggle(e, paused, PdbSettings.SHOW_FULL_ERROR, PdbSettings.PDB_SHOW_ERROR);
            writeToggle(e, paused, PdbSettings.IM_CONNECT_TOAST, PdbSettings.PDB_IM_TOAST);
            writeToggle(e, paused, PdbSettings.FORCE_ENGLISH, PdbSettings.PDB_FORCE_EN);

            if (!paused && effectiveBool(PdbSettings.ADVANCED_LOGGING, false)) {
                e.putString(PdbSettings.PDB_LOG_LEVEL, "4");
            } else {
                e.remove(PdbSettings.PDB_LOG_LEVEL);
            }

            writeText(e, paused, PdbSettings.GEO_COUNTRY, PdbSettings.PDB_GEO_COUNTRY);
            writeText(e, paused, PdbSettings.WHITELIST_HOST, PdbSettings.PDB_WHITELIST);
            writeText(e, paused, PdbSettings.BUBBLE_URL, PdbSettings.PDB_BUBBLE_URL);
            writeText(e, paused, PdbSettings.MOCK_LATLNG, PdbSettings.PDB_MOCK_LATLNG);
            writeText(e, paused, PdbSettings.INSTANT_CHAT_USER, PdbSettings.PDB_IM_CHAT_USER);

            e.apply();
            Log.i(TAG, "extras applied: paused=" + paused
                + " mockPro=" + PdbSettingsStatus.proUnlock()
                + " adsOff=" + PdbSettingsStatus.removeAds()
                + " ids=" + ids + " soul=" + soul + " visitorLimitOff=" + visitor);
        } catch (Throwable t) {
            Log.w(TAG, "applyDefaults failed", t);
        }
    }

    private static boolean effectiveBool(String key, boolean fallback) {
        try {
            return MorpheSettings.effectiveBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String effectiveString(String key) {
        try {
            String value = MorpheSettings.effectiveString(key, "");
            return value == null ? "" : value.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void writePatchFlag(SharedPreferences.Editor e, String key, boolean value) {
        if (value) e.putBoolean(key, true);
        else e.remove(key);
    }

    private static void writeToggle(
        SharedPreferences.Editor e, boolean paused, String morpheKey, String appKey
    ) {
        if (paused) {
            e.remove(appKey);
            return;
        }
        e.putBoolean(appKey, effectiveBool(morpheKey, PdbSettings.defaultBool(morpheKey)));
    }

    private static void writeText(
        SharedPreferences.Editor e, boolean paused, String morpheKey, String appKey
    ) {
        if (paused) {
            e.remove(appKey);
            return;
        }
        String value = effectiveString(morpheKey);
        if (value.isEmpty()) e.remove(appKey);
        else e.putString(appKey, value);
    }
}
