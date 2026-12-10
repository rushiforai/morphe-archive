package dev.betteronenote.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.util.Base64;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.Locale;

@SuppressWarnings("unused")
public final class NonRootSpoof {
    private static final String ONENOTE_PACKAGE = "com.microsoft.office.onenote";

    // Stock Microsoft OneNote signing certificate DER (extracted from META-INF/MSFTSIG.RSA)
    private static final String STOCK_CERT_DER_B64 =
        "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";

    private static volatile byte[] certDer;
    private static volatile Signature stockSig;

    private NonRootSpoof() {}

    private static byte[] der() {
        byte[] d = certDer;
        if (d == null) {
            d = Base64.decode(STOCK_CERT_DER_B64, Base64.DEFAULT);
            certDer = d;
        }
        return d;
    }

    private static byte[] digest(String algo) {
        try {
            return MessageDigest.getInstance(algo).digest(der());
        } catch (Exception e) {
            return null;
        }
    }

    private static Signature stockSignature() {
        Signature s = stockSig;
        if (s == null) {
            s = new Signature(der());
            stockSig = s;
        }
        return s;
    }

    public static PackageInfo spoofPackageInfo(PackageInfo info) {
        if (info != null && ONENOTE_PACKAGE.equals(info.packageName)) {
            info.signatures = new Signature[]{stockSignature()};
        }
        return info;
    }

    public static Signature[] spoofSignatures(PackageInfo info) {
        if (info != null && ONENOTE_PACKAGE.equals(info.packageName)) {
            return new Signature[]{stockSignature()};
        }
        return null;
    }

    public static String sha1ForPackage(String packageName) {
        if (!ONENOTE_PACKAGE.equals(packageName)) return null;
        byte[] d = digest("SHA-1");
        return d != null ? Base64.encodeToString(d, Base64.NO_WRAP) : null;
    }

    public static String sha512ForPackage(String packageName) {
        if (!ONENOTE_PACKAGE.equals(packageName)) return null;
        byte[] d = digest("SHA-512");
        return d != null ? Base64.encodeToString(d, Base64.NO_WRAP) : null;
    }

    public static String sha256ColonHex() {
        byte[] d = digest("SHA-256");
        if (d == null) return "";
        StringBuilder sb = new StringBuilder(d.length * 3);
        for (int i = 0; i < d.length; i++) {
            if (i > 0) sb.append(':');
            sb.append(String.format(Locale.ROOT, "%02X", d[i] & 0xFF));
        }
        return sb.toString();
    }

    public static String[] sha256UrlArray(Context context, String packageName) {
        if (packageName == null || ONENOTE_PACKAGE.equals(packageName)) {
            byte[] d = digest("SHA-256");
            if (d != null) {
                return new String[]{Base64.encodeToString(d, Base64.URL_SAFE | Base64.NO_WRAP)};
            }
        }
        return null;
    }

    public static Object createBrokerRejection(Object caller) {
        try {
            ClassLoader cl = caller != null ? caller.getClass().getClassLoader() : NonRootSpoof.class.getClassLoader();
            Class<?> factory = Class.forName("com.microsoft.identity.internal.BrokerEligibilityResponseFactory", false, cl);
            Method m = factory.getDeclaredMethod("createRejection", String.class);
            m.setAccessible(true);
            return m.invoke(null, "Disabled");
        } catch (Throwable ignored) {
            return null;
        }
    }
}
