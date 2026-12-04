/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexkeyboard.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * «Удалить темы» on the themes screen: removes the downloaded themes and the pictures no other theme
 * uses. The keyboard keeps its themes in a proto DataStore ({@code files/datastore/keyboard_themes},
 * field 4 = downloaded themes) and the pictures in {@code files/background_images}; the selected theme is
 * {@code theme_id} in {@code files/datastore/theme_settings.preferences_pb}. The app holds both in memory,
 * so the process is restarted afterwards.
 *
 * <p>The confirmation is shown by Passport's stub activity ({@link #HOST_ACTIVITY}), which the
 * stock manifest declares with a transparent theme in the {@code :passport} process. The patch
 * makes its onCreate call {@link #onCreate(Activity)}. An activity of our own would not open on a
 * root install, where the system keeps the stock manifest.
 */
@SuppressWarnings("unused")
public final class DeleteThemes {
    private static final int DOWNLOADED_THEMES_FIELD = 4;
    /** Keep in sync with {@code HOST_ACTIVITY} in DeleteThemesPatch. */
    private static final String HOST_ACTIVITY = "com.yandex.passport.internal.ui.sloth.ebs.StubBiometricActivity";
    private static final String EXTRA = "nyandex_delete_themes";

    private DeleteThemes() {
    }

    /** The click callback of the button. The patch adds the app's callback interface. */
    public static Object click() {
        return new Click();
    }

    public static final class Click {
        public Object invoke() {
            Context context = context();
            if (context != null) {
                context.startActivity(new Intent()
                        .setClassName(context, HOST_ACTIVITY)
                        .putExtra(EXTRA, true)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
            }
            return null;
        }
    }

    /**
     * Called by the host activity after its super.onCreate. Shows the confirmation when the button
     * opened the host; otherwise finishes it, which is all the stub did.
     */
    public static void onCreate(Activity activity) {
        if (!activity.getIntent().getBooleanExtra(EXTRA, false)) {
            activity.finish();
            return;
        }
        boolean night = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        new AlertDialog.Builder(activity, night
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Удалить темы")
                .setMessage("Удалить скачанные темы и их картинки? Свои темы останутся. Клавиатура перезапустится.")
                .setPositiveButton("Удалить", (dialog, which) -> deleteAndRestart(activity))
                .setNegativeButton("Отмена", (dialog, which) -> activity.finish())
                .setOnCancelListener(dialog -> activity.finish())
                .show();
    }

    /**
     * Runs in the host's {@code :passport} process: the keyboard's main process is stopped first so its
     * in-memory DataStore cannot write the old themes back, then the files are changed and the settings
     * are opened again from this visible activity (a background process could not start them).
     */
    private static void deleteAndRestart(Activity activity) {
        stopMainProcess(activity);
        int removed;
        try {
            removed = deleteDownloadedThemes(activity.getFilesDir());
        } catch (IOException e) {
            removed = -1;
        }
        Toast.makeText(activity, removed < 0 ? "Не удалось удалить темы" : removed == 0 ? "Скачанных тем нет" : "Темы удалены",
                Toast.LENGTH_SHORT).show();
        Intent settings = new Intent()
                .setClassName(activity.getPackageName(), "com.android.inputmethod.latin.settings.SettingsActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
                // Back to the themes screen, as the setup wizard opens it.
                .putExtra("open_themes_screen", true)
                .putExtra("themes_screen_source", "nyandex");
        activity.startActivity(settings);
        activity.finish();
        new Handler(Looper.getMainLooper()).postDelayed(() -> Process.killProcess(Process.myPid()), 1500);
    }

    private static void stopMainProcess(Activity activity) {
        android.app.ActivityManager manager =
                (android.app.ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
        java.util.List<android.app.ActivityManager.RunningAppProcessInfo> processes = manager.getRunningAppProcesses();
        if (processes == null) return;
        for (android.app.ActivityManager.RunningAppProcessInfo process : processes) {
            if (process.processName.equals(activity.getPackageName())) Process.killProcess(process.pid);
        }
        try {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {
            // Continue.
        }
    }

    /** @return The number of removed downloaded themes. */
    static int deleteDownloadedThemes(File filesDir) throws IOException {
        File themes = new File(filesDir, "datastore/keyboard_themes");
        if (!themes.isFile()) return 0;
        byte[] original = Files.readAllBytes(themes.toPath());

        ByteArrayOutputStream kept = new ByteArrayOutputStream();
        ByteArrayOutputStream dropped = new ByteArrayOutputStream();
        int removed = 0;
        int position = 0;
        while (position < original.length) {
            int start = position;
            long key = readVarint(original, position);
            position = afterVarint(original, position);
            int field = (int) (key >>> 3);
            position = skipValue(original, position, (int) (key & 7));
            if (field == DOWNLOADED_THEMES_FIELD) {
                dropped.write(original, start, position - start);
                removed++;
            } else {
                kept.write(original, start, position - start);
            }
        }
        if (removed == 0) return 0;

        byte[] keptBytes = kept.toByteArray();
        String keptText = new String(keptBytes, StandardCharsets.ISO_8859_1);
        String droppedText = new String(dropped.toByteArray(), StandardCharsets.ISO_8859_1);

        // Pictures that no remaining theme refers to.
        File[] images = new File(filesDir, "background_images").listFiles();
        if (images != null) {
            for (File image : images) {
                String name = image.getName();
                int dot = name.lastIndexOf('.');
                String id = dot > 0 ? name.substring(0, dot) : name;
                if (!keptText.contains(id)) image.delete();
            }
        }

        resetSelectedThemeIfRemoved(new File(filesDir, "datastore/theme_settings.preferences_pb"), keptText, droppedText);

        try (FileOutputStream out = new FileOutputStream(themes)) {
            out.write(keptBytes);
        }
        return removed;
    }

    /** Drops {@code theme_id} when it names a removed theme; the app then uses its default theme. */
    private static void resetSelectedThemeIfRemoved(File preferences, String keptText, String droppedText) throws IOException {
        if (!preferences.isFile()) return;
        byte[] bytes = Files.readAllBytes(preferences.toPath());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        boolean changed = false;
        int position = 0;
        while (position < bytes.length) {
            int start = position;
            long key = readVarint(bytes, position);
            position = afterVarint(bytes, position);
            position = skipValue(bytes, position, (int) (key & 7));
            String entry = new String(bytes, start, position - start, StandardCharsets.ISO_8859_1);
            if ((key >>> 3) == 1 && entry.contains("theme_id")) {
                String selected = stringValueOf(bytes, start, position);
                if (selected != null && droppedText.contains(selected) && !keptText.contains(selected)) {
                    changed = true;
                    continue;
                }
            }
            out.write(bytes, start, position - start);
        }
        if (!changed) return;
        try (FileOutputStream file = new FileOutputStream(preferences)) {
            file.write(out.toByteArray());
        }
    }

    /** The string value of a preference map entry: entry { 1: key, 2: Value { 5: string } }. */
    private static String stringValueOf(byte[] bytes, int start, int end) {
        int position = afterVarint(bytes, start);
        int length = (int) readVarint(bytes, position);
        position = afterVarint(bytes, position);
        int entryEnd = position + length;
        while (position < entryEnd) {
            long key = readVarint(bytes, position);
            position = afterVarint(bytes, position);
            if ((key >>> 3) == 2 && (key & 7) == 2) {
                int valueLength = (int) readVarint(bytes, position);
                position = afterVarint(bytes, position);
                int valueEnd = position + valueLength;
                while (position < valueEnd) {
                    long valueKey = readVarint(bytes, position);
                    position = afterVarint(bytes, position);
                    if ((valueKey >>> 3) == 5 && (valueKey & 7) == 2) {
                        int stringLength = (int) readVarint(bytes, position);
                        position = afterVarint(bytes, position);
                        return new String(bytes, position, stringLength, StandardCharsets.UTF_8);
                    }
                    position = skipValue(bytes, position, (int) (valueKey & 7));
                }
                return null;
            }
            position = skipValue(bytes, position, (int) (key & 7));
        }
        return null;
    }

    private static long readVarint(byte[] bytes, int position) {
        long value = 0;
        int shift = 0;
        while (true) {
            byte b = bytes[position++];
            value |= (long) (b & 0x7f) << shift;
            if ((b & 0x80) == 0) return value;
            shift += 7;
        }
    }

    private static int afterVarint(byte[] bytes, int position) {
        while ((bytes[position++] & 0x80) != 0) {
            // Continuation bytes.
        }
        return position;
    }

    private static int skipValue(byte[] bytes, int position, int wireType) {
        switch (wireType) {
            case 0:
                return afterVarint(bytes, position);
            case 1:
                return position + 8;
            case 2:
                int length = (int) readVarint(bytes, position);
                return afterVarint(bytes, position) + length;
            case 5:
                return position + 4;
            default:
                throw new IllegalStateException("Unsupported wire type " + wireType);
        }
    }

    private static Context context() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (Exception e) {
            return null;
        }
    }
}
