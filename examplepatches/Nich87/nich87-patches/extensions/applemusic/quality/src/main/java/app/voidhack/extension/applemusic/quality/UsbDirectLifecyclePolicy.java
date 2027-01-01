package app.voidhack.extension.applemusic.quality;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Pure-Java lifecycle decisions for userspace USB Direct disconnect, reconnect,
 * permission reconciliation, and pause-on-unplug handling.
 */
final class UsbDirectLifecyclePolicy {
    // Linux asm-generic errno values returned negated by libvoidhack_usb_audio.so on USB unplug.
    static final int ERRNO_ENODEV = 19;
    static final int ERRNO_ESHUTDOWN = 108;

    enum ToggleAction {
        DISABLE,
        ENABLE,
        REQUEST_PERMISSION_AND_ENABLE,
        IGNORE
    }

    static final class SinkFormat {
        final int encoding;
        final int channelCount;
        final int sampleRate;

        SinkFormat(int encoding, int channelCount, int sampleRate) {
            this.encoding = encoding;
            this.channelCount = channelCount;
            this.sampleRate = sampleRate;
        }

        boolean matches(SinkFormat other) {
            return encoding == other.encoding && channelCount == other.channelCount && sampleRate == other.sampleRate;
        }

        boolean supportedPcm() {
            return sampleRate > 0 && channelCount > 0 && (encoding == AudioQualityModels.ENCODING_PCM_16BIT
                    || encoding == AudioQualityModels.ENCODING_PCM_24BIT_PACKED
                    || encoding == AudioQualityModels.ENCODING_PCM_32BIT
                    || encoding == AudioQualityModels.ENCODING_PCM_FLOAT
                    || encoding == AudioQualityModels.EXO_ENCODING_PCM_24BIT
                    || encoding == AudioQualityModels.EXO_ENCODING_PCM_32BIT);
        }
    }

    // Cleared on topology or preference changes. Identical sink configurations keep the failure.
    static final class RetryState {
        private long nextRetryAtMs;
        private int failedAttemptDeviceId;
        private int failedAttemptRate;
        private int failedAttemptChannels;
        private int failedAttemptEncoding;
        private SinkFormat currentFormat;

        synchronized void recordFailure(int deviceId, SinkFormat format) {
            currentFormat = format;
            failedAttemptDeviceId = deviceId;
            failedAttemptEncoding = format.encoding;
            failedAttemptChannels = format.channelCount;
            failedAttemptRate = format.sampleRate;
            nextRetryAtMs = Long.MAX_VALUE;
        }

        synchronized boolean shouldSuppressRetry(SinkFormat format) {
            return nextRetryAtMs == Long.MAX_VALUE && failedAttemptEncoding == format.encoding
                    && failedAttemptChannels == format.channelCount && failedAttemptRate == format.sampleRate;
        }

        synchronized boolean failedOnDevice(int deviceId) {
            return nextRetryAtMs == Long.MAX_VALUE && failedAttemptDeviceId == deviceId;
        }

        synchronized void onConfigured(SinkFormat previous, SinkFormat format) {
            if (previous != null && !previous.matches(format)) clear();
            currentFormat = format;
        }

        synchronized boolean allowsCrossFadeSuppression(int deviceId) {
            return currentFormat == null || (currentFormat.supportedPcm()
                    && !(failedOnDevice(deviceId) && shouldSuppressRetry(currentFormat)));
        }

        synchronized void clear() {
            nextRetryAtMs = 0L;
        }
    }

    static final class RecoveryState {
        private final Map<Integer, Set<Integer>> needsRecoveryDeviceIds = new HashMap<>();

        synchronized void recordFailure(int deviceId, Set<Integer> interfaces) {
            needsRecoveryDeviceIds.computeIfAbsent(deviceId, id -> new LinkedHashSet<>()).addAll(interfaces);
        }

        synchronized boolean needsRecovery(int deviceId) {
            return needsRecoveryDeviceIds.containsKey(deviceId);
        }

        synchronized Set<Integer> deviceIds() {
            return new LinkedHashSet<>(needsRecoveryDeviceIds.keySet());
        }

        synchronized Set<Integer> interfacesFor(int deviceId) {
            Set<Integer> ids = needsRecoveryDeviceIds.get(deviceId);
            return ids == null ? new LinkedHashSet<>() : new LinkedHashSet<>(ids);
        }

        synchronized void recoveredOrDetached(int deviceId) {
            needsRecoveryDeviceIds.remove(deviceId);
        }
    }

    static boolean shouldRunDisable(long scheduledGeneration, long currentGeneration, boolean enabled) {
        return scheduledGeneration == currentGeneration && !enabled;
    }

    static boolean shouldReleaseForFallback(boolean hasClaim, boolean streamActive, boolean ownedBySink) {
        return hasClaim && (!streamActive || ownedBySink);
    }

    static boolean canReuseBitDepth(int outputBits, int configuredSourceBits, int sourceBits) {
        return outputBits >= sourceBits || configuredSourceBits == sourceBits;
    }

    static final class DriverBindings {
        private final Set<Integer> originallyBoundAudioInterfaceIds = new LinkedHashSet<>();
        private final Set<Integer> unknown = new LinkedHashSet<>();

        void remember(int id, int kernelDriverState) {
            if (kernelDriverState == 1) originallyBoundAudioInterfaceIds.add(id);
            else if (kernelDriverState < 0) unknown.add(id);
        }

        Set<Integer> recoveryInterfaces(Set<Integer> attempted) {
            Set<Integer> ids = new LinkedHashSet<>(originallyBoundAudioInterfaceIds);
            for (int id : attempted) {
                if (unknown.contains(id)) ids.add(id);
            }
            return ids;
        }
    }

    private UsbDirectLifecyclePolicy() {}

    static boolean shouldDisableOnDetach(
            boolean settingEnabled,
            boolean hasRemainingUsbAudioDevice,
            boolean remainingDeviceHasPermission) {
        if (!settingEnabled) return false;
        return !hasRemainingUsbAudioDevice || !remainingDeviceHasPermission;
    }

    static boolean shouldDisableOnStateCheck(
            boolean settingEnabled,
            boolean hardwareQuerySucceeded,
            boolean deviceAttached,
            boolean permissionGranted,
            boolean streamActive,
            boolean claimingOrActive,
            boolean reconnectingKernelDriver) {
        if (!settingEnabled || !hardwareQuerySucceeded) return false;
        if (streamActive || claimingOrActive || reconnectingKernelDriver) return false;
        return !deviceAttached || !permissionGranted;
    }

    static boolean isDisconnectWriteError(int nativeWriteError) {
        return nativeWriteError == -ERRNO_ENODEV || nativeWriteError == -ERRNO_ESHUTDOWN;
    }

    static boolean shouldPauseOnPhysicalDetach(
            boolean wasStreamingOrClaimed,
            boolean recentUnexpectedWorkerFailure,
            boolean wasPlaying) {
        return wasPlaying && (wasStreamingOrClaimed || recentUnexpectedWorkerFailure);
    }

    static boolean resolveSinkPlaying(Boolean perSinkState, boolean fallbackGlobalPlaying) {
        return perSinkState != null ? perSinkState : fallbackGlobalPlaying;
    }

    static ToggleAction resolveToggleAction(
            boolean settingEnabled,
            boolean deviceAttached,
            boolean permissionGranted) {
        if (!deviceAttached) {
            return settingEnabled ? ToggleAction.DISABLE : ToggleAction.IGNORE;
        }
        if (settingEnabled && permissionGranted) {
            return ToggleAction.DISABLE;
        }
        if (permissionGranted) {
            return ToggleAction.ENABLE;
        }
        return ToggleAction.REQUEST_PERMISSION_AND_ENABLE;
    }

    static boolean shouldSuppressCrossFade(
            boolean usbDacFeatureEnabled,
            boolean isCastActive,
            boolean usbDirectSettingEnabled,
            boolean usbDirectNativeLoaded,
            boolean usbDirectStreamActive,
            boolean usbDirectClaimingOrReconnecting,
            boolean usbAudioDeviceAttached,
            boolean usbPermissionGranted,
            boolean usbDeviceUnsupportedOrRecoveryNeeded,
            int sdkInt,
            boolean usbExclusiveSettingEnabled,
            boolean usbBitPerfectOrPreferredTrackActive,
            boolean routedToUsbOutput,
            boolean usbHalSupportsMixerAttributes) {
        if (!usbDacFeatureEnabled || isCastActive) return false;
        boolean usbDirectEngaged = usbDirectSettingEnabled
                && usbDirectNativeLoaded
                && (usbDirectStreamActive
                        || usbDirectClaimingOrReconnecting
                        || (usbAudioDeviceAttached
                                && usbPermissionGranted
                                && !usbDeviceUnsupportedOrRecoveryNeeded));
        if (usbDirectEngaged) return true;
        return sdkInt >= 34
                && usbExclusiveSettingEnabled
                && routedToUsbOutput
                && (usbBitPerfectOrPreferredTrackActive || usbHalSupportsMixerAttributes);
    }

    enum HandoffAction {
        ALREADY_OWNER,
        ACQUIRE_NEW_OWNER,
        REJECT_SUPERSEDED
    }

    enum AcquireResult {
        REJECTED,
        ALREADY_OWNER,
        ACQUIRED_FRESH,
        ACQUIRED_AFTER_EOS,
        ACQUIRED_PREEMPTED
    }

    // The queued marker itself identifies an EOS generation. A late worker completion can
    // only update that marker, never a subsequent drain or the clock after a seek.
    static final class EosDrain {
        private volatile long frames = -1L;

        void complete(long framesWritten) {
            frames = framesWritten;
        }

        boolean drained() {
            return frames >= 0L;
        }
    }

    static final class SinkOwnership {
        private static final class SinkEntry {
            SinkFormat format;
            Boolean playing;
            long epoch;
            boolean superseded;
        }

        private final Map<Object, SinkEntry> entries = new WeakHashMap<>();
        private WeakReference<Object> ownerRef = new WeakReference<>(null);
        private long ownerEpoch;
        private long nextEpoch;
        private EosDrain requestedDrain;
        private EosDrain clockBase;

        private SinkEntry entryFor(Object sink) {
            return entries.computeIfAbsent(sink, unused -> new SinkEntry());
        }

        synchronized SinkFormat onConfigure(Object sink, SinkFormat format) {
            if (sink == null) return null;
            SinkEntry e = entryFor(sink);
            SinkFormat prev = e.format;
            e.format = format;
            Object owner = ownerRef.get();
            if (owner == sink) return prev;
            if (owner != null && e.epoch > 0L && e.epoch < ownerEpoch) {
                e.superseded = true;
            }
            if (!e.superseded) {
                e.epoch = ++nextEpoch;
            }
            return prev;
        }

        synchronized SinkFormat getFormat(Object sink) {
            if (sink == null) return null;
            SinkEntry e = entries.get(sink);
            return e == null ? null : e.format;
        }

        synchronized boolean onPlay(Object sink) {
            if (sink == null) return false;
            SinkEntry e = entryFor(sink);
            e.playing = Boolean.TRUE;
            Object owner = ownerRef.get();
            if (owner != null && owner != sink && e.epoch > 0L && e.epoch < ownerEpoch) {
                e.superseded = true;
            }
            if (owner != sink && !e.superseded) {
                e.epoch = ++nextEpoch;
            }
            return !e.superseded && (owner == null || owner == sink);
        }

        synchronized boolean onPause(Object sink) {
            if (sink == null) return false;
            SinkEntry e = entryFor(sink);
            e.playing = Boolean.FALSE;
            Object owner = ownerRef.get();
            if (owner != null && owner != sink && e.epoch > 0L && e.epoch < ownerEpoch) {
                e.superseded = true;
            }
            return !e.superseded && (owner == null || owner == sink);
        }

        synchronized boolean isPlaying(Object sink, boolean fallbackGlobalPlaying) {
            SinkEntry e = sink == null ? null : entries.get(sink);
            return resolveSinkPlaying(e == null ? null : e.playing, fallbackGlobalPlaying);
        }

        synchronized HandoffAction evaluateBuffer(Object sink) {
            if (sink == null) return HandoffAction.REJECT_SUPERSEDED;
            SinkEntry e = entryFor(sink);
            Object owner = ownerRef.get();
            if (owner == sink) return HandoffAction.ALREADY_OWNER;
            if (e.superseded || (owner != null && e.epoch > 0L && e.epoch < ownerEpoch)) {
                e.superseded = true;
                return HandoffAction.REJECT_SUPERSEDED;
            }
            if (e.epoch == 0L) {
                e.epoch = ++nextEpoch;
            }
            return HandoffAction.ACQUIRE_NEW_OWNER;
        }

        synchronized AcquireResult acquireOwner(Object sink) {
            HandoffAction action = evaluateBuffer(sink);
            if (action == HandoffAction.REJECT_SUPERSEDED) return AcquireResult.REJECTED;
            if (action == HandoffAction.ALREADY_OWNER) return AcquireResult.ALREADY_OWNER;

            Object prevOwner = ownerRef.get();
            if (prevOwner != null) {
                SinkEntry prevEntry = entries.get(prevOwner);
                if (prevEntry != null) prevEntry.superseded = true;
            }
            SinkEntry e = entryFor(sink);
            if (e.epoch <= ownerEpoch) {
                e.epoch = ++nextEpoch;
            }
            e.superseded = false;
            clockBase = prevOwner != null ? requestedDrain : null;
            requestedDrain = null;
            ownerRef = new WeakReference<>(sink);
            ownerEpoch = e.epoch;
            if (prevOwner == null) return AcquireResult.ACQUIRED_FRESH;
            return clockBase != null ? AcquireResult.ACQUIRED_AFTER_EOS : AcquireResult.ACQUIRED_PREEMPTED;
        }

        synchronized EosDrain requestDrain(Object sink) {
            if (!isOwner(sink) || requestedDrain != null) return null;
            requestedDrain = new EosDrain();
            return requestedDrain;
        }

        synchronized EosDrain currentDrain(Object sink) {
            return isOwner(sink) ? requestedDrain : null;
        }

        synchronized void onPcmAccepted(Object sink) {
            // replaceStream can reuse the owner and its continuous presentation timeline.
            if (isOwner(sink)) requestedDrain = null;
        }

        synchronized long clockBaseFrames() {
            return clockBase == null ? 0L : clockBase.frames;
        }

        synchronized void resetTimeline() {
            requestedDrain = null;
            clockBase = null;
        }

        synchronized boolean isOwner(Object sink) {
            return sink != null && ownerRef.get() == sink;
        }

        synchronized boolean isSuperseded(Object sink) {
            if (sink == null) return false;
            Object owner = ownerRef.get();
            if (owner == sink) return false;
            SinkEntry e = entries.get(sink);
            if (e == null) return false;
            if (owner != null && e.epoch > 0L && e.epoch < ownerEpoch) {
                e.superseded = true;
            }
            return e.superseded;
        }

        synchronized Object currentOwner() {
            return ownerRef.get();
        }

        synchronized boolean onReset(Object sink) {
            if (sink == null) return false;
            SinkEntry e = entries.get(sink);
            if (e != null) {
                e.playing = Boolean.FALSE;
                e.epoch = 0L;
                e.superseded = false;
            }
            if (ownerRef.get() == sink) {
                clearOwner();
                return true;
            }
            return false;
        }

        synchronized void clearOwner() {
            ownerRef = new WeakReference<>(null);
            resetTimeline();
        }
    }
}
