/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ShareSheetPinnedChats.java
// Java / Android API 26+ / Clean-room Share & Forward Sheet Pinned Chats promoter + ChatInfo toggle

package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Keeps user-pinned chats (and optionally My Cloud {@code 204278670}) pinned at the very top of
 * Zalo's Share / Forward target sheet ({@code ShareView}) without disturbing section header rows.
 */
public final class ShareSheetPinnedChats {
    private static final String TAG = "ShareSheetPinnedChats";
    public static final int CHAT_INFO_ROW_ID = 0x4e8c;
    public static final String MY_CLOUD_UID = "204278670";
    private static final int MAX_PINNED_TARGETS = 20;

    private ShareSheetPinnedChats() { }

    /** Baked by {@code ShareSheetPinnedPatch}: comma-separated ArrayList field names on {@code ShareView}. */
    public static String bakedShareListFields() {
        return "E2,C2";
    }

    /** Baked by {@code ShareSheetPinnedPatch}: UID String field name on {@code ContactProfile} (e.g. "c"). */
    public static String bakedProfileUidField() {
        return "c";
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SHARE_SHEET_PINNED_ENABLED, true);
    }

    public static boolean isMyCloudAutoPinned(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SHARE_SHEET_PIN_MY_CLOUD, true);
    }

    private static String prefKey() {
        String acct = ZaloEnv.currentAccount(Patch.SHARE_SHEET_PINNED_CHATS);
        return ZaxorPrefs.SHARE_SHEET_PINNED_UIDS + (acct == null || acct.isEmpty() ? "default" : acct);
    }

    public static Set<String> getPinnedUids(Context context) {
        if (context == null) return Collections.emptySet();
        String raw = ZaxorPrefs.of(context).getString(prefKey(), "");
        return parseUidOrder(raw);
    }

    public static boolean isPinned(Context context, String uid) {
        if (context == null || uid == null || uid.isEmpty()) return false;
        return getPinnedUids(context).contains(uid);
    }

    public static boolean togglePinned(Context context, String uid) {
        if (context == null || uid == null || uid.isEmpty()) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        LinkedHashSet<String> set = new LinkedHashSet<>(parseUidOrder(prefs.getString(prefKey(), "")));
        boolean nowPinned;
        if (set.contains(uid)) {
            set.remove(uid);
            nowPinned = false;
        } else {
            if (set.size() >= MAX_PINNED_TARGETS) {
                String oldest = set.iterator().next();
                set.remove(oldest);
            }
            set.add(uid);
            nowPinned = true;
        }
        prefs.edit().putString(prefKey(), serializeUidOrder(set)).apply();
        return nowPinned;
    }

    /** Pure-JVM CSV serializer/parser preserving insertion order (unit-tested). */
    public static LinkedHashSet<String> parseUidOrder(String raw) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("-") && out.size() < MAX_PINNED_TARGETS) {
                out.add(trimmed);
            }
        }
        return out;
    }

    public static String serializeUidOrder(Set<String> uids) {
        if (uids == null || uids.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String u : uids) {
            if (u == null || u.trim().isEmpty() || u.startsWith("-")) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(u.trim());
        }
        return sb.toString();
    }

    /**
     * Pure-JVM stable list promoter: moves items whose UID is in {@code pinnedOrder} (plus
     * {@code MY_CLOUD_UID} when {@code pinMyCloud} is true) immediately after any leading section
     * header rows (negative IDs like {@code "-1"}, {@code "-10"}, {@code "-11"}), preserving exact
     * pin priority order and relative order of all non-pinned items.
     */
    public static <T> List<T> reorderTargets(List<T> items, Set<String> pinnedOrder, boolean pinMyCloud,
            UidExtractor<T> extractor) {
        if (items == null || items.size() <= 1 || extractor == null) return items;
        LinkedHashSet<String> effectivePins = new LinkedHashSet<>();
        if (pinMyCloud) effectivePins.add(MY_CLOUD_UID);
        if (pinnedOrder != null) effectivePins.addAll(pinnedOrder);
        if (effectivePins.isEmpty()) return items;

        List<T> leadingHeaders = new ArrayList<>();
        int idx = 0;
        while (idx < items.size()) {
            String uid = extractor.uidOf(items.get(idx));
            if (uid != null && uid.startsWith("-")) {
                leadingHeaders.add(items.get(idx));
                idx++;
            } else {
                break;
            }
        }

        List<T> pinnedBuckets = new ArrayList<>();
        List<T> rest = new ArrayList<>(items.size() - idx);
        List<T> candidates = items.subList(idx, items.size());
        // Place pinned targets in exact effectivePins order
        for (String pinUid : effectivePins) {
            for (T item : candidates) {
                if (pinUid.equals(extractor.uidOf(item))) {
                    pinnedBuckets.add(item);
                }
            }
        }
        if (pinnedBuckets.isEmpty()) return items;
        for (T item : candidates) {
            String uid = extractor.uidOf(item);
            if (uid == null || !effectivePins.contains(uid)) {
                rest.add(item);
            }
        }
        List<T> out = new ArrayList<>(items.size());
        out.addAll(leadingHeaders);
        out.addAll(pinnedBuckets);
        out.addAll(rest);
        return out;
    }

    public interface UidExtractor<T> {
        String uidOf(T item);
    }

    /** Hooked at entry of {@code ShareView.R7()V} so pinned chats float to the top of Share/Forward lists. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void promoteInShareView(Object shareView) {
        if (shareView == null) return;
        try {
            Context context = ZaloEnv.appContext(Patch.SHARE_SHEET_PINNED_CHATS);
            if (!isEnabled(context)) return;
            Set<String> pins = getPinnedUids(context);
            boolean pinCloud = isMyCloudAutoPinned(context);
            if (pins.isEmpty() && !pinCloud) return;

            String uidFieldName = bakedProfileUidField();
            String fieldSpec = bakedShareListFields();
            boolean changedAny = false;
            for (String fieldName : fieldSpec.split(",")) {
                String fn = fieldName.trim();
                if (fn.isEmpty()) continue;
                Field listField = ZaloReflectCache.findField(shareView.getClass(), fn);
                if (listField == null) continue;
                Object val = listField.get(shareView);
                if (!(val instanceof ArrayList)) continue;
                ArrayList list = (ArrayList) val;
                if (list.size() <= 1) continue;
                List reordered = reorderTargets(list, pins, pinCloud,
                    item -> extractProfileUid(item, uidFieldName));
                if (reordered != list) {
                    list.clear();
                    list.addAll(reordered);
                    changedAny = true;
                }
            }
            if (changedAny) Hits.shareSheetPinnedChats();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.SHARE_SHEET_PINNED_CHATS, TAG, "promoteInShareView failed", failure);
        }
    }

    private static String extractProfileUid(Object profile, String uidFieldName) {
        if (profile == null) return null;
        try {
            Field f = ZaloReflectCache.findField(profile.getClass(), uidFieldName);
            Object v = f == null ? null : f.get(profile);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Registers the "Ghim lên bảng Chia sẻ / Chuyển tiếp" switch row in Chat Info. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.SHARE_SHEET_PINNED_CHATS; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.SHARE_SHEET_PINNED_CHATS);
                if (!isEnabled(context) || chat == null || chat.uid == null || chat.uid.isEmpty()) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.SHARE_SHEET_PINNED_CHATS, context);
                boolean pinned = isPinned(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context,
                    "zds_ic_pin_line_24", "zds_ic_share_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(
                    CHAT_INFO_ROW_ID,
                    icon,
                    tint,
                    vi ? "Ghim lên bảng Chia sẻ (Aurora)" : "Pin to Share sheet (Aurora)",
                    vi ? "Luôn hiện hội thoại này trên đầu danh sách Chia sẻ / Chuyển tiếp"
                        : "Always keep this chat at the top of Share & Forward sheet",
                    pinned
                ));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Context context = ZaloEnv.appContext(Patch.SHARE_SHEET_PINNED_CHATS);
                if (context == null || chat == null || chat.uid == null || chat.uid.isEmpty()) return false;
                boolean nowPinned = togglePinned(context, chat.uid);
                Hits.shareSheetPinnedChats();
                boolean vi = ZaloEnv.isVietnamese(Patch.SHARE_SHEET_PINNED_CHATS, context);
                Toast.makeText(context,
                    nowPinned
                        ? (vi ? "Đã ghim lên đầu bảng Chia sẻ" : "Pinned to Share sheet")
                        : (vi ? "Đã bỏ ghim khỏi bảng Chia sẻ" : "Unpinned from Share sheet"),
                    Toast.LENGTH_SHORT).show();
                return true;
            }
        });
    }
}
