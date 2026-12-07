package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ZaloMicroGSupportTest {
    @Test
    public void hiddenAccountHintRespectsApi26ZeroCountAndDeduplication() {
        // API 24-25 must NOT fire (legacy GET_ACCOUNTS false positive)
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(24, 0, false));
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(25, 0, false));
        // API 26+ with 0 visible accounts fires once
        assertTrue(ZaloMicroGSupport.shouldShowHiddenAccountHint(26, 0, false));
        assertTrue(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 0, false));
        // Already shown -> deduplicated
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 0, true));
        // Visible accounts present or lookup error (-1) -> stay quiet
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, 1, false));
        assertFalse(ZaloMicroGSupport.shouldShowHiddenAccountHint(35, -1, false));
    }
}
