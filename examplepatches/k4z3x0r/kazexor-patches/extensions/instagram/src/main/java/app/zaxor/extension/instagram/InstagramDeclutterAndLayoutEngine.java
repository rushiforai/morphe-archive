/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramDeclutterAndLayoutEngine.java
// Java / Android API 26+ / Clean-Room Persistent Granular Surface & Button Hider, Custom Branding & Layout Engine

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine backing Instagram Wave 4 Tablet Layout, Custom Branding & Granular Surface/Button Hiders.
 * Persists user surface and button visibility selections to SharedPreferences across app restarts.
 */
public final class InstagramDeclutterAndLayoutEngine {

    private static final String PREFS_DECLUTTER = "kazexor_ig_declutter_prefs";
    private static final String KEY_HIDDEN_SURFACES = "hidden_surfaces_csv";
    private static final String KEY_HIDDEN_BUTTONS = "hidden_buttons_csv";
    private static final String KEY_CUSTOM_HEADER = "custom_home_header";
    private static final String KEY_LIKE_ANIM_STYLE = "like_anim_style";

    private static volatile boolean prefsLoaded = false;
    private static volatile String customHomeHeaderText = "Instagram";
    private static volatile String likeAnimationStyle = "aurora_pulse";
    private static final Set<String> HIDDEN_SURFACES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<String> HIDDEN_BUTTONS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private InstagramDeclutterAndLayoutEngine() {}

    private static SharedPreferences declutterPrefs() {
        Context ctx = InstagramSettings.getAppContext();
        if (ctx == null) return null;
        try {
            return ctx.getSharedPreferences(PREFS_DECLUTTER, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static synchronized void ensureLoadedFromPrefs() {
        if (prefsLoaded) return;
        SharedPreferences sp = declutterPrefs();
        if (sp == null) return;
        prefsLoaded = true;
        try {
            deserializeCsvIntoSet(sp.getString(KEY_HIDDEN_SURFACES, ""), HIDDEN_SURFACES);
            deserializeCsvIntoSet(sp.getString(KEY_HIDDEN_BUTTONS, ""), HIDDEN_BUTTONS);
            String savedHeader = sp.getString(KEY_CUSTOM_HEADER, null);
            if (savedHeader != null && !savedHeader.trim().isEmpty()) {
                customHomeHeaderText = savedHeader.trim();
            }
            String savedAnim = sp.getString(KEY_LIKE_ANIM_STYLE, null);
            if (savedAnim != null && !savedAnim.trim().isEmpty()) {
                likeAnimationStyle = savedAnim.trim().toLowerCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }
    }

    static String serializeSetToCsv(Collection<String> values) {
        if (values == null || values.isEmpty()) return "";
        List<String> sorted = new ArrayList<>();
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                sorted.add(v.trim().toLowerCase(Locale.ROOT));
            }
        }
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (String item : sorted) {
            if (sb.length() > 0) sb.append(',');
            sb.append(item);
        }
        return sb.toString();
    }

    static void deserializeCsvIntoSet(String csv, Set<String> out) {
        if (csv == null || csv.trim().isEmpty() || out == null) return;
        for (String part : csv.split(",")) {
            String k = part.trim().toLowerCase(Locale.ROOT);
            if (!k.isEmpty()) {
                out.add(k);
            }
        }
    }

    private static void persistDeclutterState() {
        SharedPreferences sp = declutterPrefs();
        if (sp == null) return;
        try {
            sp.edit()
                    .putString(KEY_HIDDEN_SURFACES, serializeSetToCsv(HIDDEN_SURFACES))
                    .putString(KEY_HIDDEN_BUTTONS, serializeSetToCsv(HIDDEN_BUTTONS))
                    .putString(KEY_CUSTOM_HEADER, customHomeHeaderText)
                    .putString(KEY_LIKE_ANIM_STYLE, likeAnimationStyle)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static String getCustomHomeHeaderText() {
        ensureLoadedFromPrefs();
        return customHomeHeaderText;
    }

    public static void setCustomHomeHeaderText(String text) {
        ensureLoadedFromPrefs();
        if (text != null && !text.trim().isEmpty()) {
            customHomeHeaderText = text.trim();
            persistDeclutterState();
        }
    }

    public static String getLikeAnimationStyle() {
        ensureLoadedFromPrefs();
        return likeAnimationStyle;
    }

    public static void setLikeAnimationStyle(String style) {
        ensureLoadedFromPrefs();
        if (style != null && !style.trim().isEmpty()) {
            likeAnimationStyle = style.trim().toLowerCase(Locale.ROOT);
            persistDeclutterState();
        }
    }

    public static void setSurfaceHidden(String surfaceKey, boolean hidden) {
        if (surfaceKey == null || surfaceKey.trim().isEmpty()) return;
        ensureLoadedFromPrefs();
        String k = surfaceKey.trim().toLowerCase(Locale.ROOT);
        if (hidden) HIDDEN_SURFACES.add(k);
        else HIDDEN_SURFACES.remove(k);
        persistDeclutterState();
    }

    public static boolean isSurfaceHidden(String surfaceKey) {
        if (surfaceKey == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.GRANULAR_SURFACE_HIDER)) {
            return false;
        }
        ensureLoadedFromPrefs();
        return HIDDEN_SURFACES.contains(surfaceKey.trim().toLowerCase(Locale.ROOT));
    }

    public static void setButtonHidden(String buttonKey, boolean hidden) {
        if (buttonKey == null || buttonKey.trim().isEmpty()) return;
        ensureLoadedFromPrefs();
        String k = buttonKey.trim().toLowerCase(Locale.ROOT);
        if (hidden) HIDDEN_BUTTONS.add(k);
        else HIDDEN_BUTTONS.remove(k);
        persistDeclutterState();
    }

    public static boolean isButtonHidden(String buttonKey) {
        if (buttonKey == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.GRANULAR_BUTTON_SETTINGS_HIDER)) {
            return false;
        }
        ensureLoadedFromPrefs();
        return HIDDEN_BUTTONS.contains(buttonKey.trim().toLowerCase(Locale.ROOT));
    }

    public static void openGranularDeclutterDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        ensureLoadedFromPrefs();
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
                .setPositiveButton(vi ? "Xong" : "Done", (d, w) -> {
                    InstagramLiveGestureEngine.applyResourceNameDeclutterPass(activity);
                    Toast.makeText(activity, vi ? "Đã lưu bộ lọc UI bền vững" : "Saved persistent UI declutter filters", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    public static void clearTestState() {
        customHomeHeaderText = "Instagram";
        likeAnimationStyle = "aurora_pulse";
        HIDDEN_SURFACES.clear();
        HIDDEN_BUTTONS.clear();
        prefsLoaded = false;
        SharedPreferences sp = declutterPrefs();
        if (sp != null) {
            try {
                sp.edit().clear().apply();
            } catch (Throwable ignored) {
            }
        }
    }
}
