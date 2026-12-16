/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.util.SparseArray;
import android.widget.Toast;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Swaps the fonts the app bundles for the system font or for a font file the user picks. Every font of the app, Compose
 * text and the conventional commit pills included, is loaded by one ResourcesCompat.getFont, which asks
 * {@link #override} first. The monospace font of code is left as it is.
 */
@SuppressWarnings("unused")
public final class FontStyle {
    static final String KEY = "fakh_font_style";
    static final String DEFAULT = "default";
    static final String SYSTEM = "system";
    static final String CUSTOM = "custom";
    private static final String FILE_NAME_KEY = "fakh_font_style_file";
    private static final String FILE = "fakh_font_style";
    private static final SparseArray<Typeface> CACHE = new SparseArray<>();
    private static Typeface custom;
    private static boolean customLoaded;
    /** What the screen does after a font was picked, kept apart from the picker, whose arguments must survive a restore. */
    private static Runnable picked;

    private FontStyle() {
    }

    /** The chosen style, {@value #DEFAULT} until the user picks one. */
    static String style() {
        String style = Features.text(KEY, DEFAULT);
        return SYSTEM.equals(style) || CUSTOM.equals(style) ? style : DEFAULT;
    }

    /** The label of a style in the sheet and under the row; the picked font shows its file name while it is chosen. */
    static String choice(String style) {
        if (SYSTEM.equals(style)) return I18n.tr("System font");
        if (!CUSTOM.equals(style)) return I18n.tr("Default");
        // The picked file's name shows only while it is the chosen style, so an old file is not listed after a switch.
        String name = Features.text(FILE_NAME_KEY, "");
        return CUSTOM.equals(style()) && !name.isEmpty() ? name : I18n.tr("Font file");
    }

    /**
     * Opens the file picker and, when the file is a font, keeps it and makes it the chosen style.
     *
     * @param activity the screen the picker opens over
     * @param done     runs after the font was kept, to show the new style and the restart bar
     */
    static void pick(Activity activity, Runnable done) {
        picked = done;
        activity.getFragmentManager().beginTransaction().add(new Picker(), "fakh_font_style").commitAllowingStateLoss();
    }

    /**
     * Injected at the start of the app's ResourcesCompat.getFont. Returns the typeface to use instead of the font
     * resource, or null to let the app load the font itself.
     *
     * @param context the context the font is loaded for
     * @param id      the id of the font resource
     * @return the system typeface that takes the place of the font, or null
     */
    public static Typeface override(Context context, int id) {
        try {
            if (!Features.has(KEY) || DEFAULT.equals(style())) return null;
            Typeface family = Typeface.DEFAULT;
            if (CUSTOM.equals(style())) {
                if (!customLoaded) {
                    customLoaded = true;
                    File file = new File(context.getFilesDir(), FILE);
                    custom = file.exists() ? new Typeface.Builder(file).build() : null;
                }
                if (custom == null) return null;
                family = custom;
            }
            Typeface cached = CACHE.get(id);
            if (cached != null) return cached;
            String name = context.getResources().getResourceEntryName(id);
            boolean italic = name.endsWith("_italic");
            int weight;
            if (name.startsWith("roboto_mono")) return null;
            else if (name.contains("light")) weight = 300;
            else if (name.contains("medium")) weight = 500;
            else if (name.contains("semibold")) weight = 600;
            else if (name.contains("bold")) weight = 700;
            else if (name.startsWith("inter") || name.startsWith("monasans")) weight = 400;
            else return null;
            Typeface typeface = Build.VERSION.SDK_INT >= 28
                    ? Typeface.create(family, weight, italic)
                    : Typeface.create(family, weight >= 600
                            ? (italic ? Typeface.BOLD_ITALIC : Typeface.BOLD)
                            : (italic ? Typeface.ITALIC : Typeface.NORMAL));
            CACHE.put(id, typeface);
            return typeface;
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Font style", error);
            return null;
        }
    }

    /**
     * Starts the system file picker and keeps the font it returns, then removes itself. Public with a public
     * constructor, so the system can restore it if the app is recreated while the picker is open.
     */
    @SuppressWarnings("deprecation")
    public static final class Picker extends Fragment {
        private static final int REQUEST = 7105;

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            if (state != null) return;
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                    .addCategory(Intent.CATEGORY_OPENABLE), REQUEST);
        }

        @Override
        public void onActivityResult(int request, int result, Intent data) {
            Activity activity = getActivity();
            getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            Uri uri = data == null ? null : data.getData();
            if (request != REQUEST || result != Activity.RESULT_OK || uri == null || activity == null) return;
            File target = new File(activity.getFilesDir(), FILE);
            File temp = new File(activity.getFilesDir(), FILE + ".tmp");
            try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (new Typeface.Builder(temp).build() == null) throw new IllegalArgumentException("Not a font");
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception failure) {
                temp.delete();
                Toast.makeText(activity, I18n.tr("This file is not a font"), Toast.LENGTH_SHORT).show();
                return;
            }
            Features.setText(FILE_NAME_KEY, name(activity, uri));
            Features.setText(KEY, CUSTOM);
            if (picked != null) picked.run();
        }

        /** The file name the picker shows for the font, or a fallback when the provider gives none. */
        private static String name(Context context, Uri uri) {
            try (Cursor cursor = context.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst() && cursor.getString(0) != null) return cursor.getString(0);
            } catch (RuntimeException ignored) {
                // The font is kept under a generic name.
            }
            return I18n.tr("Font file");
        }
    }
}
