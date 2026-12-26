package app.template.extension.zalo.backup;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Which microG Zalo talks to. microG 8 changed its package name and account type and is installed next to
 * microG 7, not over it. microG 8 wins when both are there: it copies the accounts of microG 7 and then
 * offers to uninstall it.
 *
 * <p>Chosen once per process, because Zalo's GoogleAuthUtil keeps the package name and account type in
 * static fields; Drive, accounts and maps must all use the same microG.
 */
public final class MicroG {
    private static final String PACKAGE_SUFFIX = ".android.gms";
    /** microG 8 and newer. */
    public static final String PACKAGE = "app.morphe" + PACKAGE_SUFFIX;
    /** microG 7 and older. */
    public static final String OLD_PACKAGE = "app.revanced" + PACKAGE_SUFFIX;

    private static String active;

    private MicroG() { }

    /** Package name of the microG this process uses; microG 8's when none is installed. */
    public static synchronized String packageName() {
        if (active != null) return active;
        Context context = ZaloEnv.appContext(Patch.CORE);
        if (context == null) return PACKAGE;
        active = choose(isUsable(context, PACKAGE), isUsable(context, OLD_PACKAGE));
        NezumiLog.i(Patch.CORE, "MicroG", "using " + active);
        return active;
    }

    /** Account type of {@link #packageName()}'s Google accounts, in place of {@code com.google}. */
    public static String accountType() {
        return accountTypeOf(packageName());
    }

    static String choose(boolean newUsable, boolean oldUsable) {
        return !newUsable && oldUsable ? OLD_PACKAGE : PACKAGE;
    }

    static String accountTypeOf(String packageName) {
        return packageName.substring(0, packageName.length() - PACKAGE_SUFFIX.length());
    }

    /** Whether {@code packageName} is installed and enabled; a failed lookup counts as usable. */
    public static boolean isUsable(Context context, String packageName) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(packageName, 0);
            return info.applicationInfo != null && info.applicationInfo.enabled;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        } catch (RuntimeException failure) {
            NezumiLog.w(Patch.CORE, "MicroG", "lookup of " + packageName + " failed, assuming installed", failure);
            return true;
        }
    }
}
