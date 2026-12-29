package app.agcclean.extension;

import android.content.Context;
import android.media.AudioManager;

/** Asked before the app plays a camera sound. */
public final class Ringer {
    public static boolean isOn(Context context) {
        return context.getSystemService(AudioManager.class).getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
    }
}
