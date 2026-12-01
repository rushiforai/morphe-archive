package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import dev.zioyre.ramblercustomendpoint.testing.MockGateway;
import dev.zioyre.ramblercustomendpoint.ws.WebSocketClient;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class WebSocketClientTest {
    @Test
    public void acceptKeyMatchesRfc6455Example() {
        assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=",
                WebSocketClient.computeAccept("dGhlIHNhbXBsZSBub25jZQ=="));
    }

    @Test
    public void framesAreMaskedWithCorrectLengthEncoding() {
        byte[] mask = {1, 2, 3, 4};
        for (int len : new int[] {0, 5, 125, 126, 2560, 65535, 65536}) {
            byte[] payload = new byte[len];
            for (int i = 0; i < len; i++) {
                payload[i] = (byte) i;
            }
            byte[] frame = WebSocketClient.encodeFrame(true, WebSocketClient.OP_BINARY, payload, 0, len, mask);
            assertEquals(0x82, frame[0] & 0xFF);
            assertTrue("mask bit", (frame[1] & 0x80) != 0);
            int header;
            int encodedLen = frame[1] & 0x7F;
            if (len < 126) {
                assertEquals(len, encodedLen);
                header = 2;
            } else if (len <= 0xFFFF) {
                assertEquals(126, encodedLen);
                assertEquals(len, ((frame[2] & 0xFF) << 8) | (frame[3] & 0xFF));
                header = 4;
            } else {
                assertEquals(127, encodedLen);
                header = 10;
            }
            assertArrayEquals(mask, java.util.Arrays.copyOfRange(frame, header, header + 4));
            for (int i = 0; i < len; i++) {
                assertEquals((byte) (payload[i] ^ mask[i & 3]), frame[header + 4 + i]);
            }
            assertEquals(header + 4 + len, frame.length);
        }
    }

    @Test
    public void connectsSendsAuthHeaderAnswersPingsAndClosesCleanly() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.token = "s3cret";
        b.pingAfterReady = true;
        try (MockGateway gw = new MockGateway(b)) {
            List<String> texts = Collections.synchronizedList(new ArrayList<>());
            CountDownLatch ready = new CountDownLatch(1);
            CountDownLatch closed = new CountDownLatch(1);
            int[] closeCode = {0};
            WebSocketClient.Options o = new WebSocketClient.Options();
            o.headers.put("Authorization", "Bearer s3cret");
            WebSocketClient ws = new WebSocketClient(EndpointUrl.parse(gw.wsUrl()), o,
                    new WebSocketClient.Listener() {
                        @Override
                        public void onText(WebSocketClient c, String text) {
                            texts.add(text);
                            if (text.contains("\"ready\"")) {
                                ready.countDown();
                            }
                        }

                        @Override
                        public void onBinary(WebSocketClient c, byte[] data) {
                        }

                        @Override
                        public void onClosed(WebSocketClient c, int code, String reason) {
                            closeCode[0] = code;
                            closed.countDown();
                        }

                        @Override
                        public void onFailure(WebSocketClient c, Throwable error) {
                            closed.countDown();
                        }
                    });
            ws.connect();
            assertTrue(ws.sendText("{\"type\":\"start\",\"session_id\":\"s1\"}"));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            assertTrue(ws.sendBinary(new byte[2560], 0, 2560));
            long deadline = System.currentTimeMillis() + 3000;
            while (!gw.pongReceived && System.currentTimeMillis() < deadline) {
                Thread.sleep(10);
            }
            assertTrue("client must answer server ping with pong", gw.pongReceived);
            ws.close(WebSocketClient.CLOSE_NORMAL, "bye");
            assertTrue(closed.await(5, TimeUnit.SECONDS));
            assertEquals(1000, closeCode[0]);
            assertEquals("Bearer s3cret", gw.lastRequestHeaders.get("authorization"));
            assertEquals("websocket", gw.lastRequestHeaders.get("upgrade"));
            assertEquals("13", gw.lastRequestHeaders.get("sec-websocket-version"));
            assertEquals(Collections.singletonList(2560), gw.receivedBinarySizes);
            assertTrue(gw.violations.toString(), gw.violations.isEmpty());
        }
    }

    @Test
    public void rejectedUpgradeSurfacesHttpStatus() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.token = "right";
        try (MockGateway gw = new MockGateway(b)) {
            WebSocketClient.Options o = new WebSocketClient.Options();
            o.headers.put("Authorization", "Bearer wrong");
            WebSocketClient ws = new WebSocketClient(EndpointUrl.parse(gw.wsUrl()), o, null);
            try {
                ws.connect();
                fail("expected handshake failure");
            } catch (WebSocketClient.HandshakeException e) {
                assertEquals(401, e.httpStatus);
            }
        }
    }

    @Test(expected = java.io.IOException.class)
    public void headerInjectionIsRejected() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            WebSocketClient.Options o = new WebSocketClient.Options();
            o.headers.put("Authorization", "Bearer x\r\nX-Evil: 1");
            new WebSocketClient(EndpointUrl.parse(gw.wsUrl()), o, null).connect();
        }
    }
}
