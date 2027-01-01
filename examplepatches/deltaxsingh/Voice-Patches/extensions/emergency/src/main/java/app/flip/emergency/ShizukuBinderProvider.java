package app.flip.emergency;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;

import moe.shizuku.api.BinderContainer;

/**
 * Receives the privileged IBinder from Shizuku server (authority: "<packageName>.shizuku")
 * and handles proactive one-time setup prompts for CALL_PHONE and optional Shizuku permission.
 */
public class ShizukuBinderProvider extends ContentProvider {
    private static final String TAG = "MorpheEmergencyProvider";
    private static final String PREFS = "morphe_emergency";
    private static final String KEY_ASKED_CALL_PHONE = "asked_call_phone";
    private static final String KEY_ASKED_SHIZUKU = "asked_shizuku";
    private static final long PROMPT_COOLDOWN_MS = 24L * 60 * 60 * 1000;
    private static final int REQ_CALL_PHONE = 9110;
    private static final int REQ_SHIZUKU = 9111;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    @Override
    public void attachInfo(Context context, ProviderInfo info) {
        super.attachInfo(context, info);
        if (info != null) {
            if (info.multiprocess) {
                throw new IllegalStateException("android:multiprocess must be false");
            }
            if (!info.exported) {
                throw new IllegalStateException("android:exported must be true");
            }
        }
    }

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            EmergencyCallHandler.init(ctx);
            CallReliabilityManager.init(ctx);
            PatchSettings.registerLauncherShortcut(ctx);
            Application app = ctx instanceof Application
                    ? (Application) ctx
                    : (ctx.getApplicationContext() instanceof Application
                            ? (Application) ctx.getApplicationContext()
                            : null);
            if (app != null) {
                registerPermissionPrompts(app);
            }
        }
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (method == null) return null;
        if ("ping".equals(method)) {
            return new Bundle();
        }
        Context ctx = getContext();
        if (ShizukuBridge.METHOD_SEND_BINDER.equals(method)) {
            if (extras == null || ctx == null) return new Bundle();
            try {
                BinderContainer container = ShizukuBridge.readBinderContainer(extras);
                if (container != null && container.binder != null) {
                    Log.w(TAG, "Received Shizuku binder via sendBinder");
                    ShizukuBridge.onBinderReceived(container.binder, ctx.getPackageName());
                }
            } catch (Throwable t) {
                Log.e(TAG, "Failed handling sendBinder", t);
            }
            return new Bundle();
        }
        if (ShizukuBridge.METHOD_GET_BINDER.equals(method)) {
            IBinder b = ShizukuBridge.getBinder();
            if (b == null) return null;
            Bundle reply = new Bundle();
            reply.putParcelable(ShizukuBridge.EXTRA_BINDER, new BinderContainer(b));
            return reply;
        }
        return null;
    }

    private static void registerPermissionPrompts(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private boolean promptedCallPhoneThisSession;
            private boolean promptedShizukuThisSession;

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                if (isVoipCallActivity(activity)) return;
                PatchSettings.attachSettingsEntryIfNeeded(activity);
                CallReliabilityManager.onAppForegrounded(activity);
                if (isExcludedActivity(activity)) return;
                // Delay briefly so Shizuku's sendBinder handshake has time to arrive on cold start
                // and so the activity window is ready.
                MAIN.postDelayed(() -> maybePrompt(activity), 600);
            }

            private void maybePrompt(Activity activity) {
                if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                    return;
                }
                if (maybePromptCallPhone(activity)) {
                    return;
                }
                maybePromptShizuku(activity);
            }

            private boolean maybePromptCallPhone(Activity activity) {
                if (promptedCallPhoneThisSession || Build.VERSION.SDK_INT < 23) return false;
                if (!PatchSettings.isEmergencyPatchInstalled(activity)
                        || !PatchSettings.isEmergencyEnabled(activity)) {
                    return false;
                }
                java.util.List<String> missingPhone =
                        CallReliabilityManager.getMissingPhoneGroupPermissions(activity);
                if (missingPhone.isEmpty()) {
                    return false;
                }
                SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                long now = System.currentTimeMillis();
                if (now - prefs.getLong(KEY_ASKED_CALL_PHONE, 0) < PROMPT_COOLDOWN_MS) {
                    return false;
                }
                promptedCallPhoneThisSession = true;
                prefs.edit().putLong(KEY_ASKED_CALL_PHONE, now).apply();
                final String[] toRequest = missingPhone.toArray(new String[0]);
                try {
                    new AlertDialog.Builder(activity)
                            .setTitle("Allow Phone permissions")
                            .setMessage("Google Voice needs all Phone permissions (calling, phone state, and "
                                    + "phone numbers) to receive incoming calls and place 911 / emergency calls "
                                    + "directly over your cellular network without delay.")
                            .setPositiveButton("Allow", (d, w) -> {
                                try {
                                    activity.requestPermissions(toRequest, REQ_CALL_PHONE);
                                } catch (Throwable t) {
                                    openAppSettings(activity);
                                }
                            })
                            .setNegativeButton("Later", null)
                            .show();
                    return true;
                } catch (Throwable t) {
                    Log.e(TAG, "Could not show Phone permissions prompt", t);
                    return false;
                }
            }

            private void maybePromptShizuku(Activity activity) {
                if (promptedShizukuThisSession) return;
                boolean emergencyActive = PatchSettings.isEmergencyPatchInstalled(activity)
                        && PatchSettings.isEmergencyEnabled(activity);
                boolean reliabilityAvailable = PatchSettings.isPatchSettingsInstalled(activity);
                if (!emergencyActive && !reliabilityAvailable) {
                    return;
                }
                if (!ShizukuBridge.isRunning(activity) || ShizukuBridge.isAuthorized(activity)) {
                    return;
                }
                SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                long now = System.currentTimeMillis();
                if (now - prefs.getLong(KEY_ASKED_SHIZUKU, 0) < PROMPT_COOLDOWN_MS) {
                    return;
                }
                promptedShizukuThisSession = true;
                prefs.edit().putLong(KEY_ASKED_SHIZUKU, now).apply();
                String title;
                String msg;
                if (emergencyActive && reliabilityAvailable) {
                    title = "Enable Shizuku for Voice";
                    msg = "Shizuku is running on this device. Granting permission enables one-tap Call "
                            + "Reliability setup (Doze/background exemptions for Patched Voice & Morphe MicroG 8, "
                            + "Native Watchdog) and Shizuku 911 emergency backup.";
                } else if (reliabilityAvailable) {
                    title = "Enable Shizuku for Call Reliability";
                    msg = "Shizuku is running on this device. Granting permission enables one-tap Call "
                            + "Reliability setup (exemptions for Patched Voice & Morphe MicroG 8) and the "
                            + "zero-polling Native Watchdog.";
                } else {
                    title = "Enable Shizuku emergency backup";
                    msg = "Shizuku is running on this device. Granting permission lets Google Voice use "
                            + "Shizuku as an automatic backup if Android blocks direct 911 call placement.";
                }
                try {
                    new AlertDialog.Builder(activity)
                            .setTitle(title)
                            .setMessage(msg)
                            .setPositiveButton("Authorize", (d, w) ->
                                    ShizukuBridge.requestPermission(activity, REQ_SHIZUKU))
                            .setNegativeButton("Later", null)
                            .show();
                } catch (Throwable t) {
                    Log.e(TAG, "Could not show Shizuku prompt", t);
                }
            }

            private boolean isVoipCallActivity(Activity activity) {
                String name = activity.getClass().getName();
                return name.startsWith("com.google.android.apps.voice.voip.")
                        || name.contains("VoipCall")
                        || name.equals("app.flip.voicedialer.extension.InCallActivity");
            }

            private boolean isExcludedActivity(Activity activity) {
                String name = activity.getClass().getName();
                return isVoipCallActivity(activity)
                        || name.equals("app.flip.emergency.PatchSettingsActivity")
                        || name.equals("app.flip.emergency.EmergencyDialActivity")
                        || name.equals("app.flip.voicedialer.extension.DialActivity");
            }

            private void openAppSettings(Activity activity) {
                try {
                    activity.startActivity(new Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + activity.getPackageName())));
                } catch (Throwable t) {
                    Log.e(TAG, "Could not open app settings", t);
                }
            }

            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
