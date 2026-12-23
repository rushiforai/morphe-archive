/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.utils;

import app.jellyfinsta.extension.instagram.settings.Settings;
import app.jellyfinsta.extension.instagram.settings.SharedPref;

@SuppressWarnings("unused")
public final class Pref {
    private Pref() {}

    public static boolean liquidGlassDock() {
        return SharedPref.getBooleanPref(Settings.LIQUID_GLASS_DOCK);
    }

    public static boolean liquidGlassDockCapsule() {
        return !SharedPref.getBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE);
    }

    public static boolean liquidGlassDockReelsLift() {
        return true;
    }

    public static int parseClampedInt(String raw, int fallback, int min, int max) {
        if (raw == null || raw.isEmpty()) return fallback;
        try {
            int val = Integer.parseInt(raw.trim());
            return Math.max(min, Math.min(max, val));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static int liquidGlassDockHeightPercent() {
        return parseClampedInt(SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_HEIGHT), 100, 80, 135);
    }

    public static int liquidGlassDockMaxWidthPercent() {
        return parseClampedInt(SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_MAX_WIDTH), 100, 65, 100);
    }

    public static int liquidGlassDockButtonSpacingDp() {
        return parseClampedInt(SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_BUTTON_SPACING), 20, 0, 24);
    }

    public static int liquidGlassDockFrostPercent() {
        return parseClampedInt(SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_FROST), 20, 0, 100);
    }

    public static int liquidGlassDockRimPercent() {
        return parseClampedInt(SharedPref.getStringPref(Settings.LIQUID_GLASS_DOCK_RIM), 0, 0, 100);
    }

    public static boolean liquidGlassDockPremiumGlass() {
        return SharedPref.getBooleanPref(Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS);
    }

    public static boolean previewChats() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS);
    }

    public static boolean previewChatsReply() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_REPLY);
    }

    public static boolean previewChatsMarkRead() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_MARK_READ);
    }

    public static boolean previewChatsTimestamps() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_TIMESTAMPS);
    }

    public static boolean previewChatsHideActionLogs() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_HIDE_ACTION_LOGS);
    }

    public static boolean previewChatsMenuPlacement() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_MENU_PLACEMENT);
    }

    public static boolean previewChatsHideUpsell() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_HIDE_UPSELL);
    }

    public static boolean previewChatsGhostOpen() {
        return SharedPref.getBooleanPref(Settings.PREVIEW_CHATS_GHOST_OPEN);
    }

    public static boolean forceVideoSeekbar() {
        return SharedPref.getBooleanPref(Settings.FORCE_VIDEO_SEEKBAR);
    }

    public static boolean seekbarGlowDot() {
        return SharedPref.getBooleanPref(Settings.SEEKBAR_GLOW_DOT);
    }

    public static boolean refreshPullGuard() {
        return SharedPref.getBooleanPref(Settings.REFRESH_PULL_GUARD);
    }

    public static boolean homeRefreshUndo() {
        return SharedPref.getBooleanPref(Settings.HOME_REFRESH_UNDO);
    }

    public static boolean reelsRefreshConfirm() {
        return SharedPref.getBooleanPref(Settings.REELS_REFRESH_CONFIRM);
    }

    public static int refreshUndoTimeoutSeconds() {
        return parseClampedInt(SharedPref.getStringPref(Settings.REFRESH_UNDO_TIMEOUT), 3, 1, 10);
    }
}
