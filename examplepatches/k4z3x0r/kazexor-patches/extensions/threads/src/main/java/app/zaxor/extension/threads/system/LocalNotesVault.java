/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Utils;

/**
 * 100% on-device offline drafts & thread notes vault for Threads X0R.
 * Bounded to 64 entries, sanitized against control/BiDi characters, includes a 500-char counter.
 */
public final class LocalNotesVault {
    public static final int MAX_NOTES = 64;
    public static final int THREADS_CHAR_LIMIT = 500;
    private static final int MAX_BODY_LEN = 500;
    private static final int MAX_TAG_LEN = 32;
    private static final String PREF_FILE = "zaxor_threads_notes_vault";
    private static final String KEY_ITEMS = "notes_json";

    public static final class Note {
        public final long id;
        public final String tag;
        public final String body;
        public final long savedAtMs;

        public Note(long id, String tag, String body, long savedAtMs) {
            this.id = id;
            this.tag = tag;
            this.body = body;
            this.savedAtMs = savedAtMs;
        }
    }

    private static volatile String memoryJson = "[]";
    private static long nextIdSeq = 1L;

    private LocalNotesVault() {
    }

    public static String sanitize(String raw, int maxLen, boolean allowNewlines) {
        if (raw == null || maxLen <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (allowNewlines && c == '\n') {
                sb.append(c);
                continue;
            }
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static synchronized List<Note> list() {
        return parseJson(readRaw());
    }

    public static synchronized List<Note> search(String query) {
        List<Note> all = list();
        if (query == null || query.trim().isEmpty()) return all;
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Note> out = new ArrayList<>();
        for (Note n : all) {
            if (n.body.toLowerCase(Locale.ROOT).contains(needle)
                    || n.tag.toLowerCase(Locale.ROOT).contains(needle)) {
                out.add(n);
            }
        }
        return out;
    }

    public static synchronized Note add(String rawTag, String rawBody) {
        String body = sanitize(rawBody, MAX_BODY_LEN, true);
        if (body.isEmpty()) return null;
        String tag = sanitize(rawTag, MAX_TAG_LEN, false);
        long now = System.currentTimeMillis();
        long id = Math.max(now, nextIdSeq);
        nextIdSeq = id + 1L;
        Note note = new Note(id, tag, body, now);
        List<Note> items = list();
        items.add(0, note);
        while (items.size() > MAX_NOTES) {
            items.remove(items.size() - 1);
        }
        writeRaw(toJson(items));
        return note;
    }

    public static synchronized boolean remove(long id) {
        List<Note> items = list();
        boolean removed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).id == id) {
                items.remove(i);
                removed = true;
            }
        }
        if (removed) {
            writeRaw(toJson(items));
        }
        return removed;
    }

    public static synchronized void clearAll() {
        writeRaw("[]");
    }

    public static synchronized String exportPlainText() {
        List<Note> items = list();
        if (items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("Threads X0R Local Drafts & Notes (").append(items.size()).append(")\n");
        for (Note n : items) {
            if (!n.tag.isEmpty()) {
                sb.append('[').append(n.tag).append("] ");
            }
            sb.append(n.body).append("\n---\n");
        }
        return sb.toString();
    }

    public static AlertDialog showDialog(Context context, int themeResId, Runnable onUpdated) {
        if (context == null) return null;
        ScrollView scroll = new ScrollView(context);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        EditText searchEt = new EditText(context);
        searchEt.setHint(L10n.t("Search drafts & notes..."));
        searchEt.setSingleLine(true);
        root.addView(searchEt);

        EditText tagEt = new EditText(context);
        tagEt.setHint(L10n.t("Optional tag (e.g. draft, quote, idea)"));
        tagEt.setSingleLine(true);
        root.addView(tagEt);

        EditText bodyEt = new EditText(context);
        bodyEt.setHint(L10n.t("Write a draft or paste a quote (max 500 chars)..."));
        bodyEt.setMinLines(2);
        bodyEt.setMaxLines(6);
        root.addView(bodyEt);

        TextView counterTv = new TextView(context);
        counterTv.setText("0 / " + THREADS_CHAR_LIMIT);
        counterTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        root.addView(counterTv);

        bodyEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                int len = s == null ? 0 : s.length();
                counterTv.setText(len + " / " + THREADS_CHAR_LIMIT);
                counterTv.setTextColor(len > THREADS_CHAR_LIMIT ? 0xFFFF5252 : 0xFF9E9EA8);
            }
        });

        LinearLayout listBox = new LinearLayout(context);
        listBox.setOrientation(LinearLayout.VERTICAL);

        Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listBox.removeAllViews();
            List<Note> notes = search(searchEt.getText().toString());
            if (notes.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText(L10n.t("No local drafts or notes saved yet."));
                empty.setPadding(0, dp(context, 8), 0, dp(context, 8));
                listBox.addView(empty);
                return;
            }
            for (Note n : notes) {
                LinearLayout card = new LinearLayout(context);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(context, 8), dp(context, 8), dp(context, 8), dp(context, 8));
                card.setBackgroundColor(0x228888AA);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(context, 6);
                card.setLayoutParams(lp);

                if (!n.tag.isEmpty()) {
                    TextView tagTv = new TextView(context);
                    tagTv.setText("#" + n.tag);
                    tagTv.setTypeface(Typeface.DEFAULT_BOLD);
                    tagTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    card.addView(tagTv);
                }
                TextView bodyTv = new TextView(context);
                bodyTv.setText(n.body);
                bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                card.addView(bodyTv);

                LinearLayout btnRow = new LinearLayout(context);
                btnRow.setOrientation(LinearLayout.HORIZONTAL);
                Button copyBtn = new Button(context);
                copyBtn.setText(L10n.t("Copy"));
                copyBtn.setOnClickListener(v -> {
                    copySensitive(context, "Threads X0R Note", n.body);
                    Toast.makeText(context, L10n.t(context, "Copied note to clipboard."), Toast.LENGTH_SHORT).show();
                });
                Button delBtn = new Button(context);
                delBtn.setText(L10n.t("Delete"));
                delBtn.setOnClickListener(v -> {
                    remove(n.id);
                    renderRef[0].run();
                    if (onUpdated != null) onUpdated.run();
                });
                btnRow.addView(copyBtn);
                btnRow.addView(delBtn);
                card.addView(btnRow);
                listBox.addView(card);
            }
        };

        Button saveBtn = new Button(context);
        saveBtn.setText(L10n.t("Save note"));
        saveBtn.setOnClickListener(v -> {
            Note added = add(tagEt.getText().toString(), bodyEt.getText().toString());
            if (added == null) {
                Toast.makeText(context, L10n.t(context, "Enter note text before saving."), Toast.LENGTH_SHORT).show();
                return;
            }
            tagEt.setText("");
            bodyEt.setText("");
            renderRef[0].run();
            if (onUpdated != null) onUpdated.run();
        });
        root.addView(saveBtn);
        root.addView(listBox);

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { renderRef[0].run(); }
        });

        renderRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(context, themeResId)
                .setTitle(L10n.t("Local draft & thread notes vault"))
                .setView(scroll)
                .setPositiveButton(L10n.t("Close"), null)
                .setNeutralButton(L10n.t("Export TXT"), (d, w) -> {
                    String txt = exportPlainText();
                    if (txt.isEmpty()) return;
                    copySensitive(context, "Threads X0R Notes", txt);
                    Toast.makeText(context, L10n.t(context, "Copied all notes to clipboard."), Toast.LENGTH_SHORT).show();
                })
                .create();
        ThreadsWindowController.applyPrivacyFlagToWindow(dialog.getWindow());
        dialog.show();
        return dialog;
    }

    private static void copySensitive(Context context, String label, String text) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) return;
        ClipData clip = ClipData.newPlainText(label, text);
        if (Build.VERSION.SDK_INT >= 24) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            clip.getDescription().setExtras(extras);
        }
        cm.setPrimaryClip(clip);
    }

    static List<Note> parseJson(String raw) {
        List<Note> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_NOTES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String body = sanitize(o.optString("body", ""), MAX_BODY_LEN, true);
                if (body.isEmpty()) continue;
                long id = o.optLong("id", i + 1L);
                String tag = sanitize(o.optString("tag", ""), MAX_TAG_LEN, false);
                long ts = o.optLong("ts", 0L);
                out.add(new Note(id, tag, body, ts));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String toJson(List<Note> items) {
        JSONArray arr = new JSONArray();
        if (items != null) {
            int limit = Math.min(items.size(), MAX_NOTES);
            for (int i = 0; i < limit; i++) {
                Note n = items.get(i);
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", n.id);
                    o.put("tag", n.tag);
                    o.put("body", n.body);
                    o.put("ts", n.savedAtMs);
                    arr.put(o);
                } catch (Throwable ignored) {
                }
            }
        }
        return arr.toString();
    }

    private static String readRaw() {
        try {
            Context ctx = Utils.getContext();
            if (ctx != null) {
                SharedPreferences sp = ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
                return sp.getString(KEY_ITEMS, "[]");
            }
        } catch (Throwable ignored) {
        }
        return memoryJson;
    }

    private static void writeRaw(String json) {
        memoryJson = json != null ? json : "[]";
        try {
            Context ctx = Utils.getContext();
            if (ctx != null) {
                ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                        .edit().putString(KEY_ITEMS, memoryJson).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    public static void resetForTests() {
        memoryJson = "[]";
        nextIdSeq = 1L;
        try {
            Context ctx = Utils.getContext();
            if (ctx != null) {
                ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE).edit().remove(KEY_ITEMS).commit();
            }
        } catch (Throwable ignored) {
        }
    }
}
