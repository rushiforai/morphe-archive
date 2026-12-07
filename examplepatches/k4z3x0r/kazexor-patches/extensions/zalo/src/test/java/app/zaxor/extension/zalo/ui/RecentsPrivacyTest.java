package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RecentsPrivacyTest {
    @Test
    public void usesNativeRecentsApiOnlyOnAndroid13Plus() {
        assertFalse(RecentsPrivacy.shouldUseNativeRecentsApi(26));
        assertFalse(RecentsPrivacy.shouldUseNativeRecentsApi(30));
        assertFalse(RecentsPrivacy.shouldUseNativeRecentsApi(32));
        assertTrue(RecentsPrivacy.shouldUseNativeRecentsApi(33));
        assertTrue(RecentsPrivacy.shouldUseNativeRecentsApi(35));
    }

    @Test
    public void neverClobbersZaloRecentsFlagWhenOptInIsOff() {
        // Opt-in OFF and Zaxor never disabled it -> do not touch Zalo's own Activity flag.
        assertFalse(RecentsPrivacy.shouldApplyNativeCall(false, false));
        // Opt-in ON -> apply setRecentsScreenshotEnabled(false).
        assertTrue(RecentsPrivacy.shouldApplyNativeCall(true, false));
        assertTrue(RecentsPrivacy.shouldApplyNativeCall(true, true));
        // Opt-in turned back OFF after Zaxor previously disabled it -> restore true.
        assertTrue(RecentsPrivacy.shouldApplyNativeCall(false, true));
    }
}
