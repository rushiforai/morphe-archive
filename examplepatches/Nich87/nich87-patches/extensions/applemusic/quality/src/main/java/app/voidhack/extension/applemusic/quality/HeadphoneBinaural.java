package app.voidhack.extension.applemusic.quality;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HeadphoneBinaural {
    static final String SPEAKERS = "speakers";
    private static final AudioAttributes MUSIC = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build();

    private HeadphoneBinaural() {}

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("voidhack_binaural", Context.MODE_PRIVATE);
    }

    // Bound to HlsFormat.getAudioGroupId() in Apple Music.
    private static String cachedAudioGroup(Object format) {
        return null;
    }

    private static String cachedCodecs(Object format) {
        return null;
    }

    private static int cachedSampleRate(Object format) {
        return 0;
    }

    private static int cachedBitrate(Object format) {
        return 0;
    }

    public static Map<?, ?> cachedVariants(long catalogId, Map<?, ?> variants, boolean preferBinaural,
                                           Object playerContext) {
        PlaybackQualityPolicy policy = PlaybackQualitySwitch.currentPolicy();
        int appVariant = policy.respectAppCap ? PlaybackQualitySwitch.stereoVariant(playerContext) : 0;
        int outputLimit = PlaybackQualitySwitch.outputLimit(policy);
        boolean requireAtmos = policy.mode == PlaybackQualitySwitch.ATMOS
                && PlaybackQualitySwitch.isDolbyAtmosAvailable();
        boolean hasBinaural = false;
        Map<Object, Object> matching = null;
        for (Map.Entry<?, ?> entry : variants.entrySet()) {
            String group = cachedAudioGroup(entry.getValue());
            boolean binaural = group != null && group.contains("binaural");
            hasBinaural |= binaural;
            // A stereo-only cache can be a subset of the online master. Reopen it when
            // returning to Atmos so the native cache lookup cannot pin ordinary AAC.
            boolean matches = requireAtmos ? "ec+3".equals(cachedCodecs(entry.getValue()))
                    : binaural == preferBinaural;
            // Online cache hits can pin a single rendition before PlayerTrackSelector runs.
            if (matches && !binaural && !requireAtmos && (policy.respectAppCap || policy.matchOutputSampleRate)) {
                Object format = entry.getValue();
                String codec = cachedCodecs(format);
                if ("alac".equals(codec) || (codec != null && codec.startsWith("mp4a"))) {
                    matches = policy.allowsCachedStereo(appVariant, "alac".equals(codec),
                            cachedSampleRate(format), cachedBitrate(format), outputLimit);
                }
            }
            if (!matches) {
                if (matching == null) matching = new LinkedHashMap<>(variants);
                matching.remove(entry.getKey());
            }
        }
        if (hasBinaural) SpatialRenditions.onManifestWithBinaural(catalogId);
        return matching == null ? variants : matching;
    }

    public static boolean preferForOutput(Context context) {
        int mode = PlaybackQualitySwitch.mode();
        if (mode == PlaybackQualitySwitch.BINAURAL) return true;
        if (mode != PlaybackQualitySwitch.DEFAULT || !AudioQualityFeatures.automaticBinaural()
                || Build.VERSION.SDK_INT < 33) {
            return false;
        }
        try {
            AudioManager manager = context.getSystemService(AudioManager.class);
            if (manager == null) return false;
            List<AudioDeviceInfo> routes = manager.getAudioDevicesForAttributes(MUSIC);
            if (routes.isEmpty()) return false;
            boolean speakers = preferences(context).getBoolean(SPEAKERS, false);
            for (AudioDeviceInfo route : routes) {
                switch (route.getType()) {
                    case AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                            AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_BLE_HEADSET -> {
                        if (PlaybackQualitySwitch.isDolbyAtmosAvailable()) return false;
                    }
                    case AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE,
                            AudioDeviceInfo.TYPE_BLE_SPEAKER -> {
                        if (!speakers) return false;
                    }
                    case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> {
                        if (!preferForBluetooth(context, route.getAddress(), speakers)) return false;
                    }
                    default -> { return false; }
                }
            }
            return true;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean preferForBluetooth(Context context, String address, boolean speakers) {
        if (!BluetoothAdapter.checkBluetoothAddress(address)
                || !AudioQualityMonitor.hasBluetoothConnectPermission(context)) return false;
        BluetoothManager manager = context.getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        if (adapter == null) return false;
        BluetoothClass deviceClass = adapter.getRemoteDevice(address).getBluetoothClass();
        if (deviceClass == null) return false;
        return switch (deviceClass.getDeviceClass()) {
            case BluetoothClass.Device.AUDIO_VIDEO_HEADPHONES,
                    BluetoothClass.Device.AUDIO_VIDEO_WEARABLE_HEADSET,
                    BluetoothClass.Device.AUDIO_VIDEO_HANDSFREE -> !PlaybackQualitySwitch.isDolbyAtmosAvailable();
            case BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER,
                    BluetoothClass.Device.AUDIO_VIDEO_HIFI_AUDIO -> speakers;
            default -> false;
        };
    }
}
