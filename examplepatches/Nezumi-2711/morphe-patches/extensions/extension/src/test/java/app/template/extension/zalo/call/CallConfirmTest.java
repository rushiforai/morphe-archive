package app.template.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CallConfirmTest {
    @Test
    public void deniedSources() {
        for (int source : new int[] { 0, 61, 62, 63, 64 }) {
            assertTrue("1-1 " + source, CallConfirm.isDeniedSource(false, source));
        }
        for (int source : new int[] { 1, 2, 4, 5, 7, 8, 9, 10, 11, 12, 13, 47, 49, 50, 55, 100 }) {
            assertFalse("1-1 " + source, CallConfirm.isDeniedSource(false, source));
        }
        assertTrue(CallConfirm.isDeniedSource(true, 10));
        assertFalse(CallConfirm.isDeniedSource(true, 0));
        assertFalse(CallConfirm.isDeniedSource(true, 1));
        assertFalse(CallConfirm.isDeniedSource(true, 9));
        assertFalse(CallConfirm.isDeniedSource(true, 61));
    }

    @Test
    public void tokenWindow() {
        assertFalse(CallConfirm.tokenLive(null, 1000));
        assertTrue(CallConfirm.tokenLive(1000L, 1000));
        assertTrue(CallConfirm.tokenLive(1000L, 1000 + CallConfirm.TOKEN_MS));
        assertFalse(CallConfirm.tokenLive(1000L, 1001 + CallConfirm.TOKEN_MS));
        assertFalse(CallConfirm.tokenLive(2000L, 1000));
    }

    @Test
    public void keysSeparateCallKinds() {
        assertNotEquals(CallConfirm.oneToOneKey("1", true), CallConfirm.oneToOneKey("1", false));
        assertNotEquals(CallConfirm.oneToOneKey("1", false), CallConfirm.groupKey(1));
    }

    @Test
    public void unusableActivities() {
        assertTrue(CallConfirm.isUnusableClass("com.zing.zalo.ui.IntentHandlerActivity"));
        assertTrue(CallConfirm.isUnusableClass("com.zing.zalo.IntentHandlerBaseActivity"));
        assertTrue(CallConfirm.isUnusableClass("com.zing.zalo.ui.PasscodeActivity"));
        assertFalse(CallConfirm.isUnusableClass("com.zing.zalo.ui.MissCallActivity"));
        assertFalse(CallConfirm.isUnusableClass("com.zing.zalo.ui.MainActivity"));
        assertFalse(CallConfirm.isUnusableClass(null));
    }
}
