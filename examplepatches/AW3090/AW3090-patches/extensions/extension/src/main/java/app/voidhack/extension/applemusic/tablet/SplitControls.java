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
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;

public final class SplitControls extends FrameLayout {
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
    private static final String TRACK_ROW_TAG = "voidhack_track_row";
    private final ViewTreeObserver.OnGlobalLayoutListener alignEnds = () -> post(this::alignEnds);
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

    private static long queueOpenedAt;

    /** Tablet: the player opens with the queue tab already showing. */
    static void showQueue(View page) {
        if (page == null || page.getResources().getConfiguration().smallestScreenWidthDp < 600) return;
        page.post(() -> {
            if (!isInstalled(page)) return;
            View queue = namedView(page, "player_queue");
            long now = android.os.SystemClock.uptimeMillis();
            // Several pages hear the same expansion; a second click would close the tab again.
            if (queue == null || queue.isSelected() || !queue.isShown() || now - queueOpenedAt < 800) return;
            queueOpenedAt = now;
            queue.performClick();
        });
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

    private static View findProgress(View view) {
        if (view instanceof android.widget.ProgressBar) return view;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findProgress(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Tablet split view: the title row and the bottom buttons end where the seek bar ends. The
     * lyrics and queue pages keep these controls in the left column, the song page spans both.
     */
    private void alignEnds() {
        if (!isAttachedToWindow() || !(getParent() instanceof View page)) return;
        if (page.getResources().getConfiguration().smallestScreenWidthDp < 600) return;
        View seek = namedView(this, "seek_bar_controls");
        if (seek == null || !seek.isShown() || seek.getWidth() == 0) return;
        View bar = findProgress(seek);
        View edge = bar != null && bar.getWidth() > 0 ? bar : seek;
        int[] at = new int[2];
        edge.getLocationInWindow(at);
        int left = at[0] + edge.getPaddingLeft();
        int right = at[0] + edge.getWidth() - edge.getPaddingRight();
        alignTitleRow(page, left, right);
        alignButtons(page, left, right);
    }

    private void alignTitleRow(View page, int left, int right) {
        View header = namedView(page, "current_player_item");
        if (!(header instanceof ViewGroup headerGroup) || header.getWidth() == 0) return;
        View row = header.findViewWithTag(TRACK_ROW_TAG);
        if (row == null || !(row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams params)) return;
        if (row.isLayoutRequested()) return;
        // Measured from what is drawn, so margins inside the title and buttons are included.
        int[] content = {Integer.MAX_VALUE, Integer.MIN_VALUE};
        contentEnds(row, content);
        if (content[0] >= content[1]) return;
        int start = content[0] - left;
        int end = right - content[1];
        if (Math.abs(start) <= 1 && Math.abs(end) <= 1) return;
        // The row may reach into the header padding, so the padding must not clip it.
        headerGroup.setClipToPadding(false);
        params.leftMargin -= start;
        params.rightMargin -= end;
        row.setLayoutParams(params);
    }

    private static void contentEnds(View view, int[] ends) {
        if (view.getVisibility() != VISIBLE || view.getWidth() == 0) return;
        if (view instanceof ViewGroup group && group.getChildCount() > 0) {
            for (int i = 0; i < group.getChildCount(); i++) contentEnds(group.getChildAt(i), ends);
            return;
        }
        int[] at = new int[2];
        view.getLocationInWindow(at);
        ends[0] = Math.min(ends[0], at[0] + view.getPaddingLeft());
        ends[1] = Math.max(ends[1], at[0] + view.getWidth() - view.getPaddingRight());
    }

    /** Spreads the five bottom buttons so the outer one touches the seek bar ends. */
    private void alignButtons(View page, int left, int right) {
        View first = namedView(page, "translations_button");
        View last = namedView(page, "vocal_ctrl");
        if (last == null || last.getVisibility() != VISIBLE || last.getWidth() == 0) {
            last = namedView(page, "voidhack_sing_slot");
        }
        boolean fromLast = last != null && last.getVisibility() == VISIBLE && last.getWidth() > 0;
        View outer = fromLast ? last : first;
        if (outer == null || outer.getWidth() == 0) return;
        int[] at = new int[2];
        outer.getLocationInWindow(at);
        float x = at[0] - outer.getTranslationX();
        float shift = fromLast
                ? right - (x + outer.getWidth() - outer.getPaddingRight())
                : x + outer.getPaddingLeft() - left;
        // A large gap means this is not the layout these buttons were placed for.
        if (Math.abs(shift) > outer.getWidth() * 2) return;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        float out = rtl ? -shift : shift;
        translate(first, -out);
        translate(namedView(this, "player_lyrics"), -out / 2);
        translate(namedView(this, "player_queue"), out / 2);
        translate(namedView(page, "vocal_ctrl"), out);
        translate(namedView(page, "voidhack_sing_slot"), out);
    }

    private static void translate(View view, float x) {
        if (view != null && view.getTranslationX() != x) view.setTranslationX(x);
    }

    private static void clearQueueBottomPadding(View view) {
        if (view != null && view.getPaddingBottom() != 0) {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), 0);
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnGlobalLayoutListener(alignEnds);
        post(this::alignEnds);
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
        getViewTreeObserver().removeOnGlobalLayoutListener(alignEnds);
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
