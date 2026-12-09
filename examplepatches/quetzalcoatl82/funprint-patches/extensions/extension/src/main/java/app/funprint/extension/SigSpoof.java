package app.funprint.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.security.MessageDigest;

/**
 * Presents the original Play signing certificate to the app after Morphe re-signs it.
 * DCloud and libweexcore.so read the certificate through PackageManager, including from JNI.
 */
public final class SigSpoof {
    private static final String TAG = "FunPrintSig";
    private static final String PACKAGE_NAME = "com.fun.mxw";
    /** Play app signing certificate of Fun Print 8.10.01. Stays valid until that key rotates. */
    private static final byte[] ORIGINAL_CERT = Base64.decode(
            "MIIFiTCCA3GgAwIBAgIVANsA0MoAfe85ngCpO90sbDw76uHjMA0GCSqGSIb3DQEBCwUAMHQxCzAJBgNVBAYTAlVTMRMwEQYDVQQIEwpDYWxpZm9ybmlhMRYwFAYDVQQHEw1Nb3VudGFpbiBWaWV3MRQwEgYDVQQKEwtHb29nbGUgSW5jLjEQMA4GA1UECxMHQW5kcm9pZDEQMA4GA1UEAxMHQW5kcm9pZDAgFw0yMTExMDMxNDQ1NTdaGA8yMDUxMTEwMzE0NDU1N1owdDELMAkGA1UEBhMCVVMxEzARBgNVBAgTCkNhbGlmb3JuaWExFjAUBgNVBAcTDU1vdW50YWluIFZpZXcxFDASBgNVBAoTC0dvb2dsZSBJbmMuMRAwDgYDVQQLEwdBbmRyb2lkMRAwDgYDVQQDEwdBbmRyb2lkMIICIjANBgkqhkiG9w0BAQEFAAOCAg8AMIICCgKCAgEAx4HPH1RvyPOaruKVwHxIIyB+3299TZtMvsixdG9bNmxUjn3M4sfdxSW65oTumAysiP7sTrXN1uoLzFlZFtI+ffqtykCkaascqqBvGfhO1A5Cx+lcKsXPjZ7VPty+pZ99xpBRDZSSv6dtW+kutw/c7rPRBvp8U4llmsAhj/M9PU6P0Okl4kPQZsh7erR56F4qWMKPArCe4txfbbauCPoUM42cJHq201mERMN5hzY1BMkIhOnitdesCviO7L5t4M8Ci1nVlhdDpB/ud/Y1RHDK9Hmbf6kdrGUl2GkVTOQ+0E5QxeRUq9AX5tV57t2XUSrT2CLBqyX51+yawSaWyoY8eTO8mALZpNDzmD5WKAfBV1v1ZTQ/0jKxdNDyuikDhEs/J0BN9KyY1K9asXWBRNbXPHqHhl6rho+zGPxjqoDGiKcb3wp+a2eZgM2GEauFSd5YfiYlAsfZMJ7fpOoE3OI5kF8Y2CJMh1dRQ7e2dTYQXwrCxs3WdWc6jvCPwnjryu18uJ/743JXiY/YO0fk7KHwDRlA9vULNejhmiRn+tkyXQyYoxwJQf+rkTnFDU1ldNVGLUTCahwsWVh4zK3mU/L+j2dd0LPFi8O6/TMeG1eGNQC4L1YaoBi2Tb20paBzBHDOeYcGJrd7YCJqCIi7EbweRr0nQkrp/1UIP5TskMu/KBECAwEAAaMQMA4wDAYDVR0TBAUwAwEB/zANBgkqhkiG9w0BAQsFAAOCAgEAu+wr2gP+DhVytJNs0gQK95MfT4Z5RVhHU/3zHouSkqC+qXEJEm7b7BDycufkkxZsNI/E7lK7QtsbODnWucY2pwaX3KWdDlstAho+U0EEP83gQH7suTpY4H7VLtEV6vey8wnbsoIv+sxXEAOa9f8WP1qZr86qlgc6elcMZFgYqYQh9ejYHfhXk2ai1oKhoAaGiZ/2cH7CNziUKvHYbATmG1yvel/c8u/WQNuOU8u8EX7uUSZOKH3Dqe0RSmuOf9iv7iY06CzIDItV8mh93YnMMcpvyMBzHKpRcctGa8zbOaxj1EbVl2qW0CmBVSYjIvaUyGaVhjhQlD8EdHMEGLOOoAsL0kQ5GZyW5rswlbjWg0UQMI6ByVCtNNyUUTnH1D/SW8tZJ//jnbMN/CfNiMUVjs4gksZ5PmJ3D2r8URcVXFNXU59bkP2jAYYE7WOhdtm6sTijZFqkYAW4vhVl7ock++6ZzJa9f5YKwy+peaL8tw5WlPUAdHw0AJrogb4ReL+XbL3TY8/Ho6Ef7bZNV4k1x2ZkQfGTzEXzcoZMrfU+z2zTk58+i2f5WfqigYU1SjZPoX383gv95XG6G3OQim9HkTqYPafYqdgid0WOUJ618saxG0P5fn9CsrONFEw+oBWkjN73L3x6+76xXc9qbwQ2fTHzhque7LNysSnGXfTzshI=",
            Base64.DEFAULT
    );
    private static boolean installed;

    private SigSpoof() {
    }

    public static void install(Context context) {
        if (installed) {
            return;
        }
        try {
            Signature signature = new Signature(ORIGINAL_CERT);
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Method current = activityThread.getDeclaredMethod("currentActivityThread");
            current.setAccessible(true);
            Object thread = current.invoke(null);
            Field packageManagerField = activityThread.getDeclaredField("sPackageManager");
            packageManagerField.setAccessible(true);
            Object original = packageManagerField.get(thread);
            if (original == null) {
                Log.e(TAG, "sPackageManager null");
                return;
            }
            Class<?> iPackageManager = Class.forName("android.content.pm.IPackageManager");
            Object proxy = Proxy.newProxyInstance(
                    original.getClass().getClassLoader(),
                    new Class<?>[]{iPackageManager},
                    new Handler(original, signature)
            );
            packageManagerField.set(thread, proxy);
            try {
                PackageManager manager = context.getPackageManager();
                Field field = manager.getClass().getDeclaredField("mPM");
                field.setAccessible(true);
                field.set(manager, proxy);
            } catch (Throwable ignored) {
            }
            installed = true;
            Log.i(TAG, "signature spoof installed");
        } catch (Throwable error) {
            Log.e(TAG, "install failed", error);
        }
    }

    /** Lowercase SHA-1 of the original Play certificate, the form DCloud compares. */
    public static String sha1() {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(ORIGINAL_CERT);
            char[] hex = "0123456789abcdef".toCharArray();
            char[] out = new char[digest.length * 2];
            for (int i = 0; i < digest.length; i++) {
                int value = digest[i] & 0xff;
                out[i * 2] = hex[value >>> 4];
                out[i * 2 + 1] = hex[value & 0x0f];
            }
            return new String(out);
        } catch (Throwable error) {
            return "691c7ffda61db0698a84afa715ae342ea99af971";
        }
    }

    private static void patch(PackageInfo info, Signature signature) {
        try {
            info.signatures = new Signature[]{signature};
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT < 28) {
            return;
        }
        try {
            Field signingInfoField = PackageInfo.class.getDeclaredField("signingInfo");
            signingInfoField.setAccessible(true);
            Object signingInfo = signingInfoField.get(info);
            if (signingInfo == null) {
                return;
            }
            for (Field field : signingInfo.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(signingInfo);
                if (value instanceof Signature[]) {
                    field.set(signingInfo, new Signature[]{signature});
                } else if (value != null && value.getClass().getName().contains("SigningDetails")) {
                    for (Field detail : value.getClass().getDeclaredFields()) {
                        detail.setAccessible(true);
                        if (detail.get(value) instanceof Signature[]) {
                            detail.set(value, new Signature[]{signature});
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class Handler implements InvocationHandler {
        private final Object original;
        private final Signature signature;

        Handler(Object original, Signature signature) {
            this.original = original;
            this.signature = signature;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object result;
            try {
                result = method.invoke(original, args);
            } catch (InvocationTargetException error) {
                Throwable cause = error.getCause();
                throw cause != null ? cause : error;
            }
            try {
                if (result instanceof PackageInfo && PACKAGE_NAME.equals(((PackageInfo) result).packageName)) {
                    patch((PackageInfo) result, signature);
                }
            } catch (Throwable error) {
                Log.w(TAG, "patch fail", error);
            }
            return result;
        }
    }
}
