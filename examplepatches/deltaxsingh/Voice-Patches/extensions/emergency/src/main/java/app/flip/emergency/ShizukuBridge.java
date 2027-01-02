package app.flip.emergency;

import android.content.Context;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import moe.shizuku.api.BinderContainer;

/**
 * Minimal, zero-dependency Shizuku v11-v13+ binder client for emergency call fallbacks.
 * Talks directly to moe.shizuku.server.IShizukuService over Binder without bundling external libraries.
 */
public final class ShizukuBridge {
    private static final String TAG = "MorpheEmergencyShizuku";

    static final String EXTRA_BINDER = "moe.shizuku.privileged.api.intent.extra.BINDER";
    static final String METHOD_SEND_BINDER = "sendBinder";
    static final String METHOD_GET_BINDER = "getBinder";

    private static final String SERVICE_DESCRIPTOR = "moe.shizuku.server.IShizukuService";
    private static final String APP_DESCRIPTOR = "moe.shizuku.server.IShizukuApplication";
    private static final String PROCESS_DESCRIPTOR = "moe.shizuku.server.IRemoteProcess";

    private static final int SERVER_API_VERSION = 13;

    // IShizukuService transaction codes (FIRST_CALL_TRANSACTION = 1 + AIDL explicit id).
    private static final int TX_NEW_PROCESS = IBinder.FIRST_CALL_TRANSACTION + 7;            // 8
    private static final int TX_ATTACH_APP_V11 = 14;
    private static final int TX_REQUEST_PERMISSION = IBinder.FIRST_CALL_TRANSACTION + 14;    // 15
    private static final int TX_CHECK_SELF_PERMISSION = IBinder.FIRST_CALL_TRANSACTION + 15; // 16
    private static final int TX_ATTACH_APP_V13 = IBinder.FIRST_CALL_TRANSACTION + 17;        // 18

    // IShizukuApplication transaction codes (oneway).
    private static final int APP_TX_BIND_APPLICATION = IBinder.FIRST_CALL_TRANSACTION + 1;   // 2
    private static final int APP_TX_DISPATCH_PERMISSION = IBinder.FIRST_CALL_TRANSACTION + 2;// 3

    // IRemoteProcess transaction codes (implicit sequential ids from FIRST_CALL_TRANSACTION).
    private static final int PROC_TX_GET_INPUT_STREAM = IBinder.FIRST_CALL_TRANSACTION + 1;  // 2
    private static final int PROC_TX_GET_ERROR_STREAM = IBinder.FIRST_CALL_TRANSACTION + 2;  // 3
    private static final int PROC_TX_WAIT_FOR = IBinder.FIRST_CALL_TRANSACTION + 3;          // 4
    private static final int PROC_TX_EXIT_VALUE = IBinder.FIRST_CALL_TRANSACTION + 4;        // 5
    private static final int PROC_TX_DESTROY = IBinder.FIRST_CALL_TRANSACTION + 5;           // 6
    private static final int PROC_TX_WAIT_FOR_TIMEOUT = IBinder.FIRST_CALL_TRANSACTION + 7;  // 8

    private static final String KEY_ATTACH_PACKAGE_NAME = "shizuku:attach-package-name";
    private static final String KEY_ATTACH_API_VERSION = "shizuku:attach-api-version";
    private static final String KEY_REPLY_UID = "shizuku:attach-reply-uid";
    private static final String KEY_REPLY_VERSION = "shizuku:attach-reply-version";
    private static final String KEY_REPLY_GRANTED = "shizuku:attach-reply-permission-granted";
    private static final String KEY_PERMISSION_ALLOWED = "shizuku:request-permission-reply-allowed";

    private static final Object LOCK = new Object();
    private static final List<Runnable> AUTHORIZED_LISTENERS = new CopyOnWriteArrayList<>();
    private static volatile IBinder serviceBinder;
    private static volatile int serverUid = -1;
    private static volatile int serverVersion = -1;
    private static volatile boolean permissionGranted;
    private static volatile boolean binderAttached;

    private static final IBinder.DeathRecipient DEATH_RECIPIENT = () -> {
        Log.w(TAG, "Shizuku binder died");
        clearBinder();
    };

    private static final Binder APPLICATION_CALLBACK = new Binder() {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == APP_TX_BIND_APPLICATION) {
                data.enforceInterface(APP_DESCRIPTOR);
                Bundle b = data.readInt() != 0 ? Bundle.CREATOR.createFromParcel(data) : null;
                if (b != null) {
                    serverUid = b.getInt(KEY_REPLY_UID, -1);
                    serverVersion = b.getInt(KEY_REPLY_VERSION, -1);
                    permissionGranted = b.getBoolean(KEY_REPLY_GRANTED, false);
                    binderAttached = true;
                    Log.w(TAG, "Shizuku bound: uid=" + serverUid + " v" + serverVersion + " granted=" + permissionGranted);
                    if (permissionGranted) {
                        notifyAuthorizedListeners();
                    }
                }
                return true;
            }
            if (code == APP_TX_DISPATCH_PERMISSION) {
                data.enforceInterface(APP_DESCRIPTOR);
                int requestCode = data.readInt();
                Bundle b = data.readInt() != 0 ? Bundle.CREATOR.createFromParcel(data) : null;
                boolean allowed = b != null && b.getBoolean(KEY_PERMISSION_ALLOWED, false);
                permissionGranted = allowed;
                Log.w(TAG, "Shizuku permission result req=" + requestCode + " allowed=" + allowed);
                if (allowed) {
                    notifyAuthorizedListeners();
                }
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    };

    private ShizukuBridge() {
    }

    public static final class ExecResult {
        public final int exitCode;
        public final String output;

        public ExecResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }

    public static void addOnAuthorizedListener(Runnable listener) {
        if (listener == null) return;
        AUTHORIZED_LISTENERS.add(listener);
        if (permissionGranted && getBinder() != null) {
            dispatchListenerAsync(listener);
        }
    }

    private static void notifyAuthorizedListeners() {
        for (Runnable listener : AUTHORIZED_LISTENERS) {
            dispatchListenerAsync(listener);
        }
    }

    private static void dispatchListenerAsync(final Runnable listener) {
        Thread t = new Thread(() -> {
            try {
                listener.run();
            } catch (Throwable tr) {
                Log.e(TAG, "Shizuku authorized listener failed", tr);
            }
        }, "MorpheShizukuHook");
        t.setDaemon(true);
        t.start();
    }

    private static void clearBinder() {
        synchronized (LOCK) {
            serviceBinder = null;
            serverUid = -1;
            serverVersion = -1;
            permissionGranted = false;
            binderAttached = false;
        }
    }

    static IBinder getBinder() {
        IBinder b = serviceBinder;
        return (b != null && b.pingBinder()) ? b : null;
    }

    static void onBinderReceived(IBinder newBinder, String packageName) {
        if (newBinder == null) {
            clearBinder();
            return;
        }
        synchronized (LOCK) {
            if (serviceBinder == newBinder && newBinder.pingBinder()) {
                return;
            }
            if (serviceBinder != null) {
                try {
                    serviceBinder.unlinkToDeath(DEATH_RECIPIENT, 0);
                } catch (Throwable ignored) {
                }
            }
            serviceBinder = newBinder;
            binderAttached = false;
            permissionGranted = false;
            try {
                newBinder.linkToDeath(DEATH_RECIPIENT, 0);
            } catch (Throwable t) {
                Log.w(TAG, "linkToDeath failed", t);
            }
        }
        try {
            if (!attachApplicationV13(newBinder, packageName)) {
                attachApplicationV11(newBinder, packageName);
            }
            binderAttached = true;
            Log.w(TAG, "Shizuku binder attached for " + packageName);
        } catch (Throwable t) {
            Log.e(TAG, "attachApplication failed", t);
        }
    }

    /** If this process didn't receive sendBinder directly, ask the provider process for the binder. */
    public static void ensureBinder(Context context) {
        if (getBinder() != null || context == null) return;
        try {
            Bundle reply = context.getContentResolver().call(
                    Uri.parse("content://" + context.getPackageName() + ".shizuku"),
                    METHOD_GET_BINDER, null, new Bundle());
            if (reply != null) {
                BinderContainer container = readBinderContainer(reply);
                if (container != null && container.binder != null) {
                    onBinderReceived(container.binder, context.getPackageName());
                }
            }
        } catch (Throwable t) {
            Log.d(TAG, "ensureBinder skipped: " + t.getMessage());
        }
    }

    @SuppressWarnings("deprecation")
    static BinderContainer readBinderContainer(Bundle bundle) {
        if (bundle == null) return null;
        bundle.setClassLoader(BinderContainer.class.getClassLoader());
        if (Build.VERSION.SDK_INT >= 33) {
            return bundle.getParcelable(EXTRA_BINDER, BinderContainer.class);
        }
        return bundle.getParcelable(EXTRA_BINDER);
    }

    public static boolean isRunning(Context context) {
        ensureBinder(context);
        return getBinder() != null;
    }

    public static boolean isAuthorized(Context context) {
        ensureBinder(context);
        IBinder b = getBinder();
        if (b == null) return false;
        if (permissionGranted) return true;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SERVICE_DESCRIPTOR);
            if (!b.transact(TX_CHECK_SELF_PERMISSION, data, reply, 0)) {
                return false;
            }
            reply.readException();
            permissionGranted = reply.readInt() != 0;
            return permissionGranted;
        } catch (Throwable t) {
            Log.w(TAG, "checkSelfPermission failed: " + t.getMessage());
            return false;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static boolean requestPermission(Context context, int requestCode) {
        ensureBinder(context);
        IBinder b = getBinder();
        if (b == null) return false;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SERVICE_DESCRIPTOR);
            data.writeInt(requestCode);
            boolean ok = b.transact(TX_REQUEST_PERMISSION, data, reply, 0);
            reply.readException();
            return ok;
        } catch (Throwable t) {
            Log.e(TAG, "requestPermission failed", t);
            return false;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    /** Executes a shell command via Shizuku's privileged shell/root server with a bounded timeout. */
    public static ExecResult exec(Context context, String[] cmd, long timeoutMs) {
        ensureBinder(context);
        IBinder b = getBinder();
        if (b == null) {
            return new ExecResult(-1, "Shizuku not running");
        }
        IBinder proc = null;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SERVICE_DESCRIPTOR);
            data.writeStringArray(cmd);
            data.writeStringArray(null);
            data.writeString(null);
            if (!b.transact(TX_NEW_PROCESS, data, reply, 0)) {
                return new ExecResult(-1, "newProcess transact failed");
            }
            reply.readException();
            proc = reply.readStrongBinder();
        } catch (Throwable t) {
            return new ExecResult(-1, "newProcess exception: " + t.getMessage());
        } finally {
            reply.recycle();
            data.recycle();
        }

        if (proc == null) {
            return new ExecResult(-1, "newProcess returned null");
        }

        final StringBuilder output = new StringBuilder();
        Thread outThread = drainStreamAsync(getProcessStream(proc, PROC_TX_GET_INPUT_STREAM), output);
        Thread errThread = drainStreamAsync(getProcessStream(proc, PROC_TX_GET_ERROR_STREAM), output);

        int exitCode = -1;
        try {
            boolean finished = waitForProcessTimeout(proc, timeoutMs);
            if (!finished) {
                destroyProcess(proc);
                return new ExecResult(-1, "timeout: " + output);
            }
            exitCode = getProcessExitValue(proc);
        } catch (Throwable t) {
            destroyProcess(proc);
            return new ExecResult(-1, "waitFor exception: " + t.getMessage());
        } finally {
            joinQuietly(outThread, 400);
            joinQuietly(errThread, 400);
        }
        return new ExecResult(exitCode, output.toString().trim());
    }

    /** Handle for a long-running streaming command (e.g. filtered logcat) started via Shizuku. */
    public static final class StreamingProcess {
        private final IBinder proc;
        private final InputStream inputStream;

        StreamingProcess(IBinder proc, ParcelFileDescriptor pfd) {
            this.proc = proc;
            this.inputStream = pfd != null ? new ParcelFileDescriptor.AutoCloseInputStream(pfd) : null;
        }

        public InputStream getInputStream() {
            return inputStream;
        }

        public void destroy() {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable ignored) {
                }
            }
            if (proc != null) {
                destroyProcess(proc);
            }
        }
    }

    /** Starts a privileged streaming process via Shizuku (returns null if unavailable/unauthorized). */
    public static StreamingProcess startStreamingProcess(Context context, String[] cmd) {
        if (context == null || cmd == null || cmd.length == 0) return null;
        if (!isRunning(context) || !isAuthorized(context)) return null;
        IBinder b = getBinder();
        if (b == null) return null;
        IBinder proc = null;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SERVICE_DESCRIPTOR);
            data.writeStringArray(cmd);
            data.writeStringArray(null);
            data.writeString(null);
            if (!b.transact(TX_NEW_PROCESS, data, reply, 0)) {
                return null;
            }
            reply.readException();
            proc = reply.readStrongBinder();
        } catch (Throwable t) {
            Log.w(TAG, "startStreamingProcess failed: " + t.getMessage());
            return null;
        } finally {
            reply.recycle();
            data.recycle();
        }
        if (proc == null) return null;
        ParcelFileDescriptor outPfd = getProcessStream(proc, PROC_TX_GET_INPUT_STREAM);
        if (outPfd == null) {
            destroyProcess(proc);
            return null;
        }
        return new StreamingProcess(proc, outPfd);
    }

    private static boolean attachApplicationV13(IBinder binder, String packageName) throws RemoteException {
        Bundle args = new Bundle();
        args.putInt(KEY_ATTACH_API_VERSION, SERVER_API_VERSION);
        args.putString(KEY_ATTACH_PACKAGE_NAME, packageName);

        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SERVICE_DESCRIPTOR);
            data.writeStrongBinder(APPLICATION_CALLBACK);
            data.writeInt(1);
            args.writeToParcel(data, 0);
            boolean result = binder.transact(TX_ATTACH_APP_V13, data, reply, 0);
            reply.readException();
            return result;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static boolean attachApplicationV11(IBinder binder, String packageName) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SERVICE_DESCRIPTOR);
            data.writeStrongBinder(APPLICATION_CALLBACK);
            data.writeString(packageName);
            boolean result = binder.transact(TX_ATTACH_APP_V11, data, reply, 0);
            reply.readException();
            return result;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static ParcelFileDescriptor getProcessStream(IBinder proc, int tx) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(PROCESS_DESCRIPTOR);
            if (!proc.transact(tx, data, reply, 0)) return null;
            reply.readException();
            return reply.readInt() != 0 ? ParcelFileDescriptor.CREATOR.createFromParcel(reply) : null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static boolean waitForProcessTimeout(IBinder proc, long timeoutMs) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(PROCESS_DESCRIPTOR);
            data.writeLong(timeoutMs);
            data.writeString(TimeUnit.MILLISECONDS.name());
            if (proc.transact(PROC_TX_WAIT_FOR_TIMEOUT, data, reply, 0)) {
                reply.readException();
                return reply.readInt() != 0;
            }
        } catch (Throwable ignored) {
            // Fall through to blocking waitFor for older Shizuku servers.
        } finally {
            reply.recycle();
            data.recycle();
        }

        Parcel data2 = Parcel.obtain();
        Parcel reply2 = Parcel.obtain();
        try {
            data2.writeInterfaceToken(PROCESS_DESCRIPTOR);
            if (!proc.transact(PROC_TX_WAIT_FOR, data2, reply2, 0)) return false;
            reply2.readException();
            reply2.readInt();
            return true;
        } finally {
            reply2.recycle();
            data2.recycle();
        }
    }

    private static int getProcessExitValue(IBinder proc) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(PROCESS_DESCRIPTOR);
            if (!proc.transact(PROC_TX_EXIT_VALUE, data, reply, 0)) return -1;
            reply.readException();
            return reply.readInt();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static void destroyProcess(IBinder proc) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(PROCESS_DESCRIPTOR);
            proc.transact(PROC_TX_DESTROY, data, reply, IBinder.FLAG_ONEWAY);
        } catch (Throwable ignored) {
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static final int MAX_STREAM_BYTES = 32768;

    private static Thread drainStreamAsync(final ParcelFileDescriptor pfd, final StringBuilder target) {
        if (pfd == null) return null;
        Thread t = new Thread(() -> {
            try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(pfd)) {
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                byte[] chunk = new byte[1024];
                int n;
                int total = 0;
                while ((n = in.read(chunk)) != -1) {
                    if (total < MAX_STREAM_BYTES) {
                        buf.write(chunk, 0, Math.min(n, MAX_STREAM_BYTES - total));
                        total += n;
                    }
                }
                if (buf.size() > 0) {
                    synchronized (target) {
                        if (target.length() > 0) target.append('\n');
                        target.append(new String(buf.toByteArray(), StandardCharsets.UTF_8));
                    }
                }
            } catch (Throwable ignored) {
            }
        }, "MorpheShizukuDrain");
        t.setDaemon(true);
        t.start();
        return t;
    }

    private static void joinQuietly(Thread t, long ms) {
        if (t == null) return;
        try {
            t.join(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
