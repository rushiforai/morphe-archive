package semicoloncolonel.mobilestream.extension.disney.misc;

import android.util.Log;
import android.view.View;

import semicoloncolonel.mobilestream.extension.shared.misc.SkipPresser;

/**
 * Presses Disney+'s Skip Intro and Skip Recap buttons.
 *
 * The phone player has one skip button view. When playback enters an intro,
 * recap, or credits window, the player gives the view the matching id
 * (skipIntro, skipRecap, skipCredits), fades it in, and sets its click
 * listener. The patch calls {@link #onClickListener} from the view's
 * setOnClickListener, and the listener is run for the view once it is on
 * screen, which is what a tap does.
 */
@SuppressWarnings("unused")
public final class DisneyAutoSkip {
    private static final String TAG = "MSP-DIS-SKIP";

    private static int introId;
    private static int recapId;

    private DisneyAutoSkip() {
    }

    // The patch overwrites these two with the chosen options.
    public static boolean skipIntros() {
        return false;
    }

    public static boolean skipRecaps() {
        return false;
    }

    public static void onClickListener(final View button, final View.OnClickListener listener) {
        try {
            if (button == null || listener == null) return;
            resolveIds(button);
            int id = button.getId();
            String kind;
            if (id != 0 && id == introId && skipIntros()) {
                kind = "intro";
            } else if (id != 0 && id == recapId && skipRecaps()) {
                kind = "recap";
            } else {
                return;
            }
            if (!SkipPresser.firstPress("disney:" + kind)) return;
            Log.i(TAG, "pressing skip " + kind);
            // The listener is what a tap on this view runs.
            SkipPresser.clickLater(button, listener, "Disney+ skip " + kind);
        } catch (Throwable t) {
            Log.w(TAG, "onClickListener failed", t);
        }
    }

    private static void resolveIds(View view) {
        if (introId != 0 || view.getId() == 0) return;
        String pkg;
        try {
            pkg = view.getResources().getResourcePackageName(view.getId());
        } catch (Throwable t) {
            pkg = view.getContext().getPackageName();
        }
        introId = view.getResources().getIdentifier("skipIntro", "id", pkg);
        recapId = view.getResources().getIdentifier("skipRecap", "id", pkg);
    }
}
