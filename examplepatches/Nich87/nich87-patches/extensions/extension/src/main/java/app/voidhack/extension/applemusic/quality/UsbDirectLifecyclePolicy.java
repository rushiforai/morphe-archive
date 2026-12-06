package app.voidhack.extension.applemusic.quality;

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
