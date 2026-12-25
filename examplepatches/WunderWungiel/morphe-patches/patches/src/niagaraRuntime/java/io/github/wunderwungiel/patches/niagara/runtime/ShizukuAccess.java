package io.github.wunderwungiel.patches.niagara.runtime;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.util.Log;

import rikka.shizuku.Shizuku;

/** Asks for Shizuku and runs single calls to {@link ShellService} as the shell user. For the main thread. */
final class ShizukuAccess {
    private static final String TAG = "NiagaraShizuku";
    private static final String PREFERENCES = "wunder_close_to_icon";
    private static final String ASKED = "asked_for_shizuku";
    /** Gives up on Shizuku starting the service. */
    private static final long TIMEOUT_MS = 10_000;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    interface Arguments {
        void write(Parcel data);
    }

    interface Result {
        /** Called once, on the main thread. {@code reached} is false if Shizuku never started the service. */
        void onResult(boolean success, boolean reached);
    }

    private ShizukuAccess() {
    }

    /** Asks for the permission once; later it can be changed in the Shizuku app. */
    static boolean isGranted(Context context) {
        if (!Shizuku.pingBinder() || Shizuku.isPreV11()) {
            return false;
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            return true;
        }
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(ASKED, false)) {
            preferences.edit().putBoolean(ASKED, true).apply();
            Shizuku.requestPermission(0);
        }
        return false;
    }

    /** Starts a service process, makes one call and stops the process. */
    static void call(Context context, int code, Arguments arguments, Result result) {
        // Calls may overlap, and stopping one must not stop the other.
        String name = "shell_" + code;
        Shizuku.UserServiceArgs service = new Shizuku.UserServiceArgs(
                new ComponentName(context.getPackageName(), ShellService.class.getName()))
                .daemon(false).tag(name).processNameSuffix(name).version(1);
        Call call = new Call(service, code, arguments, result);
        HANDLER.postAtTime(() -> call.finish(false), call, SystemClock.uptimeMillis() + TIMEOUT_MS);
        try {
            Shizuku.bindUserService(service, call);
        } catch (Throwable error) {
            Log.w(TAG, "Cannot start the service", error);
            call.finish(false);
        }
    }

    private static final class Call implements ServiceConnection {
        private final Shizuku.UserServiceArgs service;
        private final int code;
        private final Arguments arguments;
        private final Result result;
        private boolean started;
        private boolean finished;

        Call(Shizuku.UserServiceArgs service, int code, Arguments arguments, Result result) {
            this.service = service;
            this.code = code;
            this.arguments = arguments;
            this.result = result;
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (started || finished) {
                return;
            }
            started = true;
            // The service may wait for others, so keep that off the main thread.
            new Thread(() -> {
                boolean success = transact(binder);
                HANDLER.post(() -> finish(success));
            }, TAG).start();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }

        private void finish(boolean success) {
            if (finished) {
                return;
            }
            finished = true;
            HANDLER.removeCallbacksAndMessages(this);
            try {
                Shizuku.unbindUserService(service, this, true);
            } catch (Throwable error) {
                Log.w(TAG, "Cannot stop the service", error);
            }
            result.onResult(success, started);
        }

        private boolean transact(IBinder binder) {
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                data.writeInterfaceToken(ShellService.DESCRIPTOR);
                arguments.write(data);
                binder.transact(code, data, reply, 0);
                reply.readException();
                return true;
            } catch (Throwable error) {
                Log.w(TAG, "Call " + code + " failed", error);
                return false;
            } finally {
                data.recycle();
                reply.recycle();
            }
        }
    }
}
