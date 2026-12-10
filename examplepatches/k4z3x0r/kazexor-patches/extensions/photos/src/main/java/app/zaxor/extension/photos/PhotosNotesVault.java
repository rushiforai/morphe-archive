/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosNotesVault.java
// Java / Android API 26+ / 100% Offline Sanitized Private Photo & Album Notes Vault

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class PhotosNotesVault {

    public static final String KEY_NOTES_JSON = "photos_offline_notes_vault_v1";
    public static final int MAX_NOTES = 100;
    public static final int MAX_TITLE_LEN = 80;
    public static final int MAX_BODY_LEN = 500;

    public static final class PhotoNote {
        public final long id;
        public final String title;
        public final String body;

        public PhotoNote(long id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }
    }

    private PhotosNotesVault() {
    }

    public static String sanitizeText(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\t') continue;
            if (c == 0x7F) continue;
            if ((c >= '\u202A' && c <= '\u202E') || (c >= '\u2066' && c <= '\u2069')) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static List<PhotoNote> listNotes() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return Collections.emptyList();
        String raw = sp.getString(KEY_NOTES_JSON, "[]");
        List<PhotoNote> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_NOTES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long id = o.optLong("id", i + 1L);
                String title = sanitizeText(o.optString("title", ""), MAX_TITLE_LEN);
                String body = sanitizeText(o.optString("body", ""), MAX_BODY_LEN);
                if (!title.isEmpty()) {
                    out.add(new PhotoNote(id, title, body));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addNote(String rawTitle, String rawBody) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        String title = sanitizeText(rawTitle, MAX_TITLE_LEN);
        if (title.isEmpty()) return false;
        String body = sanitizeText(rawBody, MAX_BODY_LEN);
        List<PhotoNote> notes = new ArrayList<>(listNotes());
        notes.add(0, new PhotoNote(System.currentTimeMillis(), title, body));
        while (notes.size() > MAX_NOTES) {
            notes.remove(notes.size() - 1);
        }
        saveNotes(sp, notes);
        PhotosHooks.recordHit("local_photo_notes_vault");
        return true;
    }

    public static boolean deleteNote(long id) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        List<PhotoNote> notes = new ArrayList<>(listNotes());
        boolean removed = false;
        for (int i = notes.size() - 1; i >= 0; i--) {
            if (notes.get(i).id == id) {
                notes.remove(i);
                removed = true;
            }
        }
        if (removed) saveNotes(sp, notes);
        return removed;
    }

    public static void clearAll() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().remove(KEY_NOTES_JSON).apply();
        }
    }

    public static String exportJson() {
        JSONArray arr = new JSONArray();
        for (PhotoNote n : listNotes()) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.title);
                o.put("body", n.body);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        return arr.toString();
    }

    private static void saveNotes(SharedPreferences sp, List<PhotoNote> notes) {
        JSONArray arr = new JSONArray();
        for (PhotoNote n : notes) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.title);
                o.put("body", n.body);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        sp.edit().putString(KEY_NOTES_JSON, arr.toString()).apply();
    }
}
