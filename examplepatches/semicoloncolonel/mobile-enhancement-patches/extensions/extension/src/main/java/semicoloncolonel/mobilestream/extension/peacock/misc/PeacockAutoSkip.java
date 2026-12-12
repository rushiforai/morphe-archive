package semicoloncolonel.mobilestream.extension.peacock.misc;

import android.util.Log;

import semicoloncolonel.mobilestream.extension.shared.misc.SkipPresser;

/**
 * Presses Peacock's Skip Intro and Skip Recap button.
 *
 * Each time the player redraws its controls, it gives the skip button its
 * state (a SkipMarkerButtonState, or null when no skip is offered) and then
 * its click action, a lambda that calls the player's own skip intro or skip
 * recap callback. The patch calls {@link #onState} from the first setter and
 * {@link #onClickAction} from the second. When the state names an intro or a
 * recap the user chose, the action is invoked once per window.
 */
@SuppressWarnings("unused")
public final class PeacockAutoSkip {
    private static final String TAG = "MSP-PEA-SKIP";

    // The last state's toString(), e.g. "SkipMarkerButtonState(type=SkipIntro,
    // isTransparent=false, animationTransitionDuration=..., skipTo=...)". The
    // class and its fields are R8-renamed, but the string is kept.
    private static volatile String lastState;

    private PeacockAutoSkip() {
    }

    // The patch overwrites these two with the chosen options.
    public static boolean skipIntros() {
        return false;
    }

    public static boolean skipRecaps() {
        return false;
    }

    public static void onState(Object state) {
        lastState = state == null ? null : String.valueOf(state);
    }

    public static void onClickAction(Object action) {
        try {
            String state = lastState;
            if (action == null || state == null) return;
            String kind;
            if (state.contains("type=SkipIntro") && skipIntros()) {
                kind = "intro";
            } else if (state.contains("type=SkipRecap") && skipRecaps()) {
                kind = "recap";
            } else {
                return;
            }
            int skipTo = state.indexOf("skipTo=");
            String window = skipTo < 0 ? "" : state.substring(skipTo);
            if (!SkipPresser.firstPress("peacock:" + kind + ":" + window)) return;
            Log.i(TAG, "pressing skip " + kind);
            SkipPresser.invokeLater(action, "Peacock skip " + kind);
        } catch (Throwable t) {
            Log.w(TAG, "onClickAction failed", t);
        }
    }
}
