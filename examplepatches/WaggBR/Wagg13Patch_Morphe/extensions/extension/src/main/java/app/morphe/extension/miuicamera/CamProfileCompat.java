package app.morphe.extension.miuicamera;

import android.media.CamcorderProfile;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * Replacements for {@code CamcorderProfile.hasProfile(cameraId, quality)} and
 * {@code CamcorderProfile.get(cameraId, quality)} that never call the platform native
 * MediaProfiles implementation.
 *
 * On stock Android builds whose media_profiles do not define the requested profile (the
 * Xiaomi camera asks with Xiaomi quality constants and logical camera ids), the native
 * {@code MediaProfiles::hasCamcorderProfile} / {@code getCamcorderProfileParamByName}
 * segfault in libmedia.so instead of returning false/null — observed on LineageOS
 * (Android 13) for (cameraId=0, quality=5) and (0, 6), killing the process while the
 * video/short-video modes initialize.
 *
 * hasProfile answers from the public quality range only. get() synthesizes a profile
 * object (allocated without its native-filling constructor, public fields set directly)
 * with sane dimensions capped at 1080p, which is what the app's recorder setup reads;
 * some callers null-check get() and fall back to defaults, others dereference it.
 * Every distinct (cameraId, quality) pair is logged once (tag {@code MiuiCamPort}).
 */
public final class CamProfileCompat {
    private static final String TAG = "MiuiCamPort";
    private static final Set<String> SEEN = new HashSet<>();

    private CamProfileCompat() {
    }

    public static boolean hasProfile(int cameraId, int quality) {
        if (SEEN.add("hasProfile:" + cameraId + "/" + quality)) {
            Log.i(TAG, "hasProfile (compat) cameraId=" + cameraId + " quality=" + quality);
        }
        return cameraId >= 0 && quality >= 0 && quality <= 8;
    }

    public static CamcorderProfile get(int cameraId, int quality) {
        if (SEEN.add("get:" + cameraId + "/" + quality)) {
            Log.i(TAG, "CamcorderProfile.get (synthesized) cameraId=" + cameraId + " quality=" + quality);
        }
        return synthesize(quality);
    }

    public static CamcorderProfile get1(int quality) {
        if (SEEN.add("get1:" + quality)) {
            Log.i(TAG, "CamcorderProfile.get(quality) (synthesized) quality=" + quality);
        }
        return synthesize(quality);
    }

    private static CamcorderProfile synthesize(int quality) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocate = unsafeClass.getMethod("allocateInstance", Class.class);
            CamcorderProfile profile = (CamcorderProfile) allocate.invoke(unsafe, CamcorderProfile.class);

            int width;
            int height;
            int frameRate = 30;
            int videoBitRate;
            switch (quality) {
                case 0:
                    width = 176; height = 144; videoBitRate = 200000; break;
                case 1:
                    width = 320; height = 240; videoBitRate = 400000; break;
                case 2:
                    width = 352; height = 288; videoBitRate = 600000; break;
                case 3:
                    width = 720; height = 480; videoBitRate = 2000000; break;
                case 4:
                    width = 1280; height = 720; videoBitRate = 6000000; break;
                default:
                    // 1080p and above (incl. Xiaomi-private qualities): cap at 1080p,
                    // which virtually every host phone can record.
                    width = 1920; height = 1080; videoBitRate = 12000000; break;
            }
            profile.duration = 0;
            profile.fileFormat = 2; // MPEG_4
            profile.videoCodec = 3; // H264
            profile.videoBitRate = videoBitRate;
            profile.videoFrameWidth = width;
            profile.videoFrameHeight = height;
            profile.videoFrameRate = frameRate;
            profile.audioCodec = 3; // AAC
            profile.audioBitRate = 128000;
            profile.audioSampleRate = 44100;
            profile.audioChannels = 2;
            return profile;
        } catch (Throwable t) {
            Log.e(TAG, "CamcorderProfile synthesis failed, returning null", t);
            return null;
        }
    }
}
