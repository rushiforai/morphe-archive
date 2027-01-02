package app.lowmist.extension.telegramx.haptics;

import android.view.View;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class DisableHapticFeedbackPatch {

    private DisableHapticFeedbackPatch() {
    }

    /**
     * Injection point.
     */
    public static boolean performHapticFeedback(View view, int type) {
        return !Settings.DISABLE_HAPTIC_FEEDBACK.get() && view.performHapticFeedback(type);
    }

    /**
     * Injection point.
     */
    @SuppressWarnings("deprecation")
    public static boolean performHapticFeedback(View view, int type, int flags) {
        return !Settings.DISABLE_HAPTIC_FEEDBACK.get() && view.performHapticFeedback(type, flags);
    }

    /**
     * Injection point. Android vibrates by itself after a long press, unless it's turned off for the view.
     */
    public static void setOnLongClickListener(View view, @Nullable View.OnLongClickListener listener) {
        if (Settings.DISABLE_HAPTIC_FEEDBACK.get()) view.setHapticFeedbackEnabled(false);
        view.setOnLongClickListener(listener);
    }
}
