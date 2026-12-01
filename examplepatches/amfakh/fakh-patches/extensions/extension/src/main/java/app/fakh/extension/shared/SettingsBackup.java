/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Export, import and reset of the patches' settings, for the settings screen of any app. A call names the settings file
 * and the prefix of the keys that belong to the patches (empty when the whole file is theirs). The file pickers are
 * started from a headless framework fragment that receives their result, so the screen needs no result handler of its
 * own.
 */
@SuppressWarnings("deprecation")
public final class SettingsBackup {
    private SettingsBackup() {
    }

    /** What the screen does after an import, kept apart from the picker, whose arguments must survive a restore. */
    private static Consumer<Activity> imported;

    /**
     * The saved values of the patches.
     *
     * @param context any context of the app
     * @param store   the name of the settings file
     * @param prefix  the start of the patches' keys
     * @return the values, sorted by key
     */
    public static Map<String, Object> saved(Context context, String store, String prefix) {
        Map<String, Object> values = new TreeMap<>();
        for (Map.Entry<String, ?> entry : prefs(context, store).getAll().entrySet()) {
            if (entry.getKey().startsWith(prefix)) values.put(entry.getKey(), entry.getValue());
        }
        return values;
    }

    /**
     * Lets the user pick a file and writes the saved values to it as JSON.
     *
     * @param activity the screen the picker opens over
     * @param store    the name of the settings file
     * @param prefix   the start of the patches' keys
     * @param fileName the file name the picker suggests
     */
    public static void exportTo(Activity activity, String store, String prefix, String fileName) {
        pick(activity, store, prefix, fileName);
    }

    /**
     * Lets the user pick a backup and saves its booleans and texts.
     *
     * @param activity the screen the picker opens over
     * @param store    the name of the settings file
     * @param prefix   the start of the patches' keys
     * @param changed  shows the new values; gets the screen that is in front when the import ends
     */
    public static void importFrom(Activity activity, String store, String prefix, Consumer<Activity> changed) {
        imported = changed;
        pick(activity, store, prefix, null);
    }

    /**
     * Asks to confirm, then removes the saved values, so every setting is back at its default.
     *
     * @param activity the screen the question is asked over
     * @param theme    the question's dialog theme, or 0 for the screen's own
     * @param store    the name of the settings file
     * @param prefix   the start of the patches' keys
     * @param changed  shows the new values
     */
    public static void reset(Activity activity, int theme, String store, String prefix, Consumer<Activity> changed) {
        new AlertDialog.Builder(activity, theme)
                .setTitle(I18n.tr("Reset to defaults?"))
                .setMessage(I18n.f("All %1$s settings will be reset, including the download location.", "Fakh Patches"))
                .setPositiveButton(I18n.tr("Reset"), (dialog, which) -> {
                    SharedPreferences.Editor editor = prefs(activity, store).edit();
                    for (String key : saved(activity, store, prefix).keySet()) editor.remove(key);
                    editor.commit();
                    toast(activity, I18n.tr("Settings reset to defaults"));
                    changed.accept(activity);
                })
                .setNegativeButton(I18n.tr("Cancel"), null)
                .show();
    }

    private static SharedPreferences prefs(Context context, String store) {
        return context.getSharedPreferences(store, Context.MODE_PRIVATE);
    }

    /** Opens the picker of an export when {@code fileName} is given, otherwise of an import. */
    private static void pick(Activity activity, String store, String prefix, String fileName) {
        Bundle arguments = new Bundle();
        arguments.putString(Picker.STORE, store);
        arguments.putString(Picker.PREFIX, prefix);
        arguments.putString(Picker.FILE_NAME, fileName);
        Picker picker = new Picker();
        picker.setArguments(arguments);
        activity.getFragmentManager().beginTransaction().add(picker, "fakh_backup").commitAllowingStateLoss();
    }

    /** Writes the booleans and texts of a backup that belong to the patches; returns how many. */
    private static int importJson(SharedPreferences prefs, String prefix, String text) throws JSONException {
        JSONObject json = new JSONObject(text.trim());
        SharedPreferences.Editor editor = prefs.edit();
        int count = 0;
        for (Iterator<String> keys = json.keys(); keys.hasNext(); ) {
            String key = keys.next();
            if (!key.startsWith(prefix)) continue;
            Object value = json.get(key);
            if (value instanceof Boolean) {
                editor.putBoolean(key, (Boolean) value);
                count++;
            } else if (value instanceof String) {
                editor.putString(key, (String) value);
                count++;
            }
        }
        editor.commit();
        return count;
    }

    private static void toast(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
    }

    /**
     * Starts the system file picker for an export or an import and handles its result, then removes itself. Public
     * with a public constructor, so the system can restore it if the app is recreated while the picker is open.
     */
    public static final class Picker extends Fragment {
        static final String STORE = "store";
        static final String PREFIX = "prefix";
        /** The suggested file name of an export, absent for an import. */
        static final String FILE_NAME = "file_name";
        private static final int REQUEST = 7103;

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            if (state != null) return;
            String fileName = getArguments().getString(FILE_NAME);
            Intent intent = fileName != null
                    ? new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json")
                            .putExtra(Intent.EXTRA_TITLE, fileName)
                    : new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*");
            startActivityForResult(intent.addCategory(Intent.CATEGORY_OPENABLE), REQUEST);
        }

        @Override
        public void onActivityResult(int request, int result, Intent data) {
            Activity activity = getActivity();
            getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            Uri uri = data == null ? null : data.getData();
            if (request != REQUEST || result != Activity.RESULT_OK || uri == null || activity == null) return;
            String store = getArguments().getString(STORE);
            String prefix = getArguments().getString(PREFIX);
            if (getArguments().getString(FILE_NAME) != null) {
                try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                    JSONObject json = new JSONObject(saved(activity, store, prefix));
                    out.write(json.toString(2).getBytes(StandardCharsets.UTF_8));
                    toast(activity, I18n.tr("Settings saved"));
                } catch (Exception e) {
                    toast(activity, I18n.f("Export failed: %1$s", e.getMessage()));
                }
                return;
            }
            try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) > 0; ) bytes.write(buffer, 0, n);
                int count = importJson(prefs(activity, store), prefix, bytes.toString("UTF-8"));
                toast(activity, I18n.f("%1$s settings imported", count));
                // Without the screen's callback, as after the process was restarted, the screen is built again.
                if (imported != null) imported.accept(activity);
                else activity.recreate();
            } catch (Exception e) {
                toast(activity, I18n.tr("Invalid backup"));
            }
        }
    }
}
