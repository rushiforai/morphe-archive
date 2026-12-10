package app.jofslash.extension.youtubekids;

import android.view.View;

/** Used by the Hide Cast button patch: the Cast button is never shown. */
@SuppressWarnings("unused")
public final class CastButton {
    private CastButton() {
    }

    /** Replaces the visibility the app gives the Cast button. */
    public static int visibility(int visibility) {
        return View.GONE;
    }
}
