package fr.josselinonduty.snapchat.ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Snapchat-oriented presets for the feature browser (Section 4).
 * Builtin presets are explicit key lists validated at runtime; custom presets snapshot current
 * allowed feature values. Sensitive actions, permissions and audit-only keys are excluded.
 */
public final class PresetStore {
    public static final class Preset {
        public final String id, title, desc;
        public final boolean builtin;
        final List<String[]> assignments; // [featureId, value]

        Preset(String id, String title, String desc, boolean builtin, List<String[]> assignments) {
            this.id = id;
            this.title = title;
            this.desc = desc;
            this.builtin = builtin;
            this.assignments = assignments;
        }
    }

    public static final class Change {
        public final String featureId, title, kind, oldLabel, newLabel;
        public final int oldValue, newValue;
        public final boolean restart;

        Change(String featureId, String title, String kind, int oldValue, int newValue,
               String oldLabel, String newLabel, boolean restart) {
            this.featureId = featureId;
            this.title = title;
            this.kind = kind;
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.oldLabel = oldLabel;
            this.newLabel = newLabel;
            this.restart = restart;
        }
    }

    public static final class Preview {
        public final List<Change> changes = new ArrayList<>();
        public final List<String> skips = new ArrayList<>();
        public final List<String> restarts = new ArrayList<>();
        public final List<String> unchanged = new ArrayList<>();
    }

    private static final Set<String> EXCLUDED = new HashSet<>(Arrays.asList(
            "keep_deleted", "restore_deleted", "deleted_marker", "restore_db", "bypass_actions",
            "force_saveable", "force_reactable", "meo_bypass", "stealth", "device_spoofer",
            "disable_permission_requests", "disable_confirmation_dialogs", "plus_features",
            "plus_entitlement", "plus_spoof", "fake_score", "fake_streak", "account_switcher",
            "auto_spotlight", "schedule", "auto_reply", "auto_open_snaps", "auto_read",
            "auto_delete_sent", "send_override", "app_lock", "debug_inspector", "cof_override",
            "travel_enable", "travel_boot", "log_only_text", "log_skip_status", "developer_mode"));

    private static final List<Preset> BUILTINS = new ArrayList<>();

    private static void builtin(String id, String title, String desc, String[][] items) {
        List<String[]> list = new ArrayList<>();
        for (String[] it : items) list.add(it);
        BUILTINS.add(new Preset("builtin:" + id, title, desc, true, list));
    }

    static {
        builtin("essentials", "Essentials", "A small local-first baseline: friend notes, calmer motion and keyboard control.",
                new String[][]{{"friend_notes", "1"}, {"reduce_motion", "1"}, {"prevent_forced_keyboard", "1"}, {"theme_mode", "1"}});
        builtin("clean_chat", "Clean Chat", "Reduce sponsored and automated rows plus clipboard tracking.",
                new String[][]{{"hide_sponsored_rows", "1"}, {"hide_upsell_rows", "1"}, {"hide_ai_rows", "1"},
                        {"hide_team_row", "1"}, {"clean_links", "1"}});
        builtin("reader_comfort", "Reader Comfort", "Light surfaces, held scroll position and better transcript controls.",
                new String[][]{{"theme_mode", "0"}, {"prevent_scroll", "1"}, {"better_transcript", "1"},
                        {"reduce_motion", "1"}, {"prevent_forced_keyboard", "1"}});
        builtin("amoled_night", "AMOLED Night", "Pure black surfaces and black system bars.",
                new String[][]{{"theme_mode", "2"}, {"app_theme", "1"}, {"window_bg", "1"}, {"window_chrome", "1"}});
        builtin("reduced_motion", "Reduced Motion", "No panel transition or toggle bounce.",
                new String[][]{{"reduce_motion", "1"}, {"anim_speed", "0"}, {"anim_toggle_bounce", "0"}});
        builtin("compact_layout", "Compact Layout", "Tighter rows, concise cards and a condensed menu font.",
                new String[][]{{"compact_rows", "1"}, {"show_cat_blurb", "0"}, {"show_tool_desc", "0"}, {"font_choice", "3"}});
        builtin("camera_quality", "Camera Quality", "Camera config optimisation: JPEG quality 100 and camera session/HD flags.",
                new String[][]{{"config_override", "1"}});
        builtin("streak_reminders", "Streak Reminders", "Local streak expiry alert and custom streak expiration.",
                new String[][]{{"streak_alert", "1"}, {"streak_format", "1"}});
        builtin("minimal_feed", "Minimal Feed", "Hide AI, team and promoted rows from the feed.",
                new String[][]{{"hide_ai", "1"}, {"hide_my_ai_row", "1"}, {"hide_team_row", "1"},
                        {"hide_sponsored_rows", "1"}, {"hide_upsell_rows", "1"}, {"hide_ai_rows", "1"}, {"clean_links", "1"}});
        builtin("performance", "Performance", "Fastest panel: no blur, slide motion, bounce, glass capsule or wallpaper.",
                new String[][]{{"performance_mode", "1"}, {"reduce_motion", "1"}, {"blur_enabled", "0"},
                        {"glass_navbar", "0"}, {"panel_dim", "0"}, {"anim_toggle_bounce", "0"}, {"panel_wallpaper", "0"}});
        builtin("ghost_privacy", "Ghost Privacy", "Strong local privacy baseline: ghost receipts, typing, presence and capture callbacks.",
                new String[][]{{"ghost_reads", "1"}, {"ghost_saves", "1"}, {"ghost_typing", "1"},
                        {"ghost_presence", "1"}, {"screen_shield", "1"}});
        builtin("amoled_wallpaper", "AMOLED Aurora", "Pitch-black surfaces with the Aurora gradient behind the ChapChap panel.",
                new String[][]{{"theme_mode", "2"}, {"app_theme", "1"}, {"panel_wallpaper", "1"},
                        {"in_app_branding", "1"}, {"compact_rows", "1"}, {"anim_speed", "2"}});
    }

    private PresetStore() {}

    public static int choiceDefault(FeatureRegistry.Feature f) {
        if (f == null) return 0;
        if (Prefs.THEME_MODE.equals(f.prefKey)) return 0;
        if (Prefs.ANIM_SPEED.equals(f.prefKey)) return 1;
        if (Prefs.ACCENT.equals(f.prefKey)) return BC.ACCENT_DEFAULT;
        return 0;
    }

    public static int readValue(FeatureRegistry.Feature f) {
        if (f == null) return 0;
        if (f.kind == FeatureRegistry.KIND_STEALTH) return Prefs.isStealth() ? 1 : 0;
        if (f.kind == FeatureRegistry.KIND_CHOICE) return Prefs.getIntRaw(f.prefKey, choiceDefault(f));
        return Prefs.getBoolRaw(f.prefKey, f.def) ? 1 : 0;
    }

    private static void writeValue(FeatureRegistry.Feature f, int value) {
        if (f == null) return;
        if (f.kind == FeatureRegistry.KIND_STEALTH) {
            Prefs.setStealth(value != 0);
        } else if (f.kind == FeatureRegistry.KIND_CHOICE) {
            Prefs.setInt(f.prefKey, value);
        } else {
            Prefs.setBool(f.prefKey, value != 0);
        }
    }

    public static boolean allowed(FeatureRegistry.Feature f) {
        if (f == null || !FeatureRegistry.available(f)) return false;
        if (f.kind != FeatureRegistry.KIND_TOGGLE && f.kind != FeatureRegistry.KIND_CHOICE && f.kind != FeatureRegistry.KIND_STEALTH) return false;
        if (f.prefKey == null || f.prefKey.startsWith("hide_ui_")) return false;
        return !EXCLUDED.contains(f.id);
    }

    public static String valueLabel(FeatureRegistry.Feature f, int value) {
        if (f.kind == FeatureRegistry.KIND_CHOICE) {
            if (f.options != null && f.values != null) {
                for (int i = 0; i < f.values.length && i < f.options.length; i++) {
                    if (f.values[i] == value) return f.options[i];
                }
            }
            return String.valueOf(value);
        }
        return value != 0 ? "On" : "Off";
    }

    public static Preview preview(Preset p) {
        Preview out = new Preview();
        if (p == null) return out;
        for (String[] pair : p.assignments) {
            if (pair == null || pair.length < 2) continue;
            FeatureRegistry.Feature f = FeatureRegistry.byId(pair[0]);
            if (f == null) {
                out.skips.add(pair[0] + " (not found)");
                continue;
            }
            if (!allowed(f)) {
                String why = !FeatureRegistry.available(f) ? "not in this build" : "excluded from presets";
                out.skips.add(f.title + " (" + why + ")");
                continue;
            }
            int target;
            try {
                target = Integer.parseInt(pair[1]);
            } catch (Throwable t) {
                out.skips.add(f.title + " (invalid value)");
                continue;
            }
            if (f.kind == FeatureRegistry.KIND_CHOICE) {
                boolean ok = false;
                if (f.values != null) for (int v : f.values) if (v == target) ok = true;
                if (!ok) {
                    out.skips.add(f.title + " (invalid option)");
                    continue;
                }
            } else {
                target = target != 0 ? 1 : 0;
            }
            int cur = readValue(f);
            if (cur == target) {
                out.unchanged.add(f.title);
                continue;
            }
            boolean restart = Prefs.APP_NIGHT_MODE.equals(f.prefKey) || Prefs.BOOTSTRAP_APPEARANCE.equals(f.prefKey);
            Change ch = new Change(f.id, f.title, f.kind == FeatureRegistry.KIND_CHOICE ? "choice" : "toggle",
                    cur, target, valueLabel(f, cur), valueLabel(f, target), restart);
            out.changes.add(ch);
            if (restart) out.restarts.add(f.title + " (next launch)");
        }
        return out;
    }

    public static int apply(Preset p) {
        Preview preview = preview(p);
        if (preview.changes.isEmpty()) return 0;
        JSONArray undo = new JSONArray();
        for (Change ch : preview.changes) {
            FeatureRegistry.Feature f = FeatureRegistry.byId(ch.featureId);
            if (f == null || !allowed(f)) continue;
            try {
                JSONObject o = new JSONObject();
                o.put("id", f.id);
                o.put("old", ch.oldValue);
                undo.put(o);
            } catch (Throwable ignored) {
            }
            writeValue(f, ch.newValue);
        }
        try {
            Prefs.setString(Prefs.BC_PRESET_UNDO, undo.toString());
        } catch (Throwable ignored) {
        }
        return preview.changes.size();
    }

    public static boolean hasUndo() {
        String raw = Prefs.getString(Prefs.BC_PRESET_UNDO, "");
        return raw != null && !raw.trim().isEmpty() && raw.trim().startsWith("[");
    }

    public static int undoLast() {
        String raw = Prefs.getString(Prefs.BC_PRESET_UNDO, "");
        int restored = 0;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = arr.length() - 1; i >= 0; i--) {
                JSONObject o = arr.getJSONObject(i);
                FeatureRegistry.Feature f = FeatureRegistry.byId(o.optString("id"));
                if (f == null || !allowed(f)) continue;
                writeValue(f, o.optInt("old", 0));
                restored++;
            }
        } catch (Throwable ignored) {
        }
        Prefs.setString(Prefs.BC_PRESET_UNDO, "");
        return restored;
    }

    public static List<Preset> builtins() {
        List<Preset> out = new ArrayList<>();
        for (Preset p : BUILTINS) {
            Preview pr = preview(p);
            if (!pr.changes.isEmpty() || !pr.unchanged.isEmpty()) out.add(p);
        }
        return out;
    }

    public static List<Preset> customPresets() {
        List<Preset> out = new ArrayList<>();
        String raw = Prefs.getString(Prefs.BC_CUSTOM_PRESETS, "");
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String name = o.optString("name", "").trim();
                if (name.isEmpty()) continue;
                JSONObject items = o.optJSONObject("items");
                if (items == null) continue;
                List<String[]> list = new ArrayList<>();
                java.util.Iterator<String> it = items.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    list.add(new String[]{k, String.valueOf(items.opt(k))});
                }
                if (!list.isEmpty()) out.add(new Preset("custom:" + name, name, "Custom preset · saved from current settings", false, list));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static Preset saveCurrentAsCustom(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) return null;
        if (clean.length() > 40) clean = clean.substring(0, 40);
        JSONObject items = new JSONObject();
        for (FeatureRegistry.Feature f : FeatureRegistry.features()) {
            if (!allowed(f)) continue;
            try {
                items.put(f.id, readValue(f));
            } catch (Throwable ignored) {
            }
        }
        JSONArray arr = new JSONArray();
        boolean replaced = false;
        try {
            String raw = Prefs.getString(Prefs.BC_CUSTOM_PRESETS, "");
            if (raw != null && raw.trim().startsWith("[")) {
                JSONArray old = new JSONArray(raw);
                for (int i = 0; i < old.length(); i++) {
                    JSONObject o = old.optJSONObject(i);
                    if (o == null) continue;
                    if (clean.equals(o.optString("name"))) {
                        o.put("items", items);
                        arr.put(o);
                        replaced = true;
                    } else {
                        arr.put(o);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (!replaced) {
            try {
                JSONObject o = new JSONObject();
                o.put("name", clean);
                o.put("items", items);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        Prefs.setString(Prefs.BC_CUSTOM_PRESETS, arr.toString());
        for (Preset p : customPresets()) if (p.title.equals(clean)) return p;
        return null;
    }

    public static boolean deleteCustom(String id) {
        if (id == null || !id.startsWith("custom:")) return false;
        String name = id.substring("custom:".length());
        boolean removed = false;
        JSONArray arr = new JSONArray();
        try {
            String raw = Prefs.getString(Prefs.BC_CUSTOM_PRESETS, "");
            if (raw != null && raw.trim().startsWith("[")) {
                JSONArray old = new JSONArray(raw);
                for (int i = 0; i < old.length(); i++) {
                    JSONObject o = old.optJSONObject(i);
                    if (o == null) continue;
                    if (name.equals(o.optString("name"))) {
                        removed = true;
                    } else {
                        arr.put(o);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (removed) Prefs.setString(Prefs.BC_CUSTOM_PRESETS, arr.toString());
        return removed;
    }

    public static Preset byId(String id) {
        if (id == null) return null;
        for (Preset p : builtins()) if (p.id.equals(id)) return p;
        for (Preset p : customPresets()) if (p.id.equals(id)) return p;
        return null;
    }
}
