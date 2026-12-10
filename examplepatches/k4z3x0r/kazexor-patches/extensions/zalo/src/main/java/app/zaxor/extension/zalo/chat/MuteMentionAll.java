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
import android.text.SpannableString;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Blocks @All and server-forced notifications in muted group chats. The patch decides per message in
 * smali (muted, @All or forced, not a mention of me) and asks {@link #shouldBlock} only for the group
 * setting: a local per-group override ("block"/"allow") when set, otherwise the global toggle (off by
 * default). The group ChatInfo row shows the effective value; tapping it stores the opposite as an override.
 * Both group ChatInfo menus are covered: the legacy option list (object rows, {@link #createGroupRow}) and
 * the v2 right menu (the patch builds Zalo's own switch row from {@link #v2TitleRes} and friends and routes
 * clicks on {@link #ROW_ID} to {@link #toggleGroup}).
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
    /**
     * Zalo strings whose whole value is "%s" in every locale (aapt2 dump of 26.11.01). The v2 right menu
     * only renders resource text, so the row text is passed as the single format argument of one of these.
     */
    private static final String[] PASSTHROUGH_STRINGS = {
        "str_zcloud_branding", "str_connect_feature_my_cloud", "str_my_cloud_quota_action_bar",
    };
    /** Resolved passthrough string id: -1 not resolved yet, 0 none valid (the patch then adds no row). */
    private static volatile int passthroughRes = -1;

    /** Rows built by {@link #createGroupRow}, mapped to their group uid; built off the main thread. */
    private static final Map<Object, String> ROWS = Collections.synchronizedMap(new WeakHashMap<>());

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

    private static String overrideKey(String uid) {
        String account = ZaloEnv.currentAccount(PATCH);
        return ZaxorPrefs.MUTE_ALL_GROUP_OVERRIDE + (account == null ? "" : account) + ":" + uid;
    }

    /**
     * Effective setting for a group conversation uid ("group_<id>"): the per-group override when set,
     * otherwise the global toggle. Non-group uids and any failure return false, so the notification shows.
     */
    public static boolean shouldBlock(String uid) {
        try {
            if (!isGroup(uid)) return false;
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return false;
            return effective(ZaxorPrefs.of(context), uid);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "group setting lookup failed", failure);
            return false;
        }
    }

    private static boolean effective(SharedPreferences prefs, String uid) {
        String override = prefs.getString(overrideKey(uid), null);
        if (BLOCK.equals(override)) return true;
        if (ALLOW.equals(override)) return false;
        return prefs.getBoolean(ZaxorPrefs.MUTE_ALL_IN_MUTED_GROUPS, false);
    }

    /**
     * Builds the group ChatInfo row from the class of {@code template} (Zalo's option model, here the
     * native Mute button) using its (id, icon, SpannableString title, divider) constructor. The patch
     * sets the switch fields and adds the row to the list. Returns null to add nothing.
     */
    public static Object createGroupRow(Object template, String uid) {
        try {
            if (template == null || !isGroup(uid)) return null;
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return null;
            boolean vietnamese = ZaloEnv.isVietnamese(PATCH, context);
            int icon = context.getResources().getIdentifier("zds_ic_mentioned_message_line_24", "drawable",
                context.getPackageName());
            SpannableString title = new SpannableString(vietnamese ? "Chặn thông báo @All" : "Block @All notifications");
            Object row = template.getClass()
                .getConstructor(int.class, int.class, SpannableString.class, boolean.class)
                .newInstance(ROW_ID, icon, title, true);
            setSubtitle(row, vietnamese ? "Chỉ áp dụng khi đã tắt thông báo hội thoại này"
                : "Applies only when this conversation is muted");
            ROWS.put(row, uid);
            return row;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "unable to build group option row", failure);
            return null;
        }
    }

    /** Subtitle line of Zalo's option model (String field f, rendered under the title when non-empty). */
    private static void setSubtitle(Object row, String subtitle) {
        try {
            Field field = row.getClass().getField("f");
            if (field.getType() != String.class) throw new NoSuchFieldException("f is not a String");
            field.set(row, subtitle);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "option subtitle unavailable (field f)", failure);
        }
    }

    /**
     * Click hook at the start of the group ChatInfo option handler. Returns true for our row after storing
     * the opposite of the effective value as this group's override; the patch then rebuilds the list.
     * Any other option returns false and keeps native handling.
     */
    public static boolean handleGroupOption(Object option) {
        if (option == null) return false;
        String uid = ROWS.get(option);
        if (uid == null) return false;
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return true;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            toggle(ZaxorPrefs.of(context), uid);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.w(PATCH, TAG, "unable to update group setting", failure);
        }
        return true;
    }

    /** Stores the opposite of the effective value as this group's override. */
    private static void toggle(SharedPreferences prefs, String uid) {
        boolean block = !effective(prefs, uid);
        prefs.edit().putString(overrideKey(uid), block ? BLOCK : ALLOW).apply();
        ZaxorLog.i(PATCH, TAG, "group override set to " + (block ? BLOCK : ALLOW));
    }

    // ---- v2 right menu (switch row built in smali; every helper runs off the main thread and never throws) ----

    /**
     * Click hook for the v2 right menu row ({@link #ROW_ID}); {@code uid} is the conversation uid
     * ("group_<id>"). The patch rebuilds the menu afterwards so the switch shows the new value.
     */
    public static void toggleGroup(String uid) {
        try {
            if (!isGroup(uid)) return;
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return;
            toggle(ZaxorPrefs.of(context), uid);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.w(PATCH, TAG, "unable to update group setting", failure);
        }
    }

    /**
     * Id of a Zalo string that formats to exactly its single argument, verified with
     * {@code getString(id, "x").equals("x")}; 0 when none is valid, and the patch then skips the row.
     */
    public static int v2TitleRes() {
        int cached = passthroughRes;
        if (cached >= 0) return cached;
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return 0;
            int resolved = findPassthroughString(context);
            passthroughRes = resolved;
            if (resolved == 0) ZaxorLog.w(PATCH, TAG, "no \"%s\" passthrough string; v2 menu row disabled");
            return resolved;
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "passthrough string lookup failed", failure);
            return 0;
        }
    }

    private static int findPassthroughString(Context context) {
        String pkg = context.getPackageName();
        for (String name : PASSTHROUGH_STRINGS) {
            try {
                int id = context.getResources().getIdentifier(name, "string", pkg);
                if (id != 0 && "x".equals(context.getString(id, "x"))) return id;
            } catch (RuntimeException failure) {
                ZaxorLog.swallowedOnce(PATCH, TAG, "passthrough string " + name + " unusable", failure);
            }
        }
        return 0;
    }

    /** Format arguments for the v2 row title (one string, shown through the passthrough resource). */
    public static List<Object> v2TitleArgs() {
        return Collections.<Object>singletonList(vietnamese() ? TITLE_VI : TITLE_EN);
    }

    /** Format arguments for the v2 row subtitle. */
    public static List<Object> v2SubtitleArgs() {
        return Collections.<Object>singletonList(vietnamese() ? SUBTITLE_VI : SUBTITLE_EN);
    }

    /** Row icon: the mention icon, falling back to the notification icon; 0 (no icon) when neither exists. */
    public static int v2RowIcon() {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null) return 0;
            String pkg = context.getPackageName();
            int icon = context.getResources().getIdentifier("zds_ic_mentioned_message_line_24", "drawable", pkg);
            if (icon == 0) icon = context.getResources().getIdentifier("zds_ic_notif_line_24", "drawable", pkg);
            return icon;
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "row icon lookup failed", failure);
            return 0;
        }
    }

    private static boolean vietnamese() {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            return context != null && ZaloEnv.isVietnamese(PATCH, context);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(PATCH, TAG, "language lookup failed", failure);
            return false;
        }
    }
}
