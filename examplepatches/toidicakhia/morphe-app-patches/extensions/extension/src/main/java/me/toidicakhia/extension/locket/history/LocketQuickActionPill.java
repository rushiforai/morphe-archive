/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import static me.toidicakhia.extension.locket.ui.LocketUiKit.toast;
import static me.toidicakhia.extension.locket.ui.LocketUiKit.dp;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketCompactPreviewScale;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.privacy.LocketGhostMode;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;

/**
 * Native 120fps Jetpack Compose Quick-Action Pills and Filter Empty State rendered directly inside
 * Locket's Viewfinder ({@code Lhk2.a}) and History Viewer ({@code Lao7.a}) Compose trees via
 * {@link LocketComposeBridge} — zero polling timers and zero Android View overlays.
 *
 * <ul>
 *   <li><b>Viewfinder mode</b> (top-center of clipped camera preview; hidden on cover screens,
 *       review, &amp; recording): <b>Bookmark</b> (tap toggles Bookmarks mode / long-press opens
 *       Vault) and <b>Search</b> (tap opens filter sheet / long-press clears active search).</li>
 *   <li><b>History mode</b> (top-center dead-centered between {@code "All Friends v"} header and
 *       moment card; hidden on cover screens): <b>Bookmark</b>, <b>Search</b>, <b>Add to VIP</b>
 *       (friends' moments), and <b>Ghost Mark-as-Viewed</b> eye (friends' moments when Ghost
 *       Lockets icon is enabled), <b>Export animation</b> (received videos), and
 *       <b>EXIF &amp; Metadata</b> (the current moment).</li>
 *   <li><b>Unified active pods</b>: when Bookmarks mode or Search mode is active, the active
 *       button renders an animated circular warm-amber pod identical across Viewfinder and History
 *       with zero outer capsule border highlight and zero stacked sub-pill clutter.</li>
 *   <li><b>Filter empty state</b> ({@link #composeHistoryEmptyState}): native Compose empty view
 *       shown inside {@code Lao7.a} when an active Bookmarks or Search filter matches zero
 *       moments.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketQuickActionPill {

    public static final int MASK_BOOKMARK = 1;
    public static final int MASK_SEARCH = 1 << 1;
    public static final int MASK_VIP = 1 << 2;
    public static final int MASK_GHOST_VIEW = 1 << 3;

    public static final int ICON_BOOKMARK = 0;
    public static final int ICON_SEARCH = 1;
    public static final int ICON_VIP = 2;
    public static final int ICON_GHOST_VIEW = 3;
    private static final int ICON_EXPORT_ANIMATION = 4;
    private static final int ICON_METADATA = 5;
    private static final int ICON_SHUFFLE = 6;

    private static final String TAG = "LocketQuickActionPill";

    // Unique Compose slot-table replace group keys (never collide across siblings).
    private static final int GROUP_VIEWFINDER_ROOT = 0x51A0C101;
    private static final int GROUP_VIEWFINDER_CAPSULE = 0x51A0C110;
    private static final int GROUP_VIEWFINDER_BOOKMARK = 0x51A0C111;
    private static final int GROUP_VIEWFINDER_SEARCH = 0x51A0C112;

    private static final int GROUP_HISTORY_ROOT = 0x51A0C102;
    private static final int GROUP_HISTORY_CAPSULE = 0x51A0C120;
    private static final int GROUP_HISTORY_BOOKMARK = 0x51A0C121;
    private static final int GROUP_HISTORY_SEARCH = 0x51A0C122;
    private static final int GROUP_HISTORY_VIP = 0x51A0C123;
    private static final int GROUP_HISTORY_GHOST_VIEW = 0x51A0C124;
    private static final int GROUP_HISTORY_EXPORT_ANIMATION = 0x51A0C125;
    private static final int GROUP_HISTORY_METADATA = 0x51A0C126;
    private static final int GROUP_HISTORY_SHUFFLE = 0x51A0C127;

    // Viewfinder capsule matches stock Flash & Zoom CameraOverlayButton (0x33000000, 34dp, 24dp top).
    private static final int COLOR_VIEWFINDER_BG = 0x33000000;
    // History capsule matches soft translucent chrome below "All Friends v".
    private static final int COLOR_HISTORY_BG = 0x18FFFFFF;
    private static final int COLOR_HISTORY_STROKE = 0x12FFFFFF;
    // Crisp 95% white idle ink matching stock Locket chrome on both Camera and History.
    private static final int COLOR_IDLE_INK = 0xF2FFFFFF;
    private static final int COLOR_GHOST_VIEWED = 0x66FFFFFF;
    private static final int COLOR_GOLD = 0xFFFFB800;
    // Unified per-button warm-amber active pod tokens.
    private static final int COLOR_POD_FILL = 0x38FFB800;
    private static final int COLOR_POD_STROKE = 0x73FFB800;
    private static final int COLOR_SEARCH_LENS_FILL = 0x33FFB800;

    private static final int POD_ANIM_DURATION_MS = 180;
    private static final float POD_SCALE_MIN = 0.78f;
    private static final float POD_DIAMETER_VIEWFINDER_DP = 26f;
    private static final float POD_DIAMETER_HISTORY_DP = 28f;
    private static final float POD_STROKE_DP = 1f;
    private static final float ICON_STROKE_VIEWFINDER_DP = 1.65f;
    private static final float ICON_STROKE_HISTORY_DP = 1.8f;
    private static final float SEARCH_ACTIVE_STROKE_VIEWFINDER_DP = 1.85f;
    private static final float SEARCH_ACTIVE_STROKE_HISTORY_DP = 2.0f;

    private static final float ASPECT_COMPACT_THRESHOLD = 1.8f;
    private static final float HEADER_COMPACT_DP = 45f;
    private static final float HEADER_REGULAR_DP = 72f;
    private static final float HEADER_VISUAL_BOTTOM_COMPACT_DP = 41f;
    private static final float HEADER_VISUAL_BOTTOM_REGULAR_DP = 58f;
    private static final float HISTORY_BOTTOM_RESERVE_DP = 158f;
    private static final float HISTORY_COMPACT_CARD_INSET_DP = 40f;
    private static final float HISTORY_BYLINE_BASE_DP = 24f;
    private static final float HISTORY_BAND_TOP_PAD_DP = 4f;

    private static final float VIEWFINDER_TOP_INSET_DP = 24f;
    private static final float VIEWFINDER_PILL_HEIGHT_DP = 34f;
    private static final float VIEWFINDER_RADIUS_DP = 17f;
    private static final float VIEWFINDER_PAD_H_DP = 10f;
    private static final float VIEWFINDER_PAD_V_DP = 4f;
    private static final float VIEWFINDER_ICON_DP = 26f;
    private static final float VIEWFINDER_GAP_DP = 10f;

    private static final float HISTORY_RADIUS_DP = 20f;
    private static final float HISTORY_PAD_H_DP = 18f;
    private static final float HISTORY_PAD_V_DP = 8f;
    private static final float HISTORY_GAP_DP = 22f;
    private static final float HISTORY_BOOKMARK_ICON_DP = 19f;
    private static final float HISTORY_TOUCH_SLOP_DP = 6f;
    private static final float HISTORY_PILL_HEIGHT_DP = HISTORY_BOOKMARK_ICON_DP + 2f * HISTORY_PAD_V_DP; // 35dp
    private static final float HISTORY_BUTTON_TOUCH_DP = HISTORY_BOOKMARK_ICON_DP + 2f * HISTORY_TOUCH_SLOP_DP; // 31dp

    private static final Runnable BRIDGE_LISTENER = LocketComposeBridge::notifyHistoryChanged;

    // Cached reflection handles for Lhm2 (CaptureUi) and Lao7 (History viewer lambda).
    private static final ConcurrentHashMap<Class<?>, CaptureUiAccessor> CAPTURE_UI_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Ao7Accessor> AO7_CACHE = new ConcurrentHashMap<>();

    // UI-thread scratch draw primitives (zero per-frame allocs at 120fps).
    private static final ThreadLocal<DrawScratch> DRAW_SCRATCH = ThreadLocal.withInitial(DrawScratch::new);

    // Optional pure-JVM test spy to verify click/long-click action gating without an Android Activity.
    private static volatile Consumer<String> actionSpyForTest;

    private LocketQuickActionPill() {}

    static void setActionSpyForTest(Consumer<String> spy) {
        actionSpyForTest = spy;
    }

    private static boolean interceptActionForTest(String actionName) {
        Consumer<String> spy = actionSpyForTest;
        if (spy != null) {
            spy.accept(actionName);
            return true;
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Pure-JVM deterministic visibility & geometry helpers
    // -------------------------------------------------------------------------

    /**
     * Pure-JVM deterministic bitmask computing which buttons appear in the Quick-Action Pill.
     */
    public static int computeVisibleButtons(boolean isHistory, boolean bookmarkApplied, boolean bookmarkToggle,
            boolean searchToggle, boolean vipApplied, boolean vipToggle, boolean isOwnMoment) {
        return computeVisibleButtons(isHistory, bookmarkApplied, bookmarkToggle, searchToggle, vipApplied, vipToggle,
                isOwnMoment, false);
    }

    /**
     * Pure-JVM deterministic bitmask computing which buttons appear in the Quick-Action Pill,
     * including the reserved {@link #MASK_GHOST_VIEW} slot on friends' History moments.
     */
    public static int computeVisibleButtons(boolean isHistory, boolean bookmarkApplied, boolean bookmarkToggle,
            boolean searchToggle, boolean vipApplied, boolean vipToggle, boolean isOwnMoment, boolean showGhostView) {
        int mask = 0;
        if (bookmarkApplied && bookmarkToggle) {
            mask |= MASK_BOOKMARK;
        }
        if (bookmarkApplied && searchToggle) {
            mask |= MASK_SEARCH;
        }
        if (isHistory && vipApplied && vipToggle && !isOwnMoment) {
            mask |= MASK_VIP;
        }
        if (isHistory && showGhostView && !isOwnMoment) {
            mask |= MASK_GHOST_VIEW;
        }
        return mask;
    }

    /**
     * Pure-JVM helper computing the capsule width in dp for {@code visibleCount} buttons.
     */
    public static float computeCapsuleWidthDp(boolean isHistory, int visibleCount) {
        if (visibleCount <= 0) {
            return 0f;
        }
        if (isHistory) {
            return 2f * HISTORY_PAD_H_DP
                    + visibleCount * HISTORY_BOOKMARK_ICON_DP
                    + (visibleCount - 1) * HISTORY_GAP_DP;
        }
        return 2f * VIEWFINDER_PAD_H_DP + visibleCount * VIEWFINDER_ICON_DP + (visibleCount - 1) * VIEWFINDER_GAP_DP;
    }

    /**
     * Pure-JVM helper computing the interactive touch target width/height in dp per button.
     */
    public static float computeButtonTouchSizeDp(boolean isHistory) {
        return isHistory ? HISTORY_BUTTON_TOUCH_DP : VIEWFINDER_ICON_DP;
    }

    /**
     * Pure-JVM helper computing each visible button's horizontal center offset relative to the
     * capsule's horizontal center (in dp, negative = left, positive = right).
     */
    public static float[] computeButtonCenterOffsetsDp(boolean isHistory, int visibleCount) {
        if (visibleCount <= 0) {
            return new float[0];
        }
        float step = isHistory ? (HISTORY_BOOKMARK_ICON_DP + HISTORY_GAP_DP) : (VIEWFINDER_ICON_DP + VIEWFINDER_GAP_DP);
        float mid = (visibleCount - 1) * 0.5f;
        float[] offsets = new float[visibleCount];
        for (int i = 0; i < visibleCount; i++) {
            offsets[i] = (i - mid) * step;
        }
        return offsets;
    }

    /**
     * In a Compose {@code Box(Alignment.TopCenter)}, applying
     * {@code Modifier.padding(start = S, end = E).size(w, h)} shifts the inner child's horizontal
     * center by {@code (S - E) / 2}. Setting {@code S = max(0, 2 * dx)} and
     * {@code E = max(0, -2 * dx)} shifts the child's center by exactly {@code dx} dp.
     */
    public static float computeTopCenterStartPaddingDp(float dxFromCenterDp) {
        return dxFromCenterDp > 0f ? dxFromCenterDp * 2f : 0f;
    }

    /**
     * Companion end padding for {@link #computeTopCenterStartPaddingDp(float)}.
     */
    public static float computeTopCenterEndPaddingDp(float dxFromCenterDp) {
        return dxFromCenterDp < 0f ? -dxFromCenterDp * 2f : 0f;
    }

    /**
     * Pure-JVM helper determining whether a pill button renders the animated warm-amber active pod.
     * Pods appear strictly for active filter modes ({@link #ICON_BOOKMARK} when Bookmarks mode is
     * active; {@link #ICON_SEARCH} when Search mode is active) and never for VIP or Ghost Eye.
     */
    public static boolean shouldShowActivePod(int iconKind, boolean bmMode, boolean searchActive) {
        if (iconKind == ICON_BOOKMARK) {
            return bmMode;
        }
        if (iconKind == ICON_SEARCH) {
            return searchActive;
        }
        return false;
    }

    /**
     * Pure-JVM helper determining whether the Bookmark icon draws filled gold.
     * Filled when Bookmarks filter mode is active OR when the displayed History moment is bookmarked.
     */
    public static boolean shouldFillBookmarkIcon(boolean bmMode, boolean momentBookmarked) {
        return bmMode || momentBookmarked;
    }

    /**
     * Pure-JVM helper computing the animated pod scale factor ({@code 0.78 -> 1.0}).
     */
    public static float computePodScale(float progress) {
        return POD_SCALE_MIN + (1f - POD_SCALE_MIN) * clamp01(progress);
    }

    /**
     * Pure-JVM helper returning the active pod diameter in dp ({@code 26dp} Viewfinder / {@code 28dp} History).
     */
    public static float computePodDiameterDp(boolean isHistory) {
        return isHistory ? POD_DIAMETER_HISTORY_DP : POD_DIAMETER_VIEWFINDER_DP;
    }

    /**
     * Pure-JVM helper interpolating the Search magnifying glass stroke width from idle to active boldened weight.
     */
    public static float computeSearchStrokeWidthDp(boolean isHistory, float activeProgress) {
        float idle = isHistory ? ICON_STROKE_HISTORY_DP : ICON_STROKE_VIEWFINDER_DP;
        float active = isHistory ? SEARCH_ACTIVE_STROKE_HISTORY_DP : SEARCH_ACTIVE_STROKE_VIEWFINDER_DP;
        return idle + (active - idle) * clamp01(activeProgress);
    }

    /**
     * Pure-JVM helper scaling an ARGB color's alpha channel by {@code t} clamped to {@code [0, 1]}
     * while preserving its RGB channels verbatim.
     */
    public static int interpolateColorAlpha(int argb, float t) {
        float clamped = clamp01(t);
        int baseAlpha = (argb >>> 24) & 0xFF;
        int scaledAlpha = Math.max(0, Math.min(255, Math.round(baseAlpha * clamped)));
        return (scaledAlpha << 24) | (argb & 0x00FFFFFF);
    }

    private static float clamp01(float value) {
        if (Float.isNaN(value) || value <= 0f) {
            return 0f;
        }
        return Math.min(1f, value);
    }

    /**
     * Pure-JVM layout helper computing the History (Moments) pill top margin in pixels so the
     * capsule sits cleanly below the {@code "All Friends v"} header ({@code Lza8.m}/{@code Lmg9.a})
     * and vertically centered above the square moment card ({@code Lao7.a}/{@code Lvk7.c}).
     */
    public static int computeHistoryPillTopPx(int statusBarPx, int navBarPx, int screenW, int screenH,
            int pillH, float density) {
        float safeD = density > 0f ? density : 1f;
        int safeStatus = Math.max(0, statusBarPx);
        int safeNav = Math.max(0, navBarPx);
        int safeW = Math.max(1, screenW);
        int safeH = Math.max(1, screenH);
        int safePillH = Math.max(0, pillH);

        boolean compactAspect = ((float) safeH / (float) safeW) < ASPECT_COMPACT_THRESHOLD;
        int headerContainerH = compactAspect ? dp(safeD, HEADER_COMPACT_DP) : dp(safeD, HEADER_REGULAR_DP);
        int headerContainerBottom = safeStatus + headerContainerH;

        int bottomReservePx = safeNav + dp(safeD, HISTORY_BOTTOM_RESERVE_DP);
        int availableH = Math.max(0, safeH - headerContainerBottom - bottomReservePx);
        int cardSide = compactAspect ? Math.max(0, safeW - dp(safeD, HISTORY_COMPACT_CARD_INSET_DP)) : safeW;
        int bylinePx = Math.round(cardSide * 0.04f) + dp(safeD, HISTORY_BYLINE_BASE_DP);
        int contentH = cardSide + bylinePx;
        int cardTopPx = headerContainerBottom + Math.max(0, availableH - contentH) / 2;

        int friendsVisualBottomPx = safeStatus
                + (compactAspect
                        ? dp(safeD, HEADER_VISUAL_BOTTOM_COMPACT_DP)
                        : dp(safeD, HEADER_VISUAL_BOTTOM_REGULAR_DP));
        int minSafeTop = friendsVisualBottomPx + dp(safeD, HISTORY_BAND_TOP_PAD_DP);
        int gap = Math.max(0, cardTopPx - friendsVisualBottomPx);
        int centeredTop = friendsVisualBottomPx + Math.max(0, gap - safePillH) / 2;
        return Math.max(minSafeTop, centeredTop);
    }

    // -------------------------------------------------------------------------
    // Lifecycle & zero-polling Compose state invalidation
    // -------------------------------------------------------------------------

    /** Hooked in {@code MainActivity.onCreate} via {@code invoke-static/range {p0 .. p0}}. */
    public static void install(Activity activity) {
        if (!isAlive(activity)) {
            return;
        }
        try {
            LocketBookmarksStore.init(activity);
            LocketVipStore.init(activity);
            LocketComposeBridge.trackActivity(activity);
            LocketHistoryBridge.addChangeListener(BRIDGE_LISTENER);
        } catch (Throwable t) {
            LocketLogger.w(TAG, "Failed installing quick-action pill", t);
        }
    }

    /** Triggers instant next-frame Compose recomposition via {@link LocketComposeBridge}. */
    public static void refresh() {
        LocketComposeBridge.notifyStateChanged();
    }

    // -------------------------------------------------------------------------
    // Native Jetpack Compose entry points (hooked in Lhk2.a and Lao7.a)
    // -------------------------------------------------------------------------

    /**
     * Hooked inside {@code Lhk2.a}'s {@code 0xf5213d67} controls group right before the group
     * closes. Renders the Viewfinder Quick-Action Pill ({@code [Bookmark, Search]}) with animated
     * per-button warm-amber active pods directly inside the clipped rounded camera overlay Box.
     */
    public static void composeViewfinderPill(Object composer, Object captureUi) {
        LocketComposeBridge.composeGroup(composer, GROUP_VIEWFINDER_ROOT, () -> {
            LocketComposeBridge.observeCameraTick();

            boolean reviewScreen = isCaptureUiReviewScreen(captureUi);
            boolean recordingOrBusy = isCaptureUiRecordingOrBusy(captureUi);
            if (reviewScreen) {
                LocketHistoryBridge.clearHistoryVisible();
            }

            if (!LocketSettings.QUICK_ACTION_PILL.isActive()
                    || LocketCompactPreviewScale.isCoverLayout()
                    || reviewScreen
                    || recordingOrBusy) {
                return;
            }

            boolean searchBookmarksActive = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive();
            int mask = computeVisibleButtons(false, searchBookmarksActive, LocketSettings.PILL_SHOW_BOOKMARK.get(),
                    LocketSettings.PILL_SHOW_SEARCH.get(),
                    LocketSettings.VIP_AUTO_SAVE.isApplied() && !LocketSettings.isPaused(),
                    LocketSettings.PILL_SHOW_VIP.get(), true, false);
            if (mask == 0) {
                return;
            }

            LocketHistoryBridge.FilterState filter = LocketHistoryBridge.getFilter();
            boolean bmMode = searchBookmarksActive && filter != null && filter.bookmarkedOnly;
            boolean searchActive = searchBookmarksActive && filter != null && filter.isSearchActive();
            boolean showBookmark = (mask & MASK_BOOKMARK) != 0;
            boolean showSearch = (mask & MASK_SEARCH) != 0;
            int visibleCount = (showBookmark ? 1 : 0) + (showSearch ? 1 : 0);
            float[] offsets = computeButtonCenterOffsetsDp(false, visibleCount);
            float capsuleW = computeCapsuleWidthDp(false, visibleCount);
            float btnTopDp = VIEWFINDER_TOP_INSET_DP + VIEWFINDER_PAD_V_DP;

            int slot = 0;
            final float bmDx = showBookmark ? offsets[slot++] : 0f;
            final float searchDx = showSearch ? offsets[slot] : 0f;

            LocketComposeBridge.composeGroup(composer, GROUP_VIEWFINDER_CAPSULE, () -> {
                if (visibleCount > 0) {
                    emitCapsule(composer, null, VIEWFINDER_TOP_INSET_DP, capsuleW, VIEWFINDER_PILL_HEIGHT_DP,
                            VIEWFINDER_RADIUS_DP, COLOR_VIEWFINDER_BG, 0, 0f, null);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_VIEWFINDER_BOOKMARK, () -> {
                if (showBookmark) {
                    boolean podActive = shouldShowActivePod(ICON_BOOKMARK, bmMode, searchActive);
                    float podProgress = LocketComposeBridge.animateFloat(podActive ? 1f : 0f, POD_ANIM_DURATION_MS,
                            "vf_bm_pod", composer);
                    boolean bmFilled = shouldFillBookmarkIcon(bmMode, false);
                    emitIconButton(composer, null, bmDx, btnTopDp, VIEWFINDER_ICON_DP,
                            LocketStrings.t("locket.bookmark"), true,
                            () -> onBookmarkLongPress(false), () -> onBookmarkTap(false, null), ICON_BOOKMARK, false,
                            bmFilled, bmFilled, false, podProgress, null);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_VIEWFINDER_SEARCH, () -> {
                if (showSearch) {
                    boolean podActive = shouldShowActivePod(ICON_SEARCH, bmMode, searchActive);
                    float podProgress = LocketComposeBridge.animateFloat(podActive ? 1f : 0f, POD_ANIM_DURATION_MS,
                            "vf_search_pod", composer);
                    emitIconButton(composer, null, searchDx, btnTopDp, VIEWFINDER_ICON_DP,
                            LocketStrings.t("locket.search_history"), true,
                            () -> onSearchLongPress(null), () -> onSearchTap(null), ICON_SEARCH,
                            false, searchActive, false, false, podProgress, null);
                }
            });
        });
    }

    /**
     * Hooked inside {@code Lao7.a}'s {@code BoxWithConstraints} body. Renders the History
     * Quick-Action Pill between the {@code "All Friends v"} header and the square moment card.
     */
    public static void composeHistoryPill(Object composer, Object boxScope, Object ao7Instance) {
        LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_ROOT, () -> {
            LocketComposeBridge.observeHistoryTick();

            if (!LocketSettings.QUICK_ACTION_PILL.isActive() || LocketCompactPreviewScale.isCoverLayout()) {
                return;
            }

            final Object zoomFadeState = resolveZoomFadeState(ao7Instance);
            final boolean isZooming = resolveIsZooming(ao7Instance);
            final boolean canFade = zoomFadeState != null && LocketComposeBridge.supportsGraphicsLayerAlpha();
            if (isZooming && !canFade) {
                return;
            }
            final Object activeFadeState = canFade ? zoomFadeState : null;
            final boolean allowClicks = !isZooming;

            LocketHistoryMoment current = resolveCurrentHistoryMoment(ao7Instance);
            boolean showExport = LocketHistoryAnimationExporter.canExport(current);
            boolean showMetadata = current != null;
            boolean isOwn = current == null || current.isOwn || current.authorUid.isEmpty();
            boolean searchBookmarksActive = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive();
            boolean showGhostView =
                    LocketSettings.GHOST_LOCKETS.isActive() && LocketSettings.GHOST_SHOW_MARK_ICON.get();

            int mask = computeVisibleButtons(true, searchBookmarksActive, LocketSettings.PILL_SHOW_BOOKMARK.get(),
                    LocketSettings.PILL_SHOW_SEARCH.get(),
                    LocketSettings.VIP_AUTO_SAVE.isApplied() && !LocketSettings.isPaused(),
                    LocketSettings.PILL_SHOW_VIP.get(), isOwn, showGhostView);
            if (mask == 0 && !showExport && !showMetadata && !searchBookmarksActive) {
                return;
            }

            Activity activity = LocketComposeBridge.getTrackedActivity();
            float d = resolveDensity(activity);
            float maxWDp = LocketComposeBridge.boxMaxWidthDp(boxScope);
            float maxHDp = LocketComposeBridge.boxMaxHeightDp(boxScope);
            int screenW;
            int screenH;
            if (maxWDp > 0f && maxHDp > 0f) {
                screenW = Math.round(maxWDp * d);
                screenH = Math.round(maxHDp * d);
            } else if (activity != null) {
                DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                screenW = dm.widthPixels;
                screenH = dm.heightPixels;
            } else {
                screenW = 1080;
                screenH = 2400;
            }
            int statusBarPx = resolveStatusBarHeight(activity);
            int navBarPx = resolveNavBarHeight(activity);
            int pillHPx = dp(d, HISTORY_PILL_HEIGHT_DP);
            int topPx = computeHistoryPillTopPx(statusBarPx, navBarPx, screenW, screenH, pillHPx, d);
            final float pillTopDp = topPx / d;
            final float btnTopDp = pillTopDp + (HISTORY_PILL_HEIGHT_DP - HISTORY_BUTTON_TOUCH_DP) * 0.5f;

            boolean showBookmark = (mask & MASK_BOOKMARK) != 0;
            boolean showSearch = (mask & MASK_SEARCH) != 0;
            boolean showVip = (mask & MASK_VIP) != 0;
            boolean showGhost = (mask & MASK_GHOST_VIEW) != 0;

            int visibleCount = Integer.bitCount(mask) + (showExport ? 1 : 0) + (showMetadata ? 1 : 0)
                    + (searchBookmarksActive ? 1 : 0);
            float[] offsets = computeButtonCenterOffsetsDp(true, visibleCount);
            float capsuleW = computeCapsuleWidthDp(true, visibleCount);

            int slot = 0;
            final float bmDx = showBookmark ? offsets[slot++] : 0f;
            final float searchDx = showSearch ? offsets[slot++] : 0f;
            final float vipDx = showVip ? offsets[slot++] : 0f;
            final float ghostDx = showGhost ? offsets[slot++] : 0f;
            final float exportDx = showExport ? offsets[slot++] : 0f;
            final float metadataDx = showMetadata ? offsets[slot++] : 0f;
            final float shuffleDx = searchBookmarksActive ? offsets[slot] : 0f;

            LocketHistoryBridge.FilterState filter = LocketHistoryBridge.getFilter();
            boolean bmMode = searchBookmarksActive && filter != null && filter.bookmarkedOnly;
            boolean momentBookmarked = current != null && LocketBookmarksStore.isBookmarkedFast(current.uid);
            boolean searchActive = searchBookmarksActive && filter != null && filter.isSearchActive();
            boolean authorVip =
                    current != null && !current.authorUid.isEmpty() && LocketVipStore.isVipFast(current.authorUid);
            boolean momentViewed = current != null && LocketGhostMode.isMomentMarkedViewed(current.uid);

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_CAPSULE, () -> {
                if (visibleCount > 0) {
                    emitCapsule(composer, boxScope, pillTopDp, capsuleW, HISTORY_PILL_HEIGHT_DP, HISTORY_RADIUS_DP,
                            COLOR_HISTORY_BG, COLOR_HISTORY_STROKE, 1f, activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_BOOKMARK, () -> {
                if (showBookmark) {
                    boolean podActive = shouldShowActivePod(ICON_BOOKMARK, bmMode, searchActive);
                    float podProgress = LocketComposeBridge.animateFloat(podActive ? 1f : 0f, POD_ANIM_DURATION_MS,
                            "hist_bm_pod", composer);
                    boolean bmFilled = shouldFillBookmarkIcon(bmMode, momentBookmarked);
                    emitIconButton(
                            composer,
                            boxScope,
                            bmDx,
                            btnTopDp,
                            HISTORY_BUTTON_TOUCH_DP,
                            LocketStrings.t("locket.bookmark"),
                            allowClicks,
                            () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onBookmarkLongPress(true);
                                }
                            },
                            () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onBookmarkTap(true, current);
                                }
                            },
                            ICON_BOOKMARK,
                            true,
                            bmFilled,
                            bmFilled,
                            false,
                            podProgress,
                            activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_SEARCH, () -> {
                if (showSearch) {
                    Object pager = LocketHistoryDatePicker.observeViewer(ao7Instance);
                    boolean podActive = shouldShowActivePod(ICON_SEARCH, bmMode, searchActive);
                    float podProgress = LocketComposeBridge.animateFloat(podActive ? 1f : 0f, POD_ANIM_DURATION_MS,
                            "hist_search_pod", composer);
                    emitIconButton(
                            composer,
                            boxScope,
                            searchDx,
                            btnTopDp,
                            HISTORY_BUTTON_TOUCH_DP,
                            LocketStrings.t("locket.search_history"),
                            allowClicks,
                            () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onSearchLongPress(pager);
                                }
                            },
                            () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onSearchTap(pager);
                                }
                            },
                            ICON_SEARCH,
                            true,
                            searchActive,
                            false,
                            false,
                            podProgress,
                            activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_VIP, () -> {
                if (showVip) {
                    emitIconButton(
                            composer,
                            boxScope,
                            vipDx,
                            btnTopDp,
                            HISTORY_BUTTON_TOUCH_DP,
                            LocketStrings.t("locket.add_to_vip_auto_save"),
                            allowClicks,
                            null,
                            () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onVipTap(current);
                                }
                            },
                            ICON_VIP,
                            true,
                            authorVip,
                            authorVip,
                            false,
                            0f,
                            activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_GHOST_VIEW, () -> {
                if (showGhost) {
                    emitIconButton(
                            composer,
                            boxScope,
                            ghostDx,
                            btnTopDp,
                            HISTORY_BUTTON_TOUCH_DP,
                            momentViewed
                                    ? LocketStrings.t("locket.marked_as_viewed")
                                    : LocketStrings.t("locket.mark_as_viewed"),
                            allowClicks && !momentViewed,
                            null,
                            () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onGhostViewTap(current);
                                }
                            },
                            ICON_GHOST_VIEW,
                            true,
                            false,
                            false,
                            momentViewed,
                            0f,
                            activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_EXPORT_ANIMATION, () -> {
                if (showExport) {
                    emitIconButton(composer, boxScope, exportDx, btnTopDp, HISTORY_BUTTON_TOUCH_DP,
                            LocketStrings.t("locket.animation_export"), allowClicks, null, () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    LocketHistoryAnimationExporter.showFormatPicker(
                                            LocketComposeBridge.getTrackedActivity(), current);
                                }
                            }, ICON_EXPORT_ANIMATION, true, false, false, false, 0f, activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_METADATA, () -> {
                if (showMetadata) {
                    emitIconButton(composer, boxScope, metadataDx, btnTopDp, HISTORY_BUTTON_TOUCH_DP,
                            LocketStrings.t("locket.metadata_inspector"), allowClicks, null, () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)) {
                                    onMetadataTap(current);
                                }
                            }, ICON_METADATA, true, false, false, false, 0f, activeFadeState);
                }
            });

            LocketComposeBridge.composeGroup(composer, GROUP_HISTORY_SHUFFLE, () -> {
                if (searchBookmarksActive) {
                    emitIconButton(composer, boxScope, shuffleDx, btnTopDp, HISTORY_BUTTON_TOUCH_DP,
                            LocketStrings.t("locket.random_memory_shuffle"), allowClicks, null, () -> {
                                if (!isZooming && !resolveIsZooming(ao7Instance)
                                        && LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive()
                                        && !interceptActionForTest("shuffle_tap")) {
                                    LocketRandomMemory.shuffle(LocketComposeBridge.getTrackedActivity(), ao7Instance,
                                            resolveCurrentHistoryMoment(ao7Instance));
                                }
                            }, ICON_SHUFFLE, true, false, false, false, 0f, activeFadeState);
                }
            });
        });
    }

    /**
     * Hooked inside {@code Lao7.a}'s empty-feed branch whenever a Bookmarks or Search filter is
     * active and matches zero moments. Delegates to {@link LocketHistoryEmptyState}.
     */
    public static void composeHistoryEmptyState(Object composer, Object boxScope) {
        LocketHistoryEmptyState.composeHistoryEmptyState(composer, boxScope);
    }

    // -------------------------------------------------------------------------
    // Native Compose element emitters (120fps RenderNode drawBehind)
    // -------------------------------------------------------------------------

    private static void emitCapsule(Object composer, Object boxScope, float topDp, float widthDp, float heightDp,
            float radiusDp, int bgColor, int strokeColor, float strokeWidthDp, Object zoomFadeState) {
        Object mod = LocketComposeBridge.modifierCompanion();
        Object topCenter = LocketComposeBridge.alignmentTopCenter();
        if (mod == null || topCenter == null) {
            return;
        }
        mod = LocketComposeBridge.alignInBox(boxScope, mod, topCenter);
        mod = LocketComposeBridge.padding(mod, 0f, topDp, 0f, 0f);
        mod = LocketComposeBridge.size(mod, widthDp, heightDp);
        if (zoomFadeState != null) {
            mod = LocketComposeBridge.graphicsLayerAlpha(mod, zoomFadeState);
        }
        mod = LocketComposeBridge.drawBehind(mod, (canvas, wPx, hPx, d) -> {
            DrawScratch scratch = DRAW_SCRATCH.get();
            float r = radiusDp * d;
            scratch.fillPaint.setColor(bgColor);
            scratch.rectF.set(0f, 0f, wPx, hPx);
            canvas.drawRoundRect(scratch.rectF, r, r, scratch.fillPaint);

            if (strokeColor != 0 && strokeWidthDp > 0f) {
                float sw = Math.max(1f, strokeWidthDp * d);
                float half = sw * 0.5f;
                scratch.rectF.set(half, half, wPx - half, hPx - half);
                scratch.strokePaint.setStrokeWidth(sw);
                scratch.strokePaint.setColor(strokeColor);
                float innerR = Math.max(0f, r - half);
                canvas.drawRoundRect(scratch.rectF, innerR, innerR, scratch.strokePaint);
            }
        });
        LocketComposeBridge.emitBox(mod, composer);
    }

    private static void emitIconButton(Object composer, Object boxScope, float dxFromCenterDp, float topDp,
            float sizeDp, String contentDescription, boolean enabled, Runnable onLongClick, Runnable onClick,
            int iconKind, boolean historyStyle, boolean gold, boolean filled, boolean ghostViewed,
            float podProgress, Object zoomFadeState) {
        Object mod = LocketComposeBridge.modifierCompanion();
        Object topCenter = LocketComposeBridge.alignmentTopCenter();
        if (mod == null || topCenter == null) {
            return;
        }
        float startPad = computeTopCenterStartPaddingDp(dxFromCenterDp);
        float endPad = computeTopCenterEndPaddingDp(dxFromCenterDp);

        mod = LocketComposeBridge.alignInBox(boxScope, mod, topCenter);
        mod = LocketComposeBridge.padding(mod, startPad, topDp, endPad, 0f);
        mod = LocketComposeBridge.size(mod, sizeDp, sizeDp);
        if (zoomFadeState != null) {
            mod = LocketComposeBridge.graphicsLayerAlpha(mod, zoomFadeState);
        }
        mod = LocketComposeBridge.clipCircle(mod);
        if (onLongClick != null) {
            mod = LocketComposeBridge.combinedClickable(mod, contentDescription, enabled, onLongClick, onClick);
        } else {
            mod = LocketComposeBridge.clickable(mod, contentDescription, enabled, onClick);
        }
        mod = LocketComposeBridge.drawBehind(
                mod,
                (canvas, wPx, hPx, d) -> drawIconGlyph(
                        canvas, wPx, hPx, d, iconKind, historyStyle, gold, filled, ghostViewed, podProgress));
        LocketComposeBridge.emitBox(mod, composer);
    }

    private static void drawIconGlyph(Canvas canvas, float widthPx, float heightPx, float d, int kind,
            boolean historyStyle, boolean gold, boolean filled, boolean ghostViewed, float podProgress) {
        DrawScratch scratch = DRAW_SCRATCH.get();
        Paint strokePaint = scratch.strokePaint;
        Paint fillPaint = scratch.fillPaint;
        Path path = scratch.path;

        float cx = widthPx * 0.5f;
        float cy = heightPx * 0.5f;
        float t = clamp01(podProgress);

        // Unified animated circular warm-amber pod (identical on Viewfinder & History).
        if (t > 0.005f) {
            float podRadius = (computePodDiameterDp(historyStyle) * 0.5f) * d * computePodScale(t);
            fillPaint.setColor(interpolateColorAlpha(COLOR_POD_FILL, t));
            canvas.drawCircle(cx, cy, podRadius, fillPaint);

            float rimSw = Math.max(1f, POD_STROKE_DP * d);
            strokePaint.setStrokeWidth(rimSw);
            strokePaint.setColor(interpolateColorAlpha(COLOR_POD_STROKE, t));
            canvas.drawCircle(cx, cy, Math.max(0f, podRadius - rimSw * 0.5f), strokePaint);
        }

        int color = gold ? COLOR_GOLD : COLOR_IDLE_INK;
        strokePaint.setStrokeWidth((historyStyle ? ICON_STROKE_HISTORY_DP : ICON_STROKE_VIEWFINDER_DP) * d);
        strokePaint.setColor(color);
        fillPaint.setColor(color);

        if (kind == ICON_BOOKMARK) {
            float hw = (historyStyle ? 5.6f : 5.0f) * d;
            float hh = (historyStyle ? 7.6f : 6.5f) * d;
            float notch = (historyStyle ? 4.2f : 3.2f) * d;
            path.reset();
            path.moveTo(cx - hw, cy - hh);
            path.lineTo(cx + hw, cy - hh);
            path.lineTo(cx + hw, cy + hh);
            path.lineTo(cx, cy + hh - notch);
            path.lineTo(cx - hw, cy + hh);
            path.close();
            if (filled) {
                canvas.drawPath(path, fillPaint);
            }
            canvas.drawPath(path, strokePaint);
        } else if (kind == ICON_SEARCH) {
            float r = (historyStyle ? 5.4f : 4.5f) * d;
            float gcx = cx - (historyStyle ? 1.5f : 1.3f) * d;
            float gcy = cy - (historyStyle ? 1.5f : 1.3f) * d;
            if (t > 0.005f) {
                fillPaint.setColor(interpolateColorAlpha(COLOR_SEARCH_LENS_FILL, t));
                canvas.drawCircle(gcx, gcy, r, fillPaint);
            }
            strokePaint.setStrokeWidth(computeSearchStrokeWidthDp(historyStyle, t) * d);
            strokePaint.setColor(color);
            canvas.drawCircle(gcx, gcy, r, strokePaint);
            float start = r * 0.72f;
            float handleEnd = (historyStyle ? 6.5f : 5.5f) * d;
            canvas.drawLine(gcx + start, gcy + start, cx + handleEnd, cy + handleEnd, strokePaint);
        } else if (kind == ICON_VIP) {
            float outer = 7.6f * d;
            float inner = 3.5f * d;
            path.reset();
            for (int i = 0; i < 10; i++) {
                double angle = Math.toRadians(-90.0 + i * 36.0);
                float rad = (i % 2 == 0) ? outer : inner;
                float px = (float) (cx + Math.cos(angle) * rad);
                float py = (float) (cy + Math.sin(angle) * rad);
                if (i == 0) {
                    path.moveTo(px, py);
                } else {
                    path.lineTo(px, py);
                }
            }
            path.close();
            if (filled) {
                canvas.drawPath(path, fillPaint);
            }
            canvas.drawPath(path, strokePaint);
        } else if (kind == ICON_GHOST_VIEW) {
            int eyeColor = ghostViewed ? COLOR_GHOST_VIEWED : COLOR_IDLE_INK;
            LocketGhostMode.drawEyeGlyph(canvas, cx, cy, d, !ghostViewed, eyeColor, strokePaint, fillPaint, path);
        } else if (kind == ICON_EXPORT_ANIMATION) {
            canvas.drawLine(cx, cy - 7f * d, cx, cy + 2f * d, strokePaint);
            path.reset();
            path.moveTo(cx - 3.5f * d, cy - 1f * d);
            path.lineTo(cx, cy + 2.5f * d);
            path.lineTo(cx + 3.5f * d, cy - 1f * d);
            path.moveTo(cx - 7f * d, cy + 3f * d);
            path.lineTo(cx - 7f * d, cy + 7f * d);
            path.lineTo(cx + 7f * d, cy + 7f * d);
            path.lineTo(cx + 7f * d, cy + 3f * d);
            canvas.drawPath(path, strokePaint);
        } else if (kind == ICON_METADATA) {
            canvas.drawCircle(cx, cy, 7.6f * d, strokePaint);
            canvas.drawCircle(cx, cy - 3.1f * d, d, fillPaint);
            canvas.drawLine(cx, cy + 0.2f * d, cx, cy + 3.8f * d, strokePaint);
        } else if (kind == ICON_SHUFFLE) {
            path.reset();
            path.moveTo(cx - 7f * d, cy - 4f * d);
            path.lineTo(cx - 4f * d, cy - 4f * d);
            path.lineTo(cx + 4f * d, cy + 4f * d);
            path.lineTo(cx + 7f * d, cy + 4f * d);
            path.moveTo(cx - 7f * d, cy + 4f * d);
            path.lineTo(cx - 4f * d, cy + 4f * d);
            path.lineTo(cx + 4f * d, cy - 4f * d);
            path.lineTo(cx + 7f * d, cy - 4f * d);
            path.moveTo(cx + 4.5f * d, cy - 6.5f * d);
            path.lineTo(cx + 7f * d, cy - 4f * d);
            path.lineTo(cx + 4.5f * d, cy - 1.5f * d);
            path.moveTo(cx + 4.5f * d, cy + 1.5f * d);
            path.lineTo(cx + 7f * d, cy + 4f * d);
            path.lineTo(cx + 4.5f * d, cy + 6.5f * d);
            canvas.drawPath(path, strokePaint);
        }
    }

    // -------------------------------------------------------------------------
    // Tap & long-press action handlers
    // -------------------------------------------------------------------------

    private static void onBookmarkTap(boolean isHistory, LocketHistoryMoment moment) {
        if (interceptActionForTest("bookmark_tap")) {
            return;
        }
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a)) {
            return;
        }
        if (isHistory && moment != null) {
            LocketBookmarksStore.toggleBookmarkAsync(a, moment, added -> {
                Activity cur = LocketComposeBridge.getTrackedActivity();
                if (isAlive(cur)) {
                    toast(cur, added
                            ? LocketStrings.t("locket.bookmarked")
                            : LocketStrings.t("locket.removed_bookmark"));
                }
                refresh();
            });
        } else {
            boolean next = LocketHistoryFilterDialog.toggleBookmarksFeedMode();
            toast(a, next
                    ? LocketStrings.t("locket.bookmarks_feed_active")
                    : LocketStrings.t("locket.bookmarks_feed_off"));
            refresh();
        }
    }

    private static void onBookmarkLongPress(boolean isHistory) {
        if (interceptActionForTest("bookmark_long")) {
            return;
        }
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a)) {
            return;
        }
        if (isHistory) {
            boolean next = LocketHistoryFilterDialog.toggleBookmarksFeedMode();
            toast(a, next
                    ? LocketStrings.t("locket.bookmarks_feed_active")
                    : LocketStrings.t("locket.bookmarks_feed_off"));
            refresh();
        } else {
            LocketBookmarksDialog.show(a, LocketQuickActionPill::refresh);
        }
    }

    private static void onMetadataTap(LocketHistoryMoment moment) {
        if (interceptActionForTest("metadata_tap")) {
            return;
        }
        LocketHistoryMetadataSheet.show(LocketComposeBridge.getTrackedActivity(), moment);
    }

    private static void onSearchTap(Object historyPager) {
        if (interceptActionForTest("search_tap")) {
            return;
        }
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a)) {
            return;
        }
        LocketHistoryFilterDialog.show(a, LocketQuickActionPill::refresh, historyPager);
    }

    private static void onSearchLongPress(Object historyPager) {
        if (interceptActionForTest("search_long")) {
            return;
        }
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a)) {
            return;
        }
        LocketHistoryBridge.FilterState filter = LocketHistoryBridge.getFilter();
        if (filter != null && filter.isSearchActive()) {
            LocketHistoryFilterDialog.clearSearchMode();
            toast(a, LocketStrings.t("locket.search_cleared"));
            refresh();
        } else {
            LocketHistoryFilterDialog.show(a, LocketQuickActionPill::refresh, historyPager);
        }
    }

    private static void onVipTap(LocketHistoryMoment moment) {
        if (interceptActionForTest("vip_tap")) {
            return;
        }
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a) || moment == null || moment.isOwn || moment.authorUid.isEmpty()) {
            return;
        }
        LocketVipDialog.showQuickConfirm(a, moment.authorUid,
                moment.resolvedDisplayName(), LocketQuickActionPill::refresh);
    }

    private static void onGhostViewTap(LocketHistoryMoment moment) {
        if (interceptActionForTest("ghost_view_tap")) {
            return;
        }
        Activity a = LocketComposeBridge.getTrackedActivity();
        if (!isAlive(a) || moment == null || moment.isOwn || moment.uid.isEmpty()) {
            return;
        }
        if (LocketGhostMode.isMomentMarkedViewed(moment.uid)) {
            return;
        }
        boolean ok = LocketGhostMode.markMomentAsViewedNow(moment.uid);
        toast(a, ok
                ? LocketStrings.t("locket.marked_as_viewed")
                : LocketStrings.t("locket.couldn_t_mark_as_viewed"));
        refresh();
    }

    // -------------------------------------------------------------------------
    // Cached reflection readers for Lhm2 (CaptureUi) and Lao7.B0 (Lwl7)
    // -------------------------------------------------------------------------

    /**
     * Reads photo/video review state from Locket 2.5.2 {@code Lhm2} ({@code a} = review,
     * {@code n} = videoReview).
     */
    static boolean isCaptureUiReviewScreen(Object captureUi) {
        if (captureUi == null) {
            return false;
        }
        try {
            CaptureUiAccessor acc = CAPTURE_UI_CACHE.computeIfAbsent(captureUi.getClass(), CaptureUiAccessor::create);
            boolean review = acc.reviewField != null && acc.reviewField.getBoolean(captureUi);
            boolean videoReview = acc.videoReviewField != null && acc.videoReviewField.getBoolean(captureUi);
            return review || videoReview;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Reads busy/recording state from Locket 2.5.2 {@code Lhm2} ({@code d} = busy,
     * {@code m} = recording).
     */
    static boolean isCaptureUiRecordingOrBusy(Object captureUi) {
        if (captureUi == null) {
            return false;
        }
        try {
            CaptureUiAccessor acc = CAPTURE_UI_CACHE.computeIfAbsent(captureUi.getClass(), CaptureUiAccessor::create);
            boolean busy = acc.busyField != null && acc.busyField.getBoolean(captureUi);
            boolean recording = acc.recordingField != null && acc.recordingField.getBoolean(captureUi);
            return busy || recording;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Object resolveZoomFadeState(Object ao7Instance) {
        if (ao7Instance == null) {
            return null;
        }
        try {
            Ao7Accessor acc = AO7_CACHE.computeIfAbsent(ao7Instance.getClass(), Ao7Accessor::create);
            if (acc.zoomFadeField != null) {
                return acc.zoomFadeField.get(ao7Instance);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static boolean resolveIsZooming(Object ao7Instance) {
        if (ao7Instance == null) {
            return false;
        }
        try {
            Ao7Accessor acc = AO7_CACHE.computeIfAbsent(ao7Instance.getClass(), Ao7Accessor::create);
            if (acc.isZoomingField != null) {
                Object state = acc.isZoomingField.get(ao7Instance);
                return LocketComposeBridge.readBooleanState(state);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static LocketHistoryMoment resolveCurrentHistoryMoment(Object ao7Instance) {
        if (ao7Instance != null) {
            try {
                Ao7Accessor acc = AO7_CACHE.computeIfAbsent(ao7Instance.getClass(), Ao7Accessor::create);
                if (acc.activeMomentField != null) {
                    Object wl7 = acc.activeMomentField.get(ao7Instance);
                    if (wl7 != null) {
                        LocketHistoryMoment extracted = LocketHistoryBridge.extractMomentFromWl7(wl7);
                        if (extracted != null) {
                            return extracted;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return LocketHistoryBridge.getCurrentMoment();
    }

    private static Field findField(Class<?> cls, String name) {
        try {
            Field f = cls.getField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException | SecurityException ignored) {
        }
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException | SecurityException ignored) {
            }
        }
        return null;
    }

    private static final class CaptureUiAccessor {
        final Field reviewField; // Lhm2.a (review)
        final Field busyField; // Lhm2.d (busy)
        final Field recordingField; // Lhm2.m (recording)
        final Field videoReviewField; // Lhm2.n (videoReview)

        private CaptureUiAccessor(Field reviewField, Field busyField, Field recordingField, Field videoReviewField) {
            this.reviewField = reviewField;
            this.busyField = busyField;
            this.recordingField = recordingField;
            this.videoReviewField = videoReviewField;
        }

        static CaptureUiAccessor create(Class<?> cls) {
            Field a = findField(cls, "a");
            Field d = findField(cls, "d");
            Field m = findField(cls, "m");
            Field n = findField(cls, "n");
            return new CaptureUiAccessor(a != null && a.getType() == boolean.class ? a : null,
                    d != null && d.getType() == boolean.class ? d : null,
                    m != null && m.getType() == boolean.class ? m : null,
                    n != null && n.getType() == boolean.class ? n : null);
        }
    }

    private static final class Ao7Accessor {
        final Field activeMomentField; // Lao7.B0 (Lhm7;)
        final Field zoomFadeField; // Lao7.G0 (Lb60; State<Float>)
        final Field isZoomingField; // Lao7.h1 (Lsea; MutableState<Boolean>)

        private Ao7Accessor(Field activeMomentField, Field zoomFadeField, Field isZoomingField) {
            this.activeMomentField = activeMomentField;
            this.zoomFadeField = zoomFadeField;
            this.isZoomingField = isZoomingField;
        }

        static Ao7Accessor create(Class<?> cls) {
            Field b0 = findField(cls, "B0");
            Field g0 = findField(cls, "G0");
            Field h1 = findField(cls, "h1");
            return new Ao7Accessor(b0 != null && !b0.getType().isPrimitive() ? b0 : null,
                    g0 != null && !g0.getType().isPrimitive() ? g0 : null,
                    h1 != null && !h1.getType().isPrimitive() ? h1 : null);
        }
    }

    private static final class DrawScratch {
        final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        final RectF rectF = new RectF();

        DrawScratch() {
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }
    }

    // -------------------------------------------------------------------------
    // Window insets and display metrics helpers
    // -------------------------------------------------------------------------

    private static int resolveStatusBarHeight(Activity activity) {
        if (activity == null) {
            return 0;
        }
        try {
            Window window = activity.getWindow();
            View decor = window != null ? window.getDecorView() : null;
            WindowInsets insets = decor != null ? decor.getRootWindowInsets() : null;
            if (insets != null) {
                int top = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        ? ModernInsets.topBar(insets)
                        : readLegacyTopInset(insets);
                if (top > 0) {
                    return top;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int resId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                return activity.getResources().getDimensionPixelSize(resId);
            }
        } catch (RuntimeException ignored) {
        }
        return 0;
    }

    private static int resolveNavBarHeight(Activity activity) {
        if (activity == null) {
            return 0;
        }
        try {
            Window window = activity.getWindow();
            View decor = window != null ? window.getDecorView() : null;
            WindowInsets insets = decor != null ? decor.getRootWindowInsets() : null;
            if (insets != null) {
                int bottom = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        ? ModernInsets.bottomBar(insets)
                        : readLegacyBottomInset(insets);
                if (bottom > 0) {
                    return bottom;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int resId = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (resId > 0) {
                return activity.getResources().getDimensionPixelSize(resId);
            }
        } catch (RuntimeException ignored) {
        }
        return 0;
    }

    @SuppressWarnings("deprecation")
    private static int readLegacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private static int readLegacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class ModernInsets {
        static int topBar(WindowInsets insets) {
            Insets bars = insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout());
            return bars.top;
        }

        static int bottomBar(WindowInsets insets) {
            Insets bars = insets.getInsets(WindowInsets.Type.navigationBars());
            return bars.bottom;
        }
    }

    private static float resolveDensity(Activity activity) {
        Context ctx = activity != null ? activity : LocketSettings.getAppContext();
        if (ctx != null) {
            try {
                float d = ctx.getResources().getDisplayMetrics().density;
                if (d > 0f) {
                    return d;
                }
            } catch (Throwable ignored) {
            }
        }
        return 3f;
    }



    private static boolean isAlive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }
}
