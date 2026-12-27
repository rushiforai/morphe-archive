package app.badfella.extension.tickbase;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Restores Tickbase's original Play Store signing certificate via PackageInfo.CREATOR
 * on Android < 17 so Firebase Messaging and Google Play Services checks succeed on
 * re-signed builds. On Android 17+, the scoped X-Android-Cert patch handles FIS setup.
 *
 * Based on https://github.com/L-JINBIN/ApkSignatureKillerEx
 */
@SuppressWarnings("unused")
public final class PushSignatureSpoof {

    private static final String PACKAGE_NAME = "app.tickbase.mobile";

    // Original Google Play signing certificate (CN=Android, O=Google Inc.) X.509 DER, base64.
    // SHA-1: 5d0a5d59eede9c40ab2c36037a3ffeedccc55321
    private static final String SIGNATURE =
            "MIIFiDCCA3CgAwIBAgIUbbNX+kYRQBA2SY0GsWpIdkPhdO0wDQYJKoZIhvcNAQELBQAwdDELMAkG"
            + "A1UEBhMCVVMxEzARBgNVBAgTCkNhbGlmb3JuaWExFjAUBgNVBAcTDU1vdW50YWluIFZpZXcxFDAS"
            + "BgNVBAoTC0dvb2dsZSBJbmMuMRAwDgYDVQQLEwdBbmRyb2lkMRAwDgYDVQQDEwdBbmRyb2lkMCAX"
            + "DTI2MDkwNzExMDU0NVoYDzIwNTYwOTA3MTEwNTQ1WjB0MQswCQYDVQQGEwJVUzETMBEGA1UECBMK"
            + "Q2FsaWZvcm5pYTEWMBQGA1UEBxMNTW91bnRhaW4gVmlldzEUMBIGA1UEChMLR29vZ2xlIEluYy4x"
            + "EDAOBgNVBAsTB0FuZHJvaWQxEDAOBgNVBAMTB0FuZHJvaWQwggIiMA0GCSqGSIb3DQEBAQUAA4IC"
            + "DwAwggIKAoICAQCnvFEXC5HpGPut5wuYLlYemcW5RM9e5uKrLXDP17zXuwTqLVbJbMxiTyL3LNWN"
            + "frrmBcWyCPgudOfk+fpJseZ3D4zQOJHXl/u00T7VL7hRdJcf5jVR0d2KuorZ8Cs2f7p/rspXn+wX"
            + "yMtqNNIF/Sud6yJgvn/p+sQTlDSX92GyzGok9irdLxxnbY8KDCm9fD5tXQSYW75QI718PNehzEps"
            + "IJOgLuIwkFJc52JYPeFF0AplwWx0Gqbv1fXfX6apFUU8JtTasWp0oLZPaI0GmzGyReeMNOLrsrm3"
            + "XNuoHZrLPu9f99WYL1FtgKAzqV9E4SGBoJIpfyrmmlP7fcAaHTN27fplWCwuKsyc7WCr1DVYUv5n"
            + "0lfjYaaWtTSOboSp9IwmcI/TEdHBhy3hqg3dUV3MbfbayAH8q28Ezm3exX/QfqIRU2Yp29vpORf5"
            + "6MoEs889HhJMmfP+uP9egvUTXuVa5KCb2sNszHx2b4bF5W3mtTemSygKIME/VHVo1z8uR3+ffTHW"
            + "X2a9rMl4+NOzBkqleZCyZ2UfJdpghrFlV5x2z8qUaIIrvXX5DauyeGLX6b3UvqOTtY8boPJdOmpr"
            + "gyDNQAQMITCXeLSp0OLLvQOfSCetPJv1wf79Sl0saL99Ul9cH08QKGSjzTso1p5buvTu+nzeq4kJ"
            + "ggj+BxJYavhj2wIDAQABoxAwDjAMBgNVHRMEBTADAQH/MA0GCSqGSIb3DQEBCwUAA4ICAQAuL74q"
            + "VK7dQmEtId6TQ2RViopfmJ05BslDZfgwYe1a8H7ElYKJBbIEd4L3FcDeNO7xsnheeiq17+leh2An"
            + "7Zbg7URph++aXIKuTnrJolzKlwufV5kBvaP6yfIc85sXxduEElaFF7Vjxe6zNR6SaWVPLrZn8Yyp"
            + "/aZlnpu+ty1RB95pX0+zs+VKEYbFNu/IInZRrYMCo/ISNM4Xeu7zzeRq2wxQ3m6bYMaCo3cAHmgl"
            + "AwyozdBbX0orTU9CTpfFwOyu0K/Dr5HaxG9fnecQpyV2MJusKmktiljriyK3cS1qwuK6JsYAYt9/"
            + "8V5C2bVRlNYT4Q6Ebp/tAAVdFaaoFNBeIRTSOiU6EAtr2CHXouvbwsCn8G8+Y2SGvcDQDk4BpkfH"
            + "Rhn6rcC9YBiweAwmfWPE82QUupQKAcuOyELxMbPX7071qKYaj9mpcijHBzRDGtRz6XTfh7UL58xE"
            + "EzQqDTMr2EWKEg6vjruwDOlwvtiWvRhSSTVRgrXHs0BN8tZfkQEkrMM25CCge4H/VyBV98auT6dr"
            + "uBueuAMVqr7NpgfSeTx5tOk1soMbNOu4z2wC6Bw4aPz2jLF81PJa0yNpZV/nyvsGsbWA8y1QxeXH"
            + "Tg6f8nn2CUiFeepvwOoSkWggA2voldR1sOHWQfDPIzRN7T8VDcPjBjNkr+WnxmJ3M5Zaag==";

    private static boolean installed = false;

    public static synchronized void spoof() {
        if (installed) return;
        if (Build.VERSION.SDK_INT >= 37) return;
        try {
            Signature fakeSignature = new Signature(Base64.decode(SIGNATURE, Base64.DEFAULT));

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                HiddenApiBypass.addHiddenApiExemptions(
                        "Landroid/os/Parcel;",
                        "Landroid/content/pm",
                        "Landroid/app"
                );
            }

            Parcelable.Creator<PackageInfo> originalCreator = PackageInfo.CREATOR;
            Parcelable.Creator<PackageInfo> creator = new Parcelable.Creator<>() {
                @Override
                public PackageInfo createFromParcel(Parcel source) {
                    PackageInfo packageInfo = originalCreator.createFromParcel(source);
                    if (packageInfo.packageName != null
                            && packageInfo.packageName.equals(PACKAGE_NAME)) {
                        if (packageInfo.signatures != null && packageInfo.signatures.length > 0) {
                            packageInfo.signatures[0] = fakeSignature;
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                                && packageInfo.signingInfo != null) {
                            Signature[] signers = packageInfo.signingInfo.getApkContentsSigners();
                            if (signers != null && signers.length > 0) signers[0] = fakeSignature;
                            Signature[] history = packageInfo.signingInfo.getSigningCertificateHistory();
                            if (history != null) {
                                for (int i = 0; i < history.length; i++) history[i] = fakeSignature;
                            }
                        }
                    }
                    return packageInfo;
                }

                @Override
                public PackageInfo[] newArray(int size) {
                    return originalCreator.newArray(size);
                }
            };

            findField(PackageInfo.class, "CREATOR").set(null, creator);
            clearPackageInfoCache();
            clearParcelCreators();
            installed = true;
        } catch (Throwable error) {
            Log.w("TickbasePatch", "Certificate compatibility hook unavailable: "
                    + error.getClass().getSimpleName());
        }
    }

    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            while ((clazz = clazz.getSuperclass()) != null && !clazz.equals(Object.class)) {
                try {
                    Field field = clazz.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                }
            }
            throw e;
        }
    }

    private static void clearPackageInfoCache() {
        try {
            Field cacheField = findField(PackageManager.class, "sPackageInfoCache");
            Object cache = cacheField.get(null);
            if (cache != null) {
                cache.getClass().getMethod("clear").invoke(cache);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearParcelCreators() {
        try {
            Field creatorsField = findField(Parcel.class, "mCreators");
            Object creators = creatorsField.get(null);
            if (creators instanceof Map) {
                ((Map<?, ?>) creators).clear();
            }
        } catch (Throwable ignored) {
        }
        try {
            Field pairedField = findField(Parcel.class, "sPairedCreators");
            Object paired = pairedField.get(null);
            if (paired instanceof Map) {
                ((Map<?, ?>) paired).clear();
            }
        } catch (Throwable ignored) {
        }
    }
}
