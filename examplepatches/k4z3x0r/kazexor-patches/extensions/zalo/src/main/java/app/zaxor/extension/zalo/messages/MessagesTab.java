/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

import java.util.List;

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
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_MESSAGE_ADS, false);
    }

    public static boolean isFriendSuggestionsHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_FRIEND_SUGGESTIONS, false);
    }

    /** Patch hook: the finished Messages list, right before Zalo shows it. */
    public static void pinStrangerBox(java.util.ArrayList<Object> rows) {
        Context context = ZaloEnv.appContext(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
        if (ZaxorPrefs.bool(context, ZaxorPrefs.PIN_STRANGER_BOX, false)) moveToTop(rows, strangerBoxClass());
    }

    static void moveToTop(List<Object> rows, String rowClass) {
        if (rows == null) return;
        for (int i = 1; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (row != null && row.getClass().getName().equals(rowClass)) {
                rows.add(0, rows.remove(i));
                return;
            }
        }
    }

    // Filled in by the patch with Zalo's stranger box row class.
    private static String strangerBoxClass() { return ""; }

    /**
     * Asks Zalo to rebuild the Messages list so a changed option shows at once.
     * {@code caller} is the patch a failure is logged under.
     */
    public static void refreshList(Patch caller) {
        try {
            Class<?> owner = Class.forName(bakedRefreshOwner());
            Object repository = owner.getMethod(bakedRefreshGetter()).invoke(null);
            if (owner.isInstance(repository)) owner.getMethod(bakedRefreshMethod()).invoke(repository);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.w(caller, "MessagesTab", "Messages refresh unavailable", failure);
        }
    }

    // Legacy defaults for other stable selections that do not yet bind the shared refresh call.
    private static String bakedRefreshOwner() { return ""; }
    private static String bakedRefreshGetter() { return "s"; }
    private static String bakedRefreshMethod() { return "M"; }
}
