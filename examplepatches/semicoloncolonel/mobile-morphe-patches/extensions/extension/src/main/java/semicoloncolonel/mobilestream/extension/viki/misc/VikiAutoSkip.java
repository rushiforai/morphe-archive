package semicoloncolonel.mobilestream.extension.viki.misc;

import android.util.Log;

import java.lang.ref.WeakReference;

import semicoloncolonel.mobilestream.extension.shared.misc.AutoSkip;

/**
 * Auto-skip for Viki. The player's SkipMarkerViewModel keeps the active skip
 * marker in a UiState, and the Skip button runs a function reference to the
 * view model's onSkip(), which seeks past the marker and logs the tap.
 *
 * {@link #setOnSkip} keeps that function reference when the player screen
 * builds it. Every new UiState passes its marker through {@link #onState};
 * when the marker is labeled skip_intro or skip_recap, the function runs.
 */
@SuppressWarnings("unused")
public final class VikiAutoSkip {
    private static final String TAG = "MSP-VikiAutoSkip";

    private static volatile WeakReference<Object> onSkip = new WeakReference<>(null);

    private VikiAutoSkip() {
    }

    public static void setOnSkip(Object function) {
        onSkip = new WeakReference<>(function);
    }

    /** Called with each new UiState's active marker, which may be null. */
    public static void onState(Object marker) {
        if (marker == null) return;
        try {
            Object label = marker.getClass().getMethod("getLabel").invoke(marker);
            boolean recap;
            if ("skip_intro".equals(label)) recap = false;
            else if ("skip_recap".equals(label)) recap = true;
            else return;
            Object function = onSkip.get();
            if (function == null || !AutoSkip.wants(recap) || !AutoSkip.claim(function, marker)) return;
            AutoSkip.invoke(recap, function);
        } catch (Throwable t) {
            Log.w(TAG, "onState failed", t);
        }
    }
}
