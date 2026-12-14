package app.aqua.extension.facebook.shared;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Process;
import android.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Returns Facebook's original signing certificate when Facebook's internal security/intent-scope
 * checks inspect this app's own package on a re-signed build.
 *
 * Without this, Facebook does not trust its own re-signed certificate and silently drops taps on
 * intent-scoped screens such as profiles, Pages, and groups opened from Search results.
 */
@SuppressWarnings("unused")
public final class FacebookSignature {

    private static final String PACKAGE = "com.facebook.katana";

    /** Original signing certificate of Facebook (DER in Base64, SHA-1 8a3c4b26...fa2b9). */
    private static final String CERTIFICATE =
        "MIICaDCCAdECBEqcRhAwDQYJKoZIhvcNAQEEBQAwejELMAkGA1UEBhMCVVMxCzAJBgNVBAgTAkNBMRIwEAYDVQQH" +
        "EwlQYWxvIEFsdG8xGDAWBgNVBAoTD0ZhY2Vib29rIE1vYmlsZTERMA8GA1UECxMIRmFjZWJvb2sxHTAbBgNVBAMT" +
        "FEZhY2Vib29rIENvcnBvcmF0aW9uMCAXDTA5MDgzMTIxNTIxNloYDzIwNTAwOTI1MjE1MjE2WjB6MQswCQYDVQQG" +
        "EwJVUzELMAkGA1UECBMCQ0ExEjAQBgNVBAcTCVBhbG8gQWx0bzEYMBYGA1UEChMPRmFjZWJvb2sgTW9iaWxlMREw" +
        "DwYDVQQLEwhGYWNlYm9vazEdMBsGA1UEAxMURmFjZWJvb2sgQ29ycG9yYXRpb24wgZ8wDQYJKoZIhvcNAQEBBQAD" +
        "gY0AMIGJAoGBAMIH1R3464yX2TugyMEALJKPqwDcG0L8peZumcwwI+0tIU2CK8WejjXdz19Ex66K3lDX4MQ09QDm" +
        "wTH0ooNPmH/EZAYRXeIBjruw1aPCYb2XWBzP73avxxNabVnohV7NfqzI+HN+eUxgp2HFNrcrEfrI5gP12hotVKoQ" +
        "O4oTwNvBAgMBAAEwDQYJKoZIhvcNAQEEBQADgYEAXum+i8uyUGSNO3QSkKgqHJ3C52oK8vIijx2fnEAHUpxEanAX" +
        "XFqQDVFBgShm20a+ZVniFBYWSDmYIR9KZzFJ+yIyoQ0kdmOyapAx4V+EvBx00UH/mKAtdvhbLIqyVxtkabIy2Odo" +
        "p/fKBPer5Kd1YVkWwHlAZWtYcXRXtCvZKKI=";

    private static volatile List<Signature> original;

    private FacebookSignature() {}

    /**
     * Returns Facebook's original certificate list if {@code info} describes the running app, or
     * {@code null} to fall through to the system-reported signers for any other package.
     */
    public static List<Signature> originalSigners(PackageInfo info) {
        if (!isThisApp(info)) {
            return null;
        }
        return meta();
    }

    private static List<Signature> meta() {
        List<Signature> signers = original;
        if (signers == null) {
            signers = Collections.singletonList(
                new Signature(Base64.decode(CERTIFICATE, Base64.DEFAULT))
            );
            original = signers;
        }
        return signers;
    }

    private static boolean isThisApp(PackageInfo info) {
        if (info == null || info.packageName == null) {
            return false;
        }
        ApplicationInfo app = info.applicationInfo;
        boolean isolated = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && Process.isIsolated();
        if (app == null || isolated) {
            return PACKAGE.equals(info.packageName);
        }
        return app.uid == Process.myUid() && info.packageName.equals(app.packageName);
    }
}
