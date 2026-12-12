/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixKeyMapper.java
// Java / Android API 26+ / Hardware Keyboard, Tablet, DeX & Bluetooth Remote Shortcut Mapper

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Locale;

/**
 * Hardware keyboard, Bluetooth remote &amp; DeX/tablet shortcut mapper for Netflix {@code PlayerActivity}.
 *
 * <p>Supported shortcuts (active only when no {@link EditText} has focus and App Lock is unlocked):</p>
 * <ul>
 *     <li>{@code J} / {@code DPAD_LEFT} — Seek backward by configured seek step</li>
 *     <li>{@code L} / {@code DPAD_RIGHT} — Seek forward by configured seek step</li>
 *     <li>{@code [} / {@code ]} — Step playback speed {@code -0.25x} / {@code +0.25x}</li>
 *     <li>{@code S} — Toggle Live Stats for Nerds HUD</li>
 *     <li>{@code T} — Toggle OLED Cinema Clock &amp; Battery badge</li>
 *     <li>{@code Z} — Cycle Granular Video Zoom ({@code Fit -> 110% -> 120% -> Fill})</li>
 *     <li>{@code B} — Save instant Scene Bookmark at current timecode</li>
 *     <li>{@code P} / {@code N} — Previous / Next external subtitle cue jump</li>
 *     <li>{@code A} — Auto-loop current external subtitle cue (or toggle A-B point)</li>
 *     <li>{@code X} — Open X0R Quick Toolbox</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class NetflixKeyMapper {

    public static final String ACTION_NONE = "none";
    public static final String ACTION_SEEK_BACK = "seek_back";
    public static final String ACTION_SEEK_FWD = "seek_fwd";
    public static final String ACTION_SPEED_DOWN = "speed_down";
    public static final String ACTION_SPEED_UP = "speed_up";
    public static final String ACTION_TOGGLE_HUD = "toggle_hud";
    public static final String ACTION_TOGGLE_CLOCK = "toggle_clock";
    public static final String ACTION_CYCLE_ZOOM = "cycle_zoom";
    public static final String ACTION_BOOKMARK = "bookmark";
    public static final String ACTION_PREV_CUE = "prev_cue";
    public static final String ACTION_NEXT_CUE = "next_cue";
    public static final String ACTION_LOOP_CUE = "loop_cue";
    public static final String ACTION_OPEN_TOOLBOX = "open_toolbox";

    private static final int[] ZOOM_CYCLE = {100, 110, 120, 0};

    private NetflixKeyMapper() {
    }

    public static String resolveShortcutAction(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_J:
            case KeyEvent.KEYCODE_DPAD_LEFT:
                return ACTION_SEEK_BACK;
            case KeyEvent.KEYCODE_L:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return ACTION_SEEK_FWD;
            case KeyEvent.KEYCODE_LEFT_BRACKET:
                return ACTION_SPEED_DOWN;
            case KeyEvent.KEYCODE_RIGHT_BRACKET:
                return ACTION_SPEED_UP;
            case KeyEvent.KEYCODE_S:
                return ACTION_TOGGLE_HUD;
            case KeyEvent.KEYCODE_T:
                return ACTION_TOGGLE_CLOCK;
            case KeyEvent.KEYCODE_Z:
                return ACTION_CYCLE_ZOOM;
            case KeyEvent.KEYCODE_B:
                return ACTION_BOOKMARK;
            case KeyEvent.KEYCODE_P:
                return ACTION_PREV_CUE;
            case KeyEvent.KEYCODE_N:
                return ACTION_NEXT_CUE;
            case KeyEvent.KEYCODE_A:
                return ACTION_LOOP_CUE;
            case KeyEvent.KEYCODE_X:
                return ACTION_OPEN_TOOLBOX;
            default:
                return ACTION_NONE;
        }
    }

    public static int computeNextZoomCycle(int currentZoomPct) {
        for (int i = 0; i < ZOOM_CYCLE.length; i++) {
            if (ZOOM_CYCLE[i] == currentZoomPct) {
                return ZOOM_CYCLE[(i + 1) % ZOOM_CYCLE.length];
            }
        }
        return ZOOM_CYCLE[0];
    }

    public static int computeSteppedSpeedX100(int currentSpeedX100, int deltaX100) {
        int maxX100 = Math.max(150, NetflixSettings.getSpeedSliderMaxX10() * 10);
        int next = currentSpeedX100 + deltaX100;
        return Math.max(50, Math.min(maxX100, next));
    }

    public static boolean onDispatchKeyEvent(Activity activity, KeyEvent event) {
        if (activity == null || event == null || NetflixAppLock.isLocked()) {
            return false;
        }
        if (!NetflixSettings.isApplied(NetflixPatchFeature.VOLUME_KEY_SEEK)
                || !NetflixSettings.isKeyboardShortcutsEnabled()) {
            return false;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) {
            return false;
        }
        if (event.isCtrlPressed() || event.isAltPressed() || event.isMetaPressed()) {
            return false;
        }
        // Never intercept typing when an input field has focus
        View focused = activity.getCurrentFocus();
        if (focused instanceof EditText) {
            return false;
        }

        String action = resolveShortcutAction(event.getKeyCode());
        if (ACTION_NONE.equals(action)) {
            return false;
        }
        return executeAction(activity, action);
    }

    private static boolean executeAction(Activity activity, String action) {
        int step = Math.max(3, NetflixSettings.getSeekStepSeconds());
        if (ACTION_SEEK_BACK.equals(action)) {
            return NetflixPlayerToolbox.seekRelativeSeconds(activity, -step);
        }
        if (ACTION_SEEK_FWD.equals(action)) {
            return NetflixPlayerToolbox.seekRelativeSeconds(activity, step);
        }
        if (ACTION_SPEED_DOWN.equals(action) || ACTION_SPEED_UP.equals(action)) {
            if (!NetflixSettings.isApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)) return false;
            int delta = ACTION_SPEED_UP.equals(action) ? 25 : -25;
            int nextX100 = computeSteppedSpeedX100(NetflixSettings.getPersistentSpeedX100(), delta);
            float spd = nextX100 / 100.0f;
            NetflixRuntime.applyLivePlaybackSpeed(spd);
            showBriefToast(activity, String.format(Locale.US, "⚡ %.2fx", spd));
            return true;
        }
        if (ACTION_TOGGLE_HUD.equals(action)) {
            boolean next = !NetflixSettings.isShowCinemaStatsHud();
            NetflixSettings.setShowCinemaStatsHud(next);
            NetflixCinemaHud.refreshHud(activity);
            return true;
        }
        if (ACTION_TOGGLE_CLOCK.equals(action)) {
            boolean next = !NetflixSettings.isShowCinemaClock();
            NetflixSettings.setShowCinemaClock(next);
            NetflixCinemaClock.refreshClock(activity);
            return true;
        }
        if (ACTION_CYCLE_ZOOM.equals(action)) {
            if (!NetflixSettings.isApplied(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM)) return false;
            int nextZ = computeNextZoomCycle(NetflixSettings.getVideoZoomPercent());
            NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM, true);
            NetflixSettings.setVideoZoomPercent(nextZ);
            NetflixRuntime.applyActiveVideoZoom();
            NetflixCinemaHud.refreshHud(activity);
            showBriefToast(activity, "🔍 " + NetflixCinemaHud.formatZoomLabel(nextZ));
            return true;
        }
        if (ACTION_BOOKMARK.equals(action)) {
            if (!NetflixSettings.isApplied(NetflixPatchFeature.SCENE_BOOKMARKS)) return false;
            long pos = Math.max(0L, NetflixPlayerToolbox.getCurrentPosMs());
            NetflixSceneBookmarks.add(pos, null);
            showBriefToast(activity, "🔖 " + NetflixPlayerToolbox.formatMs(pos));
            return true;
        }
        if (ACTION_PREV_CUE.equals(action)) {
            return NetflixExternalSubtitles.jumpToPreviousCue();
        }
        if (ACTION_NEXT_CUE.equals(action)) {
            return NetflixExternalSubtitles.jumpToNextCue();
        }
        if (ACTION_LOOP_CUE.equals(action)) {
            if (NetflixExternalSubtitles.hasLoadedSubtitles()) {
                return NetflixExternalSubtitles.loopCurrentCue(activity);
            }
            return false;
        }
        if (ACTION_OPEN_TOOLBOX.equals(action)) {
            NetflixPlayerToolbox.showQuickToolboxDialog(activity);
            return true;
        }
        return false;
    }

    private static void showBriefToast(Context ctx, String text) {
        if (ctx == null || NetflixAppLock.isLocked()) return;
        try {
            Toast.makeText(ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx,
                    text, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }
}
