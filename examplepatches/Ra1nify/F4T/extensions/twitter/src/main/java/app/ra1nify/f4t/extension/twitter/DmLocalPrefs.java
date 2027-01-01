package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Local DM preferences and client-side state in SharedPreferences. */
final class DmLocalPrefs {

    private static final String PREFS = "f4t_harpy_dm";
    private static final String KEY_PINNED_CONVS = "pinned_convs";
    private static final String KEY_MUTED_CONVS = "muted_convs";
    private static final String KEY_ACCEPTED_REQS = "accepted_reqs";
    private static final String KEY_BLOCKED_REQS = "blocked_reqs";
    private static final String KEY_PINNED_MSGS_PREFIX = "pinned_msgs_";
    private static final String KEY_DELETED_MSGS_PREFIX = "deleted_msgs_";
    private static final String KEY_EDITED_MSG_PREFIX = "edited_msg_";
    private static final String KEY_CHAT_THEME_PREFIX = "chat_theme_";
    private static final String KEY_VANISH_PREFIX = "vanish_sec_";
    private static final String KEY_ADMIN_PERM_PREFIX = "admin_perm_";

    /** Accent presets for conversation bubbles. */
    static final int[] THEME_COLORS = new int[] {
            0,          // 0: default Harpy theme.primary
            0xFF2196F3, // 1: ocean blue
            0xFFE91E63, // 2: rose
            0xFF26A69A, // 3: emerald teal
            0xFFFFA726, // 4: amber
            0xFF7E57C2  // 5: violet
    };

    static final int[] VANISH_OPTIONS_SEC = new int[] {
            0,          // off
            300,        // 5 min
            3600,       // 1 hour
            86400,      // 24 hours
            604800      // 7 days
    };

    private DmLocalPrefs() {
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String scopedKey(Context ctx, String key) {
        return key + "_" + HarpyAccount.activeScopeKey(ctx);
    }

    private static boolean validId(String id) {
        return id != null && !id.isEmpty();
    }

    private static Set<String> readSet(Context ctx, String key) {
        Set<String> raw = prefs(ctx).getStringSet(scopedKey(ctx, key), null);
        return raw != null ? new HashSet<String>(raw) : new HashSet<String>();
    }

    private static void writeSet(Context ctx, String key, Set<String> set) {
        prefs(ctx).edit().putStringSet(scopedKey(ctx, key), new HashSet<String>(set)).apply();
    }

    // ---- Pinned / muted conversations ----

    static boolean isConversationPinned(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return false;
        return readSet(ctx, KEY_PINNED_CONVS).contains(convId);
    }

    /** Copy of pinned conversation ids. */
    static Set<String> pinnedConversationIdsSnapshot(Context ctx) {
        if (ctx == null) return new HashSet<String>();
        return readSet(ctx, KEY_PINNED_CONVS);
    }

    static boolean toggleConversationPinned(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return false;
        Set<String> set = readSet(ctx, KEY_PINNED_CONVS);
        boolean pinned;
        if (set.contains(convId)) {
            set.remove(convId);
            pinned = false;
        } else {
            set.add(convId);
            pinned = true;
        }
        writeSet(ctx, KEY_PINNED_CONVS, set);
        return pinned;
    }

    static boolean isConversationMuted(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return false;
        return readSet(ctx, KEY_MUTED_CONVS).contains(convId);
    }

    /** Copy of muted conversation ids. */
    static Set<String> mutedConversationIdsSnapshot(Context ctx) {
        if (ctx == null) return new HashSet<String>();
        return readSet(ctx, KEY_MUTED_CONVS);
    }

    static boolean toggleConversationMuted(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return false;
        Set<String> set = readSet(ctx, KEY_MUTED_CONVS);
        boolean muted;
        if (set.contains(convId)) {
            set.remove(convId);
            muted = false;
        } else {
            set.add(convId);
            muted = true;
        }
        writeSet(ctx, KEY_MUTED_CONVS, set);
        return muted;
    }

    // ---- Message requests ----

    static boolean isRequestAccepted(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return false;
        return readSet(ctx, KEY_ACCEPTED_REQS).contains(convId);
    }

    /** Copy of accepted request ids. */
    static Set<String> acceptedRequestIdsSnapshot(Context ctx) {
        if (ctx == null) return new HashSet<String>();
        return readSet(ctx, KEY_ACCEPTED_REQS);
    }

    static void markRequestAccepted(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return;
        Set<String> set = readSet(ctx, KEY_ACCEPTED_REQS);
        set.add(convId);
        writeSet(ctx, KEY_ACCEPTED_REQS, set);
    }

    static boolean isRequestBlocked(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return false;
        return readSet(ctx, KEY_BLOCKED_REQS).contains(convId);
    }

    /** Copy of blocked request ids. */
    static Set<String> blockedRequestIdsSnapshot(Context ctx) {
        if (ctx == null) return new HashSet<String>();
        return readSet(ctx, KEY_BLOCKED_REQS);
    }

    static void markRequestBlocked(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return;
        Set<String> set = readSet(ctx, KEY_BLOCKED_REQS);
        set.add(convId);
        writeSet(ctx, KEY_BLOCKED_REQS, set);
    }

    // ---- Pinned / deleted / edited messages ----

    static List<String> getPinnedMessageIds(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) {
            return new ArrayList<String>();
        }
        return new ArrayList<String>(readSet(ctx, KEY_PINNED_MSGS_PREFIX + convId));
    }

    static boolean isMessagePinned(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return false;
        return readSet(ctx, KEY_PINNED_MSGS_PREFIX + convId).contains(msgId);
    }

    /** Copy of pinned message ids. */
    static Set<String> pinnedMessageIdsSnapshot(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return new HashSet<String>();
        return readSet(ctx, KEY_PINNED_MSGS_PREFIX + convId);
    }

    static boolean toggleMessagePinned(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return false;
        String key = KEY_PINNED_MSGS_PREFIX + convId;
        Set<String> set = readSet(ctx, key);
        boolean pinned;
        if (set.contains(msgId)) {
            set.remove(msgId);
            pinned = false;
        } else {
            set.add(msgId);
            pinned = true;
        }
        writeSet(ctx, key, set);
        return pinned;
    }

    static boolean isMessageDeleted(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return false;
        return readSet(ctx, KEY_DELETED_MSGS_PREFIX + convId).contains(msgId);
    }

    /** Copy of deleted message ids. */
    static Set<String> deletedMessageIdsSnapshot(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return new HashSet<String>();
        return readSet(ctx, KEY_DELETED_MSGS_PREFIX + convId);
    }

    static void markMessageDeleted(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return;
        String key = KEY_DELETED_MSGS_PREFIX + convId;
        Set<String> set = readSet(ctx, key);
        set.add(msgId);
        writeSet(ctx, key, set);
    }

    static void unmarkMessageDeleted(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return;
        String key = KEY_DELETED_MSGS_PREFIX + convId;
        Set<String> set = readSet(ctx, key);
        if (set.remove(msgId)) writeSet(ctx, key, set);
    }

    static String getEditedText(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return null;
        return prefs(ctx).getString(scopedKey(ctx, KEY_EDITED_MSG_PREFIX + convId + "_" + msgId),
                null);
    }

    static void setEditedText(Context ctx, String convId, String msgId, String text) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return;
        prefs(ctx).edit().putString(scopedKey(ctx, KEY_EDITED_MSG_PREFIX + convId + "_" + msgId),
                text != null ? text : "").apply();
    }

    static void clearEditedText(Context ctx, String convId, String msgId) {
        if (ctx == null || !validId(convId) || !validId(msgId)) return;
        prefs(ctx).edit().remove(scopedKey(ctx, KEY_EDITED_MSG_PREFIX + convId + "_" + msgId))
                .apply();
    }

    // ---- Chat theme & vanishing mode ----

    static int getChatThemeIndex(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return 0;
        int idx = prefs(ctx).getInt(scopedKey(ctx, KEY_CHAT_THEME_PREFIX + convId), 0);
        if (idx < 0 || idx >= THEME_COLORS.length) return 0;
        return idx;
    }

    static void setChatThemeIndex(Context ctx, String convId, int index) {
        if (ctx == null || !validId(convId)) return;
        int safe = Math.max(0, Math.min(index, THEME_COLORS.length - 1));
        prefs(ctx).edit().putInt(scopedKey(ctx, KEY_CHAT_THEME_PREFIX + convId), safe).apply();
    }

    static int resolveBubbleAccent(Context ctx, String convId, HarpyTheme theme) {
        int idx = getChatThemeIndex(ctx, convId);
        int custom = THEME_COLORS[idx];
        return custom != 0 ? custom : (theme != null ? theme.primary : 0xFF2196F3);
    }

    static int getVanishSeconds(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return 0;
        return prefs(ctx).getInt(scopedKey(ctx, KEY_VANISH_PREFIX + convId), 0);
    }

    static void setVanishSeconds(Context ctx, String convId, int seconds) {
        if (ctx == null || !validId(convId)) return;
        prefs(ctx).edit()
                .putInt(scopedKey(ctx, KEY_VANISH_PREFIX + convId), Math.max(0, seconds)).apply();
    }

    static String formatVanishLabel(int seconds) {
        if (seconds <= 0) return HarpyI18n.t("dm.vanish_off", "off");
        if (seconds < 3600) return (seconds / 60) + "m";
        if (seconds < 86400) return (seconds / 3600) + "h";
        return (seconds / 86400) + "d";
    }

    static int getAdminPermMask(Context ctx, String convId) {
        if (ctx == null || !validId(convId)) return 0;
        return prefs(ctx).getInt(scopedKey(ctx, KEY_ADMIN_PERM_PREFIX + convId), 0);
    }

    static void setAdminPermMask(Context ctx, String convId, int mask) {
        if (ctx == null || !validId(convId)) return;
        prefs(ctx).edit()
                .putInt(scopedKey(ctx, KEY_ADMIN_PERM_PREFIX + convId), mask & 0x3F).apply();
    }

    // ---- Local data accounting (Offline Center) ----

    static int countActiveScopeEntries(Context ctx) {
        if (ctx == null) return 0;
        String suffix = "_" + HarpyAccount.activeScopeKey(ctx);
        int count = 0;
        for (String key : prefs(ctx).getAll().keySet()) {
            if (key != null && key.endsWith(suffix)) count++;
        }
        return count;
    }

    static void clearActiveScope(Context ctx) {
        if (ctx == null) return;
        String suffix = "_" + HarpyAccount.activeScopeKey(ctx);
        SharedPreferences.Editor editor = prefs(ctx).edit();
        for (String key : prefs(ctx).getAll().keySet()) {
            if (key != null && key.endsWith(suffix)) editor.remove(key);
        }
        editor.apply();
    }
}
