package id.ikuradachi.onmitsu.extension.crunchyroll;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;

/**
 * Adaptively fits PlayerToolbar icons on narrow viewports so enabling PiP
 * (and/or Screen Lock) never pushes the fullscreen toggle off the right edge.
 */
public final class PlayerToolbarFitHelper {

    private static final int FIT_INSTALLED_TAG = 0x7e110005;
    private static final int ORIG_METRICS_TAG = 0x7e110006;

    private static final float MIN_ICON_WIDTH_DP = 28f;
    private static final float TRIMMED_END_MARGIN_DP = 4f;
    private static final float MIN_VISIBLE_SPACER_START_DP = 8f;
    private static final float FALLBACK_ICON_WIDTH_DP = 48f;

    private PlayerToolbarFitHelper() {
    }

    static final class FitPlan {
        final int spacerMarginStart;
        final int spacerMarginEnd;
        final int lastIconMarginEnd;
        final int iconWidth;
        final int padHDelta;

        FitPlan(
                int spacerMarginStart,
                int spacerMarginEnd,
                int lastIconMarginEnd,
                int iconWidth,
                int padHDelta
        ) {
            this.spacerMarginStart = spacerMarginStart;
            this.spacerMarginEnd = spacerMarginEnd;
            this.lastIconMarginEnd = lastIconMarginEnd;
            this.iconWidth = iconWidth;
            this.padHDelta = padHDelta;
        }
    }

    static FitPlan computeFit(
            int availWidth,
            int iconCount,
            int baseIconWidth,
            int minIconWidth,
            int otherIconMargins,
            int lastIconOrigMarginEnd,
            int trimmedLastMarginEnd,
            boolean spacerVisible,
            int origSpacerStart,
            int origSpacerEnd,
            int minVisibleSpacerStart
    ) {
        int spacerStart = spacerVisible ? origSpacerStart : 0;
        int spacerEnd = spacerVisible ? origSpacerEnd : 0;
        int lastEnd = lastIconOrigMarginEnd;

        if (iconCount <= 0 || baseIconWidth <= 0) {
            return new FitPlan(spacerStart, spacerEnd, lastEnd, baseIconWidth, 0);
        }

        int iconsTotal = iconCount * baseIconWidth;
        int needed = iconsTotal + otherIconMargins + lastEnd + spacerStart + spacerEnd;
        if (needed <= availWidth) {
            return new FitPlan(spacerStart, spacerEnd, lastEnd, baseIconWidth, 0);
        }

        lastEnd = Math.min(lastEnd, trimmedLastMarginEnd);
        needed = iconsTotal + otherIconMargins + lastEnd + spacerStart + spacerEnd;

        if (needed > availWidth && spacerVisible) {
            int cutEnd = Math.min(spacerEnd, needed - availWidth);
            spacerEnd -= cutEnd;
            needed -= cutEnd;

            if (needed > availWidth) {
                int reducible = Math.max(0, spacerStart - minVisibleSpacerStart);
                int cutStart = Math.min(reducible, needed - availWidth);
                spacerStart -= cutStart;
                needed -= cutStart;
            }
        }

        if (needed <= availWidth) {
            return new FitPlan(spacerStart, spacerEnd, lastEnd, baseIconWidth, 0);
        }

        int budgetForIcons = availWidth - otherIconMargins - lastEnd - spacerStart - spacerEnd;
        int targetWidth = Math.max(minIconWidth, Math.min(baseIconWidth, budgetForIcons / iconCount));
        int padHDelta = Math.max(0, (baseIconWidth - targetWidth) / 2);
        return new FitPlan(spacerStart, spacerEnd, lastEnd, targetWidth, padHDelta);
    }

    public static void install(final ViewGroup toolbar) {
        if (toolbar == null || Boolean.TRUE.equals(toolbar.getTag(FIT_INSTALLED_TAG))) {
            return;
        }
        final LinearLayout row = findToolbarRow(toolbar);
        if (row == null) {
            return;
        }
        toolbar.setTag(FIT_INSTALLED_TAG, Boolean.TRUE);

        Controller controller = new Controller(row);
        row.addOnAttachStateChangeListener(controller);
        if (row.isAttachedToWindow()) {
            controller.attach();
        }
    }

    private static LinearLayout findToolbarRow(ViewGroup toolbar) {
        if (toolbar.getChildCount() > 0 && toolbar.getChildAt(0) instanceof LinearLayout) {
            return (LinearLayout) toolbar.getChildAt(0);
        }
        if (toolbar instanceof LinearLayout) {
            return (LinearLayout) toolbar;
        }
        return null;
    }

    private static final class OrigMetrics {
        final int width;
        final int marginStart;
        final int marginEnd;
        final int padStart;
        final int padEnd;

        OrigMetrics(int width, int marginStart, int marginEnd, int padStart, int padEnd) {
            this.width = width;
            this.marginStart = marginStart;
            this.marginEnd = marginEnd;
            this.padStart = padStart;
            this.padEnd = padEnd;
        }
    }

    private static OrigMetrics getOrCaptureMetrics(View child, LinearLayout.LayoutParams lp) {
        Object tag = child.getTag(ORIG_METRICS_TAG);
        if (tag instanceof OrigMetrics) {
            return (OrigMetrics) tag;
        }
        int width = lp.width > 0 ? lp.width : dpToPxInt(child.getContext(), FALLBACK_ICON_WIDTH_DP);
        OrigMetrics metrics = new OrigMetrics(
                width,
                lp.getMarginStart(),
                lp.getMarginEnd(),
                child.getPaddingStart(),
                child.getPaddingEnd()
        );
        child.setTag(ORIG_METRICS_TAG, metrics);
        return metrics;
    }

    private static final class Controller implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final LinearLayout row;
        private int lastAvailWidth = -1;
        private int lastChildCount = -1;
        private long lastVisibleMask = -1L;
        private boolean lastSpacerVisible = false;
        private ViewTreeObserver attachedVto;

        Controller(LinearLayout row) {
            this.row = row;
        }

        void attach() {
            detach();
            ViewTreeObserver vto = row.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnPreDrawListener(this);
                attachedVto = vto;
            }
        }

        void detach() {
            if (attachedVto != null && attachedVto.isAlive()) {
                attachedVto.removeOnPreDrawListener(this);
            }
            attachedVto = null;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            attach();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            detach();
        }

        @Override
        public boolean onPreDraw() {
            if (!row.isShown()) {
                return true;
            }
            int availWidth = row.getWidth() - row.getPaddingLeft() - row.getPaddingRight();
            if (availWidth <= 0) {
                return true;
            }

            int childCount = row.getChildCount();
            View spacer = null;
            long visibleMask = 0L;
            for (int i = 0; i < childCount; i++) {
                View child = row.getChildAt(i);
                if (spacer == null && child.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) child.getLayoutParams();
                    if (lp.weight > 0f) {
                        spacer = child;
                    }
                }
                if (i < 64 && child.getVisibility() == View.VISIBLE) {
                    visibleMask |= (1L << i);
                }
            }
            boolean spacerVisible = spacer != null && spacer.getVisibility() == View.VISIBLE;

            if (availWidth == lastAvailWidth
                    && childCount == lastChildCount
                    && visibleMask == lastVisibleMask
                    && spacerVisible == lastSpacerVisible) {
                return true;
            }
            lastAvailWidth = availWidth;
            lastChildCount = childCount;
            lastVisibleMask = visibleMask;
            lastSpacerVisible = spacerVisible;

            int iconCount = 0;
            int baseIconWidth = 0;
            int otherIconMargins = 0;
            View lastVisibleIcon = null;
            OrigMetrics lastOrig = null;

            for (int i = 0; i < childCount; i++) {
                View child = row.getChildAt(i);
                if (child == spacer || child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                ViewGroup.LayoutParams rawLp = child.getLayoutParams();
                if (!(rawLp instanceof LinearLayout.LayoutParams)) {
                    continue;
                }
                OrigMetrics orig = getOrCaptureMetrics(child, (LinearLayout.LayoutParams) rawLp);
                if (lastOrig != null) {
                    otherIconMargins += lastOrig.marginEnd;
                }
                otherIconMargins += orig.marginStart;
                if (orig.width > baseIconWidth) {
                    baseIconWidth = orig.width;
                }
                iconCount++;
                lastVisibleIcon = child;
                lastOrig = orig;
            }

            int lastOrigMarginEnd = lastOrig != null ? lastOrig.marginEnd : 0;
            int origSpacerStart = 0;
            int origSpacerEnd = 0;
            OrigMetrics spacerOrig = null;
            if (spacer != null && spacer.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                spacerOrig = getOrCaptureMetrics(spacer, (LinearLayout.LayoutParams) spacer.getLayoutParams());
                origSpacerStart = spacerOrig.marginStart;
                origSpacerEnd = spacerOrig.marginEnd;
            }

            Context context = row.getContext();
            FitPlan plan = computeFit(
                    availWidth,
                    iconCount,
                    baseIconWidth,
                    dpToPxInt(context, MIN_ICON_WIDTH_DP),
                    otherIconMargins,
                    lastOrigMarginEnd,
                    dpToPxInt(context, TRIMMED_END_MARGIN_DP),
                    spacerVisible,
                    origSpacerStart,
                    origSpacerEnd,
                    dpToPxInt(context, MIN_VISIBLE_SPACER_START_DP)
            );

            boolean changed = false;

            if (spacer != null && spacerOrig != null && spacer.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) spacer.getLayoutParams();
                if (lp.getMarginStart() != plan.spacerMarginStart || lp.getMarginEnd() != plan.spacerMarginEnd) {
                    lp.setMarginStart(plan.spacerMarginStart);
                    lp.setMarginEnd(plan.spacerMarginEnd);
                    spacer.setLayoutParams(lp);
                    changed = true;
                }
            }

            for (int i = 0; i < childCount; i++) {
                View child = row.getChildAt(i);
                if (child == spacer || child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                ViewGroup.LayoutParams rawLp = child.getLayoutParams();
                if (!(rawLp instanceof LinearLayout.LayoutParams)) {
                    continue;
                }
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rawLp;
                OrigMetrics orig = getOrCaptureMetrics(child, lp);

                int targetW = Math.min(orig.width, plan.iconWidth);
                int targetEnd = (child == lastVisibleIcon) ? plan.lastIconMarginEnd : orig.marginEnd;
                if (lp.width != targetW
                        || lp.getMarginStart() != orig.marginStart
                        || lp.getMarginEnd() != targetEnd) {
                    lp.width = targetW;
                    lp.setMarginStart(orig.marginStart);
                    lp.setMarginEnd(targetEnd);
                    child.setLayoutParams(lp);
                    changed = true;
                }

                int childPadDelta = Math.max(0, (orig.width - targetW) / 2);
                int targetPadStart = Math.max(0, orig.padStart - childPadDelta);
                int targetPadEnd = Math.max(0, orig.padEnd - childPadDelta);
                if (child.getPaddingStart() != targetPadStart || child.getPaddingEnd() != targetPadEnd) {
                    child.setPaddingRelative(targetPadStart, child.getPaddingTop(), targetPadEnd, child.getPaddingBottom());
                    changed = true;
                }
            }

            return !changed;
        }
    }

    private static int dpToPxInt(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        ));
    }
}
