package app.zaxor.extension.zalo.buglog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FeedbackReporterTest {

    @Test
    public void solveAndVerifyPowMatchesWorkerSpec() {
        long ts = 1796500000L;
        String devHash = FeedbackReporter.sha256Hex("zaxor-device-v1|test-device");
        String msg = "Tin nhan thu hoi hien rat dep tren Android 15";
        String nonce = FeedbackReporter.solvePow(ts, devHash, "bug", msg, FeedbackReporter.POW_BITS);
        assertTrue(FeedbackReporter.verifyPow(ts, devHash, "bug", msg, nonce, FeedbackReporter.POW_BITS));
        assertFalse(FeedbackReporter.verifyPow(ts, devHash, "bug", msg + "!", nonce, FeedbackReporter.POW_BITS));
        assertFalse(FeedbackReporter.verifyPow(ts + 1, devHash, "bug", msg, nonce, FeedbackReporter.POW_BITS));
    }

    @Test
    public void truncateKeepingTailPreservesHeaderAndLatestError() {
        String header = "Zaxor bug log export\nSummary: hide-read-receipts: 1 error\n";
        StringBuilder middle = new StringBuilder();
        for (int i = 0; i < 500; i++) middle.append("I/core/noise line ").append(i).append('\n');
        String tail = "E/hide-read-receipts/MarkAsRead LATEST_CRITICAL_ERROR\n";
        String combined = header + middle + tail;

        String truncated = BugLogExport.truncateKeepingTail(combined, 1024);
        assertTrue(truncated.length() <= 1024);
        assertTrue(truncated.startsWith("Zaxor bug log export"));
        assertTrue(truncated.contains("[middle truncated for upload]"));
        assertTrue(truncated.endsWith(tail));
    }

    @Test
    public void defaultEndpointIsConfiguredAndHashIs64Hex() {
        assertTrue(FeedbackReporter.endpoint().startsWith("https://"));
        String hex = FeedbackReporter.sha256Hex("abc");
        assertEquals(64, hex.length());
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hex);
    }

    @Test
    public void classifyTransportFailureDetectsOfflineGatewayAndTimeout() {
        assertEquals(
            "gateway_unavailable",
            FeedbackReporter.classifyTransportFailure(new java.net.UnknownHostException("zaxor-feedback.k4z3x0r.workers.dev"))
        );
        assertEquals(
            "gateway_unavailable",
            FeedbackReporter.classifyTransportFailure(new RuntimeException(new java.net.ConnectException("refused")))
        );
        assertEquals(
            "network_timeout",
            FeedbackReporter.classifyTransportFailure(new java.net.SocketTimeoutException("timed out"))
        );
        assertEquals(
            "network_error",
            FeedbackReporter.classifyTransportFailure(new java.io.IOException("generic"))
        );
        assertTrue(FeedbackReporter.shouldOfferManualFallback("gateway_unavailable"));
        assertTrue(FeedbackReporter.shouldOfferManualFallback("network_error"));
        assertFalse(FeedbackReporter.shouldOfferManualFallback("cooldown"));
        assertFalse(FeedbackReporter.shouldOfferManualFallback("daily_limit"));
    }

    @Test
    public void buildFallbackIssueUrlEncodesParametersAndRespectsLengthCap() {
        String url = FeedbackReporter.buildFallbackIssueUrl(
            "bug",
            "Mini chat camera return freezes bubble",
            "@tester",
            "26.12.01",
            "1.96.0",
            "OPPO PLE110",
            "16 (API 36)"
        );
        assertTrue(url.startsWith("https://github.com/k4z3x0r/kazexor-patches/issues/new?title="));
        assertTrue(url.contains("Zalo+Aurora"));
        assertTrue(url.contains("26.12.01"));
        assertTrue(url.contains("1.96.0"));
        assertTrue(url.length() <= FeedbackReporter.MAX_FALLBACK_URL_CHARS);

        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 3000; i++) huge.append('a');
        String capped = FeedbackReporter.buildFallbackIssueUrl(
            "feedback", huge.toString(), null, null, null, null, null
        );
        assertTrue(capped.length() <= FeedbackReporter.MAX_FALLBACK_URL_CHARS);
        assertFalse(capped.endsWith("%"));
    }

    @Test
    public void buildFallbackIssueUrlEmbedsRedactedLogSnippetAndAttachGuide() {
        String url = FeedbackReporter.buildFallbackIssueUrl(
            "bug",
            "Zalo force close on chat open",
            null,
            "26.12.01",
            "1.135.0",
            "OPPO PLE110",
            "16 (API 36)",
            "E/core/Crash java.lang.NullPointerException: test"
        );
        assertTrue(url.contains("Redacted+Log+Snippet"));
        assertTrue(url.contains("NullPointerException"));
        assertTrue(url.contains("zaxor-log-"));
        assertTrue(url.length() <= FeedbackReporter.MAX_FALLBACK_URL_CHARS);
        assertFalse(url.endsWith("%"));
    }
}
