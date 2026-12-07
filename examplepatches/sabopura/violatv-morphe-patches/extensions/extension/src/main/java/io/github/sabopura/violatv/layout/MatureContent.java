package io.github.sabopura.violatv.layout;

import android.view.View;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G11. Before a stream marked for mature audiences, Twitch's Android screens ask whether the
 * viewer has seen the warning, and show a content classification label over the stream. While the switch
 * is on, the warning counts as seen (as Twitch's own debug override makes it), and the label stays hidden: the
 * label of a mature stream, and the one Twitch shows when it could not tell a stream's classification ("⚠ Failed to
 * determine content classification", which a resized screen cut to "⚠ …"; 2026-12-01, Q8-5). Both of the label's
 * states carry the viewer tracking model; the label's other state hides it. Switched off, a label this hid is shown
 * again at its next render (Twitch shows it there only when it animates it in), as Twitch would show it.
 */
public final class MatureContent {
    private static final int FEATURE = Features.INTERFACE_MATURE_WARNING;
    /** What both states of a shown label hand Twitch's tracking (R8 keeps its name, a model of Twitch's). */
    static final String TRACKING = "tv.twitch.android.models.contentclassification.MatureContentViewerTrackingModel";
    /** The labels this hid. */
    private static final Map<View, Boolean> HIDDEN = Collections.synchronizedMap(new WeakHashMap<>());
    /**
     * Whether a class of states shows the label, read once a class: Twitch merged nine views into the label's class,
     * and each render of the other eight would otherwise fail a cast and look through the state's methods.
     */
    private static final Map<Class<?>, Boolean> LABELS = Collections.synchronizedMap(new WeakHashMap<>());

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
            if (state == null || !shownLabel(state)) return false;
            View root = rootOf(view);
            if (!on()) {
                // Off: a label this hid shows again, then Twitch renders it.
                if (root != null && HIDDEN.remove(root) != null) root.setVisibility(View.VISIBLE);
                return false;
            }
            if (root != null) {
                root.setVisibility(View.GONE);
                HIDDEN.put(root, Boolean.TRUE);
            }
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /**
     * Whether [state] shows the label: the mature content state (its tags read), or the one for a classification
     * Twitch could not tell, which shares its tracking model. Other states (the label hidden, and the states of the
     * views Twitch merged into the class) pass. Read once for each class of states.
     */
    static boolean shownLabel(Object state) {
        Class<?> kind = state.getClass();
        Boolean known = LABELS.get(kind);
        if (known != null) return known;
        boolean label;
        try {
            tagsOf(state);
            label = true;
        } catch (ClassCastException anotherState) {
            label = false;
            for (java.lang.reflect.Method method : kind.getMethods()) {
                if (method.getParameterTypes().length == 0 && TRACKING.equals(method.getReturnType().getName())) label = true;
            }
        }
        LABELS.put(kind, label);
        return label;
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
