/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import static app.jellyfinsta.extension.instagram.utils.IgStr.str;

import java.util.TreeMap;

public final class SettingsStatus {
    public static final TreeMap<String, Boolean> FLAGS = new TreeMap<>();

    public static boolean addSettings = false;
    public static boolean liquidGlassDock = false;
    public static boolean previewChats = false;
    public static boolean forceVideoSeekbar = false;
    public static boolean seekbarGlowDot = false;
    public static boolean refreshPullGuard = false;

    private SettingsStatus() {}

    public static void addSettings() {
        addSettings = true;
    }

    public static void liquidGlassDock() {
        liquidGlassDock = true;
    }

    public static void previewChats() {
        previewChats = true;
    }

    public static void forceVideoSeekbar() {
        forceVideoSeekbar = true;
    }

    public static void seekbarGlowDot() {
        seekbarGlowDot = true;
    }

    public static void refreshPullGuard() {
        refreshPullGuard = true;
    }

    public static void loadStatusMap() {
        FLAGS.clear();
        FLAGS.put(str("jellyfinsta_title_settings"), addSettings);
        FLAGS.put(str("jellyfinsta_liquid_glass_dock"), liquidGlassDock);
        FLAGS.put(str("jellyfinsta_preview_chats"), previewChats);
        FLAGS.put(str("jellyfinsta_force_video_seekbar"), forceVideoSeekbar);
        FLAGS.put(str("jellyfinsta_seekbar_glow_dot"), seekbarGlowDot);
        FLAGS.put(str("jellyfinsta_refresh_pull_guard"), refreshPullGuard);
    }

    public static void load() {
        loadStatusMap();
    }
}
