/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.EditText;
import app.zaxor.extension.zalo.chat.MessageReminders;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.Wave901.*;

/** Five local slots, never implicitly replacing the user's current draft. */
public final class DraftShelf {
    private final Activity activity;
    private final EditText input;
    private final String ac, id, original, scope;
    private final SharedPreferences prefs;

    private DraftShelf(Activity a, EditText editor) {
        activity = a;
        input = editor;
        ac = account();
        id = conversation(editor);
        original = editor.getText().toString();
        scope = ConversationTools.token(ac, id);
        prefs = a.getSharedPreferences("zaxor_draft_shelf", Context.MODE_PRIVATE);
    }

    public static String conversation(EditText input) {
        Object chat = Studio.chatOwner(input);
        if (chat == null || ZaloReflectCache.readField(chat, MessageReminders.bakedComposerEditTextField()) != input) return null;
        Object presenter = ZaloReflectCache.readField(chat, MessageReminders.bakedChatPresenterField());
        Object result = call(presenter, MessageReminders.bakedPresenterConvIdMethod(), new Class<?>[0]);
        return result instanceof String ? (String) result : null;
    }

    private boolean valid() {
        return scope != null && !activity.isFinishing() && !activity.isDestroyed() && activity == ZaloEnv.topActivity(activity)
            && input.isShown() && input.isAttachedToWindow() && original.contentEquals(input.getText())
            && Studio.enabled(activity, "shelf") && Studio.accessible(activity, ac, id) && id.equals(conversation(input));
    }

    static void open(Activity a, EditText input) {
        DraftShelf shelf = new DraftShelf(a, input);
        if (!shelf.valid()) { note(a, label(a, "Open an unlocked chat first", "Mở cuộc trò chuyện đã mở khóa trước")); return; }
        shelf.list();
    }

    static String expand(String text, String name, String date, String time) {
        return text.replace("{date}", date).replace("{time}", time).replace("{name}", name);
    }

    private String t(String en, String vi) { return label(activity, en, vi); }
    private void list() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            String stored = prefs.getString(scope + i, "");
            names.add((i + 1) + " · " + (stored.isEmpty() ? t("Empty", "Trống") : stored.codePointCount(0, stored.length()) + t(" characters", " ký tự")));
        }
        new AlertDialog.Builder(activity).setTitle(t("Drafts in this chat", "Bản nháp của chat này"))
            .setItems(names.toArray(new String[0]), (dialog, i) -> { if (valid()) slot(scope + i); })
            .setNegativeButton(android.R.string.cancel, null).show();
    }

    private void slot(String key) {
        String stored = prefs.getString(key, "");
        AlertDialog.Builder dialog = new AlertDialog.Builder(activity).setTitle(t("Local draft", "Bản nháp trên máy"))
            .setMessage(stored.isEmpty() ? t("Save text with {name}, {date} or {time} placeholders.", "Có thể dùng {name}, {date} hoặc {time} trong bản nháp.") : stored);
        if (!original.trim().isEmpty() && original.length() <= 3500) {
            dialog.setPositiveButton(stored.isEmpty() ? t("Save", "Lưu") : t("Overwrite slot", "Ghi đè ô này"), (d, i) -> {
                if (valid() && stored.equals(prefs.getString(key, ""))) {
                    prefs.edit().putString(key, original).apply();
                    note(activity, t("Draft saved", "Đã lưu bản nháp"));
                }
            });
        }
        if (!stored.isEmpty()) {
            dialog.setNeutralButton(t("Insert", "Chèn"), (d, i) -> {
                if (!valid() || !stored.equals(prefs.getString(key, ""))) return;
                if (!stored.contains("{name}")) { insert(stored, ""); return; }
                EditText name = new EditText(activity);
                new AlertDialog.Builder(activity).setTitle(t("Name to insert", "Tên cần chèn")).setView(name)
                    .setPositiveButton(android.R.string.ok, (confirm, w) -> {
                        if (valid() && stored.equals(prefs.getString(key, ""))) insert(stored, name.getText().toString());
                    }).setNegativeButton(android.R.string.cancel, null).show();
            });
            dialog.setNegativeButton(t("Delete slot", "Xóa ô này"), (d, i) -> {
                if (valid() && stored.equals(prefs.getString(key, ""))) prefs.edit().remove(key).apply();
            });
        }
        dialog.show();
    }

    private void insert(String template, String name) {
        Date now = new Date();
        String text = expand(template, name, DateFormat.getDateInstance().format(now), DateFormat.getTimeInstance(DateFormat.SHORT).format(now));
        int at = Math.max(0, input.getSelectionEnd());
        ComposerTools.replace(input, at, at, text);
        Transparency.hit("shelf");
    }
}
