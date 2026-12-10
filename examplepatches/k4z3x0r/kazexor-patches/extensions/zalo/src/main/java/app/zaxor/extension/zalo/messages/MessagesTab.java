/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/** Options that hide entries from the Messages tab list. */
public final class MessagesTab {
    private MessagesTab() { }

    public static boolean isMediaBoxHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_MEDIA_BOX, false);
    }

    public static boolean isBusinessBoxHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_BUSINESS_BOX, false);
    }

    public static boolean isMessageAdsHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_MESSAGE_ADS, true);
    }

    public static boolean isFriendSuggestionsHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS, false);
    }

    /**
     * Asks Zalo to rebuild the Messages list so a changed option shows at once.
     * {@code caller} is the patch a failure is logged under.
     */
    public static void refreshList(Patch caller) {
        try {
            // MessageManager singleton gng.s(); M() reschedules the tab message list rebuild.
            Object repository = Class.forName("gng").getMethod("s").invoke(null);
            repository.getClass().getMethod("M").invoke(repository);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.w(caller, "MessagesTab", "Messages refresh unavailable", failure);
        }
    }
}
