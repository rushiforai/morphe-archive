package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ZaloMicroGSupportTest {
    @Test
    public void hiddenAccountHintRespectsApi26ZeroCountDeduplicationAndUserDismissal() {
        // API 24-25 must NOT fire (legacy GET_ACCOUNTS false positive)
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(24, 0, false));
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(25, 0, false));
        // API 26+ with 0 visible accounts fires once
        assertTrue(ZaloMicroGSupport.shouldShowHiddenAccountHint(26, 0, false));
        assertTrue(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 0, false));
        // Already shown or user dismissed -> stay quiet
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 0, true));
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 0, false, true));
        // Visible accounts present or lookup error (-1) -> stay quiet
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 1, false));
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, -1, false));
    }

    @Test
    public void microGStateClassifierAndNullContextGuardBehaveCleanly() throws Exception {
        assertEquals(ZaloMicroGSupport.MicroGState.MISSING, ZaloMicroGSupport.classifyMicroGState(false, false));
        assertEquals(ZaloMicroGSupport.MicroGState.MISSING, ZaloMicroGSupport.classifyMicroGState(false, true));
        assertEquals(ZaloMicroGSupport.MicroGState.DISABLED, ZaloMicroGSupport.classifyMicroGState(true, false));
        assertEquals(ZaloMicroGSupport.MicroGState.READY, ZaloMicroGSupport.classifyMicroGState(true, true));
        // Null context returns false so GoogleAuthUtil falls through cleanly instead of silently bypassing
        assertFalse(ZaloMicroGSupport.ensureMicroGAvailable(null));
    }

    @Test
    public void hiddenAccountGuidanceCoversBothVietnameseAndEnglishSteps() {
        String vi = ZaloMicroGSupport.hiddenAccountGuidance(true);
        String en = ZaloMicroGSupport.hiddenAccountGuidance(false);
        assertTrue(vi.contains("MicroG-RE") && vi.contains("Google Drive"));
        assertTrue(en.contains("MicroG-RE") && en.contains("Allow apps to find accounts"));
    }

    @Test
    public void oauthConsentResultAccountResolutionAndForegroundFallbackGuardWork() {
        // Explicit Intent extra always wins
        assertEquals("picked@gmail.com",
            ZaloMicroGSupport.resolveAuthResultAccount("picked@gmail.com", "old@gmail.com", 1000L, "single@gmail.com"));
        // Missing Intent extra after microG consent falls back to fresh remembered account (#27)
        assertEquals("pending@gmail.com",
            ZaloMicroGSupport.resolveAuthResultAccount(null, "pending@gmail.com", 5000L, "single@gmail.com"));
        // Expired remembered account (>5 min) falls back to sole visible microG account
        assertEquals("single@gmail.com",
            ZaloMicroGSupport.resolveAuthResultAccount("", "stale@gmail.com", ZaloMicroGSupport.PENDING_ACCOUNT_TTL_MS + 1L, "single@gmail.com"));
        // Nothing available returns null cleanly
        assertEquals(null, ZaloMicroGSupport.resolveAuthResultAccount(null, null, -1L, null));

        // Foreground consent fallback fires ONLY when Zalo's own Activity did NOT pause since request
        assertTrue(DriveTokenRecovery.shouldTriggerForegroundConsentFallback(10_000L, 9_500L));
        assertFalse(DriveTokenRecovery.shouldTriggerForegroundConsentFallback(10_000L, 10_000L));
        assertFalse(DriveTokenRecovery.shouldTriggerForegroundConsentFallback(10_000L, 10_250L));
    }

    @Test public void networkFailureKeepsSessionAndDoesNotExposeMessages() {
        Throwable network = new java.io.IOException("NetworkError");
        assertTrue(DriveTokenRecovery.isNetworkFailure(network));
        assertTrue(DriveTokenRecovery.isNetworkFailure(new RuntimeException(network)));
        assertFalse(DriveTokenRecovery.isNetworkFailure(new java.io.IOException("consent required")));
        assertTrue(DriveTokenRecovery.retryWithoutReset(4, true));
        assertTrue(DriveTokenRecovery.retryWithoutReset(1, false));
        for (int state : new int[]{0, 2, 3, -1}) assertFalse(DriveTokenRecovery.retryWithoutReset(state, true));
        assertFalse(DriveTokenRecovery.retryWithoutReset(4, false));
        assertTrue(DriveTokenRecovery.offline("none"));
        assertTrue(DriveTokenRecovery.offline("no-internet,unvalidated"));
        for (String result : new String[]{"unknown", "no-permission", "internet,validated", "internet,unvalidated"}) {
            assertFalse(DriveTokenRecovery.offline(result));
        }
        assertEquals("IOException", DriveTokenRecovery.describe(new java.io.IOException("private@example.org")));
        assertEquals("IOException: NetworkError", DriveTokenRecovery.describe(network));
    }
}
