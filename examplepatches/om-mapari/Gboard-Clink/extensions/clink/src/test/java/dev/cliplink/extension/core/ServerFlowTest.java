package dev.cliplink.extension.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.Assume.assumeTrue;

import dev.cliplink.extension.core.FlowSupport.Harness;
import dev.cliplink.extension.core.FlowSupport.TestClient;
import java.io.File;
import java.security.SecureRandom;
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.rules.Timeout;

/** Full flows over real TLS 1.3 on loopback. The client is a Java test client. */
public class ServerFlowTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Rule
    public Timeout timeout = Timeout.seconds(60);

    private final SecureRandom random = new SecureRandom();
    private Harness h;
    private Identity desktop;

    @Before
    public void setUp() throws Exception {
        assumeTrue("TLS 1.3 is not available", TlsSupport.isAvailable());
        h = new Harness(temp.newFolder("phone"));
        desktop = Identity.loadOrCreate(temp.newFolder("desktop"), random);
    }

    @After
    public void tearDown() {
        if (h != null) {
            h.close();
        }
    }

    private static String uuid() {
        return UUID.randomUUID().toString();
    }

    private void pairDesktop() throws Exception {
        h.openWindow();
        h.pair(desktop);
    }

    // -------------------------------------------------------------------------------------
    // Pairing
    // -------------------------------------------------------------------------------------

    @Test
    public void pairingSucceeds() throws Exception {
        h.openWindow();
        assertTrue(h.server.isPairingWindowOpen());
        Message ok = h.pair(desktop);
        assertEquals(h.identity.deviceId(), ok.phoneId);
        assertEquals(FlowSupport.PHONE_NAME, ok.phoneName);
        h.events.require("paired:" + desktop.deviceId());
        h.events.require("window:success");
        assertFalse(h.server.isPairingWindowOpen());
        assertEquals(1, h.store.list().size());
        PairedDesktop saved = h.store.list().get(0);
        assertEquals(desktop.deviceId(), saved.desktopId);
        assertEquals(FlowSupport.CLIENT_NAME, saved.name);
        assertEquals(desktop.fingerprint(), saved.fingerprint);
        // The store file survives a restart.
        assertEquals(saved, new FilePairedStore(new File(h.dir, "paired.json")).list().get(0));
    }

    @Test
    public void wrongSecretIsRefusedAndThreeFailuresCloseTheWindow() throws Exception {
        h.openWindow();
        byte[] wrong = FlowSupport.randomBytes(16);
        for (int i = 0; i < 2; i++) {
            TestClient c = h.connect(desktop);
            c.send(h.pairRequest(c, desktop, wrong));
            Message reply = c.recv();
            assertEquals(Message.Type.PAIR_ERROR, reply.type);
            assertEquals("bad_proof", reply.code);
            c.assertClosedByPeer();
            c.close();
            assertTrue(h.server.isPairingWindowOpen());
        }
        TestClient c = h.connect(desktop);
        c.send(h.pairRequest(c, desktop, wrong));
        Message reply = c.recv();
        assertEquals("too_many_attempts", reply.code);
        c.assertClosedByPeer();
        c.close();
        h.events.require("window:too_many_attempts");
        assertFalse(h.server.isPairingWindowOpen());
        assertTrue(h.store.list().isEmpty());
        // The right secret now comes too late. The window is closed, so the handshake fails.
        assertTrue(h.refusedAtHandshake(desktop, h.secret));
        assertTrue(h.store.list().isEmpty());
    }

    @Test
    public void wrongSecretThenRightSecretStillPairs() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        c.send(h.pairRequest(c, desktop, FlowSupport.randomBytes(16)));
        assertEquals("bad_proof", c.recv().code);
        c.close();
        h.pair(desktop);
        assertEquals(1, h.store.list().size());
    }

    @Test
    public void secretThatRanOutBeforeTheHandshakeIsRefused() throws Exception {
        h.openWindow();
        h.clock.advanceSeconds(121);
        assertTrue(h.refusedAtHandshake(desktop, h.secret));
        h.events.require("window:expired");
        assertTrue(h.store.list().isEmpty());
    }

    @Test
    public void secretThatRunsOutAfterTheHandshakeIsRefused() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        h.clock.advanceSeconds(121);
        c.send(h.pairRequest(c, desktop, h.secret));
        Message reply = c.recv();
        // The watchdog can notice the expiry first. Then the answer is no_window.
        assertTrue(reply.code, "expired".equals(reply.code) || "no_window".equals(reply.code));
        c.assertClosedByPeer();
        c.close();
        h.events.require("window:expired");
        assertTrue(h.store.list().isEmpty());
    }

    @Test
    public void replayedSecretIsRefused() throws Exception {
        pairDesktop();
        byte[] used = h.secret.clone();
        // A second, unknown desktop uses the same secret after pairing.
        Identity other = Identity.loadOrCreate(temp.newFolder("other"), random);
        assertTrue(h.refusedAtHandshake(other, used));
        // The first desktop is paired. It gets no_window when it sends the old request again.
        TestClient again = h.connect(desktop);
        again.send(h.pairRequest(again, desktop, used));
        Message reply = again.recv();
        assertEquals("no_window", reply.code);
        again.close();
        assertEquals(1, h.store.list().size());
    }

    @Test
    public void wrongVersionInTheRequestGetsTheVersionCode() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        Message request = h.pairRequest(c, desktop, h.secret);
        request.v = 2;
        c.send(request);
        assertEquals("version", c.recv().code);
        c.close();
        assertTrue(h.server.isPairingWindowOpen());
    }

    @Test
    public void badFormatInTheRequestGetsBadRequest() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        Message request = h.pairRequest(c, desktop, h.secret);
        request.nonceD = "AAAA";
        c.send(request);
        assertEquals("bad_request", c.recv().code);
        c.close();
    }

    @Test
    public void unknownCertificateOutsideTheWindowIsRefused() throws Exception {
        assertTrue(h.refusedAtHandshake(desktop, h.secret));
        assertTrue(h.store.list().isEmpty());
        assertEquals(0, h.events.count("paired:" + desktop.deviceId()));
    }

    @Test
    public void closingTheWindowByHandStopsPairing() throws Exception {
        h.openWindow();
        h.server.closePairingWindow();
        h.events.require("window:cancelled");
        assertTrue(h.refusedAtHandshake(desktop, h.secret));
    }

    @Test
    public void openingASecondWindowCancelsTheFirst() throws Exception {
        h.openWindow();
        byte[] first = h.secret.clone();
        h.openWindow();
        h.events.require("window:cancelled");
        TestClient c = h.connect(desktop);
        c.send(h.pairRequest(c, desktop, first));
        assertEquals("bad_proof", c.recv().code);
        c.close();
    }

    @Test
    public void unknownClientMayOnlySendPairRequest() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        c.trySend(Message.ping(1));
        assertTrue(c.isRefused());
        c.close();
        TestClient c2 = h.connect(desktop);
        c2.trySend(Message.hello(desktop.deviceId(), "x", "desktop"));
        assertTrue(c2.isRefused());
        c2.close();
        TestClient c3 = h.connect(desktop);
        c3.trySend(Message.clipText(uuid(), desktop.deviceId(), Hex.sha256HexOfText("x"), 1, "x"));
        assertTrue(c3.isRefused());
        c3.close();
        assertTrue(h.server.isPairingWindowOpen());
        assertEquals(0, h.events.count("text:x"));
        assertTrue(h.store.list().isEmpty());
    }

    @Test
    public void firstFrameAboveTheLimitOfAnUnknownClientClosesTheConnection() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        c.sendRaw(new byte[] {0, 0, 0x10, 0x01}); // 4097 bytes, one above the limit
        assertTrue(c.isRefused());
        c.close();
        assertTrue(h.server.isPairingWindowOpen());
    }

    @Test
    public void firstFrameWithLengthZeroOrBadJsonClosesTheConnection() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        c.trySendRaw(new byte[] {0, 0, 0, 0});
        assertTrue(c.isRefused());
        c.close();
        TestClient c2 = h.connect(desktop);
        byte[] junk = "not json at all".getBytes("UTF-8");
        c2.sendRaw(new byte[] {0, 0, 0, (byte) junk.length});
        c2.trySendRaw(junk);
        assertTrue(c2.isRefused());
        c2.close();
    }

    @Test
    public void silentClientIsClosedAfterTheFirstFrameTimeout() throws Exception {
        h.close();
        h = new Harness(temp.newFolder("phone2"), 400, 5000, 2000);
        h.openWindow();
        TestClient c = h.connect(desktop);
        long start = System.currentTimeMillis();
        assertTrue(c.waitClosed(4000));
        assertTrue(System.currentTimeMillis() - start < 3000);
        c.close();
    }

    // -------------------------------------------------------------------------------------
    // TLS rules
    // -------------------------------------------------------------------------------------

    @Test
    public void tls12ClientIsRefused() throws Exception {
        pairDesktop();
        try {
            TestClient c = TestClient.connect(h.port(), desktop, new String[] {"TLSv1.2"});
            // If the handshake call did not throw, the first read must fail.
            assertTrue(c.isRefused());
            c.close();
        } catch (java.io.IOException expected) {
            // ok: the handshake failed
        }
    }

    @Test
    public void clientWithoutCertificateIsRefused() throws Exception {
        pairDesktop();
        javax.net.ssl.SSLContext context = javax.net.ssl.SSLContext.getInstance("TLSv1.3");
        context.init(null, new javax.net.ssl.TrustManager[] {new FlowSupport.AcceptAll()}, null);
        javax.net.ssl.SSLSocket socket = (javax.net.ssl.SSLSocket) context.getSocketFactory().createSocket(
                java.net.InetAddress.getLoopbackAddress(), h.port());
        socket.setSoTimeout(5000);
        try {
            socket.startHandshake();
            socket.getOutputStream().write(new byte[] {0, 0, 0, 1, 'x'});
            socket.getOutputStream().flush();
            int b = socket.getInputStream().read();
            assertEquals(-1, b);
        } catch (java.io.IOException expected) {
            // ok
        } finally {
            socket.close();
        }
    }

    @Test
    public void serverCertificateFingerprintMatchesTheIdentity() throws Exception {
        h.openWindow();
        TestClient c = h.connect(desktop);
        assertEquals(h.identity.fingerprint(), c.serverFingerprint);
        c.close();
    }

    // -------------------------------------------------------------------------------------
    // Paired session
    // -------------------------------------------------------------------------------------

    @Test
    public void pairedReconnectWithHelloAndPing() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        assertEquals(1, h.server.activeSessionCount());
        c.send(Message.ping(41));
        Message pong = c.recv();
        assertEquals(Message.Type.PONG, pong.type);
        assertEquals(41, pong.n);
        c.close();
        h.events.require("closed:" + desktop.deviceId());
        assertEquals(0, h.server.activeSessionCount());
    }

    @Test
    public void helloWithAnotherDeviceIdClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.connect(desktop);
        c.send(Message.hello(h.identity.deviceId(), "x", "desktop"));
        c.assertClosedByPeer();
        c.close();
        assertEquals(0, h.events.count("opened:" + desktop.deviceId()));
    }

    @Test
    public void helloWithRolePhoneClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.connect(desktop);
        c.send(Message.hello(desktop.deviceId(), "x", "phone"));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void pairedClientMustStartWithHello() throws Exception {
        pairDesktop();
        TestClient c = h.connect(desktop);
        c.send(Message.ping(1));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void textClipDesktopToPhoneGetsAck() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        String text = "hello \u00e9 \uD83D\uDE42\nline two";
        c.send(Message.clipText(id, desktop.deviceId(), Hex.sha256HexOfText(text), 1767000000123L, text));
        Message ack = c.recv();
        assertEquals(Message.Type.ACK, ack.type);
        assertEquals(id, ack.id);
        h.events.require("text:" + id);
        assertEquals(text, h.events.texts.get(0));
        c.close();
    }

    @Test
    public void textClipPhoneToDesktopAndAckComesBack() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        String text = "from the phone";
        h.server.sendClipText(id, Hex.sha256HexOfText(text), 1767000000999L, text);
        Message clip = c.recv();
        assertEquals(Message.Type.CLIP_TEXT, clip.type);
        assertEquals(id, clip.id);
        assertEquals(h.identity.deviceId(), clip.origin);
        assertEquals(text, clip.text);
        assertEquals(1767000000999L, clip.ts);
        c.send(Message.ack(id));
        h.events.require("ack:" + id);
        c.close();
    }

    @Test
    public void textClipWithWrongHashIsRejectedWithBadHash() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        c.send(Message.clipText(id, desktop.deviceId(), Hex.sha256HexOfText("other"), 1, "text"));
        Message error = c.recv();
        assertEquals(Message.Type.ERROR, error.type);
        assertEquals("bad_hash", error.code);
        assertEquals(0, h.events.count("text:" + id));
        // The connection still works.
        c.send(Message.ping(1));
        assertEquals(Message.Type.PONG, c.recv().type);
        c.close();
    }

    @Test
    public void repeatedClipIdIsAcknowledgedButNotDeliveredTwice() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        Message clip = Message.clipText(id, desktop.deviceId(), Hex.sha256HexOfText("same"), 1, "same");
        c.send(clip);
        assertEquals(Message.Type.ACK, c.recv().type);
        c.send(clip);
        assertEquals(Message.Type.ACK, c.recv().type);
        assertEquals(1, h.events.texts.size());
        c.close();
    }

    @Test
    public void clipWithTheOriginOfThePhoneIsSkipped() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        c.send(Message.clipText(id, h.identity.deviceId(), Hex.sha256HexOfText("echo"), 1, "echo"));
        assertEquals(Message.Type.ACK, c.recv().type);
        assertTrue(h.events.texts.isEmpty());
        c.close();
    }

    @Test
    public void invalidClipClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.send(Message.clipText(uuid(), "bad-origin", Hex.sha256HexOfText("x"), 1, "x"));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void imageClipDesktopToPhone() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(Limits.MAX_CHUNK_BYTES * 2 + 1234);
        String id = uuid();
        sendImage(c, id, image, 3, 0);
        Message ack = c.recv();
        assertEquals(Message.Type.ACK, ack.type);
        assertEquals(id, ack.id);
        h.events.require("image:" + id);
        assertArrayEquals(image, h.events.images.get(0));
        assertEquals("image/png 20x10", h.events.imageMimes.get(0));
        c.close();
    }

    private void sendImage(TestClient c, String id, byte[] image, int chunks, int skipChunkIndexFrom)
            throws Exception {
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256Hex(image), 1, "image/png", image.length,
                20, 10, chunks));
        for (int i = 0; i < chunks; i++) {
            int from = i * Limits.MAX_CHUNK_BYTES;
            int to = Math.min(image.length, from + Limits.MAX_CHUNK_BYTES);
            c.send(Message.imageChunk(id, i, B64U.encode(java.util.Arrays.copyOfRange(image, from, to))));
        }
    }

    @Test
    public void imageClipPhoneToDesktop() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(500_000);
        String id = uuid();
        // The send call blocks until the client reads. So it runs on its own thread.
        final String sendId = id;
        final byte[] sendImage = image;
        Thread sender = new Thread(new Runnable() {
            @Override
            public void run() {
                h.server.sendClipImage(sendId, Hex.sha256Hex(sendImage), 1767000000000L, "image/jpeg", 640, 480,
                        sendImage);
            }
        });
        sender.start();
        Message meta = c.recv();
        assertEquals(Message.Type.CLIP_IMAGE_META, meta.type);
        assertEquals(id, meta.id);
        assertEquals(h.identity.deviceId(), meta.origin);
        assertEquals(500_000, meta.size);
        assertEquals(3, meta.chunks);
        assertEquals("image/jpeg", meta.mime);
        assertEquals(640, meta.width);
        assertEquals(480, meta.height);
        java.io.ByteArrayOutputStream joined = new java.io.ByteArrayOutputStream();
        for (int i = 0; i < 3; i++) {
            Message chunk = c.recv();
            assertEquals(Message.Type.IMAGE_CHUNK, chunk.type);
            assertEquals(id, chunk.id);
            assertEquals(i, chunk.index);
            joined.write(B64U.decode(chunk.data));
        }
        assertArrayEquals(image, joined.toByteArray());
        sender.join(5000);
        c.send(Message.ack(id));
        h.events.require("ack:" + id);
        c.close();
    }

    @Test
    public void blockedWriteIsCancelledByTheWatchdogAndStopStillWorks() throws Exception {
        h.close();
        FlowSupport.Harness stall = new FlowSupport.Harness(temp.newFolder("phone6"), 5000, 60000, 30000, 600);
        h = stall;
        pairDesktop();
        TestClient c = h.hello(desktop);
        // The client never reads. The send fills the buffers and blocks.
        final byte[] image = FlowSupport.randomBytes(Limits.MAX_CHUNK_BYTES * 80);
        final long[] finished = new long[1];
        Thread sender = new Thread(new Runnable() {
            @Override
            public void run() {
                h.server.sendClipImage(UUID.randomUUID().toString(), Hex.sha256Hex(image), 1, "image/png", 100, 100,
                        image);
                finished[0] = System.currentTimeMillis();
            }
        });
        long start = System.currentTimeMillis();
        sender.start();
        sender.join(15000);
        assertFalse("the blocked write was not cancelled", sender.isAlive());
        assertTrue(finished[0] - start < 14000);
        h.events.require("closed:" + desktop.deviceId());
        c.close();
        long stopStart = System.currentTimeMillis();
        h.server.stop();
        assertTrue(System.currentTimeMillis() - stopStart < 5000);
    }

    @Test
    public void imageWithWrongHashIsRejectedWithBadHash() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(1000);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256HexOfText("wrong"), 1, "image/png",
                1000, 10, 10, 1));
        c.send(Message.imageChunk(id, 0, B64U.encode(image)));
        Message error = c.recv();
        assertEquals("bad_hash", error.code);
        assertEquals(0, h.events.count("image:" + id));
        c.send(Message.ping(2));
        assertEquals(Message.Type.PONG, c.recv().type);
        c.close();
    }

    @Test
    public void imageChunkOutOfOrderClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(Limits.MAX_CHUNK_BYTES + 10);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256Hex(image), 1, "image/png", image.length,
                10, 10, 2));
        c.send(Message.imageChunk(id, 1, B64U.encode(java.util.Arrays.copyOfRange(image, 0, 100))));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void imageChunkWithAnotherIdClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(100);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256Hex(image), 1, "image/png", 100, 10, 10, 1));
        c.send(Message.imageChunk(uuid(), 0, B64U.encode(image)));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void imageChunksThatDoNotAddUpToTheSizeCloseTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(100);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256Hex(image), 1, "image/png", 200, 10, 10, 1));
        c.send(Message.imageChunk(id, 0, B64U.encode(image)));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void imageChunkLargerThanTheSizeClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] image = FlowSupport.randomBytes(300);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256Hex(image), 1, "image/png", 100, 10, 10, 1));
        c.send(Message.imageChunk(id, 0, B64U.encode(image)));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void imageChunkWithBadBase64ClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256HexOfText("x"), 1, "image/png", 100, 10, 10, 1));
        c.send(Message.imageChunk(id, 0, "!!!!"));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void imageChunkWithoutMetaClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.send(Message.imageChunk(uuid(), 0, "AAAA"));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void textClipInsideAnImageTransferClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        String id = uuid();
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256HexOfText("x"), 1, "image/png", 100, 10, 10, 1));
        c.send(Message.clipText(uuid(), desktop.deviceId(), Hex.sha256HexOfText("t"), 1, "t"));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void newImageMetaDropsTheUnfinishedTransfer() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] first = FlowSupport.randomBytes(Limits.MAX_CHUNK_BYTES + 5);
        String firstId = uuid();
        c.send(Message.clipImageMeta(firstId, desktop.deviceId(), Hex.sha256Hex(first), 1, "image/png", first.length,
                10, 10, 2));
        c.send(Message.imageChunk(firstId, 0, B64U.encode(java.util.Arrays.copyOfRange(first, 0, Limits.MAX_CHUNK_BYTES))));
        byte[] second = FlowSupport.randomBytes(50);
        String secondId = uuid();
        sendSmallImage(c, secondId, second);
        Message ack = c.recv();
        assertEquals(secondId, ack.id);
        assertEquals(0, h.events.count("image:" + firstId));
        h.events.require("image:" + secondId);
        c.close();
    }

    private void sendSmallImage(TestClient c, String id, byte[] image) throws Exception {
        c.send(Message.clipImageMeta(id, desktop.deviceId(), Hex.sha256Hex(image), 1, "image/gif", image.length,
                5, 5, 1));
        c.send(Message.imageChunk(id, 0, B64U.encode(image)));
    }

    @Test
    public void oversizedFrameClosesThePairedConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.sendRaw(new byte[] {0, 0x10, 0, 1}); // 1 MiB + 1
        Message error = c.recv();
        assertEquals("too_large", error.code);
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void frameWithLengthZeroClosesThePairedConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.sendRaw(new byte[] {0, 0, 0, 0});
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void unknownMessageTypeClosesThePairedConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        byte[] json = "{\"type\":\"NOPE\"}".getBytes("UTF-8");
        c.sendRaw(new byte[] {0, 0, 0, (byte) json.length});
        c.sendRaw(json);
        Message error = c.recv();
        assertEquals("bad_request", error.code);
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void secondHelloClosesThePairedConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.send(Message.hello(desktop.deviceId(), "x", "desktop"));
        c.assertClosedByPeer();
        c.close();
    }

    @Test
    public void peerErrorIsReportedAndBadRequestClosesTheConnection() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.send(Message.error("busy", null));
        h.events.require("peererror:busy");
        c.send(Message.ping(1));
        assertEquals(Message.Type.PONG, c.recv().type);
        c.send(Message.error("bad_request", null));
        c.assertClosedByPeer();
        c.close();
    }

    // -------------------------------------------------------------------------------------
    // Revoke
    // -------------------------------------------------------------------------------------

    @Test
    public void revokeFromTheDesktopRemovesThePairing() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        c.send(Message.revoke("bye"));
        h.events.require("revoked:" + desktop.deviceId());
        c.assertClosedByPeer();
        c.close();
        assertTrue(h.store.list().isEmpty());
        h.events.require("closed:" + desktop.deviceId());
        // The old certificate is not trusted any more.
        assertTrue(h.refusedAtHandshake(desktop, h.secret));
    }

    @Test
    public void revokeFromThePhoneSendsRevokeAndRemovesThePairing() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        h.server.revoke(desktop.deviceId());
        Message revoke = c.recv();
        assertEquals(Message.Type.REVOKE, revoke.type);
        c.assertClosedByPeer();
        c.close();
        assertTrue(h.store.list().isEmpty());
        h.events.require("closed:" + desktop.deviceId());
    }

    @Test
    public void revokeOfAnOfflineDesktopStillRemovesIt() throws Exception {
        pairDesktop();
        h.server.revoke(desktop.deviceId());
        assertTrue(h.store.list().isEmpty());
    }

    // -------------------------------------------------------------------------------------
    // Time rules
    // -------------------------------------------------------------------------------------

    @Test
    public void silentPairedClientGetsPingsAndIsClosedAtTheIdleTimeout() throws Exception {
        h.close();
        h = new Harness(temp.newFolder("phone3"), 5000, 1200, 300);
        pairDesktop();
        TestClient c = h.hello(desktop);
        long start = System.currentTimeMillis();
        Message ping = c.recv(3000);
        assertEquals(Message.Type.PING, ping.type);
        assertTrue(System.currentTimeMillis() - start >= 250);
        assertTrue(c.waitClosed(5000));
        long elapsed = System.currentTimeMillis() - start;
        assertTrue("closed after " + elapsed, elapsed >= 1100 && elapsed < 4500);
        c.close();
    }

    @Test
    public void clientThatAnswersPingsStaysConnected() throws Exception {
        h.close();
        h = new Harness(temp.newFolder("phone4"), 5000, 1000, 250);
        pairDesktop();
        TestClient c = h.hello(desktop);
        long end = System.currentTimeMillis() + 2500;
        int pings = 0;
        while (System.currentTimeMillis() < end) {
            Message m = c.recv(2000);
            assertNotNull("the server closed a healthy connection", m);
            assertEquals(Message.Type.PING, m.type);
            pings++;
            c.send(Message.pong(m.n));
        }
        assertTrue("pings: " + pings, pings >= 3);
        assertEquals(1, h.server.activeSessionCount());
        c.close();
    }

    // -------------------------------------------------------------------------------------
    // Life cycle
    // -------------------------------------------------------------------------------------

    @Test
    public void newConnectionOfTheSameDesktopReplacesTheOldOne() throws Exception {
        pairDesktop();
        TestClient first = h.hello(desktop);
        TestClient second = h.connect(desktop);
        second.send(Message.hello(desktop.deviceId(), "x", "desktop"));
        assertEquals(Message.Type.HELLO, second.recv().type);
        first.assertClosedByPeer();
        second.send(Message.ping(3));
        assertEquals(Message.Type.PONG, second.recv().type);
        assertEquals(1, h.server.activeSessionCount());
        first.close();
        second.close();
    }

    @Test
    public void stopClosesEverythingAndReportsTheWindow() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        h.openWindow();
        long start = System.currentTimeMillis();
        h.server.stop();
        assertTrue(System.currentTimeMillis() - start < 5000);
        c.assertClosedByPeer();
        h.events.require("window:stopped");
        h.events.require("closed:" + desktop.deviceId());
        assertEquals(0, h.server.activeSessionCount());
        assertFalse(h.server.isPairingWindowOpen());
        c.close();
        try {
            TestClient late = TestClient.connect(h.port(), desktop);
            assertTrue(late.isRefused());
            late.close();
        } catch (java.io.IOException expected) {
            // ok: the port is closed
        }
    }

    @Test
    public void stopTwiceIsHarmless() {
        h.server.stop();
        h.server.stop();
    }

    @Test
    public void openingAWindowOnAStoppedServerIsAnError() {
        h.server.stop();
        try {
            h.server.openPairingWindow(new byte[16], 1);
            fail();
        } catch (IllegalStateException expected) {
            // ok
        }
    }

    @Test
    public void serverCannotStartTwice() throws Exception {
        try {
            h.server.start();
            fail();
        } catch (IllegalStateException expected) {
            // ok
        }
    }

    @Test
    public void sendMethodsRejectBadInput() throws Exception {
        try {
            h.server.sendClipText(uuid(), Hex.sha256HexOfText("other"), 1, "text");
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
        try {
            h.server.sendClipText(uuid(), Hex.sha256HexOfText(""), 1, "");
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
        try {
            h.server.sendClipImage(uuid(), Hex.sha256Hex(new byte[0]), 1, "image/png", 1, 1, new byte[0]);
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
        try {
            h.server.sendClipImage(uuid(), Hex.sha256Hex(new byte[10]), 1, "image/bmp", 1, 1, new byte[10]);
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
        try {
            h.server.sendClipImage(uuid(), Hex.sha256HexOfText("no"), 1, "image/png", 1, 1, new byte[10]);
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }

    @Test
    public void sendingWithoutASessionDoesNothing() throws Exception {
        h.server.sendClipText(uuid(), Hex.sha256HexOfText("x"), 1, "x");
        assertNull(null);
    }

    @Test
    public void busySessionsDoNotMixTwoClips() throws Exception {
        pairDesktop();
        TestClient c = h.hello(desktop);
        final byte[] image = FlowSupport.randomBytes(Limits.MAX_CHUNK_BYTES * 4);
        final String imageId = uuid();
        Thread sender = new Thread(new Runnable() {
            @Override
            public void run() {
                h.server.sendClipImage(imageId, Hex.sha256Hex(image), 1, "image/png", 100, 100, image);
            }
        });
        Thread textSender = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 5; i++) {
                    h.server.sendClipText(uuid(), Hex.sha256HexOfText("t" + i), 1, "t" + i);
                }
            }
        });
        sender.start();
        textSender.start();
        // A transfer is meta, then chunks 0..3. No clip frame may come between them.
        boolean inImage = false;
        int nextChunk = 0;
        int texts = 0;
        int frames = 0;
        while (frames < 1 + 4 + 5) {
            Message m = c.recv();
            frames++;
            switch (m.type) {
                case CLIP_IMAGE_META:
                    assertFalse(inImage);
                    inImage = true;
                    nextChunk = 0;
                    break;
                case IMAGE_CHUNK:
                    assertTrue(inImage);
                    assertEquals(nextChunk++, m.index);
                    if (nextChunk == 4) {
                        inImage = false;
                    }
                    break;
                case CLIP_TEXT:
                    assertFalse("a text clip came inside an image transfer", inImage);
                    texts++;
                    break;
                default:
                    fail("unexpected " + m.type);
            }
        }
        assertEquals(5, texts);
        sender.join();
        textSender.join();
        c.close();
    }

    @Test
    public void listenerFailureDoesNotBreakTheSession() throws Exception {
        // A second harness with a listener that throws.
        h.close();
        final java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        Identity phone = Identity.loadOrCreate(temp.newFolder("phone5"), random);
        FilePairedStore store = new FilePairedStore(new File(temp.getRoot(), "paired5.json"));
        FlowSupport.Events base = new FlowSupport.Events() {
            @Override
            public void onClipText(PairedDesktop from, String id, String origin, String hash, long ts,
                    String text) {
                calls.incrementAndGet();
                throw new IllegalStateException("boom");
            }
        };
        ClinkServer server = new ClinkServer(phone, store, base, ServerConfig.builder("P")
                .bindAddress(java.net.InetAddress.getLoopbackAddress()).build());
        server.start();
        try {
            byte[] secret = FlowSupport.randomBytes(16);
            server.openPairingWindow(secret, System.currentTimeMillis() / 1000 + 100);
            TestClient c = TestClient.connect(server.port(), desktop);
            String nonce = B64U.encode(FlowSupport.randomBytes(16));
            c.send(Message.pairRequest(desktop.deviceId(), "d", nonce,
                    PairingProof.proofDesktop(secret, c.serverFingerprint, desktop.fingerprint(), nonce)));
            assertEquals(Message.Type.PAIR_OK, c.recv().type);
            c.close();
            TestClient s = TestClient.connect(server.port(), desktop);
            s.send(Message.hello(desktop.deviceId(), "d", "desktop"));
            assertEquals(Message.Type.HELLO, s.recv().type);
            s.send(Message.clipText(uuid(), desktop.deviceId(), Hex.sha256HexOfText("x"), 1, "x"));
            s.send(Message.ping(9));
            Message next = s.recv();
            assertEquals(Message.Type.PONG, next.type); // no ACK for the failed clip
            assertEquals(1, calls.get());
            s.close();
        } finally {
            server.stop();
        }
    }

    // -------------------------------------------------------------------------------------
    // Names and image sync settings
    // -------------------------------------------------------------------------------------

    @Test
    public void authenticatedHelloUpdatesStoredComputerNameWithoutRepairing() throws Exception {
        pairDesktop();
        assertEquals(FlowSupport.CLIENT_NAME, h.store.list().get(0).name);

        TestClient c = h.connect(desktop);
        c.send(Message.hello(desktop.deviceId(), "Actual-OS-PC", "desktop"));
        Message reply = c.recv();
        assertEquals(Message.Type.HELLO, reply.type);
        assertEquals(Boolean.TRUE, reply.imageSettings);
        h.events.require("opened:" + desktop.deviceId());

        assertEquals("Actual-OS-PC", h.events.openedNames.get(0));
        assertEquals("Actual-OS-PC", h.store.list().get(0).name);
        assertEquals("Actual-OS-PC", new FilePairedStore(new File(h.dir, "paired.json")).list().get(0).name);

        // A blank name in HELLO must not clobber the existing paired name.
        c.close();
        TestClient c2 = h.connect(desktop);
        c2.send(Message.hello(desktop.deviceId(), "   ", "desktop"));
        assertEquals(Message.Type.HELLO, c2.recv().type);
        h.events.require("opened:" + desktop.deviceId());
        assertEquals("Actual-OS-PC", h.store.list().get(0).name);
        c2.close();
    }

    @Test
    public void legacyClientReceivesNoImageSyncStateAndCannotSendSetImageSync() throws Exception {
        pairDesktop();
        TestClient legacy = h.connect(desktop);
        legacy.send(Message.hello(desktop.deviceId(), "Legacy PC", "desktop"));
        Message hello = legacy.recv();
        assertEquals(Message.Type.HELLO, hello.type);
        h.events.require("opened:" + desktop.deviceId());

        // Legacy peer receives no IMAGE_SYNC_STATE on connect or on server toggle.
        legacy.assertSilent(150);
        h.server.setImageSyncEnabled(false);
        legacy.assertSilent(150);
        h.server.setImageSyncEnabled(true);
        legacy.assertSilent(150);

        // Legacy peer cannot send SET_IMAGE_SYNC.
        legacy.send(Message.setImageSync(false));
        Message err = legacy.recv();
        assertEquals(Message.Type.ERROR, err.type);
        assertEquals("bad_request", err.code);
        legacy.assertClosedByPeer();
        assertTrue(h.server.isImageSyncEnabled());
        legacy.close();
    }

    @Test
    public void unpairedAndPreHelloPeersCannotSendImageSyncFrames() throws Exception {
        h.openWindow();
        TestClient unknown = h.connect(desktop);
        unknown.trySend(Message.setImageSync(false));
        assertTrue(unknown.isRefused());
        unknown.close();
        assertTrue(h.server.isImageSyncEnabled());

        h.pair(desktop);
        TestClient preHello = h.connect(desktop);
        preHello.send(Message.setImageSync(false));
        preHello.assertClosedByPeer();
        preHello.close();
        assertTrue(h.server.isImageSyncEnabled());
    }

    @Test
    public void capableClientsSyncAndBroadcastImageSettingsAndLegacyPeerIsUntouched() throws Exception {
        pairDesktop();
        Identity desktop2 = Identity.loadOrCreate(temp.newFolder("desktop2"), random);
        h.openWindow();
        h.pair(desktop2);

        TestClient capable1 = h.connect(desktop);
        capable1.send(Message.hello(desktop.deviceId(), "Capable-1", "desktop", true));
        assertEquals(Message.Type.HELLO, capable1.recv().type);
        Message init1 = capable1.recv();
        assertEquals(Message.Type.IMAGE_SYNC_STATE, init1.type);
        assertTrue(init1.enabled);

        TestClient legacy = h.connect(desktop2);
        legacy.send(Message.hello(desktop2.deviceId(), "Legacy-2", "desktop", false));
        assertEquals(Message.Type.HELLO, legacy.recv().type);
        legacy.assertSilent(150);

        // Capable peer requests disabling image sync -> persisted/confirmed and broadcast to capable peers only.
        capable1.send(Message.setImageSync(false));
        h.events.require("imagesync:false");
        assertFalse(h.server.isImageSyncEnabled());
        Message state1 = capable1.recv();
        assertEquals(Message.Type.IMAGE_SYNC_STATE, state1.type);
        assertFalse(state1.enabled);
        legacy.assertSilent(150);

        // While disabled, images in both directions are gated, while text continues to work.
        byte[] img = FlowSupport.randomBytes(128);
        String blockedId = uuid();
        h.server.sendClipImage(blockedId, Hex.sha256Hex(img), 1, "image/png", 10, 10, img);
        capable1.assertSilent(150);

        String rxImgId = uuid();
        sendSmallImage(capable1, rxImgId, img);
        Message imgAck = capable1.recv();
        assertEquals(Message.Type.ACK, imgAck.type);
        assertEquals(rxImgId, imgAck.id);
        assertEquals(0, h.events.count("image:" + rxImgId));

        String textId = uuid();
        capable1.send(Message.clipText(textId, desktop.deviceId(), Hex.sha256HexOfText("still works"), 2,
                "still works"));
        assertEquals(Message.Type.ACK, capable1.recv().type);
        h.events.require("text:" + textId);

        // Server-side toggle (simulating Android UI switch) broadcasts true to capable peers only.
        h.server.setImageSyncEnabled(true);
        Message state2 = capable1.recv();
        assertEquals(Message.Type.IMAGE_SYNC_STATE, state2.type);
        assertTrue(state2.enabled);
        legacy.assertSilent(150);

        // Re-enabled images work again.
        String rxImgId2 = uuid();
        sendSmallImage(capable1, rxImgId2, img);
        assertEquals(Message.Type.ACK, capable1.recv().type);
        h.events.require("image:" + rxImgId2);

        // Desktop cannot send IMAGE_SYNC_STATE to the phone.
        capable1.send(Message.imageSyncState(false));
        assertEquals("bad_request", capable1.recv().code);
        capable1.assertClosedByPeer();

        capable1.close();
        legacy.close();
    }
}
