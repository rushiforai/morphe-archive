/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.TwoStatePreference;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.FloatSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.LongSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * The rows of the installed Morphe settings list, for the web editor: one entry per row, and only
 * for rows that exist. A setting gets an entry when Morphe's list shows it (the live list, or
 * morphe_prefs.xml when the live list is gone): Morphe loads every Setting whatever patches were
 * picked, so a setting whose patch was left out has no row and no entry. Action rows (import /
 * export, links...) are entries too. Each entry carries the type, default, availability and the
 * translated title, summaries and list entries. The web editor builds its list from these entries
 * alone (adaptCatalogue in app-pre.js); its catalogue only adds preview hints.
 */
final class LiveSettings {

    private LiveSettings() {
    }

    /** Must run on the main thread: it reads the live preference rows. */
    static JSONObject meta() {
        JSONObject out = new JSONObject();
        Map<String, Row> rows = new HashMap<>();
        PreferenceScreen root = VisualEditorEntry.liveRoot();
        // Every leaf row in list order, local to this read so no Preference (and through it the
        // settings activity) is kept once the editor closes.
        List<Row> actionRows = new ArrayList<>();
        ACTIONS.clear();
        if (root != null) walk(root, null, null, 0, rows, actionRows);
        PreferenceTree tree = PreferenceTree.get();
        Set<String> settingKeys = new HashSet<>();
        for (Setting<?> s : Setting.allLoadedSettings()) {
            settingKeys.add(s.key);
            try {
                Row r = rows.get(s.key);
                // (only without a live list: a row missing from it is one Morphe took out, such as App icon on a mounted install)
                PreferenceTree.Node n = rows.isEmpty() ? tree.node(s.key) : null;
                String[] popup = r == null && n == null ? IN_POPUP.get(s.key) : null;
                if (popup != null && (rows.containsKey(popup[0]) || rows.isEmpty() && tree.node(popup[0]) != null)) {
                    out.put(s.key, inPopup(s, popup, rows.get(popup[0])));
                    continue;
                }
                if (r == null && n == null) continue; // no row in this build: not in the editor
                JSONObject m = new JSONObject();
                m.put("type", typeOf(s));
                boolean available = s.isAvailable();
                m.put("available", available);
                if (!available) m.put("blockedBy", blockedBy(s));
                m.put("rebootApp", s.rebootApp);
                Object d = s.defaultValue;
                m.put("default", d instanceof Enum<?> e ? e.name() : (d instanceof Boolean || d instanceof Number) ? d : String.valueOf(d));
                // The question Morphe asks before this setting leaves its default: the page asks it
                // in its own dialog (SettingsBridge.saveConfirmedByPage).
                if (s.userDialogMessage != null) m.put("confirm", s.userDialogMessage.toString());
                if (r != null) {
                    Preference p = r.pref;
                    putText(m, "title", p.getTitle());
                    if (p instanceof TwoStatePreference t) {
                        putText(m, "summaryOn", t.getSummaryOn());
                        putText(m, "summaryOff", t.getSummaryOff());
                        // saves itself once Morphe's question was answered (Series Tracker's two progress switches)
                        if (!p.isPersistent() && !ordinarySwitch(p)) ACTIONS.put(s.key, new WeakReference<>(p));
                    }
                    if (!(p instanceof ListPreference)) putText(m, "summary", p.getSummary() == null ? null : FolderNames.readable(p.getSummary().toString()));
                    if (p instanceof ListPreference l) putEntries(m, l.getEntries(), l.getEntryValues());
                    putText(m, "screenTitle", r.screen);
                    putText(m, "subScreenTitle", r.sub);
                    // A row drawn by its own Preference class (button order, gesture action,
                    // channel whitelist and the like) edits a structured value a plain text field
                    // would break: flagged "custom", and a tap can open Morphe's own row.
                    if (!(p instanceof TwoStatePreference || p instanceof ListPreference || p instanceof EditTextPreference)
                            && !(s instanceof BooleanSetting)) {
                        m.put("custom", true);
                        ACTIONS.put(s.key, new WeakReference<>(p));
                    }
                } else {
                    putText(m, "title", n.title);
                    if (n.entries == null) putText(m, "summary", n.summary);
                    putEntries(m, n.entries, n.entryValues);
                }
                if (s.key.equals(GLASS + "height")) { // its row's own words name all three sizes
                    String title = str(GLASS + "size_height");
                    if (title != null) m.put("title", title).put("summary", "");
                }
                out.put(s.key, m);
            } catch (Exception ex) {
                Logger.printException(() -> "Visual editor: meta failed for " + s.key, ex);
            }
        }
        addActions(out, settingKeys, actionRows);
        return out;
    }

    // ------------------------------------------------------------------ settings inside a row's pop-up

    private static final String LIQUID = "morphe_liquid_glass", GLASS = "morphe_navigation_bar_glass_";

    /**
     * Settings Morphe shows only in the pop-up one row opens: key, then the row, the title string and
     * the summary string. The redesign shows each as a card of its own instead of opening the pop-up
     * (the same list as IN_POPUP in editor/tools/extract_catalogue.py).
     */
    private static final Map<String, String[]> IN_POPUP = new HashMap<>();

    static {
        popup(LIQUID, "_studio_title", "_studio_enabled_summary");
        popup(LIQUID + "_tint_opacity", "_studio_tint_title", "_studio_tint_summary");
        popup(LIQUID + "_navigation_bar", "_navigation_bar_title", "_navigation_bar_summary");
        popup(LIQUID + "_detached_search", "_studio_detached_search_title", "_studio_detached_search_summary");
        popup(LIQUID + "_hold_drag_tabs", "_studio_hold_drag_title", "_studio_hold_drag_summary");
        popup(LIQUID + "_miniplayer", "_miniplayer_title", "_miniplayer_summary");
        popup(LIQUID + "_menus", "_menus_title", "_menus_summary");
        popup(LIQUID + "_badges", "_badges_title", "_badges_summary");
        popup(LIQUID + "_player_buttons", "_player_buttons_title", "_player_buttons_summary");
        IN_POPUP.put(GLASS + "width", new String[]{GLASS + "height", GLASS + "size_width", null});
        IN_POPUP.put(GLASS + "button_spacing", new String[]{GLASS + "height", GLASS + "size_button_spacing", null});
    }

    private static void popup(String key, String title, String summary) {
        IN_POPUP.put(key, new String[]{LIQUID + "_settings", LIQUID + title, LIQUID + summary});
    }

    /** No "available": Morphe locks these in its pop-up's own code, so the page's catalogue has the rule. */
    private static JSONObject inPopup(Setting<?> s, String[] popup, @Nullable Row row) throws Exception {
        JSONObject m = new JSONObject();
        m.put("type", typeOf(s));
        m.put("rebootApp", s.rebootApp);
        m.put("default", s.defaultValue);
        putText(m, "title", str(popup[1]));
        putText(m, "summary", popup[2] == null ? null : str(popup[2]));
        if (row != null) {
            putText(m, "screenTitle", row.screen);
            putText(m, "subScreenTitle", row.sub);
        }
        return m;
    }

    /**
     * A text of Morphe's in the language it is set to, or null. Looked up by name, so a Morphe that
     * moves or renames StringRef costs only the translation.
     */
    @Nullable
    static String str(String key) {
        try {
            Object t = Class.forName("app.morphe.extension.shared.StringRef").getMethod("str", String.class).invoke(null, key);
            return t == null || t.toString().equals(key) ? null : t.toString(); // (a text it does not have comes back as its key)
        } catch (Throwable ex) {
            return null;
        }
    }

    // ------------------------------------------------------------------ action rows

    /**
     * Rows of Morphe's list that are not settings but actions: import / export, export debug logs,
     * about and links, and whatever Morphe adds later. They are sent as type "action" (keyless
     * rows get a key of their own for this visit) and a tap in the editor runs the real row
     * (MorpheApp.action), so nothing Morphe's own screen offers goes missing in the editor.
     */
    private static final Map<String, WeakReference<Preference>> ACTIONS = new HashMap<>();

    private static void addActions(JSONObject out, Set<String> settingKeys, List<Row> actionRows) {
        int n = 0;
        for (Row r : actionRows) {
            Preference p = r.pref;
            String key = p.getKey();
            if (key != null && (settingKeys.contains(key) || key.startsWith("morphe_visual_editor_"))) continue;
            if (p instanceof PreferenceGroup g && (g.getPreferenceCount() > 0 || !(p instanceof PreferenceScreen))) continue;
            if (p.getTitle() == null || p.getTitle().length() == 0) continue;
            if (key == null) key = keyFromTitle(p); // the same name the preview's catalogue gives it
            if (key == null || out.has(key)) key = "morphe_action_" + (n++);
            try {
                JSONObject m = new JSONObject();
                m.put("type", "action");
                m.put("available", p.isEnabled());
                putText(m, "title", p.getTitle());
                putText(m, "summary", p.getSummary() == null ? null : FolderNames.readable(p.getSummary().toString()));
                putText(m, "screenTitle", r.screen);
                putText(m, "subScreenTitle", r.sub);
                out.put(key, m);
                ACTIONS.put(key, new WeakReference<>(p));
            } catch (Exception ex) {
                Logger.printException(() -> "Visual editor: action row failed", ex);
            }
        }
    }

    /**
     * What each action row's summary says now. Morphe rewrites some after the list was read
     * (Auto-export settings: "Off" becomes "Saves to ..." once a folder was picked).
     */
    static JSONObject actionSummaries() {
        JSONObject out = new JSONObject();
        for (Map.Entry<String, WeakReference<Preference>> e : ACTIONS.entrySet()) {
            try {
                Preference p = e.getValue().get();
                if (p != null && p.getSummary() != null) out.put(e.getKey(), FolderNames.readable(p.getSummary().toString()));
            } catch (Exception ex) {
                Logger.printException(() -> "Visual editor: could not read the summary of " + e.getKey(), ex);
            }
        }
        return out;
    }

    /** A keyless row is named after its title string, minus "_title" (as extract_catalogue.py does). */
    @Nullable
    private static String keyFromTitle(Preference p) {
        try {
            int id = p.getTitleRes();
            if (id == 0) return null;
            String name = p.getContext().getResources().getResourceEntryName(id);
            return name.endsWith("_title") ? name.substring(0, name.length() - 6) : name;
        } catch (Throwable ex) {
            return null;
        }
    }

    /** Morphe's ordinary switch: since 2.8 it turns persisting off too, to save through its setting. By name: older ones have no such class. */
    private static boolean ordinarySwitch(Preference p) {
        for (Class<?> c = p.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals("app.morphe.extension.shared.settings.preference.BooleanSettingPreference")) return true;
        }
        return false;
    }

    /** Whether a tap on this setting runs Morphe's own row ({@link #runAction}). */
    static boolean runsItself(String key) {
        return ACTIONS.containsKey(key);
    }

    /** Runs an action row as if it was tapped in Morphe's own list. Main thread. */
    static boolean runAction(String key) {
        WeakReference<Preference> ref = ACTIONS.get(key);
        Preference p = ref == null ? null : ref.get();
        return p != null && p.isEnabled() && click(p);
    }

    static boolean click(Preference p) {
        PreferenceScreen root = VisualEditorEntry.liveRoot();
        // Preference.performClick(PreferenceScreen): onClick(), the click listener, the fragment's
        // tree click (sub-screens), then the row's intent. Not public, so reached by reflection.
        try {
            Method m = Preference.class.getDeclaredMethod("performClick", PreferenceScreen.class);
            m.setAccessible(true);
            m.invoke(p, root);
            return true;
        } catch (Throwable ignored) {
            // fall through to the public parts of the same sequence
        }
        try {
            Method onClick = Preference.class.getDeclaredMethod("onClick");
            onClick.setAccessible(true);
            onClick.invoke(p);
            if (p.getOnPreferenceClickListener() != null && p.getOnPreferenceClickListener().onPreferenceClick(p)) return true;
            if (p.getIntent() != null) p.getContext().startActivity(p.getIntent());
            return true;
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not run " + p.getKey(), ex);
            return false;
        }
    }

    /** Availability of every loaded setting, as Morphe's own list enables its rows. */
    static JSONObject available() {
        JSONObject out = new JSONObject();
        for (Setting<?> s : new java.util.ArrayList<>(Setting.allLoadedSettings())) { // (a copy: called from the bridge's thread)
            try {
                out.put(s.key, s.isAvailable());
            } catch (Exception ignored) {
                // a setting whose availability can't be read stays as the page has it
            }
        }
        // (and of Morphe's action rows: Yandex account opens once Voice over translation is on)
        for (Map.Entry<String, WeakReference<Preference>> e : new ArrayList<>(ACTIONS.entrySet())) {
            try {
                Preference p = e.getValue().get();
                if (p != null) out.put(e.getKey(), p.isEnabled());
            } catch (Exception ignored) {
                // as above
            }
        }
        return out;
    }

    /** What holds each locked setting locked now ({@link #blockedBy}), sent with every availability answer. */
    static JSONObject blocked() {
        JSONObject out = new JSONObject();
        for (Setting<?> s : new ArrayList<>(Setting.allLoadedSettings())) { // (a copy: called from the bridge's thread)
            try {
                if (!s.isAvailable()) out.put(s.key, blockedBy(s));
            } catch (Exception ignored) {
                // a setting whose rule can't be read keeps the page's own words for its lock
            }
        }
        return out;
    }

    /**
     * What holds a locked setting locked: the parent settings of the parts of its rule that are not
     * met now, each with the value it needs where that is certain (Morphe's own parent() and
     * parentNot() of one switch), else null. The page names them on the locked card and leads there.
     * Setting.getParentSettings() alone is not enough: Morphe's parentsAll(Availability...) is a
     * lambda that lists no parents (Glass player controls background, Dec 18, was locked by Hide
     * player controls background and its card could only say "Not available"), so the parts are
     * read from the rule's own fields. Empty when the rule names no setting (a check of the device
     * or of Morphe's code).
     */
    static JSONObject blockedBy(Setting<?> s) {
        JSONObject out = new JSONObject();
        try {
            // (by name: the field is private, and a library that renames it gets the fallback below;
            // scripts/check_morphe_api.py looks the name up in the libraries in use)
            Field rule = Setting.class.getDeclaredField("availability");
            rule.setAccessible(true);
            unmet(rule.get(s), 0, out);
        } catch (Throwable ex) {
            try {
                for (Setting<?> parent : s.getParentSettings()) out.put(parent.key, JSONObject.NULL);
            } catch (Throwable ignored) {
                // nothing to name: the page says so
            }
        }
        return out;
    }

    private static void unmet(Object part, int depth, JSONObject out) throws Exception {
        if (part instanceof Setting<?> held) { // a rule of Morphe's code that holds the setting it reads
            out.put(held.key, JSONObject.NULL);
            return;
        }
        if (!(part instanceof Setting.Availability rule) || depth > 4 || rule.isAvailable()) return;
        List<Setting<?>> parents = rule.getParentSettings();
        if (parents != null && !parents.isEmpty()) {
            // one of Setting's own rules over a single switch: unmet, so it needs the other value
            boolean own = rule.getClass().getName().startsWith(Setting.class.getName() + "$"), oneIsOn = false;
            for (Setting<?> parent : parents) {
                own &= parent instanceof BooleanSetting;
                oneIsOn |= parent instanceof BooleanSetting b && b.get();
            }
            // several, one of them on and still unmet: parentsAll(), so the ones that are off are what it needs
            // (Player and miniplayer buttons, Dec 28, was said to need Liquid glass, which was on)
            boolean all = own && oneIsOn && parents.size() > 1, sure = own && (all || parents.size() == 1);
            for (Setting<?> parent : parents) {
                if (all && ((BooleanSetting) parent).get()) continue;
                out.put(parent.key, sure ? (Object) !((BooleanSetting) parent).get() : JSONObject.NULL);
            }
            return;
        }
        for (Field f : rule.getClass().getDeclaredFields()) { // a rule made of rules: the parts it holds
            if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
            f.setAccessible(true);
            Object held = f.get(rule);
            if (held instanceof Object[] parts) {
                for (Object p : parts) unmet(p, depth + 1, out);
            } else {
                unmet(held, depth + 1, out);
            }
        }
    }

    private static final class Row {
        final Preference pref;
        @Nullable final String screen, sub;

        Row(Preference pref, @Nullable String screen, @Nullable String sub) {
            this.pref = pref;
            this.screen = screen;
            this.sub = sub;
        }
    }

    private static void walk(PreferenceGroup group, @Nullable String screen, @Nullable String sub, int depth, Map<String, Row> rows, List<Row> actionRows) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference p = group.getPreference(i);
            String key = p.getKey();
            Row row = new Row(p, screen, sub);
            if (key != null && !rows.containsKey(key)) rows.put(key, row);
            actionRows.add(row);
            if (p instanceof PreferenceGroup g) {
                String t = p.getTitle() == null ? null : p.getTitle().toString();
                boolean isScreen = p instanceof PreferenceScreen;
                walk(g, depth == 0 && isScreen ? t : screen, depth >= 1 && isScreen ? t : sub, isScreen ? depth + 1 : depth, rows, actionRows);
            }
        }
    }

    private static String typeOf(Setting<?> s) {
        if (s instanceof BooleanSetting) return "boolean";
        if (s instanceof IntegerSetting) return "integer";
        if (s instanceof LongSetting) return "long";
        if (s instanceof FloatSetting) return "float";
        if (s instanceof EnumSetting) return "enum";
        if (s instanceof StringSetting) return "string";
        return "other";
    }

    private static void putText(JSONObject m, String name, @Nullable CharSequence v) throws Exception {
        if (v != null) m.put(name, v.toString());
    }

    private static void putEntries(JSONObject m, @Nullable CharSequence[] labels, @Nullable CharSequence[] values) throws Exception {
        if (labels == null || values == null || labels.length != values.length || labels.length == 0) return;
        JSONArray a = new JSONArray();
        for (int i = 0; i < labels.length; i++) {
            a.put(new JSONArray().put(String.valueOf(labels[i])).put(String.valueOf(values[i])));
        }
        m.put("entries", a);
    }
}
