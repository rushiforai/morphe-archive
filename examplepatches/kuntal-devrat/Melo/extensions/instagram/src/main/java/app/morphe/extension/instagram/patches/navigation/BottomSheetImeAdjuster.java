/*
 * Copyright (C) 2026 Melo contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.navigation;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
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
 * ({@code bottom_sheet_container}) missing system navigation bar or IME clearance:
 * <ul>
 *     <li>While the IME is open, {@code KeyboardHeightChangeDetector} subtracts
 *     {@code navigationBars().bottom} before passing keyboard height to BottomSheet (leaving compact
 *     cards one navbar height too low behind the keyboard), and certain comment sheet entrypoints
 *     (e.g. {@code OpenCommentThreadV2} from Activity) drop the IME inset altogether.</li>
 *     <li>While the IME is closed with edge-to-edge Liquid Glass active, the main container extends
 *     down behind the floating pill bar, pulling comment composers into the gesture-bar zone.</li>
 * </ul>
 */
final class BottomSheetImeAdjuster {
    private static final int FALLBACK_MIN_IME_DP = 100;
    /** Wait briefly while the IME animates so sheets that already lift themselves aren't double-padded. */
    private static final long IME_STUCK_GRACE_MS = 180L;
    /** Wait briefly after translationY stops changing so resting slid-down sheets still get clearance. */
    private static final long MOTION_SETTLE_MS = 120L;

    private final View decor;
    private final int containerId;
    private final int contentContainerId;
    private final int commentComposerId;
    private final int[] decorLoc = new int[2];
    private final int[] containerLoc = new int[2];
    private final int[] composerLoc = new int[2];
    private final Rect visibleFrame = new Rect();
    private final Map<View, ContainerMarginState> adjustedContainers = new WeakHashMap<>();
    private final Map<View, PaddingState> adjustedSheetPadding = new WeakHashMap<>();
    private final Map<View, PaddingState> adjustedComposerPadding = new WeakHashMap<>();
    private final Map<View, ContainerMarginState> adjustedSheetMargins = new WeakHashMap<>();
    private WeakReference<View> containerRef = new WeakReference<>(null);
    private WeakReference<View> contentRef = new WeakReference<>(null);
    private WeakReference<View> composerRef = new WeakReference<>(null);
    private WeakReference<View> motionParentRef = new WeakReference<>(null);
    private final Runnable pendingRecheck = this::runPendingRecheck;
    private boolean recheckScheduled;
    private int lastImeBottom;
    private int lastObservedOverlap;
    private long overlapSinceMs;
    private float lastParentTranslationY = Float.NaN;
    private float lastContentTranslationY = Float.NaN;
    private long lastMotionMs;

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
        this.commentComposerId = ResourceUtils.getIdentifier(ResourceType.ID, "comment_composer_parent_updated");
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

    /**
     * Pure padding helper: computes the exact bottom padding needed on
     * {@code bottom_sheet_content_container} so a comment composer clears a bottom obstruction
     * (either the navigation/gesture bar when closed, or the IME when open). Stays invariant
     * across consecutive passes by un-applying {@code currentAppliedExtraPadding} before measuring.
     */
    static int computeNeededBottomClearance(
            int composerBottomInWindow,
            int decorBottomInWindow,
            int obstructionBottomInset,
            int currentAppliedExtraPadding) {
        if (obstructionBottomInset <= 0) {
            return 0;
        }
        int unshiftedComposerBottom = composerBottomInWindow + Math.max(0, currentAppliedExtraPadding);
        int targetBottom = decorBottomInWindow - obstructionBottomInset;
        return Math.max(0, unshiftedComposerBottom - targetBottom);
    }

    /**
     * Pure helper: returns true once a non-zero IME overlap has persisted without shrinking for
     * {@code graceMs}, preventing double-lifting while Instagram's own animation runs.
     */
    static boolean isImeOverlapStuck(
            int overlapPx,
            int imeBottomPx,
            int previousOverlapPx,
            int previousImeBottomPx,
            long elapsedMs,
            long graceMs) {
        if (overlapPx <= 0 || imeBottomPx <= 0) {
            return false;
        }
        if (imeBottomPx != previousImeBottomPx || overlapPx < previousOverlapPx - 2) {
            return false;
        }
        return elapsedMs >= graceMs;
    }

    /**
     * Pure helper: detects active drag/slide motion from changing translation values so a
     * stationary compact sheet with a non-zero resting translationY still receives clearance.
     */
    static boolean isSheetMotionActive(
            float parentTranslationY,
            float contentTranslationY,
            float previousParentTranslationY,
            float previousContentTranslationY,
            long elapsedSinceMotionMs,
            long settleMs) {
        if (Float.isNaN(previousParentTranslationY) || Float.isNaN(previousContentTranslationY)) {
            return false;
        }
        if (Math.abs(parentTranslationY - previousParentTranslationY) > 0.5f
                || Math.abs(contentTranslationY - previousContentTranslationY) > 0.5f) {
            return true;
        }
        return elapsedSinceMotionMs >= 0L && elapsedSinceMotionMs < settleMs;
    }

    private void runPendingRecheck() {
        recheckScheduled = false;
        if (!decor.isAttachedToWindow()) {
            reset();
            return;
        }
        update();
    }

    private void scheduleRecheck(long delayMs) {
        if (recheckScheduled || !decor.isAttachedToWindow()) return;
        recheckScheduled = true;
        decor.postDelayed(pendingRecheck, Math.max(1L, delayMs));
    }

    private void cancelRecheck() {
        if (!recheckScheduled) return;
        recheckScheduled = false;
        decor.removeCallbacks(pendingRecheck);
    }

    void update() {
        if (!decor.isAttachedToWindow()) {
            reset();
            return;
        }
        int imeBottom = readImeBottomInset();
        int systemBottom = readSystemBottomInset();
        if (imeBottom <= 0) {
            resetImeTracking();
            resetImeMargins();
            if (!applyClosedComposerClearance(systemBottom)) {
                trimDuplicateSheetBottomInset(systemBottom);
            } else {
                resetSheetInsets();
            }
            return;
        }
        resetSheetInsets();
        applyImeContainerMargin(imeBottom, systemBottom);
        applyOpenComposerImeClearance(imeBottom);
    }

    private void applyImeContainerMargin(int imeBottom, int systemBottom) {
        if (containerId == 0 || systemBottom <= 0) {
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

    /**
     * When the keyboard is closed and edge-to-edge glass stretches the sheet down behind the
     * floating pill bar, pads {@code bottom_sheet_content_container} so the comment composer
     * clears the system navigation/gesture bar while keeping the sheet background edge-to-edge.
     *
     * @return true when a comment composer is visible and owns bottom clearance for this frame.
     */
    private boolean applyClosedComposerClearance(int systemBottom) {
        if (systemBottom <= 0) {
            resetComposerPadding();
            return false;
        }
        View content = findActiveContent();
        View composer = content != null ? findActiveComposer(content) : null;
        if (content == null || composer == null || isSheetDragging(content)) {
            resetComposerPadding();
            return false;
        }
        decor.getLocationInWindow(decorLoc);
        composer.getLocationInWindow(composerLoc);
        int decorBottom = decorLoc[1] + decor.getHeight();
        int composerBottom = composerLoc[1] + composer.getHeight();
        int applied = currentAppliedComposerPadding(content);
        int needed = computeNeededBottomClearance(composerBottom, decorBottom, systemBottom, applied);
        if (needed <= 0) {
            resetComposerPadding();
            return true;
        }
        setComposerPadding(content, needed);
        return true;
    }

    /**
     * Fallback for comment sheet entrypoints (e.g. {@code OpenCommentThreadV2} from Activity)
     * where {@code KeyboardHeightChangeDetector} sees the IME but {@code BottomSheetFragment}
     * never lifts {@code bottom_sheet_content_container} above the keyboard.
     */
    private void applyOpenComposerImeClearance(int imeBottom) {
        View content = findActiveContent();
        View composer = content != null ? findActiveComposer(content) : null;
        if (content == null || composer == null || content.findFocus() == null) {
            resetImeTracking();
            resetComposerPadding();
            return;
        }
        if (isSheetDragging(content)) {
            // Preserve the motion-settle recheck scheduled by isSheetDragging().
            clearImeOverlapHistory();
            resetComposerPadding();
            return;
        }
        decor.getLocationInWindow(decorLoc);
        composer.getLocationInWindow(composerLoc);
        int decorBottom = decorLoc[1] + decor.getHeight();
        int composerBottom = composerLoc[1] + composer.getHeight();
        int applied = currentAppliedComposerPadding(content);
        int needed = computeNeededBottomClearance(composerBottom, decorBottom, imeBottom, applied);
        if (needed <= 0) {
            resetImeTracking();
            resetComposerPadding();
            return;
        }

        // If we are already lifting this sheet, update immediately so rotation / Gboard toolbar
        // height changes track tightly without dropping back behind the keyboard.
        if (applied > 0) {
            lastImeBottom = imeBottom;
            lastObservedOverlap = needed;
            setComposerPadding(content, needed);
            return;
        }

        long now = SystemClock.uptimeMillis();
        if (imeBottom != lastImeBottom || needed < lastObservedOverlap - 2 || overlapSinceMs == 0L) {
            int prevOverlap = lastObservedOverlap;
            int prevIme = lastImeBottom;
            lastImeBottom = imeBottom;
            lastObservedOverlap = needed;
            overlapSinceMs = now;
            if (!isImeOverlapStuck(needed, imeBottom, prevOverlap, prevIme, 0L, IME_STUCK_GRACE_MS)) {
                scheduleRecheck(IME_STUCK_GRACE_MS);
                return;
            }
        }
        long elapsed = now - overlapSinceMs;
        if (isImeOverlapStuck(needed, imeBottom, lastObservedOverlap, lastImeBottom,
                elapsed, IME_STUCK_GRACE_MS)) {
            cancelRecheck();
            setComposerPadding(content, needed);
        } else {
            scheduleRecheck(IME_STUCK_GRACE_MS - elapsed);
        }
    }

    private void clearImeOverlapHistory() {
        lastImeBottom = 0;
        lastObservedOverlap = 0;
        overlapSinceMs = 0L;
    }

    private void resetImeTracking() {
        cancelRecheck();
        clearImeOverlapHistory();
    }

    private int currentAppliedComposerPadding(@NonNull View content) {
        PaddingState state = adjustedComposerPadding.get(content);
        if (state == null) return 0;
        if (content.getPaddingBottom() != state.appliedBottomPadding) {
            adjustedComposerPadding.remove(content);
            return 0;
        }
        return state.appliedBottomPadding - state.originalBottomPadding;
    }

    private void setComposerPadding(@NonNull View content, int extraPadding) {
        PaddingState state = adjustedComposerPadding.get(content);
        if (state == null || content.getPaddingBottom() != state.appliedBottomPadding) {
            state = new PaddingState(content.getPaddingBottom(), content.getPaddingBottom());
            adjustedComposerPadding.put(content, state);
        }
        int desired = state.originalBottomPadding + extraPadding;
        state.appliedBottomPadding = desired;
        if (content.getPaddingBottom() != desired) {
            content.setPadding(
                    content.getPaddingLeft(),
                    content.getPaddingTop(),
                    content.getPaddingRight(),
                    desired);
        }
    }

    private void resetComposerPadding() {
        restorePaddingMap(adjustedComposerPadding);
    }

    private boolean isSheetDragging(@NonNull View content) {
        if (!(content.getParent() instanceof View)) return false;
        View parent = (View) content.getParent();
        float parentY = parent.getTranslationY();
        float contentY = content.getTranslationY();
        long now = SystemClock.uptimeMillis();
        if (motionParentRef.get() != parent) {
            motionParentRef = new WeakReference<>(parent);
            lastParentTranslationY = parentY;
            lastContentTranslationY = contentY;
            lastMotionMs = 0L;
            return false;
        }
        boolean moved = Math.abs(parentY - lastParentTranslationY) > 0.5f
                || Math.abs(contentY - lastContentTranslationY) > 0.5f;
        long elapsed = lastMotionMs == 0L ? MOTION_SETTLE_MS : now - lastMotionMs;
        boolean active = isSheetMotionActive(
                parentY, contentY, lastParentTranslationY, lastContentTranslationY, elapsed, MOTION_SETTLE_MS);
        if (moved) {
            lastParentTranslationY = parentY;
            lastContentTranslationY = contentY;
            lastMotionMs = now;
            scheduleRecheck(MOTION_SETTLE_MS);
        } else if (active) {
            scheduleRecheck(MOTION_SETTLE_MS - elapsed);
        }
        return active;
    }

    @Nullable
    private View findActiveContent() {
        if (contentContainerId == 0) return null;
        View content = contentRef.get();
        if (content != null && content.isAttachedToWindow() && content.isShown()
                && content.getParent() instanceof View) {
            return content;
        }
        content = decor.findViewById(contentContainerId);
        contentRef = new WeakReference<>(content);
        return content != null && content.isAttachedToWindow() && content.isShown()
                && content.getParent() instanceof View ? content : null;
    }

    @Nullable
    private View findActiveComposer(@NonNull View content) {
        if (commentComposerId == 0) return null;
        View composer = composerRef.get();
        if (composer != null && composer.isAttachedToWindow() && composer.isShown()
                && composer.getHeight() > 0 && isDescendantOf(composer, content)) {
            return composer;
        }
        composer = content.findViewById(commentComposerId);
        composerRef = new WeakReference<>(composer);
        return composer != null && composer.isAttachedToWindow() && composer.isShown()
                && composer.getHeight() > 0 ? composer : null;
    }

    private static boolean isDescendantOf(@NonNull View view, @NonNull View ancestor) {
        Object parent = view.getParent();
        while (parent instanceof View) {
            if (parent == ancestor) return true;
            parent = ((View) parent).getParent();
        }
        return false;
    }

    private void trimDuplicateSheetBottomInset(int systemBottom) {
        if (contentContainerId == 0 || systemBottom <= 0) {
            resetSheetInsets();
            return;
        }
        View content = findActiveContent();
        if (content == null) {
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
        resetImeTracking();
        motionParentRef = new WeakReference<>(null);
        lastParentTranslationY = Float.NaN;
        lastContentTranslationY = Float.NaN;
        lastMotionMs = 0L;
        resetImeMargins();
        resetSheetInsets();
        resetComposerPadding();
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
        restorePaddingMap(adjustedSheetPadding);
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

    private static void restorePaddingMap(@NonNull Map<View, PaddingState> map) {
        if (map.isEmpty()) return;
        List<View> views = new ArrayList<>(map.keySet());
        for (int i = 0; i < views.size(); i++) {
            View view = views.get(i);
            PaddingState state = map.remove(view);
            if (view != null && state != null && view.getPaddingBottom() == state.appliedBottomPadding) {
                view.setPadding(
                        view.getPaddingLeft(),
                        view.getPaddingTop(),
                        view.getPaddingRight(),
                        state.originalBottomPadding);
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
