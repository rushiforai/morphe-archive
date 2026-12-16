/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.Utils;

/**
 * The editor's own settings. They live in the editor's package, so Settings.java (which the
 * developer edits all the time) is left untouched. Their keys start with morphe_visual_editor_,
 * which no Morphe setting uses.
 */
public final class VisualEditorSettings {
    /** Opening Morphe settings opens the editor first. The regular list is one tap back. */
    // Not a Morphe Setting: its constructors changed in morphe-patches-library 2.5.0-dev.3 (Morphe
    // patches 2.7.0-dev), and the editor is one build for every Morphe version, so on the newer one
    // this class failed to load and the entry was never added. It is read and written here, in the
    // file and under the key the Setting used, so a choice made before is kept. Morphe's import /
    // export only handles its own Settings, so it leaves this alone (an import that reset it would
    // switch the redesign off from inside the redesign).
    public static final Flag ENABLED = new Flag("morphe_visual_editor_enabled");
    // The editor's own choices (layout, list design, glass) are kept by the web page itself.

    private VisualEditorSettings() {
    }

    /** A switch that is off until saved on. */
    public static final class Flag {
        private final String key;

        Flag(String key) {
            this.key = key;
        }

        public boolean get() {
            return prefs().getBoolean(key, false);
        }

        public void save(boolean on) {
            prefs().edit().putBoolean(key, on).apply();
        }

        private static SharedPreferences prefs() {
            return Utils.getContext().getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
        }
    }
}
