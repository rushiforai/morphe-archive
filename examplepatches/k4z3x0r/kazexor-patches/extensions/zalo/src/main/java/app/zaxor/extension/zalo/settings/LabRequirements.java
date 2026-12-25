/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import java.util.Set;

final class LabRequirements {
    private LabRequirements() {}
    static boolean supports(String key, Set<String> ids) {
        return switch (key) {
            case "lab901e_strip", "lab901e_paste_hint", "lab901e_blur_brush", "lab901e_no_adjacent",
                 "lab901e_birthday_banner", "lab901e_birthday_badge", "lab901e_camera_gallery", "lab901e_camera_motion",
                 "lab901e_story_motion", "lab901e_hide_picture", "lab901e_hide_video", "lab901e_hide_sticker" -> ids.contains("hidden-zalo-features");
            case "lab901_group_messages", "lab901e_night" -> ids.contains("notification-privacy-shield");
            case "lab901_mark_rows" -> ids.contains("compact-inbox-layout");
            case "lab901_only_marked" -> ids.contains("compact-inbox-layout") && ids.contains("inbox-filter-chips");
            case "lab901_text_attachment", "lab901d_undo" -> ids.contains("confirm-send-guard") && ids.contains("local-message-reminders");
            case "lab901_watch" -> ids.contains("call-recording");
            case "lab901_watch_audio" -> ids.contains("fix-video-call-volume") && ids.contains("call-recording");
            case "lab901_oa", "lab901d_quiet" -> ids.contains("hide-oa-accounts-in-messages");
            case "lab901d_shelf" -> ids.contains("rich-text-formatting") && ids.contains("local-message-reminders");
            case "lab901d_toolbar", "lab901e_copy" -> ids.contains("rich-text-formatting");
            case "lab901d_guard", "lab901e_profile", "lab901e_recipient", "lab901e_bytes" -> ids.contains("confirm-send-guard");
            case "lab901d_chatphoto" -> ids.contains("send-photos-in-original-quality") && ids.contains("local-message-reminders");
            case "lab901e_network" -> ids.contains("send-photos-in-original-quality");
            case "lab901d_tint", "lab901e_contrast" -> ids.contains("custom-chat-text-color") && ids.contains("local-message-reminders");
            case "lab901d_adaptive", "lab901d_eco" -> ids.contains("disable-timeline-video-autoplay") && ids.contains("disable-animated-sticker-autoplay") && ids.contains("disable-timeline-precache-and-reload");
            case "lab901d_translate" -> ids.contains("inline-message-translator") && ids.contains("offline-chat-exporter") && ids.contains("rich-text-formatting");
            case "lab901d_photos", "lab901d_calendar", "lab901d_pdf", "lab901d_size", "lab901d_dupes" -> ids.contains("offline-chat-exporter");
            case "lab901d_backup" -> ids.contains("media-auto-purge");
            case "lab901d_dial", "lab901d_gif", "lab901d_oa", "lab901d_stranger", "lab901d_skip", "lab901d_grid",
                 "lab901d_font", "lab901d_birthday", "lab901d_cache", "lab901e_history", "lab901e_vision" -> true;
            default -> false;
        };
    }
}
