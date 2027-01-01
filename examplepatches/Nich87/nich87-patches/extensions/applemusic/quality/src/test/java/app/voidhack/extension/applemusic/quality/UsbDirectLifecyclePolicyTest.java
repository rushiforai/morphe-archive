package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import java.util.Set;

import app.voidhack.extension.applemusic.quality.UsbDirectLifecyclePolicy.RetryState;
import app.voidhack.extension.applemusic.quality.UsbDirectLifecyclePolicy.SinkFormat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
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

    @Test
    public void crossFadeSuppressionEngagesOnlyForActiveUsbDirectOrUsbExclusiveBitPerfect() {
        // USB Direct actively streaming, claiming, or armed on a permitted UAC1/UAC2 DAC -> suppress
        assertTrue(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, true, true, true, false, false, false, false, 34, false, false, false, false));
        assertTrue(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, true, true, false, true, false, false, false, 34, false, false, false, false));
        assertTrue(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, true, true, false, false, true, true, false, 33, false, false, false, false));

        // USB Direct disabled, unplugged, missing permission, or unsupported/recovery -> do NOT suppress
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, false, true, false, false, true, true, false, 34, false, false, true, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, true, true, false, false, false, false, false, 34, false, false, false, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, true, true, false, false, true, false, false, 34, false, false, false, false));
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, true, true, false, false, true, true, true, 34, false, false, false, false));

        // Android 14+ USB Exclusive active on USB route -> suppress
        assertTrue(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, false, true, false, false, false, false, false, 34, true, true, true, false));
        assertTrue(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, false, true, false, false, false, false, false, 34, true, false, true, true));

        // Speaker / Bluetooth route, Android 13, Cast, or feature off -> preserve normal crossfade
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, false, true, false, false, false, false, false, 34, true, true, false, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, false, false, true, false, false, false, false, false, 33, true, true, true, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true, true, true, true, true, false, true, true, false, 34, true, true, true, true));
        assertFalse(UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                false, false, true, true, true, false, true, true, false, 34, true, true, true, true));
    }

    @Test
    public void sinkOwnershipIsolatesOutgoingSinkAfterHandoffAndAllowsCleanReuseAfterReset() {
        UsbDirectLifecyclePolicy.SinkOwnership ownership = new UsbDirectLifecyclePolicy.SinkOwnership();
        Object sinkA = new Object();
        Object sinkB = new Object();
        SinkFormat fmt44 = new SinkFormat(2, 2, 44_100);
        SinkFormat fmt96 = new SinkFormat(AudioQualityModels.EXO_ENCODING_PCM_24BIT, 2, 96_000);

        ownership.onConfigure(sinkA, fmt44);
        assertTrue(ownership.onPlay(sinkA));
        assertEquals(UsbDirectLifecyclePolicy.AcquireResult.ACQUIRED_FRESH, ownership.acquireOwner(sinkA));
        assertTrue(ownership.isOwner(sinkA));
        assertNotNull(ownership.requestDrain(sinkA));

        // Sink B starts next track after Sink A requested EOS
        ownership.onConfigure(sinkB, fmt96);
        ownership.onPlay(sinkB);
        assertEquals(UsbDirectLifecyclePolicy.AcquireResult.ACQUIRED_AFTER_EOS, ownership.acquireOwner(sinkB));
        assertTrue(ownership.isOwner(sinkB));
        assertFalse(ownership.isOwner(sinkA));
        assertTrue(ownership.isSuperseded(sinkA));

        // Outgoing Sink A's late EOS configure, buffer drain, pause, EOS, and reset must not affect Sink B
        ownership.onConfigure(sinkA, fmt44);
        assertTrue(ownership.isSuperseded(sinkA));
        assertEquals(UsbDirectLifecyclePolicy.HandoffAction.REJECT_SUPERSEDED, ownership.evaluateBuffer(sinkA));
        assertEquals(UsbDirectLifecyclePolicy.AcquireResult.REJECTED, ownership.acquireOwner(sinkA));
        assertFalse(ownership.onPause(sinkA));
        assertTrue(ownership.isPlaying(sinkB, false));
        assertNull(ownership.requestDrain(sinkA));
        assertFalse(ownership.onReset(sinkA));
        assertEquals(sinkB, ownership.currentOwner());

        // After reset, Sink A can cleanly acquire ownership for a later manual skip (preempting Sink B)
        ownership.onConfigure(sinkA, fmt44);
        ownership.onPlay(sinkA);
        assertEquals(UsbDirectLifecyclePolicy.HandoffAction.ACQUIRE_NEW_OWNER, ownership.evaluateBuffer(sinkA));
        assertEquals(UsbDirectLifecyclePolicy.AcquireResult.ACQUIRED_PREEMPTED, ownership.acquireOwner(sinkA));
        assertEquals(sinkA, ownership.currentOwner());
        assertTrue(ownership.isSuperseded(sinkB));
        assertFalse(ownership.onReset(sinkB));
        assertTrue(ownership.onReset(sinkA));
    }

    @Test
    public void compatibleHandoffWaitsForTheWorkersFinalFrameCountWithoutBlockingPcm() {
        var ownership = new UsbDirectLifecyclePolicy.SinkOwnership();
        Object first = new Object(), second = new Object();
        var pcm = new SinkFormat(2, 2, 44_100);
        ownership.onConfigure(first, pcm);
        ownership.acquireOwner(first);
        var boundary = ownership.requestDrain(first);
        ownership.onConfigure(second, pcm);
        assertEquals(UsbDirectLifecyclePolicy.AcquireResult.ACQUIRED_AFTER_EOS, ownership.acquireOwner(second));
        ownership.onPcmAccepted(second);
        assertNull(ownership.currentDrain(second));
        assertEquals(-1L, ownership.clockBaseFrames());

        // 4,410 frames were still queued when EOS was requested at frame 44,100.
        boundary.complete(48_510L);
        assertEquals(48_510L, ownership.clockBaseFrames());
        assertEquals(441L, 48_951L - ownership.clockBaseFrames());
        assertNull(ownership.currentDrain(second));
        ownership.resetTimeline();
        assertEquals(0L, ownership.clockBaseFrames());
    }

    @Test
    public void sameSinkPcmAndSeekRetireEosAndIgnoreLateCompletions() {
        var ownership = new UsbDirectLifecyclePolicy.SinkOwnership();
        Object sink = new Object();
        ownership.acquireOwner(sink);
        var old = ownership.requestDrain(sink);
        assertNull(ownership.requestDrain(sink));
        ownership.onPcmAccepted(sink);
        assertNull(ownership.currentDrain(sink));
        var next = ownership.requestDrain(sink);
        old.complete(123);
        assertSame(next, ownership.currentDrain(sink));
        assertFalse(next.drained());
        next.complete(456);
        assertTrue(ownership.currentDrain(sink).drained());
        ownership.onPcmAccepted(sink);
        assertNull(ownership.currentDrain(sink));

        var beforeSeek = ownership.requestDrain(sink);
        ownership.resetTimeline();
        beforeSeek.complete(789);
        assertNull(ownership.currentDrain(sink));
        assertEquals(0L, ownership.clockBaseFrames());
        assertEquals(UsbDirectLifecyclePolicy.AcquireResult.ACQUIRED_PREEMPTED, ownership.acquireOwner(new Object()));
    }

    @Test
    public void seekDuringHandoffDiscardsThePendingClockBoundary() {
        var ownership = new UsbDirectLifecyclePolicy.SinkOwnership();
        Object first = new Object(), second = new Object();
        ownership.acquireOwner(first);
        var old = ownership.requestDrain(first);
        ownership.acquireOwner(second);
        ownership.resetTimeline();
        var next = ownership.requestDrain(second);
        old.complete(999);
        assertEquals(0L, ownership.clockBaseFrames());
        assertFalse(next.drained());
    }

    @Test
    public void blockedFormatAndNonPcmFallbackAllowNativeCrossFade() {
        RetryState retry = new RetryState();
        SinkFormat pcm = new SinkFormat(2, 2, 44_100);
        SinkFormat atmos = new SinkFormat(18, 6, 48_000);
        retry.recordFailure(7, pcm);
        assertFalse(retry.allowsCrossFadeSuppression(7));
        assertTrue(retry.allowsCrossFadeSuppression(8));
        retry.onConfigured(null, pcm);
        assertFalse(retry.allowsCrossFadeSuppression(7));
        retry.onConfigured(pcm, atmos);
        assertFalse(retry.allowsCrossFadeSuppression(7));
        retry.onConfigured(atmos, pcm);
        assertTrue(retry.allowsCrossFadeSuppression(7));
    }
}
