/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyInAppMessages.java
// Java 8 / Android API 26 / Runtime switch for Block in-app messages wired to SpotifySettings & X0R Hub.

package app.zaxor.extension.spotify;

import android.content.Context;
import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class SpotifyInAppMessages {
    public static final String PREFS = "zaxor_spotify";
    public static final String KEY_BLOCK = "block_inapp_messages";

    private SpotifyInAppMessages() {}

    /** Pure policy: blocking is ON unless explicitly stored false. */
    public static boolean decide(Boolean stored) {
        return stored == null || stored.booleanValue();
    }

    /** Called from patched bytecode. Never throws; respects X0R Hub toggle + legacy pref fallback. */
    public static boolean shouldBlock(Context context) {
        try {
            if (context != null && SpotifySettings.getAppContext() == null) {
                SpotifySettings.init(context);
            }
            if (SpotifySettings.getAppliedCount() > 0) {
                return SpotifyHooks.shouldBlockInAppMessages(context);
            }
            if (context == null) return true;
            SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            return decide(sp.contains(KEY_BLOCK) ? Boolean.valueOf(sp.getBoolean(KEY_BLOCK, true)) : null);
        } catch (Throwable t) {
            return true;
        }
    }
}
