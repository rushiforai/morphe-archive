/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosJournalVault.java
// Java / Android API 26+ / 100% Offline Photo Journal & Album Notes Vault (Zero Cloud Upload)

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosJournalVault {

    public static final String KEY_JOURNAL_JSON = "photos_journal_vault_json";
    public static final int MAX_ENTRIES = 100;
    public static final int MAX_TITLE_LEN = 80;
    public static final int MAX_BODY_LEN = 600;

    public static final class NoteEntry {
        public final long id;
        public final String title;
        public final String body;
        public final long createdAtMs;

        public NoteEntry(long id, String title, String body, long createdAtMs) {
            this.id = id;
            this.title = title;
            this.body = body;
            this.createdAtMs = createdAtMs;
        }
    }

    private PhotosJournalVault() {
    }

    public static List<NoteEntry> listNotes() {
        List<NoteEntry> out = new ArrayList<>();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return out;
        String raw = sp.getString(KEY_JOURNAL_JSON, null);
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int n = Math.min(arr.length(), MAX_ENTRIES);
            for (int i = 0; i < n; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long id = o.optLong("id", i + 1L);
                String title = o.optString("title", "");
                String body = o.optString("body", "");
                long ts = o.optLong("ts", 0L);
                if (!title.isEmpty() || !body.isEmpty()) {
                    out.add(new NoteEntry(id, title, body, ts));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static List<NoteEntry> searchNotes(String query) {
        List<NoteEntry> all = listNotes();
        if (query == null || query.trim().isEmpty()) return all;
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<NoteEntry> hits = new ArrayList<>();
        for (NoteEntry e : all) {
            if (e.title.toLowerCase(Locale.ROOT).contains(needle)
                    || e.body.toLowerCase(Locale.ROOT).contains(needle)) {
                hits.add(e);
            }
        }
        return hits;
    }

    public static boolean addNote(String title, String body) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        String cleanTitle = sanitize(title, MAX_TITLE_LEN);
        String cleanBody = sanitize(body, MAX_BODY_LEN);
        if (cleanTitle.isEmpty() && cleanBody.isEmpty()) return false;
        if (cleanTitle.isEmpty()) {
            cleanTitle = cleanBody.length() > 32 ? cleanBody.substring(0, 32) + "..." : cleanBody;
        }
        List<NoteEntry> cur = listNotes();
        long now = System.currentTimeMillis();
        long nextId = now;
        for (NoteEntry e : cur) {
            if (e.id >= nextId) nextId = e.id + 1L;
        }
        cur.add(0, new NoteEntry(nextId, cleanTitle, cleanBody, now));
        while (cur.size() > MAX_ENTRIES) {
            cur.remove(cur.size() - 1);
        }
        return persist(sp, cur);
    }

    public static boolean deleteNote(long id) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        List<NoteEntry> cur = listNotes();
        boolean removed = false;
        for (int i = cur.size() - 1; i >= 0; i--) {
            if (cur.get(i).id == id) {
                cur.remove(i);
                removed = true;
            }
        }
        return removed && persist(sp, cur);
    }

    public static void clearAll() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().remove(KEY_JOURNAL_JSON).apply();
        }
    }

    public static String exportPlainText() {
        List<NoteEntry> all = listNotes();
        if (all.isEmpty()) return "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        StringBuilder sb = new StringBuilder();
        sb.append("# Photos X0R Offline Photo Journal (").append(all.size()).append(" notes)\n\n");
        for (NoteEntry e : all) {
            sb.append("## ").append(e.title);
            if (e.createdAtMs > 0L) {
                sb.append(" [").append(fmt.format(new Date(e.createdAtMs))).append("]");
            }
            sb.append("\n");
            if (!e.body.isEmpty()) {
                sb.append(e.body).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private static boolean persist(SharedPreferences sp, List<NoteEntry> notes) {
        try {
            JSONArray arr = new JSONArray();
            for (NoteEntry e : notes) {
                JSONObject o = new JSONObject();
                o.put("id", e.id);
                o.put("title", e.title);
                o.put("body", e.body);
                o.put("ts", e.createdAtMs);
                arr.put(o);
            }
            sp.edit().putString(KEY_JOURNAL_JSON, arr.toString()).apply();
            PhotosHooks.recordHit("photo_journal_vault");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String sanitize(String raw, int maxLen) {
        if (raw == null) return "";
        String t = raw.trim();
        return t.length() > maxLen ? t.substring(0, maxLen) : t;
    }
}
