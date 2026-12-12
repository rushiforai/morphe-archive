package semicoloncolonel.mobilestream.extension.primevideo.misc;

import android.util.Log;
import android.view.View;

import java.lang.reflect.Field;

import semicoloncolonel.mobilestream.extension.shared.misc.SkipPresser;

/**
 * Presses Prime Video's Skip Intro and Skip Recap buttons.
 *
 * Prime Video has two player interfaces. The newer one describes every
 * contextual button (Skip Intro, Skip Recap, Skip ad, Next up) with a
 * ContextualButtonModel whose onClick lambda is what a tap runs. The older one
 * shows a SkipSceneButton view for an INTRO or RECAP element. The patch calls
 * {@link #onButtonModel} from the model's constructor and {@link #onLegacyShow}
 * when the older button is shown.
 */
@SuppressWarnings("unused")
public final class PrimeVideoAutoSkip {
    private static final String TAG = "MSP-PV-SKIP";

    private PrimeVideoAutoSkip() {
    }

    // The patch overwrites these two with the chosen options.
    public static boolean skipIntros() {
        return false;
    }

    public static boolean skipRecaps() {
        return false;
    }

    private static boolean wanted(String type) {
        return (skipIntros() && type.contains("INTRO")) || (skipRecaps() && type.contains("RECAP"));
    }

    /** ContextualButtonModel(type, ..., targetPlayhead, ..., onClick). */
    public static void onButtonModel(Object type, Object targetPlayhead, Object onClick) {
        try {
            if (type == null || onClick == null) return;
            String name = type.toString();
            if (!name.equals("SKIP_INTRO") && !name.equals("SKIP_RECAP")) return;
            if (!wanted(name)) return;
            if (!SkipPresser.firstPress("pv:" + name + ":" + targetPlayhead)) return;
            Log.i(TAG, "pressing " + name + " (ends at " + targetPlayhead + ")");
            SkipPresser.invokeLater(onClick, "Prime Video " + name);
        } catch (Throwable t) {
            Log.w(TAG, "onButtonModel failed", t);
        }
    }

    /** SkipSceneButton.show(ElementType) in the older player interface. */
    public static void onLegacyShow(Object button, Object elementType) {
        try {
            if (button == null || elementType == null) return;
            String name = elementType.toString();
            if (!wanted(name)) return;
            if (!SkipPresser.firstPress("pv-legacy:" + name + ":" + System.identityHashCode(button))) return;
            View target = innerButton(button);
            Log.i(TAG, "pressing legacy " + name);
            SkipPresser.clickLater(target, "Prime Video legacy " + name);
        } catch (Throwable t) {
            Log.w(TAG, "onLegacyShow failed", t);
        }
    }

    // The click listener sits on the pill button inside the frame.
    private static View innerButton(Object button) {
        for (Field field : button.getClass().getDeclaredFields()) {
            if (View.class.isAssignableFrom(field.getType())) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(button);
                    if (value instanceof View) return (View) value;
                } catch (Throwable ignored) {
                }
            }
        }
        return (View) button;
    }
}
