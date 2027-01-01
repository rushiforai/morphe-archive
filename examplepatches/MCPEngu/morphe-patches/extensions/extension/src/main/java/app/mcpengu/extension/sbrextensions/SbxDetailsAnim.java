package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

/**
 * List-chrome helpers for the Add-ons screens.
 *
 * <h2>Navigation moved to the Ad-blockers flow (SbxDetailsNav)</h2>
 * The extension details screen now opens in a sub {@code ExtensionsActivity} through
 * {@code ExtensionsActivity.startFragment} — the same call Samsung's Ad-blockers row uses
 * (see {@link SbxDetailsNav}). Everything the old hand-written transition here supported is
 * gone: the SESL animator-id wiring ({@code apply}), the pill ride-out/ride-in
 * ({@code hideFloatingButton}/{@code rideInOnPop}), the re-show park guard and the
 * details-pane background/draw-order fixes. The sub activity carries its own window, so
 * the pill rides the stock activity transition at full colour and the list refreshes
 * behind the sliding window instead of visibly rebuilding on a pop.
 *
 * <p>What remains here is the list-side chrome Samsung still leaks:
 *
 * <ul>
 * <li>{@link #runAfterSlide} — defers content-changing work (filler height) until the
 *     details screen has settled, so it cannot fire mid-transition;</li>
 * <li>{@link #pruneFloatingButtons} — prunes the duplicate pill copies Samsung leaks on
 *     every list rebuild (see {@link #prunePills}) and clears the toolbar's stuck pressed
 *     highlight after the pop.</li>
 * </ul>
 */
public final class SbxDetailsAnim {
    private SbxDetailsAnim() { }

    /**
     * Runs {@code r} on the main thread once the transition has finished.
     *
     * The push is Samsung's own window/activity transition now; the fixed delay simply
     * keeps adapter content changes (filler height, notifyChanged) out of the first
     * frames of any transition. This is a plain fixed delay, not a captured deadline: the
     * navigation and this call are part of the same click-handling frame.
     */
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile java.lang.reflect.Method sTotalScrollRangeMethod;

    public static void runAfterSlide(Runnable r) {
        MAIN_HANDLER.removeCallbacks(r);
        MAIN_HANDLER.postDelayed(r, SLIDE_MS + 16);
    }

    /** The transition's duration; see {@link #runAfterSlide}. */
    private static final long SLIDE_MS = 450;

    /**
     * Clears the stuck grey circular pressed highlight on the toolbar's {@code <}
     * navigation button when returning from the details screen.
     *
     * A tap leaves the {@code ImageButton} in {@code pressed} state; SESL's
     * {@code selectableItemBackground} ripple keeps drawing that state until the next
     * drawable state jump, so the grey circle (#E9E9EC) stays visible for the whole
     * transition and a frame or two after. Clearing pressed/focused and forcing the
     * drawables to their current state makes it match the clean {@code <} in the stock
     * Browser settings transition. Done on the decor view's whole tree so the
     * R8-renamed toolbar/nav-button ids do not matter.
     */
    private static void clearNavigationHighlight(Activity host) {
        try {
            clearPressed(host.getWindow().getDecorView(), 0);
        } catch (Throwable t) {
            log("details nav: navigation highlight clear failed: " + t);
        }
    }

    private static void clearPressed(View view, int depth) {
        if (view == null || depth > 14) return;
        try {
            // Only image buttons carry SESL's circular pressed highlight. Narrowing the
            // walk this way avoids clearing focus from a text field in the tree.
            boolean imageButton = view.getClass().getName().endsWith("ImageButton")
                    || view.getClass().getName().endsWith("AppCompatImageButton");
            if (imageButton && (view.isPressed() || view.isFocused())) {
                view.setPressed(false);
                view.clearFocus();
                view.jumpDrawablesToCurrentState();
            }
        } catch (Throwable ignored) {
            // A view can reject a state change; never let that abort the walk.
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            clearPressed(group.getChildAt(i), depth + 1);
        }
    }

    /**
     * Called at the start of {@code ExtensionsFragment.onResume}, i.e. frame 0 of the
     * pop. Prunes the duplicate pill copies Samsung inflates on every list rebuild and
     * clears the toolbar's stuck pressed highlight. Also (re)attaches the app-bar offset
     * recorder so {@link SbxDetailsNav#restoreParentState} knows at tap time whether the
     * parent bar was expanded pre-tap.
     *
     * The pill itself is left to Samsung: in the sub-activity flow the list window slides
     * away and its pill goes with it — no show/hide orchestration of ours is involved.
     */
    public static void pruneFloatingButtons(Object fragment) {
        try {
            Object activity = fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (!(activity instanceof Activity)) return;
            prunePills((Activity) activity);
            clearNavigationHighlight((Activity) activity);
            attachOffsetRecorder((Activity) activity);
        } catch (Throwable t) {
            log("details nav: floating button prune failed: " + t);
        }
    }

    /**
     * Attaches the parent bar's offset recorder (idempotent: keyed tag on the bar).
     * The offset listener is what {@code SbxDetailsNav.restoreParentState} consults —
     * {@code getHeight()} cannot distinguish expanded/collapsed (the height is constant),
     * only the scroll offset can, and this build exposes no getter for it.
     */
    private static void attachOffsetRecorder(Activity host) {
        try {
            Object appBar = host.getClass().getMethod("getAppBarLayout").invoke(host);
            if (!(appBar instanceof ViewGroup)) return;
            ViewGroup bar = (ViewGroup) appBar;
            if (bar.getTag(OFFSET_RECORDER_TAG) != null) return; // already attached
            // R8 RENAMED the listener interface on this build (ExtensionsActivity
            // implements the renamed `p171n6.e`, not AppBarLayout$OnOffsetChangedListener),
            // so resolve it the way SbxDetailsRows resolves the preference listeners: from
            // the parameter type of the registration method. The Proxy must be typed by
            // that exact interface for the invoke to accept it.
            java.lang.reflect.Method addListener = null;
            for (Class<?> c = bar.getClass(); c != null && addListener == null;
                    c = c.getSuperclass()) {
                for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                    if (m.getName().equals("addOnOffsetChangedListener")
                            && m.getParameterCount() == 1
                            && m.getParameterTypes()[0].isInterface()) {
                        addListener = m;
                        break;
                    }
                }
            }
            if (addListener == null) {
                log("details nav: no addOnOffsetChangedListener on the bar");
                return;
            }
            Class<?> listener = addListener.getParameterTypes()[0];
            Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                    listener.getClassLoader(), new Class<?>[]{listener},
                    (p, m, a) -> {
                        if (m.getDeclaringClass() == Object.class) {
                            String name = m.getName();
                            if (name.equals("equals")) return p == a[0];
                            if (name.equals("hashCode")) return System.identityHashCode(p);
                            if (name.equals("toString")) return "sbx_offset_recorder";
                            return null;
                        }
                        if (a != null && a.length == 2 && a[1] instanceof Integer) {
                            SbxDetailsNav.recordParentBarOffset(
                                    (Integer) a[1], totalScrollRange(bar));
                        }
                        return null;
                    });
            bar.setTag(OFFSET_RECORDER_TAG, Boolean.TRUE);
            addListener.setAccessible(true);
            addListener.invoke(bar, proxy);
        } catch (Throwable t) {
            log("details nav: offset recorder not attached: " + t);
        }
    }

    /** AppBarLayout.getTotalScrollRange() by reflection; 0 when unavailable. */
    private static int totalScrollRange(ViewGroup bar) {
        try {
            java.lang.reflect.Method m = sTotalScrollRangeMethod;
            if (m == null) {
                m = bar.getClass().getMethod("getTotalScrollRange");
                sTotalScrollRangeMethod = m;
            }
            Object range = m.invoke(bar);
            return range instanceof Integer ? (Integer) range : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** Keyed-tag id for the bar's one offset recorder (see SbxDetailsRows' tag note). */
    private static final int OFFSET_RECORDER_TAG = 0x7f0b7e02;

    /**
     * The "Get more add-ons" pills in the activity's view tree, newest first, with every
     * copy older than the newest removed.
     *
     * {@code SixPreferencesManager.onViewCreated} inflates the pill into the activity's
     * content view and never removes it, so each rebuild of the list view (every
     * recreation) leaves the previous copy behind. {@code findViewById} only ever returns
     * the first, which is the stale one — that is why hiding the pill found that way left
     * the live one on screen.
     */
    private static java.util.List<View> prunePills(Activity host) {
        java.util.List<View> out = new java.util.ArrayList<>();
        int id = host.getResources().getIdentifier(
                "six_get_more_addons", "id", host.getPackageName());
        if (id == 0) return out;
        collect(host.getWindow().getDecorView(), id, out);
        // Views are appended as they are added, so the last one is the live pill.
        if (out.size() > 1) {
            log("details nav: " + (out.size() - 1) + " stale pill(s) removed");
        }
        ViewGroup content = host.findViewById(android.R.id.content);
        while (out.size() > 1) {
            View stale = out.remove(0);
            View added = directChildOf(content, stale);
            try {
                if (added != null && added.getParent() instanceof ViewGroup) {
                    ((ViewGroup) added.getParent()).removeView(added);
                    continue;
                }
            } catch (Throwable ignored) {
                // Fall through: hiding the stale copy is enough.
            }
            stale.setVisibility(View.GONE);
        }
        return out;
    }

    /** The child of {@code content} that contains {@code view}. */
    private static View directChildOf(ViewGroup content, View view) {
        View current = view;
        while (current != null) {
            ViewParent parent = current.getParent();
            if (parent == content) return current;
            if (!(parent instanceof View)) return null;
            current = (View) parent;
        }
        return null;
    }

    private static void collect(View view, int id, java.util.List<View> out) {
        if (view.getId() == id) out.add(view);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            collect(group.getChildAt(i), id, out);
        }
    }

    private static void log(String msg) {
        android.util.Log.i("app.mcpengu.sbx.US", msg);
    }
}
