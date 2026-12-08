package app.aurorabackends.dhizuku;

import android.content.Context;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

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
    public String createSession(long totalSize, String appPackageName, String ownerPackage, int[] sessionIdOut) {
        if (sessionIdOut == null || sessionIdOut.length == 0) {
            return "ERR:Invalid sessionIdOut buffer";
        }
        Context base = this.baseContext != null ? this.baseContext : resolveCurrentAppContext();
        Context ctx = resolveOwnerContext(base, ownerPackage);
        if (ctx == null) {
            return "ERR:Dhizuku context unavailable";
        }
        try {
            PackageInstaller pi = ctx.getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            params.setInstallReason(PackageManager.INSTALL_REASON_USER);
            params.setInstallLocation(PackageInfo.INSTALL_LOCATION_AUTO);
            if (totalSize > 0L) {
                params.setSize(totalSize);
            }
            if (appPackageName != null && !appPackageName.isEmpty()) {
                params.setAppPackageName(appPackageName);
            }
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    Method m = PackageInstaller.SessionParams.class.getMethod("setRequireUserAction", int.class);
                    m.invoke(params, 2); // USER_ACTION_NOT_REQUIRED
                } catch (Throwable ignored) {
                }
            }
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    Method m = PackageInstaller.SessionParams.class.getMethod("setPackageSource", int.class);
                    m.invoke(params, 2); // PACKAGE_SOURCE_STORE
                } catch (Throwable ignored) {
                }
            }
            sessionIdOut[0] = pi.createSession(params);
            return "";
        } catch (Throwable t) {
            return "ERR:" + formatThrowable(t);
        }
    }

    @Override
    public String writeApk(int sessionId, ParcelFileDescriptor pfd, String splitName, long sizeBytes, String ownerPackage) {
        if (pfd == null) {
            return "ERR:Null APK pipe descriptor";
        }
        Context base = this.baseContext != null ? this.baseContext : resolveCurrentAppContext();
        Context ctx = resolveOwnerContext(base, ownerPackage);
        if (ctx == null) {
            closeQuietly(pfd);
            return "ERR:Dhizuku context unavailable";
        }
        PackageInstaller.Session session = null;
        try {
            PackageInstaller pi = ctx.getPackageManager().getPackageInstaller();
            session = pi.openSession(sessionId);
            String safeName = (splitName != null && !splitName.isEmpty()) ? splitName : "base.apk";
            long declaredSize = sizeBytes > 0L ? sizeBytes : -1L;
            try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(pfd);
                 OutputStream out = session.openWrite(safeName, 0L, declaredSize)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) >= 0) {
                    if (n > 0) {
                        out.write(buf, 0, n);
                    }
                }
                out.flush();
                session.fsync(out);
            }
            return "";
        } catch (Throwable t) {
            return "ERR:" + formatThrowable(t);
        } finally {
            closeQuietly(pfd);
            if (session != null) {
                try {
                    session.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @Override
    public String commitSession(int sessionId, String ownerPackage, IntentSender statusSender) {
        Context base = this.baseContext != null ? this.baseContext : resolveCurrentAppContext();
        Context ctx = resolveOwnerContext(base, ownerPackage);
        if (ctx == null) {
            return "ERR:Dhizuku context unavailable";
        }
        PackageInstaller.Session session = null;
        try {
            PackageInstaller pi = ctx.getPackageManager().getPackageInstaller();
            session = pi.openSession(sessionId);
            session.commit(statusSender);
            return "COMMITTED";
        } catch (Throwable t) {
            return "ERR:" + formatThrowable(t);
        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @Override
    public void abandonSession(int sessionId, String ownerPackage) {
        if (sessionId <= 0) return;
        try {
            Context base = this.baseContext != null ? this.baseContext : resolveCurrentAppContext();
            Context ctx = resolveOwnerContext(base, ownerPackage);
            if (ctx != null) {
                ctx.getPackageManager().getPackageInstaller().abandonSession(sessionId);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String formatThrowable(Throwable t) {
        String msg = t.getMessage();
        String cls = t.getClass().getSimpleName();
        return (msg == null || msg.isEmpty()) ? cls : (cls + ": " + msg);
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
