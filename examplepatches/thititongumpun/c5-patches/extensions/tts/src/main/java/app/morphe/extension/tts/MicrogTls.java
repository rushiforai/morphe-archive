package app.morphe.extension.tts;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import java.io.IOException;
import java.security.Provider;
import java.security.Security;

import javax.net.ssl.SSLContext;

/**
 * Google TTS voice downloads over MicroG-RE's Conscrypt (from fangkampanat/google-tts-microg).
 * Replaces Google TTS' Play services provider install. Does not change TLS trust policy.
 * Checks MicroG-RE's signer (same key for 7.2.1 through 7.6.1) instead of one APK's SHA-256.
 */
public final class MicrogTls {
    private static final String PACKAGE = "app.revanced.android.gms";
    private static final String PROVIDER = "GmsCore_OpenSSL";
    // Official MicroG-RE (MorpheApp) release signing certificate, SHA-256.
    private static final String SIGNER_SHA256 = "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7";
    private static boolean ready;

    private MicrogTls() {
    }

    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) out[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return out;
    }

    public static synchronized void install(Context caller) throws IOException {
        if (ready && Security.getProvider(PROVIDER) != null) return;
        try {
            // Executable code is loaded from this package: only from the official MicroG-RE signer.
            if (!caller.getPackageManager().hasSigningCertificate(PACKAGE, hex(SIGNER_SHA256),
                    PackageManager.CERT_INPUT_SHA256)) {
                throw new IOException("MicroG-RE is missing or not signed by the official MicroG-RE key");
            }
            Context remote = caller.createPackageContext(PACKAGE,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
            remote.getClassLoader()
                    .loadClass("com.google.android.gms.providerinstaller.ProviderInstallerImpl")
                    .getMethod("insertProvider", Context.class).invoke(null, remote);
            Provider provider = Security.getProvider(PROVIDER);
            // microG catches initialization errors internally: a normal return is insufficient.
            String microg = "MicroG-RE " + caller.getPackageManager().getPackageInfo(PACKAGE, 0).versionName;
            if (provider == null) {
                throw new IOException("MicroG Conscrypt provider was not installed: no " + PROVIDER
                        + " provider after insertProvider (" + microg + ")");
            }
            String providerClass = provider.getClass().getName();
            if (!providerClass.startsWith("com.google.android.gms.org.conscrypt.")) {
                throw new IOException("MicroG Conscrypt provider was not installed: " + PROVIDER
                        + " is " + providerClass + " from " + provider.getClass().getClassLoader()
                        + " (" + microg + ")");
            }
            if (!PROVIDER.equals(SSLContext.getDefault().getProvider().getName())) {
                throw new IOException("Default TLS context did not select MicroG Conscrypt");
            }
            ready = true;
            Log.i("TtsMicrogTls", "MicroG Conscrypt ready; platform trust and hostname checks retained");
        } catch (IOException failure) {
            Log.e("TtsMicrogTls", "SSL provider initialization failed", failure);
            throw failure;
        } catch (Exception | LinkageError failure) {
            Log.e("TtsMicrogTls", "SSL provider initialization failed", failure);
            throw new IOException("MicroG SSL provider unavailable", failure);
        }
    }
}
