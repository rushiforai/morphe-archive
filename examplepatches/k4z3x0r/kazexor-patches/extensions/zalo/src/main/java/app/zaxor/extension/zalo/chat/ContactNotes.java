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
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.shared.SimpleJson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Private per-contact / per-group offline notes stored locally per account, accessible from
 * Chat Info, Conversation long-press menu, and Zaxor Settings.
 */
public final class ContactNotes {
    private static final String TAG = "ContactNotes";
    public static final int MENU_ITEM_ID = 0x5A58434E; // "ZXCN"
    public static final int CHAT_INFO_ROW_ID = 0x4e7d;
    private static final int MAX_NOTE_LENGTH = 4000;
    private static final int MAX_STORE_BYTES = 3_500_000;
    private static final int PAGE_SIZE = 80;
    private static final String FILE_PREFIX = "zaxor_contact_notes_";
    private static final Object LOCK = new Object();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-notes-io");
        t.setDaemon(true);
        return t;
    });
    private static String cachedAccountSuffix;
    private static Map<String, NoteEntry> cachedMap;

    private ContactNotes() { }

    public static final class NoteEntry {
        public final String convId;
        public final String label;
        public final String text;
        public final long updatedAt;

        public NoteEntry(String convId, String label, String text, long updatedAt) {
            this.convId = convId == null ? "" : convId;
            this.label = label == null ? "" : label;
            this.text = text == null ? "" : text;
            this.updatedAt = updatedAt;
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CONTACT_NOTES, true);
    }

    public static String serializeMap(Map<String, NoteEntry> map) {
        Map<String, Object> root = new LinkedHashMap<>();
        if (map != null) {
            for (Map.Entry<String, NoteEntry> e : map.entrySet()) {
                NoteEntry n = e.getValue();
                if (n == null || n.text.trim().isEmpty()) continue;
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("label", n.label);
                item.put("text", n.text);
                item.put("updatedAt", n.updatedAt);
                root.put(e.getKey(), item);
            }
        }
        return SimpleJson.stringify(root);
    }

    public static Map<String, NoteEntry> parseMap(String raw) {
        Map<String, NoteEntry> map = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return map;
        try {
            Map<String, Object> root = SimpleJson.parseObject(raw);
            for (Map.Entry<String, Object> entry : root.entrySet()) {
                if (map.size() >= 500) break;
                String rawKey = entry.getKey();
                if (rawKey == null || rawKey.isEmpty()) continue;
                String key = rawKey.length() > 160 ? rawKey.substring(0, 160) : rawKey;
                Object val = entry.getValue();
                if (!(val instanceof Map)) continue;
                Map<?, ?> item = (Map<?, ?>) val;
                Object textObj = item.get("text");
                String text = textObj instanceof String ? ((String) textObj).trim() : "";
                if (text.isEmpty()) continue;
                if (text.length() > MAX_NOTE_LENGTH) text = text.substring(0, MAX_NOTE_LENGTH);
                Object labelObj = item.get("label");
                String label = labelObj instanceof String ? ((String) labelObj).trim() : "";
                if (label.length() > 160) label = label.substring(0, 160);
                Object updatedObj = item.get("updatedAt");
                long updatedAt = updatedObj instanceof Number ? ((Number) updatedObj).longValue() : 0L;
                map.put(key, new NoteEntry(key, label, text, updatedAt));
            }
        } catch (Exception ignored) { }
        return map;
    }

    public static String firstLineSnippet(String text, int maxChars) {
        if (text == null) return "";
        String trimmed = text.trim();
        int nl = trimmed.indexOf('\n');
        String first = nl >= 0 ? trimmed.substring(0, nl).trim() : trimmed;
        if (first.length() <= maxChars) return first;
        return first.substring(0, Math.max(1, maxChars - 1)) + "…";
    }

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.CONTACT_NOTES);
        return (acct == null || acct.isEmpty()) ? "default" : acct.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static File storeFile(Context context, String suffix) {
        return new File(context.getFilesDir(), FILE_PREFIX + suffix + ".json");
    }

    public static Map<String, NoteEntry> loadAll(Context context) {
        if (context == null) return new LinkedHashMap<>();
        synchronized (LOCK) {
            String suffix = accountSuffix();
            if (suffix.equals(cachedAccountSuffix) && cachedMap != null) {
                return new LinkedHashMap<>(cachedMap);
            }
            File f = storeFile(context, suffix);
            Map<String, NoteEntry> loaded = new LinkedHashMap<>();
            if (f.isFile() && f.length() > 0L) {
                if (f.length() > 8L * 1024L * 1024L) {
                    backupCorruptFile(f);
                } else {
                    try (FileInputStream in = new FileInputStream(f)) {
                        byte[] buf = new byte[(int) f.length()];
                        int read = 0;
                        while (read < buf.length) {
                            int n = in.read(buf, read, buf.length - read);
                            if (n < 0) break;
                            read += n;
                        }
                        String raw = new String(buf, 0, read, StandardCharsets.UTF_8);
                        loaded = parseMap(raw);
                        if (loaded.isEmpty() && raw.trim().length() > 2) {
                            backupCorruptFile(f);
                        }
                    } catch (Exception failure) {
                        ZaxorLog.swallowedOnce(Patch.CONTACT_NOTES, TAG, "load notes failed", failure);
                    }
                }
            }
            cachedAccountSuffix = suffix;
            cachedMap = new LinkedHashMap<>(loaded);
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

    private static void saveAll(Context context, Map<String, NoteEntry> map) {
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        final String suffix;
        final byte[] bytes;
        synchronized (LOCK) {
            suffix = accountSuffix();
            Map<String, NoteEntry> copy = new LinkedHashMap<>(map == null ? java.util.Collections.emptyMap() : map);
            byte[] encoded = serializeMap(copy).getBytes(StandardCharsets.UTF_8);
            while (encoded.length > MAX_STORE_BYTES && !copy.isEmpty()) {
                int dropCount = Math.max(1, copy.size() / 4);
                java.util.Iterator<String> it = copy.keySet().iterator();
                for (int i = 0; i < dropCount && it.hasNext(); i++) {
                    it.next();
                    it.remove();
                }
                encoded = serializeMap(copy).getBytes(StandardCharsets.UTF_8);
            }
            cachedAccountSuffix = suffix;
            cachedMap = copy;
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
            ZaxorLog.e(Patch.CONTACT_NOTES, TAG, "write notes temp failed", failure);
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

    public static NoteEntry getNote(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return null;
        return loadAll(context).get(convId);
    }

    public static void setNote(Context context, String convId, String label, String text) {
        if (context == null || convId == null || convId.isEmpty()) return;
        synchronized (LOCK) {
            Map<String, NoteEntry> all = loadAll(context);
            String cleaned = text == null ? "" : text.trim();
            if (cleaned.length() > MAX_NOTE_LENGTH) cleaned = cleaned.substring(0, MAX_NOTE_LENGTH);
            if (cleaned.isEmpty()) {
                all.remove(convId);
            } else {
                String safeLabel = (label == null || label.trim().isEmpty())
                    ? (all.containsKey(convId) ? all.get(convId).label : convId)
                    : label.trim();
                all.put(convId, new NoteEntry(convId, safeLabel, cleaned, System.currentTimeMillis()));
                Hits.contactNotes();
            }
            saveAll(context, all);
        }
    }

    public static String exportJson(Context context) {
        return serializeMap(loadAll(context));
    }

    public static void importJson(Context context, String raw) {
        if (context == null || raw == null) return;
        saveAll(context, parseMap(raw));
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        final File target;
        synchronized (LOCK) {
            String suffix = accountSuffix();
            target = storeFile(context, suffix);
            if (suffix.equals(cachedAccountSuffix)) {
                cachedMap = new LinkedHashMap<>();
            }
        }
        IO_EXECUTOR.execute(() -> {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        });
    }

    /** Called by {@code ConversationMenuRegistry} when ContactNotesPatch is applied. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONTACT_NOTES, context);
                    NoteEntry existing = getNote(context, convId);
                    Drawable icon = ZaloUi.zdsIcon(context, "note", ZaloUi.isDarkMode(context, null));
                    String title = existing != null
                        ? (vi ? "Xem / sửa ghi chú riêng" : "View / edit private note")
                        : (vi ? "Thêm ghi chú riêng tư" : "Add private note");
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CONTACT_NOTES, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String title = ConversationMenuRegistry.extractConversationTitle(row, convId);
                showEditDialog(context, convId, title, null);
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CONTACT_NOTES; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CONTACT_NOTES);
                if (!isEnabled(context)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CONTACT_NOTES, context);
                NoteEntry existing = getNote(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_note_line_24", "zds_ic_edit_text_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = existing != null
                    ? firstLineSnippet(existing.text, 64)
                    : (vi ? "Lưu STK, sinh nhật, ghi nhớ bí mật (chỉ trên máy bạn)" : "Save bank info, reminders (on-device only)");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Ghi chú riêng tư (Aurora)" : "Private note (Aurora)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                showEditDialog(null, chat.uid, chat.name(), chat::refresh);
                return false;
            }
        });
    }

    public static void showEditDialog(Context context, String convId, String chatName, Runnable onSaved) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || convId == null || convId.isEmpty()) return;
        if (BiometricLock.locksChats(activity) && BiometricLock.isChatLocked(activity, convId)) {
            boolean vi = ZaloEnv.isVietnamese(Patch.CONTACT_NOTES, activity);
            BiometricLock.guardSensitiveAction(activity,
                vi ? "Xác thực để xem ghi chú hội thoại đã khóa" : "Authenticate to view locked chat note",
                () -> showEditDialogAuthorized(activity, convId, chatName, onSaved));
            return;
        }
        showEditDialogAuthorized(activity, convId, chatName, onSaved);
    }

    private static void showEditDialogAuthorized(Activity activity, String convId, String chatName, Runnable onSaved) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.CONTACT_NOTES, activity);
        NoteEntry existing = getNote(activity, convId);
        String displayName = (chatName != null && !chatName.isEmpty())
            ? chatName
            : (existing != null && !existing.label.isEmpty() ? existing.label : convId);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView header = ZaloUi.text(activity,
            (vi ? "Ghi chú riêng: " : "Private note: ") + displayName, darkMode);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(header);

        EditText editor = new EditText(activity);
        editor.setHint(vi ? "Nhập số TK ngân hàng, sinh nhật, địa chỉ, sổ nợ..." : "Enter bank account, birthday, reminders...");
        editor.setText(existing != null ? existing.text : "");
        editor.setTextColor(ZaloUi.primaryText(activity, darkMode));
        editor.setHintTextColor(ZaloUi.secondaryText(darkMode));
        editor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        editor.setMinLines(4);
        editor.setMaxLines(10);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable edBg = new GradientDrawable();
        edBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF3F5F8);
        edBg.setCornerRadius(ZaloUi.px(activity, 10));
        editor.setBackground(edBg);
        LinearLayout.LayoutParams edLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        edLp.topMargin = ZaloUi.px(activity, 12);
        edLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(editor, edLp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        if (existing != null) {
            TextView delBtn = makeBtn(activity, vi ? "Xóa" : "Delete", 0xFFE53935);
            delBtn.setOnClickListener(v -> {
                setNote(activity, convId, displayName, "");
                Toast.makeText(activity, vi ? "Đã xóa ghi chú" : "Note deleted", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            });
            actions.addView(delBtn);

            TextView copyBtn = makeBtn(activity, vi ? "Chép" : "Copy", ZaloUi.secondaryText(darkMode));
            copyBtn.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("Zaxor Note", editor.getText().toString());
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                    cm.setPrimaryClip(clip);
                    Toast.makeText(activity, vi ? "Đã sao chép ghi chú" : "Note copied", Toast.LENGTH_SHORT).show();
                }
            });
            actions.addView(copyBtn);
        }

        TextView cancelBtn = makeBtn(activity, vi ? "Hủy" : "Cancel", ZaloUi.secondaryText(darkMode));
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(cancelBtn);

        TextView saveBtn = makeBtn(activity, vi ? "Lưu" : "Save", ZaloUi.accentColor(darkMode));
        saveBtn.setOnClickListener(v -> {
            setNote(activity, convId, displayName, editor.getText().toString());
            Toast.makeText(activity, vi ? "Đã lưu ghi chú riêng tư" : "Private note saved", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            if (onSaved != null) onSaved.run();
        });
        actions.addView(saveBtn);
        box.addView(actions);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    public static void showNotesVaultPage(Context context, boolean darkMode, boolean vi) {
        showNotesVaultPage(context, darkMode, vi, null);
    }

    public static void showNotesVaultPage(Context context, boolean darkMode, boolean vi, Runnable onDismiss) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        Dialog page = ZaloUi.page(activity, vi ? "Sổ ghi chú riêng tư" : "Private contact notes", darkMode);
        if (onDismiss != null) page.setOnDismissListener(d -> onDismiss.run());
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");

        EditText search = new EditText(activity);
        search.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        search.setHint(vi ? "Tìm theo tên hoặc nội dung ghi chú..." : "Search contact or note text...");
        search.setTextColor(ZaloUi.primaryText(activity, darkMode));
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(darkMode ? 0xFF1F2228 : 0xFFF1F3F6);
        sbg.setCornerRadius(ZaloUi.px(activity, 12));
        search.setBackground(sbg);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 10));
        list.addView(search, slp);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        list.addView(container, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Handler debounce = new Handler(Looper.getMainLooper());
        int[] limitRef = { PAGE_SIZE };
        Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            container.removeAllViews();
            String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
            List<NoteEntry> matched = new ArrayList<>();
            for (NoteEntry n : loadAll(activity).values()) {
                if (q.isEmpty() || n.label.toLowerCase(Locale.ROOT).contains(q)
                        || n.text.toLowerCase(Locale.ROOT).contains(q)
                        || n.convId.toLowerCase(Locale.ROOT).contains(q)) {
                    matched.add(n);
                }
            }
            if (matched.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Chưa có ghi chú riêng tư nào.\nMở Tùy chọn (⋮) của bất kỳ đoạn chat nào hoặc nhấn giữ đoạn chat để thêm ghi chú."
                        : "No private notes yet.\nOpen any chat's Options or long-press a conversation to add a private note.",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
                container.addView(empty);
                return;
            }
            int showCount = Math.min(matched.size(), limitRef[0]);
            for (int i = 0; i < showCount; i++) {
                NoteEntry n = matched.get(i);
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(darkMode ? 0xFF1D2026 : 0xFFF7F8FA);
                cbg.setCornerRadius(ZaloUi.px(activity, 12));
                card.setBackground(cbg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 4),
                    ZaloUi.px(activity, 16), ZaloUi.px(activity, 6));

                TextView title = ZaloUi.text(activity, n.label.isEmpty() ? n.convId : n.label, darkMode);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setTextColor(ZaloUi.accentColor(darkMode));
                card.addView(title);

                TextView body = ZaloUi.text(activity, n.text, darkMode);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                body.setPadding(0, ZaloUi.px(activity, 4), 0, 0);
                card.addView(body);

                card.setOnClickListener(v -> showEditDialog(activity, n.convId, n.label, renderRef[0]));
                container.addView(card, lp);
            }
            if (matched.size() > showCount) {
                TextView more = ZaloUi.text(activity,
                    vi ? "Tải thêm (" + (matched.size() - showCount) + " ghi chú còn lại)"
                        : "Load more (" + (matched.size() - showCount) + " remaining)",
                    darkMode);
                more.setTextColor(ZaloUi.accentColor(darkMode));
                more.setTypeface(Typeface.DEFAULT_BOLD);
                more.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 16));
                more.setOnClickListener(v -> {
                    limitRef[0] += PAGE_SIZE;
                    renderRef[0].run();
                });
                container.addView(more);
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

        renderRef[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private static TextView makeBtn(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        tv.setPadding(ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 10), ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 10));
        return tv;
    }
}
