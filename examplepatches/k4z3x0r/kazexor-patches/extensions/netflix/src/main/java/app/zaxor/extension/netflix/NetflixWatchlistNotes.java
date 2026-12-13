/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixWatchlistNotes.java
package app.zaxor.extension.netflix;

import android.app.Activity;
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
import android.view.View;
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

/**
 * 100% on-device Watchlist & Episode Notes vault for Netflix X0R.
 * Bounded to 64 entries, sanitized against control/BiDi characters, stored in private SharedPreferences.
 */
@SuppressWarnings("unused")
public final class NetflixWatchlistNotes {

    public static final int MAX_NOTES = 64;
    private static final int MAX_TITLE_LEN = 80;
    private static final int MAX_NOTE_LEN = 240;
    private static final String PREF_FILE = "zaxor_netflix_watchlist_notes";
    private static final String KEY_ITEMS = "notes_json";

    public static final class NoteEntry {
        public final long id;
        public final String title;
        public final int rating; // 1..5
        public final String note;
        public final long updatedAtMs;

        public NoteEntry(long id, String title, int rating, String note, long updatedAtMs) {
            this.id = id;
            this.title = title;
            this.rating = clampRating(rating);
            this.note = note;
            this.updatedAtMs = updatedAtMs;
        }
    }

    private static volatile String memoryJson = "[]";
    private static long nextIdSeq = 1L;

    private NetflixWatchlistNotes() {
    }

    public static int clampRating(int rating) {
        if (rating < 1) return 1;
        return Math.min(5, rating);
    }

    public static String formatStars(int rating) {
        int r = clampRating(rating);
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            sb.append(i < r ? '\u2605' : '\u2606');
        }
        return sb.toString();
    }

    public static String sanitizeText(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static synchronized List<NoteEntry> list() {
        return parseJson(readRaw());
    }

    public static synchronized List<NoteEntry> search(String query) {
        List<NoteEntry> all = list();
        if (query == null || query.trim().isEmpty()) {
            return all;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<NoteEntry> filtered = new ArrayList<>();
        for (NoteEntry e : all) {
            if (e.title.toLowerCase(Locale.ROOT).contains(needle)
                    || e.note.toLowerCase(Locale.ROOT).contains(needle)) {
                filtered.add(e);
            }
        }
        return filtered;
    }

    public static synchronized NoteEntry add(String rawTitle, int rating, String rawNote) {
        String title = sanitizeText(rawTitle, MAX_TITLE_LEN);
        if (title.isEmpty()) {
            return null;
        }
        String note = sanitizeText(rawNote, MAX_NOTE_LEN);
        long now = System.currentTimeMillis();
        long id = Math.max(now, nextIdSeq);
        nextIdSeq = id + 1L;
        NoteEntry entry = new NoteEntry(id, title, rating, note, now);
        List<NoteEntry> items = list();
        items.add(0, entry);
        while (items.size() > MAX_NOTES) {
            items.remove(items.size() - 1);
        }
        writeRaw(toJson(items));
        return entry;
    }

    public static synchronized boolean remove(long id) {
        List<NoteEntry> items = list();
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
        List<NoteEntry> items = list();
        if (items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("Netflix Aurora Watchlist Notes (").append(items.size()).append(")\n");
        for (NoteEntry e : items) {
            sb.append("- [").append(formatStars(e.rating)).append("] ").append(e.title);
            if (!e.note.isEmpty()) {
                sb.append(" — ").append(e.note);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static void showDialog(final Activity activity, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        final ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(0xFF141418);
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        final EditText searchEt = new EditText(activity);
        searchEt.setHint(NetflixI18n.t("Tìm phim hoặc ghi chú...", "Search titles or notes..."));
        searchEt.setTextColor(Color.WHITE);
        searchEt.setHintTextColor(0xFF9A9AA4);
        searchEt.setSingleLine(true);
        root.addView(searchEt);

        final EditText titleEt = new EditText(activity);
        titleEt.setHint(NetflixI18n.t("Tên phim / tập (VD: Dark S02E06)", "Title / episode (e.g. Dark S02E06)"));
        titleEt.setTextColor(Color.WHITE);
        titleEt.setHintTextColor(0xFF9A9AA4);
        titleEt.setSingleLine(true);
        root.addView(titleEt);

        final EditText noteEt = new EditText(activity);
        noteEt.setHint(NetflixI18n.t("Ghi chú hoặc nhận xét cá nhân...", "Personal note or rewatch tag..."));
        noteEt.setTextColor(Color.WHITE);
        noteEt.setHintTextColor(0xFF9A9AA4);
        root.addView(noteEt);

        final int[] ratingHolder = new int[]{5};
        final Button ratingBtn = new Button(activity);
        ratingBtn.setText(NetflixI18n.t("Đánh giá: ", "Rating: ") + formatStars(ratingHolder[0]));
        ratingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ratingHolder[0] = (ratingHolder[0] % 5) + 1;
                ratingBtn.setText(NetflixI18n.t("Đánh giá: ", "Rating: ") + formatStars(ratingHolder[0]));
            }
        });
        root.addView(ratingBtn);

        final LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = new Runnable() {
            @Override
            public void run() {
                listBox.removeAllViews();
                List<NoteEntry> entries = search(searchEt.getText().toString());
                if (entries.isEmpty()) {
                    TextView empty = new TextView(activity);
                    empty.setText(NetflixI18n.t("Chưa có ghi chú phim nào.", "No watchlist notes saved yet."));
                    empty.setTextColor(0xFF9A9AA4);
                    empty.setPadding(0, dp(activity, 8), 0, dp(activity, 8));
                    listBox.addView(empty);
                    return;
                }
                for (final NoteEntry entry : entries) {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.VERTICAL);
                    row.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
                    row.setBackgroundColor(0xFF1E1E26);
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.topMargin = dp(activity, 6);
                    row.setLayoutParams(rlp);

                    TextView head = new TextView(activity);
                    head.setText(formatStars(entry.rating) + "  " + entry.title);
                    head.setTextColor(Color.WHITE);
                    head.setTypeface(Typeface.DEFAULT_BOLD);
                    head.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    row.addView(head);

                    if (!entry.note.isEmpty()) {
                        TextView body = new TextView(activity);
                        body.setText(entry.note);
                        body.setTextColor(0xFFD0D0DC);
                        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                        row.addView(body);
                    }

                    LinearLayout btnBar = new LinearLayout(activity);
                    btnBar.setOrientation(LinearLayout.HORIZONTAL);
                    Button lookupBtn = new Button(activity);
                    lookupBtn.setText(NetflixI18n.t("⭐ IMDb / SubDL", "⭐ IMDb / SubDL"));
                    lookupBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            NetflixMediaLookup.openLookupDialog(activity, entry.title);
                        }
                    });
                    Button delBtn = new Button(activity);
                    delBtn.setText(NetflixI18n.t("Xóa", "Delete"));
                    delBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            remove(entry.id);
                            renderRef[0].run();
                            if (onChanged != null) onChanged.run();
                        }
                    });
                    btnBar.addView(lookupBtn);
                    btnBar.addView(delBtn);
                    row.addView(btnBar);
                    listBox.addView(row);
                }
            }
        };

        Button saveBtn = new Button(activity);
        saveBtn.setText(NetflixI18n.t("+ Lưu ghi chú", "+ Save Note"));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NoteEntry added = add(titleEt.getText().toString(), ratingHolder[0], noteEt.getText().toString());
                if (added == null) {
                    Toast.makeText(activity,
                            NetflixI18n.t("Vui lòng nhập tên phim trước.", "Please enter a show or episode title."),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                titleEt.setText("");
                noteEt.setText("");
                renderRef[0].run();
                if (onChanged != null) onChanged.run();
            }
        });
        root.addView(saveBtn);
        root.addView(listBox);

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { renderRef[0].run(); }
        });

        renderRef[0].run();

        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Sổ tay phim & Ghi chú", "Watchlist & Episode Notes"))
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Đóng", "Close"), null)
                .setNeutralButton(NetflixI18n.t("Sao chép TXT", "Copy TXT"), (d, w) -> {
                    String txt = exportPlainText();
                    if (txt.isEmpty()) return;
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("Netflix Aurora Notes", txt);
                        if (Build.VERSION.SDK_INT >= 24) {
                            PersistableBundle extras = new PersistableBundle();
                            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                            clip.getDescription().setExtras(extras);
                        }
                        cm.setPrimaryClip(clip);
                        Toast.makeText(activity,
                                NetflixI18n.t("Đã sao chép sổ tay phim!", "Watchlist notes copied!"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
        AlertDialog dlg = b.create();
        NetflixAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    static List<NoteEntry> parseJson(String raw) {
        List<NoteEntry> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_NOTES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String title = sanitizeText(o.optString("title", ""), MAX_TITLE_LEN);
                if (title.isEmpty()) continue;
                long id = o.optLong("id", i + 1L);
                int rating = clampRating(o.optInt("rating", 5));
                String note = sanitizeText(o.optString("note", ""), MAX_NOTE_LEN);
                long ts = o.optLong("ts", 0L);
                out.add(new NoteEntry(id, title, rating, note, ts));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String toJson(List<NoteEntry> items) {
        JSONArray arr = new JSONArray();
        if (items != null) {
            int limit = Math.min(items.size(), MAX_NOTES);
            for (int i = 0; i < limit; i++) {
                NoteEntry e = items.get(i);
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", e.id);
                    o.put("title", e.title);
                    o.put("rating", e.rating);
                    o.put("note", e.note);
                    o.put("ts", e.updatedAtMs);
                    arr.put(o);
                } catch (Throwable ignored) {
                }
            }
        }
        return arr.toString();
    }

    private static String readRaw() {
        Context ctx = NetflixSettings.getAppContext();
        if (ctx != null) {
            try {
                SharedPreferences sp = ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
                return sp.getString(KEY_ITEMS, "[]");
            } catch (Throwable ignored) {
            }
        }
        return memoryJson;
    }

    private static void writeRaw(String json) {
        memoryJson = json != null ? json : "[]";
        Context ctx = NetflixSettings.getAppContext();
        if (ctx != null) {
            try {
                ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                        .edit().putString(KEY_ITEMS, memoryJson).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    static void resetForTest() {
        memoryJson = "[]";
        nextIdSeq = 1L;
    }
}
