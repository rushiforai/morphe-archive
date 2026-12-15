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
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Lets the user long-press any conversation in the Messages tab to toggle Read-only mode,
 * hiding the composer, reaction picker, quick-heart, and call buttons to prevent accidental sends.
 */
public final class ReadOnlyChats {
    private static final String TAG = "ReadOnlyChats";
    public static final int MENU_ITEM_ID = 0x5A58524F; // "ZXRO"
    private static volatile boolean activeConvLocked;

    private ReadOnlyChats() { }

    public static boolean isFeatureEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.READ_ONLY_CHATS, true);
    }

    private static String prefsKey(Context context) {
        String account = ZaloEnv.currentAccount(Patch.READ_ONLY_CHATS);
        return ZaxorPrefs.READ_ONLY_CHAT_IDS + (account == null || account.isEmpty() ? "default" : account);
    }

    public static boolean isChatLocked(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        if (!isFeatureEnabled(context)) return false;
        Set<String> locked = ZaxorPrefs.of(context).getStringSet(prefsKey(context), Collections.emptySet());
        return locked != null && locked.contains(convId);
    }

    public static boolean toggleChatLock(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String key = prefsKey(context);
        Set<String> current = prefs.getStringSet(key, Collections.emptySet());
        Set<String> updated = new HashSet<>(current != null ? current : Collections.emptySet());
        boolean nowLocked;
        if (updated.contains(convId)) {
            updated.remove(convId);
            nowLocked = false;
        } else {
            updated.add(convId);
            nowLocked = true;
        }
        prefs.edit().putStringSet(key, updated).apply();
        ZaxorLog.i(Patch.READ_ONLY_CHATS, TAG, "toggle locked=" + nowLocked + " total=" + updated.size());
        return nowLocked;
    }

    public static void registerMenuContributor() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                appendMenuItem(items, menuView, context, convId);
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null && convId != null && !convId.isEmpty()) {
                    boolean locked = toggleChatLock(context, convId);
                    boolean vietnamese = ZaloEnv.isVietnamese(Patch.READ_ONLY_CHATS, context);
                    String toast = locked
                        ? (vietnamese ? "Đã khóa chỉ đọc hội thoại này" : "Read-only mode enabled")
                        : (vietnamese ? "Đã mở khóa chỉ đọc" : "Read-only mode disabled");
                    Toast.makeText(context, toast, Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
    }

    private static void appendMenuItem(List<Object> items, Object menuView, Context context, String convId) {
        if (items == null || menuView == null || context == null || convId == null || convId.isEmpty()) return;
        if (!isFeatureEnabled(context)) return;
        try {
            boolean locked = isChatLocked(context, convId);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.READ_ONLY_CHATS, context);
            String title = locked
                ? (vietnamese ? "Mở khóa chỉ đọc" : "Disable read-only")
                : (vietnamese ? "Khóa chỉ đọc" : "Enable read-only");
            boolean dark = ZaloUi.isDarkMode(context);
            Drawable icon = ZaloUi.zdsIcon(context, locked ? "unlock" : "lock", dark);
            items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.READ_ONLY_CHATS, TAG, "appendMenuItem failed", failure);
        }
    }

    public static void applyInputBar(View inputBar, String convId) {
        PerChatStealthRules.setActiveConversation(convId);
        if (inputBar == null || convId == null) {
            activeConvLocked = false;
            return;
        }
        try {
            Context context = inputBar.getContext();
            activeConvLocked = isChatLocked(context, convId);
            if (!activeConvLocked) return;
            if (!(inputBar instanceof ViewGroup)) {
                inputBar.setVisibility(View.GONE);
                return;
            }
            ViewGroup group = (ViewGroup) inputBar;
            if (group.findViewWithTag("zaxor-readonly-banner") != null) return;
            for (int i = 0; i < group.getChildCount(); i++) {
                group.getChildAt(i).setVisibility(View.GONE);
            }
            boolean dark = ZaloUi.isDarkMode(context, inputBar);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.READ_ONLY_CHATS, context);
            int bg = dark ? 0xFF1A1D24 : 0xFFF4F6FA;
            int border = dark ? 0xFF2B303B : 0xFFE3E7EE;
            int textColor = dark ? 0xFFB8C0CC : 0xFF525A68;
            int badgeBg = dark ? 0x33FF4D6A : 0x22D92638;
            int accentColor = dark ? 0xFFFF6B81 : 0xFFC8102E;

            LinearLayout banner = new LinearLayout(context);
            banner.setTag("zaxor-readonly-banner");
            banner.setOrientation(LinearLayout.HORIZONTAL);
            banner.setGravity(Gravity.CENTER);
            banner.setBackgroundColor(bg);
            banner.setClickable(true);
            banner.setFocusable(true);
            int padV = dp(context, 13);
            int padH = dp(context, 16);
            banner.setPadding(padH, padV, padH, padV);

            TextView badge = new TextView(context);
            badge.setText(vietnamese ? "CHỈ ĐỌC" : "READ ONLY");
            badge.setTextColor(accentColor);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(context, 7), dp(context, 2), dp(context, 7), dp(context, 2));
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(dp(context, 10));
            pill.setColor(badgeBg);
            badge.setBackground(pill);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.setMarginEnd(dp(context, 8));
            banner.addView(badge, badgeLp);

            TextView label = new TextView(context);
            label.setText(vietnamese
                ? "Nhấn giữ hội thoại ở danh sách để mở khóa"
                : "Long-press chat in list to unlock");
            label.setTextColor(textColor);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            banner.addView(label);

            View divider = new View(context);
            divider.setBackgroundColor(border);

            LinearLayout wrapper = new LinearLayout(context);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1)));
            wrapper.addView(banner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            group.addView(wrapper, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.READ_ONLY_CHATS, TAG, "applyInputBar failed", failure);
        }
    }

    public static void applyReactionPicker(View picker) {
        if (picker != null && activeConvLocked) {
            picker.setVisibility(View.GONE);
        }
    }

    public static boolean shouldHideQuickHeart() {
        return activeConvLocked;
    }

    public static void applyActionBarButton(View button, int resId) {
        if (!activeConvLocked || button == null || resId == 0) return;
        try {
            String name = button.getResources().getResourceEntryName(resId).toLowerCase(Locale.ROOT);
            if (name.contains("call") || name.contains("video") || name.contains("add_member")
                    || name.contains("user_plus") || name.contains("invite")) {
                button.setVisibility(View.GONE);
            }
        } catch (Throwable ignored) { }
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
