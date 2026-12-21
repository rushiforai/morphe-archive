/* Runtime certificate replacement used by the universal and Tuya-specific patches. */
package cv.nguoiquanli.nqlpatches.extension.universal;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.Method;
import java.util.Base64;
import java.util.Map;

/** Rewrites both Binder and cached PackageInfo results before the app performs its check. */
public final class SignatureSpoof {
    private static final String TUYA_SMART_CERT =
        "MIIDYTCCAkmgAwIBAgIENCk23zANBgkqhkiG9w0BAQsFADBgMQswCQYDVQQGEwI4NjERMA8GA1UECBMIWmhlamlhbmcxETAPBgNVBAcTCEhhbmd6aG91MQ0wCwYDVQQKEwRUdXlhMQ0wCwYDVQQLEwRUdXlhMQ0wCwYDVQQDEwRUdXlhMCAXDTE1MDUxODA3NDczNVoYDzMwMTMwOTE4MDc0NzM1WjBgMQswCQYDVQQGEwI4NjERMA8GA1UECBMIWmhlamlhbmcxETAPBgNVBAcTCEhhbmd6aG91MQ0wCwYDVQQKEwRUdXlhMQ0wCwYDVQQLEwRUdXlhMQ0wCwYDVQQDEwRUdXlhMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnVuoQPJGYun2OPOjHajNsxkjdsfN49dXq6t7zeKDBzlzVJWkbDledcIreZ0LJbuhxQK1oW70fpi4qkUbKUco6ecMWWCNh+TTABC7cAchd2NKa/pGH7Nfw0/yqetA9cu7iDlc0gNnQXo+gNeVOfHAaLFwmNjB2sYxYmkbJwTx4r1eCw8+QudoXLkuwxCckhGXPd/Kh3tbu45/lS7p3L702V6YxZgif0VR90ie5VTsxAjs7lPgG+eO+HCjZpp2rS6nO8mxvaXPxZiR7HA2ma+9Ot9bxxfMRjdqOCa4uthUTGjr6tWMWy9Jpxl7aAPtv7Yr1KDmqe0THQqLF/xwaucwSwIDAQABoyEwHzAdBgNVHQ4EFgQUDL54la5mYu1uDldM4Gf1UM/QyscwDQYJKoZIhvcNAQELBQADggEBAHl530Fbj6sQ0qbGkttyysqRG8fSAEiWAtucVFt0MoQJEa1rlplYpJ3ucTvE+GmPKexMAKMDzCaixvPrWK5KlqYnUHK8UbI3KeyW2op/QiEq7Eajr5ba0DDDk9GlPphheBVejMQPx9RZXVvdXQRwWyaR2tuk+YxqlolVBf3pJYaCW3SbAhE+AKlpJF6tkUwxjXE4YRkP5SQQn+zAGDDW90+ES6/eJ+3Q5Oy/kUJ0jTx9l4BzA7Y5wSDR42OMJVakUa2+DpiIPbaun+nMjkOqpsRBZ6mV3ZkMsvMBMO49jsG6QvXSYtbj+8QERQxxiNT8EZyTJIm7xEj35c1IUQ7JgIo=";
    private static volatile boolean installed;
    private static String packageName;
    private static Signature replacement;

    private SignatureSpoof() { }

    public static void install(Context context) { install(context, TUYA_SMART_CERT); }

    public static synchronized void install(Context context, String certificate) {
        if (installed || context == null || certificate == null || certificate.isEmpty()) return;
        try {
            packageName = context.getPackageName();
            replacement = new Signature(Base64.getDecoder().decode(certificate));
            replaceCreator();

            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Field pmField = activityThread.getDeclaredField("sPackageManager");
            pmField.setAccessible(true);
            Object realPm = pmField.get(null);
            if (realPm != null) {
                Class<?> ipm = Class.forName("android.content.pm.IPackageManager");
                Object proxy = Proxy.newProxyInstance(ipm.getClassLoader(), new Class<?>[]{ipm},
                    (ignored, method, args) -> {
                        Object result;
                        try { result = method.invoke(realPm, args); }
                        catch (InvocationTargetException e) { throw e.getCause(); }
                        return patch(result);
                    });
                pmField.set(null, proxy);
            }
            patchCachedPackageInfo(context);
            installed = true;
        } catch (Throwable ignored) {
            // Signature spoofing is best-effort on Android releases that block hidden APIs.
        }
    }

    private static Object patch(Object value) {
        if (!(value instanceof PackageInfo) || replacement == null) return value;
        PackageInfo info = (PackageInfo) value;
        if (packageName == null || !packageName.equals(info.packageName)) return value;
        try {
            if (info.signatures != null && info.signatures.length > 0) info.signatures[0] = replacement;
        } catch (Throwable ignored) { }
        if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
            try {
                Signature[] signers = info.signingInfo.getApkContentsSigners();
                if (signers != null && signers.length > 0) signers[0] = replacement;
                Signature[] history = info.signingInfo.getSigningCertificateHistory();
                if (history != null) for (int i = 0; i < history.length; i++) history[i] = replacement;
            } catch (Throwable ignored) { }
        }
        return value;
    }

    private static void replaceCreator() {
        try {
            final Parcelable.Creator<PackageInfo> original = PackageInfo.CREATOR;
            Parcelable.Creator<PackageInfo> creator = new Parcelable.Creator<PackageInfo>() {
                public PackageInfo createFromParcel(Parcel source) { return (PackageInfo) patch(original.createFromParcel(source)); }
                public PackageInfo[] newArray(int size) { return original.newArray(size); }
            };
            Field field = PackageInfo.class.getDeclaredField("CREATOR");
            field.setAccessible(true);
            field.set(null, creator);
        } catch (Throwable ignored) { }
        exemptHiddenApi();
        clearStatic(PackageManager.class, "sPackageInfoCache");
        clearStatic(Parcel.class, "mCreators");
        clearStatic(Parcel.class, "sPairedCreators");
    }

    private static void clearStatic(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(null);
            if (value instanceof Map) ((Map<?, ?>) value).clear();
            else if (value != null) value.getClass().getMethod("clear").invoke(value);
        } catch (Throwable ignored) { }
    }

    /** Android 9+ blocks the hidden fields used by the creator/cache fallback unless the process opts out. */
    private static void exemptHiddenApi() {
        if (Build.VERSION.SDK_INT < 28) return;
        try {
            Method forName = Class.class.getDeclaredMethod("forName", String.class);
            Method getDeclaredMethod = Class.class.getDeclaredMethod("getDeclaredMethod", String.class, Class[].class);
            Class<?> vmRuntime = (Class<?>) forName.invoke(null, "dalvik.system.VMRuntime");
            Method getRuntime = (Method) getDeclaredMethod.invoke(vmRuntime, "getRuntime", (Object) null);
            Method setExemptions = (Method) getDeclaredMethod.invoke(
                vmRuntime, "setHiddenApiExemptions", new Class<?>[]{String[].class});
            setExemptions.invoke(getRuntime.invoke(null), (Object) new String[]{"L"});
        } catch (Throwable ignored) {
            // The IPackageManager proxy remains useful even when the cache fallback is blocked.
        }
    }

    private static void patchCachedPackageInfo(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            int[] flags = Build.VERSION.SDK_INT >= 28
                ? new int[]{PackageManager.GET_SIGNATURES, PackageManager.GET_SIGNING_CERTIFICATES, 0}
                : new int[]{PackageManager.GET_SIGNATURES, 0};
            for (int flag : flags) patch(pm.getPackageInfo(packageName, flag));
        } catch (Throwable ignored) { }
    }
}
