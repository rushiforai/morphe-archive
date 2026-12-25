/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.LinkedHashMap;
import java.util.Map;

import app.zaxor.extension.zalo.shared.SimpleJson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.passcode.ZaloHiddenChatShield;
import app.zaxor.extension.zalo.settings.Wave901;
import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Bounded private per-account local message bookmarks (never sent to Zalo servers, no 3-pin
 * cap). Accessible from Message Long-Press Menu, Chat Info, and Zaxor Settings.
 */
public final class MessageBookmarks {
    private static final String TAG = "MessageBookmarks";
    public static final int MENU_ITEM_ID = 0x5A58424D; // "ZXBM"
    public static final int CHAT_INFO_ROW_ID = 0x4e7e;
    public static final int MAX_BOOKMARKS = 2000;
    private static final int MAX_STORE_BYTES = 3_500_000;
    private static final int PAGE_SIZE = 80;
    private static final String FILE_PREFIX = "zaxor_bookmarks_";
    private static final Object LOCK = new Object();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-bookmarks-io");
        t.setDaemon(true);
        return t;
    });
    private static String cachedAccountSuffix;
    private static List<Entry> cachedEntries;

    private MessageBookmarks() { }

    public static final class Entry {
        public final String key;
        public final String convId;
        public final String sender;
        public final String text;
        public final long timestamp;
        public final long savedAt;
        public final String note;
        public final int color;

        public Entry(String key, String convId, String sender, String text, long timestamp, long savedAt) {
            this(key, convId, sender, text, timestamp, savedAt, "", 0);
        }

        public Entry(String key, String convId, String sender, String text, long timestamp, long savedAt, String note, int color) {
            this.note = clamp(note, 500);
            this.color = color >= 0 && color <= 4 ? color : 0;
            this.key = key == null ? "" : key;
            this.convId = convId == null ? "" : convId;
            this.sender = sender == null ? "" : sender;
            this.text = text == null ? "" : text;
            this.timestamp = timestamp;
            this.savedAt = savedAt;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> obj = new LinkedHashMap<>();
            obj.put("key", key);
            obj.put("convId", convId);
            obj.put("sender", sender);
            obj.put("text", text);
            obj.put("ts", timestamp);
            obj.put("savedAt", savedAt);
            if (!note.isEmpty()) obj.put("note", note);
            if (color != 0) obj.put("color", color);
            return obj;
        }

        public static Entry fromMap(Map<?, ?> obj) {
            if (obj == null) return null;
            String key = clamp(asString(obj.get("key")), 160);
            String text = clamp(asString(obj.get("text")), 4000);
            if (key.isEmpty() || text.isEmpty()) return null;
            return new Entry(
                key,
                clamp(asString(obj.get("convId")), 160),
                clamp(asString(obj.get("sender")), 160),
                text,
                asLong(obj.get("ts")),
                asLong(obj.get("savedAt")),
                asString(obj.get("note")),
                (int) asLong(obj.get("color"))
            );
        }

        private static String clamp(String s, int maxLen) {
            if (s == null) return "";
            return s.length() > maxLen ? s.substring(0, maxLen) : s;
        }

        private static String asString(Object v) {
            return v instanceof String ? (String) v : "";
        }

        private static long asLong(Object v) {
            return v instanceof Number ? ((Number) v).longValue() : 0L;
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_BOOKMARKS, false);
    }

    /** Pure JSON serializer/parser helpers for unit tests and SettingsBackup. */
    public static String serializeEntries(List<Entry> entries) {
        List<Object> arr = new ArrayList<>();
        if (entries != null) {
            int limit = Math.min(entries.size(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                arr.add(entries.get(i).toMap());
            }
        }
        return SimpleJson.stringify(arr);
    }

    public static List<Entry> parseEntries(String raw) {
        List<Entry> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            List<Object> arr = SimpleJson.parseArray(raw);
            int limit = Math.min(arr.size(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                Object item = arr.get(i);
                if (item instanceof Map) {
                    Entry e = Entry.fromMap((Map<?, ?>) item);
                    if (e != null) out.add(e);
                }
            }
        } catch (Exception ignored) { }
        return out;
    }

    public static List<Entry> filterEntries(List<Entry> all, String convIdFilter, String query) {
        List<Entry> out = new ArrayList<>();
        if (all == null) return out;
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        for (Entry e : all) {
            if (convIdFilter != null && !convIdFilter.isEmpty() && !convIdFilter.equals(e.convId)) continue;
            if (!q.isEmpty()) {
                boolean match = e.text.toLowerCase(Locale.ROOT).contains(q)
                    || e.note.toLowerCase(Locale.ROOT).contains(q)
                    || e.sender.toLowerCase(Locale.ROOT).contains(q)
                    || e.convId.toLowerCase(Locale.ROOT).contains(q);
                if (!match) continue;
            }
            out.add(e);
        }
        return out;
    }

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.MESSAGE_BOOKMARKS);
        return (acct == null || acct.isEmpty()) ? "default" : acct.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static File storeFile(Context context, String suffix) {
        return new File(context.getFilesDir(), FILE_PREFIX + suffix + ".json");
    }

    public static List<Entry> loadAll(Context context) {
        if (context == null) return new ArrayList<>();
        synchronized (LOCK) {
            String suffix = accountSuffix();
            if (suffix.equals(cachedAccountSuffix) && cachedEntries != null) {
                return new ArrayList<>(cachedEntries);
            }
            File f = storeFile(context, suffix);
            List<Entry> loaded = new ArrayList<>();
            if (f.isFile() && f.length() > 0L) {
                if (f.length() > 8L * 1024L * 1024L) {
                    backupCorruptFile(f);
                } else {
                    try (FileInputStream in = new FileInputStream(f)) {
                        byte[] data = new byte[(int) f.length()];
                        int read = 0;
                        while (read < data.length) {
                            int n = in.read(data, read, data.length - read);
                            if (n < 0) break;
                            read += n;
                        }
                        String raw = new String(data, 0, read, StandardCharsets.UTF_8);
                        loaded = parseEntries(raw);
                        if (loaded.isEmpty() && raw.trim().length() > 2) {
                            backupCorruptFile(f);
                        }
                    } catch (Exception failure) {
                        ZaxorLog.swallowedOnce(Patch.MESSAGE_BOOKMARKS, TAG, "load bookmarks failed", failure);
                    }
                }
            }
            cachedAccountSuffix = suffix;
            cachedEntries = new ArrayList<>(loaded);
            return loaded;
        }
    }

    private static void backupCorruptFile(File f) {
        try {
            File bak = new File(f.getParentFile(), f.getName() + ".bak");
            if (bak.exists()) {
                //noinspection ResultOfMethodCallIgnored
                bak.delete();
            }
            //noinspection ResultOfMethodCallIgnored
            f.renameTo(bak);
        } catch (Throwable ignored) { }
    }

    public static void saveAll(Context context, List<Entry> entries) {
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        final String suffix;
        final byte[] bytes;
        synchronized (LOCK) {
            suffix = accountSuffix();
            List<Entry> bounded = new ArrayList<>(entries == null ? java.util.Collections.emptyList() : entries);
            while (bounded.size() > MAX_BOOKMARKS) bounded.remove(bounded.size() - 1);
            byte[] encoded = serializeEntries(bounded).getBytes(StandardCharsets.UTF_8);
            while (encoded.length > MAX_STORE_BYTES && !bounded.isEmpty()) {
                int dropCount = Math.max(1, bounded.size() / 4);
                int keep = Math.max(0, bounded.size() - dropCount);
                bounded.subList(keep, bounded.size()).clear();
                encoded = serializeEntries(bounded).getBytes(StandardCharsets.UTF_8);
            }
            cachedAccountSuffix = suffix;
            cachedEntries = bounded;
            bytes = encoded;
        }
        IO_EXECUTOR.execute(() -> writeBytesAtomically(storeFile(appCtx, suffix), bytes));
    }

    private static void writeBytesAtomically(File target, byte[] bytes) {
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(bytes);
            out.getFD().sync();
        } catch (Exception failure) {
            ZaxorLog.e(Patch.MESSAGE_BOOKMARKS, TAG, "write bookmarks temp failed", failure);
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return;
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream out = new FileOutputStream(target)) {
                out.write(bytes);
            } catch (Exception ignored) { }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    public static boolean isBookmarked(Context context, String key) {
        if (context == null || key == null || key.isEmpty()) return false;
        for (Entry e : loadAll(context)) {
            if (key.equals(e.key)) return true;
        }
        return false;
    }

    /** Toggles a bookmark; returns true if added, false if removed. */
    public static boolean toggle(Context context, Entry entry) {
        if (context == null || entry == null || entry.key.isEmpty()) return false;
        synchronized (LOCK) {
            List<Entry> list = loadAll(context);
            for (int i = 0; i < list.size(); i++) {
                if (entry.key.equals(list.get(i).key)) {
                    list.remove(i);
                    saveAll(context, list);
                    return false;
                }
            }
            list.add(0, entry);
            while (list.size() > MAX_BOOKMARKS) list.remove(list.size() - 1);
            saveAll(context, list);
            Hits.messageBookmarks();
            return true;
        }
    }

    public static void remove(Context context, String key) {
        if (context == null || key == null || key.isEmpty()) return;
        synchronized (LOCK) {
            List<Entry> list = loadAll(context);
            boolean changed = false;
            for (int i = list.size() - 1; i >= 0; i--) {
                if (key.equals(list.get(i).key)) {
                    list.remove(i);
                    changed = true;
                }
            }
            if (changed) saveAll(context, list);
        }
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        final File target;
        synchronized (LOCK) {
            String suffix = accountSuffix();
            target = storeFile(context, suffix);
            if (suffix.equals(cachedAccountSuffix)) {
                cachedEntries = new ArrayList<>();
            }
        }
        IO_EXECUTOR.execute(() -> {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        });
    }

    public static int countForChat(Context context, String convId) {
        if (context == null) return 0;
        return filterEntries(loadAll(context), convId, "").size();
    }

    public static String exportJson(Context context) {
        return serializeEntries(loadAll(context));
    }

    public static void importJson(Context context, String raw) {
        if (context == null || raw == null) return;
        saveAll(context, parseEntries(raw));
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                String text = MessageMenuRegistry.extractText(message);
                if (text == null || text.trim().isEmpty()) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, context);
                    String key = MessageMenuRegistry.extractMessageKey(message);
                    boolean saved = isBookmarked(context, key);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        saved ? "zds_ic_star_solid_24" : "zds_ic_star_line_24",
                        "zds_ic_bookmark_line_24", "zds_ic_pin_line_24");
                    String title = saved
                        ? (vi ? "Bỏ đánh dấu tin nhắn" : "Remove bookmark")
                        : (vi ? "Đánh dấu tin nhắn" : "Bookmark message");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID, title, icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.MESSAGE_BOOKMARKS, TAG, "append bookmark item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                Context safeCtx = context != null ? context : ZaloEnv.topActivity(null);
                if (safeCtx == null) safeCtx = ZaloEnv.appContext(Patch.MESSAGE_BOOKMARKS);
                if (safeCtx != null && isEnabled(safeCtx)) {
                    String text = MessageMenuRegistry.extractText(message);
                    if (text != null && !text.trim().isEmpty()) {
                        String key = MessageMenuRegistry.extractMessageKey(message);
                        String convId = MessageMenuRegistry.extractConvId(message, chatSession);
                        String sender = MessageMenuRegistry.extractSenderName(message);
                        if (sender.isEmpty()) sender = MessageMenuRegistry.extractSenderUid(message);
                        long ts = MessageMenuRegistry.extractTimestamp(message);
                        boolean added = toggle(safeCtx, new Entry(key, convId, sender, text.trim(), ts, System.currentTimeMillis()));
                        boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, safeCtx);
                        final Context toastCtx = safeCtx;
                        final String msg = added
                            ? (vi ? "Đã lưu vào Kho tin nhắn đánh dấu" : "Saved to Message Bookmarks")
                            : (vi ? "Đã gỡ khỏi Kho tin nhắn đánh dấu" : "Removed from Message Bookmarks");
                        Runnable show = () -> Toast.makeText(toastCtx, msg, Toast.LENGTH_SHORT).show();
                        if (Looper.myLooper() == Looper.getMainLooper()) {
                            show.run();
                        } else {
                            new Handler(Looper.getMainLooper()).post(show);
                        }
                    } else {
                        ZaxorLog.swallowedOnce(
                            Patch.MESSAGE_BOOKMARKS,
                            TAG,
                            "bookmark click had empty text (msg=" + (message == null ? "null" : message.getClass().getName()) + ")",
                            new IllegalStateException("empty message text")
                        );
                        final Context toastCtx = safeCtx;
                        final boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, toastCtx);
                        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                            toastCtx,
                            vi ? "Không đọc được nội dung tin nhắn để đánh dấu" : "Could not read message text to bookmark",
                            Toast.LENGTH_SHORT
                        ).show());
                    }
                }
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.MESSAGE_BOOKMARKS; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.MESSAGE_BOOKMARKS);
                if (!isEnabled(context)) return;
                int count = countForChat(context, chat.uid);
                boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, context);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_star_line_24", "zds_ic_bookmark_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = count > 0
                    ? (vi ? count + " tin nhắn đã đánh dấu cục bộ" : count + " locally bookmarked messages")
                    : (vi ? "Chưa có tin nhắn nào — nhấn giữ tin nhắn để đánh dấu" : "None yet — long-press a message to bookmark");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Tin nhắn đã đánh dấu (Aurora)" : "Bookmarked messages (Aurora)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Activity activity = ZaloEnv.topActivity(null);
                if (activity != null) {
                    boolean dark = ZaloUi.isDarkMode(activity,
                        activity.getWindow() == null ? null : activity.getWindow().getDecorView());
                    boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, activity);
                    showVaultPage(activity, dark, vi, chat.uid, chat.name());
                }
                return false;
            }
        });
    }

    /** Opens the full searchable Message Bookmarks viewer page (all chats or filtered to one chat). */
    public static void showVaultPage(Context context, boolean darkMode, boolean vi, String convIdFilter, String chatTitle) {
        showVaultPage(context, darkMode, vi, convIdFilter, chatTitle, null);
    }

    public static void showVaultPage(Context context, boolean darkMode, boolean vi,
            String convIdFilter, String chatTitle, Runnable onDismiss) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || ZaxorPrefs.isMasterPaused(activity)) {
            if (onDismiss != null) onDismiss.run();
            return;
        }
        String owner = accountSuffix();
        if ("default".equals(owner)) {
            Toast.makeText(activity, vi ? "Chưa xác định được tài khoản" : "Account unavailable", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Wave901.installed("hidden-chat-shield") && ZaloHiddenChatShield.isEnabled(activity)) {
            Hits.hiddenChatShield();
            BiometricLock.authenticate(activity, vi ? "Mở kho đánh dấu" : "Unlock bookmarks",
                () -> activity.runOnUiThread(() -> {
                    if (!ZaxorPrefs.isMasterPaused(activity) && owner.equals(accountSuffix()) && !activity.isFinishing() && !activity.isDestroyed()
                            && ZaloHiddenChatShield.isEnabled(activity))
                        openVault(activity, darkMode, vi, convIdFilter, chatTitle, onDismiss, owner);
                }), () -> { if (onDismiss != null) onDismiss.run(); });
            return;
        }
        openVault(activity, darkMode, vi, convIdFilter, chatTitle, onDismiss, owner);
    }

    private static boolean readable(Activity activity, String owner, Entry e) {
        return !ZaxorPrefs.isMasterPaused(activity) && owner.equals(accountSuffix()) && !e.convId.isEmpty() && !BiometricLock.isChatLocked(activity, e.convId)
            && !BiometricLock.isChatCurrentlyLocked(activity, owner, e.convId);
    }

    private static void openVault(Activity activity, boolean darkMode, boolean vi, String convIdFilter,
            String chatTitle, Runnable onDismiss, String owner) {
        String title = (convIdFilter != null && !convIdFilter.isEmpty())
            ? ((vi ? "Tin đã đánh dấu: " : "Bookmarks: ") + (chatTitle != null && !chatTitle.isEmpty() ? chatTitle : convIdFilter))
            : (vi ? "Kho tin nhắn đã đánh dấu" : "Message Bookmarks");
        Dialog page = ZaloUi.page(activity, title, darkMode);
        if (page.getWindow() != null) page.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        Dialog[] annotationDialog = new Dialog[1];
        android.app.Application.ActivityLifecycleCallbacks lifecycle = new android.app.Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityPaused(Activity a) {
                if (a == activity) page.dismiss();
            }
            @Override public void onActivityCreated(Activity a, android.os.Bundle state) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, android.os.Bundle state) { }
            @Override public void onActivityDestroyed(Activity a) { }
        };
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        SharedPreferences.OnSharedPreferenceChangeListener privacy = (store, key) -> {
            if (key == null || ZaxorPrefs.MASTER_PAUSE.equals(key)
                    || ZaxorPrefs.HIDDEN_CHAT_SHIELD_ENABLED.equals(key)) page.dismiss();
        };
        page.setOnDismissListener(d -> {
            prefs.unregisterOnSharedPreferenceChangeListener(privacy);
            activity.getApplication().unregisterActivityLifecycleCallbacks(lifecycle);
            if (annotationDialog[0] != null) annotationDialog[0].dismiss();
            if (onDismiss != null) onDismiss.run();
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");

        EditText search = new EditText(activity);
        search.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        search.setHint(vi ? "Tìm trong tin nhắn đã đánh dấu..." : "Search bookmarked messages...");
        search.setTextColor(ZaloUi.primaryText(activity, darkMode));
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF1F3F6);
        searchBg.setCornerRadius(ZaloUi.px(activity, 12));
        search.setBackground(searchBg);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 10));
        list.addView(search, searchLp);

        LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        list.addView(results, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        Handler debounce = new Handler(Looper.getMainLooper());
        int[] limitRef = { PAGE_SIZE };
        Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            results.removeAllViews();
            if (ZaxorPrefs.isMasterPaused(activity) || !owner.equals(accountSuffix())) { page.dismiss(); return; }
            List<Entry> visible = loadAll(activity);
            if (BiometricLock.isChatCurrentlyLocked(activity, owner, null)) { page.dismiss(); return; }
            java.util.Set<String> locked = BiometricLock.lockedChats(activity);
            visible.removeIf(e -> e.convId.isEmpty() || locked.contains(e.convId));
            List<Entry> items = filterEntries(visible, convIdFilter, search.getText().toString());
            if (items.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Chưa có tin nhắn nào được đánh dấu.\nNhấn giữ vào bất kỳ tin nhắn nào trong đoạn chat rồi chọn \"Đánh dấu tin nhắn\"."
                        : "No bookmarked messages yet.\nLong-press any chat message and tap \"Bookmark message\".",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
                results.addView(empty);
                return;
            }
            int showCount = Math.min(items.size(), limitRef[0]);
            for (int i = 0; i < showCount; i++) {
                Entry e = items.get(i);
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(darkMode ? 0xFF1D2026 : 0xFFF7F8FA);
                cbg.setCornerRadius(ZaloUi.px(activity, 12));
                if (e.color > 0) cbg.setStroke(ZaloUi.px(activity, 2), new int[]{0, 0xff3887dd, 0xff27996a, 0xffa46ad9, 0xffe48d31}[e.color]);
                card.setBackground(cbg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 4),
                    ZaloUi.px(activity, 16), ZaloUi.px(activity, 6));

                String metaText = (e.sender.isEmpty() ? e.convId : e.sender) + " · "
                    + fmt.format(new Date(e.timestamp > 0 ? e.timestamp : e.savedAt));
                TextView meta = ZaloUi.text(activity, metaText, darkMode);
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setTextColor(ZaloUi.accentColor(darkMode));
                meta.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(meta);

                TextView body = ZaloUi.text(activity, e.text, darkMode);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                body.setPadding(0, ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 8));
                card.addView(body);
                if (!e.note.isEmpty()) {
                    TextView annotation = ZaloUi.text(activity, e.note, darkMode);
                    annotation.setTypeface(Typeface.DEFAULT, Typeface.ITALIC);
                    card.addView(annotation);
                }

                LinearLayout rowActions = new LinearLayout(activity);
                rowActions.setOrientation(LinearLayout.HORIZONTAL);
                TextView copy = ZaloUi.text(activity, vi ? "Sao chép" : "Copy", darkMode);
                copy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                copy.setTypeface(Typeface.DEFAULT_BOLD);
                copy.setTextColor(ZaloUi.accentColor(darkMode));
                copy.setPadding(0, ZaloUi.px(activity, 4), ZaloUi.px(activity, 18), ZaloUi.px(activity, 4));
                copy.setOnClickListener(v -> {
                    if (!readable(activity, owner, e)) { page.dismiss(); return; }
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("Zaxor Bookmark", e.text);
                        PersistableBundle extras = new PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                        cm.setPrimaryClip(clip);
                        Toast.makeText(activity, vi ? "Đã sao chép" : "Copied", Toast.LENGTH_SHORT).show();
                    }
                });
                TextView del = ZaloUi.text(activity, vi ? "Xóa" : "Delete", darkMode);
                del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                del.setTypeface(Typeface.DEFAULT_BOLD);
                del.setTextColor(0xFFE53935);
                del.setPadding(0, ZaloUi.px(activity, 4), ZaloUi.px(activity, 12), ZaloUi.px(activity, 4));
                del.setOnClickListener(v -> {
                    if (!readable(activity, owner, e)) { page.dismiss(); return; }
                    remove(activity, e.key);
                    renderRef[0].run();
                });
                TextView edit = ZaloUi.text(activity, vi ? "Ghi chú" : "Note", darkMode);
                edit.setTextColor(ZaloUi.accentColor(darkMode));
                edit.setOnClickListener(v -> {
                    if (!readable(activity, owner, e)) { page.dismiss(); return; }
                    EditText field = new EditText(activity);
                    field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});
                    field.setText(e.note);
                    int[] selected = {e.color};
                    String[] colors = vi ? new String[]{"Không viền", "Xanh lam", "Xanh lá", "Tím", "Cam"}
                        : new String[]{"No border", "Blue", "Green", "Purple", "Orange"};
                    android.app.AlertDialog editor = new android.app.AlertDialog.Builder(activity).setView(field)
                        .setTitle(vi ? "Ghi chú và màu viền" : "Note and border color")
                        .setSingleChoiceItems(colors, e.color, (dialog, index) -> selected[0] = index)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok, (dialog, index) -> {
                            if (!readable(activity, owner, e)) { page.dismiss(); return; }
                            synchronized (LOCK) {
                                List<Entry> updated = loadAll(activity);
                                int at = updated.indexOf(e);
                                if (at < 0) return;
                                updated.set(at, new Entry(e.key, e.convId, e.sender, e.text, e.timestamp, e.savedAt,
                                    field.getText().toString(), selected[0]));
                                if (serializeEntries(updated).getBytes(StandardCharsets.UTF_8).length > MAX_STORE_BYTES) {
                                    Toast.makeText(activity, vi ? "Kho đã đầy" : "Bookmark storage full", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                saveAll(activity, updated);
                            }
                            renderRef[0].run();
                        }).create();
                    if (editor.getWindow() != null) editor.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
                    annotationDialog[0] = editor;
                    editor.show();
                });
                for (TextView action : new TextView[]{copy, del, edit}) {
                    action.setMinHeight(ZaloUi.px(activity, 48));
                    action.setGravity(android.view.Gravity.CENTER_VERTICAL);
                }
                rowActions.addView(edit, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                rowActions.addView(copy);
                rowActions.addView(del);
                card.addView(rowActions);
                results.addView(card, lp);
            }
            if (items.size() > showCount) {
                TextView more = ZaloUi.text(activity,
                    vi ? "Tải thêm (" + (items.size() - showCount) + " tin còn lại)"
                        : "Load more (" + (items.size() - showCount) + " remaining)",
                    darkMode);
                more.setTextColor(ZaloUi.accentColor(darkMode));
                more.setTypeface(Typeface.DEFAULT_BOLD);
                more.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 16));
                more.setOnClickListener(v -> {
                    limitRef[0] += PAGE_SIZE;
                    renderRef[0].run();
                });
                results.addView(more);
            }
        };

        Runnable debouncedRender = () -> {
            limitRef[0] = PAGE_SIZE;
            renderRef[0].run();
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                debounce.removeCallbacks(debouncedRender);
                debounce.postDelayed(debouncedRender, 150L);
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        if (ZaxorPrefs.isMasterPaused(activity) || !owner.equals(accountSuffix())
                || BiometricLock.isChatCurrentlyLocked(activity, owner, null)) return;
        renderRef[0].run();
        page.show();
        prefs.registerOnSharedPreferenceChangeListener(privacy);
        activity.getApplication().registerActivityLifecycleCallbacks(lifecycle);
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }
}
