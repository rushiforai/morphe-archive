/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.appearance.ChatWallpaper;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.OnlineStatus;

/**
 * Resets user-configurable Zaxor preferences back to their factory defaults while strictly preserving
 * per-account data, local recall/notification vaults, muted/read-only chat lists, and device state.
 */
public final class SettingsReset {
    private SettingsReset() { }

    private static final String TAG = "SettingsReset";

    /** Pure key selector for unit tests: reuses {@link SettingsBackup#isBackupableKey(String)}. */
    public static List<String> keysToReset(Map<String, ?> allPrefs) {
        List<String> keys = new ArrayList<>();
        if (allPrefs == null || allPrefs.isEmpty()) return keys;
        for (String key : allPrefs.keySet()) {
            if (SettingsBackup.isBackupableKey(key) || ZaxorPrefs.AUTO_REPLY_ENABLED.equals(key)) {
                keys.add(key);
            }
        }
        return keys;
    }

    /** Removes all user-configurable Zaxor preferences and returns the number of removed keys. */
    public static int resetAll(Context context) {
        if (context == null) return 0;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        boolean wasHidingOnline = ZaxorPrefs.rawBool(context, ZaxorPrefs.HIDE_ONLINE_STATUS, false);
        boolean hasSavedSharing = prefs.contains(ZaxorPrefs.SAVED_ONLINE_SHARING);
        boolean savedSharing = hasSavedSharing ? ZaxorPrefs.rawBool(context, ZaxorPrefs.SAVED_ONLINE_SHARING, true) : true;

        List<String> keys = keysToReset(prefs.getAll());
        boolean hasGhostSnapshot = prefs.contains(ZaxorPrefs.GHOST_MODE_SNAPSHOT);
        boolean hasGhostActive = prefs.contains(ZaxorPrefs.GHOST_MODE_ACTIVE);
        boolean hasDevTools = prefs.contains(ZaxorPrefs.RESTORE_DEV_TOOLS_MENU);
        boolean hasWallpaperPhoto = ChatWallpaper.hasSavedPhoto(context);
        if (keys.isEmpty() && !hasSavedSharing && !hasGhostSnapshot && !hasGhostActive && !hasDevTools && !hasWallpaperPhoto) {
            return 0;
        }
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : keys) {
            editor.remove(key);
        }
        if (wasHidingOnline || hasSavedSharing) {
            editor.remove(ZaxorPrefs.SAVED_ONLINE_SHARING);
        }
        if (hasGhostSnapshot) editor.remove(ZaxorPrefs.GHOST_MODE_SNAPSHOT);
        if (hasGhostActive) editor.remove(ZaxorPrefs.GHOST_MODE_ACTIVE);
        if (hasDevTools) editor.remove(ZaxorPrefs.RESTORE_DEV_TOOLS_MENU);
        editor.apply();
        if (hasWallpaperPhoto) {
            ChatWallpaper.clearPhoto(context);
        }
        app.zaxor.extension.zalo.messages.FastNotifications.onSettingsReset(context);
        app.zaxor.extension.zalo.messages.SmartAutoReply.resetState();
        app.zaxor.extension.zalo.messages.NotificationRules.invalidateCache();
        app.zaxor.extension.zalo.messages.ChatTags.invalidateCache();
        app.zaxor.extension.zalo.navigation.LiquidGlassNav.applyConfig(context);
        app.zaxor.extension.zalo.messages.InboxFilter.resetSessionDefault();
        app.zaxor.extension.zalo.ui.ChatFocusReader.refreshAll();
        app.zaxor.extension.zalo.ui.OledNightDimmer.refreshAll();
        app.zaxor.extension.zalo.call.VideoCallBeautyFilter.invalidateCache();
        app.zaxor.extension.zalo.call.SmartCallShield.invalidateCache();
        app.zaxor.extension.zalo.extras.ZaloRemoteConfig.invalidateCache();

        // Restore Zalo's native online-status sharing flag if Zaxor had forced it OFF.
        if (wasHidingOnline && OnlineStatus.isOnlinePatchAvailable()) {
            try {
                OnlineStatus.applyOriginalOnlineSharing(savedSharing);
                OnlineStatus.publishOnlineState(103);
            } catch (LinkageError | RuntimeException failure) {
                ZaxorLog.w(Patch.CORE, TAG, "could not restore native online sharing on reset", failure);
            }
        }
        ZaxorLog.i(Patch.CORE, TAG, "reset " + keys.size() + " settings to defaults");
        return keys.size();
    }
}
