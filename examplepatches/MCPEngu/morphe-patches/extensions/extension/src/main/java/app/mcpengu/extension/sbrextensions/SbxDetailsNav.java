package app.mcpengu.extension.sbrextensions;

import android.os.Bundle;

/**
 * Opens the extension details screen the way Samsung opens the Ad-blockers screen.
 *
 * <h2>Why an activity, not the fragment transaction</h2>
 * Samsung's Ad-blockers row navigates through
 * {@code ExtensionsActivity.onPreferenceStartFragment} → {@code startFragment(name, args)}
 * → a <b>new {@code ExtensionsActivity}</b> whose {@code mInitialFragment} is the target
 * ({@code LargeScreenUtil.startActivity}); the list activity stays alive underneath. The
 * pill ("Get more add-ons") is an activity-window overlay and is never hidden by that
 * path, so it rides the window transition at full colour — the look the user asked to
 * copy. Samsung's own extension rows instead call {@code runPreferenceClick}, which hides
 * the pill ({@code setVisibility(GONE)}) and slides a bare fragment transaction inside the
 * same window: the button vanishes before anything moves and the list visibly rebuilds
 * itself on every pop. Both symptoms are properties of the in-place transaction, so the
 * fix is to route the extension rows through the same {@code startFragment} call the
 * Ad-blockers row uses, with {@code SixDetailsFragment} as the sub fragment.
 *
 * <p>Everything this bypasses is re-established by the sub activity itself:
 * {@code SixDetailsFragment.onCreateView} reads its {@code six_ext_id} argument, casts
 * {@code requireActivity()} to {@code ExtensionsActivity} (the sub activity IS one) and
 * drives the title from there; back/up pops the fragment manager and finishes the
 * activity; the list activity refreshes behind the sliding window instead of in view.
 *
 * <h2>Failure handling</h2>
 * Returns {@code false} on any reflection failure or missing data, and the patched
 * {@code runPreferenceClick} falls through to Samsung's original in-place transaction —
 * navigation always works, only the transition degrades.
 *
 * <p>Called from the patch immediately before Samsung's
 * {@code SixDetailsFragment.newInstance} + transaction block inside
 * {@code SixPreferencesManager.runPreferenceClick}, so every stock guard (secret mode,
 * default-extension dialog, limited / not-installed rows) has already run.
 */
public final class SbxDetailsNav {
    private SbxDetailsNav() { }

    /**
     * Launches the details screen in a sub {@code ExtensionsActivity}.
     *
     * @param manager    the {@code SixPreferencesManager} the click arrived in (its
     *                   {@code mActivity} field is the list activity)
     * @param sixAppData the row's {@code SixAppData} (extension id source)
     * @return {@code true} when the sub activity was launched — the caller must return
     *         {@code true} immediately; {@code false} means "fall through to the original
     *         transaction"
     */
    public static boolean navigate(Object manager, Object sixAppData) {
        try {
            Object activity = field(manager, "mActivity");
            if (activity == null) return false;
            Object id = sixAppData.getClass().getMethod("getExtensionId").invoke(sixAppData);
            if (id == null || id.toString().isEmpty()) return false;

            Bundle args = new Bundle();
            args.putString("six_ext_id", id.toString());

            // Restore the parent screen's visible state before the new window snapshots it.
            // Our injection point in runPreferenceClick sits AFTER Samsung has already run
            // hideFloatingButton() (the "Get more add-ons" pill) and
            // appBarLayout.setExpanded(false, false) — mutations meant for the in-place
            // fragment transaction, wrong for an activity launch: the pill vanished and the
            // bar jumped ~495px up ~90ms before the sub-activity window started sliding in.
            // Everything here is synchronous in the click's looper message, so restoring in
            // this same frame means no parent frame is ever drawn with the mutated state.
            // The Ad-blockers row (the look this flow copies) never runs those mutations —
            // it navigates through onPreferenceStartFragment instead of runPreferenceClick.
            restoreParentState(manager, activity);

            Class<?> cls = activity.getClass();
            java.lang.reflect.Method start = cls.getDeclaredMethod(
                    "startFragment", String.class, Bundle.class);
            start.setAccessible(true);
            start.invoke(activity,
                    "com.sec.android.app.sbrowser.extensions.SixDetailsFragment", args);
            log("details nav: opening SixDetailsFragment in a sub ExtensionsActivity ("
                    + id + ")");
            return true;
        } catch (Throwable t) {
            log("details nav: activity navigation failed, stock transaction: " + t);
            return false;
        }
    }

    /**
     * Whether the parent Add-ons screen's AppBarLayout was EXPANDED the last time its
     * offset changed — recorded continuously while the list screen is shown, consulted at
     * tap time by {@link #restoreParentState}.
     *
     * The bar's layout height is always 0.39 x window ({@code resetAppBarHeight}), so
     * {@code getHeight()} cannot distinguish the expanded and collapsed states; only the
     * scroll offset can, and this build exposes no getter for it. The listener is attached
     * from {@link SbxDetailsAnim#pruneFloatingButtons} (every Add-ons onResume) and fires
     * for the initial collapse too. Null = no observation yet: Samsung's own
     * onViewCreated collapses the bar on show, so null means collapsed.
     */
    public static volatile Boolean sParentBarExpanded = null;

    /** Records the parent bar's offset state; attached by SbxDetailsAnim. */
    public static void recordParentBarOffset(int offset, int totalScrollRange) {
        sParentBarExpanded = totalScrollRange > 0 && offset > -totalScrollRange / 2;
    }

    /**
     * Undoes the parent-window mutations Samsung's in-place flow made before our injection
     * point: the hidden "Get more add-ons" pill and the collapsed AppBarLayout.
     *
     * <p>The pill is reached through the public {@code getMoreAddOnsButton} getter
     * (verified present on 31.0.0.79); re-showing it runs the same {@code setVisibility(0)}
     * Samsung's own {@code showFloatingButton} does — the pill is always visible on the
     * Add-ons list ({@code updateSixPreferences} shows it), so the unconditional restore
     * matches the pre-tap state.
     *
     * <p>The bar is restored only when it was EXPANDED pre-tap, per the offset state
     * {@link #sParentBarExpanded} recorded by the listener attached in
     * {@code SbxDetailsAnim.pruneFloatingButtons}. Devices where the Add-ons screen sits
     * collapsed (Samsung's own onViewCreated collapses it on show) must not be re-expanded:
     * an unconditional setExpanded(true) there visibly jumps the parent DOWN at tap time
     * and returns to a big-title header the user never left (observed on device).
     *
     * <p>Only called after every navigation-failure check has passed, so the stock
     * fall-through path (navigate returning false) is untouched: there Samsung's own
     * transaction takes over and WANTS the pill hidden and the bar collapsed.
     */
    private static void restoreParentState(Object manager, Object activity) {
        try {
            java.lang.reflect.Method button = manager.getClass()
                    .getMethod("getMoreAddOnsButton");
            Object pill = button.invoke(manager);
            if (pill instanceof android.view.View) {
                ((android.view.View) pill).setVisibility(android.view.View.VISIBLE);
            }
        } catch (Throwable t) {
            log("details nav: pill restore skipped: " + t);
        }
        Boolean wasExpanded = sParentBarExpanded;
        if (wasExpanded != null && wasExpanded) {
            try {
                java.lang.reflect.Method bar = activity.getClass().getMethod("getAppBarLayout");
                Object appBar = bar.invoke(activity);
                if (appBar != null) {
                    appBar.getClass()
                            .getMethod("setExpanded", boolean.class, boolean.class)
                            .invoke(appBar, true, false);
                }
            } catch (Throwable t) {
                log("details nav: app bar restore skipped: " + t);
            }
        }
    }

    /** A named instance field by reflection; null when absent. */
    private static Object field(Object owner, String name) {
        try {
            java.lang.reflect.Field f = owner.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(owner);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void log(String msg) {
        android.util.Log.i("app.mcpengu.sbx.US", msg);
    }
}
