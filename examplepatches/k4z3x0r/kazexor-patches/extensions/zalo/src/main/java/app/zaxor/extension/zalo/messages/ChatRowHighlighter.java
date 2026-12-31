/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Independent Aurora-styled chat row highlighter.
 * Lets the user long-press any conversation in the inbox to toggle a soft
 * Aurora highlight accent and border without altering unread state.
 */
public final class ChatRowHighlighter {
    private static final String TAG = "ChatRowHighlighter";
    private static final int MENU_ITEM_ID = 0x7a78_0301;
    private static final int ORIG_BG_TAG = 0x7a78_0302;
    private static final int HIGHLIGHT_ACTIVE_TAG = 0x7a78_0303;
    private static final WeakHashMap<View, String> BOUND_ROWS = new WeakHashMap<>();
    private static volatile boolean menuRegistered;

    private ChatRowHighlighter() { }

    public static boolean isFeatureEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_HIGHLIGHT_ENABLED, true);
    }

    public static Set<String> getHighlightedIds(Context context) {
        if (context == null) return Collections.emptySet();
        Set<String> stored = ZaxorPrefs.of(context).getStringSet(ZaxorPrefs.CHAT_HIGHLIGHT_IDS, null);
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    public static boolean isHighlighted(Context context, String convId) {
        if (convId == null || convId.isEmpty() || !isFeatureEnabled(context)) return false;
        return getHighlightedIds(context).contains(convId);
    }

    public static boolean toggleHighlight(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        Set<String> current = getHighlightedIds(context);
        boolean nowHighlighted;
        if (current.contains(convId)) {
            current.remove(convId);
            nowHighlighted = false;
        } else {
            current.add(convId);
            nowHighlighted = true;
        }
        ZaxorPrefs.of(context).edit().putStringSet(ZaxorPrefs.CHAT_HIGHLIGHT_IDS, current).apply();
        return nowHighlighted;
    }

    public static void registerMenu() {
        if (menuRegistered) return;
        menuRegistered = true;
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                Context ctx = context != null ? context : ZaloEnv.appContext(Patch.HIGHLIGHT_CHATS);
                if (convId == null || convId.isEmpty() || !isFeatureEnabled(ctx)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.HIGHLIGHT_CHATS, ctx);
                boolean active = isHighlighted(ctx, convId);
                String label = active
                    ? (vi ? "Bỏ đánh dấu nổi bật" : "Remove highlight")
                    : (vi ? "Đánh dấu nổi bật (Aurora)" : "Highlight chat (Aurora)");
                Drawable icon = ZaloUi.zdsIcon(ctx, "star", isDarkUi(ctx));
                try {
                    Object item = ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, label);
                    if (item != null) items.add(item);
                } catch (Throwable err) {
                    ZaxorLog.swallowedOnce(Patch.HIGHLIGHT_CHATS, TAG, "createItem failed", err);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_ID) return false;
                Context ctx = context != null ? context : ZaloEnv.appContext(Patch.HIGHLIGHT_CHATS);
                if (ctx == null || convId == null || convId.isEmpty()) return false;
                boolean active = toggleHighlight(ctx, convId);
                boolean vi = ZaloEnv.isVietnamese(Patch.HIGHLIGHT_CHATS, ctx);
                Toast.makeText(
                    ctx,
                    active
                        ? (vi ? "Đã đánh dấu nổi bật (Aurora)" : "Chat highlighted (Aurora)")
                        : (vi ? "Đã bỏ đánh dấu nổi bật" : "Chat highlight removed"),
                    Toast.LENGTH_SHORT
                ).show();
                refreshVisibleRows(convId, active);
                return true;
            }
        });
    }

    public static void onBindRow(View rowView, Object rowModel) {
        if (rowView == null) return;
        try {
            String convId = extractConvIdFromModel(rowModel);
            synchronized (BOUND_ROWS) {
                if (convId != null && !convId.isEmpty()) {
                    BOUND_ROWS.put(rowView, convId);
                } else {
                    BOUND_ROWS.remove(rowView);
                }
            }
            boolean active = convId != null && !convId.isEmpty() && isHighlighted(rowView.getContext(), convId);
            applyVisual(rowView, active);
        } catch (Throwable err) {
            ZaxorLog.swallowedOnce(Patch.HIGHLIGHT_CHATS, TAG, "onBindRow failed", err);
        }
    }

    private static void refreshVisibleRows(String targetConvId, boolean active) {
        synchronized (BOUND_ROWS) {
            for (Map.Entry<View, String> entry : BOUND_ROWS.entrySet()) {
                View v = entry.getKey();
                if (v != null && targetConvId.equals(entry.getValue())) {
                    v.post(() -> applyVisual(v, active));
                }
            }
        }
    }

    private static void applyVisual(View rowView, boolean active) {
        Boolean wasActive = (Boolean) rowView.getTag(HIGHLIGHT_ACTIVE_TAG);
        if (active) {
            if (wasActive == null || !wasActive) {
                if (rowView.getTag(ORIG_BG_TAG) == null && rowView.getBackground() != null) {
                    rowView.setTag(ORIG_BG_TAG, rowView.getBackground());
                }
                Context ctx = rowView.getContext();
                boolean dark = isDarkUi(ctx);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(ZaloUi.px(ctx, 10));
                bg.setColor(dark ? 0x2238BDF8 : 0x160068FF);
                bg.setStroke(ZaloUi.px(ctx, 1), dark ? 0xAA38BDF8 : 0x990068FF);
                rowView.setBackground(bg);
                rowView.setTag(HIGHLIGHT_ACTIVE_TAG, Boolean.TRUE);
            }
        } else if (Boolean.TRUE.equals(wasActive)) {
            Object orig = rowView.getTag(ORIG_BG_TAG);
            rowView.setBackground(orig instanceof Drawable ? (Drawable) orig : null);
            rowView.setTag(HIGHLIGHT_ACTIVE_TAG, Boolean.FALSE);
        }
    }

    private static boolean isDarkUi(Context context) {
        if (context == null) return false;
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static String extractConvIdFromModel(Object rowModel) {
        if (rowModel == null) return null;
        for (Method m : rowModel.getClass().getMethods()) {
            if (m.getParameterCount() == 0 && "com.zing.zalo.data.chat.model.tabmessage.Conversation".equals(m.getReturnType().getName())) {
                try {
                    Object conv = m.invoke(rowModel);
                    if (conv != null) {
                        Field b = ZaloReflectCache.findField(conv.getClass(), "b");
                        Object val = b != null ? b.get(conv) : null;
                        if (val instanceof String) return (String) val;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }
}
