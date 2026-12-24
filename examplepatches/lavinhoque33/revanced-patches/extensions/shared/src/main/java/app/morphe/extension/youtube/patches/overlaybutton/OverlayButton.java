/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.overlaybutton;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The buttons of both player overlay rows that the overlay button order setting can arrange.
 * <p>
 * The {@link #getKey() key} is what the setting stores, so a key never changes once released.
 * The declaration order is the order the layout of the patch has the buttons, which is the order
 * the overlay shows them without a custom order.
 */
public enum OverlayButton {
    DEARROW("dearrow", "morphe_dearrow_vote_button", "morphe_yt_dearrow_bold"),
    SB_VOTE("sb_vote", "revanced_sb_voting_button", "revanced_sb_voting_bold"),
    SB_CREATE("sb_create", "revanced_sb_create_segment_button", "revanced_sb_logo_bold"),
    VIDEO_DELAY("video_delay", "morphe_video_delay_button", "morphe_video_delay_button_bold"),
    WATCH_LATER("watch_later", "morphe_save_to_watch_later_button", "morphe_save_to_watch_later_button_bold"),
    RELOAD("reload", "morphe_reload_video_button", "morphe_reload_video_bold"),
    PIP("pip", "morphe_pip_button", "morphe_pip_button_bold"),
    GEMINI("gemini", "revanced_gemini_button", "revanced_gemini_button"),
    VOT("vot", "revanced_vot_button", "revanced_vot_button"),
    GOOGLE_VOT("google_vot", "revanced_google_vot_button", "revanced_google_vot_button"),
    SPEED_DIALOG("speed_dialog", "revanced_playback_speed_dialog_button",
            "revanced_playback_speed_dialog_button"),
    // The quality button draws its label as text, so it has no icon.
    VIDEO_QUALITY("video_quality", "revanced_video_quality_dialog_button", null),
    COPY_VIDEO_URL("copy_video_url", "revanced_copy_video_url_button", "revanced_copy_button"),
    COPY_VIDEO_URL_TIMESTAMP("copy_video_url_timestamp", "revanced_copy_video_url_timestamp_button",
            "revanced_copy_timestamp_button"),
    // Added to the layout by the Ghost mode patch, right before the loop segment button.
    GHOST_PLAY("ghost_play", "morphe_ghost_play_button", "morphe_ghost_play_button_off"),
    LOOP_SEGMENT("loop_segment", "revanced_loop_segment_button", "revanced_loop_segment_button"),
    MUTE_VOLUME("mute_volume", "revanced_mute_volume_button", "revanced_mute_volume_button"),
    WHITELIST("whitelist", "revanced_whitelist_button", "revanced_whitelist_button"),
    PLAY_ALL("play_all", "revanced_play_all_button", "revanced_play_all_button"),
    ALWAYS_REPEAT("always_repeat", "revanced_always_repeat_button", "revanced_repeat_button"),
    EXTERNAL_DOWNLOAD("external_download", "revanced_external_download_button",
            "revanced_external_download_button"),
    FULLSCREEN_VIDEO_SCALE("fullscreen_video_scale", "fullscreen_video_scale_button",
            "revanced_fullscreen_video_scale_fit"),
    FULLSCREEN_VIDEO_ALIGNMENT("fullscreen_video_alignment", "fullscreen_video_alignment_button",
            "revanced_fullscreen_video_alignment_center");

    public boolean startsOnTop() {
        return ordinal() < GEMINI.ordinal();
    }

    private static final String PLACEHOLDER_SUFFIX = "_placeholder";

    private static final Map<String, OverlayButton> BY_KEY = new HashMap<>();
    private static final Map<String, OverlayButton> BY_VIEW_ID = new HashMap<>();

    static {
        for (OverlayButton button : values()) {
            BY_KEY.put(button.key, button);
            BY_VIEW_ID.put(button.viewIdName, button);
        }
    }

    private final String key;
    private final String viewIdName;
    @Nullable
    private final String iconName;

    OverlayButton(String key, String viewIdName, @Nullable String iconName) {
        this.key = key;
        this.viewIdName = viewIdName;
        this.iconName = iconName;
    }

    /** The stable key that is stored in the setting. */
    public String getKey() {
        return key;
    }

    /** The name of the id of the button view in the player controls layout. */
    public String getViewIdName() {
        return viewIdName;
    }

    /** The name of the id of the empty view that stands in for the button while it fades out. */
    public String getPlaceholderIdName() {
        return viewIdName + PLACEHOLDER_SUFFIX;
    }

    /** The name of the drawable of the button, or null if the button draws its own label. */
    @Nullable
    public String getIconName() {
        return iconName;
    }

    /** The name of the string resource with the name of this button. */
    public String getLabelKey() {
        return "revanced_overlay_buttons_order_item_" + key;
    }

    /** The buttons in the order the overlay shows them without a custom order. */
    public static List<OverlayButton> defaultOrder() {
        return List.of(values());
    }

    @Nullable
    public static OverlayButton fromKey(@Nullable String key) {
        return key == null ? null : BY_KEY.get(key);
    }

    /** @return The button whose view has this id name, or null for a view that is not one of the buttons. */
    @Nullable
    public static OverlayButton fromViewIdName(@Nullable String idName) {
        return idName == null ? null : BY_VIEW_ID.get(idName);
    }
}
