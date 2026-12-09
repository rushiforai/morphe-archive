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
 * Used for native HttpsURLConnection calls, which already run off the main thread.
 */
final class KeyChainKeyManager extends X509ExtendedKeyManager {
    private final Context context;

    KeyChainKeyManager(Context context) {
        this.context = context;
    }

    @Override
    public String chooseClientAlias(String[] keyTypes, Principal[] issuers, Socket socket) {
        return ClientCertificateManager.getAlias(context);
    }

    @Override
    public String chooseEngineClientAlias(String[] keyTypes, Principal[] issuers, SSLEngine engine) {
        return ClientCertificateManager.getAlias(context);
    }

    @Override
    public X509Certificate[] getCertificateChain(String alias) {
        if (alias == null) return null;
        try {
            return KeyChain.getCertificateChain(context, alias);
        } catch (Exception e) {
            Log.w(ClientCertificateManager.TAG, "Could not load certificate chain", e);
            return null;
        }
    }

    @Override
    public PrivateKey getPrivateKey(String alias) {
        if (alias == null) return null;
        try {
            return KeyChain.getPrivateKey(context, alias);
        } catch (Exception e) {
            Log.w(ClientCertificateManager.TAG, "Could not load private key", e);
            return null;
        }
    }

    @Override
    public String[] getClientAliases(String keyType, Principal[] issuers) {
        String alias = ClientCertificateManager.getAlias(context);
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
