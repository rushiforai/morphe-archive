package app.morphe.extension.all.spoof;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@SuppressWarnings("unused")
public final class SpoofOriginalApp {
    private static final String TAG = "morphe: SpoofOriginalApp";
    private static final String ORIGINAL_APK_ENTRY = "assets/morphe/original.apk";

    private static boolean initialized;
    private static String installedApkPath;
    private static String originalApkPath;

    /** Modified by the patch. Base64 DER certificate of the original app. */
    private static String originalCertificate() {
        return "";
    }

    public static synchronized void init() {
        if (initialized) return;
        initialized = true;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                HiddenApiBypass.addHiddenApiExemptions("Landroid/");
            }

            ApplicationInfo appInfo = applicationInfo();
            installedApkPath = appInfo.sourceDir;

            try {
                spoofSignature(appInfo.packageName);
            } catch (Exception ex) {
                Log.e(TAG, "Failed to spoof the signature", ex);
            }

            originalApkPath = extractOriginalApk(appInfo);
        } catch (Exception ex) {
            Log.e(TAG, "Failed to initialize", ex);
        }
    }

    /** Injected after every read of the APK path of the app. */
    public static String redirect(String path) {
        return originalApkPath != null && path != null && path.equals(installedApkPath)
                ? originalApkPath
                : path;
    }

    private static ApplicationInfo applicationInfo() throws Exception {
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        Method current = activityThread.getDeclaredMethod("currentActivityThread");
        current.setAccessible(true);
        Object thread = current.invoke(null);

        Object bound = field(activityThread, "mBoundApplication").get(thread);
        return (ApplicationInfo) field(bound.getClass(), "appInfo").get(bound);
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void spoofSignature(final String packageName) throws Exception {
        final Signature signature = new Signature(Base64.decode(originalCertificate(), Base64.DEFAULT));
        final Parcelable.Creator<PackageInfo> creator = PackageInfo.CREATOR;

        field(PackageInfo.class, "CREATOR").set(null, new Parcelable.Creator<PackageInfo>() {
            @Override
            @SuppressWarnings("deprecation")
            public PackageInfo createFromParcel(Parcel source) {
                PackageInfo info = creator.createFromParcel(source);
                if (!packageName.equals(info.packageName)) return info;

                replaceFirst(info.signatures, signature);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
                    replaceFirst(info.signingInfo.getApkContentsSigners(), signature);
                }
                return info;
            }

            @Override
            public PackageInfo[] newArray(int size) {
                return creator.newArray(size);
            }
        });

        // Drop everything that may still hold the original creator. Not all exist on every version.
        try {
            Object cache = field(PackageManager.class, "sPackageInfoCache").get(null);
            cache.getClass().getMethod("clear").invoke(cache);
        } catch (Exception ignored) {
        }
        for (String name : new String[]{"mCreators", "sPairedCreators"}) {
            try {
                ((Map<?, ?>) field(Parcel.class, name).get(null)).clear();
            } catch (Exception ignored) {
            }
        }
    }

    private static void replaceFirst(Signature[] signatures, Signature replacement) {
        if (signatures != null && signatures.length > 0) signatures[0] = replacement;
    }

    /** @return The path of the extracted original APK, or null if the patch did not include it. */
    private static String extractOriginalApk(ApplicationInfo appInfo) throws IOException {
        try (ZipFile apk = new ZipFile(appInfo.sourceDir)) {
            ZipEntry entry = apk.getEntry(ORIGINAL_APK_ENTRY);
            if (entry == null) return null;

            File target = new File(appInfo.dataDir, "morphe_original_" + Long.toHexString(entry.getCrc()) + ".apk");
            if (target.length() == entry.getSize()) return target.getPath();

            // A unique name, because other processes of the app may extract at the same time.
            File temporary = File.createTempFile("morphe_original", ".tmp", new File(appInfo.dataDir));
            try (InputStream in = apk.getInputStream(entry);
                 OutputStream out = new FileOutputStream(temporary)) {
                byte[] buffer = new byte[1 << 16];
                for (int read; (read = in.read(buffer)) != -1; ) out.write(buffer, 0, read);
            }
            temporary.setReadOnly();
            if (!temporary.renameTo(target)) throw new IOException("Could not rename " + temporary);

            return target.getPath();
        }
    }
}
