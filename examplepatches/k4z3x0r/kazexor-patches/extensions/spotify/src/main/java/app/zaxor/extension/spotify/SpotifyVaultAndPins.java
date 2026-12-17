/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyVaultAndPins.java
// Java 8 / Android API 26+ / Offline Personal Track Notes & Podcast Timestamp Vault + Local Quick-Pins Dock

package app.zaxor.extension.spotify;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class SpotifyVaultAndPins {

    public static final class NoteEntry {
        public final String title;
        public final String timestamp;
        public final String mood;
        public final String body;

        public NoteEntry(String title, String timestamp, String mood, String body) {
            this.title = title;
            this.timestamp = timestamp;
            this.mood = mood;
            this.body = body;
        }
    }

    public static final class QuickPin {
        public final String label;
        public final String uri;

        public QuickPin(String label, String uri) {
            this.label = label;
            this.uri = uri;
        }
    }

    private SpotifyVaultAndPins() {
    }

    // ---- Personal Track Notes & Podcast Timestamp Bookmarks Vault (100% on-device) ----

    private static final String STUDY_CARDS = "sp_study_cards_csv";

    public static String studyCardsCsv() {
        return SpotifySettings.getString(STUDY_CARDS, "");
    }

    public static synchronized boolean addStudyCard(String phrase, String meaning, String source) {
        if (phrase == null || meaning == null || phrase.trim().isEmpty() || meaning.trim().isEmpty()
                || phrase.length() > 2048 || meaning.length() > 2048 || (source != null && source.length() > 512)) {
            return false;
        }
        String row = SpotifyAudiophileApexSuite.formatAnkiCsvLine(phrase, meaning, source);
        String existing = studyCardsCsv();
        if (existing.length() + row.length() > 128 * 1024) return false;
        SpotifySettings.putString(STUDY_CARDS, existing + row);
        return true;
    }

    public static List<NoteEntry> loadNotes() {
        List<NoteEntry> out = new ArrayList<>();
        String raw = SpotifySettings.getString(SpotifySettings.KEY_TRACK_NOTES_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw != null && !raw.isEmpty() ? raw : "[]");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new NoteEntry(
                        o.optString("title", ""),
                        o.optString("timestamp", ""),
                        o.optString("mood", ""),
                        o.optString("body", "")
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static void addNote(String title, String timestamp, String mood, String body) {
        if (title == null || title.trim().isEmpty()) return;
        List<NoteEntry> list = loadNotes();
        list.add(0, new NoteEntry(
                title.trim(),
                timestamp == null ? "" : timestamp.trim(),
                mood == null ? "" : mood.trim(),
                body == null ? "" : body.trim()
        ));
        saveNotes(list);
    }

    public static void deleteNoteAt(int index) {
        List<NoteEntry> list = loadNotes();
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            saveNotes(list);
        }
    }

    public static String exportNotesJson() {
        return SpotifySettings.getString(SpotifySettings.KEY_TRACK_NOTES_JSON, "[]");
    }

    private static void saveNotes(List<NoteEntry> list) {
        JSONArray arr = new JSONArray();
        try {
            for (NoteEntry n : list) {
                JSONObject o = new JSONObject();
                o.put("title", n.title);
                o.put("timestamp", n.timestamp);
                o.put("mood", n.mood);
                o.put("body", n.body);
                arr.put(o);
            }
        } catch (Throwable ignored) {
        }
        SpotifySettings.putString(SpotifySettings.KEY_TRACK_NOTES_JSON, arr.toString());
    }

    // ---- Local Quick-Pins Launcher Dock ----

    /** Normalizes a pasted Spotify share URL or spotify: URI into a clean spotify: deep-link URI. */
    public static String normalizeSpotifyUri(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty()) return "";
        if (s.toLowerCase(Locale.ROOT).startsWith("spotify:")) {
            return s;
        }
        String cleaned = SpotifyShareLink.sanitizeForce(s, false);
        int q = cleaned.indexOf('?');
        if (q >= 0) cleaned = cleaned.substring(0, q);
        int hash = cleaned.indexOf('#');
        if (hash >= 0) cleaned = cleaned.substring(0, hash);
        if (cleaned.startsWith("https://open.spotify.com/") || cleaned.startsWith("http://open.spotify.com/")) {
            String path = cleaned.substring(cleaned.indexOf("open.spotify.com/") + "open.spotify.com/".length());
            String[] parts = path.split("/");
            int offset = 0;
            if (parts.length >= 3 && parts[0].startsWith("intl-")) offset = 1;
            if (parts.length >= offset + 2) {
                String type = parts[offset].toLowerCase(Locale.ROOT);
                String id = parts[offset + 1];
                if (!type.isEmpty() && !id.isEmpty()) {
                    return "spotify:" + type + ":" + id;
                }
            }
        }
        return cleaned;
    }

    public static List<QuickPin> loadQuickPins() {
        List<QuickPin> out = new ArrayList<>();
        String raw = SpotifySettings.getString(SpotifySettings.KEY_QUICK_PINS_JSON, "");
        if (raw == null || raw.isEmpty()) {
            out.add(new QuickPin("Liked Songs", "spotify:collection:tracks"));
            out.add(new QuickPin("Your Episodes", "spotify:collection:podcasts:episodes"));
            return out;
        }
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String lbl = o.optString("label", "");
                String u = o.optString("uri", "");
                if (!lbl.isEmpty() && !u.isEmpty()) out.add(new QuickPin(lbl, u));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static void addQuickPin(String label, String rawUriOrUrl) {
        String uri = normalizeSpotifyUri(rawUriOrUrl);
        if (label == null || label.trim().isEmpty() || uri.isEmpty()) return;
        List<QuickPin> list = loadQuickPins();
        list.add(0, new QuickPin(label.trim(), uri));
        saveQuickPins(list);
    }

    public static void deleteQuickPinAt(int index) {
        List<QuickPin> list = loadQuickPins();
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            saveQuickPins(list);
        }
    }

    private static void saveQuickPins(List<QuickPin> list) {
        JSONArray arr = new JSONArray();
        try {
            for (QuickPin p : list) {
                JSONObject o = new JSONObject();
                o.put("label", p.label);
                o.put("uri", p.uri);
                arr.put(o);
            }
        } catch (Throwable ignored) {
        }
        SpotifySettings.putString(SpotifySettings.KEY_QUICK_PINS_JSON, arr.toString());
    }

    public static boolean launchQuickPin(Context ctx, String uriStr) {
        if (ctx == null || uriStr == null || uriStr.trim().isEmpty()) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr.trim()));
            intent.setPackage(ctx.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
            return true;
        } catch (Throwable t) {
            SpotifyLogger.warn("QuickPin launch failed: " + t.getMessage());
            return false;
        }
    }
}
