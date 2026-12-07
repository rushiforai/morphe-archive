/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.settings;

import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.settings.BooleanSetting;
import app.zaxor.extension.threads.shared.settings.Setting;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/**
 * One-tap Threads X0R preset profiles with atomic undo snapshot restoration.
 *
 * <p>Security boundaries ({@code APP_LOCK}, {@code RECENTS_PRIVACY_SHIELD},
 * {@code ALLOW_SCREENSHOTS}, {@code PER_APP_PROXY}) are intentionally excluded from every profile
 * so quick presets can never weaken authentication or proxy controls.
 */
public final class QuickProfiles {
    public static final String PROFILE_NIGHT = "night";
    public static final String PROFILE_STEALTH = "stealth";
    public static final String PROFILE_ZEN = "zen";

    /** Stores JSON map of prior saved boolean switch values before the last profile apply. */
    public static final StringSetting UNDO_SNAPSHOT =
            new StringSetting("zaxor_threads_quick_profile_undo", "", false);

    private QuickProfiles() {
    }

    /** Returns the ordered switch targets for a named profile, filtered to patches in this build. */
    public static Map<BooleanSetting, Boolean> targetsFor(String profileId, Set<PatchFamily> inBuild) {
        Map<BooleanSetting, Boolean> map = new LinkedHashMap<>();
        if (PROFILE_NIGHT.equals(profileId)) {
            putIfBuilt(map, inBuild, PatchFamily.PURE_BLACK, Settings.PURE_BLACK, true);
            putIfBuilt(map, inBuild, PatchFamily.OLED_NIGHT_DIMMER, Settings.OLED_NIGHT_DIMMER, true);
            putIfBuilt(map, inBuild, PatchFamily.DISABLE_HDR_BOOST, Settings.DISABLE_HDR_BOOST, true);
            putIfBuilt(map, inBuild, PatchFamily.DISABLE_HAPTIC_FEEDBACK, Settings.DISABLE_HAPTIC_FEEDBACK, true);
            putIfBuilt(map, inBuild, PatchFamily.KEEP_SCREEN_AWAKE, Settings.KEEP_SCREEN_AWAKE, true);
        } else if (PROFILE_STEALTH.equals(profileId)) {
            putIfBuilt(map, inBuild, PatchFamily.DM_HIDE_TYPING, Settings.DM_HIDE_TYPING, true);
            putIfBuilt(map, inBuild, PatchFamily.DM_HIDE_READ_RECEIPTS, Settings.DM_HIDE_READ_RECEIPTS, true);
            putIfBuilt(map, inBuild, PatchFamily.DISABLE_ANALYTICS, Settings.DISABLE_ANALYTICS, true);
            putIfBuilt(map, inBuild, PatchFamily.SCREENSHOT_DETECTION, Settings.DISABLE_SCREENSHOT_DETECTION, true);
            putIfBuilt(map, inBuild, PatchFamily.SANITIZE_SHARING_LINKS, Settings.SANITIZE_SHARING_LINKS, true);
            putIfBuilt(map, inBuild, PatchFamily.EXTERNAL_BROWSER, Settings.OPEN_LINKS_EXTERNALLY, true);
            putIfBuilt(map, inBuild, PatchFamily.STRIP_UPLOAD_EXIF_GPS, Settings.STRIP_UPLOAD_EXIF_GPS, true);
        } else if (PROFILE_ZEN.equals(profileId)) {
            putIfBuilt(map, inBuild, PatchFamily.HIDE_ADS, Settings.HIDE_ADS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_SUGGESTED_USERS, Settings.HIDE_SUGGESTED_USERS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_SUGGESTED_USERS, Settings.HIDE_SEARCH_SUGGESTIONS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_SUGGESTED_USERS, Settings.HIDE_SUGGESTED_THREADS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_INTEREST_PROMPTS, Settings.HIDE_INTEREST_PROMPTS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_FEED_TRENDS_PROMO, Settings.HIDE_FEED_TRENDS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_FEED_TRENDS_PROMO, Settings.HIDE_FEED_COMMUNITIES, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_FEED_TRENDS_PROMO, Settings.HIDE_FEED_UPSELLS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_FEED_TRENDS_PROMO, Settings.HIDE_FEED_CROSS_APP, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_META_AI_PROMPTS, Settings.HIDE_META_AI_PROMPTS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_ENGAGEMENT_COUNTS, Settings.HIDE_ENGAGEMENT_COUNTS, true);
            putIfBuilt(map, inBuild, PatchFamily.HIDE_ACTIVITY_BADGE, Settings.HIDE_ACTIVITY_BADGE, true);
            putIfBuilt(map, inBuild, PatchFamily.VIDEO_AUTOPLAY, Settings.DISABLE_VIDEO_AUTOPLAY, true);
        }
        return map;
    }

    private static void putIfBuilt(Map<BooleanSetting, Boolean> out, Set<PatchFamily> inBuild,
                                   PatchFamily family, BooleanSetting setting, boolean value) {
        if (inBuild == null || inBuild.contains(family)) {
            out.put(setting, value);
        }
    }

    /**
     * Atomically saves a snapshot of prior switch values and applies the selected profile.
     *
     * @return number of switches changed (0 if already matching).
     */
    public static int apply(String profileId) {
        return apply(profileId, PatchFamily.inThisBuild());
    }

    public static int apply(String profileId, Set<PatchFamily> inBuild) {
        Map<BooleanSetting, Boolean> targets = targetsFor(profileId, inBuild);
        if (targets.isEmpty()) return 0;
        JSONObject prior = new JSONObject();
        Map<Setting<?>, Object> changes = new LinkedHashMap<>();
        for (Map.Entry<BooleanSetting, Boolean> entry : targets.entrySet()) {
            BooleanSetting setting = entry.getKey();
            if (SettingsBackup.SENSITIVE_KEYS.contains(setting.key)) continue;
            boolean current = Boolean.TRUE.equals(setting.savedValue());
            try {
                prior.put(setting.key, current);
            } catch (Exception ignored) {
            }
            if (current != entry.getValue()) {
                changes.put(setting, entry.getValue());
            }
        }
        if (changes.isEmpty()) return 0;
        try {
            UNDO_SNAPSHOT.save(prior.toString());
            Setting.saveAll(changes);
            return changes.size();
        } catch (Throwable t) {
            Logger.printException(() -> "QuickProfiles: apply failed for " + profileId, t);
            return 0;
        }
    }

    public static boolean hasUndoSnapshot() {
        String raw = UNDO_SNAPSHOT.savedValue();
        return raw != null && raw.trim().startsWith("{") && raw.trim().length() > 2;
    }

    /** Restores the exact prior switch values saved before the last {@link #apply}. */
    public static int undo() {
        String raw = UNDO_SNAPSHOT.savedValue();
        if (raw == null || raw.trim().isEmpty()) return 0;
        try {
            JSONObject obj = new JSONObject(raw);
            Map<String, BooleanSetting> allowed = new LinkedHashMap<>();
            for (BooleanSetting s : SettingsBackup.ALLOWLIST) {
                allowed.put(s.key, s);
            }
            Map<Setting<?>, Object> restore = new LinkedHashMap<>();
            for (Iterator<String> it = obj.keys(); it.hasNext(); ) {
                String key = it.next();
                if (SettingsBackup.SENSITIVE_KEYS.contains(key)) continue;
                BooleanSetting setting = allowed.get(key);
                if (setting == null) continue;
                Object val = obj.opt(key);
                if (val instanceof Boolean) {
                    if (!val.equals(setting.savedValue())) {
                        restore.put(setting, val);
                    }
                }
            }
            if (!restore.isEmpty()) {
                Setting.saveAll(restore);
            }
            UNDO_SNAPSHOT.save("");
            return restore.size();
        } catch (Throwable t) {
            Logger.printException(() -> "QuickProfiles: undo failed", t);
            return 0;
        }
    }
}
