/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.passcode;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Stealth Hidden Chat Search Shield: suppresses protected conversation UIDs from global/local
 * search suggestions unless explicitly revealed via biometric unlock.
 */
public final class ZaloHiddenChatShield {
    private ZaloHiddenChatShield() { }

    public static Set<String> parseHiddenUids(String csv) {
        if (csv == null || csv.trim().isEmpty()) return Collections.emptySet();
        Set<String> set = new HashSet<>();
        for (String part : csv.split(",")) {
            String t = part.trim();
            if (!t.isEmpty()) set.add(t);
        }
        return set;
    }

    public static String serializeHiddenUids(Set<String> uids) {
        if (uids == null || uids.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String u : uids) {
            if (u == null || u.trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(u.trim());
        }
        return sb.toString();
    }

    public static boolean shouldHideFromSearch(String hiddenCsv, boolean shieldEnabled, boolean revealed, String threadUid) {
        if (!shieldEnabled || revealed || threadUid == null || threadUid.trim().isEmpty()) return false;
        return parseHiddenUids(hiddenCsv).contains(threadUid.trim());
    }

    public static List<String> filterSearchUids(List<String> candidateUids, String hiddenCsv,
                                              boolean shieldEnabled, boolean revealed) {
        if (candidateUids == null || candidateUids.isEmpty() || !shieldEnabled || revealed) {
            return candidateUids == null ? Collections.emptyList() : candidateUids;
        }
        Set<String> hidden = parseHiddenUids(hiddenCsv);
        if (hidden.isEmpty()) return candidateUids;
        List<String> out = new ArrayList<>(candidateUids.size());
        for (String uid : candidateUids) {
            if (uid != null && !hidden.contains(uid.trim())) {
                out.add(uid);
            }
        }
        return out;
    }

    public static boolean isEnabled(Context context) {
        return context != null
            && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.HIDDEN_CHAT_SHIELD_ENABLED, false);
    }
}
