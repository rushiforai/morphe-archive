// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudDeviceAudioProfile.java
// Java / Android API 26+ / Auto-switch 10-band EQ preset per active output route (Bluetooth / Wired / Speaker)

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudDeviceAudioProfile {

    public static final String ROUTE_BLUETOOTH = "bluetooth";
    public static final String ROUTE_WIRED = "wired";
    public static final String ROUTE_SPEAKER = "speaker";

    private static volatile boolean registered;
    private static volatile String activeRoute = ROUTE_SPEAKER;

    private SoundCloudDeviceAudioProfile() {
    }

    /** Pure-JVM route classification helper (unit-tested). */
    public static String classifyRoute(boolean hasBluetooth, boolean hasWired) {
        if (hasBluetooth) return ROUTE_BLUETOOTH;
        if (hasWired) return ROUTE_WIRED;
        return ROUTE_SPEAKER;
    }

    public static String getActiveRoute() {
        return activeRoute;
    }

    public static String getActiveRouteLabel() {
        if (ROUTE_BLUETOOTH.equals(activeRoute)) {
            return SoundCloudI18n.t("Bluetooth", "Bluetooth");
        }
        if (ROUTE_WIRED.equals(activeRoute)) {
            return SoundCloudI18n.t("Wired / USB", "Tai nghe dây / USB");
        }
        return SoundCloudI18n.t("Speaker", "Loa ngoài");
    }

    public static void register(Context context) {
        if (context == null || registered) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        synchronized (SoundCloudDeviceAudioProfile.class) {
            if (registered) return;
            try {
                AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                if (am == null) return;
                registered = true;
                evaluateCurrentOutputs(am, false);
                am.registerAudioDeviceCallback(new AudioDeviceCallback() {
                    @Override
                    public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                        evaluateCurrentOutputs(am, true);
                    }

                    @Override
                    public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                        evaluateCurrentOutputs(am, true);
                    }
                }, new Handler(Looper.getMainLooper()));
            } catch (Throwable t) {
                SoundCloudLogger.warn("DeviceAudioProfile.register failed", t);
            }
        }
    }

    public static void applyForCurrentRoute() {
        applyRouteProfile(activeRoute);
    }

    /** Returns true ONLY for personal close-to-ear headphone/earbud/headset/USB-DAC routes (never speakers/AUX/HDMI). */
    public static boolean isPersonalHeadphoneRoute(Context context) {
        if (context == null) return false;
        try {
            Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            AudioDeviceInfo[] outs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (outs == null) return false;
            for (AudioDeviceInfo info : outs) {
                if (info == null) continue;
                int type = info.getType();
                if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                        || type == 26 /* TYPE_BLE_HEADSET */
                        || type == 23 /* TYPE_HEARING_AID */
                        || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || type == AudioDeviceInfo.TYPE_USB_HEADSET
                        || type == AudioDeviceInfo.TYPE_USB_DEVICE) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void evaluateCurrentOutputs(AudioManager am, boolean applyIfChanged) {
        try {
            AudioDeviceInfo[] outs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            boolean hasBt = false;
            boolean hasWired = false;
            if (outs != null) {
                for (AudioDeviceInfo info : outs) {
                    if (info == null) continue;
                    int type = info.getType();
                    if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                            || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                            || type == 26 /* TYPE_BLE_HEADSET */
                            || type == 27 /* TYPE_BLE_SPEAKER */) {
                        hasBt = true;
                    } else if (type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                            || type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                            || type == AudioDeviceInfo.TYPE_USB_HEADSET
                            || type == AudioDeviceInfo.TYPE_USB_DEVICE
                            || type == AudioDeviceInfo.TYPE_AUX_LINE) {
                        hasWired = true;
                    }
                }
            }
            String next = classifyRoute(hasBt, hasWired);
            boolean changed = !next.equals(activeRoute);
            activeRoute = next;
            if (changed || applyIfChanged) {
                applyRouteProfile(next);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyRouteProfile(String route) {
        if (!SoundCloudSettings.isActive("output_device_audio_profile")) return;
        String presetId = SoundCloudSettings.getOutputRoutePreset(route);
        if (presetId == null || presetId.isEmpty() || "none".equals(presetId)) return;
        if (SoundCloudAudioStudio.PRESETS.containsKey(presetId)) {
            SoundCloudAudioStudio.applyPreset(presetId);
            SoundCloudLogger.info("DeviceAudioProfile: route=" + route + " -> EQ=" + presetId);
        }
    }
}
