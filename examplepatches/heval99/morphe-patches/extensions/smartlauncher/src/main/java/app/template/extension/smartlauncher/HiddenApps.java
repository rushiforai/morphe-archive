package app.template.extension.smartlauncher;

import android.content.res.Resources;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.TextView;

/**
 * Opens the Hidden apps list from the app drawer when the drawer title is held for one second,
 * for users who remove the menu entry. The patch calls {@link #attach} at the end of the Drawer
 * constructor and rewrites {@link #openHiddenApps} to call the drawer panel's own opener, so the
 * PIN or biometric gate still runs when the user set one.
 *
 * The title consumes the touch only to receive the matching up/cancel (a view that returns false
 * on down never sees them). The drawer's own intercept keeps taking horizontal swipes: it cancels
 * the hold, as does any move beyond the touch slop.
 */
public final class HiddenApps {
    private HiddenApps() {
    }

    /** Called by the patch with the drawer title and the drawer view. */
    public static void attach(TextView title, View drawer) {
        if (title == null || drawer == null) return;
        title.setOnTouchListener(new HoldListener(drawer));
    }

    /** Placeholder: the patch rewrites the body to call the drawer panel's hidden-apps opener. */
    public static void openHiddenApps(View drawer) {
        throw new IllegalStateException("Hide hidden apps entry: openHiddenApps was not patched");
    }

    private static final class HoldListener implements View.OnTouchListener {
        private final View drawer;
        private final HoldGesture gesture = new HoldGesture();
        private View held;
        private final Runnable open = new Runnable() {
            @Override
            public void run() {
                View title = held;
                if (title == null || !title.isAttachedToWindow() || !gesture.fire()) return;
                title.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                openHiddenApps(drawer);
            }
        };

        HoldListener(View drawer) {
            this.drawer = drawer;
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (isHiddenAppsTitle(view)) return false;
                    held = view;
                    gesture.start(event.getX(), event.getY());
                    view.removeCallbacks(open);
                    view.postDelayed(open, HoldGesture.HOLD_MS);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                    if (!gesture.move(event.getX(), event.getY(), slop)) view.removeCallbacks(open);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    gesture.cancel();
                    view.removeCallbacks(open);
                    return true;
                default:
                    return false;
            }
        }

        /** The title already reads "Hidden apps" when the list is open: nothing to open then. */
        private static boolean isHiddenAppsTitle(View view) {
            if (!(view instanceof TextView)) return false;
            Resources resources = view.getResources();
            int id = resources.getIdentifier("hidden_apps", "string", view.getContext().getPackageName());
            if (id == 0) return false;
            CharSequence text = ((TextView) view).getText();
            return text != null && text.toString().contentEquals(resources.getString(id));
        }
    }
}
