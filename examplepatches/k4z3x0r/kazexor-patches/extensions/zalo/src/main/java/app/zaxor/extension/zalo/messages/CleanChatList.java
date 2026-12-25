/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.chat.ReadOnlyChats;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean Chat List privacy & declutter engine (120Hz scroll-optimized with in-memory caches and
 * recycled-row visibility restoration):
 * - Per-conversation (via shared long-press menu): hide preview, hide avatar, custom local display
 *   name (works on 1:1, Groups, and OAs), and suppress unread highlight/badge.
 * - Global toggles: hide timestamps, hide "Draft"/"Bản nháp", strip emojis from previews, and
 *   auto-suppress unread highlights on Read-only chats.
 * - Automatically redacts previews of biometrically locked conversations when BiometricLock is active.
 */
public final class CleanChatList {
    private static final String TAG = "CleanChatList";
    public static final int MENU_ITEM_ID = 0x5A58434C; // "ZXCL"
    public static final int MENU_ITEM_FLAG_ID = 0x5A58464C; // "ZXFL"
    private static final int MAX_CUSTOM_NAME_LENGTH = 80;
    private static final int MAX_CUSTOM_NAMES = 500;
    private static final Pattern MULTI_SPACE = Pattern.compile(" {2,}");

    private static boolean loggedRowTag;
    private static final int FLAG_HID_TIME = 1;
    private static final int FLAG_HID_AVATAR = 2;
    private static final int FLAG_HIGHLIGHTED = 4;
    private static final WeakHashMap<View, Integer> HIDDEN_STATE = new WeakHashMap<>();

    // Per-account in-memory caches (avoid JSON parsing & SharedPreferences scans on 120Hz row binds).
    private static final Object CACHE_LOCK = new Object();
    private static volatile String cachedAccount;
    private static volatile Set<String> cachedHiddenPreviews;
    private static volatile Set<String> cachedHiddenAvatars;
    private static volatile Set<String> cachedNoUnread;
    private static volatile Set<String> cachedHighlighted;
    private static volatile Map<String, String> cachedCustomNames;
    private static volatile Boolean cachedHideTime;
    private static volatile Boolean cachedHideDraft;
    private static volatile Boolean cachedStripEmojis;
    private static volatile Boolean cachedReadOnlyNoUnread;

    // Cached reflective handles for 120Hz bind hot path.
    private static volatile Method mGetMTime;
    private static volatile Method mGetMAvatar;
    private static volatile Method mGetMListItem;
    private static volatile Method mGetMUnreadBadge;
    private static volatile Method mVisSetter;
    private static volatile Method mPreviewSetter;
    private static volatile Method mTitleSetter;
    private static volatile Field fPreviewModule;
    private static volatile Class<?> cachedCharSeqCls;
    private static volatile Field cachedCharSeqField;

    private CleanChatList() { }

    /** Baked by {@code CleanChatListPatch}: preview CharSequence setter on list item module. */
    public static String bakedListItemPreviewSetter() {
        return "E0";
    }

    /** Baked by {@code CleanChatListPatch}: title CharSequence setter on list item module. */
    public static String bakedListItemTitleSetter() {
        return "H0";
    }

    /** Baked by {@code CleanChatListPatch}: visibility int setter on Zalo layout modules. */
    public static String bakedModuleVisibilitySetter() {
        return "o0";
    }

    /** Baked by {@code CleanChatListPatch}: preview text module field name on list item module. */
    public static String bakedListItemPreviewField() {
        return "Q1";
    }

    /** Invalidates cached global & per-account preferences (called on Settings/dialog updates). */
    public static void invalidateCache() {
        synchronized (CACHE_LOCK) {
            cachedAccount = null;
            cachedHiddenPreviews = null;
            cachedHiddenAvatars = null;
            cachedNoUnread = null;
            cachedHighlighted = null;
            cachedCustomNames = null;
            cachedHideTime = null;
            cachedHideDraft = null;
            cachedStripEmojis = null;
            cachedReadOnlyNoUnread = null;
        }
    }

    public static boolean isHideTimeEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedHideTime;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_HIDE_TIME, false);
        cachedHideTime = loaded;
        return loaded;
    }

    public static boolean isHideDraftEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedHideDraft;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_HIDE_DRAFT, false);
        cachedHideDraft = loaded;
        return loaded;
    }

    public static boolean isStripEmojisEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedStripEmojis;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_STRIP_EMOJIS, false);
        cachedStripEmojis = loaded;
        return loaded;
    }

    public static boolean isReadOnlyNoUnreadEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedReadOnlyNoUnread;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CLEAN_CHAT_READONLY_NO_UNREAD, false);
        cachedReadOnlyNoUnread = loaded;
        return loaded;
    }

    private static String acctSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.CLEAN_CHAT_LIST);
        return (acct == null || acct.isEmpty()) ? "default" : acct;
    }

    private static void ensureAccountCacheLocked(Context context, String suffix) {
        if (suffix.equals(cachedAccount) && cachedHiddenPreviews != null) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        Set<String> prev = prefs.getStringSet(ZaxorPrefs.CLEAN_CHAT_HIDDEN_PREVIEW_IDS + suffix, Collections.emptySet());
        Set<String> av = prefs.getStringSet(ZaxorPrefs.CLEAN_CHAT_HIDDEN_AVATAR_IDS + suffix, Collections.emptySet());
        Set<String> nu = prefs.getStringSet(ZaxorPrefs.CLEAN_CHAT_NO_UNREAD_IDS + suffix, Collections.emptySet());
        Set<String> hl = prefs.getStringSet(ZaxorPrefs.CLEAN_CHAT_HIGHLIGHTED_IDS + suffix, Collections.emptySet());
        cachedHiddenPreviews = prev == null ? Collections.emptySet() : new HashSet<>(prev);
        cachedHiddenAvatars = av == null ? Collections.emptySet() : new HashSet<>(av);
        cachedNoUnread = nu == null ? Collections.emptySet() : new HashSet<>(nu);
        cachedHighlighted = hl == null ? Collections.emptySet() : new HashSet<>(hl);
        cachedCustomNames = loadCustomNamesFromPrefs(prefs, suffix);
        cachedAccount = suffix;
    }

    private static void setInSet(Context context, String prefix, String convId, boolean present) {
        if (context == null || convId == null || convId.isEmpty()) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String suffix = acctSuffix();
        String key = prefix + suffix;
        Set<String> cur = prefs.getStringSet(key, Collections.emptySet());
        Set<String> next = new HashSet<>(cur != null ? cur : Collections.emptySet());
        if (present) {
            if (next.size() < MAX_CUSTOM_NAMES) next.add(convId);
        } else {
            next.remove(convId);
        }
        prefs.edit().putStringSet(key, next).apply();
        invalidateCache();
    }

    public static boolean isPreviewHidden(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        String suffix = acctSuffix();
        synchronized (CACHE_LOCK) {
            ensureAccountCacheLocked(context, suffix);
            return cachedHiddenPreviews.contains(convId);
        }
    }

    public static boolean isAvatarHidden(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        String suffix = acctSuffix();
        synchronized (CACHE_LOCK) {
            ensureAccountCacheLocked(context, suffix);
            return cachedHiddenAvatars.contains(convId);
        }
    }

    public static boolean isUnreadSuppressed(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        String suffix = acctSuffix();
        boolean inPerChat;
        synchronized (CACHE_LOCK) {
            ensureAccountCacheLocked(context, suffix);
            inPerChat = cachedNoUnread.contains(convId);
        }
        if (inPerChat) return true;
        return isReadOnlyNoUnreadEnabled(context) && ReadOnlyChats.isChatLocked(context, convId);
    }

    public static boolean isHighlighted(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty() || ZaxorPrefs.isMasterPaused(context)) return false;
        String suffix = acctSuffix();
        synchronized (CACHE_LOCK) {
            ensureAccountCacheLocked(context, suffix);
            return cachedHighlighted != null && cachedHighlighted.contains(convId);
        }
    }

    public static boolean toggleHighlighted(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        boolean next = !isHighlighted(context, convId);
        setInSet(context, ZaxorPrefs.CLEAN_CHAT_HIGHLIGHTED_IDS, convId, next);
        return next;
    }

    /** Builds a lightweight 4dp glowing accent edge bar + subtle tint drawable for flagged inbox rows. */
    private static Drawable buildHighlightOverlay(Context context, boolean dark) {
        int accent = ZaloUi.accentColor(dark);
        int tintAlpha = dark ? 0x1E000000 : 0x14000000;
        GradientDrawable tint = new GradientDrawable();
        tint.setColor(tintAlpha | (accent & 0x00FFFFFF));

        GradientDrawable bar = new GradientDrawable();
        bar.setColor(0xFF000000 | (accent & 0x00FFFFFF));
        float r = ZaloUi.px(context, 3);
        bar.setCornerRadii(new float[] { 0f, 0f, r, r, r, r, 0f, 0f });

        LayerDrawable layer = new LayerDrawable(new Drawable[] { tint, bar });
        int barW = Math.max(ZaloUi.px(context, 4), 6);
        int insetV = ZaloUi.px(context, 4);
        layer.setLayerGravity(1, Gravity.START | Gravity.FILL_VERTICAL);
        layer.setLayerWidth(1, barW);
        layer.setLayerInset(1, 0, insetV, 0, insetV);
        return layer;
    }

    public static String getCustomName(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return null;
        String suffix = acctSuffix();
        synchronized (CACHE_LOCK) {
            ensureAccountCacheLocked(context, suffix);
            String v = cachedCustomNames.get(convId);
            return (v == null || v.isEmpty()) ? null : v;
        }
    }

    public static void setCustomName(Context context, String convId, String rawName) {
        if (context == null || convId == null || convId.isEmpty()) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String suffix = acctSuffix();
        Map<String, String> map = loadCustomNamesFromPrefs(prefs, suffix);
        String clean = sanitizeDisplayName(rawName);
        if (clean.isEmpty()) {
            map.remove(convId);
        } else {
            if (!map.containsKey(convId) && map.size() >= MAX_CUSTOM_NAMES) {
                String oldest = map.keySet().iterator().next();
                map.remove(oldest);
            }
            map.put(convId, clean);
        }
        prefs.edit().putString(ZaxorPrefs.CLEAN_CHAT_CUSTOM_NAMES_PREFIX + suffix,
            SimpleJson.stringify(map, false)).apply();
        invalidateCache();
    }

    private static Map<String, String> loadCustomNamesFromPrefs(SharedPreferences prefs, String suffix) {
        Map<String, String> out = new LinkedHashMap<>();
        String raw = prefs.getString(ZaxorPrefs.CLEAN_CHAT_CUSTOM_NAMES_PREFIX + suffix, "");
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            Map<String, Object> parsed = SimpleJson.parseObject(raw);
            for (Map.Entry<String, Object> e : parsed.entrySet()) {
                if (e.getValue() instanceof String && out.size() < MAX_CUSTOM_NAMES) {
                    out.put(e.getKey(), (String) e.getValue());
                }
            }
        } catch (SimpleJson.ParseException | RuntimeException ignored) { }
        return out;
    }

    /** Strips control, Bidi override/isolate, zero-width, and tag chars, clamping without splitting surrogates. */
    public static String sanitizeDisplayName(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < raw.length()) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isISOControl(cp)
                    || cp == 0x061C || cp == 0xFEFF
                    || (cp >= 0x200B && cp <= 0x200F)
                    || cp == 0x2028 || cp == 0x2029
                    || (cp >= 0x202A && cp <= 0x202E)
                    || (cp >= 0x2066 && cp <= 0x2069)
                    || (cp >= 0xE0000 && cp <= 0xE007F)) {
                continue;
            }
            if (sb.length() + Character.charCount(cp) > MAX_CUSTOM_NAME_LENGTH) break;
            sb.appendCodePoint(cp);
        }
        return sb.toString().trim();
    }

    /** Pure emoji stripper for chat previews (keeps plain text clean; returns "[emoji]" if emoji-only). */
    public static String stripPreviewEmojis(String input) {
        if (input == null || input.isEmpty()) return input;
        StringBuilder sb = new StringBuilder(input.length());
        int stripped = 0;
        int i = 0;
        while (i < input.length()) {
            int cp = input.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == 0x20E3) {
                if (sb.length() > 0) {
                    char prev = sb.charAt(sb.length() - 1);
                    if ((prev >= '0' && prev <= '9') || prev == '#' || prev == '*') {
                        sb.setLength(sb.length() - 1);
                    }
                }
                stripped++;
            } else if (isEmojiCodePoint(cp)) {
                stripped++;
            } else {
                sb.appendCodePoint(cp);
            }
        }
        if (stripped == 0) return input;
        String trimmed = MULTI_SPACE.matcher(sb.toString().trim()).replaceAll(" ");
        return trimmed.isEmpty() ? "[emoji]" : trimmed;
    }

    private static boolean isEmojiCodePoint(int cp) {
        return (cp >= 0x1F300 && cp <= 0x1FAFF)
            || (cp >= 0x1F1E6 && cp <= 0x1F1FF)
            || (cp >= 0x2600 && cp <= 0x27BF)
            || (cp >= 0xFE00 && cp <= 0xFE0F)
            || cp == 0x200D
            || cp == 0x20E3;
    }

    public static void registerMenuContributor() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CLEAN_CHAT_LIST, context);
                    boolean dark = ZaloUi.isDarkMode(context);
                    String title = vi ? "Tùy chỉnh hiển thị chat" : "Customize chat display";
                    Drawable icon = ZaloUi.zdsIcon(context, "hide", dark);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                    boolean flagged = isHighlighted(context, convId);
                    String flagTitle = flagged
                        ? (vi ? "Bỏ đánh dấu nổi bật" : "Remove highlight flag")
                        : (vi ? "Đánh dấu nổi bật (cục bộ)" : "Highlight / Flag chat");
                    Drawable flagIcon = ZaloUi.zdsIcon(context, "pin", dark);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_FLAG_ID, flagIcon, flagTitle));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CLEAN_CHAT_LIST, TAG, "menu append failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId == MENU_ITEM_FLAG_ID) {
                    if (context != null && convId != null && !convId.isEmpty()) {
                        boolean nowFlagged = toggleHighlighted(context, convId);
                        MessagesTab.refreshList(Patch.CLEAN_CHAT_LIST);
                        boolean vi = ZaloEnv.isVietnamese(Patch.CLEAN_CHAT_LIST, context);
                        Toast.makeText(context,
                            nowFlagged
                                ? (vi ? "Đã đánh dấu nổi bật hội thoại" : "Chat highlighted locally")
                                : (vi ? "Đã bỏ đánh dấu nổi bật" : "Highlight flag removed"),
                            Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null && convId != null && !convId.isEmpty()) {
                    showPerChatDialog(context, convId);
                }
                return true;
            }
        });
    }

    private static void showPerChatDialog(Context context, String convId) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CLEAN_CHAT_LIST, activity);
        boolean dark = ZaloUi.isDarkMode(activity);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int p = ZaloUi.px(activity, 18);
        body.setPadding(p, ZaloUi.px(activity, 10), p, ZaloUi.px(activity, 6));

        CheckBox cbPreview = new CheckBox(activity);
        cbPreview.setText(vi ? "Ẩn nội dung xem trước" : "Hide message preview");
        cbPreview.setChecked(isPreviewHidden(activity, convId));
        ZaloUi.styleDialogCheckBox(cbPreview, activity, dark);
        body.addView(cbPreview);

        CheckBox cbAvatar = new CheckBox(activity);
        cbAvatar.setText(vi ? "Ẩn ảnh đại diện" : "Hide avatar");
        cbAvatar.setChecked(isAvatarHidden(activity, convId));
        ZaloUi.styleDialogCheckBox(cbAvatar, activity, dark);
        body.addView(cbAvatar);

        CheckBox cbUnread = new CheckBox(activity);
        cbUnread.setText(vi ? "Tắt tô đậm & số chưa đọc" : "Suppress unread highlight & badge");
        String suffix = acctSuffix();
        boolean perChatUnread;
        synchronized (CACHE_LOCK) {
            ensureAccountCacheLocked(activity, suffix);
            perChatUnread = cachedNoUnread.contains(convId);
        }
        cbUnread.setChecked(perChatUnread);
        ZaloUi.styleDialogCheckBox(cbUnread, activity, dark);
        body.addView(cbUnread);

        EditText nameInput = new EditText(activity);
        nameInput.setSingleLine(true);
        nameInput.setHint(vi ? "Tên riêng trên máy (trống = gốc)" : "Local display name (blank = original)");
        String curName = getCustomName(activity, convId);
        if (curName != null) nameInput.setText(curName);
        ZaloUi.styleDialogEditText(nameInput, activity, dark);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nameLp.topMargin = ZaloUi.px(activity, 8);
        body.addView(nameInput, nameLp);

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(dark))
            .setTitle(vi ? "Tùy chỉnh hiển thị hội thoại" : "Customize chat display")
            .setView(body)
            .setPositiveButton(vi ? "Lưu" : "Save", (dlg, which) -> {
                setInSet(activity, ZaxorPrefs.CLEAN_CHAT_HIDDEN_PREVIEW_IDS, convId, cbPreview.isChecked());
                setInSet(activity, ZaxorPrefs.CLEAN_CHAT_HIDDEN_AVATAR_IDS, convId, cbAvatar.isChecked());
                setInSet(activity, ZaxorPrefs.CLEAN_CHAT_NO_UNREAD_IDS, convId, cbUnread.isChecked());
                setCustomName(activity, convId, nameInput.getText() == null ? "" : nameInput.getText().toString());
                MessagesTab.refreshList(Patch.CLEAN_CHAT_LIST);
                Toast.makeText(activity,
                    vi ? "Đã cập nhật hiển thị hội thoại" : "Conversation display updated",
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }

    /** Hooked at exit of {@code NormalMsgModuleView.R(Lxeq;, Z)V}. */
    public static void afterBindNormalRow(View rowView, Object rowModel) {
        if (rowView == null || rowModel == null) return;
        try {
            Context context = rowView.getContext();
            if (context == null) return;
            String convId = ConversationMenuRegistry.extractConvId(rowModel);
            boolean clean = ConversationMenuRegistry.isCleanChatListPatchApplied();
            boolean tags = ConversationMenuRegistry.isChatTagsPatchApplied()
                && ChatTags.isEnabled(context) && ChatTags.isRowBadgeEnabled(context);
            if (!clean && !tags) return;
            int prevFlags = HIDDEN_STATE.containsKey(rowView) ? HIDDEN_STATE.get(rowView) : 0;
            int nextFlags = 0;

            // 1. Time / Draft label visibility on getMTime() — restore VISIBLE on recycled rows we hid!
            boolean hideTime = clean && isHideTimeEnabled(context);
            boolean hideDraft = clean && isHideDraftEnabled(context);
            if (hideTime || hideDraft || (prevFlags & FLAG_HID_TIME) != 0) {
                Object timeMod = invokeCachedZeroArg(rowView, "getMTime", 0);
                if (timeMod != null) {
                    boolean shouldHideTime = false;
                    if (hideTime || hideDraft) {
                        String timeText = readCachedCharSequence(timeMod);
                        boolean isDraft = "Draft".equalsIgnoreCase(timeText) || "Bản nháp".equalsIgnoreCase(timeText);
                        shouldHideTime = (isDraft && hideDraft) || (!isDraft && hideTime);
                    }
                    if (shouldHideTime) {
                        invokeCachedVis(timeMod, View.GONE);
                        nextFlags |= FLAG_HID_TIME;
                    } else if ((prevFlags & FLAG_HID_TIME) != 0) {
                        invokeCachedVis(timeMod, View.VISIBLE);
                    }
                }
            }

            // 2. Per-chat avatar hide on getMAvatar() — restore VISIBLE on recycled rows we hid!
            boolean hideAvatar = clean && convId != null && isAvatarHidden(context, convId);
            if (hideAvatar || (prevFlags & FLAG_HID_AVATAR) != 0) {
                Object avatarMod = invokeCachedZeroArg(rowView, "getMAvatar", 1);
                if (avatarMod != null) {
                    if (hideAvatar) {
                        invokeCachedVis(avatarMod, View.GONE);
                        nextFlags |= FLAG_HID_AVATAR;
                    } else {
                        invokeCachedVis(avatarMod, View.VISIBLE);
                    }
                }
            }
            // 2b. Per-chat local highlight / flag visual edge bar (restores clean foreground on recycled rows).
            boolean highlighted = clean && convId != null && isHighlighted(context, convId);
            if (highlighted) {
                boolean dark = ZaloUi.isDarkMode(context, rowView);
                rowView.setForeground(buildHighlightOverlay(context, dark));
                nextFlags |= FLAG_HIGHLIGHTED;
            } else if ((prevFlags & FLAG_HIGHLIGHTED) != 0) {
                rowView.setForeground(null);
            }
            if (nextFlags != 0) HIDDEN_STATE.put(rowView, nextFlags);
            else if (prevFlags != 0) HIDDEN_STATE.remove(rowView);

            // 3. List item module (biometric lock redaction / preview hide / emoji strip / custom Tem chat tags / local rename)
            boolean bioLocked = convId != null && BiometricLock.locksChats(context)
                && BiometricLock.isChatLocked(context, convId);
            boolean hidePreview = clean && convId != null && isPreviewHidden(context, convId);
            boolean stripEmojis = clean && isStripEmojisEnabled(context);
            String customName = clean && convId != null ? getCustomName(context, convId) : null;
            boolean hasChatTags = tags && convId != null && !bioLocked
                && !ChatTags.getAssignedTagIds(context, convId).isEmpty();
            if (bioLocked || hidePreview || stripEmojis || customName != null || hasChatTags) {
                Object listItem = invokeCachedZeroArg(rowView, "getMListItemModule", 2);
                if (listItem != null) {
                    if (bioLocked) {
                        boolean vi = ZaloEnv.isVietnamese(Patch.CLEAN_CHAT_LIST, context);
                        invokeCachedCharSeq(listItem, true, vi ? "🔒 Cuộc trò chuyện đã khóa" : "🔒 Locked conversation");
                    } else if (hidePreview || stripEmojis || hasChatTags) {
                        CharSequence nextPreview = null;
                        boolean previewChanged = false;
                        if (hidePreview) {
                            nextPreview = "";
                            previewChanged = true;
                        } else {
                            Object previewChild = readPreviewModule(listItem);
                            CharSequence curPreview = readCachedRawCharSequence(previewChild);
                            if (stripEmojis && curPreview != null && curPreview.length() > 0) {
                                String curStr = curPreview.toString();
                                String cleaned = stripPreviewEmojis(curStr);
                                if (!curStr.equals(cleaned)) {
                                    nextPreview = cleaned;
                                    previewChanged = true;
                                } else {
                                    nextPreview = curPreview;
                                }
                            } else {
                                nextPreview = curPreview;
                            }
                        }
                        if (hasChatTags) {
                            boolean dark = ZaloUi.isDarkMode(context, rowView);
                            CharSequence decorated = ChatTags.decoratePreviewWithTags(
                                context, convId, nextPreview == null ? "" : nextPreview, dark);
                            if (decorated != nextPreview) {
                                nextPreview = decorated;
                                previewChanged = true;
                            }
                        }
                        if (previewChanged && nextPreview != null) {
                            invokeCachedCharSeq(listItem, true, nextPreview);
                            if (hasChatTags && !loggedRowTag && nextPreview instanceof android.text.Spanned
                                    && ((android.text.Spanned) nextPreview).getSpans(0, nextPreview.length(),
                                        ChatTags.TagPillSpan.class).length > 0) {
                                loggedRowTag = true;
                                ZaxorLog.i(Patch.INBOX_FILTER_CHIPS, TAG, "row tag applied");
                            }
                        }
                    }
                    if (customName != null) {
                        invokeCachedCharSeq(listItem, false, customName);
                    }
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CLEAN_CHAT_LIST, TAG, "afterBindNormalRow failed", failure);
        }
    }

    /** Hooked at exit of {@code NormalMsgModuleView.T(Lxeq;, Z, I)V}. */
    public static void afterBindUnreadBadge(View rowView, Object rowModel) {
        if (rowView == null || rowModel == null) return;
        try {
            Context context = rowView.getContext();
            String convId = ConversationMenuRegistry.extractConvId(rowModel);
            if (convId != null && isUnreadSuppressed(context, convId)) {
                Object badge = invokeCachedZeroArg(rowView, "getMUnreadBadge", 3);
                if (badge != null) {
                    invokeCachedVis(badge, View.GONE);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CLEAN_CHAT_LIST, TAG, "afterBindUnreadBadge failed", failure);
        }
    }

    /** Hooked at entry of {@code NormalMsgModuleView.Z} and {@code TabMsgCommonItemModuleView.Z}. */
    public static boolean shouldSuppressUnreadHighlight(Object rowModel) {
        try {
            if (rowModel == null) return false;
            Context context = ZaloEnv.appContext(Patch.CLEAN_CHAT_LIST);
            String convId = ConversationMenuRegistry.extractConvId(rowModel);
            return convId != null && isUnreadSuppressed(context, convId);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object invokeCachedZeroArg(Object target, String name, int slot) throws Exception {
        Method m = slot == 0 ? mGetMTime : slot == 1 ? mGetMAvatar : slot == 2 ? mGetMListItem : mGetMUnreadBadge;
        if (m == null || !m.getDeclaringClass().isInstance(target)) {
            m = target.getClass().getMethod(name);
            if (slot == 0) mGetMTime = m;
            else if (slot == 1) mGetMAvatar = m;
            else if (slot == 2) mGetMListItem = m;
            else mGetMUnreadBadge = m;
        }
        return m.invoke(target);
    }

    private static void invokeCachedVis(Object target, int vis) throws Exception {
        Method m = mVisSetter;
        if (m == null || !m.getDeclaringClass().isInstance(target)) {
            m = findMethod(target.getClass(), bakedModuleVisibilitySetter(), int.class);
            mVisSetter = m;
        }
        m.invoke(target, vis);
    }

    private static void invokeCachedCharSeq(Object target, boolean preview, CharSequence value) throws Exception {
        Method m = preview ? mPreviewSetter : mTitleSetter;
        if (m == null || !m.getDeclaringClass().isInstance(target)) {
            m = findMethod(target.getClass(), preview ? bakedListItemPreviewSetter() : bakedListItemTitleSetter(),
                CharSequence.class);
            if (preview) mPreviewSetter = m; else mTitleSetter = m;
        }
        m.invoke(target, value);
    }

    private static Object readPreviewModule(Object listItem) {
        try {
            Field f = fPreviewModule;
            if (f == null || !f.getDeclaringClass().isInstance(listItem)) {
                f = findField(listItem.getClass(), bakedListItemPreviewField());
                fPreviewModule = f;
            }
            return f.get(listItem);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readCachedCharSequence(Object obj) {
        CharSequence raw = readCachedRawCharSequence(obj);
        return raw == null ? "" : raw.toString();
    }

    private static CharSequence readCachedRawCharSequence(Object obj) {
        if (obj == null) return "";
        try {
            Class<?> cls = obj.getClass();
            Field cached = cachedCharSeqField;
            if (cached != null && cachedCharSeqCls == cls) {
                Object v = cached.get(obj);
                if (v instanceof CharSequence) return (CharSequence) v;
            }
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (CharSequence.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof CharSequence && ((CharSequence) v).length() > 0) {
                            cachedCharSeqCls = cls;
                            cachedCharSeqField = f;
                            return (CharSequence) v;
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }
        return "";
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(cls.getName() + "." + name);
    }
}
