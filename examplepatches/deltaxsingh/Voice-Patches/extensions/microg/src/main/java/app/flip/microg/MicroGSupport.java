package app.flip.microg;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime companion for Morphe MicroG 8 (app.morphe.android.gms):
 *  1. Initializes early (initOrder = 2147483647) so Firebase push-token cache checks can compare
 *     the installed Morphe MicroG 8 firstInstallTime before FirebaseInitProvider runs.
 *  2. Prompts once per 24h on startup if Morphe MicroG 8 is not installed (and notes if legacy
 *     MicroG 7 app.revanced.android.gms is still installed), linking to morphe.software/microg.
 *  3. Intercepts GServices "android_id" queries so Patched Voice receives a persistent,
 *     device-unique GSF android_id when MicroG 8 returns null or 0 (preventing multi-device
 *     SIP registration collisions on E8CFE056...).
 */
public class MicroGSupport extends ContentProvider {
    private static final String TAG = "MorpheMicroGSupport";
    public static final String GMS_PACKAGE = "app.morphe.android.gms";
    public static final String LEGACY_GMS_PACKAGE = "app.revanced.android.gms";
    public static final String DOWNLOAD_URL = "https://morphe.software/microg";
    private static final String PUSH_TOKEN_VERSION_SEPARATOR = "|";
    private static final String PUSH_TOKEN_GSF_EPOCH = "gsf2";
    private static final String GSERVICES_AUTHORITY = "app.morphe.android.gsf.gservices";
    private static final String KEY_DEVICE_GSF_ANDROID_ID = "device_gsf_android_id";

    private static final String PREFS = "morphe_microg_support";
    private static final String KEY_LAST_PROMPT_MS = "last_missing_microg_prompt_ms";
    private static final long PROMPT_COOLDOWN_MS = 24L * 60L * 60L * 1000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object GSF_ID_LOCK = new Object();
    private static volatile Context appContext;
    private static volatile String cachedDeviceGsfId;
    private static volatile String lastAndroidIdSource = "pending";
    private static final AtomicBoolean loggedAndroidIdOnce = new AtomicBoolean(false);

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            appContext = app != null ? app : ctx;
            try {
                getOrCreateDeviceGsfId(appContext);
            } catch (Throwable ignored) {
            }
            Application application = ctx instanceof Application
                    ? (Application) ctx
                    : (app instanceof Application ? (Application) app : null);
            if (application != null) {
                registerMissingMicroGPrompt(application);
            }
        }
        return true;
    }

    /**
     * Injection point (Morphe PR #7036).
     * Ties Firebase's cached push-token version to Morphe MicroG's firstInstallTime and the GSF
     * ID epoch so upgrading from MicroG 7, reinstalling MicroG 8, or upgrading to the GSF fix
     * invalidates the stale cached token immediately instead of waiting up to 7 days.
     */
    public static String getPushTokenVersion(String appVersion) {
        if (appVersion == null) return null;
        Context ctx = appContext;
        if (ctx == null) return appVersion;
        PackageInfo info = getPackageInfoQuietly(ctx, GMS_PACKAGE);
        if (info == null) return appVersion;
        return appVersion + PUSH_TOKEN_VERSION_SEPARATOR + info.firstInstallTime
                + PUSH_TOKEN_VERSION_SEPARATOR + PUSH_TOKEN_GSF_EPOCH;
    }

    /**
     * Injection point (Morphe PR #7036).
     * Returns true only when the cached Firebase push token matches this app version, the
     * currently installed Morphe MicroG 8 instance, and the current GSF ID epoch.
     */
    public static boolean isPushTokenVersionCurrent(String appVersion, String cachedVersion) {
        if (cachedVersion == null || appVersion == null) return false;
        if (appContext == null) {
            return cachedVersion.equals(appVersion)
                    || (cachedVersion.startsWith(appVersion + PUSH_TOKEN_VERSION_SEPARATOR)
                    && cachedVersion.endsWith(PUSH_TOKEN_VERSION_SEPARATOR + PUSH_TOKEN_GSF_EPOCH));
        }
        String expected = getPushTokenVersion(appVersion);
        boolean current = cachedVersion.equals(expected);
        if (!current) {
            Log.w(TAG, "Push token is outdated (saved=" + cachedVersion + ", expected=" + expected + ")");
        }
        return current;
    }

    // region GServices android_id fallback (fixes multi-device SIP endpoint collisions).

    public static Cursor queryContentResolver(
            ContentResolver cr,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder) {
        Cursor original = cr.query(uri, projection, selection, selectionArgs, sortOrder);
        if (!isGservicesAndroidIdQuery(uri, selectionArgs)) {
            return original;
        }
        return ensureGservicesAndroidId(original);
    }

    public static Cursor queryContentResolver(
            ContentResolver cr,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            CancellationSignal cancellationSignal) {
        Cursor original = cr.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
        if (!isGservicesAndroidIdQuery(uri, selectionArgs)) {
            return original;
        }
        return ensureGservicesAndroidId(original);
    }

    public static Cursor queryContentResolver(
            ContentResolver cr,
            Uri uri,
            String[] projection,
            Bundle queryArgs,
            CancellationSignal cancellationSignal) {
        if (Build.VERSION.SDK_INT < 26) {
            return null;
        }
        Cursor original = cr.query(uri, projection, queryArgs, cancellationSignal);
        String[] selectionArgs = queryArgs != null
                ? queryArgs.getStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS)
                : null;
        if (!isGservicesAndroidIdQuery(uri, selectionArgs)) {
            return original;
        }
        return ensureGservicesAndroidId(original);
    }

    public static Cursor queryProviderClient(
            ContentProviderClient client,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder) throws RemoteException {
        Cursor original = client.query(uri, projection, selection, selectionArgs, sortOrder);
        if (!isGservicesAndroidIdQuery(uri, selectionArgs)) {
            return original;
        }
        return ensureGservicesAndroidId(original);
    }

    public static Cursor queryProviderClient(
            ContentProviderClient client,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            CancellationSignal cancellationSignal) throws RemoteException {
        Cursor original = client.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
        if (!isGservicesAndroidIdQuery(uri, selectionArgs)) {
            return original;
        }
        return ensureGservicesAndroidId(original);
    }

    public static Cursor queryProviderClient(
            ContentProviderClient client,
            Uri uri,
            String[] projection,
            Bundle queryArgs,
            CancellationSignal cancellationSignal) throws RemoteException {
        if (Build.VERSION.SDK_INT < 26) {
            return null;
        }
        Cursor original = client.query(uri, projection, queryArgs, cancellationSignal);
        String[] selectionArgs = queryArgs != null
                ? queryArgs.getStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS)
                : null;
        if (!isGservicesAndroidIdQuery(uri, selectionArgs)) {
            return original;
        }
        return ensureGservicesAndroidId(original);
    }

    public static String getGsfAndroidIdStatus() {
        String src = lastAndroidIdSource;
        if ("pending".equals(src)) {
            String id = getOrCreateDeviceGsfId(appContext);
            return "pending(fallback_suffix=" + suffix4(id) + ")";
        }
        return src;
    }

    private static boolean isGservicesAndroidIdQuery(Uri uri, String[] selectionArgs) {
        if (uri == null || selectionArgs == null || selectionArgs.length == 0) {
            return false;
        }
        if (!GSERVICES_AUTHORITY.equals(uri.getAuthority())) {
            return false;
        }
        String path = uri.getPath();
        if (path != null && path.startsWith("/prefix")) {
            return false;
        }
        for (String arg : selectionArgs) {
            if ("android_id".equals(arg)) {
                return true;
            }
        }
        return false;
    }

    private static Cursor ensureGservicesAndroidId(Cursor original) {
        List<String[]> preservedRows = new ArrayList<>();
        if (original != null) {
            try {
                if (original.getColumnCount() >= 2) {
                    original.moveToPosition(-1);
                    while (original.moveToNext()) {
                        String k = original.getString(0);
                        String v = original.getString(1);
                        if ("android_id".equals(k)) {
                            if (isValidNonZeroGsfId(v)) {
                                String trimmed = v.trim();
                                original.moveToPosition(-1);
                                String suf = suffix4(trimmed);
                                lastAndroidIdSource = "native(suffix=" + suf + ")";
                                if (loggedAndroidIdOnce.compareAndSet(false, true)) {
                                    Log.w(TAG, "MicroG GServicesProvider supplied native android_id (suffix=" + suf + ")");
                                }
                                return original;
                            }
                        } else {
                            preservedRows.add(new String[]{k, v});
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed inspecting GServices cursor; falling back to device-unique GSF ID", t);
            }
            closeQuietly(original);
        }

        MatrixCursor mc = new MatrixCursor(new String[]{"name", "value"});
        for (String[] row : preservedRows) {
            mc.addRow(new Object[]{row[0], row[1]});
        }
        String fallbackId = getOrCreateDeviceGsfId(appContext);
        mc.addRow(new Object[]{"android_id", fallbackId});
        String suf = suffix4(fallbackId);
        lastAndroidIdSource = "fallback(suffix=" + suf + ")";
        if (loggedAndroidIdOnce.compareAndSet(false, true)) {
            Log.w(TAG, "MicroG GServicesProvider returned null/0 for android_id; supplying device-unique GSF ID (suffix=" + suf + ")");
        }
        return mc;
    }

    private static String getOrCreateDeviceGsfId(Context ctx) {
        String existing = cachedDeviceGsfId;
        if (existing != null) {
            return existing;
        }
        synchronized (GSF_ID_LOCK) {
            if (cachedDeviceGsfId != null) {
                return cachedDeviceGsfId;
            }
            SharedPreferences prefs = null;
            if (ctx != null) {
                try {
                    prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    String saved = prefs.getString(KEY_DEVICE_GSF_ANDROID_ID, null);
                    if (isValidNonZeroGsfId(saved)) {
                        cachedDeviceGsfId = saved.trim();
                        return cachedDeviceGsfId;
                    }
                } catch (Throwable ignored) {
                }
            }

            long raw = computeRawGsfSeed(ctx);
            long positive = (raw & 0x3FFFFFFFFFFFFFFFL) | 0x1000000000000000L;
            String id = Long.toString(positive);

            if (prefs != null) {
                try {
                    prefs.edit().putString(KEY_DEVICE_GSF_ANDROID_ID, id).apply();
                } catch (Throwable ignored) {
                }
            }
            cachedDeviceGsfId = id;
            return id;
        }
    }

    private static long computeRawGsfSeed(Context ctx) {
        if (ctx != null) {
            try {
                String androidId = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
                if (isUsableSecureAndroidId(androidId)) {
                    String input = androidId.trim() + "|" + ctx.getPackageName() + "|morphe-gsf-v1";
                    byte[] digest = MessageDigest.getInstance("SHA-256")
                            .digest(input.getBytes(StandardCharsets.UTF_8));
                    long val = 0L;
                    for (int i = 0; i < 8; i++) {
                        val = (val << 8) | (digest[i] & 0xFFL);
                    }
                    return val;
                }
            } catch (Throwable ignored) {
            }
        }
        return new SecureRandom().nextLong();
    }

    private static boolean isUsableSecureAndroidId(String androidId) {
        if (androidId == null) return false;
        String t = androidId.trim();
        if (t.isEmpty() || "9774d56d682e549c".equalsIgnoreCase(t)) {
            return false;
        }
        for (int i = 0; i < t.length(); i++) {
            if (t.charAt(i) != '0') {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidNonZeroGsfId(String value) {
        if (value == null) return false;
        String t = value.trim();
        if (t.isEmpty()) return false;
        try {
            return Long.parseLong(t) > 0L;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static String suffix4(String value) {
        if (value == null || value.isEmpty()) return "none";
        return value.length() <= 4 ? value : value.substring(value.length() - 4);
    }

    private static void closeQuietly(Cursor cursor) {
        if (cursor == null) return;
        try {
            cursor.close();
        } catch (Throwable ignored) {
        }
    }

    // endregion

    private static void registerMissingMicroGPrompt(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private boolean promptedThisSession;

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null || promptedThisSession) return;
                if (isExcludedActivity(activity)) return;
                MAIN.postDelayed(() -> maybePrompt(activity), 700);
            }

            private void maybePrompt(Activity activity) {
                if (promptedThisSession || activity.isFinishing()
                        || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                    return;
                }
                if (getPackageInfoQuietly(activity, GMS_PACKAGE) != null) {
                    return;
                }
                SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                long now = System.currentTimeMillis();
                if (now - prefs.getLong(KEY_LAST_PROMPT_MS, 0L) < PROMPT_COOLDOWN_MS) {
                    return;
                }
                promptedThisSession = true;
                prefs.edit().putLong(KEY_LAST_PROMPT_MS, now).apply();

                boolean legacyInstalled = getPackageInfoQuietly(activity, LEGACY_GMS_PACKAGE) != null;
                String msg = "Patched Google Voice now requires Morphe MicroG 8 (" + GMS_PACKAGE + ").";
                if (legacyInstalled) {
                    msg += "\n\nLegacy MicroG 7 (" + LEGACY_GMS_PACKAGE + ") was detected on this device, "
                            + "which is no longer used by this build. Install Morphe MicroG 8 to sign in "
                            + "and receive notifications, and you can clean up old MicroG 7 exemptions in Patch settings.";
                } else {
                    msg += "\n\nInstall Morphe MicroG 8 to sign in and receive Google Voice calls and texts.";
                }

                try {
                    new AlertDialog.Builder(activity)
                            .setTitle("Install Morphe MicroG 8")
                            .setMessage(msg)
                            .setPositiveButton("Download", (d, w) -> {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD_URL));
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    activity.startActivity(intent);
                                } catch (Throwable t) {
                                    Log.e(TAG, "Could not open MicroG download URL", t);
                                }
                            })
                            .setNegativeButton("Later", null)
                            .show();
                } catch (Throwable t) {
                    Log.e(TAG, "Could not show missing Morphe MicroG 8 dialog", t);
                }
            }

            private boolean isExcludedActivity(Activity activity) {
                String name = activity.getClass().getName();
                return name.startsWith("com.google.android.apps.voice.voip.")
                        || name.contains("VoipCall")
                        || name.equals("app.flip.emergency.PatchSettingsActivity")
                        || name.equals("app.flip.emergency.EmergencyDialActivity")
                        || name.equals("app.flip.voicedialer.extension.DialActivity")
                        || name.equals("app.flip.voicedialer.extension.InCallActivity");
            }

            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    @SuppressWarnings("deprecation")
    private static PackageInfo getPackageInfoQuietly(Context ctx, String packageName) {
        try {
            PackageManager pm = ctx.getPackageManager();
            if (Build.VERSION.SDK_INT >= 33) {
                return pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0));
            }
            return pm.getPackageInfo(packageName, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
