package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

/**
 * Lightweight UI containers for {@link YouTubeTabletWatchLayout}:
 * - {@link CommentsDockContainer}: docks YouTube's live Comments (and Replies) panel directly
 *   below the native video metadata rows inside the watch container at sibling Z-order, with
 *   optional unified scroll coordination against the real left watch RecyclerView.
 * - {@link CommentPillButton}: native-styled pill button to reopen Comments or expand the
 *   collapsed comment composer.
 */
final class YouTubeTabletWatchViews {

    private static final int DIVIDER_HEIGHT_DP = 1;
    private static final int PILL_MARGIN_H_DP = 12;
    private static final int PILL_MARGIN_V_DP = 8;
    private static final int PILL_PAD_H_DP = 14;
    private static final int PILL_PAD_V_DP = 7;
    private static final int PILL_CORNER_RADIUS_DP = 18;
    private static final int PILL_ICON_SIZE_DP = 16;
    private static final int PILL_ICON_GAP_DP = 6;
    private static final int PILL_TEXT_SP = 13;

    private static final int DARK_DIVIDER_COLOR = 0x22FFFFFF;
    private static final int LIGHT_DIVIDER_COLOR = 0x18000000;
    private static final int DARK_PILL_BG = 0xFF272727;
    private static final int LIGHT_PILL_BG = 0xFFF2F2F2;
    private static final int DARK_PILL_STROKE = 0x33FFFFFF;
    private static final int LIGHT_PILL_STROKE = 0x22000000;
    private static final int DARK_PILL_TEXT = 0xFFF1F1F1;
    private static final int LIGHT_PILL_TEXT = 0xFF0F0F0F;

    private YouTubeTabletWatchViews() {
    }

    /**
     * Sibling container mounted inside the left watch column's parent ViewGroup so bottom sheets,
     * 3-dot menus, dialogs, and fullscreen overlays naturally render above it.
     */
    static final class CommentsDockContainer extends FrameLayout {

        private final View topDivider;
        private final FrameLayout commentsSlot;
        private final FrameLayout repliesSlot;
        private final CommentPillButton actionPill;

        private final int touchSlop;
        private WeakReference<View> leftWatchRvRef = new WeakReference<>(null);
        private WeakReference<View> commentsRvRef = new WeakReference<>(null);
        @Nullable
        private Runnable onMetadataScrollChanged;
        private boolean unifiedScrollEnabled = true;

        private float lastTouchY;
        private float downTouchX;
        private float downTouchY;
        private boolean trackingUnifiedDrag;
        private boolean interceptingForHeaderScroll;

        CommentsDockContainer(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            setClickable(false);
            setFocusable(false);
            setClipChildren(true);
            setClipToPadding(true);
            setElevation(0f);

            Resources res = getResources();

            this.commentsSlot = new FrameLayout(context);
            addView(commentsSlot, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            this.repliesSlot = new FrameLayout(context);
            this.repliesSlot.setVisibility(View.GONE);
            addView(repliesSlot, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            this.topDivider = new View(context);
            int divH = Math.max(1, YouTubeTabletWatchLayout.dpToPx(res, DIVIDER_HEIGHT_DP));
            LayoutParams divLp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, divH);
            divLp.gravity = Gravity.TOP;
            addView(topDivider, divLp);

            this.actionPill = new CommentPillButton(context);
            this.actionPill.setVisibility(View.GONE);
            LayoutParams pillLp = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            pillLp.gravity = Gravity.BOTTOM | Gravity.END;
            int marginH = YouTubeTabletWatchLayout.dpToPx(res, PILL_MARGIN_H_DP);
            int marginV = YouTubeTabletWatchLayout.dpToPx(res, PILL_MARGIN_V_DP);
            pillLp.setMargins(marginH, marginV, marginH, marginV);
            addView(actionPill, pillLp);

            applyTheme(YouTubeTabletWatchLayout.isDarkTheme(context), Color.TRANSPARENT);
        }

        void applyTheme(boolean dark, int surfaceColor) {
            setBackgroundColor(surfaceColor);
            commentsSlot.setBackgroundColor(surfaceColor);
            repliesSlot.setBackgroundColor(surfaceColor);
            topDivider.setBackgroundColor(dark ? DARK_DIVIDER_COLOR : LIGHT_DIVIDER_COLOR);
            actionPill.applyTheme(dark);
        }

        FrameLayout getCommentsSlot() {
            return commentsSlot;
        }

        FrameLayout getRepliesSlot() {
            return repliesSlot;
        }

        void configureUnifiedScroll(
                @Nullable View leftWatchRv,
                @Nullable View commentsRv,
                boolean enabled,
                @Nullable Runnable onMetadataScrollChanged
        ) {
            this.leftWatchRvRef = new WeakReference<>(leftWatchRv);
            this.commentsRvRef = new WeakReference<>(commentsRv);
            this.unifiedScrollEnabled = enabled;
            this.onMetadataScrollChanged = onMetadataScrollChanged;
        }

        void configureActionPill(boolean visible, String label, @Nullable Runnable onClick) {
            if (!visible || onClick == null) {
                actionPill.setVisibility(View.GONE);
                actionPill.setOnClickListener(null);
                return;
            }
            actionPill.setLabel(label);
            actionPill.setOnClickListener(v -> onClick.run());
            actionPill.setVisibility(View.VISIBLE);
            actionPill.bringToFront();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (!unifiedScrollEnabled || repliesSlot.getVisibility() == View.VISIBLE) {
                return false;
            }
            View leftRv = leftWatchRvRef.get();
            if (leftRv == null || !leftRv.isAttachedToWindow()) {
                return false;
            }

            final int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downTouchX = ev.getRawX();
                    downTouchY = ev.getRawY();
                    lastTouchY = downTouchY;
                    trackingUnifiedDrag = false;
                    interceptingForHeaderScroll = false;
                    return false;
                case MotionEvent.ACTION_MOVE: {
                    float curX = ev.getRawX();
                    float curY = ev.getRawY();
                    float dx = Math.abs(curX - downTouchX);
                    float dyTotal = curY - downTouchY;
                    if (!trackingUnifiedDrag) {
                        if (Math.abs(dyTotal) > touchSlop && Math.abs(dyTotal) > dx) {
                            trackingUnifiedDrag = true;
                        } else {
                            return false;
                        }
                    }
                    float stepDy = lastTouchY - curY; // > 0 means scrolling down (finger moving up)
                    lastTouchY = curY;
                    if (shouldConsumeForMetadataScroll(leftRv, stepDy)) {
                        interceptingForHeaderScroll = true;
                        scrollLeftWatchRv(leftRv, Math.round(stepDy));
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    trackingUnifiedDrag = false;
                    interceptingForHeaderScroll = false;
                    return false;
                default:
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!interceptingForHeaderScroll) {
                return super.onTouchEvent(ev);
            }
            View leftRv = leftWatchRvRef.get();
            if (leftRv == null || !leftRv.isAttachedToWindow()) {
                interceptingForHeaderScroll = false;
                return false;
            }

            final int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_MOVE: {
                    float curY = ev.getRawY();
                    float stepDy = lastTouchY - curY;
                    lastTouchY = curY;
                    if (shouldConsumeForMetadataScroll(leftRv, stepDy)) {
                        scrollLeftWatchRv(leftRv, Math.round(stepDy));
                    } else {
                        // Hand remaining drag smoothly to the comments RecyclerView.
                        View commentsRv = commentsRvRef.get();
                        if (commentsRv != null && commentsRv.isAttachedToWindow()) {
                            commentsRv.scrollBy(0, Math.round(stepDy));
                        }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    trackingUnifiedDrag = false;
                    interceptingForHeaderScroll = false;
                    return true;
                default:
                    return true;
            }
        }

        private boolean shouldConsumeForMetadataScroll(View leftRv, float stepDy) {
            if (Math.abs(stepDy) < 0.5f) {
                return false;
            }
            int currentDockTop = 0;
            ViewGroup.LayoutParams lp = getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                currentDockTop = ((ViewGroup.MarginLayoutParams) lp).topMargin;
            }
            if (stepDy > 0f) {
                // Scrolling down: first collapse video metadata above the dock until dock reaches top.
                return currentDockTop > 2 && leftRv.canScrollVertically(1);
            } else {
                // Scrolling up: once Comments is at top, expand video metadata back into view.
                View commentsRv = commentsRvRef.get();
                boolean commentsAtTop = commentsRv == null || !commentsRv.canScrollVertically(-1);
                return commentsAtTop && leftRv.canScrollVertically(-1);
            }
        }

        private void scrollLeftWatchRv(View leftRv, int dy) {
            if (dy == 0) {
                return;
            }
            leftRv.scrollBy(0, dy);
            Runnable cb = onMetadataScrollChanged;
            if (cb != null) {
                cb.run();
            }
        }
    }

    /**
     * Native-styled pill button shown in the docked comments area when enabled.
     */
    static final class CommentPillButton extends LinearLayout {

        private final CommentBubbleIconView iconView;
        private final TextView labelView;

        CommentPillButton(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setClickable(true);
            setFocusable(true);

            Resources res = getResources();
            int padH = YouTubeTabletWatchLayout.dpToPx(res, PILL_PAD_H_DP);
            int padV = YouTubeTabletWatchLayout.dpToPx(res, PILL_PAD_V_DP);
            setPadding(padH, padV, padH, padV);

            this.iconView = new CommentBubbleIconView(context);
            int iconSize = YouTubeTabletWatchLayout.dpToPx(res, PILL_ICON_SIZE_DP);
            LayoutParams iconLp = new LayoutParams(iconSize, iconSize);
            iconLp.rightMargin = YouTubeTabletWatchLayout.dpToPx(res, PILL_ICON_GAP_DP);
            addView(iconView, iconLp);

            this.labelView = new TextView(context);
            this.labelView.setText("Comments");
            this.labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, PILL_TEXT_SP);
            this.labelView.setTypeface(Typeface.DEFAULT_BOLD);
            this.labelView.setSingleLine(true);
            addView(labelView, new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            applyTheme(YouTubeTabletWatchLayout.isDarkTheme(context));
        }

        void setLabel(String label) {
            labelView.setText(label);
            setContentDescription(label);
        }

        void applyTheme(boolean dark) {
            Resources res = getResources();
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(YouTubeTabletWatchLayout.dpToPx(res, PILL_CORNER_RADIUS_DP));
            bg.setColor(dark ? DARK_PILL_BG : LIGHT_PILL_BG);
            bg.setStroke(
                    Math.max(1, YouTubeTabletWatchLayout.dpToPx(res, 1)),
                    dark ? DARK_PILL_STROKE : LIGHT_PILL_STROKE
            );
            setBackground(bg);

            final int fg = dark ? DARK_PILL_TEXT : LIGHT_PILL_TEXT;
            labelView.setTextColor(fg);
            iconView.setStrokeColor(fg);
        }
    }

    /**
     * Crisp vector speech-bubble outline icon matching YouTube's action icons.
     */
    private static final class CommentBubbleIconView extends View {

        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bubblePath = new Path();
        private final RectF bodyRect = new RectF();

        CommentBubbleIconView(Context context) {
            super(context);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            strokePaint.setColor(DARK_PILL_TEXT);
        }

        void setStrokeColor(int color) {
            strokePaint.setColor(color);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) {
                return;
            }
            float sw = Math.max(1.5f, Math.min(w, h) * 0.11f);
            strokePaint.setStrokeWidth(sw);

            float pad = sw * 0.9f;
            float left = pad;
            float top = pad;
            float right = w - pad;
            float bottom = h - pad * 2.2f;
            float r = Math.min(w, h) * 0.16f;

            bubblePath.reset();
            bodyRect.set(left, top, right, bottom);
            bubblePath.addRoundRect(bodyRect, r, r, Path.Direction.CW);
            canvas.drawPath(bubblePath, strokePaint);

            float lineY1 = top + (bottom - top) * 0.38f;
            float lineY2 = top + (bottom - top) * 0.64f;
            float linePad = (right - left) * 0.22f;
            canvas.drawLine(left + linePad, lineY1, right - linePad, lineY1, strokePaint);
            canvas.drawLine(left + linePad, lineY2, right - linePad * 1.6f, lineY2, strokePaint);
        }
    }
}
