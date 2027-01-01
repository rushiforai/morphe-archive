package dev.cliplink.extension.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;

/** Helpers for tests that run the server and a Java client over real TLS on loopback. */
final class FlowSupport {
    private FlowSupport() {
    }

    static final String CLIENT_NAME = "Test PC";
    static final String PHONE_NAME = "Test Phone";

    // -------------------------------------------------------------------------------------
    // Clock
    // -------------------------------------------------------------------------------------

    static final class TestClock implements Clock {
        final AtomicLong now = new AtomicLong(1_767_000_000_000L);

        @Override
        public long nowMs() {
            return now.get();
        }

        void advanceSeconds(long seconds) {
            now.addAndGet(seconds * 1000L);
        }

        long nowSeconds() {
            return now.get() / 1000L;
        }
    }

    // -------------------------------------------------------------------------------------
    // Listener that records events
    // -------------------------------------------------------------------------------------

    static class Events implements ServerListener {
        private final List<String> events = new ArrayList<String>();
        final List<byte[]> images = new ArrayList<byte[]>();
        final List<String> texts = new ArrayList<String>();
        final List<String> imageMimes = new ArrayList<String>();
        final List<String> openedNames = new ArrayList<String>();
        volatile boolean imageSyncValue = true;

        private synchronized void add(String event) {
            events.add(event);
            notifyAll();
        }

        synchronized List<String> snapshot() {
            return new ArrayList<String>(events);
        }

        synchronized int count(String exact) {
            int n = 0;
            for (String e : events) {
                if (e.equals(exact)) {
                    n++;
                }
            }
            return n;
        }

        /** Waits for an event. Returns true when it came. */
        synchronized boolean await(String exact, long timeoutMs) throws InterruptedException {
            long end = System.currentTimeMillis() + timeoutMs;
            while (!events.contains(exact)) {
                long left = end - System.currentTimeMillis();
                if (left <= 0) {
                    return false;
                }
                wait(left);
            }
            return true;
        }

        void require(String exact) throws InterruptedException {
            assertTrue("missing event " + exact + " in " + snapshot(), await(exact, 5000));
        }

        @Override
        public void onSessionOpened(PairedDesktop d) {
            synchronized (this) {
                openedNames.add(d.name);
            }
            add("opened:" + d.desktopId);
        }

        @Override
        public void onSessionClosed(PairedDesktop d) {
            add("closed:" + d.desktopId);
        }

        @Override
        public void onPaired(PairedDesktop d) {
            add("paired:" + d.desktopId);
        }

        @Override
        public void onPairingWindowClosed(String reason) {
            add("window:" + reason);
        }

        @Override
        public void onRevoked(String desktopId) {
            add("revoked:" + desktopId);
        }

        @Override
        public void onClipText(PairedDesktop from, String id, String origin, String hash, long ts, String text) {
            synchronized (this) {
                texts.add(text);
            }
            add("text:" + id);
        }

        @Override
        public void onClipImage(PairedDesktop from, String id, String origin, String hash, long ts, String mime,
                int width, int height, byte[] bytes) {
            synchronized (this) {
                images.add(bytes);
                imageMimes.add(mime + " " + width + "x" + height);
            }
            add("image:" + id);
        }

        @Override
        public void onAck(PairedDesktop from, String id) {
            add("ack:" + id);
        }

        @Override
        public void onPeerError(PairedDesktop from, String code, String message) {
            add("peererror:" + code);
        }

        @Override
        public boolean onSetImageSync(PairedDesktop from, boolean enabled) {
            imageSyncValue = enabled;
            add("imagesync:" + enabled);
            return imageSyncValue;
        }
    }

    // -------------------------------------------------------------------------------------
    // Server fixture
    // -------------------------------------------------------------------------------------

    static final class Harness implements Closeable {
        final File dir;
        final Identity identity;
        final FilePairedStore store;
        final Events events = new Events();
        final TestClock clock = new TestClock();
        final ClinkServer server;
        final SecureRandom random = new SecureRandom();
        byte[] secret = new byte[16];

        Harness(File dir) throws IOException {
            this(dir, Limits.FIRST_FRAME_TIMEOUT_MS, Limits.IDLE_TIMEOUT_MS, Limits.PING_AFTER_MS);
        }

        Harness(File dir, long firstFrameMs, long idleMs, long pingAfterMs) throws IOException {
            this(dir, firstFrameMs, idleMs, pingAfterMs, Limits.WRITE_STALL_MS);
        }

        Harness(File dir, long firstFrameMs, long idleMs, long pingAfterMs, long writeStallMs)
                throws IOException {
            this.dir = dir;
            dir.mkdirs();
            this.identity = Identity.loadOrCreate(new File(dir, "phone-identity"), random);
            this.store = new FilePairedStore(new File(dir, "paired.json"));
            ServerConfig config = ServerConfig.builder(PHONE_NAME)
                    .clock(clock)
                    .bindAddress(InetAddress.getLoopbackAddress())
                    .timeouts(firstFrameMs, idleMs, pingAfterMs)
                    .writeStallMs(writeStallMs)
                    .build();
            this.server = new ClinkServer(identity, store, events, config);
            this.server.start();
        }

        int port() {
            return server.port();
        }

        /** Opens a window with a fresh secret. The secret stays in {@link #secret}. */
        void openWindow() {
            random.nextBytes(secret);
            server.openPairingWindow(secret, clock.nowSeconds() + 120);
        }

        TestClient connect(Identity clientIdentity) throws IOException {
            return TestClient.connect(port(), clientIdentity);
        }

        /** Builds a valid PAIR_REQUEST for {@code client}. */
        Message pairRequest(TestClient client, Identity clientIdentity, byte[] withSecret) {
            String nonceD = B64U.encode(randomBytes(16));
            String proof = PairingProof.proofDesktop(withSecret, client.serverFingerprint,
                    clientIdentity.fingerprint(), nonceD);
            return Message.pairRequest(clientIdentity.deviceId(), CLIENT_NAME, nonceD, proof);
        }

        /** Runs a full pairing. The window must be open. Returns the PAIR_OK message. */
        Message pair(Identity clientIdentity) throws Exception {
            TestClient c = connect(clientIdentity);
            try {
                assertEquals(identity.fingerprint(), c.serverFingerprint);
                Message request = pairRequest(c, clientIdentity, secret);
                c.send(request);
                Message reply = c.recv();
                assertNotNull(reply);
                assertEquals(reply.toJson(), Message.Type.PAIR_OK, reply.type);
                assertEquals(PairingProof.proofPhone(secret, identity.fingerprint(), clientIdentity.fingerprint(),
                        request.nonceD, reply.nonceP), reply.proofP);
                c.assertClosedByPeer();
                return reply;
            } finally {
                c.close();
            }
        }

        /**
         * Tries to pair with {@code withSecret} and reports whether the server refused the
         * connection. The refusal can show in the handshake call or in the first read.
         */
        boolean refusedAtHandshake(Identity clientIdentity, byte[] withSecret) throws Exception {
            TestClient c;
            try {
                c = connect(clientIdentity);
            } catch (IOException e) {
                return true;
            }
            try {
                c.trySend(pairRequest(c, clientIdentity, withSecret));
                return c.isRefused();
            } finally {
                c.close();
            }
        }

        /** Connects a paired client and finishes the HELLO exchange. */
        TestClient hello(Identity clientIdentity) throws Exception {
            TestClient c = connect(clientIdentity);
            c.send(Message.hello(clientIdentity.deviceId(), CLIENT_NAME, "desktop"));
            Message reply = c.recv();
            assertNotNull(reply);
            assertEquals(Message.Type.HELLO, reply.type);
            assertEquals(identity.deviceId(), reply.deviceId);
            assertEquals("phone", reply.role);
            assertEquals(PHONE_NAME, reply.deviceName);
            events.require("opened:" + clientIdentity.deviceId());
            return c;
        }

        @Override
        public void close() {
            server.stop();
        }
    }

    static byte[] randomBytes(int n) {
        byte[] bytes = new byte[n];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }

    // -------------------------------------------------------------------------------------
    // TLS client
    // -------------------------------------------------------------------------------------

    static final class TestClient implements Closeable {
        final SSLSocket socket;
        final InputStream in;
        final OutputStream out;
        String serverFingerprint;

        private TestClient(SSLSocket socket) throws IOException {
            this.socket = socket;
            this.in = socket.getInputStream();
            this.out = socket.getOutputStream();
        }

        static TestClient connect(int port, Identity identity) throws IOException {
            return connect(port, identity, new String[] {TlsSupport.PROTOCOL});
        }

        static TestClient connect(int port, Identity identity, String[] protocols) throws IOException {
            try {
                SSLContext context = clientContext(identity);
                SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket();
                socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 5000);
                socket.setEnabledProtocols(protocols);
                socket.setSoTimeout(5000);
                socket.startHandshake();
                TestClient client = new TestClient(socket);
                Certificate[] chain = socket.getSession().getPeerCertificates();
                client.serverFingerprint = Hex.sha256Hex(chain[0].getEncoded());
                return client;
            } catch (java.security.GeneralSecurityException e) {
                throw new IOException(e);
            }
        }

        void send(Message m) throws IOException {
            try {
                Frames.write(out, m.toJsonUtf8(), Limits.MAX_FRAME);
            } catch (ProtocolException e) {
                throw new IOException(e);
            }
        }

        /** Sends, and ignores a failure. A refused client can see a reset. */
        void trySend(Message m) {
            try {
                send(m);
            } catch (IOException e) {
                // ok
            }
        }

        void trySendRaw(byte[] bytes) {
            try {
                sendRaw(bytes);
            } catch (IOException e) {
                // ok
            }
        }

        void sendRaw(byte[] bytes) throws IOException {
            out.write(bytes);
            out.flush();
        }

        /** Reads the next message. Returns null at the end of the stream. */
        Message recv() throws IOException, ProtocolException {
            return recv(5000);
        }

        Message recv(int timeoutMs) throws IOException, ProtocolException {
            socket.setSoTimeout(timeoutMs);
            byte[] payload;
            try {
                payload = Frames.read(in, Limits.MAX_FRAME, timeoutMs);
            } catch (Frames.IdleTimeoutException e) {
                throw new AssertionError("no message in " + timeoutMs + " ms");
            }
            return payload == null ? null : Message.parse(payload);
        }

        /** Asserts that nothing arrives within {@code ms} milliseconds. */
        void assertSilent(int ms) throws Exception {
            socket.setSoTimeout(ms);
            try {
                Frames.read(in, Limits.MAX_FRAME, ms);
                fail("a frame or a close arrived");
            } catch (Frames.IdleTimeoutException expected) {
                // ok
            }
        }

        /** Reads until the peer closes the connection. Messages that arrive before are skipped. */
        void assertClosedByPeer() throws Exception {
            assertTrue("the connection stayed open", waitClosed(5000));
        }

        boolean waitClosed(int timeoutMs) throws Exception {
            long end = System.currentTimeMillis() + timeoutMs;
            while (true) {
                int left = (int) (end - System.currentTimeMillis());
                if (left <= 0) {
                    return false;
                }
                try {
                    socket.setSoTimeout(left);
                    byte[] payload = Frames.read(in, Limits.MAX_FRAME, left);
                    if (payload == null) {
                        return true;
                    }
                } catch (Frames.IdleTimeoutException e) {
                    return false;
                } catch (SocketTimeoutException e) {
                    return false;
                } catch (IOException e) {
                    return true; // reset or TLS alert: also a close
                } catch (ProtocolException e) {
                    return true;
                }
            }
        }

        /** True when the server refused this client: the first read ends with a close or an error. */
        boolean isRefused() throws Exception {
            return waitClosed(5000);
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException e) {
                // ok
            }
        }
    }

    static SSLContext clientContext(Identity identity) throws java.security.GeneralSecurityException, IOException {
        char[] password = "test".toCharArray();
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, null);
        store.setKeyEntry("client", identity.privateKey(), password, new Certificate[] {identity.certificate()});
        KeyManagerFactory factory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        factory.init(store, password);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(factory.getKeyManagers(), new TrustManager[] {new AcceptAll()}, new SecureRandom());
        return context;
    }

    /** The test client accepts any server certificate. It checks the fingerprint itself. */
    static final class AcceptAll extends X509ExtendedTrustManager {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, java.net.Socket socket) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, java.net.Socket socket) {
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) {
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
