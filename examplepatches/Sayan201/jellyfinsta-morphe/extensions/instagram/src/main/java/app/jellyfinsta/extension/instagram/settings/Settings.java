/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import static app.jellyfinsta.extension.instagram.settings.RestartPolicy.NOT_REQUIRED;
import static app.jellyfinsta.extension.instagram.settings.RestartPolicy.REQUIRED;

public final class Settings {
    private Settings() {}

    public static final BooleanSetting LIQUID_GLASS_DOCK =
            new BooleanSetting("liquid_glass_dock", true, REQUIRED);
    public static final BooleanSetting LIQUID_GLASS_DOCK_EDGE_TO_EDGE =
            new BooleanSetting("liquid_glass_dock_edge_to_edge", false, REQUIRED);
    public static final BooleanSetting LIQUID_GLASS_DOCK_REELS_LIFT =
            new BooleanSetting("liquid_glass_dock_reels_lift", true, REQUIRED);
    public static final StringSetting LIQUID_GLASS_DOCK_HEIGHT =
            new StringSetting("liquid_glass_dock_height", "100", NOT_REQUIRED);
    public static final StringSetting LIQUID_GLASS_DOCK_MAX_WIDTH =
            new StringSetting("liquid_glass_dock_max_width", "100", NOT_REQUIRED);
    public static final StringSetting LIQUID_GLASS_DOCK_BUTTON_SPACING =
            new StringSetting("liquid_glass_dock_button_spacing", "20", NOT_REQUIRED);
    public static final StringSetting LIQUID_GLASS_DOCK_FROST =
            new StringSetting("liquid_glass_dock_frost", "20", NOT_REQUIRED);
    public static final StringSetting LIQUID_GLASS_DOCK_RIM =
            new StringSetting("liquid_glass_dock_rim", "0", NOT_REQUIRED);
    public static final BooleanSetting LIQUID_GLASS_DOCK_PREMIUM_GLASS =
            new BooleanSetting("liquid_glass_dock_premium_glass", false, NOT_REQUIRED);

    public static final BooleanSetting PREVIEW_CHATS =
            new BooleanSetting("preview_chats", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_REPLY =
            new BooleanSetting("preview_chats_reply", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_MARK_READ =
            new BooleanSetting("preview_chats_mark_read", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_TIMESTAMPS =
            new BooleanSetting("preview_chats_timestamps", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_HIDE_ACTION_LOGS =
            new BooleanSetting("preview_chats_hide_action_logs", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_MENU_PLACEMENT =
            new BooleanSetting("preview_chats_menu_placement", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_HIDE_UPSELL =
            new BooleanSetting("preview_chats_hide_upsell", true, NOT_REQUIRED);
    public static final BooleanSetting PREVIEW_CHATS_GHOST_OPEN =
            new BooleanSetting("preview_chats_ghost_open", true, NOT_REQUIRED);

    public static final BooleanSetting FORCE_VIDEO_SEEKBAR =
            new BooleanSetting("force_video_seekbar", true, NOT_REQUIRED);
    public static final BooleanSetting SEEKBAR_GLOW_DOT =
            new BooleanSetting("seekbar_glow_dot", true, NOT_REQUIRED);

    public static final BooleanSetting REFRESH_PULL_GUARD =
            new BooleanSetting("refresh_pull_guard", true, NOT_REQUIRED);
    public static final BooleanSetting HOME_REFRESH_UNDO =
            new BooleanSetting("home_refresh_undo", false, NOT_REQUIRED);
    public static final BooleanSetting REELS_REFRESH_CONFIRM =
            new BooleanSetting("reels_refresh_confirm", true, NOT_REQUIRED);
    public static final StringSetting REFRESH_UNDO_TIMEOUT =
            new StringSetting("refresh_undo_timeout", "3", NOT_REQUIRED);
}
