package app.geminipatch.extension;

import android.Manifest;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.app.DialogFragment;
import android.app.FragmentManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.SystemClock;
import android.util.Log;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Runtime code merged into Google; no dependency on the patcher's runtime. */
public final class MicrogPermissions {
    private static final String EXTENDED = "app.revanced.gms.EXTENDED_ACCESS";
    private static final String PROVIDER = "app.revanced.android.gms";
    private static final String ACCOUNT_TYPE = "app.revanced";
    private static final String AUTH_SERVICE_CLASS = "com.google.android.gms.auth.GetToken";
    private static final String AUTH_SERVICE_INTERFACE = "com.google.android.auth.IAuthManagerService";
    private static final int TRANSACTION_REQUEST_GOOGLE_ACCOUNTS_ACCESS = 8;
    private static final long MIN_SYNC_INTERVAL_MS = 2000L;
    private static final String PREFS = "morphe_microg_permissions";
    private static final String DECIDED = "explanation_decided_v1";
    private static final String TAG = "morphe.microg.account.permissions";
    private static final String LOG_TAG = "MorpheMicrogAccounts";

    private static final AtomicBoolean CALLBACKS_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean SYNC_IN_FLIGHT = new AtomicBoolean(false);
    private static volatile long lastSyncElapsedMs = 0L;

    private MicrogPermissions() {}

    private static boolean canSyncAccountVisibility(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            if (!pm.getApplicationInfo(PROVIDER, 0).enabled) return false;
            try {
                PermissionInfo permission = pm.getPermissionInfo(EXTENDED, 0);
                if (PROVIDER.equals(permission.packageName)
                        && (permission.protectionLevel & PermissionInfo.PROTECTION_MASK_BASE)
                        == PermissionInfo.PROTECTION_DANGEROUS
                        && context.checkSelfPermission(EXTENDED) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            } catch (PackageManager.NameNotFoundException ignored) {
                // Allow non-dangerous or legacy microG builds without EXTENDED_ACCESS.
            }
            return true;
        } catch (Throwable unavailable) {
            return false;
        }
    }

    private static void registerVisibilitySync(Activity activity) {
        Application application = activity.getApplication();
        if (application == null || !CALLBACKS_REGISTERED.compareAndSet(false, true)) return;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle savedInstanceState) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {
                syncAccountVisibilityAsync(a);
            }
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    /**
     * Request Android 8+ AccountManager visibility for all microG accounts so secondary accounts
     * added to microG are visible to AccountManager.getAccountsByType() during account switching.
     */
    private static void syncAccountVisibilityAsync(Context context) {
        if (context == null) return;
        final Context appContext = context.getApplicationContext();
        if (appContext == null || !canSyncAccountVisibility(appContext)) return;
        long now = SystemClock.elapsedRealtime();
        long prev = lastSyncElapsedMs;
        if (prev != 0L && now - prev < MIN_SYNC_INTERVAL_MS) return;
        if (!SYNC_IN_FLIGHT.compareAndSet(false, true)) return;
        try {
            Thread worker = new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        syncAccountVisibilityBlocking(appContext);
                    } finally {
                        lastSyncElapsedMs = SystemClock.elapsedRealtime();
                        SYNC_IN_FLIGHT.set(false);
                    }
                }
            }, "morphe-account-visibility");
            worker.setDaemon(true);
            worker.start();
        } catch (Throwable t) {
            SYNC_IN_FLIGHT.set(false);
            Log.w(LOG_TAG, "Failed to start account visibility sync", t);
        }
    }

    private static void syncAccountVisibilityBlocking(Context appContext) {
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<IBinder> binderRef = new AtomicReference<>();
        final ServiceConnection conn = new ServiceConnection() {
            @Override public void onServiceConnected(ComponentName name, IBinder service) {
                binderRef.set(service);
                latch.countDown();
            }
            @Override public void onServiceDisconnected(ComponentName name) {
                latch.countDown();
            }
            @Override public void onBindingDied(ComponentName name) {
                latch.countDown();
            }
        };
        boolean bound = false;
        try {
            AccountManager am = AccountManager.get(appContext);
            int beforeCount = am.getAccountsByType(ACCOUNT_TYPE).length;
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(PROVIDER, AUTH_SERVICE_CLASS));
            bound = appContext.bindService(intent, conn, Context.BIND_AUTO_CREATE);
            if (!bound) {
                Log.w(LOG_TAG, "Unable to bind to microG auth service");
                return;
            }
            if (!latch.await(3L, TimeUnit.SECONDS)) {
                Log.w(LOG_TAG, "Timed out binding to microG auth service");
                return;
            }
            IBinder binder = binderRef.get();
            if (binder == null) return;
            String pkg = appContext.getPackageName();
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            String error = null;
            try {
                data.writeInterfaceToken(AUTH_SERVICE_INTERFACE);
                data.writeString(pkg);
                binder.transact(TRANSACTION_REQUEST_GOOGLE_ACCOUNTS_ACCESS, data, reply, 0);
                reply.readException();
                if (reply.readInt() != 0) {
                    Bundle result = Bundle.CREATOR.createFromParcel(reply);
                    if (result != null) error = result.getString("Error");
                }
            } finally {
                data.recycle();
                reply.recycle();
            }
            int afterCount = am.getAccountsByType(ACCOUNT_TYPE).length;
            if (afterCount != beforeCount) {
                Log.i(LOG_TAG, "Synced microG account visibility for " + pkg
                        + ": " + beforeCount + " -> " + afterCount + " (status=" + error + ")");
            }
        } catch (Throwable t) {
            Log.w(LOG_TAG, "Account visibility sync failed", t);
        } finally {
            if (bound) {
                try {
                    appContext.unbindService(conn);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String[] missingPermissions(Activity activity) {
        try {
            if (!activity.getPackageManager().getApplicationInfo(PROVIDER, 0).enabled) return new String[0];
            PermissionInfo permission = activity.getPackageManager().getPermissionInfo(EXTENDED, 0);
            if (!PROVIDER.equals(permission.packageName)
                    || (permission.protectionLevel & PermissionInfo.PROTECTION_MASK_BASE)
                    != PermissionInfo.PROTECTION_DANGEROUS) return new String[0];
        } catch (PackageManager.NameNotFoundException unavailable) {
            // Retry on a later launch after microG is installed in this profile.
            return new String[0];
        }
        ArrayList<String> missing = new ArrayList<>();
        for (String permission : new String[] {Manifest.permission.GET_ACCOUNTS, EXTENDED}) {
            if (activity.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                missing.add(permission);
            }
        }
        return missing.toArray(new String[0]);
    }

    public static void onCreate(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        registerVisibilitySync(activity);
        syncAccountVisibilityAsync(activity);
        if (missingPermissions(activity).length == 0
                || activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(DECIDED, false)) return;
        FragmentManager manager = activity.getFragmentManager();
        if (!manager.isDestroyed() && !manager.isStateSaved() && manager.findFragmentByTag(TAG) == null) {
            new PermissionDialog().show(manager, TAG);
        }
    }

    /** Native DialogFragment handles rotation and activity destruction. */
    public static final class PermissionDialog extends DialogFragment implements DialogInterface.OnClickListener {
        public PermissionDialog() {}

        @Override public void onStart() {
            super.onStart();
            Activity activity = getActivity();
            if (activity == null || missingPermissions(activity).length == 0
                    || activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(DECIDED, false)) {
                dismissAllowingStateLoss();
            }
        }

        @Override public Dialog onCreateDialog(Bundle savedInstanceState) {
            String lang = Locale.getDefault().getLanguage();
            String title;
            String message;
            String positive;
            String negative;
            if ("ko".equals(lang)) {
                title = "Gemini 계정 접근 권한";
                message = "microG를 통해 Google 계정을 사용하기 위해 다음 화면에서 권한을 요청합니다. 시스템에 '연락처' 또는 '알 수 없는 작업'으로 표시될 수 있으나 계정 로그인에 필요한 권한입니다. 나중에 앱 정보에서도 변경할 수 있습니다.";
                positive = "계속";
                negative = "나중에";
            } else if ("ja".equals(lang)) {
                title = "Geminiのアカウントへのアクセス";
                message = "microGでGoogleアカウントを使うために、次の画面で権限を確認します。「連絡先」や「不明な操作」と表示される場合がありますが、この設定で求めるのはアカウントへのアクセスです。後で許可する場合は、Androidのアプリ情報から権限を変更できます。";
                positive = "次へ";
                negative = "後で";
            } else {
                title = "Account access for Gemini";
                message = "The next screens ask for access to your Google account through microG. Android may call these permissions Contacts and an unknown action. This setup requests account access. You can choose Not now and change permissions later in Android app info.";
                positive = "Continue";
                negative = "Not now";
            }
            return new AlertDialog.Builder(getActivity())
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(positive, this)
                    .setNegativeButton(negative, this)
                    .create();
        }

        private void rememberDecision() {
            Activity activity = getActivity();
            if (activity != null) activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putBoolean(DECIDED, true).apply();
        }

        @Override public void onClick(DialogInterface dialog, int which) {
            rememberDecision();
            Activity activity = getActivity();
            if (which == DialogInterface.BUTTON_POSITIVE && activity != null
                    && !activity.isFinishing() && !activity.isDestroyed()) {
                String[] missing = missingPermissions(activity);
                if (missing.length != 0) activity.requestPermissions(missing, 0x6d47);
            }
        }

        @Override public void onCancel(DialogInterface dialog) {
            rememberDecision();
            super.onCancel(dialog);
        }
    }
}
