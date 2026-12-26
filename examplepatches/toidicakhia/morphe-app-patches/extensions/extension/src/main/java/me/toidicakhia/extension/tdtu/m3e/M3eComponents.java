package me.toidicakhia.extension.tdtu.m3e;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Pure-Android Material 3 Expressive component kit: floating capsule navigation bar with
 * morphing FAB menu, connected segmented buttons, split buttons, wavy progress indicators,
 * morphing loader, segmented list container, expressive switch, search bar, pure-Java
 * Code-128B barcode and QR Code matrix renderers, and expressive bottom sheets.
 */
@SuppressWarnings("deprecation")
public final class M3eComponents {

    public static final int MIN_TOUCH_TARGET_DP = 48;
    private static final int MAX_SHEET_WIDTH_DP = 560;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private M3eComponents() {
    }

    // --- Layout & unit helpers ---

    public static int dp(Context ctx, float dp) {
        return Math.round(dpF(ctx, dp));
    }

    public static float dpF(Context ctx, float dp) {
        float density = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        return dp * density;
    }

    public static float sp(Context ctx, float sp) {
        DisplayMetrics dm = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics()
                : null;
        return dm != null ? TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, dm) : sp;
    }

    public static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(MATCH, WRAP);
    }

    public static LinearLayout.LayoutParams wrapWrap() {
        return new LinearLayout.LayoutParams(WRAP, WRAP);
    }

    public static LinearLayout.LayoutParams marginLp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(l, t, r, b);
        return p;
    }

    public static LinearLayout hRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    public static LinearLayout col(Context ctx) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        return col;
    }

    public static View spacer(Context ctx, float heightDp) {
        View v = new View(ctx);
        v.setLayoutParams(new LinearLayout.LayoutParams(MATCH, Math.max(1, dp(ctx, heightDp))));
        return v;
    }

    public static View hSpacer(Context ctx, float widthDp) {
        View v = new View(ctx);
        v.setLayoutParams(new LinearLayout.LayoutParams(Math.max(1, dp(ctx, widthDp)), 1));
        return v;
    }

    private static boolean isActivityDead(Context ctx) {
        if (ctx instanceof Activity) {
            Activity a = (Activity) ctx;
            return a.isFinishing() || a.isDestroyed();
        }
        return false;
    }

    public static boolean shouldUseNavigationRail(int widthPx, int heightPx, float density) {
        return density > 0f && widthPx > heightPx && (widthPx / density) >= 600f;
    }

    public static boolean shouldUseNavigationRail(Context ctx) {
        DisplayMetrics dm = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics()
                : null;
        return dm != null && shouldUseNavigationRail(dm.widthPixels, dm.heightPixels, dm.density);
    }

    public static boolean isCompactLandscapeMetrics(int widthPx, int heightPx, float density) {
        return density > 0f && widthPx > heightPx && (heightPx / density) < 560f;
    }

    public static boolean isCompactLandscape(Context ctx) {
        DisplayMetrics dm = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics()
                : null;
        return dm != null && isCompactLandscapeMetrics(dm.widthPixels, dm.heightPixels, dm.density);
    }

    // --- Tab bar liquid pill helpers & shared sliding pill indicator ---

    public static boolean shouldSkipRedundantSelection(
            int prevIndex,
            int clampedIndex,
            boolean animate,
            boolean hasActiveTransition
    ) {
        return clampedIndex == prevIndex && (animate || hasActiveTransition);
    }

    public static float computeLiquidLeadInput(float rawT) {
        return Math.max(0f, Math.min(1f, rawT / 0.78f));
    }

    public static float computeLiquidTrailInput(float rawT) {
        return Math.max(0f, Math.min(1f, (rawT - 0.14f) / 0.86f));
    }

    public static float[] computeLiquidPillSpan(
            float startMin,
            float startMax,
            float targetMin,
            float targetMax,
            float rawT,
            float leadT,
            float trailT,
            float minSpan,
            float boundMin,
            float boundMax
    ) {
        float startCenter = (startMin + startMax) * 0.5f;
        float targetCenter = (targetMin + targetMax) * 0.5f;
        float curMin;
        float curMax;
        if (targetCenter >= startCenter) {
            curMax = startMax + (targetMax - startMax) * leadT;
            curMin = startMin + (targetMin - startMin) * trailT;
        } else {
            curMin = startMin + (targetMin - startMin) * leadT;
            curMax = startMax + (targetMax - startMax) * trailT;
        }
        float maxBoundsSpan = Math.max(0f, boundMax - boundMin);
        float safeMinSpan = Math.max(0f, Math.min(minSpan, maxBoundsSpan));
        if (curMax - curMin < safeMinSpan) {
            float center = (curMin + curMax) * 0.5f;
            curMin = center - safeMinSpan * 0.5f;
            curMax = center + safeMinSpan * 0.5f;
        }
        if (curMin < boundMin) {
            curMin = boundMin;
            if (curMax - curMin < safeMinSpan) {
                curMax = Math.min(boundMax, curMin + safeMinSpan);
            }
        }
        if (curMax > boundMax) {
            curMax = boundMax;
            if (curMax - curMin < safeMinSpan) {
                curMin = Math.max(boundMin, curMax - safeMinSpan);
            }
        }
        if (curMin < boundMin) {
            curMin = boundMin;
        }
        float clampedRaw = Math.max(0f, Math.min(1f, rawT));
        float squash = (float) Math.sin(Math.PI * clampedRaw) * 0.10f;
        return new float[]{curMin, curMax, squash};
    }

    static final class SlidingPillView extends View {
        private final boolean horizontal;
        private final float fixedCrossSizePx;
        private final float halfStrokePx;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pillRect = new RectF();

        private float currentMin;
        private float currentMax;
        private float squashRatio;
        private boolean hasSpan;

        SlidingPillView(Context ctx, boolean horizontal, float fixedCrossSizePx) {
            super(ctx);
            this.horizontal = horizontal;
            this.fixedCrossSizePx = fixedCrossSizePx;
            this.halfStrokePx = dpF(ctx, 0.5f);
            fillPaint.setStyle(Paint.Style.FILL);
            sheenPaint.setStyle(Paint.Style.STROKE);
            sheenPaint.setStrokeWidth(dpF(ctx, 1f));
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setColor(int fillColor, int sheenColor) {
            fillPaint.setColor(fillColor);
            sheenPaint.setColor(sheenColor);
            invalidate();
        }

        void setSpan(float min, float max, float squashRatio) {
            this.currentMin = min;
            this.currentMax = max;
            this.squashRatio = Math.max(0f, Math.min(0.4f, squashRatio));
            this.hasSpan = max > min;
            invalidate();
        }

        float getCurrentMin() {
            return currentMin;
        }

        float getCurrentMax() {
            return currentMax;
        }

        boolean hasSpan() {
            return hasSpan;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!hasSpan || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }
            float radius;
            if (horizontal) {
                float baseH = fixedCrossSizePx > 0f ? Math.min(fixedCrossSizePx, getHeight()) : getHeight();
                float h = Math.max(1f, baseH * (1f - squashRatio));
                float top = (getHeight() - h) * 0.5f;
                pillRect.set(currentMin, top, currentMax, top + h);
                radius = Math.min(h, Math.max(0f, currentMax - currentMin)) * 0.5f;
            } else {
                float baseW = fixedCrossSizePx > 0f ? Math.min(fixedCrossSizePx, getWidth()) : getWidth();
                float w = Math.max(1f, baseW * (1f - squashRatio));
                float left = (getWidth() - w) * 0.5f;
                pillRect.set(left, currentMin, left + w, currentMax);
                radius = Math.min(w, Math.max(0f, currentMax - currentMin)) * 0.5f;
            }
            canvas.drawRoundRect(pillRect, radius, radius, fillPaint);
            if (sheenPaint.getAlpha() > 0 && pillRect.width() > 2f && pillRect.height() > 2f) {
                pillRect.inset(halfStrokePx, halfStrokePx);
                float sr = Math.max(0f, radius - halfStrokePx);
                canvas.drawRoundRect(pillRect, sr, sr, sheenPaint);
            }
        }
    }

    // --- 1. FloatingPillNavBar with detached morphing FAB & staggered overlay menu ---

    public static final class FloatingPillNavBar extends FrameLayout {

        public static final class NavItem {
            public final String id;
            public final M3eIcons.Icon icon;
            public final String label;

            public NavItem(String id, M3eIcons.Icon icon, String label) {
                this.id = id;
                this.icon = icon;
                this.label = label;
            }
        }

        public static final class FabAction {
            public final String id;
            public final M3eIcons.Icon icon;
            public final String label;

            public FabAction(String id, M3eIcons.Icon icon, String label) {
                this.id = id;
                this.icon = icon;
                this.label = label;
            }
        }

        public interface OnNavSelected {
            void onSelected(String id, int index);
        }

        public interface OnNavReselected {
            void onReselected(String id, int index);
        }

        public interface OnFabAction {
            void onAction(String id);
        }

        public interface OnFabMenuStateChanged {
            void onChanged(boolean open);
        }

        private final LinearLayout outerRow;
        private final FrameLayout capsuleContainer;
        private final M3eBackdropBlurView capsuleBackdropBlur;
        private final SlidingPillView activePill;
        private final LinearLayout itemsRow;
        private final FrameLayout fabContainer;
        private final GradientDrawable fabBg;
        private final RippleDrawable fabRipple;
        private final ImageView fabIcon;
        private final List<NavItem> items = new ArrayList<>();
        private final List<LinearLayout> itemViews = new ArrayList<>();
        private final List<RippleDrawable> slotRipples = new ArrayList<>();
        private final List<FrameLayout> iconWraps = new ArrayList<>();
        private final List<ImageView> itemIcons = new ArrayList<>();
        private final List<TextView> itemLabels = new ArrayList<>();
        private final List<TextView> badgeViews = new ArrayList<>();
        private final List<Integer> badgeCounts = new ArrayList<>();
        private final List<FabAction> fabActions = new ArrayList<>();

        private M3eColorScheme scheme;
        private int selectedIndex = 0;
        private OnNavSelected onNavSelected;
        private OnNavReselected onNavReselected;
        private OnFabAction onFabAction;
        private OnFabMenuStateChanged onFabMenuStateChanged;
        private boolean barIntendedVisible = true;
        private boolean fabMenuOpen = false;
        private float currentFabRadiusPx;
        private int currentFabColor;
        private int currentFabIconColor;
        private ValueAnimator pillAnimator;
        private ValueAnimator fabRadiusAnimator;
        private ValueAnimator fabColorAnimator;
        private android.view.ViewTreeObserver.OnPreDrawListener pendingPreDraw;
        private View pendingPreDrawHost;

        private ViewGroup menuHost;
        private FrameLayout overlayRoot;
        private View overlayScrim;
        private MaxHeightScrollView menuScroll;
        private LinearLayout menuStack;
        private int systemBottomInsetPx = 0;
        private Runnable hideOverlayRunnable;
        private int lastOuterW = -1;
        private int lastMeasuredAvailW = -1;
        private boolean lastOuterLandscape = false;
        private int activeMaxLabelPx = -1;
        private int activePadHPx = -1;
        private int activeMinWPx = -1;
        private boolean sizingPostScheduled = false;
        private int pendingHPad;
        private int pendingTopPad;
        private int pendingBotPad;
        private int pendingRowPad;
        private int pendingMaxLabel;
        private int pendingActivePadH;
        private int pendingActiveMinW;
        private final Runnable applySizingRunnable = new Runnable() {
            @Override
            public void run() {
                sizingPostScheduled = false;
                if (!isAttachedToWindow()) {
                    return;
                }
                if (outerRow.getPaddingLeft() != pendingHPad
                        || outerRow.getPaddingTop() != pendingTopPad
                        || outerRow.getPaddingRight() != pendingHPad
                        || outerRow.getPaddingBottom() != pendingBotPad) {
                    outerRow.setPadding(pendingHPad, pendingTopPad, pendingHPad, pendingBotPad);
                }
                int rowVP = dp(getContext(), 4);
                if (itemsRow.getPaddingLeft() != pendingRowPad
                        || itemsRow.getPaddingTop() != rowVP
                        || itemsRow.getPaddingRight() != pendingRowPad
                        || itemsRow.getPaddingBottom() != rowVP) {
                    itemsRow.setPadding(pendingRowPad, rowVP, pendingRowPad, rowVP);
                }
                for (int i = 0; i < items.size(); i++) {
                    if (i < itemLabels.size()) {
                        TextView tv = itemLabels.get(i);
                        if (tv.getMaxWidth() != pendingMaxLabel) {
                            tv.setMaxWidth(pendingMaxLabel);
                        }
                    }
                    if (i == selectedIndex && i < itemViews.size()) {
                        LinearLayout slot = itemViews.get(i);
                        if (slot.getMinimumWidth() != pendingActiveMinW) {
                            slot.setMinimumWidth(pendingActiveMinW);
                        }
                        if (slot.getPaddingLeft() != pendingActivePadH
                                || slot.getPaddingRight() != pendingActivePadH) {
                            slot.setPadding(pendingActivePadH, 0, pendingActivePadH, 0);
                        }
                    }
                }
                if (pillAnimator == null && pendingPreDraw == null) {
                    positionActivePill(selectedIndex, false);
                }
            }
        };

        public FloatingPillNavBar(Context ctx, M3eColorScheme scheme, NavItem[] navItems) {
            super(ctx);
            this.scheme = scheme != null
                    ? scheme
                    : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);

            setClipChildren(false);
            setClipToPadding(false);
            setClickable(false);
            setFocusable(false);

            outerRow = hRow(ctx);
            outerRow.setClipChildren(false);
            outerRow.setClipToPadding(false);
            int hPad = dp(ctx, 10);
            outerRow.setPadding(hPad, dp(ctx, 18), hPad, dp(ctx, 8));

            capsuleContainer = new FrameLayout(ctx);
            capsuleContainer.setElevation(dpF(ctx, 10f));
            capsuleContainer.setClipChildren(true);
            capsuleContainer.setClipToPadding(true);
            capsuleContainer.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    if (view.getWidth() > 0 && view.getHeight() > 0) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dpF(ctx, 32f));
                    }
                }
            });
            capsuleContainer.setClipToOutline(true);

            // Live hardware-accelerated backdrop blur underlay — never blurs icons or text labels.
            capsuleBackdropBlur = new M3eBackdropBlurView(ctx);
            capsuleContainer.addView(capsuleBackdropBlur, 0, new FrameLayout.LayoutParams(MATCH, MATCH));

            // MD3E full-height canvas-drawn liquid sliding active pill spanning [icon + label] inside 64dp toolbar.
            activePill = new SlidingPillView(ctx, true, dpF(ctx, 56f));
            capsuleContainer.addView(activePill, new FrameLayout.LayoutParams(MATCH, MATCH));

            itemsRow = hRow(ctx);
            int rowPad = dp(ctx, 6);
            int rowPadV = dp(ctx, 4);
            itemsRow.setPadding(rowPad, rowPadV, rowPad, rowPadV);
            itemsRow.setClipChildren(false);
            itemsRow.setClipToPadding(false);
            capsuleContainer.addView(itemsRow, new FrameLayout.LayoutParams(MATCH, MATCH));

            LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(0, dp(ctx, 64), 1f);
            outerRow.addView(capsuleContainer, capLp);

            // Vibrant contrasting MD3E FAB (56x56dp, 18dp squircle resting -> 28dp circle open).
            fabContainer = new FrameLayout(ctx);
            fabContainer.setElevation(dpF(ctx, 10f));
            fabContainer.setClickable(true);
            fabContainer.setFocusable(true);
            fabContainer.setContentDescription(TdtuM3eStrings.get("cd_quick_actions"));
            fabContainer.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                    super.onInitializeAccessibilityEvent(host, event);
                    event.setClassName("android.widget.Button");
                }

                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Button");
                }
            });
            currentFabRadiusPx = dpF(ctx, 18f);
            currentFabColor = this.scheme.tertiaryContainer;
            currentFabIconColor = this.scheme.onTertiaryContainer;
            fabBg = M3eShapes.roundedRectPx(currentFabColor, currentFabRadiusPx);
            fabRipple = new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(currentFabIconColor, 40)),
                    fabBg,
                    null
            );
            fabContainer.setBackground(fabRipple);
            fabIcon = new ImageView(ctx);
            fabIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams fiLp = new FrameLayout.LayoutParams(dp(ctx, 24), dp(ctx, 24));
            fiLp.gravity = Gravity.CENTER;
            fabContainer.addView(fabIcon, fiLp);
            M3eMotion.attachSpringPress(fabContainer, 0.91f);
            fabContainer.setOnClickListener(v -> toggleFabMenu());

            LinearLayout.LayoutParams fabLp = new LinearLayout.LayoutParams(dp(ctx, 56), dp(ctx, 56));
            fabLp.leftMargin = dp(ctx, 8);
            outerRow.addView(fabContainer, fabLp);

            addView(outerRow, new FrameLayout.LayoutParams(
                    MATCH, WRAP, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));

            // Default quick FAB actions.
            fabActions.add(new FabAction("id_pass", M3eIcons.Icon.BARCODE, "Quick ID Pass"));
            fabActions.add(new FabAction("scan_qr", M3eIcons.Icon.QR, "Scan QR"));
            fabActions.add(new FabAction("patches", M3eIcons.Icon.TUNE, "TDTU Patches"));
            fabActions.add(new FabAction("classic_ui", M3eIcons.Icon.CLASSIC_APP, "Classic UI"));

            if (navItems != null) {
                setItems(navItems);
            }
            updateTheme(this.scheme);

            capsuleContainer.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                if ((r - l) != (or - ol) || (b - t) != (ob - ot)) {
                    positionActivePill(selectedIndex, false);
                    capsuleBackdropBlur.requestRefresh();
                } else if (l != ol || t != ot) {
                    capsuleBackdropBlur.requestRefresh();
                }
            });
        }

        public void attachBackdropSource(View source) {
            capsuleBackdropBlur.setBackdropSource(source);
        }

        public void detachBackdropSource() {
            capsuleBackdropBlur.detachBackdropSource();
        }

        public void requestBackdropRefresh() {
            capsuleBackdropBlur.requestRefresh();
        }

        public void setItems(NavItem[] navItems) {
            if (pillAnimator != null) {
                pillAnimator.cancel();
                pillAnimator = null;
            }
            resetSlotTranslations();
            cancelItemAnimators();
            clearPendingPreDraw();
            items.clear();
            itemViews.clear();
            slotRipples.clear();
            iconWraps.clear();
            itemIcons.clear();
            itemLabels.clear();
            badgeViews.clear();
            badgeCounts.clear();
            itemsRow.removeAllViews();
            lastMeasuredAvailW = -1;

            if (navItems == null || navItems.length == 0) {
                return;
            }
            Context ctx = getContext();
            for (int i = 0; i < navItems.length; i++) {
                final int idx = i;
                final NavItem item = navItems[i];
                items.add(item);
                badgeCounts.add(0);

                LinearLayout slot = hRow(ctx);
                slot.setGravity(Gravity.CENTER);
                slot.setClickable(true);
                slot.setFocusable(true);
                slot.setClipChildren(false);
                slot.setClipToPadding(false);
                slot.setContentDescription(item.label != null ? item.label : item.id);
                RippleDrawable ripple = new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                        null,
                        M3eShapes.pill(Color.WHITE)
                );
                slot.setBackground(ripple);

                FrameLayout iconWrap = new FrameLayout(ctx);
                iconWrap.setClipChildren(false);
                iconWrap.setClipToPadding(false);
                iconWrap.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ImageView iv = new ImageView(ctx);
                iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(ctx, 22), dp(ctx, 22));
                ivLp.gravity = Gravity.CENTER;
                iconWrap.addView(iv, ivLp);

                TextView badge = new TextView(ctx);
                badge.setGravity(Gravity.CENTER);
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                badge.setTypeface(M3eTypography.typeface(800));
                badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                badge.setVisibility(View.GONE);
                FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(WRAP, WRAP);
                bLp.gravity = Gravity.TOP | Gravity.END;
                badge.setMinWidth(dp(ctx, 16));
                badge.setMinHeight(dp(ctx, 16));
                badge.setPadding(dp(ctx, 4), dp(ctx, 1), dp(ctx, 4), dp(ctx, 1));
                iconWrap.addView(badge, bLp);

                slot.addView(iconWrap, new LinearLayout.LayoutParams(dp(ctx, 28), dp(ctx, 28)));

                TextView tv = M3eTypography.text(ctx, item.label, M3eTypography.Role.LABEL_LARGE, scheme.onPrimary);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                tv.setTypeface(M3eTypography.typeface(800));
                tv.setLetterSpacing(0f);
                tv.setMaxLines(2);
                tv.setIncludeFontPadding(false);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setMaxWidth(dp(ctx, 96));
                tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams tvLp = marginLp(WRAP, WRAP, dp(ctx, 6), 0, 0, 0);
                slot.addView(tv, tvLp);

                M3eMotion.attachSpringPress(slot, 0.92f);
                slot.setOnClickListener(v -> {
                    if (fabMenuOpen) {
                        closeFabMenu(true);
                    }
                    if (idx != selectedIndex) {
                        v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        setSelectedIndex(idx, true);
                        if (onNavSelected != null) {
                            onNavSelected.onSelected(item.id, idx);
                        }
                    } else {
                        if (idx < itemIcons.size()) {
                            M3eMotion.animateIconHop(itemIcons.get(idx));
                        }
                        if (onNavReselected != null) {
                            onNavReselected.onReselected(item.id, idx);
                        }
                    }
                });

                itemViews.add(slot);
                slotRipples.add(ripple);
                iconWraps.add(iconWrap);
                itemIcons.add(iv);
                itemLabels.add(tv);
                badgeViews.add(badge);
                itemsRow.addView(slot, new LinearLayout.LayoutParams(0, MATCH, 1f));
            }
            selectedIndex = Math.max(0, Math.min(selectedIndex, items.size() - 1));
            refreshItemStyles(false, -1);
            post(() -> {
                if (pillAnimator == null && pendingPreDraw == null) {
                    positionActivePill(selectedIndex, false);
                }
            });
        }

        public void setFabActions(List<FabAction> actions) {
            fabActions.clear();
            if (actions != null) {
                fabActions.addAll(actions);
            }
            if (overlayRoot != null) {
                rebuildFabMenuItems();
            }
        }

        public void setOnNavSelectedListener(OnNavSelected listener) {
            this.onNavSelected = listener;
        }

        public void setOnNavReselectedListener(OnNavReselected listener) {
            this.onNavReselected = listener;
        }

        public boolean isBarIntendedVisible() {
            return barIntendedVisible;
        }

        public void setBarVisible(final boolean visible, boolean animate) {
            this.barIntendedVisible = visible;
            animate().setUpdateListener(null).setListener(null).cancel();
            if (!visible && fabMenuOpen) {
                closeFabMenu(false);
            }
            final float hideY = dpF(getContext(), 104f);
            if (!animate || !M3eMotion.areAnimationsEnabled()) {
                setTranslationY(visible ? 0f : hideY);
                setAlpha(visible ? 1f : 0f);
                setVisibility(visible ? View.VISIBLE : View.GONE);
                if (visible) {
                    capsuleBackdropBlur.requestRefresh();
                }
                return;
            }
            if (visible) {
                if (getVisibility() != View.VISIBLE) {
                    setTranslationY(hideY);
                    setAlpha(0f);
                    setVisibility(View.VISIBLE);
                }
                animate()
                        .translationY(0f)
                        .alpha(1f)
                        .setDuration(260L)
                        .setInterpolator(M3eMotion.expressiveSpatial())
                        .setListener(new AnimatorListenerAdapter() {
                            private boolean done;

                            private void finish() {
                                if (done) {
                                    return;
                                }
                                done = true;
                                if (barIntendedVisible) {
                                    setTranslationY(0f);
                                    setAlpha(1f);
                                    setVisibility(View.VISIBLE);
                                    capsuleBackdropBlur.requestRefresh();
                                }
                                animate().setUpdateListener(null).setListener(null);
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                finish();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                finish();
                            }
                        })
                        .start();
            } else {
                if (getVisibility() == View.GONE) {
                    setTranslationY(hideY);
                    setAlpha(0f);
                    return;
                }
                animate()
                        .translationY(hideY)
                        .alpha(0f)
                        .setDuration(190L)
                        .setInterpolator(M3eMotion.defaultEffects())
                        .setListener(new AnimatorListenerAdapter() {
                            private boolean done;

                            private void finish() {
                                if (done) {
                                    return;
                                }
                                done = true;
                                if (!barIntendedVisible) {
                                    setTranslationY(hideY);
                                    setAlpha(0f);
                                    setVisibility(View.GONE);
                                }
                                animate().setUpdateListener(null).setListener(null);
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                finish();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                finish();
                            }
                        })
                        .start();
            }
        }

        private void cancelItemAnimators() {
            for (int i = 0; i < itemIcons.size(); i++) {
                ImageView iv = itemIcons.get(i);
                if (iv != null) {
                    iv.animate().setListener(null).cancel();
                }
            }
            for (int i = 0; i < itemLabels.size(); i++) {
                TextView tv = itemLabels.get(i);
                if (tv != null) {
                    tv.animate().setListener(null).cancel();
                }
            }
        }

        public void setOnFabActionListener(OnFabAction listener) {
            this.onFabAction = listener;
        }

        public void setOnFabMenuStateChangedListener(OnFabMenuStateChanged listener) {
            this.onFabMenuStateChanged = listener;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            Context ctx = getContext();
            int availW = MeasureSpec.getSize(widthMeasureSpec);
            DisplayMetrics dm = ctx.getResources() != null ? ctx.getResources().getDisplayMetrics() : null;
            boolean landscape = dm != null && dm.widthPixels > dm.heightPixels && dm.heightPixels < dp(ctx, 560);
            int targetOuterW = (availW > dp(ctx, 600)) ? dp(ctx, 560) : MATCH;
            int effOuterW = (targetOuterW == MATCH) ? availW : Math.min(availW, targetOuterW);
            boolean narrow = effOuterW > 0 && effOuterW < dp(ctx, 380);

            // Mutate LayoutParams fields directly without calling setLayoutParams() mid-measure.
            ViewGroup.LayoutParams oLp = outerRow.getLayoutParams();
            if (oLp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) oLp;
                flp.width = targetOuterW;
                flp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            }

            if (targetOuterW != lastOuterW || landscape != lastOuterLandscape || effOuterW != lastMeasuredAvailW) {
                lastOuterW = targetOuterW;
                lastOuterLandscape = landscape;
                lastMeasuredAvailW = effOuterW;

                int hPad = dp(ctx, narrow ? 8 : 10);
                int topPad = dp(ctx, landscape ? 8 : 18);
                int botPad = dp(ctx, landscape ? 6 : 8);
                int rowPad = dp(ctx, narrow ? 4 : 6);

                int fabTotalW = dp(ctx, 56) + dp(ctx, 8);
                int availInner = Math.max(0, effOuterW - hPad * 2 - fabTotalW - rowPad * 2);
                int inactiveCount = Math.max(0, items.size() - 1);
                int minInactiveTotal = inactiveCount * dp(ctx, 48);
                int padH = dp(ctx, narrow ? 8 : 12);
                int iconWrapW = dp(ctx, narrow ? 24 : 28);
                int labelGap = dp(ctx, narrow ? 4 : 6);
                int activeChrome = padH * 2 + iconWrapW + labelGap;
                int availForActive = Math.max(dp(ctx, 48), availInner - minInactiveTotal);
                int maxLabel = Math.min(dp(ctx, 108), Math.max(dp(ctx, 32), availForActive - activeChrome));

                activePadHPx = padH;
                activeMaxLabelPx = maxLabel;
                activeMinWPx = Math.min(dp(ctx, 84), availForActive);

                for (int i = 0; i < items.size(); i++) {
                    if (i < iconWraps.size()) {
                        ViewGroup.LayoutParams iwLp = iconWraps.get(i).getLayoutParams();
                        if (iwLp != null && iwLp.width != iconWrapW) {
                            iwLp.width = iconWrapW;
                            iwLp.height = iconWrapW;
                        }
                    }
                    if (i < itemLabels.size()) {
                        ViewGroup.LayoutParams tLp = itemLabels.get(i).getLayoutParams();
                        if (tLp instanceof LinearLayout.LayoutParams) {
                            ((LinearLayout.LayoutParams) tLp).leftMargin = labelGap;
                        }
                    }
                }

                // Defer padding/maxWidth/minimumWidth mutations out of onMeasure().
                pendingHPad = hPad;
                pendingTopPad = topPad;
                pendingBotPad = botPad;
                pendingRowPad = rowPad;
                pendingMaxLabel = maxLabel;
                pendingActivePadH = padH;
                pendingActiveMinW = activeMinWPx;
                if (!sizingPostScheduled) {
                    sizingPostScheduled = true;
                    post(applySizingRunnable);
                }
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            post(() -> {
                if (pillAnimator == null && pendingPreDraw == null) {
                    positionActivePill(selectedIndex, false);
                }
            });
        }

        @Override
        protected void onDetachedFromWindow() {
            if (sizingPostScheduled) {
                removeCallbacks(applySizingRunnable);
                sizingPostScheduled = false;
                lastMeasuredAvailW = -1;
            }
            if (hideOverlayRunnable != null) {
                removeCallbacks(hideOverlayRunnable);
                hideOverlayRunnable = null;
            }
            animate().setUpdateListener(null).setListener(null).cancel();
            if (pillAnimator != null) {
                pillAnimator.cancel();
                pillAnimator = null;
            }
            resetSlotTranslations();
            if (fabRadiusAnimator != null) {
                fabRadiusAnimator.cancel();
                fabRadiusAnimator = null;
            }
            if (fabColorAnimator != null) {
                fabColorAnimator.cancel();
                fabColorAnimator = null;
            }
            fabIcon.animate().setListener(null).cancel();
            cancelItemAnimators();
            clearPendingPreDraw();
            resetActiveItemVisuals(selectedIndex);
            if (selectedIndex >= 0 && selectedIndex < itemViews.size()) {
                View s = itemViews.get(selectedIndex);
                if (capsuleContainer.getWidth() > 0 && s.getWidth() > 0) {
                    float left = itemsRow.getLeft() + s.getLeft();
                    activePill.setSpan(left, left + s.getWidth(), 0f);
                }
            }
            super.onDetachedFromWindow();
        }

        private void clearPendingPreDraw() {
            if (pendingPreDraw != null && pendingPreDrawHost != null) {
                android.view.ViewTreeObserver vto = pendingPreDrawHost.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(pendingPreDraw);
                }
            }
            pendingPreDraw = null;
            pendingPreDrawHost = null;
        }

        public void attachMenuHost(ViewGroup host) {
            if (overlayRoot != null && overlayRoot.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlayRoot.getParent()).removeView(overlayRoot);
            }
            this.menuHost = host;
            this.overlayRoot = null;
        }

        public void setSystemBottomInsetPx(int px) {
            int clamped = Math.max(0, px);
            if (this.systemBottomInsetPx == clamped) {
                return;
            }
            this.systemBottomInsetPx = clamped;
            if (menuStack != null) {
                Context ctx = getContext();
                menuStack.setPadding(dp(ctx, 20), dp(ctx, 20), dp(ctx, 14), dp(ctx, 96) + clamped);
            }
        }

        public void setBadge(int index, int count) {
            if (index < 0 || index >= badgeViews.size()) {
                return;
            }
            badgeCounts.set(index, Math.max(0, count));
            TextView tv = badgeViews.get(index);
            if (count <= 0) {
                tv.setVisibility(View.GONE);
            } else {
                tv.setText(count > 99 ? "99+" : String.valueOf(count));
                tv.setTextColor(scheme.onError);
                tv.setBackground(M3eShapes.pill(scheme.error));
                tv.setVisibility(View.VISIBLE);
            }
            updateSlotContentDescription(index);
        }

        private void updateSlotContentDescription(int index) {
            if (index < 0 || index >= items.size() || index >= itemViews.size()) {
                return;
            }
            NavItem item = items.get(index);
            String label = item.label != null ? item.label : item.id;
            StringBuilder sb = new StringBuilder(label);
            sb.append(", ").append(String.format(Locale.US, TdtuM3eStrings.get("cd_tab_pos"),
                    index + 1, items.size()));
            int count = index < badgeCounts.size() ? badgeCounts.get(index) : 0;
            if (count > 0) {
                sb.append(", ").append(String.format(Locale.US, TdtuM3eStrings.get("cd_unread_count"), count));
            }
            itemViews.get(index).setContentDescription(sb.toString());
        }

        public int getSelectedIndex() {
            return selectedIndex;
        }

        public void setSelectedIndex(int index, boolean animate) {
            if (items.isEmpty()) {
                return;
            }
            int prev = this.selectedIndex;
            int clamped = Math.max(0, Math.min(items.size() - 1, index));
            // Host callback echoes setSelectedIndex(idx, true) after tap; never cancel the in-flight pill glide.
            if (shouldSkipRedundantSelection(prev, clamped, animate, pillAnimator != null || pendingPreDraw != null)) {
                return;
            }
            // Capture live pill span and slot positions BEFORE cancelling animations or switching layout params.
            float startLeft = activePill.getCurrentMin();
            float startRight = activePill.getCurrentMax();
            boolean hasStart = activePill.hasSpan();
            float[] prevVisualLefts = captureSlotVisualLefts();
            if (pillAnimator != null) {
                pillAnimator.cancel();
                pillAnimator = null;
            }
            resetSlotTranslations();

            this.selectedIndex = clamped;
            boolean willAnimate = animate && clamped != prev && M3eMotion.areAnimationsEnabled() && hasStart;
            int dir = clamped >= prev ? 1 : -1;
            refreshItemStyles(willAnimate, prev);
            positionActivePillWithStart(clamped, willAnimate, startLeft, startRight, hasStart, prevVisualLefts, dir);
        }

        public boolean isFabMenuOpen() {
            return fabMenuOpen;
        }

        public void toggleFabMenu() {
            if (fabMenuOpen) {
                closeFabMenu(true);
            } else {
                openFabMenu();
            }
        }

        private void ensureOverlay() {
            if (overlayRoot != null) {
                return;
            }
            ViewGroup host = menuHost;
            if (host == null && getContext() instanceof Activity) {
                host = ((Activity) getContext()).findViewById(android.R.id.content);
            }
            if (host == null) {
                return;
            }
            Context ctx = getContext();
            overlayRoot = new FrameLayout(ctx);
            overlayRoot.setVisibility(View.GONE);
            overlayRoot.setClickable(true);
            overlayRoot.setFocusable(true);
            overlayRoot.setElevation(dpF(ctx, 18f));

            overlayScrim = new View(ctx);
            M3eBlur.BlurSpec blurSpec = M3eBlur.currentSpec();
            overlayScrim.setBackgroundColor(M3eColorScheme.withAlpha(
                    scheme.scrim, scheme.isDark ? blurSpec.scrimAlphaDark : blurSpec.scrimAlphaLight));
            overlayScrim.setClickable(true);
            overlayScrim.setContentDescription(TdtuM3eStrings.get("cd_close_quick_actions"));
            overlayScrim.setOnClickListener(v -> closeFabMenu(true));
            overlayRoot.addView(overlayScrim, new FrameLayout.LayoutParams(MATCH, MATCH));

            menuScroll = new MaxHeightScrollView(ctx, 0.72f);
            menuScroll.setVerticalScrollBarEnabled(false);
            menuScroll.setVerticalFadingEdgeEnabled(true);
            menuScroll.setFadingEdgeLength(dp(ctx, 20));
            menuStack = col(ctx);
            menuStack.setGravity(Gravity.END);
            menuStack.setPadding(dp(ctx, 20), dp(ctx, 20), dp(ctx, 14), dp(ctx, 96) + systemBottomInsetPx);
            menuScroll.addView(menuStack, new FrameLayout.LayoutParams(WRAP, WRAP));
            FrameLayout.LayoutParams msLp = new FrameLayout.LayoutParams(WRAP, WRAP);
            msLp.gravity = Gravity.BOTTOM | Gravity.END;
            overlayRoot.addView(menuScroll, msLp);

            host.addView(overlayRoot, new ViewGroup.LayoutParams(MATCH, MATCH));
            rebuildFabMenuItems();
        }

        private void rebuildFabMenuItems() {
            if (menuStack == null) {
                return;
            }
            Context ctx = getContext();
            menuStack.removeAllViews();
            for (int i = 0; i < fabActions.size(); i++) {
                final FabAction action = fabActions.get(i);
                LinearLayout pill = hRow(ctx);
                pill.setMinimumHeight(dp(ctx, 50));
                pill.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 20), dp(ctx, 12));
                pill.setElevation(dpF(ctx, 8f));
                pill.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 36)),
                        M3eBlur.createGlassBackground(ctx, scheme, scheme.surfaceContainerHighest, 99f, true),
                        M3eShapes.pill(Color.WHITE)
                ));
                ImageView iv = new ImageView(ctx);
                iv.setImageDrawable(M3eIcons.get(ctx, action.icon, 20f, scheme.primary));
                pill.addView(iv, marginLp(dp(ctx, 20), dp(ctx, 20), 0, 0, dp(ctx, 12), 0));

                TextView tv = M3eTypography.text(ctx, action.label, M3eTypography.Role.LABEL_LARGE, scheme.onSurface);
                pill.addView(tv, wrapWrap());

                M3eMotion.attachSpringPress(pill, 0.94f);
                pill.setOnClickListener(v -> {
                    closeFabMenu(true);
                    if (onFabAction != null) {
                        onFabAction.onAction(action.id);
                    }
                });
                LinearLayout.LayoutParams pLp = marginLp(WRAP, WRAP, 0, 0, 0, dp(ctx, 10));
                pLp.gravity = Gravity.END;
                menuStack.addView(pill, pLp);
            }
        }

        public void openFabMenu() {
            if (fabMenuOpen) {
                return;
            }
            if (hideOverlayRunnable != null) {
                removeCallbacks(hideOverlayRunnable);
                hideOverlayRunnable = null;
            }
            ensureOverlay();
            if (overlayRoot == null) {
                return;
            }
            fabMenuOpen = true;
            capsuleContainer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            fabContainer.setContentDescription(TdtuM3eStrings.get("cd_close_quick_actions"));
            if (onFabMenuStateChanged != null) {
                onFabMenuStateChanged.onChanged(true);
            }
            overlayRoot.setVisibility(View.VISIBLE);
            overlayRoot.bringToFront();
            bringToFront();

            float openRadius = dpF(getContext(), 28f);
            if (M3eMotion.areAnimationsEnabled()) {
                overlayScrim.animate().cancel();
                overlayScrim.setAlpha(0f);
                overlayScrim.animate().alpha(1f).setDuration(220L)
                        .setInterpolator(M3eMotion.defaultEffects()).start();
                animateFabStyle(scheme.tertiary, scheme.onTertiary, openRadius, 45f, true);

                List<View> children = new ArrayList<>();
                for (int i = menuStack.getChildCount() - 1; i >= 0; i--) {
                    children.add(menuStack.getChildAt(i));
                }
                M3eMotion.staggerEntrance(children, 20L, 42L);
            } else {
                overlayScrim.setAlpha(1f);
                animateFabStyle(scheme.tertiary, scheme.onTertiary, openRadius, 45f, false);
                for (int i = 0; i < menuStack.getChildCount(); i++) {
                    View c = menuStack.getChildAt(i);
                    c.setAlpha(1f);
                    c.setTranslationY(0f);
                    c.setScaleX(1f);
                    c.setScaleY(1f);
                }
            }
            if (menuStack != null && menuStack.getChildCount() > 0) {
                View firstItem = menuStack.getChildAt(0);
                firstItem.post(() -> firstItem.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED));
            }
        }

        public void closeFabMenu(boolean animate) {
            if (!fabMenuOpen && (overlayRoot == null || overlayRoot.getVisibility() != View.VISIBLE)) {
                return;
            }
            if (hideOverlayRunnable != null) {
                removeCallbacks(hideOverlayRunnable);
                hideOverlayRunnable = null;
            }
            boolean wasOpen = fabMenuOpen;
            fabMenuOpen = false;
            capsuleContainer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            fabContainer.setContentDescription(TdtuM3eStrings.get("cd_quick_actions"));
            if (wasOpen && onFabMenuStateChanged != null) {
                onFabMenuStateChanged.onChanged(false);
            }
            float restR = dpF(getContext(), 18f);
            boolean doAnim = animate && M3eMotion.areAnimationsEnabled();
            animateFabStyle(scheme.tertiaryContainer, scheme.onTertiaryContainer, restR, 0f, doAnim);
            if (!doAnim) {
                if (overlayRoot != null) {
                    overlayRoot.setVisibility(View.GONE);
                }
                if (wasOpen) {
                    fabContainer.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);
                }
                return;
            }
            if (overlayRoot != null && overlayScrim != null) {
                overlayScrim.animate().cancel();
                overlayScrim.animate().alpha(0f).setDuration(180L)
                        .setInterpolator(M3eMotion.defaultEffects()).start();
                if (menuStack != null) {
                    for (int i = 0; i < menuStack.getChildCount(); i++) {
                        View c = menuStack.getChildAt(i);
                        c.animate().alpha(0f).translationY(dpF(getContext(), 14f)).scaleX(0.92f).scaleY(0.92f)
                                .setDuration(160L).start();
                    }
                }
                hideOverlayRunnable = () -> {
                    hideOverlayRunnable = null;
                    if (!fabMenuOpen && overlayRoot != null) {
                        overlayRoot.setVisibility(View.GONE);
                    }
                };
                postDelayed(hideOverlayRunnable, 190L);
                if (wasOpen) {
                    fabContainer.post(() -> fabContainer.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED));
                }
            }
        }

        private void animateFabStyle(
                int targetBgColor,
                int targetIconColor,
                float targetRadiusPx,
                float targetRotation,
                boolean animate
        ) {
            if (fabRadiusAnimator != null) {
                fabRadiusAnimator.cancel();
                fabRadiusAnimator = null;
            }
            if (fabColorAnimator != null) {
                fabColorAnimator.cancel();
                fabColorAnimator = null;
            }
            fabIcon.animate().cancel();

            currentFabIconColor = targetIconColor;
            fabIcon.setImageDrawable(M3eIcons.get(getContext(), M3eIcons.Icon.PLUS, 24f, targetIconColor));
            fabRipple.setColor(ColorStateList.valueOf(M3eColorScheme.withAlpha(targetIconColor, 40)));

            if (!animate || !M3eMotion.areAnimationsEnabled()) {
                currentFabRadiusPx = targetRadiusPx;
                fabBg.setCornerRadius(Math.max(0f, targetRadiusPx));
                currentFabColor = targetBgColor;
                fabBg.setColor(targetBgColor);
                fabIcon.setRotation(targetRotation);
                return;
            }

            fabRadiusAnimator = M3eMotion.animateFloat(
                    currentFabRadiusPx, targetRadiusPx, 280L, M3eMotion.bouncyFab(),
                    r -> {
                        currentFabRadiusPx = r;
                        fabBg.setCornerRadius(Math.max(0f, r));
                    },
                    () -> fabRadiusAnimator = null
            );
            final int startBg = currentFabColor;
            fabColorAnimator = M3eMotion.animateFloat(
                    0f, 1f, 240L, M3eMotion.defaultEffects(),
                    t -> {
                        float k = Math.max(0f, Math.min(1f, t));
                        currentFabColor = M3eColorScheme.blendArgb(startBg, targetBgColor, k);
                        fabBg.setColor(currentFabColor);
                    },
                    () -> {
                        fabColorAnimator = null;
                        currentFabColor = targetBgColor;
                        fabBg.setColor(targetBgColor);
                    }
            );
            fabIcon.animate()
                    .rotation(targetRotation)
                    .setDuration(280L)
                    .setInterpolator(targetRotation != 0f ? M3eMotion.bouncyFab() : M3eMotion.defaultSpatial())
                    .start();
        }

        public void updateTheme(M3eColorScheme newScheme) {
            if (newScheme == null) {
                return;
            }
            this.scheme = newScheme;
            // Apply vertical fade scrim directly as background of this WRAP_CONTENT bar so it
            // never inflates measured height to MATCH_PARENT and covers any host bottom inset.
            boolean blurEnabled = M3eBlur.isEnabled();
            GradientDrawable scrimGrad = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    blurEnabled
                            ? new int[]{
                                    M3eColorScheme.withAlpha(scheme.background, 0),
                                    M3eColorScheme.withAlpha(scheme.background, 72),
                                    M3eColorScheme.withAlpha(scheme.background, 160)
                            }
                            : new int[]{
                                    M3eColorScheme.withAlpha(scheme.background, 0),
                                    M3eColorScheme.withAlpha(scheme.background, 165),
                                    M3eColorScheme.withAlpha(scheme.background, 245)
                            }
            );
            setBackground(scrimGrad);
            if (blurEnabled) {
                capsuleContainer.setBackground(null);
                capsuleBackdropBlur.updateStyle(scheme, scheme.surfaceContainerHighest, 32f, true);
            } else {
                capsuleBackdropBlur.updateStyle(scheme, scheme.surfaceContainerHighest, 32f, true);
                capsuleContainer.setBackground(M3eBlur.createGlassBackground(
                        getContext(), scheme, scheme.surfaceContainerHighest, 32f, true));
            }
            activePill.setColor(scheme.primary, M3eColorScheme.withAlpha(scheme.onPrimary, scheme.isDark ? 36 : 28));

            if (pillAnimator != null) {
                pillAnimator.cancel();
                pillAnimator = null;
            }
            resetSlotTranslations();
            if (fabRadiusAnimator != null) {
                fabRadiusAnimator.cancel();
                fabRadiusAnimator = null;
            }
            if (fabColorAnimator != null) {
                fabColorAnimator.cancel();
                fabColorAnimator = null;
            }
            currentFabColor = fabMenuOpen ? scheme.tertiary : scheme.tertiaryContainer;
            currentFabIconColor = fabMenuOpen ? scheme.onTertiary : scheme.onTertiaryContainer;
            currentFabRadiusPx = dpF(getContext(), fabMenuOpen ? 28f : 18f);
            fabBg.setColor(currentFabColor);
            fabBg.setCornerRadius(currentFabRadiusPx);
            fabRipple.setColor(ColorStateList.valueOf(M3eColorScheme.withAlpha(currentFabIconColor, 40)));
            fabIcon.setImageDrawable(M3eIcons.get(getContext(), M3eIcons.Icon.PLUS, 24f, currentFabIconColor));
            fabIcon.setRotation(fabMenuOpen ? 45f : 0f);
            fabContainer.setContentDescription(TdtuM3eStrings.get(
                    fabMenuOpen ? "cd_close_quick_actions" : "cd_quick_actions"));

            refreshItemStyles(false, -1);
            post(() -> {
                if (pillAnimator == null && pendingPreDraw == null) {
                    positionActivePill(selectedIndex, false);
                }
            });
            for (int i = 0; i < badgeCounts.size(); i++) {
                setBadge(i, badgeCounts.get(i));
            }
            if (overlayScrim != null) {
                M3eBlur.BlurSpec blurSpec = M3eBlur.currentSpec();
                overlayScrim.setBackgroundColor(M3eColorScheme.withAlpha(
                        scheme.scrim, scheme.isDark ? blurSpec.scrimAlphaDark : blurSpec.scrimAlphaLight));
                overlayScrim.setContentDescription(TdtuM3eStrings.get("cd_close_quick_actions"));
            }
            if (menuStack != null) {
                rebuildFabMenuItems();
            }
        }

        private void refreshItemStyles(boolean fadeNewActiveLabel, int prevSelectedIndex) {
            Context ctx = getContext();
            int activePadH = activePadHPx > 0 ? activePadHPx : dp(ctx, 12);
            int inactivePadH = dp(ctx, 2);
            int activeMinW = activeMinWPx > 0 ? activeMinWPx : dp(ctx, 84);
            int inactiveMinW = dp(ctx, 48);
            int activeIconPx = dp(ctx, 21);
            int inactiveIconPx = dp(ctx, 22);
            boolean blurOn = M3eBlur.isEnabled();
            int inactiveIconColor = blurOn
                    ? M3eColorScheme.withAlpha(scheme.onSurface, scheme.isDark ? 220 : 230)
                    : scheme.onSurfaceVariant;

            for (int i = 0; i < items.size(); i++) {
                boolean active = (i == selectedIndex);
                NavItem item = items.get(i);
                LinearLayout slot = itemViews.get(i);
                ImageView iv = itemIcons.get(i);
                TextView tv = itemLabels.get(i);
                RippleDrawable ripple = slotRipples.get(i);

                slot.setSelected(active);
                ripple.setColor(ColorStateList.valueOf(M3eColorScheme.withAlpha(
                        active ? scheme.onPrimary : scheme.onSurface,
                        active ? 36 : 26
                )));

                LinearLayout.LayoutParams targetLp;
                ViewGroup.LayoutParams curLp = slot.getLayoutParams();
                if (active) {
                    if (curLp instanceof LinearLayout.LayoutParams
                            && curLp.width == WRAP && curLp.height == MATCH
                            && ((LinearLayout.LayoutParams) curLp).weight == 0f) {
                        targetLp = null;
                    } else {
                        targetLp = new LinearLayout.LayoutParams(WRAP, MATCH);
                    }
                    slot.setMinimumWidth(activeMinW);
                    slot.setPadding(activePadH, 0, activePadH, 0);
                    iv.setImageDrawable(M3eIcons.getFilled(ctx, item.icon, 21f, scheme.onPrimary));
                    ViewGroup.LayoutParams ivLp = iv.getLayoutParams();
                    if (ivLp.width != activeIconPx || ivLp.height != activeIconPx) {
                        ivLp.width = activeIconPx;
                        ivLp.height = activeIconPx;
                        iv.setLayoutParams(ivLp);
                    }
                    if (activeMaxLabelPx > 0) {
                        tv.setMaxWidth(activeMaxLabelPx);
                    }
                    tv.setTextColor(scheme.onPrimary);
                    tv.setTypeface(M3eTypography.typeface(800));
                    tv.setVisibility(View.VISIBLE);
                    iv.animate().setListener(null).cancel();
                    tv.animate().setListener(null).cancel();
                    if (fadeNewActiveLabel && i != prevSelectedIndex) {
                        iv.setAlpha(1f);
                        tv.setAlpha(0f);
                        tv.setScaleX(0.90f);
                        tv.setTranslationX(-(selectedIndex >= prevSelectedIndex ? 1 : -1) * dpF(ctx, 10f));
                    } else {
                        resetActiveItemVisuals(i);
                    }
                } else {
                    if (curLp instanceof LinearLayout.LayoutParams
                            && curLp.width == 0 && curLp.height == MATCH
                            && ((LinearLayout.LayoutParams) curLp).weight == 1f) {
                        targetLp = null;
                    } else {
                        targetLp = new LinearLayout.LayoutParams(0, MATCH, 1f);
                    }
                    slot.setMinimumWidth(inactiveMinW);
                    slot.setPadding(inactivePadH, 0, inactivePadH, 0);
                    iv.animate().setListener(null).cancel();
                    iv.setTranslationX(0f);
                    iv.setTranslationY(0f);
                    iv.setRotation(0f);
                    if (fadeNewActiveLabel && i == prevSelectedIndex && M3eMotion.areAnimationsEnabled()) {
                        iv.setScaleX(1.10f);
                        iv.setScaleY(1.10f);
                        iv.setAlpha(0.65f);
                        iv.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .alpha(1f)
                                .setDuration(200L)
                                .setInterpolator(M3eMotion.defaultEffects())
                                .start();
                    } else {
                        iv.setScaleX(1f);
                        iv.setScaleY(1f);
                        iv.setAlpha(1f);
                    }
                    iv.setImageDrawable(M3eIcons.get(ctx, item.icon, 22f, inactiveIconColor));
                    ViewGroup.LayoutParams ivLp = iv.getLayoutParams();
                    if (ivLp.width != inactiveIconPx || ivLp.height != inactiveIconPx) {
                        ivLp.width = inactiveIconPx;
                        ivLp.height = inactiveIconPx;
                        iv.setLayoutParams(ivLp);
                    }
                    tv.animate().setListener(null).cancel();
                    tv.setVisibility(View.GONE);
                    tv.setAlpha(0f);
                    tv.setTranslationX(0f);
                }
                if (targetLp != null) {
                    slot.setLayoutParams(targetLp);
                }
                updateSlotContentDescription(i);
            }
            itemsRow.requestLayout();
        }

        private void resetActiveItemVisuals(int index) {
            if (index >= 0 && index < itemIcons.size()) {
                ImageView activeIv = itemIcons.get(index);
                activeIv.animate().setListener(null).cancel();
                activeIv.setTranslationX(0f);
                activeIv.setTranslationY(0f);
                activeIv.setRotation(0f);
                activeIv.setScaleX(1f);
                activeIv.setScaleY(1f);
                activeIv.setAlpha(1f);
            }
            if (index >= 0 && index < itemLabels.size()) {
                TextView activeTv = itemLabels.get(index);
                activeTv.animate().setListener(null).cancel();
                activeTv.setTranslationX(0f);
                activeTv.setScaleX(1f);
                activeTv.setAlpha(1f);
            }
        }

        private void resetSlotTranslations() {
            for (int i = 0; i < itemViews.size(); i++) {
                View s = itemViews.get(i);
                if (s != null) {
                    s.setTranslationX(0f);
                }
            }
        }

        private float[] captureSlotVisualLefts() {
            if (itemsRow.getWidth() <= 0 || itemViews.isEmpty()) {
                return null;
            }
            float[] lefts = new float[itemViews.size()];
            int rowLeft = itemsRow.getLeft();
            for (int i = 0; i < itemViews.size(); i++) {
                View s = itemViews.get(i);
                lefts[i] = rowLeft + s.getLeft() + s.getTranslationX();
            }
            return lefts;
        }

        private void positionActivePill(int index, boolean animate) {
            float startLeft = activePill.getCurrentMin();
            float startRight = activePill.getCurrentMax();
            boolean hasStart = activePill.hasSpan();
            positionActivePillWithStart(index, animate, startLeft, startRight, hasStart, null, 1);
        }

        private void positionActivePillWithStart(
                final int index,
                final boolean animate,
                final float startLeft,
                final float startRight,
                final boolean hasStart,
                final float[] prevVisualLefts,
                final int dir
        ) {
            int count = items.size();
            if (count == 0 || index < 0 || index >= itemViews.size()) {
                return;
            }
            if (pillAnimator != null) {
                pillAnimator.cancel();
                pillAnimator = null;
            }
            clearPendingPreDraw();

            final float pillH = dpF(getContext(), 56f);
            final View targetSlot = itemViews.get(index);

            if (!animate && capsuleContainer.getWidth() > 0 && targetSlot.getWidth() > 0
                    && !itemsRow.isLayoutRequested()) {
                float targetLeft = itemsRow.getLeft() + targetSlot.getLeft();
                float targetRight = targetLeft + targetSlot.getWidth();
                activePill.setSpan(targetLeft, targetRight, 0f);
                resetSlotTranslations();
                resetActiveItemVisuals(index);
                return;
            }

            itemsRow.requestLayout();
            android.view.ViewTreeObserver vto = itemsRow.getViewTreeObserver();
            if (vto == null || !vto.isAlive()) {
                return;
            }
            final boolean[] handled = new boolean[]{false};
            pendingPreDrawHost = itemsRow;
            pendingPreDraw = new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (handled[0]) {
                        return true;
                    }
                    handled[0] = true;
                    clearPendingPreDraw();
                    if (index < 0 || index >= itemViews.size() || index != selectedIndex) {
                        return true;
                    }
                    View slot = itemViews.get(index);
                    if (capsuleContainer.getWidth() <= 0 || slot.getWidth() <= 0) {
                        resetActiveItemVisuals(index);
                        return true;
                    }
                    final float targetLeft = itemsRow.getLeft() + slot.getLeft();
                    final float targetRight = targetLeft + slot.getWidth();
                    final float boundMin = itemsRow.getPaddingLeft();
                    final float boundMax = Math.max(boundMin + pillH, capsuleContainer.getWidth() - itemsRow.getPaddingRight());
                    if (animate && M3eMotion.areAnimationsEnabled() && hasStart && targetRight > targetLeft) {
                        if (pillAnimator != null) {
                            pillAnimator.cancel();
                        }
                        final float[] slotDeltas = new float[itemViews.size()];
                        if (prevVisualLefts != null && prevVisualLefts.length == itemViews.size()) {
                            int rowLeft = itemsRow.getLeft();
                            for (int i = 0; i < itemViews.size(); i++) {
                                slotDeltas[i] = prevVisualLefts[i] - (rowLeft + itemViews.get(i).getLeft());
                            }
                        }
                        // Paint frame 0 at the captured start geometry to prevent any single-frame jump.
                        activePill.setSpan(startLeft, startRight, 0f);
                        for (int i = 0; i < itemViews.size(); i++) {
                            itemViews.get(i).setTranslationX(slotDeltas[i]);
                        }
                        final TimeInterpolator spatial = M3eMotion.expressiveSpatial();
                        final ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
                        anim.setDuration(380L);
                        anim.setInterpolator(new LinearInterpolator());
                        anim.addUpdateListener(a -> {
                            float rawT = (float) a.getAnimatedValue();
                            float leadT = spatial.getInterpolation(computeLiquidLeadInput(rawT));
                            float trailT = spatial.getInterpolation(computeLiquidTrailInput(rawT));
                            float[] span = computeLiquidPillSpan(
                                    startLeft, startRight, targetLeft, targetRight,
                                    rawT, leadT, trailT, pillH, boundMin, boundMax);
                            activePill.setSpan(span[0], span[1], span[2]);
                            float slotT = spatial.getInterpolation(Math.min(1f, rawT / 0.85f));
                            for (int i = 0; i < itemViews.size(); i++) {
                                itemViews.get(i).setTranslationX(slotDeltas[i] * (1f - slotT));
                            }
                        });
                        anim.addListener(new AnimatorListenerAdapter() {
                            private boolean cancelled;

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                cancelled = true;
                                if (pillAnimator == anim) {
                                    pillAnimator = null;
                                }
                                resetSlotTranslations();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                if (pillAnimator == anim) {
                                    pillAnimator = null;
                                }
                                resetSlotTranslations();
                                if (!cancelled) {
                                    activePill.setSpan(targetLeft, targetRight, 0f);
                                }
                            }
                        });
                        pillAnimator = anim;
                        anim.start();

                        if (index < itemIcons.size()) {
                            ImageView activeIv = itemIcons.get(index);
                            activeIv.animate().setListener(null).cancel();
                            activeIv.setTranslationX(dir * dpF(getContext(), 6f));
                            activeIv.setTranslationY(0f);
                            activeIv.setScaleX(0.72f);
                            activeIv.setScaleY(0.72f);
                            activeIv.setRotation(-dir * 10f);
                            activeIv.setAlpha(1f);
                            activeIv.animate()
                                    .translationX(0f)
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .rotation(0f)
                                    .setDuration(320L)
                                    .setInterpolator(M3eMotion.bouncyFab())
                                    .start();
                        }
                        if (index < itemLabels.size()) {
                            TextView activeTv = itemLabels.get(index);
                            activeTv.animate().setListener(null).cancel();
                            activeTv.setTranslationX(-dir * dpF(getContext(), 10f));
                            activeTv.setScaleX(0.90f);
                            activeTv.setAlpha(0f);
                            activeTv.animate()
                                    .translationX(0f)
                                    .scaleX(1f)
                                    .alpha(1f)
                                    .setStartDelay(40L)
                                    .setDuration(240L)
                                    .setInterpolator(M3eMotion.expressiveSpatial())
                                    .start();
                        }
                        return true;
                    } else {
                        activePill.setSpan(targetLeft, targetRight, 0f);
                        resetSlotTranslations();
                        resetActiveItemVisuals(index);
                        return true;
                    }
                }
            };
            vto.addOnPreDrawListener(pendingPreDraw);
        }
    }

    // --- 2. ConnectedButtonGroup ---

    public static final class ConnectedButtonGroup extends LinearLayout {
        public interface OnItemSelected {
            void onSelected(int index, String label);
        }

        private final List<String> labels = new ArrayList<>();
        private final List<M3eIcons.Icon> icons = new ArrayList<>();
        private final List<LinearLayout> buttons = new ArrayList<>();
        private final List<GradientDrawable> buttonBgs = new ArrayList<>();
        private final List<ImageView> buttonIcons = new ArrayList<>();
        private final List<TextView> buttonTexts = new ArrayList<>();
        private final List<ValueAnimator> bgColorAnimators = new ArrayList<>();
        private final List<ValueAnimator> radiusAnimators = new ArrayList<>();
        private final List<Integer> currentColors = new ArrayList<>();
        private final List<float[]> currentRadii = new ArrayList<>();
        private final List<float[]> cornerArrays = new ArrayList<>();

        private M3eColorScheme scheme;
        private int selectedIndex = 0;
        private int tertiaryAccentIndex = -1;
        private OnItemSelected listener;

        public ConnectedButtonGroup(Context ctx, M3eColorScheme scheme) {
            super(ctx);
            this.scheme = scheme;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
        }

        private void cancelAnimators() {
            for (int i = 0; i < bgColorAnimators.size(); i++) {
                ValueAnimator a = bgColorAnimators.get(i);
                if (a != null) {
                    a.cancel();
                    bgColorAnimators.set(i, null);
                }
            }
            for (int i = 0; i < radiusAnimators.size(); i++) {
                ValueAnimator a = radiusAnimators.get(i);
                if (a != null) {
                    a.cancel();
                    radiusAnimators.set(i, null);
                }
            }
            for (int i = 0; i < buttons.size(); i++) {
                LinearLayout b = buttons.get(i);
                if (b != null) {
                    b.animate().setListener(null).cancel();
                }
            }
            for (int i = 0; i < buttonIcons.size(); i++) {
                ImageView iv = buttonIcons.get(i);
                if (iv != null) {
                    iv.animate().setListener(null).cancel();
                }
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            cancelAnimators();
            super.onDetachedFromWindow();
        }

        public void setOnSelectedListener(OnItemSelected listener) {
            this.listener = listener;
        }

        public void setItems(String[] labelArray) {
            List<String> list = new ArrayList<>();
            if (labelArray != null) {
                for (String s : labelArray) {
                    list.add(s);
                }
            }
            setItems(list, null);
        }

        public void setItems(List<String> labelList, List<M3eIcons.Icon> iconList) {
            cancelAnimators();
            labels.clear();
            icons.clear();
            buttons.clear();
            buttonBgs.clear();
            buttonIcons.clear();
            buttonTexts.clear();
            bgColorAnimators.clear();
            radiusAnimators.clear();
            currentColors.clear();
            currentRadii.clear();
            cornerArrays.clear();
            removeAllViews();

            if (labelList == null || labelList.isEmpty()) {
                return;
            }
            Context ctx = getContext();
            int gap = dp(ctx, 2);
            boolean compactFourPlus = labelList.size() >= 4;
            int hPad = dp(ctx, compactFourPlus ? 4 : 8);
            for (int i = 0; i < labelList.size(); i++) {
                final int idx = i;
                String lbl = labelList.get(i);
                M3eIcons.Icon ic = (iconList != null && i < iconList.size()) ? iconList.get(i) : null;
                labels.add(lbl);
                icons.add(ic);

                LinearLayout btn = hRow(ctx);
                btn.setGravity(Gravity.CENTER);
                btn.setMinimumHeight(dp(ctx, MIN_TOUCH_TARGET_DP));
                btn.setPadding(hPad, dp(ctx, 10), hPad, dp(ctx, 10));
                btn.setClickable(true);
                btn.setFocusable(true);
                btn.setContentDescription(lbl);
                btn.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                    @Override
                    public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                        super.onInitializeAccessibilityEvent(host, event);
                        event.setClassName("android.widget.Button");
                        event.setChecked(host.isSelected());
                    }

                    @Override
                    public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                        super.onInitializeAccessibilityNodeInfo(host, info);
                        info.setClassName("android.widget.Button");
                        info.setCheckable(true);
                        info.setChecked(host.isSelected());
                    }
                });

                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                btn.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                        bg,
                        null
                ));

                ImageView iv = null;
                if (ic != null) {
                    iv = new ImageView(ctx);
                    iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    int iconSz = dp(ctx, compactFourPlus ? 15 : 18);
                    int iconGap = dp(ctx, compactFourPlus ? 3 : 4);
                    btn.addView(iv, marginLp(iconSz, iconSz, 0, 0, iconGap, 0));
                }
                TextView tv = M3eTypography.text(ctx, lbl, M3eTypography.Role.LABEL_LARGE, scheme.onSurface);
                if (compactFourPlus) {
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                }
                tv.setGravity(Gravity.CENTER);
                tv.setMaxLines(2);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                btn.addView(tv, wrapWrap());

                M3eMotion.attachSpringPress(btn, 0.95f);
                btn.setOnClickListener(v -> {
                    setSelectedIndex(idx, true);
                    if (listener != null) {
                        listener.onSelected(idx, labels.get(idx));
                    }
                });

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1f);
                if (i > 0) {
                    lp.leftMargin = gap;
                }
                addView(btn, lp);
                buttons.add(btn);
                buttonBgs.add(bg);
                buttonIcons.add(iv);
                buttonTexts.add(tv);
                bgColorAnimators.add(null);
                radiusAnimators.add(null);
                currentColors.add(scheme.surfaceContainerHigh);
                currentRadii.add(new float[]{0f, 0f, 0f, 0f});
                cornerArrays.add(new float[8]);
            }
            selectedIndex = Math.max(0, Math.min(selectedIndex, labels.size() - 1));
            applyStyles(false, selectedIndex);
        }

        public int getSelectedIndex() {
            return selectedIndex;
        }

        public void setSelectedIndex(int index, boolean animate) {
            if (labels.isEmpty()) {
                return;
            }
            int prev = this.selectedIndex;
            this.selectedIndex = Math.max(0, Math.min(labels.size() - 1, index));
            applyStyles(animate, prev);
        }

        public void setTertiaryAccentIndex(int index) {
            this.tertiaryAccentIndex = index;
            if (!buttons.isEmpty()) {
                applyStyles(false, selectedIndex);
            }
        }

        public void updateTheme(M3eColorScheme newScheme) {
            if (newScheme == null) {
                return;
            }
            cancelAnimators();
            this.scheme = newScheme;
            applyStyles(false, selectedIndex);
        }

        private void applyStyles(boolean animate, int previousIndex) {
            int n = buttons.size();
            Context ctx = getContext();
            float outer = dpF(ctx, 99f);
            float inner = dpF(ctx, 8f);
            boolean shouldAnimate = animate && M3eMotion.areAnimationsEnabled() && selectedIndex != previousIndex;
            for (int i = 0; i < n; i++) {
                final int idx = i;
                boolean sel = (i == selectedIndex);
                boolean isTertiary = (i == tertiaryAccentIndex);
                final GradientDrawable bg = buttonBgs.get(i);
                final int targetColor = isTertiary
                        ? (sel ? scheme.tertiary : scheme.tertiaryContainer)
                        : (sel ? scheme.primaryContainer : scheme.surfaceContainerHigh);
                if (isTertiary && !sel) {
                    bg.setStroke(Math.max(1, dp(ctx, 1)), M3eColorScheme.withAlpha(scheme.tertiary, 120));
                } else {
                    bg.setStroke(0, 0);
                }
                final float tl;
                final float tr;
                final float br;
                final float bl;
                if (sel || n == 1) {
                    tl = outer;
                    tr = outer;
                    br = outer;
                    bl = outer;
                } else {
                    tl = (i == 0) ? outer : inner;
                    bl = (i == 0) ? outer : inner;
                    tr = (i == n - 1) ? outer : inner;
                    br = (i == n - 1) ? outer : inner;
                }

                ValueAnimator oldColorAnim = bgColorAnimators.get(i);
                if (oldColorAnim != null) {
                    oldColorAnim.cancel();
                    bgColorAnimators.set(i, null);
                }
                ValueAnimator oldRadiusAnim = radiusAnimators.get(i);
                if (oldRadiusAnim != null) {
                    oldRadiusAnim.cancel();
                    radiusAnimators.set(i, null);
                }

                if (shouldAnimate && (i == selectedIndex || i == previousIndex)) {
                    final int startColor = currentColors.get(i);
                    bgColorAnimators.set(i, M3eMotion.animateFloat(
                            0f, 1f, 220L, M3eMotion.defaultEffects(),
                            t -> {
                                float k = Math.max(0f, Math.min(1f, t));
                                int c = M3eColorScheme.blendArgb(startColor, targetColor, k);
                                currentColors.set(idx, c);
                                bg.setColor(c);
                            },
                            () -> {
                                bgColorAnimators.set(idx, null);
                                currentColors.set(idx, targetColor);
                                bg.setColor(targetColor);
                            }
                    ));
                    final float[] curR = currentRadii.get(i);
                    final float stl = curR[0];
                    final float str = curR[1];
                    final float sbr = curR[2];
                    final float sbl = curR[3];
                    radiusAnimators.set(i, M3eMotion.animateFloat(
                            0f, 1f, 260L, M3eMotion.defaultSpatial(),
                            t -> {
                                float rtl = Math.max(0f, stl + (tl - stl) * t);
                                float rtr = Math.max(0f, str + (tr - str) * t);
                                float rbr = Math.max(0f, sbr + (br - sbr) * t);
                                float rbl = Math.max(0f, sbl + (bl - sbl) * t);
                                float[] arr = currentRadii.get(idx);
                                arr[0] = rtl;
                                arr[1] = rtr;
                                arr[2] = rbr;
                                arr[3] = rbl;
                                float[] c = cornerArrays.get(idx);
                                c[0] = rtl; c[1] = rtl;
                                c[2] = rtr; c[3] = rtr;
                                c[4] = rbr; c[5] = rbr;
                                c[6] = rbl; c[7] = rbl;
                                bg.setCornerRadii(c);
                            },
                            () -> {
                                radiusAnimators.set(idx, null);
                                float[] arr = currentRadii.get(idx);
                                arr[0] = tl;
                                arr[1] = tr;
                                arr[2] = br;
                                arr[3] = bl;
                                float[] c = cornerArrays.get(idx);
                                c[0] = tl; c[1] = tl;
                                c[2] = tr; c[3] = tr;
                                c[4] = br; c[5] = br;
                                c[6] = bl; c[7] = bl;
                                bg.setCornerRadii(c);
                            }
                    ));
                } else {
                    currentColors.set(i, targetColor);
                    bg.setColor(targetColor);
                    float[] arr = currentRadii.get(i);
                    arr[0] = tl;
                    arr[1] = tr;
                    arr[2] = br;
                    arr[3] = bl;
                    float[] c = cornerArrays.get(i);
                    c[0] = tl; c[1] = tl;
                    c[2] = tr; c[3] = tr;
                    c[4] = br; c[5] = br;
                    c[6] = bl; c[7] = bl;
                    bg.setCornerRadii(c);
                }

                int fg = isTertiary
                        ? (sel ? scheme.onTertiary : scheme.onTertiaryContainer)
                        : (sel ? scheme.onPrimaryContainer : scheme.onSurfaceVariant);
                TextView tv = buttonTexts.get(i);
                tv.setTextColor(fg);
                tv.setTypeface(M3eTypography.typeface(sel ? 800 : (isTertiary ? 700 : 600)));
                ImageView iv = buttonIcons.get(i);
                if (iv != null && icons.get(i) != null) {
                    float iconDp = n >= 4 ? 15f : 18f;
                    iv.setImageDrawable(sel
                            ? M3eIcons.getFilled(ctx, icons.get(i), iconDp, fg)
                            : M3eIcons.get(ctx, icons.get(i), iconDp, fg));
                }
                View b = buttons.get(i);
                b.setSelected(sel);
                b.animate().setListener(null).cancel();
                if (sel && shouldAnimate) {
                    b.setScaleX(0.95f);
                    b.setScaleY(0.95f);
                    b.animate().scaleX(1f).scaleY(1f).setDuration(260L)
                            .setInterpolator(M3eMotion.bouncyFab()).start();
                    if (iv != null) {
                        iv.animate().setListener(null).cancel();
                        iv.setScaleX(0.78f);
                        iv.setScaleY(0.78f);
                        iv.animate().scaleX(1f).scaleY(1f).setDuration(280L)
                                .setInterpolator(M3eMotion.bouncyFab()).start();
                    }
                } else {
                    b.setScaleX(1f);
                    b.setScaleY(1f);
                    if (iv != null) {
                        iv.animate().setListener(null).cancel();
                        iv.setScaleX(1f);
                        iv.setScaleY(1f);
                    }
                }
            }
        }
    }

    // --- 3. SplitButton ---

    public static final class SplitButton extends LinearLayout {
        public enum Variant {
            PRIMARY,
            TONAL,
            SURFACE
        }

        private final LinearLayout leadingBtn;
        private final FrameLayout trailingBtn;
        private final ImageView leadingIcon;
        private final TextView labelView;
        private final ImageView chevronView;
        private M3eColorScheme scheme;
        private Variant variant = Variant.TONAL;
        private M3eIcons.Icon iconSpec;
        private boolean menuExpanded = false;

        public SplitButton(Context ctx, M3eColorScheme scheme, Variant variant, String text, M3eIcons.Icon icon) {
            super(ctx);
            this.scheme = scheme;
            this.variant = variant != null ? variant : Variant.TONAL;
            this.iconSpec = icon;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);

            leadingBtn = hRow(ctx);
            leadingBtn.setMinimumHeight(dp(ctx, MIN_TOUCH_TARGET_DP));
            leadingBtn.setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            leadingBtn.setClickable(true);
            leadingBtn.setFocusable(true);

            leadingIcon = new ImageView(ctx);
            if (icon != null) {
                leadingBtn.addView(leadingIcon, marginLp(dp(ctx, 18), dp(ctx, 18), 0, 0, dp(ctx, 8), 0));
            }
            labelView = M3eTypography.text(ctx, text, M3eTypography.Role.LABEL_LARGE, scheme.onPrimaryContainer);
            labelView.setMaxLines(2);
            labelView.setEllipsize(TextUtils.TruncateAt.END);
            leadingBtn.setContentDescription(text);
            labelView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            leadingBtn.addView(labelView, new LinearLayout.LayoutParams(WRAP, WRAP, 1f));
            M3eMotion.attachSpringPress(leadingBtn, 0.95f);

            trailingBtn = new FrameLayout(ctx);
            trailingBtn.setMinimumHeight(dp(ctx, MIN_TOUCH_TARGET_DP));
            trailingBtn.setMinimumWidth(dp(ctx, MIN_TOUCH_TARGET_DP));
            trailingBtn.setClickable(true);
            trailingBtn.setFocusable(true);
            trailingBtn.setContentDescription(TdtuM3eStrings.get("cd_more_options"));
            trailingBtn.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                    super.onInitializeAccessibilityEvent(host, event);
                    event.setClassName("android.widget.Button");
                }

                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Button");
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Api30StateDesc.set(info, menuExpanded ? "Expanded" : "Collapsed");
                    }
                }
            });
            chevronView = new ImageView(ctx);
            chevronView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams cvLp = new FrameLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18));
            cvLp.gravity = Gravity.CENTER;
            trailingBtn.addView(chevronView, cvLp);
            M3eMotion.attachSpringPress(trailingBtn, 0.92f);

            addView(leadingBtn, new LinearLayout.LayoutParams(WRAP, WRAP, 1f));
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 48));
            tLp.weight = 0f;
            tLp.leftMargin = dp(ctx, 2);
            addView(trailingBtn, tLp);

            updateTheme(scheme);
        }

        public void setText(String text) {
            labelView.setText(text != null ? text : "");
            leadingBtn.setContentDescription(text);
        }

        public void setOnPrimaryClick(OnClickListener listener) {
            leadingBtn.setOnClickListener(listener);
        }

        public void setOnMenuClick(OnClickListener listener) {
            trailingBtn.setOnClickListener(listener);
        }

        public void setMenuExpanded(boolean expanded, boolean animate) {
            this.menuExpanded = expanded;
            float deg = expanded ? 180f : 0f;
            if (animate && M3eMotion.areAnimationsEnabled()) {
                chevronView.animate().rotation(deg).setDuration(260L)
                        .setInterpolator(M3eMotion.defaultSpatial()).start();
            } else {
                chevronView.setRotation(deg);
            }
        }

        public void updateTheme(M3eColorScheme newScheme) {
            if (newScheme == null) {
                return;
            }
            this.scheme = newScheme;
            int bg;
            int fg;
            if (variant == Variant.PRIMARY) {
                bg = scheme.primary;
                fg = scheme.onPrimary;
            } else if (variant == Variant.SURFACE) {
                bg = scheme.surfaceContainerHigh;
                fg = scheme.onSurface;
            } else {
                bg = scheme.primaryContainer;
                fg = scheme.onPrimaryContainer;
            }
            int rip = M3eColorScheme.withAlpha(fg, 36);
            Context ctx = getContext();
            GradientDrawable lBg = M3eShapes.asymmetricRect(ctx, bg, 24f, 6f, 6f, 24f);
            GradientDrawable rBg = M3eShapes.asymmetricRect(ctx, bg, 6f, 24f, 24f, 6f);
            leadingBtn.setBackground(new RippleDrawable(ColorStateList.valueOf(rip), lBg, null));
            trailingBtn.setBackground(new RippleDrawable(ColorStateList.valueOf(rip), rBg, null));
            labelView.setTextColor(fg);
            if (iconSpec != null) {
                leadingIcon.setImageDrawable(M3eIcons.get(ctx, iconSpec, 18f, fg));
            }
            chevronView.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_DOWN, 18f, fg));
        }
    }

    // --- 4. WavyProgressView (LINEAR & CIRCULAR sine-wave indicators) ---

    public static final class WavyProgressView extends View {
        public enum Mode {
            LINEAR,
            CIRCULAR
        }

        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint indicatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path wavePath = new Path();
        private final RectF arcRect = new RectF();

        private Mode mode = Mode.LINEAR;
        private float progress = 0.6f;
        private boolean indeterminate = false;
        private float amplitudePx;
        private float wavelengthPx;
        private float thicknessPx;
        private float phase = 0f;
        private ValueAnimator phaseAnimator;

        public WavyProgressView(Context ctx) {
            this(ctx, Mode.LINEAR);
        }

        public WavyProgressView(Context ctx, Mode mode) {
            super(ctx);
            this.mode = mode != null ? mode : Mode.LINEAR;
            this.amplitudePx = dpF(ctx, 3.0f);
            this.wavelengthPx = dpF(ctx, 26.0f);
            this.thicknessPx = dpF(ctx, 4.0f);

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeCap(Paint.Cap.ROUND);
            trackPaint.setStrokeWidth(thicknessPx);
            trackPaint.setColor(0xFF2E3645);

            indicatorPaint.setStyle(Paint.Style.STROKE);
            indicatorPaint.setStrokeCap(Paint.Cap.ROUND);
            indicatorPaint.setStrokeJoin(Paint.Join.ROUND);
            indicatorPaint.setStrokeWidth(thicknessPx);
            indicatorPaint.setColor(0xFF9AC2FF);
        }

        public void applyScheme(M3eColorScheme scheme) {
            if (scheme == null) {
                return;
            }
            trackPaint.setColor(scheme.surfaceContainerHighest);
            indicatorPaint.setColor(scheme.primary);
            invalidate();
        }

        public void setMode(Mode mode) {
            this.mode = mode != null ? mode : Mode.LINEAR;
            invalidate();
        }

        public void setProgress(float progress) {
            this.progress = Math.max(0f, Math.min(1f, progress));
            updateAnimationState();
            invalidate();
        }

        public void setIndeterminate(boolean indeterminate) {
            this.indeterminate = indeterminate;
            updateAnimationState();
            invalidate();
        }

        public void setTrackColor(int color) {
            trackPaint.setColor(color);
            invalidate();
        }

        public void setIndicatorColor(int color) {
            indicatorPaint.setColor(color);
            invalidate();
        }

        public void setThicknessDp(float dpVal) {
            this.thicknessPx = Math.max(1f, dpF(getContext(), dpVal));
            trackPaint.setStrokeWidth(thicknessPx);
            indicatorPaint.setStrokeWidth(thicknessPx);
            invalidate();
        }

        public void setAmplitudeDp(float dpVal) {
            this.amplitudePx = Math.max(0f, dpF(getContext(), dpVal));
            invalidate();
        }

        public void setWavelengthDp(float dpVal) {
            this.wavelengthPx = Math.max(6f, dpF(getContext(), dpVal));
            invalidate();
        }

        public static boolean shouldAnimateWave(
                boolean indeterminate,
                float progress,
                boolean attached,
                boolean shown,
                boolean windowVisible,
                boolean animationsEnabled
        ) {
            return (indeterminate || progress > 0.005f)
                    && attached
                    && shown
                    && windowVisible
                    && animationsEnabled;
        }

        private void updateAnimationState() {
            boolean shouldRun = shouldAnimateWave(
                    indeterminate,
                    progress,
                    isAttachedToWindow(),
                    isShown(),
                    getWindowVisibility() == VISIBLE,
                    M3eMotion.areAnimationsEnabled()
            );
            if (shouldRun && phaseAnimator == null) {
                phaseAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
                phaseAnimator.setDuration(1400L);
                phaseAnimator.setRepeatCount(ValueAnimator.INFINITE);
                phaseAnimator.setInterpolator(new LinearInterpolator());
                phaseAnimator.addUpdateListener(a -> {
                    phase = (float) a.getAnimatedValue();
                    invalidate();
                });
                phaseAnimator.start();
            } else if (!shouldRun && phaseAnimator != null) {
                phaseAnimator.cancel();
                phaseAnimator = null;
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            updateAnimationState();
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            updateAnimationState();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            updateAnimationState();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (phaseAnimator != null) {
                phaseAnimator.cancel();
                phaseAnimator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth() - getPaddingLeft() - getPaddingRight();
            float h = getHeight() - getPaddingTop() - getPaddingBottom();
            if (w <= 0f || h <= 0f) {
                return;
            }
            if (mode == Mode.CIRCULAR) {
                drawCircular(canvas, w, h);
            } else {
                drawLinear(canvas, w, h);
            }
        }

        private void drawLinear(Canvas canvas, float w, float h) {
            float startX = getPaddingLeft() + thicknessPx * 0.5f;
            float endX = getPaddingLeft() + w - thicknessPx * 0.5f;
            float span = Math.max(1f, endX - startX);
            float cy = getPaddingTop() + h * 0.5f;
            float amp = Math.min(amplitudePx, Math.max(0f, (h - thicknessPx) * 0.45f));

            float segStart = indeterminate ? (float) ((Math.sin(phase - 0.8f) * 0.5f + 0.5f) * 0.65f) : 0f;
            float segEnd = indeterminate ? Math.min(1f, segStart + 0.35f) : progress;

            // Background straight track ahead of indicator.
            if (segEnd < 0.99f) {
                float gap = thicknessPx * 1.4f;
                float tx = Math.min(endX, startX + span * segEnd + gap);
                if (tx < endX) {
                    canvas.drawLine(tx, cy, endX, cy, trackPaint);
                }
            }
            if (segStart > 0.01f) {
                float gap = thicknessPx * 1.4f;
                float tx = Math.max(startX, startX + span * segStart - gap);
                if (tx > startX) {
                    canvas.drawLine(startX, cy, tx, cy, trackPaint);
                }
            }

            float x0 = startX + span * segStart;
            float x1 = startX + span * segEnd;
            if (x1 <= x0 + 0.5f) {
                return;
            }
            wavePath.reset();
            int steps = Math.max(20, (int) ((x1 - x0) / 3f));
            double k = (Math.PI * 2.0) / Math.max(8f, wavelengthPx);
            for (int i = 0; i <= steps; i++) {
                float x = x0 + ((x1 - x0) * i) / steps;
                float y = cy + (float) Math.sin(x * k - phase * 2.0f) * amp;
                if (i == 0) {
                    wavePath.moveTo(x, y);
                } else {
                    wavePath.lineTo(x, y);
                }
            }
            canvas.drawPath(wavePath, indicatorPaint);
        }

        private void drawCircular(Canvas canvas, float w, float h) {
            float cx = getPaddingLeft() + w * 0.5f;
            float cy = getPaddingTop() + h * 0.5f;
            float amp = Math.min(amplitudePx, Math.min(w, h) * 0.08f);
            float baseR = Math.min(w, h) * 0.5f - thicknessPx * 0.6f - amp;
            if (baseR <= 4f) {
                return;
            }
            arcRect.set(cx - baseR, cy - baseR, cx + baseR, cy + baseR);
            float startDeg = indeterminate ? (float) Math.toDegrees(phase) * 1.8f : -90f;
            float sweepDeg = indeterminate ? 220f : (360f * progress);

            // Track ring.
            if (sweepDeg < 355f) {
                float gap = 14f;
                canvas.drawArc(arcRect, startDeg + sweepDeg + gap, Math.max(0f, 360f - sweepDeg - gap * 2f), false, trackPaint);
            }
            if (sweepDeg <= 1f) {
                return;
            }
            wavePath.reset();
            int cycles = 8;
            int steps = Math.max(36, (int) (sweepDeg * 0.6f));
            for (int i = 0; i <= steps; i++) {
                float frac = (float) i / steps;
                double ang = Math.toRadians(startDeg + sweepDeg * frac);
                float r = baseR + (float) Math.sin(ang * cycles - phase * 2.0f) * amp;
                float x = cx + (float) Math.cos(ang) * r;
                float y = cy + (float) Math.sin(ang) * r;
                if (i == 0) {
                    wavePath.moveTo(x, y);
                } else {
                    wavePath.lineTo(x, y);
                }
            }
            canvas.drawPath(wavePath, indicatorPaint);
        }
    }

    // --- 5. MorphingLoadingView ---

    public static final class MorphingLoadingView extends View {
        private static final M3eShapes.ShapeType[] CYCLE = new M3eShapes.ShapeType[]{
                M3eShapes.ShapeType.COOKIE_4,
                M3eShapes.ShapeType.CLOVER_4,
                M3eShapes.ShapeType.SUNNY,
                M3eShapes.ShapeType.OVAL
        };

        private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shapePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shapePath = new Path();
        private final RectF innerRect = new RectF();

        private float animT = 0f;
        private ValueAnimator animator;

        public MorphingLoadingView(Context ctx) {
            super(ctx);
            badgePaint.setStyle(Paint.Style.FILL);
            badgePaint.setColor(0xFF0E4499);
            shapePaint.setStyle(Paint.Style.FILL);
            shapePaint.setColor(0xFFD9E6FF);
        }

        public void applyScheme(M3eColorScheme scheme) {
            if (scheme == null) {
                return;
            }
            badgePaint.setColor(scheme.primaryContainer);
            shapePaint.setColor(scheme.onPrimaryContainer);
            invalidate();
        }

        public void setColors(int badgeColor, int shapeColor) {
            badgePaint.setColor(badgeColor);
            shapePaint.setColor(shapeColor);
            invalidate();
        }

        private void updateAnim() {
            boolean run = isAttachedToWindow()
                    && isShown()
                    && getWindowVisibility() == VISIBLE
                    && M3eMotion.areAnimationsEnabled();
            if (run && animator == null) {
                animator = ValueAnimator.ofFloat(0f, CYCLE.length);
                animator.setDuration(2800L);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new LinearInterpolator());
                animator.addUpdateListener(a -> {
                    animT = (float) a.getAnimatedValue();
                    invalidate();
                });
                animator.start();
            } else if (!run && animator != null) {
                animator.cancel();
                animator = null;
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            updateAnim();
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            updateAnim();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            updateAnim();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float size = Math.min(getWidth(), getHeight());
            if (size <= 0f) {
                return;
            }
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float r = size * 0.48f;
            canvas.drawCircle(cx, cy, r, badgePaint);

            float innerR = r * 0.60f;
            innerRect.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR);
            int idx = ((int) Math.floor(animT)) % CYCLE.length;
            int next = (idx + 1) % CYCLE.length;
            float local = animT - (float) Math.floor(animT);
            float rotDeg = (animT / CYCLE.length) * 360f;
            M3eShapes.buildMorphedPath(CYCLE[idx], CYCLE[next], local, innerRect, rotDeg, shapePath);
            canvas.drawPath(shapePath, shapePaint);
        }
    }

    // --- 6. SegmentedListContainer ---

    public static final class SegmentedListContainer extends LinearLayout {
        private int fillColor;
        private int strokeColor = Color.TRANSPARENT;
        private float strokeDp = 0f;
        private int rippleColor = 0x22FFFFFF;
        private final int gapPx;

        public SegmentedListContainer(Context ctx) {
            super(ctx);
            setOrientation(VERTICAL);
            this.gapPx = dp(ctx, 2);
            this.fillColor = 0xFF1B212B;
        }

        public SegmentedListContainer(Context ctx, M3eColorScheme scheme) {
            this(ctx);
            applyScheme(scheme);
        }

        public void applyScheme(M3eColorScheme scheme) {
            if (scheme == null) {
                return;
            }
            this.fillColor = scheme.surfaceContainer;
            this.strokeColor = M3eColorScheme.withAlpha(scheme.outlineVariant, 90);
            this.strokeDp = 0.75f;
            this.rippleColor = M3eColorScheme.withAlpha(scheme.onSurface, 28);
            reapplyCorners();
        }

        public void addRow(View child, OnClickListener onClick) {
            if (child == null) {
                return;
            }
            if (onClick != null) {
                child.setClickable(true);
                child.setFocusable(true);
                child.setOnClickListener(onClick);
                M3eMotion.attachSpringPress(child, 0.985f);
            }
            LinearLayout.LayoutParams lp = child.getLayoutParams() instanceof LinearLayout.LayoutParams
                    ? (LinearLayout.LayoutParams) child.getLayoutParams()
                    : matchWrap();
            if (getChildCount() > 0) {
                lp.topMargin = gapPx;
            }
            addView(child, lp);
            int n = getChildCount();
            styleRow(child, n - 1, n);
            if (n >= 2) {
                styleRow(getChildAt(n - 2), n - 2, n);
            }
        }

        private void styleRow(View child, int index, int totalCount) {
            Context ctx = getContext();
            M3eShapes.SegPos pos;
            if (totalCount == 1) {
                pos = M3eShapes.SegPos.SINGLE;
            } else if (index == 0) {
                pos = M3eShapes.SegPos.TOP;
            } else if (index == totalCount - 1) {
                pos = M3eShapes.SegPos.BOTTOM;
            } else {
                pos = M3eShapes.SegPos.MIDDLE;
            }
            if (child.isClickable()) {
                child.setBackground(M3eShapes.segmentedRipple(
                        ctx, pos, fillColor, strokeColor, strokeDp, rippleColor));
            } else {
                child.setBackground(M3eShapes.segmentedDrawable(
                        ctx, pos, fillColor, strokeColor, strokeDp));
            }
            if (child.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) child.getLayoutParams();
                int targetMargin = (index == 0) ? 0 : gapPx;
                if (lp.topMargin != targetMargin) {
                    lp.topMargin = targetMargin;
                    child.setLayoutParams(lp);
                }
            }
        }

        public void reapplyCorners() {
            int n = getChildCount();
            for (int i = 0; i < n; i++) {
                styleRow(getChildAt(i), i, n);
            }
        }
    }

    // --- 7. ExpressiveSwitch (52x32dp thick track, expanding 16->24dp thumb with check/X) ---

    public static final class ExpressiveSwitch extends View {
        public interface OnCheckedChangeListener {
            void onCheckedChanged(ExpressiveSwitch sw, boolean checked);
        }

        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trackStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final Path iconPath = new Path();

        private final int trackW;
        private final int trackH;
        private final int touchH;
        private int trackOnColor = 0xFF9AC2FF;
        private int trackOffColor = 0xFF242B37;
        private int outlineColor = 0xFF8390A6;
        private int thumbOnColor = 0xFF002D6F;
        private int thumbOffColor = 0xFF8390A6;
        private int iconOnColor = 0xFF9AC2FF;
        private int iconOffColor = 0xFF242B37;

        private boolean checked = false;
        private float progress = 0f;
        private ValueAnimator animator;
        private OnCheckedChangeListener listener;

        public ExpressiveSwitch(Context ctx) {
            super(ctx);
            this.trackW = dp(ctx, 52);
            this.trackH = dp(ctx, 32);
            this.touchH = dp(ctx, MIN_TOUCH_TARGET_DP);
            trackPaint.setStyle(Paint.Style.FILL);
            trackStrokePaint.setStyle(Paint.Style.STROKE);
            trackStrokePaint.setStrokeWidth(dpF(ctx, 2.0f));
            thumbPaint.setStyle(Paint.Style.FILL);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            iconPaint.setStrokeWidth(dpF(ctx, 2.0f));

            setClickable(true);
            setFocusable(true);
            setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                    super.onInitializeAccessibilityEvent(host, event);
                    event.setClassName("android.widget.Switch");
                    event.setChecked(checked);
                }

                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Switch");
                    info.setCheckable(true);
                    info.setChecked(checked);
                }
            });
            setOnClickListener(v -> {
                boolean next = !checked;
                setChecked(next, true);
                if (listener != null) {
                    listener.onCheckedChanged(this, next);
                }
            });
        }

        public ExpressiveSwitch(Context ctx, M3eColorScheme scheme) {
            this(ctx);
            applyScheme(scheme);
        }

        public void applyScheme(M3eColorScheme scheme) {
            if (scheme == null) {
                return;
            }
            this.trackOnColor = scheme.primary;
            this.trackOffColor = scheme.surfaceContainerHighest;
            this.outlineColor = scheme.outline;
            this.thumbOnColor = scheme.onPrimary;
            this.thumbOffColor = scheme.outline;
            this.iconOnColor = scheme.primary;
            this.iconOffColor = scheme.surfaceContainerHighest;
            invalidate();
        }

        public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
            this.listener = listener;
        }

        public boolean isChecked() {
            return checked;
        }

        public void setChecked(boolean checked, boolean animate) {
            this.checked = checked;
            float target = checked ? 1f : 0f;
            if (animator != null) {
                animator.cancel();
            }
            if (!animate || !M3eMotion.areAnimationsEnabled()) {
                this.progress = target;
                invalidate();
                return;
            }
            animator = M3eMotion.animateFloat(progress, target, 280L, M3eMotion.bouncyFab(), p -> {
                this.progress = p;
                invalidate();
            }, null);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(
                    resolveSize(trackW + getPaddingLeft() + getPaddingRight(), widthMeasureSpec),
                    resolveSize(Math.max(trackH, touchH) + getPaddingTop() + getPaddingBottom(), heightMeasureSpec)
            );
        }

        @Override
        protected void onDetachedFromWindow() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float t = Math.max(0f, Math.min(1f, progress));
            float padL = getPaddingLeft();
            float padT = getPaddingTop();
            float left = padL + (getWidth() - padL - getPaddingRight() - trackW) * 0.5f;
            float top = padT + (getHeight() - padT - getPaddingBottom() - trackH) * 0.5f;
            trackRect.set(left, top, left + trackW, top + trackH);
            float rad = trackH * 0.5f;

            trackPaint.setColor(M3eColorScheme.blendArgb(trackOffColor, trackOnColor, t));
            canvas.drawRoundRect(trackRect, rad, rad, trackPaint);

            if (t < 0.99f) {
                trackStrokePaint.setColor(M3eColorScheme.withAlpha(outlineColor, Math.round(255 * (1f - t))));
                float inset = trackStrokePaint.getStrokeWidth() * 0.5f;
                canvas.drawRoundRect(
                        trackRect.left + inset, trackRect.top + inset,
                        trackRect.right - inset, trackRect.bottom - inset,
                        rad - inset, rad - inset,
                        trackStrokePaint
                );
            }

            float thumbR = dpF(getContext(), 8f + 4f * t); // 16dp off -> 24dp on
            float minCx = trackRect.left + trackH * 0.5f;
            float maxCx = trackRect.right - trackH * 0.5f;
            float cx = minCx + (maxCx - minCx) * t;
            float cy = trackRect.centerY();

            thumbPaint.setColor(M3eColorScheme.blendArgb(thumbOffColor, thumbOnColor, t));
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);

            if (t >= 0.55f) {
                float a = (t - 0.55f) / 0.45f;
                iconPaint.setColor(M3eColorScheme.withAlpha(iconOnColor, Math.round(255 * a)));
                float s = dpF(getContext(), 4.5f);
                iconPath.reset();
                iconPath.moveTo(cx - s, cy + s * 0.1f);
                iconPath.lineTo(cx - s * 0.2f, cy + s * 0.85f);
                iconPath.lineTo(cx + s * 1.1f, cy - s * 0.7f);
                canvas.drawPath(iconPath, iconPaint);
            } else if (t <= 0.45f) {
                float a = 1f - t / 0.45f;
                iconPaint.setColor(M3eColorScheme.withAlpha(iconOffColor, Math.round(220 * a)));
                float s = dpF(getContext(), 3.2f);
                canvas.drawLine(cx - s, cy - s, cx + s, cy + s, iconPaint);
                canvas.drawLine(cx + s, cy - s, cx - s, cy + s, iconPaint);
            }
        }
    }

    /** Makes a row that forwards its taps to {@code sw} read as that switch. */
    public static void applySwitchRowAccessibility(View row, final ExpressiveSwitch sw) {
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Switch");
                event.setChecked(sw.isChecked());
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(sw.isChecked());
            }
        });
    }

    public static TextView createPill(Context ctx, String text, int bgColor, int fgColor, boolean tabular) {
        TextView tv = tabular
                ? M3eTypography.tabularText(ctx, text, M3eTypography.Role.LABEL_SMALL, fgColor)
                : M3eTypography.text(ctx, text, M3eTypography.Role.LABEL_SMALL, fgColor);
        tv.setSingleLine(true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(ctx, 9), dp(ctx, 3), dp(ctx, 9), dp(ctx, 3));
        tv.setBackground(M3eShapes.pill(bgColor));
        return tv;
    }

    /**
     * Settings row with icon, title, value and chevron. The value is a pill, or with
     * {@code valueBelow} a line under the title, for long values. Its view goes to
     * {@code outValueView[0]}.
     */
    public static View buildValueRow(
            Context ctx,
            M3eColorScheme scheme,
            M3eIcons.Icon icon,
            int iconColor,
            String title,
            String subtitle,
            String valueText,
            TextView[] outValueView,
            boolean valueBelow
    ) {
        LinearLayout row = hRow(ctx);
        row.setMinimumHeight(dp(ctx, 58));
        row.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));

        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(M3eIcons.get(ctx, icon, 22f, iconColor));
        row.addView(iv, marginLp(dp(ctx, 22), dp(ctx, 22), 0, 0, dp(ctx, 14), 0));

        LinearLayout textCol = col(ctx);
        textCol.addView(
                M3eTypography.text(ctx, title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface),
                matchWrap()
        );
        if (subtitle != null && !subtitle.isEmpty()) {
            textCol.addView(
                    M3eTypography.text(ctx, subtitle, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant),
                    marginLp(MATCH, WRAP, 0, dp(ctx, 2), 0, 0)
            );
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        String value = valueText != null ? valueText : "";
        if (valueBelow) {
            outValueView[0] = M3eTypography.text(
                    ctx, value, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            textCol.addView(outValueView[0], marginLp(MATCH, WRAP, 0, dp(ctx, 2), 0, 0));
        } else {
            TextView valTv = createPill(ctx, value, scheme.surfaceContainerHighest, scheme.onSurface, false);
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int screenWidthDp = Math.round(dm.widthPixels / Math.max(0.5f, dm.density));
            valTv.setMaxWidth(dp(ctx, screenWidthDp < 380 ? 104 : 132));
            valTv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(valTv, marginLp(WRAP, WRAP, dp(ctx, 8), 0, 0, 0));
            outValueView[0] = valTv;
        }

        ImageView chev = new ImageView(ctx);
        chev.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
        row.addView(chev, marginLp(dp(ctx, 18), dp(ctx, 18), dp(ctx, 4), 0, 0, 0));
        return row;
    }

    // --- 8. ExpressiveSearchBar ---

    public static final class ExpressiveSearchBar extends LinearLayout {
        public interface OnQueryChange {
            void onQueryChanged(String query);
        }

        private final ImageView searchIcon;
        private final EditText input;
        private final ImageView clearBtn;
        private M3eColorScheme scheme;
        private OnQueryChange listener;

        public ExpressiveSearchBar(Context ctx, M3eColorScheme scheme, String hint) {
            super(ctx);
            this.scheme = scheme;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(ctx, 52));
            setPadding(dp(ctx, 16), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));

            searchIcon = new ImageView(ctx);
            addView(searchIcon, marginLp(dp(ctx, 20), dp(ctx, 20), 0, 0, dp(ctx, 10), 0));

            input = new EditText(ctx);
            input.setBackgroundColor(Color.TRANSPARENT);
            input.setSingleLine(true);
            input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            input.setHint(hint != null ? hint : "");
            M3eTypography.apply(input, M3eTypography.Role.BODY_LARGE, scheme.onSurface);
            input.setPadding(0, dp(ctx, 8), 0, dp(ctx, 8));
            addView(input, new LinearLayout.LayoutParams(0, WRAP, 1f));

            clearBtn = new ImageView(ctx);
            int cbSize = dp(ctx, 48);
            clearBtn.setPadding(dp(ctx, 15), dp(ctx, 15), dp(ctx, 15), dp(ctx, 15));
            clearBtn.setContentDescription(TdtuM3eStrings.get("cd_clear_search"));
            clearBtn.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                    super.onInitializeAccessibilityEvent(host, event);
                    event.setClassName("android.widget.Button");
                }

                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Button");
                }
            });
            clearBtn.setVisibility(View.GONE);
            clearBtn.setClickable(true);
            clearBtn.setFocusable(true);
            clearBtn.setOnClickListener(v -> input.setText(""));
            addView(clearBtn, new LinearLayout.LayoutParams(cbSize, cbSize));

            input.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String q = s != null ? s.toString() : "";
                    clearBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                    if (listener != null) {
                        listener.onQueryChanged(q);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });

            applyScheme(scheme);
        }

        public void setOnQueryChangeListener(OnQueryChange listener) {
            this.listener = listener;
        }

        public void setHint(String hint) {
            input.setHint(hint != null ? hint : "");
        }

        public void setQuery(String query) {
            input.setText(query != null ? query : "");
            input.setSelection(input.getText().length());
        }

        public void applyScheme(M3eColorScheme newScheme) {
            if (newScheme == null) {
                return;
            }
            this.scheme = newScheme;
            setBackground(M3eShapes.roundedRectWithStroke(
                    getContext(), scheme.surfaceContainerHigh, 28f, scheme.outlineVariant, 0.75f));
            searchIcon.setImageDrawable(M3eIcons.get(getContext(), M3eIcons.Icon.SEARCH, 20f, scheme.onSurfaceVariant));
            clearBtn.setImageDrawable(M3eIcons.get(getContext(), M3eIcons.Icon.CLOSE, 18f, scheme.onSurfaceVariant));
            input.setTextColor(scheme.onSurface);
            input.setHintTextColor(scheme.onSurfaceVariant);
        }
    }

    // --- 9. ExpressiveBarcodeView (Pure-Java Code-128B encoder + physical white surface) ---

    public static final class ExpressiveBarcodeView extends View {
        // Complete ISO/IEC 15417 Code-128 bar/space width patterns (indices 0..106).
        private static final String[] CODE128_PATTERNS = new String[]{
                "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312", "132212", "221213",
                "221312", "231212", "112232", "122132", "122231", "113222", "123122", "123221", "223211", "221132",
                "221231", "213212", "223112", "312131", "311222", "321122", "321221", "312212", "322112", "322211",
                "212123", "212321", "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
                "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121", "313121", "211331",
                "231131", "213113", "213311", "213131", "311123", "311321", "331121", "312113", "312311", "332111",
                "314111", "221411", "431111", "111224", "111422", "121124", "121421", "141122", "141221", "112214",
                "112412", "122114", "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
                "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112", "421211", "212141",
                "214121", "412121", "111143", "111341", "131141", "114113", "114311", "411113", "411311", "113141",
                "114131", "311141", "411131", "211412", "211214", "211232", "2331112"
        };

        private final Paint barPaint = new Paint();
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean[] modules;
        private String value = "";
        private boolean showLabel = true;

        public ExpressiveBarcodeView(Context ctx) {
            super(ctx);
            barPaint.setColor(Color.BLACK);
            barPaint.setStyle(Paint.Style.FILL);
            textPaint.setColor(0xFF1A1A1A);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(M3eTypography.typeface(600));
            textPaint.setFontFeatureSettings("tnum");
            textPaint.setTextSize(sp(ctx, 13f));
            setBackgroundColor(Color.WHITE);
        }

        public static String sanitizeCode128B(String raw) {
            if (raw == null) {
                return "";
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder(trimmed.length());
            for (int i = 0; i < trimmed.length(); i++) {
                char c = trimmed.charAt(i);
                if (c >= 32 && c <= 126) {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        public void setValue(String text) {
            this.value = sanitizeCode128B(text);
            this.modules = this.value.isEmpty() ? null : encodeCode128B(this.value);
            setContentDescription(this.value.isEmpty() ? null : this.value);
            invalidate();
        }

        public void setShowLabel(boolean show) {
            this.showLabel = show;
            invalidate();
        }

        /**
         * Encodes printable ASCII text (32..126) using Code-128B with Start B, mod-103 checksum,
         * Stop pattern, and 10-module quiet zones on both sides.
         */
        public static boolean[] encodeCode128B(String text) {
            String sanitized = sanitizeCode128B(text);
            if (sanitized.isEmpty()) {
                return new boolean[0];
            }
            List<Integer> codes = new ArrayList<>();
            int startCode = 104; // Start B
            codes.add(startCode);
            int checksum = startCode;
            int position = 1;
            for (int i = 0; i < sanitized.length(); i++) {
                char c = sanitized.charAt(i);
                int code = c - 32;
                codes.add(code);
                checksum += code * position;
                position++;
            }
            codes.add(checksum % 103);
            codes.add(106); // Stop

            int quiet = 10;
            int total = quiet * 2;
            for (int code : codes) {
                String pat = CODE128_PATTERNS[code];
                for (int j = 0; j < pat.length(); j++) {
                    total += (pat.charAt(j) - '0');
                }
            }
            boolean[] out = new boolean[total];
            int idx = quiet;
            for (int code : codes) {
                String pat = CODE128_PATTERNS[code];
                boolean isBar = true;
                for (int j = 0; j < pat.length(); j++) {
                    int width = pat.charAt(j) - '0';
                    for (int k = 0; k < width; k++) {
                        out[idx++] = isBar;
                    }
                    isBar = !isBar;
                }
            }
            return out;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.WHITE);
            if (modules == null || modules.length == 0) {
                return;
            }
            float padX = getPaddingLeft();
            float padY = getPaddingTop();
            float availW = getWidth() - padX - getPaddingRight();
            float availH = getHeight() - padY - getPaddingBottom();
            if (availW <= 0f || availH <= 0f) {
                return;
            }
            float labelSpace = (showLabel && !value.isEmpty()) ? dpF(getContext(), 20f) : 0f;
            float barH = Math.max(8f, availH - labelSpace);
            float modW = availW / modules.length;

            int i = 0;
            while (i < modules.length) {
                if (modules[i]) {
                    int j = i + 1;
                    while (j < modules.length && modules[j]) {
                        j++;
                    }
                    canvas.drawRect(padX + i * modW, padY, padX + j * modW, padY + barH, barPaint);
                    i = j;
                } else {
                    i++;
                }
            }
            if (showLabel && !value.isEmpty()) {
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float baseline = padY + barH + dpF(getContext(), 14f) - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(value, padX + availW * 0.5f, baseline, textPaint);
            }
        }
    }

    // --- 10. ExpressiveQrView (Pure-Java QR Code Versions 1..10, ECC-L/M, RS GF(256)) ---

    public static final class ExpressiveQrView extends View {
        // {ecPerBlock, g1Blocks, g1DataCw, g2Blocks, g2DataCw} for versions 1..10
        private static final int[][] EC_TABLE_L = new int[][]{
                {7, 1, 19, 0, 0},
                {10, 1, 34, 0, 0},
                {15, 1, 55, 0, 0},
                {20, 1, 80, 0, 0},
                {26, 1, 108, 0, 0},
                {18, 2, 68, 0, 0},
                {20, 2, 78, 0, 0},
                {24, 2, 97, 0, 0},
                {30, 2, 116, 0, 0},
                {18, 2, 68, 2, 69}
        };
        private static final int[][] EC_TABLE_M = new int[][]{
                {10, 1, 16, 0, 0},
                {16, 1, 28, 0, 0},
                {26, 1, 44, 0, 0},
                {18, 2, 32, 0, 0},
                {24, 2, 43, 0, 0},
                {16, 4, 27, 0, 0},
                {18, 4, 31, 0, 0},
                {22, 2, 38, 2, 39},
                {22, 3, 36, 2, 37},
                {26, 4, 43, 1, 44}
        };
        private static final int[][] ALIGN_POS = new int[][]{
                {},
                {6, 18},
                {6, 22},
                {6, 26},
                {6, 30},
                {6, 34},
                {6, 22, 38},
                {6, 24, 42},
                {6, 26, 46},
                {6, 28, 50}
        };

        private static final int[] GF_EXP = new int[512];
        private static final int[] GF_LOG = new int[256];
        static {
            int x = 1;
            for (int i = 0; i < 255; i++) {
                GF_EXP[i] = x;
                GF_LOG[x] = i;
                x <<= 1;
                if ((x & 0x100) != 0) {
                    x ^= 0x11D;
                }
            }
            for (int i = 255; i < 512; i++) {
                GF_EXP[i] = GF_EXP[i - 255];
            }
        }

        private final Paint darkPaint = new Paint();
        private boolean[][] matrix;
        private int quietZoneModules = 4;

        public ExpressiveQrView(Context ctx) {
            super(ctx);
            darkPaint.setColor(Color.BLACK);
            darkPaint.setStyle(Paint.Style.FILL);
            setBackgroundColor(Color.WHITE);
        }

        public void setValue(String text) {
            setValue(text, true);
        }

        public void setValue(String text, boolean useEccM) {
            this.matrix = (text == null || text.isEmpty()) ? null : encodeQrMatrix(text, useEccM);
            setContentDescription((text == null || text.isEmpty()) ? null : text);
            invalidate();
        }

        public void setQuietZoneModules(int modules) {
            this.quietZoneModules = Math.max(0, Math.min(8, modules));
            invalidate();
        }

        public static boolean[][] encodeQrMatrix(String text) {
            return encodeQrMatrix(text, true);
        }

        public static boolean[][] encodeQrMatrix(String text, boolean useEccM) {
            if (text == null || text.isEmpty()) {
                return new boolean[0][0];
            }
            byte[] dataBytes = text.getBytes(Charset.forName("UTF-8"));
            int[][] table = useEccM ? EC_TABLE_M : EC_TABLE_L;
            int version = -1;
            for (int v = 1; v <= 10; v++) {
                int[] spec = table[v - 1];
                int dataCw = spec[1] * spec[2] + spec[3] * spec[4];
                int ccBits = (v <= 9) ? 8 : 16;
                int totalBits = 4 + ccBits + dataBytes.length * 8;
                if (totalBits <= dataCw * 8) {
                    version = v;
                    break;
                }
            }
            if (version < 0) {
                // Fallback to ECC-L if ECC-M exceeded V10 capacity.
                if (useEccM) {
                    return encodeQrMatrix(text, false);
                }
                // Truncate safely on UTF-8 codepoint boundaries within V10 ECC-L capacity (271 bytes).
                dataBytes = truncateUtf8Bytes(dataBytes, 271);
                version = 10;
            }

            int[] spec = table[version - 1];
            int ecPerBlock = spec[0];
            int g1Blocks = spec[1];
            int g1Data = spec[2];
            int g2Blocks = spec[3];
            int g2Data = spec[4];
            int totalDataCw = g1Blocks * g1Data + g2Blocks * g2Data;

            // Build bit stream: Byte mode (0100), char count, data bytes, terminator, pad.
            int ccBits = (version <= 9) ? 8 : 16;
            boolean[] bits = new boolean[totalDataCw * 8];
            int bp = 0;
            bp = writeBits(bits, bp, 0b0100, 4);
            bp = writeBits(bits, bp, dataBytes.length, ccBits);
            for (byte b : dataBytes) {
                bp = writeBits(bits, bp, b & 0xFF, 8);
            }
            int term = Math.min(4, bits.length - bp);
            bp += term;
            while ((bp & 7) != 0 && bp < bits.length) {
                bp++;
            }
            byte[] codewords = new byte[totalDataCw];
            for (int i = 0; i < totalDataCw; i++) {
                int val = 0;
                for (int k = 0; k < 8; k++) {
                    val = (val << 1) | (bits[i * 8 + k] ? 1 : 0);
                }
                codewords[i] = (byte) val;
            }
            int bytePos = bp / 8;
            boolean alt = true;
            while (bytePos < totalDataCw) {
                codewords[bytePos++] = (byte) (alt ? 0xEC : 0x11);
                alt = !alt;
            }

            // Split into RS blocks and compute ECC.
            int totalBlocks = g1Blocks + g2Blocks;
            byte[][] dataBlocks = new byte[totalBlocks][];
            byte[][] eccBlocks = new byte[totalBlocks][];
            int offset = 0;
            for (int i = 0; i < totalBlocks; i++) {
                int len = (i < g1Blocks) ? g1Data : g2Data;
                byte[] block = new byte[len];
                System.arraycopy(codewords, offset, block, 0, len);
                offset += len;
                dataBlocks[i] = block;
                eccBlocks[i] = rsEncode(block, ecPerBlock);
            }

            // Interleave data codewords then ECC codewords.
            int maxDataLen = Math.max(g1Data, g2Data);
            byte[] finalStream = new byte[totalDataCw + totalBlocks * ecPerBlock];
            int fi = 0;
            for (int col = 0; col < maxDataLen; col++) {
                for (int b = 0; b < totalBlocks; b++) {
                    if (col < dataBlocks[b].length) {
                        finalStream[fi++] = dataBlocks[b][col];
                    }
                }
            }
            for (int col = 0; col < ecPerBlock; col++) {
                for (int b = 0; b < totalBlocks; b++) {
                    finalStream[fi++] = eccBlocks[b][col];
                }
            }

            int size = 17 + 4 * version;
            boolean[][] base = new boolean[size][size];
            boolean[][] reserved = new boolean[size][size];

            placeFinder(base, reserved, 0, 0);
            placeFinder(base, reserved, 0, size - 7);
            placeFinder(base, reserved, size - 7, 0);

            int[] aligns = ALIGN_POS[version - 1];
            for (int r : aligns) {
                for (int c : aligns) {
                    if (reserved[r][c]) {
                        continue;
                    }
                    placeAlignment(base, reserved, r, c);
                }
            }

            // Timing patterns.
            for (int i = 8; i < size - 8; i++) {
                boolean dark = (i % 2 == 0);
                if (!reserved[6][i]) {
                    base[6][i] = dark;
                    reserved[6][i] = true;
                }
                if (!reserved[i][6]) {
                    base[i][6] = dark;
                    reserved[i][6] = true;
                }
            }

            // Dark module.
            base[size - 8][8] = true;
            reserved[size - 8][8] = true;

            // Reserve format info cells.
            for (int i = 0; i <= 8; i++) {
                if (i != 6) {
                    reserved[8][i] = true;
                    reserved[i][8] = true;
                }
            }
            for (int i = 0; i < 8; i++) {
                reserved[8][size - 1 - i] = true;
            }
            for (int i = 0; i < 7; i++) {
                reserved[size - 1 - i][8] = true;
            }

            // Version info for V7..V10.
            if (version >= 7) {
                int vBits = computeVersionBits(version);
                for (int i = 0; i < 18; i++) {
                    boolean dark = ((vBits >>> i) & 1) == 1;
                    int a = i / 3;
                    int b = i % 3;
                    base[size - 11 + b][a] = dark;
                    reserved[size - 11 + b][a] = true;
                    base[a][size - 11 + b] = dark;
                    reserved[a][size - 11 + b] = true;
                }
            }

            // Zigzag data placement.
            int bitIdx = 0;
            int totalBitsAvail = finalStream.length * 8;
            boolean upward = true;
            for (int right = size - 1; right >= 1; right -= 2) {
                if (right == 6) {
                    right = 5;
                }
                for (int vert = 0; vert < size; vert++) {
                    int row = upward ? (size - 1 - vert) : vert;
                    for (int j = 0; j < 2; j++) {
                        int col = right - j;
                        if (reserved[row][col]) {
                            continue;
                        }
                        boolean bit = false;
                        if (bitIdx < totalBitsAvail) {
                            int byteV = finalStream[bitIdx >>> 3] & 0xFF;
                            bit = ((byteV >>> (7 - (bitIdx & 7))) & 1) == 1;
                            bitIdx++;
                        }
                        base[row][col] = bit;
                    }
                }
                upward = !upward;
            }

            // Try all 8 masks and pick lowest ISO/IEC 18004 penalty score.
            int eccBits = useEccM ? 0b00 : 0b01;
            int bestScore = Integer.MAX_VALUE;
            boolean[][] bestMatrix = base;
            for (int mask = 0; mask < 8; mask++) {
                boolean[][] candidate = new boolean[size][size];
                for (int r = 0; r < size; r++) {
                    for (int c = 0; c < size; c++) {
                        boolean v = base[r][c];
                        if (!reserved[r][c] && applyMask(mask, r, c)) {
                            v = !v;
                        }
                        candidate[r][c] = v;
                    }
                }
                placeFormatBits(candidate, computeFormatBits(eccBits, mask));
                int score = penaltyScore(candidate);
                if (score < bestScore) {
                    bestScore = score;
                    bestMatrix = candidate;
                }
            }
            return bestMatrix;
        }

        private static byte[] truncateUtf8Bytes(byte[] bytes, int maxBytes) {
            if (bytes == null || bytes.length <= maxBytes) {
                return bytes;
            }
            int end = Math.max(0, maxBytes);
            while (end > 0 && (bytes[end] & 0xC0) == 0x80) {
                end--;
            }
            return Arrays.copyOf(bytes, end);
        }

        private static int writeBits(boolean[] dst, int pos, int val, int count) {
            for (int i = count - 1; i >= 0; i--) {
                dst[pos++] = ((val >>> i) & 1) == 1;
            }
            return pos;
        }

        private static int gfMul(int a, int b) {
            if (a == 0 || b == 0) {
                return 0;
            }
            return GF_EXP[GF_LOG[a] + GF_LOG[b]];
        }

        private static byte[] rsGeneratorPoly(int degree) {
            byte[] poly = new byte[]{1};
            for (int i = 0; i < degree; i++) {
                byte[] next = new byte[poly.length + 1];
                int root = GF_EXP[i];
                for (int j = 0; j < poly.length; j++) {
                    int p = poly[j] & 0xFF;
                    next[j] ^= (byte) p;
                    next[j + 1] ^= (byte) gfMul(p, root);
                }
                poly = next;
            }
            return poly;
        }

        private static byte[] rsEncode(byte[] data, int ecLen) {
            byte[] gen = rsGeneratorPoly(ecLen);
            byte[] ecc = new byte[ecLen];
            for (byte b : data) {
                int factor = (b & 0xFF) ^ (ecc[0] & 0xFF);
                System.arraycopy(ecc, 1, ecc, 0, ecLen - 1);
                ecc[ecLen - 1] = 0;
                for (int j = 0; j < ecLen; j++) {
                    ecc[j] ^= (byte) gfMul(gen[j + 1] & 0xFF, factor);
                }
            }
            return ecc;
        }

        private static void placeFinder(boolean[][] m, boolean[][] res, int top, int left) {
            int size = m.length;
            for (int r = -1; r <= 7; r++) {
                for (int c = -1; c <= 7; c++) {
                    int rr = top + r;
                    int cc = left + c;
                    if (rr < 0 || rr >= size || cc < 0 || cc >= size) {
                        continue;
                    }
                    boolean inOuter = r >= 0 && r <= 6 && c >= 0 && c <= 6;
                    boolean dark = inOuter && (r == 0 || r == 6 || c == 0 || c == 6
                            || (r >= 2 && r <= 4 && c >= 2 && c <= 4));
                    m[rr][cc] = dark;
                    res[rr][cc] = true;
                }
            }
        }

        private static void placeAlignment(boolean[][] m, boolean[][] res, int cr, int cc) {
            for (int r = -2; r <= 2; r++) {
                for (int c = -2; c <= 2; c++) {
                    int rr = cr + r;
                    int ccc = cc + c;
                    boolean dark = Math.max(Math.abs(r), Math.abs(c)) != 1;
                    m[rr][ccc] = dark;
                    res[rr][ccc] = true;
                }
            }
        }

        private static int computeFormatBits(int eccBits, int mask) {
            int data = (eccBits << 3) | mask;
            int rem = data << 10;
            for (int i = 14; i >= 10; i--) {
                if (((rem >>> i) & 1) != 0) {
                    rem ^= 0x537 << (i - 10);
                }
            }
            return ((data << 10) | rem) ^ 0x5412;
        }

        private static int computeVersionBits(int version) {
            int rem = version << 12;
            for (int i = 17; i >= 12; i--) {
                if (((rem >>> i) & 1) != 0) {
                    rem ^= 0x1F25 << (i - 12);
                }
            }
            return (version << 12) | rem;
        }

        private static void placeFormatBits(boolean[][] m, int bits) {
            int size = m.length;
            // Copy 1 (top-left).
            for (int i = 0; i <= 5; i++) {
                m[i][8] = ((bits >>> i) & 1) == 1;
            }
            m[7][8] = ((bits >>> 6) & 1) == 1;
            m[8][8] = ((bits >>> 7) & 1) == 1;
            m[8][7] = ((bits >>> 8) & 1) == 1;
            for (int i = 9; i < 15; i++) {
                m[8][14 - i] = ((bits >>> i) & 1) == 1;
            }
            // Copy 2 (top-right + bottom-left).
            for (int i = 0; i < 8; i++) {
                m[8][size - 1 - i] = ((bits >>> i) & 1) == 1;
            }
            for (int i = 8; i < 15; i++) {
                m[size - 15 + i][8] = ((bits >>> i) & 1) == 1;
            }
        }

        private static boolean applyMask(int mask, int r, int c) {
            switch (mask) {
                case 0: return ((r + c) & 1) == 0;
                case 1: return (r & 1) == 0;
                case 2: return (c % 3) == 0;
                case 3: return ((r + c) % 3) == 0;
                case 4: return (((r / 2) + (c / 3)) & 1) == 0;
                case 5: return ((r * c) % 2 + (r * c) % 3) == 0;
                case 6: return ((((r * c) % 2) + ((r * c) % 3)) & 1) == 0;
                case 7: return ((((r + c) % 2) + ((r * c) % 3)) & 1) == 0;
                default: return false;
            }
        }

        private static int penaltyScore(boolean[][] m) {
            int n = m.length;
            int score = 0;
            // Rule 1: runs of 5+ same color in rows and columns.
            for (int r = 0; r < n; r++) {
                int run = 1;
                for (int c = 1; c < n; c++) {
                    if (m[r][c] == m[r][c - 1]) {
                        run++;
                        if (run == 5) {
                            score += 3;
                        } else if (run > 5) {
                            score += 1;
                        }
                    } else {
                        run = 1;
                    }
                }
            }
            for (int c = 0; c < n; c++) {
                int run = 1;
                for (int r = 1; r < n; r++) {
                    if (m[r][c] == m[r - 1][c]) {
                        run++;
                        if (run == 5) {
                            score += 3;
                        } else if (run > 5) {
                            score += 1;
                        }
                    } else {
                        run = 1;
                    }
                }
            }
            // Rule 2: 2x2 blocks of same color.
            for (int r = 0; r < n - 1; r++) {
                for (int c = 0; c < n - 1; c++) {
                    boolean v = m[r][c];
                    if (m[r][c + 1] == v && m[r + 1][c] == v && m[r + 1][c + 1] == v) {
                        score += 3;
                    }
                }
            }
            // Rule 3: finder-like pattern 1011101 with 4 light modules on either side.
            for (int r = 0; r < n; r++) {
                for (int c = 0; c <= n - 11; c++) {
                    if (matchesFinderLikeRow(m, r, c)) {
                        score += 40;
                    }
                }
            }
            for (int c = 0; c < n; c++) {
                for (int r = 0; r <= n - 11; r++) {
                    if (matchesFinderLikeCol(m, r, c)) {
                        score += 40;
                    }
                }
            }
            // Rule 4: dark ratio deviation from 50%.
            int dark = 0;
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    if (m[r][c]) {
                        dark++;
                    }
                }
            }
            int pct = (dark * 100) / (n * n);
            int k = Math.abs(pct - 50) / 5;
            score += k * 10;
            return score;
        }

        private static boolean matchesFinderLikeRow(boolean[][] m, int r, int c) {
            boolean p1 = m[r][c] && !m[r][c + 1] && m[r][c + 2] && m[r][c + 3] && m[r][c + 4]
                    && !m[r][c + 5] && m[r][c + 6] && !m[r][c + 7] && !m[r][c + 8] && !m[r][c + 9] && !m[r][c + 10];
            boolean p2 = !m[r][c] && !m[r][c + 1] && !m[r][c + 2] && !m[r][c + 3] && m[r][c + 4]
                    && !m[r][c + 5] && m[r][c + 6] && m[r][c + 7] && m[r][c + 8] && !m[r][c + 9] && m[r][c + 10];
            return p1 || p2;
        }

        private static boolean matchesFinderLikeCol(boolean[][] m, int r, int c) {
            boolean p1 = m[r][c] && !m[r + 1][c] && m[r + 2][c] && m[r + 3][c] && m[r + 4][c]
                    && !m[r + 5][c] && m[r + 6][c] && !m[r + 7][c] && !m[r + 8][c] && !m[r + 9][c] && !m[r + 10][c];
            boolean p2 = !m[r][c] && !m[r + 1][c] && !m[r + 2][c] && !m[r + 3][c] && m[r + 4][c]
                    && !m[r + 5][c] && m[r + 6][c] && m[r + 7][c] && m[r + 8][c] && !m[r + 9][c] && m[r + 10][c];
            return p1 || p2;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.WHITE);
            if (matrix == null || matrix.length == 0) {
                return;
            }
            int n = matrix.length;
            int total = n + quietZoneModules * 2;
            float avail = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                    getHeight() - getPaddingTop() - getPaddingBottom());
            if (avail <= 0f) {
                return;
            }
            float cell = avail / total;
            float ox = getPaddingLeft() + (getWidth() - getPaddingLeft() - getPaddingRight() - avail) * 0.5f;
            float oy = getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom() - avail) * 0.5f;
            for (int r = 0; r < n; r++) {
                float top = oy + (r + quietZoneModules) * cell;
                for (int c = 0; c < n; c++) {
                    if (matrix[r][c]) {
                        float left = ox + (c + quietZoneModules) * cell;
                        canvas.drawRect(left, top, left + cell + 0.35f, top + cell + 0.35f, darkPaint);
                    }
                }
            }
        }
    }

    // --- 11. Expressive Bottom Sheets ---

    public static final class SheetOption {
        public final String value;
        public final String title;
        public final String subtitle;
        public final Integer swatchColor;
        public final M3eIcons.Icon icon;

         private final int level;
 
         public SheetOption(String value, String title, int level) {
             this(value, title, null, null, null, level);
         }
 
        public SheetOption(String value, String title, String subtitle) {
            this(value, title, subtitle, null, null);
        }

        public SheetOption(String value, String title, String subtitle, Integer swatchColor, M3eIcons.Icon icon) {
             this(value, title, subtitle, swatchColor, icon, 0);
         }
 
         private SheetOption(String value, String title, String subtitle, Integer swatchColor, M3eIcons.Icon icon, int level) {
             this.level = level;
            this.value = value;
            this.title = title;
            this.subtitle = subtitle;
            this.swatchColor = swatchColor;
            this.icon = icon;
        }
    }

    public interface OnOptionPicked {
        void onPicked(SheetOption option);
    }

    private static final class SheetShell {
        final Dialog dialog;
        final M3eColorScheme scheme;
        final LinearLayout root;

        SheetShell(Dialog dialog, M3eColorScheme scheme, LinearLayout root) {
            this.dialog = dialog;
            this.scheme = scheme;
            this.root = root;
        }
    }

    private static SheetShell createSheetShell(Context ctx, M3eColorScheme scheme, int hPadDp) {
        M3eColorScheme cs = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        Dialog dialog = new Dialog(ctx, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = col(ctx);
        root.setBackground(M3eBlur.createAsymmetricGlassBackground(ctx, cs, cs.surfaceContainerLow, 32f, 32f, 0f, 0f));
        int hPad = dp(ctx, hPadDp);
        root.setPadding(hPad, dp(ctx, 10), hPad, dp(ctx, 18));
        root.addView(createDragHandle(ctx, cs));
        return new SheetShell(dialog, cs, root);
    }

    private static Dialog showSheetShell(SheetShell shell, Context ctx) {
        shell.dialog.setContentView(shell.root);
        configureSheetWindow(shell.dialog, ctx, shell.root, dp(ctx, 18), shell.scheme.scrim, !shell.scheme.isDark);
        if (isActivityDead(ctx)) {
            return null;
        }
        if (ctx instanceof Activity) {
            TdtuM3eHost.trackDialog((Activity) ctx, shell.dialog);
        }
        try {
            shell.dialog.show();
            return shell.dialog;
        } catch (WindowManager.BadTokenException ignored) {
            return null;
        }
    }

    private static TextView buildSheetPillButton(
            Context ctx, String text, int bgColor, int fgColor, int hPadDp, int rippleAlpha
    ) {
        TextView btn = M3eTypography.text(ctx, text, M3eTypography.Role.LABEL_LARGE, fgColor);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(dp(ctx, MIN_TOUCH_TARGET_DP));
        btn.setPadding(dp(ctx, hPadDp), dp(ctx, 12), dp(ctx, hPadDp), dp(ctx, 12));
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fgColor, rippleAlpha)),
                M3eShapes.pill(bgColor),
                M3eShapes.pill(Color.WHITE)
        ));
        M3eMotion.attachSpringPress(btn, 0.96f);
        return btn;
    }

    public static Dialog showM3eOptionSheet(
            Context ctx,
            M3eColorScheme scheme,
            String title,
            List<SheetOption> options,
            String selectedValue,
            final OnOptionPicked listener
    ) {
        if (isActivityDead(ctx) || options == null) {
            return null;
        }
        SheetShell shell = createSheetShell(ctx, scheme, 16);
        final Dialog dialog = shell.dialog;
        M3eColorScheme cs = shell.scheme;
        LinearLayout root = shell.root;

        TextView titleView = M3eTypography.text(ctx, title, M3eTypography.Role.TITLE_LARGE, cs.onSurface);
        titleView.setPadding(dp(ctx, 4), dp(ctx, 10), dp(ctx, 4), dp(ctx, 14));
        root.addView(titleView);

        MaxHeightScrollView scroll = new MaxHeightScrollView(ctx, 0.62f);
        scroll.setVerticalScrollBarEnabled(false);
        SegmentedListContainer list = new SegmentedListContainer(ctx, cs);

        final boolean[] acted = new boolean[1];
        boolean matchedOne = false;
        boolean hasSelectedValue = selectedValue != null && !selectedValue.isEmpty();
        for (final SheetOption opt : options) {
            boolean selected = !matchedOne && hasSelectedValue
                    && opt.value != null && !opt.value.isEmpty()
                    && opt.value.equals(selectedValue);
            if (selected) {
                matchedOne = true;
            }
             LinearLayout row = hRow(ctx);
             boolean chapter = opt.level == 1;
             boolean step = opt.level > 1;
             int indent = step ? 20 * Math.min(opt.level - 1, 3) : 0;
             row.setMinimumHeight(dp(ctx, step ? 48 : 56));
             row.setPaddingRelative(dp(ctx, 16 + indent), dp(ctx, 12), dp(ctx, 16), dp(ctx, 12));
             if (chapter && Build.VERSION.SDK_INT >= 28) {
                 row.setAccessibilityHeading(true);
             }
            row.setSelected(selected);
            row.setContentDescription(opt.subtitle == null || opt.subtitle.isEmpty()
                    ? opt.title : opt.title + ", " + opt.subtitle);
            if (opt.swatchColor != null) {
                View dot = new View(ctx);
                dot.setBackground(M3eShapes.pillWithStroke(ctx, opt.swatchColor, cs.outline, 1f));
                row.addView(dot, marginLp(dp(ctx, 22), dp(ctx, 22), 0, 0, dp(ctx, 14), 0));
            } else if (opt.icon != null) {
                ImageView iv = new ImageView(ctx);
                iv.setImageDrawable(M3eIcons.get(ctx, opt.icon, 20f, selected ? cs.primary : cs.onSurfaceVariant));
                row.addView(iv, marginLp(dp(ctx, 20), dp(ctx, 20), 0, 0, dp(ctx, 14), 0));
            }

            LinearLayout textCol = col(ctx);
            TextView tvTitle = M3eTypography.text(
                     ctx, opt.title, step ? M3eTypography.Role.BODY_MEDIUM : M3eTypography.Role.TITLE_SMALL,
                     selected || chapter ? cs.primary : cs.onSurface);
            tvTitle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            textCol.addView(tvTitle);
            if (opt.subtitle != null && !opt.subtitle.isEmpty()) {
                TextView tvSub = M3eTypography.text(
                        ctx, opt.subtitle, M3eTypography.Role.BODY_SMALL, cs.onSurfaceVariant);
                tvSub.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                textCol.addView(tvSub, marginLp(MATCH, WRAP, 0, dp(ctx, 2), 0, 0));
            }
            row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

            if (selected) {
                ImageView check = new ImageView(ctx);
                check.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHECK, 20f, cs.primary));
                check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                if (M3eMotion.areAnimationsEnabled()) {
                    check.setScaleX(0.5f);
                    check.setScaleY(0.5f);
                    check.animate().scaleX(1f).scaleY(1f).setDuration(260L)
                            .setInterpolator(M3eMotion.bouncyFab()).start();
                }
                row.addView(check, marginLp(dp(ctx, 20), dp(ctx, 20), dp(ctx, 10), 0, 0, 0));
            }

            list.addRow(row, v -> {
                if (acted[0]) {
                    return;
                }
                acted[0] = true;
                dialog.dismiss();
                if (listener != null) {
                    listener.onPicked(opt);
                }
            });
        }
        scroll.addView(list, matchWrap());
        root.addView(scroll, matchWrap());

        return showSheetShell(shell, ctx);
    }

    public static Dialog showM3eInfoSheet(
            Context ctx,
            M3eColorScheme scheme,
            String title,
            View content,
            String dismissLabel
    ) {
        if (isActivityDead(ctx)) {
            return null;
        }
        SheetShell shell = createSheetShell(ctx, scheme, 20);
        final Dialog dialog = shell.dialog;
        M3eColorScheme cs = shell.scheme;
        LinearLayout root = shell.root;

        if (title != null && !title.isEmpty()) {
            TextView tvTitle = M3eTypography.text(ctx, title, M3eTypography.Role.HEADLINE_MEDIUM, cs.onSurface);
            tvTitle.setPadding(0, dp(ctx, 10), 0, dp(ctx, 12));
            root.addView(tvTitle);
        }

        if (content != null) {
            MaxHeightScrollView scroll = new MaxHeightScrollView(ctx, 0.68f);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.addView(content, matchWrap());
            root.addView(scroll, matchWrap());
        }

        String btnText = (dismissLabel != null && !dismissLabel.isEmpty()) ? dismissLabel : "Close";
        TextView btn = buildSheetPillButton(ctx, btnText, cs.primaryContainer, cs.onPrimaryContainer, 24, 36);
        final boolean[] acted = new boolean[1];
        btn.setOnClickListener(v -> {
            if (acted[0]) {
                return;
            }
            acted[0] = true;
            dialog.dismiss();
        });
        root.addView(btn, marginLp(MATCH, WRAP, 0, dp(ctx, 16), 0, 0));

        return showSheetShell(shell, ctx);
    }

    public interface OnTextSubmitted {
        void onSubmitted(String value);
    }

    public static Dialog showM3eConfirmSheet(
            Context ctx,
            M3eColorScheme scheme,
            String title,
            String message,
            String confirmLabel,
            String cancelLabel,
            boolean destructive,
            final Runnable onConfirm
    ) {
        if (isActivityDead(ctx)) {
            return null;
        }
        SheetShell shell = createSheetShell(ctx, scheme, 20);
        final Dialog dialog = shell.dialog;
        M3eColorScheme cs = shell.scheme;
        LinearLayout root = shell.root;

        if (title != null && !title.isEmpty()) {
            TextView tvTitle = M3eTypography.text(ctx, title, M3eTypography.Role.HEADLINE_MEDIUM, cs.onSurface);
            tvTitle.setPadding(0, dp(ctx, 12), 0, dp(ctx, 8));
            root.addView(tvTitle);
        }

        if (message != null && !message.isEmpty()) {
            TextView tvMsg = M3eTypography.text(ctx, message, M3eTypography.Role.BODY_MEDIUM, cs.onSurfaceVariant);
            tvMsg.setPadding(0, 0, 0, dp(ctx, 4));
            MaxHeightScrollView scroll = new MaxHeightScrollView(ctx, 0.45f);
            scroll.addView(tvMsg, matchWrap());
            root.addView(scroll, matchWrap());
        }

        final boolean[] acted = new boolean[1];
        LinearLayout btnRow = hRow(ctx);
        String cancelText = (cancelLabel != null && !cancelLabel.isEmpty()) ? cancelLabel : "Cancel";
        TextView cancelBtn = buildSheetPillButton(ctx, cancelText, cs.surfaceContainerHigh, cs.onSurface, 20, 28);
        cancelBtn.setOnClickListener(v -> {
            if (acted[0]) {
                return;
            }
            acted[0] = true;
            dialog.dismiss();
        });
        btnRow.addView(cancelBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

        btnRow.addView(hSpacer(ctx, 10));

        int confirmBg = destructive ? cs.error : cs.primary;
        int confirmFg = destructive ? cs.onError : cs.onPrimary;
        String confirmText = (confirmLabel != null && !confirmLabel.isEmpty()) ? confirmLabel : "Confirm";
        TextView confirmBtn = buildSheetPillButton(ctx, confirmText, confirmBg, confirmFg, 20, 40);
        confirmBtn.setOnClickListener(v -> {
            if (acted[0]) {
                return;
            }
            acted[0] = true;
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });
        btnRow.addView(confirmBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

        root.addView(btnRow, marginLp(MATCH, WRAP, 0, dp(ctx, 18), 0, 0));

        return showSheetShell(shell, ctx);
    }

    public static Dialog showM3eTextInputSheet(
            Context ctx,
            M3eColorScheme scheme,
            String title,
            String hint,
            String initialValue,
            String saveLabel,
            String cancelLabel,
            final OnTextSubmitted onSubmit
    ) {
        if (isActivityDead(ctx)) {
            return null;
        }
        SheetShell shell = createSheetShell(ctx, scheme, 20);
        final Dialog dialog = shell.dialog;
        M3eColorScheme cs = shell.scheme;
        LinearLayout root = shell.root;

        if (title != null && !title.isEmpty()) {
            TextView tvTitle = M3eTypography.text(ctx, title, M3eTypography.Role.TITLE_LARGE, cs.onSurface);
            tvTitle.setPadding(0, dp(ctx, 12), 0, dp(ctx, 14));
            root.addView(tvTitle);
        }

        final EditText input = new EditText(ctx);
        input.setSingleLine(true);
        input.setMaxLines(1);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setMinimumHeight(dp(ctx, 52));
        input.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 12));
        input.setTextColor(cs.onSurface);
        input.setHintTextColor(cs.onSurfaceVariant);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setTypeface(M3eTypography.typeface(500));
        input.setBackground(M3eShapes.roundedRectWithStroke(
                ctx, cs.surfaceContainerHigh, 18f, cs.outlineVariant, 1f));
        if (hint != null) {
            input.setHint(hint);
        }
        if (initialValue != null && !initialValue.isEmpty()) {
            input.setText(initialValue);
            input.setSelection(initialValue.length());
        }
        final boolean[] acted = new boolean[1];
        final Runnable submitAction = () -> {
            if (acted[0]) {
                return;
            }
            String value = input.getText().toString().trim();
            if (value.isEmpty()) {
                input.setError(TdtuM3eStrings.get("field_required"));
                input.requestFocus();
                return;
            }
            acted[0] = true;
            dialog.dismiss();
            if (onSubmit != null) {
                onSubmit.onSubmitted(value);
            }
        };
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitAction.run();
                return true;
            }
            return false;
        });
        MaxHeightScrollView bodyScroll = new MaxHeightScrollView(ctx, 0.72f);
        bodyScroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = col(ctx);
        body.addView(input, matchWrap());

        LinearLayout btnRow = hRow(ctx);
        String cancelText = (cancelLabel != null && !cancelLabel.isEmpty()) ? cancelLabel : "Cancel";
        TextView cancelBtn = buildSheetPillButton(ctx, cancelText, cs.surfaceContainerHigh, cs.onSurface, 20, 28);
        cancelBtn.setOnClickListener(v -> {
            if (acted[0]) {
                return;
            }
            acted[0] = true;
            dialog.dismiss();
        });
        btnRow.addView(cancelBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

        btnRow.addView(hSpacer(ctx, 10));

        String saveText = (saveLabel != null && !saveLabel.isEmpty()) ? saveLabel : "Save";
        TextView saveBtn = buildSheetPillButton(ctx, saveText, cs.primary, cs.onPrimary, 20, 40);
        saveBtn.setOnClickListener(v -> submitAction.run());
        btnRow.addView(saveBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

        body.addView(btnRow, marginLp(MATCH, WRAP, 0, dp(ctx, 18), 0, 0));
        bodyScroll.addView(body, matchWrap());
        root.addView(bodyScroll, matchWrap());

        Window w = dialog.getWindow();
        if (w != null) {
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        Dialog shown = showSheetShell(shell, ctx);
        if (shown != null) {
            input.requestFocus();
        }
        return shown;
    }

    public static View createDragHandle(Context ctx, M3eColorScheme cs) {
        FrameLayout wrap = new FrameLayout(ctx);
        wrap.setPadding(0, dp(ctx, 4), 0, dp(ctx, 4));
        View bar = new View(ctx);
        bar.setBackground(M3eShapes.pill(M3eColorScheme.withAlpha(cs.onSurfaceVariant, 170)));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(ctx, 36), dp(ctx, 4));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        wrap.addView(bar, lp);
        return wrap;
    }

    public static void configureSheetWindow(
            Dialog dialog, Context ctx, final View root, final int baseBottomPadPx, int scrimColor
    ) {
        boolean isLight = false;
        try {
            M3eColorScheme resolved = TdtuM3eHost.resolveScheme(ctx);
            if (resolved != null) {
                isLight = !resolved.isDark;
            }
        } catch (Throwable ignored) {
        }
        configureSheetWindow(dialog, ctx, root, baseBottomPadPx, scrimColor, isLight);
    }

    public static void configureSheetWindow(
            Dialog dialog, Context ctx, final View root, final int baseBottomPadPx, int scrimColor, boolean isLight
    ) {
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        DisplayMetrics dm = ctx.getResources() != null ? ctx.getResources().getDisplayMetrics() : null;
        int maxW = dp(ctx, MAX_SHEET_WIDTH_DP);
        int targetSheetW = (dm != null && dm.widthPixels > maxW) ? maxW : MATCH;
        WindowManager.LayoutParams params = window.getAttributes();
        boolean hostedInFrame = (root.getParent() instanceof FrameLayout)
                && (root.getLayoutParams() instanceof FrameLayout.LayoutParams);
        if (hostedInFrame) {
            // Keep Dialog window full-bleed so Android 12–15 honors APPEARANCE_LIGHT_STATUS_BARS.
            params.gravity = Gravity.FILL;
            params.width = MATCH;
            params.height = MATCH;
            window.setAttributes(params);

            FrameLayout backdrop = (FrameLayout) root.getParent();
            backdrop.setBackgroundColor(Color.TRANSPARENT);
            backdrop.setClickable(true);
            backdrop.setFocusable(false);
            backdrop.setOnClickListener(v -> {
                if (dialog.isShowing()) {
                    dialog.cancel();
                }
            });

            root.setClickable(true);
            FrameLayout.LayoutParams rLp = (FrameLayout.LayoutParams) root.getLayoutParams();
            rLp.width = targetSheetW;
            rLp.height = WRAP;
            rLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            root.setLayoutParams(rLp);
            backdrop.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                final int availW = r - l;
                if (availW <= 0 || availW == (or - ol)) {
                    return;
                }
                final int nextW = availW > maxW ? maxW : MATCH;
                root.post(() -> {
                    if (!dialog.isShowing()) {
                        return;
                    }
                    ViewGroup.LayoutParams cur = root.getLayoutParams();
                    if (cur instanceof FrameLayout.LayoutParams && cur.width != nextW) {
                        cur.width = nextW;
                        root.setLayoutParams(cur);
                    }
                });
            });
        } else {
            params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            params.width = targetSheetW;
            params.height = WRAP;
            window.setAttributes(params);
        }
        M3eBlur.applySheetWindowBlur(window, ctx, scrimColor);
        applySheetLightDim(window, isLight);
        applySheetSystemBars(window, isLight);

        final int basePadL = root.getPaddingLeft();
        final int basePadR = root.getPaddingRight();
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = 0;
            int left = 0;
            int right = 0;
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    bottom = Api30SheetInsets.bottom(insets);
                    left = Api30SheetInsets.left(insets);
                    right = Api30SheetInsets.right(insets);
                    if (hostedInFrame) {
                        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
                        int top = Api30SheetInsets.top(insets);
                        if (lp.topMargin != top) {
                            lp.topMargin = top;
                            v.setLayoutParams(lp);
                        }
                    }
                } else {
                    bottom = insets.getSystemWindowInsetBottom();
                    left = insets.getSystemWindowInsetLeft();
                    right = insets.getSystemWindowInsetRight();
                }
            }
            v.setPadding(
                    basePadL + Math.max(0, left),
                    v.getPaddingTop(),
                    basePadR + Math.max(0, right),
                    baseBottomPadPx + Math.max(0, bottom)
            );
            return insets;
        });
        if (root.isAttachedToWindow()) {
            root.requestApplyInsets();
            applySheetSystemBars(window, isLight);
        } else {
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.requestApplyInsets();
                    applySheetSystemBars(window, isLight);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                }
            });
        }
    }

    public static void applySheetLightDim(Window window, boolean isLight) {
        if (window == null || !isLight) {
            return;
        }
        try {
            WindowManager.LayoutParams params = window.getAttributes();
            if (params != null && params.dimAmount > 0.24f) {
                params.dimAmount = 0.24f;
                window.setAttributes(params);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applySheetSystemBars(Window window, boolean isLight) {
        if (window == null) {
            return;
        }
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Api30SheetBars.setLight(window, isLight);
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    flags |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        flags = isLight
                                ? (flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
                                : (flags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags = isLight
                                ? (flags | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR)
                                : (flags & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30StateDesc {
        static void set(AccessibilityNodeInfo info, CharSequence desc) {
            info.setStateDescription(desc);
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30SheetBars {
        static void setLight(Window window, boolean light) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(light ? mask : 0, mask);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30SheetInsets {
        static int top(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).top;
        }

        static int bottom(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()).bottom;
        }

        static int left(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).left;
        }

        static int right(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).right;
        }
    }

    public static final class MaxHeightScrollView extends ScrollView {
        private final float maxFraction;
        private final Rect visibleFrame = new Rect();

        public MaxHeightScrollView(Context ctx, float maxFraction) {
            super(ctx);
            this.maxFraction = maxFraction;
            setVerticalFadingEdgeEnabled(true);
            setFadingEdgeLength(dp(ctx, 20));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int availH = 0;
            try {
                getWindowVisibleDisplayFrame(visibleFrame);
                availH = visibleFrame.height();
            } catch (Throwable ignored) {
            }
            if (availH <= 0) {
                DisplayMetrics dm = getResources() != null ? getResources().getDisplayMetrics() : null;
                availH = dm != null ? dm.heightPixels : 0;
            }
            if (availH > 0 && maxFraction > 0f) {
                int maxPx = Math.max(1, (int) (availH * maxFraction));
                int mode = MeasureSpec.getMode(heightMeasureSpec);
                int size = MeasureSpec.getSize(heightMeasureSpec);
                int capped = (mode == MeasureSpec.UNSPECIFIED) ? maxPx : Math.min(size, maxPx);
                heightMeasureSpec = MeasureSpec.makeMeasureSpec(capped, MeasureSpec.AT_MOST);
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }
}
