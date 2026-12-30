/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-14 from hxreborn/morphe-patches (commit 55f4dc7),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/FloatingNavigationView.java:
 * package renamed; the settings and patch-time stubs replaced by GlassConfig constants and ids
 * resolved at run time, unused helpers (wrap, settings preview) removed, tab-count guard added.
 * 2026-12-17: the settings are read again from the Navigation bar page (FloatingBarSetting,
 * GlassSetting, SelectionSetting, LabelsSetting; GlassConfig holds the defaults), with reload() for
 * the page's preview. A long press released over a long-clickable tab no longer also opens it.
 * Every override and listener is guarded: the first failure is reported once and the view stops
 * drawing glass and handling touches (GlassFailure); tab ripples, labels and widths stay as set.
 * 2026-12-18: Material's active indicator is hidden inside the glass selection (shown again on
 * failure); with labels off Material itself lays the tabs out unlabelled (MaterialLabels, no icon
 * jump on tab switches), and the bar's narrowest width and lowest height come from the icons.
 * 2026-12-18: the page's look choices (tint colour, rounded ends, refraction, shine, grain) and the
 * selected-tab-only labels mode.
 * 2026-12-18: Hide on scroll (HideOnScroll, off by default): the window scroll listener also slides
 * the bar out and back; tab changes, the stock bar hiding, detaching and failures put it back.
 * 2026-12-18: on a Light or Dark tint the tabs are drawn in colours readable on that glass
 * (GlassInk; the app's own colours where they stay readable), and an optional round search button
 * beside the bar (GlassSearchButton, #279; only where GlassConfig names a search screen) with the
 * bar's glass, moving and hiding with the bar. Beside the button the tabs may shrink to a compact
 * width; on a chosen tint the selection pill is strengthened to show against the glass.
 * 2026-12-19: Width below 0 and Button spacing reach the compact bar; the pill hugs the icon without labels.
 * 2026-12-21: the tabs are flattened to one colour (plain outside the lens, selected under it) only while the
 * finger holds the lens; while the pill only slides to a picked tab they keep their own colours (#260).
 * 2026-12-24: Hide on scroll also follows the finger on Compose pages, which move no views and send no
 * scroll events (#260): the window's touches are watched while the switch is on (TouchWatch).
 * 2026-12-25: the tabs on a chosen tint are also clipped before Android 8 (#278).
 */
package app.template.extension.truecaller.glass;

import java.util.List;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Parcelable;
import android.os.SystemClock;
import android.view.AbsSavedState;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.template.extension.hevalcontrols.HevalSettings;

import static app.template.extension.truecaller.glass.GlassUnits.dp;
import static app.template.extension.truecaller.glass.GlassUnits.dpExact;

public final class FloatingNavigationView extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {

    private static final int INDICATOR_INSET_DP = 4;

    private static final int INDICATOR_PADDING_DP = 8;

    private static final int BUTTON_SLOT_DP = 40;

    private static final int ITEM_GAP_DP = 24;

    private static final int LABELLED_TAB_WIDTH_DP = 76;

    private static final int LABELLED_BAR_HEIGHT_DP = 64;

    private static final int MINIMUM_TOUCH_DP = 48;

    private static final int MAX_BAR_WIDTH_DP = 480;

    private static final float MIN_INDICATOR_ASPECT = 1.6f;

    private static final int PRESSED_BAR_GROWTH_DP = 8;

    private static final int RUBBER_BAND_DP = 4;

    private static final float LENS_MAGNIFICATION = 1.2f;

    private static final long SELECTION_WAIT_MS = 300;

    private static final Object ACTION_ITEM = new Object();

    /** Material's active indicator inside each tab, resolved in the icon id's package. */
    private static final String ACTIVE_INDICATOR_ID = "navigation_bar_item_active_indicator_view";

    private final MaterialLabels materialLabels = new MaterialLabels();

    private final GlassSurface surface;

    private final TabIndicator indicator;

    private TabLens lens;

    private final RectF lensBounds = new RectF();

    private final RectF lensInBar = new RectF();

    private final Paint accentPaint = new Paint();

    private final Paint neutralPaint = new Paint();

    private final float pressedBarGrowth;

    private final float rubberBand;

    private View selected;

    private int accent;

    private int neutral;

    private final NavigationTabs tabs;

    private LabelsMode labelsMode;

    private final float indicatorInset;

    private final float indicatorPadding;

    private final int touchSlop;

    private float heightFraction;

    private int widthStep;

    private int bottomMargin;

    private float buttonSpacing;

    private final float buttonSlot;

    private final float maxBarWidth;

    private final float itemGap;

    private final Rect itemBounds = new Rect();

    private final TabBadges badges = new TabBadges();

    private final Rect contentBounds = new Rect();

    private final RectF indicatorBounds = new RectF();

    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::onPageScrolled;

    /** Hide on scroll (#279); off unless the Behaviour switch is on. */
    private final HideOnScroll hideOnScroll;

    private final Drawable rippleReceiver = new ColorDrawable(Color.TRANSPARENT);

    private View source;

    private float downX;

    private boolean pressed;

    private boolean dragging;

    private View hoveredItem;

    private View switchedItem;

    private long awaitedUntil;

    private int activePointer = MotionEvent.INVALID_POINTER_ID;

    private final boolean enabled;

    private boolean dragsIndicator;

    /** Show selection: the pill is drawn at rest; off, only while the bar is pressed or swiped (#252). */
    private boolean showsSelection = true;

    private boolean ticksOnTabCrossing;

    private boolean switchesWhileDragging;

    private final float minimumTouch;

    private final float labelledTabWidth;

    private final int labelledBarHeight;

    private int centeringTop;

    private int centeringBottom;

    private int centeredPaddingTop;

    private int centeredPaddingBottom;

    private boolean hiddenByBar;

    private final int iconId;

    private final int labelId;

    private final int sourceId;

    private final GlassFailure failure = new GlassFailure();

    /** The stock bar background, moved into the glass tint; put back if the glass fails. */
    private Drawable movedBackground;

    /** The app's own label colours of the selected and another tab, as last read. */
    private int stockAccent;

    private int stockNeutral;

    /** False until the tab colours were read for the current glass (a Tint change reads them again). */
    private boolean inksRead;

    /** Whether the selected or the other tabs are drawn in GlassInk colours instead of their own. */
    private boolean recolorsSelected;

    private boolean recolorsOthers;

    private final Rect selectedBounds = new Rect();

    /** The search button beside the bar and its glass; null where the app has no search screen. */
    private final GlassSearchButton searchButton;

    private final GlassSurface searchSurface;

    private final int searchGap;

    private boolean searchAtStart;

    /** The Search button switch is on (the button may still not fit beside the bar, see measureGlass). */
    private boolean searchWanted;

    /** This bar logged that the search button had no room (once per live bar, never the preview). */
    private boolean loggedNoRoom;

    /** How far Hide on scroll has slid the bar down, and whether the whole view is moved by it. */
    private float slide;

    private boolean slidWhole;

    /** The live bar's last layout had no room for the search button (the page shows a hint). */
    private static volatile boolean liveSearchHasNoRoom;

    private final float compactTabWidth;

    /** False in the page's preview, where the search button does nothing. */
    private boolean opensSearch = true;

    /** Drops the state: View throws on one that is not its own (#304). The bar inside gets its state itself. */
    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        super.onRestoreInstanceState(AbsSavedState.EMPTY_STATE);
    }

    FloatingNavigationView(Context context, int iconId, int labelId, int sourceId) {
        super(context);
        // Its id is generated, so after a process restart a saved state under it can be another view's.
        setSaveEnabled(false);
        this.enabled = true;
        this.iconId = iconId;
        this.labelId = labelId;
        this.sourceId = sourceId;
        this.minimumTouch = dpExact(context, MINIMUM_TOUCH_DP);
        this.labelledTabWidth = dpExact(context, LABELLED_TAB_WIDTH_DP);
        this.labelledBarHeight = dp(context, LABELLED_BAR_HEIGHT_DP);
        setWillNotDraw(!this.enabled);
        this.surface = new GlassSurface(context, GlassSetting.blurStrengthDp(context));
        this.surface.setTintColor(GlassChoice.TINT.read(context));
        this.indicator = new TabIndicator(this, this.surface.indicatorInk());
        this.lens = new TabLens(context, this.surface.isDark());
        this.pressedBarGrowth = dpExact(context, PRESSED_BAR_GROWTH_DP);
        this.rubberBand = dpExact(context, RUBBER_BAND_DP);
        this.tabs = new NavigationTabs(iconId, labelId, siblingId(context, iconId, ACTIVE_INDICATOR_ID));
        this.indicatorInset = dpExact(context, INDICATOR_INSET_DP);
        this.indicatorPadding = dpExact(context, INDICATOR_PADDING_DP);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.buttonSlot = dpExact(context, BUTTON_SLOT_DP);
        this.maxBarWidth = dpExact(context, MAX_BAR_WIDTH_DP);
        this.itemGap = dpExact(context, ITEM_GAP_DP);
        this.hideOnScroll = new HideOnScroll(this);
        this.searchGap = dp(context, GlassConfig.SEARCH_GAP_DP);
        this.compactTabWidth = dpExact(context, GlassConfig.COMPACT_TAB_DP);
        if (GlassConfig.SEARCH_ACTIVITY != null) {
            this.searchSurface = new GlassSurface(context, GlassSetting.blurStrengthDp(context));
            this.searchButton = new GlassSearchButton(context);
            this.searchButton.setOnClickListener((view) -> openSearch());
            addView(this.searchButton); // GONE until loadSettings; navigation() skips it
        } else {
            this.searchSurface = null;
            this.searchButton = null;
        }
        loadSettings(context);
    }

    /** The wrapped stock bar: the first child that is not the search button. */
    private View navigation() {
        for (int index = 0; index < getChildCount(); index++) {
            final View child = getChildAt(index);
            if (child != this.searchButton) {
                return child;
            }
        }
        return null;
    }

    /** The page's preview: the search button is shown but opens nothing. */
    void previewOnly() {
        this.opensSearch = false;
    }

    /** The app's label colours of the selected and the other tabs, 0 until read (for the preview). */
    int stockSelectedColor() {
        return this.stockAccent;
    }

    int stockOtherColor() {
        return this.stockNeutral;
    }

    /** A copy of the stock bar colour the glass is tinted with on Auto (for the preview), or null. */
    Drawable tintCopy() {
        return copyOf(this.movedBackground);
    }

    private Drawable copyOf(Drawable drawable) {
        final Drawable.ConstantState state = (drawable != null) ? drawable.getConstantState() : null;
        return (state != null) ? state.newDrawable(getResources()).mutate() : null;
    }

    /** The button is wanted and fits beside the bar in the current layout. */
    /** Whether the live bar's last layout hid the search button for lack of room. */
    static boolean searchButtonHasNoRoom() {
        return liveSearchHasNoRoom;
    }

    private boolean showsSearchButton() {
        return this.searchWanted && this.searchButton != null && this.searchButton.getVisibility() == View.VISIBLE;
    }

    /** Opens the app's search screen; a failure is reported and leaves the bar as it is. */
    private void openSearch() {
        if (!this.opensSearch || GlassConfig.SEARCH_ACTIVITY == null) {
            return;
        }
        try {
            final Context context = getContext();
            final Intent search = new Intent().setClassName(context.getPackageName(), GlassConfig.SEARCH_ACTIVITY);
            if (activityOf(context) == null) {
                search.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(search);
        } catch (Throwable failure) {
            try {
                HevalSettings.reportFailure(FloatingNavigationBar.FEATURE, failure);
            } catch (Throwable ignored) {
                // Reporting must not crash the tap.
            }
        }
    }

    private static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper wrapper) {
            if (current instanceof Activity activity) {
                return activity;
            }
            current = wrapper.getBaseContext();
        }
        return null;
    }

    /** Re-reads the Navigation bar page settings (the page's live preview). */
    void reload() {
        loadSettings(getContext());
        final View navigation = navigation();
        if (navigation != null) {
            navigation.invalidateOutline(); // Rounded ends changes the clip shape
        }
        requestLayout();
        invalidate();
    }

    /** The Navigation bar page settings, read when the bar is created; defaults are GlassConfig's. */
    private void loadSettings(Context context) {
        this.labelsMode = LabelsSetting.mode(context);
        this.dragsIndicator = SelectionSetting.SWIPE.isActive(context);
        this.showsSelection = SelectionSetting.SHOW.isActive(context);
        this.ticksOnTabCrossing = SelectionSetting.HAPTICS.isActive(context);
        this.switchesWhileDragging = SelectionSetting.SWITCH_WHILE_DRAGGING.isActive(context);
        this.indicator.setGrowsIntoLens(SelectionSetting.LENS.isActive(context));
        this.heightFraction = GlassConfig.fraction(FloatingBarSetting.HEIGHT.value(context));
        this.widthStep = FloatingBarSetting.WIDTH.value(context);
        this.bottomMargin = Math.round(dpExact(context, FloatingBarSetting.BOTTOM_MARGIN.value(context)));
        this.buttonSpacing = dpExact(context, FloatingBarSetting.BUTTON_SPACING.value(context));
        this.surface.setBlurStrengthDp(GlassSetting.blurStrengthDp(context));
        this.surface.setEdgeStrength(GlassConfig.fraction(FloatingBarSetting.EDGE.value(context)));
        this.surface.setTintAlpha(GlassSetting.tintAlpha(context));
        final boolean wasDark = this.surface.isDark();
        this.surface.setTintColor(GlassChoice.TINT.read(context));
        if (this.surface.isDark() != wasDark) {
            this.indicator.setInk(this.surface.indicatorInk());
            this.lens = new TabLens(context, this.surface.isDark());
        }
        final boolean roundEnds = GlassChoice.hasRoundEnds(context);
        this.surface.setRoundEnds(roundEnds);
        this.indicator.setMaxRadius(roundEnds ? Float.MAX_VALUE
                : Math.max(0f, this.surface.cornerRadius(Integer.MAX_VALUE) - this.indicatorInset));
        this.surface.setRefraction(GlassSetting.refraction(context));
        this.surface.setSheen(GlassSetting.SHINE.read(context), GlassSetting.GRAIN.read(context));
        this.hideOnScroll.setEnabled(BehaviourSetting.HIDE_ON_SCROLL.isEnabled(context));
        this.inksRead = false; // the Tint colour may have changed: pick the tab colours again
        if (this.searchButton != null) {
            loadSearchButton(context, roundEnds);
        }
    }

    /** The search button's switch and side, and the bar's look on its glass. */
    private void loadSearchButton(Context context, boolean roundEnds) {
        final boolean shown = !this.failure.isFailed() && GlassConfig.showsSearchButton(GlassConfig.SEARCH_ACTIVITY,
                BehaviourSetting.SEARCH_BUTTON.isEnabled(context));
        this.searchWanted = shown;
        this.searchButton.setVisibility(shown ? View.VISIBLE : View.GONE);
        this.searchAtStart = GlassChoice.searchAtStart(context);
        final GlassSurface glass = this.searchSurface;
        glass.setBlurStrengthDp(GlassSetting.blurStrengthDp(context));
        glass.setEdgeStrength(GlassConfig.fraction(FloatingBarSetting.EDGE.value(context)));
        glass.setTintAlpha(GlassSetting.tintAlpha(context));
        glass.setTintColor(GlassChoice.TINT.read(context));
        glass.setRoundEnds(roundEnds);
        glass.setRefraction(GlassSetting.refraction(context));
        glass.setSheen(GlassSetting.SHINE.read(context), GlassSetting.GRAIN.read(context));
        this.searchButton.setInk(GlassInk.iconInk(this.stockNeutral, glass.hasChosenTint(), glass.isDark(),
                glass.inkBackground()));
    }

    /** A scrolling view of the page, watched by Hide on scroll (BottomSpace hands over what it pads). */
    void trackScroller(View list) {
        if (!this.failure.isFailed()) {
            this.hideOnScroll.track(list);
        }
    }

    /** The page behind the bar, whose drags Hide on scroll follows; never set for the settings preview. */
    void setPage(ViewGroup page) {
        this.hideOnScroll.setPage(page);
    }

    /** The window the bar is shown in, or null. */
    Window hostWindow() {
        final Activity activity = activityOf(getContext());
        return (activity != null) ? activity.getWindow() : null;
    }

    /** A touch anywhere in the window, already handled by the app (TouchWatch). */
    void onPageTouched(MotionEvent event) {
        if (this.failure.isFailed()) {
            return;
        }
        try {
            this.hideOnScroll.onTouch(event);
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    /** Hide on scroll's delayed look at the page. */
    void checkHideOnScroll() {
        if (this.failure.isFailed()) {
            return;
        }
        try {
            this.hideOnScroll.check();
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    /** Hide on scroll moved the bar: {@code slide} pixels below its place, 0 when it is back. */
    void setSlide(float slide) {
        this.slide = slide;
        applySlide();
    }

    /**
     * With the search button shown only the bar slides and the button stays (#279); a moved view gets no
     * touches outside its moved bounds, so then the bar is only drawn lower. Else the whole view moves.
     */
    private void applySlide() {
        final boolean whole = !showsSearchButton();
        if (whole || this.slidWhole) {
            setTranslationY(whole ? this.slide : 0f);
        }
        this.slidWhole = whole && this.slide != 0f;
        this.surface.setDrop(barSlide());
        invalidate();
    }

    /** How far below its place the bar is drawn; 0 when the whole view is moved instead. */
    private float barSlide() {
        return this.slidWhole ? 0f : this.slide;
    }

    @Override
    public WindowInsets dispatchApplyWindowInsets(WindowInsets insets) {
        final WindowInsets reduced = super.dispatchApplyWindowInsets(insets);
        // Before Android 11 the answer also goes to the views after this one, and the page is one of them: only the
        // bar inside gets the insets without the system bars.
        return (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) ? insets : reduced;
    }

    /** While the bar is out beside the search button, touches on its empty place belong to the page. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && !this.failure.isFailed() && barSlide() != 0f
                && this.hideOnScroll.isOut() && !insideSearchButton(event.getX(), event.getY())) {
            return false;
        }
        return super.dispatchTouchEvent(event);
    }

    private boolean insideSearchButton(float x, float y) {
        return showsSearchButton() && x >= this.searchButton.getLeft() && x < this.searchButton.getRight()
                && y >= this.searchButton.getTop() && y < this.searchButton.getBottom();
    }

    private void onPageScrolled() {
        invalidate();
        if (this.failure.isFailed()) {
            return;
        }
        try {
            this.hideOnScroll.onScrolled(this.pressed || this.dragging);
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    /** The visible tabs of the wrapped bar (for the page's preview). */
    List<View> tabItems() {
        final View navigation = navigation();
        if (navigation == null) {
            return new java.util.ArrayList<>();
        }
        this.tabs.refresh(navigation);
        return new java.util.ArrayList<>(this.tabs.items());
    }

    int iconId() {
        return this.iconId;
    }

    int labelId() {
        return this.labelId;
    }

    private int sourceId() {
        return this.sourceId;
    }

    private static int badgeId() {
        return 0;
    }

    /** The id named {@code name} in the same package as {@code knownId}, or 0. */
    private static int siblingId(Context context, int knownId, String name) {
        if (knownId == 0) {
            return 0;
        }
        try {
            final android.content.res.Resources resources = context.getResources();
            return resources.getIdentifier(name, "id", resources.getResourcePackageName(knownId));
        } catch (RuntimeException notFound) {
            return 0;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.failure.isFailed()) {
            return;
        }
        try {
            attachGlass();
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    private void attachGlass() {
        if (!this.enabled) {
            return;
        }
        if (getParent() instanceof ViewGroup parent) {
            parent.setClipChildren(false);
        }
        this.surface.resolveBackdropColor(this);
        if (this.searchSurface != null) {
            this.searchSurface.resolveBackdropColor(this);
        }
        this.inksRead = false; // the window colour behind the glass is known now
        getViewTreeObserver().addOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().addOnPreDrawListener(this);
        this.hideOnScroll.onAttached();
    }

    @Override
    protected void onDetachedFromWindow() {
        try {
            removeListeners();
            this.hideOnScroll.onDetached();
            if (!this.failure.isFailed()) {
                this.indicator.jumpToTarget();
            }
            this.source = null;
        } catch (Throwable failure) {
            fail(failure);
        }
        super.onDetachedFromWindow();
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (this.failure.isFailed()) {
            return;
        }
        try {
            if (!hasWindowFocus && this.pressed) {
                release();
            }
        } catch (Throwable failure) {
            fail(failure);
        }
    }

    private void removeListeners() {
        getViewTreeObserver().removeOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().removeOnPreDrawListener(this);
    }

    boolean hasFailed() {
        return this.failure.isFailed();
    }

    /**
     * The first failure anywhere in the glass bar: report it once, then act as a plain FrameLayout
     * around the stock bar (stock background, no clipping, no glass drawing or touch handling), so
     * a draw- or layout-time error can never crash the main screen.
     */
    void fail(Throwable failure) {
        if (!this.failure.fail()) {
            return;
        }
        try {
            this.indicator.stop();
        } catch (Throwable ignored) {
            // The animator is only cancelled.
        }
        try {
            HevalSettings.reportFailure(FloatingNavigationBar.FEATURE, failure);
        } catch (Throwable ignored) {
            // Reporting must not undo the fallback.
        }
        try {
            removeListeners();
        } catch (Throwable ignored) {
            // The tree observer may already be dead.
        }
        try {
            this.hideOnScroll.onDetached(); // never leave the fallback bar slid out
        } catch (Throwable ignored) {
            // Best effort: only the translation is reset.
        }
        try {
            this.tabs.restoreIndicators();
        } catch (Throwable ignored) {
            // Best effort: the stock bar then just lacks its indicator.
        }
        try {
            if (this.searchButton != null) {
                this.searchWanted = false;
                this.searchButton.setVisibility(View.GONE); // the stock fallback has no search button
            }
        } catch (Throwable ignored) {
            // Best effort: the button is only hidden.
        }
        try {
            final View navigation = navigation();
            if (navigation != null) {
                navigation.setClipToOutline(false);
                navigation.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                if (this.movedBackground != null && navigation.getBackground() == this.rippleReceiver) {
                    this.movedBackground.setAlpha(255);
                    navigation.setBackground(this.movedBackground);
                }
                navigation.setPadding(navigation.getPaddingLeft(), navigation.getPaddingTop() - this.centeringTop,
                        navigation.getPaddingRight(), navigation.getPaddingBottom() - this.centeringBottom);
                this.centeringTop = 0;
                this.centeringBottom = 0;
            }
            if (this.hiddenByBar) {
                this.hiddenByBar = false;
                setVisibility(View.VISIBLE);
            }
            setWillNotDraw(true);
            requestLayout();
            invalidate();
        } catch (Throwable ignored) {
            // Best effort: the pass-through overrides below no longer touch the glass code.
        }
    }

    void clipNavigation() {
        final View navigation = navigation();
        if (!this.enabled || navigation == null) {
            return;
        }
        navigation.setOutlineProvider(this.surface);
        navigation.setClipToOutline(true);
        if (!this.surface.isDark()) {
            navigation.setElevation(0f);
        }
    }

    @Override
    public boolean onPreDraw() {
        if (this.failure.isFailed()) {
            return true;
        }
        try {
            return preDrawGlass();
        } catch (Throwable failure) {
            fail(failure);
            return true;
        }
    }

    private boolean preDrawGlass() {
        final View navigation = navigation();
        if (navigation == null) {
            return true;
        }
        moveBackgroundToTint(navigation);
        if (hideWithNavigation(navigation)) {
            this.hideOnScroll.stop();
            return true;
        }
        final View selected = this.tabs.refresh(navigation);
        this.tabs.makeRipplesTransparent();
        this.tabs.hideIndicators();
        if (selected != this.selected && this.selected != null) {
            this.hideOnScroll.show(true); // another tab: its page starts with the bar shown
        } else {
            this.hideOnScroll.check();
        }
        this.selected = selected;
        if (this.materialLabels.follow(navigation, this.labelsMode)) {
            return false;
        }
        if (this.tabs.showLabels(this.labelsMode, this.materialLabels.handles(this.labelsMode) ? null : selected)) {
            return false;
        }
        if (!this.indicator.isLens()) {
            readTabColors(selected);
        }
        if (!this.pressed && !this.dragging && SystemClock.uptimeMillis() >= this.awaitedUntil) {
            if (selected == null) {
                this.indicator.hide();
            } else {
                this.indicator.slideTo(boundsOf(selected));
            }
        }
        final boolean barBackdrop = !this.hideOnScroll.isGone() && this.surface.backdropNeedsRedraw(source(), navigation);
        final boolean buttonBackdrop = showsSearchButton()
                && this.searchSurface.backdropNeedsRedraw(source(), this.searchButton);
        if (barBackdrop || buttonBackdrop) {
            invalidate();
        }
        return true;
    }

    private boolean hideWithNavigation(View navigation) {
        final boolean collapsed = navigation.getVisibility() == View.VISIBLE
                && !GlassConfig.showsBar(this.tabs.shownCount(navigation));
        final boolean hide = navigation.getVisibility() != View.VISIBLE || collapsed || isKeyboardVisible();
        if (hide && (getVisibility() == View.VISIBLE || this.hiddenByBar)) {
            this.hiddenByBar = true;
            setVisibility((navigation.getVisibility() == View.GONE || collapsed) ? View.GONE : View.INVISIBLE);
        } else if (!hide && this.hiddenByBar) {
            this.hiddenByBar = false;
            setVisibility(View.VISIBLE);
        }
        return hide;
    }

    @SuppressWarnings("deprecation")
    private boolean isKeyboardVisible() {
        final WindowInsets insets = getRootWindowInsets();
        if (insets == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.isVisible(WindowInsets.Type.ime());
        }
        return insets.getSystemWindowInsetBottom() > insets.getStableInsetBottom();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (!this.failure.isFailed()) {
            try {
                measureGlass(widthMeasureSpec, heightMeasureSpec);
                return;
            } catch (Throwable failure) {
                fail(failure);
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    // The bodies of onMeasure, onLayout and dispatchDraw, moved out so the overrides can guard them;
    // their super calls belong to the same measure, layout or draw pass.
    @SuppressLint("WrongCall")
    private void measureGlass(int widthMeasureSpec, int heightMeasureSpec) {
        final View navigation = navigation();
        if (!this.enabled || navigation == null) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }
        forgetCenteringIfRowPaddingChanged(navigation);
        int baseHeight = MeasureSpec.getSize(heightMeasureSpec);
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY) {
            measureChild(navigation, widthMeasureSpec, heightMeasureSpec);
            baseHeight = rowHeight(navigation);
            if (this.labelsMode.showsLabels()) {
                baseHeight = Math.max(baseHeight, this.labelledBarHeight);
            }
        }
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        this.tabs.refresh(navigation);
        final int count = this.tabs.items().size();
        final boolean labels = this.labelsMode.showsLabels();
        int pillHeight = Math.round(baseHeight * this.heightFraction);
        if (!labels) {
            // Without labels the bar may be lower than the stock row, but never below a touch target.
            pillHeight = Math.max(pillHeight, Math.round(this.minimumTouch));
        }
        final float roundPill = pillHeight - 2 * this.indicatorInset;
        final float narrowestTab = labels ? this.labelledTabWidth : this.minimumTouch;
        final int minimumWidth = (count == 0) ? width : Math.min(width,
                Math.round(narrowestFit(Math.max(narrowestTab, roundPill)) + 2 * this.indicatorInset));
        // The compact bar (the search button's narrowest): Width below 0 and Button spacing may go
        // down to it; labels then shorten.
        final int compact = (count == 0) ? width : Math.min(minimumWidth, GlassConfig.compactBarWidth(count,
                Math.round(labels ? this.compactTabWidth : this.minimumTouch), Math.round(2 * this.indicatorInset)));
        final int fullWidth = Math.min(width, Math.round(this.maxBarWidth));
        int barWidth = (count == 0) ? width : GlassConfig.barWidth(this.widthStep, compact, minimumWidth, fullWidth);
        if (this.buttonSpacing > 0 && count > 0) {
            barWidth = Math.min(barWidth, Math.round(count * (this.buttonSlot + this.buttonSpacing)));
        }
        barWidth = Math.max(barWidth, compact);
        navigation.measure(MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int rowHeight = rowHeight(navigation);
        final int contentHeight = GlassConfig.contentHeight(labels, rowHeight, baseHeight, this.tabs.tallestIcon(),
                Math.round(this.indicatorInset + this.indicatorPadding), Math.round(this.minimumTouch));
        final int barHeight = Math.max(Math.round(baseHeight * this.heightFraction), contentHeight);
        centerRow(navigation, Math.max(0, barHeight - Math.max(rowHeight, Math.round(this.minimumTouch))));
        if (this.searchWanted && this.searchButton != null && count > 0) {
            // Beside the button the tabs may be narrower than their natural fit, down to a compact
            // width (labels then ellipsize), so the button fits next to five labelled tabs on a phone.
            barWidth = fitSearchButton(barWidth, compact, width, barHeight);
        }
        navigation.measure(MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(barHeight, MeasureSpec.EXACTLY));
        int height = barHeight + this.bottomMargin;
        if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.AT_MOST) {
            height = Math.min(height, MeasureSpec.getSize(heightMeasureSpec));
        }
        setMeasuredDimension(width, height);
    }

    /**
     * Makes room for the search button: a square of the bar's height, else of the touch size, beside
     * the bar, which gives up that room and the gap. When even the compact bar leaves no room (many
     * tabs on a narrow screen) the button is hidden (INVISIBLE) for this layout, so nothing runs off
     * the screen; the live bar logs it once and the Navigation bar page shows a hint.
     */
    private int fitSearchButton(int barWidth, int minimumWidth, int width, int barHeight) {
        final int size = GlassConfig.searchButtonSize(width, minimumWidth, barHeight, Math.round(this.minimumTouch),
                this.searchGap);
        if (size <= 0) {
            if (this.searchButton.getVisibility() != View.INVISIBLE) {
                this.searchButton.setVisibility(View.INVISIBLE);
            }
            if (this.opensSearch) {
                liveSearchHasNoRoom = true;
                if (!this.loggedNoRoom) {
                    this.loggedNoRoom = true;
                    android.util.Log.i("Morphe-Glass", "Search button hidden: no room beside the bar");
                }
            }
            return barWidth;
        }
        if (this.opensSearch) {
            liveSearchHasNoRoom = false;
        }
        if (this.searchButton.getVisibility() != View.VISIBLE) {
            this.searchButton.setVisibility(View.VISIBLE);
        }
        this.searchButton.measure(MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY));
        return GlassConfig.barWidthBesideButton(barWidth, width, size, this.searchGap);
    }

    private void forgetCenteringIfRowPaddingChanged(View navigation) {
        if (navigation.getPaddingTop() != this.centeredPaddingTop) {
            this.centeringTop = 0;
        }
        if (navigation.getPaddingBottom() != this.centeredPaddingBottom) {
            this.centeringBottom = 0;
        }
    }

    private int rowHeight(View navigation) {
        final ViewGroup.LayoutParams params = navigation.getLayoutParams();
        if (params != null && params.height >= 0) {
            return params.height;
        }
        return navigation.getMeasuredHeight() - this.centeringTop - this.centeringBottom;
    }

    private void centerRow(View navigation, int spare) {
        final int top = spare / 2;
        final int bottom = spare - top;
        if (top == this.centeringTop && bottom == this.centeringBottom) {
            return;
        }
        this.centeredPaddingTop = navigation.getPaddingTop() - this.centeringTop + top;
        this.centeredPaddingBottom = navigation.getPaddingBottom() - this.centeringBottom + bottom;
        this.centeringTop = top;
        this.centeringBottom = bottom;
        navigation.setPadding(navigation.getPaddingLeft(), this.centeredPaddingTop, navigation.getPaddingRight(),
                this.centeredPaddingBottom);
    }

    private float narrowestFit(float narrowestSlot) {
        final boolean weighted = sharesWidthByWeight();
        float widest = narrowestSlot;
        float total = 0f;
        final boolean labels = this.labelsMode.showsLabels();
        for (View item : this.tabs.items()) {
            final int itemWidth = tabWidth(item);
            final int content = GlassConfig.tabContentWidth(labels, itemWidth, labels ? 0 : this.tabs.iconWidth(item));
            final float slot = Math.max(narrowestSlot, content + this.itemGap);
            widest = Math.max(widest, slot);
            total += slot;
            if (weighted) {
                ((LinearLayout.LayoutParams) item.getLayoutParams()).weight = slot;
            }
        }
        return weighted ? total : this.tabs.items().size() * widest;
    }

    static int tabWidth(View item) {
        return widthWithoutBadge(item, measuresTabsWithoutBadge() ? badgeId() : 0);
    }

    private static boolean measuresTabsWithoutBadge() {
        return false;
    }

    static int widthWithoutBadge(View item, int badgeId) {
        final int unspecified = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        item.measure(unspecified, unspecified);
        final View badge = (badgeId != 0) ? item.findViewById(badgeId) : null;
        if (badge == null || badge.getParent() != item || !(item instanceof FrameLayout group)) {
            return item.getMeasuredWidth();
        }
        int content = 0;
        for (int index = 0; index < group.getChildCount(); index++) {
            final View child = group.getChildAt(index);
            if (child == badge || child.getVisibility() == View.GONE) {
                continue;
            }
            int margins = 0;
            if (child.getLayoutParams() instanceof MarginLayoutParams params) {
                margins = params.leftMargin + params.rightMargin;
            }
            content = Math.max(content, child.getMeasuredWidth() + margins);
        }
        return Math.max(group.getMinimumWidth(), content + group.getPaddingLeft() + group.getPaddingRight());
    }

    private boolean sharesWidthByWeight() {
        final List<View> items = this.tabs.items();
        if (items.isEmpty() || !(items.get(0).getParent() instanceof LinearLayout row) || row.getWeightSum() > 0f) {
            return false;
        }
        int shown = 0;
        for (int index = 0; index < row.getChildCount(); index++) {
            if (row.getChildAt(index).getVisibility() != View.GONE) {
                shown++;
            }
        }
        if (shown != items.size()) {
            return false;
        }
        for (View item : items) {
            if (!(item.getLayoutParams() instanceof LinearLayout.LayoutParams params) || params.width != 0
                    || params.weight <= 0f) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (!this.failure.isFailed()) {
            try {
                layoutGlass(changed, left, top, right, bottom);
                return;
            } catch (Throwable failure) {
                fail(failure);
            }
        }
        super.onLayout(changed, left, top, right, bottom);
    }

    @SuppressLint("WrongCall")
    private void layoutGlass(boolean changed, int left, int top, int right, int bottom) {
        final View navigation = navigation();
        if (!this.enabled || navigation == null) {
            super.onLayout(changed, left, top, right, bottom);
            return;
        }
        final int barWidth = navigation.getMeasuredWidth();
        if (!showsSearchButton()) {
            final int barLeft = (getMeasuredWidth() - barWidth) / 2;
            navigation.layout(barLeft, 0, barLeft + barWidth, navigation.getMeasuredHeight());
        } else {
            // The bar and the button are centred together; the button at the chosen side.
            final int size = this.searchButton.getMeasuredWidth();
            final int groupLeft = (getMeasuredWidth() - barWidth - this.searchGap - size) / 2;
            final boolean buttonOnLeft = GlassConfig.searchButtonOnLeft(this.searchAtStart,
                    getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
            final int barLeft = buttonOnLeft ? groupLeft + size + this.searchGap : groupLeft;
            final int buttonLeft = buttonOnLeft ? groupLeft : barLeft + barWidth + this.searchGap;
            navigation.layout(barLeft, 0, barLeft + barWidth, navigation.getMeasuredHeight());
            final int buttonTop = Math.max(0, (navigation.getMeasuredHeight() - size) / 2);
            this.searchButton.layout(buttonLeft, buttonTop, buttonLeft + size, buttonTop + size);
            this.searchSurface.setSize(size, size);
        }
        this.surface.setSize(navigation.getWidth(), navigation.getHeight());
        this.indicator.setBarWidth(navigation.getWidth());
        if (this.slide != 0f) {
            applySlide(); // the search button may have come or gone while the bar was out
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (!this.failure.isFailed()) {
            final int saved = canvas.getSaveCount();
            try {
                drawGlass(canvas);
                return;
            } catch (Throwable failure) {
                fail(failure);
                try {
                    canvas.restoreToCount(saved);
                } catch (Throwable ignored) {
                    // A broken canvas state: the stock drawing below still tries.
                }
            }
        }
        super.dispatchDraw(canvas);
    }

    @SuppressLint("WrongCall")
    private void drawGlass(Canvas canvas) {
        final View navigation = navigation();
        if (!this.enabled || navigation == null || navigation.getWidth() <= 0 || navigation.getHeight() <= 0) {
            super.dispatchDraw(canvas);
            return;
        }
        if (barSlide() != 0f && this.hideOnScroll.isGone()) {
            drawSearchButton(canvas); // nothing of the bar is on screen
            return;
        }
        final boolean lensed = this.indicator.isLens();
        final float press = this.indicator.pressProgress();
        this.lensBounds.set(this.indicator.bounds());
        final int shifted = canvas.save();
        canvas.translate(barShift(navigation), barSlide());
        final int bar = canvas.save();
        if (lensed) {
            this.lens.clipOut(canvas, this.lensBounds);
        }
        scaleBar(canvas, navigation, press);
        drawSurface(canvas, navigation, press);
        // Show selection off hides only the resting pill: while the bar is pressed or the pill moves, the
        // indicator counts as lensed and the lens path below still draws it (#252).
        if (!lensed && this.showsSelection) {
            this.indicator.draw(canvas);
        }
        final int tabs = canvas.save();
        clipToBar(canvas, navigation);
        // Only while the finger holds the lens are all tabs drawn in the plain tab colour (the lens shows
        // the selected colour). While the pill only slides to a picked tab the tabs keep their own colours;
        // flattening them then showed the new tab's icon white and a badge as a grey pill (#260).
        if (lensed && this.neutral != 0 && this.indicator.isHeld()) {
            drawTabs(canvas, navigation);
        } else if (this.recolorsSelected || this.recolorsOthers) {
            drawRecoloredTabs(canvas, navigation);
        } else {
            super.dispatchDraw(canvas);
        }
        canvas.restoreToCount(tabs);
        drawEdge(canvas, navigation);
        canvas.restoreToCount(bar);
        if (lensed) {
            final Canvas content = this.lens.beginContent(canvas, this.lensBounds);
            try {
                drawUnderLens(content, navigation, press);
            } finally {
                this.lens.endContent(canvas, this.lensBounds, press);
            }
        }
        canvas.restoreToCount(shifted);
        drawSearchButton(canvas);
    }

    /**
     * The tabs on a Light or Dark tint where the app's colours would not be readable: the selected
     * tab and the others each in their GlassInk colour (or as they are where that colour is kept).
     * The colour is applied to everything a tab draws (SRC_IN), so a Material badge in the tab's
     * overlay takes the tab's colour too; the tab stays readable, the badge loses its own colour.
     */
    private void drawRecoloredTabs(Canvas canvas, View navigation) {
        final View selected = this.selected;
        final boolean hasSelected = selected != null && this.tabs.items().contains(selected);
        if (hasSelected) {
            this.selectedBounds.set(itemRect(selected));
        }
        drawNavigationPart(canvas, navigation, hasSelected ? this.selectedBounds : null, false,
                this.recolorsOthers ? this.neutralPaint : null);
        if (hasSelected) {
            drawNavigationPart(canvas, navigation, this.selectedBounds, true,
                    this.recolorsSelected ? this.accentPaint : null);
        }
    }

    private void drawNavigationPart(Canvas canvas, View navigation, Rect selected, boolean inside, Paint ink) {
        final int save = canvas.save();
        if (selected != null) {
            if (inside) {
                canvas.clipRect(selected);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                canvas.clipOutRect(selected);
            } else {
                canvas.clipRect(selected, Region.Op.DIFFERENCE);
            }
        }
        if (ink != null) {
            canvas.saveLayer(navigation.getLeft(), navigation.getTop(), navigation.getRight(), navigation.getBottom(),
                    ink);
        }
        canvas.translate(navigation.getLeft(), navigation.getTop());
        navigation.draw(canvas);
        canvas.restoreToCount(save);
    }

    /** The search button: its glass (with a glow while pressed), its icon, then its edge. */
    private void drawSearchButton(Canvas canvas) {
        final GlassSearchButton button = this.searchButton;
        if (button == null || button.getVisibility() != View.VISIBLE || button.getWidth() <= 0) {
            return;
        }
        final int save = canvas.save();
        canvas.translate(button.getLeft(), button.getTop());
        this.searchSurface.drawBehind(canvas, source(), button);
        if (button.isPressed()) {
            this.searchSurface.drawGlow(canvas, button.getWidth() / 2f, 1f);
        }
        canvas.restoreToCount(save);
        drawChild(canvas, button, getDrawingTime());
        final int edge = canvas.save();
        canvas.translate(button.getLeft(), button.getTop());
        this.searchSurface.drawEdge(canvas);
        canvas.restoreToCount(edge);
    }

    private void drawUnderLens(Canvas canvas, View navigation, float press) {
        final int surface = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.lensInBar.set(this.lensBounds);
        this.lensInBar.offset(-navigation.getLeft(), -navigation.getTop());
        this.surface.drawInLens(canvas, this.lensInBar, press);
        canvas.restoreToCount(surface);
        this.indicator.draw(canvas);
        // Under a held lens every tab takes the selected colour; under a sliding pill the tabs keep their
        // own colours (or the readable selected ink on a chosen tint), so a badge keeps its look (#260).
        final boolean inked = this.accent != 0 && (this.indicator.isHeld() || this.recolorsSelected);
        final int tabs = inked ? canvas.saveLayer(null, this.accentPaint) : canvas.save();
        for (View item : this.tabs.items()) {
            final int save = canvas.save();
            if (magnifyUnderLens(canvas, item, press)) {
                canvas.translate(this.itemBounds.left, this.itemBounds.top);
                item.draw(canvas);
            }
            canvas.restoreToCount(save);
        }
        canvas.restoreToCount(tabs);
        if (badgeId() == 0 || this.accent == 0) {
            return;
        }
        for (View item : this.tabs.items()) {
            final int save = canvas.save();
            if (magnifyUnderLens(canvas, item, press)) {
                this.badges.draw(canvas, this, item, badgeId());
            }
            canvas.restoreToCount(save);
        }
    }

    private boolean magnifyUnderLens(Canvas canvas, View item, float press) {
        final Rect bounds = itemRect(item);
        if (item.getVisibility() != View.VISIBLE || bounds.right <= this.lensBounds.left
                || bounds.left >= this.lensBounds.right) {
            return false;
        }
        final float centred = Math.max(0f,
                1f - Math.abs(this.lensBounds.centerX() - bounds.exactCenterX()) / (bounds.width() / 2f));
        final float magnification = 1f + (LENS_MAGNIFICATION - 1f) * press * centred;
        canvas.scale(magnification, magnification, bounds.exactCenterX(), bounds.exactCenterY());
        return true;
    }

    private void drawSurface(Canvas canvas, View navigation, float press) {
        final int save = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.drawBehind(canvas, source(), navigation);
        this.surface.drawGlow(canvas, this.lensBounds.centerX() - navigation.getLeft(), press);
        canvas.restoreToCount(save);
    }

    private void drawEdge(Canvas canvas, View navigation) {
        final int save = canvas.save();
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.drawEdge(canvas);
        canvas.restoreToCount(save);
    }

    private void clipToBar(Canvas canvas, View navigation) {
        canvas.translate(navigation.getLeft(), navigation.getTop());
        this.surface.clipToCapsule(canvas);
        canvas.translate(-navigation.getLeft(), -navigation.getTop());
    }

    private void drawTabs(Canvas canvas, View navigation) {
        final int save = canvas.saveLayer(navigation.getLeft(), navigation.getTop(), navigation.getRight(),
                navigation.getBottom(), this.neutralPaint);
        canvas.translate(navigation.getLeft(), navigation.getTop());
        navigation.draw(canvas);
        canvas.restoreToCount(save);
        if (badgeId() == 0) {
            return;
        }
        for (View item : this.tabs.items()) {
            this.badges.draw(canvas, this, item, badgeId());
        }
    }

    private void scaleBar(Canvas canvas, View navigation, float press) {
        final float scale = 1f + this.pressedBarGrowth / navigation.getWidth() * press;
        canvas.scale(scale, scale, (navigation.getLeft() + navigation.getRight()) / 2f,
                (navigation.getTop() + navigation.getBottom()) / 2f);
    }

    private float barShift(View navigation) {
        final float fraction = Math.max(-1f, Math.min(1f, this.indicator.dragOffset() / navigation.getWidth()));
        final float remaining = 1f - Math.abs(fraction);
        return this.rubberBand * Math.signum(fraction) * (1f - remaining * remaining);
    }

    /**
     * The colours of the selected and the other tabs: the app's label colours, or on a Light or Dark
     * tint the GlassInk colours readable on that glass (also used for the lens and the search icon).
     */
    private void readTabColors(View selected) {
        final View other = this.tabs.firstUnselected(selected);
        final int stockAccent = (selected != null) ? this.tabs.labelColor(selected) : 0;
        final int stockNeutral = (other != null) ? this.tabs.labelColor(other) : 0;
        if (this.inksRead && stockAccent == this.stockAccent && stockNeutral == this.stockNeutral) {
            return;
        }
        this.inksRead = true;
        this.stockAccent = stockAccent;
        this.stockNeutral = stockNeutral;
        final boolean chosen = this.surface.hasChosenTint();
        final boolean dark = this.surface.isDark();
        final int behind = this.surface.inkBackground();
        // On a chosen tint the selection pill is made strong enough to show against the glass; the
        // selected tab then sits on the pill.
        final int pill = GlassInk.selectionInk(this.surface.indicatorInk(), chosen, dark, behind);
        this.indicator.setInk(pill);
        // Without the pill (Show selection off) the selected tab sits on the glass itself.
        final int accentBehind = this.showsSelection ? GlassInk.over(pill, behind | 0xFF000000) : behind;
        final int accent = GlassInk.tabInk(stockAccent, true, chosen, dark, accentBehind);
        final int neutral = GlassInk.tabInk(stockNeutral, false, chosen, dark, behind);
        this.recolorsSelected = accent != stockAccent;
        this.recolorsOthers = neutral != stockNeutral;
        if (this.searchButton != null) {
            this.searchButton.setInk(GlassInk.iconInk(stockNeutral, chosen, dark, this.searchSurface.inkBackground()));
        }
        if (accent != this.accent) {
            this.accent = accent;
            this.accentPaint.setColorFilter(tabTint(accent));
        }
        if (neutral != this.neutral) {
            this.neutral = neutral;
            this.neutralPaint.setColorFilter(tabTint(neutral));
        }
    }

    static ColorFilter tabTint(int color) {
        if (tintsTabsWithColorMatrix()) {
            return new ColorMatrixColorFilter(new float[] { 0f, 0f, 0f, 0f, Color.red(color), 0f, 0f, 0f, 0f,
                    Color.green(color), 0f, 0f, 0f, 0f, Color.blue(color), 0f, 0f, 0f, 1f, 0f });
        }
        return new PorterDuffColorFilter(color | Color.BLACK, PorterDuff.Mode.SRC_IN);
    }

    private static boolean tintsTabsWithColorMatrix() {
        return false;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (this.failure.isFailed()) {
            return super.onInterceptTouchEvent(event);
        }
        try {
            return interceptGlass(event);
        } catch (Throwable failure) {
            fail(failure);
            return false;
        }
    }

    private boolean interceptGlass(MotionEvent event) {
        if (!this.enabled) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!insideBar(event.getX(), event.getY())) {
                    this.activePointer = MotionEvent.INVALID_POINTER_ID;
                    return false;
                }
                this.activePointer = event.getPointerId(0);
                press(event.getX());
                return false;
            case MotionEvent.ACTION_MOVE:
                final int index = event.findPointerIndex(this.activePointer);
                if (index < 0 || this.dragging || !this.dragsIndicator
                        || Math.abs(event.getX(index) - this.downX) <= this.touchSlop) {
                    return false;
                }
                this.dragging = true;
                getParent().requestDisallowInterceptTouchEvent(true);
                follow(event.getX(index));
                return true;
            case MotionEvent.ACTION_UP:
                if (!this.pressed) {
                    return false; // a touch on the search button, not on the bar
                }
                final View tapped = this.hoveredItem;
                release();
                if (tapped != null && insideBar(event.getX(), event.getY()) && tapped == itemAt(event.getX())
                        && !longPressed(tapped, event)) {
                    await(tapped);
                }
                return false;
            case MotionEvent.ACTION_CANCEL:
                release();
                return false;
            default:
                return false;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (this.failure.isFailed()) {
            return super.onTouchEvent(event);
        }
        try {
            return touchGlass(event);
        } catch (Throwable failure) {
            fail(failure);
            return false;
        }
    }

    private boolean touchGlass(MotionEvent event) {
        if (!this.enabled) {
            return super.onTouchEvent(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!insideBar(event.getX(), event.getY())) {
                    return false;
                }
                this.activePointer = event.getPointerId(0);
                press(event.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                final int index = event.findPointerIndex(this.activePointer);
                if (index >= 0 && this.dragsIndicator) {
                    this.dragging |= Math.abs(event.getX(index) - this.downX) > this.touchSlop;
                    follow(event.getX(index));
                }
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex()) == this.activePointer) {
                    release();
                }
                return true;
            case MotionEvent.ACTION_UP:
                final boolean tracked = event.getPointerId(event.getActionIndex()) == this.activePointer;
                final boolean dragged = this.dragging;
                final View switched = this.switchedItem;
                final View item = tracked ? releasedItem(event.getX(), event.getY()) : null;
                release();
                // A long press in place (the tab's own long-click action, for example Patch settings) is
                // not a tap; a slow drag that ends on a tab still opens it.
                if (item != null && !(dragged && (item == this.selected || item == switched))
                        && (dragged || !longPressed(item, event))) {
                    open(item);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                release();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private static boolean longPressed(View item, MotionEvent event) {
        return item.isLongClickable()
                && event.getEventTime() - event.getDownTime() >= ViewConfiguration.getLongPressTimeout();
    }

    private View releasedItem(float x, float y) {
        if (this.dragging) {
            return nearestItem(x);
        }
        return insideBar(x, y) ? itemAt(x) : null;
    }

    private boolean insideBar(float x, float y) {
        final View navigation = navigation();
        return navigation != null && x >= navigation.getLeft() && x < navigation.getRight() && y >= navigation.getTop()
                && y < navigation.getBottom();
    }

    private void press(float x) {
        this.downX = x;
        this.pressed = true;
        this.dragging = false;
        final View item = itemAt(x);
        this.hoveredItem = item;
        if (item != null) {
            this.indicator.slideTo(boundsOf(item));
        }
        this.indicator.press();
    }

    private void follow(float x) {
        final RectF target = this.indicator.target();
        final float half = target.width() / 2f;
        final View navigation = navigation();
        final float center = Math.max(navigation.getLeft() + this.indicatorInset + half,
                Math.min(navigation.getRight() - this.indicatorInset - half, x));
        this.indicatorBounds.set(center - half, target.top, center + half, target.bottom);
        this.indicator.slideTo(this.indicatorBounds);
        if (this.dragging) {
            this.indicator.dragBy(x - this.downX);
            hoverOver(nearestItem(x));
        }
    }

    private void open(View item) {
        await(item);
        item.performClick();
    }

    private void await(View item) {
        if (item.getTag() == ACTION_ITEM) {
            return;
        }
        this.awaitedUntil = SystemClock.uptimeMillis() + SELECTION_WAIT_MS;
        postInvalidateDelayed(SELECTION_WAIT_MS);
    }

    private void hoverOver(View item) {
        if (item == null || item == this.hoveredItem) {
            return;
        }
        this.hoveredItem = item;
        if (this.ticksOnTabCrossing) {
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        if (this.switchesWhileDragging) {
            switchTo(item);
        }
    }

    private void switchTo(View item) {
        final View current = (this.switchedItem != null) ? this.switchedItem : this.selected;
        if (item == current || item.getTag() == ACTION_ITEM) {
            return;
        }
        this.switchedItem = item;
        open(item);
    }

    private void release() {
        this.activePointer = MotionEvent.INVALID_POINTER_ID;
        this.pressed = false;
        this.dragging = false;
        this.hoveredItem = null;
        this.switchedItem = null;
        this.indicator.release();
        invalidate();
    }

    private View itemAt(float x) {
        for (View item : this.tabs.items()) {
            final Rect bounds = itemRect(item);
            if (x >= bounds.left && x < bounds.right) {
                return item;
            }
        }
        return null;
    }

    private View nearestItem(float x) {
        View nearest = null;
        float nearestDistance = Float.MAX_VALUE;
        for (View item : this.tabs.items()) {
            final Rect bounds = itemRect(item);
            final float distance = Math.max(0f, Math.max(bounds.left - x, x - (bounds.right - 1)));
            if (distance < nearestDistance) {
                nearest = item;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private RectF boundsOf(View item) {
        final Rect bounds = itemRect(item);
        final View navigation = navigation();
        float top = navigation.getTop() + this.indicatorInset;
        float bottom = navigation.getBottom() - this.indicatorInset;
        float centerX = bounds.exactCenterX();
        // Labels off: the pill hugs the icon (icon height plus the indicator padding above and
        // below) and sits on the icon's real position, instead of filling the whole bar height.
        final View icon = this.labelsMode.showsLabels() ? null : this.tabs.icon(item);
        if (icon != null && icon.getHeight() > 0) {
            icon.getDrawingRect(this.contentBounds);
            offsetDescendantRectToMyCoords(icon, this.contentBounds);
            final float iconCenterX = this.contentBounds.exactCenterX();
            final float iconCenterY = this.contentBounds.exactCenterY();
            final float height = GlassConfig.iconPillHeight(bottom - top,
                    this.contentBounds.height() + 2 * this.indicatorPadding);
            top = GlassConfig.iconPillTop(top, bottom, iconCenterY, height);
            bottom = top + height;
            centerX = iconCenterX;
        }
        final float radius = (bottom - top) / 2f;
        final float centerY = (top + bottom) / 2f;
        float halfWidth = radius * MIN_INDICATOR_ASPECT;
        halfWidth = Math.max(halfWidth, halfWidthFor(this.tabs.icon(item), centerX, centerY, radius));
        halfWidth = Math.max(halfWidth, halfWidthFor(this.tabs.label(item), centerX, centerY, radius));
        halfWidth = Math.min(halfWidth, bounds.width() / 2f);
        final float left = Math.max(navigation.getLeft() + this.indicatorInset, centerX - halfWidth);
        final float right = Math.min(navigation.getRight() - this.indicatorInset, centerX + halfWidth);
        this.indicatorBounds.set(left, top, right, bottom);
        return this.indicatorBounds;
    }

    private float halfWidthFor(View content, float centerX, float centerY, float radius) {
        if (content == null) {
            return 0f;
        }
        content.getDrawingRect(this.contentBounds);
        offsetDescendantRectToMyCoords(content, this.contentBounds);
        final float reach = Math.max(Math.abs(this.contentBounds.left - centerX),
                Math.abs(this.contentBounds.right - centerX)) + this.indicatorPadding;
        final float rise = Math.min(radius,
                Math.max(Math.abs(this.contentBounds.top - centerY), Math.abs(this.contentBounds.bottom - centerY)));
        return reach + radius - (float) Math.sqrt(radius * radius - rise * rise);
    }

    private Rect itemRect(View item) {
        item.getDrawingRect(this.itemBounds);
        offsetDescendantRectToMyCoords(item, this.itemBounds);
        return this.itemBounds;
    }

    private View source() {
        if (this.source == null || !this.source.isAttachedToWindow()) {
            this.source = getRootView().findViewById(sourceId());
        }
        return this.source;
    }

    private void moveBackgroundToTint(View navigation) {
        final Drawable background = navigation.getBackground();
        if (background != null && background != this.rippleReceiver) {
            final Drawable fill = background.mutate();
            if (fill instanceof GradientDrawable shape) {
                shape.setStroke(0, Color.TRANSPARENT);
            }
            this.surface.setTint(fill);
            this.movedBackground = fill;
            navigation.setBackground(this.rippleReceiver);
            if (this.searchSurface != null) {
                // The button's glass takes its own copy: a drawable has one set of bounds.
                final Drawable copy = copyOf(fill);
                this.searchSurface.setTint((copy != null) ? copy
                        : new ColorDrawable(GlassInk.glassColor(this.searchSurface.isDark())));
            }
        }
    }

}
