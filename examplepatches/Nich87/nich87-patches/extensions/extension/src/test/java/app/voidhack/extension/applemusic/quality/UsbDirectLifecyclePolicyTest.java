package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UsbDirectLifecyclePolicyTest {

    @Test
    public void disablesWhenLastUsbAudioDeviceDetaches() {
        assertTrue(UsbDirectLifecyclePolicy.shouldDisableOnDetach(true, false, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnDetach(false, false, false));
    }

    @Test
    public void keepsEnabledOnlyWhenPermittedUsbDacRemains() {
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnDetach(true, true, true));
        assertTrue(UsbDirectLifecyclePolicy.shouldDisableOnDetach(true, true, false));
    }

    @Test
    public void reconcilesStaleSettingOnlyWhenIdleAndHardwareQuerySucceeded() {
        // Stale ON after unplug or reconnect without permission -> turns OFF
        assertTrue(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, true, false, false, false, false, false));
        assertTrue(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, true, true, false, false, false, false));
        // Valid ON with attached permitted DAC -> stays ON
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, true, true, true, false, false, false));
        // Query failure -> never falsely turns OFF
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, false, false, false, false, false, false));
        // Mid-stream or mid-transition -> wait for explicit lifecycle handler
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, true, true, false, true, false, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, true, true, false, false, true, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(true, true, true, false, false, false, true));
        // Already OFF -> no-op
        assertFalse(UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(false, true, false, false, false, false, false));
    }

    @Test
    public void identifiesUsbDisconnectWriteErrors() {
        assertTrue(UsbDirectLifecyclePolicy.isDisconnectWriteError(-19));  // -ENODEV
        assertTrue(UsbDirectLifecyclePolicy.isDisconnectWriteError(-108)); // -ESHUTDOWN
        assertFalse(UsbDirectLifecyclePolicy.isDisconnectWriteError(-110)); // -ETIMEDOUT
        assertFalse(UsbDirectLifecyclePolicy.isDisconnectWriteError(-22));  // -EINVAL
        assertFalse(UsbDirectLifecyclePolicy.isDisconnectWriteError(0));
    }

    @Test
    public void pausesOnlyWhenPhysicalDetachInterruptsActiveUsbDirectPlayback() {
        assertTrue(UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(true, false, true));
        assertTrue(UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(false, true, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(true, false, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(false, true, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(false, false, true));
    }

    @Test
    public void explicitPerSinkPausedStateOverridesStaleGlobalPlayingFlag() {
        assertFalse(UsbDirectLifecyclePolicy.resolveSinkPlaying(Boolean.FALSE, true));
        assertTrue(UsbDirectLifecyclePolicy.resolveSinkPlaying(Boolean.TRUE, false));
        assertTrue(UsbDirectLifecyclePolicy.resolveSinkPlaying(null, true));
        assertFalse(UsbDirectLifecyclePolicy.resolveSinkPlaying(null, false));
    }

    @Test
    public void toggleActionRequestsPermissionDirectlyWithoutOffOnDance() {
        assertEquals(
                UsbDirectLifecyclePolicy.ToggleAction.REQUEST_PERMISSION_AND_ENABLE,
                UsbDirectLifecyclePolicy.resolveToggleAction(false, true, false));
        // Even if setting somehow stayed ON without permission, tapping requests permission directly
        assertEquals(
                UsbDirectLifecyclePolicy.ToggleAction.REQUEST_PERMISSION_AND_ENABLE,
                UsbDirectLifecyclePolicy.resolveToggleAction(true, true, false));
        assertEquals(
                UsbDirectLifecyclePolicy.ToggleAction.ENABLE,
                UsbDirectLifecyclePolicy.resolveToggleAction(false, true, true));
        assertEquals(
                UsbDirectLifecyclePolicy.ToggleAction.DISABLE,
                UsbDirectLifecyclePolicy.resolveToggleAction(true, true, true));
        assertEquals(
                UsbDirectLifecyclePolicy.ToggleAction.DISABLE,
                UsbDirectLifecyclePolicy.resolveToggleAction(true, false, false));
        assertEquals(
                UsbDirectLifecyclePolicy.ToggleAction.IGNORE,
                UsbDirectLifecyclePolicy.resolveToggleAction(false, false, false));
    }
}
