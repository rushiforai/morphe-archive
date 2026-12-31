package app.wouter0100.extension.mtls;

import android.content.Context;
import android.security.KeyChain;
import android.util.Log;

import java.net.Socket;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedKeyManager;

/**
 * Client-side key manager that offers the KeyChain certificate chosen in the app.
 * Used for native HTTP clients (HttpsURLConnection, OkHttp), which run off the main thread.
 *
 * The context is looked up on every call, so a key manager created before
 * {@link ClientCertificateManager#initialize(Context)} still works once the app has started.
 */
final class KeyChainKeyManager extends X509ExtendedKeyManager {
    private static String alias() {
        Context context = ClientCertificateManager.getContext();
        return context == null ? null : ClientCertificateManager.getAlias(context);
    }

    @Override
    public String chooseClientAlias(String[] keyTypes, Principal[] issuers, Socket socket) {
        return alias();
    }

    @Override
    public String chooseEngineClientAlias(String[] keyTypes, Principal[] issuers, SSLEngine engine) {
        return alias();
    }

    @Override
    public X509Certificate[] getCertificateChain(String alias) {
        Context context = ClientCertificateManager.getContext();
        if (alias == null || context == null) return null;
        try {
            return KeyChain.getCertificateChain(context, alias);
        } catch (Exception e) {
            Log.w(ClientCertificateManager.TAG, "Could not load certificate chain", e);
            return null;
        }
    }

    @Override
    public PrivateKey getPrivateKey(String alias) {
        Context context = ClientCertificateManager.getContext();
        if (alias == null || context == null) return null;
        try {
            return KeyChain.getPrivateKey(context, alias);
        } catch (Exception e) {
            Log.w(ClientCertificateManager.TAG, "Could not load private key", e);
            return null;
        }
    }

    @Override
    public String[] getClientAliases(String keyType, Principal[] issuers) {
        String alias = alias();
        return alias == null ? null : new String[]{alias};
    }

    @Override
    public String[] getServerAliases(String keyType, Principal[] issuers) {
        return null;
    }

    @Override
    public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
        return null;
    }
}
