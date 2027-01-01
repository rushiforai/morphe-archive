package app.prism.integration.twitter.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ProtocolException;
import javax.net.ssl.SSLHandshakeException;
import org.json.JSONObject;
import org.junit.Test;

public class PrismPostCaptureTest {
    private static final String POST_ID = "9021789081295140011";

    @Test
    public void preparesTheExistingInlineTitleAndPermalink() throws Exception {
        JSONObject authored = new JSONObject(PrismPostCapture.prepare(POST_ID, "example").json()).getJSONObject("command");
        assertEquals("Post by @example on X", authored.getString("title"));
        assertEquals("https://x.com/example/status/" + POST_ID, authored.getString("url"));
        assertEquals(0, authored.getJSONArray("tagIds").length());

        JSONObject fallback = new JSONObject(PrismPostCapture.prepare(POST_ID, null).json()).getJSONObject("command");
        assertEquals("Post on X", fallback.getString("title"));
        assertEquals("https://x.com/i/status/" + POST_ID, fallback.getString("url"));
        assertNull(PrismPostCapture.prepare("invalid", "example"));
    }

    @Test
    public void retriesTransportRateLimitAndTemporaryServerFailures() {
        assertOutcome(new IOException(), PrismPostCapture.Outcome.NETWORK_ERROR, true);
        assertOutcome(new InterruptedIOException(), PrismPostCapture.Outcome.TIMED_OUT, true);
        assertOutcome(http(429), PrismPostCapture.Outcome.SERVER_ERROR, true);
        assertOutcome(http(503), PrismPostCapture.Outcome.SERVER_ERROR, true);
    }

    @Test
    public void surfacesAuthenticationPermissionAndProtocolFailuresWithoutRetrying() {
        assertOutcome(http(401), PrismPostCapture.Outcome.AUTH_REQUIRED, false);
        assertOutcome(http(403), PrismPostCapture.Outcome.REJECTED, false);
        assertOutcome(new ProtocolException(), PrismPostCapture.Outcome.UNCONFIRMED, false);
        assertOutcome(new SSLHandshakeException("certificate error"), PrismPostCapture.Outcome.UNCONFIRMED, false);
    }

    private static PrismHttpException http(int status) {
        return new PrismHttpException(status, null, "test response", null);
    }

    private static void assertOutcome(IOException error, PrismPostCapture.Outcome expected, boolean retries) {
        PrismPostCapture.Outcome outcome = PrismPostCapture.failed(error);
        assertEquals(expected, outcome);
        assertEquals(retries, outcome.canRetry());
    }
}
