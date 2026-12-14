/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramDeclutterAndLayoutEngine.java
// Java / Android API 26+ / Clean-Room Granular Surface & Button Hider, Custom Branding & Layout Engine

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine backing Instagram Wave 4 Tablet Layout, Custom Branding & Granular Surface/Button Hiders.
 */
public final class InstagramDeclutterAndLayoutEngine {

    private static volatile String customHomeHeaderText = "Instagram";
    private static volatile String likeAnimationStyle = "aurora_pulse";
    private static final Set<String> HIDDEN_SURFACES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<String> HIDDEN_BUTTONS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private InstagramDeclutterAndLayoutEngine() {}

    public static String getCustomHomeHeaderText() {
        return customHomeHeaderText;
    }

    public static void setCustomHomeHeaderText(String text) {
        if (text != null && !text.trim().isEmpty()) {
            customHomeHeaderText = text.trim();
        }
    }

    public static String getLikeAnimationStyle() {
        return likeAnimationStyle;
    }

    public static void setLikeAnimationStyle(String style) {
        if (style != null && !style.trim().isEmpty()) {
            likeAnimationStyle = style.trim().toLowerCase(Locale.ROOT);
        }
    }

    public static void setSurfaceHidden(String surfaceKey, boolean hidden) {
        if (surfaceKey == null || surfaceKey.trim().isEmpty()) return;
        String k = surfaceKey.trim().toLowerCase(Locale.ROOT);
        if (hidden) HIDDEN_SURFACES.add(k);
        else HIDDEN_SURFACES.remove(k);
    }

    public static boolean isSurfaceHidden(String surfaceKey) {
        if (surfaceKey == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.GRANULAR_SURFACE_HIDER)) {
            return false;
        }
        return HIDDEN_SURFACES.contains(surfaceKey.trim().toLowerCase(Locale.ROOT));
    }

    public static void setButtonHidden(String buttonKey, boolean hidden) {
        if (buttonKey == null || buttonKey.trim().isEmpty()) return;
        String k = buttonKey.trim().toLowerCase(Locale.ROOT);
        if (hidden) HIDDEN_BUTTONS.add(k);
        else HIDDEN_BUTTONS.remove(k);
    }

    public static boolean isButtonHidden(String buttonKey) {
        if (buttonKey == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.GRANULAR_BUTTON_SETTINGS_HIDER)) {
            return false;
        }
        return HIDDEN_BUTTONS.contains(buttonKey.trim().toLowerCase(Locale.ROOT));
    }

    public static void openGranularDeclutterDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final String[] keys = new String[]{
            "stories_tray", "home_feed", "explore_grid", "highlights", "comments",
            "profile_counts", "like_btn", "save_btn", "share_btn", "repost_btn", "story_reply_box"
        };
        final String[] labels = vi
                ? new String[]{
                    "Ẩn thanh Stories", "Ẩn bài Feed Home", "Ẩn lưới Explore", "Ẩn Highlights",
                    "Ẩn Bình luận", "Ẩn số Followers/Following", "Ẩn nút Tim", "Ẩn nút Lưu",
                    "Ẩn nút Chia sẻ", "Ẩn nút Repost", "Ẩn ô trả lời Story"
                }
                : new String[]{
                    "Hide Stories Tray", "Hide Home Feed", "Hide Explore Grid", "Hide Highlights",
                    "Hide Comments", "Hide Profile Counts", "Hide Like Button", "Hide Save Button",
                    "Hide Share Button", "Hide Repost Button", "Hide Story Reply Box"
                };
        boolean[] checked = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) {
            checked[i] = i < 6 ? HIDDEN_SURFACES.contains(keys[i]) : HIDDEN_BUTTONS.contains(keys[i]);
        }
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Bộ Ẩn Từng Thành Phần Lẻ" : "Granular Surface & Button Hider")
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> {
                    if (which < 6) setSurfaceHidden(keys[which], isChecked);
                    else setButtonHidden(keys[which], isChecked);
                })
                .setPositiveButton(vi ? "Xong" : "Done", (d, w) ->
                        Toast.makeText(activity, vi ? "Đã cập nhật bộ lọc UI" : "Updated UI declutter filters", Toast.LENGTH_SHORT).show())
                .show();
    }

    public static void clearTestState() {
        customHomeHeaderText = "Instagram";
        likeAnimationStyle = "aurora_pulse";
        HIDDEN_SURFACES.clear();
        HIDDEN_BUTTONS.clear();
    }
}
