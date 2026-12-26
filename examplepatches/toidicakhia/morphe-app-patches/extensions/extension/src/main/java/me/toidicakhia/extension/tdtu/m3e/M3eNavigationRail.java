package me.toidicakhia.extension.tdtu.m3e;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import me.toidicakhia.extension.tdtu.m3e.M3eComponents.FloatingPillNavBar.FabAction;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.FloatingPillNavBar.NavItem;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.FloatingPillNavBar.OnFabAction;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.FloatingPillNavBar.OnFabMenuStateChanged;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.FloatingPillNavBar.OnNavReselected;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.FloatingPillNavBar.OnNavSelected;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents.MaxHeightScrollView;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Pure-Android Material 3 Expressive collapsed leading Navigation Rail for Medium+ landscape
 * windows. Mirrors {@link M3eComponents.FloatingPillNavBar}'s API for adaptive swapping.
 */
@SuppressWarnings("unused")
public final class M3eNavigationRail extends FrameLayout {

    public static final int RAIL_WIDTH_DP = 76;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private final LinearLayout railColumn;
    private final View rightHairline;
    private final FrameLayout fabContainer;
    private final GradientDrawable fabBg;
    private final RippleDrawable fabRipple;
    private final ImageView fabIcon;
    private final FrameLayout navArea;
    private final M3eComponents.SlidingPillView activePill;
    private final LinearLayout itemsCol;

    private final List<NavItem> items = new ArrayList<>();
    private final List<LinearLayout> itemViews = new ArrayList<>();
    private final List<FrameLayout> pillSlotWraps = new ArrayList<>();
    private final List<RippleDrawable> slotRipples = new ArrayList<>();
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

    private boolean railIntendedVisible = false;
    private boolean fabMenuOpen = false;
    private boolean showLabels = true;
    private int topInsetPx = 0;
    private int bottomInsetPx = 0;

    private float currentFabRadiusPx;
    private int currentFabColor;
    private int currentFabIconColor;
    private ValueAnimator pillAnimator;
    private ValueAnimator fabRadiusAnimator;
    private ValueAnimator fabColorAnimator;
    private ViewTreeObserver.OnPreDrawListener pendingPreDraw;
    private View pendingPreDrawHost;

    private ViewGroup menuHost;
    private FrameLayout overlayRoot;
    private View overlayScrim;
    private MaxHeightScrollView menuScroll;
    private LinearLayout menuStack;
    private Runnable hideOverlayRunnable;

    public static boolean shouldShowRailLabels(int usableHeightPx, float density) {
        return density > 0f && (usableHeightPx / density) >= 300f;
    }

    public M3eNavigationRail(Context ctx, M3eColorScheme scheme, NavItem[] navItems) {
        super(ctx);
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);

        setClipChildren(false);
        setClipToPadding(false);
        setClickable(true);
        setFocusable(false);
        setElevation(M3eComponents.dpF(ctx, 4f));

        railColumn = M3eComponents.col(ctx);
        railColumn.setGravity(Gravity.CENTER_HORIZONTAL);
        railColumn.setClipChildren(false);
        railColumn.setClipToPadding(false);
        addView(railColumn, new FrameLayout.LayoutParams(MATCH, MATCH));

        // Top 52x52dp morphing FAB (16dp squircle resting -> 26dp circle open).
        fabContainer = new FrameLayout(ctx);
        fabContainer.setElevation(M3eComponents.dpF(ctx, 4f));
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
        currentFabRadiusPx = M3eComponents.dpF(ctx, 16f);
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
        FrameLayout.LayoutParams fiLp = new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 24), M3eComponents.dp(ctx, 24));
        fiLp.gravity = Gravity.CENTER;
        fabContainer.addView(fabIcon, fiLp);
        M3eMotion.attachSpringPress(fabContainer, 0.91f);
        fabContainer.setOnClickListener(v -> toggleFabMenu());

        LinearLayout.LayoutParams fabLp = new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 52), M3eComponents.dp(ctx, 52));
        fabLp.gravity = Gravity.CENTER_HORIZONTAL;
        fabLp.topMargin = M3eComponents.dp(ctx, 8);
        fabLp.bottomMargin = M3eComponents.dp(ctx, 4);
        railColumn.addView(fabContainer, fabLp);

        // Destination column centered vertically below the FAB.
        navArea = new FrameLayout(ctx);
        navArea.setClipChildren(false);
        navArea.setClipToPadding(false);
        LinearLayout.LayoutParams navAreaLp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        railColumn.addView(navArea, navAreaLp);

        activePill = new M3eComponents.SlidingPillView(ctx, false, M3eComponents.dpF(ctx, 56f));
        navArea.addView(activePill, new FrameLayout.LayoutParams(MATCH, MATCH));

        itemsCol = M3eComponents.col(ctx);
        itemsCol.setGravity(Gravity.CENTER_HORIZONTAL);
        itemsCol.setClipChildren(false);
        itemsCol.setClipToPadding(false);
        FrameLayout.LayoutParams colLp = new FrameLayout.LayoutParams(MATCH, WRAP);
        colLp.gravity = Gravity.CENTER_VERTICAL;
        navArea.addView(itemsCol, colLp);

        // 1dp right hairline divider.
        rightHairline = new View(ctx);
        rightHairline.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams hlLp = new FrameLayout.LayoutParams(
                Math.max(1, M3eComponents.dp(ctx, 1)), MATCH);
        hlLp.gravity = Gravity.END;
        addView(rightHairline, hlLp);

        navArea.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if ((b - t) != (ob - ot) || (r - l) != (or - ol)) {
                positionActivePill(selectedIndex, false);
            }
        });

        applyRailInsetsPadding();
        if (navItems != null) {
            setItems(navItems);
        }
        updateTheme(this.scheme);
    }

    public void setItems(NavItem[] navItems) {
        if (pillAnimator != null) {
            pillAnimator.cancel();
            pillAnimator = null;
        }
        cancelItemAnimators();
        clearPendingPreDraw();
        items.clear();
        itemViews.clear();
        pillSlotWraps.clear();
        slotRipples.clear();
        itemIcons.clear();
        itemLabels.clear();
        badgeViews.clear();
        badgeCounts.clear();
        itemsCol.removeAllViews();

        if (navItems == null || navItems.length == 0) {
            return;
        }
        Context ctx = getContext();
        int touchMinH = M3eComponents.dp(ctx, M3eComponents.MIN_TOUCH_TARGET_DP);
        int pillW = M3eComponents.dp(ctx, 56);
        int pillH = M3eComponents.dp(ctx, 32);
        int padV = M3eComponents.dp(ctx, showLabels ? 3 : 1);

        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            final NavItem item = navItems[i];
            items.add(item);
            badgeCounts.add(0);

            LinearLayout slot = M3eComponents.col(ctx);
            slot.setGravity(Gravity.CENTER);
            slot.setMinimumHeight(touchMinH);
            slot.setPadding(M3eComponents.dp(ctx, 2), padV, M3eComponents.dp(ctx, 2), padV);
            slot.setClickable(true);
            slot.setFocusable(true);
            slot.setClipChildren(false);
            slot.setClipToPadding(false);
            slot.setContentDescription(item.label != null ? item.label : item.id);
            RippleDrawable ripple = new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                    null,
                    M3eShapes.roundedRect(ctx, Color.WHITE, 16f)
            );
            slot.setBackground(ripple);

            // 56x32dp pill-aligned container hosting a 28x28dp icon+badge wrapper.
            FrameLayout pillSlot = new FrameLayout(ctx);
            pillSlot.setClipChildren(false);
            pillSlot.setClipToPadding(false);
            pillSlot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

            FrameLayout iconWrap = new FrameLayout(ctx);
            iconWrap.setClipChildren(false);
            iconWrap.setClipToPadding(false);
            iconWrap.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams iwLp = new FrameLayout.LayoutParams(
                    M3eComponents.dp(ctx, 28), M3eComponents.dp(ctx, 28));
            iwLp.gravity = Gravity.CENTER;
            pillSlot.addView(iconWrap, iwLp);

            ImageView iv = new ImageView(ctx);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(
                    M3eComponents.dp(ctx, 22), M3eComponents.dp(ctx, 22));
            ivLp.gravity = Gravity.CENTER;
            iconWrap.addView(iv, ivLp);

            TextView badge = new TextView(ctx);
            badge.setGravity(Gravity.CENTER);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            badge.setTypeface(M3eTypography.typeface(800));
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            badge.setVisibility(View.GONE);
            badge.setMinWidth(M3eComponents.dp(ctx, 16));
            badge.setMinHeight(M3eComponents.dp(ctx, 16));
            badge.setPadding(M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 1),
                    M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 1));
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(WRAP, WRAP);
            bLp.gravity = Gravity.TOP | Gravity.END;
            iconWrap.addView(badge, bLp);

            LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(pillW, pillH);
            psLp.gravity = Gravity.CENTER_HORIZONTAL;
            slot.addView(pillSlot, psLp);

            TextView tv = M3eTypography.text(ctx, item.label, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(1);
            tv.setSingleLine(true);
            tv.setIncludeFontPadding(false);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setMaxWidth(M3eComponents.dp(ctx, RAIL_WIDTH_DP - 8));
            tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tv.setVisibility(showLabels ? View.VISIBLE : View.GONE);
            LinearLayout.LayoutParams tvLp = M3eComponents.marginLp(
                    WRAP, WRAP, 0, M3eComponents.dp(ctx, 2), 0, 0);
            tvLp.gravity = Gravity.CENTER_HORIZONTAL;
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
            pillSlotWraps.add(pillSlot);
            slotRipples.add(ripple);
            itemIcons.add(iv);
            itemLabels.add(tv);
            badgeViews.add(badge);
            itemsCol.addView(slot, new LinearLayout.LayoutParams(MATCH, WRAP));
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

    public void attachMenuHost(ViewGroup host) {
        closeFabMenu(false);
        if (overlayRoot != null && overlayRoot.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlayRoot.getParent()).removeView(overlayRoot);
        }
        this.menuHost = host;
        this.overlayRoot = null;
        this.overlayScrim = null;
        this.menuScroll = null;
        this.menuStack = null;
    }

    public void setOnNavSelectedListener(OnNavSelected listener) {
        this.onNavSelected = listener;
    }

    public void setOnNavReselectedListener(OnNavReselected listener) {
        this.onNavReselected = listener;
    }

    public void setOnFabActionListener(OnFabAction listener) {
        this.onFabAction = listener;
    }

    public void setOnFabMenuStateChangedListener(OnFabMenuStateChanged listener) {
        this.onFabMenuStateChanged = listener;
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
        if (M3eComponents.shouldSkipRedundantSelection(
                prev, clamped, animate, pillAnimator != null || pendingPreDraw != null)) {
            return;
        }
        this.selectedIndex = clamped;
        boolean willAnimate = animate && clamped != prev;
        refreshItemStyles(willAnimate, prev);
        positionActivePill(clamped, willAnimate, clamped >= prev ? 1 : -1);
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

    public void setInsets(int topPx, int bottomPx) {
        int clampedTop = Math.max(0, topPx);
        int clampedBottom = Math.max(0, bottomPx);
        if (this.topInsetPx == clampedTop && this.bottomInsetPx == clampedBottom) {
            return;
        }
        this.topInsetPx = clampedTop;
        this.bottomInsetPx = clampedBottom;
        applyRailInsetsPadding();
        updateOverlayPosition();
        updateLabelVisibilityForHeight(getHeight());
    }

    private void applyRailInsetsPadding() {
        int rightPad = Math.max(1, M3eComponents.dp(getContext(), 1));
        if (railColumn.getPaddingTop() != topInsetPx
                || railColumn.getPaddingBottom() != bottomInsetPx
                || railColumn.getPaddingRight() != rightPad) {
            railColumn.setPadding(0, topInsetPx, rightPad, bottomInsetPx);
        }
    }

    private void updateOverlayPosition() {
        if (menuScroll == null) {
            return;
        }
        ViewGroup.LayoutParams rawLp = menuScroll.getLayoutParams();
        if (rawLp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams msLp = (FrameLayout.LayoutParams) rawLp;
            int targetLeft = M3eComponents.dp(getContext(), RAIL_WIDTH_DP + 12);
            int targetTop = topInsetPx + M3eComponents.dp(getContext(), 12);
            if (msLp.leftMargin != targetLeft || msLp.topMargin != targetTop
                    || msLp.gravity != (Gravity.TOP | Gravity.START)) {
                msLp.gravity = Gravity.TOP | Gravity.START;
                msLp.leftMargin = targetLeft;
                msLp.topMargin = targetTop;
                menuScroll.setLayoutParams(msLp);
            }
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (h != oldh) {
            updateLabelVisibilityForHeight(h);
        }
    }

    private void updateLabelVisibilityForHeight(int totalHeightPx) {
        if (totalHeightPx <= 0) {
            return;
        }
        float density = getResources() != null ? getResources().getDisplayMetrics().density : 1f;
        int usableH = Math.max(0, totalHeightPx - topInsetPx - bottomInsetPx);
        boolean nextShow = shouldShowRailLabels(usableH, density);
        if (nextShow == showLabels) {
            return;
        }
        showLabels = nextShow;
        int padV = M3eComponents.dp(getContext(), showLabels ? 3 : 1);
        for (int i = 0; i < itemLabels.size(); i++) {
            itemLabels.get(i).setVisibility(showLabels ? View.VISIBLE : View.GONE);
        }
        for (int i = 0; i < itemViews.size(); i++) {
            LinearLayout slot = itemViews.get(i);
            slot.setPadding(slot.getPaddingLeft(), padV, slot.getPaddingRight(), padV);
        }
        post(() -> {
            if (pillAnimator == null && pendingPreDraw == null) {
                positionActivePill(selectedIndex, false);
            }
        });
    }

    public boolean isRailIntendedVisible() {
        return railIntendedVisible;
    }

    public void setRailVisible(final boolean visible, boolean animate) {
        this.railIntendedVisible = visible;
        animate().setUpdateListener(null).setListener(null).cancel();
        if (!visible && fabMenuOpen) {
            closeFabMenu(false);
        }
        final float railW = getWidth() > 0
                ? (float) getWidth()
                : M3eComponents.dpF(getContext(), RAIL_WIDTH_DP);
        final float hideX = -railW;
        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            setTranslationX(visible ? 0f : hideX);
            setAlpha(visible ? 1f : 0f);
            setVisibility(visible ? View.VISIBLE : View.GONE);
            return;
        }
        if (visible) {
            if (getVisibility() != View.VISIBLE) {
                setTranslationX(hideX);
                setAlpha(0f);
                setVisibility(View.VISIBLE);
            }
            animate()
                    .translationX(0f)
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
                            if (railIntendedVisible) {
                                setTranslationX(0f);
                                setAlpha(1f);
                                setVisibility(View.VISIBLE);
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
                setTranslationX(hideX);
                setAlpha(0f);
                return;
            }
            animate()
                    .translationX(hideX)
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
                            if (!railIntendedVisible) {
                                setTranslationX(hideX);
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
        overlayRoot.setElevation(M3eComponents.dpF(ctx, 18f));

        overlayScrim = new View(ctx);
        M3eBlur.BlurSpec blurSpec = M3eBlur.currentSpec();
        overlayScrim.setBackgroundColor(M3eColorScheme.withAlpha(
                scheme.scrim, scheme.isDark ? blurSpec.scrimAlphaDark : blurSpec.scrimAlphaLight));
        overlayScrim.setClickable(true);
        overlayScrim.setContentDescription(TdtuM3eStrings.get("cd_close_quick_actions"));
        overlayScrim.setOnClickListener(v -> closeFabMenu(true));
        overlayRoot.addView(overlayScrim, new FrameLayout.LayoutParams(MATCH, MATCH));

        menuScroll = new MaxHeightScrollView(ctx, 0.84f);
        menuScroll.setVerticalScrollBarEnabled(false);
        menuScroll.setVerticalFadingEdgeEnabled(true);
        menuScroll.setFadingEdgeLength(M3eComponents.dp(ctx, 16));
        menuStack = M3eComponents.col(ctx);
        menuStack.setGravity(Gravity.START);
        menuStack.setPadding(0, 0, M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 12));
        menuScroll.addView(menuStack, new FrameLayout.LayoutParams(WRAP, WRAP));

        FrameLayout.LayoutParams msLp = new FrameLayout.LayoutParams(WRAP, WRAP);
        msLp.gravity = Gravity.TOP | Gravity.START;
        msLp.leftMargin = M3eComponents.dp(ctx, RAIL_WIDTH_DP + 12);
        msLp.topMargin = topInsetPx + M3eComponents.dp(ctx, 12);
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
            LinearLayout pill = M3eComponents.hRow(ctx);
            pill.setMinimumHeight(M3eComponents.dp(ctx, M3eComponents.MIN_TOUCH_TARGET_DP));
            pill.setPadding(
                    M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 12),
                    M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 12));
            pill.setElevation(M3eComponents.dpF(ctx, 8f));
            pill.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 36)),
                    M3eBlur.createGlassBackground(ctx, scheme, scheme.surfaceContainerHighest, 99f, true),
                    M3eShapes.pill(Color.WHITE)
            ));
            ImageView iv = new ImageView(ctx);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            iv.setImageDrawable(M3eIcons.get(ctx, action.icon, 20f, scheme.primary));
            pill.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20),
                    0, 0, M3eComponents.dp(ctx, 12), 0));

            TextView tv = M3eTypography.text(ctx, action.label, M3eTypography.Role.LABEL_LARGE, scheme.onSurface);
            pill.addView(tv, M3eComponents.wrapWrap());

            M3eMotion.attachSpringPress(pill, 0.94f);
            pill.setOnClickListener(v -> {
                closeFabMenu(true);
                if (onFabAction != null) {
                    onFabAction.onAction(action.id);
                }
            });
            LinearLayout.LayoutParams pLp = M3eComponents.marginLp(
                    WRAP, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10));
            pLp.gravity = Gravity.START;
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
        updateOverlayPosition();
        fabMenuOpen = true;
        navArea.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        fabContainer.setContentDescription(TdtuM3eStrings.get("cd_close_quick_actions"));
        if (onFabMenuStateChanged != null) {
            onFabMenuStateChanged.onChanged(true);
        }
        overlayRoot.setVisibility(View.VISIBLE);
        overlayRoot.bringToFront();
        bringToFront();

        float openRadius = M3eComponents.dpF(getContext(), 26f);
        if (M3eMotion.areAnimationsEnabled()) {
            overlayScrim.animate().cancel();
            overlayScrim.setAlpha(0f);
            overlayScrim.animate().alpha(1f).setDuration(220L)
                    .setInterpolator(M3eMotion.defaultEffects()).start();
            animateFabStyle(scheme.tertiary, scheme.onTertiary, openRadius, 45f, true);

            List<View> children = new ArrayList<>();
            for (int i = 0; i < menuStack.getChildCount(); i++) {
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
        navArea.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        fabContainer.setContentDescription(TdtuM3eStrings.get("cd_quick_actions"));
        if (wasOpen && onFabMenuStateChanged != null) {
            onFabMenuStateChanged.onChanged(false);
        }
        float restRadius = M3eComponents.dpF(getContext(), 16f);
        boolean doAnim = animate && M3eMotion.areAnimationsEnabled();
        animateFabStyle(scheme.tertiaryContainer, scheme.onTertiaryContainer, restRadius, 0f, doAnim);
        if (!doAnim) {
            cancelOverlayAnimators();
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
                    c.animate().alpha(0f).translationY(-M3eComponents.dpF(getContext(), 12f))
                            .scaleX(0.92f).scaleY(0.92f).setDuration(160L).start();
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
        fabIcon.animate().setListener(null).cancel();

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
        setBackgroundColor(scheme.surfaceContainerLow);
        rightHairline.setBackgroundColor(M3eColorScheme.withAlpha(scheme.outlineVariant, 90));
        activePill.setColor(scheme.secondaryContainer,
                M3eColorScheme.withAlpha(scheme.onSecondaryContainer, scheme.isDark ? 28 : 22));

        if (fabRadiusAnimator != null) {
            fabRadiusAnimator.cancel();
            fabRadiusAnimator = null;
        }
        if (fabColorAnimator != null) {
            fabColorAnimator.cancel();
            fabColorAnimator = null;
        }
        fabIcon.animate().setListener(null).cancel();
        currentFabColor = fabMenuOpen ? scheme.tertiary : scheme.tertiaryContainer;
        currentFabIconColor = fabMenuOpen ? scheme.onTertiary : scheme.onTertiaryContainer;
        currentFabRadiusPx = M3eComponents.dpF(getContext(), fabMenuOpen ? 26f : 16f);
        fabBg.setColor(currentFabColor);
        fabBg.setCornerRadius(currentFabRadiusPx);
        fabRipple.setColor(ColorStateList.valueOf(M3eColorScheme.withAlpha(currentFabIconColor, 40)));
        fabIcon.setImageDrawable(M3eIcons.get(getContext(), M3eIcons.Icon.PLUS, 24f, currentFabIconColor));
        fabIcon.setRotation(fabMenuOpen ? 45f : 0f);
        fabContainer.setContentDescription(TdtuM3eStrings.get(
                fabMenuOpen ? "cd_close_quick_actions" : "cd_quick_actions"));

        refreshItemStyles(false, -1);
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
        post(() -> {
            if (pillAnimator == null && pendingPreDraw == null) {
                positionActivePill(selectedIndex, false);
            }
        });
    }

    private void refreshItemStyles(boolean animateChange, int prevIndex) {
        Context ctx = getContext();
        for (int i = 0; i < items.size(); i++) {
            boolean active = (i == selectedIndex);
            NavItem item = items.get(i);
            LinearLayout slot = itemViews.get(i);
            ImageView iv = itemIcons.get(i);
            TextView tv = itemLabels.get(i);
            RippleDrawable ripple = slotRipples.get(i);

            slot.setSelected(active);
            ripple.setColor(ColorStateList.valueOf(M3eColorScheme.withAlpha(
                    active ? scheme.onSecondaryContainer : scheme.onSurface,
                    active ? 32 : 24
            )));

            iv.animate().setListener(null).cancel();
            iv.setTranslationX(0f);
            iv.setTranslationY(0f);
            iv.setRotation(0f);
            if (active) {
                iv.setScaleX(1f);
                iv.setScaleY(1f);
                iv.setImageDrawable(M3eIcons.getFilled(ctx, item.icon, 22f, scheme.onSecondaryContainer));
                tv.setTextColor(scheme.secondary);
                tv.setTypeface(M3eTypography.typeface(700));
            } else {
                if (animateChange && i == prevIndex && M3eMotion.areAnimationsEnabled()) {
                    iv.setScaleX(1.08f);
                    iv.setScaleY(1.08f);
                    iv.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(180L)
                            .setInterpolator(M3eMotion.defaultEffects())
                            .start();
                } else {
                    iv.setScaleX(1f);
                    iv.setScaleY(1f);
                }
                iv.setImageDrawable(M3eIcons.get(ctx, item.icon, 22f, scheme.onSurfaceVariant));
                tv.setTextColor(scheme.onSurfaceVariant);
                tv.setTypeface(M3eTypography.typeface(500));
            }
            updateSlotContentDescription(i);
        }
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

    private void positionActivePill(final int index, final boolean animate) {
        positionActivePill(index, animate, 1);
    }

    private void positionActivePill(final int index, final boolean animate, final int dir) {
        if (items.isEmpty() || index < 0 || index >= itemViews.size() || index >= pillSlotWraps.size()) {
            return;
        }
        if (pillAnimator != null) {
            pillAnimator.cancel();
            pillAnimator = null;
        }
        clearPendingPreDraw();

        final View slot = itemViews.get(index);
        final View pillSlot = pillSlotWraps.get(index);
        if (navArea.getHeight() > 0 && slot.getHeight() > 0 && !itemsCol.isLayoutRequested()) {
            applyPillVerticalSpan(index, slot, pillSlot, animate, dir);
            return;
        }

        ViewTreeObserver vto = itemsCol.getViewTreeObserver();
        if (vto == null || !vto.isAlive()) {
            return;
        }
        final boolean[] handled = new boolean[]{false};
        pendingPreDrawHost = itemsCol;
        pendingPreDraw = new ViewTreeObserver.OnPreDrawListener() {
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
                View targetSlot = itemViews.get(index);
                View targetPillSlot = pillSlotWraps.get(index);
                if (navArea.getHeight() > 0 && targetSlot.getHeight() > 0) {
                    applyPillVerticalSpan(index, targetSlot, targetPillSlot, animate, dir);
                }
                return true;
            }
        };
        vto.addOnPreDrawListener(pendingPreDraw);
    }

    private void applyPillVerticalSpan(int index, View slot, View pillSlot, boolean animate, int dir) {
        final float targetTop = itemsCol.getTop() + slot.getTop() + pillSlot.getTop();
        final float targetBottom = targetTop + pillSlot.getHeight();
        final float minH = Math.max(1f, Math.min(M3eComponents.dpF(getContext(), 32f), pillSlot.getHeight()));
        final float startTop = activePill.getCurrentMin();
        final float startBottom = activePill.getCurrentMax();
        if (!animate || !M3eMotion.areAnimationsEnabled() || !activePill.hasSpan()
                || (Math.abs(targetTop - startTop) < 0.5f && Math.abs(targetBottom - startBottom) < 0.5f)) {
            activePill.setSpan(targetTop, targetBottom, 0f);
            return;
        }
        final float boundMax = Math.max(targetBottom, navArea.getHeight());
        final TimeInterpolator spatial = M3eMotion.expressiveSpatial();
        final ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(360L);
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(a -> {
            float rawT = (float) a.getAnimatedValue();
            float leadT = spatial.getInterpolation(M3eComponents.computeLiquidLeadInput(rawT));
            float trailT = spatial.getInterpolation(M3eComponents.computeLiquidTrailInput(rawT));
            float[] span = M3eComponents.computeLiquidPillSpan(
                    startTop, startBottom, targetTop, targetBottom,
                    rawT, leadT, trailT, minH, 0f, boundMax);
            activePill.setSpan(span[0], span[1], span[2]);
        });
        anim.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
                if (pillAnimator == anim) {
                    pillAnimator = null;
                }
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (pillAnimator == anim) {
                    pillAnimator = null;
                }
                if (!cancelled) {
                    activePill.setSpan(targetTop, targetBottom, 0f);
                }
            }
        });
        pillAnimator = anim;
        anim.start();
        if (index >= 0 && index < itemIcons.size()) {
            ImageView activeIv = itemIcons.get(index);
            activeIv.animate().setListener(null).cancel();
            activeIv.setTranslationY(dir * M3eComponents.dpF(getContext(), 5f));
            activeIv.setScaleX(0.78f);
            activeIv.setScaleY(0.78f);
            activeIv.setRotation(-dir * 8f);
            activeIv.animate()
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .rotation(0f)
                    .setDuration(300L)
                    .setInterpolator(M3eMotion.bouncyFab())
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

    private void cancelOverlayAnimators() {
        if (overlayScrim != null) {
            overlayScrim.animate().setListener(null).cancel();
        }
        if (menuStack != null) {
            for (int i = 0; i < menuStack.getChildCount(); i++) {
                View c = menuStack.getChildAt(i);
                if (c != null) {
                    c.animate().setListener(null).cancel();
                }
            }
        }
    }

    private void clearPendingPreDraw() {
        if (pendingPreDraw != null && pendingPreDrawHost != null) {
            ViewTreeObserver vto = pendingPreDrawHost.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(pendingPreDraw);
            }
        }
        pendingPreDraw = null;
        pendingPreDrawHost = null;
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
        if (hideOverlayRunnable != null) {
            removeCallbacks(hideOverlayRunnable);
            hideOverlayRunnable = null;
        }
        animate().setUpdateListener(null).setListener(null).cancel();
        if (pillAnimator != null) {
            pillAnimator.cancel();
            pillAnimator = null;
        }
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
        cancelOverlayAnimators();
        for (int i = 0; i < itemIcons.size(); i++) {
            ImageView iv = itemIcons.get(i);
            if (iv != null) {
                iv.setTranslationX(0f);
                iv.setTranslationY(0f);
                iv.setRotation(0f);
                iv.setScaleX(1f);
                iv.setScaleY(1f);
            }
        }
        clearPendingPreDraw();
        if (selectedIndex >= 0 && selectedIndex < itemViews.size() && selectedIndex < pillSlotWraps.size()) {
            View slot = itemViews.get(selectedIndex);
            View pillSlot = pillSlotWraps.get(selectedIndex);
            if (navArea.getHeight() > 0 && slot.getHeight() > 0 && pillSlot.getHeight() > 0) {
                float top = itemsCol.getTop() + slot.getTop() + pillSlot.getTop();
                activePill.setSpan(top, top + pillSlot.getHeight(), 0f);
            }
        }
        super.onDetachedFromWindow();
    }
}
