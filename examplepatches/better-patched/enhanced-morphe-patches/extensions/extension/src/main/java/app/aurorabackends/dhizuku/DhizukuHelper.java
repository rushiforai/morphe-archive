package app.aurorabackends.dhizuku;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import com.rosan.dhizuku.api.Dhizuku;
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener;
import com.rosan.dhizuku.api.DhizukuUserServiceArgs;
import com.rosan.dhizuku.api.DhizukuUserServiceErrorListener;
import com.rosan.dhizuku.shared.DhizukuVariables;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class DhizukuHelper {
    private static final long BIND_TIMEOUT_MS = 15_000L;
    private static final long WRITE_TIMEOUT_MS = 120_000L;
    private static final long COMMIT_TIMEOUT_SECONDS = 180L;

    private DhizukuHelper() {}

    public static boolean ensureInit(Context context) {
        if (context == null) return false;
        try {
            return Dhizuku.init(context.getApplicationContext());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isDhizukuInstalled(Context context) {
        if (context == null) return false;
        try {
            context.getPackageManager().getPermissionInfo(DhizukuVariables.OFFICIAL_PERMISSION_API, 0);
            return true;
        } catch (Throwable ignored) {
        }
        try {
            context.getPackageManager().getPackageInfo(DhizukuVariables.OFFICIAL_PACKAGE_NAME, 0);
            return true;
        } catch (Throwable ignored) {
        }
        return ensureInit(context);
    }

    public static boolean isDhizukuAvailable(Context context) {
        if (!ensureInit(context)) return false;
        try {
            return Dhizuku.isAvailable();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isPermissionGranted(Context context) {
        if (!isDhizukuAvailable(context)) return false;
        try {
            return Dhizuku.isPermissionGranted();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public interface PermissionCallback {
        void onResult(boolean granted);
    }

    public static void requestPermission(Context context, PermissionCallback callback) {
        if (!isDhizukuAvailable(context)) {
            if (callback != null) callback.onResult(false);
            return;
        }
        if (isPermissionGranted(context)) {
            if (callback != null) callback.onResult(true);
            return;
        }
        AtomicBoolean completed = new AtomicBoolean(false);
        try {
            Dhizuku.requestPermission(new DhizukuRequestPermissionListener() {
                @Override
                public void onRequestPermission(int grantResult) {
                    if (completed.compareAndSet(false, true) && callback != null) {
                        callback.onResult(grantResult == PackageManager.PERMISSION_GRANTED);
                    }
                }
            });
        } catch (Throwable ignored) {
            if (completed.compareAndSet(false, true) && callback != null) {
                callback.onResult(false);
            }
        }
    }

    /**
     * Installs one or more split APK files synchronously via Dhizuku's Device Owner PackageInstaller.
     *
     * @return empty string {@code ""} on success, or an error description on failure.
     */
    public static String installApksSync(Context context, String targetPackageName, List<File> apkFiles) {
        if (context == null) return "Context is null";
        if (apkFiles == null || apkFiles.isEmpty()) return "No APK files found to install";
        if (!isDhizukuAvailable(context)) {
            return "Dhizuku service is not active or not initialized";
        }
        if (!isPermissionGranted(context)) {
            return "Dhizuku permission is not granted";
        }

        long totalSize = 0L;
        for (File f : apkFiles) {
            if (f == null || !f.exists() || f.length() <= 0L) {
                return "Invalid APK file: " + (f != null ? f.getPath() : "null");
            }
            totalSize += f.length();
        }

        final Context appCtx = context.getApplicationContext();
        final CountDownLatch bound = new CountDownLatch(1);
        final AtomicReference<IDhizukuInstallService> serviceRef = new AtomicReference<>();
        final AtomicReference<String> bindErrorRef = new AtomicReference<>();

        DhizukuUserServiceArgs args = new DhizukuUserServiceArgs(
            new ComponentName(appCtx.getPackageName(), DhizukuInstallService.class.getName())
        );
        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder binder) {
                serviceRef.set(IDhizukuInstallService.Stub.asInterface(binder));
                bound.countDown();
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                serviceRef.set(null);
            }
        };
        DhizukuUserServiceErrorListener errorListener = (componentName, error, throwable) -> {
            String details = (throwable != null && throwable.getMessage() != null)
                ? throwable.getMessage()
                : ("error=" + error);
            bindErrorRef.compareAndSet(null, "Dhizuku service error: " + details);
            bound.countDown();
        };

        final String action = "app.aurorabackends.dhizuku.COMMIT." + System.nanoTime();
        final CountDownLatch commitLatch = new CountDownLatch(1);
        final AtomicReference<String> outcomeRef = new AtomicReference<>("ERR:Dhizuku install timed out");
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent intent) {
                int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
                String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                if (status == PackageInstaller.STATUS_SUCCESS) {
                    outcomeRef.set("OK");
                } else if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    String detail = (msg != null && !msg.trim().isEmpty()) ? msg : "PENDING_USER_ACTION";
                    outcomeRef.set("ERR:Confirmation required (" + detail + ")");
                } else {
                    String detail = (msg != null && !msg.trim().isEmpty()) ? msg : ("Install failed (status=" + status + ")");
                    outcomeRef.set("ERR:" + detail);
                }
                commitLatch.countDown();
            }
        };

        IntentFilter filter = new IntentFilter(action);
        if (Build.VERSION.SDK_INT >= 33) {
            appCtx.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            appCtx.registerReceiver(receiver, filter);
        }

        Intent broadcastIntent = new Intent(action);
        broadcastIntent.setPackage(appCtx.getPackageName());
        int piFlags = (Build.VERSION.SDK_INT >= 31)
            ? (PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE)
            : PendingIntent.FLAG_UPDATE_CURRENT;
        PendingIntent statusPending = PendingIntent.getBroadcast(
            appCtx,
            (int) (System.nanoTime() & 0x7FFFFFFFL),
            broadcastIntent,
            piFlags
        );

        int sessionId = -1;
        IDhizukuInstallService service = null;
        String ownerPkg = null;
        try {
            ownerPkg = Dhizuku.getOwnerPackageName();
        } catch (Throwable ignored) {
        }
        if (ownerPkg == null || ownerPkg.isEmpty()) {
            ownerPkg = DhizukuVariables.OFFICIAL_PACKAGE_NAME;
        }

        try {
            boolean ok = Dhizuku.bindUserService(args, connection, BIND_TIMEOUT_MS, errorListener);
            if (!ok) {
                return "Failed to bind Dhizuku install service";
            }
            if (!bound.await(BIND_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                return "Timed out binding Dhizuku install service";
            }
            String bindErr = bindErrorRef.get();
            if (bindErr != null) {
                return bindErr;
            }
            service = serviceRef.get();
            if (service == null) {
                return "Could not connect to Dhizuku install service";
            }

            int[] sessionOut = new int[1];
            String createResp = service.createSession(totalSize, targetPackageName, ownerPkg, sessionOut);
            if (createResp != null && !createResp.isEmpty()) {
                return stripPrefix(createResp, "ERR:");
            }
            sessionId = sessionOut[0];
            if (sessionId <= 0) {
                return "Invalid PackageInstaller session ID returned";
            }

            for (File apkFile : apkFiles) {
                ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
                final AtomicReference<Throwable> writeErr = new AtomicReference<>();
                final File targetFile = apkFile;
                Thread writer = new Thread(() -> {
                    try (OutputStream out = new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1]);
                         FileInputStream in = new FileInputStream(targetFile)) {
                        byte[] buf = new byte[65536];
                        int r;
                        while ((r = in.read(buf)) >= 0) {
                            if (r > 0) {
                                out.write(buf, 0, r);
                            }
                        }
                        out.flush();
                    } catch (Throwable t) {
                        writeErr.set(t);
                    }
                }, "aurora-dhizuku-writer");
                writer.start();

                String writeResp;
                try {
                    writeResp = service.writeApk(sessionId, pipe[0], apkFile.getName(), apkFile.length(), ownerPkg);
                } finally {
                    try {
                        pipe[0].close();
                    } catch (Throwable ignored) {
                    }
                }
                writer.join(WRITE_TIMEOUT_MS);

                if (writeResp != null && !writeResp.isEmpty()) {
                    return stripPrefix(writeResp, "ERR:");
                }
                if (writeErr.get() != null) {
                    return "APK stream write failed: " + writeErr.get().getMessage();
                }
            }

            String commitResp = service.commitSession(sessionId, ownerPkg, statusPending.getIntentSender());
            sessionId = -1; // Committed or failed cleanly; don't abandon
            if ("COMMITTED".equals(commitResp)) {
                commitLatch.await(COMMIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                String outcome = outcomeRef.get();
                if ("OK".equals(outcome)) {
                    return "";
                }
                return stripPrefix(outcome, "ERR:");
            }
            return commitResp != null ? stripPrefix(commitResp, "ERR:") : "Null Dhizuku commit response";
        } catch (Throwable t) {
            return "Dhizuku install failed: " + (t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
        } finally {
            if (service != null && sessionId > 0) {
                try {
                    service.abandonSession(sessionId, ownerPkg);
                } catch (Throwable ignored) {
                }
            }
            try {
                appCtx.unregisterReceiver(receiver);
            } catch (Throwable ignored) {
            }
            try {
                Dhizuku.unbindUserService(connection, true);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String stripPrefix(String s, String prefix) {
        if (s == null) return "";
        return s.startsWith(prefix) ? s.substring(prefix.length()) : s;
    }
}
