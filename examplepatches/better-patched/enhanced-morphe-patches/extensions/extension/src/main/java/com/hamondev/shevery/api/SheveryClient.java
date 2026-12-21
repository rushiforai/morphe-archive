package com.hamondev.shevery.api;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Self-contained native Shevery Privilege API client using raw Binder IPC so it never collides
 * with rikka.shizuku.* classes already bundled inside target APKs.
 */
public final class SheveryClient {

    public interface OnPermissionResultListener {
        void onPermissionResult(int requestCode, int grantResult);
    }

    public static final class ExecResult {
        public final int exitCode;
        public final boolean timedOut;
        public final byte[] stdout;
        public final byte[] stderr;

        public ExecResult(int exitCode, boolean timedOut, byte[] stdout, byte[] stderr) {
            this.exitCode = exitCode;
            this.timedOut = timedOut;
            this.stdout = stdout != null ? stdout : new byte[0];
            this.stderr = stderr != null ? stderr : new byte[0];
        }

        public String getOutputText() {
            return new String(stdout, StandardCharsets.UTF_8);
        }

        public String getErrorText() {
            return new String(stderr, StandardCharsets.UTF_8);
        }
    }

    private static volatile IBinder serverBinder;
    private static volatile int serverUid = -1;
    private static volatile int serverApiVersion = -1;
    private static volatile int serverPatchVersion = -1;
    private static volatile boolean permissionGranted = false;
    private static volatile int capabilitiesMask = 0;
    private static volatile String attachedPackageName = null;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final CopyOnWriteArraySet<OnPermissionResultListener> PERMISSION_LISTENERS =
            new CopyOnWriteArraySet<>();

    private static final Binder APPLICATION_STUB = new Binder() {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code == SheveryApiConstants.APP_TX_BIND_APPLICATION) {
                data.enforceInterface(SheveryApiConstants.APPLICATION_DESCRIPTOR);
                Bundle bundle = data.readInt() != 0 ? Bundle.CREATOR.createFromParcel(data) : null;
                if (bundle != null) {
                    bundle.setClassLoader(Bundle.class.getClassLoader());
                    serverUid = bundle.getInt(SheveryApiConstants.BIND_APPLICATION_SERVER_UID, -1);
                    serverApiVersion = bundle.getInt(SheveryApiConstants.BIND_APPLICATION_SERVER_VERSION, -1);
                    serverPatchVersion = bundle.getInt(SheveryApiConstants.BIND_APPLICATION_SERVER_PATCH_VERSION, -1);
                    permissionGranted = bundle.getBoolean(SheveryApiConstants.BIND_APPLICATION_PERMISSION_GRANTED, false);
                    int defaultCaps = permissionGranted ? SheveryApiConstants.DEFAULT_CAPABILITIES : 0;
                    capabilitiesMask = bundle.getInt(SheveryApiConstants.BIND_APPLICATION_CAPABILITIES, defaultCaps);
                }
                return true;
            }
            if (code == SheveryApiConstants.APP_TX_DISPATCH_PERMISSION_RESULT) {
                data.enforceInterface(SheveryApiConstants.APPLICATION_DESCRIPTOR);
                int requestCode = data.readInt();
                Bundle bundle = data.readInt() != 0 ? Bundle.CREATOR.createFromParcel(data) : null;
                boolean allowed = false;
                if (bundle != null) {
                    bundle.setClassLoader(Bundle.class.getClassLoader());
                    allowed = bundle.getBoolean(SheveryApiConstants.REQUEST_PERMISSION_REPLY_ALLOWED, false);
                    if (allowed) {
                        capabilitiesMask = bundle.getInt(
                                SheveryApiConstants.REQUEST_PERMISSION_REPLY_CAPABILITIES,
                                SheveryApiConstants.DEFAULT_CAPABILITIES
                        );
                    } else {
                        capabilitiesMask = 0;
                    }
                }
                permissionGranted = allowed;
                final int grantResult = allowed
                        ? PackageManager.PERMISSION_GRANTED
                        : PackageManager.PERMISSION_DENIED;
                dispatchPermissionResult(requestCode, grantResult);
                return true;
            }
            return super.onTransact(code, data, reply, flags);
        }
    };

    private static final IBinder.DeathRecipient DEATH_RECIPIENT = () -> onBinderReceived(null, null);

    private SheveryClient() {
    }

    public static void addPermissionResultListener(OnPermissionResultListener listener) {
        if (listener != null) {
            PERMISSION_LISTENERS.add(listener);
        }
    }

    public static void removePermissionResultListener(OnPermissionResultListener listener) {
        if (listener != null) {
            PERMISSION_LISTENERS.remove(listener);
        }
    }

    private static void dispatchPermissionResult(final int requestCode, final int grantResult) {
        for (final OnPermissionResultListener listener : PERMISSION_LISTENERS) {
            MAIN_HANDLER.post(() -> listener.onPermissionResult(requestCode, grantResult));
        }
    }

    public static boolean isSheveryInstalled(Context context) {
        if (context == null) {
            return false;
        }
        PackageManager pm = context.getPackageManager();
        try {
            pm.getPackageInfo(SheveryApiConstants.MANAGER_APPLICATION_ID, 0);
            return true;
        } catch (Throwable ignored) {
        }
        try {
            ProviderInfo pi = pm.resolveContentProvider(SheveryApiConstants.MANAGER_PROVIDER_AUTHORITY, 0);
            if (pi != null && SheveryApiConstants.MANAGER_APPLICATION_ID.equals(pi.packageName)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean launchSheveryManager(Context context) {
        if (context == null) {
            return false;
        }
        try {
            Intent intent = context.getPackageManager()
                    .getLaunchIntentForPackage(SheveryApiConstants.MANAGER_APPLICATION_ID);
            if (intent == null) {
                return false;
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static IBinder getBinder() {
        IBinder current = serverBinder;
        if (current != null && current.pingBinder()) {
            return current;
        }
        return null;
    }

    public static boolean pingBinder() {
        return getBinder() != null;
    }

    /**
     * Fast-pull acquisition directly from Shevery Manager's provider (strictly verifying owner package).
     */
    public static boolean connectFast(Context context) {
        if (pingBinder()) {
            return true;
        }
        if (context == null) {
            return false;
        }
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final String pkg = appCtx.getPackageName();
        final String selfAuthority = pkg + SheveryApiConstants.PROVIDER_SUFFIX;
        final String[] authorities = new String[]{
                SheveryApiConstants.MANAGER_PROVIDER_AUTHORITY,
                SheveryApiConstants.MANAGER_LEGACY_PROVIDER_AUTHORITY,
                selfAuthority
        };
        PackageManager pm = appCtx.getPackageManager();
        for (String authority : authorities) {
            final String expectedPkg = selfAuthority.equals(authority)
                    ? pkg
                    : SheveryApiConstants.MANAGER_APPLICATION_ID;
            ProviderInfo info;
            try {
                info = pm.resolveContentProvider(authority, 0);
            } catch (Throwable ignored) {
                info = null;
            }
            if (info == null || !expectedPkg.equals(info.packageName)) {
                continue;
            }
            try {
                Bundle extras = new Bundle();
                extras.putString(SheveryApiConstants.ATTACH_APPLICATION_PACKAGE_NAME, pkg);
                extras.putString(
                        SheveryApiConstants.ATTACH_APPLICATION_CLIENT_CHANNEL,
                        SheveryApiConstants.CHANNEL_SHEVERY_NATIVE
                );
                Bundle reply = appCtx.getContentResolver().call(
                        Uri.parse("content://" + authority),
                        SheveryApiConstants.METHOD_REQUEST_BINDER,
                        pkg,
                        extras
                );
                if (reply != null) {
                    IBinder extracted = LegacyParcelCodec.extractBinderFromBundle(reply);
                    if (extracted != null && extracted.pingBinder()) {
                        onBinderReceived(extracted, pkg);
                        return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return pingBinder();
    }

    public static synchronized void onBinderReceived(IBinder newBinder, String packageName) {
        IBinder old = serverBinder;
        if (old == newBinder && (newBinder == null || newBinder.pingBinder())) {
            return;
        }
        if (old != null) {
            try {
                old.unlinkToDeath(DEATH_RECIPIENT, 0);
            } catch (Throwable ignored) {
            }
        }
        if (newBinder == null) {
            serverBinder = null;
            serverUid = -1;
            serverApiVersion = -1;
            serverPatchVersion = -1;
            permissionGranted = false;
            capabilitiesMask = 0;
            attachedPackageName = null;
            return;
        }
        serverBinder = newBinder;
        attachedPackageName = packageName;
        try {
            newBinder.linkToDeath(DEATH_RECIPIENT, 0);
        } catch (Throwable ignored) {
        }
        if (packageName != null && !packageName.isEmpty()) {
            try {
                attachApplicationFast(newBinder, packageName);
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean attachApplicationFast(IBinder targetBinder, String packageName) throws RemoteException {
        Bundle args = new Bundle();
        args.putInt(SheveryApiConstants.ATTACH_APPLICATION_API_VERSION, SheveryApiConstants.SERVER_VERSION);
        args.putString(SheveryApiConstants.ATTACH_APPLICATION_PACKAGE_NAME, packageName);
        args.putString(
                SheveryApiConstants.ATTACH_APPLICATION_CLIENT_CHANNEL,
                SheveryApiConstants.CHANNEL_SHEVERY_NATIVE
        );
        args.putString(
                SheveryApiConstants.EXTRA_REQUESTED_PERMISSION,
                SheveryApiConstants.PERMISSION_PRIVILEGED_API
        );

        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            data.writeStrongBinder(APPLICATION_STUB);
            data.writeInt(1);
            args.writeToParcel(data, 0);
            boolean ok = targetBinder.transact(SheveryApiConstants.TRANSACTION_ATTACH_APPLICATION_V13, data, reply, 0);
            reply.readException();
            return ok;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    /**
     * Re-attaches our IShizukuApplication token so permission callbacks always land here
     * even if legacy rikka.shizuku.Shizuku attached in the same process earlier.
     */
    private static void ensureAttached(Context context) {
        IBinder current = getBinder();
        if (current == null) {
            connectFast(context);
            current = getBinder();
        }
        String pkg = context != null ? context.getPackageName() : attachedPackageName;
        if (current != null && pkg != null && !pkg.isEmpty()) {
            try {
                attachApplicationFast(current, pkg);
                attachedPackageName = pkg;
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isGranted(Context context) {
        return checkSelfPermission(context) == PackageManager.PERMISSION_GRANTED;
    }

    public static int checkSelfPermission(Context context) {
        IBinder current = getBinder();
        if (current == null) {
            if (!connectFast(context)) {
                return PackageManager.PERMISSION_DENIED;
            }
            current = getBinder();
            if (current == null) {
                return PackageManager.PERMISSION_DENIED;
            }
        }
        if (permissionGranted) {
            return PackageManager.PERMISSION_GRANTED;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            boolean ok = current.transact(SheveryApiConstants.TRANSACTION_CHECK_SELF_PERMISSION, data, reply, 0);
            if (!ok) {
                return PackageManager.PERMISSION_DENIED;
            }
            reply.readException();
            boolean granted = reply.readInt() != 0;
            permissionGranted = granted;
            if (granted && capabilitiesMask == 0) {
                capabilitiesMask = SheveryApiConstants.DEFAULT_CAPABILITIES;
            }
            return granted ? PackageManager.PERMISSION_GRANTED : PackageManager.PERMISSION_DENIED;
        } catch (Throwable ignored) {
            // Re-attach once in case server restarted or lost client record.
            String pkg = context != null ? context.getPackageName() : attachedPackageName;
            if (pkg != null) {
                try {
                    attachApplicationFast(current, pkg);
                    if (permissionGranted) {
                        return PackageManager.PERMISSION_GRANTED;
                    }
                } catch (Throwable ignored2) {
                }
            }
            return PackageManager.PERMISSION_DENIED;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static void requestPermission(Context context, int requestCode, OnPermissionResultListener listener) {
        if (!connectFast(context)) {
            if (listener != null) {
                listener.onPermissionResult(requestCode, PackageManager.PERMISSION_DENIED);
            }
            return;
        }
        if (isGranted(context)) {
            if (listener != null) {
                listener.onPermissionResult(requestCode, PackageManager.PERMISSION_GRANTED);
            }
            return;
        }
        ensureAttached(context);
        IBinder current = getBinder();
        if (current == null) {
            if (listener != null) {
                listener.onPermissionResult(requestCode, PackageManager.PERMISSION_DENIED);
            }
            return;
        }

        final OnPermissionResultListener wrapper = new OnPermissionResultListener() {
            @Override
            public void onPermissionResult(int rc, int grantResult) {
                if (rc == requestCode) {
                    removePermissionResultListener(this);
                    if (listener != null) {
                        listener.onPermissionResult(rc, grantResult);
                    }
                }
            }
        };
        addPermissionResultListener(wrapper);

        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            data.writeInt(requestCode);
            boolean ok = current.transact(SheveryApiConstants.TRANSACTION_REQUEST_PERMISSION, data, reply, 0);
            reply.readException();
            if (!ok) {
                removePermissionResultListener(wrapper);
                if (listener != null) {
                    listener.onPermissionResult(requestCode, PackageManager.PERMISSION_DENIED);
                }
            }
        } catch (Throwable ignored) {
            removePermissionResultListener(wrapper);
            if (listener != null) {
                listener.onPermissionResult(requestCode, PackageManager.PERMISSION_DENIED);
            }
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static int getVersion(Context context) {
        if (serverApiVersion != -1) {
            return serverApiVersion;
        }
        IBinder current = getBinder();
        if (current == null && !connectFast(context)) {
            return -1;
        }
        current = getBinder();
        if (current == null) {
            return -1;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            if (!current.transact(SheveryApiConstants.TRANSACTION_GET_VERSION, data, reply, 0)) {
                return -1;
            }
            reply.readException();
            serverApiVersion = reply.readInt();
            return serverApiVersion;
        } catch (Throwable ignored) {
            return -1;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static int getUid(Context context) {
        if (serverUid != -1) {
            return serverUid;
        }
        IBinder current = getBinder();
        if (current == null && !connectFast(context)) {
            return -1;
        }
        current = getBinder();
        if (current == null) {
            return -1;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            if (!current.transact(SheveryApiConstants.TRANSACTION_GET_UID, data, reply, 0)) {
                return -1;
            }
            reply.readException();
            serverUid = reply.readInt();
            return serverUid;
        } catch (Throwable ignored) {
            return -1;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static int getCapabilities() {
        return capabilitiesMask;
    }

    public static boolean hasShellExecCapability() {
        return capabilitiesMask == 0 || (capabilitiesMask & SheveryApiConstants.CAP_SHELL_EXEC) != 0;
    }

    /**
     * One-shot fast command execution over Shevery's flat Parcel transaction (20001).
     * Returns null if the remote server does not implement execFast (so callers can fall back to newProcess).
     */
    public static ExecResult execFast(Context context, String[] cmd, long timeoutMs) throws IOException {
        IBinder current = getBinder();
        if (current == null && !connectFast(context)) {
            throw new IOException("Shevery service is not running");
        }
        current = getBinder();
        if (current == null) {
            throw new IOException("Shevery service is not running");
        }
        ensureAttached(context);
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            data.writeStringArray(cmd);
            data.writeStringArray(null);
            data.writeString(null);
            data.writeLong(timeoutMs > 0 ? timeoutMs : SheveryApiConstants.EXEC_FAST_DEFAULT_TIMEOUT_MS);
            boolean handled = current.transact(SheveryApiConstants.BINDER_TRANSACTION_EXEC_FAST, data, reply, 0);
            if (!handled) {
                return null;
            }
            reply.readException();
            int exitCode = reply.readInt();
            boolean timedOut = reply.readInt() != 0;
            byte[] stdout = reply.createByteArray();
            byte[] stderr = reply.createByteArray();
            return new ExecResult(exitCode, timedOut, stdout, stderr);
        } catch (SecurityException se) {
            throw new IOException("Shevery permission denied: " + se.getMessage(), se);
        } catch (RemoteException re) {
            return null;
        } catch (IllegalArgumentException ie) {
            return null;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static IBinder startRemoteProcess(Context context, String[] cmd) throws IOException {
        IBinder current = getBinder();
        if (current == null && !connectFast(context)) {
            throw new IOException("Shevery service is not running");
        }
        current = getBinder();
        if (current == null) {
            throw new IOException("Shevery service is not running");
        }
        ensureAttached(context);
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.BINDER_DESCRIPTOR);
            data.writeStringArray(cmd);
            data.writeStringArray(null);
            data.writeString(null);
            boolean ok = current.transact(SheveryApiConstants.TRANSACTION_NEW_PROCESS, data, reply, 0);
            if (!ok) {
                throw new IOException("Shevery newProcess transaction failed");
            }
            reply.readException();
            IBinder procBinder = reply.readStrongBinder();
            if (procBinder == null) {
                throw new IOException("Shevery returned null remote process");
            }
            return procBinder;
        } catch (SecurityException se) {
            throw new IOException("Shevery permission denied: " + se.getMessage(), se);
        } catch (RemoteException re) {
            throw new IOException("Shevery IPC failed: " + re.getMessage(), re);
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static ParcelFileDescriptor getProcessStream(IBinder procBinder, int txCode) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.REMOTE_PROCESS_DESCRIPTOR);
            procBinder.transact(txCode, data, reply, 0);
            reply.readException();
            if (reply.readInt() != 0) {
                return ParcelFileDescriptor.CREATOR.createFromParcel(reply);
            }
            return null;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static int waitForProcess(IBinder procBinder) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.REMOTE_PROCESS_DESCRIPTOR);
            procBinder.transact(SheveryApiConstants.PROCESS_TX_WAIT_FOR, data, reply, 0);
            reply.readException();
            return reply.readInt();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static void destroyProcess(IBinder procBinder) {
        if (procBinder == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(SheveryApiConstants.REMOTE_PROCESS_DESCRIPTOR);
            procBinder.transact(SheveryApiConstants.PROCESS_TX_DESTROY, data, reply, 0);
            reply.readException();
        } catch (Throwable ignored) {
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static String readAllUtf8(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int read;
        while ((read = in.read(buf)) != -1) {
            out.write(buf, 0, read);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    /**
     * Executes a pm command over Shevery API (uses execFast when stdinApk == null, or streaming
     * newProcess pipe when stdinApk != null). Returns stdout (or stderr if stdout is blank).
     */
    public static String execPmCommand(Context context, File stdinApk, List<String> cmdList) throws IOException {
        if (cmdList == null || cmdList.isEmpty()) {
            throw new IOException("Empty pm command");
        }
        String[] cmd = cmdList.toArray(new String[0]);

        if (stdinApk == null) {
            ExecResult fast = execFast(context, cmd, SheveryApiConstants.EXEC_FAST_DEFAULT_TIMEOUT_MS);
            if (fast != null) {
                String out = fast.getOutputText().trim();
                String err = fast.getErrorText().trim();
                if (fast.timedOut) {
                    throw new IOException("pm command timed out");
                }
                if (fast.exitCode != 0) {
                    String msg = !err.isEmpty() ? err : (!out.isEmpty() ? out : ("pm exited " + fast.exitCode));
                    throw new IOException(msg);
                }
                return !out.isEmpty() ? out : err;
            }
        }

        IBinder procBinder = startRemoteProcess(context, cmd);
        try {
            if (stdinApk != null) {
                ParcelFileDescriptor outPfd = getProcessStream(procBinder, SheveryApiConstants.PROCESS_TX_GET_OUTPUT_STREAM);
                if (outPfd == null) {
                    throw new IOException("Failed to open stdin pipe to Shevery process");
                }
                try (OutputStream procIn = new ParcelFileDescriptor.AutoCloseOutputStream(outPfd);
                     InputStream apkIn = new FileInputStream(stdinApk)) {
                    byte[] buffer = new byte[1 << 16];
                    int n;
                    while ((n = apkIn.read(buffer)) != -1) {
                        procIn.write(buffer, 0, n);
                    }
                }
            } else {
                ParcelFileDescriptor outPfd = getProcessStream(procBinder, SheveryApiConstants.PROCESS_TX_GET_OUTPUT_STREAM);
                if (outPfd != null) {
                    try {
                        outPfd.close();
                    } catch (IOException ignored) {
                    }
                }
            }

            final StringBuilder errHolder = new StringBuilder();
            final ParcelFileDescriptor errPfd = getProcessStream(procBinder, SheveryApiConstants.PROCESS_TX_GET_ERROR_STREAM);
            Thread errThread = new Thread(() -> {
                if (errPfd == null) return;
                try (InputStream errIn = new ParcelFileDescriptor.AutoCloseInputStream(errPfd)) {
                    errHolder.append(readAllUtf8(errIn));
                } catch (Throwable ignored) {
                }
            }, "shevery-pm-stderr");
            errThread.start();

            String stdout;
            ParcelFileDescriptor inPfd = getProcessStream(procBinder, SheveryApiConstants.PROCESS_TX_GET_INPUT_STREAM);
            if (inPfd != null) {
                try (InputStream procOut = new ParcelFileDescriptor.AutoCloseInputStream(inPfd)) {
                    stdout = readAllUtf8(procOut).trim();
                }
            } else {
                stdout = "";
            }

            int exitCode = waitForProcess(procBinder);
            try {
                errThread.join(5000L);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            String stderr = errHolder.toString().trim();

            if (exitCode != 0) {
                String msg = !stderr.isEmpty() ? stderr : (!stdout.isEmpty() ? stdout : ("pm exited " + exitCode));
                throw new IOException(msg);
            }
            return !stdout.isEmpty() ? stdout : stderr;
        } catch (RemoteException re) {
            throw new IOException("Shevery process IPC failed: " + re.getMessage(), re);
        } finally {
            destroyProcess(procBinder);
        }
    }

    /**
     * Installs a single APK file directly through Shevery's native API (streams over pipe).
     * Returns null on success or an error message on failure.
     */
    public static String installSingleApk(Context context, File apkFile, String installerPackage) {
        if (apkFile == null || !apkFile.exists() || apkFile.length() <= 0L) {
            return "Invalid APK file";
        }
        List<String> cmd = new ArrayList<>();
        cmd.add("pm");
        cmd.add("install");
        if (Build.VERSION.SDK_INT >= 24) {
            cmd.add("--user");
            cmd.add("current");
        }
        if (installerPackage != null && !installerPackage.isEmpty()) {
            cmd.add("-i");
            cmd.add(installerPackage);
        }
        cmd.add("-r");
        cmd.add("-S");
        cmd.add(String.valueOf(apkFile.length()));

        try {
            String result = execPmCommand(context, apkFile, cmd);
            if (result != null && result.startsWith("Success")) {
                return null;
            }
            return "pm install failed: " + result;
        } catch (IOException e) {
            return "Shevery install failed: " + e.getMessage();
        }
    }
}
