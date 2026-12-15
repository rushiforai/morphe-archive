/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaloI18n;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Clean-Room Per-Chat Stealth Privacy Override.
 *
 * <p>Uses an O(1) lock-free {@link ConcurrentHashMap} cache for hot-path Read-Receipt &amp; Typing
 * checks, with per-account isolation and instant cache invalidation on preference/Master-Pause changes.</p>
 */
public final class PerChatStealthRules {
    private static final String TAG = "PerChatStealthRules";
    private static final int MENU_ITEM_PER_CHAT_STEALTH = 0x5A62;
    private static final int CHAT_INFO_ROW_STEALTH = 0x4E92;

    public static final int MODE_DEFAULT = 0;
    public static final int MODE_ALWAYS_STEALTH = 1;
    public static final int MODE_ALWAYS_VISIBLE = 2;

    private static final ConcurrentHashMap<String, Integer> MODE_CACHE = new ConcurrentHashMap<>();
    private static volatile String activeConvId = "";

    private PerChatStealthRules() { }

    public static void invalidateCache() {
        MODE_CACHE.clear();
    }

    public static void setActiveConversation(String convId) {
        activeConvId = convId == null ? "" : convId.trim();
    }

    public static String activeConversation() {
        return activeConvId;
    }

    public static int normalizeMode(int raw) {
        if (raw == MODE_ALWAYS_STEALTH || raw == MODE_ALWAYS_VISIBLE) return raw;
        return MODE_DEFAULT;
    }

    private static String prefKey(String convId) {
        String acct = ZaloEnv.currentAccount(Patch.HIDE_READ_RECEIPTS);
        String prefix = (acct == null || acct.isEmpty()) ? "default" : acct;
        return ZaxorPrefs.PER_CHAT_STEALTH_PREFIX + prefix + ":" + convId;
    }

    public static int modeForChat(Context context, String convId) {
        if (context == null || convId == null || convId.trim().isEmpty()) return MODE_DEFAULT;
        if (ZaxorPrefs.isMasterPaused(context)) return MODE_DEFAULT;
        String key = prefKey(convId.trim());
        Integer cached = MODE_CACHE.get(key);
        if (cached != null) return cached;
        int resolved = normalizeMode(ZaxorPrefs.integer(context, key, MODE_DEFAULT));
        if (MODE_CACHE.size() > 512) MODE_CACHE.clear();
        MODE_CACHE.put(key, resolved);
        return resolved;
    }

    public static void setModeForChat(Context context, String convId, int mode) {
        if (context == null || convId == null || convId.trim().isEmpty()) return;
        int norm = normalizeMode(mode);
        String key = prefKey(convId.trim());
        SharedPreferences.Editor ed = ZaxorPrefs.of(context).edit();
        if (norm == MODE_DEFAULT) {
            ed.remove(key);
        } else {
            ed.putInt(key, norm);
        }
        ed.apply();
        MODE_CACHE.put(key, norm);
    }

    /** Pure decision resolver for unit tests and runtime stealth hooks. */
    public static boolean resolveEffectiveStealth(int perChatMode, boolean globalHidden) {
        int m = normalizeMode(perChatMode);
        if (m == MODE_ALWAYS_STEALTH) return true;
        if (m == MODE_ALWAYS_VISIBLE) return false;
        return globalHidden;
    }

    /** Resolves effective stealth for the currently active conversation in O(1). */
    public static boolean resolveForActiveChat(Context context, boolean globalHidden) {
        String cid = activeConvId;
        if (context == null || cid == null || cid.isEmpty()) return globalHidden;
        return resolveEffectiveStealth(modeForChat(context, cid), globalHidden);
    }

    /** Registers the per-chat stealth rule picker on the conversation long-press menu. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context,
                    String convId, Object conversationRow) {
                try {
                    boolean vi = "vi".equals(ZaloI18n.effectiveLang(context));
                    int cur = modeForChat(context, convId);
                    String badge = cur == MODE_ALWAYS_STEALTH
                        ? (vi ? " [Luôn ẩn]" : " [Always Stealth]")
                        : (cur == MODE_ALWAYS_VISIBLE ? (vi ? " [Luôn hiện]" : " [Always Visible]") : "");
                    String title = (vi ? "Ẩn danh riêng chat này" : "Per-chat stealth rule") + badge;
                    Object row = ConversationMenuRegistry.createItem(menuView, MENU_ITEM_PER_CHAT_STEALTH, null, title);
                    if (row != null) items.add(row);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.HIDE_READ_RECEIPTS, TAG, "appendItems failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context,
                    String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_PER_CHAT_STEALTH) return false;
                Activity activity = ZaloEnv.topActivity(context);
                if (activity == null) return true;
                String name = ConversationMenuRegistry.extractConversationTitle(conversationRow, convId);
                openPickerDialog(activity, convId, name, null);
                return true;
            }
        });
    }

    /** Registers the per-chat stealth rule row inside ChatInfo ("Options"). */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override
            public Patch patch() {
                return Patch.HIDE_READ_RECEIPTS;
            }

            @Override
            public int[] ids() {
                return new int[] { CHAT_INFO_ROW_STEALTH };
            }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context ctx = ZaloEnv.appContext(Patch.HIDE_READ_RECEIPTS);
                if (ctx == null || ZaxorPrefs.isMasterPaused(ctx)) return;
                boolean vi = "vi".equals(ZaloI18n.effectiveLang(ctx));
                int cur = modeForChat(ctx, chat.uid);
                String sub = cur == MODE_ALWAYS_STEALTH
                    ? (vi ? "Đang chọn: Luôn ẩn Đã xem & Đang nhập" : "Current: Always Stealth (hide seen & typing)")
                    : (cur == MODE_ALWAYS_VISIBLE
                        ? (vi ? "Đang chọn: Luôn hiện Đã xem & Đang nhập" : "Current: Always Visible (allow seen & typing)")
                        : (vi ? "Đang chọn: Theo cài đặt toàn cục" : "Current: Follow global settings"));
                rows.add(new ChatInfoRows.Row(
                    CHAT_INFO_ROW_STEALTH, 0, 0,
                    vi ? "Chế độ ẩn danh riêng chat này" : "Per-chat stealth rule",
                    sub, null
                ));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                if (id != CHAT_INFO_ROW_STEALTH) return false;
                Activity activity = ZaloEnv.topActivity(null);
                if (activity != null) {
                    openPickerDialog(activity, chat.uid, chat.name(), chat::refresh);
                }
                return false;
            }
        });
    }

    public static void openPickerDialog(final Activity activity, final String convId,
            final String chatTitle, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equals(ZaloI18n.effectiveLang(activity));
        final boolean darkMode = (activity.getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
            == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        final int cur = modeForChat(activity, convId);
        String[] choices = new String[] {
            vi ? "Theo cài đặt toàn cục (Mặc định)" : "Follow global settings (Default)",
            vi ? "Luôn ẩn Đã xem & Đang nhập riêng chat này" : "Always Stealth (hide seen & typing here)",
            vi ? "Luôn hiện Đã xem & Đang nhập (Người thân/Sếp)" : "Always Visible (allow seen & typing here)"
        };
        String label = (chatTitle != null && !chatTitle.trim().isEmpty()) ? chatTitle.trim() : convId;
        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle((vi ? "Chế độ ẩn danh: " : "Stealth rule: ") + label)
            .setSingleChoiceItems(choices, cur, (dlg, which) -> {
                setModeForChat(activity, convId, which);
                Toast.makeText(activity, choices[which], Toast.LENGTH_SHORT).show();
                if (onUpdated != null) onUpdated.run();
                dlg.dismiss();
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }
}
