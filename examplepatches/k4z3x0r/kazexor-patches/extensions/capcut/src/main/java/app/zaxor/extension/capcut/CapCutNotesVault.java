// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutNotesVault.java
// Java / Android API 26+ / Offline per-project shot-list, script & timecode notes vault with JSON import/export

package app.zaxor.extension.capcut;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class CapCutNotesVault {
    private static final String KEY_NOTES_JSON = "capcut_project_notes_v1";
    public static final int MAX_NOTES = 100;

    public static final class ProjectNote {
        public final String id;
        public final String projectTitle;
        public final String timecode;
        public final String body;

        public ProjectNote(String id, String projectTitle, String timecode, String body) {
            this.id = id == null ? "" : id;
            this.projectTitle = projectTitle == null ? "" : projectTitle.trim();
            this.timecode = timecode == null ? "00:00" : timecode.trim();
            this.body = body == null ? "" : body.trim();
        }
    }

    private CapCutNotesVault() { }

    public static List<ProjectNote> getNotes() {
        String raw = CapCutSettings.getString(KEY_NOTES_JSON, "[]");
        List<ProjectNote> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_NOTES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new ProjectNote(
                        o.optString("id", String.valueOf(i)),
                        o.optString("title", "Project"),
                        o.optString("tc", "00:00"),
                        o.optString("body", "")));
            }
        } catch (Throwable ignored) { }
        return Collections.unmodifiableList(out);
    }

    public static void addNote(String projectTitle, String timecode, String body) {
        if (body == null || body.trim().isEmpty()) return;
        List<ProjectNote> list = new ArrayList<>(getNotes());
        String id = "n_" + System.currentTimeMillis() + "_" + list.size();
        list.add(0, new ProjectNote(id,
                (projectTitle == null || projectTitle.trim().isEmpty()) ? "Untitled Project" : projectTitle.trim(),
                (timecode == null || timecode.trim().isEmpty()) ? "00:00" : timecode.trim(),
                body.trim()));
        while (list.size() > MAX_NOTES) list.remove(list.size() - 1);
        saveNotes(list);
    }

    public static void deleteNote(String id) {
        if (id == null) return;
        List<ProjectNote> list = new ArrayList<>(getNotes());
        list.removeIf(n -> id.equals(n.id));
        saveNotes(list);
    }

    public static String exportJson() {
        JSONArray arr = new JSONArray();
        for (ProjectNote n : getNotes()) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.projectTitle);
                o.put("tc", n.timecode);
                o.put("body", n.body);
                arr.put(o);
            } catch (Throwable ignored) { }
        }
        return arr.toString();
    }

    public static int importJson(String raw) {
        if (raw == null || raw.trim().isEmpty() || raw.length() > 65_536) return -1;
        try {
            JSONArray arr = new JSONArray(raw.trim());
            List<ProjectNote> list = new ArrayList<>();
            for (int i = 0; i < arr.length() && list.size() < MAX_NOTES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String b = o.optString("body", "").trim();
                if (b.isEmpty()) continue;
                list.add(new ProjectNote(
                        o.optString("id", "imp_" + i),
                        o.optString("title", "Project"),
                        o.optString("tc", "00:00"),
                        b));
            }
            saveNotes(list);
            return list.size();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static void saveNotes(List<ProjectNote> list) {
        JSONArray arr = new JSONArray();
        for (ProjectNote n : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.projectTitle);
                o.put("tc", n.timecode);
                o.put("body", n.body);
                arr.put(o);
            } catch (Throwable ignored) { }
        }
        CapCutSettings.putString(KEY_NOTES_JSON, arr.toString());
    }
}
