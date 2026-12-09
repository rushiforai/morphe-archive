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
}
