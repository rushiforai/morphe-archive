package app.fdroidbackends.extension.dhizuku;

import android.content.Context;
import android.content.IntentSender;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import java.io.InputStream;
import java.io.OutputStream;

public class DhizukuInstallService extends IDhizukuInstallService.Stub {
    private static final String DEFAULT_OWNER_PKG = "com.rosan.dhizuku";
    private final Context baseContext;

    public DhizukuInstallService() {
        this.baseContext = resolveCurrentAppContext();
    }

    public DhizukuInstallService(Context context) {
        this.baseContext = context != null ? context : resolveCurrentAppContext();
    }

    private static Context resolveCurrentAppContext() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                return (Context) app;
            }
            Object currentAt = at.getMethod("currentActivityThread").invoke(null);
            if (currentAt != null) {
                Object sysCtx = at.getMethod("getSystemContext").invoke(currentAt);
                if (sysCtx instanceof Context) {
                    return (Context) sysCtx;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Context resolveOwnerContext(Context base, String requestedOwner) {
        if (base == null) return null;
        String pkg = (requestedOwner != null && !requestedOwner.isEmpty() && !"android".equals(requestedOwner))
            ? requestedOwner
            : null;
        if (pkg == null) {
            try {
                String[] pkgs = base.getPackageManager().getPackagesForUid(Process.myUid());
                if (pkgs != null && pkgs.length > 0 && pkgs[0] != null && !"android".equals(pkgs[0])) {
                    pkg = pkgs[0];
                }
            } catch (Throwable ignored) {
            }
        }
        if (pkg == null) {
            pkg = DEFAULT_OWNER_PKG;
        }
        if (!pkg.equals(base.getPackageName())) {
            try {
                Context ownerCtx = base.createPackageContext(pkg, Context.CONTEXT_IGNORE_SECURITY);
                if (ownerCtx != null && pkg.equals(ownerCtx.getPackageName())) {
                    return ownerCtx;
                }
            } catch (Throwable ignored) {
            }
        }
        return base;
    }

    @Override
    public String installApk(ParcelFileDescriptor apkFd, long size, String ownerPackage, IntentSender statusSender) {
        Context base = this.baseContext != null ? this.baseContext : resolveCurrentAppContext();
        Context ctx = resolveOwnerContext(base, ownerPackage);
        if (ctx == null) {
            closeQuietly(apkFd);
            return "ERR:Dhizuku Context unavailable";
        }
        PackageInstaller pi = ctx.getPackageManager().getPackageInstaller();
        PackageInstaller.Session session = null;
        try {
            PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            params.setInstallReason(PackageManager.INSTALL_REASON_USER);
            if (size > 0L) {
                params.setSize(size);
            }
            if (Build.VERSION.SDK_INT >= 31) {
                params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
            }

            int sessionId = pi.createSession(params);
            session = pi.openSession(sessionId);

            try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(apkFd);
                 OutputStream out = session.openWrite("base.apk", 0L, size > 0L ? size : -1L)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) >= 0) {
                    if (n > 0) {
                        out.write(buf, 0, n);
                    }
                }
                session.fsync(out);
            }

            session.commit(statusSender);
            return "COMMITTED";
        } catch (Throwable t) {
            if (session != null) {
                try {
                    session.abandon();
                } catch (Throwable ignored) {
                }
            }
            return "ERR:" + t.getClass().getSimpleName() + ": " + t.getMessage();
        } finally {
            closeQuietly(apkFd);
            if (session != null) {
                try {
                    session.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void closeQuietly(ParcelFileDescriptor pfd) {
        if (pfd != null) {
            try {
                pfd.close();
            } catch (Throwable ignored) {
            }
        }
    }
}
