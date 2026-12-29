package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import java.util.Set;

import app.voidhack.extension.applemusic.quality.UsbDirectLifecyclePolicy.RetryState;
import app.voidhack.extension.applemusic.quality.UsbDirectLifecyclePolicy.SinkFormat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UsbDirectLifecyclePolicyTest {

    @Test
    public void onlyLatestDisableMayStartRecovery() {
        assertTrue(UsbDirectLifecyclePolicy.shouldRunDisable(1, 1, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldRunDisable(1, 2, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldRunDisable(1, 3, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldRunDisable(2, 2, true));
        assertTrue(UsbDirectLifecyclePolicy.shouldRunDisable(3, 3, false));
    }

    @Test
    public void fallbackReleasesRetainedClaimForReplacementSinkAndProtectsActiveOwner() {
        assertTrue(UsbDirectLifecyclePolicy.shouldReleaseForFallback(true, false, false));
        assertTrue(UsbDirectLifecyclePolicy.shouldReleaseForFallback(true, true, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldReleaseForFallback(true, true, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldReleaseForFallback(false, false, true));
    }

    @Test
    public void intentional24BitTo16BitConversionReusesNegotiatedStream() {
        assertTrue(UsbDirectLifecyclePolicy.canReuseBitDepth(16, 24, 24));
        assertTrue(UsbDirectLifecyclePolicy.canReuseBitDepth(16, 24, 16));
        assertFalse(UsbDirectLifecyclePolicy.canReuseBitDepth(16, 24, 32));
        assertTrue(UsbDirectLifecyclePolicy.canReuseBitDepth(32, 16, 24));
    }

    @Test
    public void failedPreparationRemainsSuppressedAcrossIdenticalConfigureAndSinkRecreation() {
        RetryState retry = new RetryState();
        SinkFormat original = new SinkFormat(2, 2, 48_000);
        SinkFormat same = new SinkFormat(2, 2, 48_000);
        retry.recordFailure(7, original);
        retry.onConfigured(original, same);
        retry.onConfigured(null, same);
        assertTrue(retry.shouldSuppressRetry(same));
        assertTrue(retry.failedOnDevice(7));
        assertFalse(retry.failedOnDevice(8));
        retry.clear();
        assertFalse(retry.shouldSuppressRetry(same));
        assertFalse(retry.failedOnDevice(7));
    }

    @Test
    public void changedEncodingChannelsOrRateAllowsAnotherAttemptEvenAfterReturningToFailedFormat() {
        SinkFormat original = new SinkFormat(2, 2, 48_000);
        for (SinkFormat changed : new SinkFormat[]{
                new SinkFormat(4, 2, 48_000), new SinkFormat(2, 6, 48_000), new SinkFormat(2, 2, 96_000)
        }) {
            RetryState retry = new RetryState();
            retry.recordFailure(7, original);
            assertFalse(retry.shouldSuppressRetry(changed));
            retry.onConfigured(original, changed);
            assertFalse(retry.shouldSuppressRetry(original));
        }
    }

    @Test
    public void recoveryRequiresOriginallyBoundInterfacesAndOnlyAttemptedUnknownBindings() {
        UsbDirectLifecyclePolicy.DriverBindings bindings = new UsbDirectLifecyclePolicy.DriverBindings();
        bindings.remember(0, -1); // control, snapshot unavailable
        bindings.remember(1, 1);  // bound streaming interface
        bindings.remember(2, 0);  // unbound or held by usbfs
        bindings.remember(3, -1); // untouched auxiliary interface
        assertEquals(Set.of(0, 1), bindings.recoveryInterfaces(Set.of(0, 2)));
        assertEquals(Set.of(0, 1, 3), bindings.recoveryInterfaces(Set.of(0, 2, 3)));
    }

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
