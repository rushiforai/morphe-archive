package app.morphe.extension.instants;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Build;

import java.text.DateFormat;
import java.util.Date;
import java.util.Enumeration;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Facts shown on the Mod Settings card and the "About this Mod" screen. Release data (version,
 * channel, links) are constants edited when a release is made; everything about the base APK is read
 * from the installed app, so it follows the APK version without touching the code.
 */
final class ModInfo {
    private ModInfo() {}

    // ---- Release data (edit on every release) ------------------------------------------------
    /** Version of the Mod itself. */
    static final String MOD_VERSION = "1.0.0";
    /** One of: "stable", "test", "beta", "alpha". */
    static final String CHANNEL = "test";
    /** Screen density the base APK variant is built for (as listed by APKMirror). */
    static final String BASE_DPI = "nodpi";
    static final String APP_NAME = "Instants";

    static final String TELEGRAM = "https://t.me/wagg13mods";
    static final String GITHUB = "https://github.com/WaggBR?tab=repositories";
    static final String REDDIT = "https://www.reddit.com/user/Wagg13/";
    static final String DONATE = "https://buymeacoffee.com/wagg13";

    private static final String APKMIRROR_LIST =
            "https://www.apkmirror.com/apk/instagram/instants-from-instagram/";

    /** Page of the base APK for this version; the app listing for versions without a known page. */
    static String baseApkUrl(String versionName) {
        if ("457.0.0.56.73".equals(versionName)) {
            return APKMIRROR_LIST + "instants-an-instagram-app-457-0-0-56-73-release/";
        }
        return APKMIRROR_LIST;
    }

    // ---- Read from the installed app ---------------------------------------------------------
    static final class Info {
        String packageName = "";
        String versionName = "";
        String versionCode = "";
        String minSdk = "";
        String targetSdk = "";
        String abis = "";
        String builtOn = "";
        String device = "";
        String density = "";
    }

    static Info read(Context context) {
        Info info = new Info();
        info.packageName = context.getPackageName();
        info.device = "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ") · "
                + (Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "?");
        info.density = context.getResources().getDisplayMetrics().densityDpi + " dpi";
        try {
            PackageInfo pkg = context.getPackageManager().getPackageInfo(info.packageName, 0);
            info.versionName = pkg.versionName != null ? pkg.versionName : "";
            info.versionCode = Build.VERSION.SDK_INT >= 28
                    ? String.valueOf(pkg.getLongVersionCode()) : String.valueOf(pkg.versionCode);
            ApplicationInfo app = context.getApplicationInfo();
            info.targetSdk = androidName(app.targetSdkVersion);
            if (Build.VERSION.SDK_INT >= 24) info.minSdk = androidName(app.minSdkVersion);
            info.abis = readAbis(app);
            info.builtOn = readBuildDate(app);
        } catch (Throwable ignored) {
        }
        return info;
    }

    private static String readAbis(ApplicationInfo app) {
        Set<String> abis = new TreeSet<>();
        scanAbis(app.sourceDir, abis);
        if (app.splitSourceDirs != null) {
            for (String split : app.splitSourceDirs) scanAbis(split, abis);
        }
        StringBuilder out = new StringBuilder();
        for (String abi : abis) {
            if (out.length() > 0) out.append(", ");
            out.append(abi);
        }
        return out.toString();
    }

    private static void scanAbis(String path, Set<String> abis) {
        if (path == null) return;
        try (ZipFile zip = new ZipFile(path)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (!name.startsWith("lib/")) continue;
                int end = name.indexOf('/', 4);
                if (end > 4) abis.add(name.substring(4, end));
            }
        } catch (Throwable ignored) {
        }
    }

    /** The patched APK is written when the Mod is built, so its dex timestamp is the build date. */
    private static String readBuildDate(ApplicationInfo app) {
        try (ZipFile zip = new ZipFile(app.sourceDir)) {
            ZipEntry dex = zip.getEntry("classes.dex");
            long time = dex != null ? dex.getTime() : -1;
            if (time > 946684800000L) { // ignore the 1980 "no date" value
                return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                        .format(new Date(time));
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    static String androidName(int api) {
        String name;
        switch (api) {
            case 21: name = "5.0"; break;
            case 22: name = "5.1"; break;
            case 23: name = "6.0"; break;
            case 24: name = "7.0"; break;
            case 25: name = "7.1"; break;
            case 26: name = "8.0"; break;
            case 27: name = "8.1"; break;
            case 28: name = "9"; break;
            case 29: name = "10"; break;
            case 30: name = "11"; break;
            case 31: name = "12"; break;
            case 32: name = "12L"; break;
            case 33: name = "13"; break;
            case 34: name = "14"; break;
            case 35: name = "15"; break;
            case 36: name = "16"; break;
            default: name = null;
        }
        return name != null ? "Android " + name + " (API " + api + ")" : "API " + api;
    }

    static String channelName() {
        switch (CHANNEL) {
            case "stable": return ModStrings.get(ModStrings.CH_STABLE);
            case "beta": return ModStrings.get(ModStrings.CH_BETA);
            case "alpha": return ModStrings.get(ModStrings.CH_ALPHA);
            default: return ModStrings.get(ModStrings.CH_TEST);
        }
    }
}
