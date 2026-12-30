package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Runtime controller for "Glass navigation bar spacing & margins":
 * 1. Allows glass navigation bar button spacing below Morphe's 8 dp minimum (down to 1 dp).
 * 2. Applies independent left and right margins to both standard glass and liquid glass bars
 *    (including the detached liquid glass search button).
 * 3. Docks Morphe's minimal/glass miniplayer beside the navigation bar on wide screens whenever
 *    the wider margin side provides enough room (e.g. high left margin docks bottom-left).
 */
final class YouTubeGlassNavLayoutHelper {

    private static final int DEFAULT_EDGE_MARGIN_DP = 12;
    private static final int DEFAULT_MIN_BUTTON_WIDTH_DP = 48;
    private static final int DEFAULT_MIN_BUTTON_SPACING_DP = 8;
    private static final int MAX_DOCKED_MINIPLAYER_WIDTH_DP = 480;
    private static final float SEARCH_GAP_DP = 9f;
    private static final float SEARCH_MIN_BUTTONS_WIDTH_DP = 120f;
    private static final float SEARCH_MIN_BUTTONS_SCALE = 0.78f;
    private static final float SEARCH_MIN_BUTTONS_SCALE_Y = 0.88f;
    private static final float TRANSLATION_EPSILON_PX = 0.25f;
    private static final float RESTORE_EPSILON_PX = 0.01f;
    private static final float DEFAULT_DENSITY = 2.0f;
    private static final int HORIZONTAL_BAR_ASPECT_RATIO = 2;

    private static final String MINIMAL_MINIPLAYER_CLASS =
            "app.morphe.extension.youtube.patches.MinimalMiniplayerPatch";

    private static final WeakReference<Object> EMPTY_OBJ_REF = new WeakReference<>(null);
    private static final WeakReference<Rect> EMPTY_RECT_REF = new WeakReference<>(null);
    private static final WeakReference<RectF> EMPTY_RECTF_REF = new WeakReference<>(null);

    private static volatile boolean lastBarBoundsAtTop = false;
    private static volatile boolean hasRecordedSpan = false;
    private static volatile float lastSpanLeftInBar = 0f;
    private static volatile float lastSpanRightInBar = 0f;
    private static volatile float lastCapsuleTopInBar = 0f;
    private static volatile float lastCapsuleBottomInBar = 0f;
    private static volatile float lastAppliedTx = 0f;
    private static WeakReference<View> lastPivotBarRef = new WeakReference<>(null);
    private static WeakReference<View> shiftedButtonsRef = new WeakReference<>(null);
    private static final Map<View, Integer> ORIGINAL_BUTTON_MIN_WIDTHS = new WeakHashMap<>();
    private static WeakReference<Object> pendingCapsuleHostRef = EMPTY_OBJ_REF;
    private static WeakReference<Rect> pendingCapsuleBoundsRef = EMPTY_RECT_REF;
    private static WeakReference<RectF> pendingCapsuleRectRef = EMPTY_RECTF_REF;

    private static volatile boolean reflectionInitAttempted = false;
    private static Field capsuleHostViewField;
    private static boolean capsuleHostFieldChecked = false;

    private static Field lgCapsuleField;
    private static Field lgSearchField;
    private static Field lgSearchPressedField;
    private static Field lgButtonsScaleField;
    private static boolean lgFieldsChecked = false;

    private static Field mmBarBoundsField;
    private static Field mmBarSpanField;
    private static Field mmBottomUiHeightField;
    private static Field mmDockedField;
    private static Method mmBarPlayerLayoutMethod;
    private static Method mmWindowBottomForMethod;
    private static Method mmReapplyBarBoundsMethod;

    private static final int[] TMP_LOC_A = new int[2];
    private static final int[] TMP_LOC_B = new int[2];

    private YouTubeGlassNavLayoutHelper() {
    }

    static boolean isActive() {
        return YouTubeFullscreenFilter.glassNavLayoutEnabled
                && YouTubeAddonSettings.NAV_LAYOUT_ENABLED.get();
    }

    static int getButtonSpacingDp() {
        return clamp(
                YouTubeAddonSettings.NAV_LAYOUT_BUTTON_SPACING_DP.get(),
                YouTubeAddonSettings.NAV_LAYOUT_SPACING_MIN_DP,
                YouTubeAddonSettings.NAV_LAYOUT_SPACING_MAX_DP
        );
    }

    static int getLeftMarginDp() {
        return clamp(
                YouTubeAddonSettings.NAV_LAYOUT_LEFT_MARGIN_DP.get(),
                YouTubeAddonSettings.NAV_LAYOUT_MARGIN_MIN_DP,
                YouTubeAddonSettings.NAV_LAYOUT_MARGIN_MAX_DP
        );
    }

    static int getRightMarginDp() {
        return clamp(
                YouTubeAddonSettings.NAV_LAYOUT_RIGHT_MARGIN_DP.get(),
                YouTubeAddonSettings.NAV_LAYOUT_MARGIN_MIN_DP,
                YouTubeAddonSettings.NAV_LAYOUT_MARGIN_MAX_DP
        );
    }

    static int getMiniplayerGapDp() {
        return clamp(
                YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_GAP_DP.get(),
                YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_GAP_MIN_DP,
                YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_GAP_MAX_DP
        );
    }

    static int getMiniplayerMinWidthDp() {
        return clamp(
                YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_MIN_WIDTH_DP.get(),
                YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_MIN_W_MIN_DP,
                YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_MIN_W_MAX_DP
        );
    }

    static void refreshFromSettings() {
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            try {
                View pivotBar = resolveCurrentPivotBar();
                if (!isActive()) {
                    hasRecordedSpan = false;
                    restoreButtonMinWidths();
                    restoreShiftedButtons();
                    if (pivotBar != null && pivotBar.isAttachedToWindow()) {
                        pivotBar.requestLayout();
                        pivotBar.invalidate();
                        pivotBar.post(YouTubeGlassNavLayoutHelper::reapplyMinimalMiniplayerBounds);
                    } else {
                        reapplyMinimalMiniplayerBounds();
                    }
                    return;
                }
                if (!YouTubeAddonSettings.NAV_LAYOUT_OVERRIDE_SPACING.get()) {
                    restoreButtonMinWidths();
                } else if (pivotBar != null) {
                    relaxButtonMinWidths(getButtonsContainer(pivotBar), pivotBar);
                }
                if (pivotBar != null && pivotBar.isAttachedToWindow()) {
                    pivotBar.requestLayout();
                    pivotBar.invalidate();
                    pivotBar.post(YouTubeGlassNavLayoutHelper::reapplyMinimalMiniplayerBounds);
                } else {
                    reapplyMinimalMiniplayerBounds();
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeGlassNavLayoutHelper.refreshFromSettings failure", ex);
            }
        });
    }

    private static void relaxButtonMinWidths(@Nullable ViewGroup buttons, @Nullable View bar) {
        if (buttons == null) {
            return;
        }
        boolean changed = false;
        final int count = buttons.getChildCount();
        for (int i = 0; i < count; i++) {
            View button = buttons.getChildAt(i);
            if (button == null) {
                continue;
            }
            final int currentMin = button.getMinimumWidth();
            if (currentMin > 0) {
                if (!ORIGINAL_BUTTON_MIN_WIDTHS.containsKey(button)) {
                    ORIGINAL_BUTTON_MIN_WIDTHS.put(button, currentMin);
                }
                button.setMinimumWidth(0);
                changed = true;
            }
        }
        if (changed && bar != null) {
            final WeakReference<ViewGroup> buttonsRef = new WeakReference<>(buttons);
            final WeakReference<View> barRef = new WeakReference<>(bar);
            bar.post(() -> {
                ViewGroup b = buttonsRef.get();
                if (b != null) {
                    b.requestLayout();
                }
                View pv = barRef.get();
                if (pv != null) {
                    pv.requestLayout();
                    pv.invalidate();
                }
            });
        }
    }

    private static void restoreButtonMinWidths() {
        if (ORIGINAL_BUTTON_MIN_WIDTHS.isEmpty()) {
            return;
        }
        List<Map.Entry<View, Integer>> entries = new ArrayList<>(ORIGINAL_BUTTON_MIN_WIDTHS.entrySet());
        ORIGINAL_BUTTON_MIN_WIDTHS.clear();
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<View, Integer> entry = entries.get(i);
            View button = entry.getKey();
            Integer origMin = entry.getValue();
            if (button != null && origMin != null) {
                button.setMinimumWidth(origMin);
                button.requestLayout();
            }
        }
    }

    private static void restoreShiftedButtons() {
        View buttons = shiftedButtonsRef.get();
        shiftedButtonsRef = new WeakReference<>(null);
        if (buttons != null) {
            if (Math.abs(lastAppliedTx) > RESTORE_EPSILON_PX) {
                buttons.setTranslationX(0f);
                ViewParent parent = buttons.getParent();
                if (parent instanceof ViewGroup vg) {
                    vg.setClipToPadding(true);
                }
            }
            if (Math.abs(buttons.getScaleX() - 1f) > RESTORE_EPSILON_PX) {
                buttons.setScaleX(1f);
            }
            if (Math.abs(buttons.getScaleY() - 1f) > RESTORE_EPSILON_PX) {
                buttons.setScaleY(1f);
            }
        }
        lastAppliedTx = 0f;
    }

    @Nullable
    static int[] overrideButtonsLayout(
            int barWidth,
            int buttons,
            int selected,
            int kept,
            int contentWidth,
            int appMinWidth,
            int widthPercent,
            int spacing,
            int margin,
            boolean fullWidth
    ) {
        if (!isActive()) {
            return null;
        }
        try {
            final float density = resolveCurrentDensity(null);
            final int leftMarginPx = dpToPx(density, getLeftMarginDp());
            final int rightMarginPx = dpToPx(density, getRightMarginDp());
            final int availWidth = Math.max(0, barWidth - leftMarginPx - rightMarginPx);
            final int maxWidth = availWidth * widthPercent / 100;

            final boolean overrideSpacing = YouTubeAddonSettings.NAV_LAYOUT_OVERRIDE_SPACING.get();
            final int effectiveSpacing = overrideSpacing ? dpToPx(density, getButtonSpacingDp()) : spacing;
            final int minSpacingDp = DEFAULT_MIN_BUTTON_SPACING_DP;
            final int minSpacing = overrideSpacing
                    ? Math.min(dpToPx(density, minSpacingDp), effectiveSpacing)
                    : dpToPx(density, minSpacingDp);
            final int defaultMinWidth = Math.max(dpToPx(density, DEFAULT_MIN_BUTTON_WIDTH_DP), appMinWidth);
            final int minWidth = overrideSpacing
                    ? Math.max(1, Math.min(dpToPx(density, DEFAULT_MIN_BUTTON_WIDTH_DP),
                            contentWidth + effectiveSpacing))
                    : defaultMinWidth;
            final int minButtonWidth = Math.max(1, Math.max(minWidth, contentWidth + minSpacing));

            int shown = Math.max(1, Math.min(buttons, maxWidth / minButtonWidth));
            if (kept >= 0 && !isButtonShown(kept, shown, selected, -1)
                    && maxWidth / (shown + 1) >= Math.max(1, Math.max(minWidth, contentWidth))) {
                shown++;
            }
            final int buttonWidth = fullWidth
                    ? (maxWidth / shown)
                    : Math.min(Math.max(minWidth, contentWidth + effectiveSpacing), maxWidth / shown);
            return new int[]{shown, Math.max(1, buttonWidth)};
        } catch (Throwable t) {
            Logger.printException(() -> "overrideButtonsLayout failure", t);
            return null;
        }
    }

    private static boolean isButtonShown(int index, int shown, int selected, int kept) {
        if (index == selected) return true;
        if (index == kept) return shown > 1 || selected < 0;
        int place = index;
        if (selected > index) place++;
        if (kept > index && kept != selected) place++;
        return place < shown;
    }

    static void recordGlassCapsuleArgs(
            @Nullable Object capsuleHost,
            @Nullable Rect bounds,
            @Nullable RectF capsule
    ) {
        if (!isActive()) {
            return;
        }
        pendingCapsuleHostRef = new WeakReference<>(capsuleHost);
        pendingCapsuleBoundsRef = new WeakReference<>(bounds);
        pendingCapsuleRectRef = new WeakReference<>(capsule);
    }

    static void onGlassCapsuleComputed() {
        Object capsuleHost = pendingCapsuleHostRef.get();
        Rect bounds = pendingCapsuleBoundsRef.get();
        RectF capsule = pendingCapsuleRectRef.get();
        pendingCapsuleHostRef = EMPTY_OBJ_REF;
        pendingCapsuleBoundsRef = EMPTY_RECT_REF;
        pendingCapsuleRectRef = EMPTY_RECTF_REF;
        if (!isActive()) {
            hasRecordedSpan = false;
            return;
        }
        if (capsuleHost == null || bounds == null || capsule == null) {
            return;
        }
        try {
            View bar = getCapsuleHostView(capsuleHost);
            if (bar == null) {
                return;
            }
            lastPivotBarRef = new WeakReference<>(bar);
            final int barWidth = bar.getWidth();
            if (barWidth <= 0 || bar.getHeight() <= 0 || barWidth <= HORIZONTAL_BAR_ASPECT_RATIO * bar.getHeight()) {
                hasRecordedSpan = false;
                return;
            }
            ViewGroup buttons = getButtonsContainer(bar);
            if (buttons != null && YouTubeAddonSettings.NAV_LAYOUT_OVERRIDE_SPACING.get()) {
                relaxButtonMinWidths(buttons, bar);
            }
            final float density = resolveCurrentDensity(bar.getResources());
            final int leftMarginPx = dpToPx(density, getLeftMarginDp());
            final int rightMarginPx = dpToPx(density, getRightMarginDp());

            final float slotLeft = Math.max(0, leftMarginPx);
            final float slotRight = Math.max(slotLeft, barWidth - Math.max(0, rightMarginPx));
            final float slotWidth = slotRight - slotLeft;

            float width = (buttons != null && buttons.getWidth() > 0) ? buttons.getWidth() : capsule.width();
            if (slotWidth > 0f && width > 0f) {
                final float fittedWidth = Math.min(width, slotWidth);
                final float targetLeft = slotLeft + (slotWidth - fittedWidth) / 2f;
                final float targetRight = targetLeft + fittedWidth;
                capsule.left = bounds.left + targetLeft;
                capsule.right = bounds.left + targetRight;

                if (buttons != null) {
                    final float targetCenter = targetLeft + fittedWidth / 2f;
                    final float tx = targetCenter - (buttons.getLeft() + buttons.getRight()) / 2f;
                    if (Math.abs(buttons.getTranslationX() - tx) > TRANSLATION_EPSILON_PX) {
                        buttons.setTranslationX(tx);
                    }
                    lastAppliedTx = tx;
                    shiftedButtonsRef = new WeakReference<>(buttons);
                    if (bar instanceof ViewGroup vg) {
                        final boolean clip = Math.abs(tx) <= TRANSLATION_EPSILON_PX;
                        if (vg.getClipToPadding() != clip) {
                            vg.setClipToPadding(clip);
                        }
                    }
                }
                recordSpan(targetLeft, targetRight, capsule.top - bounds.top, capsule.bottom - bounds.top);
            } else {
                recordSpan(capsule.left - bounds.left, capsule.right - bounds.left,
                        capsule.top - bounds.top, capsule.bottom - bounds.top);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "onGlassCapsuleComputed failure", t);
        }
    }

    static boolean overrideLiquidGlassPlaceSearch(
            @Nullable Object liquidGlassCapsule,
            @Nullable View bar,
            boolean shown,
            float density
    ) {
        if (!isActive() || liquidGlassCapsule == null || bar == null) {
            return false;
        }
        if (!ensureLiquidGlassFields(liquidGlassCapsule.getClass())) {
            return false;
        }
        try {
            RectF capsule = (RectF) lgCapsuleField.get(liquidGlassCapsule);
            RectF search = (RectF) lgSearchField.get(liquidGlassCapsule);
            if (capsule == null || search == null) {
                return false;
            }
            search.setEmpty();
            lastPivotBarRef = new WeakReference<>(bar);

            ViewGroup buttons = getButtonsContainer(bar);
            if (buttons == null) {
                return true;
            }

            final int barWidth = bar.getWidth();
            final int buttonsWidth = buttons.getWidth();
            if (barWidth <= 0 || buttonsWidth <= 0) {
                return true;
            }

            final float safeDensity = density > 0f ? density : resolveCurrentDensity(bar.getResources());
            final int leftMarginPx = dpToPx(safeDensity, getLeftMarginDp());
            final int rightMarginPx = dpToPx(safeDensity, getRightMarginDp());
            final float slotLeft = Math.max(0, leftMarginPx);
            final float slotRight = Math.max(slotLeft, barWidth - Math.max(0, rightMarginPx));
            final float slotWidth = slotRight - slotLeft;
            if (slotWidth <= 0f) {
                return false;
            }

            final float size = capsule.height();
            final float gap = SEARCH_GAP_DP * safeDensity;
            final float room = size + gap;
            final float maxWithSearch = slotWidth - room;

            final float width;
            final float scale;
            final float spanRight;

            if (!shown || maxWithSearch < SEARCH_MIN_BUTTONS_WIDTH_DP * safeDensity) {
                lgSearchPressedField.setBoolean(liquidGlassCapsule, false);
                width = Math.min(buttonsWidth, slotWidth);
                capsule.left = slotLeft + (slotWidth - width) / 2f;
                capsule.right = capsule.left + width;
                scale = clampFloat(width / buttonsWidth, SEARCH_MIN_BUTTONS_SCALE, 1f);
                spanRight = capsule.right;
            } else {
                width = Math.min(buttonsWidth, maxWithSearch);
                final float totalWidth = width + room;
                capsule.left = slotLeft + (slotWidth - totalWidth) / 2f;
                capsule.right = capsule.left + width;
                search.set(capsule.right + gap, capsule.top, capsule.right + gap + size, capsule.bottom);
                scale = clampFloat(width / buttonsWidth, SEARCH_MIN_BUTTONS_SCALE, 1f);
                spanRight = search.right;
            }

            final float tx = capsule.centerX() - (buttons.getLeft() + buttons.getRight()) / 2f;
            lgButtonsScaleField.setFloat(liquidGlassCapsule, scale);
            if (bar instanceof ViewGroup vg) {
                final boolean clip = Math.abs(tx) <= TRANSLATION_EPSILON_PX;
                if (vg.getClipToPadding() != clip) {
                    vg.setClipToPadding(clip);
                }
            }
            if (Math.abs(buttons.getTranslationX() - tx) > TRANSLATION_EPSILON_PX) {
                buttons.setTranslationX(tx);
            }
            buttons.setScaleX(scale);
            buttons.setScaleY(Math.max(SEARCH_MIN_BUTTONS_SCALE_Y, scale));
            lastAppliedTx = tx;
            shiftedButtonsRef = new WeakReference<>(buttons);
            recordSpan(capsule.left, spanRight, capsule.top, capsule.bottom);
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "overrideLiquidGlassPlaceSearch failure", t);
            return false;
        }
    }

    static boolean overrideCapsuleSpanInWindow(@Nullable int[] out) {
        if (!isActive() || !hasRecordedSpan || out == null || out.length < 2) {
            return false;
        }
        try {
            View pivotBar = lastPivotBarRef.get();
            if (pivotBar == null || !pivotBar.isAttachedToWindow() || pivotBar.getWidth() <= 0
                    || pivotBar.getVisibility() != View.VISIBLE
                    || pivotBar.getWidth() <= HORIZONTAL_BAR_ASPECT_RATIO * pivotBar.getHeight()) {
                return false;
            }
            if (lastSpanRightInBar <= lastSpanLeftInBar) {
                return false;
            }
            pivotBar.getLocationInWindow(TMP_LOC_A);
            out[0] = TMP_LOC_A[0] + Math.round(lastSpanLeftInBar);
            out[1] = TMP_LOC_A[0] + Math.round(lastSpanRightInBar);
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "overrideCapsuleSpanInWindow failure", t);
            return false;
        }
    }

    static void recordMinimalMiniplayerBarBoundsAtTop(boolean atTop) {
        if (!isActive()) {
            return;
        }
        lastBarBoundsAtTop = atTop;
    }

    static void onMinimalMiniplayerBarBounds() {
        if (!isActive() || !YouTubeAddonSettings.NAV_LAYOUT_MINIPLAYER_DOCK.get() || lastBarBoundsAtTop) {
            return;
        }
        if (!ensureMinimalMiniplayerReflection()) {
            return;
        }
        try {
            Rect barBounds = (Rect) mmBarBoundsField.get(null);
            if (barBounds == null || barBounds.isEmpty()) {
                return;
            }
            final int bottomUiHeight = mmBottomUiHeightField != null ? mmBottomUiHeightField.getInt(null) : 0;
            if (bottomUiHeight > 0) {
                return;
            }
            View playerLayout = mmBarPlayerLayoutMethod != null
                    ? (View) mmBarPlayerLayoutMethod.invoke(null)
                    : null;
            if (playerLayout == null || playerLayout.getWidth() <= 0) {
                return;
            }
            WindowInsets insets = playerLayout.getRootWindowInsets();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    && insets != null && insets.isVisible(WindowInsets.Type.ime())) {
                return;
            }

            View pivotBar = resolveCurrentPivotBar();
            if (pivotBar == null || !pivotBar.isAttachedToWindow() || !pivotBar.isShown()) {
                return;
            }
            final int barWidth = pivotBar.getWidth();
            final int barHeight = pivotBar.getHeight();
            if (barWidth <= 0 || barHeight <= 0 || barWidth <= HORIZONTAL_BAR_ASPECT_RATIO * barHeight) {
                return;
            }

            pivotBar.getLocationInWindow(TMP_LOC_A);
            playerLayout.getLocationInWindow(TMP_LOC_B);
            final int originX = TMP_LOC_B[0];
            final int originY = TMP_LOC_B[1];
            final float restingShiftY = computeRestingTranslationY(pivotBar);
            final int navWinX = TMP_LOC_A[0];
            final int navWinY = TMP_LOC_A[1] - Math.round(restingShiftY);

            final float spanLeftInBar;
            final float spanRightInBar;
            final float capTopInBar;
            final float capBottomInBar;
            if (hasRecordedSpan && lastSpanRightInBar > lastSpanLeftInBar) {
                spanLeftInBar = lastSpanLeftInBar;
                spanRightInBar = lastSpanRightInBar;
                capTopInBar = lastCapsuleTopInBar;
                capBottomInBar = lastCapsuleBottomInBar;
            } else {
                spanLeftInBar = pivotBar.getPaddingLeft();
                spanRightInBar = barWidth - pivotBar.getPaddingRight();
                capTopInBar = pivotBar.getPaddingTop();
                capBottomInBar = barHeight - pivotBar.getPaddingBottom();
            }

            final int navLeft = navWinX + Math.round(spanLeftInBar) - originX;
            final int navRight = navWinX + Math.round(spanRightInBar) - originX;

            int spanLeft = 0;
            int spanTop = 0;
            int spanRight = playerLayout.getWidth();
            Rect mmSpan = mmBarSpanField != null ? (Rect) mmBarSpanField.get(null) : null;
            if (mmSpan != null && mmSpan.right > mmSpan.left) {
                spanLeft = mmSpan.left;
                spanTop = mmSpan.top;
                spanRight = mmSpan.right;
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && insets != null) {
                Insets sys = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                spanLeft = Math.max(0, sys.left - originX);
                spanTop = Math.max(0, sys.top - originY);
                View root = playerLayout.getRootView();
                if (root != null) {
                    spanRight = Math.min(playerLayout.getWidth(), root.getWidth() - sys.right - originX);
                }
            }

            final float density = resolveCurrentDensity(pivotBar.getResources());
            final boolean isDocked = mmDockedField != null && mmDockedField.getBoolean(null);
            final int edgeMarginPx = isDocked ? 0 : dpToPx(density, DEFAULT_EDGE_MARGIN_DP);
            final int gapPx = dpToPx(density, getMiniplayerGapDp());
            final int minWidthPx = dpToPx(density, getMiniplayerMinWidthDp());
            final int maxWidthPx = dpToPx(density, MAX_DOCKED_MINIPLAYER_WIDTH_DP);

            final int leftAvail = (navLeft - gapPx) - (spanLeft + edgeMarginPx);
            final int rightAvail = (spanRight - edgeMarginPx) - (navRight + gapPx);
            if (Math.max(leftAvail, rightAvail) < minWidthPx) {
                return;
            }

            final boolean dockLeft = leftAvail >= rightAvail;
            final int newLeft;
            final int newRight;
            if (dockLeft) {
                final int width = Math.min(leftAvail, maxWidthPx);
                newLeft = spanLeft + edgeMarginPx;
                newRight = newLeft + width;
            } else {
                final int width = Math.min(rightAvail, maxWidthPx);
                newRight = spanRight - edgeMarginPx;
                newLeft = newRight - width;
            }

            final int miniHeight = Math.max(1, barBounds.height());
            final int capsuleTop = navWinY + Math.round(capTopInBar) - originY;
            final int capsuleBottom = navWinY + Math.round(capBottomInBar) - originY;
            final int centerY = (capsuleBottom > capsuleTop)
                    ? (capsuleTop + capsuleBottom) / 2
                    : (navWinY + barHeight - pivotBar.getPaddingBottom() - originY - miniHeight / 2);

            int windowBottom = playerLayout.getHeight();
            if (mmWindowBottomForMethod != null) {
                Object wb = mmWindowBottomForMethod.invoke(null, playerLayout);
                if (wb instanceof Integer) {
                    windowBottom = (Integer) wb;
                }
            }
            int newTop = centerY - miniHeight / 2;
            int newBottom = newTop + miniHeight;
            final int minTop = spanTop + edgeMarginPx;
            if (newBottom > windowBottom) {
                newBottom = windowBottom;
                newTop = newBottom - miniHeight;
            }
            if (newTop < minTop) {
                newTop = minTop;
                newBottom = newTop + miniHeight;
            }
            barBounds.set(newLeft, newTop, newRight, newBottom);
        } catch (Throwable t) {
            Logger.printException(() -> "onMinimalMiniplayerBarBounds failure", t);
        }
    }

    private static float computeRestingTranslationY(View pivotBar) {
        float totalTy = pivotBar.getTranslationY();
        ViewParent p = pivotBar.getParent();
        if (p instanceof View parent) {
            final int resId = parent.getId();
            if (resId != View.NO_ID && resId != 0) {
                try {
                    String name = parent.getResources().getResourceEntryName(resId);
                    if ("bottom_bar_container".equals(name)) {
                        totalTy += parent.getTranslationY();
                    }
                } catch (Resources.NotFoundException ex) {
                    Logger.printDebug(() -> "computeRestingTranslationY missing id name: " + resId);
                }
            }
        }
        return totalTy;
    }

    private static void reapplyMinimalMiniplayerBounds() {
        if (!ensureMinimalMiniplayerReflection() || mmReapplyBarBoundsMethod == null) {
            return;
        }
        try {
            mmReapplyBarBoundsMethod.invoke(null);
        } catch (Throwable t) {
            Logger.printException(() -> "reapplyMinimalMiniplayerBounds failure", t);
        }
    }

    @Nullable
    private static View resolveCurrentPivotBar() {
        View tracked = lastPivotBarRef.get();
        if (tracked != null && tracked.isAttachedToWindow()) {
            return tracked;
        }
        Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            Window w = act.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
            if (decor != null && state != null) {
                return YouTubeScrollToolbarHelper.findNavBarFast(decor, state);
            }
        }
        return null;
    }

    @Nullable
    private static ViewGroup getButtonsContainer(View bar) {
        if (bar instanceof ViewGroup vg && vg.getChildCount() > 0) {
            View child = vg.getChildAt(0);
            if (child instanceof ViewGroup buttons && buttons.getWidth() > 0) {
                return buttons;
            }
        }
        return null;
    }

    private static void recordSpan(float left, float right, float top, float bottom) {
        lastSpanLeftInBar = left;
        lastSpanRightInBar = right;
        lastCapsuleTopInBar = top;
        lastCapsuleBottomInBar = bottom;
        hasRecordedSpan = right > left;
    }

    @Nullable
    private static View getCapsuleHostView(Object capsuleHost) {
        if (!capsuleHostFieldChecked) {
            capsuleHostFieldChecked = true;
            capsuleHostViewField = findDeclaredField(capsuleHost.getClass(), "host");
        }
        if (capsuleHostViewField == null) {
            return null;
        }
        try {
            Object raw = capsuleHostViewField.get(capsuleHost);
            return raw instanceof View ? (View) raw : null;
        } catch (Exception ex) {
            Logger.printException(() -> "getCapsuleHostView failure", ex);
            return null;
        }
    }

    private static boolean ensureLiquidGlassFields(Class<?> cls) {
        if (lgFieldsChecked) {
            return lgCapsuleField != null
                    && lgSearchField != null
                    && lgSearchPressedField != null
                    && lgButtonsScaleField != null;
        }
        lgFieldsChecked = true;
        lgCapsuleField = findDeclaredField(cls, "capsule");
        lgSearchField = findDeclaredField(cls, "search");
        lgSearchPressedField = findDeclaredField(cls, "searchPressed");
        lgButtonsScaleField = findDeclaredField(cls, "buttonsScale");
        return lgCapsuleField != null
                && lgSearchField != null
                && lgSearchPressedField != null
                && lgButtonsScaleField != null;
    }

    private static boolean ensureMinimalMiniplayerReflection() {
        if (reflectionInitAttempted) {
            return mmBarBoundsField != null;
        }
        reflectionInitAttempted = true;
        try {
            Class<?> cls = Class.forName(MINIMAL_MINIPLAYER_CLASS);
            mmBarBoundsField = findDeclaredField(cls, "barBounds");
            mmBarSpanField = findDeclaredField(cls, "barSpan");
            mmBottomUiHeightField = findDeclaredField(cls, "bottomUiHeight");
            mmDockedField = findDeclaredField(cls, "DOCKED");
            mmBarPlayerLayoutMethod = findDeclaredMethod(cls, "barPlayerLayout");
            mmWindowBottomForMethod = findDeclaredMethod(cls, "windowBottomFor", View.class);
            mmReapplyBarBoundsMethod = findDeclaredMethod(cls, "reapplyBarBounds");
        } catch (Throwable t) {
            Logger.printException(() -> "ensureMinimalMiniplayerReflection failure", t);
        }
        return mmBarBoundsField != null;
    }

    @Nullable
    private static Field findDeclaredField(Class<?> cls, String name) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            Logger.printException(() -> "findDeclaredField failure: " + cls.getSimpleName() + "." + name, t);
            return null;
        }
    }

    @Nullable
    private static Method findDeclaredMethod(Class<?> cls, String name, Class<?>... params) {
        try {
            Method m = cls.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Throwable t) {
            Logger.printException(() -> "findDeclaredMethod failure: " + cls.getSimpleName() + "." + name, t);
            return null;
        }
    }

    private static float resolveCurrentDensity(@Nullable Resources res) {
        if (res != null && res.getDisplayMetrics() != null && res.getDisplayMetrics().density > 0f) {
            return res.getDisplayMetrics().density;
        }
        return YouTubeFullscreenFilter.appDensity > 0f ? YouTubeFullscreenFilter.appDensity : DEFAULT_DENSITY;
    }

    private static int dpToPx(float density, int dp) {
        return Math.round(dp * density);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clampFloat(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
