package org.ungoogled.car;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import com.wazemod.api.IWazeModData;

/**
 * Whether Maps is allowed to read the data of Waze Mod: asks the service once (a short bind) and says what it
 * answered. Nothing is registered, so it never makes the app ask the user anything.
 */
public final class AccessCheck {
    private AccessCheck() {
    }

    public static final int NOT_INSTALLED = 0, NOT_ALLOWED = 1, ALLOWED = 2, UNREACHABLE = 3;

    /** Waze Mod is installed, but this version has no Data API (it came with V14). */
    public static final int NO_DATA_API = 6;

    /** "package version" of the Data API host, or of an installed Waze without the API. */
    public static String wazeInstalled(Context context) {
        String selected = WazeModSource.selected(context);
        if (!selected.isEmpty()) return installed(context, selected);
        String host = WazeModSource.host(context);
        if (host != null) return installed(context, host);
        for (String pkg : WazeModSource.PACKAGES) {
            String found = installed(context, pkg);
            if (found != null) return found;
        }
        return null;
    }

    private static String installed(Context context, String pkg) {
        try {
            return pkg + " " + context.getPackageManager().getPackageInfo(pkg, 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException | RuntimeException e) {
            return null;
        }
    }

    public interface Result {
        /** One of the constants above. Called on the main thread. */
        void onResult(int access);
    }

    private static final long TIMEOUT_MS = 3000;

    /** Waze Mod's Data API refuses a snapshot to an app the user has not allowed (a SecurityException). */
    public static void waze(Context context, Result result) {
        Context app = context.getApplicationContext();
        String host = WazeModSource.host(app);
        if (host == null) {
            result.onResult(wazeInstalled(app) != null ? NO_DATA_API : NOT_INSTALLED);
            return;
        }
        if (WazeModSource.VIETMAP.equals(host)) {
            result.onResult(VietmapWidget.allowed(app) ? ALLOWED : NOT_ALLOWED);
            return;
        }
        if (WazeModSource.DUOAUTO.equals(host)) {
            result.onResult(CarHubAccount.signedIn(app) ? ALLOWED : NOT_ALLOWED);
            return;
        }
        ask(app, WazeModSource.bind(host), binder -> {
            IWazeModData api = IWazeModData.Stub.asInterface(binder);
            try {
                if (api.getApiVersion() < 1) return UNREACHABLE;
                Bundle snapshot = api.getSnapshot();
                return snapshot != null && !snapshot.isEmpty() ? ALLOWED : UNREACHABLE;
            } catch (SecurityException e) {
                return NOT_ALLOWED;
            } catch (android.os.RemoteException | RuntimeException e) {
                return UNREACHABLE;
            }
        }, result);
    }


    private interface Query {
        int run(IBinder binder);
    }

    /** Binds [intent], runs [query] on the service's binder off the main thread, and reports to [result]. */
    private static void ask(Context app, Intent intent, Query query, Result result) {
        Handler main = new Handler(Looper.getMainLooper());
        boolean[] done = {false};
        ServiceConnection[] connection = new ServiceConnection[1];
        Result once = access -> main.post(() -> {
            if (done[0]) return;
            done[0] = true;
            try {
                app.unbindService(connection[0]);
            } catch (RuntimeException ignored) {
            }
            result.onResult(access);
        });
        connection[0] = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder binder) {
                new Thread(() -> once.onResult(query.run(binder)), "UA-access").start();
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
            }

            @Override
            public void onNullBinding(ComponentName name) {
                once.onResult(UNREACHABLE);
            }

            @Override
            public void onBindingDied(ComponentName name) {
                once.onResult(UNREACHABLE);
            }
        };
        boolean bound;
        try {
            bound = app.bindService(intent, connection[0], Context.BIND_AUTO_CREATE);
        } catch (SecurityException e) {
            bound = false;
        }
        if (!bound) {
            Log.i("UA-ACCESS", "cannot bind " + intent.getAction());
            done[0] = true;
            try {
                app.unbindService(connection[0]);
            } catch (RuntimeException ignored) {
            }
            result.onResult(UNREACHABLE);
            return;
        }
        main.postDelayed(() -> once.onResult(UNREACHABLE), TIMEOUT_MS);
    }
}
