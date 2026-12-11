package app.template.extension;

import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.util.Base64;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * Binder-level spoofing for PairIP-protected apps (adapted from the
 * InstallSourceHelper of rushiforai/morphe-patches, GPLv3).
 *
 * Installs a Proxy over ActivityThread.sPackageManager (the IPackageManager
 * binder stub behind every PackageManager call in the process, including
 * calls made from native/JNI code such as the PairIP VM). Intercepts:
 *  - getInstallerPackageName / getInstallSourceInfo -> Google Play
 *  - getPackageInfo (own package) -> original signing certificate
 *
 * Call {@link #init(String, String, String)} as the very first statement of
 * Application.attachBaseContext, before any PairIP check runs.
 */
@SuppressWarnings("unused")
public class PairIpSpoofHelper {

    private static volatile boolean initialized = false;
    private static String targetInstaller = "com.android.vending";
    private static String ownPackage = "";
    private static byte[] certBytes;

    // No-arg entry point (constants embedded) so callers with very few
    // registers can invoke it with a register-free invoke-static.
    public static void init() {
        init("com.android.vending", "com.medprescricao", CERT_B64);
    }

    private static final String CERT_B64 =
        "MIICRTCCAa6gAwIBAgIEUST7+DANBgkqhkiG9w0BAQUFADBnMQswCQYDVQQGEwI1NTELMAkGA1UECBMCUkoxEDAOBgNVBAcTB05pdGVyb2kxDzANBgNVBAoTBlBFQm1lZDESMBAGA1UECxMJRGV2ZWxvcGVyMRQwEgYDVQQDEwtQRUJtZWQgQXBwczAeFw0xMzAyMjAxNjM4MTZaFw0zODAyMTQxNjM4MTZaMGcxCzAJBgNVBAYTAjU1MQswCQYDVQQIEwJSSjEQMA4GA1UEBxMHTml0ZXJvaTEPMA0GA1UEChMGUEVCbWVkMRIwEAYDVQQLEwlEZXZlbG9wZXIxFDASBgNVBAMTC1BFQm1lZCBBcHBzMIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCKCkf8VktqZh/YTJlarxKbX1dLNMrM/lvbB8iEGsm7VMBSQKop7S+aTLZAigUs+YRDoCIiZ2KewRCR/7xhO7NHABPBijofhak1gkLVMigecCy34zmO/tAZO2RWK8rwFsniSxkhlqkx5XZ9kF5U+4+DFPKgYGxeRJEyHkaABoA5fwIDAQABMA0GCSqGSIb3DQEBBQUAA4GBACp79F8VL3+rXqTdLzwXPS7bkLE0bwkB1Dn4+/SiyS+aOsJoEfW8FY6grW4LaAPFvacwHChDjusCBknV1tZXwNag+SMyyepW8xsfrwnNmaXWqk8RhpYhHWxaBpmGwWWyWTj50hYlyDcXdf5Pajnd1KyVZG/bxYaVxdbSjPdizdlQ";

    public static void init(String installer, String ownPkg, String certDerB64) {
        if (initialized) return;
        initialized = true;
        if (installer != null && !installer.isEmpty()) targetInstaller = installer;
        if (ownPkg != null) ownPackage = ownPkg;
        try {
            certBytes = Base64.decode(certDerB64, Base64.DEFAULT);
        } catch (Throwable ignored) {
        }
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                try {
                    Class<?> bypass = Class.forName("org.lsposed.hiddenapibypass.HiddenApiBypass");
                    bypass.getMethod("addHiddenApiExemptions", String[].class)
                        .invoke(null, (Object) new String[]{"L"});
                } catch (Throwable ignored) {
                }
            }

            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Field sPMField = atClass.getDeclaredField("sPackageManager");
            sPMField.setAccessible(true);
            Object originalPM = sPMField.get(null);
            if (originalPM == null) {
                Method getPM = atClass.getDeclaredMethod("getPackageManager");
                getPM.setAccessible(true);
                getPM.invoke(null);
                originalPM = sPMField.get(null);
            }
            if (originalPM == null) return;

            Class<?> iPMClass = Class.forName("android.content.pm.IPackageManager");
            final Object finalOriginalPM = originalPM;
            Object proxy = Proxy.newProxyInstance(
                iPMClass.getClassLoader(),
                new Class<?>[]{iPMClass},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object p, Method method, Object[] args) throws Throwable {
                        String name = method.getName();
                        if ("getInstallerPackageName".equals(name)) {
                            return targetInstaller;
                        }
                        if ("getInstallSourceInfo".equals(name)) {
                            Object info = invokeUnwrapped(finalOriginalPM, method, args);
                            spoofInstallSourceInfo(info);
                            return info;
                        }
                        Object result = invokeUnwrapped(finalOriginalPM, method, args);
                        if ("getPackageInfo".equals(name) && result instanceof PackageInfo
                            && args != null && args.length > 0
                            && ownPackage.equals(args[0])) {
                            spoofSignatures((PackageInfo) result);
                        }
                        return result;
                    }
                }
            );

            sPMField.set(null, proxy);

            // Patch ApplicationPackageManager.mPM so context.getPackageManager() uses the proxy.
            try {
                Class<?> apmClass = Class.forName("android.app.ApplicationPackageManager");
                Field mPMField = apmClass.getDeclaredField("mPM");
                mPMField.setAccessible(true);
                Method currentAt = atClass.getDeclaredMethod("currentActivityThread");
                currentAt.setAccessible(true);
                Object at = currentAt.invoke(null);
                if (at != null) {
                    Method getApp = atClass.getDeclaredMethod("getApplication");
                    getApp.setAccessible(true);
                    android.content.Context ctx = (android.content.Context) getApp.invoke(at);
                    if (ctx != null) {
                        android.content.pm.PackageManager pm = ctx.getPackageManager();
                        if (apmClass.isInstance(pm)) {
                            mPMField.set(pm, proxy);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            // Patch ServiceManager binder cache for freshly obtained instances.
            try {
                Class<?> smClass = Class.forName("android.os.ServiceManager");
                Field sCacheField = smClass.getDeclaredField("sCache");
                sCacheField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, android.os.IBinder> sCache =
                    (Map<String, android.os.IBinder>) sCacheField.get(null);
                android.os.IBinder origBinder =
                    (android.os.IBinder) smClass.getMethod("getService", String.class)
                        .invoke(null, "package");
                if (origBinder != null && sCache != null) {
                    final Object finalProxy = proxy;
                    android.os.IBinder binderProxy = (android.os.IBinder) Proxy.newProxyInstance(
                        android.os.IBinder.class.getClassLoader(),
                        new Class<?>[]{android.os.IBinder.class},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method method, Object[] args) throws Throwable {
                                if ("queryLocalInterface".equals(method.getName())) return finalProxy;
                                return invokeUnwrapped(origBinder, method, args);
                            }
                        }
                    );
                    sCache.put("package", binderProxy);
                }
            } catch (Throwable ignored) {
            }

        } catch (Throwable ignored) {
        }
    }

    private static Object invokeUnwrapped(Object target, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getTargetException();
        }
    }

    private static void spoofInstallSourceInfo(Object info) {
        if (info == null) return;
        String[] fields = {
            "mInitiatingPackageName",
            "mInstallingPackageName",
            "mOriginatingPackageName",
            "mUpdateOwnerPackageName",
            "initiatingPackageName",
            "installingPackageName",
            "originatingPackageName",
            "updateOwnerPackageName",
        };
        for (String fieldName : fields) {
            try {
                Field f = info.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(info, targetInstaller);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void spoofSignatures(PackageInfo info) {
        if (certBytes == null) return;
        Signature[] original = new Signature[]{new Signature(certBytes)};
        try {
            if (info.signatures != null) {
                info.signatures = original;
            }
        } catch (Throwable ignored) {
        }
        // SigningInfo (API 28+): SigningInfo.mSigningDetails.mSignatures
        try {
            Object signingInfo = info.getClass().getField("signingInfo").get(info);
            if (signingInfo != null) {
                Field detailsField = signingInfo.getClass().getDeclaredField("mSigningDetails");
                detailsField.setAccessible(true);
                Object details = detailsField.get(signingInfo);
                if (details != null) {
                    Field sigField = details.getClass().getDeclaredField("mSignatures");
                    sigField.setAccessible(true);
                    sigField.set(details, original);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
