/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketFilePicker;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Imported {@code .cube} files, kept in app-private storage and offered as camera styles. */
final class LocketLutStore {

    static final String ID_PREFIX = "lut_";
    static final String CATEGORY = "Imported";
    private static final String TAG = "LocketLutStore";
    private static final int MAX_BYTES = 16 * 1024 * 1024;
    private static final LocketFilmStyle.Preset[] NONE = {};

    private static volatile LocketFilmStyle.Preset[] cached;
    private static String loadedId;
    private static LocketCubeLut loaded;

    private LocketLutStore() {}

    static LocketFilmStyle.Preset[] presets() {
        LocketFilmStyle.Preset[] current = cached;
        if (current != null) {
            return current;
        }
        File dir = directory();
        if (dir == null) {
            return NONE;
        }
        File[] files = dir.listFiles((parent, name) -> name.endsWith(".cube"));
        if (files == null) {
            files = new File[0];
        }
        Arrays.sort(files, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        current = new LocketFilmStyle.Preset[files.length];
        for (int i = 0; i < files.length; i++) {
            String name = files[i].getName();
            name = name.substring(0, name.length() - ".cube".length());
            current[i] = new LocketFilmStyle.Preset(ID_PREFIX + name, name, 1, 1, 0, 0, 0, 0, 0, 0);
            current[i].category = CATEGORY;
        }
        cached = current;
        return current;
    }

    static boolean isLut(LocketFilmStyle.Preset preset) {
        return CATEGORY.equals(preset.category);
    }

    /** Parses the table on first use; only the last one used stays in memory. */
    static synchronized LocketCubeLut load(LocketFilmStyle.Preset preset) throws IOException {
        if (preset.id.equals(loadedId)) {
            return loaded;
        }
        File dir = directory();
        if (dir == null) {
            throw new IOException("No storage");
        }
        try (InputStream input = new FileInputStream(new File(dir, preset.label + ".cube"))) {
            LocketCubeLut lut = LocketCubeLut.parse(new InputStreamReader(input, StandardCharsets.UTF_8));
            loaded = lut;
            loadedId = preset.id;
            return lut;
        }
    }

    static void pick(Activity activity, Runnable onImported) {
        // Android has no registered type for .cube, so any file can be chosen and is then checked.
        LocketFilePicker.open(activity, "*/*", uri -> new Thread(() -> {
            String error = null;
            try {
                importFrom(activity.getApplicationContext(), uri);
            } catch (Throwable failure) {
                LocketLogger.w(TAG, "Could not import the colour table", failure);
                error = LocketStrings.t("locket.lut_invalid");
            }
            String message = error != null ? error : LocketStrings.t("locket.lut_imported");
            boolean ok = error == null;
            activity.runOnUiThread(() -> {
                LocketUiKit.toast(activity, message);
                if (ok && LocketUiKit.isActivityAlive(activity)) {
                    onImported.run();
                }
            });
        }, "locket-lut-import").start());
    }

    private static void importFrom(Context context, Uri uri) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("File unavailable");
            }
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (bytes.size() + read > MAX_BYTES) {
                    throw new IOException("File is too large");
                }
                bytes.write(buffer, 0, read);
            }
        }
        byte[] content = bytes.toByteArray();
        LocketCubeLut.parse(new InputStreamReader(new java.io.ByteArrayInputStream(content), StandardCharsets.UTF_8));
        File dir = directory();
        if (dir == null || (!dir.isDirectory() && !dir.mkdirs())) {
            throw new IOException("No storage");
        }
        String name = safeName(LocketFilePicker.displayName(context, uri));
        File target = new File(dir, name + ".cube");
        for (int i = 2; target.exists(); i++) {
            target = new File(dir, name + " " + i + ".cube");
        }
        File pending = new File(dir, "import.tmp");
        try (OutputStream output = new FileOutputStream(pending)) {
            output.write(content);
        }
        if (!pending.renameTo(target)) {
            pending.delete();
            throw new IOException("Could not save");
        }
        cached = null;
    }

    static void remove(LocketFilmStyle.Preset preset) {
        File dir = directory();
        if (dir != null && isLut(preset) && !new File(dir, preset.label + ".cube").delete()) {
            LocketLogger.w(TAG, "Could not remove " + preset.id);
        }
        synchronized (LocketLutStore.class) {
            loadedId = null;
            loaded = null;
        }
        cached = null;
    }

    /** Turns a file name into a short label that is also safe as a file name. */
    static String safeName(String fileName) {
        String name = fileName == null ? "" : fileName;
        if (name.toLowerCase(Locale.ROOT).endsWith(".cube")) {
            name = name.substring(0, name.length() - ".cube".length());
        }
        name = name.replaceAll("[^\\p{L}\\p{N} _()-]", " ").replaceAll("\\s+", " ").trim();
        if (name.length() > 40) {
            name = name.substring(0, 40).trim();
        }
        return name.isEmpty() ? "LUT" : name;
    }

    private static File directory() {
        Context context = LocketPreferences.getAppContext();
        return context == null ? null : new File(context.getFilesDir(), "locket_luts");
    }
}
