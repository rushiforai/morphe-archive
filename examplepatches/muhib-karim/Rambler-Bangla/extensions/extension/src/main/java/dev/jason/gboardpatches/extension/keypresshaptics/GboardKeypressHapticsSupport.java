package dev.jason.gboardpatches.extension.keypresshaptics;

import android.content.Context;
import android.os.*;

public final class GboardKeypressHapticsSupport {
    private GboardKeypressHapticsSupport() {}

    public static Boolean read(Context context) {
        if (context == null) return null;
        if (Build.VERSION.SDK_INT < 30) return Boolean.FALSE;
        try {
            Vibrator vibrator = context.getSystemService(Vibrator.class);
            return vibrator != null && vibrator.hasVibrator()
                    && vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK);
        } catch (Throwable unavailable) {
            return null;
        }
    }
}
