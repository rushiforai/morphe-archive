package miui.util;

import android.content.Context;

/** No linear motor / extended haptics outside MIUI: every query answers "unsupported". */
public class HapticFeedbackUtil {
    public HapticFeedbackUtil(Context context, boolean enabled) {}

    public static boolean isSupportLinearMotorVibrate() {
        return false;
    }

    public static boolean isSupportLinearMotorVibrate(int effect) {
        return false;
    }

    public boolean isSupportExtHapticFeedback(int effect) {
        return false;
    }

    public boolean performExtHapticFeedback(int effect) {
        return false;
    }
}
