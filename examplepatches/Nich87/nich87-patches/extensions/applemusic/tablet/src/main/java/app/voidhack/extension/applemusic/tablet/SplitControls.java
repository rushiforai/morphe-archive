package app.voidhack.extension.applemusic.tablet;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;

import app.voidhack.extension.applemusic.shared.PlayerUiBridge;

public final class SplitControls extends FrameLayout implements PlayerUiBridge.SplitControlsColumn {
    private static final long AUTO_HIDE_DELAY_MS = 3500L;
    private static final long TOUCH_REVEAL_HIDE_MS = 4000L;

    private View lyrics;
    private View queue;
    private View lyricsList;
    private View queueList;
    private boolean spansBothColumns;
    private boolean keepPillVisible;
    private boolean autoHideScheduled;
    private boolean hidSystemNav;
    private float lyricsDownY;
    private int touchSlop;
    private final View.OnLayoutChangeListener clearQueuePadding =
            (v, l, t, r, b, ol, ot, or, ob) -> clearQueueBottomPadding(queueList);
    private final Runnable autoHideSplitPill = () -> {
        autoHideScheduled = false;
        if (keepPillVisible || isTouchExplorationEnabled()) return;
        if (getParent() instanceof View page) {
            fadeSplitPill(page, false);
        }
    };
    private final View.OnTouchListener lyricsRevealTouch = (v, event) -> {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> lyricsDownY = event.getY();
            case MotionEvent.ACTION_MOVE -> {
                if (event.getY() - lyricsDownY > touchSlop && getParent() instanceof View page) {
                    revealSplitPill(page, TOUCH_REVEAL_HIDE_MS);
                }
            }
            default -> {}
        }
        return false;
    };

    public SplitControls(Context context, AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        lyrics = namedView(this, "player_lyrics");
        queue = namedView(this, "player_queue");
        spansBothColumns = namedView(this, "artwork_guideline_end") != null;
    }

    private static View namedView(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static SplitControls findControls(View page) {
        if (page == null) return null;
        View view = namedView(page, "controls");
        return view instanceof SplitControls controls ? controls : null;
    }

    public static boolean isInstalled(View page) {
        return findControls(page) != null;
    }

    /** Returns the active-line top inset fraction for timed lyrics. */
    @SuppressWarnings("unused")
    public static float lyricsTopInsetFraction(View page) {
        if (!isInstalled(page)) return SplitControlsPolicy.NATIVE_TOP_INSET;
        Configuration config = page.getResources().getConfiguration();
        Activity activity = findActivity(page.getContext());
        if (activity != null && activity.isInMultiWindowMode()) {
            // The window's smallestScreenWidthDp can describe a phone even on a large tablet.
            Rect display = activity.getWindowManager().getMaximumWindowMetrics().getBounds();
            float density = page.getResources().getDisplayMetrics().density;
            return SplitControlsPolicy.lyricsTopInsetFraction(true,
                    Math.round(Math.min(display.width(), display.height()) / density),
                    Math.round(Math.max(display.width(), display.height()) / density));
        }
        return SplitControlsPolicy.lyricsTopInsetFraction(
                true, config.smallestScreenWidthDp, config.screenWidthDp);
    }

    /**
     * Routes AbstractC3902e's playback controls fade to the split-view lyrics source pill while
     * preserving Apple Music's lyrics immersive system-navigation-bar auto-hide.
     * Returns true when native controls hiding should be suppressed so left-column controls stay visible.
     */
    @SuppressWarnings("unused")
    public static boolean handleFade(View page, int visibility, boolean canHideSystemNav) {
        SplitControls controls = findControls(page);
        if (controls == null) return false;
        // Embedded landscape phone preview sets SplitControls to GONE; never alter chrome or system bars.
        if (controls.getVisibility() == GONE) return true;
        if (visibility == VISIBLE) {
            controls.setSystemNavHidden(false);
            controls.revealSplitPill(page, AUTO_HIDE_DELAY_MS);
            return false;
        }
        if (controls.isTouchExplorationEnabled()) {
            return true;
        }
        if (canHideSystemNav) {
            controls.setSystemNavHidden(true);
        }
        if (controls.keepPillVisible) {
            return true;
        }
        controls.cancelAutoHide();
        fadeSplitPill(page, false);
        return true;
    }

    @SuppressWarnings("deprecation")
    private void setSystemNavHidden(boolean hide) {
        View decor = findDecorView(this);
        if (decor == null) {
            if (!hide) hidSystemNav = false;
            return;
        }
        int current = decor.getSystemUiVisibility();
        int updated = SplitControlsPolicy.applySystemNavHidden(current, hide);
        if (updated != current) {
            decor.setSystemUiVisibility(updated);
        }
        hidSystemNav = hide;
    }

    private static Activity findActivity(Context ctx) {
        while (ctx instanceof ContextWrapper wrapper) {
            if (ctx instanceof Activity activity) return activity;
            ctx = wrapper.getBaseContext();
        }
        return null;
    }

    private static View findDecorView(View view) {
        if (view == null) return null;
        Activity activity = findActivity(view.getContext());
        if (activity != null) {
            Window window = activity.getWindow();
            return window == null ? null : window.getDecorView();
        }
        View root = view.getRootView();
        return root != null && root.isAttachedToWindow() ? root : null;
    }

    /**
     * Synchronizes split-view source pill auto-hide policy with LrclibController.
     * Keeps the footer visible for missing/instrumental/loading lyrics and arms auto-hide once loaded.
     */
    public static void syncSplitPill(View page, boolean enabled, boolean alwaysVisible) {
        SplitControls controls = findControls(page);
        View footer = namedView(page, "voidhack_split_lyrics_footer");
        if (footer == null) return;
        if (!enabled) {
            if (controls != null) {
                controls.keepPillVisible = false;
                controls.cancelAutoHide();
            }
            footer.animate().cancel();
            footer.setVisibility(GONE);
            return;
        }
        if (footer.getVisibility() == GONE) {
            footer.setVisibility(VISIBLE);
            footer.setAlpha(1f);
        }
        if (controls == null) return;
        boolean wasAlwaysVisible = controls.keepPillVisible;
        controls.keepPillVisible = alwaysVisible;
        if (alwaysVisible) {
            controls.cancelAutoHide();
            footer.animate().cancel();
            if (footer.getVisibility() != VISIBLE) {
                footer.setVisibility(VISIBLE);
            }
            footer.setAlpha(1f);
            return;
        }
        if (wasAlwaysVisible) {
            controls.scheduleAutoHide(AUTO_HIDE_DELAY_MS);
        } else if (footer.getVisibility() == VISIBLE && !controls.autoHideScheduled) {
            controls.scheduleAutoHide(AUTO_HIDE_DELAY_MS);
        }
    }

    public static void fadeSplitPill(View page, boolean show) {
        if (page == null) return;
        View footer = namedView(page, "voidhack_split_lyrics_footer");
        if (footer == null || footer.getVisibility() == GONE) return;
        footer.animate().cancel();
        if (show) {
            if (footer.getVisibility() != VISIBLE) {
                footer.setAlpha(0f);
                footer.setVisibility(VISIBLE);
            }
            footer.animate().alpha(1f).setDuration(200L).withEndAction(null).start();
        } else {
            if (footer.getVisibility() != VISIBLE && footer.getAlpha() <= 0.01f) return;
            footer.animate().alpha(0f).setDuration(300L)
                    .withEndAction(() -> footer.setVisibility(INVISIBLE)).start();
        }
    }

    private void revealSplitPill(View page, long hideDelayMs) {
        if (page == null) return;
        View footer = namedView(page, "voidhack_split_lyrics_footer");
        if (footer == null || footer.getVisibility() == GONE) return;
        fadeSplitPill(page, true);
        if (keepPillVisible || isTouchExplorationEnabled()) {
            cancelAutoHide();
        } else {
            scheduleAutoHide(hideDelayMs);
        }
    }

    private void scheduleAutoHide(long delayMs) {
        if (keepPillVisible || isTouchExplorationEnabled()) {
            cancelAutoHide();
            return;
        }
        removeCallbacks(autoHideSplitPill);
        autoHideScheduled = true;
        postDelayed(autoHideSplitPill, delayMs);
    }

    private void cancelAutoHide() {
        removeCallbacks(autoHideSplitPill);
        autoHideScheduled = false;
    }

    private boolean isTouchExplorationEnabled() {
        AccessibilityManager am = (AccessibilityManager)
                getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        return am != null && am.isTouchExplorationEnabled();
    }

    private static void clearQueueBottomPadding(View view) {
        if (view != null && view.getPaddingBottom() != 0) {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), 0);
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (getParent() instanceof View page) {
            View list = namedView(page, "lyrics_main_content");
            if (list != null) {
                lyricsList = list;
                list.setOnTouchListener(lyricsRevealTouch);
            }
            // Portrait queue pads queue_main_content by controls.getHeight() so items clear bottom
            // controls; in split view controls are in the left column, and keeping that bottom
            // padding with clipToPadding=false + requiresFadingEdge places a horizontal fade band
            // across the middle of the queue list at controls.getTop().
            View queueContent = namedView(page, "queue_main_content");
            if (queueContent != null) {
                queueList = queueContent;
                clearQueueBottomPadding(queueContent);
                addOnLayoutChangeListener(clearQueuePadding);
                queueContent.addOnLayoutChangeListener(clearQueuePadding);
            }
            View footer = namedView(page, "voidhack_split_lyrics_footer");
            if (footer != null && footer.getVisibility() == VISIBLE && !keepPillVisible) {
                scheduleAutoHide(AUTO_HIDE_DELAY_MS);
            }
        }
    }

    @Override protected void onDetachedFromWindow() {
        cancelAutoHide();
        if (hidSystemNav) {
            setSystemNavHidden(false);
        }
        removeOnLayoutChangeListener(clearQueuePadding);
        if (lyricsList != null) {
            lyricsList.setOnTouchListener(null);
            lyricsList = null;
        }
        if (queueList != null) {
            queueList.removeOnLayoutChangeListener(clearQueuePadding);
            queueList = null;
        }
        super.onDetachedFromWindow();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (spansBothColumns) {
                boolean panel = getLayoutDirection() == LAYOUT_DIRECTION_RTL
                        ? event.getX() < getWidth() / 2f : event.getX() >= getWidth() / 2f;
                if (panel && !hits(lyrics, event) && !hits(queue, event)) return false;
            }
            if (getParent() instanceof View page) {
                View footer = namedView(page, "voidhack_split_lyrics_footer");
                if (footer != null && (footer.getVisibility() == INVISIBLE || footer.getAlpha() < 0.99f)) {
                    revealSplitPill(page, TOUCH_REVEAL_HIDE_MS);
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }

    private boolean hits(View button, MotionEvent event) {
        if (button == null || !button.isShown()) return false;
        android.graphics.Rect bounds = new android.graphics.Rect();
        button.getDrawingRect(bounds);
        offsetDescendantRectToMyCoords(button, bounds);
        return bounds.contains((int) event.getX(), (int) event.getY());
    }
}
