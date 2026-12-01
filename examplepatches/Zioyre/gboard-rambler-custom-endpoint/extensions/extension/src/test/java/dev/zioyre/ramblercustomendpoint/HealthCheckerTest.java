package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import dev.zioyre.ramblercustomendpoint.net.HealthChecker;
import dev.zioyre.ramblercustomendpoint.testing.MockGateway;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class HealthCheckerTest {
    @Test
    public void healthReportsStatusModesBackendsAndLatency() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.token = "t0k";
        try (MockGateway gw = new MockGateway(b)) {
            HealthChecker.Result r = HealthChecker.check(EndpointUrl.parse(gw.wsUrl()), "t0k", 3000);
            assertTrue(r.error, r.ok);
            assertEquals(200, r.httpStatus);
            assertEquals("ok", r.status);
            assertEquals(1, r.protocolVersion);
            assertEquals("stt_llm", r.activeMode);
            assertEquals(Arrays.asList("stt_llm", "voxtral"), r.availableModes);
            assertEquals("parakeet", r.sttBackend);
            assertEquals("openai_compatible", r.llmBackend);
            assertEquals("llama_cpp", r.voxtralBackend);
            assertTrue(r.latencyMs >= 0);
            assertEquals("/v1/rambler/health", gw.lastRequestPath);
            assertEquals("Bearer t0k", gw.lastRequestHeaders.get("authorization"));
            String text = r.describe();
            assertTrue(text, text.contains("Active mode: stt_llm"));
            assertTrue(text.contains("parakeet"));
        }
    }

    @Test
    public void chunkedHealthBodyIsDecoded() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.healthChunked = true;
        try (MockGateway gw = new MockGateway(b)) {
            HealthChecker.Result r = HealthChecker.check(EndpointUrl.parse("ws://127.0.0.1:" + gw.port()), "", 3000);
            assertTrue(r.error, r.ok);
            assertEquals("voxtral", r.availableModes.get(1));
        }
    }

    @Test
    public void wrongTokenAndBadProtocolAreReported() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.token = "right";
        try (MockGateway gw = new MockGateway(b)) {
            HealthChecker.Result r = HealthChecker.check(EndpointUrl.parse(gw.wsUrl()), "wrong", 3000);
            assertFalse(r.ok);
            assertEquals(401, r.httpStatus);
            assertTrue(r.describe().contains("Unauthorized"));
        }
        HealthChecker.Result v2 = HealthChecker.parse(200, "{\"status\":\"ok\",\"protocol_version\":2}", 5);
        assertFalse(v2.ok);
        assertTrue(v2.error.contains("protocol_version 2"));
        HealthChecker.Result junk = HealthChecker.parse(200, "<html>", 5);
        assertFalse(junk.ok);
    }

    @Test
    public void unreachableHostFailsWithMessage() throws Exception {
        int port;
        try (java.net.ServerSocket tmp = new java.net.ServerSocket(0)) {
            port = tmp.getLocalPort();
        }
        HealthChecker.Result r = HealthChecker.check(EndpointUrl.parse("ws://127.0.0.1:" + port), "", 1000);
        assertFalse(r.ok);
        assertTrue(r.error.startsWith("Connection failed"));
    }
}
