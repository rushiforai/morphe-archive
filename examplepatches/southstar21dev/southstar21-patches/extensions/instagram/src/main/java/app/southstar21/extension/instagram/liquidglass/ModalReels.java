package app.southstar21.extension.instagram.liquidglass;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.Health;

/**
 * A reel opened from a chat shows in another activity than the bar's (Instagram's modal one),
 * where none of the Reels glass ran: the reel stopped above its reply bar, over a black band,
 * and the comments opened over black around the small reel, with no glass. Here each modal
 * activity gets the same {@link ReelsBlur} a reel opened from a post gets in the main one (full
 * screen under its reply bar, the frost behind the field, the small reel's blurred backdrop
 * above the comments) and the sheets' glass ({@link ShareSheetGlass}).
 * <p>
 * The modal activity ends its content above the navigation bar, like the main one does while
 * the bar is hidden: while the reel runs on under the reply bar, that gap is taken, and put back
 * as the reel goes (see {@link LiquidGlassController#enforceReelBehindNavigation}, the same for
 * the main activity).
 */
final class ModalReels implements ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnGlobalLayoutListener {
    private static final Health.Feature MODAL_REELS = Health.feature("Liquid Glass", "Reels opened from a chat");

    private static boolean hooked;
    private static final WeakHashMap<Activity, ModalReels> watched = new WeakHashMap<>();

    private final Activity activity;
    private final View decor;
    private ReelsBlur reels;
    private boolean failed;

    /** The gap taken from under the reel, or -1, and the view (its margin, or its padding) it was taken from. */
    private int takenGap = -1;
    private WeakReference<View> gapView;
    private boolean gapWasPadding;
    private final int[] location = new int[2];

    private ModalReels(Activity activity) {
        this.activity = activity;
        this.decor = activity.getWindow().getDecorView();
    }

    /** Called with the main activity: registers once for the modal activities as they come up. */
    static void watch(Activity main) {
        if (hooked) return;
        hooked = true;
        main.getApplication().registerActivityLifecycleCallbacks(new Hosts());
    }

    /** Instagram's modal activities (a chat, and a reel opened from it). */
    private static boolean modal(Activity activity) {
        String name = activity.getClass().getName();
        return name.startsWith("com.instagram.") && name.endsWith("ModalActivity");
    }

    private static boolean on() {
        if (!LiquidGlassNavBarPatch.barActive()) return false;
        if (LiquidGlassNavBarPatch.solidChosen()) {
            return LiquidGlassNavBarPatch.extendContentBehindBar() && LiquidGlassNavBarPatch.SOLID_REELS.get();
        }
        return LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.REELS_BLUR)
                && LiquidGlassNavBarPatch.BLUR_VIDEOS.get() && ReelsBlur.frostSupported();
    }

    @Override
    public boolean onPreDraw() {
        if (failed) return true;
        boolean relaid = false;
        try {
            if (activity.isFinishing() || activity.isDestroyed()) {
                end();
                return true;
            }
            if (reels == null) {
                if (!on()) return true;
                ReelsBlur r = new ReelsBlur(decor, activity.getResources().getDisplayMetrics().density);
                if (!r.usable()) {
                    failed = true;
                    return true;
                }
                reels = r;
            }
            // Only a Reels viewer Instagram reported in this window counts: a chat costs nothing.
            boolean opened = on() && reels.shownViewer() != null;
            relaid = reels.onPreDraw(opened, true, LiquidGlassNavBarPatch.solidChosen(), -1);
            if (enforceGap(opened && reels.behindNavigation())) relaid = true;
        } catch (Throwable t) {
            failed = true;
            end();
            Health.report(MODAL_REELS, t);
        }
        // A changed layout is drawn next frame, with the reel and its reply bar in their new places.
        return !relaid;
    }

    /**
     * Takes the gap above the navigation bar while the reel goes on under its reply bar, and
     * puts it back after. The gap is a bottom margin, or a parent's bottom padding, of the reel
     * viewer or one of the views a few levels above it, whichever has the gap's size.
     *
     * @return whether it changed the layout
     */
    private boolean enforceGap(boolean want) {
        View taken = gapView != null ? gapView.get() : null;
        if (!want) {
            if (takenGap < 0) return false;
            // Only over the 0 set here: a value Instagram has set since is its own.
            if (taken != null && gapOf(taken, gapWasPadding) == 0) setGap(taken, gapWasPadding, takenGap);
            takenGap = -1;
            gapView = null;
            return true;
        }
        if (takenGap >= 0) {
            // Instagram may put it back on its own (a sheet opening or closing): take it again.
            if (taken != null && gapOf(taken, gapWasPadding) == takenGap) {
                setGap(taken, gapWasPadding, 0);
                return true;
            }
            return false;
        }
        View view = reels.shownViewer();
        if (view == null) return false;
        view.getLocationInWindow(location);
        int gap = decor.getHeight() - (location[1] + view.getHeight());
        if (gap <= 0) return false;
        for (int depth = 0; depth < 8 && view != null; depth++) {
            View parent = view.getParent() instanceof View ? (View) view.getParent() : null;
            if (gapOf(view, false) == gap) {
                take(view, false, gap);
                return true;
            }
            if (parent != null && gapOf(parent, true) == gap) {
                take(parent, true, gap);
                return true;
            }
            view = parent;
        }
        return false;
    }

    private void take(View view, boolean padding, int gap) {
        takenGap = gap;
        gapWasPadding = padding;
        gapView = new WeakReference<>(view);
        setGap(view, padding, 0);
    }

    /**
     * Right after a layout, before anything draws: if Instagram put the gap back (the comments
     * opening or closing), it's taken again in the same pass, or the reel jumped for a frame.
     */
    @Override
    public void onGlobalLayout() {
        if (takenGap <= 0) return;
        View view = gapView != null ? gapView.get() : null;
        if (view == null || !view.isAttachedToWindow() || gapOf(view, gapWasPadding) != takenGap) return;
        try {
            setGap(view, gapWasPadding, 0);
            int left = view.getLeft(), top = view.getTop(), right = view.getRight();
            int bottom = view.getBottom() + (gapWasPadding ? 0 : takenGap);
            view.measure(View.MeasureSpec.makeMeasureSpec(right - left, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(bottom - top, View.MeasureSpec.EXACTLY));
            view.layout(left, top, right, bottom);
        } catch (Throwable t) {
            Log.w(LiquidGlassNavBarPatch.TAG, "Chat reel gap not kept", t);
        }
    }

    private static int gapOf(View view, boolean padding) {
        if (padding) return view.getPaddingBottom();
        return view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) view.getLayoutParams()).bottomMargin : -1;
    }

    private static void setGap(View view, boolean padding, int value) {
        if (padding) {
            if (view.getPaddingBottom() != value) {
                view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), value);
            }
        } else if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            if (lp.bottomMargin != value) {
                lp.bottomMargin = value;
                view.setLayoutParams(lp);
            }
        }
    }

    /** Puts everything back and stops watching this activity. */
    private void end() {
        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto.isAlive()) {
            vto.removeOnPreDrawListener(this);
            vto.removeOnGlobalLayoutListener(this);
        }
        try {
            enforceGap(false);
        } catch (Throwable ignored) {
            // Going anyway.
        }
        if (reels != null) {
            reels.release();
            reels = null;
        }
        watched.remove(activity);
    }

    private static final class Hosts implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            try {
                if (!modal(activity)) return;
                // The comments and the share menu open in this activity's own sheets.
                if (LiquidGlassNavBarPatch.EFFECTS.isActive()) ShareSheetGlass.watch(activity);
                if (watched.containsKey(activity) || !on()) return;
                ModalReels m = new ModalReels(activity);
                watched.put(activity, m);
                ViewTreeObserver vto = m.decor.getViewTreeObserver();
                vto.addOnPreDrawListener(m);
                vto.addOnGlobalLayoutListener(m);
            } catch (Throwable t) {
                Log.e(LiquidGlassNavBarPatch.TAG, "Couldn't watch a chat's reels", t);
            }
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            ModalReels m = watched.get(activity);
            if (m != null) m.end();
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }
    }
}
