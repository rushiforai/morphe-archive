package app.lowmist.extension.telegramx.settings;

import android.app.Activity;
import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.settings.Setting;

/**
 * Saves everything the user changed to a file, and loads it again. It is a normal JSON file with the key and value of
 * each setting, so it also works with a version that has other settings.
 */
final class SettingsFile {

    static final String MIME_TYPE = "application/json";
    static final String DEFAULT_NAME = "low-mist-settings.json";

    private static final String KEY_PREFIX = "lowmist_";

    /**
     * Protects from running out of memory when the user picks another file.
     */
    private static final int MAXIMUM_BYTES = 5 * 1024 * 1024;

    private SettingsFile() {
    }

    static void export(Activity activity, Uri file) throws IOException, JSONException {
        byte[] bytes = toJson(activity).getBytes(StandardCharsets.UTF_8);

        // "wt" also removes the end of a longer file that is replaced.
        try (OutputStream stream = activity.getContentResolver().openOutputStream(file, "wt")) {
            if (stream == null) throw new FileNotFoundException(file.toString());
            stream.write(bytes);
        }
    }

    static String toJson(@Nullable Activity activity) throws JSONException {
        // The library leaves out the braces.
        String json = Setting.exportToJson(activity).trim();
        if (json.endsWith(",")) json = json.substring(0, json.length() - 1);
        return new JSONObject("{" + json + "}").toString(2);
    }

    /**
     * @return If it was a file with settings. Nothing is changed if not.
     */
    static boolean importFrom(Activity activity, Uri file) throws IOException {
        String json = read(activity, file);
        if (!isValid(json)) return false;

        // Settings that are not in the file had the default value.
        Setting.importFromJSON(activity, json);
        return true;
    }

    private static String read(Activity activity, Uri file) throws IOException {
        try (InputStream stream = activity.getContentResolver().openInputStream(file)) {
            if (stream == null) throw new FileNotFoundException(file.toString());

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int count = stream.read(buffer); count != -1; count = stream.read(buffer)) {
                bytes.write(buffer, 0, count);
                if (bytes.size() > MAXIMUM_BYTES) throw new IOException("The file is too large");
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Checks all values first, because the import stops at the first wrong one and would leave half of them changed.
     */
    static boolean isValid(@Nullable String text) {
        if (text == null) return false;
        try {
            JSONObject json = new JSONObject(text);
            boolean hasSetting = json.length() == 0; // Exported without any change.
            for (Setting<?> setting : Setting.allLoadedSettings()) {
                if (!setting.key.startsWith(KEY_PREFIX) || !json.has(setting.key)) continue;
                if (json.get(setting.key).getClass() != setting.defaultValue.getClass()) return false;
                hasSetting = true;
            }
            return hasSetting;
        } catch (JSONException ex) {
            return false;
        }
    }
}
