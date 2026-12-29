package app.morphe.extension.tts;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import java.io.IOException;
import java.security.Provider;
import java.security.Security;

import javax.net.ssl.SSLContext;

/**
 * Google TTS voice downloads over MicroG's Conscrypt (from fangkampanat/google-tts-microg).
 * Replaces Google TTS' Play services provider install. Does not change TLS trust policy.
 * Morphe MicroG 8 first, else MicroG-RE 7; checks the signer (same key for both) instead of one APK's SHA-256.
 */
public final class MicrogTls {
    private static final String[] PACKAGES = {"app.morphe.android.gms", "app.revanced.android.gms"};
    private static final String PROVIDER = "GmsCore_OpenSSL";
    // Official MicroG (MorpheApp) release signing certificate, SHA-256.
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
        IOException problem = new IOException("MicroG SSL provider unavailable");
        for (String microg : PACKAGES) {
            try {
                insert(caller, microg);
                ready = true;
                Log.i("TtsMicrogTls", "MicroG Conscrypt ready from " + microg + "; platform trust and hostname checks retained");
                return;
            } catch (Exception | LinkageError failure) {
                Log.w("TtsMicrogTls", "No SSL provider from " + microg, failure);
                problem.addSuppressed(failure);
                // A provider that failed the checks must not serve the next package or a connection.
                Security.removeProvider(PROVIDER);
            }
        }
        Log.e("TtsMicrogTls", "SSL provider initialization failed", problem);
        throw problem;
    }

    private static void insert(Context caller, String microg) throws Exception {
        // Executable code is loaded from this package: only from the official MicroG signer.
        if (!caller.getPackageManager().hasSigningCertificate(microg, hex(SIGNER_SHA256), PackageManager.CERT_INPUT_SHA256)) {
            throw new IOException(microg + " is missing or not signed by the official MicroG key");
        }
        Context remote = caller.createPackageContext(microg,
                Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
        remote.getClassLoader()
                .loadClass("com.google.android.gms.providerinstaller.ProviderInstallerImpl")
                .getMethod("insertProvider", Context.class).invoke(null, remote);
        // microG catches initialization errors internally: a normal return is insufficient.
        Provider provider = Security.getProvider(PROVIDER);
        String version = microg + " " + caller.getPackageManager().getPackageInfo(microg, 0).versionName;
        if (provider == null) throw new IOException("no " + PROVIDER + " provider after insertProvider (" + version + ")");
        String providerClass = provider.getClass().getName();
        if (!providerClass.startsWith("com.google.android.gms.org.conscrypt.")) {
            throw new IOException(PROVIDER + " is " + providerClass + " from " + provider.getClass().getClassLoader() + " (" + version + ")");
        }
        if (!PROVIDER.equals(SSLContext.getDefault().getProvider().getName())) {
            throw new IOException("Default TLS context did not select MicroG Conscrypt (" + version + ")");
        }
    }
}
