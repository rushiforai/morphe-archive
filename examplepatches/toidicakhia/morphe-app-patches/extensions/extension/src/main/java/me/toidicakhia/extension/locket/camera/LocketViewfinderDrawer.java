/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Native 120fps Jetpack Compose collapsible bottom-right viewfinder tool drawer.

package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Collapsible bottom-right viewfinder tool drawer ({@code ^} / {@code v} capsule) rendered
 * natively in Jetpack Compose inside Locket's clipped camera viewfinder overlay box ({@code Lhk2.a})
 * via {@link LocketComposeBridge}.
 *
 * <p>Collapsed, renders a {@code 34dp} circular {@code ^} anchor ({@code 48dp} touch hit target)
 * at {@code right: 24dp, bottom: 17dp} ({@code 14dp/12dp} on {@code <=260dp}, {@code 8dp/12dp/28dp}
 * on {@code <=225dp}), with a {@code 0x33000000} fill matching Locket's native Flash/Zoom overlay
 * buttons and a gold rim + top-left dot whenever any tool inside is active.
 *
 * <p>Expanded ({@code 200ms} cubic ease-out via Compose {@code animateFloatAsState}, respecting
 * {@link ValueAnimator#areAnimatorsEnabled()}), grows upward into a {@code 40dp} frosted capsule
 * listing Grid, Level line, Timer, Mic, Drafts, and Dual camera bottom-to-top above the morphing
 * {@code v} handle. Zero polling timers and zero legacy Android overlay views are used.
 */
@SuppressWarnings("unused")
public final class LocketViewfinderDrawer {

    private static final String TAG = "LocketViewfinderDrawer";
    private static final String PREF_GRID_STYLE = "locket_extra_grid_style";

    // Unique Compose slot-table replace-group keys (balanced via LocketComposeBridge.composeGroup)
    private static final int GROUP_ROOT = 0x51A0C103;
    private static final int GROUP_VISIBLE = 0x51A0C104;
    private static final int GROUP_ANIM = 0x51A0C105;
    private static final int GROUP_GRID_GUIDES = 0x51A0C110;
    private static final int GROUP_SPEED_ALTITUDE = 0x51A0C130;
    private static final int GROUP_BACKDROP = 0x51A0C111;
    private static final int GROUP_CAPSULE_DRAW = 0x51A0C112;
    private static final int GROUP_HIT_TARGETS = 0x51A0C113;
    private static final int GROUP_HIT_COLLAPSED = 0x51A0C114;
    private static final int GROUP_HIT_EXPANDED = 0x51A0C115;
    private static final int GROUP_HIT_HANDLE = 0x51A0C116;
    private static final int GROUP_TIMER_BADGE = 0x51A0C117;
    private static final int GROUP_TIMER_BADGE_DRAW = 0x51A0C118;
    private static final int GROUP_TIMER_BADGE_HIT = 0x51A0C119;
    private static final int GROUP_HIT_SLOT_BASE = 0x51A0C120;

    public static final int BTN_NONE = 0;
    public static final int BTN_GRID = 2;
    public static final int BTN_TIMER = 3;
    public static final int BTN_MIC = 4;
    public static final int BTN_DRAFTS = 5;
    public static final int BTN_DRAWER = 6;
    public static final int BTN_DUAL = 7;
    public static final int BTN_LEVEL_LINE = 8;

    public static final String STYLE_THIRDS = "thirds";
    public static final String STYLE_GRID4 = "grid4";
    public static final String STYLE_GOLDEN = "golden";
    public static final String STYLE_CROSSHAIR = "crosshair";

    private static final String[] STYLE_ORDER = {STYLE_THIRDS, STYLE_GRID4, STYLE_GOLDEN, STYLE_CROSSHAIR};

    /** Golden ratio conjugate: 1 / (1 + phi) = (3 - sqrt(5)) / 2 ~= 0.38196601. */
    static final float GOLDEN_LOWER = 0.38196601f;

    static final float GOLDEN_UPPER = 1.0f - GOLDEN_LOWER;

    private static final int[] TIMER_STOPS = {0, 3, 5, 10};

    // Geometry constants verbatim from old LocketGridDrawable.java
    static final float BTN_SIZE_DP = 34f;
    static final float DRAWER_RIGHT_DP = 24f;
    static final float DRAWER_BOTTOM_DP = 17f;
    static final float COMPACT_VIEWFINDER_MAX_DP = 260f;
    static final float COMPACT_DRAWER_RIGHT_DP = 14f;
    static final float COMPACT_DRAWER_BOTTOM_DP = 12f;
    static final float TIGHT_VIEWFINDER_MAX_DP = 225f;
    static final float TIGHT_DRAWER_RIGHT_DP = 8f;
    static final float TIGHT_BTN_SIZE_DP = 28f;
    static final float TIMER_BADGE_FILM_CLEARANCE_DP = 68f;
    static final float TIMER_BADGE_SHORT_W_DP = 58f;
    static final float TIMER_BADGE_WIDE_W_DP = 64f;
    static final float TIGHT_TIMER_BADGE_SHORT_W_DP = 48f;
    static final float TIGHT_TIMER_BADGE_WIDE_W_DP = 54f;
    static final float DRAWER_EDGE_MIN_MARGIN_DP = 6f;
    static final float DRAWER_TOP_CLEARANCE_DP = 68f; // 24dp top + 34dp Zoom pill + 10dp gap
    static final float DRAWER_CAPSULE_W_DP = 40f;
    static final float DRAWER_COMPACT_MIN_W_DP = 28f;
    static final float DRAWER_COMPACT_MIN_SCALE = 0.40f;
    static final float DRAWER_NORMAL_MIN_SCALE = 0.55f;
    static final float DRAWER_ICON_SIZE_DP = 32f;
    static final float DRAWER_ICON_GAP_DP = 6f;
    static final float DRAWER_PAD_V_DP = 4f;
    static final float DRAWER_DIVIDER_H_DP = 9f;
    static final float COLLAPSED_HIT_SIZE_DP = 48f; // 48dp x 48dp touch target for collapsed anchor
    static final float DRAWER_SLOT_HIT_H_DP = 36f; // 40dp x 36dp touch target per expanded tool slot
    static final float DRAWER_HANDLE_HIT_OFFSET_DP = 3f;
    static final float DEFAULT_VIEWPORT_HEIGHT_DP = 390f;
    static final long DRAWER_ANIM_MS = 200L;

    // Color palette verbatim from old LocketGridDrawable.java
    static final int COLOR_DRAWER_BG_COLLAPSED = 0x33000000;
    static final int COLOR_DRAWER_BG_EXPANDED = 0xB3000000;
    static final int COLOR_DRAWER_STROKE = 0x3DFFFFFF;
    static final int COLOR_DRAWER_DIVIDER = 0x2EFFFFFF;
    static final int COLOR_BTN_BG_OFF = 0x26FFFFFF;
    static final int COLOR_BTN_STROKE_OFF = 0x26FFFFFF;
    static final int COLOR_BTN_ICON_OFF = 0xE0FFFFFF;
    static final int COLOR_BTN_BG_ON = 0x45FFB800;
    static final int COLOR_BTN_STROKE_ON = 0xFFFFB800;
    static final int COLOR_BTN_ICON_ON = 0xFFFFB800;
    static final int COLOR_CHEVRON = 0xFFFFFFFF;
    static final int COLOR_DOT_OUTLINE = 0xD9000000;
    static final int COLOR_BADGE_TEXT = 0xFF171717;

    private static volatile DrawerRenderer cachedRenderer;

    private static boolean callbacksRegistered;
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    // Drawer expansion state & last measured viewfinder viewport height in dp
    private static volatile boolean drawerExpanded;
    private static volatile float lastViewportHeightDp;

    // Live tool states
    private static volatile String currentGridStyle = STYLE_THIRDS;
    private static volatile boolean gridStyleLoaded;
    private static volatile boolean micPermissionCached;
    private static volatile boolean cachedMicPermissionGranted;

    private LocketViewfinderDrawer() {}

    /**
     * Initializes preferences, draft store, grid style, activity tracking, and lifecycle callbacks
     * on {@code MainActivity}. Hooked from {@code MainActivity.onCreate}.
     */
    public static void install(Activity activity) {
        if (!isAlive(activity)) {
            return;
        }
        try {
            LocketPreferences.init(activity);
            LocketDraftStore.init(activity);
            loadGridStyleIfNeeded();
            refreshMicPermissionCache(activity);
            syncDraftOverlaySuppression();
            LocketComposeBridge.trackActivity(activity);
            registerLifecycleCallbacks(activity);

            if (activityRef.get() != activity) {
                resetDrawerImmediate();
                lastViewportHeightDp = 0f;
                activityRef = new WeakReference<>(activity);
            }
            LocketComposeBridge.notifyCameraChanged();
        } catch (Throwable t) {
            LocketLogger.w(TAG, "Failed installing viewfinder drawer", t);
        }
    }

    /**
     * Returns {@code true} when the viewfinder drawer is active and configured to show the Drafts
     * icon, so {@link LocketDraftOverlay} suppresses its standalone top-left {@code Drafts (N)}
     * badge and never duplicates the drawer shortcut.
     */
    public static boolean isDraftsIconVisible() {
        return isDraftsIconVisible(LocketSettings.isViewfinderDrawerPatchApplied(), LocketSettings.isPaused(),
                LocketSettings.VIEWFINDER_ICONS_VISIBLE.get(),
                LocketSettings.MOMENT_DRAFTS.isActive(), LocketSettings.DRAWER_SHOW_DRAFTS.get());
    }

    static boolean isDraftsIconVisible(boolean drawerApplied, boolean paused, boolean iconsVisible,
            boolean draftsActive, boolean showDrafts) {
        return drawerApplied && !paused && iconsVisible && draftsActive && showDrafts;
    }

    /**
     * Synchronizes draft badge suppression, collapses the drawer when paused or hidden, and
     * triggers an instant next-frame Jetpack Compose recomposition via {@link LocketComposeBridge}.
     */
    public static void refresh() {
        loadGridStyleIfNeeded();
        refreshMicPermissionCache(resolveActiveActivity());
        syncDraftOverlaySuppression();
        LocketSpeedAltitudeOverlay.syncState(resolveActiveActivity(), false);
        if (LocketSettings.isPaused() || !LocketSettings.VIEWFINDER_ICONS_VISIBLE.get()) {
            resetDrawerImmediate();
        }
        LocketComposeBridge.notifyCameraChanged();
    }

    /**
     * Native Jetpack Compose entry point invoked inside Locket's clipped camera viewfinder overlay
     * box ({@code Lhk2.a}) immediately before the {@code 0xf5213d67} controls group closes.
     */
    public static void composeDrawer(Object composer, Object captureUi) {
        if (composer == null) {
            return;
        }
        LocketComposeBridge.composeGroup(composer, GROUP_ROOT, () -> composeDrawerContent(composer, captureUi));
    }

    private static void composeDrawerContent(Object composer, Object captureUi) {
        // Subscribe this Compose RecomposeScope to instant zero-polling camera-channel state updates.
        LocketComposeBridge.observeCameraTick();
        loadGridStyleIfNeeded();

        Activity activity = resolveActiveActivity();

        boolean reviewOrRecording = isReviewOrRecording(captureUi);
        int[] visibleIcons = resolveVisibleIcons();
        boolean drawerApplied = LocketSettings.isViewfinderDrawerPatchApplied();
        boolean paused = LocketSettings.isPaused();
        boolean iconsVisible = LocketSettings.VIEWFINDER_ICONS_VISIBLE.get();
        boolean showDrawer = shouldShowDrawer(drawerApplied, paused, iconsVisible, reviewOrRecording, false,
                true, visibleIcons.length);
        int activeTimerSec = currentTimerSecondsLive();
        boolean showTimerBadge = shouldShowTimerBadge(drawerApplied, paused, reviewOrRecording,
                LocketSettings.CAMERA_TIMER_ENABLED.isApplied(), LocketSettings.CAMERA_TIMER_ENABLED.isActive(),
                activeTimerSec, LocketTimer.isCountdownRunning());
        boolean showGrid = shouldDrawComposeGrid(drawerApplied, paused, reviewOrRecording,
                LocketSettings.CAMERA_GRID_OVERLAY.isApplied(), LocketSettings.CAMERA_GRID_OVERLAY.get());
        boolean showSpeedAltitude = LocketSpeedAltitudeOverlay.shouldShow(
                LocketSettings.SPEED_ALTITUDE_OVERLAY.isActive(), reviewOrRecording);
        if (!showDrawer && !showTimerBadge && !showGrid && !showSpeedAltitude) {
            resetDrawerImmediate();
            return;
        }
        if (!showDrawer) {
            resetDrawerImmediate();
        }

        final Object companion = LocketComposeBridge.modifierCompanion();
        if (companion == null) {
            return;
        }

        final boolean expanded = showDrawer && drawerExpanded;
        final boolean gridEnabled =
                LocketSettings.CAMERA_GRID_OVERLAY.isApplied() && LocketSettings.CAMERA_GRID_OVERLAY.get();
        final boolean levelLineEnabled = showDrawer && LocketSettings.LEVEL_LINE.isActive();
        final String style = normalizeGridStyle(currentGridStyle);
        final boolean filmButtonVisible =
                !paused && LocketSettings.CAMERA_FILM_STYLE.isApplied() && LocketSettings.FILM_BUTTON_ENABLED.get();

        LocketComposeBridge.composeGroup(composer, GROUP_VISIBLE, () -> {
            // Unconditional animation slot inside its own balanced group.
            final float[] progressHolder = new float[] {expanded ? 1f : 0f};
            LocketComposeBridge.composeGroup(composer, GROUP_ANIM, () -> {
                int animMs = resolveAnimationDurationMs(areAnimatorsEnabledSafe());
                progressHolder[0] = LocketComposeBridge.animateFloat(expanded ? 1f : 0f, animMs,
                        "locket_drawer_progress", composer);
            });
            final float progress = progressHolder[0];

            // Layer 1: Unified composition grid guides (all 4 styles, 100% touch pass-through).
            if (showGrid) {
                LocketComposeBridge.composeGroup(composer, GROUP_GRID_GUIDES, () -> {
                    Object mod = LocketComposeBridge.matchParentSize(companion);
                    mod = LocketComposeBridge.drawBehind(mod,
                            (canvas, w, h, d) -> renderer().drawCustomGridGuides(canvas, w, h, d, style));
                    LocketComposeBridge.emitBox(mod, composer);
                });
            }

            if (showSpeedAltitude) {
                LocketComposeBridge.composeGroup(composer, GROUP_SPEED_ALTITUDE, () -> {
                    Object mod = LocketComposeBridge.matchParentSize(companion);
                    mod = LocketComposeBridge.drawBehind(mod, (canvas, w, h, d) ->
                            LocketSpeedAltitudeOverlay.draw(canvas, w, h, d));
                    LocketComposeBridge.emitBox(mod, composer);
                });
            }

            // Layer 1b: Bottom-start active self-timer badge (mirrors bottom-end drawer anchor).
            if (showTimerBadge) {
                LocketComposeBridge.composeGroup(composer, GROUP_TIMER_BADGE, () -> {
                    LocketComposeBridge.composeGroup(composer, GROUP_TIMER_BADGE_DRAW, () -> {
                        Object mod = LocketComposeBridge.matchParentSize(companion);
                        mod = LocketComposeBridge.drawBehind(mod, (canvas, w, h, d) -> {
                            recordViewportHeightDp(h, d);
                            renderer()
                                    .drawActiveTimerBadge(canvas, w, h, d, activity, activeTimerSec, filmButtonVisible);
                        });
                        LocketComposeBridge.emitBox(mod, composer);
                    });

                    // Emitted before expanded backdrop so outside-taps dismiss an open drawer first.
                    if (!expanded) {
                        Object bottomStart = LocketComposeBridge.alignmentBottomStart();
                        if (bottomStart != null) {
                            LocketComposeBridge.composeGroup(composer, GROUP_TIMER_BADGE_HIT, () -> {
                                float viewportHeightDp = resolveViewportHeightDp(activity);
                                float hitStartDp = computeTimerBadgeHitStartDp(viewportHeightDp,
                                        activeTimerSec, filmButtonVisible);
                                float hitBottomDp = computeTimerBadgeHitBottomDp(viewportHeightDp);
                                float hitWidthDp = computeTimerBadgeHitWidthDp(viewportHeightDp, activeTimerSec);
                                String desc = LocketStrings.t(
                                        "locket.self_timer_d_seconds_active_tap_to_change_duration_long_press_to_turn_off",
                                        activeTimerSec);
                                Object mod = LocketComposeBridge.alignInBox(null, companion, bottomStart);
                                mod = LocketComposeBridge.padding(mod, hitStartDp, 0f, 0f, hitBottomDp);
                                mod = LocketComposeBridge.size(mod, hitWidthDp, COLLAPSED_HIT_SIZE_DP);
                                mod = LocketComposeBridge.clipRounded(mod, COLLAPSED_HIT_SIZE_DP * 0.5f);
                                mod = LocketComposeBridge.combinedClickable(mod, desc, true,
                                        LocketViewfinderDrawer::handleTimerBadgeLongPress,
                                        LocketViewfinderDrawer::handleTimerBadgeTap);
                                LocketComposeBridge.emitBox(mod, composer);
                            });
                        }
                    }
                });
            }

            // Layer 2: Expanded outside-tap collapse backdrop.
            // Emits NOTHING while collapsed so VerticalPager swipes are never intercepted!
            if (expanded) {
                LocketComposeBridge.composeGroup(composer, GROUP_BACKDROP, () -> {
                    Object mod = LocketComposeBridge.matchParentSize(companion);
                    mod = LocketComposeBridge.clickableNoIndication(mod, () -> toggleExpanded(false));
                    LocketComposeBridge.emitBox(mod, composer);
                });
            }

            // Layer 3: Hardware-accelerated visual capsule, tool icons, chevron, and active dot.
            // No clickable modifier on this full-size drawing layer.
            if (showDrawer) {
                LocketComposeBridge.composeGroup(composer, GROUP_CAPSULE_DRAW, () -> {
                    Object mod = LocketComposeBridge.matchParentSize(companion);
                    mod = LocketComposeBridge.drawBehind(mod, (canvas, w, h, d) -> {
                        recordViewportHeightDp(h, d);
                        renderer()
                                .drawCollapsibleDrawer(canvas, w, h, d, activity, visibleIcons, gridEnabled,
                                        levelLineEnabled, style, progress);
                    });
                    LocketComposeBridge.emitBox(mod, composer);
                });

                // Layer 4: Tightly-sized BottomEnd interactive Compose hit targets.
                LocketComposeBridge.composeGroup(composer, GROUP_HIT_TARGETS, () -> {
                    float viewportHeightDp = resolveViewportHeightDp(activity);
                    Object bottomEnd = LocketComposeBridge.alignmentBottomEnd();
                    if (!expanded) {
                        LocketComposeBridge.composeGroup(composer, GROUP_HIT_COLLAPSED, () -> {
                            float endMarginDp = computeCollapsedHitRightMarginDp(viewportHeightDp);
                            float bottomMarginDp = computeCollapsedHitBottomMarginDp(viewportHeightDp);
                            Object mod = LocketComposeBridge.alignInBox(null, companion, bottomEnd);
                            mod = LocketComposeBridge.padding(mod, 0f, 0f, endMarginDp, bottomMarginDp);
                            mod = LocketComposeBridge.size(mod, COLLAPSED_HIT_SIZE_DP, COLLAPSED_HIT_SIZE_DP);
                            mod = LocketComposeBridge.clipCircle(mod);
                            mod = LocketComposeBridge.clickable(mod, LocketStrings.t("locket.expand_viewfinder_tools"),
                                    true, () -> toggleExpanded(true));
                            LocketComposeBridge.emitBox(mod, composer);
                        });
                    } else {
                        LocketComposeBridge.composeGroup(composer, GROUP_HIT_EXPANDED, () -> {
                            int iconCount = visibleIcons.length;
                            float capsuleWDp = computeExpandedCapsuleWidthDp(viewportHeightDp, iconCount);
                            float capsuleEndDp = computeExpandedCapsuleRightMarginDp(viewportHeightDp, iconCount);
                            float handleHDp = computeExpandedHandleHeightDp(viewportHeightDp, iconCount);
                            float handleBottomDp = computeExpandedHandleBottomMarginDp(viewportHeightDp, iconCount);
                            float slotHDp = computeExpandedSlotHeightDp(viewportHeightDp, iconCount);

                            // Handle 'v' collapse target
                            LocketComposeBridge.composeGroup(composer, GROUP_HIT_HANDLE, () -> {
                                Object mod = LocketComposeBridge.alignInBox(null, companion, bottomEnd);
                                mod = LocketComposeBridge.padding(mod, 0f, 0f, capsuleEndDp, handleBottomDp);
                                mod = LocketComposeBridge.size(mod, capsuleWDp, handleHDp);
                                mod = LocketComposeBridge.clipCircle(mod);
                                mod = LocketComposeBridge.clickable(mod, LocketStrings.t("locket.collapse_viewfinder_tools"),
                                        true, () -> toggleExpanded(false));
                                LocketComposeBridge.emitBox(mod, composer);
                            });

                            // Per-tool interactive targets stacked bottom-to-top above the handle
                            for (int i = 0; i < iconCount; i++) {
                                final int slotIndex = i;
                                final int iconId = visibleIcons[i];
                                final float slotBottomDp =
                                        computeExpandedSlotBottomMarginDp(viewportHeightDp, slotIndex, iconCount);
                                LocketComposeBridge.composeGroup(composer, GROUP_HIT_SLOT_BASE + iconId, () -> {
                                    Object mod = LocketComposeBridge.alignInBox(null, companion, bottomEnd);
                                    mod = LocketComposeBridge.padding(mod, 0f, 0f, capsuleEndDp, slotBottomDp);
                                    mod = LocketComposeBridge.size(mod, capsuleWDp, slotHDp);
                                    mod = LocketComposeBridge.clipCircle(mod);
                                    if (iconId == BTN_GRID) {
                                        mod = LocketComposeBridge.combinedClickable(mod, LocketStrings.t("locket.grid_overlay"), true,
                                                () -> handleLongPress(BTN_GRID), () -> handleTap(BTN_GRID));
                                    } else if (iconId == BTN_LEVEL_LINE) {
                                        mod = LocketComposeBridge.clickable(mod, LocketStrings.t(levelLineEnabled
                                                        ? "locket.turn_off_camera_level_line"
                                                        : "locket.turn_on_camera_level_line"),
                                                true, () -> handleTap(BTN_LEVEL_LINE));
                                    } else if (iconId == BTN_TIMER) {
                                        mod = LocketComposeBridge.combinedClickable(mod, LocketStrings.t("locket.camera_timer"), true,
                                                () -> handleLongPress(BTN_TIMER), () -> handleTap(BTN_TIMER));
                                    } else if (iconId == BTN_MIC) {
                                        mod = LocketComposeBridge.clickable(mod, LocketStrings.t("locket.microphone"),
                                                true, () -> handleTap(BTN_MIC));
                                    } else if (iconId == BTN_DRAFTS) {
                                        mod = LocketComposeBridge.clickable(mod, LocketStrings.t("locket.drafts"),
                                                true, () -> handleTap(BTN_DRAFTS));
                                    } else if (iconId == BTN_DUAL) {
                                        mod = LocketComposeBridge.clickable(mod, LocketStrings.t("locket.dual_camera"),
                                                true, () -> handleTap(BTN_DUAL));
                                    }
                                    LocketComposeBridge.emitBox(mod, composer);
                                });
                            }
                        });
                    }
                });
            }
        });
    }

    private static void syncDraftOverlaySuppression() {
        try {
            LocketDraftOverlay.setSuppressedByDrawer(isDraftsIconVisible());
        } catch (Throwable t) {
            LocketLogger.w(TAG, "Failed syncing drafts badge with drawer", t);
        }
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (LocketViewfinderDrawer.class) {
            if (callbacksRegistered) {
                return;
            }
            callbacksRegistered = true;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity resumed) {
                if (resumed != null && resumed == activityRef.get()) {
                    LocketSpeedAltitudeOverlay.resume(resumed);
                    LocketComposeBridge.trackActivity(resumed);
                    refreshMicPermissionCache(resumed);
                    refresh();
                }
            }

            @Override
            public void onActivityPaused(Activity paused) {
                if (paused != null && paused == activityRef.get()) {
                    LocketSpeedAltitudeOverlay.pause();
                    if (drawerExpanded) {
                        resetDrawerImmediate();
                        LocketComposeBridge.notifyCameraChanged();
                    }
                }
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed != null && destroyed == activityRef.get()) {
                    LocketSpeedAltitudeOverlay.pause();
                    resetDrawerImmediate();
                    lastViewportHeightDp = 0f;
                    activityRef.clear();
                }
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {}

            @Override
            public void onActivityStarted(Activity a) {}

            @Override
            public void onActivityStopped(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        });
    }

    private static Activity resolveActiveActivity() {
        Activity tracked = LocketComposeBridge.getTrackedActivity();
        if (isAlive(tracked)) {
            return tracked;
        }
        Activity local = activityRef.get();
        return isAlive(local) ? local : null;
    }

    /**
     * Reads {@code CaptureUi} ({@code Lwm2;}) review/busy/recording flags via cached reflection
     * ({@code a}=review, {@code d}=busy, {@code m}=recording, {@code n}=videoReview), falling back
     * safely to {@code false} if unavailable.
     */
    static boolean isReviewOrRecording(Object captureUi) {
        if (captureUi == null) {
            return false;
        }
        try {
            Class<?> cls = captureUi.getClass();
            return readBooleanField(findBooleanField(cls, "a"), captureUi)
                    || readBooleanField(findBooleanField(cls, "d"), captureUi)
                    || readBooleanField(findBooleanField(cls, "m"), captureUi)
                    || readBooleanField(findBooleanField(cls, "n"), captureUi);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static ReflectField findBooleanField(Class<?> cls, String name) {
        ReflectField f = Reflect.findDeclaredField(cls, name);
        return f != null && f.getType() == boolean.class ? f : null;
    }

    private static boolean readBooleanField(ReflectField f, Object target) {
        if (f == null || target == null) {
            return false;
        }
        try {
            return f.getBoolean(target);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void recordViewportHeightDp(float heightPx, float density) {
        if (heightPx <= 0f || density <= 0f) {
            return;
        }
        float measuredDp = heightPx / density;
        float prev = lastViewportHeightDp;
        if (Math.abs(measuredDp - prev) > 1.0f) {
            lastViewportHeightDp = measuredDp;
            // Recompose once when a cover-screen or resize changes drawer margins/scale.
            boolean breakpointChanged = prev > 0f
                    || measuredDp <= COMPACT_VIEWFINDER_MAX_DP
                    || computeDrawerLayoutScale(measuredDp, 1f, 4) < 0.999f;
            if (breakpointChanged) {
                LocketComposeBridge.notifyCameraChanged();
            }
        }
    }

    private static float resolveViewportHeightDp(Activity activity) {
        float measured = lastViewportHeightDp;
        if (measured > 0f) {
            return measured;
        }
        if (activity != null) {
            try {
                if (activity.getResources() != null) {
                    DisplayMetrics dm = activity.getResources().getDisplayMetrics();
                    if (dm != null && dm.density > 0f) {
                        float minSideDp = Math.min(dm.widthPixels, dm.heightPixels) / dm.density;
                        if (minSideDp > 0f) {
                            return minSideDp;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return DEFAULT_VIEWPORT_HEIGHT_DP;
    }

    // =========================================================================
    // Pure Visibility, Tool Order, Active Detection, Geometry & Cycling Logic
    // =========================================================================

    /**
     * Resolves the Compose animation duration in ms: {@code 200} when system animators are enabled,
     * {@code 0} when Reduce Motion / Animator Duration Scale is off.
     */
    public static int resolveAnimationDurationMs(boolean animatorsEnabled) {
        return animatorsEnabled ? (int) DRAWER_ANIM_MS : 0;
    }

    /**
     * Pure auto-hide gate deciding whether the viewfinder drawer should be visible right now.
     */
    public static boolean shouldShowDrawer(boolean drawerApplied, boolean paused, boolean iconsVisible,
            boolean reviewScreen, boolean historyActive, boolean controlsVisible, int visibleIconCount) {
        return drawerApplied
                && !paused
                && iconsVisible
                && !reviewScreen
                && !historyActive
                && controlsVisible
                && visibleIconCount > 0;
    }

    /**
     * Pure gate deciding whether the bottom-start active self-timer badge should render inside
     * the camera viewfinder. Hidden when timer is off, paused, reviewing/recording, or counting down.
     */
    public static boolean shouldShowTimerBadge(boolean drawerApplied, boolean paused, boolean reviewOrRecording,
            boolean timerApplied, boolean timerActive, int timerSec, boolean countdownRunning) {
        return drawerApplied
                && !paused
                && !reviewOrRecording
                && timerApplied
                && timerActive
                && timerSec > 0
                && !countdownRunning;
    }

    /**
     * Pure gate deciding whether Compose should draw the unified composition grid inside the
     * clipped camera viewfinder (covers all 4 styles and stays visible even when drawer icons are
     * hidden).
     */
    static boolean shouldDrawComposeGrid(boolean drawerApplied, boolean paused, boolean reviewOrRecording,
            boolean gridApplied, boolean gridEnabled) {
        return drawerApplied && !paused && !reviewOrRecording && gridApplied && gridEnabled;
    }

    /**
     * Returns the ordered bottom-to-top list of visible tool IDs enabled right now:
     * {@code [Grid, Level line, Timer, Mic, Drafts, Dual camera]}.
     */
    public static int[] resolveVisibleIcons() {
        int[] icons = resolveVisibleIcons(LocketSettings.isViewfinderDrawerPatchApplied(), LocketSettings.isPaused(),
                LocketSettings.VIEWFINDER_ICONS_VISIBLE.get(), LocketSettings.CAMERA_GRID_OVERLAY.isApplied(),
                LocketSettings.DRAWER_SHOW_GRID.get(), LocketSettings.CAMERA_TIMER_ENABLED.isApplied(),
                LocketSettings.DRAWER_SHOW_TIMER.get(), LocketSettings.RECORD_VIDEO.isApplied(),
                LocketSettings.DRAWER_SHOW_MIC.get(),
                LocketSettings.MOMENT_DRAFTS.isActive(), LocketSettings.DRAWER_SHOW_DRAFTS.get(),
                LocketSettings.LEVEL_LINE.isApplied());
        if (!LocketSettings.isViewfinderDrawerPatchApplied() || !LocketSettings.VIEWFINDER_ICONS_VISIBLE.get()
                || !LocketSettings.DUAL_CAMERA.isActive() || !LocketSettings.DRAWER_SHOW_DUAL.get()) {
            return icons;
        }
        int[] withDual = Arrays.copyOf(icons, icons.length + 1);
        withDual[icons.length] = BTN_DUAL;
        return withDual;
    }

    /**
     * Pure deterministic visible tool resolver for unit testing and live evaluation.
     * Order (bottom-to-top above {@code v}): Grid, Level line, Timer, Mic, Drafts.
     */
    public static int[] resolveVisibleIcons(boolean drawerApplied, boolean paused, boolean iconsVisible,
            boolean gridApplied, boolean showGrid, boolean timerApplied, boolean showTimer, boolean micApplied,
            boolean showMic, boolean draftsActive, boolean showDrafts, boolean levelLineApplied) {
        if (!drawerApplied || paused || !iconsVisible) {
            return new int[0];
        }
        boolean gridOn = gridApplied && showGrid;
        boolean timerOn = timerApplied && showTimer;
        boolean micOn = micApplied && showMic;
        boolean draftsOn = draftsActive && showDrafts;

        int count = (gridOn ? 1 : 0) + (levelLineApplied ? 1 : 0) + (timerOn ? 1 : 0)
                + (micOn ? 1 : 0) + (draftsOn ? 1 : 0);
        if (count == 0) {
            return new int[0];
        }
        int[] icons = new int[count];
        int idx = 0;
        if (gridOn) {
            icons[idx++] = BTN_GRID;
        }
        if (levelLineApplied) {
            icons[idx++] = BTN_LEVEL_LINE;
        }
        if (timerOn) {
            icons[idx++] = BTN_TIMER;
        }
        if (micOn) {
            icons[idx++] = BTN_MIC;
        }
        if (draftsOn) {
            icons[idx] = BTN_DRAFTS;
        }
        return icons;
    }

    /**
     * Pure active-tool badge detector for the collapsed {@code ^} anchor's gold rim and top-left dot.
     * Only inspects tools that are currently visible inside {@code visibleIcons}.
     */
    public static boolean hasAnyActiveTool(int[] visibleIcons, boolean gridEnabled, int timerSec,
            boolean micMuted, int draftCount) {
        if (visibleIcons == null) {
            return false;
        }
        for (int icon : visibleIcons) {
            if (icon == BTN_GRID && gridEnabled) {
                return true;
            }
            if (icon == BTN_TIMER && timerSec > 0) {
                return true;
            }
            if (icon == BTN_MIC && micMuted) {
                return true;
            }
            if (icon == BTN_DRAFTS && draftCount > 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyActiveToolLive(int[] visibleIcons) {
        boolean gridEnabled =
                LocketSettings.CAMERA_GRID_OVERLAY.isApplied() && LocketSettings.CAMERA_GRID_OVERLAY.get();
        int timerSec = currentTimerSecondsLive();
        boolean micMuted = !LocketSettings.MICROPHONE.get();
        int draftCount = LocketDraftStore.getDraftCountFast();
        return hasAnyActiveTool(visibleIcons, gridEnabled, timerSec, micMuted, draftCount);
    }

    private static boolean isCompactViewfinder(float height, float density) {
        float d = density > 0f ? density : 1f;
        return height > 0f && (height / d) <= COMPACT_VIEWFINDER_MAX_DP;
    }

    private static boolean isTightViewfinder(float height, float density) {
        float d = density > 0f ? density : 1f;
        return height > 0f && (height / d) <= TIGHT_VIEWFINDER_MAX_DP;
    }

    static float resolveDrawerRightDp(float height, float density) {
        if (isTightViewfinder(height, density)) {
            return TIGHT_DRAWER_RIGHT_DP;
        }
        return isCompactViewfinder(height, density) ? COMPACT_DRAWER_RIGHT_DP : DRAWER_RIGHT_DP;
    }

    static float resolveDrawerBottomDp(float height, float density) {
        return isCompactViewfinder(height, density) ? COMPACT_DRAWER_BOTTOM_DP : DRAWER_BOTTOM_DP;
    }

    static float resolveDrawerCollapsedSizeDp(float height, float density) {
        return isTightViewfinder(height, density) ? TIGHT_BTN_SIZE_DP : BTN_SIZE_DP;
    }

    /**
     * Computes the {@code BottomEnd} right margin (dp) for the collapsed {@code 48dp x 48dp}
     * anchor hit box so it stays centered on the {@code ^} circle.
     */
    public static float computeCollapsedHitRightMarginDp(float heightDp) {
        float rightDp = resolveDrawerRightDp(heightDp, 1f);
        float btnDp = resolveDrawerCollapsedSizeDp(heightDp, 1f);
        return Math.max(0f, rightDp - (COLLAPSED_HIT_SIZE_DP - btnDp) * 0.5f);
    }

    /**
     * Computes the {@code BottomEnd} bottom margin (dp) for the collapsed {@code 48dp x 48dp}
     * anchor hit box so it stays centered on the {@code ^} circle.
     */
    public static float computeCollapsedHitBottomMarginDp(float heightDp) {
        float bottomDp = resolveDrawerBottomDp(heightDp, 1f);
        float btnDp = resolveDrawerCollapsedSizeDp(heightDp, 1f);
        return Math.max(0f, bottomDp - (COLLAPSED_HIT_SIZE_DP - btnDp) * 0.5f);
    }

    /**
     * Computes the start margin (dp) of the bottom-start active timer badge, mirroring the
     * bottom-end drawer anchor and shifting clear when LocketFilmStyle's bottom-left button is on.
     */
    public static float computeTimerBadgeStartDp(float heightDp, boolean filmButtonVisible) {
        float baseStartDp = resolveDrawerRightDp(heightDp, 1f);
        return filmButtonVisible ? Math.max(baseStartDp, TIMER_BADGE_FILM_CLEARANCE_DP) : baseStartDp;
    }

    public static float computeTimerBadgeBottomDp(float heightDp) {
        return resolveDrawerBottomDp(heightDp, 1f);
    }

    public static float computeTimerBadgeHeightDp(float heightDp) {
        return resolveDrawerCollapsedSizeDp(heightDp, 1f);
    }

    public static float computeTimerBadgeWidthDp(float heightDp, int timerSec) {
        boolean tight = isTightViewfinder(heightDp, 1f);
        if (tight) {
            return timerSec >= 10 ? TIGHT_TIMER_BADGE_WIDE_W_DP : TIGHT_TIMER_BADGE_SHORT_W_DP;
        }
        return timerSec >= 10 ? TIMER_BADGE_WIDE_W_DP : TIMER_BADGE_SHORT_W_DP;
    }

    public static float computeTimerBadgeHitWidthDp(float heightDp, int timerSec) {
        return Math.max(COLLAPSED_HIT_SIZE_DP, computeTimerBadgeWidthDp(heightDp, timerSec));
    }

    public static float computeTimerBadgeHitStartDp(float heightDp, int timerSec, boolean filmButtonVisible) {
        float startDp = computeTimerBadgeStartDp(heightDp, filmButtonVisible);
        float visualW = computeTimerBadgeWidthDp(heightDp, timerSec);
        float hitW = computeTimerBadgeHitWidthDp(heightDp, timerSec);
        return Math.max(0f, startDp - (hitW - visualW) * 0.5f);
    }

    public static float computeTimerBadgeHitBottomDp(float heightDp) {
        float bottomDp = computeTimerBadgeBottomDp(heightDp);
        float badgeHDp = computeTimerBadgeHeightDp(heightDp);
        return Math.max(0f, bottomDp - (COLLAPSED_HIT_SIZE_DP - badgeHDp) * 0.5f);
    }

    /**
     * Computes the visual bounds {@code [left, top, right, bottom]} in px for the bottom-start
     * active timer badge (mirrored horizontally in RTL).
     */
    public static float[] computeTimerBadgeRect(float width, float height, float density, int timerSec,
            boolean filmButtonVisible, boolean rtl) {
        float d = density > 0f ? density : 1f;
        float heightDp = height / d;
        float startDp = computeTimerBadgeStartDp(heightDp, filmButtonVisible);
        float bottomDp = computeTimerBadgeBottomDp(heightDp);
        float badgeHDp = computeTimerBadgeHeightDp(heightDp);
        float badgeWDp = computeTimerBadgeWidthDp(heightDp, timerSec);
        float badgeW = badgeWDp * d;
        float badgeH = badgeHDp * d;
        float minH = (bottomDp + badgeHDp + DRAWER_TOP_CLEARANCE_DP) * d;
        if (width < badgeW * 1.5f || height < minH) {
            return new float[0];
        }
        float bottom = height - bottomDp * d;
        float top = bottom - badgeH;
        float left;
        float right;
        if (rtl) {
            right = width - startDp * d;
            left = right - badgeW;
        } else {
            left = startDp * d;
            right = left + badgeW;
        }
        return new float[] {left, top, right, bottom};
    }

    /**
     * Computes the expanded capsule width in dp, matching {@link #computeDrawerCapsuleRect}.
     */
    public static float computeExpandedCapsuleWidthDp(float heightDp, int iconCount) {
        float s = computeDrawerLayoutScale(heightDp, 1f, iconCount);
        return s < 0.999f ? Math.max(DRAWER_COMPACT_MIN_W_DP, DRAWER_CAPSULE_W_DP * s) : DRAWER_CAPSULE_W_DP;
    }

    /**
     * Computes the {@code BottomEnd} right margin (dp) for the expanded capsule hit targets so
     * they align horizontally with {@link #computeDrawerCapsuleRect} ({@code rightDp - 3dp} at
     * full scale, clamped to {@code >= 6dp}).
     */
    public static float computeExpandedCapsuleRightMarginDp(float heightDp, int iconCount) {
        float rightDp = resolveDrawerRightDp(heightDp, 1f);
        float collapsedSizeDp = resolveDrawerCollapsedSizeDp(heightDp, 1f);
        float fullWDp = computeExpandedCapsuleWidthDp(heightDp, iconCount);
        return Math.max(DRAWER_EDGE_MIN_MARGIN_DP, rightDp + (collapsedSizeDp - fullWDp) * 0.5f);
    }

    /**
     * Computes the expanded {@code v} handle hit-box height in dp ({@code 40dp} at full scale).
     */
    public static float computeExpandedHandleHeightDp(float heightDp, int iconCount) {
        float s = computeDrawerLayoutScale(heightDp, 1f, iconCount);
        return (DRAWER_ICON_SIZE_DP + DRAWER_PAD_V_DP * 2f) * s;
    }

    /**
     * Computes the {@code BottomEnd} bottom margin (dp) for the expanded {@code v} handle hit
     * target ({@code bottomDp - 3dp} at full scale).
     */
    public static float computeExpandedHandleBottomMarginDp(float heightDp, int iconCount) {
        float bottomDp = resolveDrawerBottomDp(heightDp, 1f);
        float s = computeDrawerLayoutScale(heightDp, 1f, iconCount);
        return Math.max(0f, bottomDp - DRAWER_HANDLE_HIT_OFFSET_DP * s);
    }

    /**
     * Computes the expanded tool slot hit-box height in dp ({@code 36dp} at full scale).
     */
    public static float computeExpandedSlotHeightDp(float heightDp, int iconCount) {
        float s = computeDrawerLayoutScale(heightDp, 1f, iconCount);
        return DRAWER_SLOT_HIT_H_DP * s;
    }

    /**
     * Computes the exact {@code BottomEnd} bottom margin (dp) for the {@code iconIndex}-th
     * expanded tool hit box so its vertical center matches {@link #computeDrawerIconRect} verbatim.
     */
    public static float computeExpandedSlotBottomMarginDp(float heightDp, int iconIndex, int iconCount) {
        if (iconIndex < 0 || iconIndex >= iconCount) {
            return 0f;
        }
        float bottomDp = resolveDrawerBottomDp(heightDp, 1f);
        float s = computeDrawerLayoutScale(heightDp, 1f, iconCount);
        float slotVisualBottomDp = bottomDp
                + (DRAWER_PAD_V_DP
                                + DRAWER_ICON_SIZE_DP
                                + DRAWER_DIVIDER_H_DP
                                + iconIndex * (DRAWER_ICON_SIZE_DP + DRAWER_ICON_GAP_DP))
                        * s;
        float extraHalfDp = (DRAWER_SLOT_HIT_H_DP - DRAWER_ICON_SIZE_DP) * 0.5f * s;
        return Math.max(0f, slotVisualBottomDp - extraHalfDp);
    }

    /**
     * Computes the collapsed {@code ^} anchor bounds {@code [left, top, right, bottom]} in the
     * bottom-end corner of the preview host (bottom-right in LTR, bottom-left in RTL).
     */
    public static float[] computeDrawerAnchorRect(float width, float height, float density) {
        return computeDrawerAnchorRect(width, height, density, false);
    }

    public static float[] computeDrawerAnchorRect(float width, float height, float density, boolean rtl) {
        float d = density > 0f ? density : 1f;
        float sizeDp = resolveDrawerCollapsedSizeDp(height, d);
        float size = sizeDp * d;
        float rightDp = resolveDrawerRightDp(height, d);
        float bottomDp = resolveDrawerBottomDp(height, d);
        float minH = (bottomDp + sizeDp + DRAWER_TOP_CLEARANCE_DP) * d;
        if (width < size * 2f || height < minH) {
            return new float[0];
        }
        float bottom = height - bottomDp * d;
        if (rtl) {
            float left = rightDp * d;
            return new float[] {left, bottom - size, left + size, bottom};
        }
        float right = width - rightDp * d;
        return new float[] {right - size, bottom - size, right, bottom};
    }

    /**
     * Computes the uniform vertical scale factor ({@code 0.40..1.0} on {@code <=260dp} cover
     * viewfinders, {@code 0.55..1.0} above) so the expanded capsule clears the top-right Zoom pill
     * ({@code topClearance = 68dp}) without clipping.
     */
    public static float computeDrawerLayoutScale(float height, float density, int iconCount) {
        if (iconCount <= 0) {
            return 1f;
        }
        float d = density > 0f ? density : 1f;
        float unscaledFullH = (DRAWER_PAD_V_DP * 2f
                        + iconCount * DRAWER_ICON_SIZE_DP
                        + Math.max(0, iconCount - 1) * DRAWER_ICON_GAP_DP
                        + DRAWER_DIVIDER_H_DP
                        + DRAWER_ICON_SIZE_DP)
                * d;
        float bottomDp = resolveDrawerBottomDp(height, d);
        float maxH = height - (bottomDp + DRAWER_TOP_CLEARANCE_DP) * d;
        if (unscaledFullH <= 0f || unscaledFullH <= maxH) {
            return 1f;
        }
        float minScale = isCompactViewfinder(height, d) ? DRAWER_COMPACT_MIN_SCALE : DRAWER_NORMAL_MIN_SCALE;
        return Math.max(minScale, maxH / unscaledFullH);
    }

    /**
     * Computes the animated vertical capsule bounds {@code [left, top, right, bottom]} growing
     * upward from the bottom-end anchor as {@code progress} moves {@code 0 -> 1}.
     */
    public static float[] computeDrawerCapsuleRect(float width, float height, float density,
            int iconCount, float progress) {
        return computeDrawerCapsuleRect(width, height, density, iconCount, progress, false);
    }

    public static float[] computeDrawerCapsuleRect(float width, float height, float density, int iconCount,
            float progress, boolean rtl) {
        if (iconCount <= 0) {
            return new float[0];
        }
        float[] anchor = computeDrawerAnchorRect(width, height, density, rtl);
        if (anchor.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float p = Math.max(0f, Math.min(1f, progress));
        float s = computeDrawerLayoutScale(height, d, iconCount);
        float collapsedW = resolveDrawerCollapsedSizeDp(height, d) * d;
        float collapsedH = collapsedW;
        float fullW = s < 0.999f
                ? Math.max(DRAWER_COMPACT_MIN_W_DP * d, DRAWER_CAPSULE_W_DP * d * s)
                : DRAWER_CAPSULE_W_DP * d;
        float padV = DRAWER_PAD_V_DP * d * s;
        float iconSize = DRAWER_ICON_SIZE_DP * d * s;
        float iconGap = DRAWER_ICON_GAP_DP * d * s;
        float dividerH = DRAWER_DIVIDER_H_DP * d * s;
        float fullH = Math.max(collapsedH,
                padV * 2f + iconCount * iconSize + Math.max(0, iconCount - 1) * iconGap + dividerH + iconSize);

        float curW = collapsedW + (fullW - collapsedW) * p;
        float curH = collapsedH + (fullH - collapsedH) * p;
        float cx = (anchor[0] + anchor[2]) * 0.5f;
        float minEdge = DRAWER_EDGE_MIN_MARGIN_DP * d;
        if (rtl) {
            if (cx - curW * 0.5f < minEdge) {
                cx = minEdge + curW * 0.5f;
            }
        } else {
            float maxRight = width - minEdge;
            if (cx + curW * 0.5f > maxRight) {
                cx = maxRight - curW * 0.5f;
            }
        }
        float bottom = anchor[3];
        return new float[] {cx - curW * 0.5f, bottom - curH, cx + curW * 0.5f, bottom};
    }

    /**
     * Computes the {@code iconIndex}-th tool slot bounds {@code [left, top, right, bottom]} inside
     * the expanded vertical capsule ({@code iconIndex = 0} sits directly above the bottom divider
     * and {@code v} handle; higher indices stack upward).
     */
    public static float[] computeDrawerIconRect(float width, float height, float density, int iconIndex,
            int iconCount, float progress) {
        return computeDrawerIconRect(width, height, density, iconIndex, iconCount, progress, false);
    }

    public static float[] computeDrawerIconRect(float width, float height, float density, int iconIndex, int iconCount,
            float progress, boolean rtl) {
        if (iconIndex < 0 || iconIndex >= iconCount) {
            return new float[0];
        }
        float[] capsule = computeDrawerCapsuleRect(width, height, density, iconCount, progress, rtl);
        if (capsule.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float s = computeDrawerLayoutScale(height, d, iconCount);
        float padV = DRAWER_PAD_V_DP * d * s;
        float iconSize = DRAWER_ICON_SIZE_DP * d * s;
        float iconGap = DRAWER_ICON_GAP_DP * d * s;
        int distFromTopIdx = (iconCount - 1) - iconIndex;
        float top = capsule[1] + padV + distFromTopIdx * (iconSize + iconGap);
        float cx = (capsule[0] + capsule[2]) * 0.5f;
        return new float[] {cx - iconSize * 0.5f, top, cx + iconSize * 0.5f, top + iconSize};
    }

    /** Computes the bottom {@code ^} / {@code v} chevron handle slot inside the vertical capsule. */
    static float[] computeDrawerHandleRect(float width, float height, float density, int iconCount, float progress) {
        return computeDrawerHandleRect(width, height, density, iconCount, progress, false);
    }

    static float[] computeDrawerHandleRect(float width, float height, float density, int iconCount,
            float progress, boolean rtl) {
        float[] capsule = computeDrawerCapsuleRect(width, height, density, iconCount, progress, rtl);
        if (capsule.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float p = Math.max(0f, Math.min(1f, progress));
        float s = computeDrawerLayoutScale(height, d, iconCount);
        float collapsedSize = resolveDrawerCollapsedSizeDp(height, d) * d;
        float expandedSize = DRAWER_ICON_SIZE_DP * d * s;
        float size = collapsedSize + (expandedSize - collapsedSize) * p;
        float padB = DRAWER_PAD_V_DP * d * s * p;
        float bottom = capsule[3] - padB;
        float cx = (capsule[0] + capsule[2]) * 0.5f;
        return new float[] {cx - size * 0.5f, bottom - size, cx + size * 0.5f, bottom};
    }

    /** Pure cubic ease-out animation progress helper (respects Reduce Motion). */
    static float computeAnimatedProgress(float from, float to, long startMs, long nowMs, boolean animatorsEnabled) {
        if (!animatorsEnabled || startMs <= 0L) {
            return to;
        }
        long elapsed = nowMs - startMs;
        if (elapsed <= 0L) {
            return from;
        }
        if (elapsed >= DRAWER_ANIM_MS) {
            return to;
        }
        float t = Math.max(0f, Math.min(1f, (float) elapsed / (float) DRAWER_ANIM_MS));
        float inv = 1f - t;
        float eased = 1f - inv * inv * inv;
        return from + (to - from) * eased;
    }

    /** Cycles composition grid styles: {@code thirds -> grid4 -> golden -> crosshair -> thirds}. */
    public static String cycleNextGridStyle(String current) {
        String normalized = normalizeGridStyle(current);
        for (int i = 0; i < STYLE_ORDER.length; i++) {
            if (STYLE_ORDER[i].equals(normalized)) {
                return STYLE_ORDER[(i + 1) % STYLE_ORDER.length];
            }
        }
        return STYLE_THIRDS;
    }

    public static String normalizeGridStyle(String raw) {
        if (STYLE_GRID4.equals(raw) || STYLE_GOLDEN.equals(raw) || STYLE_CROSSHAIR.equals(raw)) {
            return raw;
        }
        return STYLE_THIRDS;
    }

    static String formatGridStyleLabel(String style) {
        String resolved = normalizeGridStyle(style);
        if (STYLE_GRID4.equals(resolved)) {
            return "4\u00D74 Grid";
        }
        if (STYLE_GOLDEN.equals(resolved)) {
            return "Golden Ratio";
        }
        if (STYLE_CROSSHAIR.equals(resolved)) {
            return "Crosshair";
        }
        return "Rule of Thirds";
    }

    static String formatGridStyleLabelLocalized(String style) {
        String resolved = normalizeGridStyle(style);
        if (STYLE_GRID4.equals(resolved)) {
            return LocketStrings.t("locket.grid_4x4");
        }
        if (STYLE_GOLDEN.equals(resolved)) {
            return LocketStrings.t("locket.golden_ratio");
        }
        if (STYLE_CROSSHAIR.equals(resolved)) {
            return LocketStrings.t("locket.crosshair");
        }
        return LocketStrings.t("locket.rule_of_thirds");
    }

    /** Computes guide line endpoints {@code [x0, y0, x1, y1, ...]} for a viewport. */
    public static float[] computeGuideSegments(String style, float width, float height) {
        if (width <= 0f || height <= 0f) {
            return new float[0];
        }
        String resolved = normalizeGridStyle(style);
        if (STYLE_GRID4.equals(resolved)) {
            return new float[] {
                width * 0.25f,
                0f,
                width * 0.25f,
                height,
                width * 0.50f,
                0f,
                width * 0.50f,
                height,
                width * 0.75f,
                0f,
                width * 0.75f,
                height,
                0f,
                height * 0.25f,
                width,
                height * 0.25f,
                0f,
                height * 0.50f,
                width,
                height * 0.50f,
                0f,
                height * 0.75f,
                width,
                height * 0.75f,
            };
        }
        if (STYLE_GOLDEN.equals(resolved)) {
            float x1 = width * GOLDEN_LOWER;
            float x2 = width * GOLDEN_UPPER;
            float y1 = height * GOLDEN_LOWER;
            float y2 = height * GOLDEN_UPPER;
            return new float[] {
                x1, 0f, x1, height, x2, 0f, x2, height, 0f, y1, width, y1, 0f, y2, width, y2,
            };
        }
        if (STYLE_CROSSHAIR.equals(resolved)) {
            float cx = width * 0.5f;
            float cy = height * 0.5f;
            float arm = Math.min(width, height) * 0.14f;
            float gap = Math.min(width, height) * 0.025f;
            return new float[] {
                cx - arm, cy, cx - gap, cy, cx + gap, cy, cx + arm, cy, cx, cy - arm, cx, cy - gap, cx, cy + gap, cx,
                cy + arm,
            };
        }
        float x1 = width / 3f;
        float x2 = width * 2f / 3f;
        float y1 = height / 3f;
        float y2 = height * 2f / 3f;
        return new float[] {
            x1, 0f, x1, height, x2, 0f, x2, height, 0f, y1, width, y1, 0f, y2, width, y2,
        };
    }

    /** Cycles timer presets: {@code 0 -> 3 -> 5 -> 10 -> 0}. */
    public static int cycleNextTimerSec(int currentSec) {
        for (int stop : TIMER_STOPS) {
            if (stop > currentSec) {
                return stop;
            }
        }
        return 0;
    }

    /** Long-press toggle for timer: {@code >0 -> 0}, {@code 0 -> lastNonZero} (default {@code 3}). */
    public static int toggleTimerHoldSec(int currentSec, int lastNonZero) {
        if (currentSec > 0) {
            return 0;
        }
        return (lastNonZero == 3 || lastNonZero == 5 || lastNonZero == 10) ? lastNonZero : 3;
    }

    // =========================================================================
    // Settings Persistence & Interactive Action Handlers
    // =========================================================================

    private static void toggleExpanded(boolean expanded) {
        if (drawerExpanded == expanded) {
            return;
        }
        drawerExpanded = expanded;
        performSafeHaptic(HapticFeedbackConstants.KEYBOARD_TAP);
        LocketComposeBridge.notifyCameraChanged();
    }

    private static void handleTap(int btn) {
        Activity activity = resolveActiveActivity();
        Context ctx = activity;
        if (btn == BTN_GRID) {
            boolean next = !LocketSettings.CAMERA_GRID_OVERLAY.get();
            LocketSettings.CAMERA_GRID_OVERLAY.set(ctx, next);
            performSafeHaptic(HapticFeedbackConstants.KEYBOARD_TAP);
            refresh();
        } else if (btn == BTN_LEVEL_LINE) {
            LocketSettings.LEVEL_LINE.set(ctx, !LocketSettings.LEVEL_LINE.get());
            LocketLevelLine.apply(activity);
            performSafeHaptic(HapticFeedbackConstants.KEYBOARD_TAP);
            refresh();
        } else if (btn == BTN_TIMER) {
            int current = currentTimerSecondsLive();
            int next = cycleNextTimerSec(current);
            applyTimerSelection(activity, next, HapticFeedbackConstants.KEYBOARD_TAP);
        } else if (btn == BTN_MIC) {
            boolean currentlyEnabled = LocketSettings.MICROPHONE.get();
            boolean hasPerm = refreshMicPermissionCache(ctx);
            if (!currentlyEnabled) {
                LocketSettings.MICROPHONE.set(ctx, true);
                if (isAlive(activity)) {
                    LocketMicrophone.requestIfNeeded(activity, true);
                }
                showSafeToast(
                        ctx,
                        hasPerm
                                ? LocketStrings.t("locket.mic_on_next_video_records_audio")
                                : LocketStrings.t("locket.grant_microphone_permission_to_record_audio"));
            } else if (!hasPerm) {
                if (isAlive(activity)) {
                    LocketMicrophone.requestIfNeeded(activity, true);
                }
                showSafeToast(ctx, LocketStrings.t("locket.grant_microphone_permission_to_record_audio"));
            } else {
                LocketSettings.MICROPHONE.set(ctx, false);
                showSafeToast(ctx, LocketStrings.t("locket.mic_off_next_video_is_silent"));
            }
            performSafeHaptic(HapticFeedbackConstants.KEYBOARD_TAP);
            LocketComposeBridge.notifyCameraChanged();
        } else if (btn == BTN_DUAL) {
            toggleExpanded(false);
            LocketDualCamera.open(activity);
        } else if (btn == BTN_DRAFTS) {
            toggleExpanded(false);
            if (isAlive(activity)) {
                LocketDraftDialog.show(activity, () -> {
                    LocketDraftOverlay.refresh(activity);
                    refresh();
                });
            }
        }
    }

    private static void handleLongPress(int btn) {
        Activity activity = resolveActiveActivity();
        Context ctx = activity;
        if (btn == BTN_GRID) {
            String next = cycleNextGridStyle(currentGridStyle);
            saveGridStyle(ctx, next);
            if (!LocketSettings.CAMERA_GRID_OVERLAY.get()) {
                LocketSettings.CAMERA_GRID_OVERLAY.set(ctx, true);
            }
            performSafeHaptic(HapticFeedbackConstants.LONG_PRESS);
            showSafeToast(ctx, LocketStrings.t("locket.grid_s", formatGridStyleLabelLocalized(next)));
            refresh();
        } else if (btn == BTN_TIMER) {
            int current = currentTimerSecondsLive();
            int last = LocketSettings.TIMER_SECONDS.get();
            int next = toggleTimerHoldSec(current, last);
            applyTimerSelection(activity, next, HapticFeedbackConstants.LONG_PRESS);
        }
    }

    private static void handleTimerBadgeTap() {
        Activity activity = resolveActiveActivity();
        int current = currentTimerSecondsLive();
        int next = cycleNextTimerSec(current);
        applyTimerSelection(activity, next, HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private static void handleTimerBadgeLongPress() {
        Activity activity = resolveActiveActivity();
        applyTimerSelection(activity, 0, HapticFeedbackConstants.LONG_PRESS);
    }

    private static void applyTimerSelection(Activity activity, int nextSec, int hapticConstant) {
        Context ctx = activity;
        if (nextSec <= 0) {
            LocketSettings.CAMERA_TIMER_ENABLED.set(ctx, false);
            LocketTimer.cancelCountdown(activity);
        } else {
            LocketSettings.TIMER_SECONDS.set(ctx, nextSec);
            LocketSettings.CAMERA_TIMER_ENABLED.set(ctx, true);
        }
        if (isAlive(activity)) {
            LocketTimer.apply(activity);
            LocketTimer.refresh(activity);
        }
        performSafeHaptic(hapticConstant);
        LocketComposeBridge.notifyCameraChanged();
    }

    private static void loadGridStyleIfNeeded() {
        if (gridStyleLoaded) {
            return;
        }
        gridStyleLoaded = true;
        try {
            SharedPreferences prefs = LocketPreferences.get();
            if (prefs != null) {
                currentGridStyle = normalizeGridStyle(prefs.getString(PREF_GRID_STYLE, STYLE_THIRDS));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void saveGridStyle(Context context, String style) {
        String normalized = normalizeGridStyle(style);
        currentGridStyle = normalized;
        gridStyleLoaded = true;
        try {
            if (context != null) {
                LocketPreferences.init(context);
            }
            SharedPreferences prefs = LocketPreferences.get();
            if (prefs != null) {
                prefs.edit().putString(PREF_GRID_STYLE, normalized).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int currentTimerSecondsLive() {
        if (!LocketSettings.CAMERA_TIMER_ENABLED.isApplied() || !LocketSettings.CAMERA_TIMER_ENABLED.get()) {
            return 0;
        }
        int sec = LocketSettings.TIMER_SECONDS.get();
        return sec > 0 ? sec : 0;
    }

    private static boolean refreshMicPermissionCache(Context context) {
        if (context == null) {
            return cachedMicPermissionGranted;
        }
        boolean granted = false;
        try {
            granted =
                    context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
        }
        cachedMicPermissionGranted = granted;
        micPermissionCached = true;
        return granted;
    }

    private static boolean hasMicPermission(Context context) {
        if (micPermissionCached) {
            return cachedMicPermissionGranted;
        }
        return refreshMicPermissionCache(context);
    }

    private static boolean isMicEffectivelyOn(Context context) {
        return LocketSettings.MICROPHONE.get() && hasMicPermission(context);
    }

    private static void resetDrawerImmediate() {
        drawerExpanded = false;
    }

    private static boolean areAnimatorsEnabledSafe() {
        try {
            return ValueAnimator.areAnimatorsEnabled();
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    private static void performSafeHaptic(int feedbackConstant) {
        if (LocketSettings.DISABLE_HAPTICS.isActive()) {
            return;
        }
        Activity activity = resolveActiveActivity();
        if (!isAlive(activity) || activity.getWindow() == null) {
            return;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                decor.performHapticFeedback(feedbackConstant);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void showSafeToast(Context context, String message) {
        if (context == null || message == null) {
            return;
        }
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
        }
    }

    private static boolean isAlive(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static boolean isRtl(Context context) {
        if (context == null) {
            return false;
        }
        try {
            if (context.getResources() != null && context.getResources().getConfiguration() != null) {
                return context.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            }
        } catch (RuntimeException ignored) {
        }
        return false;
    }

    private static int withAlpha(int argb, float factor) {
        int baseAlpha = (argb >>> 24) & 0xff;
        int scaled = Math.max(0, Math.min(255, Math.round(baseAlpha * factor)));
        return (scaled << 24) | (argb & 0x00FFFFFF);
    }

    private static DrawerRenderer renderer() {
        DrawerRenderer r = cachedRenderer;
        if (r == null) {
            r = new DrawerRenderer();
            cachedRenderer = r;
        }
        return r;
    }

    // =========================================================================
    // Zero-Allocation Hardware Canvas Renderer (invoked inside Compose drawBehind)
    // =========================================================================

    private static final class DrawerRenderer {

        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capsuleStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint btnFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint btnStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint btnIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint btnTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final RectF scratchRectF = new RectF();
        private volatile boolean paintsInitialized;
        private volatile boolean typefaceLoaded;

        private void ensurePaints(Context context) {
            if (!paintsInitialized) {
                paintsInitialized = true;
                linePaint.setStyle(Paint.Style.STROKE);
                linePaint.setStrokeCap(Paint.Cap.SQUARE);

                shadowPaint.setStyle(Paint.Style.STROKE);
                shadowPaint.setStrokeCap(Paint.Cap.SQUARE);

                capsuleFillPaint.setStyle(Paint.Style.FILL);
                capsuleStrokePaint.setStyle(Paint.Style.STROKE);

                dividerPaint.setStyle(Paint.Style.STROKE);
                dividerPaint.setStrokeCap(Paint.Cap.ROUND);
                dividerPaint.setColor(COLOR_DRAWER_DIVIDER);

                btnFillPaint.setStyle(Paint.Style.FILL);
                btnStrokePaint.setStyle(Paint.Style.STROKE);

                btnIconPaint.setStyle(Paint.Style.STROKE);
                btnIconPaint.setStrokeCap(Paint.Cap.ROUND);
                btnIconPaint.setStrokeJoin(Paint.Join.ROUND);

                btnTextPaint.setTextAlign(Paint.Align.CENTER);

                dotFillPaint.setStyle(Paint.Style.FILL);
                dotFillPaint.setColor(COLOR_BTN_ICON_ON);

                dotRingPaint.setStyle(Paint.Style.STROKE);
                dotRingPaint.setColor(COLOR_DOT_OUTLINE);
            }
            if (!typefaceLoaded && context != null) {
                typefaceLoaded = true;
                try {
                    Typeface tf = LocketFonts.resolveUiTypeface(context, LocketFonts.WEIGHT_BOLD);
                    btnTextPaint.setTypeface(tf != null ? tf : Typeface.DEFAULT_BOLD);
                } catch (Throwable ignored) {
                    btnTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
                }
            }
        }

        private float spToPx(Context context, float sp, float density, float maxFontScale) {
            if (context != null) {
                try {
                    if (context.getResources() != null) {
                        DisplayMetrics dm = context.getResources().getDisplayMetrics();
                        float px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, dm);
                        float cap = sp * density * maxFontScale;
                        return Math.min(px, cap);
                    }
                } catch (RuntimeException ignored) {
                }
            }
            return sp * density;
        }

        void drawCustomGridGuides(Canvas canvas, float w, float h, float density, String style) {
            if (w <= 0f || h <= 0f) {
                return;
            }
            float d = density > 0f ? density : 1f;
            ensurePaints(null);
            float[] lines = computeGuideSegments(style, w, h);
            if (lines.length < 4) {
                return;
            }
            int whiteAlpha = 0x66;
            int shadowAlpha = Math.max(12, Math.round(whiteAlpha * 0.45f));
            shadowPaint.setColor(shadowAlpha << 24);
            shadowPaint.setStrokeWidth(Math.max(2f, 2.0f * d));
            linePaint.setColor((whiteAlpha << 24) | 0x00FFFFFF);
            linePaint.setStrokeWidth(Math.max(1f, 1.0f * d));
            canvas.drawLines(lines, shadowPaint);
            canvas.drawLines(lines, linePaint);
        }

        void drawCollapsibleDrawer(Canvas canvas, float width, float height, float density, Context context,
                int[] visibleIcons, boolean gridEnabled, boolean levelLineEnabled, String style, float rawProgress) {
            if (width <= 0f || height <= 0f || visibleIcons == null || visibleIcons.length == 0) {
                return;
            }
            float d = density > 0f ? density : 1f;
            float progress = Math.max(0f, Math.min(1f, rawProgress));
            boolean rtl = isRtl(context);
            ensurePaints(context);

            float[] capsule = computeDrawerCapsuleRect(width, height, d, visibleIcons.length, progress, rtl);
            if (capsule.length < 4) {
                return;
            }
            float radius = (capsule[2] - capsule[0]) * 0.5f;
            float[] handleRect = computeDrawerHandleRect(width, height, d, visibleIcons.length, progress, rtl);
            if (handleRect.length < 4) {
                return;
            }
            float handleCx = (handleRect[0] + handleRect[2]) * 0.5f;
            float handleCy = (handleRect[1] + handleRect[3]) * 0.5f;
            boolean anyActive = hasAnyActiveToolLive(visibleIcons);

            canvas.save();

            // Capsule fill: collapsed 0x33000000 -> expanded 0xB3000000
            scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
            int collapsedAlpha = COLOR_DRAWER_BG_COLLAPSED >>> 24;
            int expandedAlpha = COLOR_DRAWER_BG_EXPANDED >>> 24;
            int bgAlpha = Math.round(collapsedAlpha + (expandedAlpha - collapsedAlpha) * progress);
            capsuleFillPaint.setColor(bgAlpha << 24);
            canvas.drawRoundRect(scratchRectF, radius, radius, capsuleFillPaint);

            // Capsule border: no stroke idle collapsed; 1.15dp gold rim if active collapsed; 1dp 0x3DFFFFFF expanded
            boolean goldRimCollapsed = anyActive && progress < 0.5f;
            if (goldRimCollapsed || progress > 0.01f) {
                float strokeW = (goldRimCollapsed ? 1.15f : 1.0f) * d;
                capsuleStrokePaint.setStrokeWidth(strokeW);
                capsuleStrokePaint.setColor(
                        goldRimCollapsed ? COLOR_BTN_STROKE_ON : withAlpha(COLOR_DRAWER_STROKE, progress));
                float halfStroke = strokeW * 0.5f;
                scratchRectF.set(capsule[0] + halfStroke, capsule[1] + halfStroke,
                        capsule[2] - halfStroke, capsule[3] - halfStroke);
                canvas.drawRoundRect(scratchRectF, radius - halfStroke, radius - halfStroke, capsuleStrokePaint);
            }

            // Clipped interior tool slots + hairline divider
            if (progress > 0.05f) {
                float iconAlpha = Math.max(0f, Math.min(1f, (progress - 0.12f) / 0.88f));
                canvas.save();
                clipPath.reset();
                scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
                clipPath.addRoundRect(scratchRectF, radius, radius, Path.Direction.CW);
                canvas.clipPath(clipPath);

                int timerSec = currentTimerSecondsLive();
                boolean micEffectiveOn = isMicEffectivelyOn(context);
                int draftCount = LocketDraftStore.getDraftCountFast();

                for (int i = 0; i < visibleIcons.length; i++) {
                    float[] slot = computeDrawerIconRect(width, height, d, i, visibleIcons.length, progress, rtl);
                    if (slot.length == 4) {
                        int iconId = visibleIcons[i];
                        if (iconId == BTN_GRID) {
                            drawDrawerGridItem(canvas, slot, d, gridEnabled, style, iconAlpha);
                        } else if (iconId == BTN_LEVEL_LINE) {
                            drawDrawerLevelLineItem(canvas, slot, d, levelLineEnabled, iconAlpha);
                        } else if (iconId == BTN_TIMER) {
                            drawDrawerTimerItem(canvas, slot, d, context, timerSec, iconAlpha);
                        } else if (iconId == BTN_MIC) {
                            drawDrawerMicItem(canvas, slot, d, micEffectiveOn, iconAlpha);
                        } else if (iconId == BTN_DRAFTS) {
                            drawDrawerDraftsItem(canvas, slot, d, context, draftCount, iconAlpha);
                        } else if (iconId == BTN_DUAL) {
                            drawDrawerDualItem(canvas, slot, d, iconAlpha);
                        }
                    }
                }

                float s = computeDrawerLayoutScale(height, d, visibleIcons.length);
                float divY = capsule[3] - (DRAWER_PAD_V_DP + DRAWER_ICON_SIZE_DP + DRAWER_DIVIDER_H_DP * 0.5f) * d * s;
                float divHalfW = 8.5f * d * s;
                dividerPaint.setStrokeWidth(1.0f * d);
                dividerPaint.setAlpha(Math.round(0x2E * iconAlpha));
                canvas.drawLine(handleCx - divHalfW, divY, handleCx + divHalfW, divY, dividerPaint);

                canvas.restore();
            }

            // Morphing '^' -> 'v' chevron (rotates 180 deg smoothly with progress)
            canvas.save();
            float collapsedScale = resolveDrawerCollapsedSizeDp(height, d) / BTN_SIZE_DP;
            float expandedScale = computeDrawerLayoutScale(height, d, visibleIcons.length);
            float chevLayoutScale = collapsedScale + (expandedScale - collapsedScale) * progress;
            if (chevLayoutScale < 0.999f) {
                canvas.scale(chevLayoutScale, chevLayoutScale, handleCx, handleCy);
            }
            canvas.rotate(180f * progress, handleCx, handleCy);
            btnIconPaint.setColor(COLOR_CHEVRON);
            btnIconPaint.setStrokeWidth(1.85f * d);
            float chevW = 5.2f * d;
            float chevH = 3.2f * d;
            canvas.drawLine(handleCx - chevW, handleCy + chevH * 0.5f, handleCx, handleCy - chevH * 0.7f, btnIconPaint);
            canvas.drawLine(handleCx, handleCy - chevH * 0.7f, handleCx + chevW, handleCy + chevH * 0.5f, btnIconPaint);
            canvas.restore();

            // Active top-start gold indicator dot on collapsed '^' circle
            if (anyActive && progress < 0.35f) {
                float dotAlpha = 1f - (progress / 0.35f);
                float dotR = 3.0f * d * collapsedScale;
                float dotOffset = 5.5f * d * collapsedScale;
                float dotCx = rtl ? capsule[2] - dotOffset : capsule[0] + dotOffset;
                float dotCy = capsule[1] + dotOffset;
                dotRingPaint.setStrokeWidth(1.4f * d);
                dotRingPaint.setAlpha(Math.round(0xD9 * dotAlpha));
                dotFillPaint.setColor(COLOR_BTN_ICON_ON);
                dotFillPaint.setAlpha(Math.round(0xFF * dotAlpha));
                canvas.drawCircle(dotCx, dotCy, dotR + 0.7f * d, dotRingPaint);
                canvas.drawCircle(dotCx, dotCy, dotR, dotFillPaint);
            }

            canvas.restore();
        }

        void drawActiveTimerBadge(Canvas canvas, float width, float height, float density, Context context,
                int timerSec, boolean filmButtonVisible) {
            if (width <= 0f || height <= 0f || timerSec <= 0) {
                return;
            }
            float d = density > 0f ? density : 1f;
            ensurePaints(context);

            float[] rect = computeTimerBadgeRect(width, height, d, timerSec, filmButtonVisible, isRtl(context));
            if (rect.length < 4) {
                return;
            }
            float badgeW = rect[2] - rect[0];
            float badgeH = rect[3] - rect[1];
            float radius = badgeH * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            float scale = badgeH / (BTN_SIZE_DP * d);

            // Translucent dark scrim (0xB3000000 -> >=4.9:1 WCAG AA contrast even over white sky)
            scratchRectF.set(rect[0], rect[1], rect[2], rect[3]);
            capsuleFillPaint.setColor(COLOR_DRAWER_BG_EXPANDED);
            canvas.drawRoundRect(scratchRectF, radius, radius, capsuleFillPaint);

            // Crisp 1.15dp gold border matching Locket's active camera accent
            float strokeW = 1.15f * d;
            capsuleStrokePaint.setStrokeWidth(strokeW);
            capsuleStrokePaint.setColor(COLOR_BTN_STROKE_ON);
            float halfStroke = strokeW * 0.5f;
            scratchRectF.set(rect[0] + halfStroke, rect[1] + halfStroke, rect[2] - halfStroke, rect[3] - halfStroke);
            canvas.drawRoundRect(scratchRectF, radius - halfStroke, radius - halfStroke, capsuleStrokePaint);

            // Vector stopwatch glyph + 4dp gap + bold duration label ("3s" / "5s" / "10s")
            String label = timerSec + "s";
            btnTextPaint.setColor(COLOR_BTN_ICON_ON);
            btnTextPaint.setTextSize(spToPx(context, 12.0f * scale, d, 1.15f));
            float textW = btnTextPaint.measureText(label);
            float iconBox = 13.0f * d * scale;
            float gap = 4.0f * d * scale;
            float contentW = iconBox + gap + textW;
            float contentStart = (rect[0] + rect[2]) * 0.5f - contentW * 0.5f;

            float iconCx = contentStart + iconBox * 0.5f;
            btnIconPaint.setColor(COLOR_BTN_ICON_ON);
            btnIconPaint.setStrokeWidth(1.35f * d * scale);
            float faceR = 4.6f * d * scale;
            float faceCy = cy + 0.9f * d * scale;
            canvas.drawCircle(iconCx, faceCy, faceR, btnIconPaint);
            float crownY = faceCy - faceR - 1.85f * d * scale;
            canvas.drawLine(iconCx - 1.8f * d * scale, crownY, iconCx + 1.8f * d * scale, crownY, btnIconPaint);
            canvas.drawLine(iconCx, crownY, iconCx, faceCy - faceR, btnIconPaint);
            canvas.drawLine(iconCx, faceCy, iconCx + 2.3f * d * scale, faceCy - 2.0f * d * scale, btnIconPaint);

            float textCx = contentStart + iconBox + gap + textW * 0.5f;
            Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
            float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(label, textCx, baseline, btnTextPaint);
        }

        private void scaleDrawerGlyphToSlot(Canvas canvas, float[] rect, float d, float cx, float cy) {
            float glyphScale = (rect[2] - rect[0]) / (DRAWER_ICON_SIZE_DP * d);
            if (glyphScale > 0f && glyphScale < 0.999f) {
                canvas.scale(glyphScale, glyphScale, cx, cy);
            }
        }

        private void drawDrawerDualItem(Canvas canvas, float[] rect, float d, float alphaFactor) {
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            float radius = (rect[2] - rect[0]) * 0.5f;
            canvas.save();
            float scale = 0.86f + 0.14f * alphaFactor;
            canvas.scale(scale, scale, cx, cy);
            btnFillPaint.setColor(withAlpha(COLOR_BTN_BG_OFF, alphaFactor));
            canvas.drawCircle(cx, cy, radius, btnFillPaint);
            btnStrokePaint.setColor(withAlpha(COLOR_BTN_STROKE_OFF, alphaFactor));
            btnStrokePaint.setStrokeWidth(0.9f * d);
            canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
            scaleDrawerGlyphToSlot(canvas, rect, d, cx, cy);
            btnIconPaint.setColor(withAlpha(COLOR_BTN_ICON_OFF, alphaFactor));
            btnIconPaint.setStrokeWidth(1.3f * d);
            scratchRectF.set(cx - 7f * d, cy - 7f * d, cx + 7f * d, cy + 7f * d);
            canvas.drawRoundRect(scratchRectF, 2.4f * d, 2.4f * d, btnIconPaint);
            scratchRectF.set(cx - 4.6f * d, cy - 4.6f * d, cx - 0.2f * d, cy - 0.2f * d);
            canvas.drawRoundRect(scratchRectF, 1.2f * d, 1.2f * d, btnIconPaint);
            canvas.restore();
        }

        private void drawDrawerLevelLineItem(Canvas canvas, float[] rect, float d, boolean enabled,
                float alphaFactor) {
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            canvas.save();
            drawDrawerToggleChrome(canvas, rect, d, cx, cy, enabled, alphaFactor);
            int color = withAlpha(enabled ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor);
            btnIconPaint.setColor(color);
            btnIconPaint.setStrokeWidth(1.2f * d);
            canvas.drawLine(cx - 7f * d, cy, cx - 3.5f * d, cy, btnIconPaint);
            canvas.drawLine(cx + 3.5f * d, cy, cx + 7f * d, cy, btnIconPaint);
            btnFillPaint.setColor(color);
            canvas.drawCircle(cx, cy, 1.7f * d, enabled ? btnFillPaint : btnIconPaint);
            canvas.restore();
        }

        private void drawDrawerToggleChrome(Canvas canvas, float[] rect, float d, float cx, float cy,
                boolean enabled, float alphaFactor) {
            float radius = (rect[2] - rect[0]) * 0.5f;
            float scale = 0.86f + 0.14f * alphaFactor;
            canvas.scale(scale, scale, cx, cy);
            btnFillPaint.setColor(withAlpha(enabled ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
            canvas.drawCircle(cx, cy, radius, btnFillPaint);
            btnStrokePaint.setColor(withAlpha(enabled ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
            btnStrokePaint.setStrokeWidth((enabled ? 1.15f : 0.9f) * d);
            canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
            scaleDrawerGlyphToSlot(canvas, rect, d, cx, cy);
        }

        private void drawDrawerGridItem(Canvas canvas, float[] rect, float d, boolean gridEnabled,
                String style, float alphaFactor) {
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            canvas.save();
            drawDrawerToggleChrome(canvas, rect, d, cx, cy, gridEnabled, alphaFactor);

            float halfIcon = 6.6f * d;
            float left = cx - halfIcon;
            float top = cy - halfIcon;
            float right = cx + halfIcon;
            float bottom = cy + halfIcon;

            btnIconPaint.setColor(withAlpha(gridEnabled ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
            btnIconPaint.setStrokeWidth(1.3f * d);

            String resolved = normalizeGridStyle(style);
            if (STYLE_CROSSHAIR.equals(resolved)) {
                float gap = 2.0f * d;
                canvas.drawLine(left, cy, cx - gap, cy, btnIconPaint);
                canvas.drawLine(cx + gap, cy, right, cy, btnIconPaint);
                canvas.drawLine(cx, top, cx, cy - gap, btnIconPaint);
                canvas.drawLine(cx, cy + gap, cx, bottom, btnIconPaint);
            } else {
                float r = 2.0f * d;
                scratchRectF.set(left, top, right, bottom);
                canvas.drawRoundRect(scratchRectF, r, r, btnIconPaint);
                float span = right - left;
                if (STYLE_GRID4.equals(resolved)) {
                    for (int i = 1; i <= 3; i++) {
                        float f = i * 0.25f;
                        canvas.drawLine(left + span * f, top, left + span * f, bottom, btnIconPaint);
                        canvas.drawLine(left, top + span * f, right, top + span * f, btnIconPaint);
                    }
                } else if (STYLE_GOLDEN.equals(resolved)) {
                    canvas.drawLine(left + span * GOLDEN_LOWER, top, left + span * GOLDEN_LOWER, bottom, btnIconPaint);
                    canvas.drawLine(left + span * GOLDEN_UPPER, top, left + span * GOLDEN_UPPER, bottom, btnIconPaint);
                    canvas.drawLine(left, top + span * GOLDEN_LOWER, right, top + span * GOLDEN_LOWER, btnIconPaint);
                    canvas.drawLine(left, top + span * GOLDEN_UPPER, right, top + span * GOLDEN_UPPER, btnIconPaint);
                } else {
                    float t1 = span / 3f;
                    float t2 = span * 2f / 3f;
                    canvas.drawLine(left + t1, top, left + t1, bottom, btnIconPaint);
                    canvas.drawLine(left + t2, top, left + t2, bottom, btnIconPaint);
                    canvas.drawLine(left, top + t1, right, top + t1, btnIconPaint);
                    canvas.drawLine(left, top + t2, right, top + t2, btnIconPaint);
                }
            }

            canvas.restore();
        }

        private void drawDrawerTimerItem(Canvas canvas, float[] rect, float d, Context context,
                int timerSec, float alphaFactor) {
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            float radius = (rect[2] - rect[0]) * 0.5f;
            boolean active = timerSec > 0;

            canvas.save();
            float scale = 0.86f + 0.14f * alphaFactor;
            canvas.scale(scale, scale, cx, cy);

            btnFillPaint.setColor(withAlpha(active ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
            canvas.drawCircle(cx, cy, radius, btnFillPaint);

            btnStrokePaint.setColor(withAlpha(active ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
            btnStrokePaint.setStrokeWidth((active ? 1.15f : 0.9f) * d);
            canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
            scaleDrawerGlyphToSlot(canvas, rect, d, cx, cy);

            if (active) {
                String label = timerSec + "s";
                btnTextPaint.setColor(withAlpha(COLOR_BTN_ICON_ON, alphaFactor));
                btnTextPaint.setTextSize(spToPx(context, label.length() >= 3 ? 10.0f : 11.0f, d, 1.15f));
                Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
                float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(label, cx, baseline, btnTextPaint);
            } else {
                btnIconPaint.setColor(withAlpha(COLOR_BTN_ICON_OFF, alphaFactor));
                btnIconPaint.setStrokeWidth(1.4f * d);
                float faceR = 5.7f * d;
                float faceCy = cy + 1.0f * d;
                canvas.drawCircle(cx, faceCy, faceR, btnIconPaint);
                float crownY = faceCy - faceR - 2.2f * d;
                canvas.drawLine(cx - 2.1f * d, crownY, cx + 2.1f * d, crownY, btnIconPaint);
                canvas.drawLine(cx, crownY, cx, faceCy - faceR, btnIconPaint);
                canvas.drawLine(cx, faceCy, cx + 2.8f * d, faceCy - 2.4f * d, btnIconPaint);
            }

            canvas.restore();
        }

        private void drawDrawerMicItem(Canvas canvas, float[] rect, float d, boolean micEnabled, float alphaFactor) {
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            float radius = (rect[2] - rect[0]) * 0.5f;

            canvas.save();
            float scale = 0.86f + 0.14f * alphaFactor;
            canvas.scale(scale, scale, cx, cy);

            btnFillPaint.setColor(withAlpha(micEnabled ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
            canvas.drawCircle(cx, cy, radius, btnFillPaint);

            btnStrokePaint.setColor(withAlpha(micEnabled ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
            btnStrokePaint.setStrokeWidth((micEnabled ? 1.15f : 0.9f) * d);
            canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
            scaleDrawerGlyphToSlot(canvas, rect, d, cx, cy);

            btnIconPaint.setColor(withAlpha(micEnabled ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
            btnIconPaint.setStrokeWidth(1.35f * d);

            // Microphone capsule
            float capHalfW = 2.3f * d;
            float capTop = cy - 6.2f * d;
            float capBottom = cy + 0.8f * d;
            scratchRectF.set(cx - capHalfW, capTop, cx + capHalfW, capBottom);
            canvas.drawRoundRect(scratchRectF, capHalfW, capHalfW, btnIconPaint);

            // U-shaped cradle arc
            float arcHalfW = 4.4f * d;
            float arcTop = cy - 3.6f * d;
            float arcBottom = cy + 3.2f * d;
            scratchRectF.set(cx - arcHalfW, arcTop, cx + arcHalfW, arcBottom);
            canvas.drawArc(scratchRectF, 0f, 180f, false, btnIconPaint);

            // Stand stem and base foot
            float footY = cy + 6.0f * d;
            canvas.drawLine(cx, arcBottom, cx, footY, btnIconPaint);
            canvas.drawLine(cx - 2.5f * d, footY, cx + 2.5f * d, footY, btnIconPaint);

            // Diagonal slash when muted or missing RECORD_AUDIO permission
            if (!micEnabled) {
                btnIconPaint.setStrokeWidth(1.45f * d);
                float slash = 5.6f * d;
                canvas.drawLine(cx - slash, cy - slash, cx + slash, cy + slash, btnIconPaint);
            }

            canvas.restore();
        }

        private void drawDrawerDraftsItem(Canvas canvas, float[] rect, float d, Context context,
                int draftCount, float alphaFactor) {
            float cx = (rect[0] + rect[2]) * 0.5f;
            float cy = (rect[1] + rect[3]) * 0.5f;
            float radius = (rect[2] - rect[0]) * 0.5f;
            boolean active = draftCount > 0;

            canvas.save();
            float scale = 0.86f + 0.14f * alphaFactor;
            canvas.scale(scale, scale, cx, cy);

            btnFillPaint.setColor(withAlpha(active ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
            canvas.drawCircle(cx, cy, radius, btnFillPaint);

            btnStrokePaint.setColor(withAlpha(active ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
            btnStrokePaint.setStrokeWidth((active ? 1.15f : 0.9f) * d);
            canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
            scaleDrawerGlyphToSlot(canvas, rect, d, cx, cy);

            // Crisp document/draft tray glyph
            btnIconPaint.setColor(withAlpha(active ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
            btnIconPaint.setStrokeWidth(1.35f * d);
            float docHalfW = 4.9f * d;
            float docHalfH = 5.8f * d;
            scratchRectF.set(cx - docHalfW, cy - docHalfH, cx + docHalfW, cy + docHalfH);
            canvas.drawRoundRect(scratchRectF, 1.8f * d, 1.8f * d, btnIconPaint);
            float lineL = cx - 2.6f * d;
            float lineR = cx + 2.6f * d;
            canvas.drawLine(lineL, cy - 1.9f * d, lineR, cy - 1.9f * d, btnIconPaint);
            canvas.drawLine(lineL, cy + 0.6f * d, lineR, cy + 0.6f * d, btnIconPaint);
            canvas.drawLine(lineL, cy + 3.1f * d, cx + 0.8f * d, cy + 3.1f * d, btnIconPaint);

            // Gold count pill badge when drafts are saved
            if (active) {
                String badgeLabel = draftCount > 99 ? "99+" : Integer.toString(draftCount);
                btnTextPaint.setTextSize(spToPx(context, 7.6f, d, 1.15f));
                float textW = btnTextPaint.measureText(badgeLabel);
                float badgeH = 10.8f * d;
                float badgeW = Math.max(badgeH, textW + 4.8f * d);
                float badgeCx = cx + 9.4f * d;
                float badgeCy = cy - 9.2f * d;
                float badgeR = badgeH * 0.5f;

                scratchRectF.set(badgeCx - badgeW * 0.5f, badgeCy - badgeH * 0.5f,
                        badgeCx + badgeW * 0.5f, badgeCy + badgeH * 0.5f);
                dotFillPaint.setColor(withAlpha(COLOR_BTN_ICON_ON, alphaFactor));
                canvas.drawRoundRect(scratchRectF, badgeR, badgeR, dotFillPaint);

                dotRingPaint.setStrokeWidth(1.0f * d);
                dotRingPaint.setAlpha(Math.round(0xD9 * alphaFactor));
                canvas.drawRoundRect(scratchRectF, badgeR, badgeR, dotRingPaint);

                btnTextPaint.setColor(withAlpha(COLOR_BADGE_TEXT, alphaFactor));
                Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
                float baseline = badgeCy - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(badgeLabel, badgeCx, baseline, btnTextPaint);
            }

            canvas.restore();
        }
    }
}
