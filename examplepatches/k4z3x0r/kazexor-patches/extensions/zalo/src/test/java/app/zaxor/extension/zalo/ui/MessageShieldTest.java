package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MessageShieldTest {
    @Test
    public void blursOnlyWhenMasterScopeAndActiveAreAllTrue() {
        assertTrue(MessageShield.shouldBlurScope(true, true, true));
        assertFalse(MessageShield.shouldBlurScope(false, true, true));
        assertFalse(MessageShield.shouldBlurScope(true, false, true));
        assertFalse(MessageShield.shouldBlurScope(true, true, false));
        assertFalse(MessageShield.shouldBlurScope(false, false, false));
    }
}
