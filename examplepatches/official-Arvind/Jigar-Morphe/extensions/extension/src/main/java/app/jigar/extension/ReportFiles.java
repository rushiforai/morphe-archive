/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Keeps a copy of a diagnostic report as a file, in every app the menu runs in: Downloads/Jigar Morphe/ when Android
 * lets a file go there (API 29 and up, no permission needed), the app's own files folder otherwise. Older reports of
 * the same app are pruned so the folder stays readable.
 */
public final class ReportFiles {
    /** Folder under Downloads. */
    private static final String FOLDER = "Jigar Morphe";
    /** Reports kept per app. */
    private static final int KEEP = 10;

    private ReportFiles() {
    }

    /**
     * Writes [text] and returns where it went, as the path to show the user; or null when nothing could be written.
     */
    public static String save(Context context, String appName, String code, String text) {
        String name = fileName(appName, code);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                String where = Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER;
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, where);
                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
                        if (out != null) {
                            out.write(text.getBytes(StandardCharsets.UTF_8));
                            prune(context, code);
                            return "Download/" + FOLDER + "/" + name;
                        }
                    }
                    context.getContentResolver().delete(uri, null, null);
                }
            }
        } catch (Throwable blocked) {
            // Falls through to the app's own folder.
        }
        try {
            File folder = new File(context.getExternalFilesDir(null), "reports");
            if (!folder.exists() && !folder.mkdirs()) return null;
            File file = new File(folder, name);
            try (OutputStream out = new java.io.FileOutputStream(file)) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
            }
            return file.getAbsolutePath();
        } catch (Throwable failed) {
            JigarLog.debug("report: could not be saved: " + failed);
            return null;
        }
    }

    /** {@code jigar-cricbuzz-report-2026-12-11-1420.txt}: one per app, one per minute. */
    private static String fileName(String appName, String code) {
        String app = (appName == null ? code : appName).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        if (app.isEmpty() || app.equals("-")) app = code.replaceAll("[^A-Za-z0-9]+", "-");
        String time = new SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.ROOT).format(new Date());
        return "jigar-" + app + "-report-" + time + ".txt";
    }

    /** Keeps the newest [KEEP] reports this app wrote; the rest are removed. */
    private static void prune(Context context, String code) {
        try {
            String prefix = "jigar-" + code.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
            String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=?";
            String[] args = {Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER + "/"};
            java.util.List<String[]> found = new java.util.ArrayList<>();
            try (android.database.Cursor cursor = context.getContentResolver().query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
                            MediaStore.MediaColumns.DATE_ADDED},
                    selection, args, MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
                if (cursor == null) return;
                while (cursor.moveToNext()) {
                    String display = cursor.getString(1);
                    if (display != null && display.startsWith(prefix)) {
                        found.add(new String[]{cursor.getString(0), display});
                    }
                }
            }
            for (int i = KEEP; i < found.size(); i++) {
                Uri uri = Uri.withAppendedPath(MediaStore.Downloads.EXTERNAL_CONTENT_URI, found.get(i)[0]);
                context.getContentResolver().delete(uri, null, null);
            }
        } catch (Throwable ignored) {
            // Pruning is tidiness only.
        }
    }
}
