/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Blocks @All and server-forced notifications in muted group chats. The patch decides per message in
 * smali (muted, @All or forced, not a mention of me) and asks {@link #shouldBlock} only for the group
 * setting: a local per-group override ("block"/"allow") when set, otherwise the global toggle (off by
 * default). The group ChatInfo row shows the effective value; tapping it stores the opposite as an override.
 * Both layouts use the shared ChatInfo option list, which checks the identity of the clicked row.
 */
public final class MuteMentionAll {
    private MuteMentionAll() { }

    private static final Patch PATCH = Patch.MUTE_ALL_NOTIFICATIONS;
    private static final String TAG = "MuteMentionAll";
    private static final String GROUP_PREFIX = "group_";
    private static final String BLOCK = "block";
    private static final String ALLOW = "allow";
    /** ChatInfo option id; native ids stay below 100 and the chat head option uses 0x4e7a. */
    private static final int ROW_ID = 0x4e7b;

    private static final String TITLE_VI = "Chặn thông báo @All";
    private static final String TITLE_EN = "Block @All notifications";
    private static final String SUBTITLE_VI = "Chỉ áp dụng khi đã tắt thông báo hội thoại này";
    private static final String SUBTITLE_EN = "Applies only when this conversation is muted";
    public static boolean isEnabledGlobally(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.MUTE_ALL_IN_MUTED_GROUPS, false);
    }

    public static void setEnabledGlobally(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.MUTE_ALL_IN_MUTED_GROUPS, enabled).apply();
        ZaxorLog.i(PATCH, TAG, "setting mute_mention_all_muted_groups=" + enabled);
    }

    private static boolean isGroup(String uid) {
        return uid != null && uid.startsWith(GROUP_PREFIX) && uid.length() > GROUP_PREFIX.length();
    }

    static String overrideKey(String account, String uid) {
        if (account == null || account.isEmpty() || !isGroup(uid)) return null;
        return ZaxorPrefs.MUTE_ALL_GROUP_OVERRIDE + account + ":" + uid;
    }

    /**
     * Effective setting for a group conversation uid ("group_<id>"): the per-group override when set,
     * otherwise the global toggle. Non-group uids and any failure return false, so the notification shows.
     */
    public static boolean shouldBlock(String uid) {
        try {
            if (!isGroup(uid)) return false;
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
            if (ZaxorPrefs.bool(context, ZaxorPrefs.MUTE_ALL_IN_QUIET_HOURS, false)
                    && app.zaxor.extension.zalo.messages.ZaloWorkQuietSchedule.isQuietNow(context)) {
                return true;
            }
            String account = ZaloEnv.currentAccount(PATCH);
            String key = overrideKey(account, uid);
            return key != null && effective(ZaxorPrefs.of(context), key) &&
                account.equals(ZaloEnv.currentAccount(PATCH));
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "group setting lookup failed", failure);
            return false;
        }
    }

    private static boolean effective(SharedPreferences prefs, String key) {
        return resolveOverride(prefs.getString(key, null),
            prefs.getBoolean(ZaxorPrefs.MUTE_ALL_IN_MUTED_GROUPS, false));
    }

    static boolean resolveOverride(String override, boolean global) {
        if (BLOCK.equals(override)) return true;
        if (ALLOW.equals(override)) return false;
        return global;
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.OriginBoundFeature() {
            @Override public Patch patch() { return PATCH; }
            @Override public int[] ids() { return new int[] { ROW_ID }; }

            @Override public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                if (chat.type != 2) return;
                Context context = ZaloEnv.appContext(PATCH);
                String key = overrideKey(chat.account, chat.uid);
                if (context == null || key == null || ZaxorPrefs.isMasterPaused(context)) return;
                boolean vi = ZaloEnv.isVietnamese(PATCH, context);
                int icon = context.getResources().getIdentifier("zds_ic_mentioned_message_line_24", "drawable",
                    context.getPackageName());
                rows.add(0, new ChatInfoRows.Row(ROW_ID, icon, 0, vi ? TITLE_VI : TITLE_EN,
                    vi ? SUBTITLE_VI : SUBTITLE_EN, effective(ZaxorPrefs.of(context), key)));
            }

            @Override public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Context context = ZaloEnv.appContext(PATCH);
                return id == ROW_ID && chat.type == 2 && context != null &&
                    toggle(context, chat.account, chat.uid);
            }
        });
    }

    /** Stores the opposite of the effective value as this group's override. */
    private static boolean toggle(Context context, String account, String uid) {
        String key = overrideKey(account, uid);
        if (key == null || ZaxorPrefs.isMasterPaused(context)) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        boolean block = !effective(prefs, key);
        if (!account.equals(ZaloEnv.currentAccount(PATCH))) return false;
        prefs.edit().putString(key, block ? BLOCK : ALLOW).apply();
        ZaxorLog.i(PATCH, TAG, "group override set to " + (block ? BLOCK : ALLOW));
        return true;
    }

}
