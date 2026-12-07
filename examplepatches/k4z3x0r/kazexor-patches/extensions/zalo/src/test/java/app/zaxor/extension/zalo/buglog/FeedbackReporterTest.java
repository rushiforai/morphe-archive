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
        String header = "Zaxor bug log export\nSummary: keep-recalled-messages: 1 error\n";
        StringBuilder middle = new StringBuilder();
        for (int i = 0; i < 500; i++) middle.append("I/core/noise line ").append(i).append('\n');
        String tail = "E/keep-recalled-messages/RecalledMessages LATEST_CRITICAL_ERROR\n";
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
}
