package app.jumpjump.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import org.json.JSONArray;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class StartupHelper {

    private static final String TAG = "JJ_STARTUP";
    private static final String PREFS_MOD = "morphe_mod_splash";
    private static final String KEY_SCRUB_VERSION = "jj_scrub_version";
    private static final int SCRUB_VERSION = 3;
    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);
    private static final String FLUTTER_PREFS = ModCopy.FLUTTER_PREFS;
    private static final String KEY_ONBOARDING_SHOWN = "flutter.showedUserDataCollectionDialog";
    private static final String KEY_LANGUAGE_CODE = ModCopy.KEY_LANGUAGE_CODE;
    private static final String KEY_SPLIT_MODE = "flutter.splitMode";
    private static final String KEY_SPLIT_BYPASS = "flutter.splitSelectedByPassApps";
    private static final String KEY_SPLIT_PRESET_VERSION = "jj_ir_bypass_version";
    private static final String FLUTTER_LIST_PREFIX = "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBhIGxpc3Qu!";
    private static final long IR_PRESET_VERSION = 2L;

    private static final String[] IR_BYPASS_APPS = {
            "com.sibche.aspardproject.app", "com.ada.mbank.mehr", "com.samanpr.blu",
            "com.samanpr.blujr", "com.dotin.wepod", "ir.bmi.bam.nativeweb",
            "com.tara360.tara.production", "ir.nasim", "cab.snapp.passenger",
            "ir.torob", "com.okala", "com.basalam.app", "ir.divar", "com.digikala",
            "ir.mci.ecareapp", "com.myirancell", "ir.rightel.myrightel",
            "ir.sep.sesoot", "com.farsitel.bazaar", "com.emofid.rnmofid", "ir.khabgoo.khabgoo",
            "com.behpardakht.mobilebank", "ir.tejaratbank.tata.mobile.android.tejarat",
            "com.saderat.mobilebank", "ir.sepah.mobilebank", "com.fcp.bpi",
            "com.bki.mobilebanking", "ir.refahbank.mobilebank", "com.ayandeh.mobilebank",
            "ir.rqbank.mobilebank", "com.sep.app724", "ir.eitaa.messenger",
            "ir.resaneh1.iptv", "mobi.mmdt.ottplus", "net.iGap", "ir.medu.shad",
            "taxi.tap30.passenger", "com.zoodfood.android",
            "org.rajman.neshan.traffic.tehran.navigator", "ir.balad",
            "ir.mservices.market", "com.sheypoor.mobile", "com.aparat",
            "com.aparat.filimo", "ir.namava.app", "ir.alibaba",
            "ir.shatel.myshatel", "ir.iran.mygov",
    };

    private StartupHelper() {
    }

    public static void scrubLastAppLog(Context context) {
        if (context == null) {
            return;
        }
        try {
            File filesDir = context.getFilesDir();
            if (filesDir != null) {
                deleteQuietly(new File(filesDir, "app_log_advanced/last_app.log"));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void registerLogScrubLifecycle(Context context) {
        if (!LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            if (!(app instanceof Application)) {
                return;
            }
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                }

                @Override
                public void onActivityPaused(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                    scrubLastAppLog(activity);
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    scrubLastAppLog(activity);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "registerLogScrubLifecycle skipped: " + t.getClass().getSimpleName());
        }
    }

    public static void scrubResiduals(Context context) {
        try {
            registerLogScrubLifecycle(context);
            File filesDir = context.getFilesDir();
            if (filesDir == null) {
                return;
            }
            deleteQuietly(new File(filesDir, "app_log_advanced/last_app.log"));
            File dataDir = filesDir.getParentFile();
            if (dataDir != null) {
                deleteQuietly(new File(dataDir, "shared_prefs/com.google.android.gms.measurement.prefs.xml"));
                deleteQuietly(new File(dataDir, "shared_prefs/com.google.firebase.crashlytics.xml"));
                SharedPreferences modPrefs = context.getSharedPreferences(PREFS_MOD, Context.MODE_PRIVATE);
                if (modPrefs.getInt(KEY_SCRUB_VERSION, 0) < SCRUB_VERSION) {
                    deleteQuietly(new File(dataDir, "databases/androidx.work.workdb"));
                    deleteQuietly(new File(dataDir, "databases/androidx.work.workdb-wal"));
                    deleteQuietly(new File(dataDir, "databases/androidx.work.workdb-shm"));
                    deleteQuietly(new File(dataDir, "no_backup/androidx.work.workdb"));
                    deleteQuietly(new File(dataDir, "no_backup/androidx.work.workdb-wal"));
                    deleteQuietly(new File(dataDir, "no_backup/androidx.work.workdb-shm"));
                    deleteQuietly(new File(filesDir, "jump_adx.db"));
                    modPrefs.edit().putInt(KEY_SCRUB_VERSION, SCRUB_VERSION).apply();
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "scrubResiduals failed: " + e.getClass().getSimpleName());
        }
    }

    public static void initOnboardingSkip(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(FLUTTER_PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_ONBOARDING_SHOWN)) {
            prefs.edit()
                    .putBoolean(KEY_ONBOARDING_SHOWN, true)
                    .putString(KEY_LANGUAGE_CODE, ModCopy.encodeDefaultDeviceLanguage(context))
                    .commit();
        }
    }

    public static void initIrSplitTunneling(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(FLUTTER_PREFS, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_SPLIT_MODE)) {
            JSONArray preset = new JSONArray();
            for (String pkg : IR_BYPASS_APPS) {
                preset.put(pkg);
            }
            prefs.edit()
                    .putLong(KEY_SPLIT_MODE, 2L) // 0=All Uses, 1=Uses VPN, 2=Bypass VPN
                    .putString(KEY_SPLIT_BYPASS, FLUTTER_LIST_PREFIX + preset)
                    .putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION)
                    .commit();
            return;
        }
        if (prefs.getLong(KEY_SPLIT_PRESET_VERSION, 0L) >= IR_PRESET_VERSION) {
            return;
        }
        if (prefs.getLong(KEY_SPLIT_MODE, -1L) != 2L) {
            // Respect user's explicit split mode choice (All Uses / Uses VPN).
            prefs.edit().putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION).commit();
            return;
        }
        try {
            String raw = prefs.getString(KEY_SPLIT_BYPASS, "");
            Set<String> merged = new LinkedHashSet<>();
            if (raw != null && raw.startsWith(FLUTTER_LIST_PREFIX)) {
                JSONArray existing = new JSONArray(raw.substring(FLUTTER_LIST_PREFIX.length()));
                for (int i = 0; i < existing.length(); i++) {
                    String pkg = existing.optString(i, "");
                    if (!pkg.isEmpty()) {
                        merged.add(pkg);
                    }
                }
            }
            int before = merged.size();
            for (String pkg : IR_BYPASS_APPS) {
                merged.add(pkg);
            }
            SharedPreferences.Editor editor = prefs.edit().putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION);
            if (merged.size() > before) {
                JSONArray updated = new JSONArray();
                for (String pkg : merged) {
                    updated.put(pkg);
                }
                editor.putString(KEY_SPLIT_BYPASS, FLUTTER_LIST_PREFIX + updated);
            }
            editor.commit();
        } catch (Exception ignored) {
            prefs.edit().putLong(KEY_SPLIT_PRESET_VERSION, IR_PRESET_VERSION).commit();
        }
    }

    public static String defaultUserAgent() {
        return "Mozilla/5.0 (Linux; Android " + android.os.Build.VERSION.RELEASE
                + "; " + android.os.Build.MODEL
                + " Build/" + android.os.Build.ID
                + "; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/135.0.0.0 Mobile Safari/537.36";
    }

    public static void resolveTaskNull(Object tcs) {
        if (tcs == null) {
            return;
        }
        try {
            tcs.getClass().getMethod("trySetResult", Object.class).invoke(tcs, (Object) null);
        } catch (Throwable t) {
            Log.w(TAG, "resolveTaskNull failed: " + t.getClass().getSimpleName(), t);
            try {
                tcs.getClass().getMethod("trySetException", Exception.class)
                        .invoke(tcs, new IllegalStateException("Task completion fallback failed", t));
            } catch (Throwable fallbackErr) {
                Log.w(TAG, "resolveTaskNull fallback failed: " + fallbackErr.getClass().getSimpleName());
            }
        }
    }

    public static void handleCrashlyticsNoop(Object call, Object result) {
        if (result == null) {
            return;
        }
        Object payload = null;
        try {
            if (call != null) {
                Object methodName = call.getClass().getField("a").get(call);
                if ("Crashlytics#setCrashlyticsCollectionEnabled".equals(methodName)) {
                    java.util.HashMap<String, Object> map = new java.util.HashMap<>();
                    map.put("isCrashlyticsCollectionEnabled", Boolean.FALSE);
                    payload = map;
                } else if ("Crashlytics#checkForUnsentReports".equals(methodName)) {
                    java.util.HashMap<String, Object> map = new java.util.HashMap<>();
                    map.put("unsentReports", Boolean.FALSE);
                    payload = map;
                } else if ("Crashlytics#didCrashOnPreviousExecution".equals(methodName)) {
                    java.util.HashMap<String, Object> map = new java.util.HashMap<>();
                    map.put("didCrashOnPreviousExecution", Boolean.FALSE);
                    payload = map;
                }
            }
            result.getClass().getMethod("success", Object.class).invoke(result, payload);
        } catch (Throwable t) {
            Log.w(TAG, "handleCrashlyticsNoop failed: " + t.getClass().getSimpleName(), t);
            try {
                result.getClass().getMethod("error", String.class, String.class, Object.class)
                        .invoke(result, "CRASHLYTICS_DISABLED", "Crashlytics disabled by patch", null);
            } catch (Throwable fallbackErr) {
                Log.w(TAG, "handleCrashlyticsNoop fallback failed: " + fallbackErr.getClass().getSimpleName());
            }
        }
    }

    public static void replyAgeSignalsDisabled(Object result) {
        if (result == null) {
            return;
        }
        try {
            result.getClass()
                    .getMethod("error", String.class, String.class, Object.class)
                    .invoke(result, "API_NOT_AVAILABLE", "Age Signals API disabled", null);
        } catch (Throwable t) {
            Log.w(TAG, "replyAgeSignalsDisabled failed: " + t.getClass().getSimpleName(), t);
        }
    }

    private static void deleteQuietly(File file) {
        try {
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        } catch (Exception ignored) {
        }
    }
}
