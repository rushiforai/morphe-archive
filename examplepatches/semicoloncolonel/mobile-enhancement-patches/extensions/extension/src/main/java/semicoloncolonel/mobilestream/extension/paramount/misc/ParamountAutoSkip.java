package semicoloncolonel.mobilestream.extension.paramount.misc;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import java.lang.ref.WeakReference;

import semicoloncolonel.mobilestream.extension.shared.misc.SkipPresser;

/**
 * Presses Paramount+'s Skip Intro button.
 *
 * The phone player has one skip skin (CbsSkipSkinView) with one button. When
 * playback enters a skippable window, the player builds the button's state
 * (its type, Intro or Preview, and its label) and shows the skin. The patch
 * calls {@link #onSkinBound} when the skin is wired up and {@link #onSkipState}
 * each time a state is built. For an intro, the button is clicked once it is
 * on screen, which runs the same code a tap does.
 */
@SuppressWarnings("unused")
public final class ParamountAutoSkip {
    private static final String TAG = "MSP-PPLUS-SKIP";

    private static WeakReference<View> skin = new WeakReference<>(null);

    private ParamountAutoSkip() {
    }

    public static void onSkinBound(View view) {
        skin = new WeakReference<>(view);
    }

    public static void onSkipState(Object type) {
        try {
            if (!(type instanceof Enum) || !"Intro".equals(((Enum<?>) type).name())) return;
            View view = skin.get();
            Button button = view == null ? null : findButton(view);
            if (button == null) {
                Log.i(TAG, "no skip button yet");
                return;
            }
            if (!SkipPresser.firstPress("pplus:intro")) return;
            Log.i(TAG, "pressing skip intro");
            SkipPresser.clickLater(button, "Paramount+ skip intro");
        } catch (Throwable t) {
            Log.w(TAG, "onSkipState failed", t);
        }
    }

    private static Button findButton(View view) {
        if (view instanceof Button) return (Button) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = findButton(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
