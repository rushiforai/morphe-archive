package semicoloncolonel.mobilestream.extension.hbomax.misc;

import android.util.Log;

import java.lang.reflect.Method;

import semicoloncolonel.mobilestream.extension.shared.misc.SkipPresser;

/**
 * Presses HBO Max's Skip Intro and Skip Recap buttons.
 *
 * When playback enters a skippable marker, the player's skip view model
 * stores the marker's label and a click action (a Kotlin Function0) that
 * seeks past the marker, the same action a tap on the button runs. The patch
 * calls {@link #onSkipAction} right after the action is stored, with the
 * marker, and the action is invoked once per marker for the types the user
 * chose.
 */
@SuppressWarnings("unused")
public final class HboMaxAutoSkip {
    private static final String TAG = "MSP-HBO-SKIP";

    private HboMaxAutoSkip() {
    }

    // The patch overwrites these two with the chosen options.
    public static boolean skipIntros() {
        return false;
    }

    public static boolean skipRecaps() {
        return false;
    }

    public static void onSkipAction(Object action, Object marker) {
        try {
            if (action == null || marker == null) return;
            Object type = call(marker, "getSecondaryType");
            boolean wanted = ("intro".equals(type) && skipIntros())
                || ("recap".equals(type) && skipRecaps());
            if (!wanted) return;
            if (!SkipPresser.firstPress("hbo:" + type + ":" + call(marker, "getEnd"))) return;
            Log.i(TAG, "pressing skip " + type);
            SkipPresser.invokeLater(action, "HBO Max skip " + type);
        } catch (Throwable t) {
            Log.w(TAG, "onSkipAction failed", t);
        }
    }

    private static Object call(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        return method.invoke(target);
    }
}
