/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSceneBookmarks.java
package app.zaxor.extension.netflix;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 100% on-device multi-timestamp Scene Bookmarks vault for Netflix X0R Player Toolbox.
 * Bounded to 32 entries and stored in private app SharedPreferences (never exported as secrets).
 */
@SuppressWarnings("unused")
public final class NetflixSceneBookmarks {

    public static final int MAX_BOOKMARKS = 32;
    private static final int MAX_LABEL_LEN = 48;
    private static final String PREF_FILE = "zaxor_netflix_scene_bookmarks";
    private static final String KEY_ITEMS = "items_json";

    public static final class Bookmark {
        public final long id;
        public final long positionMs;
        public final String label;

        public Bookmark(long id, long positionMs, String label) {
            this.id = id;
            this.positionMs = positionMs;
            this.label = label;
        }
    }

    private static volatile String memoryJson = "[]";
    private static long nextIdSeq = 1L;

    private NetflixSceneBookmarks() {
    }

    public static String sanitizeLabel(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < MAX_LABEL_LEN; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static synchronized List<Bookmark> list() {
        return parseJson(readRaw());
    }

    public static synchronized Bookmark add(long positionMs, String rawLabel) {
        if (positionMs < 0L) return null;
        List<Bookmark> items = list();
        String label = sanitizeLabel(rawLabel);
        if (label.isEmpty()) {
            label = "Scene @ " + NetflixPlayerToolbox.formatMs(positionMs);
        }
        long id = Math.max(System.currentTimeMillis(), nextIdSeq);
        nextIdSeq = id + 1L;
        Bookmark b = new Bookmark(id, positionMs, label);
        items.add(0, b);
        while (items.size() > MAX_BOOKMARKS) {
            items.remove(items.size() - 1);
        }
        writeRaw(toJson(items));
        return b;
    }

    public static synchronized boolean remove(long id) {
        List<Bookmark> items = list();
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

    static List<Bookmark> parseJson(String raw) {
        List<Bookmark> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long id = o.optLong("id", i + 1L);
                long pos = o.optLong("pos", -1L);
                if (pos < 0L) continue;
                String label = sanitizeLabel(o.optString("label", ""));
                if (label.isEmpty()) label = "Scene @ " + NetflixPlayerToolbox.formatMs(pos);
                out.add(new Bookmark(id, pos, label));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String toJson(List<Bookmark> items) {
        JSONArray arr = new JSONArray();
        if (items != null) {
            int limit = Math.min(items.size(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                Bookmark b = items.get(i);
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", b.id);
                    o.put("pos", b.positionMs);
                    o.put("label", b.label);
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

    static void resetForTest() {
        memoryJson = "[]";
        nextIdSeq = 1L;
    }
}
