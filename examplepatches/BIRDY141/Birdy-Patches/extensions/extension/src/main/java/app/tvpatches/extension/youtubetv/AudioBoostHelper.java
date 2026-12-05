package app.tvpatches.extension.youtubetv;

import android.media.audiofx.LoudnessEnhancer;
import android.util.Log;

final class AudioBoostHelper {
    private static LoudnessEnhancer enhancer;

    private AudioBoostHelper() {
    }

    static synchronized void setBoost(boolean enable) {
        try {
            if (enable) {
                if (enhancer == null) {
                    enhancer = new LoudnessEnhancer(0);
                }
                enhancer.setTargetGain(1000); // +10 dB (~+100% perceived loudness)
                enhancer.setEnabled(true);
                Log.i(TvScripts.TAG, "audio-boost: enabled (+1000 mB)");
            } else {
                if (enhancer != null) {
                    enhancer.setEnabled(false);
                    enhancer.release();
                    enhancer = null;
                }
                Log.i(TvScripts.TAG, "audio-boost: disabled");
            }
        } catch (Throwable t) {
            Log.w(TvScripts.TAG, "audio-boost: failed: " + t);
        }
    }
}
