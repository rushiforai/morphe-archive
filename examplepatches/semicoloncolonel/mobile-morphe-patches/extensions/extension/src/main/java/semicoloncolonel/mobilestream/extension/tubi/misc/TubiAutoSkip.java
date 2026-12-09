package semicoloncolonel.mobilestream.extension.tubi.misc;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import semicoloncolonel.mobilestream.extension.shared.misc.AutoSkip;

/**
 * Auto-skip for Tubi. Tubi 10.48.0 has two players, each with its own skip
 * button. Segment kinds are Tubi's own: 0 is the intro, 1 the recap, and 2 the
 * early credits, which are left alone.
 *
 * The newer player hands its view holder the segment and the button's
 * callback, so {@link #onSkipOffered} runs that callback.
 *
 * The older player draws the button through a data-binding layout. Its click
 * handler is the binding's OnClickListener.Listener method, called with the
 * button's id. {@link #setController} keeps the latest binding, and
 * {@link #onLegacySkipShown} calls the handler with the skip button's id,
 * which is what a tap does.
 */
@SuppressWarnings("unused")
public final class TubiAutoSkip {
    private static final String TAG = "MSP-TubiAutoSkip";
    private static final String LISTENER = "com.tubitv.generated.callback.OnClickListener$Listener";

    private static volatile WeakReference<Object> controller = new WeakReference<>(null);

    private TubiAutoSkip() {
    }

    // The patch overwrites this with the skip button's id in the binding.
    public static int skipButtonId() {
        return -1;
    }

    /**
     * Newer player: called at the top of the view holder's bind method with
     * its arguments: the player scope, the segment (null hides the button),
     * and the button's callback.
     */
    public static void onSkipOffered(Object holder, Object scope, Object segment, Object onSkip) {
        try {
            if (segment == null || onSkip == null) return;
            int kind = -1;
            for (Field field : segment.getClass().getDeclaredFields()) {
                if (field.getType() == byte.class) {
                    field.setAccessible(true);
                    kind = field.getByte(segment);
                    break;
                }
            }
            if (kind != 0 && kind != 1) return;
            boolean recap = kind == 1;
            if (!AutoSkip.wants(recap) || !AutoSkip.claim(holder, segment)) return;
            AutoSkip.invoke(recap, onSkip);
        } catch (Throwable t) {
            Log.w(TAG, "skip failed", t);
        }
    }

    /** Older player: called with the controller binding when it is built. */
    public static void setController(Object binding) {
        controller = new WeakReference<>(binding);
    }

    /** Older player: called when the skip button is shown, with Tubi's skip data. */
    public static void onLegacySkipShown(Object skipData) {
        try {
            int kind = kindOf(skipData);
            if (kind != 0 && kind != 1) return;
            boolean recap = kind == 1;
            if (!AutoSkip.wants(recap) || !AutoSkip.claim(skipData, kind)) return;
            Object binding = controller.get();
            int id = skipButtonId();
            if (binding == null || id < 0) return;
            AutoSkip.post(() -> press(binding, id));
        } catch (Throwable t) {
            Log.w(TAG, "legacy skip failed", t);
        }
    }

    // The skip data's only int field is the kind of the active segment.
    private static int kindOf(Object skipData) throws IllegalAccessException {
        for (Field field : skipData.getClass().getDeclaredFields()) {
            if (field.getType() == int.class && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field.getInt(skipData);
            }
        }
        return -1;
    }

    private static void press(Object binding, int id) {
        try {
            Method handler = Class.forName(LISTENER, false, binding.getClass().getClassLoader())
                    .getDeclaredMethods()[0];
            handler.setAccessible(true);
            handler.invoke(binding, id);
            Log.i(TAG, "pressed skip");
        } catch (Throwable t) {
            Log.w(TAG, "press failed", t);
        }
    }
}
