/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import java.util.Collection;
import java.util.Set;

/** What counts as "new" for {@link AutoMute}. No Android types. */
final class AutoMuteCore {
    private AutoMuteCore() { }

    /** {@code joinedAt} is Zalo's stored tsJoinGroup; unknown means not new. */
    static boolean isNewGroup(long enabledAtMs, String joinedAt) {
        if (enabledAtMs <= 0 || joinedAt == null) return false;
        try {
            long joined = Long.parseLong(joinedAt.trim());
            if (joined < 100_000_000_000L) joined *= 1000; // seconds
            return joined > enabledAtMs;
        } catch (NumberFormatException unknown) {
            return false;
        }
    }

    /** An empty snapshot means the friend list was never read, so nobody can be called new. */
    static boolean isNewFriend(String uid, Set<String> atEnable, Collection<?> friendsNow) {
        return !atEnable.isEmpty() && !atEnable.contains(uid) && friendsNow.contains(uid);
    }
}
