package app.geminipatch.extension;

import android.Manifest;
import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;

/** Refresh visibility for this caller only. No account list or credentials are read here. */
public final class AccountRefresh extends Fragment {
    private static final String TAG = "gemini.microg.visibility";
    private static final String PROVIDER = "app.revanced.android.gms";
    private static final String ACCESS = "app.revanced.gms.EXTENDED_ACCESS";
    private static final String CONTRACT = "com.google.android.auth.IAuthManagerService";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static long retryAt;
    private static Request active;

    public AccountRefresh() {}

    static void install(Activity screen) {
        if (screen.isDestroyed() || screen.isFinishing()) return;
        FragmentManager manager = screen.getFragmentManager();
        if (!manager.isStateSaved() && !manager.isDestroyed() && manager.findFragmentByTag(TAG) == null)
            manager.beginTransaction().add(new AccountRefresh(), TAG).commit();
    }

    @Override public void onResume() {
        super.onResume();
        Context app = getActivity().getApplicationContext();
        if (active != null || SystemClock.elapsedRealtime() < retryAt || !allowed(app)) return;
        Intent endpoint = new Intent().setClassName(PROVIDER, "com.google.android.gms.auth.GetToken");
        Request pending = new Request(app);
        active = pending;
        try {
            if (app.bindService(endpoint, pending, Context.BIND_AUTO_CREATE)) {
                MAIN.postDelayed(pending, 5000);
                return;
            }
        } catch (RuntimeException ignored) {
            // The provider can be updated while the screen is opening.
        }
        pending.run();
    }

    private static boolean allowed(Context app) {
        try {
            return "com.google.android.googlequicksearchbox.morphe".equals(app.getPackageName())
                    && app.checkSelfPermission(Manifest.permission.GET_ACCOUNTS) == PackageManager.PERMISSION_GRANTED
                    && app.checkSelfPermission(ACCESS) == PackageManager.PERMISSION_GRANTED
                    && PROVIDER.equals(app.getPackageManager().getPermissionInfo(ACCESS, 0).packageName)
                    && app.getPackageManager().getApplicationInfo(PROVIDER, 0).enabled;
        } catch (PackageManager.NameNotFoundException | RuntimeException e) {
            return false;
        }
    }

    private static final class Request implements ServiceConnection, Runnable {
        private final Context app;
        private volatile boolean closed;

        Request(Context app) { this.app = app; }

        @Override public void onServiceConnected(ComponentName component, IBinder service) {
            if (closed || !PROVIDER.equals(component.getPackageName())) return;
            new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        if (!closed && allowed(app) && CONTRACT.equals(service.getInterfaceDescriptor()))
                            refresh(service);
                    } catch (RemoteException | RuntimeException ignored) {
                        // Unsupported implementation. Leave the current selection intact.
                    } finally {
                        MAIN.post(Request.this);
                    }
                }
            }, "Gemini-account-refresh").start();
        }

        // MicroG-RE IAuthManagerService.aidl: requestGoogleAccountsAccess(String packageName) = 7.
        private void refresh(IBinder service) throws RemoteException {
            Parcel request = Parcel.obtain();
            Parcel response = Parcel.obtain();
            try {
                request.writeInterfaceToken(CONTRACT);
                request.writeString(app.getPackageName());
                if (!closed && service.transact(IBinder.FIRST_CALL_TRANSACTION + 7, request, response, 0))
                    response.readException();
            } finally {
                response.recycle();
                request.recycle();
            }
        }

        @Override public void onServiceDisconnected(ComponentName name) { run(); }
        @Override public void onNullBinding(ComponentName name) { run(); }
        @Override public void onBindingDied(ComponentName name) { run(); }

        @Override public void run() {
            if (closed) return;
            closed = true;
            MAIN.removeCallbacks(this);
            if (active == this) active = null;
            retryAt = SystemClock.elapsedRealtime() + 3000;
            try { app.unbindService(this); } catch (RuntimeException ignored) {}
        }
    }
}
