package io.github.bryceaspringfield.morphe.extension.reddit;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

final class SettingsBackup {

    private static final String FORMAT = "reddit_keyword_filter_settings";

    private SettingsBackup() {
    }

    static String exportJson() throws Exception {
        SharedPreferences prefs = FilterSettings.preferences();
        JSONObject values = new JSONObject();
        if (prefs != null) {
            for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                Object v = e.getValue();
                JSONObject item = new JSONObject();
                if (v instanceof Boolean) item.put("t", "b").put("v", v);
                else if (v instanceof Integer) item.put("t", "i").put("v", v);
                else if (v instanceof Long) item.put("t", "l").put("v", v);
                else if (v instanceof Float) item.put("t", "f").put("v", ((Float) v).doubleValue());
                else if (v instanceof Set) item.put("t", "s").put("v", new JSONArray((Set<?>) v));
                else if (v != null) item.put("t", "str").put("v", v.toString());
                else continue;
                values.put(e.getKey(), item);
            }
        }
        return new JSONObject().put("format", FORMAT).put("version", 1).put("values", values).toString();
    }

    static int importJson(String text) throws Exception {
        JSONObject root = new JSONObject(text.trim());
        if (!FORMAT.equals(root.optString("format"))) throw new IllegalArgumentException("not a settings export");
        JSONObject values = root.getJSONObject("values");
        SharedPreferences prefs = FilterSettings.preferences();
        if (prefs == null) throw new IllegalStateException("settings unavailable");
        SharedPreferences.Editor editor = prefs.edit();
        int count = 0;
        for (Iterator<String> keys = values.keys(); keys.hasNext(); ) {
            String key = keys.next();
            JSONObject item = values.getJSONObject(key);
            switch (item.optString("t")) {
                case "b": editor.putBoolean(key, item.getBoolean("v")); break;
                case "i": editor.putInt(key, item.getInt("v")); break;
                case "l": editor.putLong(key, item.getLong("v")); break;
                case "f": editor.putFloat(key, (float) item.getDouble("v")); break;
                case "s": {
                    JSONArray array = item.getJSONArray("v");
                    Set<String> set = new HashSet<>();
                    for (int i = 0; i < array.length(); i++) set.add(array.getString(i));
                    editor.putStringSet(key, set);
                    break;
                }
                case "str": editor.putString(key, item.getString("v")); break;
                default: continue;
            }
            count++;
        }
        editor.commit();
        return count;
    }

    static void export(Context context) {
        try {
            ClipboardManager clip = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            clip.setPrimaryClip(ClipData.newPlainText("Reddit Keyword Filter settings", exportJson()));
            Toast.makeText(context, Strings.t("Settings copied to the clipboard"), Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(context, Strings.t("Could not export the settings"), Toast.LENGTH_LONG).show();
        }
    }

    static boolean importFromClipboard(Context context) {
        try {
            ClipboardManager clip = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData data = clip.getPrimaryClip();
            CharSequence text = data == null || data.getItemCount() == 0 ? null : data.getItemAt(0).coerceToText(context);
            if (text == null) throw new IllegalArgumentException("empty clipboard");
            int n = importJson(text.toString());
            Toast.makeText(context, Strings.f("%d settings imported", n), Toast.LENGTH_SHORT).show();
            return true;
        } catch (Exception ex) {
            Toast.makeText(context, Strings.t("The clipboard holds no settings export"), Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
