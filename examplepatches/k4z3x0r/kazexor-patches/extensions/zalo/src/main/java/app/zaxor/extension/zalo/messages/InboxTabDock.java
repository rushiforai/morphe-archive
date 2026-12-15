/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.OverScroller;

import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.navigation.GlassTabIndicator;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.navigation.UnreadGlow;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Floating iOS 27.3 RC Liquid Glass chat-classifier tab dock replacing Zalo's native
 * {@code ZdsTabBar} on the Messages screen:
 * <ul>
 *   <li>Pinned left pill ({@code [ ▽ Tất cả (N) ]}) with crisp filter funnel icon and glowing
 *   18dp circular red unread badge.</li>
 *   <li>Horizontally scrollable middle strip with 22dp fading edges, {@link OverScroller}
 *   momentum, and rubber-band over-scroll stretch: custom user colored frosted-glass tabs first,
 *   followed by {@code Ưu tiên}, {@code Khác}, and smart filters ({@code Chưa đọc}, {@code Nhóm},
 *   {@code Người lạ}, {@code OA}).</li>
 *   <li>Pinned right {@code +} quick-add button aligned directly under the top ActionBar's
 *   {@code +} button: 1 tap creates a new custom tab right on the bar, tapping an already-active
 *   custom tab opens the anchored 8-color frosted glass popover, and long-pressing any tab opens
 *   the direct top inline tab editor (rename, drag-reorder {@code ☰}, recolor, batch delete).</li>
 *   <li>Sliding glowing electric-blue Liquid Glass selection capsule ({@code 340ms} exponential
 *   curve) clipping smoothly to the scroll viewport.</li>
 * </ul>
 */
public final class InboxTabDock extends LiquidGlassView {
    static final String DOCK_TAG = "zaxor_inbox_tab_dock";
    static final int DOCK_HEIGHT_DP = 38;
    static final int DOCK_CORNER_DP = 19;
    static final int DOCK_SIDE_MARGIN_DP = 8;
    static final int TAB_WIDTH_DP = 104;
    static final int TAB_MIN_WIDTH_DP = 64;
    static final int TAB_MAX_WIDTH_DP = 128;
    static final int TAB_HEIGHT_DP = 30;
    static final int UNREAD_BADGE_COLOR = 0xFFFF454F;
    static final int ALL_UNSELECTED_BASE = 0xFF8793A3;
    static final int BUILTIN_UNSELECTED_BASE = 0xFF53647A;
    static final float SLIDE_DURATION_MS = 340f;
    static final float SLIDE_DECAY = 6.2f;
    private static final float SLIDE_NORM = 1f - (float) Math.exp(-SLIDE_DECAY);

    public interface Callbacks {
        void onSelectAll();
        void onSelectMode(InboxFilter.Mode mode);
        void onSelectCustomTag(ChatTags.Tag tag, View tabView, boolean alreadySelected);
        void onLongPressTab(String initialTagId);
        void onQuickAddTab();
    }

    private final Paint lensPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect targetRect = new Rect();
    private final Rect viewportBounds = new Rect();
    private final RectF previousRect = new RectF();
    private final RectF currentRect = new RectF();
    private final int[] dockLoc = new int[2];
    private final int[] childLoc = new int[2];

    private final HorizontalScrollView scroller;
    private final LinearLayout scrollRow;
    private final TabStripRow stripRow;
    private final TabPillView allTab;
    private final View addDivider;
    private final Button addButton;
    private final Callbacks callbacks;

    private View conversationBackdrop;
    private boolean sampling;
    private boolean liquidEnabled = true;
    private boolean softBlurEnabled;
    private boolean darkMode;
    private boolean alwaysSampleBackdrop;
    private boolean nativeFilterFloated;

    private View selectedTab;
    private String selectedKey;
    private int selectedAccentColor;
    private long selectionChangedAt;

    private final ViewTreeObserver.OnPreDrawListener syncBackdropListener = () -> {
        View src = conversationBackdrop;
        boolean shouldSample = liquidEnabled && src != null
            && (alwaysSampleBackdrop || src.canScrollVertically(-1));
        if (sampling != shouldSample) {
            sampling = shouldSample;
            setBackdropSource(shouldSample ? src : null);
        }
        return true;
    };
    private ViewTreeObserver registeredObserver;

    public InboxTabDock(Context context, Callbacks callbacks) {
        super(context);
        this.callbacks = callbacks;
        setTag(DOCK_TAG);
        setPressEffect(false);
        setCornerRadius(dpf(context, DOCK_CORNER_DP));

        scroller = new HorizontalScrollView(context);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setFillViewport(true);
        scroller.setClipToPadding(true);
        scroller.setClipChildren(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            scroller.setOutlineProvider(ViewOutlineProvider.BOUNDS);
            scroller.setClipToOutline(true);
        }
        scroller.setHorizontalFadingEdgeEnabled(true);
        scroller.setFadingEdgeLength(dp(context, 30));
        scroller.setPadding(0, 0, dp(context, 6), 0);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            scroller.setOnScrollChangeListener((v, sx, sy, osx, osy) -> invalidate());
        } else {
            scroller.getViewTreeObserver().addOnScrollChangedListener(this::invalidate);
        }

        scrollRow = new LinearLayout(context);
        scrollRow.setOrientation(LinearLayout.HORIZONTAL);
        scrollRow.setGravity(Gravity.CENTER_VERTICAL);
        scrollRow.setClipChildren(true);
        scroller.addView(scrollRow, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        stripRow = new TabStripRow(context, scroller);
        stripRow.setOrientation(LinearLayout.HORIZONTAL);
        stripRow.setGravity(Gravity.CENTER_VERTICAL);
        stripRow.setClipChildren(true);

        allTab = new TabPillView(context);
        allTab.setAllCaps(false);
        allTab.setMinWidth(0);
        allTab.setMaxLines(1);
        allTab.setEllipsize(TextUtils.TruncateAt.END);
        allTab.setShowFunnel(true);
        allTab.setOnClickListener(v -> {
            hapticTick(v);
            if (this.callbacks != null) this.callbacks.onSelectAll();
        });
        allTab.setOnLongClickListener(v -> {
            hapticTick(v);
            if (this.callbacks != null) this.callbacks.onLongPressTab(null);
            return true;
        });
        LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, TAB_HEIGHT_DP));
        allTab.setMinWidth(dp(context, 84));
        int tabMarginH = dp(context, 4);
        allLp.setMargins(tabMarginH, dp(context, 4), dp(context, 2), dp(context, 4));
        stripRow.addView(allTab, allLp);

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        stripRow.addView(scroller, scrollLp);

        addDivider = new View(context);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
            Math.max(1, dp(context, 1)), dp(context, 18));
        divLp.gravity = Gravity.CENTER_VERTICAL;
        divLp.setMarginStart(dp(context, 2));
        stripRow.addView(addDivider, divLp);

        addButton = new Button(context, null, android.R.attr.borderlessButtonStyle);
        addButton.setText("+");
        addButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        addButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        addButton.setIncludeFontPadding(false);
        addButton.setMinWidth(0);
        addButton.setMinimumWidth(0);
        addButton.setPadding(0, 0, 0, 0);
        addButton.setGravity(Gravity.CENTER);
        addButton.setOnClickListener(v -> {
            hapticTick(v);
            if (this.callbacks != null) this.callbacks.onQuickAddTab();
        });
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
            dp(context, 38), ViewGroup.LayoutParams.MATCH_PARENT);
        stripRow.addView(addButton, addLp);
        stripRow.alignAddButton(addButton);

        addView(stripRow, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // ==================== pure helpers (unit-tested) ====================

    /** Smooth 340ms exponential glide curve matching iOS 27.3 RC active pill motion. */
    public static float easeSlide(float rawProgress) {
        if (rawProgress <= 0f) return 0f;
        if (rawProgress >= 1f) return 1f;
        float value = (1f - (float) Math.exp(-SLIDE_DECAY * rawProgress)) / SLIDE_NORM;
        return Math.max(0f, Math.min(1f, value));
    }

    /** Formats a compact circular unread badge counter ("", "4", "99+"). */
    public static String formatBadgeText(int count) {
        if (count <= 0) return "";
        return count > 99 ? "99+" : Integer.toString(count);
    }

    /** Returns {@code { fillArgb, strokeArgb, movingShadowArgb }} for the sliding glowing active pill. */
    public static int[] resolveActivePillColors(boolean dark) {
        return dark
            ? new int[] { 0xB00755BE, 0x99A9D9FF, 0x337DF8FF }
            : new int[] { 0x990068FF, 0xBB99CCFF, 0x553B7AEC };
    }

    /** Returns {@code { topArgb, bottomArgb, strokeArgb }} for an unselected frosted colored tab pill. */
    public static int[] resolveFrostedGradientColors(int baseColor, boolean dark) {
        int rgb = baseColor & 0x00FFFFFF;
        int top = (dark ? 0x1A000000 : 0x0C000000) | rgb;
        int bottom = (dark ? 0x36000000 : 0x26000000) | rgb;
        int stroke = (dark ? 0x38000000 : 0x39000000) | rgb;
        return new int[] { top, bottom, stroke };
    }

    // ==================== lifecycle & backdrop ====================

    public void setConversationBackdrop(View listView, boolean alwaysSample) {
        this.conversationBackdrop = listView;
        this.alwaysSampleBackdrop = alwaysSample;
        this.sampling = false;
        setSampleBelowSource(false);
        setSampleNearestSourceEdge(false);
        setDynamicBackground(liquidEnabled);
        if (liquidEnabled && listView != null && (alwaysSample || listView.canScrollVertically(-1))) {
            sampling = true;
            setBackdropSource(listView);
        } else {
            setBackdropSource(null);
        }
    }

    public void setNativeFilterFloated(boolean floated) {
        this.nativeFilterFloated = floated;
        allTab.setShowFunnel(!floated);
        allTab.setReserveLeftSpace(true);
    }

    public View getAllTabView() {
        return allTab;
    }

    public HorizontalScrollView getScroller() {
        return scroller;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (liquidEnabled) {
            LiquidGlassNav.registerHeader(this);
            LiquidGlassNav.applyThemeEdge(this, ZaloUi.isDarkMode(getContext(), this));
        }
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.removeOnPreDrawListener(syncBackdropListener);
            vto.addOnPreDrawListener(syncBackdropListener);
            registeredObserver = vto;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        ViewTreeObserver vto = registeredObserver != null && registeredObserver.isAlive()
            ? registeredObserver : getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.removeOnPreDrawListener(syncBackdropListener);
        }
        registeredObserver = null;
        super.onDetachedFromWindow();
    }

    // ==================== state rendering ====================

    public void renderState(
            boolean dark,
            boolean vietnamese,
            boolean glassOn,
            boolean softBlur,
            boolean showCounts,
            boolean tagsEnabled,
            List<ChatTags.Tag> customTags,
            Set<InboxFilter.Mode> visibleModes,
            InboxFilter.Mode activeMode,
            String activeTagId,
            InboxFilter.CountSnapshot counts,
            String scrollToTagId
    ) {
        Context ctx = getContext();
        this.darkMode = dark;
        this.liquidEnabled = glassOn;
        this.softBlurEnabled = softBlur;

        boolean fullBleed = glassOn && LiquidGlassNav.isFullBleedEnabled(ctx);
        boolean m3Style = glassOn && LiquidGlassNav.isAndroid18M3Style(ctx);
        if (m3Style) {
            setBackdropSource(null);
            setDynamicBackground(false);
            sampling = false;
            setCornerRadius(dpf(ctx, 16f));
            setForeground(null);
            setBackground(LiquidGlassNav.createM3TonalSurfaceDrawable(this, dark, 16f, false));
        } else if (glassOn) {
            setCornerRadius(dpf(ctx, DOCK_CORNER_DP));
            setDynamicBackground(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setBackdropBaseColor(dark ? (fullBleed ? 0xFF101319 : 0xFF172030) : 0xFFEEF5FF);
                LiquidGlassNav.styleSurface(this, ctx, dark, softBlur);
                setBackground(null);
            } else {
                LiquidGlassNav.GlassConfig cfg = LiquidGlassNav.GlassConfig.fromPrefs(ctx);
                setBackground(ChatScreenGlass.createSurfaceDrawable(ctx, dark, softBlur, cfg, DOCK_CORNER_DP, false));
            }
            if (!softBlur) {
                setForeground(LiquidGlassNav.createCrystalRimDrawable(dark, false));
            } else {
                setForeground(null);
            }
        } else {
            setBackdropSource(null);
            setDynamicBackground(false);
            sampling = false;
            setCornerRadius(dpf(ctx, DOCK_CORNER_DP));
            setForeground(null);
            GradientDrawable flat = new GradientDrawable();
            flat.setColor(ZaloUi.surface(ctx, dark));
            flat.setCornerRadius(dpf(ctx, DOCK_CORNER_DP));
            flat.setStroke(Math.max(1, dp(ctx, 1)), ZaloUi.divider(ctx, dark));
            setBackground(flat);
        }

        // 1. Update pinned left "Tất cả" pill
        boolean allActive = activeTagId == null && activeMode == InboxFilter.Mode.ALL;
        allTab.setText(InboxFilter.Mode.ALL.label(vietnamese));
        allTab.setReserveLeftSpace(true);
        allTab.setShowFunnel(!nativeFilterFloated);
        int totalUnread = showCounts && counts != null ? counts.unreadFor(InboxFilter.Mode.UNREAD) : 0;
        allTab.setUnread(totalUnread, vietnamese);
        allTab.setAccentDotColor(0);
        styleTabPill(allTab, allActive, ALL_UNSELECTED_BASE, dark, glassOn, false);

        View nextSelected = allActive ? allTab : null;
        String nextKey = allActive ? "ALL" : null;
        int nextAccent = ZaloUi.accentColor(dark);

        // 2. Rebuild middle scrollable strip: Custom user tabs first, then built-in tabs
        scrollRow.removeAllViews();
        int tabMinWidth = dp(ctx, TAB_MIN_WIDTH_DP);
        int tabMaxWidth = dp(ctx, TAB_MAX_WIDTH_DP);
        int tabHeight = dp(ctx, TAB_HEIGHT_DP);
        int marginH = dp(ctx, 2);
        int marginV = dp(ctx, 4);
        View scrollTarget = null;

        if (tagsEnabled && customTags != null) {
            for (ChatTags.Tag tag : customTags) {
                boolean active = tag.id.equals(activeTagId);
                TabPillView pill = new TabPillView(ctx);
                pill.setAllCaps(false);
                pill.setMinWidth(tabMinWidth);
                pill.setMaxLines(1);
                pill.setHorizontallyScrolling(false);
                pill.setMaxWidth(tabMaxWidth);
                pill.setEllipsize(TextUtils.TruncateAt.END);
                pill.setText(tag.name);
                pill.setContentDescription(tag.name);
                int unread = showCounts && counts != null ? counts.unreadForTag(tag.id) : 0;
                pill.setUnread(unread, vietnamese);
                pill.setAccentDotColor(tag.color);
                styleTabPill(pill, active, tag.color, dark, glassOn, true);
                pill.setOnClickListener(v -> {
                    hapticTick(v);
                    if (callbacks != null) callbacks.onSelectCustomTag(tag, v, active);
                });
                pill.setOnLongClickListener(v -> {
                    hapticTick(v);
                    if (callbacks != null) callbacks.onLongPressTab(tag.id);
                    return true;
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, tabHeight);
                lp.setMargins(marginH, marginV, marginH, marginV);
                scrollRow.addView(pill, lp);
                if (active) {
                    nextSelected = pill;
                    nextKey = "TAG:" + tag.id;
                    nextAccent = tag.color;
                }
                if (scrollToTagId != null && scrollToTagId.equals(tag.id)) {
                    scrollTarget = pill;
                }
            }
        }

        // Built-in tabs filtered by user visibility toggles (default: Ưu tiên, Khác; extra tabs toggleable)
        for (InboxFilter.Mode mode : InboxFilter.TOGGLEABLE_MODES) {
            if (visibleModes != null && !visibleModes.contains(mode)) continue;
            boolean active = activeTagId == null && activeMode == mode;
            TabPillView pill = new TabPillView(ctx);
            pill.setAllCaps(false);
            pill.setMinWidth(tabMinWidth);
            pill.setMaxLines(1);
            pill.setHorizontallyScrolling(false);
            pill.setMaxWidth(tabMaxWidth);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setText(mode.label(vietnamese));
            pill.setContentDescription(mode.label(vietnamese));
            int unread = showCounts && counts != null ? counts.unreadFor(mode) : 0;
            pill.setUnread(unread, vietnamese);
            pill.setAccentDotColor(0);
            styleTabPill(pill, active, BUILTIN_UNSELECTED_BASE, dark, glassOn, false);
            pill.setOnClickListener(v -> {
                hapticTick(v);
                if (callbacks != null) callbacks.onSelectMode(mode);
            });
            pill.setOnLongClickListener(v -> {
                hapticTick(v);
                if (callbacks != null) callbacks.onLongPressTab(null);
                return true;
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, tabHeight);
            lp.setMargins(marginH, marginV, marginH, marginV);
            scrollRow.addView(pill, lp);
            if (active) {
                nextSelected = pill;
                nextKey = "MODE:" + mode.name();
                nextAccent = ZaloUi.accentColor(dark);
            }
        }

        // 3. Update pinned right '+' quick-add button and subtle hairline separator
        boolean canAdd = tagsEnabled && (customTags == null || customTags.size() < ChatTags.MAX_TAGS);
        addDivider.setVisibility(canAdd ? View.VISIBLE : View.GONE);
        addDivider.setBackgroundColor(dark ? 0x24FFFFFF : 0x1F12243D);
        addButton.setVisibility(canAdd ? View.VISIBLE : View.GONE);
        addButton.setContentDescription(vietnamese ? "Th\u00eam tab t\u00f9y ch\u1ec9nh" : "Add custom tab");
        addButton.setTextColor((fullBleed && dark) ? 0xFFF4F7FC : ZaloUi.accentColor(dark));

        boolean keyChanged = nextKey != null && selectedKey != null && !nextKey.equals(selectedKey);
        selectTabView(nextSelected, nextKey, nextAccent);

        if (scrollTarget != null) {
            final View target = scrollTarget;
            scroller.post(() -> {
                int targetRight = target.getRight();
                int scrollTo = Math.max(0, targetRight - scroller.getWidth());
                scroller.smoothScrollTo(scrollTo, 0);
            });
        } else if (keyChanged) {
            if (nextSelected != null && isInsideScroller(nextSelected)) {
                final View target = nextSelected;
                final int edgePad = dp(ctx, 18);
                scroller.post(() -> {
                    int viewportW = scroller.getWidth();
                    if (viewportW <= 0) return;
                    int sx = scroller.getScrollX();
                    int leftBound = target.getLeft() - edgePad;
                    int rightBound = target.getRight() + edgePad;
                    if (leftBound < sx) {
                        scroller.smoothScrollTo(Math.max(0, leftBound), 0);
                    } else if (rightBound > sx + viewportW) {
                        scroller.smoothScrollTo(Math.max(0, rightBound - viewportW), 0);
                    }
                });
            } else if (allActive) {
                scroller.post(() -> {
                    if (scroller.getScrollX() > 0) {
                        scroller.smoothScrollTo(0, 0);
                    }
                });
            }
        }
    }

    private void styleTabPill(TabPillView pill, boolean active, int baseColor, boolean dark, boolean glassOn, boolean customTag) {
        pill.setSelected(active);
        pill.setSelectedTextSize(active);
        boolean m3Style = glassOn && LiquidGlassNav.isAndroid18M3Style(getContext());
        if (active) {
            pill.setBackgroundColor(Color.TRANSPARENT);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            int activeTextColor;
            if (m3Style) {
                activeTextColor = dark ? 0xFFC2E7FF : 0xFF001D35;
            } else {
                activeTextColor = glassOn ? Color.WHITE : ZaloUi.accentColor(dark);
            }
            pill.setTextColor(activeTextColor);
            pill.setFunnelColor(activeTextColor);
        } else {
            if (m3Style) {
                int rippleColor = dark ? 0x24C2E7FF : 0x180068FF;
                GradientDrawable mask = new GradientDrawable();
                mask.setCornerRadius(dpf(getContext(), 12f));
                mask.setColor(Color.WHITE);
                GradientDrawable chipBg = new GradientDrawable();
                chipBg.setCornerRadius(dpf(getContext(), 12f));
                chipBg.setColor(dark ? 0xFF242B37 : 0xFFFFFFFF);
                chipBg.setStroke(Math.max(1, dp(getContext(), 1)), dark ? 0xFF3D4759 : 0xFFC7D2E2);
                pill.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), chipBg, mask));
            } else if (glassOn) {
                // Clean iOS 26 segmented crystal style: zero noisy inner double-borders.
                // Custom tags carry a delicate borderless pastel whisper + crisp colored dot;
                // built-in tabs stay completely transparent with soft tap ripple.
                int rippleColor = dark ? 0x24FFFFFF : 0x140068FF;
                GradientDrawable mask = new GradientDrawable();
                mask.setCornerRadius(dpf(getContext(), DOCK_CORNER_DP));
                mask.setColor(Color.WHITE);
                if (customTag && baseColor != 0) {
                    GradientDrawable softFill = new GradientDrawable();
                    softFill.setCornerRadius(dpf(getContext(), DOCK_CORNER_DP));
                    softFill.setColor(((dark ? 0x1E : 0x14) << 24) | (baseColor & 0x00FFFFFF));
                    pill.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), softFill, mask));
                } else {
                    pill.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask));
                }
            } else {
                pill.setBackgroundColor(Color.TRANSPARENT);
            }
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            int inactiveTextColor = dark ? 0xFFD8E1EE : 0xFF334155;
            pill.setTextColor(inactiveTextColor);
            pill.setFunnelColor(inactiveTextColor);
        }
        pill.centerLabel();
    }

    private void selectTabView(View tab, String key, int accentColor) {
        boolean keyChanged = key != null && selectedKey != null && !key.equals(selectedKey);
        if (keyChanged && !currentRect.isEmpty()) {
            previousRect.set(currentRect);
            selectionChangedAt = SystemClock.uptimeMillis();
        } else if (selectedKey == null && key != null) {
            previousRect.setEmpty();
        }
        selectedTab = tab;
        selectedKey = key;
        selectedAccentColor = accentColor;
        invalidate();
    }

    // ==================== sliding glowing active capsule draw ====================

    @Override
    protected void onDraw(Canvas canvas) {
        if (liquidEnabled) {
            super.onDraw(canvas);
        }
        if (selectedTab == null || selectedTab.getWidth() <= 0 || !selectedTab.isShown()) {
            return;
        }
        locate(selectedTab, targetRect);
        if (targetRect.width() <= 0 || targetRect.height() <= 0) return;

        float rawProgress;
        if (previousRect.isEmpty() || !areAnimatorsEnabledSafe()) {
            rawProgress = 1f;
        } else {
            long elapsed = Math.max(0L, SystemClock.uptimeMillis() - selectionChangedAt);
            rawProgress = Math.min(1f, elapsed / SLIDE_DURATION_MS);
        }
        float eased = easeSlide(rawProgress);
        if (rawProgress >= 1f || previousRect.isEmpty()) {
            currentRect.set(targetRect);
        } else {
            currentRect.set(
                previousRect.left + (targetRect.left - previousRect.left) * eased,
                previousRect.top + (targetRect.top - previousRect.top) * eased,
                previousRect.right + (targetRect.right - previousRect.right) * eased,
                previousRect.bottom + (targetRect.bottom - previousRect.bottom) * eased
            );
        }

        int save = canvas.save();
        if (isInsideScroller(selectedTab)) {
            locate(scroller, viewportBounds);
            canvas.clipRect(viewportBounds);
        }

        boolean m3Style = liquidEnabled && LiquidGlassNav.isAndroid18M3Style(getContext());
        if (m3Style) {
            float m3Radius = dpf(getContext(), 12f);
            lensPaint.setStyle(Paint.Style.FILL);
            lensPaint.setShader(null);
            lensPaint.setColor(darkMode ? 0xFF004A77 : 0xFFC2E7FF);
            canvas.drawRoundRect(currentRect, m3Radius, m3Radius, lensPaint);

            lensPaint.setStyle(Paint.Style.STROKE);
            lensPaint.setStrokeWidth(Math.max(1f, dpf(getContext(), 1f)));
            lensPaint.setColor(darkMode ? 0xFF287BB2 : 0xFF8CCBF7);
            canvas.drawRoundRect(currentRect, m3Radius, m3Radius, lensPaint);
        } else if (liquidEnabled) {
            int[] colors = resolveActivePillColors(darkMode);
            float radius = currentRect.height() / 2f;

            // Subtle trailing glow shadow while gliding
            if (rawProgress < 1f) {
                float dy = dpf(getContext(), 2f);
                lensPaint.setStyle(Paint.Style.FILL);
                lensPaint.setShader(null);
                lensPaint.setColor(colors[2]);
                canvas.drawRoundRect(
                    currentRect.left, currentRect.top + dy,
                    currentRect.right, currentRect.bottom + dy,
                    radius, radius, lensPaint);
            }

            // Rich, crisp gradient active glass capsule (vibrant Zalo blue or custom tag tint)
            int baseAccent = selectedAccentColor != 0 ? selectedAccentColor : ZaloUi.accentColor(darkMode);
            int topGrad = darkMode
                ? (0xEE000000 | brighten(baseAccent, 0.08f))
                : (0xFF000000 | brighten(baseAccent, 0.04f));
            int botGrad = darkMode
                ? (0xE0000000 | darken(baseAccent, 0.10f))
                : (0xFF000000 | darken(baseAccent, 0.14f));
            lensPaint.setStyle(Paint.Style.FILL);
            lensPaint.setShader(new LinearGradient(
                currentRect.left, currentRect.top, currentRect.left, currentRect.bottom,
                topGrad, botGrad, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(currentRect, radius, radius, lensPaint);

            // Delicate top-specular inner hairline rim
            lensPaint.setShader(null);
            lensPaint.setStyle(Paint.Style.STROKE);
            lensPaint.setStrokeWidth(Math.max(1f, dpf(getContext(), 0.9f)));
            lensPaint.setColor(darkMode ? 0x5AFFFFFF : 0x52FFFFFF);
            canvas.drawRoundRect(currentRect, radius, radius, lensPaint);
        } else {
            // Non-glass mode: clean accent bottom bar under the active tab
            float barH = dpf(getContext(), 2.5f);
            float inset = dpf(getContext(), 10f);
            lensPaint.setStyle(Paint.Style.FILL);
            lensPaint.setShader(null);
            lensPaint.setColor(selectedAccentColor != 0 ? selectedAccentColor : ZaloUi.accentColor(darkMode));
            canvas.drawRoundRect(
                currentRect.left + inset, getHeight() - barH,
                currentRect.right - inset, getHeight(),
                barH / 2f, barH / 2f, lensPaint);
        }

        canvas.restoreToCount(save);
        if (rawProgress < 1f) {
            postInvalidateOnAnimation();
        }
    }

    private boolean isInsideScroller(View view) {
        ViewParent p = view.getParent();
        return p != null && p.getParent() == scroller;
    }

    private void locate(View view, Rect out) {
        getLocationInWindow(dockLoc);
        view.getLocationInWindow(childLoc);
        int left = childLoc[0] - dockLoc[0];
        int top = childLoc[1] - dockLoc[1];
        out.set(left, top, left + view.getWidth(), top + view.getHeight());
    }

    static Drawable createFrostedGlass(Context context, int baseColor, boolean dark) {
        int[] colors = resolveFrostedGradientColors(baseColor, dark);
        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, new int[] { colors[0], colors[1] });
        bg.setCornerRadius(dpf(context, DOCK_CORNER_DP));
        bg.setStroke(Math.max(1, dp(context, 1)), colors[2]);
        int rippleColor = dark ? 0x27FFFFFF : 0x19000000;
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, null);
    }

    private static boolean areAnimatorsEnabledSafe() {
        try {
            return Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void hapticTick(View view) {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } catch (Throwable ignored) { }
    }

    private static int brighten(int argb, float amount) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        r = Math.min(255, Math.round(r + (255 - r) * amount));
        g = Math.min(255, Math.round(g + (255 - g) * amount));
        b = Math.min(255, Math.round(b + (255 - b) * amount));
        return (r << 16) | (g << 8) | b;
    }

    private static int darken(int argb, float amount) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        r = Math.max(0, Math.round(r * (1f - amount)));
        g = Math.max(0, Math.round(g * (1f - amount)));
        b = Math.max(0, Math.round(b * (1f - amount)));
        return (r << 16) | (g << 8) | b;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static float dpf(Context context, float value) {
        return value * context.getResources().getDisplayMetrics().density;
    }

    // ==================== TabPillView (with funnel icon + glowing red circular unread badge) ====================

    private static final class TabPillView extends Button {
        private static final int LABEL_PADDING_DP = 6;
        private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint funnelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path funnelPath = new Path();

        private String badge = "";
        private float baseTextSize;
        private float selectedTextSize;
        private boolean showFunnel;
        private boolean reserveLeftSpace;
        private int funnelColor = 0xFFE3E9F2;
        private int accentDotColor;

        private RadialGradient cachedGlow;
        private float glowCx;
        private float glowCy;
        private float glowRadius;

        TabPillView(Context context) {
            super(context, null, android.R.attr.borderlessButtonStyle);
            setStateListAnimator(null);
            setGravity(Gravity.CENTER);
            setIncludeFontPadding(false);
            setSingleLine(true);
            setEllipsize(TextUtils.TruncateAt.END);

            int dimenId = context.getResources().getIdentifier("f5", "dimen", context.getPackageName());
            if (dimenId != 0) {
                setTextSize(TypedValue.COMPLEX_UNIT_PX, context.getResources().getDimension(dimenId));
            } else {
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            }
            baseTextSize = getTextSize();
            selectedTextSize = baseTextSize + TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 1f, getResources().getDisplayMetrics());

            funnelPaint.setStyle(Paint.Style.STROKE);
            funnelPaint.setStrokeCap(Paint.Cap.ROUND);
            funnelPaint.setStrokeJoin(Paint.Join.ROUND);
            funnelPaint.setStrokeWidth(Math.max(1.5f, dpf(context, 1.35f)));

            centerLabel();
        }

        void setShowFunnel(boolean show) {
            if (showFunnel == show) return;
            showFunnel = show;
            centerLabel();
            invalidate();
        }

        void setReserveLeftSpace(boolean reserve) {
            if (reserveLeftSpace == reserve) return;
            reserveLeftSpace = reserve;
            centerLabel();
        }

        void setFunnelColor(int color) {
            if (funnelColor == color) return;
            funnelColor = color;
            if (showFunnel) invalidate();
        }

        void setAccentDotColor(int color) {
            if (accentDotColor == color) return;
            accentDotColor = color;
            centerLabel();
            invalidate();
        }

        void setSelectedTextSize(boolean selected) {
            float target = selected ? selectedTextSize : baseTextSize;
            if (getTextSize() != target) {
                setTextSize(TypedValue.COMPLEX_UNIT_PX, target);
            }
        }

        void setUnread(int count, boolean vietnamese) {
            String next = formatBadgeText(count);
            if (badge.equals(next)) return;
            badge = next;
            CharSequence label = getText();
            if (count <= 0) {
                setContentDescription(label);
            } else {
                setContentDescription(label + ", " + count
                    + (vietnamese ? " tin nh\u1eafn ch\u01b0a \u0111\u1ecdc" : " unread messages"));
            }
            centerLabel();
            invalidate();
        }

        void centerLabel() {
            Context ctx = getContext();
            boolean hasBadge = !badge.isEmpty();
            boolean hasDot = !isSelected() && !showFunnel && accentDotColor != 0;
            int padLeft;
            int padRight;
            if (hasBadge) {
                padLeft = (showFunnel || reserveLeftSpace) ? dp(ctx, 26) : dp(ctx, 14);
                padRight = dp(ctx, 27);
            } else if (showFunnel || reserveLeftSpace) {
                padLeft = dp(ctx, 24);
                padRight = dp(ctx, 14);
            } else if (hasDot) {
                padLeft = dp(ctx, 20);
                padRight = dp(ctx, 12);
            } else {
                padLeft = dp(ctx, 12);
                padRight = dp(ctx, 12);
            }
            setPadding(padLeft, 0, padRight, 0);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            boolean drawDot = !isSelected() && !showFunnel && accentDotColor != 0;
            if (!showFunnel && !drawDot && badge.isEmpty()) return;

            int save = canvas.save();
            canvas.translate(getScrollX(), getScrollY());

            if (showFunnel) {
                drawFunnelIcon(canvas);
            } else if (drawDot) {
                float r = dpf(getContext(), 2.8f);
                float cx = dpf(getContext(), 10.5f);
                float cy = getHeight() * 0.5f;
                badgePaint.setShader(null);
                badgePaint.setStyle(Paint.Style.FILL);
                badgePaint.setColor(0xFF000000 | (accentDotColor & 0x00FFFFFF));
                canvas.drawCircle(cx, cy, r, badgePaint);
            }
            if (!badge.isEmpty()) {
                drawUnreadBadge(canvas);
            }

            canvas.restoreToCount(save);
        }

        private void drawFunnelIcon(Canvas canvas) {
            Context ctx = getContext();
            float size = dpf(ctx, 11.5f);
            float left = dpf(ctx, 10f);
            float top = (getHeight() - size) / 2f;
            float right = left + size;
            float midX = left + size / 2f;
            float neckHalf = size * 0.14f;
            float neckY = top + size * 0.52f;
            float bottomY = top + size;

            funnelPath.reset();
            funnelPath.moveTo(left, top);
            funnelPath.lineTo(right, top);
            funnelPath.lineTo(midX + neckHalf, neckY);
            funnelPath.lineTo(midX + neckHalf, bottomY - size * 0.08f);
            funnelPath.lineTo(midX - neckHalf, bottomY);
            funnelPath.lineTo(midX - neckHalf, neckY);
            funnelPath.close();

            funnelPaint.setColor(funnelColor);
            canvas.drawPath(funnelPath, funnelPaint);
        }

        private void drawUnreadBadge(Canvas canvas) {
            Context ctx = getContext();
            float radius = dp(ctx, 18) / 2f;
            float cx = getWidth() - radius - dp(ctx, 4) - 3f;
            float cy = getHeight() / 2f;

            // Breathing RadialGradient halo behind the red circle (zero allocations per frame)
            boolean glowEnabled = UnreadGlow.isEnabled(ctx);
            if (glowEnabled) {
                float baseHalo = radius * 1.5f;
                if (cachedGlow == null || cx != glowCx || cy != glowCy || baseHalo != glowRadius) {
                    glowCx = cx;
                    glowCy = cy;
                    glowRadius = baseHalo;
                    cachedGlow = new RadialGradient(
                        cx, cy, baseHalo,
                        new int[] { 0x81FF404F, 0x36FF404F, 0x00FF404F },
                        new float[] { 0f, 0.48f, 1f },
                        Shader.TileMode.CLAMP);
                }
                float pulse = GlassTabIndicator.unreadPulse();
                float scale = 0.90f + 0.22f * pulse;
                badgePaint.setShader(cachedGlow);
                badgePaint.setAlpha(Math.round(34f + 221f * pulse));
                int glowSave = canvas.save();
                canvas.scale(scale, scale, cx, cy);
                canvas.drawCircle(cx, cy, baseHalo, badgePaint);
                canvas.restoreToCount(glowSave);
                badgePaint.setShader(null);
                badgePaint.setAlpha(255);
                if (isShown() && hasWindowFocus() && areAnimatorsEnabledSafe()) {
                    postInvalidateDelayed(32L);
                }
            }

            // Solid 18dp circular crimson red badge
            badgePaint.setStyle(Paint.Style.FILL);
            badgePaint.setColor(UNREAD_BADGE_COLOR);
            canvas.drawCircle(cx, cy, radius, badgePaint);

            // Crisp centered white counter text
            badgePaint.setColor(Color.WHITE);
            badgePaint.setTextAlign(Paint.Align.CENTER);
            badgePaint.setTypeface(Typeface.DEFAULT_BOLD);
            float textPx = dp(ctx, 10);
            if (badge.length() > 2) {
                textPx = dp(ctx, 8);
            }
            badgePaint.setTextSize(textPx);
            float baseline = cy - (badgePaint.ascent() + badgePaint.descent()) / 2f;
            canvas.drawText(badge, cx, baseline, badgePaint);
        }
    }

    // ==================== TabStripRow (momentum scroll + over-scroll elastic stretch + '+' align) ====================

    private static final class TabStripRow extends LinearLayout {
        private final HorizontalScrollView scroller;
        private final OverScroller momentum;
        private final int touchSlop;
        private final int minFlingVelocity;
        private final int maxFlingVelocity;
        private final int[] addLocation = new int[2];

        private Button addButton;
        private int headerPlusId;
        private VelocityTracker velocity;
        private float downX;
        private float downY;
        private int startScroll;
        private boolean tracking;
        private boolean dragging;

        private final Runnable advanceMomentum = new Runnable() {
            @Override
            public void run() {
                if (!momentum.computeScrollOffset()) return;
                scroller.scrollTo(momentum.getCurrX(), 0);
                if (!momentum.isFinished()) {
                    postOnAnimation(this);
                }
            }
        };

        private final ViewTreeObserver.OnPreDrawListener alignPlusListener = () -> {
            if (addButton == null || headerPlusId == 0 || addButton.getWidth() <= 0) return true;
            View root = getRootView();
            if (root == null) return true;
            View headerPlus = root.findViewById(headerPlusId);
            if (headerPlus == null || !headerPlus.isShown() || headerPlus.getWidth() <= 0) return true;
            headerPlus.getLocationInWindow(addLocation);
            float targetCenter = addLocation[0] + headerPlus.getWidth() / 2f;
            getLocationInWindow(addLocation);
            float localTarget = targetCenter - addLocation[0];
            float currentCenter = addButton.getLeft() + addButton.getWidth() / 2f;
            float shift = localTarget - currentCenter;
            if (Math.abs(addButton.getTranslationX() - shift) >= 0.5f) {
                addButton.setTranslationX(shift);
            }
            return true;
        };
        private ViewTreeObserver registeredObserver;

        TabStripRow(Context context, HorizontalScrollView scroller) {
            super(context);
            this.scroller = scroller;
            this.momentum = new OverScroller(context);
            ViewConfiguration vc = ViewConfiguration.get(context);
            this.touchSlop = vc.getScaledTouchSlop();
            this.minFlingVelocity = vc.getScaledMinimumFlingVelocity();
            this.maxFlingVelocity = vc.getScaledMaximumFlingVelocity();
        }

        void alignAddButton(Button button) {
            this.addButton = button;
            this.headerPlusId = getResources().getIdentifier(
                "action_bar_plus_btn", "id", getContext().getPackageName());
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(alignPlusListener);
                vto.addOnPreDrawListener(alignPlusListener);
                registeredObserver = vto;
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            stopMomentum();
            recycleVelocity();
            ViewTreeObserver vto = registeredObserver != null && registeredObserver.isAlive()
                ? registeredObserver : getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(alignPlusListener);
            }
            registeredObserver = null;
            super.onDetachedFromWindow();
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                stopMomentum();
                tracking = true;
                dragging = false;
                downX = ev.getX();
                downY = ev.getY();
                startScroll = scroller.getScrollX();
                recycleVelocity();
                velocity = VelocityTracker.obtain();
                velocity.addMovement(ev);
            } else if (tracking && velocity != null) {
                velocity.addMovement(ev);
            }
            return super.dispatchTouchEvent(ev);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_MOVE && tracking) {
                float dx = Math.abs(ev.getX() - downX);
                float dy = Math.abs(ev.getY() - downY);
                if (dx > touchSlop && dx > dy) {
                    dragging = true;
                    ViewParent parent = getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                tracking = false;
                dragging = false;
                recycleVelocity();
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (!dragging) return super.onTouchEvent(ev);
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    scrollWithFinger(ev.getX() - downX);
                    return true;
                case MotionEvent.ACTION_UP:
                    releaseScroll(true);
                    tracking = false;
                    dragging = false;
                    recycleVelocity();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    releaseScroll(false);
                    tracking = false;
                    dragging = false;
                    recycleVelocity();
                    return true;
                default:
                    return true;
            }
        }

        private void scrollWithFinger(float rawDx) {
            float adj = Math.copySign(Math.max(0f, Math.abs(rawDx) - touchSlop), rawDx);
            int targetX = startScroll - Math.round(adj);
            scroller.scrollTo(targetX, 0);
            View content = scroller.getChildAt(0);
            int viewportW = scroller.getWidth();
            if (content == null || viewportW <= 0 || content.getHeight() <= 0) return;
            int overscroll = targetX - scroller.getScrollX();
            float maxStretch = dp(getContext(), 5);
            float stretch = Math.min(maxStretch, GlassTabIndicator.stretch(viewportW, Math.abs(overscroll)));
            content.setPivotX(scroller.getScrollX() + (overscroll > 0 ? viewportW : 0));
            content.setPivotY(content.getHeight() / 2f);
            content.setScaleX(1f + stretch / viewportW);
            float squeeze = GlassTabIndicator.squeeze(content.getHeight() / 2f, stretch);
            content.setScaleY(1f - squeeze / content.getHeight());
        }

        private void releaseScroll(boolean fling) {
            View content = scroller.getChildAt(0);
            if (content != null) {
                content.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220L)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start();
            }
            if (!fling || velocity == null || content == null) return;
            velocity.computeCurrentVelocity(1000, maxFlingVelocity);
            float vx = -velocity.getXVelocity();
            if (Math.abs(vx) < minFlingVelocity) return;
            int maxScroll = Math.max(0,
                content.getWidth() - scroller.getWidth()
                    + scroller.getPaddingLeft() + scroller.getPaddingRight());
            momentum.fling(scroller.getScrollX(), 0, Math.round(vx), 0, 0, maxScroll, 0, 0);
            postOnAnimation(advanceMomentum);
        }

        private void stopMomentum() {
            removeCallbacks(advanceMomentum);
            momentum.forceFinished(true);
        }

        private void recycleVelocity() {
            if (velocity != null) {
                velocity.recycle();
                velocity = null;
            }
        }
    }
}
