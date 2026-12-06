/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.fonts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.mix.extension.syncforreddit.Fragments;
import app.mix.extension.syncforreddit.settings.SettingsUiBridge;
import app.morphe.extension.shared.Utils;

/** The Fonts screen: adding a font file and renaming or removing added ones. */
@SuppressWarnings("unused")
public final class FontSettingsUi {
    static final String ADD_KEY = "morphe_fonts_add";
    static final String MANAGE_KEY = "morphe_fonts_manage";

    private static WeakReference<Object> owner = new WeakReference<>(null);
    // A picked font waiting for its name, or the added font being renamed.
    private static File pending;
    private static String suggested = "";
    private static int renaming = -1;

    private FontSettingsUi() {
    }

    public static class PreferenceClickListener {
    }

    /** Sync's own text input sheet, asking for a font's name. */
    public static class LabelDialog {
    }

    /** A picked font that loads, to be named once the Fonts screen is back. */
    static void picked(File file, String name) {
        pending = file;
        suggested = name;
        renaming = -1;
    }

    /** The Fonts screen is shown again, as after picking a font. */
    public static void resumed(Object fragment) {
        remember(fragment);
        if (pending != null) SettingsUiBridge.showNative(fragment, new LabelDialog());
    }

    public static String labelTitle() {
        return renaming >= 0 ? "Rename font" : "Font name";
    }

    public static String labelButton() {
        return renaming >= 0 ? "Rename" : "Add";
    }

    public static String labelDraft() {
        return suggested;
    }

    public static void labelSubmitted(String text) {
        String label = text == null ? "" : text.trim();
        if (renaming >= 0) {
            if (!label.isEmpty()) CustomFonts.rename(renaming, label);
        } else if (pending != null) {
            if (label.isEmpty()) label = suggested.isEmpty() ? "Custom font" : suggested;
            CustomFonts.add(label, pending);
            Toast.makeText(Utils.getContext(), "Added " + label, Toast.LENGTH_SHORT).show();
        }
        pending = null;
        renaming = -1;
        refresh();
    }

    /** The name sheet closed without a name, so a picked font is not kept. */
    public static void labelCancelled() {
        if (pending != null) //noinspection ResultOfMethodCallIgnored
            pending.delete();
        pending = null;
        renaming = -1;
    }

    public static void remember(Object fragment) {
        owner = new WeakReference<>(fragment);
    }

    public static boolean clickKey(String key) {
        Object fragment = owner.get();
        Activity activity = fragment == null ? null : Fragments.activity(fragment);
        if (activity == null) return false;
        if (ADD_KEY.equals(key)) {
            activity.startActivity(new Intent(activity, FontPickerActivity.class));
            return true;
        }
        if (MANAGE_KEY.equals(key)) {
            manage(activity);
            return true;
        }
        return false;
    }

    /** The summary of the row [key]. */
    public static String status(String key) {
        if (ADD_KEY.equals(key)) return "Pick a TTF or OTF file, variable fonts included";
        List<String> labels = new ArrayList<>();
        for (CustomFonts.Font font : CustomFonts.all()) labels.add(font.label);
        return labels.isEmpty() ? "None" : TextUtils.join(", ", labels);
    }

    private static void manage(Activity activity) {
        List<CustomFonts.Font> fonts = CustomFonts.all();
        if (fonts.isEmpty()) {
            new AlertDialog.Builder(activity).setTitle("Added fonts").setMessage("No fonts added yet")
                    .setPositiveButton("OK", null).show();
            return;
        }
        List<CustomFonts.Font> usable = CustomFonts.usable();
        String[] labels = new String[fonts.size()];
        for (int i = 0; i < labels.length; i++) {
            CustomFonts.Font font = fonts.get(i);
            boolean ok = false;
            for (CustomFonts.Font each : usable) ok |= each.id == font.id;
            // Not listed under the typefaces while its file is missing or unreadable.
            labels[i] = ok ? font.label : font.label + " (unusable)";
        }
        new AlertDialog.Builder(activity)
                .setTitle("Added fonts")
                .setItems(labels, (dialog, which) -> edit(activity, fonts.get(which)))
                .setNegativeButton("Close", null)
                .show();
    }

    private static void edit(Activity activity, CustomFonts.Font font) {
        new AlertDialog.Builder(activity)
                .setTitle(font.label)
                .setItems(new String[]{"Rename", "Remove"}, (dialog, which) -> {
                    if (which == 0) {
                        Object fragment = owner.get();
                        if (fragment == null) return;
                        renaming = font.id;
                        suggested = font.label;
                        SettingsUiBridge.showNative(fragment, new LabelDialog());
                    } else {
                        CustomFonts.remove(font.id);
                        refresh();
                    }
                })
                .show();
    }

    static void refresh() {
        Utils.runOnMainThread(() -> {
            Object fragment = owner.get();
            if (fragment != null) refreshNative(fragment);
        });
    }

    public static void refreshNative(Object fragment) {
        throw new UnsupportedOperationException();
    }
}
