package app.template.extension;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.util.Base64;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class SignatureSpoof implements InvocationHandler {
    private static final String OPLUS_CERT_DATA = "AQAAA+8wggPrMIIC06ADAgECAgkA8u780gDHGLkwDQYJKoZIhvcNAQEFBQAwgYsxCzAJBgNVBAYTAkNOMRIwEAYDVQQIDAlHdWFuZ0RvbmcxETAPBgNVBAcMCERvbmdHdWFuMQ4wDAYDVQQKDAVPcGx1czEPMA0GA1UECwwGT1NUZWFtMRQwEgYDVQQDDAtBbmRyb2lkVGVhbTEeMBwGCSqGSIb3DQEJARYPb3BsdXNAb3BsdXMuY29tMB4XDTIwMTIwMTEwMjQzMloXDTQ4MDQxODEwMjQzMlowgYsxCzAJBgNVBAYTAkNOMRIwEAYDVQQIDAlHdWFuZ0RvbmcxETAPBgNVBAcMCERvbmdHdWFuMQ4wDAYDVQQKDAVPcGx1czEPMA0GA1UECwwGT1NUZWFtMRQwEgYDVQQDDAtBbmRyb2lkVGVhbTEeMBwGCSqGSIb3DQEJARYPb3BsdXNAb3BsdXMuY29tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2tEbS5yGj549abjgqqNxTuI4P6WQH/tXjye8U9kJizeVPOXHNnuqnyDmY7J+xgqGqNuvDVXdZMpoy8vy57wyHWUS1dQPC8akg7Uk1c/esu09l1+gNdaY6mUb2y5jIgYSMlPR6Lnc22ACnypc13hpjE+oqfWBSzs5hot3mnaOJJERqpOt21P8K4cUPubwmpHHixbHIKO8zX/4mIOJNYZ8Y/7B2niCIuA9QM62HjcGlgGSoUhYML1pCQYaGvGzjy/kZMoASbZAv+UbFQ9yOA4ZNVR3z8wuHyY5jGqJhn+N1SoH9qF6ttoqigZOZSsMkwfDULCxildtN9y0tpJr/SiYdQIDAQABo1AwTjAdBgNVHQ4EFgQUSUQPlyVR74II3DErf3aqBGQcwJAwHwYDVR0jBBgwFoAUSUQPlyVR74II3DErf3aqBGQcwJAwDAYDVR0TBAUwAwEB/zANBgkqhkiG9w0BAQUFAAOCAQEA0MLeDfypaSGIyPglMdyoWPnAhSZO0jNjOHVonMITODsIjNcrXWmtqqYFGSOGJdS1iDQY6PJtOPhz2+/Ay9x4+lOK1Y4UCTzNde8t4Or5K03kHBI21WPgF/V9VG2+my+u5xkUvByqRJBL/rS2h3prXdd/gX2KdsN00JmRwrO8GHRpceTp8TvHvAwmNR1TH7CLjyivbM+LybZk4YekT83Z+f6H3nbrvuiK5QLB0csgZDRj+N6m00SYKUu6G9t12e1Rk1qNXUXKUpuAAT1qR7CpTR8wOLsw8h9D3awqz6THI2ctxUQJAEDz1sgxrUd9KGD4fvWbmfLM65TlnuzIu0u4yQ==";

    private Object base;
    private byte[][] sign;
    private String appPkgName;

    public static void hook(Context context) {
        try {
            new SignatureSpoof().install(context);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private void install(Context context) throws Exception {
        DataInputStream is = new DataInputStream(new ByteArrayInputStream(Base64.decode(OPLUS_CERT_DATA, 0)));
        int count = is.read() & 0xff;
        this.sign = new byte[count][];
        for (int i = 0; i < count; i++) {
            int len = is.readInt();
            this.sign[i] = new byte[len];
            is.readFully(this.sign[i]);
        }

        Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
        Method currentActivityThreadMethod = activityThreadClass.getDeclaredMethod("currentActivityThread");
        Object currentActivityThread = currentActivityThreadMethod.invoke(null);

        Field sPackageManagerField = activityThreadClass.getDeclaredField("sPackageManager");
        sPackageManagerField.setAccessible(true);
        Object sPackageManager = sPackageManagerField.get(currentActivityThread);

        Class<?> iPackageManagerInterface = Class.forName("android.content.pm.IPackageManager");
        this.base = sPackageManager;
        this.appPkgName = context.getPackageName();

        Object proxy = Proxy.newProxyInstance(
                iPackageManagerInterface.getClassLoader(),
                new Class<?>[]{iPackageManagerInterface},
                this
        );
        sPackageManagerField.set(currentActivityThread, proxy);

        PackageManager pm = context.getPackageManager();
        Class<?> pmClass = pm.getClass();
        while (pmClass != null) {
            try {
                Field mPmField = pmClass.getDeclaredField("mPM");
                mPmField.setAccessible(true);
                mPmField.set(pm, proxy);
                break;
            } catch (NoSuchFieldException ignored) {
                pmClass = pmClass.getSuperclass();
            }
        }
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("getPackageInfo".equals(method.getName()) && args != null && args.length >= 2) {
            String pkgName = (String) args[0];
            int flags = ((Number) args[1]).intValue();
            if ((flags & 0x40) != 0 && this.appPkgName.equals(pkgName)) {
                PackageInfo info = (PackageInfo) method.invoke(this.base, args);
                if (info != null) {
                    info.signatures = new Signature[this.sign.length];
                    for (int i = 0; i < this.sign.length; i++) {
                        info.signatures[i] = new Signature(this.sign[i]);
                    }
                }
                return info;
            }
        }
        return method.invoke(this.base, args);
    }
}
