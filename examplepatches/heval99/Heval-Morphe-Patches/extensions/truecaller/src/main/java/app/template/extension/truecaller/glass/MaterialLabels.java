package app.template.extension.truecaller.glass;

import android.util.Log;
// 2026-12-18: a plain framework row (the page's preview) is skipped without trying reflection.
import android.view.View;

import java.lang.reflect.Method;

/**
 * Lays Material's bottom bar out without labels while the floating bar's labels are off, through
 * NavigationBarView's public setLabelVisibilityMode (its name survives R8 in the app; looked up at
 * run time, so a missing method only leaves the older behaviour in place).
 *
 * <p>Material re-applies each tab's icon position on every selection change, inside a delayed
 * AutoTransition on its menu view. With Material still in a labelled mode it moved the icon back to
 * the labelled position and the bar re-centred it a frame later, so the transition animated the
 * icon up and back (the icon jump). In Material's own unlabelled mode both sides agree. The same
 * goes for the selected-tab-only labels, which use Material's selected mode.
 */
final class MaterialLabels {
    private static final String TAG = "Morphe-Glass";

    /** The stock mode, saved when the bar first changed Material's mode. */
    private int stockMode;

    /** The Material mode the bar set, or -1 while Material is in its stock mode. */
    private int applied = -1;

    /** Nothing to manage: no such Material method, or the app already shows no labels. */
    private boolean inactive;

    /**
     * Matches Material's mode to the labels mode (stock, selected only or unlabelled); true when it
     * changed the mode (Material lays the tabs out again, so the current frame is skipped).
     */
    boolean follow(View navigation, LabelsMode labels) {
        final int wanted = labels.materialMode();
        if (this.inactive || navigation == null || wanted == this.applied) {
            return false;
        }
        if (navigation.getClass().getName().startsWith("android.")) {
            // A plain framework row (the Navigation bar page's preview): no Material mode to set.
            this.inactive = true;
            return false;
        }
        try {
            final Method setMode = navigation.getClass().getMethod("setLabelVisibilityMode", int.class);
            if (wanted < 0) {
                setMode.invoke(navigation, this.stockMode);
                this.applied = -1;
                return true;
            }
            if (this.applied < 0) {
                final Object stock = navigation.getClass().getMethod("getLabelVisibilityMode").invoke(navigation);
                if (!(stock instanceof Integer mode) || mode == GlassConfig.LABEL_VISIBILITY_UNLABELED) {
                    this.inactive = true;
                    return false;
                }
                this.stockMode = mode;
            }
            setMode.invoke(navigation, wanted);
            this.applied = wanted;
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            // Not a Material NavigationBarView (or renamed): labels are still hidden by NavigationTabs.
            this.inactive = true;
            this.applied = -1;
            Log.w(TAG, "Material label mode not available: " + unavailable);
            return false;
        }
    }

    /** Whether Material itself lays the tabs out for the labels mode (NavigationTabs leaves it alone). */
    boolean handles(LabelsMode labels) {
        return !this.inactive && this.applied == labels.materialMode();
    }
}
