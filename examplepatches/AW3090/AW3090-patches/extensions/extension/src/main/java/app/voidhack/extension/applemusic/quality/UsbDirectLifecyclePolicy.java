package app.voidhack.extension.applemusic.quality;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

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
    }

    // Cleared on topology or preference changes. Identical sink configurations keep the failure.
    static final class RetryState {
        private long nextRetryAtMs;
        private int failedAttemptDeviceId;
        private int failedAttemptRate;
        private int failedAttemptChannels;
        private int failedAttemptEncoding;

        synchronized void recordFailure(int deviceId, SinkFormat format) {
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
}
