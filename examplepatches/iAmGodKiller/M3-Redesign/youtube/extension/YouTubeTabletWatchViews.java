package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.OverScroller;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

import app.morphe.extension.shared.Logger;

/**
 * Custom UI widgets for {@link YouTubeTabletWatchLayout}:
 * - {@link UnifiedWatchScrollHost}: unified nested-scroll container linking Video Title,
 *   the merged horizontal metadata/actions row, and the live Comments panel without bottom clipping.
 * - {@link LiveViewSlot}: zero-mutation live view proxy with automatic target layout change
 *   tracking and touch forwarding.
 * - {@link CommentPillButton} & {@link CommentBubbleIcon}: native-styled Comment pill button.
 */
final class YouTubeTabletWatchViews {

    private YouTubeTabletWatchViews() {
    }

    static final class UnifiedWatchScrollHost extends FrameLayout {

        private final LinearLayout headerContainer;
        private final FrameLayout titleSlot;
        private final HorizontalScrollView mergedRowScroll;
        private final LinearLayout mergedRowContent;
        private final View dividerLine;
        private final FrameLayout commentsBodyContainer;

        private final int touchSlop;
        private final int minFlingVel;
        private final int maxFlingVel;
        private final OverScroller scroller;
        private VelocityTracker velocityTracker;

        private int headerHeightPx = 0;
        private int headerScrollOffset = 0;
        private boolean draggingHeader = false;
        private float downX = 0f;
        private float downY = 0f;
        private float lastTouchY = 0f;
        private int lastFlingY = 0;
        private boolean flingForwardsToRv = true;

        private WeakReference<View> commentsRvRef = new WeakReference<>(null);
        private WeakReference<View> commentsComposerRef = new WeakReference<>(null);
        private int savedRvBasePadBottom = -1;
        private boolean savedRvClipToPadding = true;
        private int appliedRvExtraPadBottom = 0;

        private final ArrayList<LiveViewSlot> liveSlots = new ArrayList<>(12);

        private final Runnable flingTickRunnable = new Runnable() {
            @Override
            public void run() {
                if (!scroller.computeScrollOffset()) {
                    return;
                }
                int currY = scroller.getCurrY();
                int dy = currY - lastFlingY;
                lastFlingY = currY;
                if (dy != 0) {
                    if (flingForwardsToRv) {
                        applyCombinedVerticalDelta(dy);
                    } else {
                        headerScrollOffset = Math.max(0, Math.min(headerHeightPx, headerScrollOffset + dy));
                        applyScrollTranslations();
                    }
                }
                if (!scroller.isFinished()) {
                    postOnAnimation(this);
                }
            }
        };

        UnifiedWatchScrollHost(Context context) {
            super(context);
            setClipChildren(true);
            setClipToPadding(true);

            ViewConfiguration vc = ViewConfiguration.get(context);
            touchSlop = vc.getScaledTouchSlop();
            minFlingVel = vc.getScaledMinimumFlingVelocity();
            maxFlingVel = vc.getScaledMaximumFlingVelocity();
            scroller = new OverScroller(context);

            commentsBodyContainer = new FrameLayout(context);
            addView(commentsBodyContainer, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            headerContainer = new LinearLayout(context);
            headerContainer.setOrientation(LinearLayout.VERTICAL);

            titleSlot = new FrameLayout(context);
            headerContainer.addView(titleSlot, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            mergedRowScroll = new HorizontalScrollView(context);
            mergedRowScroll.setHorizontalScrollBarEnabled(false);
            mergedRowScroll.setOverScrollMode(OVER_SCROLL_NEVER);
            mergedRowScroll.setFillViewport(false);

            mergedRowContent = new LinearLayout(context);
            mergedRowContent.setOrientation(LinearLayout.HORIZONTAL);
            mergedRowContent.setGravity(Gravity.CENTER_VERTICAL);
            int padH = YouTubeTabletWatchLayout.dpToPx(getResources(), 10);
            int padV = YouTubeTabletWatchLayout.dpToPx(getResources(), 4);
            mergedRowContent.setPadding(padH, padV, padH, padV);
            mergedRowScroll.addView(mergedRowContent, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            headerContainer.addView(mergedRowScroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            dividerLine = new View(context);
            dividerLine.setBackgroundColor(YouTubeTabletWatchLayout.isDarkTheme(context) ? 0x22FFFFFF : 0x18000000);
            LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.max(1, YouTubeTabletWatchLayout.dpToPx(getResources(), 1))
            );
            divLp.topMargin = YouTubeTabletWatchLayout.dpToPx(getResources(), 4);
            headerContainer.addView(dividerLine, divLp);

            addView(headerContainer, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        boolean hasHeaderContent() {
            return titleSlot.getChildCount() > 0 && mergedRowContent.getChildCount() > 0;
        }

        boolean areBoundTargetsAttached() {
            for (int i = 0; i < liveSlots.size(); i++) {
                if (!liveSlots.get(i).isTargetAttached()) {
                    return false;
                }
            }
            return !liveSlots.isEmpty();
        }

        void resetScrollPosition() {
            scroller.abortAnimation();
            headerScrollOffset = 0;
            mergedRowScroll.scrollTo(0, 0);
            applyScrollTranslations();
        }

        void detachAllLiveSlotListeners() {
            for (int i = 0; i < liveSlots.size(); i++) {
                liveSlots.get(i).detachTargetListener();
            }
            restoreCommentsRvPadding();
        }

        void refreshHeaderVisuals() {
            for (int i = 0; i < liveSlots.size(); i++) {
                LiveViewSlot slot = liveSlots.get(i);
                slot.syncBoundsFromTarget();
                slot.invalidate();
            }
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get() && headerScrollOffset != 0) {
                headerScrollOffset = 0;
                applyScrollTranslations();
                requestLayout();
            }
        }

        void bindHeader(Context ctx, YouTubeTabletWatchLayout.WatchMetaItems items, Runnable onCommentClick) {
            detachAllLiveSlotListeners();
            liveSlots.clear();
            titleSlot.removeAllViews();
            mergedRowContent.removeAllViews();

            Resources res = ctx.getResources();
            int gapPx = YouTubeTabletWatchLayout.dpToPx(res, 8);
            boolean showCommentPill = YouTubeAddonSettings.TABLET_WATCH_SHOW_COMMENT_PILL.get();

            // 1. Video Title + views/date/...more row (full width, exact live height).
            View titleItem = items.titleItem;
            int titleW = Math.max(1, titleItem.getWidth());
            int titleH = Math.max(YouTubeTabletWatchLayout.dpToPx(res, 40), titleItem.getHeight());
            LiveViewSlot titleProxy = new LiveViewSlot(ctx, titleItem, 0, titleW, false, true);
            liveSlots.add(titleProxy);
            titleSlot.addView(titleProxy, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    titleH
            ));

            // 2. Channel info + Subscribe/Unsubscribe/Bell cluster(s).
            if (items.channelItem != null) {
                ArrayList<YouTubeTabletWatchLayout.ViewCluster> clusters =
                        YouTubeTabletWatchLayout.extractChannelClusters(items.channelItem, res);
                for (int i = 0; i < clusters.size(); i++) {
                    YouTubeTabletWatchLayout.ViewCluster c = clusters.get(i);
                    int cw = Math.max(1, c.cropRight - c.cropLeft);
                    int ch = Math.max(YouTubeTabletWatchLayout.dpToPx(res, 36), c.view.getHeight());
                    LiveViewSlot slot = new LiveViewSlot(ctx, c.view, c.cropLeft, c.cropRight, c.fullTargetWidth, false);
                    liveSlots.add(slot);
                    addMergedChild(slot, cw, ch, gapPx);
                }
            }

            // 3. Action pills (Like/Dislike -> optional Comment pill -> Share, Ask, Save, Download...).
            View actionSource = items.actionsScroller != null ? items.actionsScroller : items.actionsItem;
            ArrayList<View> pills = YouTubeTabletWatchLayout.extractActionPillViews(actionSource, res);
            if (pills.size() >= 2) {
                for (int i = 0; i < pills.size(); i++) {
                    View pill = pills.get(i);
                    int pw = Math.max(1, pill.getWidth());
                    int ph = Math.max(YouTubeTabletWatchLayout.dpToPx(res, 36), pill.getHeight());
                    LiveViewSlot slot = new LiveViewSlot(ctx, pill, 0, pw, true, false);
                    liveSlots.add(slot);
                    addMergedChild(slot, pw, ph, gapPx);

                    if (i == 0 && showCommentPill) {
                        addCommentPill(ctx, res, onCommentClick, gapPx);
                    }
                }
            } else if (actionSource != null) {
                if (showCommentPill) {
                    addCommentPill(ctx, res, onCommentClick, gapPx);
                }
                View fullActionStrip = actionSource;
                if (actionSource instanceof HorizontalScrollView
                        && ((ViewGroup) actionSource).getChildCount() > 0) {
                    View inner = ((ViewGroup) actionSource).getChildAt(0);
                    if (inner != null && inner.getWidth() >= actionSource.getWidth()) {
                        fullActionStrip = inner;
                    }
                } else if (pills.size() == 1 && pills.get(0).getWidth() >= actionSource.getWidth() * 0.7f) {
                    fullActionStrip = pills.get(0);
                }
                int aw = Math.max(1, fullActionStrip.getWidth());
                int ah = Math.max(YouTubeTabletWatchLayout.dpToPx(res, 36), fullActionStrip.getHeight());
                LiveViewSlot slot = new LiveViewSlot(ctx, fullActionStrip, 0, aw, true, false);
                liveSlots.add(slot);
                addMergedChild(slot, aw, ah, gapPx);
            } else if (showCommentPill) {
                addCommentPill(ctx, res, onCommentClick, gapPx);
            }

            // Show comments teaser placeholder cleanly inside commentsBodyContainer until live panel docks.
            if (commentsBodyContainer.getChildCount() == 0 && items.commentsTeaserItem != null) {
                int ctW = Math.max(1, items.commentsTeaserItem.getWidth());
                int ctH = Math.max(YouTubeTabletWatchLayout.dpToPx(res, 64), items.commentsTeaserItem.getHeight());
                LiveViewSlot teaserProxy = new LiveViewSlot(ctx, items.commentsTeaserItem, 0, ctW, false, true);
                liveSlots.add(teaserProxy);
                commentsBodyContainer.addView(teaserProxy, new LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ctH
                ));
            }

            requestLayout();
        }

        private void addCommentPill(Context ctx, Resources res, Runnable onCommentClick, int rightMargin) {
            CommentPillButton commentBtn = new CommentPillButton(ctx, onCommentClick);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    YouTubeTabletWatchLayout.dpToPx(res, 36)
            );
            btnLp.gravity = Gravity.CENTER_VERTICAL;
            btnLp.rightMargin = rightMargin;
            mergedRowContent.addView(commentBtn, btnLp);
        }

        private void addMergedChild(View child, int widthPx, int heightPx, int rightMargin) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.max(1, widthPx), Math.max(1, heightPx));
            lp.gravity = Gravity.CENTER_VERTICAL;
            lp.rightMargin = rightMargin;
            mergedRowContent.addView(child, lp);
        }

        void setCommentsBodyView(View panelRoot, View commentsRv, View composerView) {
            restoreCommentsRvPadding();
            commentsRvRef = new WeakReference<>(commentsRv);
            commentsComposerRef = new WeakReference<>(composerView);
            if (panelRoot == null) {
                return;
            }
            if (panelRoot.getParent() != commentsBodyContainer) {
                commentsBodyContainer.removeAllViews();
                if (panelRoot.getParent() instanceof ViewGroup) {
                    ((ViewGroup) panelRoot.getParent()).removeView(panelRoot);
                }
                panelRoot.setVisibility(View.VISIBLE);
                panelRoot.setAlpha(1f);
                commentsBodyContainer.addView(panelRoot, new LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));
            }
            syncCommentsRvBottomPadding();
            requestLayout();
        }

        void restoreCommentsRvPadding() {
            View rv = commentsRvRef.get();
            if (rv != null && savedRvBasePadBottom >= 0) {
                try {
                    rv.setPadding(rv.getPaddingLeft(), rv.getPaddingTop(), rv.getPaddingRight(), savedRvBasePadBottom);
                    if (rv instanceof ViewGroup) {
                        ((ViewGroup) rv).setClipToPadding(savedRvClipToPadding);
                    }
                } catch (Exception ex) {
                    Logger.printDebug(() -> "restoreCommentsRvPadding failed: " + ex.getMessage());
                }
            }
            View comp = commentsComposerRef.get();
            if (comp != null && comp.getTranslationY() != 0f) {
                comp.setTranslationY(0f);
            }
            savedRvBasePadBottom = -1;
            appliedRvExtraPadBottom = 0;
        }

        private void syncCommentsRvBottomPadding() {
            View rv = commentsRvRef.get();
            if (rv == null || headerHeightPx <= 0) {
                return;
            }
            boolean unified = YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get();
            try {
                if (savedRvBasePadBottom < 0) {
                    savedRvBasePadBottom = rv.getPaddingBottom();
                    if (rv instanceof ViewGroup) {
                        savedRvClipToPadding = ((ViewGroup) rv).getClipToPadding();
                    }
                }
                int desiredExtra = unified ? headerHeightPx : 0;
                if (desiredExtra != appliedRvExtraPadBottom) {
                    rv.setPadding(
                            rv.getPaddingLeft(),
                            rv.getPaddingTop(),
                            rv.getPaddingRight(),
                            savedRvBasePadBottom + desiredExtra
                    );
                    if (rv instanceof ViewGroup && desiredExtra > 0) {
                        ((ViewGroup) rv).setClipToPadding(false);
                    }
                    appliedRvExtraPadBottom = desiredExtra;
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "syncCommentsRvBottomPadding failed: " + ex.getMessage());
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = MeasureSpec.getSize(heightMeasureSpec);

            headerContainer.measure(
                    MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.AT_MOST)
            );
            headerHeightPx = headerContainer.getMeasuredHeight();
            boolean unified = YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get();
            if (!unified) {
                headerScrollOffset = 0;
            } else if (headerScrollOffset > headerHeightPx) {
                headerScrollOffset = headerHeightPx;
            }

            // When unified scroll is OFF, size commentsBodyContainer to the exact visible height
            // below the pinned header (zero clipping). When ON, size to full h so comments expand
            // seamlessly as the header scrolls away (and sync bottom padding/composer offset).
            int commentsHeight = unified ? Math.max(1, h) : Math.max(1, h - headerHeightPx);
            commentsBodyContainer.measure(
                    MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(commentsHeight, MeasureSpec.EXACTLY)
            );
            setMeasuredDimension(w, h);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int w = right - left;
            int h = bottom - top;
            headerHeightPx = headerContainer.getMeasuredHeight();
            headerContainer.layout(0, 0, w, headerHeightPx);
            boolean unified = YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get();
            int commentsBottom = unified ? (headerHeightPx + h) : Math.max(headerHeightPx, h);
            commentsBodyContainer.layout(0, headerHeightPx, w, commentsBottom);
            syncCommentsRvBottomPadding();
            applyScrollTranslations();
        }

        private void applyScrollTranslations() {
            boolean unified = YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get();
            int clamped = unified ? Math.max(0, Math.min(headerHeightPx, headerScrollOffset)) : 0;
            headerScrollOffset = clamped;
            headerContainer.setTranslationY(-clamped);
            commentsBodyContainer.setTranslationY(-clamped);

            // Keep visible inline composer (when not collapsed) pinned inside the visible bottom edge
            // instead of getting clipped below the host by (headerHeightPx - clamped).
            View composer = commentsComposerRef.get();
            if (composer != null && composer.isAttachedToWindow() && composer.getAlpha() > 0.05f) {
                float lift = unified ? -(headerHeightPx - clamped) : 0f;
                if (composer.getTranslationY() != lift) {
                    composer.setTranslationY(lift);
                }
            }
        }

        private void applyCombinedVerticalDelta(int dy) {
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get()) {
                View rv = commentsRvRef.get();
                if (rv != null) {
                    rv.scrollBy(0, dy);
                }
                return;
            }
            if (dy > 0) {
                int canConsume = Math.max(0, headerHeightPx - headerScrollOffset);
                int headerDelta = Math.min(dy, canConsume);
                if (headerDelta > 0) {
                    headerScrollOffset += headerDelta;
                    applyScrollTranslations();
                }
                int rem = dy - headerDelta;
                if (rem > 0) {
                    View rv = commentsRvRef.get();
                    if (rv != null) {
                        rv.scrollBy(0, rem);
                    }
                }
            } else if (dy < 0) {
                View rv = commentsRvRef.get();
                if (rv != null && rv.canScrollVertically(-1)) {
                    rv.scrollBy(0, dy);
                } else if (headerScrollOffset > 0) {
                    int headerDelta = Math.max(dy, -headerScrollOffset);
                    headerScrollOffset += headerDelta;
                    applyScrollTranslations();
                }
            }
        }

        @Override
        public boolean onStartNestedScroll(View child, View target, int nestedScrollAxes) {
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get()) {
                return false;
            }
            if ((nestedScrollAxes & View.SCROLL_AXIS_VERTICAL) != 0) {
                scroller.abortAnimation();
                return true;
            }
            return false;
        }

        @Override
        public void onNestedPreScroll(View target, int dx, int dy, int[] consumed) {
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get()) {
                return;
            }
            if (dy > 0 && headerScrollOffset < headerHeightPx) {
                int take = Math.min(dy, headerHeightPx - headerScrollOffset);
                headerScrollOffset += take;
                applyScrollTranslations();
                consumed[1] = take;
            } else if (dy < 0 && headerScrollOffset > 0 && !target.canScrollVertically(-1)) {
                int take = Math.max(dy, -headerScrollOffset);
                headerScrollOffset += take;
                applyScrollTranslations();
                consumed[1] = take;
            }
        }

        @Override
        public void onNestedScroll(View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed) {
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get()) {
                return;
            }
            if (dyUnconsumed < 0 && headerScrollOffset > 0) {
                int take = Math.max(dyUnconsumed, -headerScrollOffset);
                headerScrollOffset += take;
                applyScrollTranslations();
            } else if (dyUnconsumed > 0 && headerScrollOffset < headerHeightPx) {
                int take = Math.min(dyUnconsumed, headerHeightPx - headerScrollOffset);
                headerScrollOffset += take;
                applyScrollTranslations();
            }
        }

        @Override
        public boolean onNestedPreFling(View target, float velocityX, float velocityY) {
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get()) {
                return false;
            }
            if (velocityY > minFlingVel && headerScrollOffset < headerHeightPx) {
                startHeaderFling((int) velocityY, false);
                return false;
            }
            if (velocityY < -minFlingVel && headerScrollOffset > 0 && !target.canScrollVertically(-1)) {
                startHeaderFling((int) velocityY, false);
                return true;
            }
            return false;
        }

        private void startHeaderFling(int velocityY, boolean forwardToRv) {
            scroller.abortAnimation();
            flingForwardsToRv = forwardToRv;
            lastFlingY = headerScrollOffset;
            scroller.fling(0, headerScrollOffset, 0, velocityY, 0, 0, 0, Math.max(0, headerHeightPx));
            postOnAnimation(flingTickRunnable);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (!YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get()) {
                return false;
            }
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    scroller.abortAnimation();
                    downX = ev.getX();
                    downY = ev.getY();
                    lastTouchY = downY;
                    draggingHeader = false;
                    if (velocityTracker != null) {
                        velocityTracker.recycle();
                    }
                    velocityTracker = VelocityTracker.obtain();
                    velocityTracker.addMovement(ev);
                    return false;

                case MotionEvent.ACTION_MOVE:
                    if (velocityTracker != null) {
                        velocityTracker.addMovement(ev);
                    }
                    float visibleHeaderBottom = headerHeightPx - headerScrollOffset;
                    if (downY <= visibleHeaderBottom) {
                        float dx = Math.abs(ev.getX() - downX);
                        float dy = Math.abs(ev.getY() - downY);
                        if (dy > touchSlop && dy > dx * 1.15f) {
                            draggingHeader = true;
                            lastTouchY = ev.getY();
                            return true;
                        }
                    }
                    return false;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    draggingHeader = false;
                    if (velocityTracker != null) {
                        velocityTracker.recycle();
                        velocityTracker = null;
                    }
                    return false;
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!draggingHeader) {
                return super.onTouchEvent(ev);
            }
            if (velocityTracker != null) {
                velocityTracker.addMovement(ev);
            }
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_MOVE:
                    float y = ev.getY();
                    int dy = Math.round(lastTouchY - y);
                    lastTouchY = y;
                    if (dy != 0) {
                        applyCombinedVerticalDelta(dy);
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                    if (velocityTracker != null) {
                        velocityTracker.computeCurrentVelocity(1000, maxFlingVel);
                        int vy = (int) -velocityTracker.getYVelocity();
                        if (Math.abs(vy) >= minFlingVel) {
                            startHeaderFling(vy, true);
                        }
                        velocityTracker.recycle();
                        velocityTracker = null;
                    }
                    draggingHeader = false;
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    if (velocityTracker != null) {
                        velocityTracker.recycle();
                        velocityTracker = null;
                    }
                    draggingHeader = false;
                    return true;
            }
            return true;
        }
    }

    static final class LiveViewSlot extends View {
        private final WeakReference<View> targetRef;
        private final int cropLeft;
        private final boolean fullTargetWidth;
        private final boolean syncHeight;
        private View.OnLayoutChangeListener targetLayoutListener;

        LiveViewSlot(
                Context context,
                View target,
                int cropLeft,
                int cropRight,
                boolean fullTargetWidth,
                boolean syncHeight
        ) {
            super(context);
            this.targetRef = new WeakReference<>(target);
            this.cropLeft = Math.max(0, cropLeft);
            this.fullTargetWidth = fullTargetWidth;
            this.syncHeight = syncHeight;
            setClickable(true);
            attachTargetListener(target);
        }

        private void attachTargetListener(View target) {
            if (target == null) {
                return;
            }
            targetLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> {
                syncBoundsFromTarget();
                invalidate();
            };
            try {
                target.addOnLayoutChangeListener(targetLayoutListener);
            } catch (Exception ex) {
                Logger.printDebug(() -> "LiveViewSlot addOnLayoutChangeListener failed: " + ex.getMessage());
            }
        }

        void detachTargetListener() {
            View target = targetRef.get();
            if (target != null && targetLayoutListener != null) {
                try {
                    target.removeOnLayoutChangeListener(targetLayoutListener);
                } catch (Exception ex) {
                    Logger.printDebug(() -> "LiveViewSlot removeOnLayoutChangeListener failed: " + ex.getMessage());
                }
            }
            targetLayoutListener = null;
        }

        @Override
        protected void onDetachedFromWindow() {
            detachTargetListener();
            super.onDetachedFromWindow();
        }

        boolean isTargetAttached() {
            View t = targetRef.get();
            return t != null && t.isAttachedToWindow();
        }

        void syncBoundsFromTarget() {
            View t = targetRef.get();
            if (t == null || !t.isAttachedToWindow()) {
                return;
            }
            ViewGroup.LayoutParams lp = getLayoutParams();
            if (lp == null) {
                return;
            }
            boolean changed = false;
            if (fullTargetWidth && cropLeft == 0) {
                int tw = t.getWidth();
                if (tw > 0 && lp.width > 0 && Math.abs(lp.width - tw) > 2) {
                    lp.width = tw;
                    changed = true;
                }
            }
            if (syncHeight) {
                int th = t.getHeight();
                if (th > 0 && lp.height > 0 && Math.abs(lp.height - th) > 2) {
                    lp.height = th;
                    changed = true;
                }
            }
            if (changed) {
                setLayoutParams(lp);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            View target = targetRef.get();
            if (target == null || !target.isAttachedToWindow() || target.getVisibility() != View.VISIBLE) {
                return;
            }
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            int th = target.getHeight();
            float offsetY = (th > 0 && th < h) ? (h - th) * 0.5f : 0f;

            int save = canvas.save();
            canvas.clipRect(0, 0, w, h);
            float tx = -cropLeft - target.getScrollX();
            float ty = offsetY - target.getScrollY();
            if (tx != 0f || ty != 0f) {
                canvas.translate(tx, ty);
            }
            try {
                target.draw(canvas);
            } catch (Exception ex) {
                Logger.printDebug(() -> "LiveViewSlot draw failed: " + ex.getMessage());
            }
            canvas.restoreToCount(save);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            View target = targetRef.get();
            if (target == null || !target.isAttachedToWindow()) {
                return false;
            }
            int th = Math.max(1, target.getHeight());
            float offsetY = (th < getHeight()) ? (getHeight() - th) * 0.5f : 0f;

            float mappedX = event.getX() + cropLeft + target.getScrollX();
            float mappedY = event.getY() - offsetY + target.getScrollY();
            if (event.getY() >= 0f && event.getY() <= getHeight()) {
                mappedY = Math.max(1f, Math.min(th - 1f, mappedY));
            }

            MotionEvent copy = MotionEvent.obtain(event);
            copy.setLocation(mappedX, mappedY);
            boolean handled = false;
            try {
                handled = target.dispatchTouchEvent(copy);
            } catch (Exception ex) {
                Logger.printDebug(() -> "LiveViewSlot dispatchTouchEvent failed: " + ex.getMessage());
            } finally {
                copy.recycle();
            }

            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                postDelayed(() -> {
                    syncBoundsFromTarget();
                    invalidate();
                }, 140L);
                postDelayed(() -> {
                    syncBoundsFromTarget();
                    invalidate();
                }, 480L);
            }
            return handled || action == MotionEvent.ACTION_DOWN;
        }
    }

    static final class CommentPillButton extends LinearLayout {
        CommentPillButton(Context context, Runnable onClickAction) {
            super(context);
            Resources res = context.getResources();
            boolean dark = YouTubeTabletWatchLayout.isDarkTheme(context);

            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setClickable(true);
            setFocusable(true);
            setPadding(
                    YouTubeTabletWatchLayout.dpToPx(res, 12),
                    0,
                    YouTubeTabletWatchLayout.dpToPx(res, 14),
                    0
            );

            int bgNormal = dark ? 0xFF272727 : 0xFFF2F2F2;
            int bgPressed = dark ? 0xFF3F3F3F : 0xFFE2E2E2;
            int fgColor = dark ? 0xFFF1F1F1 : 0xFF0F0F0F;
            float radius = YouTubeTabletWatchLayout.dpToPx(res, 18);

            GradientDrawable normalBg = new GradientDrawable();
            normalBg.setColor(bgNormal);
            normalBg.setCornerRadius(radius);

            GradientDrawable pressedBg = new GradientDrawable();
            pressedBg.setColor(bgPressed);
            pressedBg.setCornerRadius(radius);

            StateListDrawable bg = new StateListDrawable();
            bg.addState(new int[]{android.R.attr.state_pressed}, pressedBg);
            bg.addState(new int[]{}, normalBg);
            setBackground(bg);

            CommentBubbleIcon icon = new CommentBubbleIcon(context, fgColor);
            int iconSize = YouTubeTabletWatchLayout.dpToPx(res, 18);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
            iconLp.rightMargin = YouTubeTabletWatchLayout.dpToPx(res, 6);
            addView(icon, iconLp);

            TextView label = new TextView(context);
            label.setText("Comment");
            label.setTextColor(fgColor);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            label.setSingleLine(true);
            addView(label);

            setOnClickListener(v -> {
                if (onClickAction != null) {
                    onClickAction.run();
                }
            });
        }
    }

    static final class CommentBubbleIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        CommentBubbleIcon(Context context, int color) {
            super(context);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float s = Math.min(w, h) / 24f;
            float ox = (w - 24f * s) * 0.5f;
            float oy = (h - 24f * s) * 0.5f;
            canvas.save();
            canvas.translate(ox, oy);

            paint.setStrokeWidth(1.7f * s);
            path.reset();
            path.moveTo(4f * s, 5.5f * s);
            path.quadTo(4f * s, 4f * s, 5.5f * s, 4f * s);
            path.lineTo(18.5f * s, 4f * s);
            path.quadTo(20f * s, 4f * s, 20f * s, 5.5f * s);
            path.lineTo(20f * s, 15.5f * s);
            path.quadTo(20f * s, 17f * s, 18.5f * s, 17f * s);
            path.lineTo(9.2f * s, 17f * s);
            path.lineTo(5.2f * s, 20.5f * s);
            path.lineTo(5.2f * s, 17f * s);
            path.lineTo(5.5f * s, 17f * s);
            path.quadTo(4f * s, 17f * s, 4f * s, 15.5f * s);
            path.close();
            canvas.drawPath(path, paint);

            canvas.drawLine(8f * s, 9f * s, 16f * s, 9f * s, paint);
            canvas.drawLine(8f * s, 12.5f * s, 13.5f * s, 12.5f * s, paint);

            canvas.restore();
        }
    }
}
