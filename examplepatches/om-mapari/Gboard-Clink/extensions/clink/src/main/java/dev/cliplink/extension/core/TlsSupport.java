package dev.cliplink.extension.core;

import java.net.Socket;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;

/** TLS 1.3 setup for the phone (the TLS server). */
public final class TlsSupport {
    public static final String PROTOCOL = "TLSv1.3";

    private TlsSupport() {
    }

    /**
     * True when this runtime supports TLS 1.3. Android has it from Android 10 (API 29).
     * On older systems the service must not start.
     */
    public static boolean isAvailable() {
        try {
            SSLContext context = SSLContext.getInstance(PROTOCOL);
            context.init(null, null, null);
            SSLParameters supported = context.getSupportedSSLParameters();
            for (String protocol : supported.getProtocols()) {
                if (PROTOCOL.equals(protocol)) {
                    return true;
                }
            }
            return false;
        } catch (GeneralSecurityException e) {
            return false;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Tells the trust manager if a client certificate fingerprint is accepted now. */
    interface TrustPolicy {
        boolean isAllowed(String fingerprint);
    }

    /** Builds the server context. The key and certificate stay in memory only. */
    static SSLContext serverContext(Identity identity, TrustPolicy policy, SecureRandom random)
            throws GeneralSecurityException {
        char[] password = new char[24];
        byte[] bytes = new byte[password.length];
        random.nextBytes(bytes);
        for (int i = 0; i < password.length; i++) {
            password[i] = (char) ('a' + ((bytes[i] & 0xff) % 26));
        }
        try {
            KeyStore store = KeyStore.getInstance("PKCS12");
            try {
                store.load(null, null);
            } catch (java.io.IOException e) {
                throw new GeneralSecurityException(e);
            }
            store.setKeyEntry("clink", identity.privateKey(), password,
                    new java.security.cert.Certificate[] {identity.certificate()});
            KeyManagerFactory factory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            factory.init(store, password);
            SSLContext context = SSLContext.getInstance(PROTOCOL);
            context.init(factory.getKeyManagers(), new TrustManager[] {new ClientTrust(policy)}, random);
            return context;
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    /** Accepts a client certificate only when the policy allows its fingerprint. */
    static final class ClientTrust extends X509ExtendedTrustManager {
        private final TrustPolicy policy;

        ClientTrust(TrustPolicy policy) {
            this.policy = policy;
        }

        private void check(X509Certificate[] chain) throws CertificateException {
            if (chain == null || chain.length == 0) {
                throw new CertificateException("no client certificate");
            }
            String fingerprint = Hex.sha256Hex(chain[0].getEncoded());
            if (!policy.isAllowed(fingerprint)) {
                throw new CertificateException("client certificate is not trusted");
            }
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket)
                throws CertificateException {
            check(chain);
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
                throws CertificateException {
            check(chain);
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            check(chain);
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket)
                throws CertificateException {
            throw new CertificateException("this trust manager is for servers only");
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
                throws CertificateException {
            throw new CertificateException("this trust manager is for servers only");
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            throw new CertificateException("this trust manager is for servers only");
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
