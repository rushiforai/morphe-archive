package io.github.sabopura.violatv.layout;

import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G11. Before a stream marked for mature audiences, Twitch's Android screens ask whether the
 * viewer has seen the warning, and show a content classification label over the stream. While the switch
 * is on, the warning counts as seen (as Twitch's own debug override makes it), and the label stays hidden.
 */
public final class MatureContent {
    private static final int FEATURE = Features.INTERFACE_MATURE_WARNING;

    private MatureContent() {
    }

    /** Hook (SkipIf at the entry of "was the warning for this channel seen", answering true): yes while on. */
    public static boolean seen() {
        try {
            return on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Hook (SkipIf at the entry of a view's render; Twitch merged several views into its class): hides the content label. */
    public static boolean label(Object view, Object state) {
        try {
            if (!on()) return false;
            try {
                tagsOf(state);
            } catch (ClassCastException anotherState) {
                return false;
            }
            View root = rootOf(view);
            if (root != null) root.setVisibility(View.GONE);
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the label's state's tags (a cast that fails for any other state). */
    static Object tagsOf(Object state) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a view's root. */
    static View rootOf(Object view) {
        return null;
    }
}
