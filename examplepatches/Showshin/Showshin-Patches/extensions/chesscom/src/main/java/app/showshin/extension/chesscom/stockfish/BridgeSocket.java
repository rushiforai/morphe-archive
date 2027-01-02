package app.showshin.extension.chesscom.stockfish;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * Shared TLS 1.2+ transport, SHA-256 certificate fingerprint pinning, and HMAC-SHA256
 * challenge-response authentication helper for sf-bridge clients (NetEngine, BridgeBenchmark,
 * and BridgeDiscovery).
 */
final class BridgeSocket {
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    static final class Session {
        final SSLSocket socket;
        final String peerFingerprint;

        Session(SSLSocket socket, String peerFingerprint) {
            this.socket = socket;
            this.peerFingerprint = peerFingerprint;
        }
    }

    static final class ProbeResult {
        final String greeting;
        final String fingerprint;

        ProbeResult(String greeting, String fingerprint) {
            this.greeting = greeting;
            this.fingerprint = fingerprint;
        }
    }

    private BridgeSocket() {}

    /**
     * Opens a TLS 1.2+ socket to {@code host:port} and validates the peer's leaf certificate
     * against {@code pinnedFingerprint}. When {@code pinnedFingerprint} is empty and
     * {@code allowTofu} is true (explicit user-configured host on first connect), records the
     * certificate fingerprint so the caller can pin it after HMAC authentication succeeds.
     */
    static Session open(String host, int port, int connectTimeoutMs, int soTimeoutMs,
                        String pinnedFingerprint, boolean allowTofu) throws IOException {
        String expected = BridgeSettings.normalizeFingerprint(pinnedFingerprint);
        if (expected.isEmpty() && !allowTofu) {
            throw new IOException("TLS fingerprint not pinned for auto-scan");
        }
        String[] observed = new String[1];
        SSLSocket ssl = null;
        Socket raw = new Socket();
        try {
            raw.connect(new InetSocketAddress(host, port), connectTimeoutMs);
            raw.setTcpNoDelay(true);
            raw.setSoTimeout(soTimeoutMs);

            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, new TrustManager[]{new PinningTrustManager(expected, observed)}, new SecureRandom());
            ssl = (SSLSocket) ctx.getSocketFactory().createSocket(raw, host, port, true);
            ssl.setTcpNoDelay(true);
            ssl.setSoTimeout(soTimeoutMs);
            limitProtocols(ssl);
            ssl.startHandshake();
            if (observed[0] == null || observed[0].isEmpty()) {
                throw new IOException("No peer certificate received from bridge");
            }
            return new Session(ssl, observed[0]);
        } catch (GeneralSecurityException e) {
            closeQuietly(ssl != null ? ssl : raw);
            throw new IOException("TLS setup failed: " + e.getMessage(), e);
        } catch (IOException e) {
            closeQuietly(ssl != null ? ssl : raw);
            throw e;
        }
    }

    /**
     * Performs a read-only TLS probe (never sends auth or token) to read the 1-line sf-bridge
     * greeting and capture the peer certificate's SHA-256 fingerprint for LAN discovery.
     */
    static ProbeResult probeGreeting(String host, int port, int timeoutMs) {
        try {
            Session session = open(host, port, timeoutMs, timeoutMs, "", true);
            try {
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(session.socket.getInputStream(), StandardCharsets.UTF_8), 512);
                String line = reader.readLine();
                if (line != null && line.trim().startsWith("sf-bridge")) {
                    return new ProbeResult(line.trim(), session.peerFingerprint);
                }
            } finally {
                closeQuietly(session.socket);
            }
        } catch (IOException ignored) {
            // Not a TLS sf-bridge on this host.
        }
        return null;
    }

    /**
     * Extracts the per-connection {@code nonce} from the bridge greeting and builds the
     * {@code auth hmac <hex>} line so the raw token is never transmitted over the wire.
     */
    static String buildAuthLine(String token, String greeting) throws IOException {
        String nonce = nonceIn(greeting);
        if (nonce == null) {
            throw new IOException("Bridge uses an outdated protocol without challenge-response auth; update sf-bridge");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(token.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(("sf-bridge:" + nonce).getBytes(StandardCharsets.UTF_8));
            return "auth hmac " + toHexLower(digest);
        } catch (GeneralSecurityException e) {
            throw new IOException("HMAC-SHA256 unavailable", e);
        }
    }

    static String nonceIn(String greeting) {
        if (greeting == null) return null;
        String[] parts = greeting.trim().split("\\s+");
        for (int i = 0; i + 1 < parts.length; i++) {
            if ("nonce".equals(parts[i]) && parts[i + 1].matches("[0-9a-fA-F]{32}")) {
                return parts[i + 1];
            }
        }
        return null;
    }

    private static void limitProtocols(SSLSocket ssl) {
        String[] supported = ssl.getSupportedProtocols();
        java.util.List<String> enabled = new java.util.ArrayList<>();
        for (String p : supported) {
            if ("TLSv1.3".equals(p) || "TLSv1.2".equals(p)) enabled.add(p);
        }
        if (!enabled.isEmpty()) ssl.setEnabledProtocols(enabled.toArray(new String[0]));
    }

    private static String sha256Upper(byte[] der) throws CertificateException {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(der);
            return toHexLower(digest).toUpperCase(Locale.ROOT);
        } catch (GeneralSecurityException e) {
            throw new CertificateException("SHA-256 unavailable", e);
        }
    }

    private static String toHexLower(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = HEX[v >>> 4];
            out[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(out);
    }

    private static void closeQuietly(Socket socket) {
        if (socket == null) return;
        try { socket.close(); } catch (IOException ignored) { /* already closed */ }
    }

    private static final class PinningTrustManager implements X509TrustManager {
        private final String expectedFp;
        private final String[] observedFp;

        PinningTrustManager(String expectedFp, String[] observedFp) {
            this.expectedFp = expectedFp;
            this.observedFp = observedFp;
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            throw new CertificateException("Client certs not supported");
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            if (chain == null || chain.length == 0 || chain[0] == null) {
                throw new CertificateException("Empty server certificate chain");
            }
            String fp = sha256Upper(chain[0].getEncoded());
            observedFp[0] = fp;
            if (!expectedFp.isEmpty()) {
                byte[] a = expectedFp.getBytes(StandardCharsets.US_ASCII);
                byte[] b = fp.getBytes(StandardCharsets.US_ASCII);
                if (!MessageDigest.isEqual(a, b)) {
                    throw new CertificateException("sf-bridge TLS fingerprint mismatch");
                }
            }
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
