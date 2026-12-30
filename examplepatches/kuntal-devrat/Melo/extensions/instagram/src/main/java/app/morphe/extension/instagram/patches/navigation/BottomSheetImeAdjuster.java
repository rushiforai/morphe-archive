/*
 * Copyright (C) 2026 Melo contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.navigation;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Compensates for Instagram's edge-to-edge {@code InstagramMainActivity} bottom-sheet host
 * ({@code bottom_sheet_container}) missing system navigation bar bottom clearance while the IME
 * is visible. Because {@code KeyboardHeightChangeDetector} subtracts {@code navigationBars().bottom}
 * before passing keyboard height to BottomSheet, compact cards inside {@code bottom_sheet_container}
 * (Notes reply cards, Clips quick-reply cards, etc.) otherwise land one navbar height too low behind
 * the keyboard.
 */
final class BottomSheetImeAdjuster {
    private static final int FALLBACK_MIN_IME_DP = 100;

    private final View decor;
    private final int containerId;
    private final int contentContainerId;
    private final int[] decorLoc = new int[2];
    private final int[] containerLoc = new int[2];
    private final Rect visibleFrame = new Rect();
    private final Map<View, ContainerMarginState> adjustedContainers = new WeakHashMap<>();
    private final Map<View, PaddingState> adjustedSheetPadding = new WeakHashMap<>();
    private final Map<View, ContainerMarginState> adjustedSheetMargins = new WeakHashMap<>();
    private WeakReference<View> containerRef = new WeakReference<>(null);
    private WeakReference<View> contentRef = new WeakReference<>(null);

    private static final class ContainerMarginState {
        final int originalBottomMargin;
        int appliedExtraMargin;

        ContainerMarginState(int originalBottomMargin, int appliedExtraMargin) {
            this.originalBottomMargin = originalBottomMargin;
            this.appliedExtraMargin = appliedExtraMargin;
        }
    }

    private static final class PaddingState {
        final int originalBottomPadding;
        int appliedBottomPadding;

        PaddingState(int originalBottomPadding, int appliedBottomPadding) {
            this.originalBottomPadding = originalBottomPadding;
            this.appliedBottomPadding = appliedBottomPadding;
        }
    }

    BottomSheetImeAdjuster(@NonNull View decor) {
        this.decor = decor;
        this.containerId = ResourceUtils.getIdentifier(ResourceType.ID, "bottom_sheet_container");
        this.contentContainerId = ResourceUtils.getIdentifier(ResourceType.ID, "bottom_sheet_content_container");
    }

    /**
     * Pure helper: computes the reduced bottom inset (padding or margin) when a bottom-sheet
     * parent already stops above the system navigation bar and Instagram still subtracted the
     * navigation bar height inside it. Only removes at most {@code systemBottomInset}.
     */
    static int computeTrimmedBottomInset(
            int parentBottomInWindow,
            int decorBottomInWindow,
            int systemBottomInset,
            int currentBottomInset) {
        if (systemBottomInset <= 0 || currentBottomInset <= 0) {
            return currentBottomInset;
        }
        int remainingClearance = Math.max(0, Math.min(systemBottomInset,
                parentBottomInWindow - (decorBottomInWindow - systemBottomInset)));
        if (remainingClearance >= systemBottomInset || currentBottomInset <= remainingClearance) {
            return currentBottomInset;
        }
        int alreadyCleared = systemBottomInset - remainingClearance;
        int excess = Math.min(alreadyCleared, currentBottomInset - remainingClearance);
        return currentBottomInset - excess;
    }

    /**
     * Pure margin helper: computes the missing system bottom inset clearance needed on
     * {@code bottom_sheet_container} while an IME is open, accounting for any extra margin
     * already applied by this helper so consecutive passes stay invariant.
     */
    static int computeExtraBottomMargin(
            int containerBottomInWindow,
            int decorBottomInWindow,
            int systemBottomInset,
            int imeBottomInset,
            int currentAppliedExtraMargin) {
        if (imeBottomInset <= 0 || systemBottomInset <= 0) {
            return 0;
        }
        int unshiftedContainerBottom = containerBottomInWindow + Math.max(0, currentAppliedExtraMargin);
        int targetContainerBottom = decorBottomInWindow - systemBottomInset;
        return Math.max(0, Math.min(systemBottomInset, unshiftedContainerBottom - targetContainerBottom));
    }

    void update() {
        if (!decor.isAttachedToWindow()) {
            reset();
            return;
        }
        int imeBottom = readImeBottomInset();
        if (imeBottom <= 0) {
            resetImeMargins();
            trimDuplicateSheetBottomInset();
            return;
        }
        resetSheetInsets();
        if (containerId == 0) {
            resetImeMargins();
            return;
        }
        View container = containerRef.get();
        if (container == null || !container.isAttachedToWindow()) {
            container = decor.findViewById(containerId);
            containerRef = new WeakReference<>(container);
        }
        if (container == null || !container.isAttachedToWindow() || container.getVisibility() != View.VISIBLE) {
            resetImeMargins();
            return;
        }
        int systemBottom = readSystemBottomInset();
        if (systemBottom <= 0) {
            reset();
            return;
        }
        ViewGroup.LayoutParams lp = container.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }

        decor.getLocationInWindow(decorLoc);
        container.getLocationInWindow(containerLoc);
        int decorBottom = decorLoc[1] + decor.getHeight();
        int containerBottom = containerLoc[1] + container.getHeight();

        ContainerMarginState state = adjustedContainers.get(container);
        int currentExtra = state != null ? state.appliedExtraMargin : 0;
        int extraMargin = computeExtraBottomMargin(
                containerBottom, decorBottom, systemBottom, imeBottom, currentExtra);

        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
        if (extraMargin <= 0) {
            restoreContainer(container, mlp);
            return;
        }

        if (state == null) {
            state = new ContainerMarginState(mlp.bottomMargin, 0);
            adjustedContainers.put(container, state);
        } else if (mlp.bottomMargin != state.originalBottomMargin + state.appliedExtraMargin) {
            // Instagram updated the base margin externally; preserve the new base margin.
            state = new ContainerMarginState(mlp.bottomMargin, 0);
            adjustedContainers.put(container, state);
        }

        int desiredMargin = state.originalBottomMargin + extraMargin;
        state.appliedExtraMargin = extraMargin;
        if (mlp.bottomMargin != desiredMargin) {
            mlp.bottomMargin = desiredMargin;
            container.setLayoutParams(mlp);
        }
    }

    private void trimDuplicateSheetBottomInset() {
        if (contentContainerId == 0) {
            resetSheetInsets();
            return;
        }
        int systemBottom = readSystemBottomInset();
        if (systemBottom <= 0) {
            resetSheetInsets();
            return;
        }
        View content = contentRef.get();
        if (content == null || !content.isAttachedToWindow() || !content.isShown()) {
            content = decor.findViewById(contentContainerId);
            contentRef = new WeakReference<>(content);
        }
        if (content == null || !content.isAttachedToWindow() || !content.isShown()
                || !(content.getParent() instanceof View)) {
            resetSheetInsets();
            return;
        }
        View parent = (View) content.getParent();
        // BottomSheetFragment slides `parent` down via translationY, pushing its window bottom
        // off-screen; measure the stationary sheet area container instead (matching SheetInsetFill).
        View area = parent.getParent() instanceof View ? (View) parent.getParent() : parent;
        decor.getLocationInWindow(decorLoc);
        area.getLocationInWindow(containerLoc);
        int decorBottom = decorLoc[1] + decor.getHeight();
        int parentBottom = containerLoc[1] - Math.round(area.getTranslationY()) + area.getHeight();

        // Check parent paddingBottom first (common on BottomSheetFragment's inner container).
        PaddingState padState = adjustedSheetPadding.get(parent);
        int basePad = (padState != null && parent.getPaddingBottom() == padState.appliedBottomPadding)
                ? padState.originalBottomPadding
                : parent.getPaddingBottom();
        int trimmedPad = computeTrimmedBottomInset(parentBottom, decorBottom, systemBottom, basePad);
        if (trimmedPad != basePad) {
            if (padState == null || parent.getPaddingBottom() != padState.appliedBottomPadding) {
                padState = new PaddingState(basePad, trimmedPad);
                adjustedSheetPadding.put(parent, padState);
            } else {
                padState.appliedBottomPadding = trimmedPad;
            }
            if (parent.getPaddingBottom() != trimmedPad) {
                parent.setPadding(
                        parent.getPaddingLeft(),
                        parent.getPaddingTop(),
                        parent.getPaddingRight(),
                        trimmedPad);
            }
            return;
        }

        // Otherwise check content's own bottomMargin.
        ViewGroup.LayoutParams lp = content.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
        ContainerMarginState marginState = adjustedSheetMargins.get(content);
        int currentApplied = marginState != null ? marginState.originalBottomMargin + marginState.appliedExtraMargin : Integer.MIN_VALUE;
        int baseMargin = (marginState != null && mlp.bottomMargin == currentApplied)
                ? marginState.originalBottomMargin
                : mlp.bottomMargin;
        int trimmedMargin = computeTrimmedBottomInset(parentBottom, decorBottom, systemBottom, baseMargin);
        if (trimmedMargin != baseMargin) {
            int delta = trimmedMargin - baseMargin;
            if (marginState == null || mlp.bottomMargin != currentApplied) {
                marginState = new ContainerMarginState(baseMargin, delta);
                adjustedSheetMargins.put(content, marginState);
            } else {
                marginState.appliedExtraMargin = delta;
            }
            if (mlp.bottomMargin != trimmedMargin) {
                mlp.bottomMargin = trimmedMargin;
                content.setLayoutParams(mlp);
            }
        }
    }

    void reset() {
        resetImeMargins();
        resetSheetInsets();
    }

    private void resetImeMargins() {
        if (adjustedContainers.isEmpty()) return;
        List<View> views = new ArrayList<>(adjustedContainers.keySet());
        for (int i = 0; i < views.size(); i++) {
            View container = views.get(i);
            if (container == null) {
                adjustedContainers.remove(null);
                continue;
            }
            ViewGroup.LayoutParams lp = container.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                restoreContainer(container, (ViewGroup.MarginLayoutParams) lp);
            } else {
                adjustedContainers.remove(container);
            }
        }
    }

    private void resetSheetInsets() {
        if (!adjustedSheetPadding.isEmpty()) {
            List<View> views = new ArrayList<>(adjustedSheetPadding.keySet());
            for (int i = 0; i < views.size(); i++) {
                View view = views.get(i);
                PaddingState state = adjustedSheetPadding.remove(view);
                if (view != null && state != null && view.getPaddingBottom() == state.appliedBottomPadding) {
                    view.setPadding(
                            view.getPaddingLeft(),
                            view.getPaddingTop(),
                            view.getPaddingRight(),
                            state.originalBottomPadding);
                }
            }
        }
        if (!adjustedSheetMargins.isEmpty()) {
            List<View> views = new ArrayList<>(adjustedSheetMargins.keySet());
            for (int i = 0; i < views.size(); i++) {
                View view = views.get(i);
                if (view == null) {
                    adjustedSheetMargins.remove(null);
                    continue;
                }
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    restoreMargin(adjustedSheetMargins, view, (ViewGroup.MarginLayoutParams) lp);
                } else {
                    adjustedSheetMargins.remove(view);
                }
            }
        }
    }

    private void restoreContainer(@NonNull View container, @NonNull ViewGroup.MarginLayoutParams mlp) {
        restoreMargin(adjustedContainers, container, mlp);
    }

    private static void restoreMargin(
            @NonNull Map<View, ContainerMarginState> map,
            @NonNull View view,
            @NonNull ViewGroup.MarginLayoutParams mlp) {
        ContainerMarginState state = map.remove(view);
        if (state == null || state.appliedExtraMargin == 0) return;
        if (mlp.bottomMargin == state.originalBottomMargin + state.appliedExtraMargin) {
            mlp.bottomMargin = state.originalBottomMargin;
            view.setLayoutParams(mlp);
        }
    }

    private int readImeBottomInset() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            return Math.max(0, insets.getInsets(WindowInsets.Type.ime()).bottom);
        }
        decor.getWindowVisibleDisplayFrame(visibleFrame);
        int diff = decor.getHeight() - visibleFrame.bottom;
        float density = decor.getResources().getDisplayMetrics().density;
        return diff > Math.round(FALLBACK_MIN_IME_DP * density) ? diff : 0;
    }

    private int readSystemBottomInset() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            Insets sys = insets.getInsets(
                    WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout());
            return Math.max(0, sys.bottom);
        }
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets == null) return 0;
        return Math.max(0, insets.getSystemWindowInsetBottom());
    }
}
