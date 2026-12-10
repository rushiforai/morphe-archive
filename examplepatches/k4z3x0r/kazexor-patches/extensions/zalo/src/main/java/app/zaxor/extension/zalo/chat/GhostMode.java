/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.content.SharedPreferences;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Master 1-tap stealth switch ("Ghost Mode") that bundles all 6 privacy flags
 * (read receipts, delivery receipts, text typing, voice recording, story views, online status),
 * snapshots the user's prior values before enabling, and restores them cleanly on turn-off.
 */
public final class GhostMode {
    private GhostMode() { }

    private static final String TAG = "GhostMode";

    public static final String[] STEALTH_KEYS = {
        ZaxorPrefs.HIDE_READ_RECEIPTS,
        ZaxorPrefs.HIDE_DELIVERY_RECEIPTS,
        ZaxorPrefs.HIDE_TYPING,
        ZaxorPrefs.HIDE_VOICE_RECORDING,
        ZaxorPrefs.HIDE_STORY_VIEWS,
        ZaxorPrefs.HIDE_ONLINE_STATUS
    };

    public static final boolean[] STEALTH_DEFAULTS = {
        false,
        false,
        false,
        false,
        true,
        false
    };

    public static boolean isActive(Context context) {
        return ZaxorPrefs.rawBool(context, ZaxorPrefs.GHOST_MODE_ACTIVE, false);
    }

    /** Encodes a 6-flag stealth state into a compact CSV bitstring ("0,1,0,0,1,0"). */
    public static String encodeSnapshot(boolean[] values) {
        if (values == null || values.length != STEALTH_KEYS.length) return "";
        StringBuilder sb = new StringBuilder(STEALTH_KEYS.length * 2);
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(values[i] ? '1' : '0');
        }
        return sb.toString();
    }

    /** Decodes a snapshot bitstring back into 6 booleans, or returns null when absent/malformed. */
    public static boolean[] decodeSnapshot(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        String[] parts = raw.split(",");
        if (parts.length != STEALTH_KEYS.length) return null;
        boolean[] out = new boolean[STEALTH_KEYS.length];
        for (int i = 0; i < parts.length; i++) {
            String token = parts[i].trim();
            if ("1".equals(token)) {
                out[i] = true;
            } else if ("0".equals(token)) {
                out[i] = false;
            } else {
                return null;
            }
        }
        return out;
    }

    /** Toggles Ghost Mode on or off, snapping/restoring all 6 stealth keys and online status cleanly. */
    public static boolean setEnabled(Context context, boolean enable) {
        if (context == null) return false;
        Hits.oneTapGhostMode();
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if (enable) {
            boolean[] prior = new boolean[STEALTH_KEYS.length];
            for (int i = 0; i < STEALTH_KEYS.length; i++) {
                prior[i] = ZaxorPrefs.rawBool(context, STEALTH_KEYS[i], STEALTH_DEFAULTS[i]);
            }
            boolean onlineAvailable = OnlineStatus.isOnlinePatchAvailable();
            boolean prevOnlineHidden = prior[5];
            SharedPreferences.Editor editor = prefs.edit();
            if (!prefs.contains(ZaxorPrefs.GHOST_MODE_SNAPSHOT)) {
                editor.putString(ZaxorPrefs.GHOST_MODE_SNAPSHOT, encodeSnapshot(prior));
            }
            editor.putBoolean(ZaxorPrefs.GHOST_MODE_ACTIVE, true);
            for (int i = 0; i < STEALTH_KEYS.length; i++) {
                if (i == 5 && !onlineAvailable) continue;
                editor.putBoolean(STEALTH_KEYS[i], true);
            }
            editor.apply();
            if (onlineAvailable && !prevOnlineHidden) {
                if (!applyOnlineHidden(prefs, true)) {
                    // Roll back Ghost Mode & online pref so UI never displays a false stealth state.
                    SharedPreferences.Editor revert = prefs.edit();
                    revert.putBoolean(ZaxorPrefs.GHOST_MODE_ACTIVE, false);
                    revert.remove(ZaxorPrefs.GHOST_MODE_SNAPSHOT);
                    for (int i = 0; i < STEALTH_KEYS.length; i++) {
                        revert.putBoolean(STEALTH_KEYS[i], prior[i]);
                    }
                    revert.apply();
                    return false;
                }
            }
            ZaxorLog.i(Patch.ONE_TAP_GHOST_MODE, TAG, "enabled onlinePatch=" + onlineAvailable);
            return true;
        } else {
            boolean[] restored = decodeSnapshot(prefs.getString(ZaxorPrefs.GHOST_MODE_SNAPSHOT, null));
            if (restored == null) {
                restored = STEALTH_DEFAULTS.clone();
            }
            boolean onlineAvailable = OnlineStatus.isOnlinePatchAvailable();
            boolean wasOnlineHidden = ZaxorPrefs.rawBool(context, ZaxorPrefs.HIDE_ONLINE_STATUS, false);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(ZaxorPrefs.GHOST_MODE_ACTIVE, false);
            editor.remove(ZaxorPrefs.GHOST_MODE_SNAPSHOT);
            for (int i = 0; i < STEALTH_KEYS.length; i++) {
                if (i == 5 && !onlineAvailable) continue;
                editor.putBoolean(STEALTH_KEYS[i], restored[i]);
            }
            editor.apply();
            if (onlineAvailable && wasOnlineHidden && !restored[5]) {
                if (!applyOnlineHidden(prefs, false)) {
                    prefs.edit().putBoolean(ZaxorPrefs.HIDE_ONLINE_STATUS, true).apply();
                }
            }
            ZaxorLog.i(Patch.ONE_TAP_GHOST_MODE, TAG, "disabled restoredOnlineHidden=" + restored[5]);
            return true;
        }
    }

    /**
     * Clears the Ghost Mode active badge when a user manually disables any individual stealth toggle,
     * so the master switch never displays a stale ON state.
     */
    public static void onChildStealthChanged(Context context, boolean childChecked) {
        if (context == null || childChecked) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if (ZaxorPrefs.rawBool(context, ZaxorPrefs.GHOST_MODE_ACTIVE, false)) {
            prefs.edit()
                .putBoolean(ZaxorPrefs.GHOST_MODE_ACTIVE, false)
                .remove(ZaxorPrefs.GHOST_MODE_SNAPSHOT)
                .apply();
        }
    }

    private static boolean applyOnlineHidden(SharedPreferences prefs, boolean hide) {
        boolean hadSaved = prefs.contains(ZaxorPrefs.SAVED_ONLINE_SHARING);
        boolean previousOriginal = false;
        try {
            previousOriginal = OnlineStatus.originalOnlineSharing();
            if (hide) {
                if (!hadSaved) {
                    prefs.edit().putBoolean(ZaxorPrefs.SAVED_ONLINE_SHARING, previousOriginal).apply();
                }
                OnlineStatus.applyOriginalOnlineSharing(false);
                OnlineStatus.publishOnlineState(103);
            } else {
                boolean saved = hadSaved ? prefs.getBoolean(ZaxorPrefs.SAVED_ONLINE_SHARING, true) : true;
                OnlineStatus.applyOriginalOnlineSharing(saved);
                OnlineStatus.publishOnlineState(103);
                prefs.edit().remove(ZaxorPrefs.SAVED_ONLINE_SHARING).apply();
            }
            return true;
        } catch (LinkageError | RuntimeException failure) {
            ZaxorLog.w(Patch.ONE_TAP_GHOST_MODE, TAG, "online status sync failed during Ghost Mode toggle", failure);
            try {
                OnlineStatus.applyOriginalOnlineSharing(previousOriginal);
            } catch (LinkageError | RuntimeException ignored) { }
            if (hide && !hadSaved) {
                prefs.edit().remove(ZaxorPrefs.SAVED_ONLINE_SHARING).apply();
            }
            return false;
        }
    }
}
